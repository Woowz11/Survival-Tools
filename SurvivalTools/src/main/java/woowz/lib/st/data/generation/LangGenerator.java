package woowz.lib.st.data.generation;

import net.minecraft.data.PackOutput;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;
import net.minecraftforge.common.data.LanguageProvider;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.code.customelements.resources.BlockRInfo;
import woowz.lib.st.code.customelements.resources.ItemRInfo;
import woowz.lib.st.resources.BlockResources;
import woowz.lib.st.resources.ItemResources;

public class LangGenerator extends LanguageProvider implements IConditionBuilder {
    public final boolean ThatRussian;

    public LangGenerator(PackOutput output, boolean ThatRussian_){
        super(output, BaseConstants.ModID,ThatRussian_?"ru_ru":"en_us");
        ThatRussian = ThatRussian_;
    }

    private void AddTItemExtra(ItemRInfo info, String id){

    }
    private void AddTBlockExtra(BlockRInfo info, String idstart){
        if(info.BInfo.BlockShapes.Slab){
            BlockRInfo info_slab = info.MakeToSlab();
            this.add(idstart+info_slab.ID(),ThatRussian?info_slab.IDD.Rus:info_slab.IDD.Eng);
        }
        if(info.BInfo.BlockShapes.Stairs){
            BlockRInfo info_stairs = info.MakeToStairs();
            this.add(idstart+info_stairs.ID(),ThatRussian?info_stairs.IDD.Rus:info_stairs.IDD.Eng);
        }
    }

    @Override
    protected void addTranslations(){
        ItemResources.Resource.forEach(info -> {
            String id = "item."+ BaseConstants.ModID+"."+info.IDD.ID;

            this.add(id,ThatRussian?info.IDD.Rus:info.IDD.Eng);
            AddTItemExtra(info,id);
        });

        BlockResources.Resource.forEach(info -> {
            String idstart = "block."+ BaseConstants.ModID+".";

            this.add(idstart+info.ID(),ThatRussian?info.IDD.Rus:info.IDD.Eng);
            AddTItemExtra(info,idstart);
            AddTBlockExtra(info,idstart);
        });
    }
}
