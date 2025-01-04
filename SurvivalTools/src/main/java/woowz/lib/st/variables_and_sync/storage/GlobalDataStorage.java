package woowz.lib.st.variables_and_sync.storage;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public class GlobalDataStorage extends DataStorage {
    public GlobalDataStorage(){super("global");}

    public boolean BuildMode = true; /* Режим стройки на сервере */

    /*========================================================================*/

    /* Записать */
    public static void Encode(FriendlyByteBuf buf, GlobalDataStorage target){
        buf.writeBoolean(target.BuildMode);
    }

    /* Прочесть */
    public static GlobalDataStorage Decode(FriendlyByteBuf buf){
        GlobalDataStorage result = new GlobalDataStorage();
        result.BuildMode = buf.readBoolean();
        return result;
    }

    /* Записать (NBT) */
    public static void saveNBTData(GlobalDataStorage target, CompoundTag tag){
        tag.putBoolean("buildmode",target.BuildMode);
    }

    /* Прочесть (NBT) */
    public static void loadNBTData(GlobalDataStorage target, CompoundTag tag){
        target.BuildMode = tag.getBoolean("buildmode");
    }
}
