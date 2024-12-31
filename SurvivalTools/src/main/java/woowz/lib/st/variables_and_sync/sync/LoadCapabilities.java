package woowz.lib.st.variables_and_sync.sync;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import woowz.lib.st.Base;
import woowz.lib.st.code.improved.RL;
import woowz.lib.st.variables_and_sync.PlayerData;
import woowz.lib.st.variables_and_sync.providers.PlayerDataProvider;

@Mod.EventBusSubscriber(modid = Base.ModID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class LoadCapabilities {
    @SubscribeEvent
    public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event){
        if(event.getObject() instanceof Player){
            if(!event.getObject().getCapability(PlayerDataProvider.PLAYER_DATA).isPresent()){
                event.addCapability(RL.Mod("playerdata"),new PlayerDataProvider());
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event){
        event.register(PlayerData.class);
    }
}
