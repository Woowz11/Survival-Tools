package woowz.lib.st.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woowz.lib.st.player.PlayerLife;

@Mixin(LocalPlayer.class)
public class MixinLocalPlayer extends AbstractClientPlayer {
    public MixinLocalPlayer(ClientLevel p_250460_, GameProfile p_249912_) {
        super(p_250460_, p_249912_);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/player/LocalPlayer;canStartSprinting()Z")
    private void canStartSprinting(CallbackInfoReturnable<Boolean> info) {
        info.cancel();
        boolean result = !this.isSprinting() && this.hasEnoughImpulseToStartSprinting() && !this.isUsingItem() && (!this.isPassenger() || this.vehicleCanSprint(this.getVehicle())) && !this.isFallFlying();
        result &= PlayerLife.CanRun((AbstractClientPlayer)(Object)this);
        info.setReturnValue(result);
    }

    @Shadow
    private boolean hasEnoughImpulseToStartSprinting() {return false;}
    @Shadow
    private boolean vehicleCanSprint(Entity p_265184_) {return false;}
}
