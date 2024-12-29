package woowz.lib.st.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.core.DefaultedMappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.GameData;
import net.minecraftforge.registries.RegistryBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woowz.lib.st.code.improved.RL;
import woowz.lib.st.resources.BlockResources;
import woowz.lib.st.resources.ItemResources;

import java.lang.reflect.Method;

@Mixin(GameData.class)
public class MixinGameData {
    @Inject(at = @At(value = "HEAD"), cancellable = true, remap = false, method = "Lnet/minecraftforge/registries/GameData;makeRegistry(Lnet/minecraft/resources/ResourceKey;Ljava/lang/String;)Lnet/minecraftforge/registries/RegistryBuilder;")
    private static <T> void makeRegistry(ResourceKey<? extends Registry<T>> key, String _default, CallbackInfoReturnable<RegistryBuilder<T>> info) {
        info.cancel();

        boolean ThatItem = key.location().toString().equals(ForgeRegistries.Keys.ITEMS.location().toString());

        ResourceLocation rl = _default.equals("air")?RL./*Mod*/Default(ThatItem? /*ItemResources.ITEM_NOTFOUND*/"cod" :/*BlockResources.BLOCK_NOTFOUND*/"sponge"):RL.Default(_default);
        LogUtils.getLogger().info("REGISTER "+rl.getPath()+" "+rl.getNamespace()+" "+key.location().toString());
        RegistryBuilder<T> result = new RegistryBuilder<T>().setName(key.location()).setMaxID(2147483646).setDefaultKey(rl);

        try {
            Method hasWrapperMethod = RegistryBuilder.class.getDeclaredMethod("hasWrapper");
            hasWrapperMethod.setAccessible(true);
            hasWrapperMethod.invoke(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        info.setReturnValue(result);
    }
}
