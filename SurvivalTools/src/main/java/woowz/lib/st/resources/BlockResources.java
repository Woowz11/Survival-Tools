package woowz.lib.st.resources;

import woowz.lib.st.code.customelements.base.ID;
import woowz.lib.st.code.customelements.resources.BlockRInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BlockResources {
    public static List<BlockRInfo> Resource = new ArrayList<>(Arrays.asList(
        new BlockRInfo(new ID("debug_block"))
    ));
}
