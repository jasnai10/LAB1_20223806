package com.example.lab1;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ResultadoActivity extends AppCompatActivity {

    private String nombreUsuario;
    private String dificultad;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultado);

        // 1. Recibir datos del juego
        int puntajeFinal = getIntent().getIntExtra("final_score", 0);
        dificultad = getIntent().getStringExtra("dificultad");
        nombreUsuario = getIntent().getStringExtra("user_name");

        // 2. Vincular vistas
        TextView tvDificultad = findViewById(R.id.tvDificultadFinal);
        TextView tvPuntaje = findViewById(R.id.tvPuntajeFinal);
        FrameLayout contenedor = findViewById(R.id.contenedorPuntaje);
        Button btnVolver = findViewById(R.id.btnVolverJugar);
        Button btnAnterior = findViewById(R.id.btnAnteriorResultados);

        // 3. Configurar Toolbar para que soporte el Menú (Punto 2 del PDF)
        Toolbar toolbar = findViewById(R.id.toolbarResultados);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Flecha de regreso
            getSupportActionBar().setTitle("ArtemisQuiz");
        }

        // 4. Mostrar datos y aplicar colores (Punto 6 del PDF)
        tvDificultad.setText("Dificultad:\n" + dificultad);
        tvPuntaje.setText(String.valueOf(puntajeFinal));

        // Color verde para positivo, rojo para negativo
        if (puntajeFinal >= 0) {
            contenedor.setBackgroundColor(Color.parseColor("#C8E6C9")); // Verde claro
        } else {
            contenedor.setBackgroundColor(Color.parseColor("#FFCDD2")); // Rojo claro
        }

        // 5. Configurar botones
        btnVolver.setOnClickListener(v -> {
            // Regresa a la pantalla de selección de dificultad (Punto 6)
            Intent intent = new Intent(this, MenuPrincipalActivity.class);
            intent.putExtra("user_name", nombreUsuario);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        btnAnterior.setOnClickListener(v -> {
            // Regresa al juego para revisar las respuestas (Punto 6)
            finish();
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflamos el mismo menú que usamos en las otras pantallas
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            // Botón de regreso de la barra -> cancela y vuelve al menú principal
            finish();
            return true;
        } else if (id == R.id.action_perfil) {
            // Abrir la pantalla de estadísticas (Punto 7 del PDF)
            Intent intent = new Intent(this, PerfilActivity.class);
            intent.putExtra("user_name", nombreUsuario);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}