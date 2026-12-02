package baritone.utils.schematic.schematica;

import baritone.api.schematic.IStaticSchematic;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Tuple;
import sg.SchematicaApiMarker;
import sg.SchematicaClientProxy;

public enum SchematicaHelper {
   ;

   public static boolean isSchematicaPresent() {
      try {
         Class.forName(sg.SchematicaApiMarker.class.getName());
         return true;
      } catch (ClassNotFoundException | NoClassDefFoundError local0_3_m5cd56b4bc1507b57) {
         return false;
      }
   }

   public static Optional<Tuple<IStaticSchematic, BlockPos>> getOpenSchematic() {
      return Optional.ofNullable(sg.SchematicaClientProxy.schematicWorld)
         .map(arg0_ma163384ae33f166a -> new Tuple<>(new SchematicAdapter(arg0_ma163384ae33f166a), arg0_ma163384ae33f166a.position));
   }
}
