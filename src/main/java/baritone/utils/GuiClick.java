package baritone.utils;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Helper;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.Collections;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class GuiClick extends Screen implements Helper {
   private Matrix4f projectionViewMatrix;
   private BlockPos clickStart;
   private BlockPos currentMouseOver;

   public void onRender(PoseStack arg0_mc103f1418f1e6c41, Matrix4f arg1_mc103f1418f1e6c41) {
      this.projectionViewMatrix = new Matrix4f(arg1_mc103f1418f1e6c41);
      this.projectionViewMatrix.mul(arg0_mc103f1418f1e6c41.last().pose());
      this.projectionViewMatrix.invert();
      if (this.currentMouseOver != null) {
         PathRenderer.drawManySelectionBoxes(
            arg0_mc103f1418f1e6c41,
            BaritoneAPI.getProvider().getPrimaryBaritone().getPlayerContext(),
            Collections.singletonList(this.currentMouseOver),
            Color.CYAN
         );
         if (this.clickStart != null && !this.clickStart.equals(this.currentMouseOver)) {
            BufferBuilder local3_1_mc103f1418f1e6c41 = IRenderer.startLines(Color.RED, Baritone.settings().pathRenderLineWidthPixels.value, true);
            BetterBlockPos local4_2_mc103f1418f1e6c41 = new BetterBlockPos(this.currentMouseOver);
            BetterBlockPos local5_3_mc103f1418f1e6c41 = new BetterBlockPos(this.clickStart);
            IRenderer.emitAABB(
               local3_1_mc103f1418f1e6c41,
               arg0_mc103f1418f1e6c41,
               new AABB(
                  Math.min(local4_2_mc103f1418f1e6c41.x, local5_3_mc103f1418f1e6c41.x),
                  Math.min(local4_2_mc103f1418f1e6c41.y, local5_3_mc103f1418f1e6c41.y),
                  Math.min(local4_2_mc103f1418f1e6c41.z, local5_3_mc103f1418f1e6c41.z),
                  Math.max(local4_2_mc103f1418f1e6c41.x, local5_3_mc103f1418f1e6c41.x) + 1,
                  Math.max(local4_2_mc103f1418f1e6c41.y, local5_3_mc103f1418f1e6c41.y) + 1,
                  Math.max(local4_2_mc103f1418f1e6c41.z, local5_3_mc103f1418f1e6c41.z) + 1
               )
            );
            IRenderer.endLines(local3_1_mc103f1418f1e6c41, true);
         }
      }
   }

   @Override
   public void render(GuiGraphics arg0_mde0f0ff6c8ebaff8, int arg1_mde0f0ff6c8ebaff8, int arg2_mde0f0ff6c8ebaff8, float arg3_mde0f0ff6c8ebaff8) {
      double local5_1_mde0f0ff6c8ebaff8 = mc.mouseHandler.xpos();
      double local7_2_mde0f0ff6c8ebaff8 = mc.mouseHandler.ypos();
      local7_2_mde0f0ff6c8ebaff8 = mc.getWindow().getScreenHeight() - local7_2_mde0f0ff6c8ebaff8;
      local7_2_mde0f0ff6c8ebaff8 *= (double)mc.getWindow().getHeight() / mc.getWindow().getScreenHeight();
      local5_1_mde0f0ff6c8ebaff8 *= (double)mc.getWindow().getWidth() / mc.getWindow().getScreenWidth();
      Vec3 local9_3_mde0f0ff6c8ebaff8 = this.toWorld(local5_1_mde0f0ff6c8ebaff8, local7_2_mde0f0ff6c8ebaff8, 0.0);
      Vec3 local10_4_mde0f0ff6c8ebaff8 = this.toWorld(local5_1_mde0f0ff6c8ebaff8, local7_2_mde0f0ff6c8ebaff8, 1.0);
      if (local9_3_mde0f0ff6c8ebaff8 != null && local10_4_mde0f0ff6c8ebaff8 != null) {
         Vec3 local11_5_mde0f0ff6c8ebaff8 = new Vec3(PathRenderer.posX(), PathRenderer.posY(), PathRenderer.posZ());
         LocalPlayer local12_6_mde0f0ff6c8ebaff8 = BaritoneAPI.getProvider().getPrimaryBaritone().getPlayerContext().player();
         HitResult local13_7_mde0f0ff6c8ebaff8 = local12_6_mde0f0ff6c8ebaff8.level()
            .clip(
               new ClipContext(
                  local9_3_mde0f0ff6c8ebaff8.add(local11_5_mde0f0ff6c8ebaff8),
                  local10_4_mde0f0ff6c8ebaff8.add(local11_5_mde0f0ff6c8ebaff8),
                  ClipContext.Block.OUTLINE,
                  ClipContext.Fluid.NONE,
                  local12_6_mde0f0ff6c8ebaff8
               )
            );
         if (local13_7_mde0f0ff6c8ebaff8 != null && local13_7_mde0f0ff6c8ebaff8.getType() == HitResult.Type.BLOCK) {
            this.currentMouseOver = ((BlockHitResult)local13_7_mde0f0ff6c8ebaff8).getBlockPos();
         }
      }
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public boolean mouseClicked(double arg0_m2eb45be455606ac9, double arg1_m2eb45be455606ac9, int arg2_m2eb45be455606ac9) {
      this.clickStart = this.currentMouseOver;
      return super.mouseClicked(arg0_m2eb45be455606ac9, arg1_m2eb45be455606ac9, arg2_m2eb45be455606ac9);
   }

   private Vec3 toWorld(double arg0_mdc641d5099993a83, double arg1_mdc641d5099993a83, double arg2_mdc641d5099993a83) {
      if (this.projectionViewMatrix == null) {
         return null;
      }

      arg0_mdc641d5099993a83 /= mc.getWindow().getWidth();
      arg1_mdc641d5099993a83 /= mc.getWindow().getHeight();
      arg0_mdc641d5099993a83 = arg0_mdc641d5099993a83 * 2.0 - 1.0;
      arg1_mdc641d5099993a83 = arg1_mdc641d5099993a83 * 2.0 - 1.0;
      Vector4f local7_2_mdc641d5099993a83 = new Vector4f((float)arg0_mdc641d5099993a83, (float)arg1_mdc641d5099993a83, (float)arg2_mdc641d5099993a83, 1.0F);
      this.projectionViewMatrix.transform(local7_2_mdc641d5099993a83);
      if (local7_2_mdc641d5099993a83.w() == 0.0F) {
         return null;
      }

      local7_2_mdc641d5099993a83.mul(1.0F / local7_2_mdc641d5099993a83.w());
      return new Vec3(local7_2_mdc641d5099993a83.x(), local7_2_mdc641d5099993a83.y(), local7_2_mdc641d5099993a83.z());
   }

   @Override
   public boolean mouseReleased(double arg0_mb2ae1bedb14262b9, double arg1_mb2ae1bedb14262b9, int arg2_mb2ae1bedb14262b9) {
      if (this.currentMouseOver != null) {
         if (arg2_mb2ae1bedb14262b9 == 0) {
            if (this.clickStart != null && !this.clickStart.equals(this.currentMouseOver)) {
               BaritoneAPI.getProvider().getPrimaryBaritone().getSelectionManager().removeAllSelections();
               BaritoneAPI.getProvider()
                  .getPrimaryBaritone()
                  .getSelectionManager()
                  .addSelection(BetterBlockPos.from(this.clickStart), BetterBlockPos.from(this.currentMouseOver));
               MutableComponent local6_1_mb2ae1bedb14262b9 = Component.literal("Selection made! For usage: " + Baritone.settings().prefix.value + "help sel");
               local6_1_mb2ae1bedb14262b9.setStyle(
                  local6_1_mb2ae1bedb14262b9.getStyle()
                     .withColor(ChatFormatting.WHITE)
                     .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, IBaritoneChatControl.FORCE_COMMAND_PREFIX + "help sel"))
               );
               Helper.HELPER.logDirect(local6_1_mb2ae1bedb14262b9);
               this.clickStart = null;
            } else {
               BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalBlock(this.currentMouseOver));
            }
         } else if (arg2_mb2ae1bedb14262b9 == 1) {
            BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalBlock(this.currentMouseOver.above()));
         }
      }

      this.clickStart = null;
      return super.mouseReleased(arg0_mb2ae1bedb14262b9, arg1_mb2ae1bedb14262b9, arg2_mb2ae1bedb14262b9);
   }

   public GuiClick() {
      super(Component.literal("CLICK"));
   }
}
