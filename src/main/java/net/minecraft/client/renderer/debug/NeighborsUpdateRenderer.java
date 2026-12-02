package net.minecraft.client.renderer.debug;

import com.google.common.collect.Maps;
import com.google.common.collect.Ordering;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class NeighborsUpdateRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;
   private final Map<Long, Map<BlockPos, Integer>> lastUpdate = Maps.newTreeMap(Ordering.natural().reverse());

   public void addUpdate(long arg0_ma3b76f919a261b51, BlockPos arg1_ma3b76f919a261b51) {
      Map<BlockPos, Integer> local4_1_ma3b76f919a261b51 = this.lastUpdate.computeIfAbsent(arg0_ma3b76f919a261b51, arg0_m22b31c1bc1a80a14 -> Maps.newHashMap());
      int local5_2_ma3b76f919a261b51 = local4_1_ma3b76f919a261b51.getOrDefault(arg1_ma3b76f919a261b51, 0);
      local4_1_ma3b76f919a261b51.put(arg1_ma3b76f919a261b51, local5_2_ma3b76f919a261b51 + 1);
   }

   NeighborsUpdateRenderer(Minecraft arg0_mf2715fe925557a98) {
      this.minecraft = arg0_mf2715fe925557a98;
   }

   @Override
   public void render(
      PoseStack arg0_m78ab6227514c0130,
      MultiBufferSource arg1_m78ab6227514c0130,
      double arg2_m78ab6227514c0130,
      double arg3_m78ab6227514c0130,
      double arg4_m78ab6227514c0130
   ) {
      long local9_1_m78ab6227514c0130 = this.minecraft.level.getGameTime();
      int local11_2_m78ab6227514c0130 = 200;
      double local12_3_m78ab6227514c0130 = 0.0025;
      Set<BlockPos> local14_4_m78ab6227514c0130 = Sets.newHashSet();
      Map<BlockPos, Integer> local15_5_m78ab6227514c0130 = Maps.newHashMap();
      VertexConsumer local16_6_m78ab6227514c0130 = arg1_m78ab6227514c0130.getBuffer(RenderType.lines());
      Iterator<Entry<Long, Map<BlockPos, Integer>>> local17_7_m78ab6227514c0130 = this.lastUpdate.entrySet().iterator();

      while (local17_7_m78ab6227514c0130.hasNext()) {
         Entry<Long, Map<BlockPos, Integer>> local18_8_m78ab6227514c0130 = local17_7_m78ab6227514c0130.next();
         Long local19_9_m78ab6227514c0130 = local18_8_m78ab6227514c0130.getKey();
         Map<BlockPos, Integer> local20_10_m78ab6227514c0130 = local18_8_m78ab6227514c0130.getValue();
         long local21_11_m78ab6227514c0130 = local9_1_m78ab6227514c0130 - local19_9_m78ab6227514c0130;
         if (local21_11_m78ab6227514c0130 > 200L) {
            local17_7_m78ab6227514c0130.remove();
         } else {
            for (Entry<BlockPos, Integer> local24_14_m78ab6227514c0130 : local20_10_m78ab6227514c0130.entrySet()) {
               BlockPos local25_15_m78ab6227514c0130 = local24_14_m78ab6227514c0130.getKey();
               Integer local26_16_m78ab6227514c0130 = local24_14_m78ab6227514c0130.getValue();
               if (local14_4_m78ab6227514c0130.add(local25_15_m78ab6227514c0130)) {
                  AABB local27_17_m78ab6227514c0130 = new AABB(BlockPos.ZERO)
                     .inflate(0.002)
                     .deflate(0.0025 * local21_11_m78ab6227514c0130)
                     .move(local25_15_m78ab6227514c0130.getX(), local25_15_m78ab6227514c0130.getY(), local25_15_m78ab6227514c0130.getZ())
                     .move(-arg2_m78ab6227514c0130, -arg3_m78ab6227514c0130, -arg4_m78ab6227514c0130);
                  ShapeRenderer.renderLineBox(
                     arg0_m78ab6227514c0130,
                     local16_6_m78ab6227514c0130,
                     local27_17_m78ab6227514c0130.minX,
                     local27_17_m78ab6227514c0130.minY,
                     local27_17_m78ab6227514c0130.minZ,
                     local27_17_m78ab6227514c0130.maxX,
                     local27_17_m78ab6227514c0130.maxY,
                     local27_17_m78ab6227514c0130.maxZ,
                     1.0F,
                     1.0F,
                     1.0F,
                     1.0F
                  );
                  local15_5_m78ab6227514c0130.put(local25_15_m78ab6227514c0130, local26_16_m78ab6227514c0130);
               }
            }
         }
      }

      for (Entry<BlockPos, Integer> local19_22_m78ab6227514c0130 : local15_5_m78ab6227514c0130.entrySet()) {
         BlockPos local20_23_m78ab6227514c0130 = local19_22_m78ab6227514c0130.getKey();
         Integer local21_24_m78ab6227514c0130 = local19_22_m78ab6227514c0130.getValue();
         DebugRenderer.renderFloatingText(
            arg0_m78ab6227514c0130,
            arg1_m78ab6227514c0130,
            String.valueOf(local21_24_m78ab6227514c0130),
            local20_23_m78ab6227514c0130.getX(),
            local20_23_m78ab6227514c0130.getY(),
            local20_23_m78ab6227514c0130.getZ(),
            -1
         );
      }
   }
}
