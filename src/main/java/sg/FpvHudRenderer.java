package sg;

import britva.client.render.ColorUtils;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;

public final class FpvHudRenderer {
   private static final String ф = "fpv/static.png";
   private static final String ы = "fpv/vignette.png";
   private static final int Л = -8585366;
   private static final int intValue = -1870856342;
   private static final int м = -48060;
   private static final int Ш = -1;
   private static final Random staticRandom = new Random();
   private static final Animation ordinaryHudVisibility = new Animation(Easing.CUBIC_OUT, sg.FpvHudRenderer.HUD_VISIBILITY_DURATION_MILLIS);
   private static final float EXPLOSION_FLASH_ALPHA = 255.0F;
   private static final float EXPLOSION_STATIC_DURATION_TICKS = 5.0F;
   private static final float EXPLOSION_STATIC_OPACITY = 0.85F;
   private static final float EXPLOSION_STATIC_FADE_TICKS = 5.0F;
   private static final String VIGNETTE_TEXTURE = "fpv/vignette.png";
   private static final float SIGNAL_STATIC_THRESHOLD = 0.02F;
   private static final float SIGNAL_STATIC_OPACITY = 0.8F;
   private static final int FAILSAFE_FRAME_COLOR = -48060;
   private static final int NORMAL_FRAME_COLOR = -1870856342;
   private static final String LAUNCH_TEXT = "FPV LINK ... OK";
   private static final int LAUNCH_TEXT_COLOR = -8585366;
   private static final String CRASH_TEXT = "CRASH - возврат камеры...";
   private static final int CRASH_TEXT_COLOR = -48060;
   private static final float CRASH_STATIC_OPACITY = 0.35F;
   private static final int CROSSHAIR_CENTER_COLOR = -8585366;
   private static final int CROSSHAIR_LEFT_COLOR = -8585366;
   private static final int CROSSHAIR_RIGHT_COLOR = -8585366;
   private static final int CROSSHAIR_TOP_COLOR = -8585366;
   private static final int CROSSHAIR_BOTTOM_COLOR = -8585366;
   private static final double TELEMETRY_SCREEN_FRACTION = 0.32;
   private static final double TICKS_PER_SECOND = 20.0;
   private static final double METERS_PER_SECOND_TO_KMH = 3.6;
   private static final float TURBO_VISIBILITY_THRESHOLD = 0.03F;
   private static final double TURBO_SPEED_SCALE = 72.0;
   private static final double NORMAL_SPEED_BAR_MAXIMUM = 1.6;
   private static final int NORMAL_SPEED_COLOR = -8585366;
   private static final String SPEED_FORMAT = "%3d км/ч";
   private static final float TURBO_FULL_THRESHOLD = 0.97F;
   private static final String TURBO_TEXT = "TURBO";
   private static final String ALTITUDE_FORMAT = "ALT %d";
   private static final int ALTITUDE_COLOR = -8585366;
   private static final double GROUND_DISTANCE_LIMIT = 24.0;
   private static final String GROUND_DISTANCE_FORMAT = "AGL %.1f";
   private static final int GROUND_DISTANCE_COLOR = -1870856342;
   private static final String FLIGHT_TIME_FORMAT = "%02d:%02d";
   private static final String THROTTLE_LABEL = "THR";
   private static final int THROTTLE_LABEL_COLOR = -1870856342;
   private static final int THROTTLE_BAR_COLOR = -8585366;
   private static final float TRICK_FULL_ROTATION = 360.0F;
   private static final String RIGHT_ROLL_TEXT = "БОЧКА >";
   private static final String LEFT_ROLL_TEXT = "< БОЧКА";
   private static final String FORWARD_FLIP_TEXT = "САЛЬТО ВПЕРЁД";
   private static final String BACKWARD_FLIP_TEXT = "САЛЬТО НАЗАД";
   private static final String ARMED_BLINK_TEXT = "!! ARMED !!";
   private static final int ARMED_BLINK_COLOR = -48060;
   private static final String ARMED_HINT = "БЧ ВЗВЕДЕНА - удар = подрыв";
   private static final int ARMED_HINT_COLOR = -1593874842;
   private static final String SAFE_HINT = "SAFE - [G] взвести";
   private static final int SAFE_HINT_COLOR = -1870856342;
   private static final String SIGNAL_LABEL = "RSSI";
   private static final int SIGNAL_LABEL_COLOR = -1870856342;
   private static final String BATTERY_LABEL = "BAT";
   private static final float LOW_BATTERY_LABEL_THRESHOLD = 0.2F;
   private static final int LOW_BATTERY_LABEL_COLOR = -48060;
   private static final int NORMAL_BATTERY_LABEL_COLOR = -1870856342;
   private static final float LOW_BATTERY_BAR_THRESHOLD = 0.2F;
   private static final int LOW_BATTERY_BAR_COLOR = -48060;
   private static final int NORMAL_BATTERY_BAR_COLOR = -8585366;
   private static final String DISTANCE_FORMAT = "<- %d м";
   private static final float LOW_SIGNAL_DISTANCE_THRESHOLD = 0.4F;
   private static final int LOW_SIGNAL_DISTANCE_COLOR = -48060;
   private static final int NORMAL_DISTANCE_COLOR = -1870856342;
   private static final String SIGNAL_LOSS_TEXT = "!! ПОТЕРЯ СИГНАЛА !!";
   private static final int SIGNAL_LOSS_COLOR = -48060;
   private static final float HORIZON_FADE_START_DEGREES = 20.0F;
   private static final float HORIZON_FADE_END_DEGREES = 50.0F;
   private static final float HORIZON_VISIBILITY_THRESHOLD = 0.05F;
   private static final float HORIZON_PRIMARY_ALPHA = 230.0F;
   private static final float HORIZON_SECONDARY_ALPHA = 130.0F;
   private static final float HORIZON_PIXELS_PER_DEGREE = 2.4F;
   private static final int HORIZONTAL_BAR_BACKGROUND = 1610612736;
   private static final int VERTICAL_BAR_BACKGROUND = 1610612736;
   private static final float SIGNAL_BAR_COUNT = 5.0F;
   private static final int ACTIVE_SIGNAL_BAR_COLOR = -8585366;
   private static final int INACTIVE_SIGNAL_BAR_COLOR = 1358954495;
   private static final String HEADING_SOUTH = "S";
   private static final String HEADING_SOUTHWEST = "SW";
   private static final String HEADING_WEST = "W";
   private static final String HEADING_NORTHWEST = "NW";
   private static final String HEADING_NORTH = "N";
   private static final String HEADING_NORTHEAST = "NE";
   private static final String HEADING_EAST = "E";
   private static final String HEADING_SOUTHEAST = "SE";
   private static final float HEADING_WRAP_MODULUS = 360.0F;
   private static final float HEADING_WRAP_OFFSET = 360.0F;
   private static final float HEADING_WRAP_RANGE = 360.0F;
   private static final float TICK_HEADING_MODULUS = 360.0F;
   private static final float TICK_HEADING_OFFSET = 360.0F;
   private static final float TICK_HEADING_RANGE = 360.0F;
   private static final float HEADING_LABEL_INTERVAL = 45.0F;
   private static final float HEADING_LABEL_TOLERANCE = 7.5F;
   private static final float HEADING_LABEL_INDEX_INTERVAL = 45.0F;
   private static final int HEADING_LABEL_COLOR = -1870856342;
   private static final int HEADING_TICK_COLOR = -1870856342;
   private static final int RECORDING_DOT_COLOR = -48060;
   private static final String RECORDING_LABEL = "REC";
   private static final float STATIC_VISIBILITY_THRESHOLD = 0.01F;
   private static final float STATIC_ALPHA_SCALE = 255.0F;
   private static final String STATIC_TEXTURE = "fpv/static.png";
   private static final float STATIC_SCANLINE_THRESHOLD = 0.3F;
   private static final float STATIC_SCANLINE_ALPHA = 0.5F;
   private static final long HUD_VISIBILITY_DURATION_MILLIS = 320L;

   private static void drawSignalBars(GuiGraphics graphics, int x, int y, float signal) {
      for (int bar = 0; bar < 5; bar++) {
         int barHeight = 3 + bar * 2;
         int barColor = signal > bar / SIGNAL_BAR_COUNT ? ACTIVE_SIGNAL_BAR_COLOR : INACTIVE_SIGNAL_BAR_COLOR;
         graphics.fill(
            x + bar * 5,
            y + 10 - barHeight,
            x + bar * 5 + 3,
            y + 10,
            barColor
         );
      }
   }

   public static float ordinaryHudAlpha() {
      float visibility = updateOrdinaryHudVisibility();
      return sg.FpvDroneSettings.get().fadeVanillaHud ? visibility : 1.0F;
   }

   private static void drawStatic(GuiGraphics graphics, int width, int height, float opacity) {
      if (!(opacity <= STATIC_VISIBILITY_THRESHOLD)) {
         int alpha = (int)(sg.AnimationMath.clampUnit(opacity) * STATIC_ALPHA_SCALE);

         for (int tileX = 0; tileX < width; tileX += 128) {
            for (int tileY = 0; tileY < height; tileY += 128) {
               sg.ShaderGuiDrawing.Texture.draw(
                  STATIC_TEXTURE,
                  tileX,
                  tileY,
                  Math.min(128, width - tileX),
                  Math.min(128, height - tileY),
                  ColorUtils.argb(255, 255, 255, alpha)
               );
            }
         }

         if (opacity > STATIC_SCANLINE_THRESHOLD) {
            int scanlineY = staticRandom.nextInt(Math.max(1, height - 4));
            graphics.fill(
               0,
               scanlineY,
               width,
               scanlineY + 2,
               ARGB.color((int)(alpha * STATIC_SCANLINE_ALPHA), 255, 255, 255)
            );
         }
      }
   }

   private static void drawHorizon(
      GuiGraphics graphics,
      sg.FpvDroneState drone,
      float partialTick,
      int centerX,
      int centerY
   ) {
      float trickAngle = Math.max(
         Math.abs(sg.AnimationMath.wrapDegrees(drone.interpolatedTrickRoll(partialTick))),
         Math.abs(sg.AnimationMath.wrapDegrees(drone.interpolatedTrickPitch(partialTick)))
      );
      float visibility = 1.0F - sg.AnimationMath.smoothstep(HORIZON_FADE_START_DEGREES, HORIZON_FADE_END_DEGREES, trickAngle);
      if (!(visibility <= HORIZON_VISIBILITY_THRESHOLD)) {
         float roll = sg.FpvDroneCameraController.roll();
         float pitch = drone.interpolatedPitch(partialTick);
         int primaryColor = ARGB.color((int)(HORIZON_PRIMARY_ALPHA * visibility), 124, 255, 106);
         int secondaryColor = ARGB.color((int)(HORIZON_SECONDARY_ALPHA * visibility), 124, 255, 106);
         float pixelsPerDegree = HORIZON_PIXELS_PER_DEGREE;
         PoseStack pose = graphics.pose();
         pose.pushPose();
         pose.translate(centerX, centerY, 0.0F);
         pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-roll));
         pose.translate(0.0F, -pitch * pixelsPerDegree, 0.0F);
         graphics.fill(-78, -1, -16, 1, primaryColor);
         graphics.fill(16, -1, 78, 1, primaryColor);
         graphics.fill(-78, -1, -76, 5, primaryColor);
         graphics.fill(76, -1, 78, 5, primaryColor);

         for (int ladderDegrees = 10; ladderDegrees <= 20; ladderDegrees += 10) {
            int aboveY = Math.round(-ladderDegrees * pixelsPerDegree);
            int belowY = Math.round(ladderDegrees * pixelsPerDegree);
            graphics.fill(-44, aboveY - 1, -18, aboveY + 1, secondaryColor);
            graphics.fill(18, aboveY - 1, 44, aboveY + 1, secondaryColor);
            graphics.fill(-44, belowY - 1, -32, belowY + 1, secondaryColor);
            graphics.fill(32, belowY - 1, 44, belowY + 1, secondaryColor);
         }

         pose.popPose();
      }
   }

   private static void drawHeading(
      GuiGraphics graphics, Font font, int centerX, int y, float yaw
   ) {
      String[] headings = new String[]{HEADING_SOUTH, HEADING_SOUTHWEST, HEADING_WEST, HEADING_NORTHWEST, HEADING_NORTH, HEADING_NORTHEAST, HEADING_EAST, HEADING_SOUTHEAST};
      float normalizedYaw = (yaw % HEADING_WRAP_MODULUS + HEADING_WRAP_OFFSET) % HEADING_WRAP_RANGE;

      for (int tickOffset = -60; tickOffset <= 60; tickOffset += 15) {
         float tickYaw = normalizedYaw + tickOffset;
         int tickX = centerX + tickOffset * 2;
         float normalizedTickYaw = (tickYaw % TICK_HEADING_MODULUS + TICK_HEADING_OFFSET) % TICK_HEADING_RANGE;
         if (Math.abs(normalizedTickYaw % HEADING_LABEL_INTERVAL) < HEADING_LABEL_TOLERANCE) {
            int headingIndex = Math.round(normalizedTickYaw / HEADING_LABEL_INDEX_INTERVAL) % 8;
            graphics.drawCenteredString(
               font,
               headings[headingIndex],
               tickX,
               y - 4,
               tickOffset == 0 ? -1 : HEADING_LABEL_COLOR
            );
         } else {
            graphics.fill(tickX, y, tickX + 1, y + 3, HEADING_TICK_COLOR);
         }
      }

      graphics.fill(centerX, y - 8, centerX + 1, y - 5, -1);
   }

   private static void fillRect(
      GuiGraphics graphics,
      int x,
      int y,
      int width,
      int height,
      int color
   ) {
      graphics.fill(
         x,
         y,
         x + width,
         y + height,
         color
      );
   }

   public static float ordinaryHudVisibility() {
      return updateOrdinaryHudVisibility();
   }

   private static void drawVerticalBar(
      GuiGraphics graphics,
      int x,
      int y,
      int width,
      int height,
      float progress,
      int color
   ) {
      graphics.fill(
         x, y, x + width, y + height, VERTICAL_BAR_BACKGROUND
      );
      int filledHeight = (int)(height * sg.AnimationMath.clampUnit(progress));
      graphics.fill(
         x,
         y + height - filledHeight,
         x + width,
         y + height,
         color
      );
   }

   public static void render(GuiGraphics graphics) {
      Minecraft minecraft = Minecraft.getInstance();
      if (!minecraft.options.hideGui && sg.FpvDroneSettings.get().showFpvHud) {
         sg.FpvDroneState drone = sg.FpvDroneController.STATE;
         if (sg.FpvDroneController.isCameraOwner() && drone.phase != sg.FpvDroneState.Phase.RETURNING) {
            int width = graphics.guiWidth();
            int height = graphics.guiHeight();
            float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
            Font font = minecraft.font;
            int centerX = width / 2;
            int centerY = height / 2;
            if (drone.phase == sg.FpvDroneState.Phase.EXPLODING) {
               float explosionTicks = drone.phaseTicks - 1 + partialTick;
               if (explosionTicks < 2.0F) {
                  graphics.fill(
                     0,
                     0,
                     width,
                     height,
                     ARGB.color((int)(EXPLOSION_FLASH_ALPHA * (1.0F - explosionTicks / 2.0F)), 255, 255, 255)
                  );
               }

               if (explosionTicks < EXPLOSION_STATIC_DURATION_TICKS) {
                  drawStatic(graphics, width, height, EXPLOSION_STATIC_OPACITY * (1.0F - explosionTicks / EXPLOSION_STATIC_FADE_TICKS));
               }

               drawRecordingLabel(graphics, font, width, drone);
            } else {
               sg.ShaderGuiDrawing.Texture.draw(VIGNETTE_TEXTURE, 0.0F, 0.0F, width, height, ColorUtils.argb(255, 255, 255, 140));
               float signalLoss = 1.0F - drone.signalStrength;
               if (drone.phase == sg.FpvDroneState.Phase.FAILSAFE) {
                  signalLoss = 1.0F;
               }

               if (signalLoss > SIGNAL_STATIC_THRESHOLD && sg.FpvDroneSettings.get().signalInterferenceEnabled) {
                  drawStatic(
                     graphics,
                     width,
                     height,
                     sg.AnimationMath.clampUnit(signalLoss * signalLoss) * SIGNAL_STATIC_OPACITY
                  );
               }

               int frameCornerLength = Math.min(width, height) / 7;
               int frameInset = 18;
               int frameColor = drone.phase == sg.FpvDroneState.Phase.FAILSAFE ? FAILSAFE_FRAME_COLOR : NORMAL_FRAME_COLOR;
               fillRect(
                  graphics,
                  frameInset,
                  frameInset,
                  frameCornerLength,
                  2,
                  frameColor
               );
               fillRect(
                  graphics,
                  frameInset,
                  frameInset,
                  2,
                  frameCornerLength,
                  frameColor
               );
               fillRect(
                  graphics,
                  width - frameInset - frameCornerLength,
                  frameInset,
                  frameCornerLength,
                  2,
                  frameColor
               );
               fillRect(
                  graphics,
                  width - frameInset - 2,
                  frameInset,
                  2,
                  frameCornerLength,
                  frameColor
               );
               fillRect(
                  graphics,
                  frameInset,
                  height - frameInset - 2,
                  frameCornerLength,
                  2,
                  frameColor
               );
               fillRect(
                  graphics,
                  frameInset,
                  height - frameInset - frameCornerLength,
                  2,
                  frameCornerLength,
                  frameColor
               );
               fillRect(
                  graphics,
                  width - frameInset - frameCornerLength,
                  height - frameInset - 2,
                  frameCornerLength,
                  2,
                  frameColor
               );
               fillRect(
                  graphics,
                  width - frameInset - 2,
                  height - frameInset - frameCornerLength,
                  2,
                  frameCornerLength,
                  frameColor
               );
               if (drone.phase == sg.FpvDroneState.Phase.LAUNCH) {
                  graphics.drawCenteredString(
                     font, LAUNCH_TEXT, centerX, centerY + 30, LAUNCH_TEXT_COLOR
                  );
               } else if (drone.phase == sg.FpvDroneState.Phase.CRASHED) {
                  graphics.drawCenteredString(
                     font, CRASH_TEXT, centerX, centerY - 40, CRASH_TEXT_COLOR
                  );
                  drawStatic(graphics, width, height, CRASH_STATIC_OPACITY);
               } else {
                  graphics.fill(
                     centerX - 1, centerY - 1, centerX + 1, centerY + 1, CROSSHAIR_CENTER_COLOR
                  );
                  fillRect(graphics, centerX - 10, centerY, 6, 1, CROSSHAIR_LEFT_COLOR);
                  fillRect(graphics, centerX + 5, centerY, 6, 1, CROSSHAIR_RIGHT_COLOR);
                  fillRect(graphics, centerX, centerY - 10, 1, 6, CROSSHAIR_TOP_COLOR);
                  fillRect(graphics, centerX, centerY + 5, 1, 6, CROSSHAIR_BOTTOM_COLOR);
                  drawHorizon(graphics, drone, partialTick, centerX, centerY);
                  int telemetryRadius = Math.max(96, (int)(Math.min(width, height) * TELEMETRY_SCREEN_FRACTION));
                  int speedX = Math.max(frameInset + 8, centerX - telemetryRadius - 34);
                  int altitudeX = Math.min(
                     width - frameInset - 62, centerX + telemetryRadius - 12
                  );
                  int speedKmh = (int)Math.round(drone.speed() * TICKS_PER_SECOND * METERS_PER_SECOND_TO_KMH);
                  boolean turboActive = drone.boost > TURBO_VISIBILITY_THRESHOLD;
                  double speedBarMaximum = turboActive ? sg.FpvDroneSettings.get().boostSpeedKmh / TURBO_SPEED_SCALE : NORMAL_SPEED_BAR_MAXIMUM;
                  int speedColor = turboActive && speedKmh > 120 ? -24536 : NORMAL_SPEED_COLOR;
                  graphics.drawString(
                     font,
                     String.format(SPEED_FORMAT, speedKmh),
                     speedX,
                     centerY - 4,
                     speedColor
                  );
                  drawHorizontalBar(
                     graphics,
                     speedX,
                     centerY + 8,
                     46,
                     3,
                     (float)sg.AnimationMath.clamp(drone.speed() / speedBarMaximum, 0.0, 1.0),
                     speedColor
                  );
                  if (turboActive) {
                     drawHorizontalBar(graphics, speedX, centerY + 14, 46, 2, drone.boost, -29670);
                     boolean turboFull = drone.boost > TURBO_FULL_THRESHOLD;
                     if (turboFull || drone.ageTicks / 5 % 2 == 0) {
                        graphics.drawString(
                           font, TURBO_TEXT, speedX + 50, centerY + 10, -29670
                        );
                     }
                  }

                  int altitude = (int)Math.floor(drone.position.y);
                  graphics.drawString(
                     font,
                     String.format(ALTITUDE_FORMAT, altitude),
                     altitudeX,
                     centerY - 4,
                     ALTITUDE_COLOR
                  );
                  if (minecraft.level != null) {
                     double groundDistance = sg.FpvDroneController.getHeightAboveGround(minecraft.level, GROUND_DISTANCE_LIMIT);
                     graphics.drawString(
                        font,
                        String.format(GROUND_DISTANCE_FORMAT, groundDistance),
                        altitudeX,
                        centerY + 8,
                        GROUND_DISTANCE_COLOR
                     );
                  }

                  drawHeading(
                     graphics,
                     font,
                     centerX,
                     26,
                     drone.interpolatedYaw(partialTick)
                  );
                  int flightSeconds = drone.ageTicks / 20;
                  graphics.drawString(
                     font, String.format(FLIGHT_TIME_FORMAT, flightSeconds / 60, flightSeconds % 60), 30, 28, -1
                  );
                  drawRecordingLabel(graphics, font, width, drone);
                  graphics.drawString(font, THROTTLE_LABEL, 30, height - 52, THROTTLE_LABEL_COLOR);
                  drawVerticalBar(graphics, 52, height - 70, 4, 28, drone.throttle, THROTTLE_BAR_COLOR);
                  float rollTrickDegrees = Math.abs(drone.interpolatedTrickRoll(partialTick));
                  float flipTrickDegrees = Math.abs(drone.interpolatedTrickPitch(partialTick));
                  if (rollTrickDegrees > 1.0F || flipTrickDegrees > 1.0F) {
                     boolean rolling = rollTrickDegrees > flipTrickDegrees;
                     float trickProgress = Math.min(
                        1.0F, (rolling ? rollTrickDegrees : flipTrickDegrees) / TRICK_FULL_ROTATION
                     );
                     String trickText = rolling
                        ? (drone.trickDirection >= 0 ? RIGHT_ROLL_TEXT : LEFT_ROLL_TEXT)
                        : (drone.trickDirection >= 0 ? FORWARD_FLIP_TEXT : BACKWARD_FLIP_TEXT);
                     int trickColor = -20432;
                     graphics.drawCenteredString(
                        font,
                        trickText,
                        centerX,
                        centerY + 34,
                        trickColor
                     );
                     drawHorizontalBar(
                        graphics,
                        centerX - 30,
                        centerY + 46,
                        60,
                        3,
                        trickProgress,
                        trickColor
                     );
                  }

                  if (drone.armed) {
                     if (drone.ageTicks / 10 % 2 == 0) {
                        graphics.drawCenteredString(
                           font, ARMED_BLINK_TEXT, centerX, height - 46, ARMED_BLINK_COLOR
                        );
                     }

                     graphics.drawCenteredString(
                        font, ARMED_HINT, centerX, height - 34, ARMED_HINT_COLOR
                     );
                  } else {
                     graphics.drawCenteredString(
                        font, SAFE_HINT, centerX, height - 40, SAFE_HINT_COLOR
                     );
                  }

                  int signalX = width - 92;
                  graphics.drawString(font, SIGNAL_LABEL, signalX, height - 64, SIGNAL_LABEL_COLOR);
                  drawSignalBars(graphics, signalX + 32, height - 64, drone.signalStrength);
                  if (sg.FpvDroneSettings.get().batteryEnabled) {
                     graphics.drawString(
                        font,
                        BATTERY_LABEL,
                        signalX,
                        height - 50,
                        drone.batteryCharge < LOW_BATTERY_LABEL_THRESHOLD ? LOW_BATTERY_LABEL_COLOR : NORMAL_BATTERY_LABEL_COLOR
                     );
                     drawHorizontalBar(
                        graphics,
                        signalX + 26,
                        height - 48,
                        36,
                        4,
                        drone.batteryCharge,
                        drone.batteryCharge < LOW_BATTERY_BAR_THRESHOLD ? LOW_BATTERY_BAR_COLOR : NORMAL_BATTERY_BAR_COLOR
                     );
                  }

                  double distanceToPlayer = minecraft.player != null
                     ? minecraft.player.getEyePosition().distanceTo(drone.position)
                     : 0.0;
                  graphics.drawString(
                     font,
                     String.format(DISTANCE_FORMAT, (int)distanceToPlayer),
                     signalX,
                     height - 36,
                     drone.signalStrength < LOW_SIGNAL_DISTANCE_THRESHOLD ? LOW_SIGNAL_DISTANCE_COLOR : NORMAL_DISTANCE_COLOR
                  );
                  if (drone.phase == sg.FpvDroneState.Phase.FAILSAFE && drone.ageTicks / 6 % 2 == 0) {
                     graphics.drawCenteredString(
                        font, SIGNAL_LOSS_TEXT, centerX, centerY - 50, SIGNAL_LOSS_COLOR
                     );
                  }
               }
            }
         }
      }
   }

   private static void drawRecordingLabel(GuiGraphics graphics, Font font, int width, sg.FpvDroneState drone) {
      if (drone.ageTicks / 15 % 2 == 0) {
         graphics.fill(width - 70, 28, width - 64, 34, RECORDING_DOT_COLOR);
      }

      graphics.drawString(font, RECORDING_LABEL, width - 58, 28, -1);
   }

   private FpvHudRenderer() {
   }

   private static void drawHorizontalBar(
      GuiGraphics graphics,
      int x,
      int y,
      int width,
      int height,
      float progress,
      int color
   ) {
      graphics.fill(
         x, y, x + width, y + height, HORIZONTAL_BAR_BACKGROUND
      );
      graphics.fill(
         x,
         y,
         x + (int)(width * sg.AnimationMath.clampUnit(progress)),
         y + height,
         color
      );
   }

   private static float updateOrdinaryHudVisibility() {
      ordinaryHudVisibility.animateTo(sg.FpvDroneController.isCameraOwner() ? 0.0F : 1.0F);
      return ordinaryHudVisibility.getValue();
   }
}
