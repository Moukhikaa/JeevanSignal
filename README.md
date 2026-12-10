# JeevanSignal

**Emergency reporting for communities when ordinary networks are unreliable.**

[Open the live prototype](https://jeevansignal.vercel.app/) · Team IYKYK

JeevanSignal is a mobile-first emergency reporting prototype for people affected by floods, cyclones, landslides, and other disasters. It helps a person describe an emergency, review the details, and save a report locally. The interface supports English, Hindi, and Telugu.

## What you can explore

- **Report an emergency:** speak when browser speech recognition is available, or type a description. Review and edit the recognized text and details before saving.
- **Add the key details:** emergency type, people needing help, injuries or medical needs, and GPS coordinates or a place name.
- **Save locally:** reports stay in the current browser on the current device. The app shell is cached so it can reopen after its first load.
- **See the responder view:** the dashboard shows reports stored in that browser, including their status and a schematic map.
- **Try the relay demo:** nearby-device discovery and message forwarding are clearly labeled simulations.
- **Explore the 3D interface:** a CSS 3D signal globe, a pointer-responsive atmospheric background, orbital shapes, and depth effects on cards and controls. No external graphics library or API key is required.

Choose **Explore a sample alert** to open fictional example data without recording a real emergency. You can edit it, but it is only saved if you confirm.

## Run it locally

You need Docker Compose. From the project root, run:

```sh
docker compose up
```

Open [http://localhost:3000](http://localhost:3000). Stop the container with `Ctrl+C` (or run `docker compose down` in another terminal). The Compose file serves the static app with Nginx on port 3000. No `.env` file, account, or secret key is needed. Docker may need to download the Nginx image the first time.

## Try the reporting flow

1. Select English, Hindi, or Telugu.
2. Choose **Explore a sample alert** or tap **Tap and Speak** to start a report.
3. If speech recognition is available in your browser, allow microphone access; otherwise, type the report.
4. Review and correct the emergency type, number of people, injury information, and location.
5. Confirm the spoken summary to save the report on this device.
6. Open **Offline relay** to inspect the simulated discovery and forwarding flow.
7. Open **Rescue dashboard** to review reports saved in this browser.

## Data, privacy, and prototype limits

- Web reports and relay history are stored in browser storage. They are not uploaded or synchronized to another device or responder.
- Voice recognition and text-to-speech depend on browser and device support. Speech recognition may need internet access; manual text entry remains available.
- GPS requires permission and a supported secure context. A village, landmark, or address can be entered instead.
- Bluetooth, Wi-Fi Direct, SMS delivery, a rescue gateway, and a connected responder service are **not implemented**. Demo actions do not mean a message reached another phone or a rescue centre.
- The dashboard map is schematic, not a navigation map.
- JeevanSignal supports emergency response; it does not replace official services. In India, call **112** when phone service is available.

## Android development track

The separate native Android prototype is in [`android-app/`](android-app/README.md). It supports reviewed reports and encrypted local storage using Android Keystore and SQLite. Nearby-device relay, speech recognition, GPS, and responder delivery are not implemented in that build.

## Technology

- **Web:** HTML, CSS, and JavaScript; browser storage; service worker; Nginx in Docker.
- **Visual effects:** CSS 3D transforms and gradients, with reduced-motion support.
- **Android:** Java, SQLite, and Android Keystore.
- **Hosting:** [Vercel](https://jeevansignal.vercel.app/).


