package woowz.lib.st.customminecraft.blockstate;

import net.minecraft.util.StringRepresentable;

public enum STBlockDirection implements StringRepresentable {
    TOP("t"),
    BOTTOM("d"),
    RIGHT("r"),
    LEFT("l"),
    FRONT("f"),
    BACK("b");

    private final String name;

    private STBlockDirection(final String str){
        this.name = str;
    }

    public String toString(){
        return this.name;
    }

    public String getSerializedName(){
        return this.name;
    }
}
