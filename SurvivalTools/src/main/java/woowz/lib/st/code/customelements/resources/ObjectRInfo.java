package woowz.lib.st.code.customelements.resources;

import woowz.lib.st.code.customelements.base.ID;

public class ObjectRInfo {
    /* ID объекта */
    public final ID IDD;
    public ObjectRInfo(ID IDD_){
        IDD = IDD_;
    }

    public String ID(){
        return IDD.ID;
    }
}
