package com.dikiytechies.ripples_kq.jojo_impl.stands;

import com.dikiytechies.ripples_kq.RipplesAddon;
import com.dikiytechies.ripples_kq.init.AddonDamageTypes;
import com.dikiytechies.ripples_kq.init.power.AddonStands;
import com.dikiytechies.ripples_kq.jojo_impl.stands.ability.DetonateBombAbility;
import com.dikiytechies.ripples_kq.jojo_impl.stands.ability.TouchAbility;
import com.dikiytechies.ripples_kq.jojo_impl.stands.effect.BombEffect;
import com.github.standobyte.jojo.powersystem.ability.cooldown.AbilityCooldownTracker;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class KillerQueenEventHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void plantBomb(EntityInvulnerabilityCheckEvent event) {
        if (!event.isInvulnerable() && !TouchAbility.TOUCH_ONLY_BOMB_PLANT.get()) {
            if (event.getSource().getEntity() instanceof StandEntity standEntity &&
                    standEntity.getUserPower().getPowerType() == AddonStands.KILLER_QUEEN.get() &&
                    !event.getSource().typeHolder().equals(DamageUtil.type(standEntity.level(), AddonDamageTypes.STAND_EXPLOSION))) {
                StandPower power = standEntity.getUserPower();
                power.userStandEffects.addEffect(BombEffect.createEffect(power).withTarget(event.getEntity()));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void addCooldownOnHit(LivingDamageEvent.Post event) {
        LivingEntity living = event.getEntity();
        if (!living.level().isClientSide()) {
            StandPower power = StandPower.get(living);
            if (power == null) return;
            power.getMoveset().abilities.forEach((id, ability) -> {
                if (ability instanceof DetonateBombAbility)
                    AbilityCooldownTracker.setCooldown(living, ability.abilityId,
                            Math.max(AbilityCooldownTracker.getOrCreate(living).getCooldownTimer(ability.abilityId),
                                    DetonateBombAbility.DETONATE_HIT_COOLDOWN.get()));
            });
        }
    }
}
