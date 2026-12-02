package baritone.cache;

import baritone.api.utils.BlockUtils;
import baritone.utils.pathing.PathingBlockType;
import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;

public final class CachedChunk {
   public static final ImmutableSet<Block> BLOCKS_TO_KEEP_TRACK_OF = ImmutableSet.of(
      Blocks.ENDER_CHEST,
      Blocks.FURNACE,
      Blocks.CHEST,
      Blocks.TRAPPED_CHEST,
      Blocks.END_PORTAL,
      Blocks.END_PORTAL_FRAME,
      Blocks.SPAWNER,
      Blocks.BARRIER,
      Blocks.OBSERVER,
      Blocks.WHITE_SHULKER_BOX,
      Blocks.ORANGE_SHULKER_BOX,
      Blocks.MAGENTA_SHULKER_BOX,
      Blocks.LIGHT_BLUE_SHULKER_BOX,
      Blocks.YELLOW_SHULKER_BOX,
      Blocks.LIME_SHULKER_BOX,
      Blocks.PINK_SHULKER_BOX,
      Blocks.GRAY_SHULKER_BOX,
      Blocks.LIGHT_GRAY_SHULKER_BOX,
      Blocks.CYAN_SHULKER_BOX,
      Blocks.PURPLE_SHULKER_BOX,
      Blocks.BLUE_SHULKER_BOX,
      Blocks.BROWN_SHULKER_BOX,
      Blocks.GREEN_SHULKER_BOX,
      Blocks.RED_SHULKER_BOX,
      Blocks.BLACK_SHULKER_BOX,
      Blocks.NETHER_PORTAL,
      Blocks.HOPPER,
      Blocks.BEACON,
      Blocks.BREWING_STAND,
      Blocks.CREEPER_HEAD,
      Blocks.CREEPER_WALL_HEAD,
      Blocks.DRAGON_HEAD,
      Blocks.DRAGON_WALL_HEAD,
      Blocks.PLAYER_HEAD,
      Blocks.PLAYER_WALL_HEAD,
      Blocks.ZOMBIE_HEAD,
      Blocks.ZOMBIE_WALL_HEAD,
      Blocks.SKELETON_SKULL,
      Blocks.SKELETON_WALL_SKULL,
      Blocks.WITHER_SKELETON_SKULL,
      Blocks.WITHER_SKELETON_WALL_SKULL,
      Blocks.ENCHANTING_TABLE,
      Blocks.ANVIL,
      Blocks.WHITE_BED,
      Blocks.ORANGE_BED,
      Blocks.MAGENTA_BED,
      Blocks.LIGHT_BLUE_BED,
      Blocks.YELLOW_BED,
      Blocks.LIME_BED,
      Blocks.PINK_BED,
      Blocks.GRAY_BED,
      Blocks.LIGHT_GRAY_BED,
      Blocks.CYAN_BED,
      Blocks.PURPLE_BED,
      Blocks.BLUE_BED,
      Blocks.BROWN_BED,
      Blocks.GREEN_BED,
      Blocks.RED_BED,
      Blocks.BLACK_BED,
      Blocks.DRAGON_EGG,
      Blocks.JUKEBOX,
      Blocks.END_GATEWAY,
      Blocks.COBWEB,
      Blocks.NETHER_WART,
      Blocks.LADDER,
      Blocks.VINE
   );
   public final int height;
   public final int size;
   public final int sizeInBytes;
   public final int x;
   public final int z;
   private final BitSet data;
   private final Int2ObjectOpenHashMap<String> special;
   private final BlockState[] overview;
   private final int[] heightMap;
   private final Map<String, List<BlockPos>> specialBlockLocations;
   public final long cacheTimestamp;

   private void calculateHeightMap() {
      for (int local1_1_m3652a33ebeffc8bf = 0; local1_1_m3652a33ebeffc8bf < 16; local1_1_m3652a33ebeffc8bf++) {
         for (int local2_2_m3652a33ebeffc8bf = 0; local2_2_m3652a33ebeffc8bf < 16; local2_2_m3652a33ebeffc8bf++) {
            int local3_3_m3652a33ebeffc8bf = local1_1_m3652a33ebeffc8bf << 4 | local2_2_m3652a33ebeffc8bf;
            this.heightMap[local3_3_m3652a33ebeffc8bf] = 0;

            for (int local4_4_m3652a33ebeffc8bf = this.height; local4_4_m3652a33ebeffc8bf >= 0; local4_4_m3652a33ebeffc8bf--) {
               int local5_5_m3652a33ebeffc8bf = getPositionIndex(local2_2_m3652a33ebeffc8bf, local4_4_m3652a33ebeffc8bf, local1_1_m3652a33ebeffc8bf);
               if (this.data.get(local5_5_m3652a33ebeffc8bf) || this.data.get(local5_5_m3652a33ebeffc8bf + 1)) {
                  this.heightMap[local3_3_m3652a33ebeffc8bf] = local4_4_m3652a33ebeffc8bf;
                  break;
               }
            }
         }
      }
   }

   private PathingBlockType getType(int arg0_m007f85d48b856c03) {
      return PathingBlockType.fromBits(this.data.get(arg0_m007f85d48b856c03), this.data.get(arg0_m007f85d48b856c03 + 1));
   }

   public final byte[] toByteArray() {
      return this.data.toByteArray();
   }

   private void validateSize(BitSet arg0_mc33d0ccf29b49c3f) {
      if (arg0_mc33d0ccf29b49c3f.size() > this.size) {
         throw new IllegalArgumentException("BitSet of invalid length provided");
      }
   }

   public final Map<String, List<BlockPos>> getRelativeBlocks() {
      return this.specialBlockLocations;
   }

   public final BlockState[] getOverview() {
      return this.overview;
   }

   public final BlockState getBlock(int arg0_m6c10d9605eaff481, int arg1_m6c10d9605eaff481, int arg2_m6c10d9605eaff481, DimensionType arg3_m6c10d9605eaff481) {
      int local5_1_m6c10d9605eaff481 = getPositionIndex(arg0_m6c10d9605eaff481, arg1_m6c10d9605eaff481, arg2_m6c10d9605eaff481);
      PathingBlockType local6_2_m6c10d9605eaff481 = this.getType(local5_1_m6c10d9605eaff481);
      int local7_3_m6c10d9605eaff481 = arg2_m6c10d9605eaff481 << 4 | arg0_m6c10d9605eaff481;
      if (this.heightMap[local7_3_m6c10d9605eaff481] == arg1_m6c10d9605eaff481 && local6_2_m6c10d9605eaff481 != PathingBlockType.AVOID) {
         return this.overview[local7_3_m6c10d9605eaff481];
      }

      if (this.special != null) {
         String local8_5_m6c10d9605eaff481 = this.special.get(local5_1_m6c10d9605eaff481);
         if (local8_5_m6c10d9605eaff481 != null) {
            return BlockUtils.stringToBlockRequired(local8_5_m6c10d9605eaff481).defaultBlockState();
         }
      }

      if (local6_2_m6c10d9605eaff481 == PathingBlockType.SOLID) {
         if (arg1_m6c10d9605eaff481 == arg3_m6c10d9605eaff481.logicalHeight() - 1 && arg3_m6c10d9605eaff481.hasCeiling()) {
            return Blocks.BEDROCK.defaultBlockState();
         }

         if (arg1_m6c10d9605eaff481 < -59 && arg3_m6c10d9605eaff481.natural()) {
            return Blocks.OBSIDIAN.defaultBlockState();
         }
      }

      return ChunkPacker.pathingTypeToBlock(local6_2_m6c10d9605eaff481, arg3_m6c10d9605eaff481);
   }

   public static int sizeInBytes(int arg0_mdd76aa9f20ca4079) {
      return arg0_mdd76aa9f20ca4079 / 8;
   }

   CachedChunk(
      int arg0_m00482e0f0c4701a0,
      int arg1_m00482e0f0c4701a0,
      int arg2_m00482e0f0c4701a0,
      BitSet arg3_m00482e0f0c4701a0,
      BlockState[] arg4_m00482e0f0c4701a0,
      Map<String, List<BlockPos>> arg5_m00482e0f0c4701a0,
      long arg6_m00482e0f0c4701a0
   ) {
      this.size = size(arg2_m00482e0f0c4701a0);
      this.sizeInBytes = sizeInBytes(this.size);
      this.validateSize(arg3_m00482e0f0c4701a0);
      this.x = arg0_m00482e0f0c4701a0;
      this.z = arg1_m00482e0f0c4701a0;
      this.height = arg2_m00482e0f0c4701a0;
      this.data = arg3_m00482e0f0c4701a0;
      this.overview = arg4_m00482e0f0c4701a0;
      this.heightMap = new int[256];
      this.specialBlockLocations = arg5_m00482e0f0c4701a0;
      this.cacheTimestamp = arg6_m00482e0f0c4701a0;
      if (arg5_m00482e0f0c4701a0.isEmpty()) {
         this.special = null;
      } else {
         this.special = new Int2ObjectOpenHashMap<>();
         this.setSpecial();
      }

      this.calculateHeightMap();
   }

   public static int getPositionIndex(int arg0_m5f2409a063052bc5, int arg1_m5f2409a063052bc5, int arg2_m5f2409a063052bc5) {
      return arg0_m5f2409a063052bc5 << 1 | arg2_m5f2409a063052bc5 << 5 | arg1_m5f2409a063052bc5 << 9;
   }

   public static int size(int arg0_m512c9100f9cbb5f4) {
      return 512 * arg0_m512c9100f9cbb5f4;
   }

   private final void setSpecial() {
      for (Entry<String, List<BlockPos>> local2_2_mdcba8c04e901acac : this.specialBlockLocations.entrySet()) {
         for (BlockPos local4_4_mdcba8c04e901acac : local2_2_mdcba8c04e901acac.getValue()) {
            this.special
               .put(
                  getPositionIndex(local4_4_mdcba8c04e901acac.getX(), local4_4_mdcba8c04e901acac.getY(), local4_4_mdcba8c04e901acac.getZ()),
                  local2_2_mdcba8c04e901acac.getKey()
               );
         }
      }
   }

   public final ArrayList<BlockPos> getAbsoluteBlocks(String arg0_m8e6cd2d167697578) {
      if (this.specialBlockLocations.get(arg0_m8e6cd2d167697578) == null) {
         return null;
      }

      ArrayList<BlockPos> local2_2_m8e6cd2d167697578 = new ArrayList<>();

      for (BlockPos local4_4_m8e6cd2d167697578 : this.specialBlockLocations.get(arg0_m8e6cd2d167697578)) {
         local2_2_m8e6cd2d167697578.add(
            new BlockPos(local4_4_m8e6cd2d167697578.getX() + this.x * 16, local4_4_m8e6cd2d167697578.getY(), local4_4_m8e6cd2d167697578.getZ() + this.z * 16)
         );
      }

      return local2_2_m8e6cd2d167697578;
   }
}
