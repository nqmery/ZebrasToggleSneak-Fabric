package eu.sajuk.tsdev.zebrastogglesneak;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.StickyKeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class KeyEvents {
    private static KeyBinding keyToggleSneak;
    private static KeyBinding keyToggleSprint;

    public static void register() {
        keyToggleSneak =KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "zebrastogglesneak.key.toggle.sneak",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "zebrastogglesneak.key.categories"
        ));

        keyToggleSprint = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "zebrastogglesneak.key.toggle.sprint",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "zebrastogglesneak.key.categories"
        ));

        // Register tick event to check key bindings
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (keyToggleSneak.wasPressed()) {
                ZebrasToggleSneak.changeToggleSneakState();
            }
            if (keyToggleSprint.wasPressed()) {
                ZebrasToggleSneak.changeToggleSprintState();
            }
        });
    }

}
