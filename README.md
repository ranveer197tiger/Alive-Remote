# Alive Remote

An Android screen-sharing tool for trusted people on the same local Wi-Fi network.

## Build the APK
Push to `main` or run **Actions → Build Android APK → Run workflow**. Download the `Alive-Remote-debug-apk` artifact from the completed workflow.

## Current features
- Android's system MediaProjection consent prompt on the phone being shared.
- Visible foreground notification and an in-app Stop Sharing button.
- Live screen viewing over the same Wi-Fi network using a temporary six-digit session PIN.
- Viewer can connect from a browser or from Alive Remote's viewer form.
- Black and purple interface.

## Use it
1. Install the APK on both Android phones and connect them to the same Wi-Fi.
2. On the phone being viewed, open Alive Remote, tap **Start screen sharing**, and approve Android's system prompt.
3. Share the displayed local address and six-digit PIN with the intended viewer.
4. On the viewer phone, enter the address and PIN and tap **Connect in browser**.
5. Tap **Stop sharing** on the shared phone to end the session.

## Important limitations
This build is local-network, view-only screen sharing. It does not work across the public internet and does not send remote taps, swipes, or keyboard input. The PIN is a basic session gate, not a replacement for end-to-end encryption. Do not use it on untrusted networks or share the PIN publicly. Remote input would need a separate, explicit accessibility-consent flow and stronger authenticated encrypted transport.
