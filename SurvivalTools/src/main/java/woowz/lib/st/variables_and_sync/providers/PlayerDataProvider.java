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
import woowz.lib.st.variables_and_sync.PlayerData;

public class PlayerDataProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
    public static Capability<PlayerData> PLAYER_DATA = CapabilityManager.get(new CapabilityToken<PlayerData>() {});

    private PlayerData data = null;
    private final LazyOptional<PlayerData> optional = LazyOptional.of(this::createMPlayerData);

    private PlayerData createMPlayerData(){
        if(data==null){
            data = new PlayerData();
        }
        return data;
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction direction){
        if(capability==PLAYER_DATA){
            return optional.cast();
        }
        return LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT(){
        CompoundTag tag = new CompoundTag();
        createMPlayerData().saveNBTData(tag);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag){
        createMPlayerData().loadNBTData(tag);
    }
}
