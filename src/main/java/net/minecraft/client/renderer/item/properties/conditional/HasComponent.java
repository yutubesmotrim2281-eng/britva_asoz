package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record HasComponent(DataComponentType<?> componentType, boolean ignoreDefault) implements ConditionalItemModelProperty {
   public static final MapCodec<HasComponent> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m1c8a230d2e2bd4cf -> arg0_m1c8a230d2e2bd4cf.group(
            BuiltInRegistries.DATA_COMPONENT_TYPE.byNameCodec().fieldOf("component").forGetter(HasComponent::componentType),
            Codec.BOOL.optionalFieldOf("ignore_default", false).forGetter(HasComponent::ignoreDefault)
         )
         .apply(arg0_m1c8a230d2e2bd4cf, HasComponent::new)
   );

   @Override
   public MapCodec<HasComponent> type() {
      return MAP_CODEC;
   }

   @Override
   public boolean get(
      ItemStack arg0_m86c1b4b6812daddf,
      @Nullable ClientLevel arg1_m86c1b4b6812daddf,
      @Nullable LivingEntity arg2_m86c1b4b6812daddf,
      int arg3_m86c1b4b6812daddf,
      ItemDisplayContext arg4_m86c1b4b6812daddf
   ) {
      return this.ignoreDefault ? arg0_m86c1b4b6812daddf.hasNonDefault(this.componentType) : arg0_m86c1b4b6812daddf.has(this.componentType);
   }
}
