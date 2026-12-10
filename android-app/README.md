# JeevanSignal Android app

This Android app is the first native release track for JeevanSignal. It keeps the Round 2 web demo intact while replacing simulated local persistence with a native, encrypted offline report store.

## Current build

- Create a report in English, Hindi, or Telugu.
- Review the emergency type, description, number of people, injuries, and place name before saving.
- Encrypt the report body with AES-GCM using a key held by Android Keystore, then store it in SQLite on this phone.
- Browse saved reports with a unique ID, timestamp, and **Saved Offline** status.
- No internet, server, API key, or account is needed for this first slice.
- The app explicitly says when radio relay is not available. It does not claim that a responder received a report.

Speech recognition, GPS, Bluetooth/Wi-Fi Direct forwarding, SMS delivery, and the responder service are not implemented yet. This build is for engineering and field usability work, not emergency deployment. Keep using official emergency services; in India call 112 when phone service is available.

## Open and build

Open this `android-app` folder in Android Studio and let it install any missing Android SDK components. Then use **Build > Build APK(s)**. The project uses Android Gradle Plugin 8.12.0, Gradle 8.13, compile SDK 36, and minimum SDK 26.

To install on a USB-connected Android phone after enabling developer options and USB debugging, use this PowerShell command:

```text
.\gradlew.bat installDebug
```

## Next milestones

1. Install this build on both test phones and check report entry, encryption-backed storage, relaunch persistence, language changes, and accessibility with the team.
2. Implement explicit, permission-based nearby discovery and one-hop transfer on Android. Compare BLE for small payloads with Wi-Fi Direct for transfer sessions; confirm device compatibility on the two test phones before selecting a transport.
3. Add a signed message envelope, stable report IDs, duplicate suppression, bounded forwarding, receipt acknowledgements, and retry behavior. Keep delivery states separate: saved locally, transfer accepted by a nearby phone, and acknowledged by a trusted responder gateway.
4. Build an authenticated responder service and dashboard with a partner organization. Add consent, role-based access, audit history, retention, and report deletion before handling pilot data.
5. Add optional speech input only where tested language support exists. Keep manual entry and local saving available when recognition or networks fail.
6. Run a small, supervised pilot with community and responder partners before making operational claims.
