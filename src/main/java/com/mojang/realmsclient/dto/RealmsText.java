package com.mojang.realmsclient.dto;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.realmsclient.util.JsonUtils;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsText {
   private static final String TRANSLATION_KEY = "translationKey";
   private static final String ARGS = "args";
   private final String translationKey;
   @Nullable
   private final String[] args;

   private RealmsText(String arg0_mced0d7c723e79f19, @Nullable String[] arg1_mced0d7c723e79f19) {
      this.translationKey = arg0_mced0d7c723e79f19;
      this.args = arg1_mced0d7c723e79f19;
   }

   public static RealmsText parse(JsonObject arg0_m323e632224f5d774) {
      String local1_1_m323e632224f5d774 = JsonUtils.getRequiredString("translationKey", arg0_m323e632224f5d774);
      JsonElement local2_2_m323e632224f5d774 = arg0_m323e632224f5d774.get("args");
      String[] local3_4_m323e632224f5d774;
      if (local2_2_m323e632224f5d774 != null && !local2_2_m323e632224f5d774.isJsonNull()) {
         JsonArray local4_3_m323e632224f5d774 = local2_2_m323e632224f5d774.getAsJsonArray();
         local3_4_m323e632224f5d774 = new String[local4_3_m323e632224f5d774.size()];

         for (int local5_5_m323e632224f5d774 = 0; local5_5_m323e632224f5d774 < local4_3_m323e632224f5d774.size(); local5_5_m323e632224f5d774++) {
            local3_4_m323e632224f5d774[local5_5_m323e632224f5d774] = local4_3_m323e632224f5d774.get(local5_5_m323e632224f5d774).getAsString();
         }
      } else {
         local3_4_m323e632224f5d774 = null;
      }

      return new RealmsText(local1_1_m323e632224f5d774, local3_4_m323e632224f5d774);
   }

   public Component createComponent(Component arg0_m36272d49994c3446) {
      return Objects.requireNonNullElse(this.createComponent(), arg0_m36272d49994c3446);
   }

   @Override
   public String toString() {
      return this.translationKey;
   }

   @Nullable
   public Component createComponent() {
      if (!I18n.exists(this.translationKey)) {
         return null;
      } else {
         return this.args == null ? Component.translatable(this.translationKey) : Component.translatable(this.translationKey, this.args);
      }
   }
}
