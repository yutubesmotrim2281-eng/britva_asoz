package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class ProtectionFourMendingNetheriteBootsEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Ботинки защита 4,починка";

   public ProtectionFourMendingNetheriteBootsEntry() {
      super(Items.NETHERITE_BOOTS, DISPLAY_NAME, null, false, true);
   }
}
