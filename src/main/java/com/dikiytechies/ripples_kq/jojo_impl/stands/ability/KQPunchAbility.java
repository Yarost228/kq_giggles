package com.dikiytechies.ripples_kq.jojo_impl.stands.ability;

import com.dikiytechies.ripples_kq.jojo_impl.stands.effect.BombEffect;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojoimpl.stands._entitybase.StandEntityPunchAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class KQPunchAbility extends StandEntityPunchAbility {
    public KQPunchAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        this.createActionObj = KQPunch::new;
    }

    public static class KQPunch extends StandEntityPunch {
        public KQPunch(EntityActionType ability) {
            super(ability);
        }

        @Override
        protected boolean hitBlock(ActionTarget target, Level level, StandEntity stand) {
            if (TouchAbility.TOUCH_ONLY_BOMB_PLANT.get()) return super.hitBlock(target, level, stand);

            BlockPos blockPos = target.getBlockPos();
            BlockState blockState = level.getBlockState(blockPos);

            boolean canDestroy = super.hitBlock(target, level, stand);
            StandPower power = stand.getUserPower();

            BlockPos plantPos = null;
            BlockState plantState = null;

            if (!isTargetBroken(level, target, blockPos, blockState)) {
                plantPos = blockPos;
                plantState = blockState;
            } /*else {
                var aim = LivingComponentAction.getAim(stand);
                if (aim != null) {
                    ActionTarget nextTarget = aim.getTarget();
                    if (nextTarget.getType() == ActionTarget.TargetType.BLOCK) {
                    plantPos = nextTarget.getBlockPos();
                    plantState = level.getBlockState(plantPos);
                    }
                }
            }*/

            plantBomb(power, plantState, plantPos);
            return canDestroy;
        }

        private boolean isTargetBroken(Level level, ActionTarget target, BlockPos prevPos, BlockState prevState) {
            BlockPos blockPos = target.getBlockPos();
            BlockState blockState = level.getBlockState(blockPos);
            return !(blockPos.equals(prevPos) && blockState.equals(prevState));
        }

        private void plantBomb(StandPower power, BlockState blockState, BlockPos blockPos) {
            if (power != null && blockPos != null && blockState != null) {
                power.userStandEffects.addEffect(BombEffect.createEffect(power).withBlock(
                        new BombEffect.BlockTarget(blockState, blockPos)));
            }
        }
    }
}
