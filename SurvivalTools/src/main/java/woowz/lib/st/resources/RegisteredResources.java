package woowz.lib.st.resources;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.Map;

public class RegisteredResources {
    /* Зарегистрированные блоки */
    public static Map<String, RegistryObject<Block>> BLOCKS = new HashMap<>();
    /* Зарегистрированные предметы */
    public static Map<String, RegistryObject<Item>>  ITEMS  = new HashMap<>();
}
