package woowz.lib.st.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public class MixinHumanoidModel<T extends LivingEntity> extends AgeableListModel<T> implements ArmedModel, HeadedModel {
    @Shadow @Final
    public ModelPart head;
    @Shadow @Final
    public ModelPart hat;
    @Shadow @Final
    public ModelPart body;
    @Shadow @Final
    public ModelPart rightArm;
    @Shadow @Final
    public ModelPart leftArm;
    @Shadow @Final
    public ModelPart rightLeg;
    @Shadow @Final
    public ModelPart leftLeg;
    @Shadow
    public boolean crouching;
    @Shadow
    public float swimAmount;
    @Shadow
    public HumanoidModel.ArmPose leftArmPose;
    @Shadow
    public HumanoidModel.ArmPose rightArmPose;

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/model/HumanoidModel;setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V")
    private void setupAnim(T ent, float p_102867_, float p_102868_, float p_102869_, float p_102870_, float p_102871_, CallbackInfo info) {
        info.cancel();

        boolean flag = ent.getFallFlyingTicks() > 4;
        boolean flag1 = ent.isVisuallySwimming();
        this.head.yRot = p_102870_ * 0.017453292F;
        if (flag) {
            this.head.xRot = -0.7853982F;
        } else if (this.swimAmount > 0.0F) {
            if (flag1) {
                this.head.xRot = this.rotlerpRad(this.swimAmount, this.head.xRot, -0.7853982F);
            } else {
                this.head.xRot = this.rotlerpRad(this.swimAmount, this.head.xRot, p_102871_ * 0.017453292F);
            }
        } else {
            this.head.xRot = p_102871_ * 0.017453292F;
        }

        this.body.yRot = 0.0F;
        this.rightArm.z = 0.0F;
        this.rightArm.x = -5.0F;
        this.leftArm.z = 0.0F;
        this.leftArm.x = 5.0F;
        float f = 1.0F;
        if (flag) {
            f = (float)ent.getDeltaMovement().lengthSqr();
            f /= 0.2F;
            f *= f * f;
        }

        if (f < 1.0F) {
            f = 1.0F;
        }

        this.rightArm.xRot = Mth.cos(p_102867_ * 0.6662F + 3.1415927F) * 2.0F * p_102868_ * 0.5F / f;
        this.leftArm.xRot = Mth.cos(p_102867_ * 0.6662F) * 2.0F * p_102868_ * 0.5F / f;
        this.rightArm.zRot = 0.0F;
        this.leftArm.zRot = 0.0F;
        this.rightLeg.xRot = Mth.cos(p_102867_ * 0.6662F) * 1.4F * p_102868_ / f;
        this.leftLeg.xRot = Mth.cos(p_102867_ * 0.6662F + 3.1415927F) * 1.4F * p_102868_ / f;
        this.rightLeg.yRot = 0.005F;
        this.leftLeg.yRot = -0.005F;
        this.rightLeg.zRot = 0.005F;
        this.leftLeg.zRot = -0.005F;
        ModelPart var10000;
        if (this.riding) {
            var10000 = this.rightArm;
            var10000.xRot += -0.62831855F;
            var10000 = this.leftArm;
            var10000.xRot += -0.62831855F;
            this.rightLeg.xRot = -1.4137167F;
            this.rightLeg.yRot = 0.31415927F;
            this.rightLeg.zRot = 0.07853982F;
            this.leftLeg.xRot = -1.4137167F;
            this.leftLeg.yRot = -0.31415927F;
            this.leftLeg.zRot = -0.07853982F;
        }

        this.rightArm.yRot = 0.0F;
        this.leftArm.yRot = 0.0F;
        boolean flag2 = ent.getMainArm() == HumanoidArm.RIGHT;
        boolean flag3;
        if (ent.isUsingItem()) {
            flag3 = ent.getUsedItemHand() == InteractionHand.MAIN_HAND;
            if (flag3 == flag2) {
                this.poseRightArm(ent);
            } else {
                this.poseLeftArm(ent);
            }
        } else {
            flag3 = flag2 ? this.leftArmPose.isTwoHanded() : this.rightArmPose.isTwoHanded();
            if (flag2 != flag3) {
                this.poseLeftArm(ent);
                this.poseRightArm(ent);
            } else {
                this.poseRightArm(ent);
                this.poseLeftArm(ent);
            }
        }

        this.setupAttackAnimation(ent, p_102869_);
        if (this.crouching) {
            this.body.xRot = 0.5F;
            var10000 = this.rightArm;
            var10000.xRot += 0.4F;
            var10000 = this.leftArm;
            var10000.xRot += 0.4F;
            this.rightLeg.z = 4.0F;
            this.leftLeg.z = 4.0F;
            this.rightLeg.y = 12.2F;
            this.leftLeg.y = 12.2F;
            this.head.y = 4.2F;
            this.body.y = 3.2F;
            this.leftArm.y = 5.2F;
            this.rightArm.y = 5.2F;
        } else {
            this.body.xRot = 0.0F;
            this.rightLeg.z = 0.0F;
            this.leftLeg.z = 0.0F;
            this.rightLeg.y = 12.0F;
            this.leftLeg.y = 12.0F;
            this.head.y = 0.0F;
            this.body.y = 0.0F;
            this.leftArm.y = 2.0F;
            this.rightArm.y = 2.0F;
        }

        if (this.rightArmPose != HumanoidModel.ArmPose.SPYGLASS) {
            AnimationUtils.bobModelPart(this.rightArm, p_102869_, 1.0F);
        }

        if (this.leftArmPose != HumanoidModel.ArmPose.SPYGLASS) {
            AnimationUtils.bobModelPart(this.leftArm, p_102869_, -1.0F);
        }

        if (this.swimAmount > 0.0F) {
            float f5 = p_102867_ % 26.0F;
            HumanoidArm humanoidarm = this.getAttackArm(ent);
            float f1 = humanoidarm == HumanoidArm.RIGHT && this.attackTime > 0.0F ? 0.0F : this.swimAmount;
            float f2 = humanoidarm == HumanoidArm.LEFT && this.attackTime > 0.0F ? 0.0F : this.swimAmount;
            float f3;
            if (!ent.isUsingItem()) {
                if (f5 < 14.0F) {
                    this.leftArm.xRot = this.rotlerpRad(f2, this.leftArm.xRot, 0.0F);
                    this.rightArm.xRot = Mth.lerp(f1, this.rightArm.xRot, 0.0F);
                    this.leftArm.yRot = this.rotlerpRad(f2, this.leftArm.yRot, 3.1415927F);
                    this.rightArm.yRot = Mth.lerp(f1, this.rightArm.yRot, 3.1415927F);
                    this.leftArm.zRot = this.rotlerpRad(f2, this.leftArm.zRot, 3.1415927F + 1.8707964F * this.quadraticArmUpdate(f5) / this.quadraticArmUpdate(14.0F));
                    this.rightArm.zRot = Mth.lerp(f1, this.rightArm.zRot, 3.1415927F - 1.8707964F * this.quadraticArmUpdate(f5) / this.quadraticArmUpdate(14.0F));
                } else if (f5 >= 14.0F && f5 < 22.0F) {
                    f3 = (f5 - 14.0F) / 8.0F;
                    this.leftArm.xRot = this.rotlerpRad(f2, this.leftArm.xRot, 1.5707964F * f3);
                    this.rightArm.xRot = Mth.lerp(f1, this.rightArm.xRot, 1.5707964F * f3);
                    this.leftArm.yRot = this.rotlerpRad(f2, this.leftArm.yRot, 3.1415927F);
                    this.rightArm.yRot = Mth.lerp(f1, this.rightArm.yRot, 3.1415927F);
                    this.leftArm.zRot = this.rotlerpRad(f2, this.leftArm.zRot, 5.012389F - 1.8707964F * f3);
                    this.rightArm.zRot = Mth.lerp(f1, this.rightArm.zRot, 1.2707963F + 1.8707964F * f3);
                } else if (f5 >= 22.0F && f5 < 26.0F) {
                    f3 = (f5 - 22.0F) / 4.0F;
                    this.leftArm.xRot = this.rotlerpRad(f2, this.leftArm.xRot, 1.5707964F - 1.5707964F * f3);
                    this.rightArm.xRot = Mth.lerp(f1, this.rightArm.xRot, 1.5707964F - 1.5707964F * f3);
                    this.leftArm.yRot = this.rotlerpRad(f2, this.leftArm.yRot, 3.1415927F);
                    this.rightArm.yRot = Mth.lerp(f1, this.rightArm.yRot, 3.1415927F);
                    this.leftArm.zRot = this.rotlerpRad(f2, this.leftArm.zRot, 3.1415927F);
                    this.rightArm.zRot = Mth.lerp(f1, this.rightArm.zRot, 3.1415927F);
                }
            }

            f3 = 0.3F;
            float f4 = 0.33333334F;
            this.leftLeg.xRot = Mth.lerp(this.swimAmount, this.leftLeg.xRot, 0.3F * Mth.cos(p_102867_ * 0.33333334F + 3.1415927F));
            this.rightLeg.xRot = Mth.lerp(this.swimAmount, this.rightLeg.xRot, 0.3F * Mth.cos(p_102867_ * 0.33333334F));
        }

        this.hat.copyFrom(this.head);
    }

    @Shadow
    protected void setupAttackAnimation(T p_102858_, float p_102859_) {}

    @Shadow
    private float quadraticArmUpdate(float p_102834_) {return 0;}

    @Shadow
    private HumanoidArm getAttackArm(T p_102857_) {return null;}

    @Shadow
    private void poseRightArm(T p_102879_) {}

    @Shadow
    private void poseLeftArm(T p_102879_) {}

    @Shadow
    protected float rotlerpRad(float p_102836_, float p_102837_, float p_102838_) {return 0;}

    @Shadow
    protected Iterable<ModelPart> headParts() {return null;}

    @Shadow
    protected Iterable<ModelPart> bodyParts() {return null;}

    @Shadow
    public void translateToHand(HumanoidArm humanoidArm, PoseStack poseStack) {}

    @Shadow
    public void setupAnim(T t, float v, float v1, float v2, float v3, float v4) {}

    @Shadow
    public ModelPart getHead() {return null;}
}
