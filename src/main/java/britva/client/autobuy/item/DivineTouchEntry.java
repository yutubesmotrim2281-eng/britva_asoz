package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class DivineTouchEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Божье касание";

   public DivineTouchEntry() {
      super(Items.GOLDEN_PICKAXE, DISPLAY_NAME, null, false, true);
   }
}
