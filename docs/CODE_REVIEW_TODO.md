# Code review, 2026-12-01 - findings, fixed in 0.35.1

Tom asked for a strict pull-request style review of this repo (bugs, security, error handling, performance and
architecture; no style nitpicks), the minor issues recorded here, nothing fixed until he said so - he did the same
evening ("fix them in order of priority, testing that each fix did not create another issue"): all fixed in 0.35.1
(PM 0.44.3 for M1's front-end half), ticked below; how each was checked under "The fixes" at the end. The engine
(CYD repo) and the front end (PM repo) had their own reviews the same day; this one is the app's own code at
v0.35.0: `app/src/main`, `app/src/github`, `app/src/fdroid`, the manifests, `res/xml`, `app/build.gradle` and the
two workflows. Where a finding crosses into the front end (M1) the PM side is named; the fix there goes through
the PM repo.

**No critical issues found.** Checked and sound: the exported `SetupActivity` (its `game_folder` extra only picks
among the games the front end's scan found - main.cpp `auto_folder`; `change` / `restart` only open screens),
`ReportProvider` (not exported, name checked, read-only), `UpdateReceiver` (not exported; the PendingIntent
explicit), the updater's check of the download (package, versionCode, signing certificate's SHA-256) before it
installs, HTTPS only outside the debug build, the backup rules, the text channels' parsing (guarded, except m15).

## Major

- [x] **M1 - the Character Editor writes any typed text into the save** (`EditorView.java` 1098-1101; PM
  `main.cpp` `android_editor_op` case 5). The name box's `TYPE_TEXT_FLAG_CAP_CHARACTERS` is a keyboard hint only:
  lower case, accented letters and emoji pass, the front end cuts the UTF-8 (modified UTF-8 from JNI) at 15
  *bytes* - possibly mid-character - and `create::set_name` copies the bytes into the character's record. The
  handhelds' keyboard offers only `A-Z ' - . , 0-9` and space. Fix: an `InputFilter` keeping those characters,
  upper-cased, before the `LengthFilter(15)`; the front end to drop anything else too (PM repo).
- [x] **M2 - a PDF's pages are never rendered again after the screen turns** (`PdfView.java` 313 / 379).
  `layoutBook` queues `if (gen == generation) cache.evictAll()` and calls `show()`, which does `++generation`
  first - so the eviction is skipped; the cache keeps pages made for the old height (a phone turned upright shows
  pages made for its short side, scaled up - soft). Also `generation` and `renderH` are written on the UI thread
  and read on the worker with no `volatile`. Fix: evict unconditionally when the size changes (the worker's own
  copy of the height passed with the task), `generation` an `AtomicInteger` (or `volatile`).

## Minor

- [x] **m1** `Updater.install` (github, 372-396) copies the APK into the session and `fsync`s on the UI thread
  (tens of MB - jank, ANR risk on slow storage); a failure after `createSession` never `abandonSession(id)`s; the
  downloaded `update.apk` stays in the cache. Fix: run it on the download thread, abandon on failure, delete the
  file after `commit`.
- [x] **m2** `Updater.download`: a download cut short (read returns -1 early) isn't caught - `got != total` isn't
  checked, so `verify` fails with "wasn't the update it should have been" instead of "didn't finish". Its UI
  callbacks don't check `a.isFinishing()` (as `check` does) before `d.dismiss()` / `message()`.
- [x] **m3** `Updater`'s `busy`, `ours`, `pending`, `allowPending` are statics shared by the UI and worker threads
  with no `volatile` / synchronisation (a second check can start while the first's `busy = false` isn't seen).
- [x] **m4** `UpdateReceiver`: `getParcelableExtra(Intent.EXTRA_INTENT)` untyped (deprecated from Android 13);
  use `getParcelableExtra(EXTRA_INTENT, Intent.class)` on 33+.
- [x] **m5** `ReportDialog` 177-191 / `ExportDialog` 69-83: when `makeZip` throws, the report's save stays in
  games/_CYD/_REPORT/SAVE (`clearSave` runs only on success or Cancel). Fix: `clearSave()` in a `finally`.
- [x] **m6** `Report.makeZip` deletes every earlier report zip; an email app that reads its attachment when the
  mail is sent (not when attached) then sends an empty one if a second report was made meanwhile. Keep zips a day.
- [x] **m7** `Report.tail` / `ReportDialog.readText` call `r.length()` twice; a log that changes between (the game
  writes it) gives a wrong or negative array size. Read the length once.
- [x] **m8** `Report.send`'s fallback saves the zip in `gamesDir`'s parent - for Documents › GoldBox or a picked
  folder that is the folder *above* the player's GoldBox folder (Documents), not the GoldBox folder.
- [x] **m9** "No personal information is sent" (`ReportDialog` 112): log.txt and the engine's notes hold full
  paths, which for a picked folder carry the folder names the player chose. Shown paths (`shown()`) in the log, or
  the sentence narrowed.
- [x] **m10** `SetupActivity.settle` 617-623: a copy of settings.cfg that fails half-way leaves a partial file,
  never tried again (`!to.exists()`), the error swallowed. Copy to a temporary name and rename; log the failure.
- [x] **m11** `SetupActivity.countGames` / `has` (173-200): recursive `listFiles` + `isFile` over shared storage on
  the UI thread (`scan()`, `games()`) - slow on an SD card with big folders. And it restates the front end's scan
  rule in Java (the two drifted once: "No games in it yet" with nine Steam games). Run it off the UI thread;
  later, one rule (the front end's GAMES.TXT or a JNI call).
- [x] **m12** `SetupActivity.writable` 597-604: the probe is left behind if `close()` throws after creating it.
- [x] **m13** `GoldBoxActivity.saveArt` 105-135: `compress()`'s result ignored (a full disk saves an empty file
  and returns true); the bitmap isn't recycled when an exception skips line 132.
- [x] **m14** `GoldBoxActivity.deviceInfo` / `reportProblem` / `exportState` (276-311) each re-parse
  `getArguments()` (three copies of one loop), and `getArguments`' fallback re-reads the preferences and can
  re-run `countGames` each time. Parse once in `onCreate` into fields.
- [x] **m15** `JumpView.update` 120-121: `Integer.parseInt(hex, 16)` outside the try, `w * h` not bounded or
  checked for negatives - a malformed line throws on the UI thread (the app ends). Guard both.
- [x] **m16** `Typeface.createFromAsset` on every journal entry (`JournalView.typeface`) and every list value
  (`MenuDrawer.faceFor`); before Android 8 Android keeps no cache - each call loads the font again. Cache them.
- [x] **m17** `PdfView.budget()`: `max(heap / 2, 256 MB)` of bitmaps on Android 8+ whatever the device's memory,
  no `onTrimMemory` - on a 2-3 GB device the low-memory killer may end the app (an unsaved game with it) while a
  PDF is read. Scale by `ActivityManager.getMemoryClass()` / `isLowRamDevice()`, evict on `onTrimMemory`.
- [x] **m18** `build.yml` Build step: `./gradlew ... 2>&1 | tee build.log && break` - a `run:` with no `shell:` is
  `bash -e` without `pipefail`, so the pipeline's status is `tee`'s: a failed build always `break`s, the 429 retry
  never runs, and the failure only shows as `cp`'s "No such file". Fix: `shell: bash` (pipefail) on the step.
- [x] **m19** The workflows hold the release signing key and `contents: write` but use actions by tag
  (`actions/checkout@v4` ...), not by commit SHA. And `notes.yml` duplicates `build.yml`'s notes job (it rewrites
  every release unconditionally) - one way to do it.
- [x] **m20** `app/build.gradle`: `lint { abortOnError false }` - lint's NewApi / permission checks (minSdk 21)
  never fail a build. On, with a baseline for what is there now.
- [x] **m21** "Companion" left from before the renames: comments in Shell (20), GoldBoxActivity (6), CompLayout (3),
  MenuDrawer (1), the names `toggleCompanion` / `onShellCompanion`, README's three screenshot descriptions (public
  on GitHub) and five CHANGELOG entries - Tom: every old mention rewritten ("Enhanced Map/Party Display" in
  documents). *Fixed: the comments and README; the code names and older CHANGELOG entries stay, by the PM repo's
  rule ("code names ... stay"; "Older history entries (CHANGELOG) say Companion") - `onShellCompanion` is the front
  end's JNI call by name.*

## The fixes (0.35.1) - how each was checked

- Every step: `compileGithubDebugJavaWithJavac` (and the fdroid flavour's where its code is shared); at the end
  `assembleGithubDebug assembleGithubRelease assembleFdroidRelease lintGithubDebug` clean, and the emulator (below).
- M1: the filter's logic run on its own (Java and the front end's C++ under ASan / UBSan): "tom" -> TOM,
  "Élan 😀x" -> "LAN X", "O'BRIEN-JR." kept, 19 letters -> 15, a lone surrogate's bytes -> nothing. PM 0.44.3's
  smoke test passed; its CI green.
- M2: the old and new orders run against a single-thread executor: the old clearing skipped, the new one run.
- m9: the path scrub run on sample log lines (games folder, settings, log, internal storage, an SD card's id).
- m18: the retry loop run under `bash -e` (old: a failure fell through as success) and `bash -eo pipefail` (new: retried,
  then failed).
- m20: lint with a deliberate API-26 call in our code fails the build; removed, it passes.
- Not exercised end to end here: the updater's install (a debug build isn't signed with the release key, so its
  download stops at the signature check) - its code paths were compiled and read through; Tom's next real update is
  its test.
