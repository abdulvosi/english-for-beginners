package com.example.englishforbeginners;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class UserProgress {
    private static final String PREF_NAME = "UserProgressPrefs";
    private static final String KEY_WORDS_LEARNED = "words_learned";
    private static final String KEY_TESTS_PASSED = "tests_passed";
    private static final String KEY_FAVORITE_WORDS = "favorite_words";
    private static final String KEY_TEST_SCORES = "test_scores";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public UserProgress(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // Сохраняем выученное слово
    public void addLearnedWord(String word) {
        Set<String> learnedWords = getLearnedWords();
        learnedWords.add(word);
        sharedPreferences.edit().putStringSet(KEY_WORDS_LEARNED, learnedWords).apply();
    }

    // Получаем все выученные слова
    public Set<String> getLearnedWords() {
        return sharedPreferences.getStringSet(KEY_WORDS_LEARNED, new HashSet<>());
    }

    // Количество выученных слов
    public int getLearnedWordsCount() {
        return getLearnedWords().size();
    }

    // Добавляем пройденный тест
    public void addTestPassed(String lessonName, int score, int total) {
        int testsPassed = sharedPreferences.getInt(KEY_TESTS_PASSED, 0) + 1;
        sharedPreferences.edit().putInt(KEY_TESTS_PASSED, testsPassed).apply();

        // Сохраняем результат теста
        TestResult result = new TestResult(lessonName, score, total, System.currentTimeMillis());
        ArrayList<TestResult> results = getTestResults();
        results.add(result);

        String json = gson.toJson(results);
        sharedPreferences.edit().putString(KEY_TEST_SCORES, json).apply();
    }

    // Получаем количество пройденных тестов
    public int getTestsPassedCount() {
        return sharedPreferences.getInt(KEY_TESTS_PASSED, 0);
    }

    // Получаем все результаты тестов
    public ArrayList<TestResult> getTestResults() {
        String json = sharedPreferences.getString(KEY_TEST_SCORES, "");
        if (json.isEmpty()) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<TestResult>>(){}.getType();
        return gson.fromJson(json, type);
    }

    // Добавляем слово в избранное
    public void addToFavorites(Word word) {
        Set<String> favoriteWordsJson = sharedPreferences.getStringSet(KEY_FAVORITE_WORDS, new HashSet<>());
        Set<String> newSet = new HashSet<>(favoriteWordsJson);
        newSet.add(gson.toJson(word));
        sharedPreferences.edit().putStringSet(KEY_FAVORITE_WORDS, newSet).apply();
    }

    // Удаляем из избранного
    public void removeFromFavorites(Word word) {
        Set<String> favoriteWordsJson = sharedPreferences.getStringSet(KEY_FAVORITE_WORDS, new HashSet<>());
        Set<String> newSet = new HashSet<>(favoriteWordsJson);
        newSet.remove(gson.toJson(word));
        sharedPreferences.edit().putStringSet(KEY_FAVORITE_WORDS, newSet).apply();
    }

    // Получаем все избранные слова
    public ArrayList<Word> getFavoriteWords() {
        Set<String> favoriteWordsJson = sharedPreferences.getStringSet(KEY_FAVORITE_WORDS, new HashSet<>());
        ArrayList<Word> words = new ArrayList<>();
        for (String json : favoriteWordsJson) {
            words.add(gson.fromJson(json, Word.class));
        }
        return words;
    }

    // Внутренний класс для хранения результата теста
    public static class TestResult {
        public String lessonName;
        public int score;
        public int total;
        public long timestamp;

        public TestResult(String lessonName, int score, int total, long timestamp) {
            this.lessonName = lessonName;
            this.score = score;
            this.total = total;
            this.timestamp = timestamp;
        }
    }
}