package baritone.utils.schematic;

import baritone.api.command.registry.Registry;
import baritone.api.schematic.ISchematicSystem;
import baritone.api.schematic.format.ISchematicFormat;
import baritone.utils.schematic.format.DefaultSchematicFormats;
import java.io.File;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public enum SchematicSystem implements ISchematicSystem {
   INSTANCE;

   private final Registry<ISchematicFormat> registry = new Registry<>();

   SchematicSystem() {
      Arrays.stream(DefaultSchematicFormats.values()).forEach(this.registry::register);
   }

   @Override
   public Registry<ISchematicFormat> getRegistry() {
      return this.registry;
   }

   @Override
   public Optional<ISchematicFormat> getByFile(File arg0_m678f2b8bb0fa9773) {
      return this.registry.stream().filter(arg1_m384bc7cdabb9531d -> arg1_m384bc7cdabb9531d.isFileType(arg0_m678f2b8bb0fa9773)).findFirst();
   }

   @Override
   public List<String> getFileExtensions() {
      return this.registry.stream().map(ISchematicFormat::getFileExtensions).flatMap(Collection::stream).toList();
   }
}
