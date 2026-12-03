# Gold Box Game Engine for Android

Play SSI's Gold Box AD&D games on an Android phone, tablet or Android handheld, using **your own copies of the games** (GOG or Steam).

- Pool of Radiance
- Curse of the Azure Bonds
- Secret of the Silver Blades
- Pools of Darkness
- Gateway to the Savage Frontier
- Treasures of the Savage Frontier
- Champions of Krynn
- Death Knights of Krynn
- The Dark Queen of Krynn

It is the [CYD Gold Box Game Engine](https://github.com/tomtombombadil/CYD-GoldBoxGameEngine)
with the front end of its [PortMaster port](https://github.com/tomtombombadil/PM-GoldBoxGameEngine):
tweaked for Android and a clean touch interface. It's got the same engine, the same menus, the journals, the Enhanced Map/Party Display, Quick Actions,
Game Fixes, Cheats, and all the rest.

**Bring your own game.** Nothing from the games comes with the app; it reads
the game files you copy onto your device.

Not on the Google Play Store! Get it from the
[Releases](https://github.com/tomtombombadil/APK-GoldBoxGameEngine/releases)
page (`GoldBoxGameEngine-<version>.apk`)

## Screenshots

The game's own picture is shown as "Game Displayed Here", and the Enhanced Map/Party Display's map, party and icons are made up for these screenshots: nothing from the games is shown or included. This is so that the original rights and ownership of the games is respected. Sorry, but you'll have to envision Pool of Radiance or your favorite Gold Box game in the 'Game Displayed Here' area. Also, the game art from the original games is not shown here, but will appear once you've added your game files from the original games. The box art and logos make the app look really great.

### Phone

<p>
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="640" alt="Playing, phone held sideways: the game, the Enhanced Map/Party Display's map and the controls">
</p>
<p>
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="200" alt="Playing, phone held upright: the game, the Enhanced Map/Party Display's map and party, the controls">
  &nbsp;&nbsp;&nbsp;
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="200" alt="The game chooser on a phone: one game at a time, Continue from Last Save and Play">
  &nbsp;&nbsp;&nbsp;
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="200" alt="The folder screen: where to copy your games">
</p>

### Tablet

<p>
  <img src="fastlane/metadata/android/en-US/images/tenInchScreenshots/1.png" width="640" alt="Playing on a tablet held sideways: the game, the Enhanced Map/Party Display's map and party, the controls">
</p>
<p>
  <img src="fastlane/metadata/android/en-US/images/tenInchScreenshots/2.png" width="200" alt="The game chooser on a tablet: all nine games at once">
  &nbsp;&nbsp;&nbsp;
  <img src="fastlane/metadata/android/en-US/images/tenInchScreenshots/3.png" width="200" alt="The menu, sliding in from the side">
  &nbsp;&nbsp;&nbsp;
  <img src="fastlane/metadata/android/en-US/images/tenInchScreenshots/4.png" width="200" alt="The Audio page: a slider, minus and plus, and mute for the volume">
</p>

## Installing

1. Install the Gold Box games on your PC via Steam or GOG. (You need these files in order to play the games on your Android device)
2. Create a 'GoldBox' folder on your Android device. We recommend you use Internal Storage \ Documents \ GoldBox, but you can chose whatever folder you like.
3. Copy the complete Gold Box game folders to your Android device into the GoldBox folder you just created. The result should be something like this: Internal Storage\Documents\GoldBox\CURSE  See below for more info on the folder structure.
4. If you have the Steam version of the games, copy over the Launcher folder from the Gold Box games. This will improve the game art displayed in the app's game chooser. Place the Launcher folder in the same GoldBox folder you placed the games. Ex: Internal Storage\GoldBox\Launcher
5. On your Android device, browse to the releases page of this repo and download the latest version of the .apk `GoldBoxGameEngine-<version>.apk` https://github.com/tomtombombadil/APK-GoldBoxGameEngine/releases
6. Once downloaded, open the apk. If asked for permission to install apps via your browser, enable it. (You can, and probably should, disable it right after you install this apk.) Google Play Protect may warn you that this app is 'dangerous'. It is not. Google says this because the app asks for access to your files (so it can read the Gold Box game files you copy to your device) and for network access (so it can check for updates).
7. Once installed, open the app. Upon first opening the app, it will ask you where you put the game files. Direct the app to the Internal Storage\GoldBox folder (or where ever you chose to copy the game files).
8. The app will scan the game files, process several game files (like the journals and cluebooks and art and music) preparing them for use in the app. This will take a minute or two. Once done, you'll see the game chooser (tiles on a tablet, a carousel on a phone). Choose the game you want to play and have fun!

## Where the games go

The first start walks you through it, a step a screen:

1. **Welcome** - you need the games installed from Steam or GOG on a PC.
2. **Where to Put Your Games**:
   - **Documents › GoldBox** (recommended) - on the device's storage or an SD card. Your saves stay safe even if
     you uninstall the app. Needs your permission (**All Files Access**).
   - **A Folder You Choose** - anywhere on the device or an SD card. Needs your permission.
   - **The App's Own Folder** - no permission, but most file managers can't open it, and uninstalling the app
     deletes it, saved games too.
3. **Allow Access** (the first two) - Android's All Files Access screen. The app reads your game folders and
   writes your saves next to them; nothing else, and none of your files are sent anywhere.
4. **Copy Your Game Files** - copy each game's **whole folder**, as Steam or GOG installed it, into the folder
   shown, then tap **Copy Complete. Scan for My Games**. The scan makes each game's picture, journal, cluebook
   maps and music once, then shows what it found for all nine games.

```
Internal storage
└── Documents
    └── GoldBox
        ├── Pool of Radiance
        ├── Curse of the Azure Bonds
        ├── Launcher            (the Steam release's - its box art)
        └── _CYD                (what the scan makes - the app's)
```

**From a Windows PC:** connect the phone with a USB cable, and on the phone choose **File Transfer** (the USB
notification). In File Explorer the phone shows under This PC: open it, then **Internal storage › Documents ›
GoldBox**, and copy the game folders in.

Another folder later: in the app, **Start › System › Games Folder**. (Set up before version 0.21? Your folder -
Internal storage › GoldBox - stays as it is.)

**Updates.** The APK from this repo's Releases checks GitHub for a newer
release when it opens, and **Start › System › Check for Updates** checks any
time. That is all it uses the internet for: it asks GitHub for the latest
release and, when you tap Update, downloads its APK and hands it to Android's
installer. Android asks once for your permission to install updates from the
app. The F-Droid build has no updater and no Internet permission - F-Droid
updates it. **Start › System › Change Log** shows every version's notes.

**Start › System › Report a Problem** asks what went wrong, then opens your own email app
with your answers and one zip attached - the app's log, its settings, the
engine's notes on your games and the device's details (make and model, Android
version, screen, memory), plus a save of the game as it was if you tick that box.
No personal information, never your game files. You see the email before it goes,
and you send it.

## Controls

Any mix of:

- **Touch**: in the game a tap is the game's own (a menu word, a character).
  In the menus: tap a line to pick it, tap it again to choose it; swipe to
  scroll; swipe across to change a setting. The game list: tap its sides for
  the next game, its middle to play, its title bar for the menu. **Two
  fingers together = Start** (the menu); the phone's **Back = B**.
- **The on-screen buttons** - D-Pad, A, B, X, Y, L1, R1, L2, R2, Start,
  Select: beside the game held sideways, under it held upright. They hide
  while a controller is used and come back at a touch.
  **Start › Controls › On-Screen Buttons**: Auto, Always or Never.
- **A controller** - Bluetooth or USB, or an Android handheld's own buttons:
  the handheld port's controls ([its button guide](https://github.com/tomtombombadil/PM-GoldBoxGameEngine#controls)).

## Building

GitHub Actions builds the APK on every push (the run's Artifacts) and
publishes a release for a `v<version>` tag (`.github/workflows/build.yml`).

By hand (Windows): Android Studio's SDK Manager with **NDK 27.3.13750724**
and **CMake 3.22.1**, then in PowerShell:

```powershell
git clone --recurse-submodules https://github.com/tomtombombadil/APK-GoldBoxGameEngine
cd APK-GoldBoxGameEngine
.\gradlew.bat assembleDebug
```

The APK: `app\build\outputs\apk\debug\GoldBoxGameEngine-<version>-debug.apk`.

The repo: `app/` the Android app (the folder screen, `SetupActivity`; the
game, `GoldBoxActivity` on SDL's activity; `app/jni/CMakeLists.txt` builds
the engine and front end), `pm/` the PortMaster port (submodule - the front
end `pm/src`, the engine `pm/cyd`), `SDL/` SDL 2 (submodule, release-2.32.10),
`fastlane/` the store text F-Droid shows, `docs/FDROID.md` the F-Droid
submission.

## License

MIT (`LICENSE`). Third-party parts: `THIRD_PARTY_NOTICES.md`.
