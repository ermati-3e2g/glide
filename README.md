# Glide

Adjust the volume or dim the screen without leaving the app you’re using. Glide tucks into a slim handle on either edge of your screen. Tap it for the full panel, or swipe on the handle to make a quick change.

**[Download Glide 1.6 for Android](https://github.com/ermati-3e2g/glide/releases/download/v1.6/Glide-release.apk)** · [Release notes](https://github.com/ermati-3e2g/glide/releases/tag/v1.6) · Android 13 and up

## Pick a look

Open **Customize → Looks** to try any of these six combinations. The panels below were drawn by Glide on Android with sample levels.

![Six Glide panels. Side A has vinyl records and analog meters. Wildflower has growing daisies. Milk tea has bubble tea sliders and cat ears. Tide pool has koi in a brass case. After hours has neon waves and a joystick. Grand hotel has faceted jewels and gold trim.](docs/images/showcase.png)

Spin a record with **Side A**, grow a flower with **Wildflower**, or watch the pearls bounce in **Milk tea**. **Tide pool** sends ripples around the koi when you lift your finger. **After hours** responds with a pulse, and **Grand hotel** turns a small jewel. Each animation comes to rest.

Mix any of the **15 slider styles**, **20 palettes** and **12 cases**. Try a cassette in the arcade cabinet, or pair Minimal with a translucent Classic case. The Customize preview lets you play with the sliders without changing your phone’s volume or brightness.

## Get started

1. Install the APK and open Glide. Allow **Display over other apps** for the handle and **Modify system settings** for brightness.
2. Turn on **Edge controls**. Choose the left or right edge. Hold and drag the handle to put it within thumb’s reach.
3. Tap the handle to open the panel. Drag a slider to adjust it, or tap above or below the current level for a single step.

### Quick swipes

By default, start on the **upper half** of the handle for volume or the **lower half** for brightness. Swipe up to increase and down to decrease. You can cross the middle once you’ve started.

In **Gestures**, assign either half to Volume, Brightness, Move or Off. Try **Show gesture demo** for a walk-through of your setup. If the two halves feel too small, choose **Customize → Size → Long**.

| Choose a look | Learn the gestures | Share a preset |
| --- | --- | --- |
| <img src="docs/images/customize.png" width="260" alt="Glide showing the six Looks below a Hi-Fi radio preview"> | <img src="docs/images/gesture-demo.png" width="260" alt="Gesture demo highlighting where to tap to open the panel"> | <img src="docs/images/presets.png" width="260" alt="Presets with Import, Export all and individual Share buttons"> |

### Make it yours

- **Colors** lets you pick a palette, then choose separate colors for slider backgrounds and media buttons. Give the buttons round or square edges, or show just the icons.
- **Case** changes the shape and finish. Fade just the case to keep the sliders clear, or lower the opacity of the whole panel.
- **Size** offers three sizes and a custom scale from 75% to 145%.
- **Position** lets the panel follow the handle, open at a fixed spot, or float freely. In Float mode, drag the top grip to move the panel or tap it to close. Glide remembers separate positions for portrait and landscape.
- **Panel controls** lets you add mute, play, pause and track skipping. Android sends playback commands to your active media app.

## Share and restore presets

Choose **Presets → Save current setup** and give your design a name. If you changed an existing design, choose **Manage → Update from current setup** before exporting.

- **Share one design** by tapping **Share** on its card. Pick an app, or use **Manage → Export to file** to save a JSON file yourself.
- **Back up your collection** before uninstalling Glide. Tap **Export all** and save `Glide-backup.json` in Downloads or a cloud folder. The backup includes every saved preset at the time of export.
- **Restore or try a shared design** in Glide 1.6 or later. Save the file on your phone, open **Presets → Import**, and choose the file. Review the list, confirm **Import**, then tap **Apply** on the design you want.

Glide skips identical copies and numbers different designs with the same name. Each file includes the preset names, appearance, controls, gestures and positions. Volume and brightness levels, permissions and startup preferences stay on your device.

## Everyday use

The home preview follows changes made with your phone’s controls. The panel hides after a short delay. In Float mode you can pin it open until you tap the grip. Rotation or locking the screen closes the panel.

**Start after restart** brings the handle back after the first unlock. Turn it off if you prefer to start Glide yourself. Android can delay startup when background activity is restricted.

Glide works offline and keeps presets on your phone. It uses a foreground service to keep the handle available. Some apps set their own brightness or hide overlays on protected screens. On older Android versions, brightness adjustments may require turning off adaptive brightness.

<details>
<summary>Build and test Glide</summary>

Open the project in Android Studio with JDK 21, Android SDK Platform 36.1 and Build Tools 36.0.0. From PowerShell, run the following in the project folder.

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug
```

The debug APK is in `app/build/outputs/apk/debug/app-debug.apk`. The debug package is `dev.glide.edge` and the release package is `dev.glide.edge.release`.

For a personal signed build on Windows, first build the debug APK to populate the Gradle cache. Run `.\build-release.ps1 -InitializeKey` once in PowerShell 7 to create your own signing key. Run `.\build-release.ps1` for subsequent updates. The script checks the build, signs the APK and verifies the signature. Find the result at `app/build/outputs/apk/release/Glide-release.apk`.

Updates require the same signing key as the installed copy. The script keeps signing files in `%USERPROFILE%\.android\GlideRelease`. Windows protects the password for the current account and machine. Back up the key and password securely before changing computers.

The 1.5 layout check on Android rendered all 15 slider styles in all 12 cases at 75% and 145% scale with sample values. For hands-on checks, use **Try fullscreen and rotation** and **Show gesture demo**. The fullscreen panel changes actual levels. The demo uses simulated input.

</details>

## AI use disclosure

OpenAI Codex helped design the interface, write the Android code, run device checks, and prepare the documentation and gallery. The project owner directed the features and release. The screenshots show the app with Android’s status and navigation bars cropped out.
