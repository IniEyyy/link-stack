# LinkStack

Collect links, notes, and media from any Android app, then send them to an AI chat in one go.

AI chat apps usually take one link or file at a time. LinkStack sits in the Android share menu: save links, text, images, video, audio, or PDFs while you browse, then pick the items you want and copy or share them together with your prompt at the top.

The app works fully offline and declares no internet permission.

## Features

- **Share target**: send links, text, images, video, audio, and PDF files to LinkStack from any app's Share menu. It saves silently and returns you to the app you came from.
- **Manual entry**: paste a link or write a note in the input box. Several links on separate lines are added as separate items.
- **Media stored locally**: shared files are copied into app storage, so they still open after the source app revokes access.
- **Batch copy and share**: select items and copy them as a numbered list (oldest first), or share the text and media files together to another app.
- **Prompt header**: optional text placed above the list. The default header asks for a short summary of each item and one overall takeaway. Edit it from the gear icon; toggle it from the selection bar.
- **Selective delete**: removing items also deletes their copied media files.

## Install the APK

Download the debug APK from the [latest release](https://github.com/IniEyyy/link-stack/releases/latest) and copy it to your phone. Allow "install unknown apps" for the app you use to open the file.

To try the latest main branch before a release, open the [Actions](https://github.com/IniEyyy/link-stack/actions) tab, pick the latest successful **Build APK** run, and download the **LinkStack-debug-apk** artifact.

The app requires Android 8.0 (API 26) or newer.

## Build from source

Requirements: JDK 17, Android SDK 34, and Gradle 8.7. Android Studio can import the project directly.

```bash
gradle assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. To build and install on a connected device:

```bash
gradle installDebug
```

## Usage

1. Share something to LinkStack, or paste a link or note into the input box and tap **Add**.
2. Tick the items you want, or use **Select all**.
3. Tap **Copy** to copy the numbered list, or **Share** to send the list and any selected media to another app.
4. Use the header switch in the selection bar to include or hide the prompt. Tap the gear icon to edit the header text.

For media items, the copied text shows a labelled line such as `[image] photo.png`, because files cannot be copied as plain text. Use **Share** to send the files themselves.

## How it works

- `Store` is the single source of truth. It keeps items in memory as a `StateFlow` and writes them to `filesDir/items.json` through a temp file and rename.
- `ShareReceiverActivity` is an invisible, translucent activity. It handles `ACTION_SEND` and `ACTION_SEND_MULTIPLE`, copies shared media into `filesDir/media/`, adds shared text, shows a toast, and finishes.
- `Actions.kt` builds the output text: header first, then a numbered list from oldest to newest. `shareItems` attaches media files through a `FileProvider` with a temporary read permission.
- Header text and its on/off state are stored in `SharedPreferences`.

## Project layout

```text
app/src/main/java/com/ey/linkstack/
  MainActivity.kt           Compose UI: input box, item list, selection bar, dialogs
  MainViewModel.kt          Selection and header state
  ShareReceiverActivity.kt  Share menu target: saves silently and closes
  Store.kt                  Storage: items.json and media copies
  Actions.kt                Build list text, copy and share intents
  Item.kt                   Item model: LINK, TEXT, MEDIA
  Theme.kt                  Material 3 theme
.github/workflows/build.yml   Builds the debug APK on every push and uploads it as an artifact
.github/workflows/release.yml Builds the debug APK on v* tags and attaches it to a GitHub Release
LICENSE                       MIT license
```

## Tech stack

- Kotlin, Jetpack Compose, Material 3
- ViewModel, Coroutines, StateFlow
- `org.json` for storage, `SharedPreferences` for settings, `FileProvider` for sharing files
- Gradle 8.7, JDK 17, minSdk 26, targetSdk 34
- GitHub Actions for the APK build

## Limitations

- Only a debug APK is provided. There is no Play Store release.
- The app does not fetch page titles or link previews, since it has no network access.

## License

MIT. See [LICENSE](LICENSE).
