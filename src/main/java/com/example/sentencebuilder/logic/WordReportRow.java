package com.example.sentencebuilder.logic;

/**
 * One row of the word report: a word and the statistics learned about it.
 * Written by Merit Bhusal (NetID: mxb220125) for CS4485.0W1 Senior Design,
 * Fall 2026, Team 25, Sentence Builder, starting December 3, 2026.
 *
 * @param text normalized word text
 * @param occurrenceCount how many times the word has been seen
 * @param sentenceStartCount how many times it started a sentence
 * @param sentenceEndCount how many times it ended a sentence
 * @param distinctFollowers how many different words have followed it
 */
public record WordReportRow(
        String text,
        long occurrenceCount,
        long sentenceStartCount,
        long sentenceEndCount,
        int distinctFollowers) {
}
