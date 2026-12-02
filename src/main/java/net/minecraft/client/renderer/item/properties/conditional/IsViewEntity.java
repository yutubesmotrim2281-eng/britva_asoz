package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record IsViewEntity() implements ConditionalItemModelProperty {
   public static final MapCodec<IsViewEntity> MAP_CODEC = MapCodec.unit(new IsViewEntity());

   @Override
   public boolean get(
      ItemStack arg0_m0c997dbf86def18a,
      @Nullable ClientLevel arg1_m0c997dbf86def18a,
      @Nullable LivingEntity arg2_m0c997dbf86def18a,
      int arg3_m0c997dbf86def18a,
      ItemDisplayContext arg4_m0c997dbf86def18a
   ) {
      Minecraft local6_1_m0c997dbf86def18a = Minecraft.getInstance();
      Entity local7_2_m0c997dbf86def18a = local6_1_m0c997dbf86def18a.getCameraEntity();
      return local7_2_m0c997dbf86def18a != null
         ? arg2_m0c997dbf86def18a == local7_2_m0c997dbf86def18a
         : arg2_m0c997dbf86def18a == local6_1_m0c997dbf86def18a.player;
   }

   @Override
   public MapCodec<IsViewEntity> type() {
      return MAP_CODEC;
   }
}
