package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class ProtectionFourMendingNetheriteChestplateEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Нагрудник защита 4,починка";

   public ProtectionFourMendingNetheriteChestplateEntry() {
      super(Items.NETHERITE_CHESTPLATE, DISPLAY_NAME, null, false, true);
   }
}
