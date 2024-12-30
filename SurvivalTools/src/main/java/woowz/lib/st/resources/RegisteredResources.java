package woowz.lib.st.resources;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;
import woowz.lib.st.code.customelements.resources.ItemRInfo;

import java.util.HashMap;
import java.util.Map;

public class RegisteredResources {
    /* Зарегистрированные блоки */
    public static Map<String, RegistryObject<Block>> BLOCKS = new HashMap<>();
    /* Зарегистрированные предметы */
    public static Map<String, RegistryObject<Item>>  ITEMS  = new HashMap<>();
    /* Информации об предметах (и блочных предметах) */
    public static Map<String, ItemRInfo> ITEMS_INFORMATIONS = new HashMap<>();

    /* Получить предмет */
    public static Item GetItem(String id){
        if(ITEMS.containsKey(id)){
            return ITEMS.get(id).get();
        }else{
            LogUtils.getLogger().error("Не найден предмет ["+id+"] в зарегистрированных предметах!");
            return ITEMS.get(ItemResources.ITEM_NOTFOUND).get();
        }
    }
}
