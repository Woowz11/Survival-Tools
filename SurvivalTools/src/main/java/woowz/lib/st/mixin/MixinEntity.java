package woowz.lib.st.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woowz.lib.st.mixinhelper.EntityCameraOffset;

@Mixin(Entity.class)
public abstract class MixinEntity {
    @Shadow
    private Level level;
    @Shadow @Final
    protected SynchedEntityData entityData;
    @Shadow @Final
    protected static EntityDataAccessor<Pose> DATA_POSE;
    @Shadow
    private EntityDimensions dimensions;
    @Shadow
    private float eyeHeight;
    @Shadow
    protected boolean firstTick;
    @Shadow
    public boolean noPhysics;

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

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/Entity;setPose(Lnet/minecraft/world/entity/Pose;)V")
    private void setPose(Pose p_20125_, CallbackInfo info) {
        info.cancel();
        this.entityData.set(DATA_POSE, p_20125_);
        refreshDimensions_();
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/Entity;refreshDimensions()V")
    private void refreshDimensions(CallbackInfo info) {
        info.cancel();
        refreshDimensions_();
    }

    private void refreshDimensions_(){
        Entity E = (Entity)(Object)this;

        EntityDimensions entitydimensions = this.dimensions;
        Pose pose = this.getPose();
        EntityDimensions entitydimensions1 = this.getDimensions(pose);
        this.dimensions = entitydimensions1;
        this.eyeHeight = this.getEyeHeight(pose, entitydimensions1);
        this.reapplyPosition();

        //this.setBoundingBox(this.makeBoundingBox());

        /*boolean flag = (double)entitydimensions1.width <= 4.0 && (double)entitydimensions1.height <= 4.0;*/
        if (/*!E.level().isClientSide &&*/ !this.firstTick && !this.noPhysics /*&& flag*/ /*&& (entitydimensions1.width > entitydimensions.width || entitydimensions1.height > entitydimensions.height)*/ /*&& !(E instanceof Player)*/) {
            Vec3 vec3 = this.position().add(0.0, (double)entitydimensions.height / 2.0, 0.0);
            double d0 = (double)Math.max(0.0F, entitydimensions1.width - entitydimensions.width) + 1.0E-6;
            double d1 = (double)Math.max(0.0F, entitydimensions1.height - entitydimensions.height) + 1.0E-6;
            VoxelShape voxelshape = Shapes.create(AABB.ofSize(vec3, d0, d1, d0));
            E.level().findFreePosition(E, voxelshape, vec3, (double)entitydimensions1.width, (double)entitydimensions1.height, (double)entitydimensions1.width).ifPresent((p_185956_) -> {
                this.setPos(p_185956_.add(0.0, (double)(-entitydimensions1.height) / 2.0, 0.0));
            });
            LogUtils.getLogger().info("CHANGE COLLIDER FOR BITCH "+E.getDisplayName().getString()+" | "+E.level().isClientSide);
        }
    }

    @Shadow
    public final void setBoundingBox(AABB p_20012_) {}

    @Shadow
    protected AABB makeBoundingBox() {return null;}

    @Shadow
    public final void setPos(Vec3 p_146885_) {}

    @Shadow
    public Vec3 position() {return null;}

    @Shadow
    protected void reapplyPosition() {}

    @Shadow
    protected float getEyeHeight(Pose p_19976_, EntityDimensions p_19977_) {return 0;}

    @Shadow
    public EntityDimensions getDimensions(Pose p_19975_) {return null;}

    @Shadow
    public Pose getPose() {return null;}

    @Shadow
    public final Vec3 getEyePosition(float p_20300_) {return null;}

    @Shadow
    public final Vec3 getViewVector(float p_20253_) {return null;}

    @Shadow
    protected boolean getSharedFlag(int p_20292_) {return false;}

    @Shadow
    public abstract void refreshDimensions();
}
