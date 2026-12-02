package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.mojang.realmsclient.util.JsonUtils;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.StringUtil;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsWorldOptions extends ValueObject {
   public final boolean pvp;
   public final boolean spawnMonsters;
   public final int spawnProtection;
   public final boolean commandBlocks;
   public final boolean forceGameMode;
   public final int difficulty;
   public final int gameMode;
   public final boolean hardcore;
   private final String slotName;
   public final String version;
   public final RealmsServer.Compatibility compatibility;
   public long templateId;
   @Nullable
   public String templateImage;
   public boolean empty;
   private static final boolean Бя = false;
   private static final boolean БЭ = true;
   private static final boolean БД = true;
   private static final int нп = 0;
   private static final boolean Б弟 = false;
   private static final int DEFAULT_DIFFICULTY = 2;
   private static final int нМ = 0;
   private static final boolean Бт = false;
   private static final String ЬА = "";
   private static final String ЬЯ = "";
   private static final RealmsServer.Compatibility DEFAULT_COMPATIBILITY = RealmsServer.Compatibility.UNVERIFIABLE;
   private static final long DEFAULT_TEMPLATE_ID = -1L;
   private static final String DEFAULT_TEMPLATE_IMAGE = null;

   public static RealmsWorldOptions parse(JsonObject arg0_mfe642c0b61515a32, RealmsSettings arg1_mfe642c0b61515a32) {
      RealmsWorldOptions local2_1_mfe642c0b61515a32 = new RealmsWorldOptions(
         JsonUtils.getBooleanOr("pvp", arg0_mfe642c0b61515a32, true),
         JsonUtils.getBooleanOr("spawnMonsters", arg0_mfe642c0b61515a32, true),
         JsonUtils.getIntOr("spawnProtection", arg0_mfe642c0b61515a32, 0),
         JsonUtils.getBooleanOr("commandBlocks", arg0_mfe642c0b61515a32, false),
         JsonUtils.getIntOr("difficulty", arg0_mfe642c0b61515a32, 2),
         JsonUtils.getIntOr("gameMode", arg0_mfe642c0b61515a32, 0),
         arg1_mfe642c0b61515a32.hardcore(),
         JsonUtils.getBooleanOr("forceGameMode", arg0_mfe642c0b61515a32, false),
         JsonUtils.getRequiredStringOr("slotName", arg0_mfe642c0b61515a32, ""),
         JsonUtils.getRequiredStringOr("version", arg0_mfe642c0b61515a32, ""),
         RealmsServer.getCompatibility(JsonUtils.getRequiredStringOr("compatibility", arg0_mfe642c0b61515a32, RealmsServer.Compatibility.UNVERIFIABLE.name()))
      );
      local2_1_mfe642c0b61515a32.templateId = JsonUtils.getLongOr("worldTemplateId", arg0_mfe642c0b61515a32, -1L);
      local2_1_mfe642c0b61515a32.templateImage = JsonUtils.getStringOr("worldTemplateImage", arg0_mfe642c0b61515a32, DEFAULT_TEMPLATE_IMAGE);
      return local2_1_mfe642c0b61515a32;
   }

   public static RealmsWorldOptions createDefaultsWith(
      GameType arg0_mc9713f538c29e995,
      Difficulty arg1_mc9713f538c29e995,
      boolean arg2_mc9713f538c29e995,
      String arg3_mc9713f538c29e995,
      String arg4_mc9713f538c29e995
   ) {
      return new RealmsWorldOptions(
         true,
         true,
         0,
         false,
         arg1_mc9713f538c29e995.getId(),
         arg0_mc9713f538c29e995.getId(),
         arg2_mc9713f538c29e995,
         false,
         arg4_mc9713f538c29e995,
         arg3_mc9713f538c29e995,
         DEFAULT_COMPATIBILITY
      );
   }

   public static RealmsWorldOptions createEmptyDefaults() {
      RealmsWorldOptions local0_0_mfc5050534504d665 = createDefaults();
      local0_0_mfc5050534504d665.setEmpty(true);
      return local0_0_mfc5050534504d665;
   }

   public String getSlotName(int arg0_mf3c7e53a0d0edd06) {
      if (StringUtil.isBlank(this.slotName)) {
         return this.empty ? I18n.get("mco.configure.world.slot.empty") : this.getDefaultSlotName(arg0_mf3c7e53a0d0edd06);
      } else {
         return this.slotName;
      }
   }

   public static RealmsWorldOptions createDefaults() {
      return new RealmsWorldOptions(true, true, 0, false, 2, 0, false, false, "", "", DEFAULT_COMPATIBILITY);
   }

   public static RealmsWorldOptions createFromSettings(LevelSettings arg0_m3716e68fff89ca14, String arg1_m3716e68fff89ca14) {
      return createDefaultsWith(
         arg0_m3716e68fff89ca14.gameType(),
         arg0_m3716e68fff89ca14.difficulty(),
         arg0_m3716e68fff89ca14.hardcore(),
         arg1_m3716e68fff89ca14,
         arg0_m3716e68fff89ca14.levelName()
      );
   }

   public String toJson() {
      JsonObject local1_1_m7a6c8ff567eb50a1 = new JsonObject();
      if (!this.pvp) {
         local1_1_m7a6c8ff567eb50a1.addProperty("pvp", this.pvp);
      }

      if (!this.spawnMonsters) {
         local1_1_m7a6c8ff567eb50a1.addProperty("spawnMonsters", this.spawnMonsters);
      }

      if (this.spawnProtection != 0) {
         local1_1_m7a6c8ff567eb50a1.addProperty("spawnProtection", this.spawnProtection);
      }

      if (this.commandBlocks) {
         local1_1_m7a6c8ff567eb50a1.addProperty("commandBlocks", this.commandBlocks);
      }

      if (this.difficulty != 2) {
         local1_1_m7a6c8ff567eb50a1.addProperty("difficulty", this.difficulty);
      }

      if (this.gameMode != 0) {
         local1_1_m7a6c8ff567eb50a1.addProperty("gameMode", this.gameMode);
      }

      if (this.hardcore) {
         local1_1_m7a6c8ff567eb50a1.addProperty("hardcore", this.hardcore);
      }

      if (this.forceGameMode) {
         local1_1_m7a6c8ff567eb50a1.addProperty("forceGameMode", this.forceGameMode);
      }

      if (!Objects.equals(this.slotName, "")) {
         local1_1_m7a6c8ff567eb50a1.addProperty("slotName", this.slotName);
      }

      if (!Objects.equals(this.version, "")) {
         local1_1_m7a6c8ff567eb50a1.addProperty("version", this.version);
      }

      if (this.compatibility != DEFAULT_COMPATIBILITY) {
         local1_1_m7a6c8ff567eb50a1.addProperty("compatibility", this.compatibility.name());
      }

      return local1_1_m7a6c8ff567eb50a1.toString();
   }

   public RealmsWorldOptions clone() {
      return new RealmsWorldOptions(
         this.pvp,
         this.spawnMonsters,
         this.spawnProtection,
         this.commandBlocks,
         this.difficulty,
         this.gameMode,
         this.hardcore,
         this.forceGameMode,
         this.slotName,
         this.version,
         this.compatibility
      );
   }

   public RealmsWorldOptions(
      boolean arg0_me97158a5a16d98a7,
      boolean arg1_me97158a5a16d98a7,
      int arg2_me97158a5a16d98a7,
      boolean arg3_me97158a5a16d98a7,
      int arg4_me97158a5a16d98a7,
      int arg5_me97158a5a16d98a7,
      boolean arg6_me97158a5a16d98a7,
      boolean arg7_me97158a5a16d98a7,
      String arg8_me97158a5a16d98a7,
      String arg9_me97158a5a16d98a7,
      RealmsServer.Compatibility arg10_me97158a5a16d98a7
   ) {
      this.pvp = arg0_me97158a5a16d98a7;
      this.spawnMonsters = arg1_me97158a5a16d98a7;
      this.spawnProtection = arg2_me97158a5a16d98a7;
      this.commandBlocks = arg3_me97158a5a16d98a7;
      this.difficulty = arg4_me97158a5a16d98a7;
      this.gameMode = arg5_me97158a5a16d98a7;
      this.hardcore = arg6_me97158a5a16d98a7;
      this.forceGameMode = arg7_me97158a5a16d98a7;
      this.slotName = arg8_me97158a5a16d98a7;
      this.version = arg9_me97158a5a16d98a7;
      this.compatibility = arg10_me97158a5a16d98a7;
   }

   public void setEmpty(boolean arg0_m2314054ec518e91a) {
      this.empty = arg0_m2314054ec518e91a;
   }

   public String getDefaultSlotName(int arg0_m72fadf75d3268afb) {
      return I18n.get("mco.configure.world.slot", arg0_m72fadf75d3268afb);
   }
}
