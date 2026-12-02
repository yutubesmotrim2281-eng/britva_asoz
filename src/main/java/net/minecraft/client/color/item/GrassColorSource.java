package net.minecraft.client.color.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GrassColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record GrassColorSource(float temperature, float downfall) implements ItemTintSource {
   public static final MapCodec<GrassColorSource> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m1a488c805756b112 -> arg0_m1a488c805756b112.group(
            ExtraCodecs.floatRange(0.0F, 1.0F).fieldOf("temperature").forGetter(GrassColorSource::temperature),
            ExtraCodecs.floatRange(0.0F, 1.0F).fieldOf("downfall").forGetter(GrassColorSource::downfall)
         )
         .apply(arg0_m1a488c805756b112, GrassColorSource::new)
   );

   @Override
   public int calculate(ItemStack arg0_md81478ded79e4d91, @Nullable ClientLevel arg1_md81478ded79e4d91, @Nullable LivingEntity arg2_md81478ded79e4d91) {
      return GrassColor.get(this.temperature, this.downfall);
   }

   @Override
   public MapCodec<GrassColorSource> type() {
      return MAP_CODEC;
   }

   public GrassColorSource() {
      this(0.5F, 1.0F);
   }
}
