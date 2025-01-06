package woowz.lib.st.code.events;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.player.KeyPressActions;
import woowz.lib.st.player.PlayerLife;

@Mod.EventBusSubscriber(modid = BaseConstants.ModID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ModEventsClient {
    /* Вызывается каждый кадр на клиенте */
    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {
        PlayerLife.LifeClient(Minecraft.getInstance().player);
    }

    /* Вызывается каждый кадр и при нажатии клавиши */
    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event){
        Minecraft minecraft = Minecraft.getInstance();
        if(minecraft.screen instanceof ChatScreen){
            return;
        }

        int key = event.getKey();
        int action = event.getAction();
        switch (action){
            case 0:
                KeyPressActions.KeyUp(event,key);
                KeyPressActions.KeyPress(event,key);
                break;
            case 1:
                KeyPressActions.KeyDown(event,key);
                break;
            case 2:
                KeyPressActions.KeyPress(event,key);
                break;
            default:
                break;
        }
    }
}
