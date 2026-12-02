package baritone.utils;

import baritone.api.event.events.RenderEvent;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalGetToBlock;
import baritone.api.pathing.goals.GoalInverted;
import baritone.api.pathing.goals.GoalTwoBlocks;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.pathing.goals.GoalYLevel;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.interfaces.IGoalRenderPos;
import baritone.behavior.PathingBehavior;
import baritone.pathing.path.PathExecutor;
import britva.client.bot.BotSessionManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public final class PathRenderer implements IRenderer {
   private static final ResourceLocation TEXTURE_BEACON_BEAM = ResourceLocation.parse("textures/entity/beacon_beam.png");

   public static void drawPath(
      PoseStack arg0_m1c819b7aa674ad2e,
      List<BetterBlockPos> arg1_m1c819b7aa674ad2e,
      int arg2_m1c819b7aa674ad2e,
      Color arg3_m1c819b7aa674ad2e,
      boolean arg4_m1c819b7aa674ad2e,
      int arg5_m1c819b7aa674ad2e,
      int arg6_m1c819b7aa674ad2e,
      double arg7_m1c819b7aa674ad2e
   ) {
      BufferBuilder local9_1_m1c819b7aa674ad2e = IRenderer.startLines(
         arg3_m1c819b7aa674ad2e, settings.pathRenderLineWidthPixels.value, settings.renderPathIgnoreDepth.value
      );
      int local10_2_m1c819b7aa674ad2e = arg5_m1c819b7aa674ad2e + arg2_m1c819b7aa674ad2e;
      int local11_3_m1c819b7aa674ad2e = arg6_m1c819b7aa674ad2e + arg2_m1c819b7aa674ad2e;
      int local12_4_m1c819b7aa674ad2e = arg2_m1c819b7aa674ad2e;

      while (local12_4_m1c819b7aa674ad2e < arg1_m1c819b7aa674ad2e.size() - 1) {
         BetterBlockPos local14_5_m1c819b7aa674ad2e = arg1_m1c819b7aa674ad2e.get(local12_4_m1c819b7aa674ad2e);
         int local13_6_m1c819b7aa674ad2e;
         BetterBlockPos local15_7_m1c819b7aa674ad2e = arg1_m1c819b7aa674ad2e.get(local13_6_m1c819b7aa674ad2e = local12_4_m1c819b7aa674ad2e + 1);
         int local16_8_m1c819b7aa674ad2e = local15_7_m1c819b7aa674ad2e.x - local14_5_m1c819b7aa674ad2e.x;
         int local17_9_m1c819b7aa674ad2e = local15_7_m1c819b7aa674ad2e.y - local14_5_m1c819b7aa674ad2e.y;
         int local18_10_m1c819b7aa674ad2e = local15_7_m1c819b7aa674ad2e.z - local14_5_m1c819b7aa674ad2e.z;

         while (
            local13_6_m1c819b7aa674ad2e + 1 < arg1_m1c819b7aa674ad2e.size()
               && (!arg4_m1c819b7aa674ad2e || local13_6_m1c819b7aa674ad2e + 1 < local10_2_m1c819b7aa674ad2e)
               && local16_8_m1c819b7aa674ad2e == arg1_m1c819b7aa674ad2e.get(local13_6_m1c819b7aa674ad2e + 1).x - local15_7_m1c819b7aa674ad2e.x
               && local17_9_m1c819b7aa674ad2e == arg1_m1c819b7aa674ad2e.get(local13_6_m1c819b7aa674ad2e + 1).y - local15_7_m1c819b7aa674ad2e.y
               && local18_10_m1c819b7aa674ad2e == arg1_m1c819b7aa674ad2e.get(local13_6_m1c819b7aa674ad2e + 1).z - local15_7_m1c819b7aa674ad2e.z
         ) {
            local15_7_m1c819b7aa674ad2e = arg1_m1c819b7aa674ad2e.get(++local13_6_m1c819b7aa674ad2e);
         }

         if (arg4_m1c819b7aa674ad2e) {
            float local19_13_m1c819b7aa674ad2e;
            if (local12_4_m1c819b7aa674ad2e <= local10_2_m1c819b7aa674ad2e) {
               local19_13_m1c819b7aa674ad2e = 0.4F;
            } else {
               if (local12_4_m1c819b7aa674ad2e > local11_3_m1c819b7aa674ad2e) {
                  break;
               }

               local19_13_m1c819b7aa674ad2e = 0.4F
                  * (1.0F - (float)(local12_4_m1c819b7aa674ad2e - local10_2_m1c819b7aa674ad2e) / (local11_3_m1c819b7aa674ad2e - local10_2_m1c819b7aa674ad2e));
            }

            IRenderer.glColor(arg3_m1c819b7aa674ad2e, local19_13_m1c819b7aa674ad2e);
         }

         emitPathLine(
            local9_1_m1c819b7aa674ad2e,
            arg0_m1c819b7aa674ad2e,
            local14_5_m1c819b7aa674ad2e.x,
            local14_5_m1c819b7aa674ad2e.y,
            local14_5_m1c819b7aa674ad2e.z,
            local15_7_m1c819b7aa674ad2e.x,
            local15_7_m1c819b7aa674ad2e.y,
            local15_7_m1c819b7aa674ad2e.z,
            arg7_m1c819b7aa674ad2e
         );
         local12_4_m1c819b7aa674ad2e = local13_6_m1c819b7aa674ad2e;
      }

      IRenderer.endLines(local9_1_m1c819b7aa674ad2e, settings.renderPathIgnoreDepth.value);
   }

   public static double posY() {
      return renderManager.renderPosY();
   }

   private static void drawDankLitGoalBox(
      BufferBuilder arg0_m52c28c6062dc016c,
      PoseStack arg1_m52c28c6062dc016c,
      Color arg2_m52c28c6062dc016c,
      double arg3_m52c28c6062dc016c,
      double arg4_m52c28c6062dc016c,
      double arg5_m52c28c6062dc016c,
      double arg6_m52c28c6062dc016c,
      double arg7_m52c28c6062dc016c,
      double arg8_m52c28c6062dc016c,
      double arg9_m52c28c6062dc016c,
      double arg10_m52c28c6062dc016c,
      boolean arg11_m52c28c6062dc016c
   ) {
      if (arg11_m52c28c6062dc016c) {
         arg0_m52c28c6062dc016c = IRenderer.startLines(arg2_m52c28c6062dc016c, settings.goalRenderLineWidthPixels.value, settings.renderGoalIgnoreDepth.value);
      }

      renderHorizontalQuad(
         arg0_m52c28c6062dc016c,
         arg1_m52c28c6062dc016c,
         arg3_m52c28c6062dc016c,
         arg4_m52c28c6062dc016c,
         arg5_m52c28c6062dc016c,
         arg6_m52c28c6062dc016c,
         arg9_m52c28c6062dc016c
      );
      renderHorizontalQuad(
         arg0_m52c28c6062dc016c,
         arg1_m52c28c6062dc016c,
         arg3_m52c28c6062dc016c,
         arg4_m52c28c6062dc016c,
         arg5_m52c28c6062dc016c,
         arg6_m52c28c6062dc016c,
         arg10_m52c28c6062dc016c
      );

      for (double local20_2_m52c28c6062dc016c = arg7_m52c28c6062dc016c;
         local20_2_m52c28c6062dc016c < arg8_m52c28c6062dc016c;
         local20_2_m52c28c6062dc016c += 16.0
      ) {
         double local22_3_m52c28c6062dc016c = Math.min(arg8_m52c28c6062dc016c, local20_2_m52c28c6062dc016c + 16.0);
         IRenderer.emitLine(
            arg0_m52c28c6062dc016c,
            arg1_m52c28c6062dc016c,
            arg3_m52c28c6062dc016c,
            local20_2_m52c28c6062dc016c,
            arg5_m52c28c6062dc016c,
            arg3_m52c28c6062dc016c,
            local22_3_m52c28c6062dc016c,
            arg5_m52c28c6062dc016c,
            0.0,
            1.0,
            0.0
         );
         IRenderer.emitLine(
            arg0_m52c28c6062dc016c,
            arg1_m52c28c6062dc016c,
            arg4_m52c28c6062dc016c,
            local20_2_m52c28c6062dc016c,
            arg5_m52c28c6062dc016c,
            arg4_m52c28c6062dc016c,
            local22_3_m52c28c6062dc016c,
            arg5_m52c28c6062dc016c,
            0.0,
            1.0,
            0.0
         );
         IRenderer.emitLine(
            arg0_m52c28c6062dc016c,
            arg1_m52c28c6062dc016c,
            arg4_m52c28c6062dc016c,
            local20_2_m52c28c6062dc016c,
            arg6_m52c28c6062dc016c,
            arg4_m52c28c6062dc016c,
            local22_3_m52c28c6062dc016c,
            arg6_m52c28c6062dc016c,
            0.0,
            1.0,
            0.0
         );
         IRenderer.emitLine(
            arg0_m52c28c6062dc016c,
            arg1_m52c28c6062dc016c,
            arg3_m52c28c6062dc016c,
            local20_2_m52c28c6062dc016c,
            arg6_m52c28c6062dc016c,
            arg3_m52c28c6062dc016c,
            local22_3_m52c28c6062dc016c,
            arg6_m52c28c6062dc016c,
            0.0,
            1.0,
            0.0
         );
      }

      if (arg11_m52c28c6062dc016c) {
         IRenderer.endLines(arg0_m52c28c6062dc016c, settings.renderGoalIgnoreDepth.value);
      }
   }

   public static void render(RenderEvent arg0_m7c12f925455ecc1a, PathingBehavior arg1_m7c12f925455ecc1a) {
      IPlayerContext local2_1_m7c12f925455ecc1a = arg1_m7c12f925455ecc1a.ctx;
      if (local2_1_m7c12f925455ecc1a.world() != null) {
         if (local2_1_m7c12f925455ecc1a.minecraft().screen instanceof GuiClick) {
            ((GuiClick)local2_1_m7c12f925455ecc1a.minecraft().screen)
               .onRender(arg0_m7c12f925455ecc1a.getModelViewStack(), arg0_m7c12f925455ecc1a.getProjectionMatrix());
         }

         float local3_4_m7c12f925455ecc1a = arg0_m7c12f925455ecc1a.getPartialTicks();
         Goal local4_5_m7c12f925455ecc1a = arg1_m7c12f925455ecc1a.getGoal();
         ClientLevel local5_6_m7c12f925455ecc1a = BotSessionManager.getInstance().getForegroundLevel();
         if (local5_6_m7c12f925455ecc1a != null) {
            if (local2_1_m7c12f925455ecc1a.world().dimension().equals(local5_6_m7c12f925455ecc1a.dimension())) {
               if (BotSessionManager.getInstance().areCompatibleAnarchies(local2_1_m7c12f925455ecc1a.world(), local5_6_m7c12f925455ecc1a)) {
                  if (local4_5_m7c12f925455ecc1a != null && settings.renderGoal.value) {
                     drawGoal(
                        arg0_m7c12f925455ecc1a.getModelViewStack(),
                        local2_1_m7c12f925455ecc1a,
                        local4_5_m7c12f925455ecc1a,
                        local3_4_m7c12f925455ecc1a,
                        settings.colorGoalBox.value
                     );
                  }

                  if (settings.renderPath.value) {
                     PathExecutor local6_12_m7c12f925455ecc1a = arg1_m7c12f925455ecc1a.getCurrent();
                     PathExecutor local7_13_m7c12f925455ecc1a = arg1_m7c12f925455ecc1a.getNext();
                     if (local6_12_m7c12f925455ecc1a != null && settings.renderSelectionBoxes.value) {
                        drawManySelectionBoxes(
                           arg0_m7c12f925455ecc1a.getModelViewStack(),
                           local2_1_m7c12f925455ecc1a,
                           local6_12_m7c12f925455ecc1a.toBreak(),
                           settings.colorBlocksToBreak.value
                        );
                        drawManySelectionBoxes(
                           arg0_m7c12f925455ecc1a.getModelViewStack(),
                           local2_1_m7c12f925455ecc1a,
                           local6_12_m7c12f925455ecc1a.toPlace(),
                           settings.colorBlocksToPlace.value
                        );
                        drawManySelectionBoxes(
                           arg0_m7c12f925455ecc1a.getModelViewStack(),
                           local2_1_m7c12f925455ecc1a,
                           local6_12_m7c12f925455ecc1a.toWalkInto(),
                           settings.colorBlocksToWalkInto.value
                        );
                     }

                     if (local6_12_m7c12f925455ecc1a != null && local6_12_m7c12f925455ecc1a.getPath() != null) {
                        int local8_15_m7c12f925455ecc1a = Math.max(local6_12_m7c12f925455ecc1a.getPosition() - 3, 0);
                        drawPath(
                           arg0_m7c12f925455ecc1a.getModelViewStack(),
                           local6_12_m7c12f925455ecc1a.getPath().positions(),
                           local8_15_m7c12f925455ecc1a,
                           settings.colorCurrentPath.value,
                           settings.fadePath.value,
                           10,
                           20
                        );
                     }

                     if (local7_13_m7c12f925455ecc1a != null && local7_13_m7c12f925455ecc1a.getPath() != null) {
                        drawPath(
                           arg0_m7c12f925455ecc1a.getModelViewStack(),
                           local7_13_m7c12f925455ecc1a.getPath().positions(),
                           0,
                           settings.colorNextPath.value,
                           settings.fadePath.value,
                           10,
                           20
                        );
                     }

                     arg1_m7c12f925455ecc1a.getInProgress()
                        .ifPresent(
                           arg2_m09137a0052ea3928 -> {
                              arg2_m09137a0052ea3928.bestPathSoFar()
                                 .ifPresent(
                                    arg1_mf72867e09e94909c -> drawPath(
                                       arg0_m7c12f925455ecc1a.getModelViewStack(),
                                       arg1_mf72867e09e94909c.positions(),
                                       0,
                                       settings.colorBestPathSoFar.value,
                                       settings.fadePath.value,
                                       10,
                                       20
                                    )
                                 );
                              arg2_m09137a0052ea3928.pathToMostRecentNodeConsidered()
                                 .ifPresent(
                                    arg2_m12d5752017fcd1ae -> {
                                       drawPath(
                                          arg0_m7c12f925455ecc1a.getModelViewStack(),
                                          arg2_m12d5752017fcd1ae.positions(),
                                          0,
                                          settings.colorMostRecentConsidered.value,
                                          settings.fadePath.value,
                                          10,
                                          20
                                       );
                                       drawManySelectionBoxes(
                                          arg0_m7c12f925455ecc1a.getModelViewStack(),
                                          local2_1_m7c12f925455ecc1a,
                                          Collections.singletonList(arg2_m12d5752017fcd1ae.getDest()),
                                          settings.colorMostRecentConsidered.value
                                       );
                                    }
                                 );
                           }
                        );
                  }
               }
            }
         }
      }
   }

   private PathRenderer() {
   }

   private static void drawGoal(
      @Nullable BufferBuilder arg0_maf00cd35be3c1b1d,
      PoseStack arg1_maf00cd35be3c1b1d,
      IPlayerContext arg2_maf00cd35be3c1b1d,
      Goal arg3_maf00cd35be3c1b1d,
      float arg4_maf00cd35be3c1b1d,
      Color arg5_maf00cd35be3c1b1d,
      boolean arg6_maf00cd35be3c1b1d
   ) {
      if (!arg6_maf00cd35be3c1b1d && arg0_maf00cd35be3c1b1d == null) {
         throw new RuntimeException("BufferBuilder must not be null if setupRender is false");
      }

      double local7_2_maf00cd35be3c1b1d = posX();
      double local9_3_maf00cd35be3c1b1d = posY();
      double local11_4_maf00cd35be3c1b1d = posZ();
      double local25_5_maf00cd35be3c1b1d;
      if (!settings.renderGoalAnimated.value) {
         local25_5_maf00cd35be3c1b1d = 0.999F;
      } else {
         local25_5_maf00cd35be3c1b1d = Mth.cos((float)((float)(System.nanoTime() / 100000L % 20000L) / 20000.0F * Math.PI * 2.0));
      }

      if (arg3_maf00cd35be3c1b1d instanceof IGoalRenderPos) {
         BlockPos local31_8_maf00cd35be3c1b1d = ((IGoalRenderPos)arg3_maf00cd35be3c1b1d).getGoalPos();
         double local13_9_maf00cd35be3c1b1d = local31_8_maf00cd35be3c1b1d.getX() + 0.002 - local7_2_maf00cd35be3c1b1d;
         double local15_10_maf00cd35be3c1b1d = local31_8_maf00cd35be3c1b1d.getX() + 1 - 0.002 - local7_2_maf00cd35be3c1b1d;
         double local17_11_maf00cd35be3c1b1d = local31_8_maf00cd35be3c1b1d.getZ() + 0.002 - local11_4_maf00cd35be3c1b1d;
         double local19_12_maf00cd35be3c1b1d = local31_8_maf00cd35be3c1b1d.getZ() + 1 - 0.002 - local11_4_maf00cd35be3c1b1d;
         if (arg3_maf00cd35be3c1b1d instanceof GoalGetToBlock || arg3_maf00cd35be3c1b1d instanceof GoalTwoBlocks) {
            local25_5_maf00cd35be3c1b1d /= 2.0;
         }

         double local27_15_maf00cd35be3c1b1d = 1.0 + local25_5_maf00cd35be3c1b1d + local31_8_maf00cd35be3c1b1d.getY() - local9_3_maf00cd35be3c1b1d;
         double local29_16_maf00cd35be3c1b1d = 1.0 - local25_5_maf00cd35be3c1b1d + local31_8_maf00cd35be3c1b1d.getY() - local9_3_maf00cd35be3c1b1d;
         double local21_17_maf00cd35be3c1b1d = local31_8_maf00cd35be3c1b1d.getY() - local9_3_maf00cd35be3c1b1d;
         double local23_18_maf00cd35be3c1b1d = local21_17_maf00cd35be3c1b1d + 2.0;
         if (arg3_maf00cd35be3c1b1d instanceof GoalGetToBlock || arg3_maf00cd35be3c1b1d instanceof GoalTwoBlocks) {
            local27_15_maf00cd35be3c1b1d -= 0.5;
            local29_16_maf00cd35be3c1b1d -= 0.5;
            local23_18_maf00cd35be3c1b1d--;
         }

         drawDankLitGoalBox(
            arg0_maf00cd35be3c1b1d,
            arg1_maf00cd35be3c1b1d,
            arg5_maf00cd35be3c1b1d,
            local13_9_maf00cd35be3c1b1d,
            local15_10_maf00cd35be3c1b1d,
            local17_11_maf00cd35be3c1b1d,
            local19_12_maf00cd35be3c1b1d,
            local21_17_maf00cd35be3c1b1d,
            local23_18_maf00cd35be3c1b1d,
            local27_15_maf00cd35be3c1b1d,
            local29_16_maf00cd35be3c1b1d,
            arg6_maf00cd35be3c1b1d
         );
      } else if (arg3_maf00cd35be3c1b1d instanceof GoalXZ local31_23_maf00cd35be3c1b1d) {
         double local21_24_maf00cd35be3c1b1d = arg2_maf00cd35be3c1b1d.world().getMinY();
         double local23_25_maf00cd35be3c1b1d = arg2_maf00cd35be3c1b1d.world().getMaxY();
         if (settings.renderGoalXZBeacon.value) {
            textureManager.getTexture(TEXTURE_BEACON_BEAM).bind();
            if (settings.renderGoalIgnoreDepth.value) {
               RenderSystem.disableDepthTest();
            }

            arg1_maf00cd35be3c1b1d.pushPose();
            arg1_maf00cd35be3c1b1d.translate(
               local31_23_maf00cd35be3c1b1d.getX() - local7_2_maf00cd35be3c1b1d,
               -local9_3_maf00cd35be3c1b1d,
               local31_23_maf00cd35be3c1b1d.getZ() - local11_4_maf00cd35be3c1b1d
            );
            BeaconRenderer.renderBeaconBeam(
               arg1_maf00cd35be3c1b1d,
               arg2_maf00cd35be3c1b1d.minecraft().renderBuffers().bufferSource(),
               TEXTURE_BEACON_BEAM,
               settings.renderGoalAnimated.value ? arg4_maf00cd35be3c1b1d : 0.0F,
               1.0F,
               settings.renderGoalAnimated.value ? arg2_maf00cd35be3c1b1d.world().getGameTime() : 0L,
               (int)local21_24_maf00cd35be3c1b1d,
               (int)local23_25_maf00cd35be3c1b1d,
               arg5_maf00cd35be3c1b1d.getRGB(),
               0.2F,
               0.25F
            );
            arg1_maf00cd35be3c1b1d.popPose();
            if (settings.renderGoalIgnoreDepth.value) {
               RenderSystem.enableDepthTest();
            }

            return;
         }

         double local13_33_maf00cd35be3c1b1d = local31_23_maf00cd35be3c1b1d.getX() + 0.002 - local7_2_maf00cd35be3c1b1d;
         double local15_34_maf00cd35be3c1b1d = local31_23_maf00cd35be3c1b1d.getX() + 1 - 0.002 - local7_2_maf00cd35be3c1b1d;
         double local17_35_maf00cd35be3c1b1d = local31_23_maf00cd35be3c1b1d.getZ() + 0.002 - local11_4_maf00cd35be3c1b1d;
         double local19_36_maf00cd35be3c1b1d = local31_23_maf00cd35be3c1b1d.getZ() + 1 - 0.002 - local11_4_maf00cd35be3c1b1d;
         double local27_37_maf00cd35be3c1b1d = 0.0;
         double local29_38_maf00cd35be3c1b1d = 0.0;
         local21_24_maf00cd35be3c1b1d -= local9_3_maf00cd35be3c1b1d;
         local23_25_maf00cd35be3c1b1d -= local9_3_maf00cd35be3c1b1d;
         drawDankLitGoalBox(
            arg0_maf00cd35be3c1b1d,
            arg1_maf00cd35be3c1b1d,
            arg5_maf00cd35be3c1b1d,
            local13_33_maf00cd35be3c1b1d,
            local15_34_maf00cd35be3c1b1d,
            local17_35_maf00cd35be3c1b1d,
            local19_36_maf00cd35be3c1b1d,
            local21_24_maf00cd35be3c1b1d,
            local23_25_maf00cd35be3c1b1d,
            local27_37_maf00cd35be3c1b1d,
            local29_38_maf00cd35be3c1b1d,
            arg6_maf00cd35be3c1b1d
         );
      } else if (arg3_maf00cd35be3c1b1d instanceof GoalComposite) {
         boolean local31_41_maf00cd35be3c1b1d = Arrays.stream(((GoalComposite)arg3_maf00cd35be3c1b1d).goals()).allMatch(IGoalRenderPos.class::isInstance);
         BufferBuilder local32_42_maf00cd35be3c1b1d = arg0_maf00cd35be3c1b1d;
         if (local31_41_maf00cd35be3c1b1d) {
            local32_42_maf00cd35be3c1b1d = IRenderer.startLines(
               arg5_maf00cd35be3c1b1d, settings.goalRenderLineWidthPixels.value, settings.renderGoalIgnoreDepth.value
            );
         }

         for (Goal local36_45_maf00cd35be3c1b1d : ((GoalComposite)arg3_maf00cd35be3c1b1d).goals()) {
            drawGoal(
               local32_42_maf00cd35be3c1b1d,
               arg1_maf00cd35be3c1b1d,
               arg2_maf00cd35be3c1b1d,
               local36_45_maf00cd35be3c1b1d,
               arg4_maf00cd35be3c1b1d,
               arg5_maf00cd35be3c1b1d,
               !local31_41_maf00cd35be3c1b1d
            );
         }

         if (local31_41_maf00cd35be3c1b1d) {
            IRenderer.endLines(local32_42_maf00cd35be3c1b1d, settings.renderGoalIgnoreDepth.value);
         }
      } else if (arg3_maf00cd35be3c1b1d instanceof GoalInverted) {
         drawGoal(
            arg1_maf00cd35be3c1b1d,
            arg2_maf00cd35be3c1b1d,
            ((GoalInverted)arg3_maf00cd35be3c1b1d).origin,
            arg4_maf00cd35be3c1b1d,
            settings.colorInvertedGoalBox.value
         );
      } else if (arg3_maf00cd35be3c1b1d instanceof GoalYLevel local31_53_maf00cd35be3c1b1d) {
         double local13_54_maf00cd35be3c1b1d = arg2_maf00cd35be3c1b1d.player().position().x - settings.yLevelBoxSize.value - local7_2_maf00cd35be3c1b1d;
         double local17_55_maf00cd35be3c1b1d = arg2_maf00cd35be3c1b1d.player().position().z - settings.yLevelBoxSize.value - local11_4_maf00cd35be3c1b1d;
         double local15_56_maf00cd35be3c1b1d = arg2_maf00cd35be3c1b1d.player().position().x + settings.yLevelBoxSize.value - local7_2_maf00cd35be3c1b1d;
         double local19_57_maf00cd35be3c1b1d = arg2_maf00cd35be3c1b1d.player().position().z + settings.yLevelBoxSize.value - local11_4_maf00cd35be3c1b1d;
         double local21_58_maf00cd35be3c1b1d = ((GoalYLevel)arg3_maf00cd35be3c1b1d).level - local9_3_maf00cd35be3c1b1d;
         double local23_59_maf00cd35be3c1b1d = local21_58_maf00cd35be3c1b1d + 2.0;
         double local27_60_maf00cd35be3c1b1d = 1.0 + local25_5_maf00cd35be3c1b1d + local31_53_maf00cd35be3c1b1d.level - local9_3_maf00cd35be3c1b1d;
         double local29_61_maf00cd35be3c1b1d = 1.0 - local25_5_maf00cd35be3c1b1d + local31_53_maf00cd35be3c1b1d.level - local9_3_maf00cd35be3c1b1d;
         drawDankLitGoalBox(
            arg0_maf00cd35be3c1b1d,
            arg1_maf00cd35be3c1b1d,
            arg5_maf00cd35be3c1b1d,
            local13_54_maf00cd35be3c1b1d,
            local15_56_maf00cd35be3c1b1d,
            local17_55_maf00cd35be3c1b1d,
            local19_57_maf00cd35be3c1b1d,
            local21_58_maf00cd35be3c1b1d,
            local23_59_maf00cd35be3c1b1d,
            local27_60_maf00cd35be3c1b1d,
            local29_61_maf00cd35be3c1b1d,
            arg6_maf00cd35be3c1b1d
         );
      }
   }

   public static void drawGoal(
      PoseStack arg0_m6c9f9ae1c622936c,
      IPlayerContext arg1_m6c9f9ae1c622936c,
      Goal arg2_m6c9f9ae1c622936c,
      float arg3_m6c9f9ae1c622936c,
      Color arg4_m6c9f9ae1c622936c
   ) {
      drawGoal(null, arg0_m6c9f9ae1c622936c, arg1_m6c9f9ae1c622936c, arg2_m6c9f9ae1c622936c, arg3_m6c9f9ae1c622936c, arg4_m6c9f9ae1c622936c, true);
   }

   private static void renderHorizontalQuad(
      BufferBuilder arg0_m520ecf5fffdf0e1f,
      PoseStack arg1_m520ecf5fffdf0e1f,
      double arg2_m520ecf5fffdf0e1f,
      double arg3_m520ecf5fffdf0e1f,
      double arg4_m520ecf5fffdf0e1f,
      double arg5_m520ecf5fffdf0e1f,
      double arg6_m520ecf5fffdf0e1f
   ) {
      if (arg6_m520ecf5fffdf0e1f != 0.0) {
         IRenderer.emitLine(
            arg0_m520ecf5fffdf0e1f,
            arg1_m520ecf5fffdf0e1f,
            arg2_m520ecf5fffdf0e1f,
            arg6_m520ecf5fffdf0e1f,
            arg4_m520ecf5fffdf0e1f,
            arg3_m520ecf5fffdf0e1f,
            arg6_m520ecf5fffdf0e1f,
            arg4_m520ecf5fffdf0e1f,
            1.0,
            0.0,
            0.0
         );
         IRenderer.emitLine(
            arg0_m520ecf5fffdf0e1f,
            arg1_m520ecf5fffdf0e1f,
            arg3_m520ecf5fffdf0e1f,
            arg6_m520ecf5fffdf0e1f,
            arg4_m520ecf5fffdf0e1f,
            arg3_m520ecf5fffdf0e1f,
            arg6_m520ecf5fffdf0e1f,
            arg5_m520ecf5fffdf0e1f,
            0.0,
            0.0,
            1.0
         );
         IRenderer.emitLine(
            arg0_m520ecf5fffdf0e1f,
            arg1_m520ecf5fffdf0e1f,
            arg3_m520ecf5fffdf0e1f,
            arg6_m520ecf5fffdf0e1f,
            arg5_m520ecf5fffdf0e1f,
            arg2_m520ecf5fffdf0e1f,
            arg6_m520ecf5fffdf0e1f,
            arg5_m520ecf5fffdf0e1f,
            -1.0,
            0.0,
            0.0
         );
         IRenderer.emitLine(
            arg0_m520ecf5fffdf0e1f,
            arg1_m520ecf5fffdf0e1f,
            arg2_m520ecf5fffdf0e1f,
            arg6_m520ecf5fffdf0e1f,
            arg5_m520ecf5fffdf0e1f,
            arg2_m520ecf5fffdf0e1f,
            arg6_m520ecf5fffdf0e1f,
            arg4_m520ecf5fffdf0e1f,
            0.0,
            0.0,
            -1.0
         );
      }
   }

   public static void drawManySelectionBoxes(
      PoseStack arg0_md9a6766da0ecb683, IPlayerContext arg1_md9a6766da0ecb683, Collection<BlockPos> arg2_md9a6766da0ecb683, Color arg3_md9a6766da0ecb683
   ) {
      Entity local4_1_md9a6766da0ecb683 = arg1_md9a6766da0ecb683.player();
      if (arg1_md9a6766da0ecb683.world() != null && local4_1_md9a6766da0ecb683 != null) {
         BufferBuilder local5_4_md9a6766da0ecb683 = IRenderer.startLines(
            arg3_md9a6766da0ecb683, settings.pathRenderLineWidthPixels.value, settings.renderSelectionBoxesIgnoreDepth.value
         );
         BlockStateInterface local6_5_md9a6766da0ecb683 = new BlockStateInterface(arg1_md9a6766da0ecb683);
         arg2_md9a6766da0ecb683.forEach(arg4_m86e64e144b221343 -> {
            BlockState local5_1_m86e64e144b221343 = local6_5_md9a6766da0ecb683.get0(arg4_m86e64e144b221343);
            VoxelShape local6_2_m86e64e144b221343 = local5_1_m86e64e144b221343.getShape(local4_1_md9a6766da0ecb683.level(), arg4_m86e64e144b221343);
            AABB local7_5_m86e64e144b221343 = local6_2_m86e64e144b221343.isEmpty() ? Shapes.block().bounds() : local6_2_m86e64e144b221343.bounds();
            local7_5_m86e64e144b221343 = local7_5_m86e64e144b221343.move(arg4_m86e64e144b221343);
            IRenderer.emitAABB(local5_4_md9a6766da0ecb683, arg0_md9a6766da0ecb683, local7_5_m86e64e144b221343, 0.002);
         });
         IRenderer.endLines(local5_4_md9a6766da0ecb683, settings.renderSelectionBoxesIgnoreDepth.value);
      }
   }

   public static double posX() {
      return renderManager.renderPosX();
   }

   private static void emitPathLine(
      BufferBuilder arg0_m3b7f5d48cbf950ab,
      PoseStack arg1_m3b7f5d48cbf950ab,
      double arg2_m3b7f5d48cbf950ab,
      double arg3_m3b7f5d48cbf950ab,
      double arg4_m3b7f5d48cbf950ab,
      double arg5_m3b7f5d48cbf950ab,
      double arg6_m3b7f5d48cbf950ab,
      double arg7_m3b7f5d48cbf950ab,
      double arg8_m3b7f5d48cbf950ab
   ) {
      double local16_1_m3b7f5d48cbf950ab = arg8_m3b7f5d48cbf950ab + 0.03;
      double local18_2_m3b7f5d48cbf950ab = posX();
      double local20_3_m3b7f5d48cbf950ab = posY();
      double local22_4_m3b7f5d48cbf950ab = posZ();
      boolean local24_7_m3b7f5d48cbf950ab = !settings.renderPathAsLine.value;
      IRenderer.emitLine(
         arg0_m3b7f5d48cbf950ab,
         arg1_m3b7f5d48cbf950ab,
         arg2_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local18_2_m3b7f5d48cbf950ab,
         arg3_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local20_3_m3b7f5d48cbf950ab,
         arg4_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local22_4_m3b7f5d48cbf950ab,
         arg5_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local18_2_m3b7f5d48cbf950ab,
         arg6_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local20_3_m3b7f5d48cbf950ab,
         arg7_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local22_4_m3b7f5d48cbf950ab
      );
      if (local24_7_m3b7f5d48cbf950ab) {
         IRenderer.emitLine(
            arg0_m3b7f5d48cbf950ab,
            arg1_m3b7f5d48cbf950ab,
            arg5_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local18_2_m3b7f5d48cbf950ab,
            arg6_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local20_3_m3b7f5d48cbf950ab,
            arg7_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local22_4_m3b7f5d48cbf950ab,
            arg5_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local18_2_m3b7f5d48cbf950ab,
            arg6_m3b7f5d48cbf950ab + local16_1_m3b7f5d48cbf950ab - local20_3_m3b7f5d48cbf950ab,
            arg7_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local22_4_m3b7f5d48cbf950ab
         );
         IRenderer.emitLine(
            arg0_m3b7f5d48cbf950ab,
            arg1_m3b7f5d48cbf950ab,
            arg5_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local18_2_m3b7f5d48cbf950ab,
            arg6_m3b7f5d48cbf950ab + local16_1_m3b7f5d48cbf950ab - local20_3_m3b7f5d48cbf950ab,
            arg7_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local22_4_m3b7f5d48cbf950ab,
            arg2_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local18_2_m3b7f5d48cbf950ab,
            arg3_m3b7f5d48cbf950ab + local16_1_m3b7f5d48cbf950ab - local20_3_m3b7f5d48cbf950ab,
            arg4_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local22_4_m3b7f5d48cbf950ab
         );
         IRenderer.emitLine(
            arg0_m3b7f5d48cbf950ab,
            arg1_m3b7f5d48cbf950ab,
            arg2_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local18_2_m3b7f5d48cbf950ab,
            arg3_m3b7f5d48cbf950ab + local16_1_m3b7f5d48cbf950ab - local20_3_m3b7f5d48cbf950ab,
            arg4_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local22_4_m3b7f5d48cbf950ab,
            arg2_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local18_2_m3b7f5d48cbf950ab,
            arg3_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local20_3_m3b7f5d48cbf950ab,
            arg4_m3b7f5d48cbf950ab + arg8_m3b7f5d48cbf950ab - local22_4_m3b7f5d48cbf950ab
         );
      }
   }

   public static double posZ() {
      return renderManager.renderPosZ();
   }

   public static void drawPath(
      PoseStack arg0_m7d7e72eb1b0eb983,
      List<BetterBlockPos> arg1_m7d7e72eb1b0eb983,
      int arg2_m7d7e72eb1b0eb983,
      Color arg3_m7d7e72eb1b0eb983,
      boolean arg4_m7d7e72eb1b0eb983,
      int arg5_m7d7e72eb1b0eb983,
      int arg6_m7d7e72eb1b0eb983
   ) {
      drawPath(
         arg0_m7d7e72eb1b0eb983,
         arg1_m7d7e72eb1b0eb983,
         arg2_m7d7e72eb1b0eb983,
         arg3_m7d7e72eb1b0eb983,
         arg4_m7d7e72eb1b0eb983,
         arg5_m7d7e72eb1b0eb983,
         arg6_m7d7e72eb1b0eb983,
         0.5
      );
   }
}
