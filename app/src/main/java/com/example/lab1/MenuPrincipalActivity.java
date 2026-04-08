package com.example.lab1;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class MenuPrincipalActivity extends AppCompatActivity {

    private String nombreUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_principal);
        // Quitamos EdgeToEdge para que no interfiera con el Toolbar

        // Recibir nombre
        nombreUsuario = getIntent().getStringExtra("user_name");

        // Configurar Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // botón de regreso
        getSupportActionBar().setTitle("ArtemisQuiz");

        // Saludo
        TextView saludo = findViewById(R.id.textBienvenida);
        saludo.setText("BIENVENIDO\n" + nombreUsuario);

        // Botones de dificultad
        Button btnFacil    = findViewById(R.id.btnFacil);
        Button btnDificil  = findViewById(R.id.btnDificil);
        Button btnAleatorio = findViewById(R.id.btnAleatorio);

        btnFacil.setOnClickListener(v -> irAlJuego("Fácil"));
        btnDificil.setOnClickListener(v -> irAlJuego("Difícil"));
        btnAleatorio.setOnClickListener(v -> irAlJuego("Aleatorio"));
    }

    // Infla el ícono de perfil en el toolbar
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    // Maneja los clics del toolbar
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            // Botón de regreso → volver al login
            finish();
            return true;
        } else if (id == R.id.action_perfil) {
            // Botón perfil → abrir PerfilActivity (la crearás después)
            Intent intent = new Intent(this, PerfilActivity.class);
            intent.putExtra("user_name", nombreUsuario);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void irAlJuego(String dificultad) {
        Intent intent = new Intent(this, JuegoActivity.class);
        intent.putExtra("dificultad", dificultad);
        intent.putExtra("user_name", nombreUsuario);
        startActivity(intent);
    }
}