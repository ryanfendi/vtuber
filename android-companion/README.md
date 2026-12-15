# PNGTuber Streamer (Android companion)

An Android prototype that captures the device display and microphone, then sends them to an RTMP/RTMPS ingest using RootEncoder.

## Requirements
- Android 8.0+ (API 26+)
- JDK 17
- Android SDK 35
- Internet connection for Gradle dependencies and live streaming

## Build in AndroidIDE
1. Open the `android-companion` folder as a Gradle project.
2. Allow Gradle sync to download the Android Gradle Plugin, AndroidX and RootEncoder.
3. Build the `app` debug APK from the Build menu.
4. Install the APK and grant microphone permission when requested.

## First test (YouTube)
1. In YouTube Studio, create a test stream and copy the RTMPS server URL and stream key.
2. Paste the complete ingest URL into PNGTuber Streamer. Keep the key secret.
3. Open `https://pngtuber.web.id/#live` in the browser and prepare the scene.
4. Use fullscreen preview, enable Do Not Disturb, and hide sensitive notifications.
5. Return to PNGTuber Streamer, tap Start screen stream, and approve Android's screen-capture prompt.
6. Confirm the preview in YouTube Live Control Room before making a stream public.

## TikTok
TikTok streaming is only possible when TikTok provides your account with a server URL and stream key. Eligibility and availability vary by account and region. The app cannot unlock RTMP access.

## Important prototype limitations
- Android MediaProjection captures the entire device display, not only the web canvas. Notifications and other apps may appear if you switch away. Use Do Not Disturb and prepare the scene before starting.
- This is a basic proof-of-concept. It has not been built or tested on the user's Android phone in this workspace.
- It does not yet provide a native compositor that imports the website's local IndexedDB assets. The capture method streams the browser display as shown.
- The RTMP/RTMPS URL is held in the Activity/service intent only and is not deliberately persisted.
- Test privately/unlisted first. Never share a stream key.

## Technology
RootEncoder 2.8.1, Apache-2.0: https://github.com/pedroSG94/RootEncoder
