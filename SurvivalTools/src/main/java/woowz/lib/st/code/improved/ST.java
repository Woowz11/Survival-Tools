package woowz.lib.st.code.improved;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.LogicalSide;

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
        return plr.isCreative()||plr.isSpectator();
    }

    /* Игрок в выживании */
    public static boolean InSurvival(Player plr){
        return !InCreative(plr);
    }
}
