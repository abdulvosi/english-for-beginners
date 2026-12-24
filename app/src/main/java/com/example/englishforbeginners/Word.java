package com.example.englishforbeginners;

import java.io.Serializable;

public class Word implements Serializable {
    private final String english;
    private final String translation;
    private final String audioResName;

    public Word(String english, String translation, String audioResName) {
        this.english = english;
        this.translation = translation;
        this.audioResName = audioResName;
    }

    public String getEnglish() { return english; }
    public String getTranslation() { return translation; }
    public String getAudioResName() { return audioResName; }

    // Сохраняем старые геттеры для совместимости, если они используются в других местах
    public String getEnglishWord() { return english; }
    public String getAudioFileName() { return audioResName; }
}
