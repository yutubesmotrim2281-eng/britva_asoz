package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class ProtectionFiveMendingNetheriteLeggingsEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Поножи защита 5,починка";

   public ProtectionFiveMendingNetheriteLeggingsEntry() {
      super(Items.NETHERITE_LEGGINGS, DISPLAY_NAME, null, false, true);
   }
}
