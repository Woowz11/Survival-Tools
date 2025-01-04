package woowz.lib.st.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.data.generation.BlockStateAndBlockModelGenerator;
import woowz.lib.st.data.generation.ItemModelGenerator;
import woowz.lib.st.data.generation.LangGenerator;

import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = BaseConstants.ModID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerator {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event){
        net.minecraft.data.DataGenerator         DG  = event.getGenerator();
        PackOutput                               PO  = DG.getPackOutput();
        ExistingFileHelper                       EFH = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> LP  = event.getLookupProvider();

        /* Генерация lang */
        DG.addProvider(event.includeClient(),new LangGenerator(PO,false));
        DG.addProvider(event.includeClient(),new LangGenerator(PO,true));

        /* Генерация blockstates и block models */
        DG.addProvider(event.includeClient(),new BlockStateAndBlockModelGenerator(PO,EFH));

        /* Генерация item models */
        DG.addProvider(event.includeClient(),new ItemModelGenerator(PO,EFH));
    }
}
