# Changelog

Every version of Gold Box Game Engine for Android. A release's notes are its
part of this file.

## [0.70.0] - 2026-12-30

Built on PM-GoldBoxGameEngine 0.81.4 (was 0.81.3) and the CYD engine 0.286.1 (was 0.285.1).

- **Continue from Last Save works in Pools of Darkness** (Tom: an error, then the game started as usual): Darkness's intro
  movie comes before its titles and the engine's `continue_game` ended only the titles - engine 0.286.1 ends the movie
  first. Checked on the PortMaster PC build with the GOG and Steam editions: the newest save loads, its script runs.
- **The pad's diagonals on the overland maps** of Pools of Darkness and the Krynn games: the front end tells the app the
  party walks one (`State::Overland`, 4 - PM 0.81.4), the pad shows its corners there and sends them as the overland's
  L1 / R1 / L2 / R2 (north-west, north-east, south-west, south-east) - a controller's way since PM 0.81.2
  (`Shell.OVER_CORNER`). A corner steps once a press (the buttons don't repeat when held; the arrows do).

## [0.69.0] - 2026-12-30

Built on PM-GoldBoxGameEngine 0.81.3 (was 0.80.0) and the CYD engine 0.285.1 (was 0.284.0).

- From the engine / front end (PM 0.81.0 - 0.81.3, engine 0.285.0 - 0.285.1; the PortMaster repo's issues #1 - #9): the
  Krynn hoopak kept when shot and striking a foe next to its holder; View names a mage's robe (Fighter/White Mage)
  and the Dark Queen's clerics' gods; Champions' and Death Knights' loot screens show the treasure; Game Fix Free
  Attacks (a free attack on a foe moving away no longer uses up a fighter's own attacks) and Game Fix Traned's Shield
  (Manshoon's Gelt); Darkness's and Treasures' moving pictures move after a load; Darkness's overland camp its own
  screen; Thorne, the red dragon and Freezfire take their six squares; **Darkness's overland walked the way pressed**
  (it turned the party before), Move kept on until B on Darkness's and the Krynn overlands; L2 / R2 the southern
  diagonals there (a controller's); the Healer / Merchant cheats framed on an overland. The handhelds' X-closes-the-
  display change (0.81.1) is theirs alone - the app's display is its own (`shell::on()`).
- **The chooser's cards: no "Swipe sideways for the other games" hint** (Tom, 2026-12-30: unnecessary) - the card
  gets its room (`ChooserView.buildCards`).
- Nothing else of the app's own: no new screen, menu line or file of the front end's needs a view here; the build's
  source list unchanged.

## [0.68.4] - 2026-12-30

Built on PM-GoldBoxGameEngine 0.80.0 and the CYD engine 0.284.0 (unchanged). **A line of stray pixels at the foot
of the chooser's carousel on a tablet held upright** (Tom's Galaxy Tab S2, there since 0.63.2 at least): the
carousel's foot (Play, Continue from Last Save, the swipe hint) was allowed a fixed 150dp, about 140dp of it buttons
- and on a tablet upright the card is held by the screen's height, so it took the rest: the foot ran past the bottom
and the hint's tops of letters showed at the edge. `ChooserView.buildCards` now measures the foot (both buttons
shown) before sizing the card, and keeps 12dp clear under it. Phones (the card held by the width) unchanged.

## [0.68.3] - 2026-12-30

Built on PM-GoldBoxGameEngine 0.80.0 and the CYD engine 0.284.0 (unchanged). **The Thor's black band, 0.68.2** (Tom:
the chooser now fits above it, but the band is still there). 0.68.2's Layout line: window 1080 high, the bar's colour
see-through (00000000) - the black is not the app's. The Thor paints it for an app in Android's full-screen
(immersive) mode, where its hidden navigation bar would be; its home screen, not immersive, shows the wallpaper to the
bezel. **The chooser now leaves the immersive mode**: its navigation bar shown, see-through, the chooser drawn under it
to the screen's edge, the status bar still hidden (`GoldBoxActivity.chooserBars`, called as the chooser comes up and
goes); SDL's own re-hiding held off while the chooser is up (`onSystemUiVisibilityChange`), the bar put back after
another window had the focus. A game goes back to SDL's immersive mode as before. On other phones the chooser shows
the navigation bar (gesture line or buttons) over its own colours.

## [0.68.2] - 2026-12-30

Built on PM-GoldBoxGameEngine 0.80.0 and the CYD engine 0.284.0 (unchanged). **The Thor's black band still there in
0.68.1** (Tom). The Thor paints its navigation bar over the app though Android reports it hidden, and the bar's
background is the window's navigation-bar colour - black in the old full-screen theme the game's activity uses. It is
now see-through (`GoldBoxActivity.clearNavBar`: `setNavigationBarColor(TRANSPARENT)`, the contrast scrim off), so
the app's own colours show under the gesture line as the home screen's wallpaper does; 0.68.1's room for the bar
keeps the chooser's buttons above that line. The Layout line gains the bar's colour.

## [0.68.1] - 2026-12-30

Built on PM-GoldBoxGameEngine 0.80.0 and the CYD engine 0.284.0 (unchanged). **The AYN Thor's chooser: 0.68.0 had not
fixed it** (Tom's photo of the top screen, a black band still over the chooser's foot). 0.68.0's Layout line told why:
window and app 1920 x 1080, the visible part the whole screen, bars 0/0/0/0 - but hidden ones 0/55/0/55. Android
reports the navigation bar hidden (the game's immersive mode) while the Thor paints a black bar 55 pixels high over the
app's foot. The chooser now keeps its buttons clear of the navigation bar's room whether it is shown or hidden
(`GoldBoxActivity.navRoom` - `getInsetsIgnoringVisibility(navigationBars())`, Android 11 and later); the strip under
them is the chooser's navy. 0.68.0's visible-frame check (it never saw the strip) taken out. On other phones the
chooser's foot keeps the gesture area's height clear too.

## [0.68.0] - 2026-12-30

Built on PM-GoldBoxGameEngine 0.80.0 and the CYD engine 0.284.0 (unchanged). The app's own (Tom, 2026-12-30):

- **The AYN Thor's top screen: the chooser's foot no longer under a black strip** (issue #2). Android gives the app a
  window 1920 x 1025 there but reports no bar over the 55 pixels it leaves out, so the chooser was laid out to the
  screen's foot. `GoldBoxActivity.cutoutInsets` now also keeps clear of what lies outside the window's visible part
  (Android 11 and later; never while the keyboard is up). Device Info / DEVICE.TXT gain a Layout line - the screen,
  the window, the app's view, the visible part, the bars (hidden ones too) and what is kept clear - for the next
  report from such a device.
- **Leaving the app clears the second screen** (the Thor's bottom screen kept showing the app after Back left it at
  the chooser): the second screen's activity is taken down with its task (`finishAndRemoveTask`), and the process
  ends once Android has removed it (at most a second later), not before.
- **The chooser's swipe works anywhere but on a button** (cards and the sideways layout - not only on the picture):
  the side panel's words and dots, the bar; a hold still opens the game's menu only on its picture.

## [0.67.0] - 2026-12-22

Built on PM-GoldBoxGameEngine 0.80.0 and the CYD engine 0.284.0 - nothing of the app's own. The rest of the cluebook
key sections that had no map, each looked at on its page: Pools of Darkness's Cave of the Beholder (six drawings, each
where it lies in the game's map) and Descent to the Depths; Pool of Radiance's Sorcerer's Island Level 1; keys with no
grid map in the book shown by the star (the Dark Queen's Hulderfolk Wood and the Abyss, Gateway's Final Combat);
Secret's Temple of Tyr key no longer listed twice. Not placed yet: Pools' Web Dimension and Moander minis, Dark Phlan,
Hulderfolk Wood's picture.

## [0.66.0] - 2026-12-22

Built on PM-GoldBoxGameEngine 0.79.0 and the CYD engine 0.283.0 - nothing of the app's own. Tom: "Why do you seem to
think there are map keys without maps? ... The Death Knights Graveyard map is on page 27, the map key for it starts
right below the map" - the maps were in the book; the engine's search had missed them. Death Knights: the Graveyard,
Voice Wood, Dulcimer, the Shipwreck, Father of Trees and the Cursed Village; Pools of Darkness: the Small Set of Huts,
the Way House and Moander's Heart - each with its key and markers. The cluebook maps are made again once at the next
start. The rest still to do: the engine's docs/TODO.md.

## [0.65.1] - 2026-12-22

Built on PM-GoldBoxGameEngine 0.78.0 and the CYD engine 0.282.0 (unchanged). Tom's two reports from his Tab S2
(0.65.0's update scan): the scan's page stood at "Curse of the Azure Bonds, map 6 of 14" as if frozen, while the scan
itself went on through every game - its log reached the Dark Queen's 10th map before the tablet was restarted (so the
next start had only the Dark Queen left to do - right). The cause, the app's: the front end sends the whole page with
each counter (up to 20 a second); `onShellText` queued every one and `ScanView.update` set every line of the page
again each time - the list laid out whole each time, so a slow device fell further and further behind, holding every
queued copy (the tablet had 62 MB free). Now only the newest page waits on the UI thread (`GoldBoxActivity`: the scan's
text kept in one place, one post at most), and a line already shown as it is is left alone (`ScanView`: each line's
text kept as its tag). The UI thread's share of the processor no longer slows the scan. Also: a page left from an
earlier scan's summary (its gold rule and Your Games) is cleared before a new scan's lines reuse the list.
Not seen on a device or the emulator - built and linted only.

## [0.65.0] - 2026-12-21

Built on PM-GoldBoxGameEngine 0.78.0 and the CYD engine 0.282.0 - nothing of the app's own (the drawn map is the front
end's picture). Tom: "continue on and complete as many of them as you can": stairs drawn on the drawn map (the wall
opened, a ladder's rungs; a chevron for up / down where the squares are large enough - Tom's "option A's rungs"); the
Flying Citadel's ground stairs found (they had been drawn as one-way doors); the Dark Queen's Tower of Flame Level 0
its own map before the Abyss. The cluebook maps made again once at the next start.

## [0.64.0] - 2026-12-21

Built on PM-GoldBoxGameEngine 0.77.0 and the CYD engine 0.281.1 - nothing of the app's own. Tom: "complete all those
map functions": the Flying Citadel's seventeen tower levels each their own map (the level's drawing, marker and key in
the Map / Party display and Map Markers), Manshoon's Tower's markers 17 - 20; the cluebook maps made again once at the
next start.

## [0.63.2] - 2026-12-21

Built on PM-GoldBoxGameEngine 0.76.2 and the CYD engine 0.280.2 - nothing of the app's own. A player's Send Logs
(Champions of Krynn, a handheld): Champions' 34 story experience awards, which the engine had passed over, are given
as in the original.

## [0.63.1] - 2026-12-16

Built on PM-GoldBoxGameEngine 0.76.1 and the CYD engine 0.280.1 - nothing of the app's own. A player's report
(Pool of Radiance, Android): the lizard men's keep's no-magic no longer follows the party to other areas; the mummy's
rot shows on the Map / Party panel as Diseased.

## [0.63.0] - 2026-12-16

Built on PM-GoldBoxGameEngine 0.76.0 and the CYD engine 0.280.0 - nothing of the app's own. Magic resistance rolled
per target against every spell's damage; Fire Shield's damage resisted by an attacker's magic resistance; new Game Fix
Area Spells Hit Images.

## [0.62.0] - 2026-12-16

Built on PM-GoldBoxGameEngine 0.75.0 and the CYD engine 0.279.0 - nothing of the app's own. New Game Fix Resist
Confusion/Cloudkill (Secret, Pools of Darkness, Treasures, the Krynn games).

## [0.61.0] - 2026-12-15

Built on PM-GoldBoxGameEngine 0.74.0 and the CYD engine 0.278.0 - nothing of the app's own. Tom, 2026-12-15: magic
resistance tested every way, then the rest of the open items: a creature's own magic resistance (Secret, Pools of
Darkness, Treasures, the Krynn games) now stops damage spells too, as their originals do; the Dark Queen's Mirror Image
takes weapon blows; new Game Fix Mirror Image's Count (Curse, Champions, Death Knights); Script Dice covers the Dark
Queen; Training's Experience read in every original (no change).

## [0.60.1] - 2026-12-15

Built on PM-GoldBoxGameEngine 0.73.1 and the CYD engine 0.277.0 - nothing of the app's own. Tom, 2026-12-15: each new
Game Fix's effect checked in the games and every game read for the same mistakes: Race Adjustments for Curse, Gateway
and Secret too; Magic Resistance as their programs in Darkness, Treasures and the Dark Queen; Mirror Image taking blows
in Champions and Death Knights, the Mirror Image Blows fix covering Curse; the sheet's Haste / Slow right in every game
but PoolRad, Curse and Gateway (their switch); Selling a Stack for Champions too.

## [0.60.0] - 2026-12-14

Built on PM-GoldBoxGameEngine 0.73.0 and the CYD engine 0.276.0 - nothing of the app's own. Tom, 2026-12-14: a Game
Fix for each Pool of Radiance mistake the engine had copied (from the poolrad-decomp audit): Magic Resistance,
Mirror Image Blows, Giants vs Dwarves, Gnomes, Training's Experience, Haste / Slow on the Sheet, Selling a Stack,
Random Treasure, Extra Healing's Name, Bracers AC 2, Script Dice, Script Damage Flags; Race Adjustments covers Pool
of Radiance too. They come through the front end's Game Fixes page; settings.cfg keeps the fixes past 64 in
`fixes_off2`.

## [0.59.7] - 2026-12-12

Built on PM-GoldBoxGameEngine 0.72.9 and the CYD engine 0.275.8 - nothing of the app's own. The cluebook map's arrow
in Secret's big areas (the Crevasses, the Ruins of Old Verdigris, the Mines) faces as the book's map does - their blocks
are laid turned and the arrow had taken the game's facing in the block (Tom: out of sync, then right again). PM 0.72.8's
zoom for the handhelds' Map Markers view is in the pin too (not shown by the app).

## [0.59.6] - 2026-12-12

Built on PM-GoldBoxGameEngine 0.72.7 and the CYD engine 0.275.7 - nothing of the app's own. The Character Editor:
Strength's + dark at a member's top even when their in-use Strength differs from their own (Demeltina at 18/50);
Most Hit Points the rulebook's figure alone (an 18-Constitution 8th-level cleric: 80, was 90).

## [0.59.5] - 2026-12-12

Built on PM-GoldBoxGameEngine 0.72.6 and the CYD engine 0.275.6. Tom's notes on Secret's Character Editor.

- The editor's − / + **repeat while held** (`EditorView.hold`: a step at once, then every 120 ms after 400 ms, 60 ms
  after 1.5 s, five steps a tick after 4 s; stopped by the finger's lift in `dispatchTouchEvent` - the page is made
  again after each step, so the pressed button goes) - the stats and the items' Quantity / Magic Bonus / Charges.
- **+ / − lit by the engine's say** (the "f" line's 10th field: 1 down, 2 up) - Strength 18/xx's + while the xx can rise.
- **Spells: a heading a level** ("Level 3"; the class too when a list mixes classes), in both lists.
- From the engine: Most Hit Points to the rulebook's figure (an 18-Constitution F6 / M7 / T7: 60, was 55); rings and
  cloaks of protection's magic bonus editable.

## [0.59.4] - 2026-12-12

Built on PM-GoldBoxGameEngine 0.72.5 and the CYD engine 0.275.5.

- Secret of the Silver Blades' cluebook maps reviewed (both editions): six maps' grids corrected and the ten Mine
  levels', so the party's arrow sits in the drawn square; every map's markers checked, the Mines' placed - letters
  too (B, C, J, M, U): `JournalView.labelHas` matches a one-letter entry (the engine's 1000 + the capital).
  Mine Level 10's key entries added; the Black Circle Headquarters named. The maps are remade at the first start.

## [0.59.3] - 2026-12-12

Built on PM-GoldBoxGameEngine 0.72.4 (was 0.72.3) and the CYD engine 0.275.4 (was 0.275.3). Tom, 2026-12-12: in
Secret's Ruins of Old Verdigris the arrow sat one square north-west of the party, the Map Markers lit wrong squares or
none, and the Map Markers map couldn't zoom out. Nothing of the app's own changed.

- **The arrow on Secret's big areas' cluebook maps** (the Ruins, the Crevasses, the Mines) on the party's square - on
  marker 1 arriving from New Verdigris.
- **The Map Markers view shows the whole map** there (the "M" line had carried only the part round the party).
- **The Ruins' 17 markers and the Crevasses' 39** placed (engine); the Mines' not yet.

## [0.59.2] - 2026-12-12

Built on PM-GoldBoxGameEngine 0.72.3 (was 0.72.2) and the CYD engine 0.275.3 (was 0.275.2). Tom, 2026-12-12: "the
save slot and load slot preview does not show inside the game display as originally intended. It replaces the
current party's display, which is not intended." Nothing of the app's own changed.

- **Save Slot Info inside the game picture**: while Save / Load asks, the highlighted slot's place, square and time at
  the left of the game, its party at the right. **The Map / Party display keeps the party in play and the current
  map** (it had switched to the slot's party and map).

## [0.59.1] - 2026-12-12

Built on PM-GoldBoxGameEngine 0.72.2 (was 0.72.1) and the CYD engine 0.275.2 (was 0.275.1). Tom, 2026-12-12: "Check
the new version of the PM repo and integrate the fixes into a new APK release." Nothing of the app's own changed.

- **B on View Character's Spells list goes back to View** (the engine's): it opened the camp's Magic menu (every
  game); from a treasure the party then stood at the exploring menu unable to move - a player's Secret report.
- **Secret's treasure menu has its Detect** (the original's): with Detect Magic memorized the member casts it there,
  and magic items show "* " in Take.

## [0.59.0] - 2026-12-11

Built on PM-GoldBoxGameEngine 0.72.1 (was 0.71.3) and the CYD engine 0.275.1 (was 0.274.3). Tom, 2026-12-11: "Go
ahead and take care of those as well as the ones you listed as yours."

- **A two-screen device draws a cluebook map sharp on its second screen** (`Shell.secondClue`, SecondView): the
  front end now says where the cluebook's own picture goes in the Map / Party picture; the second screen draws the
  book's pixels there and the party's arrow on top, as the game's screen has since 0.51.8 (it showed the small
  picture enlarged, soft). Not run on two screens here.
- **Treasures' pictures cycle their colours as the original's** (the engine's): PIC 130's crown sparkles and the
  others that name a range.
- **AD&D 1E Rules: Faerie Fire** (its line comes from the engine): an invisible creature outlined by Faerie Fire is
  attacked without the -4. Original Games keeps it off.
- **Champions' and Death Knights' gods' Bless** skips anyone an enemy stands next to, as Bless does.
- **Developer Mode's Jump to Map lists the Dark Queen's maps.**
- **Treasures' Quick Reference Card** (Steam and GOG) opens in the engine's reader (the app's own PDF viewer
  always opened it).

## [0.58.2] - 2026-12-10

Built on PM-GoldBoxGameEngine 0.71.3 and the CYD engine 0.274.3 (a name in the engine's code - its own tests had not
built). 0.58.1 was not released; its notes:

## [0.58.1] - 2026-12-10

Built on PM-GoldBoxGameEngine 0.71.2 (was 0.71.0) and the CYD engine 0.274.2 (was 0.274.0). Nothing of the app's own
changed.

- **Treasures: a new magic-user chooses its spells, as the original** (Tom, 2026-12-08: "my magic-user is not getting
  new spells when I level up with the cheat trainer"): it was given every magic-user spell of levels 1 - 3 (Darkness's
  rule, wrongly shared), so training - which offers a spell not yet known - had nothing to offer until the 4th-level
  slots. Now, at the new character's save and at Modify's Keep, "Spells to Choose" - four picks for every three slots
  of the 1st, 2nd and 3rd levels; training then offers a spell at every magic-user level. A character made before
  keeps its full book (Modify - Keep chooses anew).
- **Treasures' Siulajia scene** (PM 0.71.1, engine 0.274.1): a spell cast from the camp breaks the camp to the
  exploring screen as the original, "Guards! Guards!" shows the sorceress, "Cast Spell on whom" shows the 3D view.

## [0.58.0] - 2026-12-08

Built on PM-GoldBoxGameEngine 0.71.0 (was 0.70.2) and the CYD engine 0.274.0 (was 0.273.2). Nothing of the app's own
changed. Tom, 17:37: "Continue" - the map pieces.

- **Map Markers on the maps the books draw in pieces**, each placed by the game's own squares: Champions' Temple of
  Huerzyd 14 - 18 (the Shadowpeople's Tunnel) and Duerghast's three 17s (the 2nd Floor is the game's west column -
  the book draws that floor turned a quarter; Tom's guessed row replaced); Death Knights' Vingaard Keep 6 / 7, the
  inn now in the map's picture; Pools of Darkness's Manshoon's Tower 11 - 16 (its upper levels' rooms).
- **Not placed**: Manshoon's 17 - 20, the Flying Citadel's tower levels, Secret's mines and most of its Ruins, the
  Dark Queen (Tom's matrix).
- The cluebook pictures are made again at the first start (a scan's page, then Your Games).
- With the pin (the other session's engine 0.273.3): the Character Editor's Add Item list read Darkness's,
  Treasures' and Death Knights' item files wrongly ("Club Long Sword") - put right; the list is made again once
  (PM 0.71.0 - its "made" mark would have left an updated install with an empty list).

## [0.57.1] - 2026-12-08

Built on PM-GoldBoxGameEngine 0.70.2 (was 0.70.0) and the CYD engine 0.273.2 (was 0.273.0). Nothing of the app's own
changed.

- **The Character Editor: Magic Bonus on arrows and quarrels** (Tom, 17:37: "The magical enhancement buttons are
  missing. They seem fine for other items") - the engine's rule took weapons, shields and armour by their slot;
  arrows and quarrels are the quiver's. `EditorView` shows the stepper by the engine's flag, so it appears by itself.
- With the pin (the other session's engine 0.273.1 / PM 0.70.1): a fallen member's body no longer a wall in a fight.
- Checked in the engine's test program (Curse and Secret: Arrows +1 to +3 and back; Quarrels, Darts, Blessed
  Quarrels); built and linted; not run on the emulator.

## [0.57.0] - 2026-12-08

Built on PM-GoldBoxGameEngine 0.70.0 (was 0.69.0) and the CYD engine 0.273.0 (was 0.272.0). Tom, 15:56: "wrap up
those outstanding items." Nothing of the app's own changed.

- **Every cluebook's keys checked** (the engine's `tools/cluebook/keycheck.py`, the flagged pages looked at): keys
  never shown before - Secret's mines, Ruins and both Crevasses, Champions' Gargath Keep and Kernen Base, Pools'
  Upper Tower of Marcus and Ruined City; Pool of Radiance's Sorcerer's Island and Valjevo Inner Tower a list a
  level. Markers for the maps that gained a key (5,416 rows). The lists are made again at the next start (stamp "24").
- **Not done** (the engine's docs/TODO.md): the map pieces the books draw apart - Champions' Shadowpeople's Tunnel
  and Duerghast 2nd Floor, Pools' Manshoon's Tower upper levels, Death Knights' Vingaard Keep inn - and the Flying
  Citadel's tower levels: each needs the game's scripts to say which squares they are.
- Built and linted; not run on the emulator. The scan checked on the PC build (Secret: 435 key entries on 25 maps).

## [0.56.0] - 2026-12-08

Built on PM-GoldBoxGameEngine 0.69.0 (was 0.68.0) and the CYD engine 0.272.0 (was 0.271.10). Tom, 2026-12-08 (14:58),
answering which markers couldn't be placed - from his own cluebooks.

- **The map keys put right** (the engine's; the front end's list stamp "23" makes each game's lists again at the next
  start - "Updating <game>", stopping at Your Games): Curse's keys read anew (whole columns had been lost, entries run
  together, stray numbers taken for entries); Gateway's Kraken Headquarters and Ascore, Secret's Level 3, Champions'
  Jelek / Neraka / Huerzyd / Kernen / Duerghast, Pools' Phlan and Kalistes' Temple patched.
- **Markers**: the squares Tom gave; the Neraka Prison's second "22" is 23 (the book's misprint).
- **A number printed mid-room lights every square it touches** (Tom: "in the intersection of a 2x2 square room,
  highlight all four") - the engine's table; `ZoomImage.onDraw` draws squares side by side as one shape (the edge
  round the whole, none across the number).
- Built and linted; not run on the emulator. The handhelds' view (the same table) seen on the PC build: the Slums'
  entry 5 lights its 2 x 2 room.

## [0.55.0] - 2026-12-08

Built on PM-GoldBoxGameEngine 0.68.0 (was 0.67.1 - the handhelds' Map Markers view, nothing the app shows; its new
`markview.cpp` in `app/jni/CMakeLists.txt`) and the CYD engine 0.271.10 (unchanged). Tom, 2026-12-07 (17:47): "Two screen
devices ... map on whichever screen it will appear larger"; 2026-12-08: "Finish the two screen devices first".

- **Map Markers on two screens** (`Shell.journalText`, `JournalView.setPart` / `MarkLink`): the star puts the map
  alone on the screen where it comes out larger - each screen's shorter side in inches, from Android's own figures
  for it - and the key (or, for a cluebook without text, its page) on the other. A tap on a marker on one screen
  scrolls the key on the other to its entry; a tap on an entry lights its squares on the map's screen. The X on
  either screen, Back or a controller's B closes both. While it is up the map or the key covers the game, as on one
  screen; no move button (the larger screen decides). A second screen unplugged while it is up: the whole view on
  the one screen.
- One screen: as 0.54.1 (the same code builds both; the linking moved into `MarkLink`).
- **Not run on two screens.** The emulator here ran out of memory with a second display (it got as far as the game
  on one and the map and party on the other, then died at the star's tap). Tom's devices are the test. On one
  screen (the emulator, Pool of Radiance's Slums, upright): the star's view as before, a tap on an entry lights its
  square; a tap on a marker was not seen to register this time (the emulator too slow for a tap to count as one -
  the same code as 0.54.0's, where it was seen).

## [0.54.1] - 2026-12-08

Built on PM-GoldBoxGameEngine 0.67.1 and the CYD engine 0.271.10 (was PM 0.67.0 / engine 0.271.9). Nothing of the
app's own changed.

- **More Map Markers linked** (the engine's table: 3,760 markers, was 3,503): every map of Pool of Radiance, Curse,
  Secret, Pools of Darkness, Champions, Death Knights, Gateway and Treasures that had a key number unplaced was
  looked over by eye - 262 numbers added, 5 wrong ones taken out. The Dark Queen's maps are only partly done (three
  of thirteen looked over). The maps the reading found complete were not looked over. Not tried on a device.

## [0.54.0] - 2026-12-07

Built on PM-GoldBoxGameEngine 0.67.0 and the CYD engine 0.271.9 (was PM 0.66.1 / engine 0.271.8). The Map Markers
view's third stage - Tom, 2026-12-07 (17:47): "Tapping a square would scroll to it in the legend. And tapping a
legend entry would ... highlight ... the square the marker is in - maybe highlighting that square in yellow".

- **A tap on a marker brings its entry up** (`JournalView.markers`, `ZoomImage.tapper`): the square tapped - or the
  nearest marked square within about a square - scrolls the legend to that number's entry and tints it.
- **A tap on a legend entry lights its squares yellow** (`ZoomImage.light`): every square of the map carrying that
  number; with the map zoomed in, the view slides to the first when it is out of sight. An entry whose number is not
  placed on the map takes no tap.
- The markers come from the engine's new table (`cluebook::markers`, the front end's "N" lines): 3,503 markers on
  183 maps, each kept only where the map's own key has that number and nothing crowds it. **About one key number in
  nine is not placed yet** (faint print, digits run together, the Dark Queen's lettered numbers); five maps were
  looked over by eye, every kept number right. The books without text (GOG Secret / Gateway) show their page: no
  taps there.
- Seen on the emulator upright in Pool of Radiance's Slums: a tap on marker 9 brought entry 9 up and lit its
  square; a tap on entry 3 lit its square. Not seen: sideways, a zoomed map sliding to a square, another game.

## [0.53.0] - 2026-12-07

Built on PM-GoldBoxGameEngine 0.66.1 and the CYD engine 0.271.8 (was PM 0.65.0 / engine 0.271.6). The Map Markers
view's second stage - Tom, 2026-12-07 (17:47 / 17:57): "start the zoom at 1 column width at the beginning of where it
starts the marker descriptions"; and (22:09) "Include the latest changes to the engine (fixed Curse place names on
world map) in your next release."

- **A cluebook with no words in the Map Markers view** (GOG Secret, GOG Gateway; `JournalView.bookPage`): the star
  opens the map large with the book's own page beside it (under it upright) - the half of the scanned spread the key
  is in, rendered by Android's PdfRenderer off the screen's thread, opened one column wide at that map's first
  entry (`ZoomImage.startAt`; the front end's "B" line, the engine's `cluebook::key_col`), with a pinch, a drag and
  a double-tap of its own. It had opened the PDF viewer at the page. Cluebook Maps off: the PDF viewer as before.
  Seen on the emulator upright (GOG Gateway, Yartar: the page opens at entry 1); not sideways, not Secret.
- **Curse's travel map names only on the map itself** (engine 0.271.8): they had stayed over a fight on the road,
  its treasure, the camp and View.

## [0.52.0] - 2026-12-07

Built on PM-GoldBoxGameEngine 0.65.0 and the CYD engine 0.271.6 (was PM 0.64.8). Tom, 2026-12-07 (14:37 - 18:07): the
Map Markers view - "the markers are pretty illegible ... there's no substitute for size". Stage 1 of it.

- **The star opens the map large beside its legend** (`JournalView.markers`, `Split`): sideways the cluebook's map at
  the left as high as the screen (two thirds of the width at most), the legend scrolling at the right; upright the
  map on top (two thirds of the height at most), the legend under it. It covers the game - no touch reaches it -
  and X or Back returns to the layout as it was.
- **The map there zooms**: pinch, drag, a double-tap in and back to fit (`ZoomImage`); drawn from the cluebook
  picture's own pixels, the party's arrow on it (PM 0.65.0's "M" line: the picture's file, its crop, the party's
  square and facing).
- Not in this version: a tap on a marker / a legend entry (the marker table is still to be made), the cluebook's
  page beside the map for the books without text, the map on the larger of two screens (a key on the second screen
  opens there as this view).

## [0.51.9] - 2026-12-07

Built on PM-GoldBoxGameEngine 0.64.8 and the CYD engine 0.271.6 (was PM 0.64.7). Tom, 2026-12-07 (14:37), 0.51.8 on
his Pixel 10a: "The sharpening is a great improvement. Let's keep that."

- **The menu button stays with the strip's other buttons** ("the menu button moved down to the controls. Why did you
  do that when there is plenty of room for it with the other buttons above?"): a rule from 2026-11-25 sent it to the
  controls' column on a phone sideways whenever the turned "tap for the party" words would not fit along the strip
  with it - and the words weren't shown either. Gone (`Shell.relayout`): the words never take a button's place.
- **The cluebook map closer under its name** (PM 0.64.8): the blank strip outside the numbers cut, one row between
  the name and the map.

## [0.51.8] - 2026-12-07

Built on PM-GoldBoxGameEngine 0.64.7 and the CYD engine 0.271.6 (was PM 0.64.6). Tom, 2026-12-07 (13:13): "Yes,
build it. But also check into the cropping of the map images. I feel we're losing usable space to white space
surrounding the map in the cropped image."

- **The cluebook map's blank margins are cut**: the picture kept a margin of 1.1 squares all round for the row and
  column numbers, which stand at the top and the left only; the right and bottom margins, blank, are cut when the
  map is drawn - the map's squares about 5% larger. The padding round the map inside its picture is down to a row.
- **The cluebook map drawn sharp**: the map picture is 208 across and the app shows it two to three times that
  size - a small copy enlarged, the marker numbers a blur. The cluebook's own pixels are now drawn over it at the
  screen's sharpness (the front end's `video::set_clue`).
- Nothing of the app's own changed: the layout sizes the map by the rows the front end reports (0.51.7).
- **Corrected**: 0.51.7's note said the map's fixed 208-wide canvas cost about 6% on the Pixel sideways. Once the
  map is sized by its own rows (0.51.7) the canvas's width costs nothing; what was left was these margins.
- Checked on the PC build at the Pixel 10a's size with the app's placing (PM 0.64.7's notes) - not on a device or
  the emulator.

## [0.51.7] - 2026-12-07

Built on PM-GoldBoxGameEngine 0.64.6 and the CYD engine 0.271.6 (unchanged). Tom, 2026-12-07 (12:05 - 12:06), two
screenshots of 0.51.6 on his Pixel 10a sideways: "the buttons would all fit in one vertical row ... the 'smart'
sizing/layout must be getting bad or inaccurate information, because it's not making the right decisions."

It was. What the layout was told, and what was true:
- **How many buttons the strip holds**: a fixed allowance of 5 (plus one for Developer Mode, the music, a fight) -
  with 4 on screen; it always counted the swap-the-pictures button, which isn't there with one picture, and a key
  button the map may not have, and one for a fight's two zoom buttons. `Shell.stripCount` now counts what
  `kinds()` draws: `CompLayout.shown` (both pictures) and `shownSingle` (one with the tap).
- **How long a column of buttons is**: 38dp a button plus 16dp, whatever the corner's lead - the Pixel's room came
  out 1dp short for 5, so 0.51.6 made two columns. Now the real length (the lead, the buttons, the gaps), the gaps
  closing from 12dp to as little as 6dp to keep one column (`sideGap`); two columns only past that. The Pixel
  sideways: one column up to 5 buttons.
- **How tall the map is**: with one picture and the tap, the map was sized by the taller of the two pictures - a
  party of seven is taller than the map, so the map was held to the party's height. The choice between layouts
  still goes by the taller (a tap never changes the layout); the picture shown is as large as its own rows allow.
- Simulated (Shell's rooms, 3 - 7 buttons): only the Pixel 10a sideways changes; its upright, the Tab S8+ and the
  Tab S2 both ways round are as they were.
- **Not yet right** (the front end's, put to Tom): the map's picture is drawn on a fixed 208-wide canvas with
  pixels 1.2 times as tall as wide, so a square cluebook map stops at the canvas's width and leaves rows under it
  unused however wide the room is - about 6% of the map's size on the Pixel sideways.

## [0.51.6] - 2026-12-07

Built on PM-GoldBoxGameEngine 0.64.6 and the CYD engine 0.271.6 (unchanged). Tom, 2026-12-07 (10:47): "so many of
our new versions force a rescan upon start, the update can interrupt the scan, which is bad ... wait until any
running scans are complete."

- **The update check at the start waits for a scan to finish**: it ran 4 seconds after the app opened, whatever was
  on screen. Now it waits until no scan's page is up (Processing Game Files, through Your Games and the player's
  tap) and the chooser or a game is on screen (`Shell.settled`, `GoldBoxActivity.startCheck` - looked at every
  2 seconds), and the offer itself waits the same way should a scan have begun while the check was out on the
  network (`Updater.offerWhenSettled`). System › Check for Updates, asked for by the player, is as it was.
- Checked by build and lint only - not run against a real update on a device or the emulator.

## [0.51.5] - 2026-12-07

Built on PM-GoldBoxGameEngine 0.64.6 and the CYD engine 0.271.6 (unchanged). Tom, 2026-12-07 (10:31), from his
Pixel 10a.

- **The main menu shows no help text** ("way too long showing all that help text. It's unnecessary"): its lines
  alone; the other pages as they were (`MenuDrawer`: `topPage`).
- **A phone sideways: the Map / Party buttons down the side, never across the top of the map** ("the buttons impinge
  on the map's usable area ... they should be moved out of the way and be vertical"): the room over the controls is
  too low for the strip's buttons in one column, so the rule had fallen back to a row across the top - and took the
  map's height. `CompLayout.strips`: a room too low for one column gets the side strip in as many columns as it
  takes, and the largest pictures decide between it and an edge, as always. Simulated (Shell's rooms, 5 - 8 buttons):
  the Pixel 10a sideways - the map 195 dp wide where it was 160 (two columns of buttons at the screen's edge);
  the Pixel upright, the Tab S8+ and the Tab S2 both ways round - unchanged.
- **"tap for the party"** is drawn only where it fits along a one-column strip without taking any of the pictures'
  room; with the buttons in columns it is left out.

## [0.51.4] - 2026-12-07

Built on PM-GoldBoxGameEngine 0.64.6 and the CYD engine 0.271.6 (was PM 0.64.5, engine 0.271.5). Tom, 2026-12-07:
"have cleanup keep those three categories of files ... We may use them later."

- **Clean Up Game Files keeps a game's own Gold Box Companion files for that game**: the named characters' icons,
  the Companion's pictures and its lists, beside the journal text, map pictures, music and combat icons kept
  already. A separate GBC folder beside the games is never touched (the engine's `tidy`).

## [0.51.3] - 2026-12-07

Built on PM-GoldBoxGameEngine 0.64.5 and the CYD engine 0.271.5 (was PM 0.64.4, engine 0.271.4). Tom, 2026-12-07:
"the scan should choose the best resource depending on what is available, including all resources available" -
Steam, GOG or floppy copies, mixed on one card; a Companion inside a game's folder, a GBC* folder beside the games,
or both.

- **A journal takes each entry from the best source there is**: every Gold Box Companion folder for the game is
  found; the text from the fullest one, the map pictures from any. A GOG game with a Companion beside the games:
  the entries as text (Android's type) where the Companion has them, the maps, the long first entry and the tales
  from the PDF's pages; a game with no journal PDF and a Companion: its text journal. Nothing of the app's own
  changed - the front end's `companions`, the engine's `journal::make(..., gbc_dat)`.
- **Games found before are looked at again once** at the first start (Processing Game Files): a journal whose
  sources changed is made again.

## [0.51.2] - 2026-12-07

Built on PM-GoldBoxGameEngine 0.64.4 and the CYD engine 0.271.4 (was PM 0.64.2, engine 0.271.2). Tom, 2026-12-07.

- **The Gold Box Companion beside the games under any name starting with GBC** ("GBC v2.65" - "Use a wildcard in
  your search, such as GBC*"): its music, the GOG journals' sharper map pictures and the icon gallery's icons (PM
  0.64.4, engine 0.271.4).
- **The Companion's combat icons also from a game's own GBC folder** (the Steam releases'), kept by Clean Up (PM
  0.64.3, engine 0.271.3 - another session's).

## [0.51.1] - 2026-12-06

Built on PM-GoldBoxGameEngine 0.64.2 and the CYD engine 0.271.2 (was PM 0.64.0, engine 0.271.0). Tom, 2026-12-06:
"v0.51.0 doesn't include the latest engine changes. The place names on Curse's overland map do not appear. Check that
everything is up to date with all the repo's latest."

- **Curse's travel map names show in play.** 0.49.0 - 0.51.0 had the code, but the engine drew the names only where
  the party's square may show - hidden, as the original's, after a small town's picture, and from the start on the
  northern map. Engine 0.271.2 shows them whenever the map is uncovered.
- **The half-elf Cleric/Ranger** in Pool of Radiance with Paladins & Rangers on (PM 0.64.1, engine 0.271.1 - released
  after 0.51.0 was built).
- All three repos checked at their newest commits (the app, PM 0.64.2, engine 0.271.2): nothing else waiting.

## [0.51.0] - 2026-12-06

Built on PM-GoldBoxGameEngine 0.64.0 and the CYD engine 0.271.0 (was PM 0.63.1, engine 0.270.0). Tom, 2026-12-06:
"Check the most recent engine and port builds and incorporate them into the Android app."

- **PoolRad Paladins & Rangers** (Menu › Game Play › Enhancements, off by default): Pool of Radiance's Create New
  Character offers a human the Paladin and the Ranger and a half-elf the Ranger, played as in Curse, to 8th level.
  Turned on, a notice says saves with them will likely not work in the original game nor import into Curse
  outside this engine. Original Games turns it off with the rest. The line, its help and its notice all come from
  the front end (an ordinary switch line in the drawer, the notice in the app's message dialog) - nothing of the
  app's own; checked that the switch isn't in the drawer's dry run (only choice lines are).

## [0.50.0] - 2026-12-06

Built on PM-GoldBoxGameEngine 0.63.1 and the CYD engine 0.270.0 (was PM 0.61.1, engine 0.268.0). Tom, 2026-12-06:
"Review the latest engine and portmaster changes and releases and integrate them into the Android app."

- **Spell Areas** and **Cloud Placement** (Menu › Game Play › Enhancements, both on; PM 0.62.0, engine 0.269.x): while a
  caster aims an area spell the squares it will take are marked on the battlefield (Sleep frames each creature by
  its chance); a 2 x 2 cloud spreads away from its caster. The drawer shows the two lines from the front end's menu -
  nothing of the app's own.
- **A fight's blows and an area's targets each heard out** before the next (engine 0.268.1).
- **GOG's Linux and Mac releases** (PM 0.63.0, engine 0.270.0): a Linux install (`data/`, `docs/`, `support/`) and a
  Mac `.app` copied whole are found with their art and PDFs; Clean Up keeps their icons. PM 0.63.1 (found here): the
  chooser's logo for them - 0.63.0 had given the handhelds' list the new icon places but not the app's chooser
  (`art::logo_rgba`). `SetupActivity.countGames` counts a Mac `.app` (its `Contents/Resources/game`) and passes over
  a Mac's `._` files, as the engine's scan.

## [0.49.1] - 2026-12-06

Built on PM-GoldBoxGameEngine 0.61.1 and the CYD engine 0.268.0. Tom, 2026-12-06: one gold heading line at the
beginning of each game's section of the scan's page, never several.

- **Each game's section of the scan has one gold heading**: "Found <game>", or "Updating <game>" when a game found
  before has something made again (its cluebook maps, its picture - as after 0.49.0's update), its steps indented
  under it. `ScanView` colours those two kinds of line gold; 0.49.0 and earlier left an update's "Preparing the ...
  for <game>" lines white, one a step.

## [0.49.0] - 2026-12-05

Built on PM-GoldBoxGameEngine 0.61.0 and the CYD engine 0.268.0 (with PM 0.60.4 / 0.60.5: the real Steam Secret
cluebook recognised, the scan counting complete maps; engine 0.267.0's area spells in a spiral from the centre).
Tom, 2026-12-05 22:34.

- **Curse's travel map names every place** on the game's own picture - each dot and square its name beside it, the
  party's place in gold (the front end draws them over the game; SDL draws the game here too).
- **The scan's page: the log, then Your Games under it** - no Continue between them (0.44.0 had put one there; Tom
  wanted the summary at the end of the log, the log a scroll up). `ScanView` keeps the log's lines and adds a gold
  rule, "Your Games" and the games' ticks and crosses under them, the page opened at Your Games; its one button Play
  (Continue from the menu).

## [0.48.3] - 2026-12-05

Built on PM-GoldBoxGameEngine 0.60.3 and the CYD engine 0.266.2. Tom: "Did you check any other combinations of
spells / abilities affecting visibility / detection?"

- **Faerie Fire shows an invisible foe** on the battle map (the engine's; its outline - AD&D's rule). Every
  visibility case checked in the engine's game test in five games (CHANGELOG of PM 0.60.3).

## [0.48.2] - 2026-12-05

Built on PM-GoldBoxGameEngine 0.60.2 and the CYD engine 0.266.1 (unchanged). Tom, on his Thor: "I did not get any
cards when tapping enemies or characters on the battlemap. It was displayed on the second screen."

- **The battle map on the second screen takes its touches**: a tap on a fighter its card, pinch, drag, double-tap,
  Follow the Action, and the strip's Zoom In / Zoom Out - the same code as beside the game (`Shell.FieldTouch`, used
  by `CompView` and `SecondPics`); one card at a time, on whichever screen shows the map (`battleCard`).

## [0.48.1] - 2026-12-05

Built on PM-GoldBoxGameEngine 0.60.2 and the CYD engine 0.266.1. Tom: "Did you check spell effects and visibility?
Such as a caster using detect invisibility?"

- **The battle map and Detect Invisibility**: an invisible foe shows when a party member who can see it is standing -
  Detect Invisibility's caster - unless that one is asleep, held, paralysed, stunned or blind (the engine's).
- **Device Info counts each cluebook map once** (PM 0.60.1, the other session's: it said 508 maps for Champions' 15).

## [0.48.0] - 2026-12-05

Built on PM-GoldBoxGameEngine 0.60.0 and the CYD engine 0.266.0. Tom, 2026-12-05: the Gold Box Companion's battle map
"shows the hit points of each entity on the battlefield ... Can we adapt our combat map like this?" (mock-up
https://claude.ai/artifact/UyH1Hc7uz9v1yiWBkM4bAM, approved 16:21 with the zoom buttons moved into the strip).

- **The battle map with hit points** (the front end's): each fighter's hit points in its box, the fill draining, its
  real footprint, red foes / green party / blue allies, a mark for its state; foes the party can't see left out.
- **Touch on the battlefield** (`Shell.CompView.battleTouch`): pinch to zoom, drag to pan (the view then stays where it
  was put - Follow the Action, a gold pill over the field's foot, brings it back), double-tap the next zoom, a tap on a
  fighter its **card** (name, Foe / Ally / Party, hit points, armor class, weapon, condition - what the game's Aim
  tells); a tap elsewhere puts the card away, or flips to the party where Party on a Tap is in use.
- **Zoom In / Zoom Out in the Map / Party strip** during a fight (kinds 8 / 9; the strip one button longer then).
- Channel 10 (`Shell.battle`) - the boxes and their cards; ops 31 - 33.
- **Fixed: the strip's buttons past six** - `CompLayout.NB` was 6, so Developer Mode and the GBC music button together
  (seven) ran past it.

## [0.47.0] - 2026-12-05

Built on PM-GoldBoxGameEngine 0.58.0 and the CYD engine 0.265.0. Tom, 2026-12-05: "we need to be smart about
selecting the best PDF when there are more than one present. We also need to get smarter about reading / processing
PDFs that are not recognized immediately".

- **The journal and the cluebook chosen from every PDF of a game** (the front end's `jour::books`): a known edition
  first, a whole book over its parts, the most pages; a book only in parts read as one; a cluebook not known - the
  next one tried. The scan log says which PDF was chosen and why.
- **Known books found by their contents** (the engine's): a cluebook with pages added or missing, or saved again,
  lined up by its maps; a GOG journal scan saved again found by its pictures - every attempt in the scan log (and so
  in Report a Problem's `scanlog.txt`).
- **Steam Gateway's cluebook maps black on white** (they were white on black).
- **A cluebook the engine doesn't know: the star opens the player's own PDF** (at its start; a book in parts at the
  right part's page) - nothing of the app's own changed: the front end's `key_book_page` / `cluemaps::book_file`.

## [0.46.2] - 2026-12-05

Built on PM-GoldBoxGameEngine 0.57.3 and the CYD engine 0.264.3.

- **Report a Problem sends the last scan's log** (`scanlog.txt` - Tom, 2026-12-05: the player's two reports had no
  scan lines, log.txt being replaced at every start): the front end keeps every line of a scan that found games in
  `_CYD/SCANLOG.TXT`; `Report.files` adds it by name (and leaves it out of the engine's notes).

## [0.46.1] - 2026-12-05

Built on PM-GoldBoxGameEngine 0.57.2 and the CYD engine 0.264.3.

- **A journal in a game folder's subfolder is made** (a player's GOG Galaxy copy keeps the extras in `!Downloads`:
  Device Info said "found, but not processed") - the front end's.
- **Each game's PDFs noted by the scan** (`PDFS.TXT`, in Report a Problem's zip): which file a "not recognised" report
  is about.
- **A plain start doesn't look for the GBC pack** (Tom, 2026-12-05: the app must start quickly).

## [0.46.0] - 2026-12-05

Built on PM-GoldBoxGameEngine 0.57.1 and the CYD engine 0.264.3.

- **The GBC music's controls** (Tom, 2026-12-05 10:15 - the mock-up https://claude.ai/artifact/B6PQHFVEaWuo8jqdWp6CVt
  approved; titles tidied, the time shown): a **music button** in the Map / Party strip (`drawRound` kind 7, before
  the menu's) - in the pad's column when the strip is away, on the second screen's strip too - opens
  **`MusicPanel`**: the track's title, its folder and the place, the time and its bar (hidden until the length is
  known), Previous / Pause-Play / Next, and the music volume (slider, - / +, mute). Its words are the front end's
  channel 9; its taps ops 26 - 30. Sideways it stands over the game's middle, upright across the foot over the
  controls; a tap on the game, X or Back closes it. The button only shows in a game with GBC Music. The menu has
  the same as Audio › Now Playing (the handhelds' page).
- **A GBC pack copied in since the last scan is found at the next start** (Tom's Thor: only Check for GBC Music had
  found it) - the front end's.
- Checked: built, lint clean; the front end's music player tested on the Gold Box Companion's Steam pack. **Not run on
  the emulator or a device** - the panel's look and placing are untried.

## [0.45.0] - 2026-12-05

Built on PM-GoldBoxGameEngine 0.56.0 and the CYD engine 0.264.3.

- **The GBC music stops when you leave the game** (Tom, 2026-12-05: it played on at the game chooser) - the front
  end's music player.
- **Audio - Check for GBC Music**: the music pack looked for and read again without Rescan Game Files.
- The scan says when a music pack has no game settings files (nothing would play).

## [0.44.0] - 2026-12-05

Built on PM-GoldBoxGameEngine 0.55.0 and the CYD engine 0.264.3 (PM 0.54.0's Thrown Strength and Scroll Bundles
switches come with it).

- **The scan waits at the end of its log again** (Tom, 2026-12-05: the music pack's lines "flashed past"): Continue,
  then Your Games with Play. Since 0.21.0 the log had been replaced by Your Games the moment it was done.
- **Your Games and Device Info show the GBC music pack**: found or not, beside the games or inside a game's folder
  (which), and how many tracks it can play (`ScanView`: the front end's 0x03 line).
- **Report a Problem sends more for the music**: the run before's log (`log-previous.txt` - a crash's last lines;
  the front end keeps it at each start), the music player's own log lines (SDL's log reached logcat alone), and the
  pack's game settings files (`gbcmusic/01. Pool of Radiance.txt` ...).

## [0.43.1] - 2026-12-04

Built on PM-GoldBoxGameEngine 0.53.1 and the CYD engine 0.264.1.

- **0.43.0's cluebook lookup read past the engine's list of books** (its count one too many - the table tool counted
  lines after the list; the engine's CI sanitizer caught it after the release). The count is now the list's own size.

## [0.43.0] - 2026-12-04

Built on PM-GoldBoxGameEngine 0.53.0 and the CYD engine 0.264.0.

- **The Dark Queen of Krynn: more of its cluebook's maps** (Tom, 22:28: the rest of the Queen's, with online
  resources): Naulidis, the Passageway and Air Bubble, Aldinanachru's Guest Room and Ground levels, the Tower of
  Flame's Levels 2 and 3, Hawkbluff's Level Three and Dungeon. Nothing of the app's own changed.

## [0.42.0] - 2026-12-04

Built on PM-GoldBoxGameEngine 0.52.0 and the CYD engine 0.263.0.

- **Secret's Mines - all ten levels on the cluebook's own drawings** (Tom, 21:12: GameBanshee's maps to compare, and
  walking the maps in game). With them every map Secret's cluebook draws is shown (32; GOG's book misprints Level 3
  as Level 1's map - there Level 3 keeps the drawn map). Nothing of the app's own changed.

## [0.41.0] - 2026-12-04

Built on PM-GoldBoxGameEngine 0.51.0 and the CYD engine 0.262.0.

- **Secret's Eastern Crevasses and the Ruins of Old Verdigris on the cluebook's own drawings** - the next of
  Secret's big areas (the Ruins: the book's centre spread). Nothing of the app's own changed. The Mines' ten
  levels are next.

## [0.40.0] - 2026-12-04

Built on PM-GoldBoxGameEngine 0.50.0 and the CYD engine 0.261.0.

- **Secret's Western Crevasses on the cluebook's own drawing** (Tom, 2026-12-04: "start on the Crevasses and continue
  until you're finished with the Secret maps"): the first of Secret's big areas - the game moves the party across
  one small map, the book draws the corridors by the game's counters; the engine's `play::big_pos` gives the
  party's place on the drawing, the front end shows the part round it. Nothing of the app's own changed.

## [0.39.2] - 2026-12-04

Built on PM-GoldBoxGameEngine 0.49.0 and the CYD engine 0.260.1 (unchanged).

- **A navigation bar that stays on screen is kept clear** (Tom, 2026-12-04, the AYN Thor's top screen, 0.39.0: the
  chooser's sideways carousel ran off the bottom - the arrows cut - and the tiles reached the edge).
  `GoldBoxActivity.cutoutInsets()` - the safe margins every page and the layout use - now takes the larger of the
  cutout's and the visible system bars' insets, counting only the part of a bar over the app's view (where Android
  lays the window out above the bar, nothing: checked on the emulator). A hidden or swiped-in bar counts nothing.
  The layout and the chooser are laid out again when the insets change (`Shell.Root.onApplyWindowInsets`).

## [0.39.1] - 2026-12-04

Built on PM-GoldBoxGameEngine 0.49.0 and the CYD engine 0.260.1 (unchanged).

- **Back at the chooser leaves the app again** (Tom, 2026-12-04, testing: it didn't). Android 13's own Back there -
  the app's callback unregistered - only moves the task behind, and on a two-screen device can do nothing. The app
  now takes Back everywhere (`updateBack` registers its callback once) and leaves at the chooser itself
  (`finishAndRemoveTask`), as the Back key's path always did.

## [0.39.0] - 2026-12-04

Built on PM-GoldBoxGameEngine 0.49.0 and the CYD engine 0.260.1.

- **The Character Editor's typing box on a second screen** (Tom, 2026-12-04, his RG DS - menu on the bottom screen:
  no keyboard): on a presentation the box was the activity's dialog, on the game's screen, and the presentation's
  window takes no focus. Now drawn over the editor there (`EditorView.Box`, a card), the second screen's window
  focusable while it is up (`GoldBoxActivity.secondFocusable`) and the keyboard asked for; one screen and the
  SecondActivity case keep the dialog.
- **The star opens a text-less cluebook at the map's key** (GOG Secret / GOG Gateway - Tom: "open the cluebook to the
  right page"): `openPdf(String, String, int)`, `PdfView.open(file, name, pdfPage)` - the book page holding it.

## [0.38.0] - 2026-12-04

Built on PM-GoldBoxGameEngine 0.48.0 and the CYD engine 0.260.0. **GOG Secret's and GOG Gateway's cluebooks** (Tom,
2026-12-04, his RG DS: not recognised - their own scans, no text layer): the engine's tables for them (the Steam
books' grids carried onto their pages, every map named); 1-bit pictures read (GOG Gateway's). No Map Markers key
for those two (no text to read the entries from). The front end's cluebook stamp 15: an updated app makes the
cluebook maps again at its first start, stopping at Your Games as before.

## [0.37.0] - 2026-12-04

Built on PM-GoldBoxGameEngine 0.47.0 (was 0.45.0 - 0.46.0's Gold Box Companion music packs and the two volumes come
with it) and the CYD engine 0.259.1. **Two screens, simpler** (Tom, 2026-12-04, 0.36.0 on his AYN Thor: "It seems
kludged together ... make it intuitive and easy"):

- **Display › Game / Map / Party / Journal Screen** (the front end's lines, shown only with two screens): the map,
  the party and the journal relative to the game - Game's Screen (beside the game where there's room; greyed on a 4:3
  game screen) or Other Screen; the party also On a Tap of the map. `Shell.dual` / `setDual` (prefs `dual_map` 1,
  `dual_party` 0, `dual_journal` 1 - 0.36.0's `dual_journal_here` carried over), `mapWhere` / `partyWhere`.
- **The Layout button and its list gone** (`dual_layout` no longer read). **Swap**: on different screens the map and
  the party trade screens (the lines follow), on one they trade places (`dual_swap`), the party On a Tap - the tap
  (`dual_tap`); a tap on the map beside the game flips it too (`tapAt`, the root's touches).
- **The move button on the PDF viewer** as on the journal's (`PdfView.setMover`) - it had been on the text viewer only.
- **The controller follows the screen last touched** (`Shell.otherFocus`, `viewerKeys`): a journal / PDF on the other
  screen leaves the controller with the game, and the front end lets the game run (PM 0.47.0's `journal_detach`;
  a PDF from the Journal list closes the menu behind it); a touch on the viewer gives it the controller - a thin
  gold outline round it - and a touch on the game's screen gives it back. Android's Back the same.
- **The second screen's menu inside its window**: its system bars' insets (`MenuDrawer.windowInsets`), and a choice's
  values listed over the menu, scrolling when long (`choiceList`) in place of Android's pop-up, which ran off the
  foot. One-screen devices unchanged (Tom).

## [0.36.0] - 2026-12-04

Built on PM-GoldBoxGameEngine 0.45.0 and the CYD engine 0.258.1. **Two screens** (Tom, 2026-12-04 - his AYN Thor, RG DS,
Retroid Pocket 5 with the Dual Screen Add-On; mock-up https://claude.ai/artifact/NpBp7WpqC1DP5BXb3h4qua):

- **The second screen** (`Dual`, `SecondScreen` - a presentation window where Android offers one, else
  `SecondActivity` on that display; never focusable, so the controller's keys stay with the game): the menu, the
  Character Editor, Developer Mode's picker, the journal and a PDF (unless moved), and the Map / Party pictures the
  player puts there - drawn by the app from the pixels the front end sends (`onShellPictures`, PM 0.45.0's
  `nativeRemote`). Its strip at the hand's side: Swap, Layout, Map Markers, Jump Here (Developer Mode), Menu.
- **Layout** (the strip's list): Party beside the game / Map on the second screen (the default where the game's screen
  has room - 16:9), Map beside / Party on the second, both on the second (the default on a 4:3 screen), both beside,
  Map on the second with the Party on a tap ("Tap for the Party"). With nothing beside it the game is centred. Swap
  exchanges the map and the party wherever they are.
- **The journal's ⇅ button** moves it (and a PDF) between the screens; remembered.
- **Display > Game Screen: Primary / Secondary** (the front end's, shown with two screens): the game's screen, kept in
  a file of its own (the folder screen's process starts the game there - `Dual.exactly`); a running game is moved by
  Android where it can, else at the next start.
- The second screen unplugged or folded away: everything back on the game's screen, as before. GoldBoxActivity takes
  density changes (moving between screens) without being made again.

## [0.35.1] - 2026-12-01

Built on PM-GoldBoxGameEngine 0.44.3 and the CYD engine 0.258.1. The app's own code review (Tom, 2026-12-01;
`docs/CODE_REVIEW_TODO.md`): no critical issues; the two major and the 21 minor ones fixed.

- **The front end's own code review** (PM 0.44.2, taken with this pin move): a replaced file (saves, Quick Actions,
  the music, the editor's files) written in full and swapped in one step, a background job stopped and joined at
  exit, the shell's events carrying their own text (an editor op's text can't fall out of step with its event).

- **M1 - the Character Editor's name keeps to the game's letters**: Android's keyboard could put lower case, accented
  letters or emoji into the character's record, cut at 15 bytes, possibly mid-character. `EditorView.NAME_CHARS`
  takes only A-Z, 0-9, space and ' - . , (in capitals - what the handhelds' keyboard offers); PM 0.44.3 filters the
  same in `android_editor_op`.
- **M2 - a PDF's pages rendered again when the screen turns**: the cache's clearing was skipped (its generation had
  moved on before the worker ran it), so pages made for the old height were scaled up. The clearing is queued
  unconditionally; `generation` is atomic, each render takes its height with it.
- **The updater** (m1 - m4): the APK handed to the installer on the download's thread, a failed session abandoned,
  the file deleted after; a download cut short said so; its state `volatile`; the installer's request read by
  Android 13's typed call.
- **Report a Problem** (m5 - m9): the report's save emptied even when the zip fails; earlier zips kept a day (an
  email app may read the attachment only when the mail is sent); the log's length read once; with no app to send it,
  the zip goes into the GoldBox folder itself (it went one up, into Documents); the folders' paths in the log, the
  settings and DEVICE.TXT written as [games folder], [internal storage] ... - so "no personal information" holds
  (See What's Sent shows the same).
- **The first-start screens** (m10 - m12): settings.cfg brought along through a temporary file, a failure logged;
  Copy Complete's look through the folder off the UI thread; the write test's probe never left behind.
- **Elsewhere** (m13 - m17): the scan's box art reports a failed save (and frees its picture always); the folders
  worked out once for Device Info / Report / Export, their dialogs not shown on a closing app; the Jump picker
  ignores a malformed line instead of ending the app; the bundled fonts loaded once; the PDF cache sized by the
  device's memory (a sixteenth, at most 256 MB) and emptied when Android asks for memory (`onTrimMemory`).
- **The build** (m18 - m20): the Build step in bash with pipefail (the 429 retry had never run); the actions pinned
  to their commits; `notes.yml` retired (the Build workflow's `refresh_notes` does it); lint's errors fail a build
  now (`lintGithubDebug` in CI; `lint-baseline.xml` holds what was there, `lint.xml` leaves SDL's own Java out).
  Shortcuts' icon marked for Android 8+ (lint's NewApi - it was only ever called there).
- **m21**: "Companion" in the code's comments and README's screenshot descriptions now reads "the Enhanced Map/Party
  Display" (code names - `toggleCompanion`, `CompLayout` - and older CHANGELOG entries stay, as in the PM repo).

## [0.35.0] - 2026-12-01

Built on PM-GoldBoxGameEngine 0.44.1 and the CYD engine 0.258.1.

- **The engine's code review fixes** (engine 0.258.1; PM 0.44.1): a fight menu's words can't run past their buffer
  when a game's files have been changed (C1); a typed save name has path characters and ones a card can't hold
  taken out - on Android any character could be typed, so `../X` could have written outside the save folder (M1); an
  interrupted save is finished properly the next time the game looks at it (M3); a damaged picture can't crash the
  box art's decoder (M4, m1); a monster change in a fight that finds no memory asks the fight for room, else says so
  (M2); and the rest of the review's minor fixes. The front end: Clean Up Game Files leaves symbolic links alone
  (`plat::is_link`; Android's shared storage has none, the app's own folder can) and a failed last write of a save
  is noticed (`close_ok`).
- **Stacked AC Bonuses**, a new cheat on the Cheats page (engine 0.258.0, PM 0.44.0): every armour class bonus adds
  up - a ring of protection over magic armour, a cloak of protection, two rings. Off by default and under Original
  Games. Nothing of the app's own needed: the drawer shows the front end's line.
- PM 0.44.0's new Y order (Party > Map > Key > away) is the handhelds'; on Android a controller's Y still asks the
  app for its Map / Party panel.

## [0.34.3] - 2026-12-01

Built on PM-GoldBoxGameEngine 0.43.2 and the CYD engine 0.257.2.

- **The swap button's third press (the map alone) only where the map grows** (Tom, 2026-12-01: "Skip where no
  bigger"): `Shell.relayout` sets the map-alone layout beside the first one's and, the map not 5 % wider or more,
  goes straight back to the first. Simulated: the Tab S2 and S8+ upright and the tablets sideways (the map no bigger
  alone) - the button toggles laid out / swapped; a phone upright (the map 535 -> 983 px) keeps all three.

## [0.34.2] - 2026-12-01

Built on PM-GoldBoxGameEngine 0.43.2 and the CYD engine 0.257.2.

- **The swap button swaps the map and the party - nothing else** (Tom: "letting the user decide what's important and
  what is too small to read, not you"). 0.34.1 chose a different, smaller arrangement for the swapped pictures
  (legibility judged by the app); 0.34.0's skip went to the maximised map. Now the swap keeps the layout the app
  chose and exchanges the two pictures' places in it - each as large as its new place allows: on the Tab S2 upright
  the party in the large room beside the pad, the map in the one over it. `CompLayout.choose`: the unswapped choice,
  then the swapped candidate of the same arrangement, strip and room; 0.34.1's legibility filter taken out (the
  first layout as before 0.34.1). Simulated for the S2 (both hands), Tab S8+, a 16:10 tablet and a phone upright, and
  sideways: mode 0 as 0.34.0's, mode 1 the same places exchanged.

## [0.34.1] - 2026-12-01

Built on PM-GoldBoxGameEngine 0.43.2 and the CYD engine 0.257.2.

- **The swap button swaps again on a tablet held upright** (Tom, the Tab S2: 0.33.1 left it only the maximised map).
  The swapped layout's largest arrangement put the map in the narrow room over the pad, too small to read, so
  `CompLayout.choose` fell back to one picture - and 0.33.1 then passed over the swap altogether. Both pictures are
  now chosen from the arrangements whose every picture is legible (the largest of those), so on the S2 the swap puts
  the party at the left and the map at the right of the room beside the pad. Simulated (CompLayout on its own) for
  the S2 both hands, a Tab S8+-sized and two phone-sized screens upright: the three modes there - laid out, swapped,
  the map maximised.
- **What's New shows each note as it reads now** (Tom: it still said "Crystal Ball"): the updater took each
  release's note from that release's tag, which never changes; it takes main's copy now (the tag's when main has
  none). The release pages' notes: the Build workflow rewrites every release's from main's fastlane changelogs after
  each release (or alone: Run workflow with refresh_notes).

## [0.34.0] - 2026-11-30

Built on PM-GoldBoxGameEngine 0.43.2 and the CYD engine 0.257.2.

- **"Crystal Ball" renamed** (Tom, 2026-11-30): on screen **Map / Party** - the edge tab MAP / PARTY, its pin's notice,
  the screen reader's words, the menu's help; in the documents **the Enhanced Map/Party Display**, every older
  mention (this file, the release notes, README, the store description) rewritten.
- The Character Editor's Most Hit Points limit (PM 0.43.1, engine 0.257.1): every level's die at its highest.

## [0.33.1] - 2026-11-30

Built on PM-GoldBoxGameEngine 0.43.0 and the CYD engine 0.257.0.

- **The Enhanced Map/Party Display's swap button stayed away** (Tom, the Tab S2 upright, 0.33.0): where the room can show both pictures
  only one way round, the swap's second mode (the pictures swapped) came out as one picture - and the button is shown
  only with both pictures or the maximised map, so it went and the player was stuck. `Shell.relayout` now passes over
  a mode the room can't show (swapped with one picture, or no room for the map alone) to the next one, and the button
  stays whenever a mode other than the first is set.
- **Map Markers' hanging indent grew item by item** (Tom): each item's indent span, set while the text was still being
  built, ran on over every item appended after it, so the margins added up toward the page's right side.
  `JournalView.numbered` builds the text first and sets the spans after - every item's wrapped lines indented the
  same, by its number's width.

## [0.33.0] - 2026-11-30

Built on PM-GoldBoxGameEngine 0.43.0 and the CYD engine 0.257.0.

- **Champions' Flying Citadel in the Cluebook Maps** (Tom, 2026-11-30: "Game's places"): the cluebook's separate
  drawings of the Citadel and the Second Citadel put together at the game's places - one picture, the party's arrow on
  it, each part's name (the tower levels' boxes "Tower Levels": the game sends every tower's levels through three
  boxes). The cluebook maps are made again once at the next start (CLUEMAPS.TXT 14).
- **Cheats: Auto-Identify and Weak Enemies** (engine 0.256.0) - two new switches in the drawer's Cheats page, off by
  default. The Enhanced Map/Party Display's party card has the engine's experience bar (0.255.0).

## [0.32.0] - 2026-11-30

Built on PM-GoldBoxGameEngine 0.42.0 and the CYD engine 0.254.0.

- **Gateway in VGA** (the engine's VGA mode for Gateway, 0.254.0): the app's screen is 256 colours, so Gateway now
  draws as the original with VGA chosen - each picture's own colours 16-31, the wilderness water flowing. Nothing in
  the app changed for it: the front end's canvas is a byte a pixel for Gateway (`play::canvas_depth`) and its
  palette sync takes the engine's 256 colours; PM 0.42.0 puts a fight's colour swap back over each palette write.

## [0.31.0] - 2026-11-30

Built on PM-GoldBoxGameEngine 0.41.0 and the CYD engine 0.253.0.

- **Developer Mode** (Tom, 2026-11-30; mock-up approved 12:25 with the overview map and the dragged drop point):
  seven taps on the version at the main menu's foot (a countdown after three - op 23) unlock System › Developer (the
  front end's page in the drawer). `JumpView` (channel 7): the whole map as large as fits, the drop point tapped or
  dragged, N / E / S / W, Jump (op 21) / Cancel (op 22, also Back) - for Jump to Map and Jump Here. The Enhanced Map/Party Display's
  strip gets a red crosshair button while it is on (Jump Here, op 24; `CompLayout.shown` 6). The DEV MODE badge, bold
  white on red, with Where Am I under it (channel 8), top left clear of the cutout. `ExportDialog` ("What's wrong
  here?", Send via Email) - `Report`'s export kind: the game state, Where Am I, the log and screenshot.bmp in one zip.

## [0.30.0] - 2026-11-30

Built on PM-GoldBoxGameEngine 0.40.0 and the CYD engine 0.252.0.

- **A map laid out as its cluebook draws it** (Tom, 2026-11-30 - "Let's try to lay out the maps the way the cluebook
  has them"): Curse's Teshwave ruins, which the game packs into one 16 x 16 map joined by doors that move the party,
  are shown as the book draws them (24 x 15) - the cluebook's picture with the party's arrow placed by the engine's
  layout, and the drawn map in the same shape. The scan makes the cluebook maps again (CLUEMAPS.TXT 13).

## [0.29.0] - 2026-11-30

Built on PM-GoldBoxGameEngine 0.39.0 and the CYD engine 0.251.0.

- **The Character Editor's items: Charges and Duplicate** (Tom, 2026-11-30 - "yes, please add charges and duplicate
  item"): a wand's, a staff's or the like's charges − n + in its card ("Charges: never runs out" for one that
  doesn't); Duplicate beside Remove - a copy of the item, not readied. The item actions' op arg is item * 16 + action.

## [0.28.0] - 2026-11-30

Built on PM-GoldBoxGameEngine 0.38.0 and the CYD engine 0.249.0.

- **The Character Editor's items** (Tom, 2026-11-30, 07:58): **Readied / Not Equipped** first on each item's row (as the
  game's list), a tap on it readies the item or puts it away - the expanded card's Ready / Unready button gone; the
  card's actions Remove, Identify (not identified), Uncurse (cursed), **Quantity − n +** for a pile only (a single item
  never piles - the engine refuses it, PM 0.38.0) and **Magic Bonus − +n +** for a weapon, a shield or armour
  (engine 0.249.0: the bonus and the name's plus word; −5 .. +5 with Game's Limits).
- **The Spells tab**: Can Learn Now (Learn) and In the Spell Book - a spell learnt moves to the book; plain words when
  there is nothing to learn.
- **The map key's title: "Map Markers: <area>"** (Tom, 08:05 - what the star button is for).

## [0.27.1] - 2026-11-30

Built on PM-GoldBoxGameEngine 0.37.0 and the CYD engine 0.248.0.

- **A map's key as a numbered list** (Tom, 2026-11-30: "it should all be left justified, not centered, or tab
  indented"): the key's pop-up (the journal viewer with a "Key: <area>" / "Map Key" title) no longer sets its text as
  a book's page - `JournalView.numbered`: every item flush left, its number first, the item's wrapped lines indented
  under its words (a hanging indent the width of its number), half a line between items; no centred lines, no
  first-line indent. Journal entries are set as before.

## [0.27.0] - 2026-11-30

Built on PM-GoldBoxGameEngine 0.37.0 and the CYD engine 0.248.0.

- **The Character Editor** (Tom, 2026-11-30 - the mock-up he approved): Menu › Cheats › Character Editor, while the
  party is exploring - `EditorView`, a full-screen page of the app's own over the game (clear of the camera cutout).
  The bar: Back (the changes kept, back to the Cheats page - Android's Back too), the member (‹ Name ▾ › and "1 of
  6"), Game's Limits, Undo All. The tabs (a rail at the left sideways, a bar upright): Stats (− value +, a tap on a
  value or the name types it in Android's box; Condition a drop-down of the game's words; two columns where they fit),
  Items (cards with Readied / Cursed / Not Identified; a tap opens Ready / Unready, Remove, Identify, Uncurse and the
  count's − / +), Add Item (a search, Magic / All, the game's items A-Z with Give and an A-Z rail), Spells (Learn),
  Effects (Remove). The front end's line under them says what each change did (else: save your game first). The
  front end's channel 6 holds it all; taps go back by `nativeEditor` (PM 0.37.0) - the handhelds' page's own words
  and checks. A controller drives it as on a handheld, its row outlined here. The member's race and class aren't
  shown (the engine's editor doesn't give them).

## [0.26.0] - 2026-11-29

Built on PM-GoldBoxGameEngine 0.36.0 and the CYD engine 0.247.0.

- **The cluebook keys of Secret of the Silver Blades, Curse of the Azure Bonds and Gateway to the Savage Frontier** -
  every game's cluebook keyed (PM 0.36.0; the GOG cluebooks are the same scans - but GOG Secret's and GOG Gateway's,
  with no text and no maps yet).
- From PM 0.35.0: the scan's item list line ("Its item list is ready.") - the engine's item list for its Character
  Editor (the editor itself is on the handhelds; the app's own page is still to come).

## [0.25.0] - 2026-11-29

Built on PM-GoldBoxGameEngine 0.34.0 and the CYD engine 0.246.0.

- **The cluebook keys of Death Knights of Krynn, Pool of Radiance and Treasures of the Savage Frontier** (PM 0.34.0;
  the cluebook maps made again once).
- **A start that makes the cluebook maps again (after an update) stops at Your Games** with its button, as a scan
  does - it went straight to the game list (Tom, 2026-11-29).
- The scan makes each game's own files (the engine's `play::prepare_game`: GOG Secret's SAVE folder, the item
  catalogue).

## [0.24.0] - 2026-11-29

Built on PM-GoldBoxGameEngine 0.33.0 and the CYD engine 0.242.0.

- **The cluebook keys of Pools of Darkness and Champions of Krynn**; a map holding several places shows the key of
  the place the party is in (PM 0.33.0).

## [0.23.0] - 2026-11-29

Built on PM-GoldBoxGameEngine 0.32.0 and the CYD engine 0.241.0.

- **The cluebook maps' keys** (Tom, 2026-11-29: the markers' first step): the Enhanced Map/Party Display's strip has a legend
  button - a gold star in a circle - when the map has a key (the front end's "comp" line, its 6th field); a tap
  (op 20) opens the key in the journal viewer. The Dark Queen's keys first (read from the player's own cluebook PDF;
  CYD 0.241.0's `cluebook_keys.cpp`). `CompLayout.NB` 5.
- **Back at the chooser leaves the app after a first start** (Tom, 2026-11-29, his Tab S2: Back there brought the
  first-start screens back): SetupActivity starts the game in a task of its own with its own task cleared
  (`FLAG_ACTIVITY_CLEAR_TASK`, `finishAndRemoveTask`), and Back at the chooser removes the app's task
  (`GoldBoxActivity.leave`).
- From the engine: the Dark Queen's Scroll Bundles and table delay; its Baldric's-mother map piece trimmed (Blackwater
  Glade's picture no longer takes in the page's text).

## [0.22.0] - 2026-11-29

Built on PM-GoldBoxGameEngine 0.31.0 and the CYD engine 0.239.0.

- **The Dark Queen of Krynn's cluebook maps** (Tom, 2026-11-29: "go ahead with #1"): its Steam cluebook's own maps in
  the Enhanced Map/Party Display for 15 of the game's 20 maps, each area's name above it (CYD 0.239.0's `queen.py` tables; PM
  0.31.0's GEO.GLB maps and pictures of any shape). Every game's cluebook maps are made again once at the first
  start (the list's stamp moved).
- From the engine: Treasures' training costs and messages as the original, Champions' Coin Exchange, the Dark
  Queen's Resist Fire / Cold and colour cycling, Game Fix Blink's Words.

## [0.21.1] - 2026-11-29

Built on PM-GoldBoxGameEngine 0.30.1 and the CYD engine 0.233.0.

- **Your Games: music marked as missing in all six games that have it** (Tom, 2026-11-29, a fresh install on his
  phone - the scan had made the songs): the front end's check compared one letter too many (PM 0.30.1).

## [0.21.0] - 2026-11-29

Built on PM-GoldBoxGameEngine 0.30.0 and the CYD engine 0.233.0.

- **The first-start screens** (Tom, 2026-11-29 - mock-ups approved with his changes): `SetupActivity` as four steps -
  Welcome; Where to Put Your Games (Documents › GoldBox recommended, on internal storage or an SD card shown alike;
  A Folder You Choose; The App's Own Folder); Allow Access (All Files Access) with an (i) on what is read and
  written; Copy Your Game Files (the folder as a PC shows it, the steps from Windows, "Copy Complete. Scan for My
  Games" - refused with a word while the folder holds no game). Leaving to copy and coming back returns to that
  step. The default is no longer a folder at the top of internal storage.
- **Your Games**: the scan's page ends on the nine games - version, art / logo, journal, cluebook, music - with
  ticks and crosses (the front end's 0x02 lines; Device Info's facts, compact).
- New kinds `documents` / `picked`: the game folders straight in the player's folder; settings and log in the app's
  own folder. Players set up before keep their folder (Internal storage › GoldBox) - nothing moved.
- One-folder access (the Storage Access Framework) in place of All Files Access: on the to-do list for later.

## [0.20.2] - 2026-11-29

Built on PM-GoldBoxGameEngine 0.29.0 and the CYD engine 0.233.0.

- **"Couldn't reach GitHub" says where to look** (Tom, 2026-11-29: 0.20.0's failed check was his phone's network
  switch for the app - Settings › Apps - off for a permission an update added; turned on, it worked): the message
  now points there when the internet itself is working. (0.20.1's move off GitHub's API stays: it was not the cause,
  but the API's hourly limit could still be met on a shared address.)

## [0.20.1] - 2026-11-29

Built on PM-GoldBoxGameEngine 0.29.0 and the CYD engine 0.233.0.

- **The update check no longer uses GitHub's API** (Tom, 2026-11-29: 0.20.0 on his Pixel said it couldn't reach
  GitHub, with the internet working). The API allows 60 requests an hour per internet address, and a carrier shares
  one address among many phones. Now: github.com/<repo>/releases/latest's redirect gives the tag, the APK is
  releases/download/<tag>/GoldBoxGameEngine-<version>.apk, What's New takes the versions from the releases' feed
  (releases.atom) and each note from raw.githubusercontent.com at its tag (the feed missing: the new version's note
  alone). A failed check or download says why (the exception, under "Details") and logs it.

## [0.20.0] - 2026-11-29

Built on PM-GoldBoxGameEngine 0.29.0 and the CYD engine 0.233.0.

- **Updates** (Tom, 2026-11-29): the GitHub build checks GitHub's latest release when the app opens (quiet unless
  there is one) and from System › Check for Updates. Found: "There's an update to Gold Box Game Engine. Would you
  like to download and install it?" - What's New (the release notes since the installed version, newest first,
  from the release's own changelogs), Update / Cancel. Update: Android's "allow installs" once, the APK downloaded
  with a progress bar, checked (our package, newer, signed with the release key), then Android's installer (a
  PackageInstaller session; Android 12+ may install without asking again). In a game: a reminder to save first.
  Only an APK signed with the release key offers it (`Updater.KEY`).
- **Two build flavours**: `github` (the releases' APK: the updater, INTERNET, REQUEST_INSTALL_PACKAGES,
  UPDATE_PACKAGES_WITHOUT_USER_ACTION) and `fdroid` (none of them; the F-Droid recipe's `gradle: [fdroid]`; its APK
  GoldBoxGameEngine-<v>-fdroid.apk, a CI artifact only).
- **System › Change Log**: every version's release notes in a scrolling card (the app's own copy - the fastlane
  changelogs copied into assets/changelogs by the build).
- **Every release note rewritten in plain, player's words** (Tom: no map files or blocks), the fastlane
  changelogs 1000 - 19000.

## [0.19.0] - 2026-11-29

Built on PM-GoldBoxGameEngine 0.28.0 and the CYD engine 0.233.0.

- **More cluebook maps** (Tom: "Solve those maps!"): 153 of the games' 199 maps now show their cluebook's picture
  (139 before) - Pools of Darkness's Tower of Marcus, Overland Minis, Temple of Tyr and Zhentil Keep with Mulmaster;
  Secret's Dungeon Levels 7 - 10; Pool of Radiance's Valjevo inner tower and Nomad Camp; Champions' Gargath Keep;
  Death Knights' Vingaard Keep and Fun House; Gateway's Port Llast and Secomber.

## [0.18.0] - 2026-11-28

Built on PM-GoldBoxGameEngine 0.27.0 and the CYD engine 0.231.0.

- **Cluebook maps fixed** (Tom): Pools of Darkness's cluebook now gives 19 maps (2 before); Secret's Dungeon Levels
  3 - 6 and the Temple of Tyr; Pool of Radiance's Valjevo Castle, Valhingen Graveyard and Lizard Men Keep; Champions'
  Jelek, the Temples of Huerzyd and Duerghast and the Throtl Catacombs. Where a cluebook leaves part of a map blank
  (the castle's mazes, a tower's far side), those squares are drawn from the game's own map in the cluebook's ink.

## [0.17.0] - 2026-11-28

Built on PM-GoldBoxGameEngine 0.26.0 and the CYD engine 0.229.0.

- **More cluebook maps put together** (Tom): the pieces a cluebook draws on their own that belong inside another
  map - Curse's Shrine of Bane (in Zhentil Keep), the Grand Ruined Temple's Level 2 and Oxam's Tower (round the Dagger
  Falls Dungeon); Champions' Throtl Temple and Kernen Base; Death Knights' Cekos; Pool of Radiance's Sorcerer's
  Island; Secret's Dungeon Levels 2 and 1 (a map more). The numbers round them in the cluebook's own ink.

## [0.16.0] - 2026-11-28

Built on PM-GoldBoxGameEngine 0.25.0 and the CYD engine 0.228.0.

- **Cluebook maps drawn in pieces put together** (Tom): Curse's Tilverton City and Thieves' Guild (the two halves of
  one map), the Tilverton Sewers (three strips), the Pit of Moander's two levels, Haptooth and the Cave of the
  Dracolich, the Wizard's Tower's five levels and the Dagger Falls Dungeon and Caverns now show as the cluebook's
  picture - 13 of Curse's maps (7 before). Their row and column numbers are the map's own, and the name above the
  map is the piece the party is in. A folder scanned before makes its cluebook maps again at the next start.

## [0.15.0] - 2026-11-28

Built on PM-GoldBoxGameEngine 0.24.0 and the CYD engine 0.226.6.

- **The Enhanced Map/Party Display's map maximised** (Tom: a phone's cluebook maps were too small to read their numbers): its swap
  button now cycles - the map's and the party's places swapped, then the map alone as large as it fits between the
  game and the controls, then back as laid out.

## [0.14.0] - 2026-11-28

Built on PM-GoldBoxGameEngine 0.24.0 and the CYD engine 0.226.6.

- **The Enhanced Map/Party Display** - the new name of the map / party / battle panel and its features ("Enhanced Map/Party Display Features"),
  on its tab, in the help and in the documents. "Companion" is the Gold Box Companion's name, someone else's program.
- **Game Font's list shows each name in its own font** (drawn by the scan: the game's own, Clear, Clear CAPS,
  Darkness's from your Pools of Darkness).
- **Help under the menu's lines**: always on the main menu; on another page, every line's when it all fits on the
  screen, else the highlighted (or tapped) line's.
- Game Sound's list: Off, PC Speaker, Tandy, Gateway, Treasures, Darkness - a game's recordings greyed when that game
  isn't there. Game Font's: Original, Clear, Clear CAPS, Darkness. Button Size: Small to Huge.
- Game Fixes: the games' full names. Device Info: each game's art (box art or logo), found and processed or not.

## [0.13.0] - 2026-11-28

Built on PM-GoldBoxGameEngine 0.23.0 and the CYD engine 0.226.5. Tom's notes from 0.12.0 on his Pixel 10a.

- The scan's page and every notice keep clear of the camera hole; the scan's page reads **Processing Game Files**.
- **Device Info**: each game under its own gold heading - Steam / GOG / Unknown Version or Not Present, and whether
  its journal, cluebook and music were found and processed; what the app sees of the device (as a report sends it);
  every version with its v.
- **Menus**: a line with a set of choices opens a list (Journal Font's in their own type); tapping a line's name
  shows what it does - a switch changes only by its switch; the X closes the menu from every page; Quick Actions has
  its back arrow; the app's version at the main menu's foot; About's "Gold Box Game Engine" on two lines.
- **Rescan / Clean Up Game Files**: the menu gets out of the way (Rescan had left it locked open) and Continue
  returns to the menu.
- **Report a Problem**: in See What's Sent each text file opens to show what it holds; the report names the front
  end's own version.
- The chooser's bar shows the version only where it fits.

## [0.12.0] - 2026-11-28

Built on PM-GoldBoxGameEngine 0.22.1 and the CYD engine 0.226.5.

- **Start › System › Report a Problem** (in place of 0.11.1's Send Logs; also on a game's hold menu in the
  chooser): a form - the game and where in it filled in, what happened, what should have happened, anything else,
  and a box to include a save of the game as it is right now (made just for the report: no save slot used or
  changed). **Send via Email** opens your own email app with your answers and one zip: the log, settings, the
  engine's notes, the device's details. No email app: Android's Share menu; nothing at all: the zip is saved in the
  GoldBox folder. No personal information is sent.
- **No Internet permission** any more (0.11.1 had it for Send Logs) and no Reply Address setting.

## [0.11.1] - 2026-11-28

Built on PM-GoldBoxGameEngine 0.21.1 and the CYD engine 0.226.0.

- **Start > System > Send Logs and Reply Address** in the app (they had never been in it: the handhelds' way can't
  run on Android). The app sends the same logs to the same place itself - it now asks for the Internet permission,
  used for nothing else. The Reply Address is typed in Android's own box.
- Gateway's Steam cluebook on a folder first scanned by 0.10 or older: the old "no cluebook" note was trusted and the
  book never looked at again. Each game's list is now made again once when it is older.
- Quick Actions: Android's Back returns to the menu (it had gone straight to the game).

## [0.11.0] - 2026-11-28

Built on PM-GoldBoxGameEngine 0.21.0 and the CYD engine 0.226.0.

- **Display - Cluebook Map Colors: Dark / As Printed** (Dark at first): white-paper cluebook maps shown light on
  dark, as the game's screens are.
- The cluebook maps keep their row and column numbers. Maps made before are made again once.
- Gateway's Steam cluebook is recognised (18 maps) - it wasn't on the Tab S2.

## [0.10.1] - 2026-11-27

Built on PM-GoldBoxGameEngine 0.20.1 and the CYD engine 0.224.1.

- Cluebook Maps: Secret of the Silver Blades' Steam cluebook too (8 maps, the areas' names).

## [0.10.0] - 2026-11-27

Built on PM-GoldBoxGameEngine 0.20.0 and the CYD engine 0.223.0.

- **Cluebook Maps** (Menu - Game Play - Enhancements, on): when the game's cluebook PDF is in its folder (Steam's
  Documentation folder, or the game's own), the Companion shows the cluebook's own map - straightened, the scans
  curve near the binding - with the party's arrow on it and the area's name above; off, or a map the cluebook
  hasn't, the drawn map with the area's name. Pool of Radiance, Curse, Pools of Darkness, Champions, Death Knights
  and Treasures so far. Games scanned before get them once at the next start.
- No legend words under the map any more.

## [0.9.6] - 2026-11-27

Built on PM-GoldBoxGameEngine 0.19.24 and the CYD engine 0.222.3.

- **The Companion's map, refined**: doors stop short of the corners so a little wall shows at each end; archways
  get a serif where each piece of wall ends; the secret door's S is turned on walls running up and down; **one-way
  doors** are half a door on the side they open from and an arrow pointing out on the other (legend "One-way");
  the party's arrow sits evenly in its square whichever way it faces.

## [0.9.5] - 2026-11-27

Built on PM-GoldBoxGameEngine 0.19.23 and the CYD engine 0.222.2.

- **Archways on the Companion's map**: drawn as an opening in the wall, no longer as a door - the engine tells them
  by the wall's own picture (see-through in the middle).

## [0.9.4] - 2026-11-27

Built on PM-GoldBoxGameEngine 0.19.22 and the CYD engine 0.221.20.

- **No scanning when the app opens**: what the scan found - each game folder's game and where its files are - is
  kept and read back at a start. A start only notices a game folder added or taken away (the names of the games
  folder's own folders) or a game's files gone, and looks again then; Rescan looks afresh as ever.

## [0.9.3] - 2026-11-27

Built on PM-GoldBoxGameEngine 0.19.21 and the CYD engine 0.221.20.

- **The PDFs read as books**: sideways two pages side by side, as an open book (the cover alone, then the pages
  paired as the book's); upright one page. **A scan whose first page is the cover front and back** (the Krynn
  journals) **opens on the front cover**, the back cover last.
- **Page turns without the wait**: pages are rendered once and kept in memory, the next ones rendered ahead while
  you read.
- **Back from a PDF returns to the Journal list** (it had gone on to the main menu).
- **Document names in title case** ("Codewheel Pictures").
- **A much quicker start to the game chooser**: listing a folder no longer opens every file in it - each open a
  slow step through Android's shared storage, and the games' scan lists folders again and again. On the emulator
  the scan's part of the start went from 20 s to under 5 s; the start's times are now in the log.

## [0.9.2] - 2026-11-27

Built on PM-GoldBoxGameEngine 0.19.12 and the CYD engine 0.221.9.

- **The icon: the treasure chest in metallic gold**, centred in its space (the old one sat a little low); a
  monochrome layer for Android 13's themed icons.
- **Journal text set as a book's**: each paragraph's first line indented, a little space between paragraphs,
  headings centred; a sentence the Steam PDFs' scan broke over two lines is one paragraph again.
- **The game's PDFs in the Journal menu**: under the entries, Documents - the journal PDF first, then the manual,
  rules, cluebook and the rest found in the game's folder. They open a page at a time - a scanned book's two-page
  spread shown as its two pages - pinch to zoom, swipe or the arrows to turn, and each opens where you left it.

## [0.9.1] - 2026-11-27

Built on PM-GoldBoxGameEngine 0.19.11 and the CYD engine 0.221.9.

- **The Dark Queen's Steam journal: the Introduction is the letter itself** - the General's letter, as a picture of
  its page (as the GOG journals' entries are), in place of the two broken lines the PDF's text had for it. Pinch to
  zoom as any picture entry. Journals are made again at the first start.
- The engine's Dark Queen fixes since 0.221.6 (its treasures: script rewards and the treasure menu).

## [0.9.0] - 2026-11-26

Built on PM-GoldBoxGameEngine 0.19.10 and the CYD engine 0.221.6.

- **The Steam journals' text corrected**: 188 fixes across the nine journals - the Gold Box Companion's typing
  slips ("My names is Jarbarkas", "beleive"), apostrophes that were spaces ("I ll", "didn t"), and the scanning
  errors in the parts read from the PDFs ("~i INTRODUCTION ~", "part}'1", "Uorkh" for Llorkh). Each checked against
  the printed page. Every journal is made again once, at the first start. Still wrong: the Dark Queen's
  Introduction letter (printed over a picture; its scan's text is unreadable).
- **Add a game to the home screen**: hold a game's picture in the chooser - Add to Home Screen. The shortcut opens
  that game directly (Android 8 and later). Nothing is added by itself.
- **Predictive Back** (Android 13 and later): at the chooser, Back shows Android's preview of the home screen and
  closes the app; elsewhere Back is still the game's B.
- **The folder screen edge to edge**: its colour under the status and navigation bars, its words clear of them and
  of a camera cutout.
- **Android backup**: the settings go to your Google backup; moving to a new phone (device to device) takes the
  App's Private Folder whole, saves included. Saves in the GoldBox folder on your storage are outside any app's
  backup (they stay when the app is uninstalled).
- Engine fixes: a treasure's Take menu (Exit goes back to the treasure's menu), the Dark Queen's doors and
  menus.

## [0.8.2] - 2026-11-26

Built on PM-GoldBoxGameEngine 0.19.7 and the CYD engine 0.221.3.

- **Picture journal entries show again**: since 0.8.0 every picture entry (maps and the like - Treasures' entry 1)
  came up empty; the picture was being saved where the app can't write.
- **The Steam journals' text reads cleanly**: Treasures' entries had words broken apart ("th e pa rt"), and
  Champions' and Death Knights' had words run together ("ofthe"). Every game's journal is made again once, at the
  first start. Misreadings that are in the Steam PDFs themselves ("~i INTRODUCTION ~", "part}'1") remain.
- **Treasures**: a new character starts with the original's 22,600 experience (it got 1,500,001).
- **Game Fixes' Poison Save Bonus**: the Constitution bonus lowers the poison number, as AD&D has it.
- **Curse**: a new Game Fix, **Imported Hit Points** (on by default) - a character brought over from Pool of
  Radiance keeps its hit points when the Girdle of the Dwarves is readied (the original drops them).
- **Spell names shown whole** in Treasures, Darkness and the Krynn games (long names were cut off).
- **Secret's demo** draws the party with its pictures (they were black figures).

## [0.8.1] - 2026-11-26

Built on PM-GoldBoxGameEngine 0.19.3 and the CYD engine 0.219.2.

- **Quick Actions** pick each member's weapon by the damage it can be expected to do, throw flasks of oil, use
  holy water only on foes it hurts, and ready the weapon and shield again after a Quick fight.
- **Treasures of the Savage Frontier**: a step on the overland no longer takes ten minutes of the game's clock by
  itself (as the original).
- **Death Knights of Krynn**: a script's "step ahead" and "3D view again" work.
- **The Dark Queen of Krynn**: its maps read the right way round; "This is recorded as journal entry n." offers
  the entry; saves with imported characters load in the original too; indoor fights past a map's 16th column or
  row get their battlefield; its fights set their end flags; a script moving the party keeps its place whole on
  the big maps.
- **A won fight is no flight** when one member ran (Treasures, Darkness): the party was put back a square after a
  win when an NPC's morale had broken - the originals count a flight only when nobody is left standing.

## [0.8.0] - 2026-11-25

Built on PM-GoldBoxGameEngine 0.19.0 and the CYD engine 0.217.0. Tom's notes from the S8+, the Pixel 10a and the S2.

- **The Companion lays itself out on every screen**: from the room left beside or under the game and the controls,
  it tries the map and the party stacked, side by side, the party in two columns, or each in a room of its own,
  with its buttons down the side or across - and keeps whichever shows them largest. The pictures sit next to the
  game; the buttons at your hand's side, below the pictures when upright, never between them. One picture with the
  tap to switch only when both won't fit legibly. A new button swaps the map's and the party's places.
- **Journal entries in Android's own viewer**: a picture opens fitted whole - pinch to zoom, drag to move it,
  double-tap to zoom in and back; a text entry in a scrolling page in a proper typeface. No more "X Width  B Back"
  or entry-number lines; with a controller, X and B show as round buttons.
- **Display › Journal Font**: Journal (Fondamento, like the printed journal's hand), Book (Alegreya), Serif
  (Liberation Serif) or Plain (Roboto).
- **Menu › System › About**: the versions, the three GitHub repos, the licence and credits.

## [0.7.0] - 2026-11-25

Built on PM-GoldBoxGameEngine 0.18.1 and the CYD engine 0.217.0. Tom's notes from his Galaxy Tab S8+.

- **Tablets are told by Android's own measure** (the screen's smaller side 600dp or more), not by their shape: a
  16:10 tablet (the Tab S8+, 2800 x 1752) is a tablet now. Sideways a 16:10 tablet has the Companion and the
  controls out beside the game by default; a 4:3 one keeps the game maximised.
- **The chooser's toggle** in its bar (where the folder icon was): all the games at once (tiles) or one at a time
  (cards), on any device; also **Display › Game Chooser** (Auto / Tiles / Cards). The games folder: System › Games
  Folder.
- **The folder screen finds the Steam versions**: it looked for the games' files only one folder down; a Steam copy
  has them two down (<game>/GAME/<SHORT>). It counts as the game's scan does now (the Krynn files too; not the
  Launcher folder).
- **The menu**: "Gold Box Game Engine" at its top; Rescan Game Files and Clean Up Game Files under System.
- **The menu's tab** is at the hand's side with the Companion's, in the app's navy with a gold edge (it had blended
  into the game's frame); with the Companion out, its strip has a menu button. The menu slides in from that side,
  and all of it changes sides with the swap arrow.
- **The Companion beside the game**: the map as wide as the column at the top, the party right under it and as wide
  (its members' rows; the empty ones below cut off) when there is room for it - no tap to switch then. Only when both don't fit does the tap switch them, and the map is never made
  smaller to fit the party. The column stays the same width with the controls put away.

## [0.6.0] - 2026-11-24

Built on PM-GoldBoxGameEngine 0.17.1 and the CYD engine 0.217.0. Tom's review of 0.5.0.

- **Left or right handed** (as the CYD's): a swap arrow (in the Companion's strip, under its pin; on the controls
  when no Companion is out) moves the controls to the other side. Sideways the Companion and the controls are a
  column at that side, the game opposite. Upright the keys sit at that side; **a tablet upright has the controls
  in that corner and the Companion beside them, the full height and larger**.
- **The controls**: no drag bar - the keys are larger and sit toward the game; beside them the pin, Back under it,
  and a down arrow under that which puts them away (a swipe still does). When put away, their handle sits where
  they come out, not in the middle.
- **Pins** are quieter: a faint ring, gold when pinned.
- **The Companion**: its pin and the swap arrow in a narrow strip at its outer edge, clear of a phone's rounded
  corners; "tap for the party / map" turned along that strip on a phone (the map larger for it), above the picture
  on a tablet.
- **The game chooser**: "Gold Box Game Engine" in its bar; "GOG Version" / "Steam Version"; the phone's cards follow
  the finger and glide to the next game (a tap on a card no longer starts it); **Continue from Last Save** and
  **Play** (the game's own start - its Load or a new party); the games by series, Krynn's three last (a tablet's
  last row). Android's **Back at the chooser closes the app**.
- The menu drawer keeps clear of a camera cutout when the phone is sideways (either way round).

Checked on the Android emulator: the phone chooser upright (the swipe there and back, the labels), Continue into
PoolRad; in the game upright (the keys at the right, the small buttons inside, the Companion's strip) and
sideways (the column, the turned words, the pin clear of the corner), the swap arrow (all to the left); a tablet
upright at the S2's size and density (the controls in the left corner, the Companion beside them, larger) and its
grid with Continue. Not tried there: Back at the chooser, the drawer beside a cutout, the put-away button, the
handle's place, a tablet sideways.

## [0.5.0] - 2026-11-24

Built on PM-GoldBoxGameEngine 0.17.0 and the CYD engine 0.217.0.

- **Continue** (Tom, 2026-11-24): a game with a saved game shows **Continue** on the chooser - one tap and you are
  back in your newest save, past the title screens and the party menu. **Start from the beginning** under it
  plays the titles as before. On a tablet, a gold Continue on the game's tile; a tap elsewhere on the tile
  starts from the beginning. The chooser learns that a game has a save once the game has been opened (the copies'
  sample parties count) - the save itself is looked for at the tap, the newest by its file's date.

Checked: through the PC build, Continue with the nine GOG copies (eight into their newest save; Gateway's copy
has none and says so); on the Android emulator, upright, PoolRad's Continue from the chooser - straight into the
game at its save with the Companion and the pad. Not tried there: the tablet tile's Continue, Start from the
beginning.
- From the engine 0.216.3 / .4: a flight's runners can fight again; Resist Fire / Resist Cold halve their damage
  in Secret, Champions, Darkness, Treasures and Death Knights.

## [0.4.0] - 2026-11-24

Built on PM-GoldBoxGameEngine 0.16.0 and the CYD engine 0.216.2. The redesign's third stage, and what 0.3.0 missed.

- **The game chooser is the app's own**, shaped for the device: a phone held upright shows one game a card (its
  picture upright, the neighbours peeking - swipe sideways), with a big Play button; held sideways, the picture
  wide at the left and the name, Play and < > at the right; a tablet shows every game at once (three across; two
  when there are four or fewer) - tap one to play. The top bar has the games folder and the menu.
  No games: where to copy them, Look Again and Choose Folder.
- **The pictures are made once, when a game is found**: the Steam box art decoded at full quality, or the game's
  own logo. Games found before get theirs at the next start ("Preparing the picture for ..."); turning the
  device no longer makes pictures again.
- **The scan's page** (finding games, Clean Up Game Files) and **every notice and message** (Yes / No questions,
  results, Please wait) are in Android's look now.
- **In the menu drawer**: Device Info, the Button Guide, the journal list and Quick Actions are drawer pages now
  (they were the old screens).
- **Put back** (Tom: "you missed some menus and menu items"): the Display page (Picture: 4:3, Square Pixels or
  Stretch; Screen Rotation), Controls - Button Size (it sizes the pad), Back to Game. Button Opacity is not
  offered: the pad has a room of its own and never covers the game.

Checked on the Android emulator: the scan's page and its Continue; the chooser upright (a swipe to the next game),
sideways, and as a tablet (2048 x 1536) with three GOG games and the Steam box art; the drawer's Display,
Controls and Button Guide pages; Journal's notice and its Close; Quick Actions. Not tried there: Play from the
chooser into a game (the tablet tap did start Champions), the empty chooser, Device Info's page, Button Size's
effect, a Yes / No notice.

## [0.3.0] - 2026-11-24

Built on PM-GoldBoxGameEngine 0.15.0 and the CYD engine 0.216.2. The redesign's second stage.

- **The menu is a drawer from the left** (the MENU handle, or a controller's Start), in Android's letters and
  look: a page a screen with a back arrow and a close button, switches drawn as switches, a choice with < and >
  beside its value, the highlighted line's explanation under it. Tap beside it, swipe it to the left, or press
  Back to put it away. A controller still moves through it, and the drawer follows.
- **Audio - Volume**: a slider, - and + (5 % a press), and a mute button (unmuting brings the level back).
- **Screen Rotation** is now on the menu's first page; the Display page is gone (it had nothing else left).
- The Button Guide, Device Info, notices, the journal list and Quick Actions are still the game's own screens:
  the drawer steps aside while they are up.
- From PM 0.14.1 / engine 0.216.2: Treasures heals the party at the ending and after the demo's fight, as the
  original does.

Checked on the Android emulator by touch: upright - the top page, Audio opened, the volume muted and unmuted
(the saved level stayed 70), closed by a tap beside it; sideways - the drawer over the dimmed game list, Game
Play with its switch and pages, the back arrow. Not tried there: the deeper pages, a switch flipped, a
controller in the drawer.

## [0.2.0] - 2026-11-24

Built on PM-GoldBoxGameEngine 0.14.0 and the CYD engine 0.216.1. The first stage of the redesign (the mockups
Tom approved): the controls round the game are now the app's own, in Android's look.

- **The pad**: 8 ways with OK in the middle, Back beside it, a pin. The corner (diagonal) keys light up in a fight,
  when a fighter moves or aims. A key gives a little buzz when pressed; a thumb can slide from key to key.
- **Phone held sideways**: the game at the left; beside it the Companion's map at the top - tap it for the party
  and back - and the pad under it. **Held upright**: the game, the Companion (map and party) under it, the pad at
  the bottom. **Tablet sideways**: the game fills the screen; the Companion and the pad come out on demand.
  **Tablet upright**: as the phone.
- **Handles on the edges**: left - the menu; right - the Companion; bottom - the controls. Tap one, or swipe in
  from it.
- **Pins**: a pinned Companion or pad stays out and is remembered for that way of holding the device. Unpinned,
  it is swiped away (the pad down or to the side, the Companion sideways) or put away by touching the game.
- **A controller**: the pad goes away while one is used; a touch brings it back. Y brings the Companion out
  and puts it away.
- Gone from the menu: Display - Picture and the on-screen button lines (the old see-through buttons are
  replaced by the pad). Display - Screen Rotation stays until the menu drawer comes (the next stage).
- From PM 0.13.2 / engine 0.216.1: Treasures stops training at the game's last levels; Darkness's and Treasures'
  Cloaks of Protection give nothing over magic armour, as in the originals.

Checked on the Android emulator (2280 x 1080, a camera hole cut out) with Curse: the scan, the game list, the
title screens and the demo by the pad's OK; sideways - the game at the left, the Companion's map over the pad,
the MENU handle; upright - the game under the cutout, the demo's fight with the battlefield and the party under
it, the pad at the bottom. Not tried there: the pins, swiping panels away, the handles' swipes, the map / party
tap in a game of one's own, a fight's corner keys, a controller, a tablet's shape. The front end's side of the
layouts also with Curse on the PC build.

## [0.1.5] - 2026-11-24

Built on PM-GoldBoxGameEngine 0.13.1 and the CYD engine 0.216.0.

- Clean Up Game Files' report names each folder it removed (the engine's newest).

## [0.1.4] - 2026-11-24

Built on PM-GoldBoxGameEngine 0.13.0 and the CYD engine 0.216.0.

- **Start - Clean Up Game Files** (beside Rescan Game Files): frees space on the phone. A whole GOG or Steam
  install copied over brings DOSBox, the installer's and the Steam launcher's files and DOS sound drivers the
  engine never reads; they go. Every game file the engine reads, every save, every PDF (manuals, cluebooks,
  journals - to read on the phone) and any file it doesn't know stay. A report: GoldBox › games › _CYD ›
  CLEANUP.TXT.

## [0.1.3] - 2026-11-23

Built on PM-GoldBoxGameEngine 0.12.19 and the CYD engine 0.215.2. Tom's Galaxy Tab S2: the game was small in the
middle, the button columns took the sides.

- **The on-screen buttons are an overlay**: the game as large as the screen allows, the buttons over it,
  see-through - in the empty band beside the game when there is one (a wide phone), else over its sides, above
  the game's menu line. A touch on a button is the button's, anywhere else the game's.
- **The arrow at the top left** hides the buttons and brings them back.
- **Start › Controls › Button Size** (Small to Huge) and **Button Opacity** (20% to 100%).
- **Display › Picture**: **4:3 + Companion Right** (the new default - the Companion beside the game, the D-Pad in
  the band left of it on a wide phone), **4:3 + Companion Below** (for holding it upright), or plain **4:3** (the
  Companion slides out on Y).
- **The Companion as large as its room allows**: with Companion Below on a phone held upright, the map and the
  party side by side under the game - each about four times the size of before.

## [0.1.2] - 2026-11-23

Built on PM-GoldBoxGameEngine 0.12.16 and the CYD engine 0.215.2. Tom's tries on his phone:

- **Diagonals in a fight**: while a fighter moves or aims, the on-screen D-Pad's corners are the four diagonals
  (two directions at once); a thumb can slide round all eight.
- **The 3D view comes back right after a fight** (the monsters' picture - Curse's Fire Knives - stayed until a
  step redrew it). Fixed in the engine, every game.
- The on-screen **Start reads MENU, Select MOUSE** (Pointer Mode: in a game, an arrow the D-Pad moves; A taps
  where it points).

## [0.1.1] - 2026-11-23

Built on PM-GoldBoxGameEngine 0.12.15 and the CYD engine 0.215.1. Tom's first tries on his phone:

- **One tap chooses** in the menus (was: the first tap picked a line, the second chose it).
- **A tap in the game moves the highlight to what it picks** before acting (the party menu: tapping Modify
  Character left the highlight on Drop Character while it asked for a character; the menu line's words too).
- **The screen turns with the device** (it stayed the way it was held at the start), and **Display › Screen
  Rotation: Auto / Landscape / Portrait** holds it one way.
- **The camera cutout / notch is kept clear** (Tom's Pixel 10a: it sat in the top centre of the game in
  portrait): the game, the on-screen buttons and the Companion stay out of it, in either orientation.
- From the engine: AD&D 1E Rules › Level Drain & Restoration.

Checked on an Android 11 emulator: turning to landscape and back (Auto), and a punch-hole camera (Android's
cutout simulation) in portrait and landscape. The tap highlight not tried in a game here (no game files).

## [0.1.0] - 2026-11-23

The first version. Built on PM-GoldBoxGameEngine 0.12.13 (the front end) and
the CYD engine 0.214.10.

- The engine and the handheld port's front end as an Android app: every game,
  menu and feature the PortMaster port has.
- **The folder screen**: where the games go, named as the phone and a Windows
  PC show it ("Internal storage › GoldBox › games"); Play (the default folder,
  All Files Access), Choose Folder… (a folder of your own, an SD card on
  Android 11 and later), or the app's private folder. In the game: Start ›
  System › Games Folder brings it back.
- **Controls, any mix**: a controller (Bluetooth / USB / a handheld's own),
  the on-screen buttons (Auto / Always / Never - Start › Controls), and touch
  on every screen (tap to pick, tap again to choose, swipe to scroll, two
  fingers = Start, Back = B).
- Left out on Android: Check for Updates and Send Logs (the handhelds'
  scripts) - updates come as a new APK or from F-Droid; the log is `log.txt`
  in the Gold Box folder.

Checked on an Android 11 emulator: the folder screen, Play, the game list,
the menu by touch, Games Folder back to the folder screen. Not yet on a phone;
no game played on Android yet.
