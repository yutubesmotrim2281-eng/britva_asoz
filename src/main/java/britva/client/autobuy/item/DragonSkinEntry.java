package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class DragonSkinEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Драконий скин";

   public DragonSkinEntry() {
      super(Items.PAPER, DISPLAY_NAME, null, true, true);
   }
}
