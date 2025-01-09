package woowz.lib.st.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.controls.ControlsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.ModListScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public class MixinOptionsScreen extends Screen {

    private static final Component TITLE_SOUNDS = Component.translatable("options.sounds");
    private static final Component TITLE_VIDEO = Component.translatable("options.video");
    private static final Component TITLE_CONTROLS = Component.translatable("options.controls");
    private static final Component TITLE_LANGUAGE = Component.translatable("options.language");
    private static final Component TITLE_CHAT = Component.translatable("options.chat");
    private static final Component TITLE_ACCESSIBILITY = Component.translatable("options.accessibility");
    private static final Component TITLE_CREDITS_AND_ATTRIBUTION = Component.translatable("options.credits_and_attribution");
    private static final Component TITLE_MODS = Component.translatable("fml.menu.mods");

    @Shadow @Final
    private Screen lastScreen;

    protected MixinOptionsScreen(Component p_96550_) {
        super(p_96550_);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/gui/screens/OptionsScreen;init()V")
    private void init(CallbackInfo info) {
        info.cancel();

        OptionsScreen OS = (OptionsScreen)(Object)this;

        int height = OS.height;
        int width = OS.width;

        Minecraft minecraft = Minecraft.getInstance();
        Options options = minecraft.options;

        GridLayout gridlayout = new GridLayout();
        gridlayout.defaultCellSetting().paddingHorizontal(5).paddingBottom(4).alignHorizontallyCenter();
        GridLayout.RowHelper grid = gridlayout.createRowHelper(2);
        
        grid.addChild(options.fov().createButton(minecraft.options, 0, 0, 150));
        grid.addChild(openScreenButton_(TITLE_CONTROLS, new ControlsScreen(OS, options)));
        
        grid.addChild(SpacerElement.height(26), 2);
        
        grid.addChild(openScreenButton_(TITLE_VIDEO, new VideoSettingsScreen(OS, options)));
        grid.addChild(openScreenButton_(TITLE_SOUNDS, new SoundOptionsScreen(OS, options)));
        grid.addChild(openScreenButton_(TITLE_MODS, new ModListScreen(OS)));
        grid.addChild(openScreenButton_(TITLE_LANGUAGE, new LanguageSelectScreen(OS, options, minecraft.getLanguageManager())));
        grid.addChild(openScreenButton_(TITLE_CHAT, new ChatOptionsScreen(OS, options)));
        grid.addChild(openScreenButton_(TITLE_ACCESSIBILITY, new AccessibilityOptionsScreen(OS, options)));
        grid.addChild(openScreenButton_(TITLE_CREDITS_AND_ATTRIBUTION, new CreditsAndAttributionScreen(OS)));
        
        grid.addChild(Button.builder(CommonComponents.GUI_DONE, (p_280809_) -> minecraft.setScreen(this.lastScreen)).width(200).build(), 2, grid.newCellSettings().paddingTop(6));
        gridlayout.arrangeElements();
        FrameLayout.alignInRectangle(gridlayout, 0, height / 6 - 12, width, height, 0.5F, 0.0F);

        gridlayout.visitWidgets(this::RENDERTHATBITCH/*this::addRenderableWidget*/);
    }

    private <T extends GuiEventListener & Renderable & NarratableEntry> T RENDERTHATBITCH(T p_169406_){
        this.renderables.add((Renderable)p_169406_);
        return this.addWidget(p_169406_);
    }

    private static <S extends Screen> Button openScreenButton_(Component title, S s) {
        return Button.builder(title, (p_280808_) -> {
            Minecraft.getInstance().setScreen(s);
        }).build();
    }
}
