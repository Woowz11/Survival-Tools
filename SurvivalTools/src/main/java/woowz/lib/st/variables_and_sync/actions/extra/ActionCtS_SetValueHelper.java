package woowz.lib.st.variables_and_sync.actions.extra;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import woowz.lib.st.code.customelements.custom.LimitedFloat;
import woowz.lib.st.code.customelements.custom.LimitedInt;
import woowz.lib.st.variables_and_sync.storage.DataStorage;

import java.lang.reflect.Field;

public class ActionCtS_SetValueHelper {
    public static <DS extends DataStorage> void Do(Player player, Field f, DS data, String ValueName, String Value){
        if(f.getName().equals(ValueName)) {
            try {
                if(f.getType().getName().equals("boolean")){
                    f.set(data,Value.equals("true")||Value.equals("True"));
                }
                if (f.getType().getName().equals("woowz.lib.st.code.customelements.custom.LimitedFloat")) {
                    LimitedFloat lf = (LimitedFloat) f.get(data);
                    f.set(data, lf.setValueNew(Float.parseFloat(Value)));
                }
                if (f.getType().getName().equals("woowz.lib.st.code.customelements.custom.LimitedInt")) {
                    LimitedInt li = (LimitedInt) f.get(data);
                    f.set(data, li.setValueNew(Integer.parseInt(Value)));
                }
                if(f.getType().getName().contains("woowz.lib.st.code.enums.")){
                    Enum<?>[] enums = (Enum<?>[])f.getType().getEnumConstants();
                    Enum<?> result = enums[0];
                    for(Enum<?> e : enums){
                        if(e.name().equals(Value)){
                            result = e;
                            break;
                        }
                    }
                    f.set(data,result);
                }
            } catch (RuntimeException | IllegalAccessException e) {
                LogUtils.getLogger().error(e.getLocalizedMessage());
            }

            if(f.getName().equals("Height")){
                player.setPose(Pose.CROUCHING);
            }
        }
    }
}
