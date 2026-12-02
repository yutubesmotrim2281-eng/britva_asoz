package net.minecraft.client.gui.font;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Arrays;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CodepointMap<T> {
   private static final int BLOCK_BITS = 8;
   private static final int BLOCK_SIZE = 256;
   private static final int IN_BLOCK_MASK = 255;
   private static final int MAX_BLOCK = 4351;
   private static final int BLOCK_COUNT = 4352;
   private final T[] empty;
   private final T[][] blockMap;
   private final IntFunction<T[]> blockConstructor;

   public IntSet keySet() {
      IntOpenHashSet local1_1_m3a20a7a1b39aeb11 = new IntOpenHashSet();
      this.forEach((arg1_mccd152ee98aea587, arg2_mccd152ee98aea587) -> local1_1_m3a20a7a1b39aeb11.add(arg1_mccd152ee98aea587));
      return local1_1_m3a20a7a1b39aeb11;
   }

   @Nullable
   public T put(int arg0_m200b4a6ea7c98a76, T arg1_m200b4a6ea7c98a76) {
      int local3_1_m200b4a6ea7c98a76 = arg0_m200b4a6ea7c98a76 >> 8;
      int local4_2_m200b4a6ea7c98a76 = arg0_m200b4a6ea7c98a76 & 0xFF;
      T[] local5_3_m200b4a6ea7c98a76 = this.blockMap[local3_1_m200b4a6ea7c98a76];
      if (local5_3_m200b4a6ea7c98a76 == this.empty) {
         local5_3_m200b4a6ea7c98a76 = (T[])((Object[])this.blockConstructor.apply(256));
         this.blockMap[local3_1_m200b4a6ea7c98a76] = local5_3_m200b4a6ea7c98a76;
         local5_3_m200b4a6ea7c98a76[local4_2_m200b4a6ea7c98a76] = arg1_m200b4a6ea7c98a76;
         return null;
      } else {
         T local6_5_m200b4a6ea7c98a76 = local5_3_m200b4a6ea7c98a76[local4_2_m200b4a6ea7c98a76];
         local5_3_m200b4a6ea7c98a76[local4_2_m200b4a6ea7c98a76] = arg1_m200b4a6ea7c98a76;
         return local6_5_m200b4a6ea7c98a76;
      }
   }

   @Nullable
   public T get(int arg0_m140e8f8fbec49622) {
      int local2_1_m140e8f8fbec49622 = arg0_m140e8f8fbec49622 >> 8;
      int local3_2_m140e8f8fbec49622 = arg0_m140e8f8fbec49622 & 0xFF;
      return this.blockMap[local2_1_m140e8f8fbec49622][local3_2_m140e8f8fbec49622];
   }

   public void clear() {
      Arrays.fill(this.blockMap, this.empty);
   }

   public T computeIfAbsent(int arg0_m6a6688f5c3a58d04, IntFunction<T> arg1_m6a6688f5c3a58d04) {
      int local3_1_m6a6688f5c3a58d04 = arg0_m6a6688f5c3a58d04 >> 8;
      int local4_2_m6a6688f5c3a58d04 = arg0_m6a6688f5c3a58d04 & 0xFF;
      T[] local5_3_m6a6688f5c3a58d04 = this.blockMap[local3_1_m6a6688f5c3a58d04];
      T local6_4_m6a6688f5c3a58d04 = local5_3_m6a6688f5c3a58d04[local4_2_m6a6688f5c3a58d04];
      if (local6_4_m6a6688f5c3a58d04 != null) {
         return local6_4_m6a6688f5c3a58d04;
      }

      if (local5_3_m6a6688f5c3a58d04 == this.empty) {
         local5_3_m6a6688f5c3a58d04 = (T[])((Object[])this.blockConstructor.apply(256));
         this.blockMap[local3_1_m6a6688f5c3a58d04] = local5_3_m6a6688f5c3a58d04;
      }

      T local7_7_m6a6688f5c3a58d04 = arg1_m6a6688f5c3a58d04.apply(arg0_m6a6688f5c3a58d04);
      local5_3_m6a6688f5c3a58d04[local4_2_m6a6688f5c3a58d04] = local7_7_m6a6688f5c3a58d04;
      return local7_7_m6a6688f5c3a58d04;
   }

   @Nullable
   public T remove(int arg0_m77d52b051aa75847) {
      int local2_1_m77d52b051aa75847 = arg0_m77d52b051aa75847 >> 8;
      int local3_2_m77d52b051aa75847 = arg0_m77d52b051aa75847 & 0xFF;
      T[] local4_3_m77d52b051aa75847 = this.blockMap[local2_1_m77d52b051aa75847];
      if (local4_3_m77d52b051aa75847 == this.empty) {
         return null;
      }

      T local5_5_m77d52b051aa75847 = local4_3_m77d52b051aa75847[local3_2_m77d52b051aa75847];
      local4_3_m77d52b051aa75847[local3_2_m77d52b051aa75847] = null;
      return local5_5_m77d52b051aa75847;
   }

   public CodepointMap(IntFunction<T[]> arg0_m3ebb3bd3e47e4fef, IntFunction<T[][]> arg1_m3ebb3bd3e47e4fef) {
      this.empty = (T[])((Object[])arg0_m3ebb3bd3e47e4fef.apply(256));
      this.blockMap = (T[][])((Object[][])arg1_m3ebb3bd3e47e4fef.apply(4352));
      Arrays.fill(this.blockMap, this.empty);
      this.blockConstructor = arg0_m3ebb3bd3e47e4fef;
   }

   public void forEach(CodepointMap.Output<T> arg0_m5f36d51a9f136bfd) {
      for (int local2_1_m5f36d51a9f136bfd = 0; local2_1_m5f36d51a9f136bfd < this.blockMap.length; local2_1_m5f36d51a9f136bfd++) {
         T[] local3_2_m5f36d51a9f136bfd = this.blockMap[local2_1_m5f36d51a9f136bfd];
         if (local3_2_m5f36d51a9f136bfd != this.empty) {
            for (int local4_3_m5f36d51a9f136bfd = 0; local4_3_m5f36d51a9f136bfd < local3_2_m5f36d51a9f136bfd.length; local4_3_m5f36d51a9f136bfd++) {
               T local5_4_m5f36d51a9f136bfd = local3_2_m5f36d51a9f136bfd[local4_3_m5f36d51a9f136bfd];
               if (local5_4_m5f36d51a9f136bfd != null) {
                  int local6_5_m5f36d51a9f136bfd = local2_1_m5f36d51a9f136bfd << 8 | local4_3_m5f36d51a9f136bfd;
                  arg0_m5f36d51a9f136bfd.accept(local6_5_m5f36d51a9f136bfd, local5_4_m5f36d51a9f136bfd);
               }
            }
         }
      }
   }

   @FunctionalInterface
   @OnlyIn(Dist.CLIENT)
   public interface Output<T> {
      void accept(int var1, T var2);
   }
}
