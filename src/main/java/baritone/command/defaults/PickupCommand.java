package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.ItemById;
import baritone.api.command.exception.CommandException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class PickupCommand extends Command {
   @Override
   public Stream<String> tabComplete(String arg0_m307ffc54a2be0fcc, IArgConsumer arg1_m307ffc54a2be0fcc) throws CommandException {
      while (arg1_m307ffc54a2be0fcc.has(2)) {
         if (arg1_m307ffc54a2be0fcc.peekDatatypeOrNull(ItemById.INSTANCE) == null) {
            return Stream.empty();
         }

         arg1_m307ffc54a2be0fcc.get();
      }

      return arg1_m307ffc54a2be0fcc.tabCompleteDatatype(ItemById.INSTANCE);
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList("Usage:", "> pickup - Pickup anything", "> pickup <item1> <item2> <...> - Pickup certain items");
   }

   @Override
   public String getShortDesc() {
      return "Pickup items";
   }

   public PickupCommand(IBaritone arg0_m9e9e807656f6c135) {
      super(arg0_m9e9e807656f6c135, "pickup");
   }

   @Override
   public void execute(String arg0_ma29683df29adc5c1, IArgConsumer arg1_ma29683df29adc5c1) throws CommandException {
      Set<Item> local3_1_ma29683df29adc5c1 = new HashSet<>();

      while (arg1_ma29683df29adc5c1.hasAny()) {
         Item local4_2_ma29683df29adc5c1 = arg1_ma29683df29adc5c1.getDatatypeFor(ItemById.INSTANCE);
         local3_1_ma29683df29adc5c1.add(local4_2_ma29683df29adc5c1);
      }

      if (local3_1_ma29683df29adc5c1.isEmpty()) {
         this.baritone.getFollowProcess().pickup(arg0_m5a6d01da80e99eb0 -> true);
         this.logDirect("Picking up all items");
      } else {
         this.baritone.getFollowProcess().pickup(arg1_m90db65c8d077e314 -> local3_1_ma29683df29adc5c1.contains(arg1_m90db65c8d077e314.getItem()));
         this.logDirect("Picking up these items:");
         local3_1_ma29683df29adc5c1.stream().map(BuiltInRegistries.ITEM::getKey).map(ResourceLocation::toString).forEach(this::logDirect);
      }
   }
}
