package woowz.lib.st.variables_and_sync.actions;

import com.mojang.logging.LogUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.network.CustomPayloadEvent;
import woowz.lib.st.code.customelements.custom.LimitedFloat;
import woowz.lib.st.code.customelements.custom.LimitedInt;
import woowz.lib.st.variables_and_sync.GlobalData;
import woowz.lib.st.variables_and_sync.PermanentPlayerData;
import woowz.lib.st.variables_and_sync.PlayerData;
import woowz.lib.st.variables_and_sync.actions.extra.ActionCtS_SetValueHelper;
import woowz.lib.st.variables_and_sync.storage.DataStorage;
import woowz.lib.st.variables_and_sync.storage.GlobalDataStorage;
import woowz.lib.st.variables_and_sync.storage.PermanentPlayerDataStorage;
import woowz.lib.st.variables_and_sync.storage.PlayerDataStorage;

import java.lang.reflect.Field;
import java.util.UUID;

public class CtS_SetGlobalValue extends CtS {
    public String ValueName;
    public String Value;

    public CtS_SetGlobalValue(String valuename, String value){
        super();
        ValueName = valuename;
        Value = value;
    }

    public CtS_SetGlobalValue(FriendlyByteBuf buf){
        this(buf.readUtf(),buf.readUtf());
    }

    public void encode(FriendlyByteBuf buf){
        buf.writeUtf(ValueName);
        buf.writeUtf(Value);
    }

    public void handle(CustomPayloadEvent.Context context){
        context.enqueueWork(()->{
            GlobalData.Run(context.getSender(),database -> {
                GlobalDataStorage data = database.info;
                for(Field f : data.getClass().getDeclaredFields()){
                    ActionCtS_SetValueHelper.Do(context.getSender(),f,data,ValueName,Value);
                }
            });
        });
    }
}
