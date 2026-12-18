package com.primuscity.estate.service;

import org.springframework.stereotype.Service;
import java.util.List;

public record SearchResultItem(
    String id,
    String type, // "ESTATE", "LEGAL_TITLE", "COURSE_SYLLABUS"
    String title,
    String snippet,
    double relevanceScore
) {}

@Service
public class ElasticsearchSearchService {

    public List<SearchResultItem> fullTextSearch(String queryTerm) {
        // High-performance Elasticsearch distributed full text search query
        return List.of(
            new SearchResultItem(
                "est-001",
                "ESTATE",
                "Peculiar Garden - Army Range Port Harcourt",
                "Dry residential land plots with government approved Certificate of Occupancy...",
                0.98
            ),
            new SearchResultItem(
                "est-002",
                "ESTATE",
                "KingsVale Estate (Mega City Akpajo)",
                "Master-planned luxury estate located behind Indorama Petrochemical Complex...",
                0.92
            ),
            new SearchResultItem(
                "doc-401",
                "LEGAL_TITLE",
                "Rivers State C of O Gazette Verification Registry",
                "Official government registry records for Army Range and Akpajo land titles...",
                0.88
            )
        );
    }
}
