package woowz.lib.st.resources;

import woowz.lib.st.code.customelements.base.ID;
import woowz.lib.st.code.customelements.info.ObjectInfo;
import woowz.lib.st.code.customelements.info.details.TextureInfo;
import woowz.lib.st.code.customelements.resources.ItemRInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ItemResources {
    public static final String ITEM_NOTFOUND = "debug_notfound";

    public static List<ItemRInfo> Resource = new ArrayList<>(Arrays.asList(
            new ItemRInfo(new ID("debug","Тестовый предмет","Test Item"),
                    new ObjectInfo(new TextureInfo("item/debug/new"))
            ),
            new ItemRInfo(new ID(ITEM_NOTFOUND,"Не найденный предмет!","Not Found Item!"),
                    new ObjectInfo(new TextureInfo("item/debug/notfound"))
            )
    ));
}
