package com.dikiytechies.ripples_kq.init.power;

import com.dikiytechies.ripples_kq.RipplesAddon;
import com.dikiytechies.ripples_kq.jojo_impl.stands.ability.ContactBombAbility;
import com.dikiytechies.ripples_kq.jojo_impl.stands.effect.BombEffect;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AddonStandEffects {
    public static final DeferredRegister<EntityCustomEffectType<?>> STAND_EFFECTS = DeferredRegister.create(JojoRegistries.STAND_EFFECTS_REG, RipplesAddon.MOD_ID);

    public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<BombEffect>> EFFECT_KQ_BOMB = STAND_EFFECTS.register("kq_bomb",
            key -> new EntityCustomEffectType<>(key, BombEffect::new));

    public static final DeferredHolder<EntityCustomEffectType<?>, EntityCustomEffectType<ContactBombAbility.ContactBombToggle>> EFFECT_CONTACT_BOMB_TOGGLE = STAND_EFFECTS.register("kq_contact_bomb_toggle",
            key -> new EntityCustomEffectType<>(key, ContactBombAbility.ContactBombToggle::new));
}
