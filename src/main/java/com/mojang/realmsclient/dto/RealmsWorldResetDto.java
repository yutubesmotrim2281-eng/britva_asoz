package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import com.mojang.realmsclient.dto.ValueObject;
import java.util.Set;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsWorldResetDto extends ValueObject implements com.mojang.realmsclient.dto.ReflectionBasedSerialization {
   @SerializedName("seed")
   private final String seed;
   @SerializedName("worldTemplateId")
   private final long worldTemplateId;
   @SerializedName("levelType")
   private final int levelType;
   @SerializedName("generateStructures")
   private final boolean generateStructures;
   @SerializedName("experiments")
   private final Set<String> experiments;

   public RealmsWorldResetDto(
      String arg0_meb3cab5c7fa4fc43,
      long arg1_meb3cab5c7fa4fc43,
      int arg2_meb3cab5c7fa4fc43,
      boolean arg3_meb3cab5c7fa4fc43,
      Set<String> arg4_meb3cab5c7fa4fc43
   ) {
      this.seed = arg0_meb3cab5c7fa4fc43;
      this.worldTemplateId = arg1_meb3cab5c7fa4fc43;
      this.levelType = arg2_meb3cab5c7fa4fc43;
      this.generateStructures = arg3_meb3cab5c7fa4fc43;
      this.experiments = arg4_meb3cab5c7fa4fc43;
   }
}
