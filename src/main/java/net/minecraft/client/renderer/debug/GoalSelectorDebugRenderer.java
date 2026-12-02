package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.GoalDebugPayload;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GoalSelectorDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final int MAX_RENDER_DIST = 160;
   private final Minecraft minecraft;
   private final Int2ObjectMap<GoalSelectorDebugRenderer.EntityGoalInfo> goalSelectors = new Int2ObjectOpenHashMap<>();

   @Override
   public void render(
      PoseStack arg0_m3547dcc0de0cf5a3,
      MultiBufferSource arg1_m3547dcc0de0cf5a3,
      double arg2_m3547dcc0de0cf5a3,
      double arg3_m3547dcc0de0cf5a3,
      double arg4_m3547dcc0de0cf5a3
   ) {
      Camera local9_1_m3547dcc0de0cf5a3 = this.minecraft.gameRenderer.getMainCamera();
      BlockPos local10_2_m3547dcc0de0cf5a3 = BlockPos.containing(local9_1_m3547dcc0de0cf5a3.getPosition().x, 0.0, local9_1_m3547dcc0de0cf5a3.getPosition().z);

      for (GoalSelectorDebugRenderer.EntityGoalInfo local12_4_m3547dcc0de0cf5a3 : this.goalSelectors.values()) {
         BlockPos local13_5_m3547dcc0de0cf5a3 = local12_4_m3547dcc0de0cf5a3.entityPos;
         if (local10_2_m3547dcc0de0cf5a3.closerThan(local13_5_m3547dcc0de0cf5a3, 160.0)) {
            for (int local14_6_m3547dcc0de0cf5a3 = 0; local14_6_m3547dcc0de0cf5a3 < local12_4_m3547dcc0de0cf5a3.goals.size(); local14_6_m3547dcc0de0cf5a3++) {
               GoalDebugPayload.DebugGoal local15_7_m3547dcc0de0cf5a3 = local12_4_m3547dcc0de0cf5a3.goals.get(local14_6_m3547dcc0de0cf5a3);
               double local16_8_m3547dcc0de0cf5a3 = local13_5_m3547dcc0de0cf5a3.getX() + 0.5;
               double local18_9_m3547dcc0de0cf5a3 = local13_5_m3547dcc0de0cf5a3.getY() + 2.0 + local14_6_m3547dcc0de0cf5a3 * 0.25;
               double local20_10_m3547dcc0de0cf5a3 = local13_5_m3547dcc0de0cf5a3.getZ() + 0.5;
               int local22_13_m3547dcc0de0cf5a3 = local15_7_m3547dcc0de0cf5a3.isRunning() ? -16711936 : -3355444;
               DebugRenderer.renderFloatingText(
                  arg0_m3547dcc0de0cf5a3,
                  arg1_m3547dcc0de0cf5a3,
                  local15_7_m3547dcc0de0cf5a3.name(),
                  local16_8_m3547dcc0de0cf5a3,
                  local18_9_m3547dcc0de0cf5a3,
                  local20_10_m3547dcc0de0cf5a3,
                  local22_13_m3547dcc0de0cf5a3
               );
            }
         }
      }
   }

   public void addGoalSelector(int arg0_mb9263829cc8696a1, BlockPos arg1_mb9263829cc8696a1, List<GoalDebugPayload.DebugGoal> arg2_mb9263829cc8696a1) {
      this.goalSelectors.put(arg0_mb9263829cc8696a1, new GoalSelectorDebugRenderer.EntityGoalInfo(arg1_mb9263829cc8696a1, arg2_mb9263829cc8696a1));
   }

   public void removeGoalSelector(int arg0_mab2fb4a1f0ec1de6) {
      this.goalSelectors.remove(arg0_mab2fb4a1f0ec1de6);
   }

   public GoalSelectorDebugRenderer(Minecraft arg0_m2ee2af8391b6dece) {
      this.minecraft = arg0_m2ee2af8391b6dece;
   }

   @Override
   public void clear() {
      this.goalSelectors.clear();
   }

   @OnlyIn(Dist.CLIENT)
   record EntityGoalInfo(BlockPos entityPos, List<GoalDebugPayload.DebugGoal> goals) {
   }
}
