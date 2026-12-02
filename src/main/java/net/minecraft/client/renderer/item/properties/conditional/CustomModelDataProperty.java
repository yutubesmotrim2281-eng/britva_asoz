package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record CustomModelDataProperty(int index) implements ConditionalItemModelProperty {
   public static final MapCodec<CustomModelDataProperty> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_ma4525b3cc13fc5bd -> arg0_ma4525b3cc13fc5bd.group(ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("index", 0).forGetter(CustomModelDataProperty::index))
         .apply(arg0_ma4525b3cc13fc5bd, CustomModelDataProperty::new)
   );

   @Override
   public MapCodec<CustomModelDataProperty> type() {
      return MAP_CODEC;
   }

   @Override
   public boolean get(
      ItemStack arg0_m1dcfec50c0edb33f,
      @Nullable ClientLevel arg1_m1dcfec50c0edb33f,
      @Nullable LivingEntity arg2_m1dcfec50c0edb33f,
      int arg3_m1dcfec50c0edb33f,
      ItemDisplayContext arg4_m1dcfec50c0edb33f
   ) {
      CustomModelData local6_1_m1dcfec50c0edb33f = arg0_m1dcfec50c0edb33f.get(DataComponents.CUSTOM_MODEL_DATA);
      return local6_1_m1dcfec50c0edb33f != null ? local6_1_m1dcfec50c0edb33f.getBoolean(this.index) == Boolean.TRUE : false;
   }
}
