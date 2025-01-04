package woowz.lib.st.variables_and_sync.storage;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import woowz.lib.st.code.enums.main.Project;

public class GlobalDataStorage extends DataStorage {
    public GlobalDataStorage(){super("global");}

    public boolean BuildMode = true;                  /* Режим стройки на сервере */
    public Project ProjectType = Project.NotSelected; /* Выбранный проект */

    /*========================================================================*/

    /* Записать */
    public static void Encode(FriendlyByteBuf buf, GlobalDataStorage target){
        buf.writeBoolean(target.BuildMode);
        buf.writeEnum(target.ProjectType);
    }

    /* Прочесть */
    public static GlobalDataStorage Decode(FriendlyByteBuf buf){
        GlobalDataStorage result = new GlobalDataStorage();
        result.BuildMode = buf.readBoolean();
        result.ProjectType = buf.readEnum(Project.class);
        return result;
    }

    /* Записать (NBT) */
    public static void saveNBTData(GlobalDataStorage target, CompoundTag tag){
        tag.putBoolean("buildmode",target.BuildMode);
        tag.putString("projecttype",target.ProjectType.name());
    }

    /* Прочесть (NBT) */
    public static void loadNBTData(GlobalDataStorage target, CompoundTag tag){
        target.BuildMode = tag.getBoolean("buildmode");
        target.ProjectType = Project.valueOf(tag.getString("projecttype"));
    }
}
