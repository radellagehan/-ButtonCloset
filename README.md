# Button Closet - Outfit Planner & Closet Manager

**Button Closet** is a native Android mobile application built with Java and Firebase. It helps users organize their wardrobe, design outfits for various occasions, and store their outfit planner history securely in the cloud.

---

## 🌟 Features

- **Authentication System**:
  - Email & Password registration (`RegisterActivity`).
  - User sign-in (`LoginActivity`) with Password show/hide toggle.
  - Automatic login session persistence (`FirebaseAuth.getCurrentUser()`).
  - Secure sign-out with activity stack reset.

- **Interactive Outfit Planner & Live Preview**:
  - Live character preview (`GirlView`) inside a styled stage (`ArenaView`).
  - Custom dress-up preview that updates dynamically as the user changes hair, color, shoes, accessories, or sparkle levels.
  - Interactive touch animations: character twirl and sparkle bursts (`SparkleView`).

- **Outfit Management (CRUD with Cloud Firestore)**:
  - **Create**: Save newly styled outfits to Cloud Firestore (`users/{uid}/outfits/{id}`).
  - **New Outfit / Form Reset**: Clear form inputs and reset edit state (`editingOutfitId = null`) via `+ New ✨` or `Back to plain & sleepy` button to allow designing multiple new outfits without overwriting existing ones.
  - **Read**: View personal saved outfit history sorted by newest (`HistoryActivity`).
  - **Update**: Edit existing outfits directly in the planner without creating duplicate documents, preserving original creation date (`createdAt`) while updating `updatedAt`.
  - **Delete**: Remove outfits with a confirmation `AlertDialog`.
  - **Search & Filter**: Client-side name search in the history view (`EditText` filter).

- **Social Sharing**:
  - Share outfit details (name, theme, hair, color, shoes, accessories, sparkle level) along with the rendered character preview PNG image (`GirlView`) to other apps via implicit Intent (`ACTION_SEND`) using AndroidX `FileProvider` (`image/png`).

---

## 🛠️ Tech Stack & Dependencies

- **Language**: Java
- **Target SDK**: Android 37 (Min SDK 24 / Android 7.0 Nougat)
- **Build System**: Gradle 9.5.0 with Android Gradle Plugin (AGP) 9.3.3
- **Database & Auth**:
  - Firebase Authentication (`com.google.firebase:firebase-auth`)
  - Cloud Firestore (`com.google.firebase:firebase-firestore`)
- **UI Components**:
  - AndroidX AppCompat & ConstraintLayout
  - RecyclerView (`androidx.recyclerview:recyclerview`)
  - Material Components (`com.google.android.material`)

---

## 🎓 Course Requirement Mapping

| Requirement | Implementation Detail | Associated Files |
| :--- | :--- | :--- |
| **Intent & Activity Navigation** | Multi-activity architecture with explicit Intents (`LoginActivity` → `RegisterActivity` / `MainActivity` → `HistoryActivity`) and extra data (`outfitId`, `userName`). Implicit Intent for sharing outfit text and character preview PNG image via `FileProvider` (`ACTION_SEND`). | `LoginActivity.java`<br>`RegisterActivity.java`<br>`MainActivity.java`<br>`HistoryActivity.java`<br>`AndroidManifest.xml` |
| **Form Components** | • `EditText` (Outfit Name, Full Name, Email)<br>• Password Input (`inputType="textPassword"` with toggle)<br>• `Spinner` (Outfit Theme/Occasion)<br>• `RadioButton`s (Hairstyle, Hair Color, Shoes)<br>• `CheckBox`es (Accessories)<br>• `SeekBar` (Sparkle Level 0–100)<br>• `Button`s (Save, Share, Reset, History, Logout, + New) | `activity_main.xml`<br>`activity_login.xml`<br>`activity_register.xml`<br>`MainActivity.java` |
| **Cloud Database** | Firebase Authentication for user accounts and Cloud Firestore for NoSQL user outfit storage (`users/{uid}/outfits/{id}`). | `Outfit.java`<br>`MainActivity.java`<br>`HistoryActivity.java` |
| **Design Aesthetics & Workflow** | Custom gingham, linen, stitched border, and button-themed UI controls (`TagLayout`, `PartyBackground`, `OptionRadioButton`, `OptionCheckBox`). | `res/drawable/`<br>`res/values/styles.xml` |

---

## 📁 Project Structure

```
com.example.buttoncloset
├── ArenaView.java        # Custom stage container with twinkling stars and stickers
├── FlowLayout.java       # Custom auto-wrapping layout for outfit description chips
├── Gfx.java              # Helper for gingham/dot shader patterns and star shapes
├── GirlView.java         # Vector dress-up character preview canvas renderer
├── HistoryActivity.java  # RecyclerView list for saved outfits with search filter & image share
├── LoginActivity.java    # User authentication sign-in screen
├── MainActivity.java     # Main outfit design form, preview stage, editor & image share
├── OptionGroup.java      # Legacy grid view utility for button selections
├── Outfit.java           # Data model for Firestore outfit documents
├── OutfitAdapter.java    # RecyclerView adapter with Edit, Delete, and Share actions
├── PartyBackground.java  # Custom gingham background drawable
├── RegisterActivity.java # User account registration screen
├── SparkleView.java      # Touch-triggered star particle overlay
├── SwirlView.java        # Custom decorative top banner view
├── TagLayout.java        # Stitched garment tag FrameLayout container
└── TitleView.java        # Custom title text view with stitched button lettering
```

---

## 🗄️ Firestore Data Structure

Collection Path: `users/{userId}/outfits/{outfitId}`

| Field Name | Type | Description |
| :--- | :--- | :--- |
| `id` | `String` | Document ID |
| `userId` | `String` | Firebase Auth UID of the owner |
| `name` | `String` | Outfit name / title |
| `theme` | `String` | Selected theme key (`picnic`, `disco`, `fairy`, etc.) |
| `hair` | `String` | Selected hairstyle key (`buns`, `pigtails`, `bow`, etc.) |
| `color` | `String` | Selected hair color key (`brown`, `black`, `pink`, etc.) |
| `shoe` | `String` | Selected shoe type key (`auto`, `sneaker`, `mj`, etc.) |
| `accessories` | `List<String>` | List of selected accessory keys (`crown`, `heart`, etc.) |
| `sparkleLevel` | `number` (int) | Sparkle level (0 to 100) |
| `createdAt` | `number` (long) | Epoch timestamp (ms) when outfit was first created |
| `updatedAt` | `number` (long) | Epoch timestamp (ms) when outfit was last updated |

---

## 🚀 How to Run the Project

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/radellagehan/-ButtonCloset.git
   cd ButtonCloset
   ```

2. **Open in Android Studio**:
   - Launch Android Studio (Ladybug or newer recommended).
   - Select **Open** and choose the `ButtonCloset` root folder.

3. **Gradle Sync**:
   - Allow Android Studio to complete Gradle sync automatically.

4. **Run the App**:
   - Select an Android Emulator or connected physical device (Min SDK 24 / Android 7.0+).
   - Click **Run 'app'** (`Shift + F10`).

---

## 🔥 Firebase Setup Instructions

To connect your own Firebase backend:

1. Go to [Firebase Console](https://console.firebase.google.com/) and create a new project.
2. Add an Android App with package name `com.example.buttoncloset`.
3. Download `google-services.json` and place it in the `app/` directory (`ButtonCloset/app/google-services.json`).
4. Enable **Email/Password** under **Authentication > Sign-in method**.
5. Create a **Cloud Firestore Database**.
6. In Cloud Firestore **Rules**, paste the rules from `firestore.rules`:
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /users/{userId}/{document=**} {
         allow read, write: if request.auth != null && request.auth.uid == userId;
       }
     }
   }
   ```

---

## 👥 Team Members

- **Course**: Mobile Application Development
- **Team**:
  - Dian Fifi Nabila - 012202500079
  - Radella Hafiza Gehan - 012202500023
  - Syalu Khanza Azzahra - 012202500019

---

## ⚠️ Known Limitations

- Requires an active internet connection for Firebase Authentication and Cloud Firestore operations.
- User profiles and saved outfits are scoped strictly per-account and require sign-in.
