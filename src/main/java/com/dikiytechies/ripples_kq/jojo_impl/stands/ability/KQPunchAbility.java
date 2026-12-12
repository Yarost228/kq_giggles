package com.dikiytechies.ripples_kq.jojo_impl.stands.ability;

import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojoimpl.stands._entitybase.StandEntityPunchAbility;
import net.minecraft.world.level.Level;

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
            // todo add block bombs
            return super.hitBlock(target, level, stand);
        }
    }
}
