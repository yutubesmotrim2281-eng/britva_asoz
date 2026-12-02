package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

public enum EntityClassById implements IDatatypeFor<EntityType> {
   INSTANCE;

   public EntityType get(IDatatypeContext arg0_m574cadc8cd72f601) throws CommandException {
      ResourceLocation local2_1_m574cadc8cd72f601 = ResourceLocation.parse(arg0_m574cadc8cd72f601.getConsumer().getString());
      EntityType local3_2_m574cadc8cd72f601;
      if ((local3_2_m574cadc8cd72f601 = BuiltInRegistries.ENTITY_TYPE.getOptional(local2_1_m574cadc8cd72f601).orElse(null)) == null) {
         throw new IllegalArgumentException("no entity found by that id");
      } else {
         return local3_2_m574cadc8cd72f601;
      }
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_mde6fd296b53201e5) throws CommandException {
      return new TabCompleteHelper()
         .append(BuiltInRegistries.ENTITY_TYPE.stream().map(Object::toString))
         .filterPrefixNamespaced(arg0_mde6fd296b53201e5.getConsumer().getString())
         .sortAlphabetically()
         .stream();
   }
}
