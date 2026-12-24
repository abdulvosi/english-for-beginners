package com.example.englishforbeginners;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class MainActivity extends AppCompatActivity {

    private TextView wordsLearnedCount, testsPassedCount;
    private UserProgress userProgress;
    
    // Используем LinkedHashMap для сохранения порядка уроков
    public static final LinkedHashMap<String, ArrayList<Word>> lessonsData = new LinkedHashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userProgress = new UserProgress(this);
        
        if (lessonsData.isEmpty()) {
            initData();
        }

        initViews();
        updateProgressDisplay();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateProgressDisplay();
    }

    private void initViews() {
        ListView lessonsListView = findViewById(R.id.lessonsListView);
        wordsLearnedCount = findViewById(R.id.wordsLearnedCount);
        testsPassedCount = findViewById(R.id.testsPassedCount);
        Button lessonsButton = findViewById(R.id.lessonsButton);
        Button testsButton = findViewById(R.id.testsButton);
        Button dictionaryButton = findViewById(R.id.dictionaryButton);

        // Настройка списка уроков
        final String[] lessonTitles = lessonsData.keySet().toArray(new String[0]);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lessonTitles);
        lessonsListView.setAdapter(adapter);

        lessonsListView.setOnItemClickListener((parent, view, position, id) -> {
            showLessonOptionsDialog(lessonTitles[position]);
        });

        // Навигация
        lessonsButton.setOnClickListener(v -> lessonsListView.smoothScrollToPosition(0));
        
        testsButton.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle(R.string.app_name)
                .setItems(lessonTitles, (dialog, which) -> startTest(lessonTitles[which]))
                .show();
        });

        dictionaryButton.setOnClickListener(v -> {
            startActivity(intentFor(DictionaryActivity.class));
        });
    }

    private void showLessonOptionsDialog(String lessonName) {
        new AlertDialog.Builder(this)
                .setTitle(lessonName)
                .setMessage("Выберите действие:")
                .setPositiveButton("Изучать", (dialog, which) -> {
                    Intent intent = new Intent(this, LessonActivity.class);
                    intent.putExtra(LessonActivity.EXTRA_LESSON_TITLE, lessonName);
                    startActivity(intent);
                })
                .setNegativeButton("Тест", (dialog, which) -> startTest(lessonName))
                .setNeutralButton("Отмена", null)
                .show();
    }

    private void startTest(String lessonName) {
        Intent intent = new Intent(this, TestActivity.class);
        intent.putExtra("LESSON_NAME", lessonName);
        startActivity(intent);
    }

    private Intent intentFor(Class<?> cls) {
        return new Intent(this, cls);
    }

    private void updateProgressDisplay() {
        wordsLearnedCount.setText(String.valueOf(userProgress.getLearnedWordsCount()));
        testsPassedCount.setText(String.valueOf(userProgress.getTestsPassedCount()));
    }

    private void initData() {
        // Животные
        ArrayList<Word> animals = new ArrayList<>();
        animals.add(new Word("Dog", "Собака", "dog"));
        animals.add(new Word("Cat", "Кошка", "cat"));
        animals.add(new Word("Cow", "Корова", "cow"));
        animals.add(new Word("Lion", "Лев", "lion"));
        lessonsData.put("Животные", animals);

        // Еда
        ArrayList<Word> food = new ArrayList<>();
        food.add(new Word("Apple", "Яблоко", "apple"));
        food.add(new Word("Bread", "Хлеб", "bread"));
        food.add(new Word("Milk", "Молоко", "milk"));
        lessonsData.put("Еда", food);
        
        // Приветствия
        ArrayList<Word> greetings = new ArrayList<>();
        greetings.add(new Word("Hello", "Привет", "hello"));
        greetings.add(new Word("Goodbye", "Пока", "goodbye"));
        lessonsData.put("Приветствия", greetings);
    }
}
