/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Copyright (c) 2026 Breno Xavier
 */

package dev.xavier.stein.nametags;

import dev.xavier.stein.loader.api.draw.NameLabelStyle;
import dev.xavier.stein.loader.api.helpers.Colors;

/**
 * Nametags' settings, {@code config/steinnametags.json}. The field names are the file's keys: they
 * never change (a new option is a new field). The defaults are close to the game's own look, with a
 * few changes the owner chose: your own name shown in third person, 1 px rounded corners and a 1 px
 * margin around the text. A changed default reaches only new files: a value already saved stays.
 */
final class NametagsConfig {

    /** The game's label background, 25% black. */
    static final int VANILLA_OPACITY = 25;

    /** One label pixel in blocks (the game's label scale): the height slider's unit. */
    static final float PIXEL_BLOCKS = 0.02666667F;

    static final int MAX_OFFSET = 20;

    /** The roundest corners offered, in label pixels. */
    static final int MAX_CORNER = 3;

    /** The widest margin around the text offered, in label pixels. */
    static final int MAX_MARGIN = 1;

    /** The whole mod: off, the labels are the game's. */
    boolean enabled = true;

    /** A background behind the text. */
    boolean background = true;

    /** The background's color: a game color code (0-9, a-f), black as the game. */
    String backgroundColor = "0";

    /** The background's opacity in percent. */
    int backgroundOpacity = VANILLA_OPACITY;

    /** Rounded corners, radius in label pixels (0 = square, up to {@link #MAX_CORNER}). */
    int cornerRadius = 1;

    /** Room at the text's sides, in label pixels (up to {@link #MAX_MARGIN}). */
    int paddingX = 1;

    /** Room above and below the text, in label pixels (up to {@link #MAX_MARGIN}). */
    int paddingY = 1;

    /** The game's drop shadow under the text. */
    boolean textShadow = false;

    /**
     * The text's color where no formatting code gives one: a game color code, white as the game.
     */
    String textColor = "f";

    /** Leaves the formatting codes out: the whole name in {@link #textColor} (ranks ignored). */
    boolean overrideTextColor = false;

    /** The label's size in percent of the game's. */
    int scale = 100;

    /** Height above the game's, in label pixels (negative goes down). */
    int heightOffset = 0;

    /** Your own name above your head in third person (on: the owner's choice, not the game's). */
    boolean showOwn = true;

    /** Leaves out the text the scoreboard team puts before the name (a rank, a clan tag). */
    boolean removePrefix = false;

    /** Leaves out the text the scoreboard team puts after the name. */
    boolean removeSuffix = false;

    /** Leaves out symbols and icons (stars, swords, emoji), keeping letters, numbers and spaces. */
    boolean removeSymbols = false;

    /** Does the label's text change (not only its look)? */
    boolean changesText() {
        return removePrefix || removeSuffix || removeSymbols;
    }

    /** Repairs what a hand-edited file may leave. */
    void normalize() {
        if (!validCode(backgroundColor)) {
            backgroundColor = "0";
        }
        if (!validCode(textColor)) {
            textColor = "f";
        }
        backgroundOpacity = clamp(backgroundOpacity, 0, 100);
        // the limits went down (corners 6 -> 3, margins 8 -> 1): an older file's value comes down
        cornerRadius = clamp(cornerRadius, 0, MAX_CORNER);
        paddingX = clamp(paddingX, 0, MAX_MARGIN);
        paddingY = clamp(paddingY, 0, MAX_MARGIN);
        scale = clamp(scale, 50, 200);
        heightOffset = clamp(heightOffset, -MAX_OFFSET, MAX_OFFSET);
    }

    private static boolean validCode(String code) {
        return code != null
                && code.length() == 1
                && Colors.CODES.indexOf(Character.toLowerCase(code.charAt(0))) >= 0;
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    /** The label look these settings ask for. */
    NameLabelStyle style() {
        int alpha = (int) (backgroundOpacity / 100F * 255F);
        int bg = alpha << 24 | Colors.rgb(backgroundColor) & 0xFFFFFF;
        return NameLabelStyle.VANILLA
                .withBackground(background, bg)
                .withCornerRadius(cornerRadius)
                .withPadding(paddingX, paddingY)
                .withShadow(textShadow)
                .withTextColor(Colors.rgb(textColor), overrideTextColor)
                .withScale(scale / 100F)
                .withHeightOffset(heightOffset * PIXEL_BLOCKS);
    }
}
