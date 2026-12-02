package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class ProtectionFiveMendingNetheriteBootsEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Ботинки защита 5,починка";

   public ProtectionFiveMendingNetheriteBootsEntry() {
      super(Items.NETHERITE_BOOTS, DISPLAY_NAME, null, false, true);
   }
}
