package woowz.lib.st.mixin;

import net.minecraft.client.gui.screens.LoadingDotsText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LoadingDotsText.class)
public class MixinLoadingDotsText {
    private static final String[] FRAMES = new String[]{"|","/","-","\\"};
    private static final long INTERVAL_MS = 100L;

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/gui/screens/LoadingDotsText;get(J)Ljava/lang/String;")
    private static void get(long p_232745_, CallbackInfoReturnable<String> info) {
        info.cancel();
        int $$1 = (int)(p_232745_ / INTERVAL_MS % (long)FRAMES.length);
        info.setReturnValue(FRAMES[$$1]);
    }
}
