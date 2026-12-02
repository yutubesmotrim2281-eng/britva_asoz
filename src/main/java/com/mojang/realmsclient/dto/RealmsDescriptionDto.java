package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import com.mojang.realmsclient.dto.ValueObject;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsDescriptionDto extends ValueObject implements com.mojang.realmsclient.dto.ReflectionBasedSerialization {
   @SerializedName("name")
   public String name;
   @SerializedName("description")
   public String description;

   public RealmsDescriptionDto(String arg0_mcbdd323b12c1c071, String arg1_mcbdd323b12c1c071) {
      this.name = arg0_mcbdd323b12c1c071;
      this.description = arg1_mcbdd323b12c1c071;
   }
}
