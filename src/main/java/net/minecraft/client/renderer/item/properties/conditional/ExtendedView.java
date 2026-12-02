package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record ExtendedView() implements ConditionalItemModelProperty {
   public static final MapCodec<ExtendedView> MAP_CODEC = MapCodec.unit(new ExtendedView());

   @Override
   public MapCodec<ExtendedView> type() {
      return MAP_CODEC;
   }

   @Override
   public boolean get(
      ItemStack arg0_m31526a226e091620,
      @Nullable ClientLevel arg1_m31526a226e091620,
      @Nullable LivingEntity arg2_m31526a226e091620,
      int arg3_m31526a226e091620,
      ItemDisplayContext arg4_m31526a226e091620
   ) {
      return arg4_m31526a226e091620 == ItemDisplayContext.GUI && Screen.hasShiftDown();
   }
}
