package woowz.lib.st.code.register;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.code.customelements.resources.BlockRInfo;
import woowz.lib.st.resources.RegisteredResources;

import java.util.function.Supplier;

public class MODBLOCKS {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, BaseConstants.ModID);
    public static void REGISTER(IEventBus bus){BLOCKS.register(bus);}

    public static void RegisterBlock(BlockRInfo info){
        BlockBehaviour.Properties bb = BlockBehaviour.Properties.of();
        String ID = info.ID();
        RegisteredResources.ITEMS_INFORMATIONS.put(ID,info);

        RegisteredResources.BLOCKS.put(ID,Register_Block(info,bb));
    }

    /*========================================================================*/

    /* Регистрация обычного блока */
    public static RegistryObject<Block> Register_Block(BlockRInfo info, BlockBehaviour.Properties bb){
        return Register_Block(info,()->new Block(bb));
    }

    /* Регистрация не обычного блока */
    public static <T extends Block> RegistryObject<Block> Register_Block(BlockRInfo info, Supplier<T> sup){
        String ID = info.ID();
        RegistryObject<Block> result = BLOCKS.register(ID,sup);
        MODITEMS.Register_BlockItem(info,result);
        return result;
    }
}
