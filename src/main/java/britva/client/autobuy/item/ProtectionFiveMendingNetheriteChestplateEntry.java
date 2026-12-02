package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class ProtectionFiveMendingNetheriteChestplateEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Нагрудник защита 5,починка";

   public ProtectionFiveMendingNetheriteChestplateEntry() {
      super(Items.NETHERITE_CHESTPLATE, DISPLAY_NAME, null, false, true);
   }
}
