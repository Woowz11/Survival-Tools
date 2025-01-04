package woowz.lib.st;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import woowz.lib.st.code.register.REGISTER;
import woowz.lib.st.constants.BaseConstants;

@Mod(BaseConstants.ModID)
public class SurvivalTools {
    @SuppressWarnings("removal")
    public SurvivalTools() {
        REGISTER.START(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
