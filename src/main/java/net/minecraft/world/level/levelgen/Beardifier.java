package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

public class Beardifier implements DensityFunctions.BeardifierOrMarker {
   public static final int BEARD_KERNEL_RADIUS = 12;
   private static final int BEARD_KERNEL_SIZE = 24;
   private static final float[] BEARD_KERNEL = Util.make(
      new float[13824],
      arg0_mb8932d070e52566b -> {
         for (int local1_1_mb8932d070e52566b = 0; local1_1_mb8932d070e52566b < 24; local1_1_mb8932d070e52566b++) {
            for (int local2_2_mb8932d070e52566b = 0; local2_2_mb8932d070e52566b < 24; local2_2_mb8932d070e52566b++) {
               for (int local3_3_mb8932d070e52566b = 0; local3_3_mb8932d070e52566b < 24; local3_3_mb8932d070e52566b++) {
                  arg0_mb8932d070e52566b[local1_1_mb8932d070e52566b * 24 * 24 + local2_2_mb8932d070e52566b * 24 + local3_3_mb8932d070e52566b] = (float)computeBeardContribution(
                     local2_2_mb8932d070e52566b - 12, local3_3_mb8932d070e52566b - 12, local1_1_mb8932d070e52566b - 12
                  );
               }
            }
         }
      }
   );
   private final ObjectListIterator<Beardifier.Rigid> pieceIterator;
   private final ObjectListIterator<JigsawJunction> junctionIterator;

   private static double getBuryContribution(double arg0_m047e85db94714914, double arg1_m047e85db94714914, double arg2_m047e85db94714914) {
      double local6_1_m047e85db94714914 = Mth.length(arg0_m047e85db94714914, arg1_m047e85db94714914, arg2_m047e85db94714914);
      return Mth.clampedMap(local6_1_m047e85db94714914, 0.0, 6.0, 1.0, 0.0);
   }

   private static double computeBeardContribution(int arg0_ma1244eb0b182e129, int arg1_ma1244eb0b182e129, int arg2_ma1244eb0b182e129) {
      return computeBeardContribution(arg0_ma1244eb0b182e129, arg1_ma1244eb0b182e129 + 0.5, arg2_ma1244eb0b182e129);
   }

   public static Beardifier forStructuresInChunk(StructureManager arg0_m8f035446dd485ebd, ChunkPos arg1_m8f035446dd485ebd) {
      int local2_1_m8f035446dd485ebd = arg1_m8f035446dd485ebd.getMinBlockX();
      int local3_2_m8f035446dd485ebd = arg1_m8f035446dd485ebd.getMinBlockZ();
      ObjectList<Beardifier.Rigid> local4_3_m8f035446dd485ebd = new ObjectArrayList<>(10);
      ObjectList<JigsawJunction> local5_4_m8f035446dd485ebd = new ObjectArrayList<>(32);
      arg0_m8f035446dd485ebd.startsForStructure(
            arg1_m8f035446dd485ebd, arg0_m4ad579519a1b80ee -> arg0_m4ad579519a1b80ee.terrainAdaptation() != TerrainAdjustment.NONE
         )
         .forEach(
            arg5_m2f886e56bea02e92 -> {
               TerrainAdjustment local6_1_m2f886e56bea02e92 = arg5_m2f886e56bea02e92.getStructure().terrainAdaptation();

               for (StructurePiece local8_3_m2f886e56bea02e92 : arg5_m2f886e56bea02e92.getPieces()) {
                  if (local8_3_m2f886e56bea02e92.isCloseToChunk(arg1_m8f035446dd485ebd, 12)) {
                     if (local8_3_m2f886e56bea02e92 instanceof PoolElementStructurePiece local9_4_m2f886e56bea02e92) {
                        StructureTemplatePool.Projection local10_5_m2f886e56bea02e92 = local9_4_m2f886e56bea02e92.getElement().getProjection();
                        if (local10_5_m2f886e56bea02e92 == StructureTemplatePool.Projection.RIGID) {
                           local4_3_m8f035446dd485ebd.add(
                              new Beardifier.Rigid(
                                 local9_4_m2f886e56bea02e92.getBoundingBox(), local6_1_m2f886e56bea02e92, local9_4_m2f886e56bea02e92.getGroundLevelDelta()
                              )
                           );
                        }

                        for (JigsawJunction local12_8_m2f886e56bea02e92 : local9_4_m2f886e56bea02e92.getJunctions()) {
                           int local13_9_m2f886e56bea02e92 = local12_8_m2f886e56bea02e92.getSourceX();
                           int local14_10_m2f886e56bea02e92 = local12_8_m2f886e56bea02e92.getSourceZ();
                           if (local13_9_m2f886e56bea02e92 > local2_1_m8f035446dd485ebd - 12
                              && local14_10_m2f886e56bea02e92 > local3_2_m8f035446dd485ebd - 12
                              && local13_9_m2f886e56bea02e92 < local2_1_m8f035446dd485ebd + 15 + 12
                              && local14_10_m2f886e56bea02e92 < local3_2_m8f035446dd485ebd + 15 + 12) {
                              local5_4_m8f035446dd485ebd.add(local12_8_m2f886e56bea02e92);
                           }
                        }
                     } else {
                        local4_3_m8f035446dd485ebd.add(new Beardifier.Rigid(local8_3_m2f886e56bea02e92.getBoundingBox(), local6_1_m2f886e56bea02e92, 0));
                     }
                  }
               }
            }
         );
      return new Beardifier(local4_3_m8f035446dd485ebd.iterator(), local5_4_m8f035446dd485ebd.iterator());
   }

   private static double computeBeardContribution(int arg0_mf7caa9fb7c1c2921, double arg1_mf7caa9fb7c1c2921, int arg2_mf7caa9fb7c1c2921) {
      double local4_1_mf7caa9fb7c1c2921 = Mth.lengthSquared(arg0_mf7caa9fb7c1c2921, arg1_mf7caa9fb7c1c2921, arg2_mf7caa9fb7c1c2921);
      return Math.pow(Math.E, -local4_1_mf7caa9fb7c1c2921 / 16.0);
   }

   private static double getBeardContribution(int arg0_m4846d524a5b4a391, int arg1_m4846d524a5b4a391, int arg2_m4846d524a5b4a391, int arg3_m4846d524a5b4a391) {
      int local4_1_m4846d524a5b4a391 = arg0_m4846d524a5b4a391 + 12;
      int local5_2_m4846d524a5b4a391 = arg1_m4846d524a5b4a391 + 12;
      int local6_3_m4846d524a5b4a391 = arg2_m4846d524a5b4a391 + 12;
      if (isInKernelRange(local4_1_m4846d524a5b4a391) && isInKernelRange(local5_2_m4846d524a5b4a391) && isInKernelRange(local6_3_m4846d524a5b4a391)) {
         double local7_4_m4846d524a5b4a391 = arg3_m4846d524a5b4a391 + 0.5;
         double local9_5_m4846d524a5b4a391 = Mth.lengthSquared(arg0_m4846d524a5b4a391, local7_4_m4846d524a5b4a391, arg2_m4846d524a5b4a391);
         double local11_6_m4846d524a5b4a391 = -local7_4_m4846d524a5b4a391 * Mth.fastInvSqrt(local9_5_m4846d524a5b4a391 / 2.0) / 2.0;
         return local11_6_m4846d524a5b4a391 * BEARD_KERNEL[local6_3_m4846d524a5b4a391 * 24 * 24 + local4_1_m4846d524a5b4a391 * 24 + local5_2_m4846d524a5b4a391];
      } else {
         return 0.0;
      }
   }

   @VisibleForTesting
   public Beardifier(ObjectListIterator<Beardifier.Rigid> arg0_m6061c9ab082edb9b, ObjectListIterator<JigsawJunction> arg1_m6061c9ab082edb9b) {
      this.pieceIterator = arg0_m6061c9ab082edb9b;
      this.junctionIterator = arg1_m6061c9ab082edb9b;
   }

   @Override
   public double minValue() {
      return Double.NEGATIVE_INFINITY;
   }

   @Override
   public double maxValue() {
      return Double.POSITIVE_INFINITY;
   }

   @Override
   public double compute(DensityFunction.FunctionContext arg0_m88c895a3adc72259) {
      int local2_1_m88c895a3adc72259 = arg0_m88c895a3adc72259.blockX();
      int local3_2_m88c895a3adc72259 = arg0_m88c895a3adc72259.blockY();
      int local4_3_m88c895a3adc72259 = arg0_m88c895a3adc72259.blockZ();
      double local5_4_m88c895a3adc72259 = 0.0;

      while (this.pieceIterator.hasNext()) {
         Beardifier.Rigid local7_5_m88c895a3adc72259 = this.pieceIterator.next();
         BoundingBox local8_6_m88c895a3adc72259 = local7_5_m88c895a3adc72259.box();
         int local9_7_m88c895a3adc72259 = local7_5_m88c895a3adc72259.groundLevelDelta();
         int local10_8_m88c895a3adc72259 = Math.max(
            0, Math.max(local8_6_m88c895a3adc72259.minX() - local2_1_m88c895a3adc72259, local2_1_m88c895a3adc72259 - local8_6_m88c895a3adc72259.maxX())
         );
         int local11_9_m88c895a3adc72259 = Math.max(
            0, Math.max(local8_6_m88c895a3adc72259.minZ() - local4_3_m88c895a3adc72259, local4_3_m88c895a3adc72259 - local8_6_m88c895a3adc72259.maxZ())
         );
         int local12_10_m88c895a3adc72259 = local8_6_m88c895a3adc72259.minY() + local9_7_m88c895a3adc72259;
         int local13_11_m88c895a3adc72259 = local3_2_m88c895a3adc72259 - local12_10_m88c895a3adc72259;

         int local14_18_m88c895a3adc72259 = switch (local7_5_m88c895a3adc72259.terrainAdjustment()) {
            case NONE -> 0;
            case BURY, BEARD_THIN -> local13_11_m88c895a3adc72259;
            case BEARD_BOX -> Math.max(
               0, Math.max(local12_10_m88c895a3adc72259 - local3_2_m88c895a3adc72259, local3_2_m88c895a3adc72259 - local8_6_m88c895a3adc72259.maxY())
            );
            case ENCAPSULATE -> Math.max(
               0, Math.max(local8_6_m88c895a3adc72259.minY() - local3_2_m88c895a3adc72259, local3_2_m88c895a3adc72259 - local8_6_m88c895a3adc72259.maxY())
            );
         };

         local5_4_m88c895a3adc72259 += switch (local7_5_m88c895a3adc72259.terrainAdjustment()) {
            case NONE -> 0.0;
            case BURY -> getBuryContribution(local10_8_m88c895a3adc72259, local14_18_m88c895a3adc72259 / 2.0, local11_9_m88c895a3adc72259);
            case BEARD_THIN, BEARD_BOX -> getBeardContribution(
                  local10_8_m88c895a3adc72259, local14_18_m88c895a3adc72259, local11_9_m88c895a3adc72259, local13_11_m88c895a3adc72259
               )
               * 0.8;
            case ENCAPSULATE -> getBuryContribution(local10_8_m88c895a3adc72259 / 2.0, local14_18_m88c895a3adc72259 / 2.0, local11_9_m88c895a3adc72259 / 2.0)
               * 0.8;
         };
      }

      this.pieceIterator.back(Integer.MAX_VALUE);

      while (this.junctionIterator.hasNext()) {
         JigsawJunction local7_28_m88c895a3adc72259 = this.junctionIterator.next();
         int local8_29_m88c895a3adc72259 = local2_1_m88c895a3adc72259 - local7_28_m88c895a3adc72259.getSourceX();
         int local9_30_m88c895a3adc72259 = local3_2_m88c895a3adc72259 - local7_28_m88c895a3adc72259.getSourceGroundY();
         int local10_31_m88c895a3adc72259 = local4_3_m88c895a3adc72259 - local7_28_m88c895a3adc72259.getSourceZ();
         local5_4_m88c895a3adc72259 += getBeardContribution(
               local8_29_m88c895a3adc72259, local9_30_m88c895a3adc72259, local10_31_m88c895a3adc72259, local9_30_m88c895a3adc72259
            )
            * 0.4;
      }

      this.junctionIterator.back(Integer.MAX_VALUE);
      return local5_4_m88c895a3adc72259;
   }

   private static boolean isInKernelRange(int arg0_mb84d19ae4ccb5e23) {
      return arg0_mb84d19ae4ccb5e23 >= 0 && arg0_mb84d19ae4ccb5e23 < 24;
   }

   @VisibleForTesting
   public record Rigid(BoundingBox box, TerrainAdjustment terrainAdjustment, int groundLevelDelta) {
   }
}
