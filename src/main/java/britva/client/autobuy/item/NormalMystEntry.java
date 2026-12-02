package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class NormalMystEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Обычный мист";

   public NormalMystEntry() {
      super(Items.CAMPFIRE, DISPLAY_NAME, null, false, false);
   }
}
