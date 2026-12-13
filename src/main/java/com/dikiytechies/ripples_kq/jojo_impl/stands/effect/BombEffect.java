package com.dikiytechies.ripples_kq.jojo_impl.stands.effect;

import com.dikiytechies.ripples_kq.init.AddonEntityDataSerializers;
import com.dikiytechies.ripples_kq.init.power.AddonStandEffects;
import com.dikiytechies.ripples_kq.jojo_impl.stands.KillerQueenUtil;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.entityattachment.syncheddata.SyncedDataHolderExtended;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BombEffect extends StandEffectInstance implements SyncedDataHolderExtended {
    public static final EntityDataAccessor<BombType> BOMB_TYPE = SynchedEntityData.defineId(BombEffect.class, AddonEntityDataSerializers.BOMB_TYPE.get());
    protected static final EntityDataAccessor<BlockTarget> BLOCK_TARGET = SynchedEntityData.defineId(BombEffect.class, AddonEntityDataSerializers.BLOCK_TARGET.get());

    public BombEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        //this.needsTarget = true;
    }

    public BombEffect() {
        this(AddonStandEffects.EFFECT_KQ_BOMB.get());
    }

    public static BombEffect createEffect(StandPower power) {
        KillerQueenUtil.removeBombs(power);
        return (BombEffect) new BombEffect().withStand(power);
    }

    @Override
    protected void start() {
        if (!this.level.isClientSide() && getBombType() == null) this.remove();
    }

    @Override @SuppressWarnings("all")
    protected void tick() {
        if (!level.isClientSide()) {
            boolean hasTarget = switch (getBombType()) {
                case ENTITY -> getTarget() != null;
                case BLOCK -> getBlock() != null;
                case null -> false;
            };

            boolean targetChanged = false;
            if (getBombType() == BombType.BLOCK) {
                targetChanged = getBlock().blockState() != level.getBlockState(getBlock().blockPos());
            }

            if (userPower == null || !hasTarget || targetChanged) {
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
        switch (getBombType()) {
            case ENTITY -> { if (this.getTarget() instanceof Entity entity) explode(entity); }
            case BLOCK -> { if (getBlock() != null) explode(getBlock()); }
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
        return synchedData.get(BLOCK_TARGET);
    }

    public void setBlock(BlockTarget blockTarget) {
        synchedData.set(BLOCK_TARGET, blockTarget);
    }

    @Override
    public StandEffectInstance withTarget(Entity target) {
        setBombType(BombType.ENTITY);
        return super.withTarget(target);
    }

    public StandEffectInstance withBlock(BlockTarget blockTarget) {
        setBombType(BombType.BLOCK);
        setBlock(blockTarget);
        return this;
    }

    public BombType getBombType() {
        return synchedData.get(BOMB_TYPE);
    }

    public void setBombType(BombType type) {
        synchedData.set(BOMB_TYPE, type);
    }

    @Override
    public void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BOMB_TYPE, BombType.ENTITY);
        builder.define(BLOCK_TARGET, new BlockTarget(Blocks.AIR.defaultBlockState(), BlockPos.ZERO));
    }

    @Override
    public <T> void onSyncedDataUpdated(T oldValue, T newValue, EntityDataAccessor<T> dataAccessor) {

    }

    public record BlockTarget(BlockState blockState, BlockPos blockPos) {
        public static final StreamCodec<? super FriendlyByteBuf, BlockTarget> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY), BlockTarget::blockState,
                BlockPos.STREAM_CODEC, BlockTarget::blockPos,
            BlockTarget::new);

        public BlockTarget copy() {
            return new BlockTarget(this.blockState, this.blockPos);
        }
    }

    public enum BombType {
        BLOCK,
        ENTITY,
    }
}
