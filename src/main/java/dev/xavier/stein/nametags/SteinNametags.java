/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Copyright (c) 2026 Breno Xavier
 */

package dev.xavier.stein.nametags;

import dev.xavier.stein.loader.api.ModConfig;
import dev.xavier.stein.loader.api.ModContext;
import dev.xavier.stein.loader.api.Page;
import dev.xavier.stein.loader.api.SteinMod;
import dev.xavier.stein.loader.api.draw.NameLabelDecor;
import dev.xavier.stein.loader.api.draw.NameLabelStyle;
import dev.xavier.stein.loader.api.draw.Registration;
import dev.xavier.stein.loader.api.event.Events;
import dev.xavier.stein.loader.api.event.GameStarted;
import dev.xavier.stein.loader.api.event.NameLabelText;
import dev.xavier.stein.loader.api.event.Subscription;

/**
 * Nametags: the look of the names above heads, through the Loader's {@link NameLabelDecor}.
 *
 * <p>The mod only turns its settings into a label style; the Stein renderer draws the labels
 * (Vulkan and OpenGL, with the same caches as the game's look); the text loses the team's prefix,
 * suffix or symbols only when asked ({@link LabelText}). Who gets a label is still the game's rule
 * (plus the player's own label in third person, {@code mixin.OwnLabelMixin}). The style is built
 * when the game starts and on every change of an option, never per frame or per tick: the provider
 * hands the same object to every label.
 */
public final class SteinNametags implements SteinMod {

    public static final String MOD_ID = "steinnametags";

    private final ModContext ctx = ModContext.of(this);

    private ModConfig<NametagsConfig> config;

    /** The style every label gets while the mod is on (read once per label per frame). */
    private static volatile NameLabelStyle style = NameLabelStyle.VANILLA;

    /**
     * Whether the player's own label shows in third person (read by {@code OwnLabelMixin}, which
     * also asks whether the mod is on: a mixin does not stop with the mod).
     */
    public static volatile boolean showOwn;

    /**
     * The label provider while the option is on, or null (the game's look, nothing asked). While a
     * server or the player has the mod off, the Loader stops it by itself.
     */
    private Registration decor;

    /** The label text changes (prefix, suffix, symbols), and their listener while one is on. */
    private final LabelText text = new LabelText();

    private Subscription textListener;

    NametagsConfig config() {
        return config.get();
    }

    /** Saves the settings and applies them to the labels. */
    void save() {
        config().normalize();
        config.save();
        apply();
    }

    public SteinNametags() {
        Events.on(GameStarted.class, e -> start());
    }

    private void start() {
        config = ctx.config(NametagsConfig.class);
        config().normalize();
        apply();
    }

    /** The settings onto the labels; the game's look when off. */
    private void apply() {
        NametagsConfig c = config();
        boolean on = c.enabled;
        if (on) {
            style = c.style();
            if (decor == null) {
                decor = NameLabelDecor.register((entity, out) -> out.style(style));
            }
        } else if (decor != null) {
            decor.remove();
            decor = null;
        }
        text.set(c);
        boolean changes = on && c.changesText();
        if (changes && textListener == null) {
            textListener = Events.on(NameLabelText.class, text::apply);
        } else if (!changes && textListener != null) {
            textListener.remove(); // no listener: the labels cost nothing extra
            textListener = null;
        }
        showOwn = on && c.showOwn;
    }

    @Override
    public void onPage(Page page) {
        NametagsPage.build(this, page);
    }
}
