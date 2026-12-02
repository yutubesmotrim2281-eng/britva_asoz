package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class UnbreakableElytraEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Нерушимые элитры";

   public UnbreakableElytraEntry() {
      super(Items.ELYTRA, DISPLAY_NAME, null, false, true);
   }
}
