package com.example.liedetector;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TextView tvStatus;
    private ImageButton btnScanner;
    private Handler handler = new Handler();
    private int elapsedTime = 0;
    private final int TOTAL_TIME = 10; // segundos
    private Runnable scanningRunnable;
    private String[] mensagens = {
            "Analisando temperatura...",
            "Verificando pressão arterial...",
            "Detectando batimentos cardíacos...",
            "Analisando vibrações...",
            "Medindo condutividade elétrica..."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        btnScanner = findViewById(R.id.btnScanner);

        btnScanner.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                iniciarEscaneamento();
                return true;
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
                cancelarEscaneamento();
                return true;
            }
            return false;
        });
    }

    private void iniciarEscaneamento() {
        elapsedTime = 0;
        tvStatus.setText("Iniciando varredura...");

        scanningRunnable = new Runnable() {
            @Override
            public void run() {
                if (elapsedTime < TOTAL_TIME) {
                    String mensagemAtual = mensagens[elapsedTime % mensagens.length];
                    tvStatus.setText(mensagemAtual);
                    elapsedTime++;
                    handler.postDelayed(this, 1000);
                } else {
                    finalizarEscaneamento();
                }
            }
        };
        handler.post(scanningRunnable);
    }

    private void cancelarEscaneamento() {
        handler.removeCallbacks(scanningRunnable);
        tvStatus.setText("Escaneamento cancelado. Toque e segure novamente.");
    }

    private void finalizarEscaneamento() {
        handler.removeCallbacks(scanningRunnable);
        String[] resultados = {"Verdade", "Mentira"};
        String resultadoFinal = resultados[new Random().nextInt(resultados.length)];

        // Atualiza a caixa superior temporariamente
        tvStatus.setText("Resultado pronto!");

        // Exibe o popup com fundo preto
        mostrarDialogResultado(resultadoFinal);
    }


    private void mostrarDialogResultado(String resultado) {
        // Inflar o layout customizado
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_resultado, null);

        TextView tvResultado = dialogView.findViewById(R.id.tvResultado);
        tvResultado.setText("Resultado: " + resultado);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent); // remove cantos brancos
        dialog.show();
    }


}
