package net.minecraft.util;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.Util;

public class ClassTreeIdRegistry {
   public static final int NO_ID_VALUE = -1;
   private final Object2IntMap<Class<?>> classToLastIdCache = Util.make(
      new Object2IntOpenHashMap<>(), arg0_m98c044bd911ef7b8 -> arg0_m98c044bd911ef7b8.defaultReturnValue(-1)
   );

   public int getLastIdFor(Class<?> arg0_m891fea4ed6a861df) {
      int local2_1_m891fea4ed6a861df = this.classToLastIdCache.getInt(arg0_m891fea4ed6a861df);
      if (local2_1_m891fea4ed6a861df != -1) {
         return local2_1_m891fea4ed6a861df;
      }

      Class<?> local3_3_m891fea4ed6a861df = arg0_m891fea4ed6a861df;

      while ((local3_3_m891fea4ed6a861df = local3_3_m891fea4ed6a861df.getSuperclass()) != Object.class) {
         int local4_4_m891fea4ed6a861df = this.classToLastIdCache.getInt(local3_3_m891fea4ed6a861df);
         if (local4_4_m891fea4ed6a861df != -1) {
            return local4_4_m891fea4ed6a861df;
         }
      }

      return -1;
   }

   public int define(Class<?> arg0_m22759680c97c395e) {
      int local2_1_m22759680c97c395e = this.getLastIdFor(arg0_m22759680c97c395e);
      int local3_4_m22759680c97c395e = local2_1_m22759680c97c395e == -1 ? 0 : local2_1_m22759680c97c395e + 1;
      this.classToLastIdCache.put(arg0_m22759680c97c395e, local3_4_m22759680c97c395e);
      return local3_4_m22759680c97c395e;
   }

   public int getCount(Class<?> arg0_m950b233c3f00a5f6) {
      return this.getLastIdFor(arg0_m950b233c3f00a5f6) + 1;
   }
}
