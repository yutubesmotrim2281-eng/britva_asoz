package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record CustomModelDataProperty(int index) implements RangeSelectItemModelProperty {
   public static final MapCodec<CustomModelDataProperty> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m36ce18ccb793e1f4 -> arg0_m36ce18ccb793e1f4.group(ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("index", 0).forGetter(CustomModelDataProperty::index))
         .apply(arg0_m36ce18ccb793e1f4, CustomModelDataProperty::new)
   );

   @Override
   public MapCodec<CustomModelDataProperty> type() {
      return MAP_CODEC;
   }

   @Override
   public float get(
      ItemStack arg0_m15235679994b06ed, @Nullable ClientLevel arg1_m15235679994b06ed, @Nullable LivingEntity arg2_m15235679994b06ed, int arg3_m15235679994b06ed
   ) {
      CustomModelData local5_1_m15235679994b06ed = arg0_m15235679994b06ed.get(DataComponents.CUSTOM_MODEL_DATA);
      if (local5_1_m15235679994b06ed != null) {
         Float local6_2_m15235679994b06ed = local5_1_m15235679994b06ed.getFloat(this.index);
         if (local6_2_m15235679994b06ed != null) {
            return local6_2_m15235679994b06ed;
         }
      }

      return 0.0F;
   }
}
