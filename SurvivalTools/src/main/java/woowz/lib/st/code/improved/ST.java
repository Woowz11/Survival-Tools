package woowz.lib.st.code.improved;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.LogicalSide;
import woowz.lib.st.variables_and_sync.GlobalData;

import java.util.concurrent.atomic.AtomicBoolean;

public class ST {
    /* Майнкрафт */
    public static final Minecraft minecraft = Minecraft.getInstance();

    /* Вызов происходит на стороне клиента? */
    public static boolean IsClient(Level l){
        if(l==null){return true;};
        return l.isClientSide;
    }
    public static boolean IsClient(Player l){
        return IsClient(l.level());
    }
    public static boolean IsClient(LogicalSide l){
        return l.isClient();
    }

    /* Вызов происходит на стороне сервера? */
    public static boolean IsServer(Level l){
        return !IsClient(l);
    }
    public static boolean IsServer(Player l){
        return !IsClient(l.level());
    }
    public static boolean IsServer(LogicalSide l){
        return !IsClient(l);
    }

    /* Игрок в креативе */
    public static boolean InCreative(Player plr){
        return plr.isCreative()||InSpectator(plr);
    }

    /* Игрок в выживании */
    public static boolean InSurvival(Player plr){
        return !InCreative(plr);
    }

    /* Игрок в спектаторе */
    public static boolean InSpectator(Player plr){
        return plr.isSpectator();
    }

    /* Сейчас на сервере режим стройки? */
    public static boolean InBuildMode(Player player){
        AtomicBoolean result = new AtomicBoolean(false);
        if(IsClient(player)){
            result.set(GlobalData.clientinfo.BuildMode);
        }else{
            GlobalData.Run(player, globaldata -> {
                result.set(globaldata.info.BuildMode);
            });
        }
        return result.get();
    }
    public static boolean InBuildMode(TickEvent.PlayerTickEvent event){
        return InBuildMode(event.player);
    }

    /* Сейчас на сервере режим публичного сервера? */
    public static boolean InHostMode(Player player){
        return !InBuildMode(player);
    }
    public static boolean InHostMode(TickEvent.PlayerTickEvent event){
        return !InBuildMode(event);
    }
}
