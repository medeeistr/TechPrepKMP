# TechPrepKMP — Cross-Platform Technical Interview & CV Verification Studio

[![Kotlin](https://shields.io)](https://kotlinlang.org)
[![Compose Multiplatform](https://shields.io)](https://jetbrains.com)
[![Ktor](https://shields.io)](https://ktor.io)
[![License: MIT](https://shields.io)](LICENSE)

**TechPrepKMP** is a full-stack **Kotlin Multiplatform (KMP)** ecosystem built for the **Kotlin Multiplatform Contest**. It bridges the gap between algorithmic problem-solving, real-time verbal interview communication, and verifiable resume claims by uniting a **Compose Multiplatform Desktop Studio**, an **Android Mobile Voice Companion**, and a **Ktor Sync & Evaluation Backend**.

---

## Table of Contents

1. [Problem Statement & Vision](#problem-statement--vision)
2. [Key Features](#key-features)
3. [Kotlin Multiplatform Architecture](#kotlin-multiplatform-architecture)
4. [Tech Stack](#tech-stack)
5. [Hybrid AI & Smart Static Evaluation Engine](#hybrid-ai--smart-static-evaluation-engine)
6. [Ktor REST API Specification](#ktor-rest-api-specification)
7. [Installation & Step-by-Step Setup](#installation--step-by-step-setup)
8. [End-to-End Demo & Testing Guide](#end-to-end-demo--testing-guide)
9. [License](#license)

---

## Problem Statement & Vision

Traditional coding platforms train candidates to solve problems in silence, overlooking two critical pillars of real technical hiring:
1. **Live Verbal Reasoning:** Interviewers evaluate how candidates clarify constraints, justify data structure trade-offs, and analyze Big-O complexity out loud while coding.
2. **Verifiable Resume (CV) Claims:** Resumes often list technologies and algorithmic skills without verifiable proof of problem-solving or communication quality.

**TechPrepKMP** solves both challenges through a synchronized dual-device studio:
- **Desktop Studio (JVM / Compose Multiplatform):** A Swiss Editorial minimalist workspace featuring a multi-language IDE (`C++`, `Java`, `Python`, `Kotlin`), an Interview Playbook, a **CV & Skill Verification Matrix**, and a **Strict Read-Only Recruiter Portal**.
- **Mobile Companion (Android / Jetpack Compose):** Links to the desktop session via a 4-digit pairing code, tracks elapsed interview time, transcribes spoken explanations live via native **Android Speech-to-Text**, and delivers interactive **tap-to-flip study flashcards**.
---

## Core Features

### 1. Role-Separated Editorial Workspace (Candidate vs. Recruiter)
- **Editorial Role Gate:** Users choose between **Candidate Mode** and **Recruiter Mode** at startup, with a segmented pill toggle in the top bar for seamless switching.
- **Candidate Mode:** Generates a personal Portfolio Share Code (e.g., `ALEX-2026`), unlocks the Problem Catalog, Focused Studio IDE, CV & Skill Audit, and Interview Playbook, and allows publishing verified solutions.
- **Recruiter Mode (Strict Read-Only):** Allows hiring managers or mentors to enter a candidate's Share Code (e.g., `ALEX-2026`) and inspect their CV verification matrix, submitted code, spoken transcripts, and scores with zero edit permissions.

### 2. CV & Skill Verification Matrix
- Candidates list the languages and algorithmic topics claimed on their CV (e.g., `Kotlin, C++, Arrays & Hashing, Stack, Sliding Window, Trees, Heaps`).
- TechPrepKMP cross-references published interview results against each claimed skill, tagging them as **Verified** (`>= 80%` score), **Needs Practice** (`< 80%`), or **Unverified Claim** (no interview proof yet).

### 3. Multi-Language Desktop IDE & Interview Playbook
- **Curated Problem Catalog:** Algorithmic challenges across **Easy, Medium, and Hard** tiers covering *Arrays & Hashing*, *Stacks*, *Two Pointers*, *Sliding Window*, *Trees (DFS/BFS)*, and *Heaps / Priority Queues*, with difficulty filtering.
- **Focused 2-Pane Studio IDE:** Split layout with problem brief, examples, constraints, interview tips, and live mobile voice transcript on the left; line-numbered multi-language editor (`C++`, `Java`, `Python`, `Kotlin`) on the right.
- **Interview Playbook:** Structured guides covering the **UMPIRE Framework**, **Constraint-to-Big-O Cheat Sheet**, **Data Structure Selection Matrix**, and **STAR Behavioral Strategy**.

### 4. Android Mobile Voice Companion
- **4-Digit Session Pairing:** Links to an active desktop session with an interactive setup guide modal.
- **Live Interview Timer & Voice-to-Text:** Captures spoken explanations using Android's native `RecognizerIntent` speech engine and streams transcripts live to the desktop screen.
- **Interactive Study Flashcards:** Automatically receives post-interview tap-to-flip study cards tailored to the problem's algorithmic patterns and edge cases.

### 5. Swiss Editorial Dual-Theme UI
- Instant switching between **Light Mode** (warm alabaster `#F7F6F2` + deep charcoal ink) and **Dark Mode** (matte carbon `#121212` + warm bone ink) across both Desktop and Android.

---

## Kotlin Multiplatform Architecture

```text
TechPrepKMP/
├── core/                         # Shared KMP Business Logic (JVM + Android)
│   └── src/commonMain/kotlin/com/techprep/kmp/core/
│       ├── Models.kt             # Shared Serializable Domain Models & Portfolio Entities
│       ├── TechPrepRepository.kt # Curated Multi-Language Problems, Playbook & Sample Portfolio
│       ├── InterviewSyncClient.kt# Shared Ktor HTTP Client for Desktop & Android
│       └── GeminiAiService.kt    # Hybrid Google Gemini AI + Smart Static Analyzer
├── app/
│   ├── shared/                   # Shared Compose Multiplatform UI & Desktop Entry Point
│   │   └── src/commonMain/kotlin/com/techprep/kmp/
│   │       ├── App.kt            # Root Platform Router & Theme State
│   │       ├── AppTheme.kt       # Swiss Editorial Light & Dark Design System
│   │       ├── DesktopIdeScreen.kt     # Desktop Studio, CV Audit & Recruiter Portal
│   │       └── MobileCompanionScreen.kt# Mobile Voice Companion & Flashcards
│   └── androidApp/               # Android Application Target
│       └── src/main/kotlin/.../MainActivity.kt # Native Android SpeechRecognizer Bridge
└── server/                       # Ktor Netty Backend Server
    └── src/main/kotlin/com/techprep/kmp/Application.kt # REST API, Session Sync & Portfolio Store
```

---

## Tech Stack

- **Language:** Kotlin 2.x (Kotlin Multiplatform)
- **UI Framework:** Compose Multiplatform (Desktop JVM & Android Jetpack Compose) + Material 3
- **Networking & Backend:** Ktor Client (CIO/OkHttp) & Ktor Server (Netty)
- **Serialization & Concurrency:** `kotlinx.serialization` (JSON) & `kotlinx.coroutines`
- **AI & Code Analysis:** Google Gemini REST API (`generateContent`) + Built-in Static Code & Speech Analyzer
- **Native Platform Integration:** Android `android.speech.RecognizerIntent` for real-time English Voice-to-Text

---

## Hybrid AI & Smart Static Evaluation Engine

TechPrepKMP is designed to run **100% out-of-the-box with zero configuration**:
1. **Zero-Config Smart Static Analyzer (Default Offline Mode):** When no API key is configured, the built-in analyzer inspects the candidate's code structure (detecting nested `O(n^2)` loops vs. optimal `HashMap`, `Stack`, `PriorityQueue` usage, and boundary guards) alongside the spoken transcript (checking Big-O complexity terminology, edge-case coverage, and explanation depth) to compute a dynamic score and generate targeted flashcards.
2. **Live Google Gemini AI Mode (Optional Server-Side Key):** Setting the `GEMINI_API_KEY` environment variable on the Ktor server (`ApplicationKt`) automatically upgrades evaluations to live Gemini AI reviews while keeping API credentials strictly server-side and never exposed in client code.

---

## Ktor REST API Specification

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/` | Health check confirming the Ktor sync server is running. |
| `POST` | `/api/session/create` | Creates a new live interview session and returns a unique 4-digit pairing code. |
| `POST` | `/api/session/{code}/join` | Pairs the Android mobile companion with the active desktop session. |
| `GET` | `/api/session/{code}` | Polls live session state (code, spoken transcript, status, evaluation result). |
| `POST` | `/api/session/{code}/code` | Syncs updated source code from the desktop editor. |
| `POST` | `/api/session/{code}/explanation` | Streams live Voice-to-Text transcripts from Android to Desktop. |
| `POST` | `/api/session/{code}/submit` | Evaluates code + spoken explanation and broadcasts results + flashcards to both devices. |
| `GET` | `/api/portfolio` | Retrieves verified candidate submissions for the Read-Only Recruiter Portal. |
| `POST` | `/api/portfolio` | Publishes a completed interview and updates the candidate's CV verification matrix. |
---

## Installation & Step-by-Step Setup

### Prerequisites
- **JDK 17+** (recommended: JetBrains Runtime or Temurin 21)
- **IntelliJ IDEA** or **Android Studio** with the Kotlin Multiplatform plugin
- An **Android physical device** (with USB Debugging enabled) or an **Android Emulator**

### 1. Start the Ktor Backend Server
Run `main()` in `server/src/main/kotlin/com/techprep/kmp/Application.kt` (starts Netty on `http://0.0.0`).
- *(Optional)* To enable live Google Gemini AI reviews, add `GEMINI_API_KEY=your_key` under **Environment variables** in the `ApplicationKt` Run Configuration. Without it, the built-in Smart Static Analyzer works automatically.

### 2. Launch the Desktop Studio
Run the `:app:shared` Desktop JVM entry point (`main()` in `app/shared/src/desktopMain/kotlin/com/techprep/kmp/Main.kt`).

### 3. Launch the Android Mobile Companion
Run `:app:androidApp` on your Android phone or emulator:
- **Physical Android Device via USB:** Forward port `8080` from your computer:
  ```bash
  adb reverse tcp:8080 tcp:8080
  ```
  Then keep the default Server URL `http://127.0.0.1:8080` in the mobile app.
- **Android Emulator:** Use `http://10.0.2.2:8080` as the Server URL.
- **Local Wi-Fi Network:** Use your computer's local IP address (e.g., `http://192.168.1.x:8080`).

---

## End-to-End Demo & Testing Guide

1. **Enter Candidate Mode:** On the Desktop startup gate, enter your name (e.g., `Maria Ionescu` -> generates Share Code `MARI-2026`) and click **Start an interview**.
2. **Audit CV Skills:** Open **CV & Skills** in the top navigation bar to customize your claimed resume skills and inspect their real-time verification status.
3. **Solve & Pair Mobile Companion:** Pick a challenge (e.g., *2. Valid Parentheses*), open **Studio IDE**, and click **Pair Phone** to generate a 4-digit code.
4. **Narrate Your Approach on Android:** Enter the 4-digit code on your Android phone, tap **Join Live Interview**, and use the **Voice-to-Text** microphone button to explain your algorithm, edge cases, and Big-O complexity.
5. **Submit, Study & Publish:** Click **Submit & Review** on Desktop to receive your score, complexity analysis, and interactive flip flashcards on Android, then click **Publish & Verify CV**.
6. **Verify in Recruiter Mode (Read-Only):** Click **Recruiter** in the top segmented pill toggle and inspect `MARI-2026` (or the pre-loaded demo profile `ALEX-2026`) in strict Read-Only mode.

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for full details.
