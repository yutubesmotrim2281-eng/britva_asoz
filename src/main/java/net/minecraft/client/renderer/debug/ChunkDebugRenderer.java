package net.minecraft.client.renderer.debug;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChunkDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   final Minecraft minecraft;
   private double lastUpdateTime = Double.MIN_VALUE;
   private final int radius = 12;
   @Nullable
   private ChunkDebugRenderer.ChunkData data;

   public ChunkDebugRenderer(Minecraft arg0_m894a28b9cc9544db) {
      this.minecraft = arg0_m894a28b9cc9544db;
   }

   @Override
   public void render(
      PoseStack arg0_m11b80728fe018499,
      MultiBufferSource arg1_m11b80728fe018499,
      double arg2_m11b80728fe018499,
      double arg3_m11b80728fe018499,
      double arg4_m11b80728fe018499
   ) {
      double local9_1_m11b80728fe018499 = Util.getNanos();
      if (local9_1_m11b80728fe018499 - this.lastUpdateTime > 3.0E9) {
         this.lastUpdateTime = local9_1_m11b80728fe018499;
         IntegratedServer local11_2_m11b80728fe018499 = this.minecraft.getSingleplayerServer();
         if (local11_2_m11b80728fe018499 != null) {
            this.data = new ChunkDebugRenderer.ChunkData(local11_2_m11b80728fe018499, arg2_m11b80728fe018499, arg4_m11b80728fe018499);
         } else {
            this.data = null;
         }
      }

      if (this.data != null) {
         Map<ChunkPos, String> local11_5_m11b80728fe018499 = this.data.serverData.getNow(null);
         double local12_6_m11b80728fe018499 = this.minecraft.gameRenderer.getMainCamera().getPosition().y * 0.85;

         for (Entry<ChunkPos, String> local15_8_m11b80728fe018499 : this.data.clientData.entrySet()) {
            ChunkPos local16_9_m11b80728fe018499 = local15_8_m11b80728fe018499.getKey();
            String local17_10_m11b80728fe018499 = local15_8_m11b80728fe018499.getValue();
            if (local11_5_m11b80728fe018499 != null) {
               local17_10_m11b80728fe018499 = local17_10_m11b80728fe018499 + local11_5_m11b80728fe018499.get(local16_9_m11b80728fe018499);
            }

            String[] local18_12_m11b80728fe018499 = local17_10_m11b80728fe018499.split("\n");
            int local19_13_m11b80728fe018499 = 0;

            for (String local23_15_m11b80728fe018499 : local18_12_m11b80728fe018499) {
               DebugRenderer.renderFloatingText(
                  arg0_m11b80728fe018499,
                  arg1_m11b80728fe018499,
                  local23_15_m11b80728fe018499,
                  SectionPos.sectionToBlockCoord(local16_9_m11b80728fe018499.x, 8),
                  local12_6_m11b80728fe018499 + local19_13_m11b80728fe018499,
                  SectionPos.sectionToBlockCoord(local16_9_m11b80728fe018499.z, 8),
                  -1,
                  0.15F,
                  true,
                  0.0F,
                  true
               );
               local19_13_m11b80728fe018499 -= 2;
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   final class ChunkData {
      final Map<ChunkPos, String> clientData;
      final CompletableFuture<Map<ChunkPos, String>> serverData;

      ChunkData(IntegratedServer arg1_m2b3b8dab8c1cbed8, double arg2_m2b3b8dab8c1cbed8, double arg3_m2b3b8dab8c1cbed8) {
         ClientLevel local7_1_m2b3b8dab8c1cbed8 = ChunkDebugRenderer.this.minecraft.level;
         ResourceKey<Level> local8_2_m2b3b8dab8c1cbed8 = local7_1_m2b3b8dab8c1cbed8.dimension();
         int local9_3_m2b3b8dab8c1cbed8 = SectionPos.posToSectionCoord(arg2_m2b3b8dab8c1cbed8);
         int local10_4_m2b3b8dab8c1cbed8 = SectionPos.posToSectionCoord(arg3_m2b3b8dab8c1cbed8);
         Builder<ChunkPos, String> local11_5_m2b3b8dab8c1cbed8 = ImmutableMap.builder();
         ClientChunkCache local12_6_m2b3b8dab8c1cbed8 = local7_1_m2b3b8dab8c1cbed8.getChunkSource();

         for (int local13_7_m2b3b8dab8c1cbed8 = local9_3_m2b3b8dab8c1cbed8 - 12;
            local13_7_m2b3b8dab8c1cbed8 <= local9_3_m2b3b8dab8c1cbed8 + 12;
            local13_7_m2b3b8dab8c1cbed8++
         ) {
            for (int local14_8_m2b3b8dab8c1cbed8 = local10_4_m2b3b8dab8c1cbed8 - 12;
               local14_8_m2b3b8dab8c1cbed8 <= local10_4_m2b3b8dab8c1cbed8 + 12;
               local14_8_m2b3b8dab8c1cbed8++
            ) {
               ChunkPos local15_9_m2b3b8dab8c1cbed8 = new ChunkPos(local13_7_m2b3b8dab8c1cbed8, local14_8_m2b3b8dab8c1cbed8);
               String local16_10_m2b3b8dab8c1cbed8 = "";
               LevelChunk local17_11_m2b3b8dab8c1cbed8 = local12_6_m2b3b8dab8c1cbed8.getChunk(local13_7_m2b3b8dab8c1cbed8, local14_8_m2b3b8dab8c1cbed8, false);
               local16_10_m2b3b8dab8c1cbed8 = local16_10_m2b3b8dab8c1cbed8 + "Client: ";
               if (local17_11_m2b3b8dab8c1cbed8 == null) {
                  local16_10_m2b3b8dab8c1cbed8 = local16_10_m2b3b8dab8c1cbed8 + "0n/a\n";
               } else {
                  local16_10_m2b3b8dab8c1cbed8 = local16_10_m2b3b8dab8c1cbed8 + (local17_11_m2b3b8dab8c1cbed8.isEmpty() ? " E" : "");
                  local16_10_m2b3b8dab8c1cbed8 = local16_10_m2b3b8dab8c1cbed8 + "\n";
               }

               local11_5_m2b3b8dab8c1cbed8.put(local15_9_m2b3b8dab8c1cbed8, local16_10_m2b3b8dab8c1cbed8);
            }
         }

         this.clientData = local11_5_m2b3b8dab8c1cbed8.build();
         this.serverData = arg1_m2b3b8dab8c1cbed8.submit(
            () -> {
               ServerLevel local4_1_mc70b8676035eb9d1 = arg1_m2b3b8dab8c1cbed8.getLevel(local8_2_m2b3b8dab8c1cbed8);
               if (local4_1_mc70b8676035eb9d1 == null) {
                  return ImmutableMap.of();
               }

               Builder<ChunkPos, String> local5_3_mc70b8676035eb9d1 = ImmutableMap.builder();
               ServerChunkCache local6_4_mc70b8676035eb9d1 = local4_1_mc70b8676035eb9d1.getChunkSource();

               for (int local7_5_mc70b8676035eb9d1 = local9_3_m2b3b8dab8c1cbed8 - 12;
                  local7_5_mc70b8676035eb9d1 <= local9_3_m2b3b8dab8c1cbed8 + 12;
                  local7_5_mc70b8676035eb9d1++
               ) {
                  for (int local8_6_mc70b8676035eb9d1 = local10_4_m2b3b8dab8c1cbed8 - 12;
                     local8_6_mc70b8676035eb9d1 <= local10_4_m2b3b8dab8c1cbed8 + 12;
                     local8_6_mc70b8676035eb9d1++
                  ) {
                     ChunkPos local9_7_mc70b8676035eb9d1 = new ChunkPos(local7_5_mc70b8676035eb9d1, local8_6_mc70b8676035eb9d1);
                     local5_3_mc70b8676035eb9d1.put(
                        local9_7_mc70b8676035eb9d1, "Server: " + local6_4_mc70b8676035eb9d1.getChunkDebugData(local9_7_mc70b8676035eb9d1)
                     );
                  }
               }

               return local5_3_mc70b8676035eb9d1.build();
            }
         );
      }
   }
}
