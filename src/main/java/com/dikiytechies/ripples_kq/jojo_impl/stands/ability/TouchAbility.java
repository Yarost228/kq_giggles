package com.dikiytechies.ripples_kq.jojo_impl.stands.ability;

import com.dikiytechies.ripples_kq.jojo_impl.stands.effect.BombEffect;
import com.github.standobyte.jojo.config.core.types.ConfigBool;
import com.github.standobyte.jojo.config.stand.AbilityConfigField;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.ActionTargetAim;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class TouchAbility extends StandEntityAbility {
    @AbilityConfigField
    public static ConfigBool TOUCH_ONLY_BOMB_PLANT;

    public TouchAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, Touch::new);
        usageGroup = AbilityUsageGroup.UTILITY;
        setButtonHoldPhase(ActionPhase.PERFORM);

        TOUCH_ONLY_BOMB_PLANT = new ConfigBool(false);
    }

    public static class Touch extends EntityActionInstance {
        public Touch(EntityActionType ability) { super(ability); }

        @Override
        public void onButtonStopHold() {
            actionPerformEnd();
        }

        @Override
        public void actionPerformEnd() {
            if (level().isClientSide()) return;

            StandEntity stand = performer instanceof StandEntity s? s: null;
            if (stand == null) return;
            StandPower power = stand.getUserPower();
            if (power == null) return;

            ActionTargetAim aim = LivingComponentAction.getAim(performer);

            if (aim != null && aim.getTarget() != ActionTarget.EMPTY) {
                ActionTarget target = aim.getTarget();

                switch (target.getType()) {
                    case BLOCK -> {
                        BlockPos blockPos = target.getBlockPos();
                        BlockState blockState = level().getBlockState(blockPos);
                        BombEffect.BlockTarget blockTarget = new BombEffect.BlockTarget(blockState, blockPos);
                        power.userStandEffects.addEffect(BombEffect.createEffect(power).withBlock(blockTarget));
                    }
                    case ENTITY -> { power.userStandEffects.addEffect(BombEffect.createEffect(power).withTarget(target.getEntity())); }
                }
            }
        }
    }
}
