package woowz.lib.st.variables_and_sync.storage;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import woowz.lib.st.code.customelements.custom.LimitedInt;
import woowz.lib.st.code.improved.NBT;
import woowz.lib.st.enums.player.CameraPosition;

public class PermanentPlayerDataStorage extends DataStorage {
    public PermanentPlayerDataStorage(){super("permanentplayer");}

    public LimitedInt DEBUG_DebugOverlay = new LimitedInt(-1,-1, woowz.lib.st.gui.DebugOverlay.MaxDebugOverlayID); /* Отладочный оверлей игрока */

    public CameraPosition DEBUG_Camera = CameraPosition.FirstPerson; /* Положение камеры */

    /*========================================================================*/

    /* Записать */
    public static void Encode(FriendlyByteBuf buf, PermanentPlayerDataStorage target){
        buf.writeInt(target.DEBUG_DebugOverlay.getValue());
        buf.writeEnum(target.DEBUG_Camera);
    }

    /* Прочесть */
    public static PermanentPlayerDataStorage Decode(FriendlyByteBuf buf){
        PermanentPlayerDataStorage result = new PermanentPlayerDataStorage();
        result.DEBUG_DebugOverlay.setValue(buf.readInt());
        result.DEBUG_Camera = buf.readEnum(CameraPosition.class);
        return result;
    }

    /* Записать (NBT) */
    public static void saveNBTData(PermanentPlayerDataStorage target, CompoundTag tag){
        tag.putInt("debugoverlay",target.DEBUG_DebugOverlay.getValue());
        NBT.putEnum(tag,"camera",target.DEBUG_Camera);
    }

    /* Прочесть (NBT) */
    public static void loadNBTData(PermanentPlayerDataStorage target, CompoundTag tag){
        target.DEBUG_DebugOverlay.setValue(tag.getInt("debugoverlay"));
        target.DEBUG_Camera = NBT.getEnum(tag,"camera", CameraPosition.class);
    }
}
