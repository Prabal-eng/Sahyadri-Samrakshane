# 🌿 Sahyadri-Samrakshane (Forest Sentinel)

> A citizen-science Android app empowering communities to protect the Western Ghats — India's biodiversity hotspot.

[
[
[
[

***

## 📖 About

The Western Ghats — one of the world's **eight biodiversity hotspots** — face constant threats: forest fires, illegal logging, landslides, and unmonitored wildlife activity. Local trekkers, villagers, and forest workers witness these incidents daily but have **no structured channel** to report them to authorities.

**Sahyadri-Samrakshane** bridges that gap. It is a real-time, GPS-enabled ecological alert reporting tool that lets any citizen act as a **Forest Sentinel** — capturing threats with a photo, auto-tagging GPS coordinates, and using **Gemini AI** to classify the threat type. Reports sync instantly to forest department personnel via Firebase.

***

## ✨ Features

- 📸 **Photo-based Alert Reporting** — Capture and submit ecological threats (fires, logging, landslides, wildlife) with one tap
- 🤖 **AI-Powered Classification** — Gemini Vision API auto-suggests alert type from your photo; user can override
- 📍 **Real-time GPS Tagging** — FusedLocationProviderClient locks precise lat/long coordinates at the time of capture
- 🌐 **Offline-First Architecture** — Alerts saved locally to Room DB; WorkManager auto-syncs when connectivity is restored — zero data loss
- 🔄 **Live Status Tracking** — Track your report: `Reported → Verified → Team Dispatched`
- 📚 **Education Module** — Tips on fire safety, wildlife protocols, and responsible behavior in eco-sensitive zones
- 📋 **Alert History** — View all alerts submitted from your device

***

## 🛠️ Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Kotlin |
| UI Framework | Jetpack Compose |
| Camera | CameraX (`androidx.camera`) |
| Location | FusedLocationProviderClient (Google Play Services) |
| Local Database | Room Database (SQLite) |
| Background Sync | WorkManager with `NetworkType.CONNECTED` constraint |
| Cloud Backend | Firebase Realtime Database |
| AI / GenAI | Gemini Vision API (Google AI) |
| Dependency Injection | Hilt |
| Build Tool | Gradle (Kotlin DSL) |
| Min SDK | Android 8.0 (API Level 26) |

***

## 🔄 Data Flow

```
User opens app
    ↓
Selects New Alert → CameraX captures photo
    ↓
FusedLocationProvider locks GPS coordinates
    ↓
Gemini Vision API analyses photo → suggests alert type
    ↓
User confirms → Alert written to Room DB (status: Pending)
    ↓
WorkManager enqueues upload job (with exponential backoff)
    ↓
Network available → Alert pushed to Firebase (status: Reported)
    ↓
Forest dept updates status → App reflects change in real time
```

***

## 🚀 Getting Started

### Prerequisites

- Android Studio Hedgehog or later
- Android device / emulator running API 26+
- Google account for Firebase and Gemini API access

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/Prabal-eng/Sahyadri-Samrakshane.git
   cd Sahyadri-Samrakshane
   ```

2. **Add Firebase config**
   - Go to [Firebase Console](https://console.firebase.google.com)
   - Create a project and add an Android app with package `com.sahyadri.forestsentinel`
   - Download `google-services.json` and place it in the `app/` directory

3. **Add Gemini API Key**
   - Get your API key from [Google AI Studio](https://aistudio.google.com)
   - Add it to your `local.properties`:
     ```
     GEMINI_API_KEY=your_api_key_here
     ```

4. **Build and run**
   - Open the project in Android Studio
   - Click **Run** or press `Shift+F10`

***

## 📱 Screenshots

> _Coming soon_

***

## 🗺️ Roadmap

- [x] CameraX photo capture
- [x] Real-time GPS tagging
- [x] Gemini Vision API integration
- [x] Room DB offline storage
- [x] WorkManager Firebase sync
- [x] Alert status tracking
- [x] Education module
- [ ] User authentication & role-based access
- [ ] Push notifications to forest authorities
- [ ] Admin web dashboard for forest department
- [ ] Map view of active alerts

***

## 🌍 Expected Impact

- **Environmental Security** — Faster official response to forest fires and illegal logging
- **Disaster Management** — Early landslide reporting can save lives in remote communities
- **Community Empowerment** — Turns local residents into active guardians of their natural environment
- **Digital Governance** — Demonstrates how GenAI and mobile tech can modernize civic reporting

***

## 👨‍💻 Author

**Prabal** — MindMatrix Internship Program, April 2026

***

## 📄 License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.

***

<p align="center">Made with 💚 for the Western Ghats</p>
