CS4485 Sentence Builder: AI-assisted work log for Person 1 (Merit Bhusal).
Each section is one session: prompt, assistant actions, human review, files, and timesheet wording.

Author: Merit Bhusal
NetID: mxb220125
Section: CS4485.0W1 Senior Design, Fall 2026
Team: 25
Project: Sentence Builder
Tool: Claude (Anthropic) used through Claude Code


--------------------------------------------------------------------------------

AI usage: Person 1 (Merit Bhusal), September 25, 2026

Course: CS4485.0W1 Senior Design, Fall 2026, Team 25, Sentence Builder
Work date: September 25, 2026
Tool: Claude (Anthropic) used through Claude Code


PROMPT

Help me clean up and improve the README for the Sentence Builder project and create an architecture diagram showing the three layers (UI, logic, and data), including which layers can communicate with each other.


WHAT I DID FIRST

- Started putting together the project documentation and wrote the initial README structure.
- Reviewed the project's organization and outlined the responsibilities of the UI, logic, and data layers.
- Worked on establishing the basic architecture diagram to show how the different layers interact.


WHAT THE AI ASSISTANT HELPED WITH

- Helped improve the wording and organization of the README.
- Assisted with refining the architecture diagram and representing the communication rules between the three layers.
- Helped clean up the SVG diagram and make the documentation easier to follow.


WHAT I DID (HUMAN REVIEW)

- Reviewed the generated documentation and made adjustments based on our actual project structure.
- Checked that the architecture diagram accurately represented the way our application was organized.


FILES TOUCHED WITH AI ASSISTANCE

- README.md (created)
- docs/architecture-diagram.svg (created)

--------------------------------------------------------------------------------

AI usage: Person 1 (Merit Bhusal), October 20, 2026

Course: CS4485.0W1 Senior Design, Fall 2026, Team 25, Sentence Builder
Work date: October 20, 2026
Tool: Claude (Anthropic) used through Claude Code


PROMPT

Help implement the repository interface between the logic and data layers. It needs to support saving and loading vocabulary, recording imported files, saving generated sentences, and recording autocomplete choices. Connect it to ApplicationController without implementing SQL yet.


WHAT I DID FIRST

- Started working on the separation between the logic and data layers by examining how ApplicationController currently managed vocabulary.
- Began defining the repository interface and identifying the methods needed to eventually support database persistence.
- Worked on the initial structure of VocabularyRepository and how it would connect to the existing application.
- Started connecting the repository concept to ApplicationController so the logic layer could eventually save and retrieve information without directly handling database operations.


WHAT THE AI ASSISTANT HELPED WITH

- Helped refine the VocabularyRepository interface and its method definitions.
- Assisted with implementing the repository-based constructor in ApplicationController.
- Helped connect the import functionality so imported vocabulary could be passed to the repository.
- Assisted with updating the startup code and ImportController to work with the new structure.


WHAT I DID (HUMAN REVIEW)

- Reviewed the repository methods and adjusted the implementation to fit the existing application.
- Checked that the logic layer depended on the interface rather than directly using SQL.
- Ran the application without a repository to verify that the original in-memory functionality continued working.


FILES TOUCHED WITH AI ASSISTANCE

- src/main/java/com/example/sentencebuilder/logic/VocabularyRepository.java (created)
- src/main/java/com/example/sentencebuilder/logic/ApplicationController.java (updated)
- src/main/java/com/example/sentencebuilder/HelloApplication.java (updated)
- src/main/java/com/example/sentencebuilder/ui/ImportController.java (updated)


--------------------------------------------------------------------------------

AI usage: Person 1 (Merit Bhusal), October 26, 2026

Course: CS4485.0W1 Senior Design, Fall 2026, Team 25, Sentence Builder
Work date: October 26, 2026
Tool: Claude (Anthropic) used through Claude Code


PROMPT

Help finish the sentence generation screen with a start word input, generation method selection, maximum sentence length, Generate button, latest generated sentence, and a history list that warns when a duplicate sentence appears. The screen should communicate through ApplicationController without containing generation logic.


WHAT I DID FIRST

- Started implementing the sentence generation interface using JavaFX.
- Created the initial structure for the generation screen and worked on organizing the different controls, including the start word input, generation method selection, and maximum length.
- Began connecting the UI components to the existing ApplicationController so the screen could use the application's existing generation functionality.
- Worked on the initial layout and how the generated sentence and previous results would be displayed.


WHAT THE AI ASSISTANT HELPED WITH

- Helped complete and refine GenerateController and its event handlers.
- Assisted with organizing the FXML layout and connecting the different controls.
- Helped implement the sentence history display and duplicate warning behavior.
- Assisted with adding the Generate tab to the main application window.


WHAT I DID (HUMAN REVIEW)

- Ran the application and tested sentence generation using both available methods.
- Checked that the screen correctly passed user input to ApplicationController.
- Verified that generated sentences and previous results appeared correctly.
- Reviewed the implementation to ensure generation decisions remained in the logic layer rather than being placed in the UI.


FILES TOUCHED WITH AI ASSISTANCE

- src/main/java/com/example/sentencebuilder/ui/GenerateController.java (created)
- src/main/resources/com/example/sentencebuilder/generate-view.fxml (created)
- src/main/java/com/example/sentencebuilder/HelloApplication.java (updated)



--------------------------------------------------------------------------------

AI usage: Person 1 (Merit Bhusal), October 28, 2026

Course: CS4485.0W1 Senior Design, Fall 2026, Team 25, Sentence Builder
Work date: October 28, 2026
Tool: Claude (Anthropic) used through Claude Code


PROMPT

Help debug and improve the import tokenizer because imported text is being split into sentences at line breaks. Sentences that span multiple lines or share a line are being learned incorrectly. Sentences should end at periods, question marks, and exclamation marks, while avoiding incorrect splits on abbreviations like "Mr." The existing logic-layer API should remain unchanged.


WHAT I DID FIRST

- Investigated the incorrect sentence-splitting behavior by reviewing how imported text was processed.
- Started tracing the issue through ImportTokenizer and Vocabulary to understand why line breaks were being treated as sentence boundaries.
- Worked on adjusting the existing tokenization logic so sentence detection would be based on punctuation rather than individual lines.
- Began addressing how the application tracked words across multiple lines when processing imported text.


WHAT THE AI ASSISTANT HELPED WITH

- Helped refine the sentence-ending detection logic in ImportTokenizer.
- Assisted with improving Vocabulary so it could track the previous word across line breaks.
- Helped account for abbreviations such as "Mr." so they would not incorrectly end a sentence.
- Assisted with refining the implementation without changing the existing logic-layer API.


WHAT I DID (HUMAN REVIEW)

- Imported test files containing sentences that spanned multiple lines.
- Checked the sentence-start and sentence-end counts to verify the updated behavior.
- Tested sentences containing periods, question marks, and exclamation marks.
- Reviewed the changes to make sure existing vocabulary functionality continued working.


FILES TOUCHED WITH AI ASSISTANCE

- src/main/java/com/example/sentencebuilder/logic/ImportTokenizer.java (updated)
- src/main/java/com/example/sentencebuilder/logic/Vocabulary.java (updated)


--------------------------------------------------------------------------------

AI usage: Person 1 (Merit Bhusal), November 2, 2026

Course: CS4485.0W1 Senior Design, Fall 2026, Team 25, Sentence Builder
Work date: November 2, 2026
Tool: Claude (Anthropic) used through Claude Code


PROMPT

Implement WordRepository using JDBC for MySQL. It should save and load words and follower counts, record imported files, and save generated sentences while following the existing VocabularyRepository contract. Keep SQL in the data layer, read the database password from an environment variable, and provide a memory-only fallback if the database is unavailable. Include setup instructions for teammates.


WHAT I DID FIRST

- Reviewed the VocabularyRepository interface that was previously established.
- Set up the MySQL environment and worked through how the application would connect to the database.
- Reviewed the existing schema and identified the data that needed to persist between application sessions.
- Established the expected behavior for database connectivity and the memory-only fallback.


WHAT THE AI ASSISTANT HELPED WITH

- Provided substantial implementation assistance for WordRepository, including JDBC connections, batched saves, transactions, and loading data.
- Helped implement StorageException to prevent database-specific errors from leaking into the UI.
- Assisted with adding the MySQL driver to pom.xml.
- Helped connect database initialization and memory-only fallback behavior at startup.
- Generated the database setup documentation for teammates.


WHAT I DID (HUMAN REVIEW)

- Installed MySQL and created the database using schema.sql.
- Ran the application and tested importing vocabulary.
- Closed and reopened the application to verify that imported data persisted.
- Troubleshot my own environment issues, including an incorrect password and an older MySQL installation.
- Tested the memory-only fallback by intentionally using an incorrect database password.


FILES TOUCHED WITH AI ASSISTANCE

- src/main/java/com/example/sentencebuilder/data/WordRepository.java (updated)
- src/main/java/com/example/sentencebuilder/logic/StorageException.java (created)
- src/main/java/com/example/sentencebuilder/logic/Vocabulary.java (updated)
- src/main/java/com/example/sentencebuilder/HelloApplication.java (updated)
- src/main/java/com/example/sentencebuilder/ui/GenerateController.java (updated)
- src/main/java/module-info.java (updated)
- pom.xml (updated)
- docs/database-setup.md (created)


--------------------------------------------------------------------------------

AI usage: Person 1 (Merit Bhusal), December 3, 2026

Course: CS4485.0W1 Senior Design, Fall 2026, Team 25, Sentence Builder
Work date: December 3, 2026
Tool: Claude (Anthropic) used through Claude Code


PROMPT

Complete the remaining assignment features: a Reports tab with a sortable word list and generated-sentence history that identifies duplicates, batch sentence generation with an option to add generated sentences to the vocabulary, a screen to view, edit, and delete words, and tokenizer improvements to prevent "--" and "_" from being learned as words. Also optimize autocomplete so it does not save the entire vocabulary after every word selection.


WHAT I DID FIRST

- Reviewed the remaining assignment requirements and compared them against the features already implemented in the project.
- Examined the existing Generate screen, vocabulary management, repository interface, and tokenizer to understand what still needed to be added.
- Identified the main components that needed to be extended, including ApplicationController, Vocabulary, and the existing JavaFX screens.
- Organized the remaining work into separate features so they could be implemented and tested independently.


WHAT THE AI ASSISTANT HELPED WITH

- Provided substantial implementation assistance across the remaining features, including adding report methods to ApplicationController, creating report record classes, and implementing the query for stored sentence history.
- Helped build the Reports tab using ReportsController and reports-view.fxml, including sorting, filtering, and a duplicates-only filter.
- Assisted with implementing generateBatch and learnFromSentences, along with the corresponding batch generation controls.
- Helped extend Vocabulary, ApplicationController, VocabularyRepository, and WordRepository to support editing and deleting words.
- Assisted with building the Words tab through WordsController and words-view.fxml.
- Helped improve ImportTokenizer by removing symbol-only tokens, splitting words joined by dashes, and stripping edge underscores and curly quotes.
- Identified and helped fix an autocomplete performance issue by removing the unnecessary full vocabulary save from recordSuggestionChoice.
- Generated additional tests covering reports, batch generation, word editing, and tokenization.


WHAT I DID (HUMAN REVIEW)

- Applied the changes to my branch and ran the application to check the new functionality.
- Opened the Words tab and verified that it loaded the vocabulary I had previously imported.
- Reviewed the changes across the new screens and existing logic to check that the features worked together.
- Organized the work into separate pull requests to make the changes easier to review.
- Opened pull request #20 for the Reports and batch generation work.
- Opened a second pull request for the Words tab and tokenizer improvements.
- Closed an older duplicate pull request (#19) to avoid having multiple versions of the same changes.


FILES TOUCHED WITH AI ASSISTANCE

- src/main/java/com/example/sentencebuilder/logic/ApplicationController.java (updated)
- src/main/java/com/example/sentencebuilder/logic/Vocabulary.java (updated)
- src/main/java/com/example/sentencebuilder/logic/Word.java (updated)
- src/main/java/com/example/sentencebuilder/logic/ImportTokenizer.java (updated)
- src/main/java/com/example/sentencebuilder/logic/VocabularyRepository.java (updated)
- src/main/java/com/example/sentencebuilder/logic/WordReportRow.java (created)
- src/main/java/com/example/sentencebuilder/logic/SentenceReportRow.java (created)
- src/main/java/com/example/sentencebuilder/logic/SentenceHistoryEntry.java (created)
- src/main/java/com/example/sentencebuilder/logic/WordDetails.java (created)
- src/main/java/com/example/sentencebuilder/data/WordRepository.java (updated)
- src/main/java/com/example/sentencebuilder/ui/ReportsController.java (created)
- src/main/java/com/example/sentencebuilder/ui/WordsController.java (created)
- src/main/java/com/example/sentencebuilder/ui/GenerateController.java (updated)
- src/main/java/com/example/sentencebuilder/HelloApplication.java (updated)
- src/main/resources/com/example/sentencebuilder/reports-view.fxml (created)
- src/main/resources/com/example/sentencebuilder/words-view.fxml (created)
- src/main/resources/com/example/sentencebuilder/generate-view.fxml (updated)
- src/test/java/com/example/sentencebuilder/logic/ReportsAndHistoryTest.java (created)
- src/test/java/com/example/sentencebuilder/logic/BatchGenerationTest.java (created)
- src/test/java/com/example/sentencebuilder/logic/WordEditTest.java (created)
- src/test/java/com/example/sentencebuilder/logic/ImportTokenizerTest.java (created)