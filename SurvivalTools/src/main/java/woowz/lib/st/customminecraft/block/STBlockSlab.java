package woowz.lib.st.customminecraft.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woowz.lib.st.code.improved.BOX;
import woowz.lib.st.customminecraft.blockstate.STBlockDirection;

import javax.annotation.Nullable;

public class STBlockSlab extends STBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<STBlockSlab> CODEC = simpleCodec(STBlockSlab::new);
    public static final EnumProperty<STBlockDirection> TYPE;
    public static final BooleanProperty WATERLOGGED;
    protected static final VoxelShape BOTTOM_COLLISION;
    protected static final VoxelShape TOP_COLLISION;
    protected static final VoxelShape RIGHT_COLLISION;
    protected static final VoxelShape LEFT_COLLISION;
    protected static final VoxelShape FRONT_COLLISION;
    protected static final VoxelShape BACK_COLLISION;

    public MapCodec<? extends STBlockSlab> codec(){
        return CODEC;
    }

    public STBlockSlab(Properties prop){
        super(prop);
        this.registerDefaultState((this.defaultBlockState().setValue(TYPE, STBlockDirection.BOTTOM)).setValue(WATERLOGGED,false));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> sd){
        sd.add(new Property[]{TYPE,WATERLOGGED});
    }

    public VoxelShape getShape(BlockState state, BlockGetter bg, BlockPos pos, CollisionContext colcon) {
        STBlockDirection st = (STBlockDirection)state.getValue(TYPE);
        switch (st) {
            case TOP -> {
                return TOP_COLLISION;
            }
            case BOTTOM -> {
                return BOTTOM_COLLISION;
            }
            case RIGHT -> {
                return RIGHT_COLLISION;
            }
            case LEFT -> {
                return LEFT_COLLISION;
            }
            case FRONT -> {
                return FRONT_COLLISION;
            }
            default -> {
                return BACK_COLLISION;
            }
        }
    }

    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext bpc) {
        BlockPos pos = bpc.getClickedPos();
        FluidState fs = bpc.getLevel().getFluidState(pos);
        BlockState bs = (BlockState) ((BlockState) this.defaultBlockState().setValue(TYPE, STBlockDirection.BOTTOM)).setValue(WATERLOGGED, fs.getType() == Fluids.WATER);
        Direction dir = bpc.getClickedFace();
        BlockState result = null;
        switch (dir){
            case DOWN:
                result = (BlockState) bs.setValue(TYPE, STBlockDirection.TOP);
                break;
            case UP:
                result = (BlockState) bs.setValue(TYPE, STBlockDirection.BOTTOM);
                break;
            case NORTH:
                result = (BlockState) bs.setValue(TYPE, STBlockDirection.BACK);
                break;
            case SOUTH:
                result = (BlockState) bs.setValue(TYPE, STBlockDirection.FRONT);
                break;
            case EAST:
                result = (BlockState) bs.setValue(TYPE, STBlockDirection.LEFT);
                break;
            case WEST:
                result = (BlockState) bs.setValue(TYPE, STBlockDirection.RIGHT);
                break;
        }
        return result;
    }

    public FluidState getFluidState(BlockState bs) {
        return (Boolean) bs.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(bs);
    }

    public boolean placeLiquid(LevelAccessor la, BlockPos pos, BlockState ps, FluidState fs) {
        return true;
    }

    public boolean canPlaceLiquid(@Nullable Player plr, BlockGetter bg, BlockPos pos, BlockState bs, Fluid f) {
        return true;
    }

    public BlockState updateShape(BlockState bs, Direction dir, BlockState bs2, LevelAccessor la, BlockPos pos, BlockPos pos2) {
        if ((Boolean) bs.getValue(WATERLOGGED)) {
            la.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(la));
        }

        return super.updateShape(bs, dir, bs2, la, pos, pos2);
    }

    protected boolean isPathfindable(BlockState bs, PathComputationType pct) {
        switch (pct) {
            case LAND -> {
                return false;
            }
            case WATER -> {
                return bs.getFluidState().is(FluidTags.WATER);
            }
            case AIR -> {
                return false;
            }
            default -> {
                return false;
            }
        }
    }

    static {
        TYPE = EnumProperty.create("type", STBlockDirection.class);;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        BOTTOM_COLLISION = BOX.One(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
        TOP_COLLISION    = BOX.One(0.0, 8.0, 0.0, 16.0, 16.0, 16.0);
        RIGHT_COLLISION  = BOX.One(8.0, 0.0, 0.0, 16.0, 16.0, 16.0);
        LEFT_COLLISION   = BOX.One(0.0, 0.0, 0.0, 8.0 , 16.0, 16.0);
        FRONT_COLLISION  = BOX.One(0.0, 0.0, 0.0, 16.0, 16.0, 8.0 );
        BACK_COLLISION   = BOX.One(0.0, 0.0, 8.0, 16.0, 16.0, 16.0);
    }
}
