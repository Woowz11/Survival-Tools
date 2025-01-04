package woowz.lib.st.code.improved;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import woowz.lib.st.customminecraft.blockstate.STBlockDirectionRotation;

public class BS {
    /* Получить поворот блока относительно игрока */
    public static STBlockDirectionRotation getHorizontalDirection_SDR(BlockPlaceContext bpc, boolean ThatTop) {
        Direction dir = bpc.getHorizontalDirection().getOpposite();
        return (dir==Direction.NORTH?(ThatTop?STBlockDirectionRotation.TOP_BACK:STBlockDirectionRotation.BOTTOM_BACK):(dir==Direction.SOUTH?(ThatTop?STBlockDirectionRotation.TOP_FRONT:STBlockDirectionRotation.BOTTOM_FRONT):(dir==Direction.EAST?(ThatTop?STBlockDirectionRotation.TOP_LEFT:STBlockDirectionRotation.BOTTOM_LEFT):(ThatTop?STBlockDirectionRotation.TOP_RIGHT:STBlockDirectionRotation.BOTTOM_RIGHT))));
    }
}
