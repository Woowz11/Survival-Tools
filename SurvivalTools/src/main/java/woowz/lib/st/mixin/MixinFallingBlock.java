package woowz.lib.st.mixin;

import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FallingBlock.class)
public class MixinFallingBlock {
    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/level/block/FallingBlock;isFree(Lnet/minecraft/world/level/block/state/BlockState;)Z")
    private static void isFree(BlockState bs, CallbackInfoReturnable<Boolean> info) {
        info.cancel();
        info.setReturnValue(false);
    }
}
