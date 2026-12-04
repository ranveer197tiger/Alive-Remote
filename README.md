# Alive Remote

A black-themed Android remote-support starter project.

## Build
Push to `main` or run **Actions → Build Android APK → Run workflow**. Download the `Alive-Remote-debug-apk` artifact from the completed workflow.

## Current build
- Android screen-capture consent using the system MediaProjection prompt.
- Foreground service with a persistent notification while capture permission is active.
- In-app Stop Sharing control.
- Black UI with purple accents.

## Not implemented yet
This starter does **not** transmit the screen to another phone and does not provide remote touch/keyboard input. A secure remote session still needs an authenticated signaling service and encrypted real-time transport. Remote input must remain visible and require the device owner's explicit approval.

## Requirements
Android 6.0+; Android 13+ may ask for notification permission.
