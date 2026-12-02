package baritone.api.utils.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

public class BaritoneToast {
   private static final SystemToast.SystemToastId BARITONE_TOAST_ID = new SystemToast.SystemToastId(5000L);

   public static void addOrUpdate(Component arg0_mf2c274cdd26c3830, Component arg1_mf2c274cdd26c3830) {
      SystemToast.addOrUpdate(Minecraft.getInstance().getToastManager(), BARITONE_TOAST_ID, arg0_mf2c274cdd26c3830, arg1_mf2c274cdd26c3830);
   }
}
