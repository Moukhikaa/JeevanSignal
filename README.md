# JeevanSignal

JeevanSignal is a mobile-first prototype for recording emergency reports when a phone has no internet connection. It supports English, Hindi and Telugu, keeps reports in the browser local storage, and labels nearby-device relay and responder acknowledgements as simulations.

## Start the app

From this folder, run the command:

    docker compose up

Then open http://localhost:3000. Docker Compose serves the app on port 3000. Stop it with Ctrl+C.

The app has no API keys, environment file, backend, or runtime service dependency. The Docker host needs the Nginx image available locally or internet access to download it once.

## Try the reporting journey

1. Choose English, Hindi, or Telugu on the home screen.
2. Tap Tap and Speak. If your browser offers speech recognition, allow microphone access and start recording. Otherwise, type in the transcript box.
3. Check the emergency type and fill in the number of people, injuries (or “none known”), and a village, landmark, address, or GPS location. Correct any mistaken detail.
4. Tap Confirm and save offline, review the spoken and on-screen confirmation, then confirm to save on this device.
5. Open Offline relay, start the demo scan, and select Relay (simulate). The report remains stored locally. This does not connect to another phone or rescue centre.
6. Open Rescue dashboard to view the report, filter the local queue, and try the local demo acknowledgement.

## Prototype boundaries

- Reports and relay history use this browser local storage; they are not synced or transmitted. After the app has been opened once, a service worker caches the app shell so it can reopen without internet.
- Voice recognition and text-to-speech depend on browser and device support. Browser speech recognition may need internet and may not work offline. Manual text entry and local saving do not use speech recognition.
- GPS requires browser permission and a supported secure context. A village, landmark, or address can be entered when GPS is unavailable.
- Bluetooth, Wi-Fi Direct, SMS delivery, a rescue gateway, and authorized responder access are not implemented. Demo actions never mark a report as delivered to a rescue centre.
- The dashboard map is schematic. It places a pin only when a report has GPS coordinates and is not a navigation map.
- JeevanSignal supports emergency response; it does not replace official services. In India, call 112 when phone service is available.

## Team

IYKYK · Gorji Moukhika · Guruja Vignesh
