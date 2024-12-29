package woowz.lib.st.code.customelements.resources;

import woowz.lib.st.code.customelements.base.ID;
import woowz.lib.st.code.customelements.info.ObjectInfo;

public class ObjectRInfo {
    /* ID объекта */
    public final ID IDD;
    /* Информация об объекте */
    public ObjectInfo OInfo;

    public ObjectRInfo(ID IDD_, ObjectInfo info){
        IDD = IDD_;
        OInfo = info==null?new ObjectInfo():info;
    }
    public ObjectRInfo(ID IDD_){
        this(IDD_,null);
    }

    public String ID(){
        return IDD.ID;
    }
}
