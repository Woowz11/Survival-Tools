package woowz.lib.st.resources;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import woowz.lib.st.commands.CommandRegisterServer;
import woowz.lib.st.commands.CommandSetData;
import woowz.lib.st.commands.CommandSetDebugOverlay;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class CommandResources {
    public static final List<Consumer<CommandDispatcher<CommandSourceStack>>> Resource = new ArrayList<>(Arrays.asList(
            CommandRegisterServer.register, CommandSetData.register, CommandSetDebugOverlay.register
    ));
}
