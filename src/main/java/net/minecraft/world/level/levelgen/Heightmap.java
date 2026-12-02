package net.minecraft.world.level.levelgen;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.util.BitStorage;
import net.minecraft.util.Mth;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.slf4j.Logger;

public class Heightmap {
   private static final Logger LOGGER = LogUtils.getLogger();
   static final Predicate<BlockState> NOT_AIR = arg0_m864a2990833610ef -> !arg0_m864a2990833610ef.isAir();
   static final Predicate<BlockState> MATERIAL_MOTION_BLOCKING = BlockBehaviour.BlockStateBase::blocksMotion;
   private final BitStorage data;
   private final Predicate<BlockState> isOpaque;
   private final ChunkAccess chunk;

   public long[] getRawData() {
      return this.data.getRaw();
   }

   public void setRawData(ChunkAccess arg0_m8c5ec0394ada07b5, Heightmap.Types arg1_m8c5ec0394ada07b5, long[] arg2_m8c5ec0394ada07b5) {
      long[] local4_1_m8c5ec0394ada07b5 = this.data.getRaw();
      if (local4_1_m8c5ec0394ada07b5.length == arg2_m8c5ec0394ada07b5.length) {
         System.arraycopy(arg2_m8c5ec0394ada07b5, 0, local4_1_m8c5ec0394ada07b5, 0, arg2_m8c5ec0394ada07b5.length);
      } else {
         LOGGER.warn(
            "Ignoring heightmap data for chunk "
               + arg0_m8c5ec0394ada07b5.getPos()
               + ", size does not match; expected: "
               + local4_1_m8c5ec0394ada07b5.length
               + ", got: "
               + arg2_m8c5ec0394ada07b5.length
         );
         primeHeightmaps(arg0_m8c5ec0394ada07b5, EnumSet.of(arg1_m8c5ec0394ada07b5));
      }
   }

   public boolean update(int arg0_mbfbe236d71bc073c, int arg1_mbfbe236d71bc073c, int arg2_mbfbe236d71bc073c, BlockState arg3_mbfbe236d71bc073c) {
      int local5_1_mbfbe236d71bc073c = this.getFirstAvailable(arg0_mbfbe236d71bc073c, arg2_mbfbe236d71bc073c);
      if (arg1_mbfbe236d71bc073c <= local5_1_mbfbe236d71bc073c - 2) {
         return false;
      }

      if (this.isOpaque.test(arg3_mbfbe236d71bc073c)) {
         if (arg1_mbfbe236d71bc073c >= local5_1_mbfbe236d71bc073c) {
            this.setHeight(arg0_mbfbe236d71bc073c, arg2_mbfbe236d71bc073c, arg1_mbfbe236d71bc073c + 1);
            return true;
         }
      } else if (local5_1_mbfbe236d71bc073c - 1 == arg1_mbfbe236d71bc073c) {
         BlockPos.MutableBlockPos local6_4_mbfbe236d71bc073c = new BlockPos.MutableBlockPos();

         for (int local7_5_mbfbe236d71bc073c = arg1_mbfbe236d71bc073c - 1; local7_5_mbfbe236d71bc073c >= this.chunk.getMinY(); local7_5_mbfbe236d71bc073c--) {
            local6_4_mbfbe236d71bc073c.set(arg0_mbfbe236d71bc073c, local7_5_mbfbe236d71bc073c, arg2_mbfbe236d71bc073c);
            if (this.isOpaque.test(this.chunk.getBlockState(local6_4_mbfbe236d71bc073c))) {
               this.setHeight(arg0_mbfbe236d71bc073c, arg2_mbfbe236d71bc073c, local7_5_mbfbe236d71bc073c + 1);
               return true;
            }
         }

         this.setHeight(arg0_mbfbe236d71bc073c, arg2_mbfbe236d71bc073c, this.chunk.getMinY());
         return true;
      }

      return false;
   }

   private static int getIndex(int arg0_m878b7635bc66be42, int arg1_m878b7635bc66be42) {
      return arg0_m878b7635bc66be42 + arg1_m878b7635bc66be42 * 16;
   }

   private int getFirstAvailable(int arg0_m16655997bfcee5a7) {
      return this.data.get(arg0_m16655997bfcee5a7) + this.chunk.getMinY();
   }

   public int getFirstAvailable(int arg0_mf8793c40ee3e8273, int arg1_mf8793c40ee3e8273) {
      return this.getFirstAvailable(getIndex(arg0_mf8793c40ee3e8273, arg1_mf8793c40ee3e8273));
   }

   public static void primeHeightmaps(ChunkAccess arg0_me5c6434cedf7b51f, Set<Heightmap.Types> arg1_me5c6434cedf7b51f) {
      if (!arg1_me5c6434cedf7b51f.isEmpty()) {
         int local2_1_me5c6434cedf7b51f = arg1_me5c6434cedf7b51f.size();
         ObjectList<Heightmap> local3_2_me5c6434cedf7b51f = new ObjectArrayList<>(local2_1_me5c6434cedf7b51f);
         ObjectListIterator<Heightmap> local4_3_me5c6434cedf7b51f = local3_2_me5c6434cedf7b51f.iterator();
         int local5_4_me5c6434cedf7b51f = arg0_me5c6434cedf7b51f.getHighestSectionPosition() + 16;
         BlockPos.MutableBlockPos local6_5_me5c6434cedf7b51f = new BlockPos.MutableBlockPos();

         for (int local7_6_me5c6434cedf7b51f = 0; local7_6_me5c6434cedf7b51f < 16; local7_6_me5c6434cedf7b51f++) {
            for (int local8_7_me5c6434cedf7b51f = 0; local8_7_me5c6434cedf7b51f < 16; local8_7_me5c6434cedf7b51f++) {
               for (Heightmap.Types local10_9_me5c6434cedf7b51f : arg1_me5c6434cedf7b51f) {
                  local3_2_me5c6434cedf7b51f.add(arg0_me5c6434cedf7b51f.getOrCreateHeightmapUnprimed(local10_9_me5c6434cedf7b51f));
               }

               for (int local9_12_me5c6434cedf7b51f = local5_4_me5c6434cedf7b51f - 1;
                  local9_12_me5c6434cedf7b51f >= arg0_me5c6434cedf7b51f.getMinY();
                  local9_12_me5c6434cedf7b51f--
               ) {
                  local6_5_me5c6434cedf7b51f.set(local7_6_me5c6434cedf7b51f, local9_12_me5c6434cedf7b51f, local8_7_me5c6434cedf7b51f);
                  BlockState local10_13_me5c6434cedf7b51f = arg0_me5c6434cedf7b51f.getBlockState(local6_5_me5c6434cedf7b51f);
                  if (!local10_13_me5c6434cedf7b51f.is(Blocks.AIR)) {
                     while (local4_3_me5c6434cedf7b51f.hasNext()) {
                        Heightmap local11_15_me5c6434cedf7b51f = local4_3_me5c6434cedf7b51f.next();
                        if (local11_15_me5c6434cedf7b51f.isOpaque.test(local10_13_me5c6434cedf7b51f)) {
                           local11_15_me5c6434cedf7b51f.setHeight(local7_6_me5c6434cedf7b51f, local8_7_me5c6434cedf7b51f, local9_12_me5c6434cedf7b51f + 1);
                           local4_3_me5c6434cedf7b51f.remove();
                        }
                     }

                     if (local3_2_me5c6434cedf7b51f.isEmpty()) {
                        break;
                     }

                     local4_3_me5c6434cedf7b51f.back(local2_1_me5c6434cedf7b51f);
                  }
               }
            }
         }
      }
   }

   private void setHeight(int arg0_m024313c557cc3be1, int arg1_m024313c557cc3be1, int arg2_m024313c557cc3be1) {
      this.data.set(getIndex(arg0_m024313c557cc3be1, arg1_m024313c557cc3be1), arg2_m024313c557cc3be1 - this.chunk.getMinY());
   }

   public Heightmap(ChunkAccess arg0_mcf75a49fced1ccba, Heightmap.Types arg1_mcf75a49fced1ccba) {
      this.isOpaque = arg1_mcf75a49fced1ccba.isOpaque();
      this.chunk = arg0_mcf75a49fced1ccba;
      int local3_1_mcf75a49fced1ccba = Mth.ceillog2(arg0_mcf75a49fced1ccba.getHeight() + 1);
      this.data = new SimpleBitStorage(local3_1_mcf75a49fced1ccba, 256);
   }

   public int getHighestTaken(int arg0_m39da3979af2adc92, int arg1_m39da3979af2adc92) {
      return this.getFirstAvailable(getIndex(arg0_m39da3979af2adc92, arg1_m39da3979af2adc92)) - 1;
   }

   public enum Types implements StringRepresentable {
      WORLD_SURFACE_WG("WORLD_SURFACE_WG", Heightmap.Usage.WORLDGEN, Heightmap.NOT_AIR),
      WORLD_SURFACE("WORLD_SURFACE", Heightmap.Usage.CLIENT, Heightmap.NOT_AIR),
      OCEAN_FLOOR_WG("OCEAN_FLOOR_WG", Heightmap.Usage.WORLDGEN, Heightmap.MATERIAL_MOTION_BLOCKING),
      OCEAN_FLOOR("OCEAN_FLOOR", Heightmap.Usage.LIVE_WORLD, Heightmap.MATERIAL_MOTION_BLOCKING),
      MOTION_BLOCKING("MOTION_BLOCKING", Heightmap.Usage.CLIENT, var0 -> var0.blocksMotion() || !var0.getFluidState().isEmpty()),
      MOTION_BLOCKING_NO_LEAVES(
         "MOTION_BLOCKING_NO_LEAVES",
         Heightmap.Usage.LIVE_WORLD,
         var0 -> (var0.blocksMotion() || !var0.getFluidState().isEmpty()) && !(var0.getBlock() instanceof LeavesBlock)
      );

      public static final Codec<Heightmap.Types> CODEC = StringRepresentable.fromEnum(Heightmap.Types::values);
      private final String serializationKey;
      private final Heightmap.Usage usage;
      private final Predicate<BlockState> isOpaque;

      Types(String var3, Heightmap.Usage var4, Predicate<BlockState> var5) {
         this.serializationKey = var3;
         this.usage = var4;
         this.isOpaque = var5;
      }

      public String getSerializationKey() {
         return this.serializationKey;
      }

      public boolean sendToClient() {
         return this.usage == Heightmap.Usage.CLIENT;
      }

      public boolean keepAfterWorldgen() {
         return this.usage != Heightmap.Usage.WORLDGEN;
      }

      public Predicate<BlockState> isOpaque() {
         return this.isOpaque;
      }

      @Override
      public String getSerializedName() {
         return this.serializationKey;
      }
   }

   public enum Usage {
      WORLDGEN,
      LIVE_WORLD,
      CLIENT;
   }
}
