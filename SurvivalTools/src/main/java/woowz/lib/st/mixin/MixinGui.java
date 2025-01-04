package woowz.lib.st.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woowz.lib.st.code.improved.RL;
import woowz.lib.st.gui.DebugOverlay;
import woowz.lib.st.variables_and_sync.PermanentPlayerData;

import javax.annotation.Nullable;

@OnlyIn(Dist.CLIENT)
@Mixin(Gui.class)
public abstract class MixinGui {
    protected final ResourceLocation DEBUG_BACKGROUND = RL.Mod("textures/gui/debugoverlay.png");

    @Shadow
    protected abstract void renderTextureOverlay(GuiGraphics p_282304_, ResourceLocation p_281622_, float p_281504_);
    @Shadow @Final
    protected Minecraft minecraft;
    @Shadow
    protected int screenWidth;
    @Shadow
    protected int screenHeight;
    @Shadow @Final
    protected ChatComponent chat;
    @Shadow
    protected float scopeScale;
    @Shadow @Final
    protected SpectatorGui spectatorGui;
    @Shadow
    protected int tickCount;
    @Shadow @Final
    protected BossHealthOverlay bossOverlay;
    @Shadow @Final
    protected PlayerTabOverlay tabList;
    @Shadow
    protected int titleTime;
    @Shadow
    protected Component title;
    @Shadow
    protected Component overlayMessageString;
    @Shadow
    protected int overlayMessageTime;
    @Shadow
    protected boolean animateOverlayMessageColor;
    @Shadow @Final
    protected SubtitleOverlay subtitleOverlay;
    @Shadow
    protected int titleFadeInTime;
    @Shadow
    protected int titleStayTime;
    @Shadow
    protected int titleFadeOutTime;
    @Shadow
    protected Component subtitle;
    @Shadow
    protected DebugScreenOverlay debugOverlay;

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/gui/Gui;render(Lnet/minecraft/client/gui/GuiGraphics;F)V")
    private void render(GuiGraphics gui, float p_282611_, CallbackInfo info) {
        info.cancel();

        Window window = this.minecraft.getWindow();
        this.screenWidth = gui.guiWidth();
        this.screenHeight = gui.guiHeight();
        Font font = this.getFont();
        RenderSystem.enableBlend();
        if (Minecraft.useFancyGraphics()) {
            this.renderVignette(gui, this.minecraft.getCameraEntity());
        } else {
            RenderSystem.enableDepthTest();
        }

        float f = this.minecraft.getDeltaFrameTime();
        this.scopeScale = Mth.lerp(0.5F * f, this.scopeScale, 1.125F);
        if (this.minecraft.options.getCameraType().isFirstPerson()) {
            this.scopeScale = 0.5F;
        }

        float f1 = Mth.lerp(p_282611_, this.minecraft.player.oSpinningEffectIntensity, this.minecraft.player.spinningEffectIntensity);

        if (this.minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) {
            this.spectatorGui.renderHotbar(gui);
        } else if (!this.minecraft.options.hideGui) {
            this.renderHotbar(p_282611_, gui);
        }

        if (!this.minecraft.options.hideGui) {
            RenderSystem.enableBlend();
            this.renderCrosshair(gui);
            this.minecraft.getProfiler().push("bossHealth");
            this.bossOverlay.render(gui);
            this.minecraft.getProfiler().pop();
            if (this.minecraft.gameMode.canHurtPlayer()) {
                this.renderPlayerHealth(gui);
            }

            RenderSystem.disableBlend();
            int i = this.screenWidth / 2 - 91;

            if (this.minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR) {
                this.renderSelectedItemName(gui);
            } else if (this.minecraft.player.isSpectator()) {
                this.spectatorGui.renderTooltip(gui);
            }
        }

        int i2;
        float f4;
        if (this.minecraft.player.getSleepTimer() > 0) {
            this.minecraft.getProfiler().push("sleep");
            f4 = (float)this.minecraft.player.getSleepTimer();
            float f5 = f4 / 100.0F;
            if (f5 > 1.0F) {
                f5 = 1.0F - (f4 - 100.0F) / 10.0F;
            }

            i2 = (int)(220.0F * f5) << 24 | 1052704;
            gui.fill(RenderType.guiOverlay(), 0, 0, this.screenWidth, this.screenHeight, i2);
            this.minecraft.getProfiler().pop();
        }

        /*this.renderEffects(gui);*/

        if (this.debugOverlay.showDebugScreen()) {
            this.debugOverlay.render(gui);
        }else{
            if (!this.minecraft.options.hideGui) {
                int debugoverlayid = PermanentPlayerData.clientinfo.DebugOverlay.getValue();
                if(debugoverlayid!=-1) {
                    this.renderTextureOverlay(gui,DEBUG_BACKGROUND,1);
                    DebugOverlay.render(gui,debugoverlayid,this.minecraft.player.isShiftKeyDown());
                }
            }
        }

        if (!this.minecraft.options.hideGui) {
            int j2;
            int k2;
            int k1;
            if (this.overlayMessageString != null && this.overlayMessageTime > 0) {
                this.minecraft.getProfiler().push("overlayMessage");
                f4 = (float)this.overlayMessageTime - p_282611_;
                k1 = (int)(f4 * 255.0F / 20.0F);
                if (k1 > 255) {
                    k1 = 255;
                }

                if (k1 > 8) {
                    gui.pose().pushPose();
                    gui.pose().translate((float)(this.screenWidth / 2), (float)(this.screenHeight - 68), 0.0F);
                    i2 = 16777215;
                    if (this.animateOverlayMessageColor) {
                        i2 = Mth.hsvToRgb(f4 / 50.0F, 0.7F, 0.6F) & 16777215;
                    }

                    j2 = k1 << 24 & -16777216;
                    k2 = font.width(this.overlayMessageString);
                    this.drawBackdrop(gui, font, -4, k2, 16777215 | j2);
                    gui.drawString(font, this.overlayMessageString, -k2 / 2, -4, i2 | j2);
                    gui.pose().popPose();
                }

                this.minecraft.getProfiler().pop();
            }

            if (this.title != null && this.titleTime > 0) {
                this.minecraft.getProfiler().push("titleAndSubtitle");
                f4 = (float)this.titleTime - p_282611_;
                k1 = 255;
                if (this.titleTime > this.titleFadeOutTime + this.titleStayTime) {
                    float f6 = (float)(this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime) - f4;
                    k1 = (int)(f6 * 255.0F / (float)this.titleFadeInTime);
                }

                if (this.titleTime <= this.titleFadeOutTime) {
                    k1 = (int)(f4 * 255.0F / (float)this.titleFadeOutTime);
                }

                k1 = Mth.clamp(k1, 0, 255);
                if (k1 > 8) {
                    gui.pose().pushPose();
                    gui.pose().translate((float)(this.screenWidth / 2), (float)(this.screenHeight / 2), 0.0F);
                    RenderSystem.enableBlend();
                    gui.pose().pushPose();
                    gui.pose().scale(4.0F, 4.0F, 4.0F);
                    i2 = k1 << 24 & -16777216;
                    j2 = font.width(this.title);
                    this.drawBackdrop(gui, font, -10, j2, 16777215 | i2);
                    gui.drawString(font, this.title, -j2 / 2, -10, 16777215 | i2);
                    gui.pose().popPose();
                    if (this.subtitle != null) {
                        gui.pose().pushPose();
                        gui.pose().scale(2.0F, 2.0F, 2.0F);
                        k2 = font.width(this.subtitle);
                        this.drawBackdrop(gui, font, 5, k2, 16777215 | i2);
                        gui.drawString(font, this.subtitle, -k2 / 2, 5, 16777215 | i2);
                        gui.pose().popPose();
                    }

                    RenderSystem.disableBlend();
                    gui.pose().popPose();
                }

                this.minecraft.getProfiler().pop();
            }

            //this.subtitleOverlay.render(gui);
            Scoreboard scoreboard = this.minecraft.level.getScoreboard();
            Objective objective = null;
            PlayerTeam playerteam = scoreboard.getPlayersTeam(this.minecraft.player.getScoreboardName());
            if (playerteam != null) {
                DisplaySlot displayslot = DisplaySlot.teamColorToSlot(playerteam.getColor());
                if (displayslot != null) {
                    objective = scoreboard.getDisplayObjective(displayslot);
                }
            }

            Objective objective1 = objective != null ? objective : scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
            if (objective1 != null) {
                this.displayScoreboardSidebar(gui, objective1);
            }

            RenderSystem.enableBlend();
            k2 = Mth.floor(this.minecraft.mouseHandler.xpos() * (double)window.getGuiScaledWidth() / (double)window.getScreenWidth());
            int i1 = Mth.floor(this.minecraft.mouseHandler.ypos() * (double)window.getGuiScaledHeight() / (double)window.getScreenHeight());
            this.minecraft.getProfiler().push("chat");
            this.chat.render(gui, this.tickCount, k2, i1);
            this.minecraft.getProfiler().pop();
            objective1 = scoreboard.getDisplayObjective(DisplaySlot.LIST);
            if (this.minecraft.options.keyPlayerList.isDown() && (!this.minecraft.isLocalServer() || this.minecraft.player.connection.getListedOnlinePlayers().size() > 1 || objective1 != null)) {
                this.tabList.setVisible(true);
                this.tabList.render(gui, this.screenWidth, scoreboard, objective1);
            } else {
                this.tabList.setVisible(false);
            }
        }
    }

    @Shadow
    public void renderVignette(GuiGraphics p_283063_, @Nullable Entity p_283439_) {}
    @Shadow
    public Font getFont() {return null;}
    @Shadow
    public void renderHotbar(float p_283031_, GuiGraphics p_282108_) {}
    @Shadow
    public void renderCrosshair(GuiGraphics p_282828_) {}
    @Shadow
    public void displayScoreboardSidebar(GuiGraphics p_282008_, Objective p_283455_) {}
    @Shadow
    private void renderPlayerHealth(GuiGraphics p_283143_) {}
    @Shadow
    public void renderSelectedItemName(GuiGraphics p_283501_) {}
    @Shadow
    protected void drawBackdrop(GuiGraphics p_282548_, Font p_93041_, int p_93042_, int p_93043_, int p_93044_) {}
}