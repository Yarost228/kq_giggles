package com.dikiytechies.ripples_kq.jojo_impl.stands.ability;

import com.dikiytechies.ripples_kq.init.AddonCustomExplosions;
import com.dikiytechies.ripples_kq.jojo_impl.stands.KillerQueenUtil;
import com.github.standobyte.jojo.config.RotpConfig;
import com.github.standobyte.jojo.config.core.types.ConfigBool;
import com.github.standobyte.jojo.config.core.types.ConfigInt;
import com.github.standobyte.jojo.config.stand.AbilityConfigField;
import com.github.standobyte.jojo.customobjects.explosion.CustomExplosion;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DetonateBombAbility extends StandEntityAbility {
    @AbilityConfigField
    public static ConfigInt DETONATE_HIT_COOLDOWN;
    @AbilityConfigField
    public static ConfigBool DESTROY_ITEMS;
//    // todo gray-out buttons when drops already disabled
//    @AbilityConfigField
//    public static ConfigBool DISABLE_ENTITY_DROPS;
//    @AbilityConfigField
//    public static ConfigBool DISABLE_PLAYER_DROPS;

    public DetonateBombAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, DetonateBomb::new);
        usageGroup = AbilityUsageGroup.COMBAT;

        DETONATE_HIT_COOLDOWN = new ConfigInt(40).initNonNegative();
        DESTROY_ITEMS = new ConfigBool(false);
//        DISABLE_ENTITY_DROPS = new ConfigBool(false);
//        DISABLE_PLAYER_DROPS = new ConfigBool(false);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (context instanceof StandPower power && !KillerQueenUtil.hasBombs(power)) {
            return ConditionCheck.NEGATIVE;
        }
        return super.checkSpecificConditions(context);
    }

    public static class DetonateBomb extends EntityActionInstance {
        public DetonateBomb(EntityActionType ability) { super(ability); }

        @Override
        public void actionPerformStart() {
            if (performer instanceof StandEntity stand) {
                StandPower power = stand.getUserPower();
                if (power == null) return;

                KillerQueenUtil.findAndExplode(power);
            }
        }
    }

    public static class BombExplosion extends CustomExplosion {
        private boolean damageDirectEntity = true;

        public BombExplosion(Level level, @Nullable Entity source, @Nullable DamageSource damageSource, double x, double y, double z, float radius, boolean fire, BlockInteraction blockInteraction, boolean damageDirectEntity) {
            super(level, source, damageSource, x, y, z, radius, fire, blockInteraction);
            this.damageDirectEntity = damageDirectEntity;
        }

        public BombExplosion(Level level, @Nullable Entity source, @Nullable DamageSource damageSource, double x, double y, double z, float radius, boolean fire, BlockInteraction blockInteraction) {
            super(level, source, damageSource, x, y, z, radius, fire, blockInteraction);
        }

        public BombExplosion(Level level, double pToBlowX, double pToBlowY, double pToBlowZ, float pRadius) {
            super(level, pToBlowX, pToBlowY, pToBlowZ, pRadius);
        }

        @Override
        public float getEntityDamageAmount(Entity entity, double impact) {
            float multiplier = 1.0f;
            if (entity instanceof LivingEntity living && (StandPower.get(living) != null || PlayerPower.get(living) != null))
                multiplier /= 2;
            return (float) Math.pow(super.getEntityDamageAmount(entity, impact), 1 / 1.4f) * multiplier;
        }

        @Override
        protected void hurtEntity(Entity entity, float damage, Vec3 knockbackVec) {
            if (entity instanceof ItemEntity item) {
                if (canDestroyItem(item)) KillerQueenUtil.addSmokeAndKill(item);
                if (item.equals(getDirectSourceEntity())) KillerQueenUtil.addSmokeParticles(item);
                return;
            }

            super.hurtEntity(entity, damage, knockbackVec);
            if (entity instanceof LivingEntity livingEntity && !livingEntity.isAlive()) {
                KillerQueenUtil.addSmokeAndKill(livingEntity);
            }
        }

        private boolean canDestroyItem(@NotNull ItemEntity item) {
            boolean isSource = item.equals(getDirectSourceEntity());
            return (DESTROY_ITEMS.get() && !isSource) || (PlantItemAbility.DESTROY_BOMB_ITEM.get() && isSource);
        }

        @Override
        protected List<Entity> getAffectedEntities(AABB area) {
            List<Entity> list = super.getAffectedEntities(area);
            if (damageDirectEntity)
                list.add(getDirectSourceEntity());
            return list;
        }

        @Override
        protected void filterEntities(List<Entity> entities) {
            entities.removeAll(entities.stream().filter(Objects::isNull).toList());
        }

        @Override
        public float getKnockbackMultiplier(Entity entity) {
            return 0.3f;
        }

        @Override
        public ResourceLocation getExplosionType() {
            return AddonCustomExplosions.KQ_BOMB;
        }

        @Override
        public void explode() {
            if (this.damageSource.getEntity() instanceof StandEntity stand) {
                StandPower power = stand.getUserPower();
                if (power != null && power.getUser() != null) {
                    if (RotpConfig.canStandBreakBlocks(power.getUser()))
                        explodeSourceBlock(stand.level());
                }
            }
            super.explode();
        }

        private void explodeSourceBlock(Level level) {
            List<Pair<ItemStack, BlockPos>> dropPositions = new ArrayList<>();

            BlockPos blockPos = new BlockPos((int) Math.floor(center().x), (int) Math.floor(center().y), (int) Math.floor(center().z));
            BlockState blockState = level.getBlockState(blockPos);
            blockState.onExplosionHit(level, blockPos, this,
                    (item, _blockPos) -> addOrAppendStack(dropPositions, item, _blockPos));

            for (Pair<ItemStack, BlockPos> pair : dropPositions) {
                Block.popResource(level, pair.getRight(), pair.getLeft());
            }
        }
    }
}
