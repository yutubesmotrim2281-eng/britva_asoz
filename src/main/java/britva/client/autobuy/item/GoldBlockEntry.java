package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class GoldBlockEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Золотой блок";

   public GoldBlockEntry() {
      super(Items.GOLD_BLOCK, DISPLAY_NAME, null, false, false);
   }
}
