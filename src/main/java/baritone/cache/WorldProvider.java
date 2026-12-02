package baritone.cache;

import baritone.Baritone;
import baritone.api.cache.IWorldProvider;
import baritone.api.utils.IPlayerContext;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import org.apache.commons.lang3.SystemUtils;

public class WorldProvider implements IWorldProvider {
   private static final Map<Path, WorldData> worldCache = new HashMap<>();
   private final Baritone baritone;
   private final IPlayerContext ctx;
   private WorldData currentWorld;
   private Level mcWorld;
   private static final Set<Path> readmeWritten = ConcurrentHashMap.newKeySet();

   public final void initWorld(Level arg0_m25e3dcaa20929476) {
      this.getSaveDirectories(arg0_m25e3dcaa20929476)
         .ifPresent(
            arg1_m471640478e4e8b78 -> {
               Path local3_1_m471640478e4e8b78 = arg1_m471640478e4e8b78.getA();
               Path local4_2_m471640478e4e8b78 = arg1_m471640478e4e8b78.getB();
               if (readmeWritten.add(local4_2_m471640478e4e8b78)) {
                  try {
                     Files.createDirectories(local4_2_m471640478e4e8b78);
                     Path local5_4_m471640478e4e8b78 = local4_2_m471640478e4e8b78.resolve("readme.txt");
                     if (!Files.exists(local5_4_m471640478e4e8b78)) {
                        Files.write(local5_4_m471640478e4e8b78, "https://github.com/cabaletta/baritone".getBytes(StandardCharsets.US_ASCII));
                     }
                  } catch (IOException var10) {
                  }
               }

               Path local5_8_m471640478e4e8b78 = this.getWorldDataDirectory(local3_1_m471640478e4e8b78, arg0_m25e3dcaa20929476);

               try {
                  Files.createDirectories(local5_8_m471640478e4e8b78);
               } catch (IOException var9) {
               }

               System.out.println("Baritone world data dir: " + local5_8_m471640478e4e8b78);
               synchronized (worldCache) {
                  this.currentWorld = worldCache.computeIfAbsent(
                     local5_8_m471640478e4e8b78, arg1_m07015da8d13703d0 -> new WorldData(arg1_m07015da8d13703d0, arg0_m25e3dcaa20929476.dimensionType())
                  );
               }

               this.mcWorld = this.ctx.world();
            }
         );
   }

   public final WorldData getCurrentWorld() {
      this.detectAndHandleBrokenLoading();
      return this.currentWorld;
   }

   private void detectAndHandleBrokenLoading() {
      if (this.mcWorld != this.ctx.world()) {
         if (this.currentWorld != null) {
            System.out.println("mc.world unloaded unnoticed! Unloading Baritone cache now.");
            this.closeWorld();
         }

         if (this.ctx.world() != null) {
            System.out.println("mc.world loaded unnoticed! Loading Baritone cache now.");
            this.initWorld(this.ctx.world());
         }
      } else if (this.currentWorld == null
         && this.ctx.world() != null
         && (this.ctx.minecraft().hasSingleplayerServer() || this.ctx.minecraft().getCurrentServer() != null)) {
         System.out.println("Retrying to load Baritone cache");
         this.initWorld(this.ctx.world());
      }
   }

   private Optional<Tuple<Path, Path>> getSaveDirectories(Level arg0_m7f17ee6456dc4b62) {
      Path local3_3_m7f17ee6456dc4b62;
      Path local2_12_m7f17ee6456dc4b62;
      if (this.ctx.minecraft().hasSingleplayerServer()) {
         local2_12_m7f17ee6456dc4b62 = this.ctx.minecraft().getSingleplayerServer().getWorldPath(LevelResource.ROOT);
         if (local2_12_m7f17ee6456dc4b62.relativize(this.ctx.minecraft().gameDirectory.toPath()).getNameCount() != 2) {
            local2_12_m7f17ee6456dc4b62 = local2_12_m7f17ee6456dc4b62.getParent();
         }

         local2_12_m7f17ee6456dc4b62 = local2_12_m7f17ee6456dc4b62.resolve("baritone");
         local3_3_m7f17ee6456dc4b62 = local2_12_m7f17ee6456dc4b62;
      } else {
         ServerData local5_5_m7f17ee6456dc4b62 = this.ctx.minecraft().getCurrentServer();
         if (local5_5_m7f17ee6456dc4b62 == null) {
            System.out.println("World seems to be a replay. Not loading Baritone cache.");
            this.currentWorld = null;
            this.mcWorld = this.ctx.world();
            return Optional.empty();
         }

         String local4_8_m7f17ee6456dc4b62 = local5_5_m7f17ee6456dc4b62.isRealm() ? "realms" : local5_5_m7f17ee6456dc4b62.ip;
         if (SystemUtils.IS_OS_WINDOWS) {
            local4_8_m7f17ee6456dc4b62 = local4_8_m7f17ee6456dc4b62.replace(":", "_");
         }

         local2_12_m7f17ee6456dc4b62 = this.baritone.getDirectory().resolve(local4_8_m7f17ee6456dc4b62);
         local3_3_m7f17ee6456dc4b62 = this.baritone.getDirectory();
      }

      return Optional.of(new Tuple<>(local2_12_m7f17ee6456dc4b62, local3_3_m7f17ee6456dc4b62));
   }

   public final void closeWorld() {
      WorldData local1_1_m2f515964acbb3e86 = this.currentWorld;
      this.currentWorld = null;
      this.mcWorld = null;
      if (local1_1_m2f515964acbb3e86 != null) {
         local1_1_m2f515964acbb3e86.onClose();
      }
   }

   public WorldProvider(Baritone arg0_m21300305dc66d97e) {
      this.baritone = arg0_m21300305dc66d97e;
      this.ctx = arg0_m21300305dc66d97e.getPlayerContext();
   }

   private Path getWorldDataDirectory(Path arg0_m4509000c4d7bff5a, Level arg1_m4509000c4d7bff5a) {
      ResourceLocation local3_1_m4509000c4d7bff5a = arg1_m4509000c4d7bff5a.dimension().location();
      int local4_2_m4509000c4d7bff5a = arg1_m4509000c4d7bff5a.dimensionType().logicalHeight();
      return arg0_m4509000c4d7bff5a.resolve(local3_1_m4509000c4d7bff5a.getNamespace())
         .resolve(local3_1_m4509000c4d7bff5a.getPath() + "_" + local4_2_m4509000c4d7bff5a);
   }
}
