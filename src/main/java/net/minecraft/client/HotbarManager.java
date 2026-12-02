package net.minecraft.client;

import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import java.nio.file.Path;
import net.minecraft.client.player.inventory.Hotbar;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class HotbarManager {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final int NUM_HOTBAR_GROUPS = 9;
   private final Path optionsFile;
   private final DataFixer fixerUpper;
   private final Hotbar[] hotbars = new Hotbar[9];
   private boolean loaded;

   public void save() {
      try {
         CompoundTag local1_1_mf237a59475aa9b21 = NbtUtils.addCurrentDataVersion(new CompoundTag());

         for (int local2_2_mf237a59475aa9b21 = 0; local2_2_mf237a59475aa9b21 < 9; local2_2_mf237a59475aa9b21++) {
            Hotbar local3_3_mf237a59475aa9b21 = this.get(local2_2_mf237a59475aa9b21);
            DataResult<Tag> local4_4_mf237a59475aa9b21 = Hotbar.CODEC.encodeStart(NbtOps.INSTANCE, local3_3_mf237a59475aa9b21);
            local1_1_mf237a59475aa9b21.put(String.valueOf(local2_2_mf237a59475aa9b21), local4_4_mf237a59475aa9b21.getOrThrow());
         }

         NbtIo.write(local1_1_mf237a59475aa9b21, this.optionsFile);
      } catch (Exception local1_9_mf237a59475aa9b21) {
         LOGGER.error("Failed to save creative mode options", local1_9_mf237a59475aa9b21);
      }
   }

   public Hotbar get(int arg0_m2bbe88e416e5a66e) {
      if (!this.loaded) {
         this.load();
         this.loaded = true;
      }

      return this.hotbars[arg0_m2bbe88e416e5a66e];
   }

   public HotbarManager(Path arg0_mcccd52c70c17d0bc, DataFixer arg1_mcccd52c70c17d0bc) {
      this.optionsFile = arg0_mcccd52c70c17d0bc.resolve("hotbar.nbt");
      this.fixerUpper = arg1_mcccd52c70c17d0bc;

      for (int local3_1_mcccd52c70c17d0bc = 0; local3_1_mcccd52c70c17d0bc < 9; local3_1_mcccd52c70c17d0bc++) {
         this.hotbars[local3_1_mcccd52c70c17d0bc] = new Hotbar();
      }
   }

   private void load() {
      try {
         CompoundTag local1_1_mad82c5a16ad76722 = NbtIo.read(this.optionsFile);
         if (local1_1_mad82c5a16ad76722 == null) {
            return;
         }

         int local2_4_mad82c5a16ad76722 = NbtUtils.getDataVersion(local1_1_mad82c5a16ad76722, 1343);
         local1_1_mad82c5a16ad76722 = DataFixTypes.HOTBAR.updateToCurrentVersion(this.fixerUpper, local1_1_mad82c5a16ad76722, local2_4_mad82c5a16ad76722);

         for (int local3_5_mad82c5a16ad76722 = 0; local3_5_mad82c5a16ad76722 < 9; local3_5_mad82c5a16ad76722++) {
            this.hotbars[local3_5_mad82c5a16ad76722] = Hotbar.CODEC
               .parse(NbtOps.INSTANCE, local1_1_mad82c5a16ad76722.get(String.valueOf(local3_5_mad82c5a16ad76722)))
               .resultOrPartial(arg0_m2b58eefd18a6f1c3 -> LOGGER.warn("Failed to parse hotbar: {}", arg0_m2b58eefd18a6f1c3))
               .orElseGet(Hotbar::new);
         }
      } catch (Exception local1_8_mad82c5a16ad76722) {
         LOGGER.error("Failed to load creative mode options", local1_8_mad82c5a16ad76722);
      }
   }
}
