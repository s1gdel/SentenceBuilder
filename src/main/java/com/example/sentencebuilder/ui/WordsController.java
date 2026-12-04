package com.example.sentencebuilder.ui;

import java.util.Locale;
import java.util.Optional;

import com.example.sentencebuilder.logic.ApplicationController;
import com.example.sentencebuilder.logic.StorageException;
import com.example.sentencebuilder.logic.WordDetails;
import com.example.sentencebuilder.logic.WordReportRow;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Lets the user look at one word, change its text or counts, or delete it.
 * Written by Merit Bhusal (NetID: mxb220125) for CS4485.0W1 Senior Design,
 * Fall 2026, Team 25, Sentence Builder, starting December 3, 2026.
 *
 * <p>This screen only reads input and shows results. The rules for what edits are
 * allowed live in ApplicationController, and the database is never touched here.
 *
 * AI prompt: Review my code for the word-management interface for viewing, editing,
 * and deleting vocabulary entries. Let me Know if the interface correctly reflects the
 *  underlying data and handles user actions appropriately.
 */
public class WordsController {

    @FXML private TextField filterField;
    @FXML private ListView<String> wordList;
    @FXML private Label countLabel;
    @FXML private VBox detailBox;
    @FXML private TextField textField;
    @FXML private TextField occurrenceField;
    @FXML private TextField startField;
    @FXML private TextField endField;
    @FXML private Button saveButton;
    @FXML private Button deleteButton;
    @FXML private Label messageLabel;
    @FXML private TableView<WordDetails.Follower> followerTable;
    @FXML private TableColumn<WordDetails.Follower, String> followerWordColumn;
    @FXML private TableColumn<WordDetails.Follower, Integer> followerCountColumn;

    private final ObservableList<String> allWords = FXCollections.observableArrayList();
    private FilteredList<String> filteredWords;
    private ApplicationController applicationController;

    /** The word currently loaded into the edit fields, or null when none is selected. */
    private String selectedWord;

    /**
     * Connects the screen to the shared application controller and loads the word list.
     *
     * @param applicationController shared controller built by the application shell
     */
    public void setApplicationController(ApplicationController applicationController) {
        this.applicationController = applicationController;
        refresh();
    }

    /** Reloads the word list, keeping the selected word when it still exists. */
    public void refresh() {
        if (applicationController == null) {
            return;
        }
        String keep = selectedWord;
        allWords.setAll(applicationController.getWordReport().stream()
                .map(WordReportRow::text)
                .toList());
        updateCount();
        if (keep != null && allWords.contains(keep)) {
            wordList.getSelectionModel().select(keep);
        } else {
            clearDetails();
        }
    }

    @FXML
    private void initialize() {
        followerWordColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().text()));
        followerCountColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().count()));

        filteredWords = new FilteredList<>(allWords, word -> true);
        wordList.setItems(filteredWords);
        filterField.textProperty().addListener((observable, oldText, newText) -> {
            String needle = newText == null ? "" : newText.trim().toLowerCase(Locale.ROOT);
            filteredWords.setPredicate(word -> needle.isEmpty() || word.contains(needle));
            updateCount();
        });

        wordList.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldWord, newWord) -> {
                    if (newWord != null) {
                        showDetails(newWord);
                    }
                });
        clearDetails();
    }

    @FXML
    private void onSave() {
        if (applicationController == null || selectedWord == null) {
            return;
        }

        try {
            long occurrences = parseCount(occurrenceField.getText(), "Times seen");
            long starts = parseCount(startField.getText(), "Starts sentence");
            long ends = parseCount(endField.getText(), "Ends sentence");
            String newText = textField.getText().trim().toLowerCase(Locale.ROOT);

            applicationController.updateWord(selectedWord, newText, occurrences, starts, ends);

            selectedWord = newText;
            refresh();
            wordList.getSelectionModel().select(newText);
            wordList.scrollTo(newText);
            messageLabel.setText("Saved.");
        } catch (IllegalArgumentException exception) {
            messageLabel.setText(exception.getMessage());
        } catch (StorageException exception) {
            messageLabel.setText("Could not save the change. " + exception.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        if (applicationController == null || selectedWord == null) {
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + selectedWord + "\" and every link to the words around it?",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Delete word");
        Optional<ButtonType> answer = confirm.showAndWait();
        if (answer.isEmpty() || answer.get() != ButtonType.OK) {
            return;
        }

        try {
            String deleted = selectedWord;
            applicationController.deleteWord(deleted);
            selectedWord = null;
            refresh();
            messageLabel.setText("Deleted \"" + deleted + "\".");
        } catch (StorageException exception) {
            messageLabel.setText("Could not delete the word. " + exception.getMessage());
        }
    }

    private void showDetails(String word) {
        WordDetails details = applicationController.getWordDetails(word);
        if (details == null) {
            clearDetails();
            return;
        }
        selectedWord = details.text();
        textField.setText(details.text());
        occurrenceField.setText(String.valueOf(details.occurrenceCount()));
        startField.setText(String.valueOf(details.sentenceStartCount()));
        endField.setText(String.valueOf(details.sentenceEndCount()));
        followerTable.getItems().setAll(details.followers());
        detailBox.setDisable(false);
        messageLabel.setText("");
    }

    private void clearDetails() {
        selectedWord = null;
        textField.clear();
        occurrenceField.clear();
        startField.clear();
        endField.clear();
        followerTable.getItems().clear();
        detailBox.setDisable(true);
    }

    private long parseCount(String text, String fieldName) {
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
    }

    private void updateCount() {
        countLabel.setText(filteredWords.size() + " of " + allWords.size() + " words");
    }
}
