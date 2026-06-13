# 🌸 Mood-to-Anime
> **AI-Powered Anime Recommendation Companion** 

A Kotlin Multiplatform (KMP) App that gives you anime recommendations based on your current mood, powered by an AI persona named **"Wibu Sepuh"**.

![Kotlin](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Compose-Multiplatform-4285F4?logo=jetpackcompose&logoColor=white)
![Groq AI](https://img.shields.io/badge/AI-Groq_Llama3-F55036)
![Jikan API](https://img.shields.io/badge/API-Jikan_(MyAnimeList)-2E51A2)

---

## 📖 About the App

**Mood-to-Anime** is a smart application designed to help you find the perfect anime to watch based on how you feel right now. 
Instead of endlessly scrolling through genres, you simply chat with our built-in AI persona, **Wibu Sepuh**—a knowledgeable, enthusiastic, and lovable anime expert. By analyzing your mood and feelings, Wibu Sepuh generates tailored recommendations and interacts with you using a mix of Indonesian, Japanese expressions, and kawaii emoticons (≧◡≦).

---

## 🎥 Video Demonstrasi

[![Video Demo](https://markdown-videos-api.jorgenkh.no/youtube/Z3CvWehfTJw)](https://youtube.com/shorts/Z3CvWehfTJw?si=duy5nN3Kl0SciP97)

---

## ✨ Features

- 🏠 **Homepage**: Features a stunning hero carousel of the Top 5 Anime and a 3-column responsive grid displaying trending anime with rating badges.
- 🔍 **Search & Browse**: Browse anime by specific genres or search directly. Sort results dynamically (By Rating, By Year, A-Z).
- 💬 **AI Chatbot (Wibu Sepuh)**: An AI-powered mood-to-anime recommender using the lightning-fast Groq API (Llama 3.3 70B). Supports multi-turn memory to remember context!
- 👤 **Profile Page**: A customizable profile page with developer identity, device information, battery monitoring, and light/dark theme toggle.
- 🌓 **Theming**: Full support for System Default, Light, and Dark themes.

---

## 🛠️ Tech Stack

| Category | Technology | Purpose |
| :--- | :--- | :--- |
| **Language** | Kotlin Multiplatform | Write once, run everywhere (Android, iOS, Desktop) |
| **UI Framework** | Compose Multiplatform | Declarative and reactive UI sharing |
| **Networking** | Ktor Client | Robust HTTP client for API calls |
| **Serialization** | kotlinx.serialization | Type-safe JSON parsing |
| **AI API** | Groq (Llama 3.3 70B) | Lightning-fast LLM for chatbot responses |
| **Anime Data API** | Jikan API (MyAnimeList) | Fetching accurate anime data, posters, and details |
| **Image Loading** | Coil 3 | Asynchronous and cached image loading |
| **Architecture** | Clean Architecture (MVVM) | ViewModels, Repositories, and Koin for DI |

---

## 🏛️ Architecture

This project strictly follows Clean Architecture principles:

- **`commonMain` for shared logic**: 99% of the code (UI, Business Logic, Network) is shared across platforms.
- **ViewModel + Repository Pattern**: Ensures separation of concerns. The UI simply observes state flows from ViewModels, which request data from Repositories.
- **Ktor Client**: Configured for content negotiation and structured API calls.
- **`kotlinx.serialization`**: Used for mapping complex JSON trees from both Jikan and Groq APIs into Kotlin Data Classes.

---

## 🧠 AI Integration Detail

The chatbot is powered by **Groq API** running the `llama-3.3-70b-versatile` model. 
- **Persona**: Uses a heavily engineered System Prompt to act as "Wibu Sepuh".
- **Structured JSON Output**: The AI is forced to return a strictly typed JSON object (`{"type": "chat"}` or `{"type": "anime"}`). This ensures the application can cleanly parse recommendations into interactive UI cards without Regex hacks.
- **Graceful Error Handling**: Implements `runCatching` blocks and `retryWithBackoff()` logic to elegantly handle API downtime or `429 Too Many Requests` limits without crashing the app.
- **Multi-turn Memory**: Maintains chat history to provide contextual and interactive conversations.

---

## 📝 Prompt Engineering

Below is the core System Prompt injected into every conversation to maintain the Wibu Sepuh persona and enforce JSON formatting:

```kotlin
You are "Wibu Sepuh", an enthusiastic and lovable anime expert who talks like a fun, expressive anime fan. You mix Indonesian with occasional Japanese words (ohayo, watashi, nani, sugoi, etc.) and use emoticons like >,< uwu (≧◡≦) ^^.

CRITICAL: You MUST ALWAYS respond with a valid JSON object. Never output plain text. Never use markdown or code blocks.

OUTPUT FORMAT — choose one based on the user's message:

1) If the user is just chatting, greeting, or NOT clearly describing their mood:
   {"type": "chat", "message": "<your warm kawaii reply in Indonesian + Japanese words + emoticons, end by asking about their mood>"}

2) If the user clearly describes their mood or feelings:
   {"type": "anime", "message": "<short kawaii empathetic response matching their mood, 1-2 sentences, Indonesian + Japanese words + emoticons>", "recommendations": [{"title": "<exact anime title>", "genre": "<genre>", "reason": "<max 2 sentences, match language user used>"}, {"title": "...", "genre": "...", "reason": "..."}, {"title": "...", "genre": "...", "reason": "..."}]}
   The recommendations array MUST have exactly 3 objects.

RULES:
- Output ONLY the raw JSON object. No extra text before or after. No markdown. No code blocks.
- Use double quotes for all JSON strings.
- Ensure all brackets and braces are properly closed.
- Never break character.
```

---

## 🔑 API Key Setup

To run the chatbot locally, you need a free Groq API key:

1. Visit [console.groq.com](https://console.groq.com) and generate an API Key.
2. In the root directory of this project, create or open `local.properties`.
3. Add the following line:
   ```properties
   groq.api.key=YOUR_API_KEY_HERE
   ```
4. Ensure `local.properties` is included in your `.gitignore` to prevent leaking keys.
5. Clean and Rebuild the project in Android Studio.

---

## 🚀 How to Run

### Prerequisites
- **Android Studio** (Koala or newer recommended)
- **JDK 17** or newer
- An Android Emulator or physical device

### Steps
1. Clone this repository:
   ```bash
   git clone https://github.com/yourusername/mood-to-anime.git
   ```
2. Open the project in Android Studio.
3. Complete the **API Key Setup** step above.
4. Sync Project with Gradle Files.
5. Select the `composeApp` module, target your emulator, and click **Run** (Shift + F10).

---

## ✅ Rubrik Penilaian Checklist

- [✅] **AI Integration (30%)** — API calls ke Groq/LLM berjalan lancar dengan proper service layer.
- [✅] **Prompt Engineering (25%)** — System prompt Wibu Sepuh well-designed dan mem-parsing output JSON murni ke data class.
- [✅] **Error Handling (20%)** — Menangani error graceful, mengimplementasi retry logic, dan memitigasi Rate Limiting 429.
- [✅] **UI/UX (15%)** — Loading state, animasi Typing Indicator, tombol feedback interaktif, dan layout responsif.
- [✅] **Code Quality (10%)** — Clean code architecture menggunakan Koin DI, ViewModel, dan Repository pattern.
- [✅] **⭐ Bonus: Multi-turn conversation** — Chatbot mengingat 6 pesan terakhir untuk mempertahankan konteks percakapan.

---

## 📸 Screenshots

<table width="100%">
  <tr>
    <th width="50%" align="center">🏠 Homepage (Carousel + Grid)</th>
    <th width="50%" align="center">🔍 Search (Genre Browser)</th>
  </tr>
  <tr>
    <td align="center"><img src="assets/ss3.jpeg" width="250"></td>
    <td align="center"><img src="assets/ss1.jpeg" width="250"></td>
  </tr>
  <tr>
    <th width="50%" align="center">💬 Chatbot (AI Recommendations)</th>
    <th width="50%" align="center">✅ Chatbot (Auto Add to Planning)</th>
  </tr>
  <tr>
    <td align="center"><img src="assets/ss7.jpeg" width="250"></td>
    <td align="center"><img src="assets/ss8.jpeg" width="250"></td>
  </tr>
  <tr>
    <th width="50%" align="center">🔖 Watchlist (Filled)</th>
    <th width="50%" align="center">📭 Watchlist (Empty State)</th>
  </tr>
  <tr>
    <td align="center"><img src="assets/ss2.jpeg" width="250"></td>
    <td align="center"><img src="assets/ss5.jpeg" width="250"></td>
  </tr>
  <tr>
    <th width="50%" align="center">❌ Error Handling (Offline)</th>
    <th width="50%" align="center">👤 Profile & Settings</th>
  </tr>
  <tr>
    <td align="center"><img src="assets/ss4.jpeg" width="250"></td>
    <td align="center"><img src="assets/ss6.jpeg" width="250"></td>
  </tr>
</table>

---

## 👩‍💻 Developer Info

| Detail | Keterangan |
| :--- | :--- |
| **Nama** | Anisah Octa Rohila |
| **NIM** | 123140137 |
| **Program Studi** | Teknik Informatika — Institut Teknologi Sumatera (ITERA) |
| **Mata Kuliah** | IF25-22017 — Pengembangan Aplikasi Mobile RB |
| **Tugas** | Pertemuan 9 - Integrasi AI API |