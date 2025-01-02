package woowz.lib.st.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woowz.lib.st.constants.PlayerColliderConstants;

@Mixin(Player.class)
public class MixinPlayer {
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
}
