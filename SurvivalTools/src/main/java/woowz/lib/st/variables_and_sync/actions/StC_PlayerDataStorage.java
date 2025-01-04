package woowz.lib.st.variables_and_sync.actions;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.event.network.CustomPayloadEvent;
import woowz.lib.st.variables_and_sync.PermanentPlayerData;
import woowz.lib.st.variables_and_sync.PlayerData;
import woowz.lib.st.variables_and_sync.storage.PermanentPlayerDataStorage;
import woowz.lib.st.variables_and_sync.storage.PlayerDataStorage;

import java.util.Map;

public class StC_PlayerDataStorage extends StC {
    private Map<String, PlayerDataStorage> pds;
    private Map<String, PermanentPlayerDataStorage> ppds;
    public StC_PlayerDataStorage(Map<String,PlayerDataStorage> pds_, Map<String,PermanentPlayerDataStorage> ppds_){
        super();
        this.pds = pds_;
        this.ppds = ppds_;
    }

    public StC_PlayerDataStorage(FriendlyByteBuf buf){
        this(buf.readMap(FriendlyByteBuf::readUtf,PlayerDataStorage::Decode),buf.readMap(FriendlyByteBuf::readUtf,PermanentPlayerDataStorage::Decode));
    }

    public void encode(FriendlyByteBuf buf){
        buf.writeMap(pds,FriendlyByteBuf::writeUtf,PlayerDataStorage::Encode);
        buf.writeMap(ppds,FriendlyByteBuf::writeUtf,PermanentPlayerDataStorage::Encode);
    }

    public void handle(CustomPayloadEvent.Context context){
        context.enqueueWork(()->{
            String nickname = Minecraft.getInstance().player.getDisplayName().getString();
            PlayerData.clientinfos = pds;
            PermanentPlayerData.clientinfos = ppds;
            PlayerData.clientinfo = pds.get(nickname);
            PermanentPlayerData.clientinfo = ppds.get(nickname);
        });
        context.setPacketHandled(true);
    }
}
