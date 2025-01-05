package woowz.lib.st.variables_and_sync;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.NonNullConsumer;
import woowz.lib.st.variables_and_sync.providers.PlayerDataProvider;
import woowz.lib.st.variables_and_sync.storage.DataStorage;
import woowz.lib.st.variables_and_sync.storage.PlayerDataStorage;

import java.util.HashMap;
import java.util.Map;

public class PlayerData {
    public PlayerDataStorage info = new PlayerDataStorage();
    /* На клиенте, только для чтения, главный игрок */
    public static PlayerDataStorage clientinfo = new PlayerDataStorage();
    /* На клиенте, только для чтения */
    public static Map<String,PlayerDataStorage> clientinfos = new HashMap<>();
    /* На сервере, только для чтения */
    public static Map<String,PlayerDataStorage> serverinfos = new HashMap<>();

    /*========================================================================*/

    /* Вызывать каждый раз когда нужно использовать PlayerData */
    public static void Run(Player player, NonNullConsumer<PlayerData> func){
        player.getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(func);
    }

    public void copyFrom(PlayerData old){
        DataStorage.copyFrom(info,old.info);
    }

    public void saveNBTData(CompoundTag tag){
        PlayerDataStorage.saveNBTData(info,tag);
    }

    public void loadNBTData(CompoundTag tag){
        PlayerDataStorage.loadNBTData(info,tag);
    }
}
