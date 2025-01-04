package woowz.lib.st.code.customelements.info;

import woowz.lib.st.code.customelements.info.details.BlockShapesInfo;

public class BlockInfo {
    public final BlockShapesInfo BlockShapes;
    public BlockInfo(BlockShapesInfo bsi){
        BlockShapes = bsi;
    }
    public BlockInfo(){
        this(new BlockShapesInfo());
    }
}
