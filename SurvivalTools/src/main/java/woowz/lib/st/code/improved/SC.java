package woowz.lib.st.code.improved;

import net.minecraft.network.chat.Component;

public class SC {
    public static Component Default(String text){
        return Component.literal(text);
    }
    public static Component Translate(String text){
        return Component.translatable(text);
    }
    public static String TranslateString(String text){
        return Translate(text).getString();
    }

    public static Component Translate(String text, String that1, String tothat1, String that2, String tothat2){
        return Default(TranslateString(text).replace(that1,tothat1).replace(that2,tothat2));
    }
    public static Component Translate(String text, String that1, String tothat1){
        return Translate(text,that1,tothat1,"","");
    }
}
