package com.edith.audiovision;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import android.os.SystemClock;

public class AudioVisualizerView extends View {

    private final Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int quantidade =  forty();

    public AudioVisualizerView(Context context) {
        super(context);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    private static int forty() {
        return 40;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.drawColor(Color.rgb(5, 5, 20));

        float largura = getWidth();
        float altura = getHeight();
        float espacamento = largura / (quantidade * 1.5f);
        float barra = espacamento * 0.65f;
        float tempo = SystemClock.uptimeMillis() / 250f;

        pincel.setColor(Color.CYAN);
        pincel.setShadowLayer(18, 0, 0, Color.CYAN);

        for (int i = 0; i < quantidade; i++) {
            float onda = (float) Math.abs(
                Math.sin(tempo + i * 0.35)
            );

            float onda2 = (float) Math.abs(
                Math.cos(tempo * 0.7 + i * 0.18)
            );

            float tamanho = (onda * 0.55f + onda2 * 0.35f) * altura * 0.65f + 12;

            float x = i * espacamento + espacamento / 2;
            float topo = (altura - tamanho) / 2;

            canvas.drawRoundRect(
                x, topo, x + barra, topo + tamanho,
                barra, barra, pincel
            );
        }

        pincel.clearShadowLayer();
        postInvalidateDelayed(30);
    }
}
