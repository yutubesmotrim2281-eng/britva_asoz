package net.minecraft.world.level.storage;

import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;

public class PlayerDataStorage {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final File playerDir;
   protected final DataFixer fixerUpper;
   private static final DateTimeFormatter FORMATTER = FileNameDateFormatter.create();

   public Optional<CompoundTag> load(Player arg0_m4e1a1663e7b69308) {
      Optional<CompoundTag> local2_1_m4e1a1663e7b69308 = this.load(arg0_m4e1a1663e7b69308, ".dat");
      if (local2_1_m4e1a1663e7b69308.isEmpty()) {
         this.backup(arg0_m4e1a1663e7b69308, ".dat");
      }

      return local2_1_m4e1a1663e7b69308.or(() -> this.load(arg0_m4e1a1663e7b69308, ".dat_old")).map(arg1_mc7f6d52e9be5ac0d -> {
         int local3_1_mc7f6d52e9be5ac0d = NbtUtils.getDataVersion(arg1_mc7f6d52e9be5ac0d, -1);
         arg1_mc7f6d52e9be5ac0d = DataFixTypes.PLAYER.updateToCurrentVersion(this.fixerUpper, arg1_mc7f6d52e9be5ac0d, local3_1_mc7f6d52e9be5ac0d);
         arg0_m4e1a1663e7b69308.load(arg1_mc7f6d52e9be5ac0d);
         return arg1_mc7f6d52e9be5ac0d;
      });
   }

   public PlayerDataStorage(LevelStorageSource.LevelStorageAccess arg0_m097b69e4c5811cf5, DataFixer arg1_m097b69e4c5811cf5) {
      this.fixerUpper = arg1_m097b69e4c5811cf5;
      this.playerDir = arg0_m097b69e4c5811cf5.getLevelPath(LevelResource.PLAYER_DATA_DIR).toFile();
      this.playerDir.mkdirs();
   }

   public void save(Player arg0_m899ff9de9874657a) {
      try {
         CompoundTag local2_1_m899ff9de9874657a = arg0_m899ff9de9874657a.saveWithoutId(new CompoundTag());
         Path local3_2_m899ff9de9874657a = this.playerDir.toPath();
         Path local4_3_m899ff9de9874657a = Files.createTempFile(local3_2_m899ff9de9874657a, arg0_m899ff9de9874657a.getStringUUID() + "-", ".dat");
         NbtIo.writeCompressed(local2_1_m899ff9de9874657a, local4_3_m899ff9de9874657a);
         Path local5_4_m899ff9de9874657a = local3_2_m899ff9de9874657a.resolve(arg0_m899ff9de9874657a.getStringUUID() + ".dat");
         Path local6_5_m899ff9de9874657a = local3_2_m899ff9de9874657a.resolve(arg0_m899ff9de9874657a.getStringUUID() + ".dat_old");
         Util.safeReplaceFile(local5_4_m899ff9de9874657a, local4_3_m899ff9de9874657a, local6_5_m899ff9de9874657a);
      } catch (Exception local2_8_m899ff9de9874657a) {
         LOGGER.warn("Failed to save player data for {}", arg0_m899ff9de9874657a.getName().getString());
      }
   }

   private void backup(Player arg0_mf5913b5c59a17825, String arg1_mf5913b5c59a17825) {
      Path local3_1_mf5913b5c59a17825 = this.playerDir.toPath();
      Path local4_2_mf5913b5c59a17825 = local3_1_mf5913b5c59a17825.resolve(arg0_mf5913b5c59a17825.getStringUUID() + arg1_mf5913b5c59a17825);
      Path local5_3_mf5913b5c59a17825 = local3_1_mf5913b5c59a17825.resolve(
         arg0_mf5913b5c59a17825.getStringUUID() + "_corrupted_" + LocalDateTime.now().format(FORMATTER) + arg1_mf5913b5c59a17825
      );
      if (Files.isRegularFile(local4_2_mf5913b5c59a17825)) {
         try {
            Files.copy(local4_2_mf5913b5c59a17825, local5_3_mf5913b5c59a17825, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
         } catch (Exception local6_7_mf5913b5c59a17825) {
            LOGGER.warn("Failed to copy the player.dat file for {}", arg0_mf5913b5c59a17825.getName().getString(), local6_7_mf5913b5c59a17825);
         }
      }
   }

   private Optional<CompoundTag> load(Player arg0_m40d0421057c63b1c, String arg1_m40d0421057c63b1c) {
      File local3_1_m40d0421057c63b1c = new File(this.playerDir, arg0_m40d0421057c63b1c.getStringUUID() + arg1_m40d0421057c63b1c);
      if (local3_1_m40d0421057c63b1c.exists() && local3_1_m40d0421057c63b1c.isFile()) {
         try {
            return Optional.of(NbtIo.readCompressed(local3_1_m40d0421057c63b1c.toPath(), NbtAccounter.unlimitedHeap()));
         } catch (Exception local4_5_m40d0421057c63b1c) {
            LOGGER.warn("Failed to load player data for {}", arg0_m40d0421057c63b1c.getName().getString());
         }
      }

      return Optional.empty();
   }
}
