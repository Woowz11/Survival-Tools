package woowz.lib.st.variables_and_sync.storage;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import woowz.lib.st.code.customelements.custom.LimitedFloat;
import woowz.lib.st.enums.player.STPose;
import woowz.lib.st.code.improved.NBT;

public class PlayerDataStorage extends DataStorage {
    public PlayerDataStorage(){super("player");}

    public LimitedFloat Height = new LimitedFloat(1,0.1f,10f); /* Рост игрока */

    public STPose Pose = STPose.Normal; /* Поза игрока */

    /*========================================================================*/

    /* Записать */
    public static void Encode(FriendlyByteBuf buf, PlayerDataStorage target){
        buf.writeFloat(target.Height.getValue());
        buf.writeEnum(target.Pose);
    }

    /* Прочесть */
    public static PlayerDataStorage Decode(FriendlyByteBuf buf){
        PlayerDataStorage result = new PlayerDataStorage();
        result.Height.setValue(buf.readFloat());
        result.Pose = buf.readEnum(STPose.class);
        return result;
    }

    /* Записать (NBT) */
    public static void saveNBTData(PlayerDataStorage target, CompoundTag tag){
        tag.putFloat("height",target.Height.getValue());
        NBT.putEnum(tag,"pose",target.Pose);
    }

    /* Прочесть (NBT) */
    public static void loadNBTData(PlayerDataStorage target, CompoundTag tag){
        target.Height.setValue(tag.getFloat("height"));
        target.Pose = NBT.getEnum(tag,"pose", STPose.class);
    }
}
