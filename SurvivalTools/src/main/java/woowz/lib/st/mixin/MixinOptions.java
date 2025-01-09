package woowz.lib.st.mixin;

import com.google.common.base.Charsets;
import com.google.common.base.MoreObjects;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.minecraft.SharedConstants;
import net.minecraft.client.*;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.client.settings.KeyModifier;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woowz.lib.st.resources.KeyMappingResources;

import javax.annotation.Nullable;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

@Mixin(Options.class)
public abstract class MixinOptions {
    private static final String Commentary = "_COMMENTARY";

    @Shadow @Final
    static Logger LOGGER;
    @Mutable @Shadow @Final
    static Gson GSON;
    @Shadow
    protected Minecraft minecraft;
    @Shadow @Final
    private File optionsFile;

    @Mutable @Shadow @Final
    private OptionInstance<Double> sensitivity;
    @Mutable @Shadow @Final
    private OptionInstance<Integer> fov;
    @Mutable @Shadow @Final
    private Map<SoundSource, OptionInstance<Double>> soundSourceVolumes;
    @Mutable @Shadow @Final
    private OptionInstance<Integer> renderDistance;
    @Mutable @Shadow @Final
    private OptionInstance<Boolean> ambientOcclusion;
    @Mutable @Shadow @Final
    private OptionInstance<Integer> framerateLimit;
    @Mutable @Shadow @Final
    private OptionInstance<Integer> guiScale;
    @Mutable @Shadow @Final
    private OptionInstance<Boolean> fullscreen;
    @Mutable @Shadow @Final
    private OptionInstance<Boolean> enableVsync;
    @Mutable @Shadow @Final
    private OptionInstance<Integer> mipmapLevels;
    @Mutable @Shadow @Final
    private OptionInstance<HumanoidArm> mainHand;
    @Shadow
    public TutorialSteps tutorialStep;
    @Shadow
    public boolean joinedFirstServer;
    @Shadow
    public boolean hideBundleTutorial;
    @Shadow
    public boolean onboardAccessibility;
    @Shadow
    public String languageCode;
    @Shadow
    public KeyMapping[] keyMappings;

    @Mutable @Shadow @Final
    public KeyMapping keyUp;
    @Mutable @Shadow @Final
    public KeyMapping keyLeft;
    @Mutable @Shadow @Final
    public KeyMapping keyDown;
    @Mutable @Shadow @Final
    public KeyMapping keyRight;
    @Mutable @Shadow @Final
    public KeyMapping keyJump;
    @Mutable @Shadow @Final
    public KeyMapping keyShift;
    @Mutable @Shadow @Final
    public KeyMapping keySprint;
    @Mutable @Shadow @Final
    public KeyMapping keyInventory;
    @Mutable @Shadow @Final
    public KeyMapping keySwapOffhand;
    @Mutable @Shadow @Final
    public KeyMapping keyDrop;
    @Mutable @Shadow @Final
    public KeyMapping keyUse;
    @Mutable @Shadow @Final
    public KeyMapping keyAttack;
    @Mutable @Shadow @Final
    public KeyMapping keyPickItem;
    @Mutable @Shadow @Final
    public KeyMapping keyChat;
    @Mutable @Shadow @Final
    public KeyMapping keyPlayerList;
    @Mutable @Shadow @Final
    public KeyMapping keyCommand;
    @Mutable @Shadow @Final
    public KeyMapping keySocialInteractions;
    @Mutable @Shadow @Final
    public KeyMapping keyScreenshot;
    @Mutable @Shadow @Final
    public KeyMapping keyTogglePerspective;
    @Mutable @Shadow @Final
    public KeyMapping keySmoothCamera;
    @Mutable @Shadow @Final
    public KeyMapping keyFullscreen;
    @Mutable @Shadow @Final
    public KeyMapping keySpectatorOutlines;
    @Mutable @Shadow @Final
    public KeyMapping keyAdvancements;
    @Mutable @Shadow @Final
    public KeyMapping[] keyHotbarSlots;
    @Mutable @Shadow @Final
    public KeyMapping keySaveHotbarActivator;
    @Mutable @Shadow @Final
    public KeyMapping keyLoadHotbarActivator;

    @Mutable @Shadow @Final
    private OptionInstance<Boolean> toggleCrouch;
    @Mutable @Shadow @Final
    private OptionInstance<Boolean> toggleSprint;

    @Inject(at = @At(value = "RETURN"), cancellable = true, method = "<init>")
    private void constructor(Minecraft p_92138_, File p_92139_, CallbackInfo info) {
        this.languageCode = "ru_ru";
        this.enableVsync = OptionInstance.createBoolean("options.vsync", false, (p_232052_) -> {
            if (Minecraft.getInstance().getWindow() != null) {
                Minecraft.getInstance().getWindow().updateVsync(p_232052_);
            }

        });
        this.tutorialStep = TutorialSteps.NONE;
        this.joinedFirstServer = false;
        this.hideBundleTutorial = true;
        this.onboardAccessibility = false;

        this.framerateLimit = new OptionInstance("options.framerateLimit", OptionInstance.noTooltip(), (p_232048_, p_232049_) -> {
            return (int)p_232049_ == 260 ? genericValueLabel(p_232048_, Component.translatable("options.framerateLimit.max")) : genericValueLabel(p_232048_, Component.translatable("options.framerate", new Object[]{p_232049_}));
        }, (new OptionInstance.IntRange(1, 26)).xmap((p_232003_) -> {
            return p_232003_ * 10;
        }, (p_232094_) -> {
            return p_232094_ / 10;
        }), Codec.intRange(10, 260), 260, (p_232086_) -> {
            Minecraft.getInstance().getWindow().setFramerateLimit((int)p_232086_);
        });

        this.keyUp = new KeyMapping("key.forward", 87, "key.categories.movement");
        this.keyLeft = new KeyMapping("key.left", 65, "key.categories.movement");
        this.keyDown = new KeyMapping("key.back", 83, "key.categories.movement");
        this.keyRight = new KeyMapping("key.right", 68, "key.categories.movement");
        this.keyJump = new KeyMapping("key.jump", 32, "key.categories.movement");
        OptionInstance var10006 = this.toggleCrouch;
        Objects.requireNonNull(var10006);
        this.keyShift = new ToggleKeyMapping("key.sneak", 340, "key.categories.movement", () -> {return (boolean) var10006.get();});
        OptionInstance var10007 = this.toggleSprint;
        Objects.requireNonNull(var10007);
        this.keySprint = new ToggleKeyMapping("key.sprint", 341, "key.categories.movement", () -> {return (boolean) var10007.get();});
        this.keyInventory = new KeyMapping("key.inventory", 69, "key.categories.inventory");
        this.keySwapOffhand = new KeyMapping("key.swapOffhand", 70, "key.categories.inventory");
        this.keyDrop = new KeyMapping("key.drop", 81, "key.categories.inventory");
        this.keyUse = new KeyMapping("key.use", InputConstants.Type.MOUSE, 1, "key.categories.gameplay");
        this.keyAttack = new KeyMapping("key.attack", InputConstants.Type.MOUSE, 0, "key.categories.gameplay");
        this.keyPickItem = new KeyMapping("key.pickItem", InputConstants.Type.MOUSE, 2, "key.categories.gameplay");
        this.keyChat = new KeyMapping("key.chat", 84, "key.categories.multiplayer");
        this.keyPlayerList = new KeyMapping("key.playerlist", 258, "key.categories.multiplayer");
        this.keyCommand = new KeyMapping("key.command", 47, "key.categories.multiplayer");
        this.keySocialInteractions = new KeyMapping("key.socialInteractions", InputConstants.UNKNOWN.getValue(), "key.categories.multiplayer");
        this.keyScreenshot = new KeyMapping("key.screenshot", 291, "key.categories.misc");
        this.keyTogglePerspective = new KeyMapping("key.togglePerspective", InputConstants.UNKNOWN.getValue(), "key.categories.misc");
        this.keySmoothCamera = new KeyMapping("key.smoothCamera", InputConstants.UNKNOWN.getValue(), "key.categories.misc");
        this.keyFullscreen = new KeyMapping("key.fullscreen", 300, "key.categories.misc");
        this.keySpectatorOutlines = new KeyMapping("key.spectatorOutlines", InputConstants.UNKNOWN.getValue(), "key.categories.misc");
        this.keyAdvancements = new KeyMapping("key.advancements", InputConstants.UNKNOWN.getValue(), "key.categories.misc");
        this.keyHotbarSlots = new KeyMapping[]{new KeyMapping("key.hotbar.1", 49, "key.categories.inventory"), new KeyMapping("key.hotbar.2", 50, "key.categories.inventory"), new KeyMapping("key.hotbar.3", 51, "key.categories.inventory"), new KeyMapping("key.hotbar.4", 52, "key.categories.inventory"), new KeyMapping("key.hotbar.5", 53, "key.categories.inventory"), new KeyMapping("key.hotbar.6", 54, "key.categories.inventory"), new KeyMapping("key.hotbar.7", 55, "key.categories.inventory"), new KeyMapping("key.hotbar.8", 56, "key.categories.inventory"), new KeyMapping("key.hotbar.9", 57, "key.categories.inventory")};
        this.keySaveHotbarActivator = new KeyMapping("key.saveToolbarActivator", InputConstants.UNKNOWN.getValue(), "key.categories.creative");
        this.keyLoadHotbarActivator = new KeyMapping("key.loadToolbarActivator", InputConstants.UNKNOWN.getValue(), "key.categories.creative");
        this.keyMappings = (KeyMapping[])ArrayUtils.addAll(new KeyMapping[]{
                this.keyAttack,
                this.keyUse,
                this.keyUp,
                this.keyLeft,
                this.keyDown,
                this.keyRight,
                this.keyJump,
                this.keyShift,
                this.keySprint,
                this.keyDrop,
                this.keyInventory,
                this.keyChat,
                this.keyPlayerList,
                this.keyPickItem,
                this.keyCommand,
                //this.keySocialInteractions,
                this.keyScreenshot,
                //this.keyTogglePerspective,
                //this.keySmoothCamera,
                this.keyFullscreen,
                //this.keySpectatorOutlines,
                this.keySwapOffhand,
                //this.keySaveHotbarActivator,
                //this.keyLoadHotbarActivator,
                //this.keyAdvancements
        }, (KeyMapping[])ArrayUtils.addAll(this.keyHotbarSlots, KeyMappingResources.ALL_KEYS));

        ((Options)(Object)this).load(false);
    }

    private void processOptions_(Options.FieldAccess ofa){
        int i;

        ofa.process(Commentary, "Настройки для SurvivalTools");
        ofa.process(Commentary, "");
        ofa.process(Commentary, "Интерфейс");
        this.languageCode = ofa.process("Язык             ", this.languageCode);
        ofa.process("Размер интерфейса", this.guiScale);
        ofa.process(Commentary, "");
        ofa.process(Commentary, "Звук");

        SoundSource[] soundsources = SoundSource.values();
        Map<String,String> RusSoundTitles = new HashMap<String, String>() {{
            put("master" , "Общая      ");
            put("music"  , "Музыка     ");
            put("record" , "Доп. Музыка");
            put("weather", "Погода     ");
            put("block"  , "Блоки      ");
            put("hostile", "Монстры    ");
            put("neutral", "Сущности   ");
            put("player" , "Игроки     ");
            put("ambient", "Окружение  ");
            put("voice"  , "Голос      ");
        }};
        for(i = 0; i < soundsources.length; i++) {
            SoundSource soundsource = soundsources[i];
            ofa.process("Громкость [ " + RusSoundTitles.get(soundsource.getName())+" ]", (OptionInstance)this.soundSourceVolumes.get(soundsource));
        }

        ofa.process(Commentary, "");
        ofa.process(Commentary, "Рендер");
        ofa.process("Дистанция рендера   ", this.renderDistance);
        ofa.process("Максимальный FPS    ", this.framerateLimit);
        ofa.process("Окружающее затенение", this.ambientOcclusion);
        ofa.process("Уровни детализации  ", this.mipmapLevels);
        ofa.process("Использовать V-Sync ", this.enableVsync);
        ofa.process(Commentary, "");
        ofa.process(Commentary, "Управление");
        ofa.process("Чувствительность мыши", this.sensitivity);

        KeyMapping[] var2 = this.keyMappings;
        for(i = 0; i < var2.length; i++) {
            KeyMapping keymapping = var2[i];
            String var10000 = keymapping.saveString();
            String s = var10000 + (keymapping.getKeyModifier() != KeyModifier.NONE ? ":" + keymapping.getKeyModifier() : "");
            String s1 = ofa.process("Клавиша [ " + keymapping.getName()+" ]", s);
            if (!s.equals(s1)) {
                if (s1.indexOf(58) != -1) {
                    String[] pts = s1.split(":");
                    keymapping.setKeyModifierAndCode(KeyModifier.valueFromString(pts[1]), InputConstants.getKey(pts[0]));
                } else {
                    keymapping.setKeyModifierAndCode(KeyModifier.NONE, InputConstants.getKey(s1));
                }
            }
        }
        ofa.process(Commentary, "");
        ofa.process(Commentary, "Остальное");
        ofa.process("Поле зрения        ", this.fov);
        ofa.process("Полноэкранный режим", this.fullscreen);
        ofa.process("Основная рука      ", this.mainHand);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/Options;load()V")
    private void load_(CallbackInfo info) {
        info.cancel();
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/Options;processOptions(Lnet/minecraft/client/Options$FieldAccess;)V")
    private void processOptions(Options.FieldAccess p_168428_,CallbackInfo info) {
        info.cancel();
        processOptions_(p_168428_);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/Options;save()V")
    private void save(CallbackInfo info) {
        info.cancel();
        try {
            final PrintWriter printwriter = new PrintWriter(new OutputStreamWriter(new FileOutputStream(this.optionsFile), StandardCharsets.UTF_8));

            try {
                printwriter.println("version:" + SharedConstants.getCurrentVersion().getDataVersion().getVersion());
                this.processOptions_(new Options.FieldAccess() {
                    public void writePrefix(String p_168491_) {
                        printwriter.print(p_168491_);
                        printwriter.print(" : ");
                    }

                    public <T> void process(String p_232135_, OptionInstance<T> p_232136_) {
                        DataResult<JsonElement> dataresult = p_232136_.codec().encodeStart(JsonOps.INSTANCE, p_232136_.get());
                        dataresult.error().ifPresent((p_232133_) -> {
                            LOGGER.error("Error saving option " + p_232136_ + ": " + p_232133_);
                        });
                        dataresult.result().ifPresent((p_232140_) -> {
                            this.writePrefix(p_232135_);
                            printwriter.println(GSON.toJson(p_232140_));
                        });
                    }

                    public int process(String p_168499_, int p_168500_) {
                        this.writePrefix(p_168499_);
                        printwriter.println(p_168500_);
                        return p_168500_;
                    }

                    public boolean process(String p_168515_, boolean p_168516_) {
                        this.writePrefix(p_168515_);
                        printwriter.println(p_168516_);
                        return p_168516_;
                    }

                    public String process(String p_168512_, String p_168513_) {
                        if(p_168512_.equals(Commentary)){
                            printwriter.println((p_168513_.isBlank()?"":"# ")+p_168513_+(p_168513_.isBlank()?"":" #"));
                            return p_168512_;
                        }else {
                            this.writePrefix(p_168512_);
                            printwriter.println(p_168513_);
                            return p_168513_;
                        }
                    }

                    public float process(String p_168496_, float p_168497_) {
                        this.writePrefix(p_168496_);
                        printwriter.println(p_168497_);
                        return p_168497_;
                    }

                    public <T> T process(String p_168502_, T p_168503_, Function<String, T> p_168504_, Function<T, String> p_168505_) {
                        this.writePrefix(p_168502_);
                        printwriter.println((String)p_168505_.apply(p_168503_));
                        return p_168503_;
                    }
                });
                if (this.minecraft.getWindow().getPreferredFullscreenVideoMode().isPresent()) {
                    printwriter.println("fullscreenResolution:" + ((VideoMode)this.minecraft.getWindow().getPreferredFullscreenVideoMode().get()).write());
                }
            } catch (Throwable var5) {
                try {
                    printwriter.close();
                } catch (Throwable var4) {
                    var5.addSuppressed(var4);
                }

                throw var5;
            }

            printwriter.close();
        } catch (Exception var6) {
            Exception exception = var6;
            LOGGER.error("Failed to save options", exception);
        }

        this.broadcastOptions();
    }

    @Inject(at = @At(value = "HEAD"), remap = false, cancellable = true, method = "Lnet/minecraft/client/Options;load(Z)V")
    private void load(boolean limited, CallbackInfo info) {
        info.cancel();
        try {
            if (!this.optionsFile.exists()) {
                return;
            }

            CompoundTag compoundtag = new CompoundTag();
            BufferedReader bufferedreader = Files.newReader(this.optionsFile, Charsets.UTF_8);

            try {
                bufferedreader.lines().forEach((p_231896_) -> {
                    try {
                        String[] iterator = p_231896_.split(" : ");
                        if(iterator.length==2){
                            compoundtag.putString(iterator[0], iterator[1]);
                        }
                    } catch (Exception var3) {
                        LOGGER.warn("Skipping bad option: {}", p_231896_);
                    }

                });
            } catch (Throwable var7) {
                if (bufferedreader != null) {
                    try {
                        bufferedreader.close();
                    } catch (Throwable var6) {
                        var7.addSuppressed(var6);
                    }
                }

                throw var7;
            }

            if (bufferedreader != null) {
                bufferedreader.close();
            }

            final CompoundTag compoundtag1 = this.dataFix(compoundtag);

            Consumer<Options.FieldAccess> processor = limited ? this::processOptionsForge : this::processOptions_;
            processor.accept(new Options.FieldAccess() {
                @Nullable
                private String getValueOrNull(String p_168459_) {
                    return compoundtag1.contains(p_168459_) ? compoundtag1.getString(p_168459_) : null;
                }

                public <T> void process(String p_232125_, OptionInstance<T> p_232126_) {
                    String s = this.getValueOrNull(p_232125_);
                    if (s != null) {
                        JsonReader jsonreader = new JsonReader(new StringReader(s.isEmpty() ? "\"\"" : s));
                        JsonElement jsonelement = JsonParser.parseReader(jsonreader);
                        DataResult<T> dataresult = p_232126_.codec().parse(JsonOps.INSTANCE, jsonelement);
                        dataresult.error().ifPresent((p_232130_) -> {
                            LOGGER.error("Error parsing option value " + s + " for option " + p_232126_ + ": " + p_232130_.message());
                        });
                        Optional var10000 = dataresult.result();
                        Objects.requireNonNull(p_232126_);
                        var10000.ifPresent(v -> {
                            p_232126_.set((T)v);
                        });
                    }

                }

                public int process(String p_168467_, int p_168468_) {
                    String s = this.getValueOrNull(p_168467_);
                    if (s != null) {
                        try {
                            return Integer.parseInt(s);
                        } catch (NumberFormatException var5) {
                            NumberFormatException numberformatexception = var5;
                            LOGGER.warn("Invalid integer value for option {} = {}", new Object[]{p_168467_, s, numberformatexception});
                        }
                    }

                    return p_168468_;
                }

                public boolean process(String p_168483_, boolean p_168484_) {
                    String s = this.getValueOrNull(p_168483_);
                    return s != null ? isTrue(s) : p_168484_;
                }

                public String process(String p_168480_, String p_168481_) {
                    return (String) MoreObjects.firstNonNull(this.getValueOrNull(p_168480_), p_168481_);
                }

                public float process(String p_168464_, float p_168465_) {
                    String s = this.getValueOrNull(p_168464_);
                    if (s != null) {
                        if (isTrue(s)) {
                            return 1.0F;
                        }

                        if (isFalse(s)) {
                            return 0.0F;
                        }

                        try {
                            return Float.parseFloat(s);
                        } catch (NumberFormatException var5) {
                            NumberFormatException numberformatexception = var5;
                            LOGGER.warn("Invalid floating point value for option {} = {}", new Object[]{p_168464_, s, numberformatexception});
                        }
                    }

                    return p_168465_;
                }

                public <T> T process(String p_168470_, T p_168471_, Function<String, T> p_168472_, Function<T, String> p_168473_) {
                    String s = this.getValueOrNull(p_168470_);
                    return s == null ? p_168471_ : p_168472_.apply(s);
                }
            });

            if (this.minecraft.getWindow() != null) {
                this.minecraft.getWindow().setFramerateLimit((Integer)this.framerateLimit.get());
            }

            KeyMapping.resetMapping();
        } catch (Exception var8) {
            Exception exception = var8;
            LOGGER.error("Failed to load options", exception);
        }
    }

    @Shadow
    private void processOptionsForge(Options.FieldAccess p_168428_) {}
    @Shadow
    private CompoundTag dataFix(CompoundTag p_92165_) {return null;}
    @Shadow
    static boolean isTrue(String p_168436_) {return false;}
    @Shadow
    static boolean isFalse(String p_168441_) {return false;}
    @Shadow
    public void load() {}
    @Shadow
    private static Component percentValueLabel(Component p_231898_, double p_231899_) {return null;}
    @Shadow
    public static Component genericValueLabel(Component p_231922_, Component p_231923_) {return null;}
    @Shadow
    public void broadcastOptions() {}
}
