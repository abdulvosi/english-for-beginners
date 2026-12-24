package com.example.englishforbeginners;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class LessonActivity extends AppCompatActivity {

    public static final String EXTRA_LESSON_TITLE = "LESSON_TITLE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson);

        final String lessonTitle = getIntent().getStringExtra(EXTRA_LESSON_TITLE);
        if (lessonTitle == null) {
            finish();
            return;
        }

        setupUI(lessonTitle);
    }

    private void setupUI(final String title) {
        TextView titleView = findViewById(R.id.lessonTitleTextView);
        if (titleView != null) {
            titleView.setText(getString(R.string.lesson_theme, title));
        }

        RecyclerView recyclerView = findViewById(R.id.wordsRecyclerView);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));

            ArrayList<Word> words = MainActivity.lessonsData.get(title);
            if (words != null) {
                recyclerView.setAdapter(new WordAdapter(words));
            }
        }

        Button startTestButton = findViewById(R.id.startTestButton);
        if (startTestButton != null) {
            startTestButton.setOnClickListener(v -> {
                Intent intent = new Intent(this, TestActivity.class);
                intent.putExtra("LESSON_NAME", title);
                startActivity(intent);
            });
        }
    }

    private class WordAdapter extends RecyclerView.Adapter<WordAdapter.WordViewHolder> {
        private final List<Word> words;

        WordAdapter(List<Word> words) {
            this.words = words;
        }

        @NonNull
        @Override
        public WordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_word, parent, false);
            return new WordViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull WordViewHolder holder, int position) {
            holder.bind(words.get(position));
        }

        @Override
        public int getItemCount() {
            return words.size();
        }

        class WordViewHolder extends RecyclerView.ViewHolder {
            private final TextView englishText;
            private final TextView translationText;
            private final Button playButton;

            WordViewHolder(@NonNull View itemView) {
                super(itemView);
                englishText = itemView.findViewById(R.id.wordEnglishTextView);
                translationText = itemView.findViewById(R.id.wordTranslationTextView);
                playButton = itemView.findViewById(R.id.playAudioButton);
            }

            void bind(Word word) {
                if (englishText != null) englishText.setText(word.getEnglish());
                if (translationText != null) translationText.setText(word.getTranslation());
                if (playButton != null) {
                    playButton.setOnClickListener(v -> 
                        Toast.makeText(v.getContext(), "Воспроизведение: " + word.getAudioResName(), Toast.LENGTH_SHORT).show()
                    );
                }
            }
        }
    }
}
