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
import dev.xavier.stein.loader.api.NameLabels;
import dev.xavier.stein.loader.api.Page;
import dev.xavier.stein.loader.api.SteinMod;

/**
 * Nametags: the look of the names above heads, through the Loader's {@link NameLabels}.
 *
 * <p>The mod only turns its settings into a label style; the Stein renderer draws the labels
 * (Vulkan and OpenGL, with the same caches as the game's look), and who gets a label is still the
 * game's rule. The style is set when the game starts and on every change of an option, never per
 * frame or per tick.
 */
public final class SteinNametags implements SteinMod {

    static final String MOD_ID = "steinnametags";

    private final ModContext ctx = ModContext.of(this);

    private ModConfig<NametagsConfig> config;

    /** A server turned the mod off: the labels are the game's until it is back. */
    private boolean suspended;

    NametagsConfig config() {
        return config.get();
    }

    /** Saves the settings and applies them to the labels. */
    void save() {
        config().normalize();
        config.save();
        apply();
    }

    @Override
    public void afterStartGame() {
        config = ctx.config(NametagsConfig.class);
        config().normalize();
        apply();
    }

    /** The settings onto the labels; the game's look when off. */
    private void apply() {
        NametagsConfig c = config();
        boolean on = c.enabled && !suspended;
        NameLabels.setStyle(on ? c.style() : null);
        NameLabels.setShowOwn(on && c.showOwn);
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
