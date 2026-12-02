package com.mojang.realmsclient.util;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class UploadTokenCache {
   private static final Long2ObjectMap<String> TOKEN_CACHE = new Long2ObjectOpenHashMap<>();

   public static void invalidate(long arg0_m77d4d50651be198a) {
      TOKEN_CACHE.remove(arg0_m77d4d50651be198a);
   }

   public static String get(long arg0_m31d9e240876b6506) {
      return TOKEN_CACHE.get(arg0_m31d9e240876b6506);
   }

   public static void put(long arg0_me7084993ff7142ea, @Nullable String arg1_me7084993ff7142ea) {
      TOKEN_CACHE.put(arg0_me7084993ff7142ea, arg1_me7084993ff7142ea);
   }
}
