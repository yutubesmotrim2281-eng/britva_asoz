package net.minecraft.client;

import britva.client.BritvaClient;
import britva.client.event.impl.MouseBindEvent;
import britva.client.event.impl.MouseButtonEvent;
import britva.client.event.impl.MouseMoveEvent;
import britva.client.event.impl.MouseScrollEvent;
import britva.client.event.impl.MouseTurnEvent;
import britva.client.module.impl.player.AutoBuy;
import britva.client.module.impl.utils.Bots;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Mth;
import net.minecraft.util.SmoothDouble;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector2i;
import org.lwjgl.glfw.GLFWDropCallback;
import org.slf4j.Logger;
import com.mojang.blaze3d.Blaze3D;
import sg.FpvDroneController;
import sg.GameInputPassthroughScreen;
import sg.HandPoseEditorRenderer;

@OnlyIn(Dist.CLIENT)
public class MouseHandler {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Minecraft minecraft;
   private boolean isLeftPressed;
   private boolean isMiddlePressed;
   private boolean isRightPressed;
   private double xpos;
   private double ypos;
   private int fakeRightMouse;
   private int activeButton = -1;
   private boolean ignoreFirstMove = true;
   private int clickDepth;
   private double mousePressedTime;
   private final SmoothDouble smoothTurnX = new SmoothDouble();
   private final SmoothDouble smoothTurnY = new SmoothDouble();
   private double accumulatedDX;
   private double accumulatedDY;
   private final ScrollWheelHandler scrollWheelHandler;
   private double lastHandleMovementTime = Double.MIN_VALUE;
   private boolean mouseGrabbed;

   private void grabMouse(boolean arg0_m154c782cf975397b) {
      if (this.minecraft.isWindowActive() && !this.mouseGrabbed) {
         if (!Minecraft.ON_OSX) {
            KeyMapping.setAll();
         }

         this.mouseGrabbed = true;
         if (!Bots.isOverlayVisible()) {
            this.xpos = this.minecraft.getWindow().getScreenWidth() / 2;
            this.ypos = this.minecraft.getWindow().getScreenHeight() / 2;
         }

         InputConstants.grabOrReleaseMouse(this.minecraft.getWindow().getWindow(), 212995, this.xpos, this.ypos);
         if (arg0_m154c782cf975397b) {
            this.minecraft.setScreen(null);
         }

         this.minecraft.missTime = 10000;
         this.ignoreFirstMove = true;
      }
   }

   public double xpos() {
      return this.xpos;
   }

   public boolean isMouseGrabbed() {
      return this.mouseGrabbed;
   }

   public double ypos() {
      return this.ypos;
   }

   public void setIgnoreFirstMove() {
      this.ignoreFirstMove = true;
   }

   public boolean isMiddlePressed() {
      return this.isMiddlePressed;
   }

   public void handleAccumulatedMovement() {
      double local1_1_m599c55d6adf0d2a7 = com.mojang.blaze3d.Blaze3D.getTime();
      double local3_2_m599c55d6adf0d2a7 = local1_1_m599c55d6adf0d2a7 - this.lastHandleMovementTime;
      this.lastHandleMovementTime = local1_1_m599c55d6adf0d2a7;
      if (this.minecraft.isWindowActive()) {
         Screen local5_3_m599c55d6adf0d2a7 = this.minecraft.screen;
         boolean local6_7_m599c55d6adf0d2a7 = this.accumulatedDX != 0.0 || this.accumulatedDY != 0.0;
         if (local6_7_m599c55d6adf0d2a7) {
            this.minecraft.getFramerateLimitTracker().onInputReceived();
         }

         boolean local7_9_m599c55d6adf0d2a7 = this.passGameInput();
         if (local5_3_m599c55d6adf0d2a7 != null && !local7_9_m599c55d6adf0d2a7 && this.minecraft.getOverlay() == null && local6_7_m599c55d6adf0d2a7) {
            double local8_10_m599c55d6adf0d2a7 = this.xpos * this.minecraft.getWindow().getGuiScaledWidth() / this.minecraft.getWindow().getScreenWidth();
            double local10_11_m599c55d6adf0d2a7 = this.ypos * this.minecraft.getWindow().getGuiScaledHeight() / this.minecraft.getWindow().getScreenHeight();

            try {
               local5_3_m599c55d6adf0d2a7.mouseMoved(local8_10_m599c55d6adf0d2a7, local10_11_m599c55d6adf0d2a7);
            } catch (Throwable local12_14_m599c55d6adf0d2a7) {
               CrashReport local13_15_m599c55d6adf0d2a7 = CrashReport.forThrowable(local12_14_m599c55d6adf0d2a7, "mouseMoved event handler");
               local5_3_m599c55d6adf0d2a7.fillCrashDetails(local13_15_m599c55d6adf0d2a7);
               CrashReportCategory local14_16_m599c55d6adf0d2a7 = local13_15_m599c55d6adf0d2a7.addCategory("Mouse");
               local14_16_m599c55d6adf0d2a7.setDetail("Scaled X", local8_10_m599c55d6adf0d2a7);
               local14_16_m599c55d6adf0d2a7.setDetail("Scaled Y", local10_11_m599c55d6adf0d2a7);
               throw new ReportedException(local13_15_m599c55d6adf0d2a7);
            }

            sg.HandPoseEditorRenderer.onMouseDragged(this.activeButton, this.accumulatedDX, this.accumulatedDY, this.xpos, this.ypos);
            if (this.activeButton != -1 && this.mousePressedTime > 0.0 && !sg.HandPoseEditorRenderer.isDragging()) {
               double local12_18_m599c55d6adf0d2a7 = this.accumulatedDX * this.minecraft.getWindow().getGuiScaledWidth() / this.minecraft.getWindow().getScreenWidth();
               double local14_19_m599c55d6adf0d2a7 = this.accumulatedDY * this.minecraft.getWindow().getGuiScaledHeight() / this.minecraft.getWindow().getScreenHeight();

               try {
                  local5_3_m599c55d6adf0d2a7.mouseDragged(
                     local8_10_m599c55d6adf0d2a7, local10_11_m599c55d6adf0d2a7, this.activeButton, local12_18_m599c55d6adf0d2a7, local14_19_m599c55d6adf0d2a7
                  );
               } catch (Throwable local16_22_m599c55d6adf0d2a7) {
                  CrashReport local17_23_m599c55d6adf0d2a7 = CrashReport.forThrowable(local16_22_m599c55d6adf0d2a7, "mouseDragged event handler");
                  local5_3_m599c55d6adf0d2a7.fillCrashDetails(local17_23_m599c55d6adf0d2a7);
                  CrashReportCategory local18_24_m599c55d6adf0d2a7 = local17_23_m599c55d6adf0d2a7.addCategory("Mouse");
                  local18_24_m599c55d6adf0d2a7.setDetail("Scaled X", local8_10_m599c55d6adf0d2a7);
                  local18_24_m599c55d6adf0d2a7.setDetail("Scaled Y", local10_11_m599c55d6adf0d2a7);
                  throw new ReportedException(local17_23_m599c55d6adf0d2a7);
               }
            }

            local5_3_m599c55d6adf0d2a7.afterMouseMove();
         }

         if (this.isMouseGrabbed() && this.minecraft.player != null) {
            this.turnPlayer(local3_2_m599c55d6adf0d2a7);
         }
      }

      this.accumulatedDX = 0.0;
      this.accumulatedDY = 0.0;
   }

   public void setup(long arg0_m618f5d1e715036d5) {
      InputConstants.setupMouseCallbacks(
         arg0_m618f5d1e715036d5,
         (arg0_m8785c7ed9fd995ee, arg1_m8785c7ed9fd995ee, arg2_m8785c7ed9fd995ee) -> this.minecraft
            .execute(() -> this.onMove(arg0_m8785c7ed9fd995ee, arg1_m8785c7ed9fd995ee, arg2_m8785c7ed9fd995ee)),
         (arg0_m0bb213980512c025, arg1_m0bb213980512c025, arg2_m0bb213980512c025, arg3_m0bb213980512c025) -> this.minecraft
            .execute(() -> this.onPress(arg0_m0bb213980512c025, arg1_m0bb213980512c025, arg2_m0bb213980512c025, arg3_m0bb213980512c025)),
         (arg0_mf6024df5c828f6ba, arg1_mf6024df5c828f6ba, arg2_mf6024df5c828f6ba) -> this.minecraft
            .execute(() -> this.onScroll(arg0_mf6024df5c828f6ba, arg1_mf6024df5c828f6ba, arg2_mf6024df5c828f6ba)),
         (arg0_mb6b66007329518b7, arg1_mb6b66007329518b7, arg2_mb6b66007329518b7) -> {
            List<Path> local6_1_mb6b66007329518b7 = new ArrayList<>(arg1_mb6b66007329518b7);
            int local7_2_mb6b66007329518b7 = 0;

            for (int local8_3_mb6b66007329518b7 = 0; local8_3_mb6b66007329518b7 < arg1_mb6b66007329518b7; local8_3_mb6b66007329518b7++) {
               String local9_4_mb6b66007329518b7 = GLFWDropCallback.getName(arg2_mb6b66007329518b7, local8_3_mb6b66007329518b7);

               try {
                  local6_1_mb6b66007329518b7.add(Paths.get(local9_4_mb6b66007329518b7));
               } catch (InvalidPathException local10_7_mb6b66007329518b7) {
                  local7_2_mb6b66007329518b7++;
                  LOGGER.error("Failed to parse path '{}'", local9_4_mb6b66007329518b7, local10_7_mb6b66007329518b7);
               }
            }

            if (!local6_1_mb6b66007329518b7.isEmpty()) {
               int local8_10_mb6b66007329518b7 = local7_2_mb6b66007329518b7;
               this.minecraft.execute(() -> this.onDrop(arg0_mb6b66007329518b7, local6_1_mb6b66007329518b7, local8_10_mb6b66007329518b7));
            }
         }
      );
   }

   private boolean passGameInput() {
      return this.minecraft.screen instanceof sg.GameInputPassthroughScreen local1_1_mce369a6add1f6ef4 && local1_1_mce369a6add1f6ef4.passesGameInput()
         || AutoBuy.isSuppressedContainerScreen(this.minecraft.screen);
   }

   private void onPress(long arg0_m4ff2346a2328ac93, int arg1_m4ff2346a2328ac93, int arg2_m4ff2346a2328ac93, int arg3_m4ff2346a2328ac93) {
      if (arg0_m4ff2346a2328ac93 == this.minecraft.getWindow().getWindow()) {
         if (arg2_m4ff2346a2328ac93 == 1 && sg.HandPoseEditorRenderer.onMouseClicked(arg1_m4ff2346a2328ac93, this.xpos, this.ypos)) {
            return;
         }

         if (arg2_m4ff2346a2328ac93 == 0) {
            sg.HandPoseEditorRenderer.cancelDrag();
         }

         if (arg2_m4ff2346a2328ac93 == 1) {
            sg.HandPoseEditorRenderer.onMousePressed(arg1_m4ff2346a2328ac93, this.xpos, this.ypos);
         }

         MouseButtonEvent local6_4_m4ff2346a2328ac93 = new MouseButtonEvent(arg1_m4ff2346a2328ac93, arg2_m4ff2346a2328ac93, this.xpos, this.ypos);
         BritvaClient.getInstance().getEventBus().post(local6_4_m4ff2346a2328ac93);
         if (local6_4_m4ff2346a2328ac93.isCancelled()) {
            local6_4_m4ff2346a2328ac93.setCancelled(false);
            return;
         }

         this.minecraft.getFramerateLimitTracker().onInputReceived();
         if (this.minecraft.screen != null) {
            this.minecraft.setLastInputType(InputType.MOUSE);
         }

         boolean local7_9_m4ff2346a2328ac93 = arg2_m4ff2346a2328ac93 == 1;
         if (Minecraft.ON_OSX && arg1_m4ff2346a2328ac93 == 0) {
            if (local7_9_m4ff2346a2328ac93) {
               if ((arg3_m4ff2346a2328ac93 & 2) == 2) {
                  arg1_m4ff2346a2328ac93 = 1;
                  this.fakeRightMouse++;
               }
            } else if (this.fakeRightMouse > 0) {
               arg1_m4ff2346a2328ac93 = 1;
               this.fakeRightMouse--;
            }
         }

         int local8_12_m4ff2346a2328ac93 = arg1_m4ff2346a2328ac93;
         if (local7_9_m4ff2346a2328ac93) {
            if (this.minecraft.options.touchscreen().get() && this.clickDepth++ > 0) {
               return;
            }

            this.activeButton = arg1_m4ff2346a2328ac93;
            this.mousePressedTime = com.mojang.blaze3d.Blaze3D.getTime();
         } else if (this.activeButton != -1) {
            if (this.minecraft.options.touchscreen().get() && --this.clickDepth > 0) {
               return;
            }

            this.activeButton = -1;
         }

         boolean local9_17_m4ff2346a2328ac93 = this.passGameInput();
         if (this.minecraft.getOverlay() == null) {
            if (this.minecraft.screen != null && !local9_17_m4ff2346a2328ac93) {
               double local10_21_m4ff2346a2328ac93 = this.xpos * this.minecraft.getWindow().getGuiScaledWidth() / this.minecraft.getWindow().getScreenWidth();
               double local12_22_m4ff2346a2328ac93 = this.ypos * this.minecraft.getWindow().getGuiScaledHeight() / this.minecraft.getWindow().getScreenHeight();
               Screen local14_23_m4ff2346a2328ac93 = this.minecraft.screen;
               if (local7_9_m4ff2346a2328ac93) {
                  local14_23_m4ff2346a2328ac93.afterMouseAction();

                  try {
                     if (local14_23_m4ff2346a2328ac93.mouseClicked(local10_21_m4ff2346a2328ac93, local12_22_m4ff2346a2328ac93, local8_12_m4ff2346a2328ac93)) {
                        return;
                     }
                  } catch (Throwable local15_28_m4ff2346a2328ac93) {
                     CrashReport local16_29_m4ff2346a2328ac93 = CrashReport.forThrowable(local15_28_m4ff2346a2328ac93, "mouseClicked event handler");
                     local14_23_m4ff2346a2328ac93.fillCrashDetails(local16_29_m4ff2346a2328ac93);
                     CrashReportCategory local17_30_m4ff2346a2328ac93 = local16_29_m4ff2346a2328ac93.addCategory("Mouse");
                     local17_30_m4ff2346a2328ac93.setDetail("Scaled X", local10_21_m4ff2346a2328ac93);
                     local17_30_m4ff2346a2328ac93.setDetail("Scaled Y", local12_22_m4ff2346a2328ac93);
                     local17_30_m4ff2346a2328ac93.setDetail("Button", arg1_m4ff2346a2328ac93);
                     throw new ReportedException(local16_29_m4ff2346a2328ac93);
                  }
               } else {
                  try {
                     if (local14_23_m4ff2346a2328ac93.mouseReleased(local10_21_m4ff2346a2328ac93, local12_22_m4ff2346a2328ac93, local8_12_m4ff2346a2328ac93)) {
                        return;
                     }
                  } catch (Throwable local15_35_m4ff2346a2328ac93) {
                     CrashReport local16_36_m4ff2346a2328ac93 = CrashReport.forThrowable(local15_35_m4ff2346a2328ac93, "mouseReleased event handler");
                     local14_23_m4ff2346a2328ac93.fillCrashDetails(local16_36_m4ff2346a2328ac93);
                     CrashReportCategory local17_37_m4ff2346a2328ac93 = local16_36_m4ff2346a2328ac93.addCategory("Mouse");
                     local17_37_m4ff2346a2328ac93.setDetail("Scaled X", local10_21_m4ff2346a2328ac93);
                     local17_37_m4ff2346a2328ac93.setDetail("Scaled Y", local12_22_m4ff2346a2328ac93);
                     local17_37_m4ff2346a2328ac93.setDetail("Button", arg1_m4ff2346a2328ac93);
                     throw new ReportedException(local16_36_m4ff2346a2328ac93);
                  }
               }
            } else if (!this.mouseGrabbed && local7_9_m4ff2346a2328ac93) {
               if (local9_17_m4ff2346a2328ac93) {
                  this.grabMouseForScreen();
               } else {
                  this.grabMouse();
               }
            }
         }

         if ((this.minecraft.screen == null || local9_17_m4ff2346a2328ac93) && this.minecraft.getOverlay() == null) {
            if (arg1_m4ff2346a2328ac93 == 0) {
               this.isLeftPressed = local7_9_m4ff2346a2328ac93;
            } else if (arg1_m4ff2346a2328ac93 == 2) {
               this.isMiddlePressed = local7_9_m4ff2346a2328ac93;
            } else if (arg1_m4ff2346a2328ac93 == 1) {
               this.isRightPressed = local7_9_m4ff2346a2328ac93;
            }

            KeyMapping.set(InputConstants.Type.MOUSE.getOrCreate(arg1_m4ff2346a2328ac93), local7_9_m4ff2346a2328ac93);
            int local10_43_m4ff2346a2328ac93 = -100 + local8_12_m4ff2346a2328ac93;
            if (local10_43_m4ff2346a2328ac93 != -98 && local10_43_m4ff2346a2328ac93 != -99 && local10_43_m4ff2346a2328ac93 != -100) {
               BritvaClient.getInstance().getEventBus().post(new MouseBindEvent(local10_43_m4ff2346a2328ac93, local7_9_m4ff2346a2328ac93 ? 1 : 0));
            }

            if (local7_9_m4ff2346a2328ac93) {
               if (this.minecraft.player.isSpectator() && arg1_m4ff2346a2328ac93 == 2) {
                  this.minecraft.gui.getSpectatorGui().onMouseMiddleClick();
               } else {
                  KeyMapping.click(InputConstants.Type.MOUSE.getOrCreate(arg1_m4ff2346a2328ac93));
               }
            }
         }
      }
   }

   private void onDrop(long arg0_m0cbfdc7a7571c41b, List<Path> arg1_m0cbfdc7a7571c41b, int arg2_m0cbfdc7a7571c41b) {
      this.minecraft.getFramerateLimitTracker().onInputReceived();
      if (this.minecraft.screen != null) {
         this.minecraft.screen.onFilesDrop(arg1_m0cbfdc7a7571c41b);
      }

      if (arg2_m0cbfdc7a7571c41b > 0) {
         SystemToast.onFileDropFailure(this.minecraft, arg2_m0cbfdc7a7571c41b);
      }
   }

   public boolean isRightPressed() {
      return this.isRightPressed;
   }

   public MouseHandler(Minecraft arg0_mf6bd189fac4d416c) {
      this.minecraft = arg0_mf6bd189fac4d416c;
      this.scrollWheelHandler = new ScrollWheelHandler();
   }

   private void onMove(long arg0_ma70f13a319886e92, double arg1_ma70f13a319886e92, double arg2_ma70f13a319886e92) {
      if (arg0_ma70f13a319886e92 == Minecraft.getInstance().getWindow().getWindow()) {
         if (this.ignoreFirstMove) {
            this.xpos = arg1_ma70f13a319886e92;
            this.ypos = arg2_ma70f13a319886e92;
            this.ignoreFirstMove = false;
         } else {
            if (this.minecraft.isWindowActive()) {
               this.accumulatedDX = this.accumulatedDX + (arg1_ma70f13a319886e92 - this.xpos);
               this.accumulatedDY = this.accumulatedDY + (arg2_ma70f13a319886e92 - this.ypos);
            }

            this.xpos = arg1_ma70f13a319886e92;
            this.ypos = arg2_ma70f13a319886e92;
         }

         BritvaClient.getInstance().getEventBus().post(new MouseMoveEvent(arg1_ma70f13a319886e92, arg2_ma70f13a319886e92));
      }
   }

   public void grabMouseForScreen() {
      this.grabMouse(false);
   }

   public void releaseMouse() {
      if (this.mouseGrabbed) {
         this.mouseGrabbed = false;
         if (!Bots.isOverlayVisible()) {
            this.xpos = this.minecraft.getWindow().getScreenWidth() / 2;
            this.ypos = this.minecraft.getWindow().getScreenHeight() / 2;
         }

         InputConstants.grabOrReleaseMouse(this.minecraft.getWindow().getWindow(), 212993, this.xpos, this.ypos);
      }
   }

   public boolean isLeftPressed() {
      return this.isLeftPressed;
   }

   private void turnPlayer(double arg0_mec35c3e7b72ad323) {
      if (sg.FpvDroneController.isInputOwner()) {
         double local3_1_mec35c3e7b72ad323 = this.accumulatedDX;
         double local5_2_mec35c3e7b72ad323 = this.accumulatedDY;
         this.accumulatedDX = 0.0;
         this.accumulatedDY = 0.0;
         if (this.minecraft.screen == null && (local3_1_mec35c3e7b72ad323 != 0.0 || local5_2_mec35c3e7b72ad323 != 0.0)) {
            sg.FpvDroneController.addMouseInput(local3_1_mec35c3e7b72ad323, local5_2_mec35c3e7b72ad323);
         }
      } else {
         double local3_6_mec35c3e7b72ad323 = this.minecraft.options.sensitivity().get() * 0.6F + 0.2F;
         double local5_7_mec35c3e7b72ad323 = local3_6_mec35c3e7b72ad323 * local3_6_mec35c3e7b72ad323 * local3_6_mec35c3e7b72ad323;
         double local7_8_mec35c3e7b72ad323 = local5_7_mec35c3e7b72ad323 * 8.0;
         double local9_11_mec35c3e7b72ad323;
         double local11_12_mec35c3e7b72ad323;
         if (this.minecraft.options.smoothCamera) {
            double local13_9_mec35c3e7b72ad323 = this.smoothTurnX
               .getNewDeltaValue(this.accumulatedDX * local7_8_mec35c3e7b72ad323, arg0_mec35c3e7b72ad323 * local7_8_mec35c3e7b72ad323);
            double local15_10_mec35c3e7b72ad323 = this.smoothTurnY
               .getNewDeltaValue(this.accumulatedDY * local7_8_mec35c3e7b72ad323, arg0_mec35c3e7b72ad323 * local7_8_mec35c3e7b72ad323);
            local9_11_mec35c3e7b72ad323 = local13_9_mec35c3e7b72ad323;
            local11_12_mec35c3e7b72ad323 = local15_10_mec35c3e7b72ad323;
         } else if (this.minecraft.options.getCameraType().isFirstPerson() && this.minecraft.player.isScoping()) {
            this.smoothTurnX.reset();
            this.smoothTurnY.reset();
            local9_11_mec35c3e7b72ad323 = this.accumulatedDX * local5_7_mec35c3e7b72ad323;
            local11_12_mec35c3e7b72ad323 = this.accumulatedDY * local5_7_mec35c3e7b72ad323;
         } else {
            this.smoothTurnX.reset();
            this.smoothTurnY.reset();
            local9_11_mec35c3e7b72ad323 = this.accumulatedDX * local7_8_mec35c3e7b72ad323;
            local11_12_mec35c3e7b72ad323 = this.accumulatedDY * local7_8_mec35c3e7b72ad323;
         }

         int local13_19_mec35c3e7b72ad323 = 1;
         if (this.minecraft.options.invertYMouse().get()) {
            local13_19_mec35c3e7b72ad323 = -1;
         }

         this.minecraft.getTutorial().onMouse(local9_11_mec35c3e7b72ad323, local11_12_mec35c3e7b72ad323);
         if (this.minecraft.player != null) {
            MouseTurnEvent local14_21_mec35c3e7b72ad323 = new MouseTurnEvent(
               local9_11_mec35c3e7b72ad323, local11_12_mec35c3e7b72ad323 * local13_19_mec35c3e7b72ad323
            );
            BritvaClient.getInstance().getEventBus().post(local14_21_mec35c3e7b72ad323);
            if (!local14_21_mec35c3e7b72ad323.isCancelled()) {
               this.minecraft.player.turn(local9_11_mec35c3e7b72ad323, local11_12_mec35c3e7b72ad323 * local13_19_mec35c3e7b72ad323);
            }
         }
      }
   }

   public void grabMouse() {
      this.grabMouse(true);
   }

   public void cursorEntered() {
      this.ignoreFirstMove = true;
   }

   private void onScroll(long arg0_md8112323f59fb49d, double arg1_md8112323f59fb49d, double arg2_md8112323f59fb49d) {
      if (arg0_md8112323f59fb49d == Minecraft.getInstance().getWindow().getWindow()) {
         this.minecraft.getFramerateLimitTracker().onInputReceived();
         boolean local7_1_md8112323f59fb49d = this.minecraft.options.discreteMouseScroll().get();
         double local8_2_md8112323f59fb49d = this.minecraft.options.mouseWheelSensitivity().get();
         double local10_5_md8112323f59fb49d = (local7_1_md8112323f59fb49d ? Math.signum(arg1_md8112323f59fb49d) : arg1_md8112323f59fb49d)
            * local8_2_md8112323f59fb49d;
         double local12_8_md8112323f59fb49d = (local7_1_md8112323f59fb49d ? Math.signum(arg2_md8112323f59fb49d) : arg2_md8112323f59fb49d)
            * local8_2_md8112323f59fb49d;
         if (sg.HandPoseEditorRenderer.onMouseScrolled(local12_8_md8112323f59fb49d, this.xpos, this.ypos)) {
            return;
         }

         MouseScrollEvent local14_10_md8112323f59fb49d = MouseScrollEvent.getInstance();
         local14_10_md8112323f59fb49d.setScroll(local12_8_md8112323f59fb49d, local10_5_md8112323f59fb49d, local12_8_md8112323f59fb49d);
         BritvaClient.getInstance().getEventBus().post(local14_10_md8112323f59fb49d);
         if (local14_10_md8112323f59fb49d.isCancelled()) {
            local14_10_md8112323f59fb49d.setCancelled(false);
            return;
         }

         if (this.minecraft.getOverlay() == null) {
            if (this.minecraft.screen != null && !this.passGameInput()) {
               double local15_12_md8112323f59fb49d = this.xpos * this.minecraft.getWindow().getGuiScaledWidth() / this.minecraft.getWindow().getScreenWidth();
               double local17_13_md8112323f59fb49d = this.ypos * this.minecraft.getWindow().getGuiScaledHeight() / this.minecraft.getWindow().getScreenHeight();
               this.minecraft
                  .screen
                  .mouseScrolled(local15_12_md8112323f59fb49d, local17_13_md8112323f59fb49d, local10_5_md8112323f59fb49d, local12_8_md8112323f59fb49d);
               this.minecraft.screen.afterMouseAction();
            } else if (this.minecraft.player != null) {
               Vector2i local15_16_md8112323f59fb49d = this.scrollWheelHandler.onMouseScroll(local10_5_md8112323f59fb49d, local12_8_md8112323f59fb49d);
               if (local15_16_md8112323f59fb49d.x == 0 && local15_16_md8112323f59fb49d.y == 0) {
                  return;
               }

               int local16_20_md8112323f59fb49d = local15_16_md8112323f59fb49d.y == 0 ? -local15_16_md8112323f59fb49d.x : local15_16_md8112323f59fb49d.y;
               if (this.minecraft.player.isSpectator()) {
                  if (this.minecraft.gui.getSpectatorGui().isMenuActive()) {
                     this.minecraft.gui.getSpectatorGui().onMouseScrolled(-local16_20_md8112323f59fb49d);
                  } else {
                     float local17_22_md8112323f59fb49d = Mth.clamp(
                        this.minecraft.player.getAbilities().getFlyingSpeed() + local15_16_md8112323f59fb49d.y * 0.005F, 0.0F, 0.2F
                     );
                     this.minecraft.player.getAbilities().setFlyingSpeed(local17_22_md8112323f59fb49d);
                  }
               } else {
                  Inventory local17_25_md8112323f59fb49d = this.minecraft.player.getInventory();
                  local17_25_md8112323f59fb49d.setSelectedHotbarSlot(
                     ScrollWheelHandler.getNextScrollWheelSelection(
                        local16_20_md8112323f59fb49d, local17_25_md8112323f59fb49d.selected, Inventory.getSelectionSize()
                     )
                  );
               }
            }
         }
      }
   }
}
