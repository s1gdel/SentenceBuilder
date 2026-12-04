package com.example.sentencebuilder.logic;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Tests viewing, editing, and deleting a word through the application controller.
 * Written by Merit Bhusal (NetID: mxb220125) for CS4485.0W1 Senior Design,
 * Fall 2026, Team 25, Sentence Builder, starting Nov 23, 2026.
 * AI prompt: look at the application controller's word editing and deletion features, and verify that they work correctly, including handling of invalid edits and storage failures.
 */
class WordEditTest {

    /** Stand-in storage that records edits, and can be told to fail. */
    private static final class FakeRepository implements VocabularyRepository {
        final List<String> calls = new ArrayList<>();
        boolean failEdits;

        @Override public void saveVocabulary(Vocabulary vocabulary) { }
        @Override public Vocabulary loadVocabulary() { return new Vocabulary(); }
        @Override public long recordImportedFile(ImportSummary summary) { return 1; }
        @Override public void saveGeneratedSentence(Sentence sentence, GenerationMethod method) { }
        @Override public void recordUserChoice(String previousWordText, String chosenWordText) { }
        @Override public List<SentenceHistoryEntry> loadGeneratedSentences() { return List.of(); }

        @Override
        public void updateWord(String oldText, String newText, long occ, long start, long end) {
            if (failEdits) {
                throw new StorageException("database offline", null);
            }
            calls.add("update " + oldText + "->" + newText + " " + occ + "," + start + "," + end);
        }

        @Override
        public void deleteWord(String wordText) {
            if (failEdits) {
                throw new StorageException("database offline", null);
            }
            calls.add("delete " + wordText);
        }
    }

    private static ApplicationController learned() {
        ApplicationController controller = new ApplicationController();
        controller.learnFromLine("the cat sat. the dog sat.");
        return controller;
    }

    /** Verifies the details show counts and followers, most frequent first. */
    @Test
    void detailsShowCountsAndFollowers() {
        ApplicationController controller = learned();
        controller.learnFromLine("the cat ran.");

        WordDetails the = controller.getWordDetails("The");

        assertEquals("the", the.text());
        assertEquals(3, the.occurrenceCount());
        assertEquals("cat", the.followers().get(0).text());
        assertEquals(2, the.followers().get(0).count());
        assertNull(controller.getWordDetails("zebra"));
    }

    /** Verifies renaming keeps the word's followers and every link that points at it. */
    @Test
    void renameKeepsFollowerLinksWorking() {
        ApplicationController controller = learned();

        controller.updateWord("cat", "kitten", 1, 0, 0);

        assertNull(controller.getWordDetails("cat"));
        assertEquals(1, controller.getWordDetails("kitten").followers().size());
        assertTrue(controller.getWordDetails("the").followers().stream()
                .anyMatch(follower -> follower.text().equals("kitten")));
        assertTrue(controller.getWordDetails("the").followers().stream()
                .noneMatch(follower -> follower.text().equals("cat")));
    }

    /** Verifies changing only the counts works and is sent to storage. */
    @Test
    void countsCanBeChangedAndAreStored() {
        FakeRepository repository = new FakeRepository();
        ApplicationController controller = new ApplicationController(repository);
        controller.learnFromLine("the cat sat.");

        controller.updateWord("sat", "sat", 5, 1, 4);

        assertEquals(5, controller.getWordDetails("sat").occurrenceCount());
        assertEquals(List.of("update sat->sat 5,1,4"), repository.calls);
    }

    /** Verifies deleting removes the word and all links to it, here and in storage. */
    @Test
    void deleteRemovesWordAndLinks() {
        FakeRepository repository = new FakeRepository();
        ApplicationController controller = new ApplicationController(repository);
        controller.learnFromLine("the cat sat.");

        assertTrue(controller.deleteWord("cat"));

        assertNull(controller.getWordDetails("cat"));
        assertTrue(controller.getWordDetails("the").followers().isEmpty());
        assertEquals(List.of("delete cat"), repository.calls);
        assertEquals(false, controller.deleteWord("cat"));
    }

    /** Verifies unsafe edits are refused with a message and change nothing. */
    @Test
    void invalidEditsAreRefused() {
        FakeRepository repository = new FakeRepository();
        ApplicationController controller = new ApplicationController(repository);
        controller.learnFromLine("the cat sat.");

        assertThrows(IllegalArgumentException.class, () -> controller.updateWord("cat", "the", 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> controller.updateWord("cat", "  ", 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> controller.updateWord("cat", "two words", 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> controller.updateWord("cat", "cat", -1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> controller.updateWord("cat", "cat", 1, 2, 0));
        assertThrows(IllegalArgumentException.class, () -> controller.updateWord("zebra", "zebra2", 1, 0, 0));
        assertTrue(repository.calls.isEmpty());
        assertEquals(1, controller.getWordDetails("cat").occurrenceCount());
    }

    /** Verifies a storage failure leaves the in-memory words unchanged. */
    @Test
    void storageFailureLeavesVocabularyUnchanged() {
        FakeRepository repository = new FakeRepository();
        ApplicationController controller = new ApplicationController(repository);
        controller.learnFromLine("the cat sat.");
        repository.failEdits = true;

        assertThrows(StorageException.class, () -> controller.updateWord("cat", "kitten", 1, 0, 0));
        assertThrows(StorageException.class, () -> controller.deleteWord("cat"));

        assertEquals("cat", controller.getWordDetails("cat").text());
        assertNull(controller.getWordDetails("kitten"));
    }
}
