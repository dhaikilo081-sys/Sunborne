package com.sunborne.client.mixin;

import com.sunborne.power.PowerHolder;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Leans the whole body into forward flight. */
@Mixin(PlayerEntityRenderer.class)
public class FlightTiltMixin {
    @Inject(method = "setupTransforms(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;FFF)V", at = @At("TAIL"))
    private void sunborne$tilt(AbstractClientPlayerEntity player, MatrixStack matrices,
                               float age, float bodyYaw, float tickDelta, CallbackInfo ci) {
        if (!((PowerHolder) player).sunborne$power().flying) return;
        double dx = player.getX() - player.prevX;
        double dz = player.getZ() - player.prevZ;
        float t = MathHelper.clamp((float) Math.sqrt(dx * dx + dz * dz) / 0.8f, 0, 1);
        matrices.translate(0, 0.9, 0);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-t * (90 + player.getPitch(tickDelta))));
        matrices.translate(0, -0.9, 0);
    }
}
