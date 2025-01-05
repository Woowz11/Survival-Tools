package woowz.lib.st.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class MixinEntity {
    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/Entity;canBeCollidedWith()Z")
    private void canBeCollidedWith(CallbackInfoReturnable<Boolean> info) {
        info.cancel();
        Entity E = (Entity)((Object)this);
        boolean result = false;

        if(E instanceof Player){
            result = true;
        }

        info.setReturnValue(result);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/Entity;canSpawnSprintParticle()Z")
    private void canSpawnSprintParticle(CallbackInfoReturnable<Boolean> info) {
        info.cancel();
        info.setReturnValue(false);
    }

    @Shadow
    protected boolean getSharedFlag(int p_20292_) {return false;}
}
