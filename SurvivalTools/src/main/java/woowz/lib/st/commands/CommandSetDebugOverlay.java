package woowz.lib.st.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import woowz.lib.st.code.improved.SC;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.gui.DebugOverlay;
import woowz.lib.st.variables_and_sync.PermanentPlayerData;

import java.util.function.Consumer;

public class CommandSetDebugOverlay {
    public static Consumer<CommandDispatcher<CommandSourceStack>> register = dis -> {
        dis.register(
                Commands.literal(BaseConstants.ModID +"_setdebugoverlay")
                        .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.argument("id", IntegerArgumentType.integer(-1, DebugOverlay.MaxDebugOverlayID))
                                .executes(context -> {
                                    int id = context.getArgument("id",Integer.class);
                                    return execute(context,id);
                                })
                        )
        );
    };

    private static int execute(CommandContext<CommandSourceStack> context, int id) throws CommandSyntaxException {
        CommandSourceStack s = context.getSource();

        PermanentPlayerData.Run(s.getPlayer(),data->{
            data.info.DEBUG_DebugOverlay.setValue(id);
        });

        s.sendSuccess(() -> {
            return SC.MakeGreen(SC.Translate("command.debugoverlay","{debugoverlaytype}",SC.GREEN_D+id+": "+SC.TranslateString("debugoverlay.type."+id)+SC.GREEN));
        },true);
        return 1;
    }
}
