package com.dikiytechies.ripples_kq.init.power;

import com.dikiytechies.ripples_kq.RipplesAddon;
import com.dikiytechies.ripples_kq.jojo_impl.stands.ability.ContactBombAbility;
import com.dikiytechies.ripples_kq.jojo_impl.stands.ability.DetonateBombAbility;
import com.dikiytechies.ripples_kq.jojo_impl.stands.ability.PlantItemAbility;
import com.dikiytechies.ripples_kq.jojo_impl.stands.ability.KQPunchAbility;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AddonStandAbilities {
    public static final DeferredRegister<AbilityType<?>> ABILITIES = DeferredRegister.create(JojoRegistries.ABILITY_TYPES_REG, RipplesAddon.MOD_ID);

    public static final DeferredHolder<AbilityType<?>, AbilityType<KQPunchAbility>> KQ_PUNCH = ABILITIES.register(
            "kq_punch", key -> new AbilityType<>(key, KQPunchAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<DetonateBombAbility>> DETONATE_BOMB = ABILITIES.register(
            "kq_detonate_bomb", key -> new AbilityType<>(key, DetonateBombAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<PlantItemAbility>> PLANT_ITEM_BOMB = ABILITIES.register(
            "kq_plant_item_bomb", key -> new AbilityType<>(key, PlantItemAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<ContactBombAbility>> CONTACT_BOMB = ABILITIES.register(
            "kq_contact_bomb", key -> new AbilityType<>(key, ContactBombAbility::new));
}
