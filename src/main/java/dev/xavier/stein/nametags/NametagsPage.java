/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Copyright (c) 2026 Breno Xavier
 */

package dev.xavier.stein.nametags;

import dev.xavier.stein.loader.api.Lang;
import dev.xavier.stein.loader.api.Option;
import dev.xavier.stein.loader.api.Page;
import dev.xavier.stein.loader.api.draw.NameLabelStyle;

/**
 * Nametags' page in the Panel: the background, the text, the size and height, and your own name.
 * Each change applies at once (the labels in the world behind the Panel show it).
 */
final class NametagsPage {

    /** Sub-options are indented under their option. */
    private static final String INDENT = "  ";

    private NametagsPage() {}

    /** Builds the page; the Panel calls it every time it opens. */
    static void build(SteinNametags mod, Page page) {
        NametagsConfig c = mod.config();
        page.icon("users");

        page.section(Lang.tr("steinnametags.section.general"));
        page.option(
                Option.toggle(
                        Lang.tr("steinnametags.enabled"),
                        () -> c.enabled,
                        v -> {
                            c.enabled = v;
                            mod.save();
                        }));
        page.option(
                Option.toggle(
                        Lang.tr("steinnametags.showOwn"),
                        () -> c.showOwn,
                        v -> {
                            c.showOwn = v;
                            mod.save();
                        }));

        background(mod, c, page);
        text(mod, c, page);

        page.section(Lang.tr("steinnametags.section.size"));
        page.option(
                Option.slider(
                        Lang.tr("steinnametags.scale"),
                        50,
                        200,
                        5,
                        () -> c.scale,
                        v -> {
                            c.scale = (int) Math.round(v);
                            mod.save();
                        },
                        v -> Math.round(v) + "%"));
        page.option(
                Option.slider(
                        Lang.tr("steinnametags.heightOffset"),
                        -NametagsConfig.MAX_OFFSET,
                        NametagsConfig.MAX_OFFSET,
                        1,
                        () -> c.heightOffset,
                        v -> {
                            c.heightOffset = (int) Math.round(v);
                            mod.save();
                        },
                        v -> (v > 0 ? "+" : "") + Math.round(v)));

        page.restore(
                () -> {
                    NametagsConfig d = new NametagsConfig();
                    c.enabled = d.enabled;
                    c.background = d.background;
                    c.backgroundColor = d.backgroundColor;
                    c.backgroundOpacity = d.backgroundOpacity;
                    c.cornerRadius = d.cornerRadius;
                    c.paddingX = d.paddingX;
                    c.paddingY = d.paddingY;
                    c.textShadow = d.textShadow;
                    c.textColor = d.textColor;
                    c.overrideTextColor = d.overrideTextColor;
                    c.scale = d.scale;
                    c.heightOffset = d.heightOffset;
                    c.showOwn = d.showOwn;
                    mod.save();
                });
    }

    private static void background(SteinNametags mod, NametagsConfig c, Page page) {
        page.section(Lang.tr("steinnametags.section.background"));
        page.option(
                Option.toggle(
                        Lang.tr("steinnametags.background"),
                        () -> c.background,
                        v -> {
                            c.background = v;
                            mod.save();
                        }));
        page.option(
                Option.color(
                        INDENT + Lang.tr("steinnametags.backgroundColor"),
                        () -> c.backgroundColor,
                        v -> {
                            c.backgroundColor = v;
                            mod.save();
                        }));
        page.option(
                Option.slider(
                        INDENT + Lang.tr("steinnametags.backgroundOpacity"),
                        0,
                        100,
                        1,
                        () -> c.backgroundOpacity,
                        v -> {
                            c.backgroundOpacity = (int) Math.round(v);
                            mod.save();
                        },
                        v -> Math.round(v) + "%"));
        page.option(
                Option.slider(
                        INDENT + Lang.tr("steinnametags.cornerRadius"),
                        0,
                        NameLabelStyle.MAX_CORNER_RADIUS,
                        1,
                        () -> c.cornerRadius,
                        v -> {
                            c.cornerRadius = (int) Math.round(v);
                            mod.save();
                        },
                        NametagsPage::pixels));
        page.option(
                Option.slider(
                        INDENT + Lang.tr("steinnametags.paddingX"),
                        0,
                        NameLabelStyle.MAX_PADDING,
                        1,
                        () -> c.paddingX,
                        v -> {
                            c.paddingX = (int) Math.round(v);
                            mod.save();
                        },
                        NametagsPage::pixels));
        page.option(
                Option.slider(
                        INDENT + Lang.tr("steinnametags.paddingY"),
                        0,
                        NameLabelStyle.MAX_PADDING,
                        1,
                        () -> c.paddingY,
                        v -> {
                            c.paddingY = (int) Math.round(v);
                            mod.save();
                        },
                        NametagsPage::pixels));
    }

    private static void text(SteinNametags mod, NametagsConfig c, Page page) {
        page.section(Lang.tr("steinnametags.section.text"));
        page.option(
                Option.toggle(
                        Lang.tr("steinnametags.textShadow"),
                        () -> c.textShadow,
                        v -> {
                            c.textShadow = v;
                            mod.save();
                        }));
        page.option(
                Option.color(
                        Lang.tr("steinnametags.textColor"),
                        () -> c.textColor,
                        v -> {
                            c.textColor = v;
                            mod.save();
                        }));
        page.option(
                Option.toggle(
                        INDENT + Lang.tr("steinnametags.overrideTextColor"),
                        () -> c.overrideTextColor,
                        v -> {
                            c.overrideTextColor = v;
                            mod.save();
                        }));
    }

    private static String pixels(double v) {
        return Lang.tr("steinnametags.pixels", Math.round(v));
    }
}
