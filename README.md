# AcadHub - Student Productivity & Management System

## 1. Title Page
**Project Title:** AcadHub  
**Student Name:** Navya Rangwani  
**Class and Roll Number:** [Insert Class] / [Insert Roll Number]  
**Course Name:** [Insert Course Name]  
**Subject Teacher Name:** [Insert Teacher Name]  
**Subject Teacher Signature:** ____________________  
**Submission Date:** October 26, 2023  

---

## 2. Abstract
**Overview:** AcadHub is a comprehensive mobile application designed to streamline the academic life of students. It serves as a unified platform for managing daily educational tasks.  
**Problem Addressed:** Students often struggle with fragmented tools for tracking assignments, notes, and schedules, leading to disorganization and missed deadlines.  
**Proposed Solution:** A centralized Android application that integrates assignment tracking, study notes management, and a weekly timetable.  
**Technologies Used:** Android Studio (Java), Firebase Authentication, Cloud Firestore, Material Design 3, Preference Manager.  
**Key Outcomes:** Improved organizational efficiency, better time management for students, and a clean, distraction-free study environment.

---

## 3. Introduction
**Background:** In the digital age, educational management has shifted from physical planners to mobile solutions. However, many apps are either too complex or lack essential integrated features.  
**Importance:** Mobile applications in the education domain provide on-the-go access to vital academic data, ensuring students remain productive regardless of their location.  
**Motivation:** The project was motivated by the need for a "premium coaching" themed UI that provides a calming, focused environment for academic work.  
**Scope:** The project covers user authentication, personalized dashboards, and modular management of assignments, notes, and schedules.

---

## 4. Problem Statement
“Students face difficulty in managing multiple academic responsibilities simultaneously. Existing solutions often lack a cohesive interface for tracking assignments alongside their timetable and study materials, leading to increased academic stress and reduced productivity.”  
**Target Users:** School and college students, coaching institute attendees.  
**Challenges:** Fragmented data, lack of real-time cloud sync, and cluttered user interfaces.

---

## 5. Objectives
- To design a user-friendly, "calm turquoise" themed mobile application.
- To implement secure user authentication using Firebase.
- To provide real-time data storage and synchronization for academic records.
- To integrate a dynamic weekly timetable and assignment tracker.
- To ensure a professional UI/UX with smooth navigation and dark mode support.

---

## 6. Literature Survey / Related Work
**Existing Apps:** Google Keep, Notion, and various Timetable apps.  
**Comparison:** While apps like Notion are powerful, they have a steep learning curve. Google Keep is too generic for structured academic tracking.  
**Limitations:** Most existing free solutions lack a dedicated "Student-First" specialized UI and integrated cloud-backed role-based management (Student/Teacher).

---

## 7. Proposed System
AcadHub proposes a modular approach:
- **Unified Dashboard:** A single view for all academic activities.
- **Assignment Manager:** Categorized tracking of tasks.
- **Study Notes Library:** Quick access to educational resources.
- **Weekly Timetable:** A clear visualization of the daily schedule.
- **Cloud Integration:** All data is securely stored in Firebase, allowing access across devices.

---

## 8. System Architecture
**UI Layer:** Material Components (Activities & Fragments).  
**Business Logic:** Java-based Controllers handling user interactions and data flow.  
**Backend:** Firebase Authentication for security.  
**Database:** Google Cloud Firestore (NoSQL) for storing user profiles and academic data.  

---

## 9. Methodology
**Development Approach:** Agile Methodology was used, focusing on iterative development and frequent UI/UX refinements.
**Plan:**
1. Requirements Gathering & UI Wireframing.
2. Firebase Integration and Authentication Setup.
3. Feature Development (Dashboard, Assignments, etc.).
4. UI/UX Polishing (Premium Theme implementation).
5. Testing and Bug Fixing.

---

## 10. Implementation Details
### Modules:
- **User Authentication:** Login and Registration using Firebase Auth.
- **Dashboard:** Core navigation hub using `MaterialCardView`.
- **Firestore Integration:** Syncing user roles and names.
- **Theme Engine:** Implementation of "Calm Turquoise" light mode and a specialized dark mode.

### Code Snippet (Edge-to-Edge & Insets):
```java
ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout), (v, insets) -> {
    var systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
    return insets;
});
```

---

## 11. Test Cases
| Test Case ID | Description | Input | Expected Output | Actual Output | Status |
|---|---|---|---|---|---|
| TC01 | User Login | Valid Credentials | Redirect to Dashboard | Redirected to Dashboard | PASS |
| TC02 | Registration | New User Data | Account Created in Firebase | Account Created | PASS |
| TC03 | Fragment Load | Click "Notes" | Display Notes Fragment | Notes Fragment Displayed | PASS |
| TC04 | Theme Toggle | Toggle Switch | UI Colors Change | Background & Cards Update | PASS |

---

## 12. Results and Discussion
**Observations:** The application provides a smooth, lag-free experience. The "Calm Turquoise" theme significantly improves focus.  
**Challenges:** Handling window insets for Edge-to-Edge display was initially difficult but solved using `ViewCompat`.  
**Limitations:** Currently, the app requires an active internet connection for data syncing.  
**Future Enhancements:** Offline mode support, Push Notifications for upcoming assignments, and Teacher-Student collaborative modules.

---

## 13. Conclusion
AcadHub successfully provides a professional and minimalist platform for students to manage their academic lives. The integration of modern UI/UX principles with a robust Firebase backend ensures that the application is both beautiful and functional.

---

## 14. References
1. Android Developers Documentation (developer.android.com)
2. Firebase Documentation (firebase.google.com/docs)
3. Material Design Guidelines (m3.material.io)
