package woowz.lib.st.code.improved;

import net.minecraft.nbt.CompoundTag;

public class NBT {
    public static void putEnum(CompoundTag tag, String id, Enum<?> e){
        tag.putString(id,e.name());
    }

    public static <E extends Enum<?>> E getEnum(CompoundTag tag, String id, Class<E> clazz){
        String str = tag.getString(id);
        Enum<?>[] enums = (Enum<?>[])clazz.getEnumConstants();
        Enum<?> result = enums[0];
        for(Enum<?> e : enums){
            if(e.name().equals(str)){
                result = e;
                break;
            }
        }
        return (E)result;
    }
}
