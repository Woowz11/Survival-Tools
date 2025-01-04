package woowz.lib.st.resources;

import woowz.lib.st.code.customelements.base.ID;
import woowz.lib.st.code.customelements.info.BlockInfo;
import woowz.lib.st.code.customelements.info.ObjectInfo;
import woowz.lib.st.code.customelements.info.details.BlockShapesInfo;
import woowz.lib.st.code.customelements.info.details.TextureInfo;
import woowz.lib.st.code.customelements.resources.BlockRInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BlockResources {
    public static final String BLOCK_NOTFOUND = "debug_notfound_block";

    public static List<BlockRInfo> Resource = new ArrayList<>(Arrays.asList(
            new BlockRInfo(new ID("debug_block","Тестовый блок","Test Block"),
                    new BlockInfo(new BlockShapesInfo(true)),
                    new ObjectInfo(new TextureInfo("block/debug/new"))
            ),
            new BlockRInfo(new ID(BLOCK_NOTFOUND,"Не найденный блок!","Not Found Block!"),
                    null,
                    new ObjectInfo(new TextureInfo("block/debug/notfound"))
            ),
            new BlockRInfo(new ID("debug_wip_block","В разработке!","WIP!"),
                    new BlockInfo(new BlockShapesInfo(true)),
                    new ObjectInfo(new TextureInfo("block/debug/wip"))
            ),
            new BlockRInfo(new ID("debug_unfinishedzone_block","Не завершённая зона!","Unfinished Zone!"),
                    null,
                    new ObjectInfo(new TextureInfo("block/debug/unfinishedzone"))
            ),
            new BlockRInfo(new ID("debug_admin_block","Админский блок","Admin Block"),
                    null,
                    new ObjectInfo(new TextureInfo("block/debug/admin"))
            )
    ));
}
