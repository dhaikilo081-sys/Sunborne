package com.sunborne.client.mixin;

import com.sunborne.client.SunborneClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public class TravelMixin {
    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void sunborne$fly(Vec3d input, CallbackInfo ci) {
        if (SunborneClient.travel((PlayerEntity) (Object) this)) ci.cancel();
    }
}
