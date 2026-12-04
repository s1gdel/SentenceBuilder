package com.example.sentencebuilder.logic;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

/**
 * Controller between the UI and business logic (Low Coupling from JavaFX/DB).
 * Written by Subom Sigdel (NetID: sxs220473) for CS4485.0W1 Senior Design,
 * Fall 2026, Team 25, Sentence Builder, starting September 18, 2026.
 * AI-assisted draft; see docs/AI-Usage-Person2-Subom-Sigdel.md.
 *
 * <p>Persistence hooks (repository field, second constructor, and importFile)
 * added by Merit Bhusal (NetID: mxb220125) on
 * October 19, 2026.
 * All earlier code in this class is unchanged.
 */
public class ApplicationController {

    private final VocabularyRepository repository;
    private final Vocabulary vocabulary;
    private final SentenceGenerator sentenceGenerator;
    private final List<Sentence> generatedSentences;
    private final List<SentenceHistoryEntry> sessionHistory = new ArrayList<>();

    /**
     * Creates the controller with default business-logic collaborators and no
     * storage, so everything stays in memory (the current behavior).
     */
    public ApplicationController() {
        this(null);
    }

    /**
     * Creates the controller with default business-logic collaborators and a
     * storage contract that the data layer implements.
     *
     * @param repository where learned data is saved; null means memory only
     */
    public ApplicationController(VocabularyRepository repository) {
        this.repository = repository;
        Vocabulary loadedVocabulary = repository == null ? null : repository.loadVocabulary();
        this.vocabulary = loadedVocabulary == null ? new Vocabulary() : loadedVocabulary;
        this.sentenceGenerator = new SentenceGenerator();
        this.generatedSentences = new ArrayList<>();
    }

    /**
     * Learns words and counts from one line of imported text.
     *
     * @param line single line from a text file
     */
    public void learnFromLine(String line) {
        vocabulary.learnFromLine(line);
    }

    /**
     * Returns how many distinct words have been learned.
     *
     * @return vocabulary size
     */
    public int getKnownWordCount() {
        return vocabulary.getWordCount();
    }

    /**
     * Checks whether the shared vocabulary recognizes a typed word before
     * the autocomplete UI requests confirmation. This avoids exposing
     * direct database access to the UI.
     * AI prompt: Expose a read-only known-word check for autocomplete.
     *
     * @param wordText normalized or unnormalized word supplied by the user
     * @return true if the word is currently known
     */
    public boolean isKnownWord(String wordText) {
        return vocabulary.findWord(wordText) != null;
    }

    /**
     * Adds a confirmed unfamiliar word, including the first word in the editor.
     * No artificial follower relationship is created without a previous word.
     * AI prompt: Save a confirmed standalone word without creating a fake
     * previous-word relationship.
     *
     * @param wordText word approved by the user in the auto-complete dialog
     */
    public void addUserWord(String wordText) {
        vocabulary.addUserWord(wordText);
        if (repository != null) {
            repository.saveVocabulary(vocabulary);
        }
    }

    /**
     * Starts sentence generation for the UI layer using weighted random selection.
     *
     * @param startWordText word selected by the user
     * @return generated sentence
     */
    public Sentence generateSentence(String startWordText) {
        Sentence generated = sentenceGenerator.generateFromStartWord(vocabulary, startWordText);
        return rememberGenerated(generated, GenerationMethod.WEIGHTED_RANDOM);
    }

    /**
     * Generates a sentence with a caller-defined maximum length.
     *
     * @param startWordText word selected by the user
     * @param maxWords maximum number of words, including the start word
     * @return generated sentence
     */
    public Sentence generateSentence(String startWordText, int maxWords) {
        return generateSentence(startWordText, maxWords, GenerationMethod.WEIGHTED_RANDOM);
    }

    /**
     * Generates a sentence using an explicit algorithm and length limit.
     *
     * @param startWordText word selected by the user
     * @param maxWords maximum number of words, including the start word
     * @param method generation algorithm to apply
     * @return generated sentence
     */
    public Sentence generateSentence(String startWordText, int maxWords, GenerationMethod method) {
        Sentence generated = sentenceGenerator.generateFromStartWord(
                vocabulary,
                startWordText,
                maxWords,
                method);
        return rememberGenerated(generated, method);
    }

    /** Largest batch the UI may request at once. */
    public static final int MAX_BATCH_SIZE = 100;

    /**
     * Generates several sentences in one go. Every sentence is saved to the history like a
     * normal one. If no start word is given, each sentence starts from a different randomly
     * chosen known word, so the batch is not just one sentence repeated.
     *
     * AI assistance: Added batch sentence generation with support for a specified
     * starting word or randomly selected starting words.
     *
     * @param startWordText start word for every sentence, or blank to pick random known words
     * @param count how many sentences to generate, from 1 to {@link #MAX_BATCH_SIZE}
     * @param maxWords maximum number of words in each sentence
     * @param method generation algorithm to apply
     * @return the generated sentences, in the order they were made
     * @throws IllegalArgumentException if count is out of range or there are no known words
     */
    public List<Sentence> generateBatch(
            String startWordText, int count, int maxWords, GenerationMethod method) {
        if (count < 1 || count > MAX_BATCH_SIZE) {
            throw new IllegalArgumentException("Batch size must be from 1 to " + MAX_BATCH_SIZE + ".");
        }
        boolean randomStart = startWordText == null || startWordText.isBlank();
        List<String> knownWords = new ArrayList<>(vocabulary.snapshotWords().keySet());
        if (randomStart && knownWords.isEmpty()) {
            throw new IllegalArgumentException("No words learned yet. Import a text file first.");
        }

        List<Sentence> batch = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String start = randomStart
                    ? knownWords.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(knownWords.size()))
                    : startWordText;
            batch.add(generateSentence(start, maxWords, method));
        }
        return batch;
    }

    /**
     * Adds a whole batch of generated sentences to the learned vocabulary with a single save.
     *
     *
     * @param sentences sentences to learn from
     */
    public void learnFromSentences(List<Sentence> sentences) {
        Objects.requireNonNull(sentences, "sentences");
        for (Sentence sentence : sentences) {
            vocabulary.learnFromSentence(sentence);
        }
        if (repository != null && !sentences.isEmpty()) {
            repository.saveVocabulary(vocabulary);
        }
    }

    /**
     * Returns ranked next-word suggestions after a completed previous word.
     *
     * @param previousWordText the finished word before the cursor
     * @param maxSuggestions maximum number of choices to return
     * @return ranked suggestions for the UI layer
     */
    public List<WordSuggestion> suggestNextWords(String previousWordText, int maxSuggestions) {
        return vocabulary.suggestNextWords(previousWordText, maxSuggestions);
    }

    /**
     * Adds a generated sentence back into the learned vocabulary.
     *
     * @param sentence sentence produced by generation or chosen by the user
     */
    public void learnFromSentence(Sentence sentence) {
        vocabulary.learnFromSentence(sentence);
        if (repository != null) {
            repository.saveVocabulary(vocabulary);
        }
    }

    /**
     * Returns generated sentences stored for duplicate checking later.
     *
     * @return unmodifiable history of generated sentences
     */
    public List<Sentence> getGeneratedSentences() {
        return Collections.unmodifiableList(generatedSentences);
    }

    /** Longest word the database column can hold. */
    private static final int MAX_WORD_LENGTH = 100;

    /**
     * Looks up one word with its counts and the words that follow it.
     *
     *
     * @param wordText word to look up
     * @return its details, or null if the word is not known
     */
    public WordDetails getWordDetails(String wordText) {
        Word word = vocabulary.findWord(wordText);
        if (word == null) {
            return null;
        }
        List<WordDetails.Follower> followers = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : vocabulary.getFollowers(word.getText()).entrySet()) {
            followers.add(new WordDetails.Follower(entry.getKey(), entry.getValue()));
        }
        followers.sort(Comparator.comparingInt(WordDetails.Follower::count).reversed()
                .thenComparing(WordDetails.Follower::text));
        return new WordDetails(
                word.getText(),
                word.getOccurrenceCount(),
                word.getSentenceStartCount(),
                word.getSentenceEndCount(),
                followers);
    }

    /**
     * Edits one word's text and counts, in memory and in storage. The storage change is
     * made first, so a database failure leaves the in-memory vocabulary unchanged.
     *
     * AI assistance: Added word-editing logic with validation and synchronized
     * updates to the in-memory vocabulary and database.
     *
     * @param oldText current text of the word
     * @param newText new text; use the same text to change only the counts
     * @param occurrences new occurrence count
     * @param sentenceStarts new sentence-start count
     * @param sentenceEnds new sentence-end count
     * @throws IllegalArgumentException if the edit is not allowed (message is safe to show)
     */
    public void updateWord(
            String oldText, String newText, long occurrences, long sentenceStarts, long sentenceEnds) {
        String oldKey = Word.normalize(oldText);
        String newKey = Word.normalize(newText);
        if (newKey.isEmpty()) {
            throw new IllegalArgumentException("The word cannot be empty.");
        }
        if (newKey.length() > MAX_WORD_LENGTH) {
            throw new IllegalArgumentException("A word can be at most " + MAX_WORD_LENGTH + " characters.");
        }
        if (newKey.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("A word cannot contain spaces.");
        }
        if (occurrences < 0 || sentenceStarts < 0 || sentenceEnds < 0) {
            throw new IllegalArgumentException("Counts cannot be negative.");
        }
        if (sentenceStarts > occurrences || sentenceEnds > occurrences) {
            throw new IllegalArgumentException(
                    "Starts and ends cannot be larger than the number of times the word was seen.");
        }
        if (vocabulary.findWord(oldKey) == null) {
            throw new IllegalArgumentException("\"" + oldKey + "\" is not a known word.");
        }
        if (!oldKey.equals(newKey) && vocabulary.findWord(newKey) != null) {
            throw new IllegalArgumentException("\"" + newKey + "\" already exists.");
        }

        if (repository != null) {
            repository.updateWord(oldKey, newKey, occurrences, sentenceStarts, sentenceEnds);
        }
        vocabulary.editWord(oldKey, newKey, occurrences, sentenceStarts, sentenceEnds);
    }

    /**
     * Deletes a word and every follower link that uses it, in storage and in memory.
     *
     * AI assistance: Added word deletion that removes associated follower
     * relationships and keeps the database and in-memory vocabulary consistent.
     *
     * @param wordText word to delete
     * @return true if the word existed
     */
    public boolean deleteWord(String wordText) {
        if (vocabulary.findWord(wordText) == null) {
            return false;
        }
        String key = Word.normalize(wordText);
        if (repository != null) {
            repository.deleteWord(key);
        }
        return vocabulary.removeWord(key);
    }

    /**
     * Builds the word report: every learned word with its statistics, in alphabetical order.
     * The UI may re-sort or filter the rows; this is the normal order.
     *
     *
     * @return one row per known word, sorted A to Z
     */
    public List<WordReportRow> getWordReport() {
        List<WordReportRow> rows = new ArrayList<>();
        for (Word word : vocabulary.snapshotWords().values()) {
            rows.add(new WordReportRow(
                    word.getText(),
                    word.getOccurrenceCount(),
                    word.getSentenceStartCount(),
                    word.getSentenceEndCount(),
                    vocabulary.getFollowers(word.getText()).size()));
        }
        rows.sort(Comparator.comparing(WordReportRow::text));
        return rows;
    }

    /**
     * Builds the sentence-history report, newest first, counting how many times each exact
     * sentence was generated so duplicates stand out. With a repository this includes
     * sentences from earlier sessions; without one it covers only the current session.
     *
     *
     * @return one row per generated sentence
     */
    public List<SentenceReportRow> getSentenceReport() {
        List<SentenceHistoryEntry> history;
        if (repository == null) {
            history = new ArrayList<>(sessionHistory);
            Collections.reverse(history);
        } else {
            history = repository.loadGeneratedSentences();
        }

        Map<String, Integer> timesByText = new HashMap<>();
        for (SentenceHistoryEntry entry : history) {
            timesByText.merge(entry.text(), 1, Integer::sum);
        }

        List<SentenceReportRow> rows = new ArrayList<>();
        for (SentenceHistoryEntry entry : history) {
            rows.add(new SentenceReportRow(
                    entry.text(),
                    entry.method(),
                    entry.generatedAt(),
                    timesByText.get(entry.text())));
        }
        return rows;
    }

    /**
     * Imports one text file into the application's shared vocabulary.
     * When a repository implementation is available, the same operation also
     * saves the updated vocabulary and records the imported-file metadata.
     *
     * @param source text file chosen by the user
     * @param cancelled callback that reports whether the user cancelled
     * @param progress callback receiving completed lines and total lines
     * @return summary of the completed import
     * @throws IOException if the file cannot be read
     */
    public ImportSummary importFile(
            Path source,
            BooleanSupplier cancelled,
            BiConsumer<Long, Long> progress) throws IOException {

        Objects.requireNonNull(source, "source");
        String validationMessage = ImportFileValidator.validate(source);
        if (!validationMessage.isEmpty()) {
            throw new IllegalArgumentException(validationMessage);
        }

        TextFileAnalyzer analyzer = new TextFileAnalyzer();
        Vocabulary stagedVocabulary = new Vocabulary();
        ImportSummary summary = analyzer.analyze(
                source,
                stagedVocabulary,
                cancelled,
                progress);

        // Contribution (October 23, 2026): Jinesh Patel (NetID: JAP220022) added staged importing.
        // Vocabulary changes remain isolated until the full import succeeds,
        // preventing cancelled imports from leaking partial data to other tabs.
        // AI prompt: Stage imported words and merge only after success so
        // cancelling a background import does not change shared vocabulary.
        vocabulary.mergeFrom(stagedVocabulary);

        if (repository != null) {
            repository.saveVocabulary(vocabulary);
            repository.recordImportedFile(summary);
        }

        return summary;
    }

    /**
     * Records that the user picked or typed a word after a completed word in
     * autocomplete. Both words must already be known; use
     * {@link #recordApprovedSuggestionChoice(String, String)} only after explicit
     * user approval to add an unfamiliar word.
     *
     * AI assistance: Improved autocomplete persistence so selecting a suggestion
     * updates only the affected word and follower data instead of saving the
     * entire vocabulary each time.
     *
     * @param previousWordText completed word before the cursor
     * @param chosenWordText word the user chose or typed next
     */
    public void recordSuggestionChoice(String previousWordText, String chosenWordText) {
        if (!isKnownWord(previousWordText) || !isKnownWord(chosenWordText)) {
            throw new IllegalArgumentException(
                    "Suggestion choices may only record words already in the vocabulary.");
        }
        vocabulary.recordUserChoice(previousWordText, chosenWordText);
        if (repository != null) {
            // The repository updates its own counts for this one choice, so the whole
            // vocabulary does not need to be saved again after every typed word.
            repository.recordUserChoice(previousWordText, chosenWordText);
        }
    }

    /**
     * Records a suggestion after the user explicitly approved adding an unknown
     * word. This is the only autocomplete path that may introduce new text.
     *
     * @param previousWordText completed word before the cursor
     * @param chosenWordText word explicitly approved by the user
     */
    public void recordApprovedSuggestionChoice(
            String previousWordText, String chosenWordText) {
        if (!isKnownWord(previousWordText)) {
            throw new IllegalArgumentException(
                    "The previous suggestion word must already be known.");
        }
        if (!isKnownWord(chosenWordText)) {
            addUserWord(chosenWordText);
        }
        recordSuggestionChoice(previousWordText, chosenWordText);
    }

    /**
     * Stores a generated sentence so reports can look for duplicates.
     *
     * @param sentence newly generated sentence
     * @return the same sentence for the UI layer
     */
    private Sentence rememberGenerated(Sentence sentence, GenerationMethod method) {
        Objects.requireNonNull(sentence, "sentence");
        Objects.requireNonNull(method, "method");
        generatedSentences.add(sentence);
        sessionHistory.add(new SentenceHistoryEntry(
                sentence.asText(), method.name(), LocalDateTime.now()));
        if (repository != null) {
            repository.saveGeneratedSentence(sentence, method);
        }
        return sentence;
    }
}
