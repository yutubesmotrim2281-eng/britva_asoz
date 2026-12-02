package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class DragonHeadEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Голова дракона";

   public DragonHeadEntry() {
      super(Items.DRAGON_HEAD, DISPLAY_NAME, null, true, false);
   }
}
