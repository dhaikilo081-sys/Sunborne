package com.sunborne.client;

import com.sunborne.SunborneMod;
import com.sunborne.flight.FlightMode;
import com.sunborne.flight.FlightPhysics;
import com.sunborne.power.PowerHolder;
import com.sunborne.power.SolarEnergy;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class SunborneClient implements ClientModInitializer {
    private static KeyBinding modeKey;
    private static KeyBinding brakeKey;
    private static boolean jumpWasDown;
    private static int tapWindow;

    @Override
    public void onInitializeClient() {
        modeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sunborne.mode", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.sunborne"));
        brakeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sunborne.brake", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.sunborne"));

        ClientPlayNetworking.registerGlobalReceiver(SunborneMod.SYNC, (client, handler, buf, sender) -> {
            int id = buf.readVarInt();
            boolean flying = buf.readBoolean();
            int mode = buf.readVarInt();
            float energy = buf.readFloat();
            int recovery = buf.readVarInt();
            client.execute(() -> {
                if (client.world == null || !(client.world.getEntityById(id) instanceof PlayerEntity p)) return;
                var state = ((PowerHolder) p).sunborne$power();
                state.flying = flying;
                // The owner picks the mode; others learn it from the server.
                if (p != client.player) state.mode = FlightMode.byIndex(mode);
                state.solar.load(energy, recovery);
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(SunborneClient::tick);
        HudRenderCallback.EVENT.register((ctx, tickDelta) -> drawHud(ctx));
    }

    private static void tick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) return;
        var state = ((PowerHolder) p).sunborne$power();
        boolean jump = client.currentScreen == null && client.options.jumpKey.isPressed();
        if (tapWindow > 0) tapWindow--;
        // Creative keeps its own double-tap flight.
        if (jump && !jumpWasDown && !p.getAbilities().allowFlying) {
            if (tapWindow > 0) {
                request(!state.flying, state.mode);
                tapWindow = 0;
            } else {
                tapWindow = 7;
            }
        }
        jumpWasDown = jump;
        while (modeKey.wasPressed()) {
            state.mode = state.mode.next();
            request(state.flying, state.mode);
        }
    }

    private static void request(boolean fly, FlightMode mode) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(fly);
        buf.writeVarInt(mode.ordinal());
        ClientPlayNetworking.send(SunborneMod.REQUEST, buf);
    }

    /** Called from TravelMixin. Returns true if flight replaced vanilla movement. */
    public static boolean travel(PlayerEntity player) {
        MinecraftClient client = MinecraftClient.getInstance();
        var state = ((PowerHolder) player).sunborne$power();
        if (player != client.player || !state.flying) return false;

        float forward = client.player.input.movementForward;
        float side = client.player.input.movementSideways;
        Vec3d look = player.getRotationVector();
        double yaw = Math.toRadians(player.getYaw());
        Vec3d left = new Vec3d(Math.cos(yaw), 0, Math.sin(yaw));
        Vec3d wish = look.multiply(forward).add(left.multiply(side));
        if (client.player.input.jumping) wish = wish.add(0, 1, 0);
        if (client.player.input.sneaking) wish = wish.add(0, -1, 0);

        // Sprinting gives one tier of boost; low energy caps speed.
        FlightMode mode = state.mode;
        if (client.options.sprintKey.isPressed() && mode == FlightMode.NORMAL) mode = FlightMode.FAST;
        double max = mode.maxSpeed;
        if (state.solar.energy() < SolarEnergy.MAX * 0.15f) max = Math.min(max, 0.6);

        Vec3d v = player.getVelocity();
        double[] next = FlightPhysics.step(new double[]{v.x, v.y, v.z},
                new double[]{wish.x, wish.y, wish.z}, max, mode.acceleration, brakeKey.isPressed());
        player.setVelocity(next[0], next[1], next[2]);
        player.move(MovementType.SELF, player.getVelocity());
        player.updateLimbs(false);
        return true;
    }

    private static void drawHud(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        var state = ((PowerHolder) client.player).sunborne$power();
        float energy = state.solar.energy();
        int x = 8, y = 8, w = 100;
        ctx.fill(x - 2, y - 2, x + w + 2, y + 8, 0xA0101820);
        int color = energy < 15 ? 0xFFE0503C : 0xFFFFC234;
        ctx.fill(x, y, x + (int) Math.min(w, energy), y + 6, color);
        if (energy > SolarEnergy.MAX) {
            ctx.fill(x, y, x + (int) ((energy - SolarEnergy.MAX) * 4), y + 2, 0xFFFFFFFF);
        }
        String text = (int) energy + "%" + (state.solar.recovery() > 0 ? "  recovering" : "");
        ctx.drawTextWithShadow(client.textRenderer, text, x, y + 11, 0xFFFFFFFF);
        if (state.flying) {
            int speed = (int) Math.round(client.player.getVelocity().length() * 20);
            ctx.drawTextWithShadow(client.textRenderer, state.mode + "  " + speed + " m/s", x, y + 22, 0xFFBFE8FF);
        }
    }
}
