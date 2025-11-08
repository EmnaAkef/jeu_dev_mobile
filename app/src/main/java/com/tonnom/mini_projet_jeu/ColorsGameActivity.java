package com.tonnom.mini_projet_jeu;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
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

public class ColorsGameActivity extends AppCompatActivity {

    private GridView gridLetters;
    private TextView txtScore, txtQuestion, txtMessage, txtQuestionCount;
    private ImageView imgColor;
    private Button btnBack, btnSubmit;
    private EditText edtColorName;

    private int score = 0;
    private int currentQuestion = 1;
    private final int totalQuestions = 8;
    private String currentCorrectColor;
    private List<String> currentLetterOptions;
    private int wrongAttempts = 0;

    private final List<Integer> recentColors = new ArrayList<>();
    private MediaPlayer successSound, errorSound;

    private final String[] allLetters = {
            "A","B","C","D","E","F","G","H","I","J","K","L","M",
            "N","O","P","Q","R","S","T","U","V","W","X","Y","Z"
    };

    // 🎨 Les couleurs (tu peux les adapter selon les images que tu as)
    private final String[] colors = {
            "Rouge", "Bleu", "Vert", "Jaune", "Noir", "Blanc", "Orange", "Rose"
    };

    private final int[] colorImages = {
            R.drawable.rouge, R.drawable.bleu, R.drawable.vert,
            R.drawable.jaune, R.drawable.noir, R.drawable.blanc,
            R.drawable.orangec, R.drawable.rose
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_color_game);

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
        imgColor = findViewById(R.id.imgColor);
        btnBack = findViewById(R.id.btnBack);
        btnSubmit = findViewById(R.id.btnSubmit);
        edtColorName = findViewById(R.id.edtColorName);

        btnBack.setOnClickListener(v -> finish());
        btnSubmit.setOnClickListener(v -> checkColorName());

        Button btnClear = findViewById(R.id.btnClear);
        btnClear.setOnClickListener(v -> edtColorName.setText(""));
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
        edtColorName.setText("");
        wrongAttempts = 0;

        Random random = new Random();
        int index;
        do {
            index = random.nextInt(colors.length);
        } while (recentColors.contains(index));

        recentColors.add(index);
        if (recentColors.size() > 5) {
            recentColors.remove(0);
        }

        currentCorrectColor = colors[index];
        imgColor.setImageResource(colorImages[index]);
        txtQuestion.setText("Écris le nom de cette couleur :");

        setupLetterButtons();
        currentQuestion++;
    }

    private void setupLetterButtons() {
        Set<String> colorLetters = getLettersFromWord(currentCorrectColor);
        currentLetterOptions = new ArrayList<>(colorLetters);

        List<String> availableLetters = new ArrayList<>(Arrays.asList(allLetters));
        availableLetters.removeAll(colorLetters);
        Collections.shuffle(availableLetters);

        int targetSize = 10;
        int lettersNeeded = targetSize - currentLetterOptions.size();

        for (int i = 0; i < lettersNeeded && i < availableLetters.size(); i++) {
            currentLetterOptions.add(availableLetters.get(i));
        }

        Collections.shuffle(currentLetterOptions);

        LetterAdapter adapter = new LetterAdapter(this, currentLetterOptions);

        adapter.setOnLetterClickListener((letter, position) -> {
            String currentText = edtColorName.getText().toString();
            edtColorName.setText(currentText + letter);
            View view = gridLetters.getChildAt(position);
            if (view != null) {
                view.animate().scaleX(1.2f).scaleY(1.2f).setDuration(200)
                        .withEndAction(() -> view.animate().scaleX(1.0f).scaleY(1.0f));
            }
        });

        gridLetters.setAdapter(adapter);
    }

    private Set<String> getLettersFromWord(String word) {
        Set<String> letters = new HashSet<>();
        String normalized = normalizeString(word).toUpperCase();
        for (char c : normalized.toCharArray()) {
            if (Character.isLetter(c)) {
                letters.add(String.valueOf(c));
            }
        }
        return letters;
    }

    private void checkColorName() {
        String userInput = edtColorName.getText().toString().trim();
        if (TextUtils.isEmpty(userInput)) {
            showMessage("❌ Écris le nom de la couleur !", "#F44336");
            return;
        }

        String normalizedUserInput = normalizeString(userInput);
        String normalizedCorrectColor = normalizeString(currentCorrectColor);

        if (normalizedUserInput.equals(normalizedCorrectColor)) {
            successSound.start();
            score += 10;
            updateScore();
            showMessage("✅ Bravo ! +10 points", "#4CAF50");
            imgColor.animate().rotationY(360).setDuration(500);
            new Handler().postDelayed(this::showNextQuestion, 2000);
        } else {
            wrongAttempts++;
            errorSound.start();

            if (wrongAttempts == 1) {
                showMessage("❌ Mauvaise réponse ! Indice : commence par '" +
                        currentCorrectColor.charAt(0) + "'", "#FF9800");
                edtColorName.setText(String.valueOf(currentCorrectColor.charAt(0)));
            } else {
                showMessage("❌ La bonne réponse était : " + currentCorrectColor, "#F44336");
                new Handler().postDelayed(this::showNextQuestion, 2000);
            }
        }
    }

    private String normalizeString(String input) {
        if (input == null) return "";
        return input.toLowerCase()
                .replace("é", "e").replace("è", "e").replace("ê", "e")
                .replace("à", "a").replace("â", "a")
                .replace("ç", "c")
                .replace("ù", "u")
                .replace(" ", "")
                .trim();
    }

    private void showMessage(String message, String color) {
        txtMessage.setText(message);
        txtMessage.setBackgroundColor(android.graphics.Color.parseColor(color));
    }

    private void updateScore() {
        txtScore.setText("Score : " + score);
    }

    private void endGame() {
        String message;
        if (score >= 60) {
            message = "🎉 Excellent ! Score : " + score;
        } else if (score >= 30) {
            message = "👏 Bien joué ! Score : " + score;
        } else {
            message = "👍 Continue ! Score : " + score;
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
