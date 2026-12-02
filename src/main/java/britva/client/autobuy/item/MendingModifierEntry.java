package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class MendingModifierEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Модификатор починки";

   public MendingModifierEntry() {
      super(Items.AMETHYST_SHARD, DISPLAY_NAME, null, false, false);
   }
}
