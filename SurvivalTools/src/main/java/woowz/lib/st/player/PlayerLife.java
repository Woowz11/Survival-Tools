package woowz.lib.st.player;

import net.minecraft.world.entity.player.Player;
import woowz.lib.st.variables_and_sync.PlayerData;

public class PlayerLife {
    /* Респавн игрока */
    public static void RespawnPlayer(Player player, boolean BuildMode){
        PlayerData.Run(player,data->{
            data.info.Height.setValue(1+(((float)Math.random()-0.5f)*2)/6);
        });
    }

    /* Вызывается каждый тик если игрок в выживании */
    public static void LifeSurvival(Player player){

    }

    /* Вызывается каждый тик */
    public static void Life(Player player, boolean BuildMode){

    }
}
