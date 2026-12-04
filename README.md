# Alive Remote

A lightweight Android remote support application.

Alive Remote enables real-time screen sharing and remote touch interaction between Android devices connected to the same local network.

Designed with a focus on simplicity, transparency, and user consent, it provides a straightforward way to view and interact with another device.

## Features

- **Live Screen Sharing:** Stream the device display in real time.
- **Remote Touch Input:** Send taps and swipe gestures from a connected device.
- **Session Authentication:** Connect using a temporary six-digit session PIN.
- **Permission-Based Access:** Screen sharing requires Android's native screen-capture approval.
- **Accessibility Integration:** Remote touch input requires the device owner's explicit activation of the Accessibility service.
- **Session Management:** Stop an active sharing session directly from the host device.
- **Minimal Interface:** A clean dark interface with purple accents.

## Requirements

- Android 7.0 or later.
- Both devices connected to the same local Wi-Fi network.
- Screen-capture permission on the host device.
- Accessibility permission for remote touch interaction.

## Download and Install

1. Download the project ZIP file from the repository using **Code → Download ZIP**.
2. Open your device's file manager and locate the downloaded ZIP file.
3. Extract the ZIP file.
4. Open the newly extracted folder.
5. Find the **Alive-Remote.apk** file inside the extracted folder.
6. Tap the APK file and follow Android's installation prompts. If Android asks, allow installation from that file manager.

Install the APK on both Android devices.

## Getting Started

1. Enable the Accessibility service on the device that will be controlled.
2. Start a screen-sharing session and approve the Android permission prompt.
3. Share the displayed connection address and session PIN with the intended viewer.
4. Open the connection from the viewer device.
5. Interact with the shared screen using touch gestures.

## Security and Privacy

Screen sharing is initiated by the device owner through Android's native permission system. Remote interaction requires a separately enabled Accessibility service.

An ongoing notification indicates when screen sharing is active. The host device can terminate the session at any time.

**Network limitation:** The current implementation is intended for trusted local networks. It does not provide internet-based remote access or end-to-end encrypted transport. Avoid using it on public Wi-Fi.

## Project Status

Alive Remote is under active development. Features and compatibility may change between releases.

## License

See the repository for licensing information.
