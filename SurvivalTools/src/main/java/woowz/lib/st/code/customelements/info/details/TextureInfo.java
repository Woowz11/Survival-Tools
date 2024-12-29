package woowz.lib.st.code.customelements.info.details;

public class TextureInfo {
    public final String MainTexture;

    public static final String EmptyTexture = "block/debug/empty";

    public TextureInfo(String MainTexture_){
        MainTexture = MainTexture_;
    }

    public TextureInfo(){
        this(EmptyTexture);
    }
}
