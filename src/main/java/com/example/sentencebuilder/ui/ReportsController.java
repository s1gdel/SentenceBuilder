package com.example.sentencebuilder.ui;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.example.sentencebuilder.logic.ApplicationController;
import com.example.sentencebuilder.logic.SentenceReportRow;
import com.example.sentencebuilder.logic.WordReportRow;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Shows the word report and the sentence-history report.
 * Written by Merit Bhusal (NetID: mxb220125) for CS4485.0W1 Senior Design,
 * Fall 2026, Team 25, Sentence Builder, starting December 3, 2026.
 *
 * <p>This screen only displays rows handed to it by the ApplicationController.
 * It never touches the database.
 *
 * AI assistance: Reviewed and refined the reports interface, including
 * vocabulary statistics, sentence-history display, filtering, and sorting.
 */
public class ReportsController {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private TextField wordFilterField;
    @FXML private Label wordCountLabel;
    @FXML private TableView<WordReportRow> wordTable;
    @FXML private TableColumn<WordReportRow, String> wordColumn;
    @FXML private TableColumn<WordReportRow, Long> occurrenceColumn;
    @FXML private TableColumn<WordReportRow, Long> startColumn;
    @FXML private TableColumn<WordReportRow, Long> endColumn;
    @FXML private TableColumn<WordReportRow, Integer> followerColumn;

    @FXML private TextField sentenceFilterField;
    @FXML private CheckBox duplicatesOnlyCheck;
    @FXML private Label sentenceCountLabel;
    @FXML private TableView<SentenceReportRow> sentenceTable;
    @FXML private TableColumn<SentenceReportRow, String> sentenceColumn;
    @FXML private TableColumn<SentenceReportRow, String> methodColumn;
    @FXML private TableColumn<SentenceReportRow, String> timeColumn;
    @FXML private TableColumn<SentenceReportRow, Integer> timesColumn;

    private final ObservableList<WordReportRow> wordRows = FXCollections.observableArrayList();
    private final ObservableList<SentenceReportRow> sentenceRows = FXCollections.observableArrayList();
    private FilteredList<WordReportRow> filteredWords;
    private FilteredList<SentenceReportRow> filteredSentences;
    private ApplicationController applicationController;

    /**
     * Connects the screen to the shared application controller and loads the reports.
     *
     * @param applicationController shared controller built by the application shell
     */
    public void setApplicationController(ApplicationController applicationController) {
        this.applicationController = applicationController;
        refresh();
    }

    /** Reloads both reports. Called each time the Reports tab is shown. */
    public void refresh() {
        if (applicationController == null) {
            return;
        }
        wordRows.setAll(applicationController.getWordReport());
        sentenceRows.setAll(applicationController.getSentenceReport());
        updateCounts();
    }

    @FXML
    private void initialize() {
        wordColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().text()));
        occurrenceColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().occurrenceCount()));
        startColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().sentenceStartCount()));
        endColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().sentenceEndCount()));
        followerColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().distinctFollowers()));

        sentenceColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().text()));
        methodColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().method()));
        timeColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(
                cell.getValue().generatedAt() == null ? "" : TIME_FORMAT.format(cell.getValue().generatedAt())));
        timesColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().timesGenerated()));

        filteredWords = new FilteredList<>(wordRows, row -> true);
        SortedList<WordReportRow> sortedWords = new SortedList<>(filteredWords);
        sortedWords.comparatorProperty().bind(wordTable.comparatorProperty());
        wordTable.setItems(sortedWords);
        wordTable.getSortOrder().add(wordColumn);

        filteredSentences = new FilteredList<>(sentenceRows, row -> true);
        SortedList<SentenceReportRow> sortedSentences = new SortedList<>(filteredSentences);
        sortedSentences.comparatorProperty().bind(sentenceTable.comparatorProperty());
        sentenceTable.setItems(sortedSentences);

        wordFilterField.textProperty().addListener((observable, oldText, newText) -> {
            String needle = newText == null ? "" : newText.trim().toLowerCase(Locale.ROOT);
            filteredWords.setPredicate(row -> needle.isEmpty() || row.text().contains(needle));
            updateCounts();
        });
        sentenceFilterField.textProperty().addListener((observable, oldText, newText) -> applySentenceFilter());
        duplicatesOnlyCheck.selectedProperty().addListener((observable, oldValue, newValue) -> applySentenceFilter());
    }

    private void applySentenceFilter() {
        String needle = sentenceFilterField.getText() == null
                ? "" : sentenceFilterField.getText().trim().toLowerCase(Locale.ROOT);
        boolean duplicatesOnly = duplicatesOnlyCheck.isSelected();
        filteredSentences.setPredicate(row ->
                (!duplicatesOnly || row.timesGenerated() > 1)
                        && (needle.isEmpty() || row.text().toLowerCase(Locale.ROOT).contains(needle)));
        updateCounts();
    }

    private void updateCounts() {
        wordCountLabel.setText(filteredWords.size() + " of " + wordRows.size() + " words");
        sentenceCountLabel.setText(filteredSentences.size() + " of " + sentenceRows.size() + " sentences");
    }
}
