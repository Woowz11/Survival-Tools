package woowz.lib.st.code.improved;

import net.minecraft.network.chat.Component;

public class SC {
    public static String CC       = "§";
    public static String GREEN    = CC+"a";
    public static String YELLOW   = CC+"e";
    public static String RED      = CC+"c";
    public static String GREEN_D  = CC+"2";
    public static String YELLOW_D = CC+"6";
    public static String RED_D    = CC+"4";

    /* Изменение стиля */
    public static Component MakeAllToStyle(Component target,String stylechar){
        return Default(stylechar+target.getString());
    }

    /* Сделать зелёным текст */
    public static Component MakeGreen(Component target){
        return MakeAllToStyle(target,GREEN);
    }

    /* Сделать жёлтым текст */
    public static Component MakeYellow(Component target){
        return MakeAllToStyle(target,YELLOW);
    }

    /* Сделать красным текст */
    public static Component MakeRed(Component target){
        return MakeAllToStyle(target,RED);
    }

    /* Создание простой */
    public static Component Default(String text){
        return Component.literal(text);
    }

    /* Перевести строку */
    public static String TranslateString(String text){
        return Translate(text).getString();
    }

    /* Перевести */
    public static Component Translate(String text){
        return Component.translatable(text);
    }

    public static Component Translate(String text, String that1, String tothat1, String that2, String tothat2){
        return Default(TranslateString(text).replace(that1,tothat1).replace(that2,tothat2));
    }

    public static Component Translate(String text, String that1, String tothat1){
        return Translate(text,that1,tothat1,"","");
    }
}
