package woowz.lib.st.variables_and_sync.providers;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import woowz.lib.st.variables_and_sync.GlobalData;

public class GlobalDataProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
    public static Capability<GlobalData> GLOBAL_DATA = CapabilityManager.get(new CapabilityToken<GlobalData>() {});

    private GlobalData data = null;
    private final LazyOptional<GlobalData> optional = LazyOptional.of(this::createMGlobalData);

    private GlobalData createMGlobalData(){
        if(data==null){
            data = new GlobalData();
        }
        return data;
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction direction){
        if(capability==GLOBAL_DATA){
            return optional.cast();
        }
        return LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT(){
        CompoundTag tag = new CompoundTag();
        createMGlobalData().saveNBTData(tag);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag){
        createMGlobalData().loadNBTData(tag);
    }
}
