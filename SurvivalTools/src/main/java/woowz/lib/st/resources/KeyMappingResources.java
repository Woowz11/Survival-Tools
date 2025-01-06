package woowz.lib.st.resources;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class KeyMappingResources {
    public static KeyMapping KEY_CRAWL = new KeyMapping("key.crawl", InputConstants.KEY_C, "key.categories.gameplay");

    public static KeyMapping[] ALL_KEYS = new KeyMapping[]{KEY_CRAWL};
}
