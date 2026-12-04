package com.example.sentencebuilder.logic;

import java.time.LocalDateTime;

/**
 * One generated sentence as it was stored, before duplicates are counted.
 * Written by Merit Bhusal (NetID: mxb220125) for CS4485.0W1 Senior Design,
 * Fall 2026, Team 25, Sentence Builder, starting December 3, 2026.
 *
 * @param text sentence text
 * @param method name of the algorithm that produced it
 * @param generatedAt when it was generated; may be null if unknown
 */
public record SentenceHistoryEntry(String text, String method, LocalDateTime generatedAt) {
}
