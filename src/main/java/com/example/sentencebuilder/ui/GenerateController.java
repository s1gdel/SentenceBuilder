package com.example.sentencebuilder.ui;

import com.example.sentencebuilder.logic.ApplicationController;
import com.example.sentencebuilder.logic.GenerationMethod;
import com.example.sentencebuilder.logic.Sentence;
import com.example.sentencebuilder.logic.StorageException;

import java.util.ArrayList;
import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

/**
 * Handles events for the sentence-generation screen.
 * Written by Merit Bhusal (NetID: mxb220125) for CS4485.0W1 Senior Design,
 * Fall 2026, Team 25, Sentence Builder, starting October 26, 2026.
 *
 * <p>This class only reads input and shows results. Every decision about how a
 * sentence is built is delegated to ApplicationController in the logic layer.
 */
public class GenerateController {

    @FXML
    private Label vocabularyLabel;

    @FXML
    private TextField startWordField;

    @FXML
    private ComboBox<GenerationMethod> methodChoice;

    @FXML
    private Spinner<Integer> maxWordsSpinner;

    @FXML
    private Button generateButton;

    @FXML
    private Label messageLabel;

    @FXML
    private Label resultLabel;

    @FXML
    private ListView<String> historyList;

    @FXML
    private Spinner<Integer> batchSizeSpinner;

    @FXML
    private Button batchButton;

    @FXML
    private Button addBatchButton;

    @FXML
    private Label batchLabel;

    @FXML
    private ListView<String> batchList;

    /** Sentences from the latest batch, kept so they can be added to the vocabulary. */
    private List<Sentence> latestBatch = new ArrayList<>();

    private ApplicationController applicationController;

    /**
     * Receives the business-logic controller from the application startup code.
     *
     * @param applicationController controller this screen calls to generate sentences
     */
    public void setApplicationController(ApplicationController applicationController) {
        this.applicationController = applicationController;
        refresh();
    }

    /**
     * Fills the algorithm drop-down and sets the starting screen text.
     */
    @FXML
    public void initialize() {
        methodChoice.getItems().setAll(GenerationMethod.values());
        methodChoice.getSelectionModel().selectFirst();
        methodChoice.setConverter(new StringConverter<>() {
            @Override
            public String toString(GenerationMethod method) {
                if (method == null) {
                    return "";
                }
                return method == GenerationMethod.MOST_COMMON ? "Most common" : "Weighted random";
            }

            @Override
            public GenerationMethod fromString(String text) {
                return null;
            }
        });

        messageLabel.setText("");
        resultLabel.setText("");
        refresh();
    }

    /**
     * Updates the vocabulary size shown at the top. Called when the tab is opened,
     * because a file may have been imported since the last visit.
     */
    public void refresh() {
        if (applicationController == null) {
            vocabularyLabel.setText("Application services are unavailable.");
            setGenerationControlsDisabled(true);
            return;
        }

        int wordCount = applicationController.getKnownWordCount();
        boolean noVocabulary = wordCount == 0;
        vocabularyLabel.setText(noVocabulary
                ? "No words learned yet. Import a text file on the Import tab first."
                : "Known words: " + String.format("%,d", wordCount));
        setGenerationControlsDisabled(noVocabulary);
    }

    /**
     * Disables generation controls until the application has usable vocabulary.
     * Contribution (October 30, 2026): Jinesh Patel (NetID: JAP220022) added this UI guard
     * without changing the team's sentence-generation algorithms.
     * AI prompt: Disable generation controls until imported vocabulary exists.
     *
     * @param disabled true when sentence generation should not be available
     */
    private void setGenerationControlsDisabled(boolean disabled) {
        startWordField.setDisable(disabled);
        methodChoice.setDisable(disabled);
        maxWordsSpinner.setDisable(disabled);
        generateButton.setDisable(disabled);
        batchSizeSpinner.setDisable(disabled);
        batchButton.setDisable(disabled);
    }

    /**
     * Generates one sentence from the start word, method, and length the user chose.
     */
    @FXML
    protected void onGenerate() {
        if (applicationController == null) {
            messageLabel.setText("Application services are unavailable.");
            return;
        }

        String startWord = startWordField.getText().trim();
        if (startWord.isEmpty()) {
            messageLabel.setText("Type a start word first.");
            return;
        }
        if (applicationController.getKnownWordCount() == 0) {
            messageLabel.setText("Import a text file on the Import tab before generating.");
            return;
        }

        try {
            maxWordsSpinner.commitValue();
            int maxWords = maxWordsSpinner.getValue();
            GenerationMethod method = methodChoice.getValue();

            Sentence sentence = applicationController.generateSentence(startWord, maxWords, method);
            String text = sentence.asText();

            long timesSeen = applicationController.getGeneratedSentences().stream()
                    .filter(earlier -> earlier.asText().equals(text))
                    .count();

            resultLabel.setText(text);
            messageLabel.setText(timesSeen > 1
                    ? "This exact sentence has been generated before."
                    : "");
            historyList.getItems().add(0, text + "   [" + methodChoice.getConverter().toString(method) + "]");
        } catch (IllegalArgumentException exception) {
            resultLabel.setText("");
            messageLabel.setText(exception.getMessage());
        } catch (StorageException exception) {
            messageLabel.setText("The sentence was generated but could not be saved. "
                    + exception.getMessage());
        }
    }

    /**
     * Generates a batch of sentences. The start word is optional here: when it is empty,
     * the logic layer starts each sentence from a random known word.
     */
    @FXML
    protected void onGenerateBatch() {
        if (applicationController == null) {
            messageLabel.setText("Application services are unavailable.");
            return;
        }

        try {
            maxWordsSpinner.commitValue();
            batchSizeSpinner.commitValue();
            GenerationMethod method = methodChoice.getValue();

            List<Sentence> batch = applicationController.generateBatch(
                    startWordField.getText().trim(),
                    batchSizeSpinner.getValue(),
                    maxWordsSpinner.getValue(),
                    method);
            showBatch(batch);
            messageLabel.setText("");
        } catch (IllegalArgumentException exception) {
            messageLabel.setText(exception.getMessage());
        } catch (StorageException exception) {
            messageLabel.setText("The batch was generated but could not be fully saved. "
                    + exception.getMessage());
        }
    }

    /**
     * Adds the latest batch to the learned vocabulary so later sentences can use it.
     */
    @FXML
    protected void onAddBatch() {
        if (applicationController == null || latestBatch.isEmpty()) {
            return;
        }

        try {
            applicationController.learnFromSentences(latestBatch);
            messageLabel.setText("Added " + latestBatch.size() + " sentences to the vocabulary.");
            addBatchButton.setDisable(true);
            refresh();
        } catch (StorageException exception) {
            messageLabel.setText("Could not save the vocabulary. " + exception.getMessage());
        }
    }

    private void showBatch(List<Sentence> batch) {
        latestBatch = new ArrayList<>(batch);
        batchList.getItems().clear();
        for (Sentence sentence : batch) {
            batchList.getItems().add(sentence.asText());
        }
        batchLabel.setText("Latest batch (" + batch.size() + ")");
        addBatchButton.setDisable(batch.isEmpty());
    }
}
