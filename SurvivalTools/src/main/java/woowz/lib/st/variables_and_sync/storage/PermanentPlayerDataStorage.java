package woowz.lib.st.variables_and_sync.storage;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import woowz.lib.st.code.customelements.custom.LimitedInt;

public class PermanentPlayerDataStorage extends DataStorage {
    public PermanentPlayerDataStorage(){super("permanentplayer");}

    public LimitedInt DebugOverlay = new LimitedInt(-1,-1,1); /* Отладочный оверлей игрока */

    /*========================================================================*/

    /* Записать */
    public static void Encode(FriendlyByteBuf buf, PermanentPlayerDataStorage target){
        buf.writeInt(target.DebugOverlay.getValue());
    }

    /* Прочесть */
    public static PermanentPlayerDataStorage Decode(FriendlyByteBuf buf){
        PermanentPlayerDataStorage result = new PermanentPlayerDataStorage();
        result.DebugOverlay.setValue(buf.readInt());
        return result;
    }

    /* Записать (NBT) */
    public static void saveNBTData(PermanentPlayerDataStorage target, CompoundTag tag){
        tag.putInt("debugoverlay",target.DebugOverlay.getValue());
    }

    /* Прочесть (NBT) */
    public static void loadNBTData(PermanentPlayerDataStorage target, CompoundTag tag){
        target.DebugOverlay.setValue(tag.getInt("debugoverlay"));
    }
}
