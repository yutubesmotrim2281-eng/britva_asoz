package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class HeightMapRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;
   private static final int CHUNK_DIST = 2;
   private static final float BOX_HEIGHT = 0.09375F;

   @Override
   public void render(
      PoseStack arg0_m6ceb23fff71dce21,
      MultiBufferSource arg1_m6ceb23fff71dce21,
      double arg2_m6ceb23fff71dce21,
      double arg3_m6ceb23fff71dce21,
      double arg4_m6ceb23fff71dce21
   ) {
      LevelAccessor local9_1_m6ceb23fff71dce21 = this.minecraft.level;
      VertexConsumer local10_2_m6ceb23fff71dce21 = arg1_m6ceb23fff71dce21.getBuffer(RenderType.debugFilledBox());
      BlockPos local11_3_m6ceb23fff71dce21 = BlockPos.containing(arg2_m6ceb23fff71dce21, 0.0, arg4_m6ceb23fff71dce21);

      for (int local12_4_m6ceb23fff71dce21 = -2; local12_4_m6ceb23fff71dce21 <= 2; local12_4_m6ceb23fff71dce21++) {
         for (int local13_5_m6ceb23fff71dce21 = -2; local13_5_m6ceb23fff71dce21 <= 2; local13_5_m6ceb23fff71dce21++) {
            ChunkAccess local14_6_m6ceb23fff71dce21 = local9_1_m6ceb23fff71dce21.getChunk(
               local11_3_m6ceb23fff71dce21.offset(local12_4_m6ceb23fff71dce21 * 16, 0, local13_5_m6ceb23fff71dce21 * 16)
            );

            for (Entry<Heightmap.Types, Heightmap> local16_8_m6ceb23fff71dce21 : local14_6_m6ceb23fff71dce21.getHeightmaps()) {
               Heightmap.Types local17_9_m6ceb23fff71dce21 = local16_8_m6ceb23fff71dce21.getKey();
               ChunkPos local18_10_m6ceb23fff71dce21 = local14_6_m6ceb23fff71dce21.getPos();
               Vector3f local19_11_m6ceb23fff71dce21 = this.getColor(local17_9_m6ceb23fff71dce21);

               for (int local20_12_m6ceb23fff71dce21 = 0; local20_12_m6ceb23fff71dce21 < 16; local20_12_m6ceb23fff71dce21++) {
                  for (int local21_13_m6ceb23fff71dce21 = 0; local21_13_m6ceb23fff71dce21 < 16; local21_13_m6ceb23fff71dce21++) {
                     int local22_14_m6ceb23fff71dce21 = SectionPos.sectionToBlockCoord(local18_10_m6ceb23fff71dce21.x, local20_12_m6ceb23fff71dce21);
                     int local23_15_m6ceb23fff71dce21 = SectionPos.sectionToBlockCoord(local18_10_m6ceb23fff71dce21.z, local21_13_m6ceb23fff71dce21);
                     float local24_16_m6ceb23fff71dce21 = (float)(
                        local9_1_m6ceb23fff71dce21.getHeight(local17_9_m6ceb23fff71dce21, local22_14_m6ceb23fff71dce21, local23_15_m6ceb23fff71dce21)
                              + local17_9_m6ceb23fff71dce21.ordinal() * 0.09375F
                           - arg3_m6ceb23fff71dce21
                     );
                     ShapeRenderer.addChainedFilledBoxVertices(
                        arg0_m6ceb23fff71dce21,
                        local10_2_m6ceb23fff71dce21,
                        local22_14_m6ceb23fff71dce21 + 0.25F - arg2_m6ceb23fff71dce21,
                        local24_16_m6ceb23fff71dce21,
                        local23_15_m6ceb23fff71dce21 + 0.25F - arg4_m6ceb23fff71dce21,
                        local22_14_m6ceb23fff71dce21 + 0.75F - arg2_m6ceb23fff71dce21,
                        local24_16_m6ceb23fff71dce21 + 0.09375F,
                        local23_15_m6ceb23fff71dce21 + 0.75F - arg4_m6ceb23fff71dce21,
                        local19_11_m6ceb23fff71dce21.x(),
                        local19_11_m6ceb23fff71dce21.y(),
                        local19_11_m6ceb23fff71dce21.z(),
                        1.0F
                     );
                  }
               }
            }
         }
      }
   }

   private Vector3f getColor(Heightmap.Types arg0_meebba3a181d682c9) {
      return switch (arg0_meebba3a181d682c9) {
         case WORLD_SURFACE_WG -> new Vector3f(1.0F, 1.0F, 0.0F);
         case OCEAN_FLOOR_WG -> new Vector3f(1.0F, 0.0F, 1.0F);
         case WORLD_SURFACE -> new Vector3f(0.0F, 0.7F, 0.0F);
         case OCEAN_FLOOR -> new Vector3f(0.0F, 0.0F, 0.5F);
         case MOTION_BLOCKING -> new Vector3f(0.0F, 0.3F, 0.3F);
         case MOTION_BLOCKING_NO_LEAVES -> new Vector3f(0.0F, 0.5F, 0.5F);
      };
   }

   public HeightMapRenderer(Minecraft arg0_m3417150839e80f6b) {
      this.minecraft = arg0_m3417150839e80f6b;
   }
}
