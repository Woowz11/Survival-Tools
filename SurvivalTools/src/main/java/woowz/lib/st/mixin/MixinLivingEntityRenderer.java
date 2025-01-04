package woowz.lib.st.mixin;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woowz.lib.st.variables_and_sync.PlayerData;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Mixin(LivingEntityRenderer.class)
public class MixinLivingEntityRenderer<T extends LivingEntity, M extends EntityModel<T>> extends EntityRenderer<T> {
    protected MixinLivingEntityRenderer(EntityRendererProvider.Context p_174008_) {
        super(p_174008_);
    }

    @Shadow
    protected M model;
    @Shadow
    protected final List<RenderLayer<T, M>> layers = Lists.newArrayList();

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
    private void render(T entity, float p_115309_, float p_115310_, PoseStack p_115311_, MultiBufferSource p_115312_, int p_115313_, CallbackInfo info) {
        info.cancel();

        LivingEntityRenderer<T,M> LER = (LivingEntityRenderer<T,M>) ((Object)this);

        if (!MinecraftForge.EVENT_BUS.post(new RenderLivingEvent.Pre(entity, LER, p_115310_, p_115311_, p_115312_, p_115313_))) {
            p_115311_.pushPose();
            this.model.attackTime = this.getAttackAnim(entity, p_115310_);
            boolean shouldSit = entity.isPassenger() && entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
            this.model.riding = shouldSit;
            this.model.young = entity.isBaby();
            float f = Mth.rotLerp(p_115310_, entity.yBodyRotO, entity.yBodyRot);
            float f1 = Mth.rotLerp(p_115310_, entity.yHeadRotO, entity.yHeadRot);
            float f2 = f1 - f;
            float f8;
            if (shouldSit && entity.getVehicle() instanceof LivingEntity) {
                Entity $$14 = entity.getVehicle();
                if ($$14 instanceof LivingEntity) {
                    LivingEntity livingentity = (LivingEntity)$$14;
                    f = Mth.rotLerp(p_115310_, livingentity.yBodyRotO, livingentity.yBodyRot);
                    f2 = f1 - f;
                    f8 = Mth.wrapDegrees(f2);
                    if (f8 < -85.0F) {
                        f8 = -85.0F;
                    }

                    if (f8 >= 85.0F) {
                        f8 = 85.0F;
                    }

                    f = f1 - f8;
                    if (f8 * f8 > 2500.0F) {
                        f += f8 * 0.2F;
                    }

                    f2 = f1 - f;
                }
            }

            float f5 = Mth.lerp(p_115310_, entity.xRotO, entity.getXRot());
            if (entity.hasPose(Pose.SLEEPING)) {
                Direction direction = entity.getBedOrientation();
                if (direction != null) {
                    f8 = entity.getEyeHeight(Pose.STANDING) - 0.1F;
                    p_115311_.translate((float)(-direction.getStepX()) * f8, 0.0F, (float)(-direction.getStepZ()) * f8);
                }
            }

            float f7 = this.getBob(entity, p_115310_);
            this.setupRotations(entity, p_115311_, f7, f, p_115310_);
            float EntityScale = entity.getScale();
            if(entity instanceof Player){
                EntityScale*=(2/1.875f);
            }
            p_115311_.scale(-EntityScale, -EntityScale, EntityScale);
            this.scale(entity, p_115311_, p_115310_);
            p_115311_.translate(0.0F, -1.501F, 0.0F);
            f8 = 0.0F;
            float f4 = 0.0F;
            if (!shouldSit && entity.isAlive()) {
                f8 = entity.walkAnimation.speed(p_115310_);
                f4 = entity.walkAnimation.position(p_115310_);
                if (entity.isBaby()) {
                    f4 *= 3.0F;
                }

                if (f8 > 1.0F) {
                    f8 = 1.0F;
                }
            }

            this.model.prepareMobModel(entity, f4, f8, p_115310_);
            this.model.setupAnim(entity, f4, f8, f7, f2, f5);
            Minecraft minecraft = Minecraft.getInstance();
            boolean flag = this.isBodyVisible(entity);
            boolean flag1 = !flag && !entity.isInvisibleTo(minecraft.player);
            boolean flag2 = minecraft.shouldEntityAppearGlowing(entity);
            RenderType rendertype = this.getRenderType(entity, flag, flag1, flag2);
            if (rendertype != null) {
                VertexConsumer vertexconsumer = p_115312_.getBuffer(rendertype);
                int i = getOverlayCoords(entity, this.getWhiteOverlayProgress(entity, p_115310_));
                this.model.renderToBuffer(p_115311_, vertexconsumer, p_115313_, i, 1.0F, 1.0F, 1.0F, flag1 ? 0.15F : 1.0F);
            }

            if (!entity.isSpectator()) {
                Iterator var25 = this.layers.iterator();

                while(var25.hasNext()) {
                    RenderLayer<T, M> renderlayer = (RenderLayer)var25.next();
                    renderlayer.render(p_115311_, p_115312_, p_115313_, entity, f4, f8, p_115310_, f7, f2, f5);
                }
            }

            p_115311_.popPose();
            super.render(entity, p_115309_, p_115310_, p_115311_, p_115312_, p_115313_);
            MinecraftForge.EVENT_BUS.post(new RenderLivingEvent.Post(entity, LER, p_115310_, p_115311_, p_115312_, p_115313_));
        }
    }

    public ResourceLocation getTextureLocation(T t) {return null;}
    @Shadow
    protected float getAttackAnim(T p_115343_, float p_115344_) {
        return 0;
    }
    @Shadow
    protected float getBob(T p_115305_, float p_115306_) {
        return 0;
    }
    @Shadow
    protected boolean isBodyVisible(T p_115341_) {
        return false;
    }
    @Shadow
    public static int getOverlayCoords(LivingEntity p_115339_, float p_115340_) {return 0;}
    @Shadow
    protected RenderType getRenderType(T p_115322_, boolean p_115323_, boolean p_115324_, boolean p_115325_) {return null;}
    @Shadow
    protected float getWhiteOverlayProgress(T p_115334_, float p_115335_) {
        return 0;
    }
    @Shadow
    protected void scale(T p_115314_, PoseStack p_115315_, float p_115316_) {}
    @Shadow
    protected void setupRotations(T p_115317_, PoseStack p_115318_, float p_115319_, float p_115320_, float p_115321_) {}
}
