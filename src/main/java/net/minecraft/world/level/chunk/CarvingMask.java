package net.minecraft.world.level.chunk;

import java.util.BitSet;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

public class CarvingMask {
   private final int minY;
   private final BitSet mask;
   private CarvingMask.Mask additionalMask = (arg0_madd900e68a0b0a51, arg1_madd900e68a0b0a51, arg2_madd900e68a0b0a51) -> false;

   public void set(int arg0_m9f605c8c5e08bc8e, int arg1_m9f605c8c5e08bc8e, int arg2_m9f605c8c5e08bc8e) {
      this.mask.set(this.getIndex(arg0_m9f605c8c5e08bc8e, arg1_m9f605c8c5e08bc8e, arg2_m9f605c8c5e08bc8e));
   }

   public boolean get(int arg0_m8adf9eb9a781dd64, int arg1_m8adf9eb9a781dd64, int arg2_m8adf9eb9a781dd64) {
      return this.additionalMask.test(arg0_m8adf9eb9a781dd64, arg1_m8adf9eb9a781dd64, arg2_m8adf9eb9a781dd64)
         || this.mask.get(this.getIndex(arg0_m8adf9eb9a781dd64, arg1_m8adf9eb9a781dd64, arg2_m8adf9eb9a781dd64));
   }

   public CarvingMask(long[] arg0_m02da93d06fe460ac, int arg1_m02da93d06fe460ac) {
      this.minY = arg1_m02da93d06fe460ac;
      this.mask = BitSet.valueOf(arg0_m02da93d06fe460ac);
   }

   public long[] toArray() {
      return this.mask.toLongArray();
   }

   public void setAdditionalMask(CarvingMask.Mask arg0_m0c8e628d7b5e5ac1) {
      this.additionalMask = arg0_m0c8e628d7b5e5ac1;
   }

   public CarvingMask(int arg0_mece86882593f6ebe, int arg1_mece86882593f6ebe) {
      this.minY = arg1_mece86882593f6ebe;
      this.mask = new BitSet(256 * arg0_mece86882593f6ebe);
   }

   public Stream<BlockPos> stream(ChunkPos arg0_mb1ec768467d36f72) {
      return this.mask.stream().mapToObj(arg1_m5ce67db33ff61adb -> {
         int local3_1_m5ce67db33ff61adb = arg1_m5ce67db33ff61adb & 15;
         int local4_2_m5ce67db33ff61adb = arg1_m5ce67db33ff61adb >> 4 & 15;
         int local5_3_m5ce67db33ff61adb = arg1_m5ce67db33ff61adb >> 8;
         return arg0_mb1ec768467d36f72.getBlockAt(local3_1_m5ce67db33ff61adb, local5_3_m5ce67db33ff61adb + this.minY, local4_2_m5ce67db33ff61adb);
      });
   }

   private int getIndex(int arg0_m941a72c6d989316a, int arg1_m941a72c6d989316a, int arg2_m941a72c6d989316a) {
      return arg0_m941a72c6d989316a & 15 | (arg2_m941a72c6d989316a & 15) << 4 | arg1_m941a72c6d989316a - this.minY << 8;
   }

   public interface Mask {
      boolean test(int var1, int var2, int var3);
   }
}
