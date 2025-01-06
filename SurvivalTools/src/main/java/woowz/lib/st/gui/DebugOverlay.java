package woowz.lib.st.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Math;
import woowz.lib.st.code.improved.SC;
import woowz.lib.st.variables_and_sync.GlobalData;
import woowz.lib.st.variables_and_sync.PermanentPlayerData;
import woowz.lib.st.variables_and_sync.PlayerData;
import woowz.lib.st.variables_and_sync.storage.GlobalDataStorage;
import woowz.lib.st.variables_and_sync.storage.PermanentPlayerDataStorage;
import woowz.lib.st.variables_and_sync.storage.PlayerDataStorage;

import java.util.ArrayList;
import java.util.List;

enum Dir{
    Left,
    Center,
    Right
}

@OnlyIn(Dist.CLIENT)
public class DebugOverlay {
    private static final Minecraft minecraft = Minecraft.getInstance();
    private static final Font font = minecraft.font;

    private static void renderText(GuiGraphics gg, List<String> massive, int align){
        int i = 0;
        for(String message : massive){
            int screenwidth = gg.guiWidth();
            int textwidth = font.width(message);

            int xmin = 6;
            int xmax = screenwidth - xmin;
            int ymin = xmin;
            int x = Math.clamp((align == -1 ? 0 : (align == 0 ? ((int) Math.floor((float) screenwidth / 2 - (float) textwidth / 2)) : screenwidth - textwidth)), xmin, xmax) - (align == 1 ? xmin : 0);
            int y = ymin + i * 9;

            gg.fill(x - 1, y - 1, x + textwidth, y + 8, -1873784752);
            gg.drawString(font, message, x, y, 14737632, false);
            i++;
        }
    }

    private static List<String> Left = new ArrayList<>();
    private static List<String> Middle = new ArrayList<>();
    private static List<String> Right = new ArrayList<>();

    private static String Translate(String translatedmessage){
        return SC.TranslateString("debugoverlay."+translatedmessage);
    }

    private static void AddToDT(Dir dir, String message){
        switch (dir){
            case Left:
                Left.add(message);
                break;
            case Center:
                Middle.add(message);
                break;
            default:
                Right.add(message);
                break;
        }
    }

    private static void DT(Dir dir, String translatedmessage, Object value){
        AddToDT(dir,Translate(translatedmessage)+": "+value.toString());
    }

    private static void DT(Dir dir, String message){
        AddToDT(dir, Translate(message));
    }

    public static final int MaxDebugOverlayID = 3;
    public static void render(GuiGraphics gg, int id, boolean extramode){
        Left = new ArrayList<>();
        Middle = new ArrayList<>();
        Right = new ArrayList<>();

        PlayerDataStorage PDS = PlayerData.clientinfo;
        PermanentPlayerDataStorage PPDS = PermanentPlayerData.clientinfo;
        GlobalDataStorage GDS = GlobalData.clientinfo;

        DT(Dir.Right,"id",extramode?id+"/"+MaxDebugOverlayID:id);
        DT(Dir.Right,"type."+id);

        switch (id){
            case 0:

                break;
            case 1:
                DT(Dir.Left,"height",extramode?PDS.Height.getValue()+" ("+(PDS.Height.getValue()*2)+"m)":(PDS.Height.getValue()*200)+"cm");
                DT(Dir.Left,"docrawl",PDS.DoCrawl);
                DT(Dir.Left,"pose",PDS.Pose.name());
                break;
            case 2:
                DT(Dir.Left,"project",GDS.ProjectType);
                DT(Dir.Left,"buildmode",GDS.BuildMode);
                break;
            case 3:
                DT(Dir.Left,"camera",PPDS.DEBUG_Camera.name());
                break;
            default:
                break;
        }

        minecraft.getProfiler().push("debug");
        gg.drawManaged(() -> {
            renderText(gg,Left,-1);
            renderText(gg,Middle,0);
            renderText(gg,Right,1);
        });
        minecraft.getProfiler().pop();
    }
}
