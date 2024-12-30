package woowz.lib.st.code.register;

import net.minecraftforge.eventbus.api.IEventBus;
import woowz.lib.st.resources.BlockResources;
import woowz.lib.st.resources.CreativeTabsResources;
import woowz.lib.st.resources.ItemResources;

public class REGISTER {
    public static void START(IEventBus bus){
        ItemResources.Resource.forEach(MODITEMS::RegisterItem);
        BlockResources.Resource.forEach(MODBLOCKS::RegisterBlock);

        MODBLOCKS.REGISTER(bus);
        MODITEMS.REGISTER(bus);

        CreativeTabsResources.Register();
    }
}
