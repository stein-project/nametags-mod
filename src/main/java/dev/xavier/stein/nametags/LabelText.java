/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Copyright (c) 2026 Breno Xavier
 */

package dev.xavier.stein.nametags;

import dev.xavier.stein.loader.api.event.NameLabelText;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

import java.util.HashMap;
import java.util.Objects;

/**
 * The label's text without the team's prefix or suffix and without symbols, as the options ask.
 *
 * <p>The game builds a player's label as the team's prefix, the nick and the team's suffix. The
 * prefix's last colors stay in front of the nick, so a rank that colors the name keeps coloring it.
 * Runs for every label every frame: each text is worked out once and the same component is handed
 * back while it does not change (the label's text cache keys on it).
 */
final class LabelText {

    /** Texts remembered; past this the memory starts over (names come and go on big servers). */
    private static final int KEEP = 512;

    /** Marks a text that needs no change. */
    private static final IChatComponent NONE = new ChatComponentText("");

    /** A text worked out: for which team prefix and suffix (null: no team), and the result. */
    private static final class Done {
        final String before;
        final String after;
        final IChatComponent out;

        Done(String before, String after, IChatComponent out) {
            this.before = before;
            this.after = after;
            this.out = out;
        }
    }

    private final HashMap<String, Done> done = new HashMap<>();

    private boolean prefix;
    private boolean suffix;
    private boolean symbols;

    /** The options changed: what was worked out before no longer holds. */
    void set(NametagsConfig c) {
        prefix = c.removePrefix;
        suffix = c.removeSuffix;
        symbols = c.removeSymbols;
        done.clear();
    }

    /** The listener of {@link NameLabelText}. */
    void apply(NameLabelText e) {
        IChatComponent name = e.name();
        if (name == null
                || name.getClass() != ChatComponentText.class
                || !name.getSiblings().isEmpty()) {
            return; // a label built from parts (another mod's): left as it is
        }
        String text = name.getUnformattedTextForChat();
        if (text == null || text.isEmpty()) {
            return;
        }
        // the same text on an armor stand and on a ranked player differs: the team is in the key
        ScorePlayerTeam team =
                (prefix || suffix)
                                && e.entity() instanceof EntityPlayer p
                                && p.getTeam() instanceof ScorePlayerTeam t
                        ? t
                        : null;
        String before = team == null ? null : team.getColorPrefix();
        String after = team == null ? null : team.getColorSuffix();
        Done d = done.get(text);
        if (d == null || !Objects.equals(d.before, before) || !Objects.equals(d.after, after)) {
            String changed = change(text, before, after);
            IChatComponent out = changed.equals(text) ? NONE : new ChatComponentText(changed);
            if (done.size() >= KEEP) {
                done.clear();
            }
            // the game's own component is new every frame: only a changed one is kept
            d = new Done(before, after, out);
            done.put(text, d);
        }
        if (d.out != NONE) {
            e.name(d.out);
        }
    }

    private String change(String text, String before, String after) {
        if (prefix && before != null && !before.isEmpty() && text.startsWith(before)) {
            // the colors the prefix leaves on still color the nick
            text = FontRenderer.getFormatFromString(before) + text.substring(before.length());
        }
        if (suffix && after != null && !after.isEmpty() && text.endsWith(after)) {
            text = text.substring(0, text.length() - after.length());
        }
        return symbols ? Symbols.strip(text) : text;
    }
}
