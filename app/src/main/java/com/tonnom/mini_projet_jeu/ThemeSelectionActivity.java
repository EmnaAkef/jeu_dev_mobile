package com.tonnom.mini_projet_jeu;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class ThemeSelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_theme_selection);

        // Récupération des boutons
        Button btnAnimal = findViewById(R.id.btnAnimal);
        Button btnFruit = findViewById(R.id.btnFruit);
        Button btnCouleur = findViewById(R.id.btnCouleur);
        Button btnMath = findViewById(R.id.btnMath);

        // Bouton "Animaux"
        btnAnimal.setOnClickListener(v -> {
            Intent intent = new Intent(ThemeSelectionActivity.this, AlphabetGameActivity.class);
            startActivity(intent);
        });

        // Bouton "Fruits"
        btnFruit.setOnClickListener(v -> {
            Intent intent = new Intent(ThemeSelectionActivity.this, FruitsGameActivity.class);
            startActivity(intent);
        });

        // Bouton "Couleurs"
        btnCouleur.setOnClickListener(v -> {
            Intent intent = new Intent(ThemeSelectionActivity.this, ColorsGameActivity.class);
            startActivity(intent);
        });

        // Bouton "Math"
        btnMath.setOnClickListener(v -> {
            Intent intent = new Intent(ThemeSelectionActivity.this, MathGameActivity.class);
            startActivity(intent);
        });
    }
}
