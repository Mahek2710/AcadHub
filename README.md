# 📚 AcadHub – Academic Management App

AcadHub is a comprehensive Android application designed to streamline academic life for students and teachers. It brings assignments, notes, timetable, attendance, and productivity tools into a single unified platform.

---

## 🚀 Features

- 📌 **Assignment Tracker**  
  Create, manage, and track assignments with deadlines and reminders.

- 📝 **Study Notes Library**  
  Store and access notes with PDF viewing support.

- 📅 **Weekly Timetable**  
  Organize and manage class schedules efficiently.

- 📊 **Attendance Management**  
  Track attendance with percentage visualization.

- 🔥 **Study Streaks (Gamification)**  
  Maintain daily study consistency with streak tracking.

- 🔔 **Push Notifications**  
  Get reminders for deadlines and important updates via Firebase Cloud Messaging.

- ☁️ **Real-time Cloud Sync**  
  Sync data across devices using Firebase Firestore.

- 📴 **Offline Support**  
  Access data without internet using Room Database.

- 👩‍🏫 **Role-Based System**  
  Separate interfaces for Students and Teachers.

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java |
| IDE | Android Studio |
| UI | Material Design 3 |
| Backend | Firebase Authentication |
| Database (Cloud) | Firebase Firestore |
| Database (Local) | Room (SQLite) |
| Background Tasks | WorkManager |
| Notifications | Firebase Cloud Messaging |

---

## 🏗️ Architecture

AcadHub follows a **Layered Architecture**:

- **Presentation Layer** – Activities, Fragments, UI Components
- **Business Logic Layer** – Controllers, Workers, Helpers
- **Local Data Layer** – Room Database
- **Cloud Data Layer** – Firebase Auth + Firestore

This ensures scalability, maintainability, and clean separation of concerns.

---

## ⚙️ Setup & Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/YOUR_USERNAME/AcadHub.git
   ```

2. Open the project in **Android Studio**

3. Add your Firebase configuration:
   - Place `google-services.json` inside the `/app` folder

4. Sync Gradle

5. Run the app on an emulator or physical device

> 🔐 **Important Notes**
> - `google-services.json` is not included for security reasons.
> - You must configure your own Firebase project.

---

## 📈 Future Enhancements

- 🤖 AI Study Assistant
- 💬 Teacher–Student Messaging
- 📤 Assignment Submission Portal
- 📊 Performance Analytics Dashboard
- 📅 Google Calendar Integration

---

## 👩‍💻 Contributors

- Mahek Hingorani - 18
- Navya Rangwani - 43
- Khushi Sadhuramani - 44

---

## 📄 License

This project is for academic purposes.
