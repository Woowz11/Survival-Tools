package woowz.lib.st.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woowz.lib.st.code.improved.ST;

@Mixin(Minecraft.class)
public class MixinMinecraft {
    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/Minecraft;renderNames()Z")
    private static void renderNames(CallbackInfoReturnable<Boolean> info) {
        info.cancel();
        Minecraft minecraft = Minecraft.getInstance();
        if(minecraft.player!=null) {
            info.setReturnValue((ST.InCreative(minecraft.player)&&ST.InBuildMode(minecraft.player))||ST.InSpectator(minecraft.player));
        }else{
            info.setReturnValue(false);
        }
    }
}
