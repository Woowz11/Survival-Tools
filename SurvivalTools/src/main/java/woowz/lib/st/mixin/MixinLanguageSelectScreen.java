package woowz.lib.st.mixin;

import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.screens.LanguageSelectScreen;
import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woowz.lib.st.mixinhelper.ModedLanguageSelectionList;

@Mixin(LanguageSelectScreen.class)
public class MixinLanguageSelectScreen extends OptionsSubScreen {
    private ModedLanguageSelectionList packSelectionList;
    @Mutable @Shadow @Final
    LanguageManager languageManager;

    public MixinLanguageSelectScreen(Screen s, Options o, LanguageManager p_96087_) {
        super(s, o, Component.translatable("options.language.title"));
        this.languageManager = p_96087_;
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/gui/screens/LanguageSelectScreen;init()V")
    protected void init(CallbackInfo info) {
        info.cancel();
        this.packSelectionList = (ModedLanguageSelectionList) this.addRenderableWidget(new ModedLanguageSelectionList(this.minecraft,(LanguageSelectScreen)(Object)this));
        //this.addRenderableWidget(this.options.forceUnicodeFont().createButton(this.options, this.width / 2 - 155, this.height - 38, 150));
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, (p_288243_) -> this.onDone_())
                .bounds(this.width / 2 - (155/2) /*+ 160*/, this.height - 38, 150, 20).build());
    }

    private void onDone_(){
        ModedLanguageSelectionList.Entry $$0 = (ModedLanguageSelectionList.Entry)this.packSelectionList.getSelected();
        if ($$0 != null && !$$0.code.equals(this.languageManager.getSelected())) {
            this.languageManager.setSelected($$0.code);
            this.options.languageCode = $$0.code;
            this.minecraft.reloadResourcePacks();
            this.options.save();
        }

        this.minecraft.setScreen(this.lastScreen);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/gui/screens/LanguageSelectScreen;onDone()V")
    void onDone(CallbackInfo info) {
        info.cancel();
        onDone_();
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/gui/screens/LanguageSelectScreen;keyPressed(III)Z")
    private void keyPressed(int p_289001_, int p_288978_, int p_289021_, CallbackInfoReturnable<Boolean> info) {
        info.cancel();
        boolean result = super.keyPressed(p_289001_, p_288978_, p_289021_);
        if (CommonInputs.selected(p_289001_)) {
            ModedLanguageSelectionList.Entry $$3 = (ModedLanguageSelectionList.Entry)this.packSelectionList.getSelected();
            if ($$3 != null) {
                $$3.select();
                this.onDone_();
                result = true;
            }
        }
        info.setReturnValue(result);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/gui/screens/LanguageSelectScreen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V")
    private void render(GuiGraphics p_283397_, int p_96090_, int p_96091_, float p_96092_, CallbackInfo info) {
        info.cancel();
        super.render(p_283397_, p_96090_, p_96091_, p_96092_);
        p_283397_.drawCenteredString(this.font, this.title, this.width / 2, 16, 16777215);
        //p_283397_.drawCenteredString(this.font, WARNING_LABEL, this.width / 2, this.height - 56, -8355712);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/gui/screens/LanguageSelectScreen;renderBackground(Lnet/minecraft/client/gui/GuiGraphics;IIF)V")
    private void renderBackground(GuiGraphics p_299747_, int p_298705_, int p_297473_, float p_297920_, CallbackInfo info) {
        info.cancel();
        this.renderDirtBackground(p_299747_);
    }
}
