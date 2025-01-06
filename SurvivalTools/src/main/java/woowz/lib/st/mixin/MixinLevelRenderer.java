package woowz.lib.st.mixin;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woowz.lib.st.enums.player.CameraPosition;
import woowz.lib.st.variables_and_sync.PermanentPlayerData;

import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;

@Mixin(LevelRenderer.class)
public class MixinLevelRenderer {
    @Shadow @Final
    private Minecraft minecraft;
    @Shadow
    private ClientLevel level;
    @Shadow
    private boolean captureFrustum;
    @Shadow
    private Frustum capturedFrustum;
    @Shadow @Final
    private Vector3d frustumPos;
    @Shadow
    private Frustum cullingFrustum;
    @Shadow @Final
    private EntityRenderDispatcher entityRenderDispatcher;
    @Shadow @Final
    private BlockEntityRenderDispatcher blockEntityRenderDispatcher;
    @Shadow
    private int renderedEntities;
    @Shadow @Final
    private RenderBuffers renderBuffers;
    @Shadow @Final
    private Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress;
    @Shadow
    private int ticks;
    @Shadow
    private int culledEntities;
    @Shadow
    private RenderTarget itemEntityTarget;
    @Shadow
    private RenderTarget weatherTarget;
    @Shadow
    private RenderTarget translucentTarget;
    @Shadow @Final
    private ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections = new ObjectArrayList(10000);
    @Shadow @Final
    private Set<BlockEntity> globalBlockEntities = Sets.newHashSet();
    @Shadow
    private PostChain entityEffect;
    @Shadow
    private RenderTarget particlesTarget;
    @Shadow
    private PostChain transparencyChain;

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/vertex/PoseStack;FJZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;)V")
    private void renderLevel(PoseStack ps, float p_109601_, long p_109602_, boolean p_109603_, Camera cam, GameRenderer p_109605_, LightTexture p_109606_, Matrix4f p_254120_, CallbackInfo info) {
        info.cancel();

        LevelRenderer LR = (LevelRenderer)(Object)this;

        TickRateManager tickratemanager = this.minecraft.level.tickRateManager();
        float f = tickratemanager.runsNormally() ? p_109601_ : 1.0F;
        
        RenderSystem.setShaderGameTime(this.level.getGameTime(), f);
        this.blockEntityRenderDispatcher.prepare(this.level, cam, this.minecraft.hitResult);
        this.entityRenderDispatcher.prepare(this.level, cam, this.minecraft.crosshairPickEntity);
        ProfilerFiller profilerfiller = this.level.getProfiler();
        profilerfiller.popPush("light_update_queue");
        this.level.pollLightUpdates();
        profilerfiller.popPush("light_updates");
        this.level.getChunkSource().getLightEngine().runLightUpdates();
        Vec3 vec3 = cam.getPosition();
        double d0 = vec3.x();
        double d1 = vec3.y();
        double d2 = vec3.z();
        Matrix4f matrix4f = ps.last().pose();
        profilerfiller.popPush("culling");
        boolean flag = this.capturedFrustum != null;
        Frustum frustum;
        if (flag) {
            frustum = this.capturedFrustum;
            frustum.prepare(this.frustumPos.x, this.frustumPos.y, this.frustumPos.z);
        } else {
            frustum = this.cullingFrustum;
        }

        this.minecraft.getProfiler().popPush("captureFrustum");
        if (this.captureFrustum) {
            this.captureFrustum(matrix4f, p_254120_, vec3.x, vec3.y, vec3.z, flag ? new Frustum(matrix4f, p_254120_) : frustum);
            this.captureFrustum = false;
        }

        profilerfiller.popPush("clear");
        FogRenderer.setupColor(cam, f, this.minecraft.level, this.minecraft.options.getEffectiveRenderDistance(), p_109605_.getDarkenWorldAmount(f));
        FogRenderer.levelFogColor();
        RenderSystem.clear(16640, Minecraft.ON_OSX);
        float f1 = p_109605_.getRenderDistance();
        boolean flag1 = this.minecraft.level.effects().isFoggyAt(Mth.floor(d0), Mth.floor(d1)) || this.minecraft.gui.getBossOverlay().shouldCreateWorldFog();
        FogRenderer.setupFog(cam, FogRenderer.FogMode.FOG_SKY, f, flag1, p_109601_);
        profilerfiller.popPush("sky");
        RenderSystem.setShader(GameRenderer::getPositionShader);
        /*this.renderSky(ps, p_254120_, f, cam, flag1, () -> {
            FogRenderer.setupFog(cam, FogRenderer.FogMode.FOG_SKY, f1, flag1, f);
        });*/
        RenderLevelStageEvent.Stage.AFTER_SKY.dispatch(LR, ps, p_254120_, this.ticks, cam, frustum);
        profilerfiller.popPush("fog");
        FogRenderer.setupFog(cam, FogRenderer.FogMode.FOG_TERRAIN, Math.max(f1, 32.0F), flag1, f);
        profilerfiller.popPush("terrain_setup");
        this.setupRender(cam, frustum, flag, this.minecraft.player.isSpectator());
        profilerfiller.popPush("compile_sections");
        this.compileSections(cam);
        profilerfiller.popPush("terrain");
        this.renderSectionLayer(RenderType.solid(), ps, d0, d1, d2, p_254120_);
        this.minecraft.getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).setBlurMipmap(false, (Integer)this.minecraft.options.mipmapLevels().get() > 0);
        this.renderSectionLayer(RenderType.cutoutMipped(), ps, d0, d1, d2, p_254120_);
        this.minecraft.getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).restoreLastBlurMipmap();
        this.renderSectionLayer(RenderType.cutout(), ps, d0, d1, d2, p_254120_);
        if (this.level.effects().constantAmbientLight()) {
            Lighting.setupNetherLevel(ps.last().pose());
        } else {
            Lighting.setupLevel(ps.last().pose());
        }

        profilerfiller.popPush("entities");
        this.renderedEntities = 0;
        this.culledEntities = 0;
        if (this.itemEntityTarget != null) {
            this.itemEntityTarget.clear(Minecraft.ON_OSX);
            this.itemEntityTarget.copyDepthFrom(this.minecraft.getMainRenderTarget());
            this.minecraft.getMainRenderTarget().bindWrite(false);
        }

        if (this.weatherTarget != null) {
            this.weatherTarget.clear(Minecraft.ON_OSX);
        }

        /*if (this.shouldShowEntityOutlines()) {
            this.entityTarget.clear(Minecraft.ON_OSX);
            this.minecraft.getMainRenderTarget().bindWrite(false);
        }*/

        boolean flag2 = false;
        MultiBufferSource.BufferSource mb = this.renderBuffers.bufferSource();

        renderFirstPerson(cam,f,ps,mb);

        Iterator var27 = this.level.entitiesForRendering().iterator();

        while(true) {
            Entity entity;
            do {
                BlockPos blockpos2;
                do {
                    do {
                        do {
                            if (!var27.hasNext()) {
                                mb.endLastBatch();
                                this.checkPoseStack(ps);
                                mb.endBatch(RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS));
                                mb.endBatch(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
                                mb.endBatch(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
                                mb.endBatch(RenderType.entitySmoothCutout(TextureAtlas.LOCATION_BLOCKS));
                                RenderLevelStageEvent.Stage.AFTER_ENTITIES.dispatch(LR, ps, p_254120_, this.ticks, cam, frustum);
                                profilerfiller.popPush("blockentities");
                                ObjectListIterator var42 = this.visibleSections.iterator();

                                while(true) {
                                    List list;
                                    do {
                                        if (!var42.hasNext()) {
                                            synchronized(this.globalBlockEntities) {
                                                Iterator var46 = this.globalBlockEntities.iterator();

                                                while(var46.hasNext()) {
                                                    BlockEntity blockentity = (BlockEntity)var46.next();
                                                    if (frustum.isVisible(blockentity.getRenderBoundingBox())) {
                                                        BlockPos blockpos3 = blockentity.getBlockPos();
                                                        ps.pushPose();
                                                        ps.translate((double)blockpos3.getX() - d0, (double)blockpos3.getY() - d1, (double)blockpos3.getZ() - d2);
                                                        /*if (this.shouldShowEntityOutlines() && blockentity.hasCustomOutlineRendering(this.minecraft.player)) {
                                                            flag2 = true;
                                                        }*/

                                                        this.blockEntityRenderDispatcher.render(blockentity, f, ps, mb);
                                                        ps.popPose();
                                                    }
                                                }
                                            }

                                            this.checkPoseStack(ps);
                                            mb.endBatch(RenderType.solid());
                                            mb.endBatch(RenderType.endPortal());
                                            mb.endBatch(RenderType.endGateway());
                                            mb.endBatch(Sheets.solidBlockSheet());
                                            mb.endBatch(Sheets.cutoutBlockSheet());
                                            mb.endBatch(Sheets.bedSheet());
                                            mb.endBatch(Sheets.shulkerBoxSheet());
                                            mb.endBatch(Sheets.signSheet());
                                            mb.endBatch(Sheets.hangingSignSheet());
                                            mb.endBatch(Sheets.chestSheet());
                                            this.renderBuffers.outlineBufferSource().endOutlineBatch();
                                            if (flag2) {
                                                this.entityEffect.process(f);
                                                this.minecraft.getMainRenderTarget().bindWrite(false);
                                            }

                                            RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES.dispatch(LR, ps, p_254120_, this.ticks, cam, frustum);
                                            profilerfiller.popPush("destroyProgress");
                                            ObjectIterator var43 = this.destructionProgress.long2ObjectEntrySet().iterator();

                                            while(var43.hasNext()) {
                                                Long2ObjectMap.Entry<SortedSet<BlockDestructionProgress>> entry = (Long2ObjectMap.Entry)var43.next();
                                                blockpos2 = BlockPos.of(entry.getLongKey());
                                                double d3 = (double)blockpos2.getX() - d0;
                                                double d4 = (double)blockpos2.getY() - d1;
                                                double d5 = (double)blockpos2.getZ() - d2;
                                                if (!(d3 * d3 + d4 * d4 + d5 * d5 > 1024.0)) {
                                                    SortedSet<BlockDestructionProgress> sortedset1 = (SortedSet)entry.getValue();
                                                    if (sortedset1 != null && !sortedset1.isEmpty()) {
                                                        int k = ((BlockDestructionProgress)sortedset1.last()).getProgress();
                                                        ps.pushPose();
                                                        ps.translate((double)blockpos2.getX() - d0, (double)blockpos2.getY() - d1, (double)blockpos2.getZ() - d2);
                                                        PoseStack.Pose posestack$pose1 = ps.last();
                                                        VertexConsumer vertexconsumer1 = new SheetedDecalTextureGenerator(this.renderBuffers.crumblingBufferSource().getBuffer((RenderType) ModelBakery.DESTROY_TYPES.get(k)), posestack$pose1.pose(), posestack$pose1.normal(), 1.0F);
                                                        ModelData modelData = this.level.getModelDataManager().getAt(blockpos2);
                                                        this.minecraft.getBlockRenderer().renderBreakingTexture(this.level.getBlockState(blockpos2), blockpos2, this.level, ps, vertexconsumer1, modelData == null ? ModelData.EMPTY : modelData);
                                                        ps.popPose();
                                                    }
                                                }
                                            }

                                            this.checkPoseStack(ps);
                                            HitResult hitresult = this.minecraft.hitResult;
                                            if (p_109603_ && hitresult != null && hitresult.getType() == HitResult.Type.BLOCK) {
                                                profilerfiller.popPush("outline");
                                                BlockPos blockpos1 = ((BlockHitResult)hitresult).getBlockPos();
                                                BlockState blockstate = this.level.getBlockState(blockpos1);
                                                if (!ForgeHooksClient.onDrawHighlight(LR, cam, hitresult, p_109601_, ps, mb) && !blockstate.isAir() && this.level.getWorldBorder().isWithinBounds(blockpos1)) {
                                                    VertexConsumer vertexconsumer2 = mb.getBuffer(RenderType.lines());
                                                    this.renderHitOutline(ps, vertexconsumer2, cam.getEntity(), d0, d1, d2, blockpos1, blockstate);
                                                }
                                            } else if (hitresult != null && hitresult.getType() == HitResult.Type.ENTITY) {
                                                ForgeHooksClient.onDrawHighlight(LR, cam, hitresult, p_109601_, ps, mb);
                                            }

                                            this.minecraft.debugRenderer.render(ps, mb, d0, d1, d2);
                                            mb.endLastBatch();
                                            PoseStack posestack = RenderSystem.getModelViewStack();
                                            RenderSystem.applyModelViewMatrix();
                                            mb.endBatch(Sheets.translucentCullBlockSheet());
                                            mb.endBatch(Sheets.bannerSheet());
                                            mb.endBatch(Sheets.shieldSheet());
                                            mb.endBatch(RenderType.armorGlint());
                                            mb.endBatch(RenderType.armorEntityGlint());
                                            mb.endBatch(RenderType.glint());
                                            mb.endBatch(RenderType.glintDirect());
                                            mb.endBatch(RenderType.glintTranslucent());
                                            mb.endBatch(RenderType.entityGlint());
                                            mb.endBatch(RenderType.entityGlintDirect());
                                            mb.endBatch(RenderType.waterMask());
                                            this.renderBuffers.crumblingBufferSource().endBatch();
                                            if (this.transparencyChain != null) {
                                                mb.endBatch(RenderType.lines());
                                                mb.endBatch();
                                                this.translucentTarget.clear(Minecraft.ON_OSX);
                                                this.translucentTarget.copyDepthFrom(this.minecraft.getMainRenderTarget());
                                                profilerfiller.popPush("translucent");
                                                this.renderSectionLayer(RenderType.translucent(), ps, d0, d1, d2, p_254120_);
                                                profilerfiller.popPush("string");
                                                this.renderSectionLayer(RenderType.tripwire(), ps, d0, d1, d2, p_254120_);
                                                this.particlesTarget.clear(Minecraft.ON_OSX);
                                                this.particlesTarget.copyDepthFrom(this.minecraft.getMainRenderTarget());
                                                //RenderStateShard.PARTICLES_TARGET.setupRenderState();
                                                profilerfiller.popPush("particles");
                                                this.minecraft.particleEngine.render(ps, mb, p_109606_, cam, p_109601_, frustum);
                                                RenderLevelStageEvent.Stage.AFTER_PARTICLES.dispatch(LR, ps, p_254120_, this.ticks, cam, frustum);
                                                //RenderStateShard.PARTICLES_TARGET.clearRenderState();
                                            } else {
                                                profilerfiller.popPush("translucent");
                                                if (this.translucentTarget != null) {
                                                    this.translucentTarget.clear(Minecraft.ON_OSX);
                                                }

                                                this.renderSectionLayer(RenderType.translucent(), ps, d0, d1, d2, p_254120_);
                                                mb.endBatch(RenderType.lines());
                                                mb.endBatch();
                                                profilerfiller.popPush("string");
                                                this.renderSectionLayer(RenderType.tripwire(), ps, d0, d1, d2, p_254120_);
                                                profilerfiller.popPush("particles");
                                                this.minecraft.particleEngine.render(ps, mb, p_109606_, cam, p_109601_, frustum);
                                                RenderLevelStageEvent.Stage.AFTER_PARTICLES.dispatch(LR, ps, p_254120_, this.ticks, cam, frustum);
                                            }

                                            posestack.pushPose();
                                            posestack.mulPoseMatrix(ps.last().pose());
                                            RenderSystem.applyModelViewMatrix();
                                            /*if (this.minecraft.options.getCloudsType() != CloudStatus.OFF) {
                                                if (this.transparencyChain != null) {
                                                    this.cloudsTarget.clear(Minecraft.ON_OSX);
                                                    RenderStateShard.CLOUDS_TARGET.setupRenderState();
                                                    profilerfiller.popPush("clouds");
                                                    this.renderClouds(ps, p_254120_, f, d0, d1, d2);
                                                    RenderStateShard.CLOUDS_TARGET.clearRenderState();
                                                } else {
                                                    profilerfiller.popPush("clouds");
                                                    RenderSystem.setShader(GameRenderer::getPositionTexColorNormalShader);
                                                    this.renderClouds(ps, p_254120_, f, d0, d1, d2);
                                                }
                                            }*/

                                            /*if (this.transparencyChain != null) {
                                                RenderStateShard.WEATHER_TARGET.setupRenderState();
                                                profilerfiller.popPush("weather");
                                                this.renderSnowAndRain(p_109606_, f, d0, d1, d2);
                                                RenderLevelStageEvent.Stage.AFTER_WEATHER.dispatch(this, ps, p_254120_, this.ticks, cam, frustum);
                                                this.renderWorldBorder(cam);
                                                RenderStateShard.WEATHER_TARGET.clearRenderState();
                                                this.transparencyChain.process(f);
                                                this.minecraft.getMainRenderTarget().bindWrite(false);
                                            } else {
                                                RenderSystem.depthMask(false);
                                                profilerfiller.popPush("weather");
                                                this.renderSnowAndRain(p_109606_, f, d0, d1, d2);
                                                RenderLevelStageEvent.Stage.AFTER_WEATHER.dispatch(this, ps, p_254120_, this.ticks, cam, frustum);
                                                this.renderWorldBorder(cam);
                                                RenderSystem.depthMask(true);
                                            }*/

                                            posestack.popPose();
                                            RenderSystem.applyModelViewMatrix();
                                            this.renderDebug(ps, mb, cam);
                                            mb.endLastBatch();
                                            RenderSystem.depthMask(true);
                                            RenderSystem.disableBlend();
                                            FogRenderer.setupNoFog();
                                            return;
                                        }

                                        SectionRenderDispatcher.RenderSection sectionrenderdispatcher$rendersection = (SectionRenderDispatcher.RenderSection)var42.next();
                                        list = sectionrenderdispatcher$rendersection.getCompiled().getRenderableBlockEntities();
                                    } while(list.isEmpty());

                                    Iterator var53 = list.iterator();

                                    while(var53.hasNext()) {
                                        BlockEntity blockentity1 = (BlockEntity)var53.next();
                                        if (frustum.isVisible(blockentity1.getRenderBoundingBox())) {
                                            BlockPos blockpos4 = blockentity1.getBlockPos();
                                            MultiBufferSource multibuffersource1 = mb;
                                            ps.pushPose();
                                            ps.translate((double)blockpos4.getX() - d0, (double)blockpos4.getY() - d1, (double)blockpos4.getZ() - d2);
                                            SortedSet<BlockDestructionProgress> sortedset = (SortedSet)this.destructionProgress.get(blockpos4.asLong());
                                            if (sortedset != null && !sortedset.isEmpty()) {
                                                int j = ((BlockDestructionProgress)sortedset.last()).getProgress();
                                                if (j >= 0) {
                                                    PoseStack.Pose posestack$pose = ps.last();
                                                    VertexConsumer vertexconsumer = new SheetedDecalTextureGenerator(this.renderBuffers.crumblingBufferSource().getBuffer((RenderType)ModelBakery.DESTROY_TYPES.get(j)), posestack$pose.pose(), posestack$pose.normal(), 1.0F);
                                                    multibuffersource1 = (p_234298_) -> {
                                                        VertexConsumer vertexconsumer3 = mb.getBuffer(p_234298_);
                                                        return p_234298_.affectsCrumbling() ? VertexMultiConsumer.create(vertexconsumer, vertexconsumer3) : vertexconsumer3;
                                                    };
                                                }
                                            }

                                            /*if (this.shouldShowEntityOutlines() && blockentity1.hasCustomOutlineRendering(this.minecraft.player)) {
                                                flag2 = true;
                                            }*/

                                            this.blockEntityRenderDispatcher.render(blockentity1, f, ps, (MultiBufferSource)multibuffersource1);
                                            ps.popPose();
                                        }
                                    }
                                }
                            }

                            entity = (Entity)var27.next();
                        } while(!this.entityRenderDispatcher.shouldRender(entity, frustum, d0, d1, d2) && !entity.hasIndirectPassenger(this.minecraft.player));

                        blockpos2 = entity.blockPosition();
                    } while(!this.level.isOutsideBuildHeight(blockpos2.getY()) && !this.isSectionCompiled(blockpos2));
                } while(entity == cam.getEntity() && !cam.isDetached() && (!(cam.getEntity() instanceof LivingEntity) || !((LivingEntity)cam.getEntity()).isSleeping()));
            } while(entity instanceof LocalPlayer && cam.getEntity() != entity && (entity != this.minecraft.player || this.minecraft.player.isSpectator()));

            this.renderedEntities++;
            if (entity.tickCount == 0) {
                entity.xOld = entity.getX();
                entity.yOld = entity.getY();
                entity.zOld = entity.getZ();
            }

            Object multibuffersource;
            /*if (this.shouldShowEntityOutlines() && this.minecraft.shouldEntityAppearGlowing(entity)) {
                flag2 = true;
                OutlineBufferSource outlinebuffersource = this.renderBuffers.outlineBufferSource();
                multibuffersource = outlinebuffersource;
                int i = entity.getTeamColor();
                outlinebuffersource.setColor(FastColor.ARGB32.red(i), FastColor.ARGB32.green(i), FastColor.ARGB32.blue(i), 255);
            } else {*/
                /*if (this.shouldShowEntityOutlines() && entity.hasCustomOutlineRendering(this.minecraft.player)) {
                    flag2 = true;
                }*/

                multibuffersource = mb;
            //}

            float f2 = tickratemanager.isEntityFrozen(entity) ? f : p_109601_;
            this.renderEntity(entity, d0, d1, d2, f2, ps, (MultiBufferSource)multibuffersource);
        }
    }

    private void renderFirstPerson(Camera cam, float dt, PoseStack ps, MultiBufferSource.BufferSource bf){
        if(PermanentPlayerData.clientinfo.Camera==CameraPosition.FirstPerson) {
            Entity ent = cam.getEntity();
            if (ent != null) {
                Vec3 pos = cam.getPosition();
                //Vec3 offset = new Vec3(0,0,0.25f);
                //offset = offset.yRot(-ent.getYRot()*((float)Math.PI/180f));
                //pos = pos.add(offset);
                //pos = pos.xRot((float)Math.PI);
                //pos = pos.add(1, 0, 0);
                this.renderEntity(ent, pos.x, pos.y, pos.z, dt, ps, bf);
            }
        }
    }

    @Shadow
    private void renderHitOutline(PoseStack p_109638_, VertexConsumer p_109639_, Entity p_109640_, double p_109641_, double p_109642_, double p_109643_, BlockPos p_109644_, BlockState p_109645_) {}

    @Shadow
    private void checkPoseStack(PoseStack p_109589_) {}

    @Shadow
    private void renderDebug(PoseStack p_271014_, MultiBufferSource p_270107_, Camera p_270483_) {}

    @Shadow
    private void renderSectionLayer(RenderType p_298012_, PoseStack p_298121_, double p_298706_, double p_299730_, double p_298956_, Matrix4f p_297481_) {}

    @Shadow
    private void compileSections(Camera p_194371_) {}

    @Shadow
    private void captureFrustum(Matrix4f p_253756_, Matrix4f p_253787_, double p_254187_, double p_253833_, double p_254547_, Frustum p_253954_) {}

    @Shadow
    private void renderEntity(Entity p_109518_, double p_109519_, double p_109520_, double p_109521_, float p_109522_, PoseStack p_109523_, MultiBufferSource p_109524_) {}

    @Shadow
    private void setupRender(Camera p_194339_, Frustum p_194340_, boolean p_194341_, boolean p_194342_) {}

    @Shadow
    public boolean isSectionCompiled(BlockPos p_300380_) {return false;}
}
