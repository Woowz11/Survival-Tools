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
import woowz.lib.st.variables_and_sync.PermanentPlayerData;

public class PermanentPlayerDataProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
    public static Capability<PermanentPlayerData> PERMANENT_PLAYER_DATA = CapabilityManager.get(new CapabilityToken<PermanentPlayerData>() {});

    private PermanentPlayerData data = null;
    private final LazyOptional<PermanentPlayerData> optional = LazyOptional.of(this::createMPermanentPlayerData);

    private PermanentPlayerData createMPermanentPlayerData(){
        if(data==null){
            data = new PermanentPlayerData();
        }
        return data;
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction direction){
        if(capability==PERMANENT_PLAYER_DATA){
            return optional.cast();
        }
        return LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT(){
        CompoundTag tag = new CompoundTag();
        createMPermanentPlayerData().saveNBTData(tag);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag){
        createMPermanentPlayerData().loadNBTData(tag);
    }
}
