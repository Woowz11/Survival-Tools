package woowz.lib.st.variables_and_sync.sync;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import woowz.lib.st.code.improved.RL;
import woowz.lib.st.variables_and_sync.actions.CtS_SetPlayerValue;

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

        /* SERVER -> CLIENT */
    }

    public static <MSG> void ClientToServer(MSG msg){
        INSTANCE.send(msg, PacketDistributor.SERVER.noArg());
    }

    public static <MSG> void ServerToClient(ServerPlayer plr, MSG msg){
        INSTANCE.send(msg,PacketDistributor.PLAYER.with(plr));
    }
}
