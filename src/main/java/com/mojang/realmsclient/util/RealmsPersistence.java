package com.mojang.realmsclient.util;

import com.google.gson.annotations.SerializedName;
import com.mojang.logging.LogUtils;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.dto.GuardedSerializer;
import com.mojang.realmsclient.dto.ReflectionBasedSerialization;

@OnlyIn(Dist.CLIENT)
public class RealmsPersistence {
   private static final String FILE_NAME = "realms_persistence.json";
   private static final com.mojang.realmsclient.dto.GuardedSerializer GSON = new com.mojang.realmsclient.dto.GuardedSerializer();
   private static final Logger LOGGER = LogUtils.getLogger();

   private static Path getPathToData() {
      return Minecraft.getInstance().gameDirectory.toPath().resolve("realms_persistence.json");
   }

   public void save(RealmsPersistence.RealmsPersistenceData arg0_m396ba7de5ca34d1e) {
      writeFile(arg0_m396ba7de5ca34d1e);
   }

   public RealmsPersistence.RealmsPersistenceData read() {
      return readFile();
   }

   public static void writeFile(RealmsPersistence.RealmsPersistenceData arg0_m0e568d1772cd6dae) {
      Path local1_1_m0e568d1772cd6dae = getPathToData();

      try {
         Files.writeString(local1_1_m0e568d1772cd6dae, GSON.toJson(arg0_m0e568d1772cd6dae), StandardCharsets.UTF_8);
      } catch (Exception var3) {
      }
   }

   public static RealmsPersistence.RealmsPersistenceData readFile() {
      Path local0_0_mcd2bc7ae009a642d = getPathToData();

      try {
         String local1_1_mcd2bc7ae009a642d = Files.readString(local0_0_mcd2bc7ae009a642d, StandardCharsets.UTF_8);
         RealmsPersistence.RealmsPersistenceData local2_2_mcd2bc7ae009a642d = GSON.fromJson(local1_1_mcd2bc7ae009a642d, RealmsPersistence.RealmsPersistenceData.class);
         if (local2_2_mcd2bc7ae009a642d != null) {
            return local2_2_mcd2bc7ae009a642d;
         }
      } catch (NoSuchFileException var3) {
      } catch (Exception local1_7_mcd2bc7ae009a642d) {
         LOGGER.warn("Failed to read Realms storage {}", local0_0_mcd2bc7ae009a642d, local1_7_mcd2bc7ae009a642d);
      }

      return new RealmsPersistence.RealmsPersistenceData();
   }

   @OnlyIn(Dist.CLIENT)
   public static class RealmsPersistenceData implements com.mojang.realmsclient.dto.ReflectionBasedSerialization {
      @SerializedName("newsLink")
      public String newsLink;
      @SerializedName("hasUnreadNews")
      public boolean hasUnreadNews;
   }
}
