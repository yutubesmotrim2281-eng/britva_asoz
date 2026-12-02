package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class AncientDebrisEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Древние обломки";

   public AncientDebrisEntry() {
      super(Items.ANCIENT_DEBRIS, DISPLAY_NAME, null, true, false);
   }
}
