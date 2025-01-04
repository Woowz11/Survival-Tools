package woowz.lib.st.mixin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woowz.lib.st.code.improved.ST;
import woowz.lib.st.variables_and_sync.PlayerData;

import java.util.concurrent.atomic.AtomicReference;

@Mixin(LivingEntity.class)
public class MixinLivingEntity extends Entity{
    public MixinLivingEntity(EntityType<?> p_19870_, Level p_19871_) {
        super(p_19870_, p_19871_);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/LivingEntity;getScale()F")
    private void getScale(CallbackInfoReturnable<Float> info){
        info.cancel();

        LivingEntity LE = (LivingEntity)((Object)this);

        AtomicReference<Float> result = new AtomicReference<>((float)1);

        /* Высота игрока */
        if(LE instanceof Player){
            Player plr = (Player)LE;
            if(plr.getGameProfile()!=null) {
                if (ST.IsServer(plr)) {
                    PlayerData.Run((Player) LE, data -> {
                        result.set(data.info.Height.getValue());
                    });
                } else {
                    String nickname = plr.getDisplayName().getString();
                    if (PlayerData.clientinfos.get(nickname) != null) {
                        result.set(PlayerData.clientinfos.get(nickname).Height.getValue());
                    }
                }
            }
        }

        info.setReturnValue(result.get());
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/LivingEntity;makePoofParticles()V")
    private void makePoofParticles(CallbackInfo info) {
        info.cancel();
    }

    @Shadow
    public @Nullable LivingEntity getLastAttacker() {return null;}

    @Shadow
    protected void defineSynchedData() {}

    @Shadow
    protected void readAdditionalSaveData(CompoundTag compoundTag) {}

    @Shadow
    protected void addAdditionalSaveData(CompoundTag compoundTag) {}
}
