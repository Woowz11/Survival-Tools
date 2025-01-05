package woowz.lib.st.code.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.code.improved.ST;
import woowz.lib.st.player.PlayerLife;
import woowz.lib.st.variables_and_sync.GlobalData;
import woowz.lib.st.variables_and_sync.PermanentPlayerData;
import woowz.lib.st.variables_and_sync.PlayerData;
import woowz.lib.st.variables_and_sync.actions.StC_GlobalDataStorage;
import woowz.lib.st.variables_and_sync.actions.StC_PlayerDataStorage;
import woowz.lib.st.variables_and_sync.storage.PermanentPlayerDataStorage;
import woowz.lib.st.variables_and_sync.storage.PlayerDataStorage;
import woowz.lib.st.variables_and_sync.sync.ModSync;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = BaseConstants.ModID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModEvents {
    /* Вызывается каждый тик на сервере */
    @SubscribeEvent
    public static void serverTick(TickEvent.ServerTickEvent event) {
        PlayerList players = event.getServer().getPlayerList();
        Map<String,PlayerDataStorage> pds = new HashMap<>();
        for(Player player : players.getPlayers()){
            PlayerData.Run(player,data -> {
                pds.put(player.getDisplayName().getString(),data.info);
            });
        }
        PlayerData.serverinfos = pds;
    }

    /* Вызывается каждый тик у игрока */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event){
        if(ST.IsServer(event.side)){
            Player player = event.player;

            /* Жизнь игрока */
            boolean Buildmode = ST.InBuildMode(event);
            if(!Buildmode && ST.InSurvival(player)){
                PlayerLife.LifeSurvival(player);
            }
            PlayerLife.Life(player,Buildmode);

            /* Обновление переменных у игроков */
            if(player instanceof ServerPlayer){
                GlobalData.Run(player, gd_data -> {
                    PermanentPlayerData.Run(player, ppd_data -> {
                        PlayerData.Run(player, pd_data -> {
                            Map<String, PlayerDataStorage> pds = new HashMap<>();
                            Map<String, PermanentPlayerDataStorage> ppds = new HashMap<>();
                            String nickname = player.getDisplayName().getString();
                            pds.put(nickname,pd_data.info);
                            ppds.put(nickname,ppd_data.info);
                            PlayerList plrs = ((ServerPlayer) player).server.getPlayerList();
                            for(ServerPlayer plr : plrs.getPlayers()){
                                String nickname_ = plr.getDisplayName().getString();
                                if(nickname_!=nickname){
                                    PermanentPlayerData.Run(plr,ppd_data_ -> {
                                        PlayerData.Run(plr,pd_data_ -> {
                                            pds.put(nickname_,pd_data_.info);
                                            ppds.put(nickname_,ppd_data_.info);
                                        });
                                    });
                                }
                            }
                            ModSync.ServerToClient((ServerPlayer) player, new StC_PlayerDataStorage(pds,ppds));
                            ModSync.ServerToClient((ServerPlayer) player, new StC_GlobalDataStorage(gd_data.info));
                        });
                    });
                });
            }
        }
    }

    /* Спавн игрока */
    @SubscribeEvent
    public static void onPlayerSpawn(PlayerEvent.PlayerRespawnEvent event){
        if(ST.IsServer(event.getEntity())){
            boolean Buildmode = ST.InBuildMode(event.getEntity());
            PlayerLife.RespawnPlayer(event.getEntity(),Buildmode);
        }
    }
}
