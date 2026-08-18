package com.hiretrack.service;

import com.hiretrack.dsa.PrefixTrie;
import com.hiretrack.repository.CompanyRepository;
import com.hiretrack.repository.InterviewQuestionRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchAutocompleteService {

    private final CompanyRepository companyRepository;
    private final InterviewQuestionRepository interviewQuestionRepository;

    private final PrefixTrie companyTrie = new PrefixTrie();
    private final PrefixTrie topicTrie = new PrefixTrie();

    @PostConstruct
    public void preloadTrieData() {
        // Preload default DSA topics
        List<String> defaultTopics = List.of(
                "Dynamic Programming", "Graphs", "Binary Search Trees", "Interval Scheduling",
                "Sliding Window", "Trie", "Two Pointers", "Greedy", "Heaps", "System Design",
                "SQL Indexing", "Concurrency & Multithreading", "Operating Systems Paging"
        );
        defaultTopics.forEach(topicTrie::insert);

        // Preload existing companies from DB
        companyRepository.findAll().forEach(company -> companyTrie.insert(company.getName()));

        // Preload question topics from DB
        interviewQuestionRepository.findAll().forEach(q -> topicTrie.insert(q.getTopic()));
    }

    public void registerCompany(String companyName) {
        companyTrie.insert(companyName);
    }

    public void registerTopic(String topic) {
        topicTrie.insert(topic);
    }

    public List<String> autocompleteCompany(String prefix, int limit) {
        return companyTrie.searchPrefix(prefix, limit > 0 ? limit : 5);
    }

    public List<String> autocompleteTopic(String prefix, int limit) {
        return topicTrie.searchPrefix(prefix, limit > 0 ? limit : 5);
    }
}
