package woowz.lib.st.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import woowz.lib.st.code.customelements.custom.LimitedInt;
import woowz.lib.st.constants.BaseConstants;
import woowz.lib.st.code.customelements.custom.LimitedFloat;
import woowz.lib.st.code.improved.SC;
import woowz.lib.st.variables_and_sync.PermanentPlayerData;
import woowz.lib.st.variables_and_sync.PlayerData;
import woowz.lib.st.variables_and_sync.actions.CtS_SetPlayerValue;
import woowz.lib.st.variables_and_sync.storage.PermanentPlayerDataStorage;
import woowz.lib.st.variables_and_sync.storage.PlayerDataStorage;
import woowz.lib.st.variables_and_sync.sync.ModSync;

import javax.swing.text.html.parser.Entity;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.function.Consumer;

public class CommandSetData {
    private static PlayerDataStorage DefaultPDS = new PlayerDataStorage();
    private static PermanentPlayerDataStorage DefaultPPDS = new PermanentPlayerDataStorage();

    private static Collection<?> GetTarget(CommandContext<CommandSourceStack> context,String type){
        try {
            return (type.equals("global")?null:(type.equals("entity")?EntityArgument.getEntities(context,"target"):EntityArgument.getPlayers(context,"target")));
        } catch (CommandSyntaxException e) {
            LogUtils.getLogger().error(e.getLocalizedMessage());
            return null;
        }
    }

    private static LiteralArgumentBuilder<CommandSourceStack> StepFour(LiteralArgumentBuilder<CommandSourceStack> css, String type, String action, Field field) {
        if(action.equals("set")){
            String fieldtype = field.getType().getName();
            LogUtils.getLogger().info("Команда SetData регистрация: "+type+" -> "+field.getName()+" -> "+fieldtype);
            Object DefaultValue = null;
            try{
                DefaultValue = field.get(type.equals("permanentplayer")?DefaultPPDS:DefaultPDS);
            } catch (IllegalAccessException e) {
                LogUtils.getLogger().error(e.getLocalizedMessage());
            }
            switch (fieldtype){
                case "woowz.lib.st.code.customelements.custom.LimitedFloat":
                    LimitedFloat val = (LimitedFloat)DefaultValue;
                    if(val.hasmin&&val.hasmax){
                        return css.then(Commands.argument("value", FloatArgumentType.floatArg(val.min,val.max))
                                .executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),context.getArgument("value",Float.class))));
                    }else{
                        if(val.hasmin){
                            return css.then(Commands.argument("value", FloatArgumentType.floatArg(val.min))
                                    .executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),context.getArgument("value",Float.class))));
                        }else if(val.hasmax){
                            return css.then(Commands.argument("value", FloatArgumentType.floatArg(-3.4028235E38F,val.max))
                                    .executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),context.getArgument("value",Float.class))));
                        }else{
                            return css.then(Commands.argument("value", FloatArgumentType.floatArg())
                                    .executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),context.getArgument("value",Float.class))));
                        }
                    }
                case "woowz.lib.st.code.customelements.custom.LimitedInt":
                    LimitedInt val2 = (LimitedInt)DefaultValue;
                    if(val2.hasmin&&val2.hasmax){
                        return css.then(Commands.argument("value", IntegerArgumentType.integer(val2.min,val2.max))
                                .executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),context.getArgument("value",Integer.class))));
                    }else{
                        if(val2.hasmin){
                            return css.then(Commands.argument("value", IntegerArgumentType.integer(val2.min))
                                    .executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),context.getArgument("value",Integer.class))));
                        }else if(val2.hasmax){
                            return css.then(Commands.argument("value", IntegerArgumentType.integer(Integer.MIN_VALUE,val2.max))
                                    .executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),context.getArgument("value",Integer.class))));
                        }else{
                            return css.then(Commands.argument("value", IntegerArgumentType.integer())
                                    .executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),context.getArgument("value",Integer.class))));
                        }
                    }
                default:
                    return css.executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),null));
            }
        }else{
            return css.executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),null));
        }
    }

    private static LiteralArgumentBuilder<CommandSourceStack> StepThree(LiteralArgumentBuilder<CommandSourceStack> css, String type, String action){
        Field[] fields = null;
        switch (type){
            case "player":
                fields = PlayerDataStorage.class.getDeclaredFields();
                break;
            case "permanentplayer":
                fields = PermanentPlayerDataStorage.class.getDeclaredFields();
                break;
            case "entity":
                fields = PlayerDataStorage.class.getDeclaredFields();
                break;
            default:
                fields = PlayerDataStorage.class.getDeclaredFields();
                break;
        }
        for(Field f : fields){
            css.then(StepFour(Commands.literal(f.getName()),type,action,f));
        }
        return css;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> StepTwo(LiteralArgumentBuilder<CommandSourceStack> css, String type){
        return css.then(StepThree(Commands.literal("set"),type,"set"))
                .then(StepThree(Commands.literal("get"),type,"get"))
                .then(StepThree(Commands.literal("default"),type,"default"));
    }
    private static <T> RequiredArgumentBuilder<CommandSourceStack,?> StepTwo(RequiredArgumentBuilder<CommandSourceStack,T> css, String type){
        return css.then(StepThree(Commands.literal("set"),type,"set"))
                .then(StepThree(Commands.literal("get"),type,"get"))
                .then(StepThree(Commands.literal("default"),type,"default"));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> StepOne(LiteralArgumentBuilder<CommandSourceStack> css){
        return css.then(StepTwo(Commands.literal("global"),"global"))
                .then(Commands.literal("player").then(StepTwo(Commands.argument("target", EntityArgument.players()),"player")))
                .then(Commands.literal("permanentplayer").then(StepTwo(Commands.argument("target", EntityArgument.players()),"permanentplayer")))
                .then(Commands.literal("entities").then(StepTwo(Commands.argument("target", EntityArgument.entities()),"entities")));
    }

    public static Consumer<CommandDispatcher<CommandSourceStack>> register = dis -> {
        LiteralArgumentBuilder<CommandSourceStack> result = StepOne(Commands.literal(BaseConstants.ModID +"_setdata").requires(source -> source.hasPermission(Commands.LEVEL_ADMINS)));
        dis.register(result);
    };

    private static int execute(CommandContext<CommandSourceStack> context, Collection<?> target, String type, String action, String valuename, Object value) throws CommandSyntaxException {
        CommandSourceStack s = context.getSource();
        if(type.equals("global")){

        }else {
            if (target == null) {
                s.sendFailure(SC.Translate("command.setdata.notfoundtarget","{command}","st_setdata "+type+" ? "+action+" "+valuename));
                return 1;
            } else {
                if(type.equals("entity")){
                    Collection<Entity> ents = (Collection<Entity>)target;
                    for(Entity ent : ents){

                    }
                }else {
                    Collection<ServerPlayer> plrs = (Collection<ServerPlayer>)target;
                    if(action.equals("default")){

                    }else {
                        for (ServerPlayer plr : plrs) {
                            if (action.equals("set")) {
                                ModSync.ClientToServer(new CtS_SetPlayerValue(plr.getUUID(), !type.equals("player"), valuename, value.toString()));
                            } else {
                                PlayerData.Run(plr, data -> {
                                    s.sendSystemMessage(SC.Default(plr.getDisplayName().getString()+" -> "+data.info.Height.toString()));
                                });
                                PermanentPlayerData.Run(plr, data -> {
                                    s.sendSystemMessage(SC.Default(plr.getDisplayName().getString()+" (debugoverlay) -> "+data.info.DebugOverlay.toString()));
                                });
                            }
                        }
                    }
                }
            }
        }

        s.sendSuccess(()-> SC.Translate("command.setdata","{valuename}",valuename,"{value}",value.toString()),true);
        return 1;
    }
}
