package baritone.utils;

import baritone.Baritone;
import baritone.api.utils.IPlayerContext;
import baritone.cache.CachedRegion;
import baritone.cache.WorldData;
import baritone.utils.accessor.IClientChunkProvider;
import baritone.utils.pathing.BetterWorldBorder;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public class BlockStateInterface {
   private final ClientChunkCache provider;
   private final WorldData worldData;
   protected final Level world;
   public final BlockPos.MutableBlockPos isPassableBlockPos;
   public final BlockGetter access;
   public final BetterWorldBorder worldBorder;
   private LevelChunk prev = null;
   private CachedRegion prevCached = null;
   private final boolean useTheRealWorld;
   private static final BlockState AIR = Blocks.AIR.defaultBlockState();

   public BlockStateInterface(IPlayerContext arg0_m5c0713570f0b7b9d) {
      this(arg0_m5c0713570f0b7b9d, false);
   }

   public static BlockState getFromChunk(LevelChunk arg0_mae11357d9905b937, int arg1_mae11357d9905b937, int arg2_mae11357d9905b937, int arg3_mae11357d9905b937) {
      LevelChunkSection local4_1_mae11357d9905b937 = arg0_mae11357d9905b937.getSections()[arg2_mae11357d9905b937 >> 4];
      return local4_1_mae11357d9905b937.hasOnlyAir()
         ? AIR
         : local4_1_mae11357d9905b937.getBlockState(arg1_mae11357d9905b937 & 15, arg2_mae11357d9905b937 & 15, arg3_mae11357d9905b937 & 15);
   }

   public boolean isLoaded(int arg0_m7ce4624c69929949, int arg1_m7ce4624c69929949) {
      LevelChunk local3_1_m7ce4624c69929949 = this.prev;
      if (local3_1_m7ce4624c69929949 != null
         && local3_1_m7ce4624c69929949.getPos().x == arg0_m7ce4624c69929949 >> 4
         && local3_1_m7ce4624c69929949.getPos().z == arg1_m7ce4624c69929949 >> 4) {
         return true;
      }

      local3_1_m7ce4624c69929949 = this.provider.getChunk(arg0_m7ce4624c69929949 >> 4, arg1_m7ce4624c69929949 >> 4, ChunkStatus.FULL, false);
      if (local3_1_m7ce4624c69929949 != null && !local3_1_m7ce4624c69929949.isEmpty()) {
         this.prev = local3_1_m7ce4624c69929949;
         return true;
      }

      CachedRegion local4_4_m7ce4624c69929949 = this.prevCached;
      if (local4_4_m7ce4624c69929949 != null
         && local4_4_m7ce4624c69929949.getX() == arg0_m7ce4624c69929949 >> 9
         && local4_4_m7ce4624c69929949.getZ() == arg1_m7ce4624c69929949 >> 9) {
         return local4_4_m7ce4624c69929949.isCached(arg0_m7ce4624c69929949 & 511, arg1_m7ce4624c69929949 & 511);
      }

      if (this.worldData == null) {
         return false;
      }

      local4_4_m7ce4624c69929949 = this.worldData.cache.getRegion(arg0_m7ce4624c69929949 >> 9, arg1_m7ce4624c69929949 >> 9);
      if (local4_4_m7ce4624c69929949 == null) {
         return false;
      }

      this.prevCached = local4_4_m7ce4624c69929949;
      return local4_4_m7ce4624c69929949.isCached(arg0_m7ce4624c69929949 & 511, arg1_m7ce4624c69929949 & 511);
   }

   public static BlockState get(IPlayerContext arg0_me108a45cded7ea3a, BlockPos arg1_me108a45cded7ea3a) {
      return new BlockStateInterface(arg0_me108a45cded7ea3a).get0(arg1_me108a45cded7ea3a.getX(), arg1_me108a45cded7ea3a.getY(), arg1_me108a45cded7ea3a.getZ());
   }

   public static Block getBlock(IPlayerContext arg0_mb1a5c163fbca09ed, BlockPos arg1_mb1a5c163fbca09ed) {
      return get(arg0_mb1a5c163fbca09ed, arg1_mb1a5c163fbca09ed).getBlock();
   }

   public BlockState get0(BlockPos arg0_m79eded472e65099c) {
      return this.get0(arg0_m79eded472e65099c.getX(), arg0_m79eded472e65099c.getY(), arg0_m79eded472e65099c.getZ());
   }

   public BlockStateInterface(IPlayerContext arg0_m7631708eac1594fc, boolean arg1_m7631708eac1594fc) {
      this.world = arg0_m7631708eac1594fc.world();
      this.worldBorder = new BetterWorldBorder(this.world.getWorldBorder());
      this.worldData = (WorldData)arg0_m7631708eac1594fc.worldData();
      if (arg1_m7631708eac1594fc) {
         this.provider = ((IClientChunkProvider)this.world.getChunkSource()).createThreadSafeCopy();
      } else {
         this.provider = (ClientChunkCache)this.world.getChunkSource();
      }

      this.useTheRealWorld = !Baritone.settings().pathThroughCachedOnly.value;
      if (!arg0_m7631708eac1594fc.minecraft().isSameThread()) {
         throw new IllegalStateException("BlockStateInterface must be constructed on the main thread");
      }

      this.isPassableBlockPos = new BlockPos.MutableBlockPos();
      this.access = new BlockStateInterfaceAccessWrapper(this);
   }

   public BlockState get0(int arg0_m770dfefdc748b8c7, int arg1_m770dfefdc748b8c7, int arg2_m770dfefdc748b8c7) {
      arg1_m770dfefdc748b8c7 -= this.world.dimensionType().minY();
      if (arg1_m770dfefdc748b8c7 >= 0 && arg1_m770dfefdc748b8c7 < this.world.dimensionType().height()) {
         if (this.useTheRealWorld) {
            LevelChunk local4_3_m770dfefdc748b8c7 = this.prev;
            if (local4_3_m770dfefdc748b8c7 != null
               && local4_3_m770dfefdc748b8c7.getPos().x == arg0_m770dfefdc748b8c7 >> 4
               && local4_3_m770dfefdc748b8c7.getPos().z == arg2_m770dfefdc748b8c7 >> 4) {
               return getFromChunk(local4_3_m770dfefdc748b8c7, arg0_m770dfefdc748b8c7, arg1_m770dfefdc748b8c7, arg2_m770dfefdc748b8c7);
            }

            LevelChunk local5_5_m770dfefdc748b8c7 = this.provider.getChunk(arg0_m770dfefdc748b8c7 >> 4, arg2_m770dfefdc748b8c7 >> 4, ChunkStatus.FULL, false);
            if (local5_5_m770dfefdc748b8c7 != null && !local5_5_m770dfefdc748b8c7.isEmpty()) {
               this.prev = local5_5_m770dfefdc748b8c7;
               return getFromChunk(local5_5_m770dfefdc748b8c7, arg0_m770dfefdc748b8c7, arg1_m770dfefdc748b8c7, arg2_m770dfefdc748b8c7);
            }
         }

         CachedRegion local4_7_m770dfefdc748b8c7 = this.prevCached;
         if (local4_7_m770dfefdc748b8c7 == null
            || local4_7_m770dfefdc748b8c7.getX() != arg0_m770dfefdc748b8c7 >> 9
            || local4_7_m770dfefdc748b8c7.getZ() != arg2_m770dfefdc748b8c7 >> 9) {
            if (this.worldData == null) {
               return AIR;
            }

            CachedRegion local5_10_m770dfefdc748b8c7 = this.worldData.cache.getRegion(arg0_m770dfefdc748b8c7 >> 9, arg2_m770dfefdc748b8c7 >> 9);
            if (local5_10_m770dfefdc748b8c7 == null) {
               return AIR;
            }

            this.prevCached = local5_10_m770dfefdc748b8c7;
            local4_7_m770dfefdc748b8c7 = local5_10_m770dfefdc748b8c7;
         }

         BlockState local5_13_m770dfefdc748b8c7 = local4_7_m770dfefdc748b8c7.getBlock(
            arg0_m770dfefdc748b8c7 & 511, arg1_m770dfefdc748b8c7 + this.world.dimensionType().minY(), arg2_m770dfefdc748b8c7 & 511
         );
         return local5_13_m770dfefdc748b8c7 == null ? AIR : local5_13_m770dfefdc748b8c7;
      } else {
         return AIR;
      }
   }

   public boolean worldContainsLoadedChunk(int arg0_mf51ee61ba03299f2, int arg1_mf51ee61ba03299f2) {
      return this.provider.hasChunk(arg0_mf51ee61ba03299f2 >> 4, arg1_mf51ee61ba03299f2 >> 4);
   }
}
