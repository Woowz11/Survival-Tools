package woowz.lib.st.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CreativeModeTab.Builder.class)
public class MixinCreativeModeTabBuilder {
    @Shadow
    private Component displayName;
    @Shadow @Final
    private int column;
    @Shadow @Final
    private CreativeModeTab.Row row;
    @Shadow
    private CreativeModeTab.Type type;

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/item/CreativeModeTab$Builder;title(Lnet/minecraft/network/chat/Component;)Lnet/minecraft/world/item/CreativeModeTab$Builder;")
    private void title(Component t, CallbackInfoReturnable<CreativeModeTab.Builder> info) {
        info.cancel();
        this.displayName = t;
        if(row.equals(CreativeModeTab.Row.TOP)){
            if(column==6){
                this.type = CreativeModeTab.Type.SEARCH;
            }
            if(column==5){
                this.type = CreativeModeTab.Type.HOTBAR;
            }
        }else{
            if(column==6){
                this.type = CreativeModeTab.Type.INVENTORY;
            }
        }
        info.setReturnValue((CreativeModeTab.Builder)(Object)this);
    }
}
