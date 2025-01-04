package woowz.lib.st.variables_and_sync.actions;

import com.mojang.logging.LogUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.network.CustomPayloadEvent;
import woowz.lib.st.code.customelements.custom.LimitedFloat;
import woowz.lib.st.code.customelements.custom.LimitedInt;
import woowz.lib.st.variables_and_sync.PermanentPlayerData;
import woowz.lib.st.variables_and_sync.PlayerData;
import woowz.lib.st.variables_and_sync.storage.DataStorage;
import woowz.lib.st.variables_and_sync.storage.PermanentPlayerDataStorage;
import woowz.lib.st.variables_and_sync.storage.PlayerDataStorage;

import java.lang.reflect.Field;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public class CtS_SetPlayerValue extends CtS {
    public UUID Player_UUID;
    public boolean Permanent;
    public String ValueName;
    public String Value;

    public CtS_SetPlayerValue(UUID player_uuid, boolean permanent, String valuename, String value){
        super();
        Player_UUID = player_uuid;
        Permanent = permanent;
        ValueName = valuename;
        Value = value;
    }

    public CtS_SetPlayerValue(FriendlyByteBuf buf){
        this(buf.readUUID(),buf.readBoolean(),buf.readUtf(),buf.readUtf());
    }

    public void encode(FriendlyByteBuf buf){
        buf.writeUUID(Player_UUID);
        buf.writeBoolean(Permanent);
        buf.writeUtf(ValueName);
        buf.writeUtf(Value);
    }

    private <DS extends DataStorage> void StepOne(Player player, Field f, DS data){
        if(f.getName().equals(ValueName)) {
            if (f.getType().getName().equals("woowz.lib.st.code.customelements.custom.LimitedFloat")) {
                try {
                    LimitedFloat lf = (LimitedFloat) f.get(data);
                    f.set(data, lf.setValueNew(Float.parseFloat(Value)));
                } catch (RuntimeException | IllegalAccessException e) {
                    LogUtils.getLogger().error(e.getLocalizedMessage());
                }
            }
            if (f.getType().getName().equals("woowz.lib.st.code.customelements.custom.LimitedInt")) {
                try {
                    LimitedInt li = (LimitedInt) f.get(data);
                    f.set(data, li.setValueNew(Integer.parseInt(Value)));
                } catch (RuntimeException | IllegalAccessException e) {
                    LogUtils.getLogger().error(e.getLocalizedMessage());
                }
            }

            if(f.getName().equals("Height")){
                player.setPose(Pose.CROUCHING);
            }
        }
    }

    public void handle(CustomPayloadEvent.Context context){
        context.enqueueWork(()->{
            ServerPlayer player = context.getSender().getServer().getPlayerList().getPlayer(Player_UUID);
            if(Permanent){
                PermanentPlayerData.Run(player,database -> {
                    PermanentPlayerDataStorage data = database.info;
                    for(Field f : data.getClass().getDeclaredFields()){
                        StepOne(player,f,data);
                    }
                });
            }else{
                PlayerData.Run(player,database -> {
                    PlayerDataStorage data = database.info;
                    for(Field f : data.getClass().getDeclaredFields()){
                        StepOne(player,f,data);
                    }
                });
            }
        });
    }
}
