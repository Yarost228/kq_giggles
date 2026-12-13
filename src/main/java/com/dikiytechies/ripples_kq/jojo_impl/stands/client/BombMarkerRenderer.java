package com.dikiytechies.ripples_kq.jojo_impl.stands.client;

import com.dikiytechies.ripples_kq.RipplesAddon;
import com.dikiytechies.ripples_kq.init.AddonDataAttachmentTypes;
import com.dikiytechies.ripples_kq.init.power.AddonStandEffects;
import com.dikiytechies.ripples_kq.jojo_impl.stands.effect.BombEffect;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.ui.marker.MarkerRenderer;
import com.github.standobyte.jojo.client.ui.utils.GuiIcon;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.UUID;

public class BombMarkerRenderer extends MarkerRenderer {
    public BombMarkerRenderer(Minecraft mc) {
        super((String) null, mc);
        useStandSkinColor = true;
    }

    @Override
    protected void renderIcon(PoseStack poseStack, MarkerInstance marker, float partialTick, StandSkin standSkin) {
        ResourceLocation iconLoc = standSkin.getTexture(standSkin.skinId.withPath("textures/marker/rigged.png"));
        this.icon = new GuiIcon(iconLoc, 16, 16);
        super.renderIcon(poseStack, marker, partialTick, standSkin);
    }

    @Override
    protected boolean shouldRender() {
        return true;
    }

    @Override
    protected void updatePositions(List<MarkerInstance> list, float partialTick) {
        fillWithStandEffectTargets(list, partialTick, AddonStandEffects.EFFECT_KQ_BOMB.get(), 32, mc, false);
        fillWithItemTrackers(list, partialTick);
        fillWithBlockMarkers(list, partialTick);
    }

    private void fillWithItemTrackers(List<MarkerInstance> list, float partialTick) {
        if (mc.player == null || mc.level == null) return;
        UUID trackerId = mc.player.getData(AddonDataAttachmentTypes.TRACKING_ITEM_BOMB.get());
        if (!trackerId.equals(RipplesAddon.DEFAULT_UUID)) {
            ItemTracking trackingSystem = ItemTracking.getItemTracking(mc.level);
            trackingSystem.values().forEach(tracker -> {
                if ("kq_bomb".equals(tracker.context)) {
                    Entity target = tracker.getAtEntity(mc.level);
                    if (target == null) return;
                    list.add(new MarkerInstance(entityMarkerPos(target, partialTick)));
                }
            });
        }
    }

    private void fillWithBlockMarkers(List<MarkerInstance> list, float partialTick) {
        if (mc.player == null || mc.level == null) return;
        StandPower power = StandPower.get(mc.player);
        if (power == null) return;

        var effects = power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_KQ_BOMB.get());
        effects.filter(e -> e.getBombType() == BombEffect.BombType.BLOCK && e.getBlock() != null)
                .forEach(e -> list.add(new MarkerInstance(blockMarkerPos(e.getBlock().blockPos()))));
    }
}
