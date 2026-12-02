package baritone.utils.schematic.format;

import baritone.api.schematic.IStaticSchematic;
import baritone.api.schematic.format.ISchematicFormat;
import baritone.utils.schematic.format.defaults.LitematicaSchematic;
import baritone.utils.schematic.format.defaults.MCEditSchematic;
import baritone.utils.schematic.format.defaults.SpongeSchematic;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import org.apache.commons.io.FilenameUtils;

public enum DefaultSchematicFormats implements ISchematicFormat {
   MCEDIT("schematic") {
      @Override
      public IStaticSchematic parse(InputStream arg0_md82d61ce60c4bd45) throws IOException {
         return new MCEditSchematic(NbtIo.readCompressed(arg0_md82d61ce60c4bd45, NbtAccounter.unlimitedHeap()));
      }
   },
   SPONGE("schem") {
      @Override
      public IStaticSchematic parse(InputStream arg0_m14debd4a9d26fc98) throws IOException {
         CompoundTag local2_1_m14debd4a9d26fc98 = NbtIo.readCompressed(arg0_m14debd4a9d26fc98, NbtAccounter.unlimitedHeap());
         int local3_2_m14debd4a9d26fc98 = local2_1_m14debd4a9d26fc98.getInt("Version");
         switch (local3_2_m14debd4a9d26fc98) {
            case 1:
            case 2:
               return new SpongeSchematic(local2_1_m14debd4a9d26fc98);
            default:
               throw new UnsupportedOperationException("Unsupported Version of a Sponge Schematic");
         }
      }
   },
   LITEMATICA("litematic") {
      @Override
      public IStaticSchematic parse(InputStream arg0_m610705e026d85211) throws IOException {
         CompoundTag local2_1_m610705e026d85211 = NbtIo.readCompressed(arg0_m610705e026d85211, NbtAccounter.unlimitedHeap());
         int local3_2_m610705e026d85211 = local2_1_m610705e026d85211.getInt("Version");
         switch (local3_2_m610705e026d85211) {
            case 4:
            case 5:
               throw new UnsupportedOperationException("This litematic Version is too old.");
            case 6:
               throw new UnsupportedOperationException("This litematic Version is too old.");
            case 7:
               return new LitematicaSchematic(local2_1_m610705e026d85211);
            default:
               throw new UnsupportedOperationException("Unsuported Version of a Litematica Schematic");
         }
      }
   };

   private final String extension;

   DefaultSchematicFormats(String arg2_md862bfddefbbabac) {
      this.extension = arg2_md862bfddefbbabac;
   }

   @Override
   public boolean isFileType(File arg0_m8e9b3bdadf16fdf5) {
      return this.extension.equalsIgnoreCase(FilenameUtils.getExtension(arg0_m8e9b3bdadf16fdf5.getAbsolutePath()));
   }

   @Override
   public List<String> getFileExtensions() {
      return Collections.singletonList(this.extension);
   }
}
