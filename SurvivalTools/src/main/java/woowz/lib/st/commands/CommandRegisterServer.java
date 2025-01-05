package woowz.lib.st.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.code.enums.main.Project;
import woowz.lib.st.code.improved.SC;
import woowz.lib.st.variables_and_sync.GlobalData;

import java.util.function.Consumer;

public class CommandRegisterServer {
    public static Consumer<CommandDispatcher<CommandSourceStack>> register = dis -> {
        dis.register(
                Commands.literal(BaseConstants.ModID +"_registerserver")
                        .requires(source -> source.hasPermission(Commands.LEVEL_OWNERS))
                        .then(Commands.argument("project", StringArgumentType.word())
                                .suggests((context, builder) -> {
                                    for(Project p : Project.values()){
                                        builder.suggest(p.name());
                                    }

                                    return builder.buildFuture();
                                })
                                .then(Commands.argument("build", BoolArgumentType.bool())
                                        .executes(context -> {
                                            Project p = Project.valueOf(context.getArgument("project",String.class));
                                            boolean build = context.getArgument("build",Boolean.class);
                                            return execute(context,p,build);
                                        })
                                )
                        )
        );
    };

    private static void Run(CommandSourceStack s, String command){
        LocalPlayer player = Minecraft.getInstance().player;
        player.connection.sendCommand(command);
    }

    private static void Gamerule(CommandSourceStack s, String gamerule, String value){
        Run(s,"gamerule "+gamerule+" "+value);
    }

    private static int execute(CommandContext<CommandSourceStack> context, Project p, boolean build) throws CommandSyntaxException {
        CommandSourceStack s = context.getSource();

        GlobalData.Run(s,data->{
            data.info.ProjectType = p;
            data.info.BuildMode = build;
        });

        String OnlyPlayers = "@a";
        String WithoutPlayers = "@e[type=!minecraft:player]";
        String Everyone = "@e";

        Gamerule(s,"announceAdvancements","false");
        Gamerule(s,"commandModificationBlockLimit",build?"1000000":"32768");
        Gamerule(s,"disableElytraMovementCheck","true");
        Gamerule(s,"disableRaids","true");
        Gamerule(s,"doFireTick","false");
        Gamerule(s,"doInsomnia","false");
        Gamerule(s,"doMobSpawning","false");
        Gamerule(s,"doPatrolSpawning","false");
        Gamerule(s,"doTraderSpawning","false");
        Gamerule(s,"doVinesSpread","false");
        Gamerule(s,"doWeatherCycle","false");
        Gamerule(s,"doWardenSpawning","false");
        Gamerule(s,"enderPearlsVanishOnDeath","false");
        Gamerule(s,"keepInventory",build?"true":"false");
        Gamerule(s,"maxEntityCramming","0");
        Gamerule(s,"mobGriefing","false");
        Gamerule(s,"naturalRegeneration","false");
        Gamerule(s,"playersNetherPortalCreativeDelay","100000");
        Gamerule(s,"playersNetherPortalDefaultDelay","100000");
        Gamerule(s,"projectilesCanBreakBlocks","false");
        Gamerule(s,"randomTickSpeed",build?"0":"512");
        Gamerule(s,"reducedDebugInfo",build?"false":"true");
        Gamerule(s,"showDeathMessages",build?"true":"false");
        Gamerule(s,"snowAccumulationHeight","0");
        Gamerule(s,"spawnRadius","0");
        Gamerule(s,"waterSourceConversion","false");

        Run(s,"difficulty hard");

        Run(s,"xp set "+OnlyPlayers+" 0");
        Run(s,"kill "+WithoutPlayers);
        Run(s,"kill "+WithoutPlayers); /* Это для слизней */
        Run(s,"kill "+WithoutPlayers); /* Это для слизней */
        Run(s,"kill "+WithoutPlayers); /* Это для слизней */
        Run(s,"kill "+WithoutPlayers); /* Это для выпавших предметов */

        if(!build){
            Run(s,"clear "+OnlyPlayers);
            Run(s,"effect clear "+Everyone);
        }

        s.sendSuccess(() -> {
            return SC.MakeGreen(SC.Translate("command.registerserver","{project}",SC.GREEN_D+p.name()+SC.GREEN,"{build}",SC.GREEN_D+build+SC.GREEN));
        },true);
        return 1;
    }
}
