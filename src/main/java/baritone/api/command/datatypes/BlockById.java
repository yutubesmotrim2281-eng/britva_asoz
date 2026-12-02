package baritone.api.command.datatypes;

import baritone.api.command.exception.CommandException;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public enum BlockById implements IDatatypeFor<Block> {
   INSTANCE;

   public Block get(IDatatypeContext arg0_m990124f97d3a58c0) throws CommandException {
      ResourceLocation local2_1_m990124f97d3a58c0 = ResourceLocation.parse(arg0_m990124f97d3a58c0.getConsumer().getString());
      Block local3_2_m990124f97d3a58c0;
      if ((local3_2_m990124f97d3a58c0 = BuiltInRegistries.BLOCK.getOptional(local2_1_m990124f97d3a58c0).orElse(null)) == null) {
         throw new IllegalArgumentException("no block found by that id");
      } else {
         return local3_2_m990124f97d3a58c0;
      }
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_m5ccf71936ea037a2) throws CommandException {
      String local2_1_m5ccf71936ea037a2 = arg0_m5ccf71936ea037a2.getConsumer().getString();
      return new TabCompleteHelper()
         .append(BuiltInRegistries.BLOCK.keySet().stream().map(Object::toString))
         .filterPrefixNamespaced(local2_1_m5ccf71936ea037a2)
         .sortAlphabetically()
         .stream();
   }
}
