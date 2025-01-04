package woowz.lib.st.variables_and_sync.sync;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import woowz.lib.st.code.improved.RL;
import woowz.lib.st.variables_and_sync.actions.CtS_SetGlobalValue;
import woowz.lib.st.variables_and_sync.actions.CtS_SetPlayerValue;
import woowz.lib.st.variables_and_sync.actions.StC_GlobalDataStorage;
import woowz.lib.st.variables_and_sync.actions.StC_PlayerDataStorage;

public class ModSync {
    private static SimpleChannel INSTANCE;

    public static void register(){
        INSTANCE = ChannelBuilder.named(RL.Mod("main"))
                .serverAcceptedVersions((status,version)->true)
                .clientAcceptedVersions((status,version)->true)
                .networkProtocolVersion(1)
                .simpleChannel();

        /* CLIENT -> SERVER */
        INSTANCE.messageBuilder(CtS_SetPlayerValue.class, NetworkDirection.PLAY_TO_SERVER)
                .encoder(CtS_SetPlayerValue::encode)
                .decoder(CtS_SetPlayerValue::new)
                .consumerMainThread(CtS_SetPlayerValue::handle)
                .add();

        INSTANCE.messageBuilder(CtS_SetGlobalValue.class, NetworkDirection.PLAY_TO_SERVER)
                .encoder(CtS_SetGlobalValue::encode)
                .decoder(CtS_SetGlobalValue::new)
                .consumerMainThread(CtS_SetGlobalValue::handle)
                .add();

        /* SERVER -> CLIENT */
        INSTANCE.messageBuilder(StC_PlayerDataStorage.class,NetworkDirection.PLAY_TO_CLIENT)
                .encoder(StC_PlayerDataStorage::encode)
                .decoder(StC_PlayerDataStorage::new)
                .consumerMainThread(StC_PlayerDataStorage::handle)
                .add();

        INSTANCE.messageBuilder(StC_GlobalDataStorage.class,NetworkDirection.PLAY_TO_CLIENT)
                .encoder(StC_GlobalDataStorage::encode)
                .decoder(StC_GlobalDataStorage::new)
                .consumerMainThread(StC_GlobalDataStorage::handle)
                .add();
    }

    public static <MSG> void ClientToServer(MSG msg){
        INSTANCE.send(msg, PacketDistributor.SERVER.noArg());
    }

    public static <MSG> void ServerToClient(ServerPlayer plr, MSG msg){
        INSTANCE.send(msg,PacketDistributor.PLAYER.with(plr));
    }
}
