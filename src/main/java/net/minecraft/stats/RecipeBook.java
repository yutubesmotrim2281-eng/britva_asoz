package net.minecraft.stats;

import net.minecraft.world.inventory.RecipeBookType;

public class RecipeBook {
   protected final RecipeBookSettings bookSettings = new RecipeBookSettings();

   public void setBookSettings(RecipeBookSettings arg0_m19fc6bc017269304) {
      this.bookSettings.replaceFrom(arg0_m19fc6bc017269304);
   }

   public void setOpen(RecipeBookType arg0_ma61e9eca0f8cbafd, boolean arg1_ma61e9eca0f8cbafd) {
      this.bookSettings.setOpen(arg0_ma61e9eca0f8cbafd, arg1_ma61e9eca0f8cbafd);
   }

   public RecipeBookSettings getBookSettings() {
      return this.bookSettings.copy();
   }

   public void setBookSetting(RecipeBookType arg0_ma30111ffd9284809, boolean arg1_ma30111ffd9284809, boolean arg2_ma30111ffd9284809) {
      this.bookSettings.setOpen(arg0_ma30111ffd9284809, arg1_ma30111ffd9284809);
      this.bookSettings.setFiltering(arg0_ma30111ffd9284809, arg2_ma30111ffd9284809);
   }

   public void setFiltering(RecipeBookType arg0_m3117833453190ad2, boolean arg1_m3117833453190ad2) {
      this.bookSettings.setFiltering(arg0_m3117833453190ad2, arg1_m3117833453190ad2);
   }

   public boolean isFiltering(RecipeBookType arg0_m4834e5dbc02b79df) {
      return this.bookSettings.isFiltering(arg0_m4834e5dbc02b79df);
   }

   public boolean isOpen(RecipeBookType arg0_mc1d9a8546b398700) {
      return this.bookSettings.isOpen(arg0_mc1d9a8546b398700);
   }
}
