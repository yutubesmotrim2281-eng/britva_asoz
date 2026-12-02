package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record FishingRodCast() implements ConditionalItemModelProperty {
   public static final MapCodec<FishingRodCast> MAP_CODEC = MapCodec.unit(new FishingRodCast());

   @Override
   public MapCodec<FishingRodCast> type() {
      return MAP_CODEC;
   }

   @Override
   public boolean get(
      ItemStack arg0_ma9028b284e335ba1,
      @Nullable ClientLevel arg1_ma9028b284e335ba1,
      @Nullable LivingEntity arg2_ma9028b284e335ba1,
      int arg3_ma9028b284e335ba1,
      ItemDisplayContext arg4_ma9028b284e335ba1
   ) {
      if (arg2_ma9028b284e335ba1 instanceof Player local6_1_ma9028b284e335ba1 && local6_1_ma9028b284e335ba1.fishing != null) {
         HumanoidArm local7_2_ma9028b284e335ba1 = FishingHookRenderer.getHoldingArm(local6_1_ma9028b284e335ba1);
         return arg2_ma9028b284e335ba1.getItemHeldByArm(local7_2_ma9028b284e335ba1) == arg0_ma9028b284e335ba1;
      } else {
         return false;
      }
   }
}
