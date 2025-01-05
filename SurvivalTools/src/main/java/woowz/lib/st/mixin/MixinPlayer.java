package woowz.lib.st.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woowz.lib.st.constants.PlayerColliderConstants;
import woowz.lib.st.player.PlayerLife;

@Mixin(Player.class)
public abstract class MixinPlayer extends LivingEntity {
    @Shadow public abstract Abilities getAbilities();

    protected MixinPlayer(EntityType<? extends LivingEntity> p_20966_, Level p_20967_) {
        super(p_20966_, p_20967_);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/player/Player;getDimensions(Lnet/minecraft/world/entity/Pose;)Lnet/minecraft/world/entity/EntityDimensions;")
    public void getDimensions(Pose p_36166_, CallbackInfoReturnable<EntityDimensions> info) {
        info.cancel();

        Player P = (Player)((Object)this);

        EntityDimensions result = (EntityDimensions)PlayerColliderConstants.POSES.getOrDefault(p_36166_, PlayerColliderConstants.STANDING_DIMENSIONS);
        info.setReturnValue(result.scale(P.getScale()));
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/player/Player;getStandingEyeHeight(Lnet/minecraft/world/entity/Pose;Lnet/minecraft/world/entity/EntityDimensions;)F")
    public void getStandingEyeHeight(Pose p_36259_, EntityDimensions p_36260_, CallbackInfoReturnable<Float> info) {
        info.cancel();

        Player P = (Player)((Object)this);

        float result = PlayerColliderConstants.PLAYER_EYEHEIGHT;

        switch (p_36259_) {
            case SWIMMING:
                result = PlayerColliderConstants.PLAYER_EYEHEIGHT_LAY;
                break;
            case FALL_FLYING:
                result = PlayerColliderConstants.PLAYER_EYEHEIGHT_LAY;
                break;
            case SPIN_ATTACK:
                result = PlayerColliderConstants.PLAYER_EYEHEIGHT_LAY;
                break;
            case CROUCHING:
                result = PlayerColliderConstants.PLAYER_EYEHEIGHT_CRAWL;
                break;
            default:
                break;
        }
        info.setReturnValue(Minecraft.getInstance().player!=null?result*P.getScale():result);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/player/Player;getSpeed()F")
    private void getSpeed(CallbackInfoReturnable<Float> info) {
        info.cancel();
        Player player = (Player)(Object)this;
        info.setReturnValue((float)this.getAttributeValue(Attributes.MOVEMENT_SPEED)*PlayerLife.SpeedMultiply(player));
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/player/Player;canEat(Z)Z")
    private void canEat(boolean p_36392_, CallbackInfoReturnable<Boolean> info) {
        info.cancel();
        info.setReturnValue(true);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/player/Player;getPortalWaitTime()I")
    private void getPortalWaitTime(CallbackInfoReturnable<Integer> info) {
        info.cancel();
        info.setReturnValue(Integer.MAX_VALUE);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/world/entity/player/Player;updatePlayerPose()V")
    protected void updatePlayerPose(CallbackInfo info) {
        Player player = (Player)(Object)this;
        Pose pose = PlayerLife.ResultPose(player);
        if(pose!=null){
            player.setPose(pose);
            info.cancel();
        }
    }

    @Shadow
    public Iterable<ItemStack> getArmorSlots() {return null;}
    @Shadow
    public ItemStack getItemBySlot(EquipmentSlot equipmentSlot) {return null;}
    @Shadow
    public void setItemSlot(EquipmentSlot equipmentSlot, ItemStack itemStack) {}
    @Shadow
    public HumanoidArm getMainArm() {return null;}
    @Shadow
    private void touch(Entity p_36278_) {}
    @Shadow
    protected boolean canPlayerFitWithinBlocksAndEntitiesWhen(Pose p_297636_) {return false;}
}
