package com.example.sentencebuilder.logic;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Tests batch sentence generation and adding a batch back into the vocabulary.
 * Written by Merit Bhusal (NetID: mxb220125) for CS4485.0W1 Senior Design,
 * Fall 2026, Team 25, Sentence Builder, starting Nov 23, 2026.
 * AI prompt: Create unit tests for batch sentence generation and
 * verify that generated sentences are correctly added to the vocabulary.
 */
class BatchGenerationTest {

    private static ApplicationController learnedController() {
        ApplicationController controller = new ApplicationController();
        controller.learnFromLine("the cat sat on the mat. the dog ran home.");
        return controller;
    }

    /** Verifies the batch has the requested size and every sentence is remembered. */
    @Test
    void batchHasRequestedSizeAndIsRecorded() {
        ApplicationController controller = learnedController();

        List<Sentence> batch = controller.generateBatch("the", 7, 8, GenerationMethod.WEIGHTED_RANDOM);

        assertEquals(7, batch.size());
        assertEquals(7, controller.getGeneratedSentences().size());
    }

    /** Verifies an empty start word picks random known words instead of failing. */
    @Test
    void blankStartWordUsesRandomKnownWords() {
        ApplicationController controller = learnedController();

        List<Sentence> batch = controller.generateBatch("  ", 20, 8, GenerationMethod.MOST_COMMON);

        assertEquals(20, batch.size());
        assertTrue(batch.stream().noneMatch(sentence -> sentence.asText().isBlank()));
    }

    /** Verifies bad sizes and an empty vocabulary are rejected with a clear error. */
    @Test
    void invalidRequestsAreRejected() {
        ApplicationController controller = learnedController();

        assertThrows(IllegalArgumentException.class,
                () -> controller.generateBatch("the", 0, 8, GenerationMethod.MOST_COMMON));
        assertThrows(IllegalArgumentException.class,
                () -> controller.generateBatch("the", ApplicationController.MAX_BATCH_SIZE + 1, 8,
                        GenerationMethod.MOST_COMMON));
        assertThrows(IllegalArgumentException.class,
                () -> new ApplicationController().generateBatch("", 5, 8, GenerationMethod.MOST_COMMON));
    }

    /** Verifies adding a batch teaches the vocabulary the batch's word order. */
    @Test
    void addingBatchToVocabularyTeachesNewWordPairs() {
        ApplicationController controller = learnedController();
        Sentence extra = new Sentence(List.of(new Word("the"), new Word("zebra")));

        assertEquals(0, controller.suggestNextWords("the", 10).stream()
                .filter(suggestion -> suggestion.wordText().equals("zebra")).count());

        controller.learnFromSentences(List.of(extra));

        assertEquals(1, controller.suggestNextWords("the", 10).stream()
                .filter(suggestion -> suggestion.wordText().equals("zebra")).count());
    }
}
