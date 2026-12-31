# CLAUDE.md - working rules for this repo

Gold Box Game Engine for Android: an APK of the CYD Gold Box Game Engine with
the PortMaster port's SDL2 front end. Repo `tomtombombadil/APK-GoldBoxGameEngine`
(Tom, 2026-11-23: its own repo, "especially considering F-Droid's requirements").
The player brings their own game files.

## The developer
- Tom works on **Windows**: never Linux / bash commands in instructions for
  him - PowerShell or a GUI. A Python tool on his side: a venv and
  `python -m pip install`.
- He does not want to repeat instructions: anything decided goes in this
  file the moment it is decided; open items in `docs/TODO.md`.
- **Never wait on a player to report back** (Tom, 2026-12-05: confirmation of a fix is "a VERY rare case"): no
  TODO line, note or plan that depends on a player confirming a fix or sending another report. Fix from what is in
  hand; a report that comes in is new work then.

## Decisions (Tom, 2026-11-23)
- The app's name is **Gold Box Game Engine**; the APK file
  **`GoldBoxGameEngine-<version>.apk`** (app/build.gradle names it). Package
  `io.github.tomtombombadil.goldbox` - never change it (installs and F-Droid
  are tied to it).
- **Not for the Play Store**: open source, side-loaded (Releases) and F-Droid.
  Nothing non-free in the build: no Google Play Services, Firebase, analytics,
  ads; no prebuilt binaries (F-Droid's rules, `docs/FDROID.md`).
- **Controls: "compatible with touch and/or a controller (via bluetooth or USB)
  or an onscreen overlay representing the controller"** - all three, any mix.
  Lives in the front end (PM repo: `src/touchpad.*`, `touch_tap` /
  `touch_swipe`; its SPEC 4 "Touch").
- **The folder must be plain to the player** ("GoldBox/games doesn't tell me
  where that folder is on the device"): every path on screen as the phone's
  file manager and a Windows PC show it - "Internal storage › GoldBox ›
  games", never /storage/emulated/0 (`SetupActivity.shown`, the front end's
  `shown_path`).
- **A camera cutout / notch is kept clear** (Tom, 2026-11-23, Pixel 10a): `GoldBoxActivity.cutoutInsets()`
  gives the safe margins; the front end lays out inside them. Emulator check: `cmd overlay enable
  com.android.internal.display.cutout.emulation.hole`.
- **Display › Screen Rotation: Auto / Landscape / Portrait** (Tom, 2026-11-23); the front end's.
- **The player can point the app at their own folder** ("a goldbox folder of
  their own creation"): Choose Folder… on the folder screen; Start › System ›
  Games Folder in the game brings that screen back.

## The redesign (Tom, 2026-11-24: "It needs a serious glow up ... not like a native Android app")
Mockups (approved, "I like your mockups and suggestions"; button layouts to be cleaned up later):
https://claude.ai/artifact/RRdN3okeHz21B9hQMBorqB. Tom accepted every suggestion made with them.
- **Android's own UI for everything but the game**: the app's views (Roboto, Material 3 look: navy #0B1024,
  surfaces #141B36, gold #E8B840, cream #F0E6C8) round SDL's picture; SDL draws the game and the Enhanced Map/Party Display's
  pictures only. Built in stages (`docs/TODO.md` "Redesign").
- **Swipe-outs** - the hand's side: the menu drawer and the Enhanced Map/Party Display (2026-11-25; the menu had been at the left); bottom: the controls (8-way pad - diagonals -
  with OK in its centre, Back; no menu button on the pad: the menu is its tab). The right and bottom ones have a
  **pin**: pinned they stay out (and are remembered); unpinned they can be swiped back (and close when the game
  is touched). Each opens from a **handle** on its edge (system Back / Home gestures own the edges:
  `setSystemGestureExclusionRects`, ~200dp an edge). Opening one makes the game smaller to make room.
- **Default layouts by aspect ratio and orientation** - phone (16:9 or wider) landscape: the game at the left,
  beside it a column: **the Enhanced Map/Party Display's map at the top - a tap flips it to the party and back - and the
  controls under it** (Tom, 2026-11-24, taking the trade-off: the controls in place of the Enhanced Map/Party Display's party
  rather than a tray that shrinks the game). Phone portrait: the game, the Enhanced Map/Party Display under it, the controls at
  the bottom. Tablet (near 4:3) landscape: the game maximised, everything swiped out on demand (a 16:10 tablet: as the phone's). Tablet
  portrait: as the phone's.
- **Audio**: each volume a slider, - and + buttons and a mute button. The Display menu goes away in favour of
  the app's own controls.
- **Game chooser**: art shaped for the device (upright box art on a phone held upright, wide art sideways); a
  tablet shows all nine games at once.
- **Tom's review of 0.5.0 (2026-11-24)**:
  - **Handedness** (as the CYD's): one setting, the swap arrow (the Enhanced Map/Party Display's strip, under its pin; on the pad when
    no Enhanced Map/Party Display is out). Sideways: the Enhanced Map/Party Display's column - the Enhanced Map/Party Display over the pad - at the hand's side, the
    game opposite. Upright: the pad's keys at the hand's side (a phone: the pad across the foot, its small buttons
    mirrored); **a tablet upright: the pad in the hand's corner, the Enhanced Map/Party Display opposite it, the room's full height
    and larger**.
  - **The pad**: no drag bar (a swipe still puts it away); keys larger, toward the game; beside them a column -
    the pin, Back under it, a down arrow under that which puts the controls away. **Pins subdued** (a faint ring,
    gold when pinned).
  - **The Enhanced Map/Party Display's strip** at its outer edge (pin, swap arrow) clear of the phone's rounded corners (the
    pin had gone off the corner); "tap for the party / map": turned along the strip on a phone, above the picture
    on a tablet - never where it seems the pad's.
  - **The controls' handle** (put away) sits where they come out - the hand's side - not centred.
  - **The chooser**: "Gold Box Game Engine" in its bar; "Steam Version" / "GOG Version"; the phone's carousel
    follows the finger and glides (a tap on a card does nothing - Play is the button); **"Continue from Last
    Save"** and **"Play"** (Play: the game's start as usual - its own Load or a new party); the order by series
    (Gateway, Treasures, then the Krynn three - a tablet's last row). Tom loves the tablet's tiles with the Steam
    art and the phone layouts. The menu drawer keeps clear of the cutout sideways. **Android's Back at the
    chooser closes the app** (nothing over it; elsewhere Back is the game's B).
- **Tom's notes from his Galaxy Tab S8+ (2026-11-25)**:
  - **A tablet is Android's own measure**: `smallestScreenWidthDp >= 600` (`Shell.tablet`), never the screen's
    shape (the S8+ - 2800 x 1752, 16:10 - had been taken for a phone). Sideways a tablet of 16:10 or wider has the
    column out by default (room beside the game); near 4:3, the game maximised.
  - **The chooser's bar: a toggle tiles / cards** in place of the folder icon (any device); the same as
    **Display › Game Chooser: Auto / Tiles / Cards** (the front end's `chooser`; op 14). Auto: tiles on a tablet.
  - **The folder screen counts games as the scan does** (Steam: <game>/GAME/<SHORT>, two down; Krynn's TLB / GLB;
    not Launcher / GBC) - it had said "No games in it yet" with nine Steam games. **Its rework**: suggestions
    made, Tom to choose (docs/TODO.md).
  - **The menu**: titled **"Gold Box Game Engine"** on its top page (as the chooser's bar - every place the app
    names itself says it in full); Rescan / Clean Up under System (Android only; a handheld keeps them on top).
  - **The menu's tab at the hand's side** with the Enhanced Map/Party Display's - stacked, the menu's first - in navy with a gold
    edge and gold words (not see-through: it had blended into the game's frame); with the Enhanced Map/Party Display out, a menu
    button in its strip (under the swap arrow; on a phone sideways, where the turned "tap for the party" words
    would then not fit along the strip, the menu button goes to the bottom of the pad's column instead). The drawer slides in from that side. All of it swaps sides with
    the swap arrow.
  - **The Enhanced Map/Party Display is smart**: sideways in the column the map as wide as the column at the top, the party right under
    it, as wide as the map, its members' rows only (the empty rows cut, never shrunk and centred) when there's
    room (three quarters of the map's height: the front end's view 3) - no tap then; only when
    both don't fit, one with the tap. **Never shrink the map to fit the party.** **The column's width is the same
    with the controls away** ("Making the map smaller isn't a good look").
- **Tom's notes, 2026-11-25 afternoon** (screenshots from the S8+, Pixel 10a, Tab S2):
  - **The journal on Android, Android's own** (part of the glow-up): no "X Width  B Back" line, no entry number
    / % line drawn by the game; X and B as round buttons, and only with a controller (or the pad in controller
    use). **A picture entry**: an Android image viewer - pinch to zoom, drag to pan, double-tap to zoom in / back
    to fit; it opens fitted whole (no zoom to width on a tablet). **A text entry**: Android's type in a
    scrolling pop-up, not the game's pixel font (that stays for PortMaster); a setting for the journal's font,
    with an open-source font like the printed journal's.
  - **The Enhanced Map/Party Display fills its room, intelligently, on every device**: the map and the party as large as they
    fit without taking from the game or the pad; the strip's buttons (pin, swap, menu) down the side or across
    the top / bottom - whichever leaves more room; the party may go above the controls, beside them, or in two
    columns (the S2 upright) - try layouts and pick per room. **Upright on every device: map and party side by
    side, the controls at the foot**; when they don't fit, the tap toggle. **Keep the phone-sideways tap toggle.**
    Tom: "It needs to be just right or the app will look really bad."
  - **The Enhanced Map/Party Display's layout, by rule, never by device** (Tom, 2026-11-25 evening: "I can't test this on every
    device ... the layout needs to be smart about it by design/logic"): from the room it has (the screen less the game
    and the pad), candidates - the strip down the outer side or across the edge away from the game; map and party
    stacked, side by side, the party in two columns, or each in a room of its own (different sizes); one picture with
    the tap when both don't fit legibly (and, phone sideways, when one picture is much larger) - the largest
    pictures win. **The pictures nearest the game** (upright: right under it, the strip below them; sideways: against
    the game's side, the strip at the screen's edge); **the strip never between the pictures**, at the hand's side.
    **A fourth strip button swaps the map's and the party's places** (when both are shown). Simulated per device
    before building (Pixel 10a, S8+, S2, both ways round).
  - **Journal fonts** (Display › Journal Font): Journal - Fondamento Italic (default, the printed journal's
    chancery hand), Book - Alegreya Italic, Serif - Liberation Serif (Times New Roman's shape; Tinos not to be had as a file), Plain - Roboto. Bundled under
    their free licences (OFL / Apache 2.0), credited in About.
  - **About** in the menu (System › About): the engine's information, Tom's GitHub repo address (the rest of his
    list was cut off); built: the app's, front end's and engine's versions and repos, MIT, credits.
  - **Built as** (0.8.0): `CompLayout` (plain Java, the rules above; the front end draws each picture where the app
    says - view 4, `nativePictures`; channel 4 says what the pictures hold); `JournalView` (channel 5; fonts in
    `assets/fonts` with their OFL texts). Under 150dp a picture, the Enhanced Map/Party Display starts put away (its own default).
- **Tom, 2026-11-26 evening** (what's next):
  - **The Steam journals' OCR misreadings are corrected** ("That's important!"): the Steam PDFs' own text layers
    misread the scans ("~i INTRODUCTION ~", "part}'1"); the engine corrects them by a table per journal.
  - **The polish**: edge-to-edge and predictive Back, Android backup of saves - yes. **No splash screen** ("I've
    never liked them"). **The adaptive icon**: proposals first. **No home-screen shortcut per game made by
    itself** - a menu line to add a game to the home screen is fine. **Foldables / split screen**: mock-ups first
    (Tom thinks the layouts by rule already cover them).
  - **The folder screen: tabled** - Tom will find the earlier suggestions in the chat.
  - **Built** (0.9.0): the engine's `journal_fixes.cpp` (188 fixes, three rules - CYD 0.221.6); the chooser's hold menu
    **Add to Home Screen** (`Shortcuts`; a pinned shortcut to SetupActivity with the game's folder -> the front
    end's `--game-folder`; tapped while the app runs: at the chooser it starts again on that game, in a game the
    game comes back as it was - a shortcut never ends a game unsaved); predictive Back (`GoldBoxActivity.updateBack`: the app takes Back except at the chooser
    with nothing over it - there Android's own gesture closes it); SetupActivity edge to edge; backup rules
    (`res/xml`: cloud - the preferences and the private folder's conf; device transfer - the private folder whole).
    Saves in Internal storage › GoldBox are beyond any app's backup (Android's rule for shared storage).
- **Tom, 2026-11-26 night**: the Dark Queen's Steam Introduction (the General's letter - its text layer
  unreadable) is **a picture of the page, as the GOG journals' pages are**. **The icon stays the treasure chest**,
  made to look like **real metallic gold** and more like a treasure chest - options shown to Tom first.
- **Tom, 2026-11-27**: **the icon is A** - the chest in metallic gold, centred (the old one sat a little low).
  **Steam journal text entries: paragraphs indented, a little space between them** (they ran together). **The
  Journal menu: the journal PDF itself, a page at a time** (a book spread split into its two pages, never the
  double layout), **and the game's other PDFs** (manual, rules, cluebook ...) - all in the Journal menu.
  **Built** (0.9.2): the icon (`drawable-v24/ic_launcher_fg/_bg`, gradients - Android 7+; `drawable/ic_launcher`
  flat for 5 - 6; `ic_launcher_mono` themed); `JournalView.paragraphs` (a line a paragraph, indent, half-line gaps,
  capitals headings centred, broken sentences joined); `PdfView` (Android's PdfRenderer - nothing added to the
  build; a page 1.2 - 1.7 times as wide as tall is a spread: two pages; the last page per file kept), opened by the
  front end's `android_open_pdf` from the Journal list's Documents (PM 0.19.12, `jour::documents`).
- **Tom, 2026-11-27 afternoon** ("The Steam PDFs look great!"): **Back from a PDF returns to the Journal list**
  (it went to the main menu). Document names in title case ("codewheel-pictures" -> "Codewheel Pictures").
  **Page turns without the wait**: Android has the memory - pages rendered ahead / the PDF held in memory.
  **Sideways: two pages side by side as an open book; upright: one page** (as now). The cover alone even sideways,
  then the pages paired as a book's. **A scan whose first PDF page is the cover front and back as one spread**
  (the back cover shown first): detected and put right. **The chooser's tiles appear sooner** after the app opens.
  **The Enhanced Map/Party Display's maps from the Cluebooks' maps** - accurate, with their legends' markers (special events, items,
  places); an engine change (CYD, PortMaster, Android). Its flaws seen: secret doors that aren't.
  **Built** (0.9.3): `PdfView.makeBook` (a first page that is a spread: its right half first, its left last) and
  `makeScreens` (sideways two book pages a screen, the cover / a wide page alone); pages rendered whole once into an
  LruCache (Android 8+: half the heap's size or 256 MB of bitmaps), the next two screens and the one before rendered
  ahead; Back and B close it on the key's release (its down had closed it and its release reached the game). The
  start: PM 0.19.21's platform layer lists a folder without opening its entries, remembers found folders and keeps a
  listing 3 s (forgotten on any write) - the engine's scan (game_find.h, the boards' way) re-lists folders.
- **Tom, 2026-11-27 (15:04)**: **no scanning when the app opens** - "the whole purpose of the 'Scan the SD Card'
  phase ... is to be run ONCE and not needed again unless the user adds or deletes a game's files ... It should all
  already be prepared and waiting for the app." The games found (each folder's game and where its files are) are
  kept from the scan and read back at a start (PM repo). He has added the Steam PDFs (cluebooks, manuals, quick
  start guides) to the Project - Curse's in two zips, Secret's cluebook compressed; the GOG ones to follow, to
  compare: both kinds must work. **Built** (0.9.4, PM 0.19.22): `library::scan_kept` - a scan writes
  games/_CYD/GAMES.TXT (the top folders it saw, each game: folder, data_dir, game, hlib, files); a start reads it
  when the top folders' names are the same and each data_dir exists, else scans.
- **Tom, 2026-11-27 (17:00)**: the cluebook work goes on - examine the maps, develop, implement and test. **The
  cluebooks name the areas**: the Enhanced Map/Party Display's maps get those names (long wanted). **GameBanshee's maps** to compare
  against, for the markers and symbols. The checker: the engine repo's `tools/cluebook` (its docs/TODO.md).
- **Tom, 2026-11-27 (17:39)**: **both map kinds** - a toggle in the Enhancements menu: on, the Enhanced Map/Party Display shows the
  **cluebook's own map picture** (from the player's PDF) **with the party's arrow placed on it**; off, our own drawn
  map. **PortMaster and Android only** (the CYD's resolution can't). Archways drawn as archways, not doors (he knew;
  "you can pass through unhindered" either way, but shown properly is better). **17:44: doors, archways and
  entrances to another map / area each drawn differently** on the Enhanced Map/Party Display's map.
- **Tom, 2026-11-27 (17:54)** - the cluebooks' symbols: **a secret door is a wall line with an S laid over it** (the
  S's upper half one side of the line, its lower half the other) - not a hook or an arch; **an archway is a U turned
  across the wall, bisecting the line** (which way the U opens means nothing - a convention, the same through a
  map). **One-way doors**: they open from one side only, are often seen only from that side, and once through there
  is no way back - to be shown as such. (18:05, Tom: **a one-way door is not a concealed door** - he had misspoken;
  the key says "One-way door". **19:46, Tom - AD&D's terms: a concealed door is an ordinary door hidden from view by
  something (behind a tapestry, a curtain); a secret door is built to blend into the architecture - looked at, never
  seen as a door.** The Steam cluebooks name no concealed door (their text searched); the map data can't tell one
  from a secret door.)
- **Tom, 2026-11-27 (17:58)**: **door codes 2 and 3 are not told apart on the map** (one red "Locked"). **A concealed
  (one-way) door: half a normal door on the side it is entered from, and an arrow pointing away from the wall on
  the side it comes out** - mocked up for Tom before it is coded. **18:05**: the mock-up good but **on a wall running
  up and down the S is turned 90 degrees**, and **every door (the concealed one too) leaves a little wall at each
  end** - else half a door can't be told from a whole one. **18:06**: **an archway's wall ends get a little serif**
  (a short tick across the line where each piece of wall ends, forming the arch). **18:08**: a little wall **between
  each serif and the corner** - the opening narrower, so a serif never meets the side wall.
- **Tom, 2026-11-27 (20:14)**, from the mock-ups: **no legend under the map** - no Locked / Secret / One-way words (the
  symbols say it; gold is every door's colour). **An entrance to another area: the square shaded** (option B), its
  key word **"Exit"**. **The cluebook's markers**: numbers in their squares; the **key an Enhanced Map/Party Display view of its own on
  a handheld - Map > Key > Party > Map**; on Android **a tap on a marker shows its text, a tap elsewhere on the map
  the whole key**. **The cluebooks' scans curve near the binding** (pages not pressed flat): the map pictures
  **straightened**, the party's arrow placed by the straightened grid. Picture mode with the cluebook's area name
  (mock-up 1) - no objection.
- **Tom, 2026-11-28 (00:05 - 00:08)**: **the markers from a matrix of our own in the engine repo** - game, map, area
  name, square, marker number (facts we derived; "you don't need a better process, just a smarter one"); **no
  legend text in it** - option 1: the scan reads each numbered entry's words from the player's own cluebook PDF
  (its text layer, a fix table for misreads), as the area names. Editions with no text layer (GOG Gateway, GOG
  Secret): our own short wording.
- **Tom, 2026-11-28 (00:17)**: **the cluebook maps dark** - a display option to invert them (the game is black, the
  white maps stand out) unless the processing can; **the row and column numbers round the maps kept in the picture**
  (the games show the coordinates while walking). Gateway's Steam cluebook not recognised on his S2 (pieced pages -
  known gap). Exits still wanted.
- **Tom, 2026-11-28 (07:37 - 07:39)**: "somehow the send logs function is missing from the menus! ... Check your
  work!" - **Send Logs and Reply Address in the app** (they had been left out on Android since PM 0.12.13; built 0.11.1:
  `LogSender` posts sendlogs.sh's fields to the same relay, `ReplyDialog` - Android's box - for the address; the
  INTERNET permission, used for nothing else, README says so). **Every menu line the handhelds have, the app has,
  unless Tom has said otherwise.** **Quick Actions: Android's Back returns to the menu**, not the game. **Check an
  upgrade, not only a fresh folder** (Gateway's book was missed on a folder scanned by 0.10: its old "no cluebook"
  note was trusted - lists now carry their maker's version).
- **Tom, 2026-11-28 (08:59 - 09:15) - logs on Android go by the player's own email, not the relay** (to be built;
  0.11.1's relay sender and the INTERNET permission come out): "we should have discussed how best to do it" - **ask
  before choosing a way when Android offers several.** The menu line is **"Report a Problem"** (was Send Logs); **no
  Reply Address** on Android (the mail is from the player). An email intent (email apps only; none: **Android's Share
  menu**) to **cyd.classic.games.logs@gmail.com** (Tom may make a repo's own address later), **one zip attached**:
  the log, settings, the engine's notes **and a text file holding what the handhelds' relay email's body holds**
  (versions, device, Android, screen, memory ...). The email's body: **the player's answers** - questions such as
  the problem, which game, what area, what happened, what should have happened - either leading lines in the body
  or **asked in a "Report a Problem" dialog that then makes the email** (Tom leans to the dialog; mock-up first). **Say
  plainly what is sent: no personal information, only troubleshooting info** (make and model, Android version,
  memory ...).
- **Tom, 2026-11-28 (09:27)**: **the Report a Problem dialog** (mock-up approved) - the gold button **"Send via Email"**.
  **Title Case always for button text and menu item names** ("Report a Problem", "Send via Email", "Cancel").
  **A checkbox to include a save of the current game**: made at that moment for the report alone - like the engine's
  own save, but **never in a save slot, never overwriting anything**. Report a Problem **on the menu, available at any
  point the app is running** (also the chooser's hold menu). **The handhelds stay as they are** (Send Logs by the
  relay) - this is the Android app's alone. **Built** (0.12.0, PM 0.22.1, engine 0.226.5): `ReportDialog` (the form),
  `Report` (the zip - REPORT.TXT, DEVICE.TXT, log.txt, settings.cfg, engine/..., save/... - and the intents: a
  mailto selector, else the Share menu, else the zip in the GoldBox folder), `ReportProvider` (our own content
  provider for the zip, the cache's `reports` folder only - no androidx); the front end's `android_report` fills it
  in and makes the save (`play::snapshot` into games/_CYD/_REPORT/SAVE); the chooser's hold menu: op 18. LogSender,
  ReplyDialog and the INTERNET permission gone.
- **Tom, 2026-11-28 (10:54)**, from 0.12.0 on his Pixel 10a ("The Report a Problem function works" - in a game and at
  the chooser):
  - **Every screen of the app keeps clear of the camera hole / notch** - the scan's page didn't. A new view takes
    `GoldBoxActivity.cutoutInsets()` (or the window's insets) in the version that adds it; check with the emulator's
    cutout overlay (above).
  - The scan's page: **"Processing Game Files"** (not "Looking for Games").
  - **See What's Sent: each text file tappable**, showing its contents (DEVICE.TXT and the rest).
  - **Device Info**: each of the nine games **"Steam Version" / "GOG Version" / "Unknown Version" / "Not Present"**;
    and **what the app can see of the device - the same as a report's DEVICE.TXT**. Its version line with the **v on
    each version** ("engine v0.226.5").
  - **The menu's X closes the menu and returns to the game** (never Back - the arrow by the title is Back). **Quick
    Actions has the back arrow too.**
  - **Clean Up Game Files closes the menu as it starts** (its lines were hidden); **its Continue returns to the menu**,
    not the chooser. **Rescan Game Files the same** - it left the menu locked open.
  - **A menu line with a set of choices** (Game Sound ...): **a drop-down list or radio buttons**, not Left / Right taps.
    **Tapping a line's name shows its help text**; a switch changes only by its switch side. **Journal Font: each
    font's name shown in that font.**
  - **The chooser's bar: the version shown only when it fits** (the Pixel 10a's didn't); **the app's version always at
    the foot of the main menu**.
  - **Device Info, each game** (10:56): **the journal** found, recognised and processed; **the cluebook** found,
    recognised and processed; **the music** (the games that have it) found and processed. **Laid out** (10:57): each
    game's title across the full width in gold, its lines under it slightly indented, in white.
  - **About** (10:59): "Gold Box Game Engine" in its name column broke badly - **"Gold Box" / "Game Engine"** on two
    lines (0x1F in a line's name is the app's line break).
  - **"Companion" is the Gold Box Companion's name, not ours** - a new name for those features in all three repos;
    names proposed to Tom first. (11:22: not Info Panel / Adventurer's Panel / Scrying Glass / Map & Party - **"in the
    spirit of the D&D magic ... implying sight or knowledge beyond the normal"**; nor Spirit View, Clairvoyance,
    Augury.)
  - **Device Info: each game's art too** (11:22) - Steam's box art or the GOG logo, found and processed or not
    (PM 0.23.1); not a release on its own. (11:27) **A choice's list in its values' own order** (Button Size: Small,
    Medium, Large, Huge). **All help text exported for Tom to review and edit** - `GoldBox-Menu-Help.txt` (an [ID] a
    block: the menu's MItem, RULEn / FIXn / QUICKn the engine's tables); his edited file, uploaded back, goes into the
    code (the engine's tables in the CYD repo).
  - **(11:56) The name: "Crystal Ball"** (its features "Crystal Ball Features") in place of "Companion" (all three
    repos) - **renamed again 2026-11-30 (17:15): "Map / Party" on screen (the tab MAP / PARTY, labels, help), "the
    Enhanced Map/Party Display" in documents**; every old mention rewritten, CHANGELOG and release notes included (this
    file's other lines say the new name, whatever the date). **Game Font's list: each name drawn in its own font**
    (pictures made by the scan). Then a release.
  - **(12:02) The menu's help text**: **the main menu shows each line's help under it all the time** (a tap there
    opens another page, so help on a tap was useless - and a controller / Android TV player needs it); **other pages:
    smart** - a page whose lines and help all fit shows every help line; a longer one shows a line's help when it is
    highlighted or tapped.
  - **(12:39) The cluebook maps too small on a phone to read the markers** - the Enhanced Map/Party Display gets a **maximised
    map**: **the swap button cycles - map and party swapped, then the map alone as large as fits between the
    controls and the game, then back**. The markers / key from the cluebook maps next (the tap on a marker for its
    text stays the idea; Tom unsure how it works in practice). **Built** (0.15.0): `Shell.picMode()` (prefs `pic_mode`: 0 laid out, 1 swapped,
    2 the map maximised - `CompLayout.choose(..., mapMax)`: the map alone in the largest strip / room candidate,
    upright centred between the game and the controls; the swap button stays, no "tap for the party").
  - **Built** (0.14.0, PM 0.24.0, engine 0.226.6): the Enhanced Map/Party Display's tab reads MAP / PARTY; Game Font's list shows
    the scan's pictures (the front end's FONT0-3.IMG - a list value's picture after 0x03, an ImageSpan); MenuDrawer's
    `helpAll` (the main menu; another page when `fitHelp` finds it fits with every help line).
  - **(11:36) Game Sound's list: Off, PC Speaker, Tandy, Gateway, Treasures, Darkness** - a recording greyed without its
    game; **Game Font's: Original, Clear, Clear CAPS, Darkness** (asked: each in its own font - proposed); **Game Fixes
    with the games' full names**, wrapped (PM 0.23.2; a list value after 0x02 is greyed in the app).
  - **Built** (0.13.0, PM 0.23.0): `Shell.relayout` pads the scan's page and notices by the cutout; MenuDrawer's
    kinds G (a group's gold title, its T lines indented) and a choice's values (the row's 5th field, 0x1F between ->
    a PopupMenu with the one set ticked; a pick is op 19 with how many places on; `FaceSpan` for Journal Font), a
    tap on a choice's / switch's name shows its help, the switch alone flips; the foot's version; ChooserView's version
    hidden when it doesn't fit; `Report.device` (DEVICE.TXT's and Device Info's device lines -
    `GoldBoxActivity.deviceInfo` for the front end); ReportDialog's file rows open a viewer.
- **Tom, 2026-11-28 (19:15) - before the markers: Curse's cluebook maps drawn in pieces** (Tilverton City the left half
  of the 16 x 16 map whose right half is the Thieves' Guild; the Sewers three strips side by side, the book's Sections
  1 - 3, its rows numbered on down the strips): found in the game's maps and **put together into the one 16 x 16
  picture**, the area's name the piece's the party is in; "Curse has several of these partial maps ... figure out
  which ones go where". Showing a piece alone and larger: Claude to decide, by testing (not built: the strips are the
  map's full height or width). **21:55**: the pieces found inside maps already shown (Curse's Shrine of Bane in Zhentil
  Keep's blank corner, the Grand Ruined Temple's Level 2 in Level 1's, Oxam's Tower's seven levels round the Dagger Falls
  Dungeon - Level 2's stem drawn apart from its body) **put in**, and **every game's cluebook reviewed for maps left out
  the same way** (drawn in pieces, or as parts of another map). **23:00: the rest fixed too** ("They need to be
  right, or the game will appear incomplete / hacked together") - Secret's Dungeon 3 - 6, Champions' Catacombs and
  the rest, PoolRad's castles and Sorcerer's Island, Pools of Darkness's quarters, Curse's ruins, Gateway, Treasures.
  **2026-11-29 00:06: "Solve those maps!"** - 139 of the 199 game maps had a cluebook picture; the ~40 the books draw
  but the search missed (Pools of Darkness, Gateway, Treasures first) to be solved.
- **Tom, 2026-11-29 (09:11) - updates on Android, the app's own** (as the handhelds' auto-update; Obtainium not
  supported, never mentioned): **a check when the app starts** (quiet - nothing said when there's none or no network)
  and **System › Check for Updates** in the menu (says so when it's up to date). Found: **"There's an update to Gold
  Box Game Engine. Would you like to download and install it?"** - **Update** / **Cancel**; Update downloads the
  release's APK and installs it by Android's installer (the player confirms; "Install unknown apps" allowed once).
  **Only in our own build**: the GitHub releases' APK, signed with our key - the menu line and the check absent
  otherwise. **The F-Droid build has none of it - nor the INTERNET / install permissions** (a permission is the
  manifest's, fixed when the APK is built: so the updater and its permissions are a build flavour of their own,
  the F-Droid recipe building the one without; the signature check as well, for any other build). Mock-up first.
- **Tom, 2026-11-29 (09:16 - 09:21)**: the update notice's **What's New** link (mock-up approved) - a page of the
  release notes from the installed version to the new one, newest first, Back to the notice. **The release notes
  (fastlane changelogs) in plain, player's words** - "Added maps for Moander in Pools of Darkness", never map files,
  blocks or code; **every old one rewritten so** (CHANGELOG.md stays the developers' detail). **System › Change Log**:
  the whole history in a scrolling pop-up (as the scan's page) - every build, F-Droid's too (from the app's own
  copy of the notes, no network). No switch for the check at start.
- **Built** (0.20.0, PM 0.29.0): flavours `github` / `fdroid` (app/build.gradle; `src/github` - `Updater`,
  `UpdateReceiver`, the permissions; `src/fdroid` - a stub `Updater`); `Notes` (the notes, Change Log, the card the
  What's New page uses); the front end's System page asks `canUpdate` and calls `checkUpdate` / `showChangeLog`.
  Release notes from now on: plain words, as the rewritten ones. A debug build tests the updater with a versionCode
  in Android/data/<app>/files/update-test. **0.20.1: never GitHub's API** (60 asks an hour per address - a carrier's
  shared address ran out; Tom's Pixel said "couldn't reach GitHub"): the releases/latest redirect, the APK by its
  name, releases.atom and raw.githubusercontent.com for the notes. **Tom, 14:16: the real cause was his phone's own network switch for the app**
  (Settings › Apps - the permission added by an update came in turned off); 0.20.2's "couldn't reach GitHub" message
  says to check it.
- **Tom, 2026-11-29 (13:54 - 14:00)**: 0.20.0 drew Play Protect's "may be harmful" on his tablet (0.19.0 had been
  scanned and approved) - the install permission (REQUEST_INSTALL_PACKAGES) on a side-loaded app. Offered: the
  browser installing instead (no permission), a notice only, or keeping it - **Tom: keep the self-install**; a Play
  Protect appeal (https://support.google.com/googleplay/android-developer/contact/protectappeals, the developer's
  to file). Don't propose removing the permission again unless Tom raises it.
- **Tom, 2026-11-29 (14:48) - the folder screen, step by step** (the first start): remind the player to copy their
  Steam / GOG game folders; three places - 1. the app's own folder (not recommended: uninstalling deletes the
  saves), 2. **Documents › GoldBox** on internal storage or an SD card (**recommended** - the saves are safe; needs
  permission), 3. a folder of their choosing (needs permission). **Never recommend a folder in the root of
  internal storage** (sloppy, not modern Android practice - the 0.1 default, Internal storage › GoldBox, goes);
  then where they put them, a scan, the results. Flow and mock-ups to Tom first.
- **Tom, 2026-11-29 (15:41) - the first-start screens' mock-up, his changes**: screen 1 "you will copy those game
  folders to this device in a later step" (never "in a moment"), no "Nothing from the games comes with this app";
  screen 2 **Internal Storage and SD Card shown alike** (the player decides); screen 3 short - "... This app needs
  your permission to read and write those files.", the detail behind **an (i) button** (what is where, what has
  permission to what); screen 4 titled **"Copy Your Game Files"**, its buttons questioned (Copy path, Open in Files,
  a Look for My Games before anything is copied); the last screen **all nine games, never cut short** - each title
  a heading, under it one line of ticks / crosses: Steam / GOG / Unknown Version, Art / Logo, Adv. Journal,
  Cluebook, Music (where the game has it) - Device Info's, more compact. **Keep the words few** ("make this simple
  for people, not hit them with a wall of text").
- **Tom, 2026-11-29 (15:50)**: screen 2 titled **"Where to Put Your Games"**; About This Permission also says **the
  app won't work without it** (beside "turn it off any time"); screen 4's button **"Copy Complete. Scan for My
  Games"** (in place of Copy / Open in Files / Look for My Games). Asked: the work for one-folder access (Android's
  Storage Access Framework) in place of All Files Access.
- **Tom, 2026-11-29 (15:56)**: **All Files Access stays for now**; one-folder access (Android's Storage Access
  Framework) is a later project (docs/TODO.md). Build the screens. **Built** (0.21.0, PM 0.30.0): `SetupActivity`
  as four steps (Welcome, Where to Put Your Games, Allow Access with the (i), Copy Your Game Files - "Copy Complete.
  Scan for My Games" checks the folder holds games first); kinds `documents` / `picked` (the game folders in the
  player's folder, conf and log in the app's own - `gamesDir` / `confDir` / `logFile`), `private`; the old
  `default` / `chosen` kept for players set up before (never moved; their settings.cfg copied along on a change);
  prefs `setup=copy` brings the player back to step 4; the scan's page ends on **Your Games** (`ScanView`, the
  front end's 0x02 lines).
- **Tom, 2026-11-29 (17:06 - 17:10)**: Your Games' red Queen cluebook - the cluebook maps never covered The Dark
  Queen (no table; its maps are HLIB, the tools read DAX only). **Build the Queen's cluebook maps** (#1); **no amber
  "maps coming" mark** (#2 skipped - the summary stays ticks and crosses). His phone's report: still app 0.21.0 /
  PM 0.30.0 after he "updated" - the music crosses were 0.21.0's miscount.
  **Built** (0.22.0, PM 0.31.0, engine 0.239.0): 15 of the Queen's 20 maps from its Steam cluebook (the engine's
  `tools/cluebook/queen.py`, `pieces_QUEEN.json`; `cluebook::Map::w / h`, `kGlb`); the levels not found (Naulidis,
  Hulderfolk Wood, Aldinanachru's Ground / Guest Room, the Tower of Flame's 0 / 3, the Abyss, Hawkbluff's Level Three
  / Dungeon) drawn from the game's map - in the engine's docs/TODO.md.
- **Tom, 2026-11-29 (19:29)**: the update to 0.21.1 installed and worked (how - in-app or by hand - he isn't sure); the
  first-start screens tried on his phone and tablet after an uninstall - **they work**; the Play Protect appeal not a
  concern now (he'd need guiding through it - later). **Next: the cluebook markers.**
- **Tom, 2026-11-29 (19:50) - the cluebook keys (the markers' first step)**: each map's key (its numbered entries,
  read from the player's own cluebook PDF). **A handheld: the Key view scrolls like the port's other text windows.**
  **Android: on a phone sideways a tap on the map flips to the party, as before; a legend button - a star in a
  circle - in the Enhanced Map/Party Display's strip brings up the key** (a scrolling pop-up).
  **Built** (0.23.0, PM 0.32.0, engine 0.241.0): the Dark Queen's keys; a handheld's Y Map > Key > Party (the key in
  the journal's text viewer); the app's legend button (comp's 6th field, op 20 -> the journal viewer).
- **Tom, 2026-11-29 (20:04)**: after a first start on his Tab S2, **Back at the chooser brought the first-start screens
  back - it must leave the app** (0.23.0: SetupActivity starts the game with its own task cleared and
  `finishAndRemoveTask`; Back at the chooser `finishAndRemoveTask` too).
- **0.24.0** (PM 0.33.0, engine 0.242.0): Pools of Darkness's and Champions' keys; a key for part of a map (the place
  the party is in). Curse, PoolRad, Secret, Treasures, Gateway and Death Knights lay their keys out otherwise - next.
- **Tom, 2026-11-29 (22:12)**: an update's start that made the cluebook maps again went straight to the chooser
  - **it stops at Your Games with its button** (PM 0.34.0, Android only). **0.25.0** (PM 0.34.0, engine 0.246.0):
  Death Knights', Pool of Radiance's and Treasures' keys. **Tom, 22:51: "finish the keys for all the games"** -
  **0.26.0** (PM 0.36.0, engine 0.247.0): Secret's, Curse's and Gateway's; the GOG books are the Steam scans (keyed
  too) but GOG Secret / GOG Gateway (no text layer, no maps yet). Keys read but not shown (no map in the table yet):
  the engine's docs/TODO.md.
- **Tom, 2026-11-30 (06:38) - the Character Editor on Android** (the engine's `play::edit_*`, its brief the CYD repo's
  docs/character_editor.md; the handhelds' page is PM 0.35.0's): an interface of the app's own. Mock-up made
  (https://claude.ai/artifact/3tF1ZYrdRgDb4X6Z8JLUtP - a full-screen page from Cheats: member ‹ name ▾ ›, Game's Limits
  switch, Undo All, tabs Stats / Items / Add Item / Spells / Effects; − / + and tap-to-type values, Condition a
  drop-down, item cards with their actions, Add Item's search, Magic / All and A-Z rail, Give). **06:44 Tom: "Go ahead
  and build it."** **Built** (0.27.0, PM 0.37.0, engine 0.248.0): `EditorView` (channel 6, the front end's
  `android_editor_text`; taps by `GoldBoxActivity.nativeEditor(op, arg, text)` -> `android_editor_op`, each done as the
  handhelds' page's buttons do it; a value / the name typed in Android's box when the front end's "kb" line says so;
  Condition's words from `play::edit_choice_word`; a controller's row outlined only with a controller in use; Back
  keeps the changes). No race / class under the member (the engine doesn't give them).
- **Tom, 2026-11-30 (07:44) - the map key's pop-up**: **left justified, never centred or first-line indented - a
  numbered list**: each item's first line flush left with its number, its following lines slightly indented (a
  hanging indent). **Built** (0.27.1): `JournalView.numbered` for a title "Key: <area>" / "Map Key"; journal entries
  keep `paragraphs`.
- **Tom, 2026-11-30 (07:58 - 08:05) - the Character Editor's items and spells, the key's title**: **Readied shown
  first, before the name** (as the game's list); **the Readied tag is the toggle** (no Ready button in the card);
  the not-readied word **"Not Equipped"** (never "Unready"); **"Quantity" before the count's − / +, and none at all
  for an item that doesn't pile**; **a weapon's / armour's magic bonus can change** ("Plate Mail" -> "Plate Mail
  +5"); the Spells tab "doesn't appear to do anything" - it shows the spell book too now. **The key's pop-up titled
  "Map Markers"** (the star button's meaning). **Built** (0.28.0, PM 0.38.0, engine 0.249.0): EditItem pile / bonus /
  plus, ItemAct PlusUp / PlusDown (only to a plus the game's words name); channel 6's "b" lines.
- **Tom, 2026-11-30 (08:27 - 08:43)**: **goldbox.robotlions.com** (source github.com/robotlions/gold-box-next, no
  licence - ideas only, nothing copied) edits items by their raw fields: type, bonus (0x32), "Effect1 (charges)"
  (0x3C - a wand's charges; a scroll's spell), Effect2 / 3, weight, ammo (0x39, shown only when above 0), the three
  name words from lists, Duplicate Item - ideas for the editor, Tom's choice. **The "one-way doors" are mostly
  portals / stairs**: the games pack a place's parts into one 16 x 16 map and a door's (or stair's) step jumps the
  party elsewhere on it - Champions' Flying Citadel (5,15 E / 8,15 W the towers' stairs; the cluebook's Main Tower is
  the map's bottom, the Second Citadel's four parts the rest, the tower levels 2 x 2 boxes), Curse's Teshwave ruins
  (GEO6:69 - its book's 24 x 15 map; the "Exit" arrow is 6,10 W), and other maps of the series. Engine 0.250.0's
  `play::map_portal` finds them (each door's step script run dry). Next: their symbols (stairs up / down, portal,
  exit - options shown to Tom 08:5x), and those maps' cluebook pictures from their pieces. Tom's idea for checking
  where the party is: DOSBox's Area map in the original.
- **Tom, 2026-11-30 (09:39) - the answers**: **stairs: option A's rungs** (up / down - not its portal ring); his worry:
  the details may be lost at the maps' size. **No portal symbol unless it is a portal in the game's story.** **The
  maps laid out as the cluebooks lay them out** ("much better for human readability") - to try: the party's arrow
  placed on that layout, and a map wider / taller than 16 x 16 shown well. Option B's paired letters (two A's for the
  two ends) the fallback idea, not as good as the book's layout. **Charges and Duplicate Item in the editor: yes** -
  built 0.29.0 (PM 0.39.0, engine 0.251.0: ItemAct ChargeUp / ChargeDown / Duplicate).
  **Built** (0.30.0, PM 0.40.0, engine 0.252.0): Curse's Teshwave ruins laid out as the book draws them (24 x 15) -
  the engine's `cluebook::layout` (tools/cluebook/layout), the picture's arrow and the drawn map by it; a square
  the book doesn't draw there: the plain map. The other packed maps (the Flying Citadel first) next.
- **Tom, 2026-11-30 (11:55 - 12:05) - Developer Mode** (hidden; for checking maps without playing there): turned on
  by seven taps on the version line at the main menu's foot (Android; a countdown note after three) / seven Selects
  in System › Device Info (handhelds) / `developer=1` in settings.cfg; a switch on its page turns it off. System ›
  Developer: Jump to Map (the game's maps by cluebook name, a square and facing picked on the drawn map), Jump Here
  (a strip button: tap a square of this map), Doors That Move You (each with Go Through), Where Am I (area, map,
  square, facing, the book's place), No Random Encounters, Walk Through Walls. Android and the handhelds; not the CYD
  boards. **Turning it on makes an engine save in a hidden slot of its own; while it is on the game's saves refuse
  ("No Saving In Developer Mode!"); turning it off restores the game as it was** - Developer Mode can't corrupt a
  game. **Export Game State** (its page): a Developer Mode save zipped and emailed to the logs address, for Claude to
  see exactly what Tom saw. **12:10 - all of Claude's additions, yes**: every write to a game's save folder refused
  (Save Current Game, Modify, Drop, Remove, Add Character's files - the engine guards the folder), Continue from Last
  Save ignores Developer Mode; turned on only at the exploring menu (at the chooser it unlocks the page, the hidden
  save made when a game opens); it stays on across a restart, the hidden save kept, until turned off; **Restore Now**
  (back to the hidden save, Developer Mode left on); **a "DEV MODE" badge - bold white on red** - while it is on;
  Export Game State with a "What's wrong here?" note and a screenshot (the zip: the save, Where Am I, the log, the
  screenshot - to the logs inbox, never a repo; Android by email as Report a Problem, the handhelds by the relay,
  the save encoded as text by the port); **Import Game State** (a state Claude sends, dropped in the GoldBox folder,
  loaded in Developer Mode). Mock-up: https://claude.ai/artifact/GiZX88Ezb5jqJ76rJvNbAA - **12:25 Tom: good; build it**,
  with **Jump to Map's map zoomed out to an overview** (more of the map in view) and **the drop point dragged** on it
  (tap, or tap and drag).
  **Built** (0.31.0, PM 0.41.0, engine 0.253.0): `JumpView` (channel 7 - Jump to Map's second step and Jump Here: the
  whole map, the drop point tapped / dragged, the facing, Jump op 21 / Cancel op 22), the strip's red crosshair
  (op 24; `CompLayout.shown` 6 while on), the badge with Where Am I (channel 8), `ExportDialog` (Report's export
  kind); the version's seven taps (op 23). Jump Here opens the picker rather than taking taps on the Enhanced Map/Party Display's
  map itself; No Random Encounters skips every fight (scripted ones too) - Tom told 0.31.0.
  **Tom, 13:32: a brief function check in PoolRad - "everything worked as expected".** Next: the Flying Citadel's map.
- **Tom, 2026-11-30 (13:4x) - the Flying Citadel (Champions, GEO3:96)**: its book page is separate drawings (the hall and
  main tower, the towers' 2 x 2 floors, the Second Citadel's four parts); **shown at the game's places** - one 16 x 16
  picture, each drawing / box cut out and put where that part lies in the game's map (the book's stair icons say which
  squares are stairs), as the maps drawn in pieces.
  **Built** (0.33.0, PM 0.43.0, engine 0.257.0): 13 pieces of GEO3:96 on page 25; the seventeen tower levels are three
  boxes in the game (the stairs' script's tables), shown as "Tower Levels" and the Wind Captain's Chamber.
- **Tom, 2026-11-30 (17:11)**, 0.33.0 on the Tab S2 upright: **the swap button must never vanish** - a mode the room can't
  show is passed over (`Shell.relayout`), the button stays while a mode other than the first is set; **the Map Markers'
  wrapped lines the same indent for every item** (`JournalView.numbered`: spans set after the text). Built 0.33.1.
- **Tom, 2026-12-01 (06:44)**: 0.33.1 **broke the swap on the S2 upright** (only the maximised map left) - **the
  swap's main purpose is swapping the map and the party**; the maximised map came later. **07:44: the swap exchanges
  the two pictures' places in the layout as it is - never a layout of the app's choosing, never judged too small**
  ("letting the user decide what's important and what is too small to read, not you"; 0.34.1's legibility pick was
  wrong): `CompLayout.choose` takes the unswapped choice and its swapped twin (same arrangement, strip, room) - 0.34.2. **The
  third press (the map alone) only where it makes the map larger** (Tom, 07:5x: "Skip where no bigger") - elsewhere the
  button toggles laid out / swapped (0.34.3). **What's New had the old "Crystal Ball" notes**: the
  updater reads each note from main, not its tag; the release pages rewritten from main's notes by the Build
  workflow (after each release; `refresh_notes` alone). **A layout change is simulated per device before a release**
  (`CompLayout` runs on its own: a scratch harness with Shell's rooms - the S2, S8+, Pixel 10a, both ways round).
- **Tom, 2026-12-01 (13:10 - 13:42) - the engine's code review**: the review (engine repo's docs/CODE_REVIEW_TODO.md)
  covered the engine only - not the PortMaster front end, not this app's Java. Its fixes (engine 0.258.1) reach the
  app by the pin (PM 0.44.1 took them, with `plat::is_link` / `close_ok`): **built 0.35.0**. A review of this repo's
  own code was offered (findings first, nothing fixed till Tom says).
- **Tom, 2026-11-30 (13:41) - Gateway's VGA mode in the app** (engine 0.254.0, another session's): nothing of the
  app's own needed - the front end's canvas is a byte a pixel for Gateway and takes the engine's 256 colours; PM
  0.42.0 puts a fight's colour swap back over each palette write. **Built** (0.32.0, PM 0.42.0, engine 0.254.0).
- **Tom, 2026-12-04 (06:39) - dual-screen devices**: his AYN Thor, Anbernic RG DS (Android, 640 x 480 both), RG DS
  Plus (Linux - the PortMaster port's; a secondary goal there) and Retroid Pocket 5 with the Dual Screen Add-On (both
  1920 x 1080). **The game always on Android's primary display. The menus and the Map Markers key on the secondary.
  The Map / Party pictures: "as much flexibility as possible"** - each beside the game (the primary's room - a 16:9
  primary has it, a 4:3 one doesn't) or on the secondary, together or apart, the player choosing which is where; the
  swap (map <-> party) stays. **The journal viewer on either screen, a button moving it.** Mock-ups first. Findings
  and the way to build it: docs/TODO.md "Dual-screen devices".
  Mock-up https://claude.ai/artifact/NpBp7WpqC1DP5BXb3h4qua - **06:48 Tom: "The mock ups look good."** **The Party put
  away (Thor): the game centred on the top screen, the map on the second; a tap on the map shows the Party, another
  the map** (as a phone sideways; "Tap for the Party" on it) - its artboard added.
  **06:52 Tom: "the user [should] be able to swap the displays" - Display › Game Screen: Primary / Secondary**
  (default Primary; the game's window on that display, `ActivityOptions.setLaunchDisplayId`; the rest on the other).
  Android knows primary / secondary, not top / bottom (the Retroid's primary is its lower screen). The secondary
  removed mid-game (the add-on unplugged): the game back on the primary, the rest as on a one-screen device.
  **06:52 Tom: "build it"** - **Built** (0.36.0, PM 0.45.0): `Dual` (screens, Game Screen kept in files/game_screen),
  `SecondScreen` (a presentation, NOT_FOCUSABLE) / `SecondActivity` (where a presentation can't go - the primary when
  the game is on the secondary), `Shell.attachSecond` / `relayoutDual` / `SecondView` (the strip: Swap, Layout,
  Map Markers, Jump Here, Menu; prefs `dual_layout` 0 - 4, `dual_swap`, `dual_tap`, `dual_journal_here`); the menu,
  editor, picker, journal and PDF views made a second time in the second screen's context and the text routed to the
  ones in use (`route`). Tested on the emulator's simulated second screen only; Tom's devices are the real test.
- **Tom, 2026-12-04 (13:39) - 0.36.0 on the Thor**: the map and party on the second screen and the Layout button work.
  Wrong: **no move button on the journal / cluebook viewer** (a PDF's bar has page numbers and X, room for it - the
  mover was only on the text viewer); **an open journal / PDF captures the controller** - the game can't be played
  with the cluebook open on the other screen (**the controller goes to the screen last tapped**); **the second
  screen's menu runs off the bottom** (Game Screen's list worst). **"It seems kludged together ... needs to be
  simpler"**: Tom's idea - Display lines choosing the screen of each: the game, the map, the party, the journal;
  then the one-screen layout buttons to match. A separate layout per map / party position isn't needed with a swap
  button. **Tom is trying it more before anything changes** - a proposal first, nothing built until he chooses.
- **Tom, 2026-12-04 (14:02) - the simpler two screens, agreed** ("I agree with your suggestions"; **one-screen devices
  stay as they are**): **Display › Screens** (only with two screens) - **Game: Primary / Secondary; Map: Game's
  Screen / Other Screen; Party: Game's Screen / Other Screen / On a Tap; Journal: Game's Screen / Other Screen**
  (relative to the game, so moving the game never makes a nonsense mix). The app arranges: a picture on the game's
  screen beside the game where there's room (a 4:3 game screen: greyed, "No room - shown on the other screen"); two
  on one screen side by side or stacked, whichever is larger; nothing beside it, the game centred; **the menu always
  on the screen without the game**. **The strip: Swap, Map Markers, Menu** (+ Jump Here in Developer Mode) - **no
  Layout button**; **Swap: on different screens they trade screens, on one they trade places, Party on a Tap - the
  tap**. **The move button on both viewers** (text and PDF), the same as the Journal line. **The controller follows
  the screen last touched**: a journal / PDF on the other screen leaves it with the game and the game runs; a tap on
  the viewer gives it the controller (a thin gold outline), a tap on the game's screen gives it back. The choice
  lists on the second screen drawn inside the menu (Android's pop-up ran off the bottom).
  **Built** (0.37.0, PM 0.47.0): the front end's Map / Party / Journal Screen lines (`shell::dual` -> `Shell.dual`,
  prefs `dual_map` / `dual_party` / `dual_journal`); the Layout button and `dual_layout` gone; `Shell.dualSwap` by
  `mapWhere` / `partyWhere`; `PdfView.setMover`; `Shell.otherFocus` / `viewerKeys` (a touch on either screen) with the
  gold outline; the front end's `journal_detach` / op 25 let go of a viewer on the other screen;
  `MenuDrawer.choiceList` / `windowInsets` on the second screen.
- **Tom, 2026-12-04 (16:01 - 16:06)**: on his RG DS (Android, GOG games) **GOG Secret's and GOG Gateway's cluebooks
  weren't recognised** - their own scans (no text layer; Gateway 96 dpi 1-bit, Secret two parts at 300 dpi), never
  given tables (the engine's TODO "Cluebook gaps"). **"Build those out now. That should have been done long before I
  announced the Android release on Reddit!"** - their maps, area names and markers.
  **Built** (0.38.0, PM 0.48.0, engine 0.260.0): the engine's GOG tables (`kMapsGogSecret` / `kMapsGogGateway`,
  `Book::text` false; `tools/cluebook/gog.py` carried the Steam grids onto the GOG pages), 1-bit pictures; every
  map named. **The keys' words not shipped** - the cluebook's text must come from the player's own copy (the
  engine's rule: nothing of the books in the repo); for those two, a proposal to Tom (the star opening the player's
  cluebook at the key's page).
- **Tom, 2026-12-04 (16:56)**: **the ★ opens the player's own cluebook at the map's key page** where the book has no
  text (GOG Secret / GOG Gateway) - "a good workaround ... instead of trying to OCR the contents". **Secret's book
  draws 32 maps** (Tom counted) - the table had 12 (both editions): find the rest. **The RG DS (menu on the bottom
  screen, game on top): the Character Editor's typing box never brought up the keyboard.**
  **Built** (0.39.0, PM 0.49.0, engine 0.260.1): the star - the engine's `Sink::key_page` (the Steam book's key places
  moved to the GOG pages), the front end's "P" lines / `key_book_page`, `PdfView.open(..., pdfPage)`; the typing box -
  `EditorView.Box` drawn in the editor on a presentation, `GoldBoxActivity.secondFocusable` while it is up. **Secret's
  13 missing maps** (the Mines' 10 levels, the Ruins of Old Verdigris, the two Crevasses) are the game's big
  scrolling areas, built from a few 16 x 16 blocks - the engine doesn't know the party's place in them; put to Tom.
- **Tom, 2026-12-04 (18:09)**: **"start on the Crevasses and continue until you're finished with the Secret maps"** -
  the Crevasses, then the Ruins of Old Verdigris, then the Mines' ten levels: the party's place in each big area
  worked out from the game's scripts, the book's drawing shown with the party's arrow on it.
  **Built** (0.40.0, PM 0.50.0, engine 0.261.0): the Western Crevasses - the place is the script's counters
  (0x4CFD / 0x4CFE, x wrapping at 99, the laps counted - `play::big_pos`); the Map / Party picture the part of the
  drawing round the party. **0.41.0** (PM 0.51.0, engine 0.262.0): the Eastern Crevasses and the Ruins of Old
  Verdigris. **Tom, 21:12: compare against GameBanshee's maps; "don't hesitate to use developer mode to jump to a
  map or even an area so you can walk the maps in game."** **0.42.0** (PM 0.52.0, engine 0.263.0): the Mines' ten
  levels - every map of Secret's cluebook shown (GOG's book prints Level 1's map on Level 3's page: none there).
- **Tom, 2026-12-04 (22:28) - the Dark Queen's cluebook maps next, "use the gamebanshee and other online resources"**
  (GameBanshee has no Dark Queen; the Electronic Gamer's walkthrough used). **Built** (0.43.0, PM 0.53.0, engine
  0.264.0): Naulidis, the Passageway / Air Bubble, Aldinanachru's Guest Room / Ground, the Tower of Flame's 2 / 3,
  Hawkbluff's Level Three / Dungeon. Left (the engine's docs/TODO.md): Hulderfolk Wood, the Tower's Level 0, the
  Abyss (a schematic).
- **Tom, 2026-12-04 (18:18): Back at the chooser didn't exit the app** - 0.39.1: the app takes Back everywhere on
  Android 13+ (no longer left to Android's own gesture at the chooser) and leaves there itself.
- **Tom, 2026-12-04 (18:31) - the Thor's top screen, 0.39.0**: the chooser's sideways carousel ran off the bottom (its
  arrows cut), the tiles to the very edge - **a navigation bar that stays on screen is kept clear like the cutout**
  (0.39.2: `cutoutInsets()` takes the visible bars' overlap too).
- **Tom, 2026-12-05 (09:20 - 09:26)**: **the GBC music pack on the scan's summary** - found or not, and whether it was
  found inside a game's folder; **the scan's log kept on screen at its end** (0.21.0 replaced the log with Your Games
  the moment it was done) - 0.44.0 put a Continue between them, wrong: the log with Your Games under it (22:34, below). His S2: GBC Music turned on crashed the
  app; then no music in Phlan. **Built** (0.44.0, PM 0.55.0): ScanView's 0x03 line, Device Info's GBC Music Pack;
  the front end's log keeps the run before (`log-previous.txt`, in Report a Problem) and takes SDL's log lines
  (logcat alone before - the music player's); the report carries the pack's game settings files (`gbcmusic/`).
- **Tom, 2026-12-05 (09:51)**: the pack's text files were missing (now in, PoolRad's music plays). **The music must
  stop when the game is left** (it played on). **Audio › Check for GBC Music**: finds a pack, or reads it again after
  changes, without a full Rescan. **Built** (0.45.0, PM 0.56.0). Asked: **an in-game music button** (play / pause,
  next, previous) - mock-up https://claude.ai/artifact/B6PQHFVEaWuo8jqdWp6CVt, Tom to choose; the GBC is closed-source freeware (its music: BASS.dll; a HUD, Esc / right-click
  stops, F1 / F2 volume).
- **Tom, 2026-12-05 (10:15)**: the music controls' mock-up approved - **titles tidied** (yes), **the time and length
  shown** ("so long as it doesn't impact the performance of the game"), the handhelds **both** a page and a combo.
  The Steam GBC with its music is in the Project (`GBC_Steam_wMusic.zip`). **Built** (0.46.0, PM 0.57.1):
  `MusicPanel` (channel 9, ops 26 - 30), the music button (strip kind 7 / the pad's item 15 / the second screen's
  strip; `CompLayout.shown` counts it - `Shell.stripCount`). **10:36, his Thor**: the start's scan hadn't found a GBC
  folder copied in with an update (it kept the old "none" list) - PM 0.57.1 looks again when the pack's place changed.
- **Tom, 2026-12-05 (11:01)**: **no extra look at every start** ("I want the app to start quickly. The user can rescan
  ... or run the Look for GBC Music menu item") - PM 0.57.2 takes 0.57.1's out. Two reports from a player's S22 Ultra
  (GOG): PoolRad's journal in GOG Galaxy's `!Downloads` never made (the journal step didn't look one folder down -
  fixed), Gateway's cluebook an edition not known (which file: its PDFS.TXT after a Rescan - the scan notes every
  PDF now). **Built** (0.46.1, PM 0.57.2).
- **Tom, 2026-12-05 (11:24)**: **"Make sure that the logs sent with the Report a Problem include the scan logs"** -
  **Built** (0.46.2, PM 0.57.3): the front end's `_CYD/SCANLOG.TXT` (every line of the last scan that found games),
  in the report as `scanlog.txt`; the handhelds' Send Logs takes it too.
- **Tom, 2026-12-05 (12:47 - 12:54) - the best PDF, books recognised by their contents** (the PM repo's CLAUDE.md has
  it; the front end and the engine's): the journal and cluebook picked from every PDF of a game by what is in them, a
  known book found though its file differs, the scan log saying why one wasn't; a cluebook without maps: the star
  opens the player's own PDF. **Built** (0.47.0, PM 0.58.0, engine 0.265.0): nothing of the app's own - the front
  end's `jour::books` and cluemaps (its "F" lines), the engine's `cluebook::make(parts ...)` / `journal::recognise`.
- **The battle map with hit points** (Tom, 2026-12-05 15:52 - 16:07; as the Gold Box Companion's): the Map / Party
  battle view shows every fighter's **hit points in its box**, each box **its real footprint** (1 x 1, 1 x 2 tall -
  a troll -, 2 x 1, 2 x 2: the engine's `combat::squares` sizes 1 - 4; `play::PanelDot` had cut them to 1 / 2), the
  walls and obstacles as now. **No switch** (the original's Aim showed any target's name, AC and hit points).
  **Nothing the party can't see is drawn** (invisible, hidden, otherwise undetectable foes). Colours: **red foes,
  green the party, blue allies** (the party's side, not in the party - charmed, summoned); **a box's fill drains
  as its hit points go** (0: the outline alone) - never another colour for health; **status marks** on the box.
  **Zoom levels**: one showing most of the field (no numbers), then levels where the numbers read. **Android: pinch
  to zoom, drag to pan, double-tap steps the zoom; a tap on a fighter: a card with what the game's Aim tells**
  (name, hit points, AC, the readied weapon, condition); a room too small to pinch in (a phone): zoom buttons.
  **The view follows the action until the player pans or zooms - then it stays where they put it.** Controllers /
  handhelds: a Select combo for zoom (Tom suggested Select + R2 / L2 - Select + R2 is already GBC music's pause:
  to settle). The maximised map mode applies in a fight. Mock-up first, then build (engine: footprints, hidden foes,
  the card's facts; PM: the handhelds' view and combo; app: touch, card). Mock-up:
  https://claude.ai/artifact/UyH1Hc7uz9v1yiWBkM4bAM (to Tom 2026-12-05 16:1x).
- **Tom, 2026-12-05 (21:46 / 22:34) - Curse's travel map names its places on the game's own map** (not the Map / Party
  display), **all of them shown**: the engine's `play::map_labels` (0.268.0), drawn by the front end over the game
  (PM 0.61.0's `video::set_labels`) - nothing of the app's own. **The scan's page: the log, then Your Games under it
  on the same page, no tap between** ("list the scan log on screen ... and then summarize at the end, allowing the
  user to scroll back up"; 0.44.0's Continue between them was wrong): `ScanView`, opened at Your Games. **Built**
  (0.49.0, PM 0.61.0, engine 0.268.0).
- **Tom, 2026-12-06 (11:32) - the scan's page: one gold heading line a game's section, never several** ("a visual
  separator that draws the eye and neatens the appearance of the display ... easier to look over quickly and find the
  information you need"): "Found <game>" or "Updating <game>" (the front end's `scan_heading`, PM 0.61.1), every step
  indented under it; `ScanView` golds those two only. **Built** (0.49.1). (He also asked, 11:28, why things he hadn't
  asked about were changed: 0.49.0 hadn't changed the gold rule - the update's own pass wrote "Preparing ..." lines,
  never gold. Change only what is asked; when a screen looks wrong, find why before saying it wasn't changed.)
- **Tom, 2026-12-06 (13:53) - "Review the latest engine and portmaster changes and releases and integrate them"**:
  check each for what the app must do itself, not only move the pin - a new menu line comes through the drawer, but
  a new file layout or picture path may need the app's own code (`SetupActivity.countGames`) or the front end's
  Android-only path (`art::logo_rgba`, fixed in PM 0.63.1). **Built** (0.50.0, PM 0.63.1, engine 0.270.0).
- **Tom, 2026-12-06 (17:47) - "v0.51.0 doesn't include the latest engine changes. The place names on Curse's overland
  map do not appear. Check that everything is up to date with all the repo's latest."** The names were in 0.51.0 but
  didn't draw in play (the engine's rule - fixed in engine 0.271.2); PM 0.64.1 / engine 0.271.1 had come out after
  0.51.0. **Before a release: fetch all three repos and take the newest of each; check a feature the way a player
  reaches it, not only by a jump straight to it.** **Built** (0.51.1, PM 0.64.2, engine 0.271.2).
- **Tom, 2026-12-07 (08:08 - 08:45) - the Gold Box Companion**: its files are never put in our repos or the app (no
  licence of its own; SNEG licensed it from Joonas Hirvonen for their releases - "The All-Seeing Eye and Gold Box
  Companion are licensed from Joonas Hirvonen", GOG's page; F-Droid takes free-licensed files only) - read from the
  player's copy, as the music. **Steam's games carry it, GOG's don't** (GOG players: gbc.zip from gbc.zorbus.net -
  it unzips to a GBC folder - copied beside the games; the music packs extracted into it). **The folder beside the
  games found by its name's start, GBC*** ("Use a wildcard in your search") - engine 0.271.4 `game_find::gbc_top`.
  **Built** (0.51.2, PM 0.64.4).
- **Tom, 2026-12-07 (09:40 - 09:43) - the scan is smart about every asset**: "Regardless of whether the game versions
  are Steam, GOG, or copied from old floppies, I want the scan to detect all the assets it has available to it,
  including a separate GBC folder. And the scan should choose the best resource depending on what is available,
  including all resources available." Per game (a card may mix Steam, GOG and floppy copies), from every source at
  once - a game's own Companion and a GBC* folder beside the games together (Steam folders plus GOG's GBC download
  too). GOG's Companion download (gbc.zorbus.net) has every game's journal text but no map pictures; Steam's has
  both. A new asset kind follows the rule from the start (the PM repo's CLAUDE.md has it). **Built** (0.51.3, PM
  0.64.5, engine 0.271.5): journals - the text from the fullest Game.dat, maps from any Companion's pictures, a GOG
  scan's plain entries the Companion's text and the rest its pages.
- **Tom, 2026-12-07 (10:19 - 10:23) - Clean Up Game Files and the Companion**: "Did you also check the game file
  cleanup script to make sure it isn't deleting things we want to keep?" - checked by running it (nothing the scan
  uses was removed; a separate GBC folder is never touched). It did remove, from a Steam game's own GBC/Games/<game>/,
  the named characters' icons, the Companion's Head / Body / World / font pictures and its Icons / Levels / XP /
  Effects lists: **"have cleanup keep those three categories ... We may use them later."** A change to what the scan
  reads is checked against Clean Up in the same version. **Built** (0.51.4, PM 0.64.6, engine 0.271.6).
- **Tom, 2026-12-07 (10:31), his Pixel 10a**: **the main menu shows no help text** ("way too long ... It's
  unnecessary. Leave the other menus as-is") - this replaces 2026-11-28 12:02's "the main menu shows each line's help
  under it all the time"; the other pages keep their rule. **A phone sideways: the strip's buttons down the side,
  never across the top of the map** ("the buttons impinge on the map's usable area ... I thought we had made the
  layout smart"): the strip had grown (the key, the music, the battle zoom, Jump Here - `CompLayout.shown` 5 - 8) past
  what one column holds in the low room over the controls, and the rule's only other choice was an edge. **The rule
  now**: a room too low for one column has the side strip in as many columns as it takes; the largest pictures
  decide. **"tap for the party" never takes the pictures' room**: with the buttons where it fits, else left out.
  **A button added to the strip is simulated at every count** (the harness, 5 - 8 buttons) - the layout must hold as
  the strip grows. **Built** (0.51.5).
- **Tom, 2026-12-07 (10:47) - the update check never interrupts a scan**: "the app does an update lookup when it
  starts. But so many of our new versions force a rescan upon start, the update can interrupt the scan, which is bad
  ... wait until any running scans are complete." The start's check and its offer wait until no scan's page is up and
  the chooser or a game is on screen (`Shell.settled`). Anything else the app starts by itself at a start waits the
  same way. **Built** (0.51.6).
- **Tom, 2026-12-07 (12:05 - 12:06), 0.51.6 on the Pixel 10a sideways (two screenshots)**: the buttons were in two
  columns though four fit in one ("you could probably fit a fifth"), the map about 10% smaller than its room, the
  party filling it. **"The 'smart' sizing/layout must be getting bad or inaccurate information, because it's not
  making the right decisions."** It was: a fixed allowance of buttons (5) in place of the count on screen (4), a
  column's length by a round formula 1dp too long, the map sized by the party's height. **The layout is told only
  what is really drawn - counts and sizes measured, never allowances; when it decides wrongly, look at its inputs
  first.** **Built** (0.51.7): `Shell.stripCount` from `kinds()`, `CompLayout.shownSingle` / `sideGap` (gaps 12dp
  down to 6dp for one column), a single picture by its own rows. **Open, the front end's**: the map's fixed 208-wide
  canvas stops a square map at its width (about 6% on the Pixel sideways) - proposed to Tom. **13:13 Tom: "Yes, build it.
  But also check into the cropping of the map images. I feel we're losing usable space to white space surrounding
  the map in the cropped image."** He was right, and the 6% was wrong: with the map sized by its own rows the
  canvas's width costs nothing - the loss was the picture's blank right / bottom margins (1.1 squares each; the
  numbers stand top and left) and the padding round it. **Built** (0.51.8, PM 0.64.7): the margins cut at the draw,
  the map to its picture's edges, and the cluebook's own pixels drawn over the enlarged copy - sharp. **Work a
  claimed gain out in numbers before telling Tom it.** **The party's width
  dynamic**: "we never discussed [it] ... we'll let that slide for now". **In reserve** (no gain today): the strip's
  buttons moved into the controls' area - the Back column closer to the arrow keys, the menu column beside it.
- **Tom, 2026-12-07 (14:37), 0.51.8 on the Pixel 10a**: **"The sharpening is a great improvement. Let's keep
  that."** **The padding between the map and its name narrowed** (PM 0.64.8). **The menu button stays in the strip
  with the other buttons** ("Why did you do that when there is plenty of room for it") - 2026-11-25's rule that sent
  it to the pad's column to make room for the "tap for the party" words is gone; the words never move a button
  (0.51.9). **The Map Markers view, proposed by Tom** ("the markers are pretty illegible ... there's no substitute
  for size"): the star opens **the map as large as possible on the left, the legend in a scrolling text window on
  the right**; closing it returns to the layout as it was. **Sideways the map takes at most two thirds of the
  width** (a third at least for the legend); **upright the map on top, the legend under it**. Claude's thoughts
  given; mock-up before it is built.
- **Tom, 2026-12-07 (17:47) - the Map Markers view, his answers** (the portrait controls: "My mistake ... you are
  correct"): **a tap on a marker's square scrolls the legend to its entry; a tap on a legend entry makes its
  square stand out on the map - "highlighting that square in yellow would be easiest"**. **It covers the game while
  open; no tap or gesture reaches the game.** **A book with no text (GOG Secret / Gateway): the map at the left, the
  cluebook's key page at the right, that page with drag-to-pan and pinch-to-zoom of its own.** **Two screens: the map
  on whichever screen shows it larger**, the legend on the other. **The handhelds get the same view on wide
  screens.** Asked of Claude: pinch-to-zoom on the map itself (it is already maximised), and what a 4:3 handheld
  should do - answered with the mock-up; nothing built until Tom has seen it. Mock-up (to Tom 17:5x):
  https://claude.ai/artifact/GdgC3etQmzTu5DUxRpjM9z - phone sideways / upright, a 4:3 tablet (the map capped at two
  thirds), a no-text cluebook (its key page beside the map), a 16:9 and a 4:3 handheld. Claude's suggestions in it:
  the map keeps pinch-to-zoom and drag (a double-tap back to fit; a tap still picks a marker); a 4:3 handheld - the
  same view at 60 / 40, Up / Down stepping marker to marker with its square lit.
- **Tom, 2026-12-07 (17:57) - the mock-up: "I think they look great! Run with it."** One addition: **a book shown as
  a picture of its page (no text) opens zoomed to one column's width, at the start of that map's marker
  descriptions** - "for known cluebooks, you should be able to create a matrix to reference exactly how to show
  them"; a book not recognised: nothing (no page is known). **18:07** (Claude had said the marker-to-square table
  existed; it does not - **check a thing is there before saying so**): "Carry on" - built in stages: the split view
  first; then the no-text books' key column; then the marker table (the engine's), **the maps read at the highest
  resolution and sharpened, checked against GameBanshee and other walkthroughs, their extra marks worth adding**
  (in our own words); then the taps (marker -> legend entry, entry -> its square in yellow); the handhelds; two
  screens.
  **Built** (0.52.0, PM 0.65.0 - stage 1): the star's key with text opens as `JournalView.markers` - `Split` (sideways
  the map at the left, as high as the screen, two thirds of the width at most; upright the map on top, two thirds of
  the height at most), the map a `ZoomImage` (pinch, drag, double-tap) drawn from the cluebook picture's file with
  the party's arrow (the front end's "M" line), the legend the numbered list under "Map Markers" and the area's
  name, X / Back closing to the layout as it was. Seen on the emulator both ways round (Pool of Radiance's Slums).
  Not yet: the markers' taps, the map on the larger of two screens.
  **Built** (0.53.0, PM 0.66.1, engine 0.271.8 - stage 2): a book with no words - `JournalView.bookPage` (the front
  end's "B" line: the PDF, the key's page, the column's edges and the first entry's top, the engine's
  `cluebook::key_col`, made by its `tools/cluebook/keycols.py` from the Steam edition's key boxes): the half of the
  spread the key is in, opened one column wide at the map's first entry (`ZoomImage.startAt`). Seen on the emulator
  upright in GOG Gateway's Yartar. **Tom, 22:09: the engine's newest (Curse's travel map names, 0.271.8) goes into
  the next release** - in 0.53.0. (The emulator on this machine: its system dies in a loop unless given 3 GB -
  `-memory 3072` - and a wiped start; install only after it has settled.)
  **Built** (0.54.0, PM 0.67.0, engine 0.271.9 - stage 3): the marker table - the engine's `cluebook::markers`
  (3,503 markers on 183 maps, read from the Steam books' map pictures enlarged and sharpened - 150 dpi is the finest
  any edition in hand has -, its `tools/cluebook/markers/`): **precision first** - a number is kept only where its
  map's key has it and nothing crowds it; about one key number in nine is not placed yet; five maps looked over by
  eye, every kept number right. The taps: `ZoomImage.tapper` (a marker's square -> the legend scrolls to its entry,
  tinted), an entry's tap -> `ZoomImage.light` (its squares yellow). **Open**: the flagged maps filled in by hand,
  GameBanshee's and walkthroughs' maps set beside ours (their extra marks), the handhelds' view, two screens.
  **0.54.1** (PM 0.67.1, engine 0.271.10; 2026-12-08): the table looked over by eye - every flagged map of the eight
  DAX games, three of the Dark Queen's: 262 numbers added, 5 taken out (3,760). **Open**: the Dark Queen's other
  maps (its letter-and-digit signs - A1, E3 - misread as numbers: its weak book), the 104 maps found complete not
  looked over, the walkthrough comparison, the handhelds' view, two screens.
- **Tom, 2026-12-08 (07:50) - the order**: "Finish the two screen devices first, then the handhelds' version."
  **GameBanshee: an agent reviews their maps against the cluebook findings and reports - "don't actually change
  anything yet. I'm afraid their map markers won't match up and I don't want to mess up what we already have."**
  Nothing from GameBanshee or any walkthrough goes into the marker table until Tom has read the report and said so.
  **Built** (0.55.0 - two screens): `Shell.journalText` - the Map Markers text to both journal views, `JournalView.setPart`
  (1 the map alone under the bar, 2 the key alone) and the `MarkLink` they share; the map's screen by `Shell.inches`
  (the shorter side, the display's own dpi); `closed` -> `Shell.unsplit` closes both. **Not run on two screens** (the
  emulator's second display ran it out of memory - 8 GB here): Tom's Thor / RG DS / Retroid are its first test. Seen
  on the way: the second screen's map is the soft enlarged copy, not the sharp one of 0.51.8 - to look at.
  **The handhelds' view** (PM 0.68.0, `markview.*`, in 0.55.0's pin - nothing the app shows; its source in
  `app/jni/CMakeLists.txt`): Y from the map - the map at the left (60% of a 4:3 panel at most, two thirds of a wider
  one), the key at the right, the picked entry gold and its squares yellow; Up / Down an entry, the shoulders a
  page, B back, Y away. Seen on the PC build at 640 x 480 and 1280 x 720; Tom's handhelds are its test.
  **The agent's report** (2026-12-08; nothing changed by it): GameBanshee covers four games (Pool of Radiance, Curse,
  Secret, Pools of Darkness) and **numbers its maps its own way** - in the Slums the same 16 places, 5 numbers the
  same; its squares are only in pictures the agent could not open (unverified). **Tom's worry was right: its numbers
  must never be mixed into the cluebook-numbered table.** The text walkthroughs at rpggamers.com give squares as
  text in our own convention: 59 set against the table on 14 maps - 36 the same square, 17 one off (the book prints
  a number somewhere in a room, a walkthrough names the event's square), 6 farther (doors and rest spots the book
  doesn't number) - usable as flags for a look, never as corrections. Extra marks, if ever: a layer of their own
  (unnumbered or lettered), our words. Waiting on Tom.
- **Tom, 2026-12-08 (14:58) - the markers Claude couldn't place, answered from his books** (the engine's work; its
  docs/TODO.md has each): several of the "missing" numbers were **the key reader's mistakes, not the maps'** - entries
  that don't exist (Curse's Grand Ruined Temple stops at 18, Oxam's Tower at 5, Gateway's Kraken HQ at 20), entries of
  another map (Secret's 45 / 46 are Level 3's, the page before; Ascore's 19 - 26 are the next page's Final Combat) -
  **"Note where the headings are in the text. That's where each map's marker text starts."** A key that shows a
  player a wrong entry is a fault of its own: the keys are audited, not only the markers. Where he gave squares
  (Wizard's Tower 8, Moander 1 / 4 - printed outside the map with an arrow in; Temple of Tyr 1; Dungeon Level 7's 24;
  Manshoon's Tower 11 - 20 on the page's lower maps; the Tower of Marcus's Level 8; Gargath 1; Huerzyd's 14 - 18 on the
  Shadow People's Tunnel; Duerghast's three 17s on its 2nd Floor; the Flying Citadel's 8 - 19 by level; Vingaard Keep
  6 / 7) they go in as he gave them. **Neraka Prison: the book prints 22 twice - the one at 0,9 is 23** (the book's
  misprint, corrected in our table). **Champions' Ogre Base 5: not on the book's map - left unknown.** **A number
  printed mid-room lights every square it touches** (on the meeting point of a 2 x 2 room: all four). **The Dark
  Queen: Tom is making a matrix of its maps, markers and coordinates himself** - its markers wait for it.
  **Built** (0.56.0, PM 0.69.0, engine 0.272.0): Curse's keys made anew (the engine's `tools/cluebook/keys_curse.py`),
  the other books patched where their numbering jumped, Tom's squares, every touched square lit (5,319 rows; the
  app draws adjoining squares as one shape). **Open** (the engine's docs/TODO.md): the other books' keys not yet
  looked over page by page (Champions first); map pieces not drawn yet (Huerzyd's Shadow People's Tunnel, Duerghast's
  2nd Floor - its 17s are in by Tom's guess -, Manshoon's levels 2 - 4); the Flying Citadel's tower levels (the game
  plays them all in three shared boxes); Vingaard Keep's 6 / 7 not found in our picture; Secret's Temple of Tyr 1 is
  on the page's other map.
- **Tom, 2026-12-08 (15:56): "Go ahead and wrap up those outstanding items."** **Built** (0.57.0, PM 0.70.0, engine
  0.273.0): every book's keys set against its text by a checker and the flagged pages looked at - Secret's mines,
  Ruins and Crevasses, Champions' Gargath Keep and Kernen Base, Pools' Upper Tower of Marcus and Ruined City, Pool of
  Radiance's levels each their own list; their markers. **Not done - say so, don't call it finished**: the map pieces
  (Champions' Shadowpeople's Tunnel, Duerghast 2nd Floor; Pools' Manshoon's levels 2 - 4; Death Knights' Vingaard inn)
  and the Flying Citadel's tower levels - the books draw them apart or unrolled and only the game's scripts say which
  squares they are; what was found is in the engine's docs/TODO.md (v0.273.0).
- **Tom, 2026-12-08 (17:37): "Continue" (the map pieces) and the Character Editor - "You should be able to add
  magical plusses to arrows in the items tab, but you can't. The magical enhancement buttons are missing."** **Built**
  (0.57.1, PM 0.70.2, engine 0.273.2): arrows and quarrels take a magic bonus (the engine's `ed_bonus_ok`; the app's
  stepper follows its flag).
- **Tom, 2026-12-08 (17:37, "Continue" - the map pieces)**: **a piece the book draws apart is placed by the game's own
  squares** (each square's event, its walls, a step onto it with the engine's playsim) - the book's drawing the guide,
  never the proof (Duerghast's 2nd Floor is turned a quarter in the game; the Shadowpeople's Tunnel is unrolled and a
  row short in the book). **Built** (0.58.0, PM 0.71.0, engine 0.274.0): Huerzyd 14 - 18, Duerghast's 17s (the west
  column - his guessed row replaced, told), Vingaard 6 / 7 with the inn's piece, Manshoon's 11 - 16. **Not placed -
  say so**: Manshoon's 17 - 20, the Flying Citadel's tower levels (needs the level: an engine call), Secret's mines /
  Ruins, the Dark Queen. **The engine repo is never released by a tag unless Tom asks** (its CLAUDE.md; a release
  dispatched there by mistake this day was cancelled before it made anything) - its pages come from a plain build.
  **Before a pin move read the other session's engine commits for what the front end must do** (0.273.3's item list
  needed PM's mark to carry a version).
- **Tom, 2026-12-08 (19:49): "In Treasures, my magic-user is not getting new spells when I level up with the cheat
  trainer"** - the engine's: a new Treasures magic-user was given Darkness's book (every spell of levels 1 - 3), so
  training had nothing to offer; Treasures' original has the player choose them (four for every three slots, at the
  save and at Modify's Keep). **Built** (0.58.1, PM 0.71.2, engine 0.274.2) - nothing of the app's own.
- **Tom, 2026-12-11 (18:29)**: **GameBanshee's and the walkthroughs' maps: left alone** ("no, let's leave them alone" -
  nothing from them in the marker table, not even as flags); **the battle map and the Map Markers work on his Thor's
  two screens**; the handhelds' Character Editor gets the magic bonus (PM 0.72.0); the Dark Queen's markers and the
  help text still his to do; F-Droid's resubmission from 2027-02-23 as planned.
- **Tom, 2026-12-12 (20:09) - Secret's Character Editor**: Most Hit Points to the rulebook's figure (each class's
  dice at their highest with its Constitution bonus, added, divided once by the classes - his F6 / M7 / T7 with 18
  Constitution: 60; the engine's `hp_rule_most`); **the 18/xx + lit while the xx can rise** (the engine's `can_up` /
  `can_down`, channel 6's "f" 10th field); **− / + held repeat** (every stepper - `EditorView.hold`); a Ring of
  Protection's bonus editable; **the spell lists with a heading a level**. Built 0.59.5 (PM 0.72.6, engine 0.275.6).
  **20:51 - 20:53**: Demeltina's + still lit at 18/50 (her in-use Strength apart from her own - a step had counted
  any byte changed); **Most Hit Points the rulebook's figure alone** (Florentz, Cleric 8, CON 18: 80 - Secret's two
  dice at 1st level had given 90; two dice for rangers / monks only). Built 0.59.6 (PM 0.72.7, engine 0.275.7).
  **22:20 - the Ruins' arrow out of sync with his facing, then right again**: Secret's big areas are blocks laid
  turned in the book's world - the arrow takes the engine's `play::map_dir()` (the block's turn learnt at each step).
  Built 0.59.7 (PM 0.72.9, engine 0.275.8).
- **Tom, 2026-12-14 - PoolRad set against poolrad-decomp** (github.com/episcopus/poolrad-decomp: a reference only, its
  decompiled program SSI's - never copied into any repo): a Game Fix for each mistake the engine had copied; the twelve
  it already did right get no switch ("let's not write code to break things we already deliberately fixed"); the
  treasure quirks one switch. Built 0.60.0 (PM 0.73.0, engine 0.276.0) - nothing of the app's own. **Tom, 2026-12-15:
  each fix's effect seen in the games and every game read for the same mistake** (the engine's CLAUDE.md rules) - built
  0.60.1 (PM 0.73.1, engine 0.277.0). **12:33: magic resistance tested every way, then the rest of the open items** - built 0.61.0
  (PM 0.74.0, engine 0.278.0): a creature's own resistance stops damage spells too, the Dark Queen's images take blows,
  Game Fix Mirror Image's Count, Script Dice for the Queen - nothing of the app's own. **2026-12-16 "Continue"**: built 0.62.0 (PM 0.75.0,
  engine 0.279.0) - Game Fix Resist Confusion/Cloudkill; the rest decoded and left to Tom (the engine's TODO). **13:36 - 13:46, Tom's
  answers**: magic resistance rolled for each target on its own (never the originals' carried byte); Fire Shield's
  damage resisted at the caster's level; an area spell takes every mirror image (Game Fix Area Spells Hit Images);
  item powers use up images - built 0.63.0 (PM 0.76.0, engine 0.280.0), nothing of the app's own. **14:53: "Pick up the
  engine changes from the PortMaster repo"** - built 0.63.1 (PM 0.76.1, engine 0.280.1: the keep's no-magic cleared
  as each area starts, mummy rot shown as Diseased), nothing of the app's own.
  **2026-12-21 - a player's Send Logs (Champions, an RG351MP): Champions' 34 story experience awards had never been given**
  (the engine's op 0x41) - built 0.63.2 (PM 0.76.2, engine 0.280.2), nothing of the app's own. **Read an uploaded zip
  into a new, empty folder and list it first** (Tom, 10:30: files left from an older report in the same scratch
  folder were reported as the player's).
  **21:28 - "Prune the stale entries. Then get to work completing all those map functions"** (21:29: "continue on and
  complete as many of them as you can. Don't wait for me"): built 0.64.0 (PM 0.77.0, engine 0.281.1) - the Flying
  Citadel's tower levels, Manshoon's 17 - 20; nothing of the app's own. **Then, "Don't wait for me"**: built 0.65.0 (PM 0.78.0, engine 0.282.0) - stairs drawn as rungs on the
  drawn map (the front end's), the Citadel's ground stairs found, the Queen's Tower of Flame Level 0; nothing of the app's own.
  **2026-12-22, Tom's Tab S2: 0.65.0's scan page stood still at Curse's map 6 while the scan ran on** (the UI thread
  drew every queued copy of the whole page) - 0.65.1: only the newest scan page is drawn, unchanged lines left alone.
  **A channel's text that comes many times a second is drawn as its latest only, never queued copy by copy.**
  **2026-12-22 (11:41), Tom: "Why do you seem to think there are map keys without maps?"** - Death Knights' Graveyard,
  Voice Wood and the rest were in the book, their keys under them; the engine's search had scored them low and they were
  written off unlooked. Built 0.66.0 (PM 0.79.0, engine 0.283.0): Death Knights' six, Pools' Huts, Way House and
  Moander's Heart. **Never call a map or key missing from a book without looking at its page; say "not placed yet".**
  **"Go ahead. Continue."** (13:33): the rest of the list - built 0.67.0 (PM 0.80.0, engine 0.284.0): the Cave of the Beholder,
  Descent, Sorcerer's Island Level 1, keys for Hulderfolk Wood / the Abyss / Gateway's Final Combat; nothing of the app's own.
  **2026-12-30 (Tom)**: issue #4 (PoolRad's magic-users and Intelligence) closed - no bonus spells for Intelligence, in
  the books and in the original (checked in DOSBox: Intelligence 9 and 18 trained alike). Built 0.68.0: DEVICE.TXT's /
  Device Info's **Layout line** (screen, window, app, visible part, bars shown and hidden, kept clear; its visible-frame
  check for the Thor's strip did nothing - taken out in 0.68.1), **leaving the app takes the second screen's activity and task down** (the Thor's bottom screen had
  kept the app's picture), **the chooser's swipe anywhere but on a button** (not only the picture).
  **13:01 - 13:05, Tom's photos: 0.68.0 had not fixed the Thor's chooser; its Layout line**: window and app 1080 high,
  bars 0, hidden ones 0/55/0/55 - **the Thor paints a black navigation bar over the app while Android reports it
  hidden** (the immersive mode). Built 0.68.1: **the chooser keeps its buttons clear of the navigation bar's room, shown
  or hidden** (`navRoom`). **A layout fix for one device is built from that device's numbers** (the Layout line), not a
  guess - ask Tom for Device Info's Layout line first.
  **13:20 Tom: 0.68.1 still shows the black bar.** Built 0.68.2: **the navigation bar's background see-through**
  (`clearNavBar` - the old full-screen theme made it black; the Thor paints the bar though it is reported hidden); the
  Layout line gives the bar's colour.
  **13:41 Tom: 0.68.2 - the chooser fits above the band now, the band still there; its Layout line: nav colour
  00000000** - the black is the Thor's own, painted for an immersive app. Built 0.68.3: **the chooser leaves the
  immersive mode** - the navigation bar shown, see-through, the chooser to the screen's edge (`chooserBars`; SDL's
  re-hide held off while it is up); a game immersive as before.
  **14:28 Tom: the Thor fixed. His S2 upright, cards: a line of stray white pixels at the foot** (in 0.63.2 too) - the
  foot under the card a fixed 150dp, the card held by the height on a tablet upright: the hint ran past the bottom,
  its letters' tops showing. Built 0.68.4: the foot measured first, the card sized to what is left. **A view's room
  is measured from what it holds, never a fixed allowance** (as the strip's rule, 2026-12-07).
  **15:07 Tom: the carousel's swipe hint unnecessary - out with the next release.** **20:01: "Incorporate the latest
  fixes from the PortMaster repo"** - built 0.69.0 (PM 0.81.3, engine 0.285.1), the hint gone.
  **21:24 Tom: the pad's overland diagonals - yes; Darkness's Continue from the chooser gave an error and started the
  game as usual** - its intro movie before the titles (engine 0.286.1 ends it). Built 0.70.0 (PM 0.81.4): the front
  end's `State::Overland` (4), the pad's corners sent as L1 / R1 / L2 / R2 there (`Shell.OVER_CORNER`).
- Also accepted: edge-to-edge and immersive, predictive Back, haptics on the pad, Continue (the last save)
  first, a home-screen shortcut per game, layouts by window size (foldables, split screen), a splash screen
  and adaptive icon, Android backup of saves, a controller hides the pad.

## The repos
- `pm/` - **PM-GoldBoxGameEngine**, a submodule pinned to a commit; its
  `cyd/` is the engine (CYD-GoldBoxGameEngine). **Never edit files under
  `pm/` from here**: front-end changes are made, versioned and pushed in the
  PM repo (its CLAUDE.md, its smoke test), then the pin here moves. The
  Android-only parts of the front end are `#ifdef __ANDROID__` there.
- `SDL/` - SDL 2 at `release-2.32.10` (branch SDL2). SDL's own Java
  (`SDL/android-project/app/src/main/java`) is used as it is; a newer SDL 2
  release: move the pin, build, try on the emulator.
- When the PM repo or the engine changes something the app shows, move the
  `pm` pin, bump this app's version, and say which PM / engine versions the
  release is built on (CHANGELOG).

## Versions
- `version.properties`: versionName and versionCode (major * 1000000 +
  minor * 1000 + patch), both changed together; the game list shows
  versionName. A release: CHANGELOG entry, the fastlane changelog
  `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` (F-Droid
  shows it; 500 characters at most), then tag `v<versionName>` - CI builds
  and publishes the release.
- **Claude tags and releases** (Tom, 2026-11-27 18:49: "I grant you permission to tag and release the APK repo"):
  each new version, once main's CI for its release commit is green - tag `v<versionName>` on that commit, push the
  tag, check the release and its APK. Never move or delete a tag. This session type can't push tags or make
  releases itself (2026-11-27: the git proxy's 403, the releases API refused), so **Claude releases by the Build
  workflow's dispatch** (Tom OK'd it, 18:51): `gh api -X POST repos/tomtombombadil/APK-GoldBoxGameEngine/actions/workflows/build.yml/dispatches
  -f ref=main -f 'inputs[release_tag]=v<versionName>'` - the tag made on main's commit then, the APK signed and
  attached; refused if the tag exists or isn't the versionName.
- F-Droid's yml (`fdroid/`): a build's `commit:` is the release commit's **full hash**, not the tag (Tom,
  2026-11-25, F-Droid's instructions) - so the release commit first, then a commit that writes its hash there.
  It must be the commit the `v` tag is on: F-Droid reads the store page (descriptions, screenshots) at that commit,
  so edits made after it (Tom's to the descriptions, 0.7.0) are missed by an older hash. Check with
  `git rev-parse v<version>^{commit}` once the tag exists. The fdroiddata copy: LF line ends, a final newline.
  Only the latest version's build in it (fdroiddata's rule for a new app's merge request).
  Categories **Emulator** and **Role-Playing Game** (fdroiddata's config/categories.yml - "Games" is no longer one,
  lint fails; ScummVM is Emulator, EasyRPG Player Role-Playing Game). Before
  a merge request: `fdroid lint`, `fdroid rewritemeta` (no change) and `fdroid scanner` run here in a venv against
  the fdroiddata fork's config (2026-11-25: all clean).
- **F-Droid's merge request !59131 was closed** (2026-11-26) by a reviewer: the project is under three months old
  (the repo dates from 2026-11-23). **Resubmit from 2027-02-23 on** - a new merge request, the recipe on the
  latest release then (its full hash; only that build). Until then: GitHub releases only. Never move or delete a
  `v` tag or rewrite history anyway (F-Droid's update check builds the tags once it is in). IzzyOnDroid is no
  way round it: its policy turns down games and AI-written code.
- **F-Droid signs its own builds with its own key** (Tom, 2026-11-25): no `Binaries` / `AllowedAPKSigningKeys`
  in the recipe, so no reproducible-build upkeep. The GitHub releases (Tom's key) and F-Droid's are separate
  installs: moving from one to the other needs an uninstall (the GoldBox folder and its saves stay; the private
  folder's don't). README says so.
- Release signing: the four `GOLDBOX_*` repository secrets (docs/FDROID.md
  step 1). The same key forever - a new key means players must uninstall.

## The app
- `SetupActivity` - the first-start screens (its own process, `:setup`); the first start, a folder gone or
  unreadable, or the game's Games Folder line (from step 2). Folder kinds: documents (Documents › GoldBox on a
  volume), picked (any path; the picker's tree URI turned into a path - All Files Access reads it) - the game
  folders in them, conf and log in the app's own folder; private (the app's own: games/, conf/, log.txt); before
  0.21 default (Internal storage › GoldBox) and chosen (games/, conf/, log.txt in them) - kept, never offered.
- The redesign's views over SDL's surface (`Shell` lays them out): `Shell` (the pad, the Enhanced Map/Party Display's room, the
  edge handles), `MenuDrawer` (the menu and its pages, Device Info, the Button Guide, the journal list, Quick
  Actions), `Screens` (notices / messages, the scan's page), `ChooserView` (the game chooser). Their words come
  from the front end as text (`onShellText`, channels 0 - 5 - 4 the Enhanced Map/Party Display's content, 5 the journal; formats in the PM repo's main.cpp `android_*_text`),
  their taps go back as its buttons (`nativeButton`) or ops (`nativeMenu`). **A screen of the port's own is
  never drawn by SDL here** - a new one the front end adds needs its view here in the same version.
  `saveArt` is the scan's step for the chooser's pictures (APPART.IMG).
- `GoldBoxActivity` - SDL's activity; passes `--games --conf --log`; ends
  its process when it closes (the front end keeps state in statics);
  `chooseFolder()` is called by the front end (JNI).
- `app/jni/CMakeLists.txt` - libSDL2.so and libmain.so (engine + front
  end; the same sources as the PM repo's CMakeLists - keep the lists in
  step when that one changes).

## Checking work
- Build: `./gradlew assembleDebug` (CI also assembleRelease).
- **Lint fails a build** (0.35.1, the code review's m20): CI runs `lintGithubDebug`; `app/lint-baseline.xml` holds what
  was there then (work it off, never add to it to get past a new finding), `app/lint.xml` leaves SDL's Java out.
  Code names with "Companion" (`toggleCompanion`, `onShellCompanion` - the front end's JNI call) stay, as the PM
  repo's rule; comments and documents say "the Enhanced Map/Party Display".
- **The Android emulator runs here** with software emulation (no KVM):
  `ANDROID_I_WANT_MY_TCG=yes emulator -avd <x86_64 image> -accel off -no-window`
  - an Android 11 image boots in ~5 minutes; each `adb shell input tap`
  takes about a minute; screencap with long timeouts. Enough to check the
  folder screen, the game list, a menu by touch.
- The front end's own checks (smoke test, touch steps) run in the PM repo.
- Bring your own game: never commit game files or screenshots of game
  graphics (store screenshots show the app's own screens only).
- **Store screenshots** (Tom, 2026-11-25; as ScummVM, RetroArch, Lemuroid and the rest - no commercial game's
  pictures in their listings): `fastlane/metadata/android/en-US/images/phoneScreenshots/` and
  `tenInchScreenshots/`, numbered in the listing's order (F-Droid reads them at the release's commit). Real
  captures of the app with stand-ins wherever a game would show: the game's area a plain "Game Displayed Here"
  panel, edge to edge (no frame or rounding - the game is maximised there); the Enhanced Map/Party Display an invented map (an
  ordinary building: walls joined, a door in every room) and an invented party - our own names and our own
  24 x 24 EGA icons in the games' style (never SSI's, nor SSI's altered), statuses varied (one plain OK; no
  party-wide ones like Blessed; not "Stoned"); the chooser stand-in covers (the game's name in plain type).
  Drawn by the front end's own Enhanced Map/Party Display code fed that data - a scratch tool, not in any repo.
