package woowz.lib.st;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import woowz.lib.st.code.register.REGISTER;

@Mod(Base.ModID)
public class SurvivalTools {
    @SuppressWarnings("removal")
    public SurvivalTools() {
        REGISTER.START(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
