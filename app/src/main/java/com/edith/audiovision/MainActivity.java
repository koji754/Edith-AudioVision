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
        titulo.setTextSize(28);
        titulo.setGravity(Gravity.CENTER);

        TextView status = new TextView(this);
        status.setText("SISTEMA INICIALIZADO");
        status.setTextColor(Color.WHITE);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);

        tela.addView(titulo);
        tela.addView(status);

        setContentView(tela);
    }
}
