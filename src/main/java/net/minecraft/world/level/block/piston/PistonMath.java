package net.minecraft.world.level.block.piston;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

public class PistonMath {
   public static AABB getMovementArea(AABB arg0_m389998b8c01707db, Direction arg1_m389998b8c01707db, double arg2_m389998b8c01707db) {
      double local4_1_m389998b8c01707db = arg2_m389998b8c01707db * arg1_m389998b8c01707db.getAxisDirection().getStep();
      double local6_2_m389998b8c01707db = Math.min(local4_1_m389998b8c01707db, 0.0);
      double local8_3_m389998b8c01707db = Math.max(local4_1_m389998b8c01707db, 0.0);
      switch (arg1_m389998b8c01707db) {
         case WEST:
            return new AABB(
               arg0_m389998b8c01707db.minX + local6_2_m389998b8c01707db,
               arg0_m389998b8c01707db.minY,
               arg0_m389998b8c01707db.minZ,
               arg0_m389998b8c01707db.minX + local8_3_m389998b8c01707db,
               arg0_m389998b8c01707db.maxY,
               arg0_m389998b8c01707db.maxZ
            );
         case EAST:
            return new AABB(
               arg0_m389998b8c01707db.maxX + local6_2_m389998b8c01707db,
               arg0_m389998b8c01707db.minY,
               arg0_m389998b8c01707db.minZ,
               arg0_m389998b8c01707db.maxX + local8_3_m389998b8c01707db,
               arg0_m389998b8c01707db.maxY,
               arg0_m389998b8c01707db.maxZ
            );
         case DOWN:
            return new AABB(
               arg0_m389998b8c01707db.minX,
               arg0_m389998b8c01707db.minY + local6_2_m389998b8c01707db,
               arg0_m389998b8c01707db.minZ,
               arg0_m389998b8c01707db.maxX,
               arg0_m389998b8c01707db.minY + local8_3_m389998b8c01707db,
               arg0_m389998b8c01707db.maxZ
            );
         case UP:
         default:
            return new AABB(
               arg0_m389998b8c01707db.minX,
               arg0_m389998b8c01707db.maxY + local6_2_m389998b8c01707db,
               arg0_m389998b8c01707db.minZ,
               arg0_m389998b8c01707db.maxX,
               arg0_m389998b8c01707db.maxY + local8_3_m389998b8c01707db,
               arg0_m389998b8c01707db.maxZ
            );
         case NORTH:
            return new AABB(
               arg0_m389998b8c01707db.minX,
               arg0_m389998b8c01707db.minY,
               arg0_m389998b8c01707db.minZ + local6_2_m389998b8c01707db,
               arg0_m389998b8c01707db.maxX,
               arg0_m389998b8c01707db.maxY,
               arg0_m389998b8c01707db.minZ + local8_3_m389998b8c01707db
            );
         case SOUTH:
            return new AABB(
               arg0_m389998b8c01707db.minX,
               arg0_m389998b8c01707db.minY,
               arg0_m389998b8c01707db.maxZ + local6_2_m389998b8c01707db,
               arg0_m389998b8c01707db.maxX,
               arg0_m389998b8c01707db.maxY,
               arg0_m389998b8c01707db.maxZ + local8_3_m389998b8c01707db
            );
      }
   }
}
