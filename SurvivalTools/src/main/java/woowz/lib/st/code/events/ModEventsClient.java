package woowz.lib.st.code.events;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.player.PlayerLife;

@Mod.EventBusSubscriber(modid = BaseConstants.ModID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ModEventsClient {
    /* Вызывается каждый кадр на клиенте */
    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {
        /*LogUtils.getLogger().info("TICK");
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            LogUtils.getLogger().info("TICK PLAYER + SPEED "+PlayerLife.SpeedMultiply(player));
            player.setSpeed(PlayerLife.SpeedMultiply(player));
        }*/
    }
}
