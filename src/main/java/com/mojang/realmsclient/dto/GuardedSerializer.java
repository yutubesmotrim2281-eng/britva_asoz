package com.mojang.realmsclient.dto;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GuardedSerializer {
   private final Gson gson = new Gson();

   @Nullable
   public <T extends com.mojang.realmsclient.dto.ReflectionBasedSerialization> T fromJson(String arg0_m7657597ee69e85c4, Class<T> arg1_m7657597ee69e85c4) {
      return this.gson.fromJson(arg0_m7657597ee69e85c4, arg1_m7657597ee69e85c4);
   }

   public String toJson(JsonElement arg0_ma89f039ad0939c28) {
      return this.gson.toJson(arg0_ma89f039ad0939c28);
   }

   public String toJson(com.mojang.realmsclient.dto.ReflectionBasedSerialization arg0_mc6d64fc0d93229c3) {
      return this.gson.toJson(arg0_mc6d64fc0d93229c3);
   }
}
