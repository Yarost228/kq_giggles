package com.dikiytechies.ripples_kq.jojo_impl.stands.effect;

import com.dikiytechies.ripples_kq.init.power.AddonStandEffects;
import com.dikiytechies.ripples_kq.jojo_impl.stands.KillerQueenUtil;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BombEffect extends StandEffectInstance {
    // fixme sync it with packet
    protected BombType type;
    protected BlockTarget blockTarget;

    public BombEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        //this.needsTarget = true;
    }

    public BombEffect() {
        this(AddonStandEffects.EFFECT_KQ_BOMB.get());
    }

    public static BombEffect addEffect(StandPower power) {
        KillerQueenUtil.removeBombs(power);
        return (BombEffect) new BombEffect().withStand(power);
    }

    @Override
    protected void start() {
        if (!this.level.isClientSide() && this.type == null) this.remove();
    }

    @Override
    protected void tick() {
        if (!level.isClientSide()) {
            boolean hasTarget = switch (type) {
                case ENTITY -> getTarget() != null;
                case BLOCK -> getBlock() != null;
                case null -> false;
            };

            if (userPower == null || !hasTarget) {
                this.remove();
                return;
            }
        }
    }

    @Override
    protected void stop() {}

    @Override
    public void updateTarget(Level level) {
        if (getTarget() != null && !getTarget().isAlive() && !getTarget().isRemoved()) return;
        super.updateTarget(level);
    }

    public void explode() {
        switch (type) {
            case ENTITY -> { if (this.getTarget() instanceof Entity entity) explode(entity); }
            case BLOCK -> { if (this.blockTarget != null) explode(blockTarget); }
            case null, default -> {}
        }
    }

    public void explode(@NotNull Entity target) {
        if (!target.level().isClientSide()) {
            KillerQueenUtil.explode(target, userPower);
            this.remove();
        }
    }

    public void explode(@NotNull Entity target, @Nullable Entity directEntity) {
        if (!target.level().isClientSide()) {
            KillerQueenUtil.explode(target, directEntity, userPower);
            this.remove();
        }
    }

    public void explode(@NotNull BlockTarget blockTarget) {
        if (!level.isClientSide()) {
            KillerQueenUtil.explode(blockTarget, userPower);
            this.remove();
        }
    }

    public @Nullable BlockTarget getBlock() {
        return blockTarget;
    }

    @Override
    public StandEffectInstance withTarget(Entity target) {
        this.type = BombType.ENTITY;
        return super.withTarget(target);
    }

    public StandEffectInstance withBlock(BlockTarget blockTarget) {
        this.type = BombType.BLOCK;
        this.blockTarget = blockTarget;
        return this;
    }

    public BombType getBombType() {
        return this.type;
    }

    public static class BlockTarget {
        public BlockState blockState;
        public BlockPos blockPos;

        public BlockTarget(BlockState blockState, BlockPos blockPos) {
            this.blockState = blockState;
            this.blockPos = blockPos;
        }
    }

    public enum BombType {
        BLOCK,
        ENTITY,
    }
}
