package net.minecraft;

import java.util.Date;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.storage.DataVersion;

public interface WorldVersion {
   int getProtocolVersion();

   boolean isStable();

   Date getBuildTime();

   String getId();

   int getPackVersion(PackType var1);

   DataVersion getDataVersion();

   String getName();
}
