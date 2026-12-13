package com.dikiytechies.ripples_kq.jojo_impl.stands;

import com.dikiytechies.ripples_kq.RipplesAddon;
import com.dikiytechies.ripples_kq.init.AddonDamageTypes;
import com.dikiytechies.ripples_kq.init.AddonDataAttachmentTypes;
import com.dikiytechies.ripples_kq.init.power.AddonStandEffects;
import com.dikiytechies.ripples_kq.jojo_impl.stands.ability.DetonateBombAbility;
import com.dikiytechies.ripples_kq.jojo_impl.stands.effect.BombEffect;
import com.github.standobyte.jojo.customobjects.explosion.CustomExplosionPacket;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

public class KillerQueenUtil {
    public static void findAndExplode(@NotNull StandPower power) {
        if (!hasBombs(power)) return;

        power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_KQ_BOMB.get()).findAny().ifPresent(BombEffect::explode);
        if (power.getUser() instanceof ServerPlayer player) {
            UUID trackerId = player.getData(AddonDataAttachmentTypes.TRACKING_ITEM_BOMB.get());
            ItemTracking trackingSystem = ItemTracking.getItemTracking(player.level());

            List<ItemTracker> trackers = List.copyOf(trackingSystem.values());
            trackers.stream()
                    .filter(tracker -> "kq_bomb".equals(tracker.context))
                    .forEach(tracker -> {
                        Entity entity = tracker.getAtEntity(player.level());
                        if (entity == null) return;
                        explode(entity, power);
                    });

            trackingSystem.stopTracking(trackerId, (ServerLevel) player.level());
            player.setData(AddonDataAttachmentTypes.TRACKING_ITEM_BOMB.get(), RipplesAddon.DEFAULT_UUID);
        }
    }

    public static boolean hasBombs(@NotNull StandPower power) {
        if (power.getUser() instanceof Player player) {
            return power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_KQ_BOMB.get()).findAny().isPresent() ||
                    !player.getData(AddonDataAttachmentTypes.TRACKING_ITEM_BOMB.get()).equals(RipplesAddon.DEFAULT_UUID);
        }
        return false;
    }

    public static void removeBombs(@NotNull StandPower power) {
        if (!hasBombs(power)) return;

        power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_KQ_BOMB.get()).forEach(StandEffectInstance::remove);
        if (power.getUser() instanceof ServerPlayer player) {
            UUID data = player.getData(AddonDataAttachmentTypes.TRACKING_ITEM_BOMB.get());
            if (data == null) return;

            ItemTracking trackingSystem = ItemTracking.getItemTracking(player.level());

            trackingSystem.stopTracking(data, (ServerLevel) player.level());
        }
    }

    public static void addSmokeParticles(Entity entity) {
        Vec3 pos = entity.position();
        pos.add(0.0, entity.getBbHeight() / 2, 0.0);
        if (!entity.level().isClientSide()) {
            ((ServerLevel) entity.level()).sendParticles(ParticleTypes.SMOKE,
                    pos.x, pos.y, pos.z, 10 + (int) entity.getBoundingBox().getSize() * 30,
                    entity.getBoundingBox().getXsize() / 2, entity.getBoundingBox().getYsize() / 2, entity.getBoundingBox().getZsize() / 2, 0.0);
        }
    }

    public static void addSmokeAndKill(Entity entity) {
        entity.remove(Entity.RemovalReason.KILLED);
        optionallyClearLoot(entity);
        KillerQueenUtil.addSmokeParticles(entity);
    }

    private static void optionallyClearLoot(Entity entity) {
        // todo mob drops (don't forget about EquipmentUsers interface)
//        if (DetonateBombAbility.DISABLE_ENTITY_DROPS.get())
//            entity.captureDrops(null);
//        if (entity instanceof Player player &&
//                !entity.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY) &&
//                DetonateBombAbility.DISABLE_PLAYER_DROPS.get()) {
//            player.getInventory().clearContent();
//        }
    }

    public static void explode(@NotNull Entity entity, @Nullable Entity directEntity, @Nullable StandPower power) {
        if (power != null) {
            if (!entity.level().isClientSide()) {
                Vec3 pos = entity.position();
                StandEntity stand = power.getSummonedStandEntity();

                boolean damageDirectEntity = true;
                if (directEntity == null) {
                    directEntity = entity;
                } else damageDirectEntity = false;
                DamageSource source = new DamageSource(DamageUtil.type(entity.level(), AddonDamageTypes.STAND_EXPLOSION),
                        entity, stand, pos);
                DetonateBombAbility.BombExplosion explosion = new DetonateBombAbility.BombExplosion(entity.level(), directEntity, source, pos.x, pos.y, pos.z,
                        5.0f, false, Explosion.BlockInteraction.KEEP, damageDirectEntity);
                pos = pos.add(0.0, entity.getBbHeight() / 2, 0.0);
                PacketDistributor.sendToPlayersTrackingEntity(entity, new CustomExplosionPacket(explosion, pos.x, pos.y, pos.z, null)); // the fuck knockback is not calculated if wa already have explosion in args
                explosion.explode();
            }
        }
    }

    public static void explode(@NotNull Entity entity, @Nullable StandPower power) {
        KillerQueenUtil.explode(entity, null, power);
    }

    public static void explode(@NotNull BombEffect.BlockTarget blockTarget, @Nullable StandPower power) {
        if (power != null) {
            Level level = power.getUser().level();
            if (!level.isClientSide()) {
                Vec3 pos = blockTarget.blockPos().getCenter();
                StandEntity stand = power.getSummonedStandEntity();
                DamageSource source = new DamageSource(DamageUtil.type(level, AddonDamageTypes.STAND_EXPLOSION),
                        null, stand, pos);
                DetonateBombAbility.BombExplosion explosion = new DetonateBombAbility.BombExplosion(level, null, source, pos.x, pos.y, pos.z,
                        5.0f, false, Explosion.BlockInteraction.KEEP);
                PacketDistributor.sendToPlayersTrackingChunk((ServerLevel) level, level.getChunkAt(blockTarget.blockPos()).getPos(), new CustomExplosionPacket(explosion, pos.x, pos.y, pos.z, null));
                explosion.explode();
            }
        }
    }

//    accessTransformer, my beloved
//    public static <T extends StandEffectInstance> Stream<T> getEffectsTargetedBy(Entity targetEntity, EntityCustomEffectType<T> type) {
//        return (Stream<T>) getEffectsReadOnly(targetEntity).filter(effect -> effect.effectType == type);
//    }
//
//    public static Stream<StandEffectInstance> getEffectsReadOnly(Entity targetEntity) {
//        AttachmentType<StandEffectsTarget> type = ModDataAttachmentTypes.STAND_EFFECTS_TARGET.get();
//        return targetEntity.hasData(type) ? targetEntity.getData(type).standEffectsTargetedBy.stream() : Stream.empty();
//    }
}
