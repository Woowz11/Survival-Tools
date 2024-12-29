package woowz.lib.st.data.generation;

import net.minecraft.data.PackOutput;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;
import net.minecraftforge.common.data.LanguageProvider;
import woowz.lib.st.Base;
import woowz.lib.st.code.customelements.resources.BlockRInfo;
import woowz.lib.st.code.customelements.resources.ItemRInfo;
import woowz.lib.st.resources.BlockResources;
import woowz.lib.st.resources.ItemResources;

public class LangGenerator extends LanguageProvider implements IConditionBuilder {
    public final boolean ThatRussian;

    public LangGenerator(PackOutput output, boolean ThatRussian_){
        super(output, Base.ModID,ThatRussian_?"ru_ru":"en_us");
        ThatRussian = ThatRussian_;
    }

    private void AddTItemExtra(ItemRInfo info, String id){

    }
    private void AddTBlockExtra(BlockRInfo info, String id){

    }

    @Override
    protected void addTranslations(){
        ItemResources.Resource.forEach(info -> {
            String id = "item."+Base.ModID+"."+info.IDD.ID;

            this.add(id,ThatRussian?info.IDD.Rus:info.IDD.Eng);
            AddTItemExtra(info,id);
        });

        BlockResources.Resource.forEach(info -> {
            String id = "block."+Base.ModID+"."+info.IDD.ID;

            this.add(id,ThatRussian?info.IDD.Rus:info.IDD.Eng);
            AddTItemExtra(info,id);
            AddTBlockExtra(info,id);
        });
    }
}
