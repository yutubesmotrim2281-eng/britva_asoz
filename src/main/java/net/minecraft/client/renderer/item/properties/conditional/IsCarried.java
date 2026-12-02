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
public record IsCarried() implements ConditionalItemModelProperty {
   public static final MapCodec<net.minecraft.client.renderer.item.properties.conditional.IsCarried> MAP_CODEC = MapCodec.unit(new net.minecraft.client.renderer.item.properties.conditional.IsCarried());

   @Override
   public boolean get(
      ItemStack arg0_me8368c5be9504fdb,
      @Nullable ClientLevel arg1_me8368c5be9504fdb,
      @Nullable LivingEntity arg2_me8368c5be9504fdb,
      int arg3_me8368c5be9504fdb,
      ItemDisplayContext arg4_me8368c5be9504fdb
   ) {
      return arg2_me8368c5be9504fdb instanceof LocalPlayer local6_1_me8368c5be9504fdb
         && local6_1_me8368c5be9504fdb.containerMenu.getCarried() == arg0_me8368c5be9504fdb;
   }

   @Override
   public MapCodec<net.minecraft.client.renderer.item.properties.conditional.IsCarried> type() {
      return MAP_CODEC;
   }
}
