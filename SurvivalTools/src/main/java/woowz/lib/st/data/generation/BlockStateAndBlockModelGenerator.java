package woowz.lib.st.data.generation;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ModelBuilder;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import woowz.lib.st.Base;
import woowz.lib.st.code.customelements.resources.BlockRInfo;
import woowz.lib.st.code.improved.RL;
import woowz.lib.st.resources.BlockResources;
import woowz.lib.st.resources.RegisteredResources;

import java.util.HashMap;
import java.util.Map;

public class BlockStateAndBlockModelGenerator extends BlockStateProvider {
    public BlockStateAndBlockModelGenerator(PackOutput output, ExistingFileHelper efh){
        super(output, Base.ModID, efh);
    }

    private ModelFile GetModel(String ID){
        return (ModelFile)CustomModels.get(ID);
    }
    private static final Map<String, ModelBuilder<?>> CustomModels = new HashMap<>();

    private Block GetBlock(String ID){
        return RegisteredResources.BLOCKS.get(ID).get();
    }

    /*========================================================================*/

    /* Регистрация block models */
    private void RegisterModel(BlockRInfo info){
        CustomModels.put(info.ID(),this.models().singleTexture(info.ID(), RL.Default("block/cube_all"),"all",RL.Mod(info.OInfo.Texture.MainTexture)));
    }

    /* Регистрация blockstates */
    private void RegisterBlockState(BlockRInfo info){
        this.simpleBlock(GetBlock(info.ID()),GetModel(info.ID()));
    }

    /*========================================================================*/

    @Override
    protected void registerStatesAndModels(){
        BlockResources.Resource.forEach(info -> {
            RegisterModel(info);
            RegisterBlockState(info);
        });
    }
}
