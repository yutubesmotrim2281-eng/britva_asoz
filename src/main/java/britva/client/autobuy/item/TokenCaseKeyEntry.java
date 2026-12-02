package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class TokenCaseKeyEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Ключ от кейса с Токенами";

   public TokenCaseKeyEntry() {
      super(Items.TRIAL_KEY, DISPLAY_NAME, null, true, false);
   }
}
