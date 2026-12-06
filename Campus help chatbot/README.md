# Campus Help Chatbot (Java)

A rule-based desktop chatbot built in pure Java (Swing + standard library) that answers common college questions such as **library timings**, **exam dates**, **canteen menu**, and **who to contact for what**.

## Concepts Demonstrated
- **`HashMap` for keyword-to-answer pairs**: `KnowledgeBase` maps canonical keywords and aliases to answers in `O(1)` lookup time.
- **String normalization & tokenization**: `FuzzyMatcher` lowercases, strips punctuation, and checks exact tokens and joined bigrams (e.g., `"hall ticket"`).
- **Fuzzy spelling matching ("level up")**: Uses **Levenshtein edit distance** so misspellings like `"libary"`, `"cantene"`, `"exmas"`, `"hostl"`, or `"scholrship"` still match the right topic.
- **Unanswered question logging ("level up")**: Questions the bot cannot answer are appended with timestamps to `logs/unanswered_questions.log` and can be inspected from the **Unanswered Log** button in the GUI.
- **Simple chat-window GUI**: Built with Java Swing (`ChatWindow`), featuring message bubbles, quick-prompt demo chips, and match-explanation badges that highlight how the rule-based engine resolved each reply (great for comparing rule-based bots against LLM-based AI chatbots).

## Project Structure
- `src/campusbot/KnowledgeBase.java` — `HashMap`-backed campus FAQ topics and aliases
- `src/campusbot/FuzzyMatcher.java` — Exact + Levenshtein edit-distance keyword matcher
- `src/campusbot/UnansweredLogger.java` — Timestamped logger for unanswered questions
- `src/campusbot/CampusChatbot.java` — Core chatbot orchestrator
- `src/campusbot/ChatWindow.java` — Swing chat-window GUI
- `src/campusbot/Main.java` — Entry point (Swing GUI by default, or `--cli` for terminal mode)
- `test/campusbot/CampusChatbotTest.java` — Standalone unit tests

## Compile, Test, and Run

### Windows (PowerShell / CMD)
Run `run.bat` directly, or compile and run manually:

```powershell
mkdir out -Force
javac -d out src\campusbot\*.java
java -cp out campusbot.Main
```

For terminal mode:
```powershell
java -cp out campusbot.Main --cli
```

To run the unit tests:
```powershell
mkdir out-test -Force
javac -d out-test src\campusbot\*.java test\campusbot\CampusChatbotTest.java
java -cp out-test campusbot.CampusChatbotTest
```
