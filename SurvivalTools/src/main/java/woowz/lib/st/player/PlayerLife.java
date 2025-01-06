package woowz.lib.st.player;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import woowz.lib.st.enums.player.CameraPosition;
import woowz.lib.st.enums.player.STPose;
import woowz.lib.st.code.improved.ST;
import woowz.lib.st.variables_and_sync.PermanentPlayerData;
import woowz.lib.st.variables_and_sync.PlayerData;
import woowz.lib.st.variables_and_sync.storage.PlayerDataStorage;

public class PlayerLife {
    private static Minecraft minecraft = Minecraft.getInstance();

    /* Респавн игрока */
    public static void RespawnPlayer(Player player, boolean BuildMode){
        PlayerData.Run(player,data->{
            data.info.Height.setValue(1-(float)Math.random()/6);
            player.setPose(Pose.CROUCHING);
        });

        /*if(ST.IsClient(player)){
            List<AbstractClientPlayer> players = Minecraft.getInstance().level.players();
            for(Player plr : players){
                plr.setPose(Pose.CROUCHING);
            }
        }*/
    }

    /* Вызывается каждый тик если игрок в выживании */
    public static void LifeSurvival(Player player){

    }

    /* Вызывается каждый тик */
    public static void Life(Player player, boolean BuildMode){
        PlayerData.Run(player, data -> {
            data.info.Pose = (data.info.DoCrawl?STPose.Crawl:STPose.Normal);
        });
    }

    /* Вызывается каждый тик (на клиенте) */
    public static void LifeClient(Player player){
        minecraft.options.setCameraType(PermanentPlayerData.clientinfo.DEBUG_Camera.equals(CameraPosition.FirstPerson)? CameraType.FIRST_PERSON :PermanentPlayerData.clientinfo.DEBUG_Camera.equals(CameraPosition.ThirdPersonFront)?CameraType.THIRD_PERSON_FRONT:CameraType.THIRD_PERSON_BACK);
        if(PlayerData.clientinfo.Pose==STPose.Crawl){
            player.setPose(Pose.SWIMMING);
        }
    }

    /* Скорость игрока */
    public static float SpeedMultiply(Player player){
        PlayerDataStorage info = PlayerData.serverinfos.get(player.getDisplayName().getString());
        if(info!=null) {
            float result = 1;
            if (ST.InCreative(player)) {
                return result;
            } else {
                return result;
            }
        }
        return 1;
    }

    /* Игрок может бегать? */
    public static boolean CanRun(Player player){
        if(ST.InCreative(player)){
            return true;
        }else{
            return true;
        }
    }

    /* Установить позу игроку */
    public static Pose ResultPose(Player player){
        PlayerDataStorage info = PlayerData.serverinfos.get(player.getDisplayName().getString());
        if(info!=null) {
            STPose stpose = info.Pose;
            if (stpose == STPose.Crawl) {
                return Pose.SWIMMING;
            } else {
                return null;
            }
        }
        return null;
    }
}
