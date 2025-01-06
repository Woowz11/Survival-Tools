package woowz.lib.st.player;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.InputEvent;
import woowz.lib.st.resources.KeyMappingResources;
import woowz.lib.st.variables_and_sync.PlayerData;
import woowz.lib.st.variables_and_sync.actions.CtS_SetPlayerValue;
import woowz.lib.st.variables_and_sync.sync.ModSync;

@OnlyIn(Dist.CLIENT)
public class KeyPressActions {
    public static void KeyDown(InputEvent.Key key_info, int key){
        if(KeyMappingResources.KEY_CRAWL.getKey().getValue()==key){
            ModSync.ClientToServer(new CtS_SetPlayerValue(Minecraft.getInstance().player.getUUID(), false, "DoCrawl", ""+!PlayerData.clientinfo.DoCrawl));
        }
    }

    public static void KeyPress(InputEvent.Key key_info, int key){

    }

    public static void KeyUp(InputEvent.Key key_info, int key){

    }
}
