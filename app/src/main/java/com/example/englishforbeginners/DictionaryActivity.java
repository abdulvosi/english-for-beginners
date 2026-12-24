package com.example.englishforbeginners;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.Set;

public class DictionaryActivity extends AppCompatActivity {

    private EditText searchEditText;
    private TabLayout tabLayout;
    private ListView dictionaryListView;
    private UserProgress userProgress;
    private ArrayList<Word> allWords = new ArrayList<>();
    private ArrayList<Word> filteredWords = new ArrayList<>();
    private DictionaryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dictionary);

        userProgress = new UserProgress(this);
        loadAllWords();

        searchEditText = findViewById(R.id.searchEditText);
        tabLayout = findViewById(R.id.tabLayout);
        dictionaryListView = findViewById(R.id.dictionaryListView);

        adapter = new DictionaryAdapter(filteredWords);
        dictionaryListView.setAdapter(adapter);

        setupListeners();
        filterWords(0, "");
    }

    private void loadAllWords() {
        for (ArrayList<Word> words : MainActivity.lessonsData.values()) {
            allWords.addAll(words);
        }
    }

    private void setupListeners() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterWords(tabLayout.getSelectedTabPosition(), s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterWords(tab.getPosition(), searchEditText.getText().toString());
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void filterWords(int tabIndex, String query) {
        filteredWords.clear();
        String lowerQuery = query.toLowerCase();

        ArrayList<Word> sourceList;
        if (tabIndex == 1) { // Избранное
            sourceList = userProgress.getFavoriteWords();
        } else if (tabIndex == 2) { // Выученное
            sourceList = new ArrayList<>();
            Set<String> learned = userProgress.getLearnedWords();
            for (Word w : allWords) {
                if (learned.contains(w.getEnglishWord())) {
                    sourceList.add(w);
                }
            }
        } else { // Все слова
            sourceList = allWords;
        }

        for (Word word : sourceList) {
            if (word.getEnglishWord().toLowerCase().contains(lowerQuery) ||
                word.getTranslation().toLowerCase().contains(lowerQuery)) {
                filteredWords.add(word);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private class DictionaryAdapter extends BaseAdapter {
        private ArrayList<Word> words;

        public DictionaryAdapter(ArrayList<Word> words) {
            this.words = words;
        }

        @Override
        public int getCount() { return words.size(); }
        @Override
        public Object getItem(int position) { return words.get(position); }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(DictionaryActivity.this).inflate(R.layout.item_word, parent, false);
            }

            Word currentWord = words.get(position);
            TextView englishTextView = convertView.findViewById(R.id.wordEnglishTextView);
            TextView translationTextView = convertView.findViewById(R.id.wordTranslationTextView);
            Button playButton = convertView.findViewById(R.id.playAudioButton);

            englishTextView.setText(currentWord.getEnglishWord());
            translationTextView.setText(currentWord.getTranslation());

            playButton.setText("⭐");
            playButton.setOnClickListener(v -> {
                boolean isFavorite = false;
                for (Word w : userProgress.getFavoriteWords()) {
                    if (w.getEnglishWord().equals(currentWord.getEnglishWord())) {
                        isFavorite = true;
                        break;
                    }
                }

                if (isFavorite) {
                    userProgress.removeFromFavorites(currentWord);
                    Toast.makeText(DictionaryActivity.this, "Удалено из избранного", Toast.LENGTH_SHORT).show();
                } else {
                    userProgress.addToFavorites(currentWord);
                    Toast.makeText(DictionaryActivity.this, "Добавлено в избранное", Toast.LENGTH_SHORT).show();
                }
                filterWords(tabLayout.getSelectedTabPosition(), searchEditText.getText().toString());
            });

            return convertView;
        }
    }
}
