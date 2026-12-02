package sg;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ClickType;

public final class RandomizedInventoryClicks {
   private static final int рИ = 30;
   private static final int рА = 30;
   private static final Random random = new Random();

   public static int chooseButton() {
      return random.nextInt(100) < 30 ? 1 : 0;
   }

   public static void clickRandomized(int containerId, int slot) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.gameMode != null && minecraft.player != null) {
         minecraft.gameMode
            .handleInventoryMouseClick(
               containerId, slot, chooseButton(), chooseClickType(), minecraft.player
            );
      }
   }

   public static void clickPickup(int containerId, int slot) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.gameMode != null && minecraft.player != null) {
         minecraft.gameMode
            .handleInventoryMouseClick(containerId, slot, chooseButton(), ClickType.PICKUP, minecraft.player);
      }
   }

   public static ClickType chooseClickType() {
      return random.nextInt(100) < 30 ? ClickType.QUICK_MOVE : ClickType.PICKUP;
   }

   private RandomizedInventoryClicks() {
   }
}
