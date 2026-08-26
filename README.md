# Study Life Mobile (Android)

Open this folder in Android Studio, allow it to install the requested Android SDK/Gradle components, then use **Build > Build APK(s)**.

On the phone:

1. Grant Usage Access and location permission.
2. Enter the desktop dashboard's Wi-Fi address (for example `192.168.1.10:9876`).
3. Start phone tracking.

The app uses Android's Usage Access permission to summarize foreground app use. Packages containing `youtube` are sent as **Wasted**. GPS is only collected after permission is granted. It runs as a visible foreground service, so Android shows an ongoing tracking notification.

The desktop dashboard needs a local sync endpoint at the configured address before it can receive these records. No data is sent to any third-party server.
