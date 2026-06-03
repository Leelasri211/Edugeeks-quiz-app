# EduGeeks Quiz App 🎓

An Android Quiz Application built for the EduGeeks Android Engineer Internship Assignment.

---

## 📱 Demo

[![EduGeeks Quiz App Demo](https://img.youtube.com/vi/Rqzq4cfYyTA/0.jpg)](https://youtube.com/shorts/Rqzq4cfYyTA?feature=share)

▶️ [Watch Demo Video](https://youtube.com/shorts/Rqzq4cfYyTA?feature=share)
---

## ✅ Features Implemented

### Required Features
- 🔐 User Authentication (Login & Signup via Firebase Auth)
- ❓ MCQ Quiz with 10 questions
- ⏭️ Next / Previous Navigation
- ⏱️ 15-second countdown timer per question
- 🧮 Score Calculation
- 📊 Result Screen (Total Score, Correct/Incorrect, Percentage)

### Bonus Features
- 🌙 Dark Mode (toggle on every screen)
- 📵 Offline Support (Room DB caches questions locally)
- 🎯 Adaptive Quiz Logic (EASY → MEDIUM → HARD based on accuracy)
- 💉 Dependency Injection (Hilt)
- 🤖 AI Integration (Gemini AI for hints & study tips)
- ✨ Animations (color transitions, progress animations)
- 🧪 Unit Tests (AuthViewModel, QuizViewModel, QuizRepository)

---

## 🏗️ Architecture

This app follows **Clean Architecture** with **MVVM** pattern.

```
app/
├── di/                          # Hilt Dependency Injection
│   └── AppModule.kt
├── data/
│   ├── local/
│   │   ├── db/                  # Room Database
│   │   │   ├── QuizDatabase.kt
│   │   │   ├── QuestionDao.kt
│   │   │   └── QuestionEntity.kt
│   │   └── QuizData.kt          # Local seed data
│   ├── model/                   # Domain models
│   │   ├── Question.kt
│   │   ├── QuizResult.kt
│   │   └── Difficulty.kt
│   ├── remote/
│   │   └── GeminiService.kt     # Gemini AI API
│   └── repository/
│       ├── AuthRepository.kt
│       └── QuizRepository.kt
├── ui/
│   ├── auth/                    # Login & Signup
│   ├── quiz/                    # Quiz screen
│   ├── result/                  # Result screen
│   ├── ai/                      # Gemini ViewModel
│   ├── navigation/              # NavGraph & Screens
│   └── theme/                   # Theme & Dark Mode
└── utils/
    └── Constants.kt
```
---

## 🧱 Architecture Layers

### Data Layer
- **Room Database** — caches questions locally for offline support
- **Firebase Auth** — handles user authentication
- **Firebase Firestore** — cloud question storage (falls back to local if unavailable)
- **GeminiService** — REST calls to Gemini AI API

### Domain Layer
- **Models** — `Question`, `QuizResult`, `Difficulty`
- **Repositories** — `AuthRepository`, `QuizRepository`

### Presentation Layer
- **ViewModels** — `AuthViewModel`, `QuizViewModel`, `ThemeViewModel`, `GeminiViewModel`
- **UI** — 100% Jetpack Compose screens
- **StateFlow** — all UI state managed via StateFlow

---

## 🤖 Adaptive Quiz Logic

Questions are categorized into 3 difficulty levels:

| Accuracy | Difficulty Served |
|----------|------------------|
| < 40% | EASY |
| 40–70% | MEDIUM |
| > 70% | HARD |

The app evaluates accuracy after each answered question and adjusts the next question's difficulty dynamically.

---

## 📵 Offline Support

1. First launch + online → fetches from Firestore → saves to Room DB
2. First launch + offline → seeds from local `QuizData.kt`
3. Subsequent launches → serves from Room DB (no network needed)
4. Offline badge shown on Quiz screen when no internet detected

---

## 🤖 AI Integration (Gemini)

Two AI features powered by Google Gemini 2.0 Flash:

1. **AI Hint** — on Quiz screen, get a hint for current question without revealing the answer
2. **AI Study Tips** — on Result screen, get personalized study tips based on your score

---

## 🧪 Unit Tests

| Test File | Tests |
|-----------|-------|
| AuthViewModelTest | Login validation, Signup validation, State transitions |
| QuizViewModelTest | Navigation, Answer selection, Score, Offline state |
| QuizRepositoryTest | DB seeding, Question mapping, Offline detection |

Run tests:
```bash
./gradlew test
```

---

## 🛠️ Tech Stack

| Technology | Usage |
|------------|-------|
| Kotlin | Primary language |
| Jetpack Compose | UI framework |
| MVVM + Clean Architecture | Architecture pattern |
| StateFlow | State management |
| Hilt | Dependency injection |
| Firebase Auth | User authentication |
| Firebase Firestore | Cloud data storage |
| Room Database | Local data storage / offline |
| Navigation Compose | Screen navigation |
| Gemini AI API | AI hints & study tips |
| Mockito + Turbine | Unit testing |

---

## 🚀 Setup Instructions

1. Clone the repo:
```bash
git clone https://github.com/Leelasri211/Edugeeks-quiz-app.git
```

2. Add `google-services.json` to `app/` folder from your Firebase Console

3. Add Gemini API key in `GeminiService.kt`:
```kotlin
private const val API_KEY = "your_api_key_here"
```

4. Run the app:
```bash
./gradlew assembleDebug
```

---

## 📁 Submission

- ✅ GitHub Repository: https://github.com/Leelasri211/Edugeeks-quiz-app
- ✅ APK File: https://drive.google.com/file/d/1iVLx9nS19ymMH9LPjG2K116jS2PzXnoz/view?usp=sharing
- ✅ Demo Video: https://youtube.com/shorts/Rqzq4cfYyTA?feature=share
- ✅ Architecture Explanation: This README

---

## 👨‍💻 Developed By

**Sripana Leelasri**
Android Engineer Internship Assignment
EduGeeks — [hello@edugeeks.co.in](mailto:hello@edugeeks.co.in)