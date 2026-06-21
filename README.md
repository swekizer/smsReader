# smsReader

An Android application that reads incoming SMS messages and pushes them to a backend webhook.

## Features
- Listens for incoming SMS messages.
- Forwards SMS data (sender, message body, timestamp) to a configured backend endpoint.
- Uses a 6-digit sync code to authorize communication with the backend.

## Setup
1. Clone the repository.
2. Open the project in Android Studio.
3. Build and run the app on an Android device or emulator.
4. Enter your 6-digit sync code in the app to pair it with your backend.
5. The app will automatically run in the background to forward SMS messages.

## Permissions
The app requires the following permissions to function:
- `RECEIVE_SMS`
- `READ_SMS`
- `INTERNET`
