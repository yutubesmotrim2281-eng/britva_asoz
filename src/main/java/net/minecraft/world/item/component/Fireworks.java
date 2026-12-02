package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;

public record Fireworks(int flightDuration, List<FireworkExplosion> explosions) implements TooltipProvider {
   public static final int MAX_EXPLOSIONS = 256;
   public static final Codec<Fireworks> CODEC = RecordCodecBuilder.create(
      arg0_mde533110751dc49b -> arg0_mde533110751dc49b.group(
            ExtraCodecs.UNSIGNED_BYTE.optionalFieldOf("flight_duration", 0).forGetter(Fireworks::flightDuration),
            FireworkExplosion.CODEC.sizeLimitedListOf(256).optionalFieldOf("explosions", List.of()).forGetter(Fireworks::explosions)
         )
         .apply(arg0_mde533110751dc49b, Fireworks::new)
   );
   public static final StreamCodec<ByteBuf, Fireworks> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, Fireworks::flightDuration, FireworkExplosion.STREAM_CODEC.apply(ByteBufCodecs.list(256)), Fireworks::explosions, Fireworks::new
   );

   public Fireworks {
      if (explosions.size() > 256) {
         throw new IllegalArgumentException("Got " + explosions.size() + " explosions, but maximum is 256");
      }
   }

   @Override
   public void addToTooltip(Item.TooltipContext arg0_mbaec146839b6e1cd, Consumer<Component> arg1_mbaec146839b6e1cd, TooltipFlag arg2_mbaec146839b6e1cd) {
      if (this.flightDuration > 0) {
         arg1_mbaec146839b6e1cd.accept(
            Component.translatable("item.minecraft.firework_rocket.flight")
               .append(CommonComponents.SPACE)
               .append(String.valueOf(this.flightDuration))
               .withStyle(ChatFormatting.GRAY)
         );
      }

      for (FireworkExplosion local5_3_mbaec146839b6e1cd : this.explosions) {
         local5_3_mbaec146839b6e1cd.addShapeNameTooltip(arg1_mbaec146839b6e1cd);
         local5_3_mbaec146839b6e1cd.addAdditionalTooltip(
            arg1_mb991a53b51e8fda0 -> arg1_mbaec146839b6e1cd.accept(Component.literal("  ").append(arg1_mb991a53b51e8fda0))
         );
      }
   }
}
