package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class NetheriteScrapEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Незеритовый лом";

   public NetheriteScrapEntry() {
      super(Items.NETHERITE_SCRAP, DISPLAY_NAME, null, true, false);
   }
}
