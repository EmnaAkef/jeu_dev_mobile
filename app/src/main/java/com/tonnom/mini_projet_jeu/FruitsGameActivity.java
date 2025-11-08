package com.tonnom.mini_projet_jeu;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;

public class FruitsGameActivity extends AppCompatActivity {

    private GridView gridLetters;
    private TextView txtScore, txtQuestion, txtMessage, txtQuestionCount;
    private ImageView imgFruit;
    private Button btnBack, btnSubmit;
    private EditText edtFruitName;

    private int score = 0;
    private int currentQuestion = 1;
    private final int totalQuestions = 10;
    private String currentCorrectFruit;
    private List<String> currentLetterOptions;
    private int wrongAttempts = 0;

    private final List<Integer> recentFruits = new ArrayList<>();
    private MediaPlayer successSound, errorSound;

    private final String[] allLetters = {
            "A","B","C","D","E","F","G","H","I","J","K","L","M",
            "N","O","P","Q","R","S","T","U","V","W","X","Y","Z"
    };
    private final String[] fruits = {
            "Pomme","Banane","Cerise","Raisin","Fraise",
            "Orange","Poire","Ananas","Mangue","Kiwi"
    };
    private final int[] fruitImages = {
            R.drawable.pomme, R.drawable.banane, R.drawable.cerise,
            R.drawable.raisin, R.drawable.fraise, R.drawable.orange,
            R.drawable.poire, R.drawable.ananas, R.drawable.mangue, R.drawable.kiwi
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
        imgFruit = findViewById(R.id.imgAnimal);
        btnBack = findViewById(R.id.btnBack);
        btnSubmit = findViewById(R.id.btnSubmit);
        edtFruitName = findViewById(R.id.edtAnimalName);

        btnBack.setOnClickListener(v -> finish());
        btnSubmit.setOnClickListener(v -> checkFruitName());

        Button btnClear = findViewById(R.id.btnClear);
        btnClear.setOnClickListener(v -> edtFruitName.setText(""));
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
        edtFruitName.setText("");
        wrongAttempts = 0;

        Random random = new Random();
        int index;
        do {
            index = random.nextInt(fruits.length);
        } while (recentFruits.contains(index));

        recentFruits.add(index);
        if (recentFruits.size() > 10) recentFruits.remove(0);

        currentCorrectFruit = fruits[index];
        imgFruit.setImageResource(fruitImages[index]);
        txtQuestion.setText("Écris le nom de ce fruit :");
        setupLetterButtons();
        currentQuestion++;
    }

    private void setupLetterButtons() {
        Set<String> fruitLetters = getLettersFromWord(currentCorrectFruit);
        currentLetterOptions = new ArrayList<>(fruitLetters);

        List<String> availableLetters = new ArrayList<>(Arrays.asList(allLetters));
        availableLetters.removeAll(fruitLetters);
        Collections.shuffle(availableLetters);

        int targetSize = 10;
        int lettersNeeded = targetSize - currentLetterOptions.size();
        for (int i = 0; i < lettersNeeded && i < availableLetters.size(); i++) {
            currentLetterOptions.add(availableLetters.get(i));
        }
        Collections.shuffle(currentLetterOptions);

        LetterAdapter adapter = new LetterAdapter(this, currentLetterOptions);
        adapter.setOnLetterClickListener((letter, position) -> {
            String currentText = edtFruitName.getText().toString();
            edtFruitName.setText(currentText + letter);
        });

        gridLetters.setAdapter(adapter);
    }

    private Set<String> getLettersFromWord(String word) {
        Set<String> letters = new HashSet<>();
        String normalized = normalizeString(word).toUpperCase();
        for (char c : normalized.toCharArray()) {
            if (Character.isLetter(c)) letters.add(String.valueOf(c));
        }
        return letters;
    }

    private void checkFruitName() {
        String userInput = edtFruitName.getText().toString().trim();
        if (TextUtils.isEmpty(userInput)) {
            showMessage("❌ Écris le nom du fruit !", "#F44336");
            return;
        }

        if (normalizeString(userInput).equals(normalizeString(currentCorrectFruit))) {
            successSound.start();
            score += 10;
            updateScore();
            showMessage("✅ Bravo ! +10 points", "#4CAF50");
            new Handler().postDelayed(this::showNextQuestion, 2000);
        } else {
            wrongAttempts++;
            errorSound.start();

            if (wrongAttempts == 1) {
                showMessage("❌ Mauvaise réponse ! Indice : commence par '" +
                        currentCorrectFruit.charAt(0) + "'", "#FF9800");
            } else {
                showMessage("❌ La bonne réponse était : " + currentCorrectFruit, "#F44336");
                new Handler().postDelayed(this::showNextQuestion, 2000);
            }
        }
    }

    private String normalizeString(String input) {
        if (input == null) return "";
        return input.toLowerCase()
                .replace("é","e").replace("è","e").replace("ê","e")
                .replace("à","a").replace("â","a").replace("ä","a")
                .replace("î","i").replace("ï","i")
                .replace("ô","o").replace("ö","o")
                .replace("ù","u").replace("û","u").replace("ü","u")
                .replace("ç","c").replace(" ", "").trim();
    }

    private void showMessage(String message, String color) {
        txtMessage.setText(message);
        txtMessage.setBackgroundColor(android.graphics.Color.parseColor(color));
    }

    private void updateScore() {
        txtScore.setText("Score: " + score);
    }

    private void endGame() {
        showMessage("🎉 Score final : " + score, "#9C27B0");
        new Handler().postDelayed(this::startNewGame, 3000);
    }
}