package eu.sajuk.tsdev.zebrastogglesneak.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyboardInput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static eu.sajuk.tsdev.zebrastogglesneak.ZebrasToggleSneak.toggleSneak;
import static eu.sajuk.tsdev.zebrastogglesneak.ZebrasToggleSneak.toggleSneakState;

@Mixin(KeyboardInput.class)
public abstract class KeyInputMixin {
    @Inject(
            method = "tick",
            at = @At("TAIL")
    )
    public void tick(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if(toggleSneak) {
            switch (toggleSneakState) {
                case hold:
                    client.player.input.sneaking = true;
                    break;
                case toggle:
                    client.player.input.sneaking = true;
                    break;
                case disabled:
                    client.player.input.sneaking = false;
                    break;
                case unbound:
                    client.player.input.sneaking = false;
                    break;
            }
        }
    }
}
