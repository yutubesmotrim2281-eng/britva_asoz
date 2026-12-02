package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record Cooldown() implements RangeSelectItemModelProperty {
   public static final MapCodec<Cooldown> MAP_CODEC = MapCodec.unit(new Cooldown());

   @Override
   public float get(
      ItemStack arg0_md1a44203cc8669e5, @Nullable ClientLevel arg1_md1a44203cc8669e5, @Nullable LivingEntity arg2_md1a44203cc8669e5, int arg3_md1a44203cc8669e5
   ) {
      return arg2_md1a44203cc8669e5 instanceof Player local5_1_md1a44203cc8669e5
         ? local5_1_md1a44203cc8669e5.getCooldowns().getCooldownPercent(arg0_md1a44203cc8669e5, 0.0F)
         : 0.0F;
   }

   @Override
   public MapCodec<Cooldown> type() {
      return MAP_CODEC;
   }
}
