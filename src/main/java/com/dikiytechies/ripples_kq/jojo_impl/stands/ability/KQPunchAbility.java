package com.dikiytechies.ripples_kq.jojo_impl.stands.ability;

import com.dikiytechies.ripples_kq.jojo_impl.stands.effect.BombEffect;
import com.dikiytechies.ripples_kq.network.toClient.BombEffectBlockSyncPacket;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojoimpl.stands._entitybase.StandEntityPunchAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;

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
            BlockPos blockPos = target.getBlockPos();
            BlockState blockState = level.getBlockState(blockPos);

            StandPower power = stand.getUserPower();
            if (power != null) {
                power.userStandEffects.addEffect(BombEffect.addEffect(power).withBlock(
                        new BombEffect.BlockTarget(blockState, blockPos)));
                if (stand.getUser() instanceof ServerPlayer player)
                    PacketDistributor.sendToPlayer(player, new BombEffectBlockSyncPacket(blockPos));
            }

            return super.hitBlock(target, level, stand);
        }
    }
}
