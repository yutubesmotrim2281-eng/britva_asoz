package com.mojang.blaze3d.platform;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.system.Pointer;

@OnlyIn(Dist.CLIENT)
public class DebugMemoryUntracker {
   @Nullable
   private static final MethodHandle UNTRACK = GLX.make(() -> {
      try {
         Lookup local0_1_m4130f060830c576a = MethodHandles.lookup();
         Class<?> local1_2_m4130f060830c576a = Class.forName("org.lwjgl.system.MemoryManage$DebugAllocator");
         Method local2_3_m4130f060830c576a = local1_2_m4130f060830c576a.getDeclaredMethod("untrack", long.class);
         local2_3_m4130f060830c576a.setAccessible(true);
         Field local3_4_m4130f060830c576a = Class.forName("org.lwjgl.system.MemoryUtil$LazyInit").getDeclaredField("ALLOCATOR");
         local3_4_m4130f060830c576a.setAccessible(true);
         Object local4_5_m4130f060830c576a = local3_4_m4130f060830c576a.get(null);
         return local1_2_m4130f060830c576a.isInstance(local4_5_m4130f060830c576a) ? local0_1_m4130f060830c576a.unreflect(local2_3_m4130f060830c576a) : null;
      } catch (NoSuchMethodException | NoSuchFieldException | IllegalAccessException | ClassNotFoundException local0_9_m4130f060830c576a) {
         throw new RuntimeException(local0_9_m4130f060830c576a);
      }
   });

   public static void untrack(long arg0_mbb50e6974c92cecf) {
      if (UNTRACK != null) {
         try {
            UNTRACK.invoke((long)arg0_mbb50e6974c92cecf);
         } catch (Throwable local2_4_mbb50e6974c92cecf) {
            throw new RuntimeException(local2_4_mbb50e6974c92cecf);
         }
      }
   }

   public static void untrack(Pointer arg0_m7580476b930c0dd5) {
      untrack(arg0_m7580476b930c0dd5.address());
   }
}
