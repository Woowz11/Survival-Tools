package woowz.lib.st.customminecraft.blockstate;

import net.minecraft.util.StringRepresentable;

public enum STBlockDirectionRotation implements StringRepresentable {
    TOP_RIGHT("tr"),
    TOP_LEFT("tl"),
    TOP_FRONT("tf"),
    TOP_BACK("tb"),
    BOTTOM_RIGHT("dr"),
    BOTTOM_LEFT("dl"),
    BOTTOM_FRONT("df"),
    BOTTOM_BACK("db"),
    RIGHT("r"),
    LEFT("l"),
    FRONT("f"),
    BACK("b");

    private final String name;

    private STBlockDirectionRotation(final String str){
        this.name = str;
    }

    public String toString(){
        return this.name;
    }

    public String getSerializedName(){
        return this.name;
    }
}
