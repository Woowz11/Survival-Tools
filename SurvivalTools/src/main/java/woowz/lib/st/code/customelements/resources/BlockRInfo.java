package woowz.lib.st.code.customelements.resources;

import woowz.lib.st.code.customelements.base.ID;
import woowz.lib.st.code.customelements.info.BlockInfo;
import woowz.lib.st.code.customelements.info.ItemInfo;
import woowz.lib.st.code.customelements.info.ObjectInfo;

public class BlockRInfo extends ItemRInfo {
    /* Информация об блоке */
    public BlockInfo BInfo;

    public BlockRInfo(ID IDD_, BlockInfo info, ItemInfo info2, ObjectInfo info3){
        super(IDD_,info2,info3);
        BInfo = info==null?new BlockInfo():info;
        this.ThatBlock = true;
    }

    public BlockRInfo(ID IDD_, BlockInfo info, ObjectInfo info2){
        this(IDD_,info,null,info2);
    }

    public BlockRInfo(ID IDD_, BlockInfo info, ItemInfo info2){
        this(IDD_,info,info2,null);
    }

    public BlockRInfo(ID IDD_,BlockInfo info){
        this(IDD_,info, (ItemInfo) null);
    }

    public BlockRInfo(ID IDD_){
        this(IDD_,null);
    }

    public BlockRInfo Clone(String ToID, String ToRus, String ToEng){
        return new BlockRInfo(this.IDD.AddToID(ToID,ToRus,ToEng),this.BInfo,this.IInfo,this.OInfo);
    }

    public BlockRInfo MakeToSlab(){
        return this.Clone("_slab"," (Плита)"," (Slab)");
    }

    public BlockRInfo MakeToStairs(){
        return this.Clone("_stairs"," (Ступеньки)"," (Stairs)");
    }
}
