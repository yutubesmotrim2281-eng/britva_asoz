package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class WitherSkeletonSkullEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Череп визер-скелета";

   public WitherSkeletonSkullEntry() {
      super(Items.WITHER_SKELETON_SKULL, DISPLAY_NAME, null, true, false);
   }
}
