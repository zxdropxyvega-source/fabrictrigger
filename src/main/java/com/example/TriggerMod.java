package com.example;

import com.example.mixin.MouseInvoker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class TriggerMod implements ClientModInitializer {
    private static KeyBinding triggerKey;
    private static KeyBinding totemKey;

    private boolean enabled = false;
    private boolean totemEnabled = false;

    private static final int TICKS_PER_CLICK = 5; // 4 CPS
    private int tick = TICKS_PER_CLICK;
    private int totemCooldown = 0;

    @Override
    public void onInitializeClient() {
        triggerKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fabrictrigger.trigger", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.fabrictrigger"));
        totemKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fabrictrigger.totem", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, "category.fabrictrigger"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            while (triggerKey.wasPressed()) {
                enabled = !enabled;
                tick = TICKS_PER_CLICK;
                client.player.sendMessage(Text.literal("Trigger: " + (enabled ? "ON" : "OFF")), true);
            }
            while (totemKey.wasPressed()) {
                totemEnabled = !totemEnabled;
                client.player.sendMessage(Text.literal("AutoTotem: " + (totemEnabled ? "ON" : "OFF")), true);
            }

            if (totemEnabled) handleTotem(client);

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

    private void handleTotem(MinecraftClient client) {
        if (client.currentScreen != null) return;
        if (totemCooldown > 0) { totemCooldown--; return; }
        if (client.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;

        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                // slots 36-44 = hotbar, boton 40 = swap con la mano izquierda
                client.interactionManager.clickSlot(0, 36 + i, 40, SlotActionType.SWAP, client.player);
                totemCooldown = 3;
                return;
            }
        }
    }
}
