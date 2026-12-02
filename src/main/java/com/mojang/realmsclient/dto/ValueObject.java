package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class ValueObject {
   @Override
   public String toString() {
      StringBuilder local1_1_mb3b463bcc86c67c4 = new StringBuilder("{");

      for (Field local5_3_mb3b463bcc86c67c4 : this.getClass().getFields()) {
         if (!isStatic(local5_3_mb3b463bcc86c67c4)) {
            try {
               local1_1_mb3b463bcc86c67c4.append(getName(local5_3_mb3b463bcc86c67c4)).append("=").append(local5_3_mb3b463bcc86c67c4.get(this)).append(" ");
            } catch (IllegalAccessException var7) {
            }
         }
      }

      local1_1_mb3b463bcc86c67c4.deleteCharAt(local1_1_mb3b463bcc86c67c4.length() - 1);
      local1_1_mb3b463bcc86c67c4.append('}');
      return local1_1_mb3b463bcc86c67c4.toString();
   }

   private static String getName(Field arg0_mcd45128b53e644da) {
      SerializedName local1_1_mcd45128b53e644da = arg0_mcd45128b53e644da.getAnnotation(SerializedName.class);
      return local1_1_mcd45128b53e644da != null ? local1_1_mcd45128b53e644da.value() : arg0_mcd45128b53e644da.getName();
   }

   private static boolean isStatic(Field arg0_m3a111a6d77ef465e) {
      return Modifier.isStatic(arg0_m3a111a6d77ef465e.getModifiers());
   }
}
