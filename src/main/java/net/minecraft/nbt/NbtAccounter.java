package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.nbt.NbtAccounterException;

public class NbtAccounter {
   private static final int MAX_STACK_DEPTH = 512;
   private final long quota;
   private long usage;
   private final int maxDepth;
   private int depth;

   public static NbtAccounter create(long arg0_m24260e93732975d0) {
      return new NbtAccounter(arg0_m24260e93732975d0, 512);
   }

   @VisibleForTesting
   public int getDepth() {
      return this.depth;
   }

   public void popDepth() {
      if (this.depth <= 0) {
         throw new net.minecraft.nbt.NbtAccounterException("NBT-Accounter tried to pop stack-depth at top-level");
      }

      this.depth--;
   }

   public void accountBytes(long arg0_m40986aa76fcb71eb) {
      if (this.usage + arg0_m40986aa76fcb71eb > this.quota) {
         throw new net.minecraft.nbt.NbtAccounterException(
            "Tried to read NBT tag that was too big; tried to allocate: "
               + this.usage
               + " + "
               + arg0_m40986aa76fcb71eb
               + " bytes where max allowed: "
               + this.quota
         );
      }

      this.usage += arg0_m40986aa76fcb71eb;
   }

   @VisibleForTesting
   public long getUsage() {
      return this.usage;
   }

   public void pushDepth() {
      if (this.depth >= this.maxDepth) {
         throw new net.minecraft.nbt.NbtAccounterException("Tried to read NBT tag with too high complexity, depth > " + this.maxDepth);
      }

      this.depth++;
   }

   public NbtAccounter(long arg0_m6017e115eec70d17, int arg1_m6017e115eec70d17) {
      this.quota = arg0_m6017e115eec70d17;
      this.maxDepth = arg1_m6017e115eec70d17;
   }

   public static NbtAccounter unlimitedHeap() {
      return new NbtAccounter(Long.MAX_VALUE, 512);
   }

   public void accountBytes(long arg0_m1f4032b77f130a89, long arg1_m1f4032b77f130a89) {
      this.accountBytes(arg0_m1f4032b77f130a89 * arg1_m1f4032b77f130a89);
   }
}
