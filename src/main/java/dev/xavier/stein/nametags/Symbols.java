/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Copyright (c) 2026 Breno Xavier
 */

package dev.xavier.stein.nametags;

/**
 * Takes the symbols servers put around names (stars, swords, hearts, emoji, box drawing) out of a
 * text, keeping its formatting codes.
 *
 * <p>What stays: letters and numbers of any language (accents included), the keyboard's own
 * punctuation (ASCII: brackets, dots, dashes, underscores) and spaces. Everything else is a symbol.
 * A symbol between two words becomes a space, so words never glue together, and repeated spaces
 * become one; spaces at the ends go away. A text that would come out empty is kept as it was.
 */
final class Symbols {

    private static final char CODE = '\u00a7';

    private Symbols() {}

    /** Punctuation that closes what is before it: no space goes before it. */
    private static boolean closing(int cp) {
        return cp == ':' || cp == ';' || cp == ',' || cp == '.' || cp == '!' || cp == '?'
                || cp == ')' || cp == ']' || cp == '}';
    }

    /** Is this character kept? */
    static boolean kept(int cp) {
        if (cp > ' ' && cp < 0x7F) {
            return true; // the keyboard's letters, digits and punctuation
        }
        if (Character.isLetterOrDigit(cp)) {
            return true;
        }
        int type = Character.getType(cp);
        return type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK;
    }

    /**
     * The text without its symbols.
     *
     * @param text a text with the game's formatting codes
     * @return the same object when nothing changed
     */
    static String strip(String text) {
        if (clean(text)) {
            return text;
        }
        StringBuilder out = new StringBuilder(text.length());
        boolean any = false; // a kept character was written
        boolean gap = false; // a space (or a symbol) is pending before the next kept character
        for (int i = 0; i < text.length(); ) {
            char ch = text.charAt(i);
            if (ch == CODE && i + 1 < text.length()) {
                out.append(ch).append(text.charAt(i + 1));
                i += 2;
                continue;
            }
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            if (kept(cp)) {
                if (gap && any && !closing(cp)) {
                    out.append(' '); // "Bob ⚔: hi" -> "Bob: hi", not "Bob : hi"
                }
                out.appendCodePoint(cp);
                any = true;
                gap = false;
            } else {
                gap = true;
            }
        }
        return any ? out.toString() : text;
    }

    /** Nothing to change: no symbol and no space to collapse or trim. */
    private static boolean clean(String text) {
        boolean space = true; // at the start, a space would be trimmed
        for (int i = 0; i < text.length(); ) {
            char ch = text.charAt(i);
            if (ch == CODE && i + 1 < text.length()) {
                i += 2;
                continue;
            }
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            if (cp == ' ') {
                if (space) {
                    return false;
                }
                space = true;
            } else if (kept(cp)) {
                space = false;
            } else {
                return false;
            }
        }
        return !space || text.isEmpty();
    }
}
