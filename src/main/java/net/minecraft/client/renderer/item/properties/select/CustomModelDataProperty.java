package net.minecraft.client.renderer.item.properties.select;

import com.mojang.serialization.Codec;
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
public record CustomModelDataProperty(int index) implements SelectItemModelProperty<String> {
   public static final SelectItemModelProperty.Type<CustomModelDataProperty, String> TYPE = SelectItemModelProperty.Type.create(
      RecordCodecBuilder.mapCodec(
         arg0_m9eea8ec64ef202c6 -> arg0_m9eea8ec64ef202c6.group(
               ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("index", 0).forGetter(CustomModelDataProperty::index)
            )
            .apply(arg0_m9eea8ec64ef202c6, CustomModelDataProperty::new)
      ),
      Codec.STRING
   );

   @Override
   public SelectItemModelProperty.Type<CustomModelDataProperty, String> type() {
      return TYPE;
   }

   @Nullable
   public String get(
      ItemStack arg0_m879262835ba0d58f,
      @Nullable ClientLevel arg1_m879262835ba0d58f,
      @Nullable LivingEntity arg2_m879262835ba0d58f,
      int arg3_m879262835ba0d58f,
      ItemDisplayContext arg4_m879262835ba0d58f
   ) {
      CustomModelData local6_1_m879262835ba0d58f = arg0_m879262835ba0d58f.get(DataComponents.CUSTOM_MODEL_DATA);
      return local6_1_m879262835ba0d58f != null ? local6_1_m879262835ba0d58f.getString(this.index) : null;
   }
}
