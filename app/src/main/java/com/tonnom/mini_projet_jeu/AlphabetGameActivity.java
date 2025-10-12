package com.tonnom.mini_projet_jeu;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class AlphabetGameActivity extends AppCompatActivity {

    private GridView gridLetters;
    private TextView txtScore, txtQuestion, txtMessage, txtQuestionCount;
    private ImageView imgAnimal;
    private Button btnBack, btnSubmit;
    private EditText edtAnimalName;

    private int score = 0;
    private int currentQuestion = 1;
    private int totalQuestions = 10;
    private String currentCorrectAnimal;
    private List<String> currentLetterOptions;

    private MediaPlayer successSound, errorSound;

    // DONNÉES DU JEU
    private final String[] allLetters = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M",
            "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z"};
    private final String[] animals = {"Abeille", "Baleine", "Chat", "Dauphin", "Éléphant",
            "Faucon", "Girafe", "Hibou", "Iguane", "Jaguar"};
    private final int[] animalImages = {
            R.drawable.abeille, R.drawable.baleine, R.drawable.chat,
            R.drawable.dauphin, R.drawable.elephant, R.drawable.faucon,
            R.drawable.girafe, R.drawable.hibou, R.drawable.iguane, R.drawable.jaguar
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alphabet_game);

        // Sons simples
        successSound = MediaPlayer.create(this, R.raw.success);
        errorSound = MediaPlayer.create(this, R.raw.error);

        setupViews();
        startNewGame();
    }

    private void setupViews() {
        gridLetters = findViewById(R.id.gridLetters);
        txtScore = findViewById(R.id.txtScore);
        txtQuestion = findViewById(R.id.txtQuestion);
        txtMessage = findViewById(R.id.txtMessage);
        txtQuestionCount = findViewById(R.id.txtQuestionCount);
        imgAnimal = findViewById(R.id.imgAnimal);
        btnBack = findViewById(R.id.btnBack);
        btnSubmit = findViewById(R.id.btnSubmit);
        edtAnimalName = findViewById(R.id.edtAnimalName);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnimalName();
            }
        });

        // Bouton pour effacer
        Button btnClear = findViewById(R.id.btnClear);
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                edtAnimalName.setText("");
            }
        });
    }

    private void startNewGame() {
        score = 0;
        currentQuestion = 1;
        updateScore();
        showNextQuestion();
    }

    private void showNextQuestion() {
        if (currentQuestion > totalQuestions) {
            endGame();
            return;
        }

        txtMessage.setText("");
        txtQuestionCount.setText(currentQuestion + "/" + totalQuestions);
        edtAnimalName.setText(""); // Vider le champ de texte

        // Choisir un animal aléatoire
        Random random = new Random();
        int index = random.nextInt(animals.length);
        currentCorrectAnimal = animals[index];

        // Afficher l'IMAGE seulement
        imgAnimal.setImageResource(animalImages[index]);
        txtQuestion.setText("Écris le nom de cet animal:");

        setupLetterButtons(); // Pour aider à écrire le nom
        currentQuestion++;
    }

    private void setupLetterButtons() {
        // Obtenir les lettres uniques du nom de l'animal actuel
        Set<String> animalLetters = getLettersFromAnimal(currentCorrectAnimal);

        Log.d("DEBUG", "Lettres pour '" + currentCorrectAnimal + "': " + animalLetters);

        // Créer la liste des options de lettres
        currentLetterOptions = new ArrayList<>(animalLetters);

        // Ajouter des lettres aléatoires pour compléter jusqu'à 10-12 lettres
        List<String> availableLetters = new ArrayList<>(Arrays.asList(allLetters));
        availableLetters.removeAll(animalLetters); // Enlever les lettres déjà présentes

        Collections.shuffle(availableLetters);

        int targetSize = 10; // Nombre total de lettres à afficher
        int lettersNeeded = targetSize - currentLetterOptions.size();

        if (lettersNeeded > 0) {
            for (int i = 0; i < lettersNeeded && i < availableLetters.size(); i++) {
                currentLetterOptions.add(availableLetters.get(i));
            }
        }

        Collections.shuffle(currentLetterOptions);

        Log.d("DEBUG", "Options finales pour '" + currentCorrectAnimal + "': " + currentLetterOptions);

        LetterAdapter adapter = new LetterAdapter(this, currentLetterOptions);

        // CONFIGURATION DU CLIC DANS L'ADAPTATEUR
        adapter.setOnLetterClickListener(new LetterAdapter.OnLetterClickListener() {
            @Override
            public void onLetterClick(String letter, int position) {
                Log.d("DEBUG", "🎯 LETTRE CLIQUE DANS ADAPTATEUR: " + letter);

                // Ajouter la lettre au EditText
                String currentText = edtAnimalName.getText().toString();
                edtAnimalName.setText(currentText + letter);

                // Animation sur la lettre cliquée
                View view = gridLetters.getChildAt(position);
                if (view != null) {
                    view.animate().scaleX(1.2f).scaleY(1.2f).setDuration(200)
                            .withEndAction(() -> view.animate().scaleX(1.0f).scaleY(1.0f));
                }
            }
        });

        gridLetters.setAdapter(adapter);
    }

    // Méthode pour extraire les lettres uniques d'un nom d'animal
    private Set<String> getLettersFromAnimal(String animalName) {
        Set<String> letters = new HashSet<>();
        String normalized = normalizeString(animalName).toUpperCase();

        for (char c : normalized.toCharArray()) {
            if (Character.isLetter(c)) {
                letters.add(String.valueOf(c));
            }
        }
        return letters;
    }

    private void checkAnimalName() {
        String userInput = edtAnimalName.getText().toString().trim();
        Log.d("DEBUG", "🎯 CHECK ANIMAL NAME APPELÉE ==========");
        Log.d("DEBUG", "Input utilisateur: '" + userInput + "'");
        Log.d("DEBUG", "Animal correct: '" + currentCorrectAnimal + "'");

        if (TextUtils.isEmpty(userInput)) {
            showMessage("❌ Écris le nom de l'animal !", "#F44336");
            return;
        }

        // Comparaison insensible à la casse et aux accents
        String normalizedUserInput = normalizeString(userInput);
        String normalizedCorrectAnimal = normalizeString(currentCorrectAnimal);

        Log.d("DEBUG", "Input normalisé: '" + normalizedUserInput + "'");
        Log.d("DEBUG", "Correct normalisé: '" + normalizedCorrectAnimal + "'");
        Log.d("DEBUG", "Égal? " + normalizedUserInput.equals(normalizedCorrectAnimal));

        if (normalizedUserInput.equals(normalizedCorrectAnimal)) {
            Log.d("DEBUG", "🎉 BONNE RÉPONSE DÉTECTÉE!");
            // Bonne réponse
            score += 10;
            updateScore();
            successSound.start();
            showMessage("✅ Bravo ! +10 points", "#4CAF50");

            // Animation sur l'image
            imgAnimal.animate().scaleX(1.1f).scaleY(1.1f).setDuration(200)
                    .withEndAction(() -> imgAnimal.animate().scaleX(1.0f).scaleY(1.0f));

        } else {
            Log.d("DEBUG", "❌ MAUVAISE RÉPONSE DÉTECTÉE!");
            // Mauvaise réponse
            errorSound.start();
            showMessage("❌ Essaie encore ! Le nom était: " + currentCorrectAnimal, "#F44336");

            // Animation d'erreur sur l'EditText
            edtAnimalName.animate().translationX(10).setDuration(100)
                    .withEndAction(() -> edtAnimalName.animate().translationX(-20).setDuration(100)
                            .withEndAction(() -> edtAnimalName.animate().translationX(10).setDuration(100)));
        }

        // Question suivante après délai
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                showNextQuestion();
            }
        }, 2000);
    }

    // Méthode pour normaliser les strings (enlever accents, mettre en minuscule)
    private String normalizeString(String input) {
        if (input == null) return "";

        return input.toLowerCase()
                .replace("é", "e")
                .replace("è", "e")
                .replace("ê", "e")
                .replace("ë", "e")
                .replace("à", "a")
                .replace("â", "a")
                .replace("ä", "a")
                .replace("î", "i")
                .replace("ï", "i")
                .replace("ô", "o")
                .replace("ö", "o")
                .replace("ù", "u")
                .replace("û", "u")
                .replace("ü", "u")
                .replace("ç", "c")
                .replace(" ", "") // Supprimer les espaces
                .trim();
    }

    private void showMessage(String message, String color) {
        txtMessage.setText(message);
        txtMessage.setBackgroundColor(android.graphics.Color.parseColor(color));
    }

    private void updateScore() {
        txtScore.setText("Score: " + score);
    }

    private void endGame() {
        String message;
        if (score >= 80) {
            message = "🎉 Excellent ! Score: " + score;
        } else if (score >= 50) {
            message = "👏 Bien joué ! Score: " + score;
        } else {
            message = "👍 Continue ! Score: " + score;
        }

        showMessage(message, "#9C27B0");

        // Rejouer après 3 secondes
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                startNewGame();
            }
        }, 3000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (successSound != null) successSound.release();
        if (errorSound != null) errorSound.release();
    }
}