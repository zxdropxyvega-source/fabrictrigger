package com.example;

import com.example.mixin.MouseInvoker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class TriggerMod implements ClientModInitializer {
    private static KeyBinding triggerKey;
    private boolean enabled = false;
    private static final int TICKS_PER_CLICK = 5; // 4 CPS
    private int tick = TICKS_PER_CLICK;

    @Override
    public void onInitializeClient() {
        triggerKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fabrictrigger.trigger", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.fabrictrigger"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            while (triggerKey.wasPressed()) {
                enabled = !enabled;
                tick = TICKS_PER_CLICK; // primer golpe sin espera
                client.player.sendMessage(Text.literal("Trigger: " + (enabled ? "ON" : "OFF")), true);
            }

            if (!enabled || client.currentScreen != null) return;

            if (tick < TICKS_PER_CLICK) tick++;

            HitResult hit = client.crosshairTarget;
            if (tick >= TICKS_PER_CLICK && hit != null && hit.getType() == HitResult.Type.ENTITY) {
                long window = client.getWindow().getHandle();
                MouseInvoker mouse = (MouseInvoker) client.mouse;
                mouse.invokeOnMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT, GLFW.GLFW_PRESS, 0);
                mouse.invokeOnMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT, GLFW.GLFW_RELEASE, 0);
                tick = 0;
            }
        });
    }
}
