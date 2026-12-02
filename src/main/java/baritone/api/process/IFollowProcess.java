package baritone.api.process;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public interface IFollowProcess extends IBaritoneProcess {
   default void cancel() {
      this.onLostControl();
   }

   void pickup(Predicate<ItemStack> var1);

   void follow(Predicate<Entity> var1);

   List<Entity> following();

   Predicate<Entity> currentFilter();
}
