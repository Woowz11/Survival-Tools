package woowz.lib.st.code.improved;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.lang.reflect.Field;

public class Private {
    public static Logger L = LogUtils.getLogger();

    public static Class<?>[] GetClassFromArgs(Object... Args){
        Class<?>[] result = new Class<?>[Args.length];
        for(int i = 0; i < Args.length; i++){
            result[i] = Args[i].getClass();
        }
        return result;
    }

    /*Получить приватную переменную*/
    public static <T> T Get(Object Comp, String ValueName, Class<T> fieldType){
        try {
            Field ClassField = Comp.getClass().getDeclaredField(ValueName);
            ClassField.setAccessible(true);
            Object value = ClassField.get(Comp);
            if (fieldType.isPrimitive()) {
                if(fieldType.getName().equals("boolean")) {
                    return (T)(Boolean)value;
                } else if (fieldType.getName().equals("long")) {
                    return (T)(Long)value;
                } else if (fieldType.getName().equals("int")) {
                    return (T)(Integer)value;
                } else if (fieldType.getName().equals("float")) {
                    return (T)(Float)value;
                } else if (fieldType.getName().equals("double")) {
                    return (T)(Double)value;
                }else{
                    L.error("Can't get PRIMITIVE private value ({}): {}", fieldType.getName(),value.toString());
                    return fieldType.cast(value);
                }
            } else {
                return fieldType.cast(value);
            }
        } catch (NoSuchFieldException | IllegalAccessException e){
            L.error("Can't get private value ({}): {} [{}]", fieldType.getName(), e.getMessage(), e.toString());
            return null;
        }
    }

    /*Установить приватную переменную*/
    public static <T> void Set(Object Comp, String ValueName, T Value){
        try {
            Field ClassField = Comp.getClass().getDeclaredField(ValueName);
            ClassField.setAccessible(true);
            ClassField.set(Comp,Value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            L.error("Can't set private value ({}): {} [{}]", Value.getClass().getName(), e.getMessage(), e.toString());
        }
    }
}
