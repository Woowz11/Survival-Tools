package woowz.lib.st.variables_and_sync.sync;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.code.improved.RL;
import woowz.lib.st.variables_and_sync.GlobalData;
import woowz.lib.st.variables_and_sync.PermanentPlayerData;
import woowz.lib.st.variables_and_sync.PlayerData;
import woowz.lib.st.variables_and_sync.providers.GlobalDataProvider;
import woowz.lib.st.variables_and_sync.providers.PlayerDataProvider;
import woowz.lib.st.variables_and_sync.providers.PermanentPlayerDataProvider;

@Mod.EventBusSubscriber(modid = BaseConstants.ModID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class LoadCapabilities {
    /* Добавление данных миру */
    @SubscribeEvent
    public static void onAttachCapabilitiesWorld(AttachCapabilitiesEvent<Level> event){
        if(event.getObject().dimension().location().toString().equals("minecraft:overworld")){
            if(!event.getObject().getCapability(GlobalDataProvider.GLOBAL_DATA).isPresent()){
                event.addCapability(RL.Mod("globaldata"),new GlobalDataProvider());
            }
        }
    }

    /* Добавление данных игроку */
    @SubscribeEvent
    public static void onAttachCapabilitiesEntity(AttachCapabilitiesEvent<Entity> event){
        if(event.getObject() instanceof Player){
            if(!event.getObject().getCapability(PlayerDataProvider.PLAYER_DATA).isPresent()){
                event.addCapability(RL.Mod("playerdata"),new PlayerDataProvider());
            }
            if(!event.getObject().getCapability(PermanentPlayerDataProvider.PERMANENT_PLAYER_DATA).isPresent()){
                event.addCapability(RL.Mod("permanentplayerdata"),new PermanentPlayerDataProvider());
            }
        }
    }

    /* Клонированные данных из PermanentPlayerData после смерти игрока */
    @SubscribeEvent
    public static void onPlayerCloned(PlayerEvent.Clone event){
        if(event.isWasDeath()){
            event.getOriginal().reviveCaps();
            event.getOriginal().getCapability(PermanentPlayerDataProvider.PERMANENT_PLAYER_DATA).ifPresent(oldc -> {
                event.getEntity().getCapability(PermanentPlayerDataProvider.PERMANENT_PLAYER_DATA).ifPresent(newc -> {
                    newc.copyFrom((PermanentPlayerData) oldc);
                });
            });
            event.getOriginal().invalidateCaps();
        }
    }

    /* Регистрация данных */
    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event){
        event.register(GlobalData.class);
        event.register(PlayerData.class);
        event.register(PermanentPlayerData.class);
    }
}
