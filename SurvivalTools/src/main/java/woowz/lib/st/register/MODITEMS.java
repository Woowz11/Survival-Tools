package woowz.lib.st.register;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import woowz.lib.st.code.improved.SC;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.code.customelements.resources.BlockRInfo;
import woowz.lib.st.code.customelements.resources.ItemRInfo;
import woowz.lib.st.resources.RegisteredResources;

import java.util.function.Supplier;

public class MODITEMS {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, BaseConstants.ModID);
    public static void REGISTER(IEventBus bus){ITEMS.register(bus);}

    public static void RegisterItem(ItemRInfo info){
        String ID = info.ID();
        RegisteredResources.INFORMATIONS.put(ID,info);

        RegisteredResources.ITEMS.put(ID,Register_Item(info));
    }

    /*========================================================================*/

    /* Регистрация обычного предмета */
    public static RegistryObject<Item> Register_Item(ItemRInfo info){
        return Register_Item(info,()->new Item(new Item.Properties()));
    }

    /* Регистрация блочного предмета */
    public static RegistryObject<Item> Register_BlockItem(BlockRInfo info, RegistryObject<Block> b){
        RegistryObject<Item> result = Register_Item(info,()->new BlockItem(b.get(),new Item.Properties()));
        if(BaseConstants.DEBUG_CONSOLE_SHOWREGISTER){
            LogUtils.getLogger().info("[РЕГИСТРАЦИЯ <ПРЕДМЕТ (блок)>] Зарегистрирован предмет st:"+info.ID()+" "+info.IDD.Rus);
        }
        RegisteredResources.ITEMS.put(info.ID(),result);
        return result;
    }

    /* Регистрация не обычного предмета */
    public static <T extends Item>RegistryObject<Item> Register_Item(ItemRInfo info, Supplier<T> sup){
        if(BaseConstants.DEBUG_CONSOLE_SHOWREGISTER){
            LogUtils.getLogger().info("[РЕГИСТРАЦИЯ <ПРЕДМЕТ>] Зарегистрирован предмет st:"+info.ID()+" "+info.IDD.Rus);
        }
        return ITEMS.register(info.ID(),sup);
    }
}
