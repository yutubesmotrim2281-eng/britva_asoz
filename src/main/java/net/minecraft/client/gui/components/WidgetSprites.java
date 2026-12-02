package net.minecraft.client.gui.components;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record WidgetSprites(ResourceLocation enabled, ResourceLocation disabled, ResourceLocation enabledFocused, ResourceLocation disabledFocused) {
   public ResourceLocation get(boolean arg0_mbfa894b455c393b5, boolean arg1_mbfa894b455c393b5) {
      if (arg0_mbfa894b455c393b5) {
         return arg1_mbfa894b455c393b5 ? this.enabledFocused : this.enabled;
      } else {
         return arg1_mbfa894b455c393b5 ? this.disabledFocused : this.disabled;
      }
   }

   public WidgetSprites(ResourceLocation arg0_mdeaae176703a2bd7, ResourceLocation arg1_mdeaae176703a2bd7) {
      this(arg0_mdeaae176703a2bd7, arg0_mdeaae176703a2bd7, arg1_mdeaae176703a2bd7, arg1_mdeaae176703a2bd7);
   }

   public WidgetSprites(ResourceLocation arg0_m76ad38cc61747a8b, ResourceLocation arg1_m76ad38cc61747a8b, ResourceLocation arg2_m76ad38cc61747a8b) {
      this(arg0_m76ad38cc61747a8b, arg1_m76ad38cc61747a8b, arg2_m76ad38cc61747a8b, arg1_m76ad38cc61747a8b);
   }
}
