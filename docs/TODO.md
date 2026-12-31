# TODO - Tom's and Claude's open items

Tick off with the version that did it. Never ask Tom the same thing twice.

## Tom
- [ ] **The help text**: review / edit `GoldBox-Menu-Help.txt` (sent 2026-11-28) and upload it back - Claude puts it in
      (D-Pad Walks' words to be made clear).
- [ ] **F-Droid: resubmit from 2027-02-23** (!59131 closed 2026-11-26 - under three months old). A new merge
      request from the fork (tomtombombadil/tomtombombadil-fdroid): the recipe moved to the latest release (full
      hash, only that build, `gradle: [fdroid]`), `fdroid lint` / `rewritemeta` / `scanner` clean again, the
      description Tom wrote (reuse it from !59131), screenshots current (phoneScreenshots/4.png - the folder screen -
      retaken: the first-start screens replaced it in 0.21.0).
- [ ] **Foldables**: tabletop (half open: the game above the hinge, the Map / Party display and pad below - the fold's
      posture) - mock-ups shown 2026-11-26, Tom to look; a phone's and a tablet's rules already cover the rest.
- [ ] **Play Protect appeal** (Tom, 2026-11-29: not a concern now; when it is, Claude guides him through the form step
      by step - the developer's to file): https://support.google.com/googleplay/android-developer/contact/protectappeals.

## Claude
- [ ] **One-folder access in place of All Files Access** (Tom, 2026-11-29: later): Android's Storage Access
      Framework - a bridge in the app (list / open / create / rename / delete through the granted folder, a real
      file descriptor per open) and the front end's Android file layer (platform_sdl.cpp, plus library.cpp's and
      main.cpp's direct fopen / opendir) on it; the PDF viewer, Report, the folder check, shortcuts; the screens
      round Android's folder picker (Documents › New Folder › GoldBox › Use This Folder); players on All Files
      Access asked once. The scan slower (listing through Android). Sized 2026-11-29: ~600 - 700 lines, two releases.
- [ ] **The cluebook maps' open work** is the engine's (its docs/TODO.md "The cluebook maps"); the app moves its pin.

## Done
- [x] 0.70.0 (PM 0.81.4, engine 0.286.1; Tom, 2026-12-30): Darkness's Continue from the chooser; the pad's diagonals on
      the Krynn / Darkness overland maps.
- [x] 0.69.0 (PM 0.81.3, engine 0.285.1): the PortMaster repo's fixes; the carousel's swipe hint out (Tom, 2026-12-30).
- [x] 0.68.4 (Tom, 2026-12-30, S2 upright): the carousel's foot measured, the card sized to the rest - no stray
      pixels at the screen's bottom.
- [x] 0.68.3 (Tom, 2026-12-30: 0.68.2's band still there, nav colour see-through): the chooser out of the immersive
      mode - its bar shown, see-through, the chooser to the screen's edge; a game immersive as before.
- [x] 0.68.2 (Tom, 2026-12-30: 0.68.1 still had the Thor's black band): the navigation bar's background see-through.
- [x] 0.68.1 (Tom, 2026-12-30): the Thor's chooser clear of the black strip - 0.68.0's fix hadn't worked; its Layout line
      showed the bar painted while reported hidden (0/55/0/55). The chooser keeps clear of the bar's room, shown or not.
- [x] 0.68.0 (Tom, 2026-12-30): the Thor's chooser clear of the bottom strip (issue #2), the second screen cleared on
      leaving, the chooser's swipe anywhere but on a button. Its Java compiled here (CI builds the APK); not run on a Thor or the
      emulator - Tom's Thor is the test (its Report a Problem's Layout line says what the layout was told).
- [x] 2026-12-21: the list pruned (Tom: "Prune the stale entries") - the device checks of 0.1.0 - 0.56.0's features he
      has used since (the battle map and the Map Markers on the Thor's two screens 2026-12-11, Developer Mode
      2026-11-30, the first-start screens and updates 2026-11-29, Report a Problem 2026-11-28), the Map / Party name
      (decided 2026-11-30), the redesign's stages and Developer Mode (built), and the 2026-11-27 cluebook lines (built;
      what is left is the engine's) taken off; the git history has them.
- [x] 0.59.0: **the second screen's map sharp** - the comp line's cluebook fields (PM 0.72.1): `Shell.secondClue` reads
      the cluebook picture's part once (JournalView.mapPicture) and SecondView draws it over the enlarged picture, the
      arrow's own pixels on top. Built and linted here; not run on two screens (the emulator's second display runs out
      of memory) - Tom's Thor / RG DS / Retroid show it.
- [x] (Tom, 2026-12-11: "the battle map and the markers work fine on my Thor") 0.48.2's battle map on the Thor's second
      screen and 0.55.0's Map Markers on two screens.
