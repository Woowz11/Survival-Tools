package woowz.lib.st.code.customelements.info.details;

public class BlockShapesInfo {
    public final boolean Slab;
    public final boolean Stairs;

    public BlockShapesInfo(boolean Slab_, boolean Stairs_){
        Slab = Slab_;
        Stairs = Stairs_;
    }
    public BlockShapesInfo(boolean EnableAll){
        this(EnableAll,EnableAll);
    }
    public BlockShapesInfo(){
        this(false);
    }
}
