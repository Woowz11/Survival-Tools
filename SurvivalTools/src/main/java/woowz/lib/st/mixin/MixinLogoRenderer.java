package woowz.lib.st.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LogoRenderer.class)
public class MixinLogoRenderer {
    @Shadow @Final
    public static ResourceLocation MINECRAFT_LOGO;
    @Shadow @Final
    private boolean keepLogoThroughFade;

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/gui/components/LogoRenderer;renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IFI)V")
    private void renderLogo(GuiGraphics p_281856_, int p_281512_, float p_281290_, int p_282296_, CallbackInfo info) {
        info.cancel();
        p_281856_.setColor(1.0F, 1.0F, 1.0F, this.keepLogoThroughFade ? 1.0F : p_281290_);
        int $$4 = p_281512_ / 2 - 128;
        p_281856_.blit(MINECRAFT_LOGO, $$4, p_282296_, 0.0F, 0.0F, 256, 64, 256, 64);
    }
}
