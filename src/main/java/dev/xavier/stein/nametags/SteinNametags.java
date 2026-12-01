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

/**
 * Nametags: the look of the names above heads, through the Loader's {@link NameLabelDecor}.
 *
 * <p>The mod only turns its settings into a label style; the Stein renderer draws the labels
 * (Vulkan and OpenGL, with the same caches as the game's look), and who gets a label is still the
 * game's rule (plus the player's own label in third person, {@code mixin.OwnLabelMixin}). The style
 * is built when the game starts and on every change of an option, never per frame or per tick: the
 * provider hands the same object to every label.
 */
public final class SteinNametags implements SteinMod {

    static final String MOD_ID = "steinnametags";

    private final ModContext ctx = ModContext.of(this);

    private ModConfig<NametagsConfig> config;

    /** A server turned the mod off: the labels are the game's until it is back. */
    private boolean suspended;

    /** The style every label gets while the mod is on (read once per label per frame). */
    private static volatile NameLabelStyle style = NameLabelStyle.VANILLA;

    /** Whether the player's own label shows in third person (read by {@code OwnLabelMixin}). */
    public static volatile boolean showOwn;

    /** The label provider while the mod is on, or null (the game's look, nothing asked). */
    private Registration decor;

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
        boolean on = c.enabled && !suspended;
        if (on) {
            style = c.style();
            if (decor == null) {
                decor = NameLabelDecor.register((entity, out) -> out.style(style));
            }
        } else if (decor != null) {
            decor.remove();
            decor = null;
        }
        showOwn = on && c.showOwn;
    }

    @Override
    public void onSuspend() {
        suspended = true;
        apply();
    }

    @Override
    public void onResume() {
        suspended = false;
        apply();
    }

    @Override
    public void onPage(Page page) {
        NametagsPage.build(this, page);
    }
}
