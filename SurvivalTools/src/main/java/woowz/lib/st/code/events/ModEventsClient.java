package woowz.lib.st.code.events;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import woowz.lib.st.constants.BaseConstants;

@Mod.EventBusSubscriber(modid = BaseConstants.ModID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ModEventsClient {
}
