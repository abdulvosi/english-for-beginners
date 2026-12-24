package com.example.englishforbeginners;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TestActivity extends AppCompatActivity {

    private TextView testLessonTitle, questionCounter, questionWord;
    private ProgressBar testProgressBar;
    private Button[] optionButtons = new Button[4];
    private Button nextQuestionButton;

    private String lessonName;
    private ArrayList<Word> lessonWords;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private UserProgress userProgress;
    private Word currentWord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        userProgress = new UserProgress(this);
        lessonName = getIntent().getStringExtra("LESSON_NAME");
        lessonWords = MainActivity.lessonsData.get(lessonName);

        if (lessonWords == null || lessonWords.isEmpty()) {
            finish();
            return;
        }

        initViews();
        displayQuestion();
    }

    private void initViews() {
        testLessonTitle = findViewById(R.id.testLessonTitle);
        questionCounter = findViewById(R.id.questionCounter);
        questionWord = findViewById(R.id.questionWord);
        testProgressBar = findViewById(R.id.testProgressBar);
        optionButtons[0] = findViewById(R.id.option1);
        optionButtons[1] = findViewById(R.id.option2);
        optionButtons[2] = findViewById(R.id.option3);
        optionButtons[3] = findViewById(R.id.option4);
        nextQuestionButton = findViewById(R.id.nextQuestionButton);

        testLessonTitle.setText("Тест: " + lessonName);

        for (int i = 0; i < 4; i++) {
            final int index = i;
            optionButtons[i].setOnClickListener(v -> checkAnswer(optionButtons[index].getText().toString()));
        }

        nextQuestionButton.setOnClickListener(v -> {
            currentQuestionIndex++;
            if (currentQuestionIndex < lessonWords.size()) {
                displayQuestion();
            } else {
                finishTest();
            }
        });
    }

    private void displayQuestion() {
        currentWord = lessonWords.get(currentQuestionIndex);
        questionWord.setText(currentWord.getEnglishWord());
        questionCounter.setText("Вопрос " + (currentQuestionIndex + 1) + " из " + lessonWords.size());
        testProgressBar.setProgress((int) (((float) currentQuestionIndex / lessonWords.size()) * 100));

        List<String> options = new ArrayList<>();
        options.add(currentWord.getTranslation());

        // Добавляем случайные неправильные ответы
        List<Word> allWords = new ArrayList<>();
        for (ArrayList<Word> words : MainActivity.lessonsData.values()) {
            allWords.addAll(words);
        }
        Collections.shuffle(allWords);

        for (Word word : allWords) {
            if (options.size() < 4 && !word.getTranslation().equals(currentWord.getTranslation()) && !options.contains(word.getTranslation())) {
                options.add(word.getTranslation());
            }
        }

        Collections.shuffle(options);

        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(options.get(i));
            optionButtons[i].setEnabled(true);
            optionButtons[i].setBackgroundColor(getResources().getColor(android.R.color.white));
        }
        nextQuestionButton.setVisibility(View.GONE);
    }

    private void checkAnswer(String selectedAnswer) {
        for (Button btn : optionButtons) btn.setEnabled(false);

        if (selectedAnswer.equals(currentWord.getTranslation())) {
            score++;
            userProgress.addLearnedWord(currentWord.getEnglishWord());
            Toast.makeText(this, "Правильно!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Неправильно. Правильно: " + currentWord.getTranslation(), Toast.LENGTH_SHORT).show();
        }
        nextQuestionButton.setVisibility(View.VISIBLE);
    }

    private void finishTest() {
        userProgress.addTestPassed(lessonName, score, lessonWords.size());
        Toast.makeText(this, "Тест завершен! Ваш результат: " + score + "/" + lessonWords.size(), Toast.LENGTH_LONG).show();
        finish();
    }
}
