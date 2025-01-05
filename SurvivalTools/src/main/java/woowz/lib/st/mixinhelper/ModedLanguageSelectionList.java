package woowz.lib.st.mixinhelper;

import com.mojang.logging.LogUtils;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.LanguageSelectScreen;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import woowz.lib.st.code.improved.SC;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@OnlyIn(Dist.CLIENT)
public class ModedLanguageSelectionList extends ObjectSelectionList<ModedLanguageSelectionList.Entry> {

    public final LanguageSelectScreen lss;

    public ModedLanguageSelectionList(Minecraft minecraft, LanguageSelectScreen lss_) {
        super(minecraft, lss_.width, lss_.height - 93, 32, 18);
        lss = lss_;
        LanguageManager languageManager = minecraft.getLanguageManager();
        String $$1 = languageManager.getSelected();
        languageManager.getLanguages().forEach((lang_code, p_265377_) -> {
            if(lang_code.equals("ru_ru")||lang_code.equals("en_us")) {
                ModedLanguageSelectionList.Entry $$3 = new ModedLanguageSelectionList.Entry(lang_code, p_265377_, lss, this,lang_code.equals("ru_ru"));
                this.addEntry($$3);
                if ($$1.equals(lang_code)) {
                    this.setSelected($$3);
                }
            }
        });
        if (this.getSelected() != null) {
            this.centerScrollOn((ModedLanguageSelectionList.Entry)this.getSelected());
        }

    }

    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 20;
    }

    public int getRowWidth() {
        return super.getRowWidth() + 50;
    }

    @OnlyIn(Dist.CLIENT)
    public class Entry extends ObjectSelectionList.Entry<ModedLanguageSelectionList.Entry> {
        public final String code;
        private final Component language;
        private long lastClickTime;
        private final LanguageSelectScreen lss;
        private final ModedLanguageSelectionList mlsl;
        private final Minecraft minecraft = Minecraft.getInstance();
        public final boolean ThatRussian;

        public Entry(String p_265319_, LanguageInfo p_265357_, LanguageSelectScreen lss_, ModedLanguageSelectionList mlsl_, boolean thatrussian) {
            this.code = p_265319_;
            this.ThatRussian = thatrussian;
            this.language = SC.Translate("lang."+(thatrussian?"ru":"en"));
            this.lss = lss_;
            this.mlsl = mlsl_;
        }

        public void render(GuiGraphics p_282025_, int p_283548_, int p_282485_, int p_282109_, int p_283314_, int p_283303_, int p_281337_, int p_283527_, boolean p_283295_, float p_282169_) {
            p_282025_.drawCenteredString(minecraft.font, this.language, lss.width / 2, p_282485_ + 4, 16777215);
        }

        public boolean mouseClicked(double p_96122_, double p_96123_, int p_96124_) {
            this.select();
            if (Util.getMillis() - this.lastClickTime < 250L) {
                try {
                    Method meth = lss.getClass().getDeclaredMethod("onDone");
                    meth.setAccessible(true);
                    meth.invoke(lss);
                } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                    throw new RuntimeException(e);
                }
            }

            this.lastClickTime = Util.getMillis();
            return true;
        }

        public void select() {
            mlsl.setSelected(this);
        }

        public Component getNarration() {
            return Component.translatable("narrator.select", new Object[]{this.language});
        }
    }
}
