package woowz.lib.st.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import woowz.lib.st.code.improved.ST;
import woowz.lib.st.variables_and_sync.PlayerData;

import java.util.List;

public class PlayerLife {
    /* Респавн игрока */
    public static void RespawnPlayer(Player player, boolean BuildMode){
        PlayerData.Run(player,data->{
            data.info.Height.setValue(1+(float)Math.random()/6);
            player.setPose(Pose.CROUCHING);
        });

        if(ST.IsClient(player)){
            List<AbstractClientPlayer> players = Minecraft.getInstance().level.players();
            for(Player plr : players){
                plr.setPose(Pose.CROUCHING);
            }
        }
    }

    /* Вызывается каждый тик если игрок в выживании */
    public static void LifeSurvival(Player player){

    }

    /* Вызывается каждый тик */
    public static void Life(Player player, boolean BuildMode){

    }
}
