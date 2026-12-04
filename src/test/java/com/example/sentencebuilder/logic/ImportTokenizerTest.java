package com.example.sentencebuilder.logic;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Tests that the tokenizer drops dash and underscore junk without changing normal text.
 * Written by Merit Bhusal (NetID: mxb220125) for CS4485.0W1 Senior Design,
 * Fall 2026, Team 25, Sentence Builder, starting Nov 23, 2026.
 * AI prompt: Check that the tokenizer correctly handles dashes, underscores, and other symbols in sentences.
 */
class ImportTokenizerTest {

    /** Verifies symbol-only tokens are no longer treated as words. */
    @Test
    void symbolOnlyTokensAreDropped() {
        assertEquals(List.of("he", "left", "she", "stayed"),
                ImportTokenizer.tokenizeLine("he left -- she stayed _ ***"));
        assertTrue(ImportTokenizer.tokenizeLine("-- _ ... ***").isEmpty());
    }

    /** Verifies dashes written between words split them into two words. */
    @Test
    void dashesBetweenWordsSplitThem() {
        assertEquals(List.of("yes", "no"), ImportTokenizer.tokenizeLine("yes--no"));
        assertEquals(List.of("yes", "no"), ImportTokenizer.tokenizeLine("yes—no"));
    }

    /** Verifies underscores and asterisks around a word are removed, but inside stay. */
    @Test
    void edgeUnderscoresAreStrippedButInnerOnesStay() {
        assertEquals(List.of("word", "snake_case", "bold"),
                ImportTokenizer.tokenizeLine("_word_ snake_case **bold**"));
    }

    /** Verifies curly quotes no longer create look-alike words. */
    @Test
    void curlyQuotesAreStripped() {
        assertEquals(List.of("hello", "world"),
                ImportTokenizer.tokenizeLine("“hello” ‘world’"));
    }

    /** Verifies ordinary text, apostrophes, and hyphenated words are unchanged. */
    @Test
    void normalTextIsUnchanged() {
        assertEquals(List.of("don't", "stop", "well-known", "facts", "in", "2026"),
                ImportTokenizer.tokenizeLine("Don't stop, well-known facts in 2026."));
    }

    /** Verifies sentence ends are still found, including after a dash split. */
    @Test
    void sentenceEndsStillWork() {
        List<ImportTokenizer.SentenceToken> tokens =
                ImportTokenizer.tokenizeWithBoundaries("Wait -- really? Mr. Smith left.");

        assertEquals(List.of("wait", "really", "mr", "smith", "left"),
                tokens.stream().map(ImportTokenizer.SentenceToken::text).toList());
        assertEquals(List.of(false, true, false, false, true),
                tokens.stream().map(ImportTokenizer.SentenceToken::endsSentence).toList());
    }
}
