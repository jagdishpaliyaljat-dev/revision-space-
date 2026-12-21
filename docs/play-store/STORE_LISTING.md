# Play Store Listing Pack — SmartRevise

**Package Name:** `com.smartrevise.app`  
**Category:** Education  
**Content Rating Target:** Everyone  
**Contains Ads:** No *(update if you later add AdMob)*  
**In-App Purchases:** No *(update if you later add Play Billing)*

---

## 1. App Title (max 30 chars)
```
SmartRevise
```
*(11 / 30 characters)*

## 2. Short Description (max 80 chars)
```
Revise smarter with spaced repetition, focus timer, streaks & exam tracking.
```
*(76 / 80 characters)*

## 3. Full Description (max 4000 chars)
```
SmartRevise helps students remember more in less time using science-backed spaced repetition, focused study sessions, and clear progress tracking.

Whether you are preparing for competitive exams, school boards, or university tests, SmartRevise keeps your entire revision schedule organized in one calm, distraction-free workspace.

KEY FEATURES

• Smart Spaced Repetition (SRS)
Automatically schedules topic revisions using proven spacing intervals (1, 3, 7, 14, and 30 days) so important concepts stay fresh before exam day.

• Subjects, Chapters & Topics
Organize your full syllabus cleanly by subject, chapter, and topic. Track difficulty, priority, completion percentage, and revision history.

• Focus Timer & Daily Goals
Stay consistent with built-in Focus, Study, and Revision timer modes. Hit your daily study targets to build streaks and earn reward coins.

• Exam Countdown & Test Tracker
Add upcoming exam dates, monitor days remaining, and log mock test marks with accuracy percentages.

• Offline-First & Cloud Sync
Study anywhere—even without internet. Your subjects and logs work locally on your device, and signing in with Google keeps your account backed up across devices.

• Smart Reminders & Analytics
Get timely daily revision reminders and view clear insights into your study time, focus sessions, and completed topics.

• Preloaded Sample Workspace
First-time users get a ready-to-explore demo syllabus with one-tap Keep & Edit or Clear Demo controls.

Download SmartRevise and turn daily revision into a simple, winning habit.
```

## 4. Release Notes — v1.0.0 (First Release)
```
Welcome to SmartRevise v1.0.0!
• Guided first-launch onboarding walkthrough
• Smart spaced repetition scheduler (1-3-7-14-30 days)
• Preloaded sample demo workspace (edit or clear anytime)
• Focus timer, daily streaks, test tracker, and analytics
• Google Sign-In cloud sync and full offline support
• Redesigned sleek bottom navigation & smooth motion
```

## 5. Data Safety Form — Quick Reference Answers
- **Does your app collect or share any of the required user data types?** → **Yes**
- **Is all user data encrypted in transit?** → **Yes** (HTTPS/TLS)
- **Do you provide a way for users to request that their data be deleted?** → **Yes** (via support email; add delete-request URL once hosted)
- **Data types collected (App functionality / Account management):**
  - Personal info → **Name** (Collected, Optional, Not shared)
  - Personal info → **Email address** (Collected, Optional, Not shared)
  - Personal info → **User IDs** (Collected, Optional, Not shared)
  - Photos and videos → **Photos** (Collected, Optional — profile avatar only, Not shared)
  - App activity → **App interactions** (Collected, Not shared — streaks/study logs)
- **Financial info / Location / Contacts / SMS / Health:** → **No**

## 6. Store Graphics Checklist
- [ ] **App Icon:** `512 × 512 px` PNG (32-bit, max 1 MB, no rounded corners)
- [ ] **Feature Graphic:** `1024 × 500 px` PNG or JPEG
- [ ] **Phone Screenshots:** Minimum 2 (recommended 4–6, 9:16 portrait):
  1. Splash / Onboarding walkthrough
  2. Home Dashboard (due revisions & streak)
  3. Subjects & Topics syllabus list
  4. Focus Timer
  5. Profile & Analytics

## 7. Before Submitting in Play Console
- [ ] Host `PRIVACY_POLICY.md` at a public `https://` URL (e.g., GitHub Pages or `dishapyq.online/smartrevise-privacy`).
- [ ] Replace `support@smartrevise.app` with your real monitored support email.
- [ ] Create and back up your release upload keystore (`my-upload-key.jks`) and add `UPLOAD_KEYSTORE_B64`, `UPLOAD_STORE_PASSWORD`, `UPLOAD_KEY_ALIAS`, `UPLOAD_KEY_PASSWORD` to GitHub Secrets.
- [ ] Register `com.smartrevise.app` in Firebase Console (`revision-space-3dea1`) with both Debug SHA-1 and Upload/Play App Signing SHA-1, then update `FIREBASE_APP_ID` in `.env.example`.
- [ ] Run GitHub Actions **Build Release AAB (Play Store)** to generate `smartrevise-release-aab`.
