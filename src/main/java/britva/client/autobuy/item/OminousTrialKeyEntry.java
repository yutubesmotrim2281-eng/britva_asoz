package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class OminousTrialKeyEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Зловещий ключ";

   public OminousTrialKeyEntry() {
      super(Items.OMINOUS_TRIAL_KEY, DISPLAY_NAME, null, true, false);
   }
}
