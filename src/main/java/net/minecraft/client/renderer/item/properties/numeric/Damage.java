package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record Damage(boolean normalize) implements RangeSelectItemModelProperty {
   public static final MapCodec<net.minecraft.client.renderer.item.properties.numeric.Damage> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m5e6887e06aa03136 -> arg0_m5e6887e06aa03136.group(Codec.BOOL.optionalFieldOf("normalize", true).forGetter(net.minecraft.client.renderer.item.properties.numeric.Damage::normalize))
         .apply(arg0_m5e6887e06aa03136, net.minecraft.client.renderer.item.properties.numeric.Damage::new)
   );

   @Override
   public MapCodec<net.minecraft.client.renderer.item.properties.numeric.Damage> type() {
      return MAP_CODEC;
   }

   @Override
   public float get(
      ItemStack arg0_m838aa4cd41d04edb, @Nullable ClientLevel arg1_m838aa4cd41d04edb, @Nullable LivingEntity arg2_m838aa4cd41d04edb, int arg3_m838aa4cd41d04edb
   ) {
      float local5_1_m838aa4cd41d04edb = arg0_m838aa4cd41d04edb.getDamageValue();
      float local6_2_m838aa4cd41d04edb = arg0_m838aa4cd41d04edb.getMaxDamage();
      return this.normalize
         ? Mth.clamp(local5_1_m838aa4cd41d04edb / local6_2_m838aa4cd41d04edb, 0.0F, 1.0F)
         : Mth.clamp(local5_1_m838aa4cd41d04edb, 0.0F, local6_2_m838aa4cd41d04edb);
   }
}
