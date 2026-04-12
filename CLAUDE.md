# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**Lernwörter** is an offline Android app for learning German vocabulary through spaced repetition quizzes. It covers three word categories (nouns, verbs, other words) with multiple question types per category.

- Package: `com.lernworter.app`
- Min SDK: 24, Target SDK: 34, JVM: Java 17
- UI: Jetpack Compose + Material Design 3

## Build Commands

```bash
# Build debug APK
./gradlew build

# Install on connected device
./gradlew installDebug

# Run unit tests
./gradlew test

# Run instrumented tests (requires device/emulator)
./gradlew connectedAndroidTest

# Clean build
./gradlew clean
```

There are currently no test files in the project.

## Architecture

**MVVM + Repository Pattern** with three layers:

### Data Layer (`data/`)
- `JsonLoader.kt` — loads vocabulary from raw JSON resources at runtime
- `repository/WordRepository.kt` — provides `Word` objects by category
- `repository/NounQuestionRepository.kt` — loads pre-authored question JSON
- Vocabulary lives in `res/raw/`: `nomen.json`, `verben.json`, `sonstiges.json`
- Pre-authored questions in `res/raw/`: `nomen_fragen.json`, `sonstiges_fragen.json`

### Domain Layer (`domain/`)
- `question/Question.kt` — sealed class for all question types
- `generator/QuestionGenerator.kt` — dispatches to noun/verb/sonstiges generators
- `generator/VerbTaskGenerator.kt` — generates verb conjugation questions
- `generator/DistractorGenerator.kt` — builds wrong-answer options for MCQ
- `question/AnswerValidator.kt` — case-insensitive, handles German chars (ä→ae, ß→ss, etc.)
- `repetition/SpacedRepetitionTracker.kt` — SM-2-style scheduling stored in SharedPreferences

### UI Layer (`ui/`)
- Single Activity (`MainActivity.kt`) hosting all Compose screens
- `ui/quiz/QuizViewModel.kt` — StateFlow-based state management, owns the session
- `ui/quiz/QuizScreen.kt` + `QuestionCard.kt` — main quiz UI
- `ui/components/` — `AnswerInput`, `McqButtons`, `VerbSelectDisplay`, `VerbFillBlankDisplay`, `VerbDictationDisplay`
- `ui/tts/TtsManager.kt` — wraps Android `TextToSpeech`, auto-plays on each question load

## Session Flow

1. `generateSessionPlan()` builds a fixed 20-question plan: 8 nouns + 8 verbs + 4 other words (shuffled)
2. Per question: `SpacedRepetitionTracker.getNextWord()` picks the due word → `QuestionGenerator.generateQuestion()` → `TtsManager.speak()`
3. On submit: `AnswerValidator.validateAnswer()` → `SpacedRepetitionTracker.updateProgress()` → update stats
4. At 20 questions, show session complete screen with per-category stats

## Question Types

**Nouns:** ArticleSelection/Typing, PluralSelection/Typing, ArticlePluralSelection, NounSelect/FillBlank/Dictation

**Verbs:** TenseSelection/Typing, FuturIBuilder/Typing, PraesensPersonTyping, VerbSelect/FillBlank/Dictation

**Sonstiges:** ClozeSelection, ClozeTyping

## Key Data Models

```kotlin
// Word: core vocabulary unit
Word(id, word, category, article?, plural?, tenses?: VerbTenses, usage?)

// VerbTenses: conjugation table
VerbTenses(praesens: PraesensForms, praeteritum_ich?, futur_I_ich?, partizip_II?, auxiliaryVerb?)

// WordProgress: spaced repetition state (stored in SharedPreferences)
WordProgress(wordId, lastSeen, correctCount, incorrectCount, nextReview)
```

## Adding New Content

- **New vocabulary:** add entries to the appropriate JSON file in `res/raw/`
- **New question type:** add a subclass to the `Question` sealed class, handle it in `QuestionGenerator`, add answer validation in `AnswerValidator`, add a Compose component in `ui/components/`
- **New category:** extend the `Category` enum, update `QuizViewModel.generateSessionPlan()`, and add generation logic in `QuestionGenerator`
