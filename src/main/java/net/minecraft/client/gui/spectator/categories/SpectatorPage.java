package net.minecraft.client.gui.spectator.categories;

import com.google.common.base.MoreObjects;
import java.util.List;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.gui.spectator.SpectatorMenuItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpectatorPage {
   public static final int NO_SELECTION = -1;
   private final List<SpectatorMenuItem> items;
   private final int selection;

   public SpectatorPage(List<SpectatorMenuItem> arg0_m15bc4a373da056dd, int arg1_m15bc4a373da056dd) {
      this.items = arg0_m15bc4a373da056dd;
      this.selection = arg1_m15bc4a373da056dd;
   }

   public SpectatorMenuItem getItem(int arg0_m81263b76528db3ca) {
      return arg0_m81263b76528db3ca >= 0 && arg0_m81263b76528db3ca < this.items.size()
         ? MoreObjects.firstNonNull(this.items.get(arg0_m81263b76528db3ca), SpectatorMenu.EMPTY_SLOT)
         : SpectatorMenu.EMPTY_SLOT;
   }

   public int getSelectedSlot() {
      return this.selection;
   }
}
