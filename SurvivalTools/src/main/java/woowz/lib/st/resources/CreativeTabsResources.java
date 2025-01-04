package woowz.lib.st.resources;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import woowz.lib.st.code.customelements.info.BlockInfo;
import woowz.lib.st.code.customelements.resources.BlockRInfo;
import woowz.lib.st.code.customelements.resources.ItemRInfo;
import woowz.lib.st.code.enums.gui.Category;

import java.util.ArrayList;
import java.util.List;

public class CreativeTabsResources {
    private static Logger LOGGER = LogUtils.getLogger();

    public static List<String> CATEGORY_NATURALBLOCKS     = new ArrayList<>();
    public static List<String> CATEGORY_NATURALBLOCKSP    = new ArrayList<>();
    public static List<String> CATEGORY_BUILDBLOCKS       = new ArrayList<>();
    public static List<String> CATEGORY_BUILDBLOCKSP      = new ArrayList<>();
    public static List<String> CATEGORY_INTERACTIVEBLOCKS = new ArrayList<>();
    public static List<String> CATEGORY_RESOURCES         = new ArrayList<>();
    public static List<String> CATEGORY_FOODSDRINKSMEDS   = new ArrayList<>();
    public static List<String> CATEGORY_TOOLSWEAPONS      = new ArrayList<>();
    public static List<String> CATEGORY_CLOTHES           = new ArrayList<>();
    public static List<String> CATEGORY_DEBUG             = new ArrayList<>();

    private static void AddItem_(Category c, String id){
        switch (c){
            case NaturalBlocks:
                CATEGORY_NATURALBLOCKS.add(id);
                break;
            case NaturalBlocksPlus:
                CATEGORY_NATURALBLOCKSP.add(id);
                break;
            case BuildBlocks:
                CATEGORY_BUILDBLOCKS.add(id);
                break;
            case BuildBlocksPlus:
                CATEGORY_BUILDBLOCKSP.add(id);
                break;
            case InteractiveBlocks:
                CATEGORY_INTERACTIVEBLOCKS.add(id);
                break;
            case Resources:
                CATEGORY_RESOURCES.add(id);
                break;
            case FoodsDrinksMeds:
                CATEGORY_FOODSDRINKSMEDS.add(id);
                break;
            case ToolsWeapons:
                CATEGORY_TOOLSWEAPONS.add(id);
                break;
            case Clothes:
                CATEGORY_CLOTHES.add(id);
                break;
            case Debug:
                CATEGORY_DEBUG.add(id);
                break;
            default:
                break;
        }
    }

    private static void AddItem(Category c, String id){
        if(RegisteredResources.INFORMATIONS.containsKey(id)){
            ItemRInfo info = RegisteredResources.INFORMATIONS.get(id);
            AddItem_(c,id);
            if(info.ThatBlock){
                BlockInfo binfo = ((BlockRInfo)info).BInfo;
                if(binfo.BlockShapes.Slab){
                    AddItem_(c,id+"_slab");
                }
                if(binfo.BlockShapes.Stairs){
                    AddItem_(c,id+"_stairs");
                }
            }
        }else{
            LOGGER.error("Невозможно добавить предмет ["+id+"] в категорию ["+c.toString()+"], потому-что предмет не найден в игре!");
        }
    }

    /*========================================================================*/

    public static void Register(){
        /* Отладка */
        AddItem(Category.Debug,"debug_block");
        AddItem(Category.Debug,"debug");
        AddItem(Category.Debug,"debug_notfound_block");
        AddItem(Category.Debug,"debug_notfound");
        AddItem(Category.Debug,"debug_wip_block");
        AddItem(Category.Debug,"debug_unfinishedzone_block");
        AddItem(Category.Debug,"debug_admin_block");
    }
}
