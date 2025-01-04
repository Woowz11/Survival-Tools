package woowz.lib.st.variables_and_sync;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.NonNullConsumer;
import woowz.lib.st.variables_and_sync.storage.DataStorage;
import woowz.lib.st.variables_and_sync.storage.PermanentPlayerDataStorage;
import woowz.lib.st.variables_and_sync.providers.PermanentPlayerDataProvider;

import java.util.HashMap;
import java.util.Map;

public class PermanentPlayerData {
    public PermanentPlayerDataStorage info = new PermanentPlayerDataStorage();
    public static PermanentPlayerDataStorage clientinfo = new PermanentPlayerDataStorage();
    public static Map<String,PermanentPlayerDataStorage> clientinfos = new HashMap<>();

    /*========================================================================*/

    /* Вызывать каждый раз когда нужно использовать PermanentPlayerData */
    public static void Run(Player player, NonNullConsumer<PermanentPlayerData> func){
        player.getCapability(PermanentPlayerDataProvider.PERMANENT_PLAYER_DATA).ifPresent(func);
    }

    public void copyFrom(PermanentPlayerData old){
        DataStorage.copyFrom(info,old.info);
    }

    public void saveNBTData(CompoundTag tag){
        PermanentPlayerDataStorage.saveNBTData(info,tag);
    }

    public void loadNBTData(CompoundTag tag){
        PermanentPlayerDataStorage.loadNBTData(info,tag);
    }
}
