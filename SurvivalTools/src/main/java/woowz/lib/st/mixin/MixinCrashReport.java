package woowz.lib.st.mixin;

import net.minecraft.CrashReport;
import net.minecraft.Util;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Mixin(CrashReport.class)
public class MixinCrashReport {
    @Shadow @Final
    private String title;

    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("ss:mm:HH dd-MM-yyyy", Locale.ROOT);

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/CrashReport;getFriendlyReport()Ljava/lang/String;")
    public void getFriendlyReport(CallbackInfoReturnable<String> info) {
        info.cancel();

        StringBuilder stringbuilder = new StringBuilder();
        stringbuilder.append("----!!! SurvivalTools краш репорт !!!----\n");
        stringbuilder.append("\n");
        stringbuilder.append(getErrorComment_());
        stringbuilder.append("\n\n");
        stringbuilder.append("Время: ");
        stringbuilder.append(dtf.format(ZonedDateTime.now()));
        stringbuilder.append("\n");
        stringbuilder.append("Описание: ");
        stringbuilder.append(this.title);
        stringbuilder.append("\n\n");
        stringbuilder.append(this.getExceptionMessage());
        String nextmessage = "Подробное описание ошибки, ее путь кода и все известные детали приведены ниже:";
        stringbuilder.append("\n\n"+nextmessage+"\n");

        stringbuilder.append("-".repeat(nextmessage.length()));

        stringbuilder.append("\n\n");
        this.getDetails(stringbuilder);

        info.setReturnValue(stringbuilder.toString());
    }

    private static String getErrorComment_(){
        String result = "";

        String[] astring = new String[]{
                "Говно!!!",
                "Удалите игру не играйте больше это такое калово!",
                "ХУЙНЯ!",
                "УРОДЫ ТУПЫЕ КТО ЭТО КОДИЛ",
                "JAVA ХУЙНЯ ПОДЗАЛУПНАЯ, ЛУЧШЕ БЫ МАЙН НА С++ НАПИСАЛИ",
                "Фу воняет",
                "Если эта ошибка ещё раз вылезет, я выпелюсь",
                "Боже ну что за говно опять",
                "Уродство",
                "Ненавижу блять",
                "Нахуя я эти комментарии поменял никчёмные",
                "НЕБУДЕТ БОЛЬШЕ ДОБРЕНЬКИХ КОММЕНТАРИЕВ ОТ МАЙНКРАФТА! ТЕПЕРЬ ТУТ ГНЕВНЫЕ КОММЕНТАРИИ ОТ ВУВЗА",
                "卐",
                "Твою мать!"
        };

        try {
            result = astring[(int)(Util.getNanos() % (long)astring.length)];
        } catch (Throwable var2) {
            result = "Вы представляете? это говно такое, что даже не загрузило смешной комментарий к ошибке, во чудики";
        }
        return result;
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/CrashReport;getErrorComment()Ljava/lang/String;")
    private static void getErrorComment(CallbackInfoReturnable<String> info) {
        info.cancel();
        info.setReturnValue(getErrorComment_());
    }

    @Shadow
    public void getDetails(StringBuilder p_127520_) {}

    @Shadow
    public String getExceptionMessage() {return "";}
}
