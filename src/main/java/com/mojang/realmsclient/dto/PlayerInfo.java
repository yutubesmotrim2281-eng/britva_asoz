package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import com.mojang.realmsclient.dto.ValueObject;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PlayerInfo extends ValueObject implements com.mojang.realmsclient.dto.ReflectionBasedSerialization {
   @Nullable
   @SerializedName("name")
   private String name;
   @SerializedName("uuid")
   private UUID uuid;
   @SerializedName("operator")
   private boolean operator;
   @SerializedName("accepted")
   private boolean accepted;
   @SerializedName("online")
   private boolean online;

   public void setOnline(boolean arg0_mc81946ce6278430b) {
      this.online = arg0_mc81946ce6278430b;
   }

   public void setName(String arg0_m4c4e7af2357af889) {
      this.name = arg0_m4c4e7af2357af889;
   }

   public void setOperator(boolean arg0_mf29fe1cc541ee700) {
      this.operator = arg0_mf29fe1cc541ee700;
   }

   public boolean getOnline() {
      return this.online;
   }

   public void setAccepted(boolean arg0_m26c970b53dde9efe) {
      this.accepted = arg0_m26c970b53dde9efe;
   }

   public UUID getUuid() {
      return this.uuid;
   }

   public void setUuid(UUID arg0_mc21f23b3e57d12d5) {
      this.uuid = arg0_mc21f23b3e57d12d5;
   }

   public boolean isOperator() {
      return this.operator;
   }

   public boolean getAccepted() {
      return this.accepted;
   }

   public String getName() {
      return this.name == null ? "" : this.name;
   }
}
