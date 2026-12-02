package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class ChunkerBlockEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Блок Чанкер";

   public ChunkerBlockEntry() {
      super(Items.STRUCTURE_BLOCK, DISPLAY_NAME, null, true, false);
   }
}
