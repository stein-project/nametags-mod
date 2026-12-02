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

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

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
        BooleanSupplier on = () -> c.enabled;
        page.icon("users");

        page.section(Lang.tr("steinnametags.section.general"));
        page.option(toggle(mod, "steinnametags.enabled", () -> c.enabled, v -> c.enabled = v));
        page.option(
                toggle(mod, "steinnametags.showOwn", () -> c.showOwn, v -> c.showOwn = v)
                        .visibleWhen(on));
        // with everything below hidden, the page still ends with its restore
        page.option(Option.restore(() -> restore(mod)).visibleWhen(() -> !c.enabled));

        background(mod, c, page, on);
        text(mod, c, page, on);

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
                                v -> Math.round(v) + "%")
                        .visibleWhen(on));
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
                                v -> (v > 0 ? "+" : "") + Math.round(v))
                        .visibleWhen(on));
        page.option(Option.restore(() -> restore(mod)).visibleWhen(on));
    }

    /** Every option back to its default (the defaults of a new file). */
    private static void restore(SteinNametags mod) {
        NametagsConfig c = mod.config();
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
        c.removePrefix = d.removePrefix;
        c.removeSuffix = d.removeSuffix;
        c.removeSymbols = d.removeSymbols;
        mod.save();
    }

    private static Option toggle(
            SteinNametags mod, String key, BooleanSupplier get, Consumer<Boolean> set) {
        return Option.toggle(
                Lang.tr(key),
                get,
                v -> {
                    set.accept(v);
                    mod.save();
                });
    }

    private static void background(
            SteinNametags mod, NametagsConfig c, Page page, BooleanSupplier on) {
        BooleanSupplier shown = () -> c.enabled && c.background;
        page.section(Lang.tr("steinnametags.section.background"));
        page.option(
                toggle(mod, "steinnametags.background", () -> c.background, v -> c.background = v)
                        .visibleWhen(on));
        page.option(
                Option.color(
                                INDENT + Lang.tr("steinnametags.backgroundColor"),
                                () -> c.backgroundColor,
                                v -> {
                                    c.backgroundColor = v;
                                    mod.save();
                                })
                        .visibleWhen(shown));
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
                                v -> Math.round(v) + "%")
                        .visibleWhen(shown));
        page.option(
                Option.slider(
                                INDENT + Lang.tr("steinnametags.cornerRadius"),
                                0,
                                NametagsConfig.MAX_CORNER,
                                1,
                                () -> c.cornerRadius,
                                v -> {
                                    c.cornerRadius = (int) Math.round(v);
                                    mod.save();
                                },
                                NametagsPage::pixels)
                        .visibleWhen(shown));
        // one margin all around (both saved keys): at most 1 px, so a switch
        page.option(
                toggle(
                                mod,
                                "steinnametags.margin",
                                () -> c.paddingX > 0 || c.paddingY > 0,
                                v -> {
                                    c.paddingX = v ? NametagsConfig.MAX_MARGIN : 0;
                                    c.paddingY = c.paddingX;
                                })
                        .describe(Lang.tr("steinnametags.margin.about"))
                        .visibleWhen(shown));
    }

    private static void text(SteinNametags mod, NametagsConfig c, Page page, BooleanSupplier on) {
        page.section(Lang.tr("steinnametags.section.text"));
        page.option(
                toggle(mod, "steinnametags.textShadow", () -> c.textShadow, v -> c.textShadow = v)
                        .visibleWhen(on));
        page.option(
                Option.color(
                                Lang.tr("steinnametags.textColor"),
                                () -> c.textColor,
                                v -> {
                                    c.textColor = v;
                                    mod.save();
                                })
                        .visibleWhen(on));
        page.option(
                Option.toggle(
                                INDENT + Lang.tr("steinnametags.overrideTextColor"),
                                () -> c.overrideTextColor,
                                v -> {
                                    c.overrideTextColor = v;
                                    mod.save();
                                })
                        .visibleWhen(on));
        page.option(
                toggle(
                                mod,
                                "steinnametags.removePrefix",
                                () -> c.removePrefix,
                                v -> c.removePrefix = v)
                        .describe(Lang.tr("steinnametags.removePrefix.about"))
                        .visibleWhen(on));
        page.option(
                toggle(
                                mod,
                                "steinnametags.removeSuffix",
                                () -> c.removeSuffix,
                                v -> c.removeSuffix = v)
                        .visibleWhen(on));
        page.option(
                toggle(
                                mod,
                                "steinnametags.removeSymbols",
                                () -> c.removeSymbols,
                                v -> c.removeSymbols = v)
                        .describe(Lang.tr("steinnametags.removeSymbols.about"))
                        .visibleWhen(on));
    }

    private static String pixels(double v) {
        return Lang.tr("steinnametags.pixels", Math.round(v));
    }
}
