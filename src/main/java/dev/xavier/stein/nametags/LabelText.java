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
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

import java.util.HashMap;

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

    private final HashMap<String, IChatComponent> done = new HashMap<>();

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
        IChatComponent out = done.get(text);
        if (out == null) {
            String changed = change(e.entity(), text);
            out = changed.equals(text) ? name : new ChatComponentText(changed);
            if (done.size() >= KEEP) {
                done.clear();
            }
            // the game's own component is new every frame: only a changed one is kept
            done.put(text, out == name ? NONE : out);
        }
        if (out != NONE) {
            e.name(out);
        }
    }

    private String change(Entity entity, String text) {
        Team team = entity instanceof EntityPlayer p ? p.getTeam() : null;
        if (team instanceof ScorePlayerTeam t) {
            String before = t.getColorPrefix();
            if (prefix && !before.isEmpty() && text.startsWith(before)) {
                // the colors the prefix leaves on still color the nick
                text = FontRenderer.getFormatFromString(before) + text.substring(before.length());
            }
            String after = t.getColorSuffix();
            if (suffix && !after.isEmpty() && text.endsWith(after)) {
                text = text.substring(0, text.length() - after.length());
            }
        }
        return symbols ? Symbols.strip(text) : text;
    }
}
