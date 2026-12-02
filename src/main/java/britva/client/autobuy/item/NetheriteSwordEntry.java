package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class NetheriteSwordEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Незеритовый меч";

   public NetheriteSwordEntry() {
      super(Items.NETHERITE_SWORD, DISPLAY_NAME, null, false, true);
   }
}
