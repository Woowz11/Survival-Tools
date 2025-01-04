package woowz.lib.st.variables_and_sync.actions;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.event.network.CustomPayloadEvent;
import woowz.lib.st.variables_and_sync.GlobalData;
import woowz.lib.st.variables_and_sync.storage.GlobalDataStorage;

public class StC_GlobalDataStorage extends StC {
    private GlobalDataStorage gds;
    public StC_GlobalDataStorage(GlobalDataStorage gds_){
        super();
        this.gds = gds_;
    }

    public StC_GlobalDataStorage(FriendlyByteBuf buf){
        this(GlobalDataStorage.Decode(buf));
    }

    public void encode(FriendlyByteBuf buf){
        GlobalDataStorage.Encode(buf,gds);
    }

    public void handle(CustomPayloadEvent.Context context){
        context.enqueueWork(()->{
            GlobalData.clientinfo = gds;
        });
        context.setPacketHandled(true);
    }
}
