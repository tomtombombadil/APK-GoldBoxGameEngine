package io.github.tomtombombadil.goldbox;

/**
 * Where the Enhanced Map/Party Display's two pictures go, by rule - never by device (Tom, 2026-11-25 evening: "I can't test this
 * on every device ... the layout needs to be smart about it by design/logic"; CLAUDE.md "Tom's notes, 2026-11-25
 * afternoon").
 *
 * From the rooms Shell leaves it (the screen less the game and the pad) this tries every candidate - the strip of
 * buttons down the outer side or across an edge away from the game (or in the band beside the game); the map and
 * the party stacked, side by side, the party in two columns, or each in a room of its own - and keeps the one with
 * the largest pictures. Both are shown when they come out legible (and, a phone sideways, not much smaller than one
 * alone would be); else one, a tap switching them. The pictures go nearest the game, the strip beyond them at the
 * hand's side, never between them.
 *
 * No Android here (plain Java, so it can be run and checked anywhere).
 */
final class CompLayout {

    // A Enhanced Map/Party Display picture: 208 wide, rows 1.2 tall as the game's (the front end's kSideW, kSideH)
    static final int SW = 208, SH = 200;
    static final float ROW = 1.2f;
    // The strip: buttons 26dp round, 12dp apart, 36dp across
    static final int NB = 10;     // (pin, swap sides, swap the pictures, the key, Jump Here, the music, the zoom in / out, the menu - room for all)
    // The buttons the strip makes room for: 5; 6 while Developer Mode is on (its Jump Here - Tom, 2026-11-30)
    static int shown = 5;
    // The buttons really there with one picture and the tap (no swap-the-pictures button then) - Tom, 2026-12-07:
    // "the 'smart' sizing/layout must be getting bad or inaccurate information". Shell counts both from what it draws.
    static int shownSingle = 4;

    static final class Room {
        final String name;
        final float x0, y0, x1, y1;
        Room(String name, float x0, float y0, float x1, float y1) {
            this.name = name;
            this.x0 = x0;
            this.y0 = y0;
            this.x1 = x1;
            this.y1 = y1;
        }
        float w() { return x1 - x0; }
        float h() { return y1 - y0; }
    }

    /** A picture placed: which (0 the map / battlefield, 1 the party), where, and the picture's rows shown. */
    static final class Pic {
        final int which, top, rows;
        float x, y;
        final float w, h;
        Pic(int which, float x, float y, float w, float h, int top, int rows) {
            this.which = which;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.top = top;
            this.rows = rows;
        }
    }

    static final class Result {
        String arrangement = "";        // stacked, side, stacked-2col, side-2col, split, single
        String strip = "";              // side, top, bottom, outside
        boolean single;
        boolean max;                    // the map alone, as large as the room lets it be (the swap button's third)
        Pic[] pics = new Pic[0];
        float scale;                    // the pictures' size: shown width / 208 (split: the two's mean)
        // The strip's buttons: their centres, in order (pin, swap sides, swap the pictures, the key, menu); vertical or not
        float[] bx = new float[NB], by = new float[NB];
        boolean stripVertical;
        int stripCols = 1;      // a strip down the side: its columns (the tap's words only with one)
        float stepX, stepY;     // from one button to the next (the words for the tap go on past the last)
        // Everything above in one box (the view that takes the Enhanced Map/Party Display's touches)
        float x0, y0, x1, y1;
    }

    /** What the pictures hold (the front end says: channel 4). */
    static final class Content {
        int mapRows = 180;      // the map to its legend (a fight's field: all 200)
        int members = 6, pitch = 26;
        boolean key;            // the map has a cluebook key (the legend button - Tom, 2026-11-29)
        float lead = -1;        // the first button's edge from the strip's outer end, px (-1: 10dp; more clear of a rounded corner)
        int partyRows() { return members > 0 ? 1 + members * pitch : 12; }
    }

    private CompLayout() {}

    /**
     * rooms: where the pictures may go (Shell's: "column" sideways; "band" under the game upright, and on a tablet
     * also "beside" the pad and "over" it). outside: a band beside the game for the strip (or null). outerLeft: the
     * hand's side is the left. edges: the strip's edges allowed ("top", "bottom" - never the one toward the game).
     * phoneLand: a phone sideways (one picture when it is much the larger). which: the one shown alone (0 / 1).
     * swap: the pictures' places swapped.
     */
    static Result choose(Room[] rooms, Room outside, float dp, Content c, boolean outerLeft, boolean towardLeft,
                         boolean land, String[] edges, boolean phoneLand, int which, boolean swap) {
        return choose(rooms, outside, dp, c, outerLeft, towardLeft, land, edges, phoneLand, which, swap, false);
    }

    /**
     * mapMax (Tom, 2026-11-28: the cluebook maps' markers unreadable on a phone): the map alone, as large as it fits in
     * the room between the controls and the game - the swap button's third press.
     */
    static Result choose(Room[] rooms, Room outside, float dp, Content c, boolean outerLeft, boolean towardLeft,
                         boolean land, String[] edges, boolean phoneLand, int which, boolean swap, boolean mapMax) {
        lead0 = c.lead < 0 ? 10 * dp : c.lead;
        if (mapMax) {
            Cand best = null;
            for (Room room : rooms) {
                if (room == null || room.name.equals("over") || room.w() <= 0 || room.h() <= 0) continue;
                for (Strip st : strips(room, dp, outerLeft, edges, outside)) {
                    if (st.room.w() <= 0 || st.room.h() <= 0) continue;
                    final float sc = fit(st.room, c.mapRows);
                    if (sc <= 0 || (best != null && sc <= best.scale)) continue;
                    final Cand k = new Cand();
                    k.scale = sc;
                    k.name = "single";
                    k.pics = new Pic[] {new Pic(0, st.room.x0 + (st.room.w() - SW * sc) / 2, st.room.y0, SW * sc,
                            c.mapRows * ROW * sc, 0, c.mapRows)};
                    k.room = st.room;
                    k.strip = st.name;
                    k.stripCols = st.cols;
                    k.buttons = shown;
                    k.stripRoom = st.name.equals("outside") ? outside : room;
                    best = k;
                }
            }
            if (best == null) return null;
            if (land) {
                final Pic p = best.pics[0];
                p.x += towardLeft ? best.room.x0 - p.x : best.room.x1 - (p.x + p.w);
            } else {
                // (upright: in the middle of the room's height too - between the game and the controls)
                final Pic p = best.pics[0];
                p.y = best.room.y0 + (best.room.h() - p.h) / 2;
            }
            final Result r = finish(best, dp, outerLeft, outside, c.lead < 0 ? 10 * dp : c.lead);
            if (r != null) r.max = true;
            return r;
        }
        // The swap (Tom, 2026-12-01: "The swap button is supposed to swap the map and the character display, letting
        // the user decide what's important and what is too small to read"): the layout chosen unswapped, the map's and
        // the party's places exchanged in it - the same arrangement, the same strip, each picture as large as its new
        // place lets it be; nothing judged legible or not. (Unswapped one picture with the tap: nothing to swap.)
        final Cand base = pick(rooms, outside, dp, c, outerLeft, edges, phoneLand, which, false, null);
        if (base == null) return null;
        Cand k = base;
        if (swap && !base.name.equals("single")) {
            final Cand sw = pick(rooms, outside, dp, c, outerLeft, edges, phoneLand, which, true, base);
            if (sw != null) k = sw;
        }
        // (sideways: against the game's side of the column)
        if (land && !k.name.equals("split")) {
            float lo = Float.MAX_VALUE, hi = -Float.MAX_VALUE;
            for (Pic p : k.pics) {
                lo = Math.min(lo, p.x);
                hi = Math.max(hi, p.x + p.w);
            }
            final float dx = towardLeft ? k.room.x0 - lo : k.room.x1 - hi;
            for (Pic p : k.pics) p.x += dx;
        }
        return finish(k, dp, outerLeft, outside, c.lead < 0 ? 10 * dp : c.lead);
    }

    /**
     * The layout: the largest arrangement of both pictures when they come out legible, else one. like: the swap's -
     * only the candidate of like's arrangement, strip and room (its pictures' places exchanged), whatever its size.
     */
    private static Cand pick(Room[] rooms, Room outside, float dp, Content c, boolean outerLeft, String[] edges,
                             boolean phoneLand, int which, boolean swap, Cand like) {
        final float g = 4 * dp;
        Cand both = null, one = null;
        for (Room room : rooms) {
            if (room == null || room.name.equals("over") || room.w() <= 0 || room.h() <= 0) continue;
            for (Strip s : strips(room, dp, outerLeft, edges, outside)) {
                if (s.room.w() <= 0 || s.room.h() <= 0) continue;
                for (Cand k : arrangements(s.room, c, g, swap)) {
                    k.strip = s.name;
                    k.stripCols = s.cols;
                    k.buttons = shown;
                    k.stripRoom = s.name.equals("outside") ? outside : room;
                    if (like != null && !(k.name.equals(like.name) && k.strip.equals(like.strip)
                            && k.room.name.equals(like.room.name))) continue;
                    if (both == null || k.scale > both.scale) both = k;
                }
            }
            // (one picture with the tap: its own, shorter strip)
            for (Strip s : strips(room, dp, outerLeft, edges, outside, shownSingle)) {
                if (s.room.w() <= 0 || s.room.h() <= 0) continue;
                final Cand k = single(s.room, c, which);
                if (k.scale <= 0) continue;
                k.strip = s.name;
                k.stripCols = s.cols;
                k.buttons = shownSingle;
                k.stripRoom = s.name.equals("outside") ? outside : room;
                if (one == null || k.scale > one.scale) one = k;
            }
        }
        // Two rooms - beside the pad and over it: each picture as large as its own room lets it be
        Room beside = find(rooms, "beside"), over = find(rooms, "over");
        if (beside != null && over != null && beside.w() > 0 && over.w() > 0) {
            for (Strip s : strips(over, dp, outerLeft, new String[] {"top", "bottom"}, null)) {
                if (s.room.w() <= 0 || s.room.h() <= 0 || s.cols > 1) continue;
                // (a tablet's two rooms as they were: the side strip there only at its full spacing)
                if (s.name.equals("side") && over.h() < stripLength(dp, shown)) continue;
                final Room a = swap ? s.room : beside, b = swap ? beside : s.room;
                final int ra = c.mapRows, rb = c.partyRows();
                final float sa = fit(a, ra), sb = fit(b, rb);
                if (Math.min(sa, sb) <= 0) continue;
                final float sc = (float) Math.sqrt(sa * sb);
                if (like != null && !(like.name.equals("split") && s.name.equals(like.strip))) continue;
                if (both == null || sc > both.scale) {
                    Cand k = new Cand();
                    k.scale = sc;
                    k.name = "split";
                    k.pics = new Pic[] {
                            new Pic(0, a.x0 + (a.w() - SW * sa) / 2, a.y0, SW * sa, ra * ROW * sa, 0, ra),
                            new Pic(1, b.x0 + (b.w() - SW * sb) / 2, b.y0, SW * sb, rb * ROW * sb, 0, rb)};
                    k.strip = s.name;
                    k.buttons = shown;
                    k.stripRoom = over;
                    k.room = over;
                    both = k;
                }
            }
        }
        if (like != null) return both;
        if (one == null) return null;
        final float legible = 0.8f * dp;       // (the 8-pixel letters ~7.7dp tall or more)
        boolean showBoth = false;
        if (both != null) {
            float min = Float.MAX_VALUE;
            for (Pic p : both.pics) min = Math.min(min, p.w / SW);
            showBoth = min >= legible && (!phoneLand || both.scale >= 0.8f * one.scale);
        }
        return showBoth ? both : one;
    }

    // ---- Candidates

    private static final class Strip {
        final String name;
        final Room room;        // the room the pictures have once the strip is placed
        final int cols;         // a strip down the side: its buttons in this many columns
        Strip(String name, Room room) { this(name, room, 1); }
        Strip(String name, Room room, int cols) {
            this.name = name;
            this.room = room;
            this.cols = cols;
        }
    }

    private static final class Cand {
        String name = "", strip = "";
        float scale;
        Pic[] pics;
        Room room;              // the pictures' room (after the strip)
        Room stripRoom;         // the room the strip stands in
        int stripCols = 1;
        int buttons = 5;        // how many the strip holds for this candidate
    }

    private static Room find(Room[] rooms, String name) {
        for (Room r : rooms)
            if (r != null && r.name.equals(name)) return r;
        return null;
    }

    private static float stripLength(float dp, int n) { return n * (26 + 12) * dp + 16 * dp; }

    // A strip down the side: the buttons 26dp round, 12dp apart - down to 6dp apart when that keeps them in one column
    static final float GAP = 12, GAP_MIN = 6;
    private static float lead0 = -1;        // (the first button's lead, px: choose() sets it)
    /** The gap (dp) that fits n buttons in one column down the room's side; under GAP_MIN: they don't fit. */
    private static float sideGap(Room room, float dp, int n) {
        if (n <= 1) return GAP;
        final float free = room.h() - (lead0 < 0 ? 10 * dp : lead0) - n * 26 * dp - 4 * dp;
        return Math.min(GAP, free / ((n - 1) * dp));
    }

    private static java.util.List<Strip> strips(Room room, float dp, boolean outerLeft, String[] edges, Room outside) {
        return strips(room, dp, outerLeft, edges, outside, shown);
    }

    private static java.util.List<Strip> strips(Room room, float dp, boolean outerLeft, String[] edges, Room outside,
                                                int shown) {
        final java.util.List<Strip> out = new java.util.ArrayList<>();
        final float sw = 36 * dp;
        if (sideGap(room, dp, shown) >= GAP_MIN) {
            out.add(new Strip("side", outerLeft ? new Room(room.name, room.x0 + sw, room.y0, room.x1, room.y1)
                    : new Room(room.name, room.x0, room.y0, room.x1 - sw, room.y1)));
        } else {
            // A room too low for the buttons in one column down the side (a phone sideways once the strip has six or
            // more - Tom, 2026-12-07, the Pixel 10a: the strip went across the top and took the map's height): the
            // side still, in as many columns as it takes - the largest pictures decide between it and an edge
            final int per = sidePer(room, dp);
            if (per >= 2 && shown > 0) {
                final int cols = (shown + per - 1) / per;
                out.add(new Strip("side", outerLeft ? new Room(room.name, room.x0 + cols * sw, room.y0, room.x1, room.y1)
                        : new Room(room.name, room.x0, room.y0, room.x1 - cols * sw, room.y1), cols));
            }
        }
        if (room.w() >= stripLength(dp, shown)) {
            for (String e : edges) {
                if (e.equals("top")) out.add(new Strip("top", new Room(room.name, room.x0, room.y0 + sw, room.x1, room.y1)));
                if (e.equals("bottom")) out.add(new Strip("bottom", new Room(room.name, room.x0, room.y0, room.x1, room.y1 - sw)));
            }
        }
        if (outside != null && outside.h() >= 40 * dp && outside.w() >= stripLength(dp, shown))
            out.add(new Strip("outside", room));
        return out;
    }

    /** How many buttons one column down the room's side holds. */
    private static int sidePer(Room room, float dp) { return (int) ((room.h() - 16 * dp) / ((26 + 12) * dp)); }

    private static float fit(Room r, int rows) { return Math.min(r.w() / SW, r.h() / (rows * ROW)); }

    /** Both pictures in one room: stacked or side by side, the party in one column or two. */
    private static java.util.List<Cand> arrangements(Room room, Content c, float g, boolean swap) {
        final java.util.List<Cand> out = new java.util.ArrayList<>();
        final int n = c.members, pitch = c.pitch;
        for (int k = 1; k <= 2; ++k) {
            if (k == 2 && n < 4) continue;
            final int m = k == 2 ? (n + 1) / 2 : n;
            final int prMax = k == 2 ? 1 + m * pitch : c.partyRows();
            for (int stacked = 0; stacked <= 1; ++stacked) {
                // The block: the map (208 x mapRows) and k party columns (208 x prMax each), g apart
                final float unitW = stacked == 1 ? SW * k : SW * (1 + k);
                final float gapW = stacked == 1 ? (k - 1) * g : k * g;
                final float unitH = stacked == 1 ? (c.mapRows + prMax) * ROW : Math.max(c.mapRows, prMax) * ROW;
                final float gapH = stacked == 1 ? g : 0;
                final float s = Math.min((room.w() - gapW) / unitW, (room.h() - gapH) / unitH);
                if (s <= 0) continue;
                final float pw = SW * s, blockW = unitW * s + gapW;
                final float x = room.x0 + (room.w() - blockW) / 2;
                final java.util.List<Pic> ps = new java.util.ArrayList<>();
                final float mapH = c.mapRows * ROW * s;
                // (swapped: the party first - on top, or at the left)
                final boolean partyFirst = swap;
                if (stacked == 1) {
                    final float partyH = prMax * ROW * s;
                    final float my = partyFirst ? room.y0 + partyH + g : room.y0;
                    final float py = partyFirst ? room.y0 : room.y0 + mapH + g;
                    ps.add(new Pic(0, x, my, pw, mapH, 0, c.mapRows));
                    addParty(ps, k, n, m, pitch, c, x, py, pw, s, g);
                } else {
                    final float mx = partyFirst ? x + k * (pw + g) : x;
                    final float px = partyFirst ? x : x + pw + g;
                    ps.add(new Pic(0, mx, room.y0, pw, mapH, 0, c.mapRows));
                    addParty(ps, k, n, m, pitch, c, px, room.y0, pw, s, g);
                }
                final Cand cand = new Cand();
                cand.scale = s;
                cand.name = (stacked == 1 ? "stacked" : "side") + (k == 2 ? "-2col" : "");
                cand.pics = ps.toArray(new Pic[0]);
                cand.room = room;
                out.add(cand);
            }
        }
        return out;
    }

    private static void addParty(java.util.List<Pic> ps, int k, int n, int m, int pitch, Content c, float x, float y,
                                 float pw, float s, float g) {
        if (k == 1) {
            ps.add(new Pic(1, x, y, pw, c.partyRows() * ROW * s, 0, c.partyRows()));
            return;
        }
        // (two columns: the first m members, then the rest - each column's rows from the picture)
        final int r0 = 1 + m * pitch;
        ps.add(new Pic(1, x, y, pw, r0 * ROW * s, 0, r0));
        final int r1 = (n - m) * pitch;
        if (r1 > 0) ps.add(new Pic(1, x + pw + g, y, pw, r1 * ROW * s, r0, r1));
    }

    /** One picture, the tap switching it: as large as the room lets the taller of the two be. */
    private static Cand single(Room room, Content c, int which) {
        final int rows = Math.max(c.mapRows, c.partyRows());
        final float s = fit(room, rows);
        final Cand k = new Cand();
        k.scale = s;
        k.name = "single";
        // (the choice between layouts by the taller of the two, so a tap never changes the layout; the picture shown as
        // large as its own rows let it be - the map isn't held to the party's height: Tom, 2026-12-07)
        final int own = which == 1 ? c.partyRows() : c.mapRows;
        final float so = fit(room, own);
        k.pics = new Pic[] {new Pic(which == 1 ? 1 : 0, room.x0 + (room.w() - SW * so) / 2, room.y0, SW * so,
                own * ROW * so, 0, own)};
        k.room = room;
        return k;
    }

    // ---- The strip's buttons, the tap's words, the box

    private static Result finish(Cand k, float dp, boolean outerLeft, Room outside, float lead) {
        final Result r = new Result();
        r.arrangement = k.name;
        r.strip = k.strip;
        r.single = k.name.equals("single");
        r.pics = k.pics;
        r.scale = k.scale;
        final Room room = k.stripRoom;
        float gap = GAP;
        if (k.strip.equals("side") && k.stripCols == 1) gap = Math.max(GAP_MIN, Math.min(GAP, sideGap(room, dp, k.buttons)));
        final float rr = 13 * dp, step = 2 * rr + gap * dp;
        float picBottom = -Float.MAX_VALUE, picTop = Float.MAX_VALUE;
        for (Pic p : k.pics) {
            picBottom = Math.max(picBottom, p.y + p.h);
            picTop = Math.min(picTop, p.y);
        }
        // (the buttons from the strip's outer end inward: the pin first)
        if (k.strip.equals("side")) {
            r.stripVertical = true;
            final float cx = outerLeft ? room.x0 + 18 * dp : room.x1 - 18 * dp;
            // (several columns: the first at the screen's edge, the next inward; each filled from the top)
            final int per = k.stripCols > 1 ? Math.max(2, (k.buttons + k.stripCols - 1) / k.stripCols) : NB;
            for (int i = 0; i < NB; ++i) {
                final int col = i / per, row = i % per;
                r.bx[i] = cx + (outerLeft ? 1 : -1) * col * 36 * dp;
                r.by[i] = room.y0 + (col == 0 ? lead : 10 * dp) + rr + row * step;
            }
            r.stripCols = k.stripCols;
        } else {
            final float cy;
            if (k.strip.equals("outside")) cy = outside.y0 + outside.h() / 2;
            else if (k.strip.equals("top")) cy = room.y0 + 18 * dp;
            else cy = Math.min(room.y1 - 18 * dp, picBottom + 6 * dp + 18 * dp);       // (right under the pictures)
            final Room along = k.strip.equals("outside") ? outside : room;
            for (int i = 0; i < NB; ++i) {
                r.bx[i] = outerLeft ? along.x0 + 18 * dp + i * step : along.x1 - 18 * dp - i * step;
                r.by[i] = cy;
            }
        }
        r.stepX = r.stripVertical ? 0 : r.bx[1] - r.bx[0];
        r.stepY = r.stripVertical ? step : 0;
        // The box: the pictures and the strip
        float x0 = Float.MAX_VALUE, y0 = Float.MAX_VALUE, x1 = -Float.MAX_VALUE, y1 = -Float.MAX_VALUE;
        for (Pic p : k.pics) {
            x0 = Math.min(x0, p.x);
            y0 = Math.min(y0, p.y);
            x1 = Math.max(x1, p.x + p.w);
            y1 = Math.max(y1, p.y + p.h);
        }
        for (int i = 0; i < k.buttons; ++i) {
            x0 = Math.min(x0, r.bx[i] - rr - 6 * dp);
            y0 = Math.min(y0, r.by[i] - rr - 6 * dp);
            x1 = Math.max(x1, r.bx[i] + rr + 6 * dp);
            y1 = Math.max(y1, r.by[i] + rr + 6 * dp);
        }
        r.x0 = x0;
        r.y0 = y0;
        r.x1 = x1;
        r.y1 = y1;
        return r;
    }
}
