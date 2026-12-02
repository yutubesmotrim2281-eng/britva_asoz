package net.minecraft.client.color.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record CustomModelDataSource(int index, int defaultColor) implements ItemTintSource {
   public static final MapCodec<CustomModelDataSource> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m129f5dd525544d5c -> arg0_m129f5dd525544d5c.group(
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("index", 0).forGetter(CustomModelDataSource::index),
            ExtraCodecs.RGB_COLOR_CODEC.fieldOf("default").forGetter(CustomModelDataSource::defaultColor)
         )
         .apply(arg0_m129f5dd525544d5c, CustomModelDataSource::new)
   );

   @Override
   public MapCodec<CustomModelDataSource> type() {
      return MAP_CODEC;
   }

   @Override
   public int calculate(ItemStack arg0_m5a0674415df32d48, @Nullable ClientLevel arg1_m5a0674415df32d48, @Nullable LivingEntity arg2_m5a0674415df32d48) {
      CustomModelData local4_1_m5a0674415df32d48 = arg0_m5a0674415df32d48.get(DataComponents.CUSTOM_MODEL_DATA);
      if (local4_1_m5a0674415df32d48 != null) {
         Integer local5_2_m5a0674415df32d48 = local4_1_m5a0674415df32d48.getColor(this.index);
         if (local5_2_m5a0674415df32d48 != null) {
            return ARGB.opaque(local5_2_m5a0674415df32d48);
         }
      }

      return ARGB.opaque(this.defaultColor);
   }
}
