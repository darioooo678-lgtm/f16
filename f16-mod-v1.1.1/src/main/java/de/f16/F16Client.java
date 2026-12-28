package de.f16;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;

public class F16Client implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(F16Mod.JET, F16Renderer::new);
        KeyMapping fire = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.f16.fire",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, KeyMapping.Category.MISC));
        EntityRendererRegistry.register(F16Mod.MISSILE, MissileRenderer::new);
        ClientEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof F16Entity jet) Minecraft.getInstance().getSoundManager().play(new EngineSound(jet));
        });
        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            while (fire.consumeClick()) {
                if (mc.player != null && mc.player.getVehicle() instanceof F16Entity) ClientPlayNetworking.send(new FirePayload());
            }
            if (mc.player != null && mc.player.getVehicle() instanceof F16Entity jet) {
                var k = mc.player.input.keyPresses;
                jet.faster = k.forward();
                jet.slower = k.backward();
                jet.left = k.left();
                jet.right = k.right();
                jet.up = k.jump();
                jet.down = k.sprint();
            }
        });
        HudElementRegistry.addLast(F16Mod.ID, (g, delta) -> hud(g));
    }

    private static void hud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.player.getVehicle() instanceof F16Entity jet)) return;
        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2, c = 0xFF33FF66;
        g.fill(cx - 30, cy, cx - 8, cy + 1, c);
        g.fill(cx + 8, cy, cx + 30, cy + 1, c);
        g.drawString(mc.font, "SPD " + (int) (jet.speed * 20 * 3.6) + " km/h", cx - 130, cy - 4, c, false);
        g.drawString(mc.font, "ALT " + (int) jet.getY(), cx + 70, cy - 4, c, false);
        g.drawString(mc.font, "HDG " + (int) ((jet.getYRot() % 360 + 540) % 360), cx - 20, cy - 60, c, false);
        g.drawString(mc.font, "THR " + (int) (jet.throttle * 100) + "%" + (jet.throttle > 0.9f ? "  AB" : ""), cx - 130, cy + 10, c, false);
        if (!jet.onGround() && jet.speed < 0.6) g.drawString(mc.font, "STALL", cx - 14, cy + 40, 0xFFFF3333, false);
    }
}
