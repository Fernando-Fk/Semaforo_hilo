package com.example.semaforo;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private ImageView rojo1;
    private ImageView amarillo1;
    private ImageView verde1;

    private ImageView rojo2;
    private ImageView amarillo2;
    private ImageView verde2;

    private Thread hiloSemaforo1;
    private Thread hiloSemaforo2;
    private volatile boolean ejecutando = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rojo1 = findViewById(R.id.rojo1);
        amarillo1 = findViewById(R.id.amarillo1);
        verde1 = findViewById(R.id.verde1);

        rojo2 = findViewById(R.id.rojo2);
        amarillo2 = findViewById(R.id.amarillo2);
        verde2 = findViewById(R.id.verde2);

        // Estado inicial: rojo encendido para ambos
        establecerEstadoSemaforo(rojo1, amarillo1, verde1, 0);
        establecerEstadoSemaforo(rojo2, amarillo2, verde2, 0);

        iniciarSemaforos();
    }

    private void iniciarSemaforos() {
        ejecutando = true;

        hiloSemaforo1 = new Thread(crearRunnableSemaforo(rojo1, amarillo1, verde1));
        hiloSemaforo2 = new Thread(crearRunnableSemaforo(rojo2, amarillo2, verde2));

        hiloSemaforo1.start();
        hiloSemaforo2.start();
    }

    private Runnable crearRunnableSemaforo(ImageView rojo, ImageView amarillo, ImageView verde) {
        return () -> {
            int estado = 0; // 0=rojo, 1=amarillo, 2=verde
            while (ejecutando) {
                final int actual = estado;
                runOnUiThread(() -> establecerEstadoSemaforo(rojo, amarillo, verde, actual));

                try {
                    Thread.sleep(5000); // 5 segundos por color
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }

                estado = (estado + 1) % 3;
            }
        };
    }

    private void establecerEstadoSemaforo(ImageView rojo, ImageView amarillo, ImageView verde, int estado) {
        switch (estado) {
            case 0: // rojo encendido
                rojo.setImageResource(R.drawable.luz_roja_encendida);
                amarillo.setImageResource(R.drawable.luz_amarilla_apagada);
                verde.setImageResource(R.drawable.luz_verde_apagada);
                break;
            case 1: // amarillo encendido
                rojo.setImageResource(R.drawable.luz_roja_apagada);
                amarillo.setImageResource(R.drawable.luz_amarilla_encendida);
                verde.setImageResource(R.drawable.luz_verde_apagada);
                break;
            case 2: // verde encendido
                rojo.setImageResource(R.drawable.luz_roja_apagada);
                amarillo.setImageResource(R.drawable.luz_amarilla_apagada);
                verde.setImageResource(R.drawable.luz_verde_encendida);
                break;
            default:
                // Respaldo: todo apagado
                rojo.setImageResource(R.drawable.luz_roja_apagada);
                amarillo.setImageResource(R.drawable.luz_amarilla_apagada);
                verde.setImageResource(R.drawable.luz_verde_apagada);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        detenerSemaforos();
    }

    private void detenerSemaforos() {
        ejecutando = false;
        if (hiloSemaforo1 != null) {
            hiloSemaforo1.interrupt();
            hiloSemaforo1 = null;
        }
        if (hiloSemaforo2 != null) {
            hiloSemaforo2.interrupt();
            hiloSemaforo2 = null;
        }
    }
}