# LinkStack

Save links, notes and media from any app (Share menu) or by hand, pick what you want,
then copy or share the whole stack to an AI app in one go.

## Get the APK (no Android Studio needed)
1. Create a new GitHub repo and push this folder to it.
2. Open the **Actions** tab, run **Build APK** (it also runs on every push).
3. Open the finished run, download the **LinkStack-debug-apk** artifact, unzip it.
4. Copy `app-debug.apk` to your phone and install it (allow "install unknown apps").

## Or build locally
Open the folder in Android Studio and press Run, or run `gradle assembleDebug`
(Gradle 8.7, JDK 17). APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Use
- Share any link, text, image, video or PDF to **LinkStack**. It saves silently and returns you to the source app.
- Or paste a link or note in the top box and tap **Add**. Pasting several links on separate lines adds one item each.
- Tick items (or **Select all**), then **Copy** or **Share**.
- **Add header** puts your prompt text above the list. Edit it with the gear icon.
- Copied text is a numbered list, oldest first. Images and files can't be copied as text, so use **Share** to send them to an AI app along with the text.
