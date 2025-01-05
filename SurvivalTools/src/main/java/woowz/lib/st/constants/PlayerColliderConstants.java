package woowz.lib.st.constants;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;

import java.util.HashMap;
import java.util.Map;

public class PlayerColliderConstants {
    public static final float PLAYER_HEIGHT = 2F;
    public static final float PLAYER_HEIGHT_CRAWL = 1.6F;
    public static final float PLAYER_WIDTH = 0.4F;
    public static final float PLAYER_WIDTH_LAY = 0.8F;
    public static final float PLAYER_EYEHEIGHT = 1.75F;
    public static final float PLAYER_EYEHEIGHT_CRAWL = 1.4F;
    public static final float PLAYER_EYEHEIGHT_LAY = 0.45F;

    public static final EntityDimensions STANDING_DIMENSIONS = EntityDimensions.scalable(PLAYER_WIDTH, PLAYER_HEIGHT);
    public static final Map<Pose, EntityDimensions> POSES = new HashMap<Pose, EntityDimensions>(){{
        put(Pose.STANDING, STANDING_DIMENSIONS);
        put(Pose.SLEEPING, EntityDimensions.fixed(PLAYER_WIDTH,PLAYER_WIDTH));
        put(Pose.FALL_FLYING, EntityDimensions.scalable(PLAYER_WIDTH,PLAYER_WIDTH));
        put(Pose.SWIMMING, EntityDimensions.scalable(PLAYER_WIDTH_LAY,PLAYER_WIDTH));
        put(Pose.SPIN_ATTACK, EntityDimensions.scalable(PLAYER_WIDTH,PLAYER_WIDTH));
        put(Pose.CROUCHING, EntityDimensions.scalable(PLAYER_WIDTH,PLAYER_HEIGHT_CRAWL));
        put(Pose.DYING, EntityDimensions.fixed(PLAYER_WIDTH,PLAYER_WIDTH));
    }};
}
