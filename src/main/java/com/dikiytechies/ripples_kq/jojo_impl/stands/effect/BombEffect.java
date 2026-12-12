package com.dikiytechies.ripples_kq.jojo_impl.stands.effect;

import com.dikiytechies.ripples_kq.init.power.AddonStandEffects;
import com.dikiytechies.ripples_kq.jojo_impl.stands.KillerQueenUtil;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BombEffect extends StandEffectInstance {
    public BombEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        this.needsTarget = true;
    }

    public BombEffect() {
        this(AddonStandEffects.EFFECT_KQ_BOMB.get());
    }

    @Override
    protected void start() {}

    @Override
    protected void tick() {
        if (userPower == null || getTarget() == null) {
            this.remove();
            return;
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
        if (this.getTarget() instanceof Entity entity) {
            if (!entity.level().isClientSide()) {
                KillerQueenUtil.explode(entity, userPower);
                this.remove();
            }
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
}
