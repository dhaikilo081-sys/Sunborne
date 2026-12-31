package com.sunborne.mixin;

import net.minecraft.server.network.ServerPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerPlayNetworkHandler.class)
public interface NetworkHandlerAccessor {
    @Accessor("floatingTicks")
    void sunborne$setFloatingTicks(int ticks);
}
