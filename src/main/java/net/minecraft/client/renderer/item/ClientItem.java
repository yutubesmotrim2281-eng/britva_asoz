package net.minecraft.client.renderer.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record ClientItem(ItemModel.Unbaked model, ClientItem.Properties properties) {
   public static final Codec<ClientItem> CODEC = RecordCodecBuilder.create(
      var0 -> var0.group(ItemModels.CODEC.fieldOf("model").forGetter(ClientItem::model), ClientItem.Properties.MAP_CODEC.forGetter(ClientItem::properties))
         .apply(var0, ClientItem::new)
   );

   @OnlyIn(Dist.CLIENT)
   public record Properties(boolean handAnimationOnSwap) {
      public static final ClientItem.Properties DEFAULT = new ClientItem.Properties(true);
      public static final MapCodec<ClientItem.Properties> MAP_CODEC = RecordCodecBuilder.mapCodec(
         arg0_m852231b4410048e6 -> arg0_m852231b4410048e6.group(
               Codec.BOOL.optionalFieldOf("hand_animation_on_swap", true).forGetter(ClientItem.Properties::handAnimationOnSwap)
            )
            .apply(arg0_m852231b4410048e6, ClientItem.Properties::new)
      );
   }
}
