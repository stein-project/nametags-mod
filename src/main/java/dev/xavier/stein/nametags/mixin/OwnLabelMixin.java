/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Copyright (c) 2026 Breno Xavier
 */

package dev.xavier.stein.nametags.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import dev.xavier.stein.loader.api.Mods;
import dev.xavier.stein.nametags.SteinNametags;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.scoreboard.Team;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The player's own label in third person ("show your own name"): the game never gives the camera's
 * entity a label, so the answer of {@code canRenderName} becomes true for it while the option is
 * on, under the same rules the game uses for everyone else's label.
 *
 * <p>Only the label is added: the text, the look and the distance are the game's and the mod's
 * style's. Runs for every label the game asks about, so it is a few field reads when off.
 */
@Mixin(RendererLivingEntity.class)
abstract class OwnLabelMixin {

    @ModifyReturnValue(
            method = "canRenderName(Lnet/minecraft/entity/EntityLivingBase;)Z",
            at = @At("RETURN"))
    private boolean steinnametags$own(boolean shown, EntityLivingBase entity) {
        // the mod being on is asked last: only for the player's own entity, once a frame
        return shown
                || SteinNametags.showOwn
                        && steinnametags$ownShown(entity)
                        && Mods.isActive(SteinNametags.MOD_ID);
    }

    /** The player's own entity, seen from outside, where the game would show a label. */
    private static boolean steinnametags$ownShown(EntityLivingBase entity) {
        Minecraft mc = Minecraft.getMinecraft();
        RenderManager rm = mc.getRenderManager();
        if (entity != mc.thePlayer
                || entity != rm.livingPlayer
                || mc.gameSettings.thirdPersonView == 0
                || !rm.isRenderShadow() // the inventory's figure
                || !Minecraft.isGuiEnabled()
                || entity.isInvisibleToPlayer(mc.thePlayer)
                || entity.riddenByEntity != null) {
            return false;
        }
        Team team = entity.getTeam();
        if (team == null) {
            return true;
        }
        Team.EnumVisible v = team.getNameTagVisibility();
        return v != Team.EnumVisible.NEVER && v != Team.EnumVisible.HIDE_FOR_OWN_TEAM;
    }
}
