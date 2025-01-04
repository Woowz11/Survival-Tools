package woowz.lib.st.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public class MixinPlayerModel {
    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/model/PlayerModel;renderEars(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V")
    private void renderEars(PoseStack p_103402_, VertexConsumer p_103403_, int p_103404_, int p_103405_, CallbackInfo info) {
        info.cancel();
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/model/PlayerModel;renderCloak(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V")
    private void renderCloak(PoseStack p_103412_, VertexConsumer p_103413_, int p_103414_, int p_103415_,CallbackInfo info) {
        info.cancel();
    }
}
