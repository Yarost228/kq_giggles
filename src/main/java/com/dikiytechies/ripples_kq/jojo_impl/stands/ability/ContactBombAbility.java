package com.dikiytechies.ripples_kq.jojo_impl.stands.ability;

import com.dikiytechies.ripples_kq.RipplesAddon;
import com.dikiytechies.ripples_kq.init.AddonDamageTypes;
import com.dikiytechies.ripples_kq.init.power.AddonStandEffects;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.ActionInputBuffer;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.HeldInput;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectsTarget;
import com.github.standobyte.jojo.powersystem.standpower.effect.UserStandEffects;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class ContactBombAbility extends StandEntityAbility {
    public ContactBombAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, EntityActionInstance::new);
    }

    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput, InputMethod inputMethod, float clickHoldResolveTime, ActionInputBuffer.BufferingState bufferingState) {
        if (!level.isClientSide()) {
            StandPower power = StandPower.get(user);
            if (power != null) {
                UserStandEffects userEffects = power.userStandEffects;
                var togglableType = AddonStandEffects.EFFECT_CONTACT_BOMB_TOGGLE.get();

                Optional<ContactBombToggle> contactEnabled = userEffects.getEffectOfType(togglableType);
                if (contactEnabled.isEmpty()) {
                    userEffects.addEffect(togglableType.create(level));
                } else {
                    contactEnabled.get().remove();
                }
            }
        }
        return null;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        ConditionCheck check =  super.checkSpecificConditions(context);
        if (check.positive() && isContactBombActive(PowerClass.STAND.cast(context))) {
            check = ConditionCheck.GREEN_HIGHLIGHT;
        }
        return check;
    }

    public static boolean isContactBombActive(@Nullable StandPower power) {
        return power != null && power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_CONTACT_BOMB_TOGGLE.get()).findAny().isPresent();
    }

    public static class ContactBombToggle extends StandEffectInstance {
        public ContactBombToggle(@NotNull EntityCustomEffectType<?> effectType) {
            super(effectType);
        }

        @Override
        protected void start() {}

        @Override
        protected void tick() {}

        @Override
        protected void stop() {}
    }

    @EventBusSubscriber(modid = RipplesAddon.MOD_ID)
    public static class EventHandler {
        @SubscribeEvent(priority = EventPriority.LOW)
        public static void onBombHurt(EntityInvulnerabilityCheckEvent event) {
            //Entity target = event.getEntity();
            Entity attacker = event.getSource().getDirectEntity();
            if (event.isInvulnerable()) return;
            if (attacker == null) return;
            if (event.getEntity() instanceof LivingEntity target) { // todo remove after accesstranformer fix
                // the hell stando used LivingEntities for this
                var bombEffect = StandEffectsTarget.getEffectsTargetedBy(target, AddonStandEffects.EFFECT_KQ_BOMB.get()).findAny();
                bombEffect.ifPresent(effect -> {
                    if (effect.getStandUser() == attacker || attacker.equals(effect.getUserPower().getSummonedStandEntity()) ||
                            event.getSource().type().equals(DamageUtil.type(effect.level, AddonDamageTypes.STAND_EXPLOSION).value())) return;
                    if (effect.getUserPower().userStandEffects.getEffectOfType(AddonStandEffects.EFFECT_CONTACT_BOMB_TOGGLE.get()).isPresent())
                        effect.explode(attacker, target);
                });
            }
        }
    }
}
