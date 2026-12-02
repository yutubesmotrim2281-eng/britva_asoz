package baritone.cache;

import baritone.api.cache.ICachedWorld;
import baritone.api.cache.IWorldScanner;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.BlockOptionalMeta;
import baritone.api.utils.BlockOptionalMetaLookup;
import baritone.api.utils.IPlayerContext;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.BitStorage;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.GlobalPalette;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.SingleValuePalette;

public enum FasterWorldScanner implements IWorldScanner {
   INSTANCE;

   private static final BlockState[] PALETTE_REGISTRY_SENTINEL = new BlockState[0];

   @Override
   public List<BlockPos> scanChunkRadius(
      IPlayerContext arg0_md627c99a8cba4025,
      BlockOptionalMetaLookup arg1_md627c99a8cba4025,
      int arg2_md627c99a8cba4025,
      int arg3_md627c99a8cba4025,
      int arg4_md627c99a8cba4025
   ) {
      assert arg0_md627c99a8cba4025.world() != null;
      if (arg4_md627c99a8cba4025 < 0) {
         throw new IllegalArgumentException("chunkRange must be >= 0");
      } else {
         return this.scanChunksInternal(
            arg0_md627c99a8cba4025,
            arg1_md627c99a8cba4025,
            getChunkRange(arg0_md627c99a8cba4025.playerFeet().x >> 4, arg0_md627c99a8cba4025.playerFeet().z >> 4, arg4_md627c99a8cba4025),
            arg2_md627c99a8cba4025
         );
      }
   }

   @Override
   public List<BlockPos> scanChunk(
      IPlayerContext arg0_mff218d645428760a,
      BlockOptionalMetaLookup arg1_mff218d645428760a,
      ChunkPos arg2_mff218d645428760a,
      int arg3_mff218d645428760a,
      int arg4_mff218d645428760a
   ) {
      Stream<BlockPos> local6_1_mff218d645428760a = this.scanChunkInternal(arg0_mff218d645428760a, arg1_mff218d645428760a, arg2_mff218d645428760a);
      if (arg3_mff218d645428760a >= 0) {
         local6_1_mff218d645428760a = local6_1_mff218d645428760a.limit(arg3_mff218d645428760a);
      }

      return local6_1_mff218d645428760a.collect(Collectors.toList());
   }

   @Override
   public int repack(IPlayerContext arg0_m07794d6e55f12884) {
      return this.repack(arg0_m07794d6e55f12884, 40);
   }

   @Override
   public int repack(IPlayerContext arg0_mf0f337a209343e33, int arg1_mf0f337a209343e33) {
      if (arg0_mf0f337a209343e33.worldData() == null) {
         return 0;
      }

      ChunkSource local3_2_mf0f337a209343e33 = arg0_mf0f337a209343e33.world().getChunkSource();
      ICachedWorld local4_3_mf0f337a209343e33 = arg0_mf0f337a209343e33.worldData().getCachedWorld();
      BetterBlockPos local5_4_mf0f337a209343e33 = arg0_mf0f337a209343e33.playerFeet();
      int local6_5_mf0f337a209343e33 = local5_4_mf0f337a209343e33.getX() >> 4;
      int local7_6_mf0f337a209343e33 = local5_4_mf0f337a209343e33.getZ() >> 4;
      int local8_7_mf0f337a209343e33 = local6_5_mf0f337a209343e33 - arg1_mf0f337a209343e33;
      int local9_8_mf0f337a209343e33 = local7_6_mf0f337a209343e33 - arg1_mf0f337a209343e33;
      int local10_9_mf0f337a209343e33 = local6_5_mf0f337a209343e33 + arg1_mf0f337a209343e33;
      int local11_10_mf0f337a209343e33 = local7_6_mf0f337a209343e33 + arg1_mf0f337a209343e33;
      int local12_11_mf0f337a209343e33 = 0;

      for (int local13_12_mf0f337a209343e33 = local8_7_mf0f337a209343e33;
         local13_12_mf0f337a209343e33 <= local10_9_mf0f337a209343e33;
         local13_12_mf0f337a209343e33++
      ) {
         for (int local14_13_mf0f337a209343e33 = local9_8_mf0f337a209343e33;
            local14_13_mf0f337a209343e33 <= local11_10_mf0f337a209343e33;
            local14_13_mf0f337a209343e33++
         ) {
            LevelChunk local15_14_mf0f337a209343e33 = local3_2_mf0f337a209343e33.getChunk(local13_12_mf0f337a209343e33, local14_13_mf0f337a209343e33, false);
            if (local15_14_mf0f337a209343e33 != null && !local15_14_mf0f337a209343e33.isEmpty()) {
               local12_11_mf0f337a209343e33++;
               local4_3_mf0f337a209343e33.queueForPacking(local15_14_mf0f337a209343e33);
            }
         }
      }

      return local12_11_mf0f337a209343e33;
   }

   public static List<ChunkPos> getChunkRange(int arg0_m8e879ce70bc3011f, int arg1_m8e879ce70bc3011f, int arg2_m8e879ce70bc3011f) {
      List<ChunkPos> local3_1_m8e879ce70bc3011f = new ArrayList<>();
      local3_1_m8e879ce70bc3011f.add(new ChunkPos(arg0_m8e879ce70bc3011f, arg1_m8e879ce70bc3011f));

      for (int local4_2_m8e879ce70bc3011f = 1; local4_2_m8e879ce70bc3011f < arg2_m8e879ce70bc3011f; local4_2_m8e879ce70bc3011f++) {
         for (int local5_3_m8e879ce70bc3011f = 0; local5_3_m8e879ce70bc3011f <= local4_2_m8e879ce70bc3011f; local5_3_m8e879ce70bc3011f++) {
            local3_1_m8e879ce70bc3011f.add(
               new ChunkPos(arg0_m8e879ce70bc3011f - local5_3_m8e879ce70bc3011f, arg1_m8e879ce70bc3011f - local4_2_m8e879ce70bc3011f)
            );
            if (local5_3_m8e879ce70bc3011f != 0) {
               local3_1_m8e879ce70bc3011f.add(
                  new ChunkPos(arg0_m8e879ce70bc3011f + local5_3_m8e879ce70bc3011f, arg1_m8e879ce70bc3011f - local4_2_m8e879ce70bc3011f)
               );
               local3_1_m8e879ce70bc3011f.add(
                  new ChunkPos(arg0_m8e879ce70bc3011f - local5_3_m8e879ce70bc3011f, arg1_m8e879ce70bc3011f + local4_2_m8e879ce70bc3011f)
               );
            }

            local3_1_m8e879ce70bc3011f.add(
               new ChunkPos(arg0_m8e879ce70bc3011f + local5_3_m8e879ce70bc3011f, arg1_m8e879ce70bc3011f + local4_2_m8e879ce70bc3011f)
            );
            if (local5_3_m8e879ce70bc3011f != local4_2_m8e879ce70bc3011f) {
               local3_1_m8e879ce70bc3011f.add(
                  new ChunkPos(arg0_m8e879ce70bc3011f - local4_2_m8e879ce70bc3011f, arg1_m8e879ce70bc3011f - local5_3_m8e879ce70bc3011f)
               );
               local3_1_m8e879ce70bc3011f.add(
                  new ChunkPos(arg0_m8e879ce70bc3011f + local4_2_m8e879ce70bc3011f, arg1_m8e879ce70bc3011f - local5_3_m8e879ce70bc3011f)
               );
               if (local5_3_m8e879ce70bc3011f != 0) {
                  local3_1_m8e879ce70bc3011f.add(
                     new ChunkPos(arg0_m8e879ce70bc3011f - local4_2_m8e879ce70bc3011f, arg1_m8e879ce70bc3011f + local5_3_m8e879ce70bc3011f)
                  );
                  local3_1_m8e879ce70bc3011f.add(
                     new ChunkPos(arg0_m8e879ce70bc3011f + local4_2_m8e879ce70bc3011f, arg1_m8e879ce70bc3011f + local5_3_m8e879ce70bc3011f)
                  );
               }
            }
         }
      }

      return local3_1_m8e879ce70bc3011f;
   }

   private List<BlockPos> scanChunksInternal(
      IPlayerContext arg0_ma12c1307f4ca2c12, BlockOptionalMetaLookup arg1_ma12c1307f4ca2c12, List<ChunkPos> arg2_ma12c1307f4ca2c12, int arg3_ma12c1307f4ca2c12
   ) {
      assert arg0_ma12c1307f4ca2c12.world() != null;

      try {
         Stream<BlockPos> local5_2_ma12c1307f4ca2c12 = arg2_ma12c1307f4ca2c12.parallelStream()
            .flatMap(arg2_m80ec8f11349542b8 -> this.scanChunkInternal(arg0_ma12c1307f4ca2c12, arg1_ma12c1307f4ca2c12, arg2_m80ec8f11349542b8));
         if (arg3_ma12c1307f4ca2c12 >= 0) {
            local5_2_ma12c1307f4ca2c12 = local5_2_ma12c1307f4ca2c12.limit(arg3_ma12c1307f4ca2c12);
         }

         return local5_2_ma12c1307f4ca2c12.collect(Collectors.toList());
      } catch (Exception local5_6_ma12c1307f4ca2c12) {
         local5_6_ma12c1307f4ca2c12.printStackTrace();
         throw local5_6_ma12c1307f4ca2c12;
      }
   }

   private Stream<BlockPos> scanChunkInternal(
      IPlayerContext arg0_m47730442fdad5a89, BlockOptionalMetaLookup arg1_m47730442fdad5a89, ChunkPos arg2_m47730442fdad5a89
   ) {
      ChunkSource local4_1_m47730442fdad5a89 = arg0_m47730442fdad5a89.world().getChunkSource();
      if (!local4_1_m47730442fdad5a89.hasChunk(arg2_m47730442fdad5a89.x, arg2_m47730442fdad5a89.z)) {
         return Stream.empty();
      }

      long local5_3_m47730442fdad5a89 = (long)arg2_m47730442fdad5a89.x << 4;
      long local7_4_m47730442fdad5a89 = (long)arg2_m47730442fdad5a89.z << 4;
      int local9_5_m47730442fdad5a89 = arg0_m47730442fdad5a89.playerFeet().y - arg0_m47730442fdad5a89.world().getMinY() >> 4;
      return this.collectChunkSections(
            arg1_m47730442fdad5a89,
            local4_1_m47730442fdad5a89.getChunk(arg2_m47730442fdad5a89.x, arg2_m47730442fdad5a89.z, false),
            local5_3_m47730442fdad5a89,
            local7_4_m47730442fdad5a89,
            local9_5_m47730442fdad5a89
         )
         .stream();
   }

   private List<BlockPos> collectChunkSections(
      BlockOptionalMetaLookup arg0_mf647297b8cdc2b4d,
      LevelChunk arg1_mf647297b8cdc2b4d,
      long arg2_mf647297b8cdc2b4d,
      long arg3_mf647297b8cdc2b4d,
      int arg4_mf647297b8cdc2b4d
   ) {
      List<BlockPos> local8_1_mf647297b8cdc2b4d = new ArrayList<>();
      int local9_2_mf647297b8cdc2b4d = arg1_mf647297b8cdc2b4d.getMinY();
      LevelChunkSection[] local10_3_mf647297b8cdc2b4d = arg1_mf647297b8cdc2b4d.getSections();
      int local11_4_mf647297b8cdc2b4d = local10_3_mf647297b8cdc2b4d.length;
      int local12_5_mf647297b8cdc2b4d = arg4_mf647297b8cdc2b4d - 1;

      for (int local13_6_mf647297b8cdc2b4d = arg4_mf647297b8cdc2b4d;
         local12_5_mf647297b8cdc2b4d >= 0 || local13_6_mf647297b8cdc2b4d < local11_4_mf647297b8cdc2b4d;
         local12_5_mf647297b8cdc2b4d--
      ) {
         if (local13_6_mf647297b8cdc2b4d < local11_4_mf647297b8cdc2b4d) {
            this.visitSection(
               arg0_mf647297b8cdc2b4d,
               local10_3_mf647297b8cdc2b4d[local13_6_mf647297b8cdc2b4d],
               local8_1_mf647297b8cdc2b4d,
               arg2_mf647297b8cdc2b4d,
               local9_2_mf647297b8cdc2b4d + local13_6_mf647297b8cdc2b4d * 16,
               arg3_mf647297b8cdc2b4d
            );
         }

         if (local12_5_mf647297b8cdc2b4d >= 0) {
            this.visitSection(
               arg0_mf647297b8cdc2b4d,
               local10_3_mf647297b8cdc2b4d[local12_5_mf647297b8cdc2b4d],
               local8_1_mf647297b8cdc2b4d,
               arg2_mf647297b8cdc2b4d,
               local9_2_mf647297b8cdc2b4d + local12_5_mf647297b8cdc2b4d * 16,
               arg3_mf647297b8cdc2b4d
            );
         }

         local13_6_mf647297b8cdc2b4d++;
      }

      return local8_1_mf647297b8cdc2b4d;
   }

   private void visitSection(
      BlockOptionalMetaLookup arg0_m0db471649befbb63,
      LevelChunkSection arg1_m0db471649befbb63,
      List<BlockPos> arg2_m0db471649befbb63,
      long arg3_m0db471649befbb63,
      int arg4_m0db471649befbb63,
      long arg5_m0db471649befbb63
   ) {
      if (arg1_m0db471649befbb63 != null && !arg1_m0db471649befbb63.hasOnlyAir()) {
         PalettedContainer<BlockState> local9_3_m0db471649befbb63 = arg1_m0db471649befbb63.getStates();
         if (local9_3_m0db471649befbb63.getStorage() != null) {
            Palette<BlockState> local10_5_m0db471649befbb63 = local9_3_m0db471649befbb63.getPalette();
            if (local10_5_m0db471649befbb63 instanceof SingleValuePalette) {
               if (arg0_m0db471649befbb63.has(local10_5_m0db471649befbb63.valueFor(0))) {
                  for (int local11_6_m0db471649befbb63 = 0; local11_6_m0db471649befbb63 < 16; local11_6_m0db471649befbb63++) {
                     for (int local12_7_m0db471649befbb63 = 0; local12_7_m0db471649befbb63 < 16; local12_7_m0db471649befbb63++) {
                        for (int local13_8_m0db471649befbb63 = 0; local13_8_m0db471649befbb63 < 16; local13_8_m0db471649befbb63++) {
                           arg2_m0db471649befbb63.add(
                              new BlockPos(
                                 (int)arg3_m0db471649befbb63 + local11_6_m0db471649befbb63,
                                 arg4_m0db471649befbb63 + local12_7_m0db471649befbb63,
                                 (int)arg5_m0db471649befbb63 + local13_8_m0db471649befbb63
                              )
                           );
                        }
                     }
                  }
               }
            } else {
               boolean[] local11_13_m0db471649befbb63 = this.getIncludedFilterIndices(arg0_m0db471649befbb63, local10_5_m0db471649befbb63);
               if (local11_13_m0db471649befbb63.length != 0) {
                  BitStorage local12_15_m0db471649befbb63 = arg1_m0db471649befbb63.getStates().getStorage();
                  long[] local13_16_m0db471649befbb63 = local12_15_m0db471649befbb63.getRaw();
                  int local14_17_m0db471649befbb63 = local12_15_m0db471649befbb63.getSize();
                  int local15_18_m0db471649befbb63 = local12_15_m0db471649befbb63.getBits();
                  long local16_19_m0db471649befbb63 = (1L << local15_18_m0db471649befbb63) - 1L;
                  int local18_20_m0db471649befbb63 = 0;

                  for (int local19_21_m0db471649befbb63 = 0;
                     local18_20_m0db471649befbb63 < local13_16_m0db471649befbb63.length && local19_21_m0db471649befbb63 < local14_17_m0db471649befbb63;
                     local18_20_m0db471649befbb63++
                  ) {
                     long local20_22_m0db471649befbb63 = local13_16_m0db471649befbb63[local18_20_m0db471649befbb63];

                     for (int local22_23_m0db471649befbb63 = 0;
                        local22_23_m0db471649befbb63 <= 64 - local15_18_m0db471649befbb63 && local19_21_m0db471649befbb63 < local14_17_m0db471649befbb63;
                        local19_21_m0db471649befbb63++
                     ) {
                        int local23_24_m0db471649befbb63 = (int)(local20_22_m0db471649befbb63 >> local22_23_m0db471649befbb63 & local16_19_m0db471649befbb63);
                        if (local11_13_m0db471649befbb63[local23_24_m0db471649befbb63]) {
                           arg2_m0db471649befbb63.add(
                              new BlockPos(
                                 (int)arg3_m0db471649befbb63 + (local19_21_m0db471649befbb63 & 0xFF & 15),
                                 arg4_m0db471649befbb63 + (local19_21_m0db471649befbb63 >> 8),
                                 (int)arg5_m0db471649befbb63 + ((local19_21_m0db471649befbb63 & 0xFF) >> 4)
                              )
                           );
                        }

                        local22_23_m0db471649befbb63 += local15_18_m0db471649befbb63;
                     }
                  }
               }
            }
         }
      }
   }

   private boolean[] getIncludedFilterIndices(BlockOptionalMetaLookup arg0_m7f074263a9590fda, Palette<BlockState> arg1_m7f074263a9590fda) {
      boolean local3_1_m7f074263a9590fda = false;
      BlockState[] local4_2_m7f074263a9590fda = getPalette(arg1_m7f074263a9590fda);
      if (local4_2_m7f074263a9590fda == PALETTE_REGISTRY_SENTINEL) {
         return this.getIncludedFilterIndicesFromRegistry(arg0_m7f074263a9590fda);
      }

      int local5_4_m7f074263a9590fda = local4_2_m7f074263a9590fda.length;
      boolean[] local6_5_m7f074263a9590fda = new boolean[local5_4_m7f074263a9590fda];

      for (int local7_6_m7f074263a9590fda = 0; local7_6_m7f074263a9590fda < local5_4_m7f074263a9590fda; local7_6_m7f074263a9590fda++) {
         BlockState local8_7_m7f074263a9590fda = local4_2_m7f074263a9590fda[local7_6_m7f074263a9590fda];
         if (arg0_m7f074263a9590fda.has(local8_7_m7f074263a9590fda)) {
            local6_5_m7f074263a9590fda[local7_6_m7f074263a9590fda] = true;
            local3_1_m7f074263a9590fda = true;
         } else {
            local6_5_m7f074263a9590fda[local7_6_m7f074263a9590fda] = false;
         }
      }

      return !local3_1_m7f074263a9590fda ? new boolean[0] : local6_5_m7f074263a9590fda;
   }

   private boolean[] getIncludedFilterIndicesFromRegistry(BlockOptionalMetaLookup arg0_m3577371c3643315e) {
      boolean[] local2_1_m3577371c3643315e = new boolean[Block.BLOCK_STATE_REGISTRY.size()];

      for (BlockOptionalMeta local4_3_m3577371c3643315e : arg0_m3577371c3643315e.blocks()) {
         for (BlockState local6_5_m3577371c3643315e : local4_3_m3577371c3643315e.getAllBlockStates()) {
            local2_1_m3577371c3643315e[Block.BLOCK_STATE_REGISTRY.getId(local6_5_m3577371c3643315e)] = true;
         }
      }

      return local2_1_m3577371c3643315e;
   }

   private static BlockState[] getPalette(Palette<BlockState> arg0_m5f2e8f3ea670b418) {
      if (arg0_m5f2e8f3ea670b418 instanceof GlobalPalette) {
         return PALETTE_REGISTRY_SENTINEL;
      }

      FriendlyByteBuf local1_2_m5f2e8f3ea670b418 = new FriendlyByteBuf(Unpooled.buffer());
      arg0_m5f2e8f3ea670b418.write(local1_2_m5f2e8f3ea670b418);
      int local2_3_m5f2e8f3ea670b418 = local1_2_m5f2e8f3ea670b418.readVarInt();
      BlockState[] local3_4_m5f2e8f3ea670b418 = new BlockState[local2_3_m5f2e8f3ea670b418];

      for (int local4_5_m5f2e8f3ea670b418 = 0; local4_5_m5f2e8f3ea670b418 < local2_3_m5f2e8f3ea670b418; local4_5_m5f2e8f3ea670b418++) {
         BlockState local5_6_m5f2e8f3ea670b418 = Block.BLOCK_STATE_REGISTRY.byId(local1_2_m5f2e8f3ea670b418.readVarInt());
         assert local5_6_m5f2e8f3ea670b418 != null;
         local3_4_m5f2e8f3ea670b418[local4_5_m5f2e8f3ea670b418] = local5_6_m5f2e8f3ea670b418;
      }

      return local3_4_m5f2e8f3ea670b418;
   }
}
