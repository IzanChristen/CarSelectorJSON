package com.example.examencoche;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ImageView Ferrari = findViewById(R.id.imageViewFerrari);
        ImageView Lambo = findViewById(R.id.imageViewLambo);
        ImageView Porsche = findViewById(R.id.imageViewPorsche);

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor editor = prefs.edit();

        Ferrari.setOnClickListener(v -> abrirCoches("Ferrari"));
        Lambo.setOnClickListener(v -> abrirCoches("Lamborghini"));
        Porsche.setOnClickListener(v -> abrirCoches("Porsche"));

    }
    private void abrirCoches(String coche) {
        Intent intent = new Intent(this, Detalles.class);
        intent.putExtra("coche", coche);
        startActivity(intent);
    }
}