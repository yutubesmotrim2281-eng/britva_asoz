package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class MonsterSpawnerEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Рассадник монстров";

   public MonsterSpawnerEntry() {
      super(Items.SPAWNER, DISPLAY_NAME, null, true, false);
   }
}
