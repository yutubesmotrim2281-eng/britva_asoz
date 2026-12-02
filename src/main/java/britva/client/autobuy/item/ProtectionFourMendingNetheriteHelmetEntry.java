package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class ProtectionFourMendingNetheriteHelmetEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Шлем защита 4,починка";

   public ProtectionFourMendingNetheriteHelmetEntry() {
      super(Items.NETHERITE_HELMET, DISPLAY_NAME, null, false, true);
   }
}
