package com.sunborne.mixin;

import com.sunborne.power.PowerHolder;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public class PlayerEntityMixin implements PowerHolder {
    @Unique private final PowerState sunborne$state = new PowerState();

    @Override
    public PowerState sunborne$power() { return sunborne$state; }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void sunborne$save(NbtCompound nbt, CallbackInfo ci) {
        NbtCompound tag = new NbtCompound();
        tag.putFloat("energy", sunborne$state.solar.energy());
        tag.putInt("recovery", sunborne$state.solar.recovery());
        nbt.put("sunborne", tag);
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void sunborne$load(NbtCompound nbt, CallbackInfo ci) {
        if (!nbt.contains("sunborne")) return;
        NbtCompound tag = nbt.getCompound("sunborne");
        sunborne$state.solar.load(tag.getFloat("energy"), tag.getInt("recovery"));
    }
}
