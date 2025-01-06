package woowz.lib.st.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woowz.lib.st.mixinhelper.EntityCameraOffset;

@Mixin(Entity.class)
public class MixinEntity {
    @Shadow
    private Level level;

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/Entity;canBeCollidedWith()Z")
    private void canBeCollidedWith(CallbackInfoReturnable<Boolean> info) {
        info.cancel();
        Entity E = (Entity)((Object)this);
        boolean result = false;

        if(E instanceof Player){
            result = true;
        }

        info.setReturnValue(result);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/Entity;canSpawnSprintParticle()Z")
    private void canSpawnSprintParticle(CallbackInfoReturnable<Boolean> info) {
        info.cancel();
        info.setReturnValue(false);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/Entity;pick(DFZ)Lnet/minecraft/world/phys/HitResult;")
    private void pick(double p_19908_, float dt, boolean p_19910_, CallbackInfoReturnable<HitResult> info) {
        info.cancel();
        Vec3 startpos = this.getEyePosition(dt);
        Entity ent = (Entity)(Object)this;
        Vec3 view = this.getViewVector(dt);
        if(ent instanceof Player){
            startpos = startpos.add(EntityCameraOffset.go((Player)ent));
        }
        Vec3 vec32 = startpos.add(view.x * p_19908_, view.y * p_19908_, view.z * p_19908_);
        info.setReturnValue(this.level.clip(new ClipContext(startpos, vec32, ClipContext.Block.OUTLINE, p_19910_ ? net.minecraft.world.level.ClipContext.Fluid.ANY : net.minecraft.world.level.ClipContext.Fluid.NONE, ent)));
    }

    @Shadow
    public final Vec3 getEyePosition(float p_20300_) {return null;}

    @Shadow
    public final Vec3 getViewVector(float p_20253_) {return null;}

    @Shadow
    protected boolean getSharedFlag(int p_20292_) {return false;}
}
