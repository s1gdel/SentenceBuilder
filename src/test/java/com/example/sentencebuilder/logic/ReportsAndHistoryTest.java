package com.example.sentencebuilder.logic;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Tests the word report, the sentence-history report, and that typing in
 * autocomplete no longer re-saves the whole vocabulary.
 * Written by Merit Bhusal (NetID: mxb220125) for CS4485.0W1 Senior Design,
 * Fall 2026, Team 25, Sentence Builder, starting Nov 23, 2026.
 * AI prompt: check that the word report and sentence history report are generated correctly, and that autocomplete choices do not trigger a full vocabulary save.
 */
class ReportsAndHistoryTest {

    /** Stand-in storage that records calls instead of using a database. */
    private static final class FakeRepository implements VocabularyRepository {
        int vocabularySaves;
        int choiceCalls;
        final List<SentenceHistoryEntry> history = new ArrayList<>();

        @Override public void saveVocabulary(Vocabulary vocabulary) { vocabularySaves++; }
        @Override public Vocabulary loadVocabulary() { return new Vocabulary(); }
        @Override public long recordImportedFile(ImportSummary summary) { return 1; }
        @Override public void saveGeneratedSentence(Sentence sentence, GenerationMethod method) { }
        @Override public void recordUserChoice(String previousWordText, String chosenWordText) { choiceCalls++; }
        @Override public List<SentenceHistoryEntry> loadGeneratedSentences() { return history; }
        @Override public void updateWord(String o, String n, long a, long b, long c) { }
        @Override public void deleteWord(String wordText) { }
    }

    /** Verifies counts, sorting order, and follower totals in the word report. */
    @Test
    void wordReportListsEveryWordAlphabeticallyWithCounts() {
        ApplicationController controller = new ApplicationController();
        controller.learnFromLine("the cat sat. the dog sat.");

        List<WordReportRow> rows = controller.getWordReport();

        assertEquals(List.of("cat", "dog", "sat", "the"), rows.stream().map(WordReportRow::text).toList());
        WordReportRow the = rows.get(3);
        assertEquals(2, the.occurrenceCount());
        assertEquals(2, the.sentenceStartCount());
        assertEquals(2, the.distinctFollowers());
        assertEquals(2, rows.get(2).sentenceEndCount());
    }

    /** Verifies repeated sentences are flagged with how many times they appear. */
    @Test
    void sentenceReportCountsDuplicates() {
        FakeRepository repository = new FakeRepository();
        LocalDateTime now = LocalDateTime.of(2026, 12, 3, 12, 0);
        repository.history.add(new SentenceHistoryEntry("the cat sat", "WEIGHTED_RANDOM", now));
        repository.history.add(new SentenceHistoryEntry("the dog sat", "WEIGHTED_RANDOM", now));
        repository.history.add(new SentenceHistoryEntry("the cat sat", "MOST_COMMON", now));
        ApplicationController controller = new ApplicationController(repository);

        List<SentenceReportRow> rows = controller.getSentenceReport();

        assertEquals(3, rows.size());
        assertEquals(2, rows.get(0).timesGenerated());
        assertEquals(1, rows.get(1).timesGenerated());
        assertEquals(2, rows.get(2).timesGenerated());
    }

    /** Verifies the memory-only controller still reports sentences from this session. */
    @Test
    void sentenceReportWorksWithoutStorage() {
        ApplicationController controller = new ApplicationController();
        controller.learnFromLine("the cat sat.");

        controller.generateSentence("the");
        controller.generateSentence("the");

        List<SentenceReportRow> rows = controller.getSentenceReport();
        assertEquals(2, rows.size());
        assertTrue(rows.stream().allMatch(row -> row.timesGenerated() == 2));
    }

    /** Verifies one autocomplete choice makes one small write, not a full save. */
    @Test
    void autocompleteChoiceDoesNotSaveWholeVocabulary() {
        FakeRepository repository = new FakeRepository();
        ApplicationController controller = new ApplicationController(repository);
        controller.learnFromLine("the cat sat.");

        controller.recordSuggestionChoice("the", "cat");

        assertEquals(1, repository.choiceCalls);
        assertEquals(0, repository.vocabularySaves);
    }
}
