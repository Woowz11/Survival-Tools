package woowz.lib.st.mixin;

import com.mojang.blaze3d.platform.IconSet;
import com.mojang.blaze3d.platform.Window;
import com.mojang.logging.LogUtils;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woowz.lib.st.code.improved.ST;
import woowz.lib.st.variables_and_sync.GlobalData;

import java.io.IOException;

@Mixin(Minecraft.class)
public class MixinMinecraft {
    @Shadow @Final
    private Window window;
    @Shadow @Final
    private VanillaPackResources vanillaPackResources;

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/Minecraft;renderNames()Z")
    private static void renderNames(CallbackInfoReturnable<Boolean> info) {
        info.cancel();
        Minecraft minecraft = Minecraft.getInstance();
        if(minecraft.player!=null) {
            info.setReturnValue((ST.InCreative(minecraft.player)&&ST.InBuildMode(minecraft.player))||ST.InSpectator(minecraft.player));
        }else{
            info.setReturnValue(false);
        }
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/Minecraft;updateTitle()V")
    private void updateTitle(CallbackInfo info) {
        info.cancel();
        String result = "SurvivalTools";

        Minecraft minecraft = (Minecraft)((Object)this);
        if(minecraft.player!=null){
            if(minecraft.level!=null){
                String projectname = GlobalData.clientinfo.ProjectType.name();
                if(projectname.equals("NotSelected")){
                    result += " : Unknown Project";
                }else{
                    result += " : "+projectname;
                }
                if(GlobalData.clientinfo.BuildMode){
                    result += " (Work in progress!)";
                }
                if(minecraft.getSingleplayerServer() != null){
                    result += " ["+(minecraft.getSingleplayerServer().isPublished()?"LAN":"Singleplayer")+"]";
                }
            }
        }

        this.window.setTitle(result);

        try {
            this.window.setIcon(minecraft.getVanillaPackResources(), IconSet.RELEASE);
        } catch (IOException e) {
            LogUtils.getLogger().error("Couldn't set icon", e);
        }
    }
}
