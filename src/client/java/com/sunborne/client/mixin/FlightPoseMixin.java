package com.sunborne.client.mixin;

import com.sunborne.power.PowerHolder;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public class FlightPoseMixin {
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void sunborne$pose(LivingEntity entity, float limbAngle, float limbDistance,
                               float age, float headYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof PowerHolder h) || !h.sunborne$power().flying) return;
        BipedEntityModel<?> m = (BipedEntityModel<?>) (Object) this;
        // Position delta works for remote players, whose velocity is not reliable.
        double dx = entity.getX() - entity.prevX;
        double dz = entity.getZ() - entity.prevZ;
        float t = MathHelper.clamp((float) Math.sqrt(dx * dx + dz * dz) / 0.8f, 0, 1);
        float sway = MathHelper.sin(age * 0.08f) * 0.05f;

        // Hover: arms relaxed. Forward: one fist leads, the other stays by the side.
        m.rightArm.pitch = MathHelper.lerp(t, sway, -3.05f);
        m.leftArm.pitch = MathHelper.lerp(t, -sway, 0.15f);
        m.rightArm.roll = MathHelper.lerp(t, 0.12f, 0f);
        m.leftArm.roll = MathHelper.lerp(t, -0.12f, -0.05f);
        m.rightLeg.pitch = MathHelper.lerp(t, 0.15f + sway, 0f);
        m.leftLeg.pitch = MathHelper.lerp(t, -0.05f - sway, 0.05f);
        m.head.pitch -= t * 1.1f;
        m.hat.pitch = m.head.pitch;
    }
}
