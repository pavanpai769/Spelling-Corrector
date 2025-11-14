package com.spellcorrector.model;

/**
 * The SpellCorrector class implements the ISpellCorrector interface and provides
 * functionality for spelling correction based on a dictionary of words.
 * <p>
 * It uses a HashMap to store the words along with their frequency.
 * <p>
 * The addDictionary method loads the file by path, and the Scanner reads
 * lines, splitting the words based on space or comma (,), and adds the
 * words to the frequency map. If any error occurs while reading the file,
 * it will throw an IOException.
 * <p>
 * The suggestSimilarWords method accepts a word as a parameter and suggests
 * a list of similar words. If the map already contains the word, it will
 * return the same word. If the word is not present in the map, it initializes
 * a TreeMap which stores the minimum edit distance as the key and another
 * TreeMap as the value, which stores the frequency of the word as the key
 * and a set of strings as the value. At the end, it will return the set of
 * strings as a list based on minimum edit distance and maximum frequency.
 * <p>
 * The minimum edit distance algorithm uses a dynamic programming approach to
 * calculate the minimum edit distance by replacing, inserting, or deleting
 * a character.
 */

import java.io.File;
import java.io.IOException;
import java.util.*;

public class SpellCorrector implements ISpellCorrector {

    Map<String, Integer> wordFrequencyMap = new HashMap<>();

    @Override
    public void addDictionary(String dictionaryPath) throws IOException {
        File dictionary = new File(dictionaryPath);

        try (Scanner sc = new Scanner(dictionary)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (!line.contains(" ")) {
                    int wordFreq = wordFrequencyMap.getOrDefault(line, 0);
                    wordFrequencyMap.put(line, wordFreq + 1);
                } else {
                    String[] words = line.split("[ ,]+");
                    for (String word : words) {
                        int wordFreq = wordFrequencyMap.getOrDefault(word, 0);
                        wordFrequencyMap.put(word, wordFreq);
                    }
                }
            }
        } catch (IOException e) {
            throw new IOException("Failed to read from the file at: " + dictionaryPath);
        }

    }

    @Override
    public List<String> suggestSimilarWords(String word) {
        if (word == null) return new LinkedList<>();

        if (wordFrequencyMap.containsKey(word)) return new LinkedList<>(List.of(word));

        word = word.toLowerCase();

        int minimumDistance = Integer.MAX_VALUE;
        int maximumFrequency = Integer.MIN_VALUE;
        HashSet<String> similarWords = new HashSet<>();


        for (Map.Entry<String, Integer> dictionaryEntry : wordFrequencyMap.entrySet()) {

            String currentWord = dictionaryEntry.getKey();
            int currentWordFrequency = dictionaryEntry.getValue();

            int minEditDistance = getMinEditDistance(word, currentWord.toLowerCase());

            if (minEditDistance < minimumDistance) {
                minimumDistance = minEditDistance;
                similarWords.clear();
                similarWords.add(currentWord);
                maximumFrequency = currentWordFrequency;
            } else if (minEditDistance == minimumDistance) {
                if (currentWordFrequency > maximumFrequency) {
                    maximumFrequency = currentWordFrequency;
                    similarWords.clear();
                    similarWords.add(currentWord);
                } else if (maximumFrequency == currentWordFrequency) {
                    similarWords.add(currentWord);
                }
            }
        }
        return new LinkedList<>(similarWords);
    }


    private int getMinEditDistance(String word1, String word2) {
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
