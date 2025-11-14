package com.spellcorrector.model;


/**
 * The Trie class implements the ITrie interface and utilizes the basic concepts of trie data structures.
 * It provides methods to insert words, search for words, and retrieve all the words stored in the Trie.
 * <p>
 * The insert method takes a word as a parameter that needs to be inserted. It first checks for null or
 * empty conditions, then calculates the index for each character. If the child node at the index is null,
 * it initializes a new node and moves to that index. Finally, it marks the last node as the end of the word.
 * <p>
 * The search method takes a word as a parameter and calculates the index for each character. If the
 * index of the child node is null, it returns false; otherwise, it moves to the next index. At the end,
 * it returns a boolean value indicating whether the node is marked as the end of a word.
 * <p>
 * The getAllWords method uses a recursive approach to traverse all the nodes. It generates words based
 * on the indices and adds each word to the list if the node is found to be the end of a word.
 */


import java.util.LinkedList;
import java.util.List;

import static com.spellcorrector.model.SpellCorrector.getMinEditDistance;

public class Trie implements ITrie {

    private final ITrieNode root;

    public Trie() {
        root = new TrieNode();
    }


    @Override
    public void insert(String word) {
        ITrieNode temp = root;
        if (word == null || word.isEmpty()) {
            return;
        }
        for (char c : word.toCharArray()) {
            int idx = c - 'a';
            if (temp.getChildren()[idx] == null) {
                temp.getChildren()[idx] = new TrieNode();
            }
            temp = temp.getChildren()[idx];
        }
        temp.setIsWord(true);
    }



    @Override
    public List<String> search(String word) {
        // Step 1: find the longest matching prefix in trie
        ITrieNode node = root;
        StringBuilder prefix = new StringBuilder();

        for (char c : word.toCharArray()) {
            int idx = c - 'a';
            if (node.getChildren()[idx] != null) {
                node = node.getChildren()[idx];
                prefix.append(c);
            } else {
                break; // stop when no further match
            }
        }

        // Step 2: explore words from this prefix node
        List<String> candidates = new LinkedList<>();
        collectWords(node, prefix, candidates);

        // Step 3: compute edit distance and filter closest words
        List<String> result = new LinkedList<>();
        int minDist = Integer.MAX_VALUE;

        for (String candidate : candidates) {
            int dist = getMinEditDistance(word, candidate);
            if (dist < minDist) {
                result.clear();
                result.add(candidate);
                minDist = dist;
            } else if (dist == minDist) {
                result.add(candidate);
            }
        }

        return result;
    }

    private void collectWords(ITrieNode node, StringBuilder path, List<String> words) {
        if (node == null) return;

        if (node.isWord()) {
            words.add(path.toString());
        }

        for (int i = 0; i < 26; i++) {
            if (node.getChildren()[i] != null) {
                path.append((char) ('a' + i));
                collectWords(node.getChildren()[i], path, words);
                path.deleteCharAt(path.length() - 1);
            }
        }
    }

}
