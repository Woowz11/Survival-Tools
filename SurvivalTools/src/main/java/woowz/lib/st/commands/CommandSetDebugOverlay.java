package woowz.lib.st.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import woowz.lib.st.code.improved.SC;
import woowz.lib.st.constants.BaseConstants;

import java.util.function.Consumer;

public class CommandSetDebugOverlay {
    public static Consumer<CommandDispatcher<CommandSourceStack>> register = dis -> {
        dis.register(
                Commands.literal(BaseConstants.ModID +"_setdebugoverlay")
                        .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.argument("id", IntegerArgumentType.integer(-1,2))
                                .executes(context -> {
                                    int id = context.getArgument("id",Integer.class);
                                    return execute(context,id);
                                })
                        )
        );
    };

    private static int execute(CommandContext<CommandSourceStack> context, int id) throws CommandSyntaxException {
        CommandSourceStack s = context.getSource();

        s.sendSuccess(() -> {
            return SC.Default("popo gaga №2");
        },true);
        return 1;
    }
}
