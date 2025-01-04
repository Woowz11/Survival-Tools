package woowz.lib.st.code.improved;

import net.minecraft.resources.ResourceLocation;
import woowz.lib.st.constants.BaseConstants;

public class RL {
    public static ResourceLocation Default(String path){
        return new ResourceLocation(ResourceLocation.DEFAULT_NAMESPACE,path);
    }
    public static ResourceLocation Mod(String Path){
        return new ResourceLocation(BaseConstants.ModID,Path);
    }
}
