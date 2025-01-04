package woowz.lib.st.register;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.code.customelements.resources.BlockRInfo;
import woowz.lib.st.customminecraft.block.STBlock;
import woowz.lib.st.customminecraft.block.STBlockSlab;
import woowz.lib.st.customminecraft.block.STBlockStairs;
import woowz.lib.st.resources.RegisteredResources;

import java.util.function.Supplier;

public class MODBLOCKS {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, BaseConstants.ModID);
    public static void REGISTER(IEventBus bus){BLOCKS.register(bus);}

    public static void RegisterBlock(BlockRInfo info){
        BlockBehaviour.Properties bb = BlockBehaviour.Properties.of();
        String ID = info.ID();
        RegisteredResources.INFORMATIONS.put(ID,info);

        RegisteredResources.BLOCKS.put(ID,Register_Block(info,bb));
        if(info.BInfo.BlockShapes.Slab){
            BlockRInfo info_slab = info.MakeToSlab();
            RegisteredResources.BLOCKS.put(info_slab.ID(),Register_Slab(info_slab,bb));
        }
        if(info.BInfo.BlockShapes.Stairs){
            BlockRInfo info_stairs = info.MakeToStairs();
            RegisteredResources.BLOCKS.put(info_stairs.ID(),Register_Stairs(info_stairs,bb));
        }
    }

    /*========================================================================*/

    /* Регистрация обычного блока */
    public static RegistryObject<Block> Register_Block(BlockRInfo info, BlockBehaviour.Properties bb){
        return Register_Block(info,()->new STBlock(bb));
    }

    /* Регистрация полублока */
    public static RegistryObject<Block> Register_Slab(BlockRInfo info, BlockBehaviour.Properties bb){
        return Register_Block(info,()->new STBlockSlab(bb));
    }

    /* Регистрация ступенек */
    public static RegistryObject<Block> Register_Stairs(BlockRInfo info, BlockBehaviour.Properties bb){
        return Register_Block(info,()->new STBlockStairs(bb));
    }

    /* Регистрация не обычного блока */
    public static <T extends Block> RegistryObject<Block> Register_Block(BlockRInfo info, Supplier<T> sup){
        String ID = info.ID();
        if(BaseConstants.DEBUG_CONSOLE_SHOWREGISTER){
            LogUtils.getLogger().info("[РЕГИСТРАЦИЯ <БЛОК>] Зарегистрирован блок st:"+ID+" "+info.IDD.Rus);
        }
        RegistryObject<Block> result = BLOCKS.register(ID,sup);
        MODITEMS.Register_BlockItem(info,result);
        return result;
    }
}
