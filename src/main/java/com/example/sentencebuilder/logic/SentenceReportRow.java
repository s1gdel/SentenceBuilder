package com.example.sentencebuilder.logic;

import java.time.LocalDateTime;

/**
 * One row of the sentence-history report, including how often the same text was generated.
 * Written by Merit Bhusal (NetID: mxb220125) for CS4485.0W1 Senior Design,
 * Fall 2026, Team 25, Sentence Builder, starting December 3, 2026.
 *
 * @param text sentence text
 * @param method name of the algorithm that produced it
 * @param generatedAt when it was generated; may be null if unknown
 * @param timesGenerated how many times this exact text appears in the history; above 1 is a duplicate
 */
public record SentenceReportRow(
        String text,
        String method,
        LocalDateTime generatedAt,
        int timesGenerated) {
}
