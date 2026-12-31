
package com.edith.audiovision;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

public class AudioVisualizerView extends View {

    private final Paint pincel =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final float[] levels = new float[40];

    public AudioVisualizerView(Context context) {
        super(context);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void setLevels(float[] novosNiveis) {
        System.arraycopy(
                novosNiveis, 0, levels, 0,
                Math.min(levels.length, novosNiveis.length)
        );
        postInvalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.drawColor(Color.rgb(5, 5, 20));

        float largura = getWidth();
        float altura = getHeight();

        float espacamento = largura / 45f;
        float barra = espacamento * 0.65f;

        for (int i = 0; i < levels.length; i++) {

            float tamanho = Math.max(
                    5, levels[i] * altura * 0.85f);

            float x = i * espacamento + 5;
            float topo = (altura - tamanho) / 2;

            int cor;

            if (i < 13) {
                cor = Color.CYAN;
            } else if (i < 27) {
                cor = Color.rgb(120, 50, 255);
            } else {
                cor = Color.MAGENTA;
            }

            pincel.setColor(cor);
            pincel.setShadowLayer(14, 0, 0, cor);

            canvas.drawRoundRect(
                    x, topo,
                    x + barra, topo + tamanho,
                    barra, barra, pincel
            );
        }

        pincel.clearShadowLayer();
    }
}
