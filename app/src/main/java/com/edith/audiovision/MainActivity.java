package com.edith.audiovision;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout tela = new LinearLayout(this);
        tela.setOrientation(LinearLayout.VERTICAL);
        tela.setGravity(Gravity.CENTER);
        tela.setBackgroundColor(Color.rgb(5, 5, 20));

        TextView titulo = new TextView(this);
        titulo.setText("EDITH AUDIOVISION");
        titulo.setTextColor(Color.CYAN);
        titulo.setTextSize(26);
        titulo.setGravity(Gravity.CENTER);

        TextView status = new TextView(this);
        status.setText("SISTEMA DE ÁUDIO ATIVO");
        status.setTextColor(Color.WHITE);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);

        AudioVisualizerView visualizador =
                new AudioVisualizerView(this);

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        350
                );

        tela.addView(titulo);
        tela.addView(status);
        tela.addView(visualizador, parametros);

        setContentView(tela);
    }
}
