package woowz.lib.st.mixin;

import net.minecraft.client.Camera;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woowz.lib.st.variables_and_sync.PlayerData;

@Mixin(Camera.class)
public class MixinCamera {
    @Shadow
    private boolean initialized;
    @Shadow
    private BlockGetter level;
    @Shadow
    private Entity entity;
    @Shadow
    private boolean detached;
    @Shadow
    private float eyeHeight;
    @Shadow
    private float eyeHeightOld;
    @Shadow
    private float partialTickTime;
    @Shadow
    private float xRot;
    @Shadow
    private float yRot;

    private final float cameraoffset_default = 0.25f;
    private final float cameraoffset_swimming = 0.5f;
    private float cameraoffset = cameraoffset_default;

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/Camera;setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V")
    private void setup(BlockGetter bg, Entity ent, boolean detached_, boolean mirrored, float ptt, CallbackInfo info) {
        info.cancel();

        this.initialized = true;
        this.level = bg;
        this.entity = ent;
        this.detached = detached_;
        this.partialTickTime = ptt;
        this.setRotation(ent.getViewYRot(ptt), ent.getViewXRot(ptt));
        double x = Mth.lerp((double)ptt, ent.xo, ent.getX());
        double y = Mth.lerp((double)ptt, ent.yo, ent.getY()) + (double)Mth.lerp(ptt, this.eyeHeightOld, this.eyeHeight);
        double z = Mth.lerp((double)ptt, ent.zo, ent.getZ());
        float newcameraoffset = cameraoffset_default;
        if(ent.isVisuallySwimming()){
            newcameraoffset = cameraoffset_swimming;
        }
        cameraoffset = Mth.lerp(ptt,cameraoffset, newcameraoffset);
        Vec3 offset = new Vec3(0,0,(double)cameraoffset*(double)PlayerData.clientinfo.Height.getValue());
        offset = offset.yRot(-ent.getYRot()*((float)Math.PI/180));
        Vec3 result = new Vec3(x,y,z);
        result = result.add(offset);
        this.setPosition(result.x,result.y,result.z);
        if (detached_) {
            if (mirrored) {
                this.setRotation(this.yRot + 180.0F, -this.xRot);
            }

            this.move(-this.getMaxZoom(4.0), 0.0, 0.0);
        } else if (ent instanceof LivingEntity && ((LivingEntity)ent).isSleeping()) {
            Direction direction = ((LivingEntity)ent).getBedOrientation();
            this.setRotation(direction != null ? direction.toYRot() - 180.0F : 0.0F, 0.0F);
            this.move(0.0, 0.3, 0.0);
        }
    }
    
    @Shadow
    protected void setRotation(float p_90573_, float p_90574_) {}
    @Shadow
    protected void setPosition(double p_90585_, double p_90586_, double p_90587_) {}
    @Shadow
    protected void move(double p_90569_, double p_90570_, double p_90571_) {}
    @Shadow
    private double getMaxZoom(double p_90567_) {return 0;}
}
