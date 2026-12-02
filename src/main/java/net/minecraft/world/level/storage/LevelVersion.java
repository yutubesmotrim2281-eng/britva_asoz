package net.minecraft.world.level.storage;

import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import net.minecraft.SharedConstants;

public class LevelVersion {
   private final int levelDataVersion;
   private final long lastPlayed;
   private final String minecraftVersionName;
   private final DataVersion minecraftVersion;
   private final boolean snapshot;

   public boolean snapshot() {
      return this.snapshot;
   }

   private LevelVersion(
      int arg0_m743b14f0ec62a27b,
      long arg1_m743b14f0ec62a27b,
      String arg2_m743b14f0ec62a27b,
      int arg3_m743b14f0ec62a27b,
      String arg4_m743b14f0ec62a27b,
      boolean arg5_m743b14f0ec62a27b
   ) {
      this.levelDataVersion = arg0_m743b14f0ec62a27b;
      this.lastPlayed = arg1_m743b14f0ec62a27b;
      this.minecraftVersionName = arg2_m743b14f0ec62a27b;
      this.minecraftVersion = new DataVersion(arg3_m743b14f0ec62a27b, arg4_m743b14f0ec62a27b);
      this.snapshot = arg5_m743b14f0ec62a27b;
   }

   public int levelDataVersion() {
      return this.levelDataVersion;
   }

   public static LevelVersion parse(Dynamic<?> arg0_m0d69063519a81453) {
      int local1_1_m0d69063519a81453 = arg0_m0d69063519a81453.get("version").asInt(0);
      long local2_2_m0d69063519a81453 = arg0_m0d69063519a81453.get("LastPlayed").asLong(0L);
      OptionalDynamic<?> local4_3_m0d69063519a81453 = arg0_m0d69063519a81453.get("Version");
      return local4_3_m0d69063519a81453.result().isPresent()
         ? new LevelVersion(
            local1_1_m0d69063519a81453,
            local2_2_m0d69063519a81453,
            local4_3_m0d69063519a81453.get("Name").asString(SharedConstants.getCurrentVersion().getName()),
            local4_3_m0d69063519a81453.get("Id").asInt(SharedConstants.getCurrentVersion().getDataVersion().getVersion()),
            local4_3_m0d69063519a81453.get("Series").asString(DataVersion.MAIN_SERIES),
            local4_3_m0d69063519a81453.get("Snapshot").asBoolean(!SharedConstants.getCurrentVersion().isStable())
         )
         : new LevelVersion(local1_1_m0d69063519a81453, local2_2_m0d69063519a81453, "", 0, DataVersion.MAIN_SERIES, false);
   }

   public String minecraftVersionName() {
      return this.minecraftVersionName;
   }

   public DataVersion minecraftVersion() {
      return this.minecraftVersion;
   }

   public long lastPlayed() {
      return this.lastPlayed;
   }
}
