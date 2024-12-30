package woowz.lib.st.code.customelements.resources;

import woowz.lib.st.code.customelements.base.ID;
import woowz.lib.st.code.customelements.info.ItemInfo;
import woowz.lib.st.code.customelements.info.ObjectInfo;

public class ItemRInfo extends ObjectRInfo {
    /* Информация об предмете */
    public ItemInfo IInfo;
    /* Это блок? */
    public boolean ThatBlock = false;

    public ItemRInfo(ID IDD_, ItemInfo info, ObjectInfo info2){
        super(IDD_,info2);
        IInfo = info==null?new ItemInfo():info;
    }

    public ItemRInfo(ID IDD_,ObjectInfo info){
        this(IDD_,null,info);
    }

    public ItemRInfo(ID IDD_,ItemInfo info){
        this(IDD_,info,null);
    }

    public ItemRInfo(ID IDD_){
        this(IDD_,(ItemInfo) null);
    }
}
