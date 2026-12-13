package at.haha007.edenclient.mixin;

import at.haha007.edenclient.callbacks.WorldKeyCallback;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {

    @Inject(at = @At("HEAD"), method = "keyPress", cancellable = true)
    private void onKeyPress(long window, int action, KeyEvent event, CallbackInfo ci) {
        // 1 = press, 0 = release, -1 = repeat
        if (action != 1) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.gui.screen() != null) {
            return;
        }

        if (WorldKeyCallback.EVENT.invoker().onKey(event)) {
            ci.cancel();
        }
    }
}
