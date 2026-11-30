# SecureApp – simple Android chat (Kotlin + Jetpack Compose + Firebase)

Package: `com.qasim.servermsgapp`  ·  Firebase project: `servermsgapp`

## Features
- Sign up / log in with email + password (Firebase Authentication)
- List of all other users
- One-to-one chat with real-time messages (Cloud Firestore)
- Security rules so only the two people in a chat can read it

## Setup (once)

1. **Firebase console → Security → Authentication → Sign-in method** → enable **Email/Password**.
2. **Firebase console → Databases and storage → Firestore Database** → create the database (if not done).
3. Open the **Rules** tab of Firestore, replace everything with the contents of `firestore.rules`, click **Publish**.
4. Open this folder in **Android Studio** (File → Open → `SecureApp`). Let Gradle sync finish.
   `app/google-services.json` is already included.
5. Run the app (green ▶ button).

## Testing the chat
You need **two accounts**. Either:
- run on two emulators / phones and sign up with a different email on each, or
- sign up user A, log out (icon top-right), sign up user B, send a message, then log back in as A.

## Project structure
```
app/src/main/java/com/qasim/servermsgapp/
├── MainActivity.kt
├── data/
│   ├── Models.kt           User, Message
│   └── ChatRepository.kt   all Firebase code
└── ui/
    ├── AppNavigation.kt    login → users → chat
    ├── ViewModels.kt       AuthViewModel, UsersViewModel, ChatViewModel
    ├── LoginScreen.kt
    ├── UsersScreen.kt
    ├── ChatScreen.kt
    └── theme/Theme.kt
```

## Firestore data
```
users/{uid}                              name, email, uid
chats/{uidA_uidB}/messages/{messageId}   senderId, text, timestamp
```

## Troubleshooting
- **"PERMISSION_DENIED"** → you haven't published `firestore.rules`, or you're not logged in.
- **"The query requires an index"** → click the link in Logcat; Firebase creates it for you.
- **Login fails with "CONFIGURATION_NOT_FOUND"** → Email/Password sign-in isn't enabled (step 1).
- Android Studio may suggest upgrading library versions – that's safe to accept.

## Next ideas
- Push notifications (needs Cloud Functions → Blaze plan)
- Last message preview on the chat list, read receipts, typing indicator
- Image messages (Cloud Storage → Blaze plan)
