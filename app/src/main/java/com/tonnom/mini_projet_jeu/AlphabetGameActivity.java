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
    private int wrongAttempts = 0;

    private final List<Integer> recentAnimals = new ArrayList<>();

    private MediaPlayer successSound, errorSound;

    private final String[] allLetters = {
            "A","B","C","D","E","F","G","H","I","J","K","L","M",
            "N","O","P","Q","R","S","T","U","V","W","X","Y","Z"
    };
    private final String[] animals = {
            "Abeille","Baleine","Chat","Dauphin","Éléphant",
            "Faucon","Girafe","Hibou","Iguane","Jaguar"
    };
    private final int[] animalImages = {
            R.drawable.abeille, R.drawable.baleine, R.drawable.chat,
            R.drawable.dauphin, R.drawable.elephant, R.drawable.faucon,
            R.drawable.girafe, R.drawable.hibou, R.drawable.iguane, R.drawable.jaguar
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alphabet_game);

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

        btnBack.setOnClickListener(v -> finish());
        btnSubmit.setOnClickListener(v -> checkAnimalName());

        Button btnClear = findViewById(R.id.btnClear);
        btnClear.setOnClickListener(v -> edtAnimalName.setText(""));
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
        edtAnimalName.setText("");
        wrongAttempts = 0;

        // --- Choose a random animal not repeated recently ---
        Random random = new Random();
        int index;
        do {
            index = random.nextInt(animals.length);
        } while (recentAnimals.contains(index));

        // Track recent animals (limit to 3)
        recentAnimals.add(index);
        if (recentAnimals.size() > 10) {
            recentAnimals.remove(0);
        }

        currentCorrectAnimal = animals[index];
        imgAnimal.setImageResource(animalImages[index]);
        txtQuestion.setText("Écris le nom de cet animal :");

        setupLetterButtons();
        currentQuestion++;
    }

    private void setupLetterButtons() {
        Set<String> animalLetters = getLettersFromAnimal(currentCorrectAnimal);
        currentLetterOptions = new ArrayList<>(animalLetters);

        List<String> availableLetters = new ArrayList<>(Arrays.asList(allLetters));
        availableLetters.removeAll(animalLetters);
        Collections.shuffle(availableLetters);

        int targetSize = 10;
        int lettersNeeded = targetSize - currentLetterOptions.size();

        for (int i = 0; i < lettersNeeded && i < availableLetters.size(); i++) {
            currentLetterOptions.add(availableLetters.get(i));
        }

        Collections.shuffle(currentLetterOptions);

        LetterAdapter adapter = new LetterAdapter(this, currentLetterOptions);

        adapter.setOnLetterClickListener((letter, position) -> {
            String currentText = edtAnimalName.getText().toString();
            edtAnimalName.setText(currentText + letter);

            View view = gridLetters.getChildAt(position);
            if (view != null) {
                view.animate().scaleX(1.2f).scaleY(1.2f).setDuration(200)
                        .withEndAction(() -> view.animate().scaleX(1.0f).scaleY(1.0f));
            }
        });

        gridLetters.setAdapter(adapter);
    }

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
        if (TextUtils.isEmpty(userInput)) {
            showMessage("❌ Écris le nom de l'animal !", "#F44336");
            return;
        }

        String normalizedUserInput = normalizeString(userInput);
        String normalizedCorrectAnimal = normalizeString(currentCorrectAnimal);

        if (normalizedUserInput.equals(normalizedCorrectAnimal)) {
            successSound.start();
            score += 10;
            updateScore();
            showMessage("✅ Bravo ! +10 points", "#4CAF50");
            imgAnimal.animate().scaleX(1.1f).scaleY(1.1f).setDuration(200)
                    .withEndAction(() -> imgAnimal.animate().scaleX(1.0f).scaleY(1.0f));

            new Handler().postDelayed(this::showNextQuestion, 2000);
        } else {
            wrongAttempts++;
            errorSound.start();

            if (wrongAttempts == 1) {
                showMessage("❌ Mauvaise réponse ! Indice : commence par '" +
                        currentCorrectAnimal.charAt(0) + "'", "#FF9800");
                edtAnimalName.setText(String.valueOf(currentCorrectAnimal.charAt(0)));
            } else {
                showMessage("❌ La bonne réponse était : " + currentCorrectAnimal, "#F44336");
                new Handler().postDelayed(this::showNextQuestion, 2000);
            }

            edtAnimalName.animate().translationX(10).setDuration(100)
                    .withEndAction(() -> edtAnimalName.animate().translationX(-20).setDuration(100)
                            .withEndAction(() -> edtAnimalName.animate().translationX(10).setDuration(100)));
        }
    }

    private String normalizeString(String input) {
        if (input == null) return "";
        return input.toLowerCase()
                .replace("é", "e").replace("è", "e").replace("ê", "e").replace("ë", "e")
                .replace("à", "a").replace("â", "a").replace("ä", "a")
                .replace("î", "i").replace("ï", "i")
                .replace("ô", "o").replace("ö", "o")
                .replace("ù", "u").replace("û", "u").replace("ü", "u")
                .replace("ç", "c").replace(" ", "").trim();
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

        new Handler().postDelayed(this::startNewGame, 3000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (successSound != null) successSound.release();
        if (errorSound != null) errorSound.release();
    }
}
