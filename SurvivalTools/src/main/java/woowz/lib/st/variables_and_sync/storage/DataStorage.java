package woowz.lib.st.variables_and_sync.storage;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

import java.lang.reflect.Field;

public class DataStorage {
    public final String Type;
    public DataStorage(String type){Type = type;}
    public DataStorage(){this("none");}

    /* Записать */
    public static void Encode(FriendlyByteBuf buf, DataStorage target){}

    /* Прочесть */
    public static DataStorage Decode(FriendlyByteBuf buf){
        DataStorage result = new DataStorage();
        return result;
    }

    /* Записать (NBT) */
    public static void saveNBTData(DataStorage target, CompoundTag tag){}

    /* Прочесть (NBT) */
    public static void loadNBTData(DataStorage target, CompoundTag tag){}

    /* Клонирование данных из Old в Target */
    public static <DS extends DataStorage> void copyFrom(DS target, DS old){
        Field[] fields = old.getClass().getDeclaredFields();
        for(Field f : fields){
            f.setAccessible(true);
            try{
                Field tf = target.getClass().getDeclaredField(f.getName());
                tf.setAccessible(true);
                tf.set(target,f.get(old));
            } catch (NoSuchFieldException | IllegalAccessException e){
                LogUtils.getLogger().error(e.getLocalizedMessage());
            }
        }
    }
}
