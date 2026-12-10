# JeevanSignal

JeevanSignal is a mobile-first emergency reporting prototype for communities affected by floods, cyclones, landslides, and other disasters. The interface supports English, Hindi and Telugu, keeps reports in browser storage, and labels nearby-device relay and responder acknowledgements as simulations.

The interface uses an interactive CSS 3D signal globe, a pointer-responsive 3D atmosphere behind every screen, and tactile depth on cards and controls. These effects work without downloading a graphics library or needing a network connection. People can start a real report or open a clearly marked fictional sample journey to explore report review and local saving.

## Native Android development

The first real-device development track is in [`android-app/`](android-app/README.md). It currently builds an Android app that creates reviewed reports and encrypts them into local storage. Real nearby-phone relay and responder delivery are still being developed; the Android app labels those capabilities honestly.

## Start the app

From this folder, run the command:

    docker compose up

Then open http://localhost:3000. Docker Compose serves the app on port 3000. Stop it with Ctrl+C.

The app has no API keys, environment file, backend, or runtime service dependency. The Docker host needs the Nginx image available locally or internet access to download it once.

## Try the reporting journey

1. Choose English, Hindi, or Telugu on the home screen.
2. Choose **Explore a sample alert** for a fictional pre-filled report, or tap **Tap and Speak** to start a new report.
3. If your browser offers speech recognition, allow microphone access and start recording. Otherwise, type in the transcript box.
4. Check the emergency type and fill in the number of people, injuries (or “none known”), and a village, landmark, address, or GPS location. Correct any mistaken detail.
5. Review the spoken and on-screen summary and confirm to save the report on this device.
6. Open Offline relay, start the demo scan, and select Relay (simulate). The report remains stored locally. This does not connect to another phone or rescue centre.
7. Open Rescue dashboard to view the report, filter the local queue, and try the local demo acknowledgement.
## Prototype boundaries

- Reports and relay history use this browser local storage; they are not synced or transmitted. After the app has been opened once, a service worker caches the app shell so it can reopen without internet.
- Voice recognition and text-to-speech depend on browser and device support. Browser speech recognition may need internet and may not work offline. Manual text entry and local saving do not use speech recognition.
- GPS requires browser permission and a supported secure context. A village, landmark, or address can be entered when GPS is unavailable.
- Bluetooth, Wi-Fi Direct, SMS delivery, a rescue gateway, and authorized responder access are not implemented. Demo actions never mark a report as delivered to a rescue centre.
- The dashboard map is schematic. It places a pin only when a report has GPS coordinates and is not a navigation map.
- JeevanSignal supports emergency response; it does not replace official services. In India, call 112 when phone service is available.

## Team

IYKYK · Gorji Moukhika · Guruja Vignesh

