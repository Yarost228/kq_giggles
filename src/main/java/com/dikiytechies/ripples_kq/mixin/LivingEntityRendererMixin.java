package com.dikiytechies.ripples_kq.mixin;

import com.dikiytechies.ripples_kq.RipplesAddon;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static net.minecraft.client.renderer.RenderStateShard.*;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    private static final ResourceLocation MASK = RipplesAddon.resLoc("textures/entity/explosionmask/explosion_noise_64x64.png");

    private static final RenderType TYPE = RenderType.create(
            "dissolve_mask",
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            RenderType.TRANSIENT_BUFFER_SIZE,
            true,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_ENTITY_ALPHA_SHADER)
                    .setTextureState(new RenderStateShard.TextureStateShard(MASK, false, false))
                    .setCullState(NO_CULL)
                    .setWriteMaskState(DEPTH_WRITE)
                    .createCompositeState(true));

    @ModifyExpressionValue(method = "setupRotations", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/LivingEntity;deathTime:I"))
    private int rotation(int deathTime) {
        return 0;
    }

    @WrapOperation(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
    private void render(EntityModel<?> model, PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original, @Local(argsOnly = true) LivingEntity entity, @Local(argsOnly = true, ordinal = 1) float partialTicks, @Local(argsOnly = true) MultiBufferSource buffer) {
        //lower alpha - earlier it disappears
        if (entity.hurtTime <= 0) {
            original.call(model, poseStack, consumer, light, overlay, color);
            return;
        }
        float progress = Mth.clamp((entity.hurtTime + partialTicks) / 20.0F, 0.0F, 1.0F);
        int alphaColor = FastColor.ARGB32.color(Mth.floor((1 - progress) * 255.0F), -1);

        original.call(model, poseStack,
                buffer.getBuffer(TYPE),
                light, OverlayTexture.NO_OVERLAY, alphaColor);
        ResourceLocation tex = ((LivingEntityRenderer) (Object) this).getTextureLocation(entity);
        original.call(model, poseStack,
                buffer.getBuffer(RenderType.entityDecal(tex)),
                light, OverlayTexture.NO_OVERLAY, color);
    }
}