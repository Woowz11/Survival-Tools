package woowz.lib.st.code.register;

import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.resources.CommandResources;

@Mod.EventBusSubscriber(modid = BaseConstants.ModID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class MODCOMMANDS {
    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event){
        CommandResources.Resource.forEach(register -> {
            register.accept(event.getDispatcher());
        });
    }
}
