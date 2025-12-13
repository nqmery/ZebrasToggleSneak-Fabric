package eu.sajuk.tsdev.zebrastogglesneak.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyboardInput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import eu.sajuk.tsdev.zebrastogglesneak.ZebrasToggleSneak;

@Mixin(KeyboardInput.class)
public abstract class KeyInputMixin {
    @Inject(
            method = "tick",
            at = @At("TAIL")
    )
    public void tick(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        ZebrasToggleSneak ZTS = ZebrasToggleSneak.getInstance();
        if (ZTS == null || !ZTS.isToggleSneakEnabled()) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }

        switch (ZTS.getToggleSneakState()) {
            case hold:
            case toggle:
                client.player.input.sneaking = true;
                break;
            case disabled:
            case unbound:
            default:
                client.player.input.sneaking = false;
                break;
        }
    }
}
