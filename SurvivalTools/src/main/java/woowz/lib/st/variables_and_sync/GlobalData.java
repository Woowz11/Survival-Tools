package woowz.lib.st.variables_and_sync;

import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.NonNullConsumer;
import woowz.lib.st.variables_and_sync.providers.GlobalDataProvider;
import woowz.lib.st.variables_and_sync.providers.PlayerDataProvider;
import woowz.lib.st.variables_and_sync.storage.DataStorage;
import woowz.lib.st.variables_and_sync.storage.GlobalDataStorage;
import woowz.lib.st.variables_and_sync.storage.PlayerDataStorage;

import java.util.HashMap;
import java.util.Map;

public class GlobalData {
    public GlobalDataStorage info = new GlobalDataStorage();
    public static GlobalDataStorage clientinfo = new GlobalDataStorage();

    /*========================================================================*/

    /* Вызывать каждый раз когда нужно использовать GlobalData */
    private static void RunInOverworld(Level level, NonNullConsumer<GlobalData> func){
        if(level.dimension().location().toString().equals("minecraft:overworld")){
            level.getCapability(GlobalDataProvider.GLOBAL_DATA).ifPresent(func);
        }else{
            LogUtils.getLogger().error("Не получилось взять информацию GlobalData, потому-что Level ["+level.dimension().location().toString()+"] не является minecraft:overworld!");
        }
    }
    public static void Run(MinecraftServer server, NonNullConsumer<GlobalData> func){
        RunInOverworld((Level)server.overworld(),func);
    }
    public static void Run(Level level, NonNullConsumer<GlobalData> func){
        if(level.getServer()==null){
            RunInOverworld(level,func);
        }else{
            Run(level.getServer(),func);
        }
    }
    public static void Run(Player player, NonNullConsumer<GlobalData> func){
        if(player.getServer()==null){
            Run(player.level(), func);
        }else {
            Run(player.getServer(), func);
        }
    }
    public static void Run(CommandSourceStack css, NonNullConsumer<GlobalData> func){
        Run(css.getServer(),func);
    }

    public void copyFrom(GlobalData old){
        DataStorage.copyFrom(info,old.info);
    }

    public void saveNBTData(CompoundTag tag){
        GlobalDataStorage.saveNBTData(info,tag);
    }

    public void loadNBTData(CompoundTag tag){
        GlobalDataStorage.loadNBTData(info,tag);
    }
}
