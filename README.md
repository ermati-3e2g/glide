# Glide

Glide puts a pair of vertical sliders on the left or right edge of an Android phone. It uses native Android views and a foreground service. No Flutter installation, account, network connection or ongoing ADB connection is needed.

## Install

Download [Glide 1.4 for Android](https://github.com/ermati-3e2g/glide/releases/tag/v1.4) from GitHub Releases. It requires Android 13 or later. Install the signed APK, open Glide and grant its two permissions in Android Settings.

## Screenshots

| Customize the floating controls | Learn the handle gestures |
| --- | --- |
| <img src="docs/images/customize.png" width="320" alt="Glide Customize screen with a Hi-Fi panel preview and nine slider styles"> | <img src="docs/images/gesture-demo.png" width="320" alt="Glide gesture demo showing how to tap the handle to open the panel"> |

The screenshots show Glide’s built-in previews with sample values. Android’s status and navigation bars are cropped out.

## Use

1. Open Glide. Grant **Display over other apps** for the handle and **Modify system settings** for screen brightness. If Android opens a list, select **Glide**. The access section disappears once both are allowed.
2. Switch on **Edge controls**. Pick an edge, set the opacity and choose a timeout.
3. Hold the handle, then drag to move it. Tap it to open the panel. When both sliders are enabled, the speaker stays closest to the selected edge. The sun adjusts brightness.
4. Drag up or down anywhere on a slider. Tap above or below its fill for one step. Outside taps reach the underlying app and dismiss the panel unless you have pinned it.
5. Switch off **Edge controls** to stop the service now. **Start after restart** independently controls startup after the first unlock following a reboot. It defaults to on and requires overlay access. Android can delay startup if background activity is restricted.

## Presets and home screen

Choose **Presets → Save current setup** to name a snapshot. It includes the theme, controls, slider and case styling, opacity, size, timeout, edge, gesture assignments, sensitivity and saved portrait and landscape positions. **Apply** restores a snapshot. Use **Manage** to update, rename or delete it. When upgrading an existing setup to 1.4, Glide saves it as **Before 1.4**. Presets stay on the device. Phone levels, permissions, service status and startup preferences stay independent.

The home preview uses the same panel renderer as the overlay, scaled to fit the landscape illustration on your selected side. The preview and the live panel read the current phone levels while visible. Tap the preview to customize it. **Light mode** switches between light and dark themes. **About Glide** shows version, build time in UTC, build type and device details.

## Gestures and position

Swipe vertically starting on the upper half of the edge handle for volume or the lower half for brightness. Up increases and down decreases. A small readout follows the adjustment. Lift your finger to finish. The action stays locked to the starting half. In **Gestures**, assign either half to Volume, Brightness, Move or Off, adjust sensitivity from 50% to 200% and set handle opacity. Hold before dragging to move the handle regardless of the assignments. For larger swipe targets, choose **Customize → Size → Long**.

Open **Gestures → Show gesture demo**. Use **Next** and **Replay** to see each swipe, tap and hold on the chosen edge without changing the phone. If both halves have the same assignment, Glide shows a reminder. At maximum brightness, swipe down to see a change.

Under **Position**, **Follow** opens beside the handle. **Fixed** places the panel using horizontal and vertical percentages of the available travel. **Float** also lets you drag the top grip and tap it to dismiss. Fixed and Float share coordinates, saved separately for portrait and landscape. Turn on **Keep open until I tap the grip** in Float mode to ignore outside taps and the idle timer. Rotation and screen lock dismiss it.

Under **Customize → Case**, choose Classic, Arch, Cut, Radio, Pocket or Synth, then select a case color. The device details are decorative. **Panel opacity** fades everything in the panel. **Case opacity** fades just the housing to leave the controls readable. Lower opacity does not make touches pass through the panel.

## Panel controls

On the home screen, enable media volume, brightness or both. Keep at least one slider enabled. To hide the whole panel, turn off **Edge controls**. Mute, play/pause and previous/next are optional. Playback commands go to the media app chosen by Android. Their availability depends on that app and its current session.

**Try fullscreen and rotation** opens an immersive landscape illustration. **Rotate** cycles through orientations without changing system rotation settings. The floating controls here are real. Portrait and landscape remember separate handle heights. Changing orientation closes an open panel. Glide respects the system's cutout and gesture insets. Apps can hide overlays on protected screens. [Android overlay behavior](https://developer.android.com/reference/android/view/Window#setHideOverlayWindows(boolean))

## Customize

Tap **Customize** or the landscape in Glide. The sample follows changes to phone levels. Trying a slider here only affects the sample. Appearance selections save immediately.

Under **Colors**, scroll below the palettes to choose separate colors for **Slider background** and **Media buttons**. Select **Auto** to follow the theme or case. Choose **Round**, **Square** or **Icons** for the playback and mute buttons. Enable these controls on the home screen to see them.

- **Minimal** uses plain fills and familiar icons.
- **Ripple** gives the sliders a curved surface and bubbles on release.
- **Pals** adds a sun and headphones that change expression with the level, wink when pressed, and sparkle on release.
- **Hi-Fi** pairs a retro desktop audio fader with a segmented LED meter. Try the Laser palette.
- **Arcade** uses pixel sprites and stepped energy bars.
- **Comic** uses halftone ink and starbursts.
- **Orbit** puts a ringed planet on a glowing track.
- **Cassette** turns two tape reels as you adjust a level.
- **Contour** has a broad thumb and split track inspired by Material sliders.

Mix any style with one of twelve palettes. Under **Size**, tap **Custom** to replace the three size presets with a 75–145% scale slider. Tap **Presets** to return. The preview fits within its frame. The live panel is constrained by available screen height. Adjust handle length separately. **Restore original look** returns to Minimal, Dawn, Classic sliders, a medium handle and visible percentages. It keeps your edge, heights, opacity, timeout and enabled controls.

## Design notes

Glide uses native Android Views. [Material 3 Expressive](https://blog.google/products-and-platforms/platforms/android/material-3-expressive-android-wearos-launch/) informed the use of grouped choices, shape and color to indicate selection, and short responses to touch. Motion stops at rest. Customization puts the preview alongside settings in wide windows and above them in portrait.

Google [recommends 48 dp touch targets](https://developer.android.com/guide/topics/ui/accessibility/views/apps-views). The live panel reserves at least that width for each rail even when its artwork is smaller. The collapsed handle deliberately uses a narrow 22 dp hit area to leave nearby app content accessible. Increasing handle length makes it easier to find.

Glide requests no network, microphone or accessibility service access. Only the handle or panel takes touches. Android can hide overlays on protected screens. Some apps override the system display brightness or use a separate audio route.

## Build

Open the project root in Android Studio, or set ANDROID_HOME to the Android SDK and JAVA_HOME to a compatible JDK (tested with JDK 21). Install Android SDK Platform 36.1 and SDK Build Tools 36.0.0.

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug
```

The debug APK is in `app/build/outputs/apk/debug/app-debug.apk`. It is signed with the local debug key for personal testing.

### Signed release on Windows

The release uses `dev.glide.edge.release`. The development copy uses `dev.glide.edge` and can remain disabled to keep just one handle. To build a signed update in PowerShell 7, run the following from the project root.

```powershell
.\build-release.ps1
```

The script runs release lint, signs the APK and verifies the signature. Install `app/build/outputs/apk/release/Glide-release.apk` over the existing release to keep the settings. The unsigned APK is only an intermediate build. The release contains no personal presets.

Keep the signing key in `%USERPROFILE%\.android\GlideRelease\glide.p12` and the accompanying `password.dpapi` safe. The protected password is tied to this Windows account and machine. Before moving computers, make a secure backup of the keystore and its password accessible on the new machine. The script's `-InitializeKey` option is for a new signing identity only. A different key cannot update this install.

The minimum version is Android 13. On Android 16 QPR2 (API 36.1) and later Glide uses DisplayManager's system brightness percentage. On earlier Android versions the fallback uses a curved scale for manual brightness and leaves adaptive brightness alone.

## Device checks

On a Pixel 7 with Android 17, Glide 1.4 was checked with separate volume and brightness swipes, changes from Android’s own volume and brightness controls, a floating volume slider change reflected in the home preview, the gesture demo, a light theme with custom colors and square buttons, and a preset round trip. The original device levels were restored.

The StartupCheck instrumentation test verified boot receiver registration and launched the service by invoking the receiver in the app. To repeat it with the debug and Android test APKs installed, allow overlays, enable **Start after restart**, switch off **Edge controls** and run `adb shell am instrument -w dev.glide.edge.test/dev.glide.edge.StartupCheck` with the phone unlocked. Turn the edge controls back on after instrumentation ends. To check system delivery separately, restart normally and look for the handle after unlocking. The instrumentation test does not reboot the phone or simulate Android’s background startup restrictions.

On a Pixel 7 with Android 17, the 1.3 gesture checks changed media volume and brightness separately without expanding the panel. Both returned to the starting level. Float mode stayed open past the idle timeout, saved the dragged position, and followed live coordinate changes. The final build passed Android lint with a Gradle version notice.

On a Pixel 7 with Android 17, Glide 1.2 opened its overlay in the built-in immersive test at 0°, 90°, 180° and 270°. The test used Arcade at 144% with the extra button row enabled. Both 75% and 145% were checked in the size preview. The single-slider overlay was also verified. Playback commands were not sent to a media app.

For repeat testing, use these checks.

- Confirm that a tap on the handle opens the controls without moving the app underneath.
- Nudge media down and back up. Verify that the music stream follows both changes.
- Nudge brightness and check the adaptive brightness setting remains unchanged. Percentage rounding may affect the stored raw value.
- Check the handle position after dragging, changing sides and reopening Glide.
- In Customize, test a drag on each preview. Confirm both device levels remain unchanged. Check the same style and size appear in the overlay after leaving the preview.
- Check both outside dismissal and the selected timeout. A continuous drag should suspend the timeout.
- Turn edge controls off and verify that the window and foreground service disappear.

## AI use disclosure

OpenAI Codex assisted with interface design, source code, test tooling, and documentation. The project owner directed the feature and release decisions. The device checks above describe what was exercised.
