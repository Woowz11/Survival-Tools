package woowz.lib.st.mixin;

import com.mojang.blaze3d.platform.IconSet;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woowz.lib.st.code.improved.RL;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

@Mixin(IconSet.class)
public class MixinIconSet {
    @Shadow @Final
    private String[] path;

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lcom/mojang/blaze3d/platform/IconSet;getFile(Lnet/minecraft/server/packs/PackResources;Ljava/lang/String;)Lnet/minecraft/server/packs/resources/IoSupplier;")
    private void getFile(PackResources p_281570_, String p_281345_, CallbackInfoReturnable<IoSupplier<InputStream>> info) throws IOException {
        info.cancel();
        String[] $$2 = (String[]) ArrayUtils.add(this.path, p_281345_);
        Pack pack = Minecraft.getInstance().getResourcePackRepository().getPack("mod_resources");
        if(pack!=null){
            PackResources res = Minecraft.getInstance().getResourcePackRepository().getPack("mod_resources").open();
            String path = "icons/"+p_281345_;
            IoSupplier<InputStream> $$3 = res.getResource(PackType.CLIENT_RESOURCES, RL.Mod(path));
            if ($$3 == null) {
                throw new FileNotFoundException(String.join("/", $$2));
            } else {
                info.setReturnValue($$3);
            }
        }else{
            IoSupplier<InputStream> $$3 = p_281570_.getRootResource($$2);
            if ($$3 == null) {
                throw new FileNotFoundException(String.join("/", $$2));
            } else {
                info.setReturnValue($$3);
            }
        }
    }
}
