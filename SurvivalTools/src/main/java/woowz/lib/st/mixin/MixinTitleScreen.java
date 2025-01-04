package woowz.lib.st.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.gui.ModListScreen;
import net.minecraftforge.client.gui.TitleScreenModUpdateIndicator;
import net.minecraftforge.internal.BrandingControl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woowz.lib.st.code.improved.SC;
import woowz.lib.st.constants.BaseConstants;

import java.util.Iterator;
import java.util.Objects;

@Mixin(TitleScreen.class)
public class MixinTitleScreen extends Screen {
    protected MixinTitleScreen(Component p_96550_) {
        super(p_96550_);
    }

    private static final Component COPYRIGHT_TEXT = SC.Default(BaseConstants.License);

    @Shadow @Final
    private PanoramaRenderer panorama;
    @Shadow @Final
    private boolean fading;
    @Shadow
    private long fadeInStart;
    @Shadow @Final
    private static ResourceLocation PANORAMA_OVERLAY;
    @Shadow @Final
    private LogoRenderer logoRenderer;

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/gui/screens/TitleScreen;init()V")
    private void init(CallbackInfo info) {
        info.cancel();
        int i = this.font.width(COPYRIGHT_TEXT);
        int j = this.width - i - 2;
        int k = 1;
        int l = this.height / 4 + 48;
        Button modButton = null;
        this.createNormalMenuOptions(l, 24);
        modButton = (Button)this.addRenderableWidget(Button.builder(Component.translatable("fml.menu.mods"), (p_280830_) -> {
            this.minecraft.setScreen(new ModListScreen(this));
        }).pos(this.width / 2 - 100, l + 48).size(98, 20).build());

        SpriteIconButton spriteiconbutton = (SpriteIconButton)this.addRenderableWidget(CommonButtons.language(20, (p_280838_) -> {
            this.minecraft.setScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()));
        }, true));
        spriteiconbutton.setPosition(this.width / 2 - 124, l + 72 + 12);
        this.addRenderableWidget(Button.builder(Component.translatable("menu.options"), (p_280831_) -> {
            this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options));
        }).bounds(this.width / 2 - 100, l + 72 + 12, 98, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("menu.quit"), (p_280835_) -> {
            this.minecraft.stop();
        }).bounds(this.width / 2 + 2, l + 72 + 12, 98, 20).build());
        SpriteIconButton spriteiconbutton1 = (SpriteIconButton)this.addRenderableWidget(CommonButtons.accessibility(20, (p_280834_) -> {
            this.minecraft.setScreen(new AccessibilityOptionsScreen(this, this.minecraft.options));
        }, true));
        spriteiconbutton1.setPosition(this.width / 2 + 104, l + 72 + 12);
        this.addRenderableWidget(new PlainTextButton(j, this.height - 10, i, 10, COPYRIGHT_TEXT, (p_280834_) -> {
            this.minecraft.setScreen(new CreditsAndAttributionScreen(this));
        }, this.font));

        /*if (!this.minecraft.is64Bit()) {
            this.warningLabel = new TitleScreen.WarningLabel(this.font, MultiLineLabel.create(this.font, Component.translatable("title.32bit.deprecation"), 350, 2), this.width / 2, l - 24);
        }*/

    }

    private void createNormalMenuOptions(int p_96764_, int p_96765_) {
        this.addRenderableWidget(Button.builder(Component.translatable("menu.singleplayer"), (p_280833_) -> {
            this.minecraft.setScreen(new SelectWorldScreen(this));
        }).bounds(this.width / 2 - 100, p_96764_, 200, 20).build());
        Component component = this.getMultiplayerDisabledReason();
        boolean flag = component == null;
        Tooltip tooltip = component != null ? Tooltip.create(component) : null;
        ((Button)this.addRenderableWidget(Button.builder(Component.translatable("menu.multiplayer"), (p_210872_) -> {
            Screen screen = this.minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this);
            this.minecraft.setScreen((Screen)screen);
        }).bounds(this.width / 2 - 100, p_96764_ + p_96765_ * 1, 200, 20).tooltip(tooltip).build())).active = flag;
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/gui/screens/TitleScreen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V")
    private void render(GuiGraphics p_282860_, int p_281753_, int p_283539_, float p_282628_,CallbackInfo info) {
        info.cancel();
        if (this.fadeInStart == 0L && this.fading) {
            this.fadeInStart = Util.getMillis();
        }

        float f = this.fading ? (float)(Util.getMillis() - this.fadeInStart) / 1000.0F : 1.0F;
        this.panorama.render(p_282628_, Mth.clamp(f, 0.0F, 1.0F));
        RenderSystem.enableBlend();
        p_282860_.setColor(1.0F, 1.0F, 1.0F, this.fading ? (float)Mth.ceil(Mth.clamp(f, 0.0F, 1.0F)) : 1.0F);
        p_282860_.blit(PANORAMA_OVERLAY, 0, 0, this.width, this.height, 0.0F, 0.0F, 16, 128, 16, 128);
        p_282860_.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        float f1 = this.fading ? Mth.clamp(f - 1.0F, 0.0F, 1.0F) : 1.0F;
        this.logoRenderer.renderLogo(p_282860_, this.width, f1);
        int i = Mth.ceil(f1 * 255.0F) << 24;
        if ((i & -67108864) != 0) {
            BrandingControl.forEachLine(true, true, (brdline, brd) -> {
                Font var10001 = this.font;
                int var10004 = this.height;
                int var10006 = brdline;
                Objects.requireNonNull(this.font);
                p_282860_.drawString(var10001, brd, 2, var10004 - (10 + var10006 * (9 + 1)), 16777215 | i);
            });
            BrandingControl.forEachAboveCopyrightLine((brdline, brd) -> {
                Font var10001 = this.font;
                int var10003 = this.width - this.font.width(brd);
                int var10004 = this.height;
                int var10006 = brdline + 1;
                Objects.requireNonNull(this.font);
                p_282860_.drawString(var10001, brd, var10003, var10004 - (10 + var10006 * (9 + 1)), 16777215 | i);
            });
            Iterator var9 = this.children().iterator();

            while(var9.hasNext()) {
                GuiEventListener guieventlistener = (GuiEventListener)var9.next();
                if (guieventlistener instanceof AbstractWidget) {
                    ((AbstractWidget)guieventlistener).setAlpha(f1);
                }
            }

            super.render(p_282860_, p_281753_, p_283539_, p_282628_);
        }
    }

    @Shadow
    private Component getMultiplayerDisabledReason() {return null;}
}
