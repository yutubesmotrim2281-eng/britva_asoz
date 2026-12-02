package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LightDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;
   private static final int MAX_RENDER_DIST = 10;

   @Override
   public void render(
      PoseStack arg0_ma315054ae291f53e,
      MultiBufferSource arg1_ma315054ae291f53e,
      double arg2_ma315054ae291f53e,
      double arg3_ma315054ae291f53e,
      double arg4_ma315054ae291f53e
   ) {
      Level local9_1_ma315054ae291f53e = this.minecraft.level;
      BlockPos local10_2_ma315054ae291f53e = BlockPos.containing(arg2_ma315054ae291f53e, arg3_ma315054ae291f53e, arg4_ma315054ae291f53e);
      LongSet local11_3_ma315054ae291f53e = new LongOpenHashSet();

      for (BlockPos local13_5_ma315054ae291f53e : BlockPos.betweenClosed(
         local10_2_ma315054ae291f53e.offset(-10, -10, -10), local10_2_ma315054ae291f53e.offset(10, 10, 10)
      )) {
         int local14_6_ma315054ae291f53e = local9_1_ma315054ae291f53e.getBrightness(LightLayer.SKY, local13_5_ma315054ae291f53e);
         float local15_7_ma315054ae291f53e = (15 - local14_6_ma315054ae291f53e) / 15.0F * 0.5F + 0.16F;
         int local16_8_ma315054ae291f53e = Mth.hsvToRgb(local15_7_ma315054ae291f53e, 0.9F, 0.9F);
         long local17_9_ma315054ae291f53e = SectionPos.blockToSection(local13_5_ma315054ae291f53e.asLong());
         if (local11_3_ma315054ae291f53e.add(local17_9_ma315054ae291f53e)) {
            DebugRenderer.renderFloatingText(
               arg0_ma315054ae291f53e,
               arg1_ma315054ae291f53e,
               local9_1_ma315054ae291f53e.getChunkSource().getLightEngine().getDebugData(LightLayer.SKY, SectionPos.of(local17_9_ma315054ae291f53e)),
               SectionPos.sectionToBlockCoord(SectionPos.x(local17_9_ma315054ae291f53e), 8),
               SectionPos.sectionToBlockCoord(SectionPos.y(local17_9_ma315054ae291f53e), 8),
               SectionPos.sectionToBlockCoord(SectionPos.z(local17_9_ma315054ae291f53e), 8),
               16711680,
               0.3F
            );
         }

         if (local14_6_ma315054ae291f53e != 15) {
            DebugRenderer.renderFloatingText(
               arg0_ma315054ae291f53e,
               arg1_ma315054ae291f53e,
               String.valueOf(local14_6_ma315054ae291f53e),
               local13_5_ma315054ae291f53e.getX() + 0.5,
               local13_5_ma315054ae291f53e.getY() + 0.25,
               local13_5_ma315054ae291f53e.getZ() + 0.5,
               local16_8_ma315054ae291f53e
            );
         }
      }
   }

   public LightDebugRenderer(Minecraft arg0_m0d67ae7dba2f0abd) {
      this.minecraft = arg0_m0d67ae7dba2f0abd;
   }
}
