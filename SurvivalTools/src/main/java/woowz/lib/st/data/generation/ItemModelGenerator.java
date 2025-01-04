package woowz.lib.st.data.generation;

import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.code.improved.RL;
import woowz.lib.st.resources.BlockResources;
import woowz.lib.st.resources.ItemResources;

public class ItemModelGenerator extends ItemModelProvider {
    public ItemModelGenerator(PackOutput output, ExistingFileHelper efh){
        super(output, BaseConstants.ModID,efh);
    }

    @Override
    protected void registerModels(){
        ItemResources.Resource.forEach(info -> {
            this.singleTexture(info.ID(), RL.Default("item/generated"),"layer0",RL.Mod(info.OInfo.Texture.MainTexture));
        });

        BlockResources.Resource.forEach(info -> {
            this.withExistingParent(info.ID(),RL.Mod("block/"+info.ID()));
        });
    }
}
