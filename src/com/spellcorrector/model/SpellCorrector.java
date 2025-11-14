package com.spellcorrector.model;

/**
 * The SpellCorrector class implements the ISpellCorrector interface and provides methods for spelling correction.
 * <p>
 * It uses a Trie data structure as a dictionary to hold the words.
 * <p>
 * The addDictionary method takes a file path as a parameter and loads the file. A Scanner object scans the
 * entire file, splitting each line into words based on spaces or commas, and then adds each word to the Trie.
 * If any error occurs during file reading, it will throw an IOException.
 * <p>
 * The suggestSimilarWords function takes a word as a parameter. First, it checks for null or empty conditions
 * and searches the dictionary for the word. If found, it returns the word as a list. If not found, it retrieves
 * all words from the Trie as a List of Strings, calculates the edit distance for each, and returns a list of
 * words based on the minimum edit distance.
 * <p>
 * The getMinEditDistance method takes two words as parameters and uses the editDistance method as a helper
 * to calculate the minimum edit distance by replacing, inserting, or deleting a character.
 */


import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class SpellCorrector implements ISpellCorrector {
    ITrie dictionary;

    public SpellCorrector() {
        this.dictionary = new Trie();
    }

    @Override
    public void addDictionary(String dictionaryPath) throws IOException {
        File dictionaryFile = new File(dictionaryPath);

        try (Scanner sc = new Scanner(dictionaryFile)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (!line.contains(" ")) {
                    dictionary.insert(line);
                } else {
                    String[] words = line.split("[ ,]+");
                    for (String word : words) {
                        dictionary.insert(word);
                    }
                }
            }

        } catch (IOException e) {
            throw new IOException("Failed to read from the file at: " + dictionaryPath);
        }

    }

    @Override
    public List<String> suggestSimilarWord(String word) {

        if (word == null || word.isEmpty()) {
            throw new IllegalArgumentException("please enter a word");
        }

        word = word.toLowerCase();

        return dictionary.search(word);

    }

    static int getMinEditDistance(String word1, String word2) {
        if (word1.isEmpty()) return word2.length();
        if (word2.isEmpty()) return word1.length();
        int m = word1.length();
        int n = word2.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int j = 0; j <= n; j++) {
            dp[m][j] = n - j;
        }

        for (int i = 0; i <= m; i++) {
            dp[i][n] = m - i;
        }
        for (int i = word1.length() - 1; i >= 0; i--) {
            for (int j = word2.length() - 1; j >= 0; j--) {
                if (word1.charAt(i) == word2.charAt(j)) {
                    dp[i][j] = dp[i + 1][j + 1];
                } else {
                    int insert = dp[i][j + 1] + 1;
                    int delete = dp[i + 1][j] + 1;
                    int update = dp[i + 1][j + 1] + 1;

                    dp[i][j] = Math.min(insert, Math.min(update, delete));
                }

            }
        }
        return dp[0][0];
    }

}
