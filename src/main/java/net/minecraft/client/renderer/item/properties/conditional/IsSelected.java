package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record IsSelected() implements ConditionalItemModelProperty {
   public static final MapCodec<net.minecraft.client.renderer.item.properties.conditional.IsSelected> MAP_CODEC = MapCodec.unit(new net.minecraft.client.renderer.item.properties.conditional.IsSelected());

   @Override
   public MapCodec<net.minecraft.client.renderer.item.properties.conditional.IsSelected> type() {
      return MAP_CODEC;
   }

   @Override
   public boolean get(
      ItemStack arg0_m2d941ae6c3e1755c,
      @Nullable ClientLevel arg1_m2d941ae6c3e1755c,
      @Nullable LivingEntity arg2_m2d941ae6c3e1755c,
      int arg3_m2d941ae6c3e1755c,
      ItemDisplayContext arg4_m2d941ae6c3e1755c
   ) {
      return arg2_m2d941ae6c3e1755c instanceof LocalPlayer local6_1_m2d941ae6c3e1755c
         && local6_1_m2d941ae6c3e1755c.getInventory().getSelected() == arg0_m2d941ae6c3e1755c;
   }
}
