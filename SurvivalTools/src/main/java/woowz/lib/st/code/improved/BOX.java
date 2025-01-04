package woowz.lib.st.code.improved;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BOX {
    /* Объеденить коллайдеры */
    public static VoxelShape Join(VoxelShape a, VoxelShape b){
        return Shapes.join(a,b,BooleanOp.OR);
    }

    /* Одиночный коллайдер */
    public static VoxelShape One(double x1, double y1, double z1, double x2, double y2, double z2){
        return Block.box(x1,y1,z1,x2,y2,z2);
    }

    /* Двойной коллайдер */
    public static VoxelShape Two(double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3, double z3, double x4, double y4, double z4){
        return Join(One(x1,y1,z1,x2,y2,z2),One(x3,y3,z3,x4,y4,z4));
    }
}
