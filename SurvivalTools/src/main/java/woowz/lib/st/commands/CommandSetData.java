package woowz.lib.st.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.*;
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
import woowz.lib.st.variables_and_sync.actions.CtS_SetGlobalValue;
import woowz.lib.st.variables_and_sync.actions.CtS_SetPlayerValue;
import woowz.lib.st.variables_and_sync.storage.GlobalDataStorage;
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
    private static GlobalDataStorage DefualtGDS = new GlobalDataStorage();

    public static final String ID_PLAYER = "player";
    public static final String ID_PERMANENTPLAYER = "permanentplayer";
    public static final String ID_GLOBAL = "global";
    public static final String ID_ENTITY = "entity";

    private static Collection<?> GetTarget(CommandContext<CommandSourceStack> context,String type){
        try {
            return (type.equals(ID_GLOBAL)?null:(type.equals(ID_ENTITY)?EntityArgument.getEntities(context,"target"):EntityArgument.getPlayers(context,"target")));
        } catch (CommandSyntaxException e) {
            LogUtils.getLogger().error(e.getLocalizedMessage());
            return null;
        }
    }

    private static LiteralArgumentBuilder<CommandSourceStack> StepFour(LiteralArgumentBuilder<CommandSourceStack> css, String type, String action, Field field) {
        if(action.equals("set")){
            String fieldtype = field.getType().getName();
            LogUtils.getLogger().info("Команда SetData регистрация: "+type+" -> ("+fieldtype+") "+field.getName());
            Object DefaultValue = null;
            try{
                DefaultValue = field.get(type.equals(ID_PERMANENTPLAYER)?DefaultPPDS:type.equals(ID_GLOBAL)?DefualtGDS:DefaultPDS);
            } catch (IllegalAccessException e) {
                LogUtils.getLogger().error(e.getLocalizedMessage());
            }
            switch (fieldtype){
                case "boolean":
                    return css.then(Commands.argument("value", BoolArgumentType.bool())
                            .executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),context.getArgument("value",Boolean.class))));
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
                    if(fieldtype.contains("woowz.lib.st.code.enums.")){
                        return css.then(Commands.argument("value", StringArgumentType.word())
                                        .suggests((context,build)->{
                                            Enum<?>[] enu = (Enum<?>[])field.getType().getEnumConstants();
                                            for(Enum<?> e : enu){
                                                build.suggest(e.name());
                                            }
                                            return build.buildFuture();
                                        })
                                .executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),context.getArgument("value",String.class))));
                    }else{
                        return css.executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),null));
                    }
            }
        }else{
            return css.executes(context -> execute(context,GetTarget(context,type),type,action,field.getName(),null));
        }
    }

    private static LiteralArgumentBuilder<CommandSourceStack> StepThree(LiteralArgumentBuilder<CommandSourceStack> css, String type, String action){
        Field[] fields = null;
        switch (type){
            case ID_PLAYER:
                fields = PlayerDataStorage.class.getDeclaredFields();
                break;
            case ID_PERMANENTPLAYER:
                fields = PermanentPlayerDataStorage.class.getDeclaredFields();
                break;
            case ID_ENTITY:
                fields = PlayerDataStorage.class.getDeclaredFields();
                break;
            default:
                fields = GlobalDataStorage.class.getDeclaredFields();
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
        return css.then(StepTwo(Commands.literal(ID_GLOBAL),ID_GLOBAL))
                .then(Commands.literal(ID_PLAYER).then(StepTwo(Commands.argument("target", EntityArgument.players()),ID_PLAYER)))
                .then(Commands.literal(ID_PERMANENTPLAYER).then(StepTwo(Commands.argument("target", EntityArgument.players()),ID_PERMANENTPLAYER)));
                //.then(Commands.literal(ID_ENTITY).then(StepTwo(Commands.argument("target", EntityArgument.entities()),ID_ENTITY)));
    }

    public static Consumer<CommandDispatcher<CommandSourceStack>> register = dis -> {
        LiteralArgumentBuilder<CommandSourceStack> result = StepOne(Commands.literal(BaseConstants.ModID +"_setdata").requires(source -> source.hasPermission(Commands.LEVEL_ADMINS)));
        dis.register(result);
    };

    private static int execute(CommandContext<CommandSourceStack> context, Collection<?> target, String type, String action, String valuename, Object value) throws CommandSyntaxException {
        CommandSourceStack s = context.getSource();
        String betterusethatcommand = "";
        if(type.equals(ID_GLOBAL)){
            if(action.equals("default")){

            }else{
                if(action.equals("set")){
                    ModSync.ClientToServer(new CtS_SetGlobalValue(valuename,value.toString()));
                    if(valuename.equals("BuildMode")||valuename.equals("ProjectType")){
                        betterusethatcommand = "st_registerserver";
                    }
                }else{

                }
            }
        }else {
            if (target == null) {
                s.sendFailure(SC.MakeRed(SC.Translate("command.setdata.notfoundtarget","{command}","st_setdata "+type+" ? "+action+" "+valuename)));
                return 1;
            } else {
                if(type.equals(ID_ENTITY)){
                    Collection<Entity> ents = (Collection<Entity>)target;
                    for(Entity ent : ents){

                    }
                }else {
                    Collection<ServerPlayer> plrs = (Collection<ServerPlayer>)target;
                    if(action.equals("default")){

                    }else {
                        for (ServerPlayer plr : plrs) {
                            if (action.equals("set")) {
                                ModSync.ClientToServer(new CtS_SetPlayerValue(plr.getUUID(), type.equals(ID_PERMANENTPLAYER), valuename, value.toString()));
                                if(valuename.equals("DebugOverlay")){
                                    betterusethatcommand = "st_debugoverlay";
                                }
                            } else {

                            }
                        }
                    }
                }
            }
        }

        if(!betterusethatcommand.isBlank()){
           s.sendSystemMessage(SC.MakeYellow(SC.Translate("command.setdata.betternotuse","{valuename}",SC.YELLOW_D+valuename+SC.YELLOW,"{command}",betterusethatcommand)));
        }
        s.sendSuccess(()-> SC.MakeGreen(SC.Translate("command.setdata","{valuename}",SC.GREEN_D+valuename+SC.GREEN,"{value}",SC.GREEN_D+value.toString()+SC.GREEN)),true);
        return 1;
    }
}
