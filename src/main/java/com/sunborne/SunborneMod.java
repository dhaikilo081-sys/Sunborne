package com.sunborne;

import com.sunborne.flight.FlightMode;
import com.sunborne.mixin.NetworkHandlerAccessor;
import com.sunborne.power.PowerHolder;
import com.sunborne.power.SolarEnergy;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class SunborneMod implements ModInitializer {
    public static final Identifier REQUEST = new Identifier("sunborne", "flight_request");
    public static final Identifier SYNC = new Identifier("sunborne", "power_sync");
    private static final float MIN_TAKEOFF = 5f;

    @Override
    public void onInitialize() {
        ServerPlayNetworking.registerGlobalReceiver(REQUEST, (server, player, handler, buf, sender) -> {
            boolean wantFly = buf.readBoolean();
            int mode = buf.readVarInt();
            server.execute(() -> {
                var state = ((PowerHolder) player).sunborne$power();
                state.mode = FlightMode.byIndex(mode);
                state.flying = wantFly && !player.isSpectator() && !player.hasVehicle()
                        && (state.flying || state.solar.energy() >= MIN_TAKEOFF);
                sync(player);
            });
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                var state = ((PowerHolder) p).sunborne$power();
                if (state.flying && (p.hasVehicle() || p.isSpectator() || p.isDead())) state.flying = false;
                float drain = state.flying && !p.isCreative() ? state.mode.drain : 0;
                state.solar.tick(lightAt(p), drain);
                if (state.flying) {
                    p.fallDistance = 0;
                    // Stops the vanilla "flying is not enabled" kick.
                    ((NetworkHandlerAccessor) p.networkHandler).sunborne$setFloatingTicks(0);
                    if (state.solar.energy() <= 0) state.flying = false;
                }
                if (server.getTicks() % 5 == 0) sync(p);
            }
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !(entity instanceof PowerHolder h && source.isOf(DamageTypes.FALL)
                        && h.sunborne$power().solar.energy() > 0));

        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            var from = ((PowerHolder) oldPlayer).sunborne$power();
            var to = ((PowerHolder) newPlayer).sunborne$power();
            to.solar.load(alive ? from.solar.energy() : SolarEnergy.MAX, alive ? from.solar.recovery() : 0);
            to.mode = from.mode;
        });

        EntityTrackingEvents.START_TRACKING.register((entity, watcher) -> {
            if (entity instanceof ServerPlayerEntity p) ServerPlayNetworking.send(watcher, SYNC, packet(p));
        });
    }

    private static SolarEnergy.Light lightAt(ServerPlayerEntity p) {
        ServerWorld world = p.getServerWorld();
        if (!world.getDimension().hasSkyLight() || !world.isDay()) return SolarEnergy.Light.NONE;
        BlockPos eyes = BlockPos.ofFloored(p.getEyePos());
        if (world.isSkyVisible(eyes)) {
            return world.isRaining() ? SolarEnergy.Light.RAIN : SolarEnergy.Light.DIRECT;
        }
        return world.getLightLevel(net.minecraft.world.LightType.SKY, eyes) > 7
                ? SolarEnergy.Light.SHADE_DAY : SolarEnergy.Light.NONE;
    }

    private static PacketByteBuf packet(ServerPlayerEntity p) {
        var state = ((PowerHolder) p).sunborne$power();
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(p.getId());
        buf.writeBoolean(state.flying);
        buf.writeVarInt(state.mode.ordinal());
        buf.writeFloat(state.solar.energy());
        buf.writeVarInt(state.solar.recovery());
        return buf;
    }

    private static void sync(ServerPlayerEntity p) {
        ServerPlayNetworking.send(p, SYNC, packet(p));
        for (ServerPlayerEntity other : PlayerLookup.tracking(p)) {
            if (other != p) ServerPlayNetworking.send(other, SYNC, packet(p));
        }
    }
}
