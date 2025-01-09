package woowz.lib.st.mixinhelper;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class EntityCameraOffset {
    private static final float COFFSET_DEFAULT = 0.25f;
    private static final float COFFSET_CRAWL = 0.5f;

    public static Vec3 go(Entity entity){
        if(Minecraft.getInstance().options.getCameraType()== CameraType.FIRST_PERSON) {

            float newcameraoffset = COFFSET_DEFAULT;
            if (entity.isVisuallySwimming()) {
                newcameraoffset = COFFSET_CRAWL;
            }
            float scale = 1;
            if (entity instanceof Player) {
                scale = ((Player) entity).getScale();
            }
            Vec3 result = new Vec3(0, 0, (double) newcameraoffset * (double) scale);
            result = result.yRot(-entity.getYRot() * ((float) Math.PI / 180));
            return result;
        }else{
            return Vec3.ZERO;
        }
    }
}
