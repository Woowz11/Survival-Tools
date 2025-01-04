package woowz.lib.st.data.generation;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ModelBuilder;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.code.customelements.resources.BlockRInfo;
import woowz.lib.st.code.improved.RL;
import woowz.lib.st.customminecraft.block.STBlockSlab;
import woowz.lib.st.customminecraft.block.STBlockStairs;
import woowz.lib.st.customminecraft.blockstate.STBlockDirection;
import woowz.lib.st.customminecraft.blockstate.STBlockDirectionRotation;
import woowz.lib.st.resources.BlockResources;
import woowz.lib.st.resources.RegisteredResources;

import java.util.HashMap;
import java.util.Map;

public class BlockStateAndBlockModelGenerator extends BlockStateProvider {
    public BlockStateAndBlockModelGenerator(PackOutput output, ExistingFileHelper efh){
        super(output, BaseConstants.ModID, efh);
    }

    private ModelFile GetModel(String ID){
        return (ModelFile)CustomModels.get(ID);
    }
    private static final Map<String, ModelBuilder<?>> CustomModels = new HashMap<>();

    private Block GetBlock(String ID){
        return RegisteredResources.BLOCKS.get(ID).get();
    }

    /*========================================================================*/

    /* Модель с одной текстурой используя родителя */
    private void MODEL_SingleTexture(String id, ResourceLocation rl, String tk, ResourceLocation t){
        CustomModels.put(id,this.models().singleTexture(id,rl,tk,t));
    }

    /*========================================================================*/

    /* Регистрация block models */
    private void RegisterModel(BlockRInfo info){
        ResourceLocation MainTexture = RL.Mod(info.OInfo.Texture.MainTexture);
        MODEL_SingleTexture(info.ID(),RL.Default("block/cube_all"),"all",MainTexture);
        if(info.BInfo.BlockShapes.Slab){
            BlockRInfo info_slab = info.MakeToSlab();
            MODEL_SingleTexture(info_slab.ID(),            RL.Default("block/st_slab"),      "all",MainTexture);
            MODEL_SingleTexture(info_slab.ID()+"_side", RL.Default("block/st_slab_side"), "all",MainTexture);
        }
        if(info.BInfo.BlockShapes.Stairs){
            BlockRInfo info_stairs = info.MakeToStairs();
            MODEL_SingleTexture(info_stairs.ID(),            RL.Default("block/st_stairs"),     "all",MainTexture);
            MODEL_SingleTexture(info_stairs.ID()+"_side", RL.Default("block/st_stairs_side"),"all",MainTexture);
        }
    }

    /* Регистрация blockstates */
    private void RegisterBlockState(BlockRInfo info){
        this.simpleBlock(GetBlock(info.ID()),GetModel(info.ID()));
        if(info.BInfo.BlockShapes.Slab){
            BlockRInfo info_slab = info.MakeToSlab();
            ModelFile MF_Slab     = GetModel(info_slab.ID());
            ModelFile MF_SlabSide = GetModel(info_slab.ID()+"_side");
            this.getVariantBuilder(GetBlock(info_slab.ID()))
                    .partialState().with(STBlockSlab.TYPE, STBlockDirection.BOTTOM).modelForState().modelFile(MF_Slab    ).uvLock(true).addModel()
                    .partialState().with(STBlockSlab.TYPE, STBlockDirection.TOP   ).modelForState().modelFile(MF_Slab    ).uvLock(true).rotationX(180).addModel()
                    .partialState().with(STBlockSlab.TYPE, STBlockDirection.RIGHT ).modelForState().modelFile(MF_SlabSide).uvLock(true).rotationY(270).addModel()
                    .partialState().with(STBlockSlab.TYPE, STBlockDirection.LEFT  ).modelForState().modelFile(MF_SlabSide).uvLock(true).rotationY(90 ).addModel()
                    .partialState().with(STBlockSlab.TYPE, STBlockDirection.FRONT ).modelForState().modelFile(MF_SlabSide).uvLock(true).rotationY(180).addModel()
                    .partialState().with(STBlockSlab.TYPE, STBlockDirection.BACK  ).modelForState().modelFile(MF_SlabSide).uvLock(true).addModel();
        }
        if(info.BInfo.BlockShapes.Stairs){
            BlockRInfo info_stairs = info.MakeToStairs();
            ModelFile MF_Stairs     = GetModel(info_stairs.ID());
            ModelFile MF_StairsSide = GetModel(info_stairs.ID()+"_side");
            this.getVariantBuilder(GetBlock(info_stairs.ID()))
                    .partialState().with(STBlockStairs.TYPE, STBlockDirectionRotation.BOTTOM_BACK ).modelForState().modelFile(MF_Stairs    ).uvLock(true).addModel()
                    .partialState().with(STBlockStairs.TYPE, STBlockDirectionRotation.BOTTOM_FRONT).modelForState().modelFile(MF_Stairs    ).uvLock(true).rotationY(180).addModel()
                    .partialState().with(STBlockStairs.TYPE, STBlockDirectionRotation.BOTTOM_RIGHT).modelForState().modelFile(MF_Stairs    ).uvLock(true).rotationY(270).addModel()
                    .partialState().with(STBlockStairs.TYPE, STBlockDirectionRotation.BOTTOM_LEFT ).modelForState().modelFile(MF_Stairs    ).uvLock(true).rotationY(90 ).addModel()
                    .partialState().with(STBlockStairs.TYPE, STBlockDirectionRotation.TOP_BACK    ).modelForState().modelFile(MF_Stairs    ).uvLock(true).rotationX(180).rotationY(180).addModel()
                    .partialState().with(STBlockStairs.TYPE, STBlockDirectionRotation.TOP_FRONT   ).modelForState().modelFile(MF_Stairs    ).uvLock(true).rotationX(180).addModel()
                    .partialState().with(STBlockStairs.TYPE, STBlockDirectionRotation.TOP_RIGHT   ).modelForState().modelFile(MF_Stairs    ).uvLock(true).rotationX(180).rotationY(90 ).addModel()
                    .partialState().with(STBlockStairs.TYPE, STBlockDirectionRotation.TOP_LEFT    ).modelForState().modelFile(MF_Stairs    ).uvLock(true).rotationX(180).rotationY(270).addModel()
                    .partialState().with(STBlockStairs.TYPE, STBlockDirectionRotation.RIGHT       ).modelForState().modelFile(MF_StairsSide).uvLock(true).addModel()
                    .partialState().with(STBlockStairs.TYPE, STBlockDirectionRotation.LEFT        ).modelForState().modelFile(MF_StairsSide).uvLock(true).rotationY(180).addModel()
                    .partialState().with(STBlockStairs.TYPE, STBlockDirectionRotation.FRONT       ).modelForState().modelFile(MF_StairsSide).uvLock(true).rotationY(270).addModel()
                    .partialState().with(STBlockStairs.TYPE, STBlockDirectionRotation.BACK        ).modelForState().modelFile(MF_StairsSide).uvLock(true).rotationY(90 ).addModel();
        }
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
