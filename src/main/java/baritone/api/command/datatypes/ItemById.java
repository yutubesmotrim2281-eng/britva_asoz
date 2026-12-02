package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public enum ItemById implements IDatatypeFor<Item> {
   INSTANCE;

   public Item get(IDatatypeContext arg0_md361543116aad8b8) throws CommandException {
      ResourceLocation local2_1_md361543116aad8b8 = ResourceLocation.parse(arg0_md361543116aad8b8.getConsumer().getString());
      Item local3_2_md361543116aad8b8;
      if ((local3_2_md361543116aad8b8 = BuiltInRegistries.ITEM.getOptional(local2_1_md361543116aad8b8).orElse(null)) == null) {
         throw new IllegalArgumentException("No item found by that id");
      } else {
         return local3_2_md361543116aad8b8;
      }
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_m1f3bd632e4ec4bb3) throws CommandException {
      return new TabCompleteHelper()
         .append(BuiltInRegistries.BLOCK.keySet().stream().map(ResourceLocation::toString))
         .filterPrefixNamespaced(arg0_m1f3bd632e4ec4bb3.getConsumer().getString())
         .sortAlphabetically()
         .stream();
   }
}
