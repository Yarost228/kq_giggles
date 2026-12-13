package com.dikiytechies.ripples_kq.network.toClient;

import com.dikiytechies.ripples_kq.AddonPackets;
import com.dikiytechies.ripples_kq.jojo_impl.stands.effect.BombEffect;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BombEffectBlockSyncPacket(BlockPos blockPos) implements CustomPacketPayload {
    private static CustomPacketPayload.Type<BombEffectBlockSyncPacket> type;

    public static class Handler implements AddonPackets.PacketCodecHandler<BombEffectBlockSyncPacket> {
        public Handler(ResourceLocation packetId) {
            type = new CustomPacketPayload.Type<>(packetId);
        }


        @Override
        public void handle(BombEffectBlockSyncPacket payload, IPayloadContext context) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) {
                StandPower power = StandPower.get(mc.player);
                if (power != null) {
                    BombEffect.BlockTarget blockTarget = new BombEffect.BlockTarget(mc.level.getBlockState(payload.blockPos()), payload.blockPos());
                    power.userStandEffects.addEffect(BombEffect.addEffect(power).withBlock(blockTarget));
                }
            }
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, BombEffectBlockSyncPacket> reader() {
            return STREAM_CODEC;
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, BombEffectBlockSyncPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BombEffectBlockSyncPacket::blockPos,
        BombEffectBlockSyncPacket::new);

        @Override
        public Type<BombEffectBlockSyncPacket> type() { return type; }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return type; }
}
