package com.spellcorrector.main;


import com.spellcorrector.model.ISpellCorrector;
import com.spellcorrector.model.SpellCorrector;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {

        ISpellCorrector spellCorrector = new SpellCorrector();
        spellCorrector.addDictionary("src/com/spellcorrector/resources/dictionary.txt");

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter the word: ");
        String inputWord = scanner.next().trim();

        try {
            List<String> similarWord = spellCorrector.suggestSimilarWord(inputWord);
            if (similarWord.isEmpty()) {
                System.out.println("No similar word found!");
            } else {
                System.out.println(similarWord);
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

    }
}