package com.hiretrack.dsa;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PrefixTrie {

    private final TrieNode root = new TrieNode();

    public void insert(String word) {
        if (word == null || word.trim().isEmpty()) {
            return;
        }

        TrieNode current = root;
        String normalized = word.trim().toLowerCase();

        for (char ch : normalized.toCharArray()) {
            current = current.getChildren().computeIfAbsent(ch, c -> new TrieNode());
        }
        current.setEndOfWord(true);
        current.setFullWord(word.trim());
    }

    public List<String> searchPrefix(String prefix, int maxResults) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return Collections.emptyList();
        }

        TrieNode current = root;
        String normalized = prefix.trim().toLowerCase();

        // Step 1: Traverse down to the end of the prefix
        for (char ch : normalized.toCharArray()) {
            TrieNode nextNode = current.getChildren().get(ch);
            if (nextNode == null) {
                return Collections.emptyList(); // Prefix does not exist
            }
            current = nextNode;
        }

        // Step 2: DFS traversal to gather matching suggestions
        List<String> results = new ArrayList<>();
        collectAllWords(current, results, maxResults);
        return results;
    }

    private void collectAllWords(TrieNode node, List<String> results, int maxResults) {
        if (results.size() >= maxResults) {
            return;
        }

        if (node.isEndOfWord() && node.getFullWord() != null) {
            results.add(node.getFullWord());
        }

        for (TrieNode child : node.getChildren().values()) {
            collectAllWords(child, results, maxResults);
            if (results.size() >= maxResults) {
                return;
            }
        }
    }
}
