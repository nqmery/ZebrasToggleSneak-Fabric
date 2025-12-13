package eu.sajuk.tsdev.zebrastogglesneak.mixin;

import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import eu.sajuk.tsdev.zebrastogglesneak.ZebrasToggleSneak;

@Mixin(KeyboardInput.class)
public abstract class KeyInputMixin {
    @ModifyArg(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/PlayerInput;<init>(ZZZZZZZ)V"),
            index = 5
    )

    private boolean forceSneak(boolean original) {

        ZebrasToggleSneak ZTS = ZebrasToggleSneak.getInstance();
        if (ZTS == null || !ZTS.isToggleSneakEnabled()) {
            return original; //toggleSneakが無効の場合、元の値を返す
        }

        switch (ZTS.getToggleSneakState()) {
            case hold:
            case toggle:
                return true;
            case disabled:
            case unbound:
            default:
                return false;
        }
    }


}