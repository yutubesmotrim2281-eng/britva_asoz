package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record IsKeybindDown(KeyMapping keybind) implements ConditionalItemModelProperty {
   private static final Codec<KeyMapping> KEYBIND_CODEC = Codec.STRING
      .comapFlatMap(
         arg0_mb96b75f5e0e3ac7d -> {
            KeyMapping local1_1_mb96b75f5e0e3ac7d = KeyMapping.get(arg0_mb96b75f5e0e3ac7d);
            return local1_1_mb96b75f5e0e3ac7d != null
               ? DataResult.success(local1_1_mb96b75f5e0e3ac7d)
               : DataResult.error(() -> "Invalid keybind: " + arg0_mb96b75f5e0e3ac7d);
         },
         KeyMapping::getName
      );
   public static final MapCodec<IsKeybindDown> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_mb0abff9d15b21b87 -> arg0_mb0abff9d15b21b87.group(KEYBIND_CODEC.fieldOf("keybind").forGetter(IsKeybindDown::keybind))
         .apply(arg0_mb0abff9d15b21b87, IsKeybindDown::new)
   );

   @Override
   public MapCodec<IsKeybindDown> type() {
      return MAP_CODEC;
   }

   @Override
   public boolean get(
      ItemStack arg0_meff459caa20d6729,
      @Nullable ClientLevel arg1_meff459caa20d6729,
      @Nullable LivingEntity arg2_meff459caa20d6729,
      int arg3_meff459caa20d6729,
      ItemDisplayContext arg4_meff459caa20d6729
   ) {
      return this.keybind.isDown();
   }
}
