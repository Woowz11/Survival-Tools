package woowz.lib.st.mixin;

import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woowz.lib.st.code.enums.gui.Category;
import woowz.lib.st.code.improved.Private;
import woowz.lib.st.resources.CreativeTabsResources;
import woowz.lib.st.resources.RegisteredResources;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

@Mixin(CreativeModeTabs.class)
public class MixinCreativeModeTabs {
    @Shadow
    public static ResourceKey<CreativeModeTab> BUILDING_BLOCKS;
    @Shadow
    public static ResourceKey<CreativeModeTab> COLORED_BLOCKS;
    @Shadow
    public static ResourceKey<CreativeModeTab> NATURAL_BLOCKS;
    @Shadow
    public static ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS;
    @Shadow
    public static ResourceKey<CreativeModeTab> REDSTONE_BLOCKS;
    @Shadow
    public static ResourceKey<CreativeModeTab> HOTBAR;
    @Shadow
    public static ResourceKey<CreativeModeTab> SEARCH;
    @Shadow
    public static ResourceKey<CreativeModeTab> TOOLS_AND_UTILITIES;
    @Shadow
    public static ResourceKey<CreativeModeTab> COMBAT;
    @Shadow
    public static ResourceKey<CreativeModeTab> FOOD_AND_DRINKS;
    @Shadow
    public static ResourceKey<CreativeModeTab> INGREDIENTS;
    @Shadow
    public static ResourceKey<CreativeModeTab> SPAWN_EGGS;
    @Shadow
    public static ResourceKey<CreativeModeTab> OP_BLOCKS;
    @Shadow
    public static ResourceKey<CreativeModeTab> INVENTORY;

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/item/CreativeModeTabs;bootstrap(Lnet/minecraft/core/Registry;)Lnet/minecraft/world/item/CreativeModeTab;")
    private static void bootstrap(Registry<CreativeModeTab> p_283144_, CallbackInfoReturnable<CreativeModeTab> info) {
        info.cancel();

        Registry.register(p_283144_, BUILDING_BLOCKS, CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0).title(Component.translatable("itemGroup.buildingBlocks")).icon(() -> {
            return new ItemStack(Blocks.BARRIER);
        }).displayItems((p_271005_,o) -> {

            ADDCATEGORY(o,Category.NaturalBlocks);

        }).build());
        Registry.register(p_283144_, COLORED_BLOCKS, CreativeModeTab.builder(CreativeModeTab.Row.TOP, 1).title(Component.translatable("itemGroup.coloredBlocks")).icon(() -> {
            return new ItemStack(Blocks.BARRIER);
        }).displayItems((p_270033_, o) -> {

            ADDCATEGORY(o,Category.NaturalBlocksPlus);

        }).build());
        Registry.register(p_283144_, NATURAL_BLOCKS, CreativeModeTab.builder(CreativeModeTab.Row.TOP, 2).title(Component.translatable("itemGroup.natural")).icon(() -> {
            return new ItemStack(Blocks.BARRIER);
        }).displayItems((p_288945_, o) -> {

            ADDCATEGORY(o,Category.BuildBlocks);

        }).build());
        Registry.register(p_283144_, FUNCTIONAL_BLOCKS, CreativeModeTab.builder(CreativeModeTab.Row.TOP, 3).title(Component.translatable("itemGroup.functional")).icon(() -> {
            return new ItemStack(Items.BARRIER);
        }).displayItems((p_309231_, o) -> {

            ADDCATEGORY(o,Category.BuildBlocksPlus);

        }).build());
        Registry.register(p_283144_, REDSTONE_BLOCKS, CreativeModeTab.builder(CreativeModeTab.Row.TOP, 4).title(Component.translatable("itemGroup.redstone")).icon(() -> {
            return new ItemStack(Items.BARRIER);
        }).displayItems((p_270190_, o) -> {

            ADDCATEGORY(o,Category.InteractiveBlocks);

        }).build());

        CreativeModeTab.Builder HOTBAR_CMT = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 5).title(Component.translatable("itemGroup.hotbar")).icon(() -> {
            return new ItemStack(Items.AIR);
        }).alignedRight();
        HOTBAR_CMT = SETTYPE(HOTBAR_CMT,CreativeModeTab.Type.HOTBAR);

        Registry.register(p_283144_, HOTBAR, HOTBAR_CMT.build());

        CreativeModeTab.Builder SEARCH_CMT = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 6).title(Component.translatable("itemGroup.search")).icon(() -> {
            return new ItemStack(Items.AIR);
        }).displayItems((p_281113_, p_281114_) -> {
            Set<ItemStack> set = ItemStackLinkedSet.createTypeAndTagSet();
            Iterator var4 = p_283144_.iterator();

            while(var4.hasNext()) {
                CreativeModeTab creativemodetab = (CreativeModeTab)var4.next();
                if (creativemodetab.getType() != CreativeModeTab.Type.SEARCH) {
                    set.addAll(creativemodetab.getSearchTabDisplayItems());
                }
            }

            p_281114_.acceptAll(set);
        }).backgroundSuffix("item_search.png").alignedRight();
        SEARCH_CMT = SETTYPE(SEARCH_CMT,CreativeModeTab.Type.SEARCH);

        Registry.register(p_283144_, SEARCH, SEARCH_CMT.build());
        Registry.register(p_283144_, TOOLS_AND_UTILITIES, CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 0).title(Component.translatable("itemGroup.tools")).icon(() -> {
            return new ItemStack(Items.BARRIER);
        }).displayItems((p_296889_, o) -> {

            ADDCATEGORY(o,Category.Resources);

        }).build());
        Registry.register(p_283144_, COMBAT, CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 1).title(Component.translatable("itemGroup.combat")).icon(() -> {
            return new ItemStack(Items.BARRIER);
        }).displayItems((p_270425_, o) -> {

            ADDCATEGORY(o,Category.FoodsDrinksMeds);

        }).build());
        Registry.register(p_283144_, FOOD_AND_DRINKS, CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 2).title(Component.translatable("itemGroup.foodAndDrink")).icon(() -> {
            return new ItemStack(Items.BARRIER);
        }).displayItems((p_270617_, o) -> {

            ADDCATEGORY(o,Category.ToolsWeapons);

        }).build());
        Registry.register(p_283144_, INGREDIENTS, CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 3).title(Component.translatable("itemGroup.ingredients")).icon(() -> {
            return new ItemStack(Items.BARRIER);
        }).displayItems((p_309235_, o) -> {

            ADDCATEGORY(o,Category.Clothes);

        }).build());
        Registry.register(p_283144_, SPAWN_EGGS, CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 4).title(Component.translatable("itemGroup.spawnEggs")).icon(() -> {
            return new ItemStack(Items.BARRIER);
        }).displayItems((p_309233_, o) -> {

            o.accept(Items.DIAMOND);

        }).build());
        Registry.register(p_283144_, OP_BLOCKS, CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 5).title(Component.translatable("itemGroup.op")).icon(() -> {
            return new ItemStack(RegisteredResources.GetItem("debug_admin_block"));
        }).alignedRight().displayItems((p_269980_, o) -> {

            ADDCATEGORY(o,Category.Debug);

        }).build());

        CreativeModeTab.Builder INVENTORY_CMT = CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 6).title(Component.translatable("itemGroup.inventory")).icon(() -> {
            return new ItemStack(Items.AIR);
        }).backgroundSuffix("inventory.png").hideTitle().alignedRight();
        INVENTORY_CMT = SETTYPE(INVENTORY_CMT,CreativeModeTab.Type.INVENTORY);

        info.setReturnValue((CreativeModeTab)Registry.register(p_283144_, INVENTORY, INVENTORY_CMT.noScrollBar().build()));
    }

    private static CreativeModeTab.Builder SETTYPE(CreativeModeTab.Builder builder, CreativeModeTab.Type pType){
        Private.Set(builder,"type",pType);
        return pType == CreativeModeTab.Type.SEARCH ? builder.withSearchBar() : builder;
    }

    private static void ADDCATEGORY(CreativeModeTab. Output output, Category c){
        List<String> list = new ArrayList<>();
        switch (c){
            case NaturalBlocks:
                list = CreativeTabsResources.CATEGORY_NATURALBLOCKS;
                break;
            case NaturalBlocksPlus:
                list = CreativeTabsResources.CATEGORY_NATURALBLOCKSP;
                break;
            case BuildBlocks:
                list = CreativeTabsResources.CATEGORY_BUILDBLOCKS;
                break;
            case BuildBlocksPlus:
                list = CreativeTabsResources.CATEGORY_BUILDBLOCKSP;
                break;
            case InteractiveBlocks:
                list = CreativeTabsResources.CATEGORY_INTERACTIVEBLOCKS;
                break;
            case Resources:
                list = CreativeTabsResources.CATEGORY_RESOURCES;
                break;
            case FoodsDrinksMeds:
                list = CreativeTabsResources.CATEGORY_FOODSDRINKSMEDS;
                break;
            case ToolsWeapons:
                list = CreativeTabsResources.CATEGORY_TOOLSWEAPONS;
                break;
            case Clothes:
                list = CreativeTabsResources.CATEGORY_CLOTHES;
                break;
            case Debug:
                list = CreativeTabsResources.CATEGORY_DEBUG;
                break;
            default:
                break;
        }

        if(list.isEmpty()){
            output.accept(Items.DIAMOND);
        }else{
            list.forEach(id -> {
                output.accept(RegisteredResources.GetItem(id));
            });
        }
    }
}
