package com.example.sentencebuilder.logic;

import java.util.List;

/**
 * Everything the Words screen shows about one word.
 * Written by Merit Bhusal (NetID: mxb220125) and Lance Miller (NetID: LCM230001) for CS4485.0W1 Senior Design,
 * Fall 2026, Team 25, Sentence Builder, starting December 3, 2026.
 *
 * @param text normalized word text
 * @param occurrenceCount how many times the word has been seen
 * @param sentenceStartCount how many times it started a sentence
 * @param sentenceEndCount how many times it ended a sentence
 * @param followers words that have followed it, most frequent first
 */
public record WordDetails(
        String text,
        long occurrenceCount,
        long sentenceStartCount,
        long sentenceEndCount,
        List<Follower> followers) {

    /**
     * One word that has followed the described word.
     *
     * @param text follower text
     * @param count how many times it followed
     */
    public record Follower(String text, int count) {
    }
}
