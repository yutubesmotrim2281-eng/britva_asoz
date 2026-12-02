package net.minecraft.util.profiling.jfr;

import com.mojang.logging.LogUtils;
import java.net.SocketAddress;
import java.nio.file.Path;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.profiling.jfr.callback.ProfiledDuration;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.slf4j.Logger;

public interface JvmProfiler {
   JvmProfiler INSTANCE = new JvmProfiler.NoOpProfiler();

   @Nullable
   ProfiledDuration onStructureGenerate(ChunkPos var1, ResourceKey<Level> var2, Holder<Structure> var3);

   void onPacketSent(ConnectionProtocol var1, PacketType<?> var2, SocketAddress var3, int var4);

   boolean isAvailable();

   boolean start(Environment var1);

   void onServerTick(float var1);

   @Nullable
   ProfiledDuration onWorldLoadedStarted();

   void onPacketReceived(ConnectionProtocol var1, PacketType<?> var2, SocketAddress var3, int var4);

   @Nullable
   ProfiledDuration onChunkGenerate(ChunkPos var1, ResourceKey<Level> var2, String var3);

   boolean isRunning();

   void onRegionFileRead(RegionStorageInfo var1, ChunkPos var2, RegionFileVersion var3, int var4);

   Path stop();

   void onRegionFileWrite(RegionStorageInfo var1, ChunkPos var2, RegionFileVersion var3, int var4);

   class NoOpProfiler implements JvmProfiler {
      private static final Logger LOGGER = LogUtils.getLogger();
      static final ProfiledDuration noOpCommit = arg0_mc21b3eba59d86a66 -> {};

      @Nullable
      @Override
      public ProfiledDuration onChunkGenerate(ChunkPos arg0_m967b2af7b9582a55, ResourceKey<Level> arg1_m967b2af7b9582a55, String arg2_m967b2af7b9582a55) {
         return null;
      }

      @Override
      public void onServerTick(float arg0_m2a250c76bd082fea) {
      }

      @Override
      public boolean start(Environment arg0_m68a5dd935d9bc55e) {
         LOGGER.warn("Attempted to start Flight Recorder, but it's not supported on this JVM");
         return false;
      }

      @Override
      public void onPacketReceived(
         ConnectionProtocol arg0_m191903ddb027f73b, PacketType<?> arg1_m191903ddb027f73b, SocketAddress arg2_m191903ddb027f73b, int arg3_m191903ddb027f73b
      ) {
      }

      @Override
      public boolean isAvailable() {
         return false;
      }

      @Override
      public void onRegionFileWrite(
         RegionStorageInfo arg0_m2c5b09d8814a1817, ChunkPos arg1_m2c5b09d8814a1817, RegionFileVersion arg2_m2c5b09d8814a1817, int arg3_m2c5b09d8814a1817
      ) {
      }

      @Override
      public Path stop() {
         throw new IllegalStateException("Attempted to stop Flight Recorder, but it's not supported on this JVM");
      }

      @Override
      public ProfiledDuration onWorldLoadedStarted() {
         return noOpCommit;
      }

      @Override
      public void onRegionFileRead(
         RegionStorageInfo arg0_m235102e438a2fb43, ChunkPos arg1_m235102e438a2fb43, RegionFileVersion arg2_m235102e438a2fb43, int arg3_m235102e438a2fb43
      ) {
      }

      @Override
      public ProfiledDuration onStructureGenerate(
         ChunkPos arg0_m31ab7e891e49f2a6, ResourceKey<Level> arg1_m31ab7e891e49f2a6, Holder<Structure> arg2_m31ab7e891e49f2a6
      ) {
         return noOpCommit;
      }

      @Override
      public boolean isRunning() {
         return false;
      }

      @Override
      public void onPacketSent(
         ConnectionProtocol arg0_m86fe4977f55e2c3b, PacketType<?> arg1_m86fe4977f55e2c3b, SocketAddress arg2_m86fe4977f55e2c3b, int arg3_m86fe4977f55e2c3b
      ) {
      }
   }
}
