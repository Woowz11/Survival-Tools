package woowz.lib.st.variables_and_sync.storage;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public class PermanentPlayerDataStorage extends DataStorage {
    public PermanentPlayerDataStorage(){super("permanentplayer");}

    /*========================================================================*/

    /* Записать */
    public static void Encode(FriendlyByteBuf buf, PermanentPlayerDataStorage target){
    }

    /* Прочесть */
    public static PermanentPlayerDataStorage Decode(FriendlyByteBuf buf){
        PermanentPlayerDataStorage result = new PermanentPlayerDataStorage();
        return result;
    }

    /* Записать (NBT) */
    public static void saveNBTData(PermanentPlayerDataStorage target, CompoundTag tag){

    }

    /* Прочесть (NBT) */
    public static void loadNBTData(PermanentPlayerDataStorage target, CompoundTag tag){

    }
}
