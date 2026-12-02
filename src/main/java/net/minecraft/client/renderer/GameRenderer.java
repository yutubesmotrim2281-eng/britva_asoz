package net.minecraft.client.renderer;

import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSessionManager;
import britva.client.event.impl.OverlayRenderEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.module.impl.utils.BetterMinecraft;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slf4j.Logger;
import ru.hogoshi.Animation;
import ru.hogoshi.util.Easings;
import sg.UiBlurRenderer;
import sg.IceHandRenderCoordinator;
import sg.MenuWorldTransitionRenderer;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import sg.InverseCameraBobbing;
import sg.MenuWorldManager;
import sg.HandTrailRenderer;
import sg.FpvDroneController;
import sg.MenuSnapshotTransition;
import com.mojang.math.Axis;
import sg.ShaderPackManager;
import sg.HandSilhouetteCapture;
import sg.FpvDroneCameraController;
import sg.VanillaUiSkinRenderer;
import sg.ShaderVideoSettings;
import sg.HandChamsCaptureBuffer;

@OnlyIn(Dist.CLIENT)
public class GameRenderer implements AutoCloseable {
   private static final ResourceLocation BLUR_POST_CHAIN_ID = ResourceLocation.withDefaultNamespace("blur");
   public static final int MAX_BLUR_RADIUS = 10;
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final boolean DEPTH_BUFFER_DEBUG = false;
   public static final float PROJECTION_Z_NEAR = 0.05F;
   private static final float GUI_Z_NEAR = 1000.0F;
   private final Minecraft minecraft;
   private final ResourceManager resourceManager;
   private final RandomSource random = RandomSource.create();
   private float renderDistance;
   public final ItemInHandRenderer itemInHandRenderer;
   private final RenderBuffers renderBuffers;
   private int confusionAnimationTick;
   private float fovModifier;
   private float oldFovModifier;
   private float darkenWorldAmount;
   private float darkenWorldAmountO;
   private boolean renderHand = true;
   private boolean renderBlockOutline = true;
   private long lastScreenshotAttempt;
   private boolean hasWorldScreenshot;
   private long lastActiveTime = Util.getMillis();
   private final LightTexture lightTexture;
   private final OverlayTexture overlayTexture = new OverlayTexture();
   private boolean panoramicMode;
   private float zoom = 1.0F;
   private float zoomX;
   private float zoomY;
   public static final int ITEM_ACTIVATION_ANIMATION_LENGTH = 40;
   @Nullable
   private ItemStack itemActivationItem;
   private int itemActivationTicks;
   private float itemActivationOffX;
   private float itemActivationOffY;
   private final com.mojang.blaze3d.resource.CrossFrameResourcePool resourcePool = new com.mojang.blaze3d.resource.CrossFrameResourcePool(3);
   @Nullable
   private ResourceLocation postEffectId;
   private boolean effectActive;
   private final Camera mainCamera = new Camera();
   private final Animation zoomAnim = new Animation().setToValue(1.0);
   private boolean lastFlag = false;
   private final Animation perspectiveSwingAnim = new Animation().setToValue(0.0);
   private final Animation firstPersonEntryAnim = new Animation().setValue(0.0).setToValue(0.0);
   private boolean pendingFirstPerson = false;
   private long britvaFrame;

   public boolean isPanoramicMode() {
      return this.panoramicMode;
   }

   public LightTexture lightTexture() {
      return this.lightTexture;
   }

   public long britvaFrame() {
      return this.britvaFrame;
   }

   public float getFirstPersonEntryOffset() {
      return this.pendingFirstPerson ? (float)this.firstPersonEntryAnim.getValue() : 0.0F;
   }

   private static HitResult filterHitResult(HitResult arg0_m78d78926a1f8e2d4, Vec3 arg1_m78d78926a1f8e2d4, double arg2_m78d78926a1f8e2d4) {
      Vec3 local4_1_m78d78926a1f8e2d4 = arg0_m78d78926a1f8e2d4.getLocation();
      if (!local4_1_m78d78926a1f8e2d4.closerThan(arg1_m78d78926a1f8e2d4, arg2_m78d78926a1f8e2d4)) {
         Vec3 local5_2_m78d78926a1f8e2d4 = arg0_m78d78926a1f8e2d4.getLocation();
         Direction local6_3_m78d78926a1f8e2d4 = Direction.getApproximateNearest(
            local5_2_m78d78926a1f8e2d4.x - arg1_m78d78926a1f8e2d4.x,
            local5_2_m78d78926a1f8e2d4.y - arg1_m78d78926a1f8e2d4.y,
            local5_2_m78d78926a1f8e2d4.z - arg1_m78d78926a1f8e2d4.z
         );
         return BlockHitResult.miss(local5_2_m78d78926a1f8e2d4, local6_3_m78d78926a1f8e2d4, BlockPos.containing(local5_2_m78d78926a1f8e2d4));
      } else {
         return arg0_m78d78926a1f8e2d4;
      }
   }

   public void renderLevel(DeltaTracker arg0_ma8ea7b3773028312) {
      float local2_1_ma8ea7b3773028312 = arg0_ma8ea7b3773028312.getGameTimeDeltaPartialTick(true);
      this.lightTexture.updateLightTexture(local2_1_ma8ea7b3773028312);
      if (this.minecraft.getCameraEntity() == null) {
         this.minecraft.setCameraEntity(this.minecraft.player);
      }

      if (this.pendingFirstPerson) {
         this.firstPersonEntryAnim.update();
         if (this.firstPersonEntryAnim.calculatePart() >= 0.45) {
            this.pendingFirstPerson = false;
            this.minecraft.options.setCameraType(CameraType.FIRST_PERSON);
            this.minecraft.gameRenderer.checkEntityPostEffect(this.minecraft.getCameraEntity());
            this.minecraft.levelRenderer.needsUpdate();
         }
      }

      this.pick(local2_1_ma8ea7b3773028312);
      ProfilerFiller local3_4_ma8ea7b3773028312 = Profiler.get();
      local3_4_ma8ea7b3773028312.push("center");
      boolean local4_5_ma8ea7b3773028312 = this.shouldRenderBlockOutline();
      local3_4_ma8ea7b3773028312.popPush("camera");
      Camera local5_6_ma8ea7b3773028312 = this.mainCamera;
      Entity local6_9_ma8ea7b3773028312 = this.minecraft.getCameraEntity() == null ? this.minecraft.player : this.minecraft.getCameraEntity();
      float local7_12_ma8ea7b3773028312 = this.minecraft.level.tickRateManager().isEntityFrozen(local6_9_ma8ea7b3773028312) ? 1.0F : local2_1_ma8ea7b3773028312;
      local5_6_ma8ea7b3773028312.setup(
         this.minecraft.level,
         local6_9_ma8ea7b3773028312,
         !this.minecraft.options.getCameraType().isFirstPerson(),
         this.minecraft.options.getCameraType().isMirrored(),
         local7_12_ma8ea7b3773028312
      );
      this.renderDistance = this.minecraft.options.getEffectiveRenderDistance() * 16;
      this.renderDistance = sg.MenuWorldManager.renderDistanceBlocks(this.renderDistance);
      float local8_15_ma8ea7b3773028312 = this.getFov(local5_6_ma8ea7b3773028312, local2_1_ma8ea7b3773028312, true);
      Matrix4f local9_16_ma8ea7b3773028312 = this.getProjectionMatrix(local8_15_ma8ea7b3773028312);
      PoseStack local10_17_ma8ea7b3773028312 = new PoseStack();
      this.bobHurt(local10_17_ma8ea7b3773028312, local5_6_ma8ea7b3773028312.getPartialTickTime());
      if (this.minecraft.options.bobView().get()) {
         this.bobView(local10_17_ma8ea7b3773028312, local5_6_ma8ea7b3773028312.getPartialTickTime());
      }

      sg.InverseCameraBobbing.update(local10_17_ma8ea7b3773028312.last().pose());
      boolean local11_19_ma8ea7b3773028312 = sg.ShaderPackManager.isEnabled();
      Matrix4f local12_22_ma8ea7b3773028312 = local11_19_ma8ea7b3773028312 ? new Matrix4f() : local9_16_ma8ea7b3773028312;
      local12_22_ma8ea7b3773028312.mul(local10_17_ma8ea7b3773028312.last().pose());
      float local13_23_ma8ea7b3773028312 = this.minecraft.options.screenEffectScale().get().floatValue();
      float local14_24_ma8ea7b3773028312 = Mth.lerp(
            local2_1_ma8ea7b3773028312, this.minecraft.player.oSpinningEffectIntensity, this.minecraft.player.spinningEffectIntensity
         )
         * local13_23_ma8ea7b3773028312
         * local13_23_ma8ea7b3773028312;
      if (local14_24_ma8ea7b3773028312 > 0.0F) {
         int local15_27_ma8ea7b3773028312 = this.minecraft.player.hasEffect(MobEffects.CONFUSION) ? 7 : 20;
         float local16_28_ma8ea7b3773028312 = 5.0F / (local14_24_ma8ea7b3773028312 * local14_24_ma8ea7b3773028312 + 5.0F)
            - local14_24_ma8ea7b3773028312 * 0.04F;
         local16_28_ma8ea7b3773028312 *= local16_28_ma8ea7b3773028312;
         Vector3f local17_29_ma8ea7b3773028312 = new Vector3f(0.0F, Mth.SQRT_OF_TWO / 2.0F, Mth.SQRT_OF_TWO / 2.0F);
         float local18_30_ma8ea7b3773028312 = (this.confusionAnimationTick + local2_1_ma8ea7b3773028312)
            * local15_27_ma8ea7b3773028312
            * (float) (Math.PI / 180.0);
         local12_22_ma8ea7b3773028312.rotate(local18_30_ma8ea7b3773028312, local17_29_ma8ea7b3773028312);
         local12_22_ma8ea7b3773028312.scale(1.0F / local16_28_ma8ea7b3773028312, 1.0F, 1.0F);
         local12_22_ma8ea7b3773028312.rotate(-local18_30_ma8ea7b3773028312, local17_29_ma8ea7b3773028312);
      }

      float local15_32_ma8ea7b3773028312 = Math.max(local8_15_ma8ea7b3773028312, this.minecraft.options.fov().get().intValue());
      Matrix4f local16_33_ma8ea7b3773028312 = this.getProjectionMatrix(local15_32_ma8ea7b3773028312);
      RenderSystem.setProjectionMatrix(local9_16_ma8ea7b3773028312, ProjectionType.PERSPECTIVE);
      Quaternionf local17_34_ma8ea7b3773028312 = local5_6_ma8ea7b3773028312.rotation().conjugate(new Quaternionf());
      Matrix4f local18_35_ma8ea7b3773028312 = new Matrix4f().rotation(local17_34_ma8ea7b3773028312);
      Matrix4f local19_38_ma8ea7b3773028312 = local11_19_ma8ea7b3773028312
         ? new Matrix4f(local12_22_ma8ea7b3773028312).mul(local18_35_ma8ea7b3773028312)
         : local18_35_ma8ea7b3773028312;
      this.minecraft.levelRenderer.prepareCullFrustum(local5_6_ma8ea7b3773028312.getPosition(), local19_38_ma8ea7b3773028312, local16_33_ma8ea7b3773028312);
      this.minecraft.getMainRenderTarget().bindWrite(true);
      boolean local20_41_ma8ea7b3773028312 = this.renderHand && sg.ShaderPackManager.beginWorldRendering(this.minecraft.level);
      if (local20_41_ma8ea7b3773028312 && sg.ShaderPackManager.hasOpaqueHand()) {
         sg.ShaderPackManager.setHandRenderer(
            () -> this.renderItemInHand(local5_6_ma8ea7b3773028312, local2_1_ma8ea7b3773028312, new Matrix4f(local18_35_ma8ea7b3773028312), true, false)
         );
      }

      this.minecraft
         .levelRenderer
         .renderLevel(
            this.resourcePool,
            arg0_ma8ea7b3773028312,
            local4_5_ma8ea7b3773028312,
            local5_6_ma8ea7b3773028312,
            this,
            local19_38_ma8ea7b3773028312,
            local9_16_ma8ea7b3773028312
         );
      local3_4_ma8ea7b3773028312.popPush("hand");
      if (local20_41_ma8ea7b3773028312) {
         if (sg.ShaderPackManager.hasHandRenderer()) {
            sg.ShaderPackManager.setHandRenderer(null);
            sg.ShaderPackManager.beginHandPass();
            this.renderItemInHand(local5_6_ma8ea7b3773028312, local2_1_ma8ea7b3773028312, new Matrix4f(local18_35_ma8ea7b3773028312), true, false);
            sg.ShaderPackManager.endHandPass();
         }

         if (sg.ShaderPackManager.beginLateHandPass()) {
            this.renderItemInHand(local5_6_ma8ea7b3773028312, local2_1_ma8ea7b3773028312, new Matrix4f(local18_35_ma8ea7b3773028312), true, false);
            if (sg.ShaderPackManager.advanceLateHandPass()) {
               this.renderItemInHand(local5_6_ma8ea7b3773028312, local2_1_ma8ea7b3773028312, new Matrix4f(local18_35_ma8ea7b3773028312), true, false);
            }

            sg.ShaderPackManager.endHandPass();
         }

         sg.ShaderPackManager.endFrame();
         this.minecraft.getMainRenderTarget().bindWrite(false);
         RenderSystem.clear(256);
         this.renderItemInHand(local5_6_ma8ea7b3773028312, local2_1_ma8ea7b3773028312, local18_35_ma8ea7b3773028312, false, true);
      } else if (this.renderHand) {
         RenderSystem.clear(256);
         this.renderItemInHand(local5_6_ma8ea7b3773028312, local2_1_ma8ea7b3773028312, local18_35_ma8ea7b3773028312, true, true);
      }

      local3_4_ma8ea7b3773028312.pop();
   }

   public boolean isPendingFirstPerson() {
      return this.pendingFirstPerson;
   }

   private void takeAutoScreenshot(Path arg0_mf185cacd42c17d6a) {
      if (this.minecraft.levelRenderer.countRenderedSections() > 10 && this.minecraft.levelRenderer.hasRenderedAllSections()) {
         NativeImage local2_1_mf185cacd42c17d6a = Screenshot.takeScreenshot(this.minecraft.getMainRenderTarget());
         Util.ioPool()
            .execute(
               () -> {
                  int local2_1_mfd90e2676aad1bba = local2_1_mf185cacd42c17d6a.getWidth();
                  int local3_2_mfd90e2676aad1bba = local2_1_mf185cacd42c17d6a.getHeight();
                  int local4_3_mfd90e2676aad1bba = 0;
                  int local5_4_mfd90e2676aad1bba = 0;
                  if (local2_1_mfd90e2676aad1bba > local3_2_mfd90e2676aad1bba) {
                     local4_3_mfd90e2676aad1bba = (local2_1_mfd90e2676aad1bba - local3_2_mfd90e2676aad1bba) / 2;
                     local2_1_mfd90e2676aad1bba = local3_2_mfd90e2676aad1bba;
                  } else {
                     local5_4_mfd90e2676aad1bba = (local3_2_mfd90e2676aad1bba - local2_1_mfd90e2676aad1bba) / 2;
                     local3_2_mfd90e2676aad1bba = local2_1_mfd90e2676aad1bba;
                  }

                  try (NativeImage local6_7_mfd90e2676aad1bba = new NativeImage(64, 64, false)) {
                     local2_1_mf185cacd42c17d6a.resizeSubRectTo(
                        local4_3_mfd90e2676aad1bba,
                        local5_4_mfd90e2676aad1bba,
                        local2_1_mfd90e2676aad1bba,
                        local3_2_mfd90e2676aad1bba,
                        local6_7_mfd90e2676aad1bba
                     );
                     local6_7_mfd90e2676aad1bba.writeToFile(arg0_mf185cacd42c17d6a);
                  } catch (IOException local6_16_mfd90e2676aad1bba) {
                     LOGGER.warn("Couldn't save auto screenshot", local6_16_mfd90e2676aad1bba);
                  } finally {
                     local2_1_mf185cacd42c17d6a.close();
                  }
               }
            );
      }
   }

   public void preloadUiShader(ResourceProvider arg0_m1040ea76c7798565) {
      try {
         this.minecraft
            .getShaderManager()
            .preloadForStartup(arg0_m1040ea76c7798565, CoreShaders.RENDERTYPE_GUI, CoreShaders.RENDERTYPE_GUI_OVERLAY, CoreShaders.POSITION_TEX_COLOR);
      } catch (ShaderManager.CompilationException | IOException local2_3_m1040ea76c7798565) {
         throw new RuntimeException("Could not preload shaders for loading UI", local2_3_m1040ea76c7798565);
      }
   }

   public float getFov(Camera arg0_m8862ccb8dd94e0c4, float arg1_m8862ccb8dd94e0c4, boolean arg2_m8862ccb8dd94e0c4) {
      return sg.FpvDroneCameraController.isActive() && !this.panoramicMode
         ? this.getFovVanilla(arg0_m8862ccb8dd94e0c4, arg1_m8862ccb8dd94e0c4, arg2_m8862ccb8dd94e0c4) * sg.FpvDroneCameraController.fovScale()
         : this.getFovVanilla(arg0_m8862ccb8dd94e0c4, arg1_m8862ccb8dd94e0c4, arg2_m8862ccb8dd94e0c4);
   }

   private float getFovVanilla(Camera arg0_madc0cf97d3c362de, float arg1_madc0cf97d3c362de, boolean arg2_madc0cf97d3c362de) {
      if (this.panoramicMode) {
         return 90.0F;
      }

      float local4_2_madc0cf97d3c362de = 70.0F;
      if (arg2_madc0cf97d3c362de) {
         local4_2_madc0cf97d3c362de = this.minecraft.options.fov().get().intValue();
         local4_2_madc0cf97d3c362de *= Mth.lerp(arg1_madc0cf97d3c362de, this.oldFovModifier, this.fovModifier);
      }

      Minecraft local5_4_madc0cf97d3c362de;
      boolean local6_7_madc0cf97d3c362de;
      boolean var22;
      label70: {
         local5_4_madc0cf97d3c362de = Minecraft.getInstance();
         local6_7_madc0cf97d3c362de = BotSessionManager.getInstance().getForegroundScreen() == null && BetterMinecraft.isZoomKeyDown();
         if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
            BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
            if (BetterMinecraft.enhancementOptions.isSelected("Зум")) {
               var22 = true;
               break label70;
            }
         }

         var22 = false;
      }

      boolean local7_10_madc0cf97d3c362de = var22;
      if (local7_10_madc0cf97d3c362de) {
         BetterMinecraft local8_11_madc0cf97d3c362de = BetterMinecraft.INSTANCE.get();
         double local9_14_madc0cf97d3c362de = local6_7_madc0cf97d3c362de ? local8_11_madc0cf97d3c362de.scrollZoomOffset : 0.0;
         if (!BotSessionManager.getInstance().isContextSwapped() && local8_11_madc0cf97d3c362de.lastZoomFrame != this.britvaFrame) {
            local8_11_madc0cf97d3c362de.lastZoomFrame = this.britvaFrame;
            local8_11_madc0cf97d3c362de.scrollZoomOffset = local8_11_madc0cf97d3c362de.scrollZoomOffset + (local9_14_madc0cf97d3c362de - local8_11_madc0cf97d3c362de.scrollZoomOffset) * 0.12F;
            local8_11_madc0cf97d3c362de.scrollZoomOffset = Mth.clamps(0.0, 1000.0, local8_11_madc0cf97d3c362de.scrollZoomOffset);
         }

         double local11_16_madc0cf97d3c362de = local5_4_madc0cf97d3c362de.options.sensitivity().get();
         if (local8_11_madc0cf97d3c362de.scrollZoomOffset > 10.0) {
            if (!local8_11_madc0cf97d3c362de.sensitivitySaved) {
               local8_11_madc0cf97d3c362de.savedSensitivity = local11_16_madc0cf97d3c362de;
               local8_11_madc0cf97d3c362de.sensitivitySaved = true;
            }

            double local13_18_madc0cf97d3c362de = 1.0 - (local8_11_madc0cf97d3c362de.scrollZoomOffset - 30.0) / 300.0;
            local13_18_madc0cf97d3c362de = Mth.clamps(0.05F, 0.6F, local13_18_madc0cf97d3c362de);
            local5_4_madc0cf97d3c362de.options.sensitivity().set(local8_11_madc0cf97d3c362de.savedSensitivity * (float)local13_18_madc0cf97d3c362de);
         } else if (local8_11_madc0cf97d3c362de.sensitivitySaved) {
            local5_4_madc0cf97d3c362de.options.sensitivity().set(local8_11_madc0cf97d3c362de.savedSensitivity);
            local8_11_madc0cf97d3c362de.sensitivitySaved = false;
         }

         if (this.lastFlag != local6_7_madc0cf97d3c362de) {
            if (local6_7_madc0cf97d3c362de) {
               this.zoomAnim.animate(4.0, local8_11_madc0cf97d3c362de.zoomInDuration.getValue().floatValue(), Easings.QUINT_IN);
            } else {
               this.zoomAnim.setValue(this.zoomAnim.getValue() + local8_11_madc0cf97d3c362de.scrollZoomOffset);
               local8_11_madc0cf97d3c362de.scrollZoomOffset = 0.0;
               this.zoomAnim.animate(1.0, local8_11_madc0cf97d3c362de.zoomOutDuration.getValue().floatValue(), Easings.SINE_OUT);
            }

            this.lastFlag = local6_7_madc0cf97d3c362de;
         }

         this.zoomAnim.update();
         local5_4_madc0cf97d3c362de.options.smoothCamera = local6_7_madc0cf97d3c362de;
         local4_2_madc0cf97d3c362de = (float)(local4_2_madc0cf97d3c362de / (this.zoomAnim.getValue() + local8_11_madc0cf97d3c362de.scrollZoomOffset));
      }

      if (arg0_madc0cf97d3c362de.getEntity() instanceof LivingEntity local8_26_madc0cf97d3c362de && local8_26_madc0cf97d3c362de.isDeadOrDying()) {
         float local9_27_madc0cf97d3c362de = Math.min(local8_26_madc0cf97d3c362de.deathTime + arg1_madc0cf97d3c362de, 20.0F);
         local4_2_madc0cf97d3c362de /= (1.0F - 500.0F / (local9_27_madc0cf97d3c362de + 500.0F)) * 2.0F + 1.0F;
      }

      FogType local8_29_madc0cf97d3c362de = arg0_madc0cf97d3c362de.getFluidInCamera();
      if (local8_29_madc0cf97d3c362de == FogType.LAVA || local8_29_madc0cf97d3c362de == FogType.WATER) {
         float local9_31_madc0cf97d3c362de = this.minecraft.options.fovEffectScale().get().floatValue();
         local4_2_madc0cf97d3c362de *= Mth.lerp(local9_31_madc0cf97d3c362de, 1.0F, 0.85714287F);
      }

      return sg.MenuWorldManager.fieldOfView(local4_2_madc0cf97d3c362de);
   }

   private boolean shouldRenderBlockOutline() {
      if (!this.renderBlockOutline) {
         return false;
      }

      Entity local1_2_m49d71df449c68a08 = this.minecraft.getCameraEntity();
      boolean local2_5_m49d71df449c68a08 = local1_2_m49d71df449c68a08 instanceof Player && !this.minecraft.options.hideGui;
      if (local2_5_m49d71df449c68a08 && !((Player)local1_2_m49d71df449c68a08).getAbilities().mayBuild) {
         ItemStack local3_6_m49d71df449c68a08 = ((LivingEntity)local1_2_m49d71df449c68a08).getMainHandItem();
         HitResult local4_7_m49d71df449c68a08 = this.minecraft.hitResult;
         if (local4_7_m49d71df449c68a08 != null && local4_7_m49d71df449c68a08.getType() == HitResult.Type.BLOCK) {
            BlockPos local5_8_m49d71df449c68a08 = ((BlockHitResult)local4_7_m49d71df449c68a08).getBlockPos();
            BlockState local6_9_m49d71df449c68a08 = this.minecraft.level.getBlockState(local5_8_m49d71df449c68a08);
            if (this.minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) {
               local2_5_m49d71df449c68a08 = local6_9_m49d71df449c68a08.getMenuProvider(this.minecraft.level, local5_8_m49d71df449c68a08) != null;
            } else {
               BlockInWorld local7_13_m49d71df449c68a08 = new BlockInWorld(this.minecraft.level, local5_8_m49d71df449c68a08, false);
               Registry<Block> local8_14_m49d71df449c68a08 = this.minecraft.level.registryAccess().lookupOrThrow(Registries.BLOCK);
               local2_5_m49d71df449c68a08 = !local3_6_m49d71df449c68a08.isEmpty()
                  && (
                     local3_6_m49d71df449c68a08.canBreakBlockInAdventureMode(local7_13_m49d71df449c68a08)
                        || local3_6_m49d71df449c68a08.canPlaceOnBlockInAdventureMode(local7_13_m49d71df449c68a08)
                  );
            }
         }
      }

      return local2_5_m49d71df449c68a08;
   }

   public void clearPostEffect() {
      this.postEffectId = null;
   }

   public void resize(int arg0_m23138b060e05e234, int arg1_m23138b060e05e234) {
      this.resourcePool.clear();
      this.minecraft.levelRenderer.resize(arg0_m23138b060e05e234, arg1_m23138b060e05e234);
   }

   private void renderOverlay(GuiGraphics arg0_m18b6e3504637ab26) {
      float local2_1_m18b6e3504637ab26 = 600.0F;
      arg0_m18b6e3504637ab26.flush();
      this.minecraft.getMainRenderTarget().bindWrite(true);
      arg0_m18b6e3504637ab26.pose().pushPose();
      arg0_m18b6e3504637ab26.pose().translate(0.0F, 0.0F, local2_1_m18b6e3504637ab26);
      BritvaClient.getInstance()
         .getEventBus()
         .post(
            new RenderEvent.HudRenderEvent.GuiOverlayRenderEvent(
               MinecraftAccess.partialTick, arg0_m18b6e3504637ab26, this.minecraft.screen != null, this.minecraft.getWindow()
            )
         );
      arg0_m18b6e3504637ab26.pose().popPose();
      arg0_m18b6e3504637ab26.flush();
   }

   private void bobHurt(PoseStack arg0_m8a52ab9ef989b76a, float arg1_m8a52ab9ef989b76a) {
      if (!sg.FpvDroneCameraController.isActive()) {
         OverlayRenderEvent local3_2_m8a52ab9ef989b76a = new OverlayRenderEvent(OverlayRenderEvent.OverlayType.HURT);
         BritvaClient.getInstance().getEventBus().post(local3_2_m8a52ab9ef989b76a);
         if (local3_2_m8a52ab9ef989b76a.isCancelled()) {
            local3_2_m8a52ab9ef989b76a.setCancelled(false);
         } else {
            if (this.minecraft.getCameraEntity() instanceof LivingEntity local4_4_m8a52ab9ef989b76a) {
               float local5_5_m8a52ab9ef989b76a = local4_4_m8a52ab9ef989b76a.hurtTime - arg1_m8a52ab9ef989b76a;
               if (local4_4_m8a52ab9ef989b76a.isDeadOrDying()) {
                  float local6_6_m8a52ab9ef989b76a = Math.min(local4_4_m8a52ab9ef989b76a.deathTime + arg1_m8a52ab9ef989b76a, 20.0F);
                  arg0_m8a52ab9ef989b76a.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(40.0F - 8000.0F / (local6_6_m8a52ab9ef989b76a + 200.0F)));
               }

               if (local5_5_m8a52ab9ef989b76a < 0.0F) {
                  return;
               }

               local5_5_m8a52ab9ef989b76a /= local4_4_m8a52ab9ef989b76a.hurtDuration;
               local5_5_m8a52ab9ef989b76a = Mth.sin(
                  local5_5_m8a52ab9ef989b76a * local5_5_m8a52ab9ef989b76a * local5_5_m8a52ab9ef989b76a * local5_5_m8a52ab9ef989b76a * (float) Math.PI
               );
               float local6_9_m8a52ab9ef989b76a = local4_4_m8a52ab9ef989b76a.getHurtDir();
               arg0_m8a52ab9ef989b76a.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-local6_9_m8a52ab9ef989b76a));
               float local7_10_m8a52ab9ef989b76a = (float)(-local5_5_m8a52ab9ef989b76a * 14.0 * this.minecraft.options.damageTiltStrength().get());
               arg0_m8a52ab9ef989b76a.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local7_10_m8a52ab9ef989b76a));
               arg0_m8a52ab9ef989b76a.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local6_9_m8a52ab9ef989b76a));
            }
         }
      }
   }

   public void tick() {
      this.tickFov();
      this.lightTexture.tick();
      if (this.minecraft.getCameraEntity() == null) {
         this.minecraft.setCameraEntity(this.minecraft.player);
      }

      this.mainCamera.tick();
      this.itemInHandRenderer.tick();
      this.confusionAnimationTick++;
      if (this.minecraft.level.tickRateManager().runsNormally()) {
         this.minecraft.levelRenderer.tickParticles(this.mainCamera);
         this.darkenWorldAmountO = this.darkenWorldAmount;
         if (this.minecraft.gui.getBossOverlay().shouldDarkenScreen()) {
            this.darkenWorldAmount += 0.05F;
            if (this.darkenWorldAmount > 1.0F) {
               this.darkenWorldAmount = 1.0F;
            }
         } else if (this.darkenWorldAmount > 0.0F) {
            this.darkenWorldAmount -= 0.0125F;
         }

         if (this.itemActivationTicks > 0) {
            this.itemActivationTicks--;
            if (this.itemActivationTicks == 0) {
               this.itemActivationItem = null;
            }
         }
      }
   }

   public Camera getMainCamera() {
      return this.mainCamera;
   }

   public float getDarkenWorldAmount(float arg0_m7ed20c14d0d5781d) {
      return Mth.lerp(arg0_m7ed20c14d0d5781d, this.darkenWorldAmountO, this.darkenWorldAmount);
   }

   public Matrix4f getProjectionMatrix(float arg0_m34ed7675221db2d1) {
      Matrix4f local2_1_m34ed7675221db2d1 = new Matrix4f();
      if (this.zoom != 1.0F) {
         local2_1_m34ed7675221db2d1.translate(this.zoomX, -this.zoomY, 0.0F);
         local2_1_m34ed7675221db2d1.scale(this.zoom, this.zoom, 1.0F);
      }

      return local2_1_m34ed7675221db2d1.perspective(
         arg0_m34ed7675221db2d1 * (float) (Math.PI / 180.0),
         (float)this.minecraft.getWindow().getWidth() / this.minecraft.getWindow().getHeight(),
         0.05F,
         this.getDepthFar()
      );
   }

   public void renderZoomed(float arg0_m82b14be03200b5ca, float arg1_m82b14be03200b5ca, float arg2_m82b14be03200b5ca) {
      this.zoom = arg0_m82b14be03200b5ca;
      this.zoomX = arg1_m82b14be03200b5ca;
      this.zoomY = arg2_m82b14be03200b5ca;
      this.setRenderBlockOutline(false);
      this.setRenderHand(false);
      this.renderLevel(DeltaTracker.ZERO);
      this.zoom = 1.0F;
   }

   public void resetFirstPersonEntry() {
      this.pendingFirstPerson = false;
      this.firstPersonEntryAnim.setValue(0.0).setFromValue(0.0).setToValue(0.0);
      this.perspectiveSwingAnim.setValue(0.0).setFromValue(0.0).setToValue(0.0);
      this.mainCamera.resetCameraTypeAnim();
   }

   public void togglePostEffect() {
      this.effectActive = !this.effectActive;
   }

   public float getDepthFar() {
      return this.renderDistance * 4.0F;
   }

   public void startFirstPersonEntry(float arg0_md8b94ca8fc1635cb) {
      this.firstPersonEntryAnim.setValue(arg0_md8b94ca8fc1635cb).setFromValue(arg0_md8b94ca8fc1635cb).setToValue(arg0_md8b94ca8fc1635cb);
      this.firstPersonEntryAnim.animate(0.0, 0.3, Easings.QUART_OUT);
      this.pendingFirstPerson = true;
   }

   private void renderItemActivationAnimation(GuiGraphics arg0_md347e62e69a75eb2, float arg1_md347e62e69a75eb2) {
      if (this.itemActivationItem != null && this.itemActivationTicks > 0) {
         int local3_1_md347e62e69a75eb2 = 40 - this.itemActivationTicks;
         float local4_2_md347e62e69a75eb2 = (local3_1_md347e62e69a75eb2 + arg1_md347e62e69a75eb2) / 40.0F;
         float local5_3_md347e62e69a75eb2 = local4_2_md347e62e69a75eb2 * local4_2_md347e62e69a75eb2;
         float local6_4_md347e62e69a75eb2 = local4_2_md347e62e69a75eb2 * local5_3_md347e62e69a75eb2;
         float local7_5_md347e62e69a75eb2 = 10.25F * local6_4_md347e62e69a75eb2 * local5_3_md347e62e69a75eb2
            - 24.95F * local5_3_md347e62e69a75eb2 * local5_3_md347e62e69a75eb2
            + 25.5F * local6_4_md347e62e69a75eb2
            - 13.8F * local5_3_md347e62e69a75eb2
            + 4.0F * local4_2_md347e62e69a75eb2;
         float local8_6_md347e62e69a75eb2 = local7_5_md347e62e69a75eb2 * (float) Math.PI;
         float local9_7_md347e62e69a75eb2 = this.itemActivationOffX * (arg0_md347e62e69a75eb2.guiWidth() / 4);
         float local10_8_md347e62e69a75eb2 = this.itemActivationOffY * (arg0_md347e62e69a75eb2.guiHeight() / 4);
         PoseStack local11_9_md347e62e69a75eb2 = arg0_md347e62e69a75eb2.pose();
         local11_9_md347e62e69a75eb2.pushPose();
         local11_9_md347e62e69a75eb2.translate(
            arg0_md347e62e69a75eb2.guiWidth() / 2 + local9_7_md347e62e69a75eb2 * Mth.abs(Mth.sin(local8_6_md347e62e69a75eb2 * 2.0F)),
            arg0_md347e62e69a75eb2.guiHeight() / 2 + local10_8_md347e62e69a75eb2 * Mth.abs(Mth.sin(local8_6_md347e62e69a75eb2 * 2.0F)),
            -50.0F
         );
         float local12_10_md347e62e69a75eb2 = 50.0F + 175.0F * Mth.sin(local8_6_md347e62e69a75eb2);
         local11_9_md347e62e69a75eb2.scale(local12_10_md347e62e69a75eb2, -local12_10_md347e62e69a75eb2, local12_10_md347e62e69a75eb2);
         local11_9_md347e62e69a75eb2.mulPose(com.mojang.math.Axis.YP.rotationDegrees(900.0F * Mth.abs(Mth.sin(local8_6_md347e62e69a75eb2))));
         local11_9_md347e62e69a75eb2.mulPose(com.mojang.math.Axis.XP.rotationDegrees(6.0F * Mth.cos(local4_2_md347e62e69a75eb2 * 8.0F)));
         local11_9_md347e62e69a75eb2.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(6.0F * Mth.cos(local4_2_md347e62e69a75eb2 * 8.0F)));
         arg0_md347e62e69a75eb2.drawSpecial(
            arg1_m2531579c9fe8138c -> this.minecraft
               .getItemRenderer()
               .renderStatic(
                  this.itemActivationItem,
                  ItemDisplayContext.FIXED,
                  15728880,
                  OverlayTexture.NO_OVERLAY,
                  local11_9_md347e62e69a75eb2,
                  arg1_m2531579c9fe8138c,
                  this.minecraft.level,
                  0
               )
         );
         local11_9_md347e62e69a75eb2.popPose();
      }
   }

   @Nullable
   public ResourceLocation currentPostEffect() {
      return this.postEffectId;
   }

   private boolean canRenderOverlay(boolean arg0_m321f0cd9dcdef247, boolean arg1_m321f0cd9dcdef247) {
      return arg0_m321f0cd9dcdef247 && arg1_m321f0cd9dcdef247 && this.minecraft.level != null && !this.minecraft.options.hideGui;
   }

   private void bobView(PoseStack arg0_m3add593fba7b269d, float arg1_m3add593fba7b269d) {
      if (!sg.FpvDroneCameraController.isActive()) {
         if (this.minecraft.getCameraEntity() instanceof AbstractClientPlayer local3_2_m3add593fba7b269d) {
            float local4_3_m3add593fba7b269d = local3_2_m3add593fba7b269d.walkDist - local3_2_m3add593fba7b269d.walkDistO;
            float local5_4_m3add593fba7b269d = -(local3_2_m3add593fba7b269d.walkDist + local4_3_m3add593fba7b269d * arg1_m3add593fba7b269d);
            float local6_5_m3add593fba7b269d = Mth.lerp(arg1_m3add593fba7b269d, local3_2_m3add593fba7b269d.oBob, local3_2_m3add593fba7b269d.bob);
            arg0_m3add593fba7b269d.translate(
               Mth.sin(local5_4_m3add593fba7b269d * (float) Math.PI) * local6_5_m3add593fba7b269d * 0.5F,
               -Math.abs(Mth.cos(local5_4_m3add593fba7b269d * (float) Math.PI) * local6_5_m3add593fba7b269d),
               0.0F
            );
            arg0_m3add593fba7b269d.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(Mth.sin(local5_4_m3add593fba7b269d * (float) Math.PI) * local6_5_m3add593fba7b269d * 3.0F));
            arg0_m3add593fba7b269d.mulPose(
               com.mojang.math.Axis.XP.rotationDegrees(Math.abs(Mth.cos(local5_4_m3add593fba7b269d * (float) Math.PI - 0.2F) * local6_5_m3add593fba7b269d) * 5.0F)
            );
         }
      }
   }

   public float getRenderDistance() {
      return this.renderDistance;
   }

   public void pick(float arg0_m859f11c6272ee3f9) {
      Entity local2_1_m859f11c6272ee3f9 = this.minecraft.getCameraEntity();
      if (local2_1_m859f11c6272ee3f9 != null && this.minecraft.level != null && this.minecraft.player != null) {
         Profiler.get().push("pick");
         double local3_2_m859f11c6272ee3f9 = this.minecraft.player.blockInteractionRange();
         double local5_3_m859f11c6272ee3f9 = this.minecraft.player.entityInteractionRange();
         HitResult local7_4_m859f11c6272ee3f9 = this.pick(
            local2_1_m859f11c6272ee3f9, local3_2_m859f11c6272ee3f9, local5_3_m859f11c6272ee3f9, arg0_m859f11c6272ee3f9
         );
         this.minecraft.hitResult = local7_4_m859f11c6272ee3f9;
         this.minecraft.crosshairPickEntity = local7_4_m859f11c6272ee3f9 instanceof EntityHitResult local8_5_m859f11c6272ee3f9
            ? local8_5_m859f11c6272ee3f9.getEntity()
            : null;
         Profiler.get().pop();
      }
   }

   public void processBlurEffect() {
      float local1_1_m4ff5924f6c1e667b = this.minecraft.options.getMenuBackgroundBlurriness();
      if (!(local1_1_m4ff5924f6c1e667b < 1.0F)) {
         PostChain local2_2_m4ff5924f6c1e667b = this.minecraft.getShaderManager().getPostChain(BLUR_POST_CHAIN_ID, LevelTargetBundle.MAIN_TARGETS);
         if (local2_2_m4ff5924f6c1e667b != null) {
            local2_2_m4ff5924f6c1e667b.setUniform("Radius", local1_1_m4ff5924f6c1e667b);
            local2_2_m4ff5924f6c1e667b.process(this.minecraft.getMainRenderTarget(), this.resourcePool);
         }
      }
   }

   private void tickFov() {
      float local1_5_m79760faca9b403d5;
      if (this.minecraft.getCameraEntity() instanceof AbstractClientPlayer local2_1_m79760faca9b403d5) {
         Options local3_2_m79760faca9b403d5 = this.minecraft.options;
         boolean local4_3_m79760faca9b403d5 = local3_2_m79760faca9b403d5.getCameraType().isFirstPerson();
         float local5_4_m79760faca9b403d5 = local3_2_m79760faca9b403d5.fovEffectScale().get().floatValue();
         local1_5_m79760faca9b403d5 = local2_1_m79760faca9b403d5.getFieldOfViewModifier(local4_3_m79760faca9b403d5, local5_4_m79760faca9b403d5);
      } else {
         local1_5_m79760faca9b403d5 = 1.0F;
      }

      this.oldFovModifier = this.fovModifier;
      this.fovModifier = this.fovModifier + (local1_5_m79760faca9b403d5 - this.fovModifier) * 0.5F;
      this.fovModifier = Mth.clamp(this.fovModifier, 0.1F, 1.5F);
   }

   public void onPerspectiveChanged(CameraType arg0_m187c7d295b7b9a8f) {
      this.perspectiveSwingAnim.setValue(180.0).setFromValue(180.0).setToValue(180.0);
      this.perspectiveSwingAnim.animate(0.0, 0.4, Easings.QUINT_OUT);
   }

   private void renderTop(GuiGraphics arg0_mb9ab47252d3d99a3) {
      float local2_1_mb9ab47252d3d99a3 = 500.0F;
      arg0_mb9ab47252d3d99a3.flush();
      this.minecraft.getMainRenderTarget().bindWrite(true);
      arg0_mb9ab47252d3d99a3.pose().pushPose();
      arg0_mb9ab47252d3d99a3.pose().translate(0.0F, 0.0F, local2_1_mb9ab47252d3d99a3);
      BritvaClient.getInstance()
         .getEventBus()
         .post(
            new RenderEvent.HudRenderEvent.TopGuiRenderEvent(
               MinecraftAccess.partialTick, arg0_mb9ab47252d3d99a3, this.minecraft.screen instanceof ChatScreen, this.minecraft.getWindow()
            )
         );
      arg0_mb9ab47252d3d99a3.pose().popPose();
      arg0_mb9ab47252d3d99a3.flush();
   }

   public void render(DeltaTracker arg0_mb6f6d0dbfecbc352, boolean arg1_mb6f6d0dbfecbc352) {
      this.britvaFrame++;
      sg.MenuWorldManager.beginFrame(arg1_mb6f6d0dbfecbc352);
      if (!sg.MenuWorldManager.isRenderingMenuWorld() && this.minecraft.level != null) {
         sg.ShaderPackManager.onWorldLoaded(this.minecraft.level);
      }

      if (!this.minecraft.isWindowActive()
         && this.minecraft.options.pauseOnLostFocus
         && (!this.minecraft.options.touchscreen().get() || !this.minecraft.mouseHandler.isRightPressed())) {
         if (Util.getMillis() - this.lastActiveTime > 500L) {
            this.minecraft.pauseGame(false);
         }
      } else {
         this.lastActiveTime = Util.getMillis();
      }

      if (!this.minecraft.noRender) {
         ProfilerFiller local3_5_mb6f6d0dbfecbc352 = Profiler.get();
         boolean local4_6_mb6f6d0dbfecbc352 = this.minecraft.isGameLoadFinished();
         int local5_7_mb6f6d0dbfecbc352 = (int)(
            this.minecraft.mouseHandler.xpos() * this.minecraft.getWindow().getGuiScaledWidth() / this.minecraft.getWindow().getScreenWidth()
         );
         int local6_8_mb6f6d0dbfecbc352 = (int)(
            this.minecraft.mouseHandler.ypos() * this.minecraft.getWindow().getGuiScaledHeight() / this.minecraft.getWindow().getScreenHeight()
         );
         RenderSystem.viewport(0, 0, this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight());
         if ((local4_6_mb6f6d0dbfecbc352 || sg.MenuWorldManager.isRenderingMenuWorld()) && arg1_mb6f6d0dbfecbc352 && this.minecraft.level != null) {
            local3_5_mb6f6d0dbfecbc352.push("level");
            this.renderLevel(arg0_mb6f6d0dbfecbc352);
            this.tryTakeScreenshotIfNeeded();
            this.minecraft.levelRenderer.doEntityOutline();
            if (this.postEffectId != null && this.effectActive) {
               RenderSystem.disableBlend();
               RenderSystem.disableDepthTest();
               RenderSystem.resetTextureMatrix();
               PostChain local7_10_mb6f6d0dbfecbc352 = this.minecraft.getShaderManager().getPostChain(this.postEffectId, LevelTargetBundle.MAIN_TARGETS);
               if (local7_10_mb6f6d0dbfecbc352 != null) {
                  local7_10_mb6f6d0dbfecbc352.process(this.minecraft.getMainRenderTarget(), this.resourcePool);
               }
            }

            this.minecraft.getMainRenderTarget().bindWrite(true);
            sg.MenuWorldTransitionRenderer.capturePausedWorld();
            this.minecraft.getMainRenderTarget().bindWrite(true);
            sg.MenuWorldManager.renderPreviewPlayer(arg0_mb6f6d0dbfecbc352.getGameTimeDeltaPartialTick(false));
            sg.MenuWorldTransitionRenderer.renderOverlayTransition();
            sg.MenuSnapshotTransition.capture();
         }

         sg.MenuWorldManager.restoreContext();
         Window local7_13_mb6f6d0dbfecbc352 = this.minecraft.getWindow();
         RenderSystem.clear(256);
         Matrix4f local8_14_mb6f6d0dbfecbc352 = new Matrix4f()
            .setOrtho(
               0.0F,
               (float)(local7_13_mb6f6d0dbfecbc352.getWidth() / local7_13_mb6f6d0dbfecbc352.getGuiScale()),
               (float)(local7_13_mb6f6d0dbfecbc352.getHeight() / local7_13_mb6f6d0dbfecbc352.getGuiScale()),
               0.0F,
               1000.0F,
               21000.0F
            );
         RenderSystem.setProjectionMatrix(local8_14_mb6f6d0dbfecbc352, ProjectionType.ORTHOGRAPHIC);
         Matrix4fStack local9_15_mb6f6d0dbfecbc352 = RenderSystem.getModelViewStack();
         local9_15_mb6f6d0dbfecbc352.pushMatrix();
         local9_15_mb6f6d0dbfecbc352.translation(0.0F, 0.0F, -11000.0F);
         com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
         sg.UiBlurRenderer.beginFrame();
         GuiGraphics local10_16_mb6f6d0dbfecbc352 = new GuiGraphics(this.minecraft, this.renderBuffers.bufferSource());
         if (local4_6_mb6f6d0dbfecbc352 && arg1_mb6f6d0dbfecbc352 && this.minecraft.level != null) {
            local3_5_mb6f6d0dbfecbc352.popPush("gui");
            if (!this.minecraft.options.hideGui) {
               this.renderItemActivationAnimation(local10_16_mb6f6d0dbfecbc352, arg0_mb6f6d0dbfecbc352.getGameTimeDeltaPartialTick(false));
            }

            this.minecraft.gui.render(local10_16_mb6f6d0dbfecbc352, arg0_mb6f6d0dbfecbc352);
            local10_16_mb6f6d0dbfecbc352.flush();
            if (this.canRenderBack(true, true)) {
               this.renderTop(local10_16_mb6f6d0dbfecbc352);
            }

            RenderSystem.clear(256);
            local3_5_mb6f6d0dbfecbc352.pop();
         }

         if (this.minecraft.getOverlay() != null) {
            try {
               this.minecraft
                  .getOverlay()
                  .render(local10_16_mb6f6d0dbfecbc352, local5_7_mb6f6d0dbfecbc352, local6_8_mb6f6d0dbfecbc352, arg0_mb6f6d0dbfecbc352.getGameTimeDeltaTicks());
            } catch (Throwable local11_23_mb6f6d0dbfecbc352) {
               CrashReport local12_24_mb6f6d0dbfecbc352 = CrashReport.forThrowable(local11_23_mb6f6d0dbfecbc352, "Rendering overlay");
               CrashReportCategory local13_25_mb6f6d0dbfecbc352 = local12_24_mb6f6d0dbfecbc352.addCategory("Overlay render details");
               local13_25_mb6f6d0dbfecbc352.setDetail("Overlay name", () -> this.minecraft.getOverlay().getClass().getCanonicalName());
               throw new ReportedException(local12_24_mb6f6d0dbfecbc352);
            }
         } else if (local4_6_mb6f6d0dbfecbc352 && this.minecraft.screen != null) {
            try {
               sg.VanillaUiSkinRenderer.beginScreen(local10_16_mb6f6d0dbfecbc352, this.minecraft.screen);
               this.minecraft
                  .screen
                  .renderWithTooltip(
                     local10_16_mb6f6d0dbfecbc352, local5_7_mb6f6d0dbfecbc352, local6_8_mb6f6d0dbfecbc352, arg0_mb6f6d0dbfecbc352.getGameTimeDeltaTicks()
                  );
               sg.VanillaUiSkinRenderer.endScreen(local10_16_mb6f6d0dbfecbc352);
            } catch (Throwable local11_30_mb6f6d0dbfecbc352) {
               CrashReport local12_31_mb6f6d0dbfecbc352 = CrashReport.forThrowable(local11_30_mb6f6d0dbfecbc352, "Rendering screen");
               CrashReportCategory local13_32_mb6f6d0dbfecbc352 = local12_31_mb6f6d0dbfecbc352.addCategory("Screen render details");
               local13_32_mb6f6d0dbfecbc352.setDetail("Screen name", () -> this.minecraft.screen.getClass().getCanonicalName());
               local13_32_mb6f6d0dbfecbc352.setDetail(
                  "Mouse location",
                  () -> String.format(
                     Locale.ROOT,
                     "Scaled: (%d, %d). Absolute: (%f, %f)",
                     local5_7_mb6f6d0dbfecbc352,
                     local6_8_mb6f6d0dbfecbc352,
                     this.minecraft.mouseHandler.xpos(),
                     this.minecraft.mouseHandler.ypos()
                  )
               );
               local13_32_mb6f6d0dbfecbc352.setDetail(
                  "Screen size",
                  () -> String.format(
                     Locale.ROOT,
                     "Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %f",
                     this.minecraft.getWindow().getGuiScaledWidth(),
                     this.minecraft.getWindow().getGuiScaledHeight(),
                     this.minecraft.getWindow().getWidth(),
                     this.minecraft.getWindow().getHeight(),
                     this.minecraft.getWindow().getGuiScale()
                  )
               );
               throw new ReportedException(local12_31_mb6f6d0dbfecbc352);
            }

            try {
               if (this.minecraft.screen != null) {
                  this.minecraft.screen.handleDelayedNarration();
               }
            } catch (Throwable local11_36_mb6f6d0dbfecbc352) {
               CrashReport local12_37_mb6f6d0dbfecbc352 = CrashReport.forThrowable(local11_36_mb6f6d0dbfecbc352, "Narrating screen");
               CrashReportCategory local13_38_mb6f6d0dbfecbc352 = local12_37_mb6f6d0dbfecbc352.addCategory("Screen details");
               local13_38_mb6f6d0dbfecbc352.setDetail("Screen name", () -> this.minecraft.screen.getClass().getCanonicalName());
               throw new ReportedException(local12_37_mb6f6d0dbfecbc352);
            }
         }

         if (local4_6_mb6f6d0dbfecbc352 && arg1_mb6f6d0dbfecbc352 && this.minecraft.level != null) {
            this.minecraft.gui.renderSavingIndicator(local10_16_mb6f6d0dbfecbc352, arg0_mb6f6d0dbfecbc352);
         }

         if (local4_6_mb6f6d0dbfecbc352) {
            try (Zone local11_41_mb6f6d0dbfecbc352 = local3_5_mb6f6d0dbfecbc352.zone("toasts")) {
               this.minecraft.getToastManager().render(local10_16_mb6f6d0dbfecbc352);
            }
         }

         if (this.canRenderTop(local4_6_mb6f6d0dbfecbc352, arg1_mb6f6d0dbfecbc352)) {
            this.renderTop(local10_16_mb6f6d0dbfecbc352);
         }

         if (this.canRenderOverlay(local4_6_mb6f6d0dbfecbc352, arg1_mb6f6d0dbfecbc352)) {
            this.renderOverlay(local10_16_mb6f6d0dbfecbc352);
         }

         local10_16_mb6f6d0dbfecbc352.flush();
         sg.MenuSnapshotTransition.render(local10_16_mb6f6d0dbfecbc352);
         sg.MenuWorldTransitionRenderer.captureLoadingOverlay();
         sg.MenuWorldTransitionRenderer.renderLoadingTransition(local10_16_mb6f6d0dbfecbc352);
         local9_15_mb6f6d0dbfecbc352.popMatrix();
         this.resourcePool.endFrame();
      }

      sg.MenuWorldManager.restoreContext();
   }

   private boolean canRenderBack(boolean arg0_m6c5d9abb92a441fb, boolean arg1_m6c5d9abb92a441fb) {
      return arg0_m6c5d9abb92a441fb && arg1_m6c5d9abb92a441fb && this.minecraft.level != null && !this.minecraft.options.hideGui
         ? this.minecraft.screen != null && !(this.minecraft.screen instanceof ChatScreen)
         : false;
   }

   public void checkEntityPostEffect(@Nullable Entity arg0_m69052f14dca4579f) {
      this.postEffectId = null;
      if (arg0_m69052f14dca4579f instanceof Creeper) {
         this.setPostEffect(ResourceLocation.withDefaultNamespace("creeper"));
      } else if (arg0_m69052f14dca4579f instanceof Spider) {
         this.setPostEffect(ResourceLocation.withDefaultNamespace("spider"));
      } else if (arg0_m69052f14dca4579f instanceof EnderMan) {
         this.setPostEffect(ResourceLocation.withDefaultNamespace("invert"));
      }
   }

   public OverlayTexture overlayTexture() {
      return this.overlayTexture;
   }

   public void setRenderHand(boolean arg0_m54a2e523d6616ee6) {
      this.renderHand = arg0_m54a2e523d6616ee6;
   }

   private void setPostEffect(ResourceLocation arg0_m856edcf16a2d8a1e) {
      this.postEffectId = arg0_m856edcf16a2d8a1e;
      this.effectActive = true;
   }

   private void tryTakeScreenshotIfNeeded() {
      if (!this.hasWorldScreenshot && this.minecraft.isLocalServer()) {
         long local1_1_m7cb559e1400728de = Util.getMillis();
         if (local1_1_m7cb559e1400728de - this.lastScreenshotAttempt >= 1000L) {
            this.lastScreenshotAttempt = local1_1_m7cb559e1400728de;
            IntegratedServer local3_2_m7cb559e1400728de = this.minecraft.getSingleplayerServer();
            if (local3_2_m7cb559e1400728de != null && !local3_2_m7cb559e1400728de.isStopped()) {
               local3_2_m7cb559e1400728de.getWorldScreenshotFile().ifPresent(arg0_m747ae80bdacb11f2 -> {
                  if (Files.isRegularFile(arg0_m747ae80bdacb11f2)) {
                     this.hasWorldScreenshot = true;
                  } else {
                     this.takeAutoScreenshot(arg0_m747ae80bdacb11f2);
                  }
               });
            }
         }
      }
   }

   public static float getNightVisionScale(LivingEntity arg0_m13a475ca79a40d30, float arg1_m13a475ca79a40d30) {
      MobEffectInstance local2_1_m13a475ca79a40d30 = arg0_m13a475ca79a40d30.getEffect(MobEffects.NIGHT_VISION);
      return !local2_1_m13a475ca79a40d30.endsWithin(200)
         ? 1.0F
         : 0.7F + Mth.sin((local2_1_m13a475ca79a40d30.getDuration() - arg1_m13a475ca79a40d30) * (float) Math.PI * 0.2F) * 0.3F;
   }

   public void setPanoramicMode(boolean arg0_m451cf23bdf4bb135) {
      this.panoramicMode = arg0_m451cf23bdf4bb135;
   }

   private void renderItemInHand(
      Camera arg0_m2f111594e124450f,
      float arg1_m2f111594e124450f,
      Matrix4f arg2_m2f111594e124450f,
      boolean arg3_m2f111594e124450f,
      boolean arg4_m2f111594e124450f
   ) {
      if (!sg.FpvDroneController.isCameraOwner()) {
         if (!this.panoramicMode) {
            Matrix4f local6_2_m2f111594e124450f = this.getProjectionMatrix(this.getFov(arg0_m2f111594e124450f, arg1_m2f111594e124450f, false));
            if (arg3_m2f111594e124450f && sg.ShaderPackManager.shouldPreserveHandDepth()) {
               local6_2_m2f111594e124450f = new Matrix4f().scale(1.0F, 1.0F, sg.ShaderVideoSettings.handDepthMultiplier()).mul(local6_2_m2f111594e124450f);
            }

            RenderSystem.setProjectionMatrix(local6_2_m2f111594e124450f, ProjectionType.PERSPECTIVE);
            PoseStack local7_4_m2f111594e124450f = new PoseStack();
            local7_4_m2f111594e124450f.pushPose();
            local7_4_m2f111594e124450f.mulPose(arg2_m2f111594e124450f.invert(new Matrix4f()));
            Matrix4fStack local8_5_m2f111594e124450f = RenderSystem.getModelViewStack();
            local8_5_m2f111594e124450f.pushMatrix().mul(arg2_m2f111594e124450f);
            this.bobHurt(local7_4_m2f111594e124450f, arg1_m2f111594e124450f);
            if (this.minecraft.options.bobView().get()) {
               this.bobView(local7_4_m2f111594e124450f, arg1_m2f111594e124450f);
            }

            boolean local9_9_m2f111594e124450f = this.minecraft.getCameraEntity() instanceof LivingEntity
               && ((LivingEntity)this.minecraft.getCameraEntity()).isSleeping();
            if (arg3_m2f111594e124450f
               && this.minecraft.options.getCameraType().isFirstPerson()
               && !local9_9_m2f111594e124450f
               && !this.minecraft.options.hideGui
               && this.minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR) {
               this.lightTexture.turnOnLightLayer();
               MultiBufferSource.BufferSource local10_10_m2f111594e124450f = this.renderBuffers.bufferSource();
               boolean local11_11_m2f111594e124450f = sg.IceHandRenderCoordinator.isActive();
               if (local11_11_m2f111594e124450f) {
                  sg.IceHandRenderCoordinator.prepare();
               }

               boolean local12_15_m2f111594e124450f = !local11_11_m2f111594e124450f && sg.HandChamsCaptureBuffer.isActive();
               if (local12_15_m2f111594e124450f) {
                  sg.HandChamsCaptureBuffer.captureAndConfigure();
               }

               boolean local13_17_m2f111594e124450f = sg.HandTrailRenderer.isEnabled();
               if (local13_17_m2f111594e124450f) {
                  sg.HandTrailRenderer.captureBeforeHands();
               }

               boolean local14_19_m2f111594e124450f = sg.HandSilhouetteCapture.isCaptureEnabled();
               if (local14_19_m2f111594e124450f) {
                  sg.HandSilhouetteCapture.beginCapture();
               }

               this.itemInHandRenderer
                  .renderHandsWithItems(
                     arg1_m2f111594e124450f,
                     local7_4_m2f111594e124450f,
                     local11_11_m2f111594e124450f
                        ? sg.IceHandRenderCoordinator.wrap(local10_10_m2f111594e124450f)
                        : (local12_15_m2f111594e124450f ? sg.HandChamsCaptureBuffer.wrapBufferSource(local10_10_m2f111594e124450f) : local10_10_m2f111594e124450f),
                     this.minecraft.player,
                     this.minecraft.getEntityRenderDispatcher().getPackedLightCoords(this.minecraft.player, arg1_m2f111594e124450f)
                  );
               local10_10_m2f111594e124450f.endBatch();
               if (local14_19_m2f111594e124450f) {
                  sg.HandSilhouetteCapture.finishCapture();
               }

               if (local13_17_m2f111594e124450f) {
                  sg.HandTrailRenderer.renderAfterHands();
               }

               this.lightTexture.turnOffLightLayer();
            }

            local8_5_m2f111594e124450f.popMatrix();
            local7_4_m2f111594e124450f.popPose();
            if (arg4_m2f111594e124450f && this.minecraft.options.getCameraType().isFirstPerson() && !local9_9_m2f111594e124450f) {
               MultiBufferSource.BufferSource local10_27_m2f111594e124450f = this.renderBuffers.bufferSource();
               ScreenEffectRenderer.renderScreenEffect(this.minecraft, local7_4_m2f111594e124450f, local10_27_m2f111594e124450f);
               local10_27_m2f111594e124450f.endBatch();
            }
         }
      }
   }

   public GameRenderer(
      Minecraft arg0_mf504c2206f0a6c96, ItemInHandRenderer arg1_mf504c2206f0a6c96, ResourceManager arg2_mf504c2206f0a6c96, RenderBuffers arg3_mf504c2206f0a6c96
   ) {
      this.minecraft = arg0_mf504c2206f0a6c96;
      this.resourceManager = arg2_mf504c2206f0a6c96;
      this.itemInHandRenderer = arg1_mf504c2206f0a6c96;
      this.lightTexture = new LightTexture(this, arg0_mf504c2206f0a6c96);
      this.renderBuffers = arg3_mf504c2206f0a6c96;
   }

   private HitResult pick(Entity arg0_m5f8d6df1218b68ee, double arg1_m5f8d6df1218b68ee, double arg2_m5f8d6df1218b68ee, float arg3_m5f8d6df1218b68ee) {
      double local7_1_m5f8d6df1218b68ee = Math.max(arg1_m5f8d6df1218b68ee, arg2_m5f8d6df1218b68ee);
      double local9_2_m5f8d6df1218b68ee = Mth.square(local7_1_m5f8d6df1218b68ee);
      Vec3 local11_3_m5f8d6df1218b68ee = arg0_m5f8d6df1218b68ee.getEyePosition(arg3_m5f8d6df1218b68ee);
      HitResult local12_4_m5f8d6df1218b68ee = arg0_m5f8d6df1218b68ee.pick(local7_1_m5f8d6df1218b68ee, arg3_m5f8d6df1218b68ee, false);
      double local13_5_m5f8d6df1218b68ee = local12_4_m5f8d6df1218b68ee.getLocation().distanceToSqr(local11_3_m5f8d6df1218b68ee);
      if (local12_4_m5f8d6df1218b68ee.getType() != HitResult.Type.MISS) {
         local9_2_m5f8d6df1218b68ee = local13_5_m5f8d6df1218b68ee;
         local7_1_m5f8d6df1218b68ee = Math.sqrt(local13_5_m5f8d6df1218b68ee);
      }

      Vec3 local15_7_m5f8d6df1218b68ee = arg0_m5f8d6df1218b68ee.getViewVector(arg3_m5f8d6df1218b68ee);
      Vec3 local16_8_m5f8d6df1218b68ee = local11_3_m5f8d6df1218b68ee.add(
         local15_7_m5f8d6df1218b68ee.x * local7_1_m5f8d6df1218b68ee,
         local15_7_m5f8d6df1218b68ee.y * local7_1_m5f8d6df1218b68ee,
         local15_7_m5f8d6df1218b68ee.z * local7_1_m5f8d6df1218b68ee
      );
      float local17_9_m5f8d6df1218b68ee = 1.0F;
      AABB local18_10_m5f8d6df1218b68ee = arg0_m5f8d6df1218b68ee.getBoundingBox()
         .expandTowards(local15_7_m5f8d6df1218b68ee.scale(local7_1_m5f8d6df1218b68ee))
         .inflate(1.0, 1.0, 1.0);
      EntityHitResult local19_11_m5f8d6df1218b68ee = ProjectileUtil.getEntityHitResult(
         arg0_m5f8d6df1218b68ee,
         local11_3_m5f8d6df1218b68ee,
         local16_8_m5f8d6df1218b68ee,
         local18_10_m5f8d6df1218b68ee,
         arg0_m7826d81a38fbece5 -> EntitySelector.CAN_BE_PICKED.test(arg0_m7826d81a38fbece5) && arg0_m7826d81a38fbece5.canBeRaytracing(),
         local9_2_m5f8d6df1218b68ee
      );
      return local19_11_m5f8d6df1218b68ee != null
            && local19_11_m5f8d6df1218b68ee.getLocation().distanceToSqr(local11_3_m5f8d6df1218b68ee) < local13_5_m5f8d6df1218b68ee
         ? filterHitResult(local19_11_m5f8d6df1218b68ee, local11_3_m5f8d6df1218b68ee, arg2_m5f8d6df1218b68ee)
         : filterHitResult(local12_4_m5f8d6df1218b68ee, local11_3_m5f8d6df1218b68ee, arg1_m5f8d6df1218b68ee);
   }

   private void renderItemInHand(Camera arg0_m3c9b16b1a0d6acd8, float arg1_m3c9b16b1a0d6acd8, Matrix4f arg2_m3c9b16b1a0d6acd8) {
      this.renderItemInHand(arg0_m3c9b16b1a0d6acd8, arg1_m3c9b16b1a0d6acd8, arg2_m3c9b16b1a0d6acd8, true, true);
   }

   public void resetData() {
      this.itemActivationItem = null;
      this.minecraft.getMapTextureManager().resetData();
      this.mainCamera.reset();
      this.hasWorldScreenshot = false;
   }

   private boolean canRenderTop(boolean arg0_mc055d5629051f3f9, boolean arg1_mc055d5629051f3f9) {
      return arg0_mc055d5629051f3f9 && arg1_mc055d5629051f3f9 && this.minecraft.level != null && !this.minecraft.options.hideGui
         ? this.minecraft.screen == null || this.minecraft.screen instanceof ChatScreen
         : false;
   }

   public void setRenderBlockOutline(boolean arg0_m041aa3404547ffbd) {
      this.renderBlockOutline = arg0_m041aa3404547ffbd;
   }

   public void displayItemActivation(ItemStack arg0_m4d4802b20b2c0dd6) {
      this.itemActivationItem = arg0_m4d4802b20b2c0dd6;
      this.itemActivationTicks = 40;
      this.itemActivationOffX = this.random.nextFloat() * 2.0F - 1.0F;
      this.itemActivationOffY = this.random.nextFloat() * 2.0F - 1.0F;
   }

   @Override
   public void close() {
      this.lightTexture.close();
      this.overlayTexture.close();
      this.resourcePool.close();
   }
}
