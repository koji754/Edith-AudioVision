
package com.edith.audiovision;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.media.AudioPlaybackCaptureConfiguration;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.graphics.Color;

public class MainActivity extends Activity {

    private static final int REQUEST_AUDIO = 100;
    private static final int REQUEST_CAPTURE = 101;

    private AudioRecord audioRecord;
    private MediaProjection projection;
    private AudioVisualizerView visualizer;

    private volatile boolean capturing = false;
    private Thread audioThread;
    private TextView status;
    private Button controlButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout tela = new LinearLayout(this);
        tela.setOrientation(LinearLayout.VERTICAL);
        tela.setGravity(Gravity.CENTER);
        tela.setPadding(20, 30, 20, 30);
        tela.setBackgroundColor(Color.rgb(5, 5, 20));

        TextView titulo = new TextView(this);
        titulo.setText("EDITH AUDIOVISION");
        titulo.setTextColor(Color.CYAN);
        titulo.setTextSize(27);
        titulo.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("SISTEMA PRONTO");
        status.setTextColor(Color.WHITE);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);

        visualizer = new AudioVisualizerView(this);

        LinearLayout.LayoutParams visualParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 350);

        controlButton = new Button(this);
        controlButton.setText("INICIAR VISUALIZAÇÃO");
        controlButton.setOnClickListener(v -> {
            if (capturing) {
                stopCapture();
            } else {
                requestCapture();
            }
        });

        tela.addView(titulo);
        tela.addView(status);

        tela.addView(visualizer, visualParams);

        tela.addView(controlButton);

        setContentView(tela);
    }

    private void requestCapture() {

        if (Build.VERSION.SDK_INT < 29) {
            status.setText("ANDROID 10 OU SUPERIOR NECESSÁRIO");
            return;
        }

        if (checkSelfPermission(
                android.Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{
                        android.Manifest.permission.RECORD_AUDIO
                    },
                    REQUEST_AUDIO
            );
            return;
        }

        MediaProjectionManager manager =
                (MediaProjectionManager)
                getSystemService(Context.MEDIA_PROJECTION_SERVICE);

        startActivityForResult(
                manager.createScreenCaptureIntent(),
                REQUEST_CAPTURE
        );
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == REQUEST_AUDIO
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            requestCapture();
        } else {
            status.setText("PERMISSÃO DE ÁUDIO NEGADA");
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CAPTURE
                && resultCode == RESULT_OK
                && data != null) {

            MediaProjectionManager manager =
                    (MediaProjectionManager)
                    getSystemService(Context.MEDIA_PROJECTION_SERVICE);

            projection = manager.getMediaProjection(resultCode, data);

            startCapture();

        } else if (requestCode == REQUEST_CAPTURE) {
            status.setText("CAPTURA NÃO AUTORIZADA");
        }
    }

    private void startCapture() {

        try {
            int sampleRate = 44100;
            int bufferSize = AudioRecord.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
            );

            AudioFormat format = new AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                    .build();

            AudioPlaybackCaptureConfiguration config =
                    new AudioPlaybackCaptureConfiguration.Builder(projection)
                    .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                    .addMatchingUsage(AudioAttributes.USAGE_GAME)
                    .build();

            audioRecord = new AudioRecord.Builder()
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(Math.max(bufferSize, 8192))
                    .setAudioPlaybackCaptureConfig(config)
                    .build();

            if (audioRecord.getState() != AudioRecord.STATE_INITIALIZED) {
                throw new IllegalStateException("AudioRecord não inicializado");
            }

            audioRecord.startRecording();

            capturing = true;

            status.setText("CAPTURANDO ÁUDIO REAL");
            controlButton.setText("PARAR VISUALIZAÇÃO");

            audioThread = new Thread(this::processAudio);
            audioThread.start();

        } catch (Exception e) {
            status.setText("ERRO AO INICIAR CAPTURA");
            stopCapture();
        }
    }

    private void processAudio() {

        short[] samples = new short[1024];

        while (capturing && audioRecord != null) {

            int read = audioRecord.read(
                    samples, 0, samples.length);

            if (read > 0) {
                float[] spectrum = calculateSpectrum(samples, read);

                runOnUiThread(() -> {
                    if (capturing && visualizer != null) {
                        visualizer.setLevels(spectrum);
                    }
                });
            }
        }
    }

    private float[] calculateSpectrum(short[] samples, int count) {

        int n = 1024;

        double[] real = new double[n];
        double[] imag = new double[n];

        for (int i = 0; i < n; i++) {
            double sample = i < count ? samples[i] / 32768.0 : 0;
            double window = 0.5 - 0.5 *
                    Math.cos(2 * Math.PI * i / (n - 1));

            real[i] = sample * window;
        }

        fft(real, imag);

        int bars = 40;
        float[] levels = new float[bars];

        for (int i = 0; i < bars; i++) {

            int start = Math.max(1,
                    (int) Math.pow(n / 2.0, i / (double) bars));

            int end = Math.max(start + 1,
                    (int) Math.pow(n / 2.0,
                    (i + 1) / (double) bars));

            end = Math.min(end, n / 2);

            double peak = 0;

            for (int j = start; j < end; j++) {
                double magnitude = Math.sqrt(
                        real[j] * real[j] +
                        imag[j] * imag[j]);

                peak = Math.max(peak, magnitude);
            }

            levels[i] = (float) Math.min(1.0, peak * 12);
        }

        return levels;
    }

    private void fft(double[] real, double[] imag) {

        int n = real.length;

        for (int i = 1, j = 0; i < n; i++) {
            int bit = n >> 1;

            for (; (j & bit) != 0; bit >>= 1) {
                j ^= bit;
            }

            j ^= bit;

            if (i < j) {
                double temp = real[i];
                real[i] = real[j];
                real[j] = temp;

                temp = imag[i];
                imag[i] = imag[j];
                imag[j] = temp;
            }
        }

        for (int len = 2; len <= n; len <<= 1) {

            double angle = -2 * Math.PI / len;

            double wReal = Math.cos(angle);
            double wImag = Math.sin(angle);

            for (int i = 0; i < n; i += len) {

                double uReal = 1;
                double uImag = 0;

                for (int j = 0; j < len / 2; j++) {

                    int even = i + j;
                    int odd = even + len / 2;

                    double vReal =
                            real[odd] * uReal - imag[odd] * uImag;

                    double vImag =
                            real[odd] * uImag + imag[odd] * uReal;

                    real[odd] = real[even] - vReal;
                    imag[odd] = imag[even] - vImag;

                    real[even] += vReal;
                    imag[even] += vImag;

                    double nextReal =
                            uReal * wReal - uImag * wImag;

                    uImag = uReal * wImag + uImag * wReal;
                    uReal = nextReal;
                }
            }
        }
    }

    private void stopCapture() {

        capturing = false;

        if (audioRecord != null) {
            try {
                audioRecord.stop();
            } catch (Exception ignored) {}

            audioRecord.release();
            audioRecord = null;
        }

        if (projection != null) {
            projection.stop();
            projection = null;
        }

        if (visualizer != null) {
            visualizer.setLevels(new float[40]);
        }

        if (status != null) {
            status.setText("SISTEMA PRONTO");
        }

        if (controlButton != null) {
            controlButton.setText("INICIAR VISUALIZAÇÃO");
        }
    }

    @Override
    protected void onDestroy() {
        stopCapture();
        super.onDestroy();
    }
}
