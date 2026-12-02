package net.minecraft.client.renderer.chunk;

import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import it.unimi.dsi.fastutil.ints.IntPriorityQueue;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VisGraph {
   private static final int SIZE_IN_BITS = 4;
   private static final int LEN = 16;
   private static final int MASK = 15;
   private static final int SIZE = 4096;
   private static final int X_SHIFT = 0;
   private static final int Z_SHIFT = 4;
   private static final int Y_SHIFT = 8;
   private static final int DX = (int)Math.pow(16.0, 0.0);
   private static final int DZ = (int)Math.pow(16.0, 1.0);
   private static final int DY = (int)Math.pow(16.0, 2.0);
   private static final int INVALID_INDEX = -1;
   private static final Direction[] DIRECTIONS = Direction.values();
   private final BitSet bitSet = new BitSet(4096);
   private static final int[] INDEX_OF_EDGES = Util.make(
      new int[1352],
      arg0_m00525e446375cfd8 -> {
         int local1_1_m00525e446375cfd8 = 0;
         int local2_2_m00525e446375cfd8 = 15;
         int local3_3_m00525e446375cfd8 = 0;

         for (int local4_4_m00525e446375cfd8 = 0; local4_4_m00525e446375cfd8 < 16; local4_4_m00525e446375cfd8++) {
            for (int local5_5_m00525e446375cfd8 = 0; local5_5_m00525e446375cfd8 < 16; local5_5_m00525e446375cfd8++) {
               for (int local6_6_m00525e446375cfd8 = 0; local6_6_m00525e446375cfd8 < 16; local6_6_m00525e446375cfd8++) {
                  if (local4_4_m00525e446375cfd8 == 0
                     || local4_4_m00525e446375cfd8 == 15
                     || local5_5_m00525e446375cfd8 == 0
                     || local5_5_m00525e446375cfd8 == 15
                     || local6_6_m00525e446375cfd8 == 0
                     || local6_6_m00525e446375cfd8 == 15) {
                     arg0_m00525e446375cfd8[local3_3_m00525e446375cfd8++] = getIndex(
                        local4_4_m00525e446375cfd8, local5_5_m00525e446375cfd8, local6_6_m00525e446375cfd8
                     );
                  }
               }
            }
         }
      }
   );
   private int empty = 4096;

   private static int getIndex(int arg0_m6b127d00e8f36960, int arg1_m6b127d00e8f36960, int arg2_m6b127d00e8f36960) {
      return arg0_m6b127d00e8f36960 << 0 | arg1_m6b127d00e8f36960 << 8 | arg2_m6b127d00e8f36960 << 4;
   }

   public VisibilitySet resolve() {
      VisibilitySet local1_1_mfb6e8b056d73a889 = new VisibilitySet();
      if (4096 - this.empty < 256) {
         local1_1_mfb6e8b056d73a889.setAll(true);
      } else if (this.empty == 0) {
         local1_1_mfb6e8b056d73a889.setAll(false);
      } else {
         for (int local5_5_mfb6e8b056d73a889 : INDEX_OF_EDGES) {
            if (!this.bitSet.get(local5_5_mfb6e8b056d73a889)) {
               local1_1_mfb6e8b056d73a889.add(this.floodFill(local5_5_mfb6e8b056d73a889));
            }
         }
      }

      return local1_1_mfb6e8b056d73a889;
   }

   private int getNeighborIndexAtFace(int arg0_m230c227d3ec09b69, Direction arg1_m230c227d3ec09b69) {
      switch (arg1_m230c227d3ec09b69) {
         case DOWN:
            if ((arg0_m230c227d3ec09b69 >> 8 & 15) == 0) {
               return -1;
            }

            return arg0_m230c227d3ec09b69 - DY;
         case UP:
            if ((arg0_m230c227d3ec09b69 >> 8 & 15) == 15) {
               return -1;
            }

            return arg0_m230c227d3ec09b69 + DY;
         case NORTH:
            if ((arg0_m230c227d3ec09b69 >> 4 & 15) == 0) {
               return -1;
            }

            return arg0_m230c227d3ec09b69 - DZ;
         case SOUTH:
            if ((arg0_m230c227d3ec09b69 >> 4 & 15) == 15) {
               return -1;
            }

            return arg0_m230c227d3ec09b69 + DZ;
         case WEST:
            if ((arg0_m230c227d3ec09b69 >> 0 & 15) == 0) {
               return -1;
            }

            return arg0_m230c227d3ec09b69 - DX;
         case EAST:
            if ((arg0_m230c227d3ec09b69 >> 0 & 15) == 15) {
               return -1;
            }

            return arg0_m230c227d3ec09b69 + DX;
         default:
            return -1;
      }
   }

   public void setOpaque(BlockPos arg0_m289270764e192a9d) {
      this.bitSet.set(getIndex(arg0_m289270764e192a9d), true);
      this.empty--;
   }

   private static int getIndex(BlockPos arg0_md5929574058d24b9) {
      return getIndex(arg0_md5929574058d24b9.getX() & 15, arg0_md5929574058d24b9.getY() & 15, arg0_md5929574058d24b9.getZ() & 15);
   }

   private void addEdges(int arg0_m27ba079802c6ffd2, Set<Direction> arg1_m27ba079802c6ffd2) {
      int local3_1_m27ba079802c6ffd2 = arg0_m27ba079802c6ffd2 >> 0 & 15;
      if (local3_1_m27ba079802c6ffd2 == 0) {
         arg1_m27ba079802c6ffd2.add(Direction.WEST);
      } else if (local3_1_m27ba079802c6ffd2 == 15) {
         arg1_m27ba079802c6ffd2.add(Direction.EAST);
      }

      int local4_4_m27ba079802c6ffd2 = arg0_m27ba079802c6ffd2 >> 8 & 15;
      if (local4_4_m27ba079802c6ffd2 == 0) {
         arg1_m27ba079802c6ffd2.add(Direction.DOWN);
      } else if (local4_4_m27ba079802c6ffd2 == 15) {
         arg1_m27ba079802c6ffd2.add(Direction.UP);
      }

      int local5_7_m27ba079802c6ffd2 = arg0_m27ba079802c6ffd2 >> 4 & 15;
      if (local5_7_m27ba079802c6ffd2 == 0) {
         arg1_m27ba079802c6ffd2.add(Direction.NORTH);
      } else if (local5_7_m27ba079802c6ffd2 == 15) {
         arg1_m27ba079802c6ffd2.add(Direction.SOUTH);
      }
   }

   private Set<Direction> floodFill(int arg0_m7fea655ed73de245) {
      Set<Direction> local2_1_m7fea655ed73de245 = EnumSet.noneOf(Direction.class);
      IntPriorityQueue local3_2_m7fea655ed73de245 = new IntArrayFIFOQueue();
      local3_2_m7fea655ed73de245.enqueue(arg0_m7fea655ed73de245);
      this.bitSet.set(arg0_m7fea655ed73de245, true);

      while (!local3_2_m7fea655ed73de245.isEmpty()) {
         int local4_4_m7fea655ed73de245 = local3_2_m7fea655ed73de245.dequeueInt();
         this.addEdges(local4_4_m7fea655ed73de245, local2_1_m7fea655ed73de245);

         for (Direction local8_6_m7fea655ed73de245 : DIRECTIONS) {
            int local9_7_m7fea655ed73de245 = this.getNeighborIndexAtFace(local4_4_m7fea655ed73de245, local8_6_m7fea655ed73de245);
            if (local9_7_m7fea655ed73de245 >= 0 && !this.bitSet.get(local9_7_m7fea655ed73de245)) {
               this.bitSet.set(local9_7_m7fea655ed73de245, true);
               local3_2_m7fea655ed73de245.enqueue(local9_7_m7fea655ed73de245);
            }
         }
      }

      return local2_1_m7fea655ed73de245;
   }
}
