package woowz.lib.st.code.customelements.info;

import woowz.lib.st.code.customelements.info.details.TextureInfo;

public class ObjectInfo {
    public TextureInfo Texture;

    public ObjectInfo(TextureInfo Texture_){
        Texture = Texture_==null?new TextureInfo():Texture_;
    }

    public ObjectInfo(){
        this(null);
    }
}
