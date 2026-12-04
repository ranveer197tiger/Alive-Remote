# Alive Remote

An Android screen-sharing and touch-support tool for trusted people on the same local Wi-Fi network.

## Build the APK
Push to `main` or run **Actions → Build Android APK → Run workflow**. Download the `Alive-Remote-debug-apk` artifact from the completed workflow.

## Features
- Android's system MediaProjection consent prompt on the phone being shared.
- Visible foreground notification and an in-app Stop Sharing button.
- Live screen viewing over the same Wi-Fi network using a temporary six-digit session PIN.
- Remote taps and swipes from the viewer's browser.
- Remote touch input works only after the phone owner manually enables the app's Accessibility service in Android Settings.
- Black and purple interface.

## Use it
1. Install the APK on both Android phones and connect them to the same Wi-Fi.
2. On the phone being viewed, tap **Enable touch control (Accessibility)** and manually enable **Alive Remote touch control** in Android Accessibility settings. This permission is powerful; enable it only if you understand and want the feature.
3. Return to Alive Remote, tap **Start screen sharing**, and approve Android's system screen-capture prompt.
4. Share the displayed local address and six-digit PIN with the intended viewer.
5. On the viewer phone, open the address in a browser and enter the PIN. Tap or swipe directly on the displayed screen to send the gesture.
6. Tap **Stop sharing** on the shared phone to end the session.

## Safety and limitations
- Both phones must be on the same trusted local Wi-Fi network. This is not an internet relay.
- The phone owner must manually enable Android Accessibility and separately approve screen capture. Android displays an ongoing foreground notification while sharing.
- The phone owner can stop the session at any time by pressing **Stop sharing** or disabling the Accessibility service.
- This prototype sends taps and swipes only. It does not remotely type passwords or bypass lock screens.
- The local-network PIN is a basic access gate, not end-to-end encryption. Do not use on public or untrusted Wi-Fi and do not share the PIN publicly.
