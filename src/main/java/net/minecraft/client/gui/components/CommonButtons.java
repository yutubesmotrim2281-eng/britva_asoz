package net.minecraft.client.gui.components;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CommonButtons {
   public static SpriteIconButton language(int arg0_m79067068d51bffc0, Button.OnPress arg1_m79067068d51bffc0, boolean arg2_m79067068d51bffc0) {
      return SpriteIconButton.builder(Component.translatable("options.language"), arg1_m79067068d51bffc0, arg2_m79067068d51bffc0)
         .width(arg0_m79067068d51bffc0)
         .sprite(ResourceLocation.withDefaultNamespace("icon/language"), 15, 15)
         .build();
   }

   public static SpriteIconButton accessibility(int arg0_m6f4622dbb2403b01, Button.OnPress arg1_m6f4622dbb2403b01, boolean arg2_m6f4622dbb2403b01) {
      Component local3_3_m6f4622dbb2403b01 = arg2_m6f4622dbb2403b01
         ? Component.translatable("options.accessibility")
         : Component.translatable("accessibility.onboarding.accessibility.button");
      return SpriteIconButton.builder(local3_3_m6f4622dbb2403b01, arg1_m6f4622dbb2403b01, arg2_m6f4622dbb2403b01)
         .width(arg0_m6f4622dbb2403b01)
         .sprite(ResourceLocation.withDefaultNamespace("icon/accessibility"), 15, 15)
         .build();
   }
}
