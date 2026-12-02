package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.apache.commons.lang3.mutable.MutableInt;

public class FossilFeature extends Feature<FossilFeatureConfiguration> {
   private static int countEmptyCorners(WorldGenLevel arg0_m167ad3021304575e, BoundingBox arg1_m167ad3021304575e) {
      MutableInt local2_1_m167ad3021304575e = new MutableInt(0);
      arg1_m167ad3021304575e.forAllCorners(arg2_m0387bc851c8e3170 -> {
         BlockState local3_1_m0387bc851c8e3170 = arg0_m167ad3021304575e.getBlockState(arg2_m0387bc851c8e3170);
         if (local3_1_m0387bc851c8e3170.isAir() || local3_1_m0387bc851c8e3170.is(Blocks.LAVA) || local3_1_m0387bc851c8e3170.is(Blocks.WATER)) {
            local2_1_m167ad3021304575e.add(1);
         }
      });
      return local2_1_m167ad3021304575e.getValue();
   }

   public FossilFeature(Codec<FossilFeatureConfiguration> arg0_me8dd2b87a6c9e3d0) {
      super(arg0_me8dd2b87a6c9e3d0);
   }

   @Override
   public boolean place(FeaturePlaceContext<FossilFeatureConfiguration> arg0_me4467211fac3901d) {
      RandomSource local2_1_me4467211fac3901d = arg0_me4467211fac3901d.random();
      WorldGenLevel local3_2_me4467211fac3901d = arg0_me4467211fac3901d.level();
      BlockPos local4_3_me4467211fac3901d = arg0_me4467211fac3901d.origin();
      Rotation local5_4_me4467211fac3901d = Rotation.getRandom(local2_1_me4467211fac3901d);
      FossilFeatureConfiguration local6_5_me4467211fac3901d = arg0_me4467211fac3901d.config();
      int local7_6_me4467211fac3901d = local2_1_me4467211fac3901d.nextInt(local6_5_me4467211fac3901d.fossilStructures.size());
      StructureTemplateManager local8_7_me4467211fac3901d = local3_2_me4467211fac3901d.getLevel().getServer().getStructureManager();
      StructureTemplate local9_8_me4467211fac3901d = local8_7_me4467211fac3901d.getOrCreate(
         local6_5_me4467211fac3901d.fossilStructures.get(local7_6_me4467211fac3901d)
      );
      StructureTemplate local10_9_me4467211fac3901d = local8_7_me4467211fac3901d.getOrCreate(
         local6_5_me4467211fac3901d.overlayStructures.get(local7_6_me4467211fac3901d)
      );
      ChunkPos local11_10_me4467211fac3901d = new ChunkPos(local4_3_me4467211fac3901d);
      BoundingBox local12_11_me4467211fac3901d = new BoundingBox(
         local11_10_me4467211fac3901d.getMinBlockX() - 16,
         local3_2_me4467211fac3901d.getMinY(),
         local11_10_me4467211fac3901d.getMinBlockZ() - 16,
         local11_10_me4467211fac3901d.getMaxBlockX() + 16,
         local3_2_me4467211fac3901d.getMaxY(),
         local11_10_me4467211fac3901d.getMaxBlockZ() + 16
      );
      StructurePlaceSettings local13_12_me4467211fac3901d = new StructurePlaceSettings()
         .setRotation(local5_4_me4467211fac3901d)
         .setBoundingBox(local12_11_me4467211fac3901d)
         .setRandom(local2_1_me4467211fac3901d);
      Vec3i local14_13_me4467211fac3901d = local9_8_me4467211fac3901d.getSize(local5_4_me4467211fac3901d);
      BlockPos local15_14_me4467211fac3901d = local4_3_me4467211fac3901d.offset(
         -local14_13_me4467211fac3901d.getX() / 2, 0, -local14_13_me4467211fac3901d.getZ() / 2
      );
      int local16_15_me4467211fac3901d = local4_3_me4467211fac3901d.getY();

      for (int local17_16_me4467211fac3901d = 0; local17_16_me4467211fac3901d < local14_13_me4467211fac3901d.getX(); local17_16_me4467211fac3901d++) {
         for (int local18_17_me4467211fac3901d = 0; local18_17_me4467211fac3901d < local14_13_me4467211fac3901d.getZ(); local18_17_me4467211fac3901d++) {
            local16_15_me4467211fac3901d = Math.min(
               local16_15_me4467211fac3901d,
               local3_2_me4467211fac3901d.getHeight(
                  Heightmap.Types.OCEAN_FLOOR_WG,
                  local15_14_me4467211fac3901d.getX() + local17_16_me4467211fac3901d,
                  local15_14_me4467211fac3901d.getZ() + local18_17_me4467211fac3901d
               )
            );
         }
      }

      int local17_20_me4467211fac3901d = Math.max(
         local16_15_me4467211fac3901d - 15 - local2_1_me4467211fac3901d.nextInt(10), local3_2_me4467211fac3901d.getMinY() + 10
      );
      BlockPos local18_21_me4467211fac3901d = local9_8_me4467211fac3901d.getZeroPositionWithTransform(
         local15_14_me4467211fac3901d.atY(local17_20_me4467211fac3901d), Mirror.NONE, local5_4_me4467211fac3901d
      );
      if (countEmptyCorners(local3_2_me4467211fac3901d, local9_8_me4467211fac3901d.getBoundingBox(local13_12_me4467211fac3901d, local18_21_me4467211fac3901d))
         > local6_5_me4467211fac3901d.maxEmptyCornersAllowed) {
         return false;
      }

      local13_12_me4467211fac3901d.clearProcessors();
      local6_5_me4467211fac3901d.fossilProcessors.value().list().forEach(local13_12_me4467211fac3901d::addProcessor);
      local9_8_me4467211fac3901d.placeInWorld(
         local3_2_me4467211fac3901d, local18_21_me4467211fac3901d, local18_21_me4467211fac3901d, local13_12_me4467211fac3901d, local2_1_me4467211fac3901d, 4
      );
      local13_12_me4467211fac3901d.clearProcessors();
      local6_5_me4467211fac3901d.overlayProcessors.value().list().forEach(local13_12_me4467211fac3901d::addProcessor);
      local10_9_me4467211fac3901d.placeInWorld(
         local3_2_me4467211fac3901d, local18_21_me4467211fac3901d, local18_21_me4467211fac3901d, local13_12_me4467211fac3901d, local2_1_me4467211fac3901d, 4
      );
      return true;
   }
}
