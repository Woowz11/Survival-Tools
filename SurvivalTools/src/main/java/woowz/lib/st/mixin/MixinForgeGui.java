package woowz.lib.st.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ForgeGui.class)
public class MixinForgeGui extends Gui {
    public MixinForgeGui(Minecraft p_232355_, ItemRenderer p_232356_) {
        super(p_232355_, p_232356_);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraftforge/client/gui/overlay/ForgeGui;render(Lnet/minecraft/client/gui/GuiGraphics;F)V")
    private void render(GuiGraphics guiGraphics, float partialTick, CallbackInfo info) {
        info.cancel();
        super.render(guiGraphics,partialTick);
    }
}
