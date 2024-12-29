package woowz.lib.st.resources;

import woowz.lib.st.code.customelements.base.ID;
import woowz.lib.st.code.customelements.resources.ItemRInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ItemResources {
    public static List<ItemRInfo> Resource = new ArrayList<>(Arrays.asList(
        new ItemRInfo(new ID("debug_item"))
    ));
}
