package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;

public record Unbreakable(boolean showInTooltip) implements TooltipProvider {
   public static final Codec<Unbreakable> CODEC = RecordCodecBuilder.create(
      arg0_m9db96a30d08f1011 -> arg0_m9db96a30d08f1011.group(Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(Unbreakable::showInTooltip))
         .apply(arg0_m9db96a30d08f1011, Unbreakable::new)
   );
   public static final StreamCodec<ByteBuf, Unbreakable> STREAM_CODEC = ByteBufCodecs.BOOL.map(Unbreakable::new, Unbreakable::showInTooltip);
   private static final Component TOOLTIP = Component.translatable("item.unbreakable").withStyle(ChatFormatting.BLUE);

   public Unbreakable withTooltip(boolean arg0_m401493fdf2414968) {
      return new Unbreakable(arg0_m401493fdf2414968);
   }

   @Override
   public void addToTooltip(Item.TooltipContext arg0_m5bf754777b9da585, Consumer<Component> arg1_m5bf754777b9da585, TooltipFlag arg2_m5bf754777b9da585) {
      if (this.showInTooltip) {
         arg1_m5bf754777b9da585.accept(TOOLTIP);
      }
   }
}
