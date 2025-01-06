package woowz.lib.st.mixin;

import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Explosion.class)
public class MixinExplosion {
    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/level/Explosion;explode()V")
    private void explode(CallbackInfo info) {
        info.cancel();
    }
    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/level/Explosion;finalizeExplosion(Z)V")
    private void finalizeExplosion(boolean b, CallbackInfo info) {
        info.cancel();
    }
}
