# TODO - Tom's and Claude's open items

Tick off with the version that did it. Never ask Tom the same thing twice.

## Tom
- [ ] **0.48.2 the battle map on the Thor's second screen**: tap a fighter (its card), tap again to close; pinch; drag
      (Follow the Action); the second screen's + / -.
- [ ] **0.48.0 the battle map** (phone and tablet): in a fight the hit points in the boxes; the strip's + / - (and
      Select + Up / Down on a controller); pinch; drag the field (Follow the Action appears - tap it); double-tap; tap a
      fighter for its card, tap again / elsewhere to close; a phone sideways with Party on a Tap: a tap off the fighters
      still flips to the party. Checked here: builds, lint, the front end's demo fight (beside and under the game) -
      not the touches on a device.
- [ ] **0.39.0 on the RG DS**: the Character Editor's typing box (a value, the name) with the menu on the bottom
      screen - the keyboard comes, Set / Cancel, the controller back with the game after; the star in GOG Secret /
      GOG Gateway opening the cluebook at the map's key (and Back from it).
- [ ] **Two screens, 0.37.0 - to try on the Thor, RG DS and Retroid + add-on** (Tom's design, 2026-12-04 14:02):
      Display's Game / Map / Party / Journal Screen lines (Game's Screen greyed on a 4:3 game screen); Swap on the
      second screen (trading screens, then places), Party On a Tap (a tap on the map - on either screen); the ⇅
      button on a PDF and on a journal entry; **playing with the cluebook open on the other screen** - the controller
      with the game, a tap on the cluebook gives it the controller (gold outline), a tap on the game takes it back;
      the menu's lists on the second screen (Game Screen's) staying on it; the add-on unplugged mid-game. Checked
      here: builds, lint, the front end's smoke test; the emulator's simulated second screen - see CHANGELOG.
- [ ] **0.35.1 (the code review's fixes)**: the next update from the app's own Check for Updates is the updater's real
      test (its install step moved off the screen's thread). Also: a PDF turned sideways and back - sharp both ways;
      the Character Editor's name - lower case comes out in capitals, accents and emoji dropped.
- [ ] **0.31.0's Developer Mode**: seven taps on the version at the menu's foot, then System › Developer - On (in a
      game, exploring), Jump to Map (a map, then drag the gold square, a facing, Jump), the strip's red Jump Here, Doors
      That Move You, a save (it says No Saving In Developer Mode!), Export Game State (your email app), then Off (the
      game back as it was). Not run on an emulator here - the badge's place and the picker's look unseen on a device.
- [ ] **0.56.0's keys and markers** (Tom's 14:58 answers; the engine's TODO has the open list): at the next start each game
      is updated once; then the star in Curse (any map: every numbered entry there, none extra), a number in a 2 x 2
      room lighting the whole room.
- [ ] **0.55.0's Map Markers on two screens** (never run on two screens here): the star on the Thor / RG DS / Retroid -
      the map on the larger screen, the key on the other; a marker's tap scrolls the other screen's key, an entry's
      tap lights the map; X on either closes both; a GOG Secret / Gateway book's page on the other screen.
      Claude: the second screen's ordinary map is soft (not 0.51.8's sharp overlay) - look at `SecondView`.
- [ ] **0.52.0's Map Markers view**: the star in a game with a cluebook - the map large, the legend beside it
      (upright: under it); pinch, drag and double-tap on the map; X / Back. On a tablet near 4:3 the map stops at two
      thirds. 0.53.0: GOG Secret / GOG Gateway - the cluebook's page beside the map, opened at the map's entries (try
      Secret's too, and sideways). 0.54.0: taps - a marker's square scrolls the legend to its entry, an entry lights its squares yellow
      (try several maps: any number that lights the wrong square, or scrolls to the wrong entry?). **To build**: the rest of the marker table and its taps (the engine's docs/TODO.md), the handhelds' view, the map on the larger of two
      screens.
- [ ] **0.30.0's Teshwave ruins** (Curse): the app prepares the cluebook maps again at its first start; then in the
      ruins (Hillsfar's graveyard ruins) the Enhanced Map/Party Display's map - Cluebook Maps on: the book's whole picture, the
      arrow where the party is; off: the drawn map in the book's shape. Walk through a few doors between the parts:
      does the arrow land where the book says? (Checked on the PC at the rubbled room: game 9,10 -> book 5,14.) The
      book's 2,7 - 2,8, its east room and its low room have no game squares placed yet.
- [ ] **0.28.0's item rows**: the Readied / Not Equipped tag as the toggle, Quantity only on piles (arrows,
      potions), Magic Bonus on a weapon / armour (the name follows: "Plate Mail +3"), the Spells tab's book; the key
      titled Map Markers.
- [ ] **0.27.0's Character Editor** (not seen on a device here - the emulator's system kept dying on this machine's two
      cores): a save first, then Menu › Cheats › Character Editor while exploring. Sideways and upright: each tab; a
      value's − / + and a typed one (Experience); the name; Condition's list; an item readied and its count; Add Item's
      search, Magic / All, the A-Z rail and Give; Learn; Undo All; Back (the Cheats page, the changes kept); then save,
      load - are they there? And with a controller (L1 / R1, L2 / R2, the row outlined). Anything that looks off.
- [ ] **The help text**: review / edit `GoldBox-Menu-Help.txt` (sent 2026-11-28) and upload it back - Claude puts it in
      (D-Pad Walks' words to be made clear).
- [ ] **A name for the Enhanced Map/Party Display's features** (a D&D-ish name for magical sight / knowledge) - Claude's proposals sent.
- [ ] **0.14.0** (and 0.13.0's list) on the Pixel 10a: the Enhanced Map/Party Display's tab; Game Font's list in its fonts; help under the main menu's lines;
      0.13.0's (not seen on a device here - the emulator keeps restarting today): the scan's page
      clear of the camera hole (Rescan Game Files); Device Info's layout; a choice line's list (Game Sound, Journal
      Font in its fonts); a line's name tapped shows its words; the X from Device Info; Rescan / Clean Up back to the
      menu; See What's Sent's files open.
- [x] 0.12.0's Report a Problem (Tom, 2026-11-28: "works" - in a game and at the chooser; his two zips checked:
      as expected, the front end's version was the app's - fixed in 0.13.0).
- [ ] 0.1.0 on your phone: install the APK, the folder screen, Play (All Files Access), a game copied in from
      the PC over USB, the scan, then play by touch alone; then with a Bluetooth controller (the on-screen
      buttons go away; a touch brings them back).
- [ ] Choose Folder… with a folder of your own (and an SD card, if the phone has one).
- [x] Release signing key: made 2026-11-23 (SHA-256 4D:B3:EE:83:...:41:00:B6); Tom has the .jks and the secrets
      file and added the four GOLDBOX_* secrets; Claude's copy deleted.
- [x] v0.1.0 published (Tom, 2026-11-23) and installed; his findings fixed in 0.1.1.
- [x] v0.1.1 published (Tom, 2026-11-23).
- [x] v0.1.3 published (Tom, 2026-11-23). v0.1.4 by the APK chat session (2026-11-24).
- [x] v0.7.0 published (Tom, 2026-11-25): the tag is on a7e7dc3 (his README and store description edits after
      the screenshots), so F-Droid's yml names that commit - its store page is read from the build's commit.
- [x] Signing on F-Droid: F-Droid's own key (Tom, 2026-11-25) - the recipe as it is.
- [x] README: GitHub APK vs F-Droid's, signed differently (2026-11-25).
- [ ] **F-Droid: resubmit from 2027-02-23** (!59131 closed 2026-11-26 - under three months old). A new merge
      request from the fork (tomtombombadil/tomtombombadil-fdroid): the recipe moved to the latest release (full
      hash, only that build), `fdroid lint` / `rewritemeta` / `scanner` clean again, the description Tom wrote
      (reuse it from !59131), screenshots current.
- [ ] 0.7.0 on the Tab S8+: a tablet now - sideways the column out (map at the top, the party under it, the
      controls), the column's width with the controls away; the chooser's toggle and Display › Game Chooser; the
      folder screen counting the nine Steam games; the menu's tab at the hand's side (and after the swap arrow),
      the strip's menu button, the drawer from that side, "Gold Box Game Engine", Rescan / Clean Up under System.
- [ ] 0.9.0 on your devices: hold a game in the chooser - Add to Home Screen - the shortcut opens the game; Back
      at the chooser on the Pixel / S8+ (Android 13+: the home screen's preview as you swipe); the folder screen
      under the status bar; a Steam journal entry or two (Treasures' Introduction, a Death Knights entry).
- [x] The Dark Queen's Introduction (the General's letter): shown as a picture of its page, as the GOG journals'
  (Tom, 2026-11-26) - 0.9.1 (engine 0.221.9 `fix_picture`).
- [x] The adaptive icon: A (metallic gold chest, centred) - Tom, 2026-11-27; 0.9.2.
- [x] Journal text entries: paragraphs indented, space between (Tom, 2026-11-27); 0.9.2.
- [x] Journal menu: view the journal PDF a page at a time, and the game's other PDFs (Tom, 2026-11-27); 0.9.2.
- [ ] 0.9.2 on a device (the emulator's storage wouldn't mount): the icon on the home screen, a Steam text entry's
  paragraphs, Journal › Documents - a spread split in two, swipe / arrows, zoom, Back to the list.
- [ ] Foldables / split screen: mock-ups shown 2026-11-26 - closed: the phone's rules; open: a tablet upright; split
  screen: the window's own size; new only tabletop (half open: the game above the hinge, the Enhanced Map/Party Display and pad
  below - Jetpack WindowManager's fold posture). Tom to look.
- [ ] 0.8.0 on the Pixel 10a, the S8+ and the S2, both ways round: the Enhanced Map/Party Display's layout (the map and the party
      as large as they fit, nearest the game; the strip at the hand's side - down the side or across, below the
      pictures upright; the new button swapping the map's and the party's places; the tap only when one picture
      shows); a journal entry - a picture (fitted whole, pinch, drag, double-tap), a text one in each Journal Font,
      a controller's X / B (shown only with one); Menu › System › About (its links open the browser).
- [x] The journal, Android's own (0.8.0): image viewer, text pop-up, Display › Journal Font, X / B only with a
      controller.
- [x] The Enhanced Map/Party Display's layout by rule on every device (0.8.0, `CompLayout`; 31,000 random screens checked - nothing
      overlapping, nothing off the screen).
- [x] Menu › System › About (0.8.0): the app's, front end's and engine's versions and repos, licence, credits (Tom's
      list was cut off - anything else he wants on it to be added).
- [x] Store screenshots (2026-11-25, Tom approved): 4 phone, 4 tablet, with stand-ins for the game. Retake
      phoneScreenshots/4.png (the folder screen) after its rework.
- [ ] The scan's chooser pictures: on the emulator 2 of 9 stand-in covers came out empty (APPART.IMG 0 bytes;
      saveArt false - maybe the emulator's memory). Check on a phone; Rescan makes them again.
- [ ] 0.6.0 (Tom's review of 0.5.0): the swap arrow sideways and upright, phone and S2; the put-away arrow and where
      the controls' handle then sits; the quieter pins; the phone's swipe through the games; Continue from Last
      Save / Play; Back at the chooser closes the app; the drawer beside the Pixel's cutout sideways.
- [ ] 0.4.0: the chooser upright / sideways on the Pixel and as the grid on the Tab S2 (Steam box art and GOG
      logos), the scan's page, a Yes / No notice (Exit Game, Clean Up), Device Info, Quick Actions with a party,
      Controls - Button Size on the pad.
- [x] **Continue (the last save) on the chooser** (Tom's OK for the engine call, 2026-11-24): engine 0.217.0, PM
      0.17.0, app 0.5.0.
- [ ] 0.5.0 on the phone: Continue on a game opened before (a GOG sample save counts) - straight into the newest
      save; Start from the beginning; on the Tab S2 the tile's gold Continue.
- [ ] 0.3.0: the menu drawer (MENU handle, swipe in) - every page, a switch, a choice's < >, the volume (slider,
      - / +, mute), Back / a tap beside it / a swipe left to close; with a controller: Start, the D-pad, A / B.
- [ ] 0.2.0 on the Pixel and the Tab S2 (the redesign's first stage): sideways and upright - the pad (the corners
      light in a fight), the Enhanced Map/Party Display's map / party tap, the three handles (tap and swipe in), both pins (pinned:
      out again after the app restarts; unpinned: swiped away, or a touch on the game puts it away), a controller
      (the pad goes; a touch brings it back; Y the Enhanced Map/Party Display). Then the button layouts you want cleaned up.
      if it wasn't (0.1.3 has everything of 0.1.2).
- [ ] F-Droid: the submission (docs/FDROID.md) - needs your GitLab account.

## Claude
- [ ] **Developer Mode** (Tom, 2026-11-30 - CLAUDE.md has the decisions): the additions' answers, then a mock-up,
      then the engine (a jump; the hidden save and its restore; saves refused), PM (the page, both kinds of device),
      the app (its page, Jump Here, Export Game State by email).
- [ ] **One-folder access in place of All Files Access** (Tom, 2026-11-29: later): Android's Storage Access
      Framework - a bridge in the app (list / open / create / rename / delete through the granted folder, a real
      file descriptor per open) and the front end's Android file layer (platform_sdl.cpp, plus library.cpp's and
      main.cpp's direct fopen / opendir) on it; the PDF viewer, Report, the folder check, shortcuts; the screens
      round Android's folder picker (Documents › New Folder › GoldBox › Use This Folder); players on All Files
      Access asked once. The scan slower (listing through Android). Sized 2026-11-29: ~600 - 700 lines, two releases.
- [x] (Tom, 2026-11-29: tried on his phone and tablet after an uninstall - they work.) **The first-start screens (0.21.0) on a device**: a fresh install (or Clear Storage) - each step, the (i), an
      SD card if one, Back through the steps, leaving to copy and coming back (step 4), the scan's Your Games page;
      System › Games Folder from a game; an upgrade from 0.20 keeps Internal storage › GoldBox. Store screenshot 4
      (the folder screen) to be retaken.
- [ ] **Play Protect appeal** (Tom, 2026-11-29: not a concern now; when it is, Claude guides him through the form step by step) (Tom's to file - the developer): 0.20.x warned as "may be harmful" for the install
      permission; appeal at https://support.google.com/googleplay/android-developer/contact/protectappeals.
- [ ] **Updates** (Tom, 2026-11-29: 0.21.0 -> 0.21.1 updated and worked - in-app or by hand, he isn't sure; 0.21.1 -> 0.22.0 is the next chance to watch it) (built 0.20.0; 0.20.1 the check without GitHub's API): **not yet tried on a device** - the emulator here (2 CPUs) kept losing its system
      process. Tom's first real test is 0.20.0 -> the next release (Check for Updates, What's New, Allow Updates,
      the download, Android's installer). The F-Droid recipe's build entry moves to a 0.20.0+ commit at the
      resubmission (`gradle: [fdroid]`).
- [ ] **Redesign** (Tom, 2026-11-24; CLAUDE.md "The redesign"), in stages:
  1. (0.2.0 - seen on the emulator: the layouts, the pad's OK; the rest is Tom's to try) The game screen: the app's pad (8-way + OK, Back, pin), the Enhanced Map/Party Display column / stack, edge handles,
     layouts by device and orientation, controller hides the pad (front end: `src/shell.*`).
  2. (0.3.0 - seen on the emulator: the top page, Audio, the volume) The menu drawer from the left, the app's own (the front end's menu through JNI); Audio sliders,
     - / +, mute; Display menu gone.
  3. (0.4.0 - seen on the emulator; Continue waits for the engine call) The game chooser, the app's own: phone cards (art by orientation), tablet 3 x 3 grid, Continue, shortcuts.
  4. Edge-to-edge, predictive Back, splash screen, adaptive icon, backup of saves, the folder screen restyled.
- [ ] No game played on Android yet (no game files in this session): the scan and a game on the emulator when
      Tom's files are here, GOG and Steam.
- [ ] Choose Folder… tried only in code review: the picker on the emulator, a folder made by hand.
- [ ] Store screenshots: the app's own screens only (never game graphics) - a game-play shot is not allowed in
      the repo.

## Tom, 2026-11-27 afternoon
- [x] Back from a PDF: the Journal list, not the main menu. (0.9.3)
- [x] Document names in title case ("Codewheel Pictures"). (0.9.3)
- [x] PDF page turns without the wait (render ahead / held in memory). (0.9.3)
- [x] Sideways: two pages side by side (an open book), the cover alone; upright one page. (0.9.3)
- [x] A scan's first page that is the cover front and back as one spread: detected, put right. (0.9.3)
- [x] The chooser's tiles sooner after the app opens. (0.9.3)
- [ ] The Enhanced Map/Party Display's maps from the Cluebooks' maps, with their legends' markers (engine: CYD, PortMaster,
  Android). Tom added the Steam PDFs 2026-11-27 (GOG to follow). First look (Curse, Yulash - cluebook PDF page 12):
  the map is a clean 16 x 16 grid, 300 dpi, found exactly by the ink (cell 60.2 px); walls read from it; it picks
  the game's own map by itself (GEO3 block 16: 93% of sides agree, the next best 65%). Where they differ: every
  side with door code 2 (wall types 3, 5, 10, 12 - 90 of them here) is an ordinary door in the cluebook, and the
  Enhanced Map/Party Display draws them all red "Locked"; of the engine's three secret doors, two are on the map's outer edge and
  one is a wall in the cluebook (the key has wall / door / archway only - no secret doors, no locked doors). The
  text layer has the axis numbers and about 60% of the room numbers with their places; the legend's text is there,
  OCR-noisy. Proposed: (1) a checking tool (engine repo, Python, reads the player's cluebooks, ships nothing of
  SSI's) - every cluebook map matched to its game map, the differences listed per game, Steam and GOG; the engine's
  wall / door rules put right from them (every platform gains, no cluebook needed to play); (2) markers at the scan
  from the player's own cluebook: the grid, the numbers on the squares (the text layer, and a digit reader for the
  rest), the legend's words; (3) the Enhanced Map/Party Display: a marker's number on its square, its words on a tap.
- [ ] The Enhanced Map/Party Display's map: doors, archways and entrances to another map / area each drawn differently (Tom,
  2026-11-27). Archways: engine 0.222.2 (an opening in the wall line). Entrances: the squares whose step script
  leaves for another area - to be found (a dry run of the script, as the secret doors').
- [ ] The cluebook map pictures (an Enhancements toggle, PortMaster and Android): a table per cluebook PDF (Steam,
  GOG) made by tools/cluebook - each map's page, place and square size - the scan cutting each from the player's
  PDF; the Enhanced Map/Party Display drawing it with the party's arrow. Area names from the cluebooks.

