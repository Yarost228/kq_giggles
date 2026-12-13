package com.dikiytechies.ripples_kq.init;

import com.dikiytechies.ripples_kq.RipplesAddon;
import com.dikiytechies.ripples_kq.jojo_impl.stands.effect.BombEffect;
import com.github.standobyte.jojo.init.ModEntityDataSerializers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class AddonEntityDataSerializers {
    public static final DeferredRegister<EntityDataSerializer<?>> SERIALIZERS = DeferredRegister.create(NeoForgeRegistries.ENTITY_DATA_SERIALIZERS, RipplesAddon.MOD_ID);

    public static final Supplier<EntityDataSerializer<BombEffect.BombType>> BOMB_TYPE = SERIALIZERS.register("enum_bomb_type",
            () -> ModEntityDataSerializers.enumSerializer(BombEffect.BombType.class));
    public static final Supplier<EntityDataSerializer<BombEffect.BlockTarget>> BLOCK_TARGET = SERIALIZERS.register("block_target",
            () -> new EntityDataSerializer<>() {
                @Override
                public StreamCodec<? super RegistryFriendlyByteBuf, BombEffect.BlockTarget> codec() {
                    return BombEffect.BlockTarget.STREAM_CODEC;
                }

                @Override
                public BombEffect.BlockTarget copy(BombEffect.BlockTarget value) {
                    return value.copy();
                }
            });
}
