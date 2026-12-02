package net.minecraft.world.item.equipment.trim;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

public record ArmorTrim(Holder<TrimMaterial> material, Holder<TrimPattern> pattern, boolean showInTooltip) implements TooltipProvider {
   public static final Codec<ArmorTrim> CODEC = RecordCodecBuilder.create(
      arg0_mf5cf2e279fc04ad7 -> arg0_mf5cf2e279fc04ad7.group(
            TrimMaterial.CODEC.fieldOf("material").forGetter(ArmorTrim::material),
            TrimPattern.CODEC.fieldOf("pattern").forGetter(ArmorTrim::pattern),
            Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(arg0_m81b1d392fb1d5c0a -> arg0_m81b1d392fb1d5c0a.showInTooltip)
         )
         .apply(arg0_mf5cf2e279fc04ad7, ArmorTrim::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ArmorTrim> STREAM_CODEC = StreamCodec.composite(
      TrimMaterial.STREAM_CODEC,
      ArmorTrim::material,
      TrimPattern.STREAM_CODEC,
      ArmorTrim::pattern,
      ByteBufCodecs.BOOL,
      arg0_m5787e22cfc5dbbbf -> arg0_m5787e22cfc5dbbbf.showInTooltip,
      ArmorTrim::new
   );
   private static final Component UPGRADE_TITLE = Component.translatable(
         Util.makeDescriptionId("item", ResourceLocation.withDefaultNamespace("smithing_template.upgrade"))
      )
      .withStyle(ChatFormatting.GRAY);

   public boolean hasPatternAndMaterial(Holder<TrimPattern> arg0_m23657f542c74465a, Holder<TrimMaterial> arg1_m23657f542c74465a) {
      return arg0_m23657f542c74465a.equals(this.pattern) && arg1_m23657f542c74465a.equals(this.material);
   }

   @Override
   public void addToTooltip(Item.TooltipContext arg0_m68f3820ec5c6c21e, Consumer<Component> arg1_m68f3820ec5c6c21e, TooltipFlag arg2_m68f3820ec5c6c21e) {
      if (this.showInTooltip) {
         arg1_m68f3820ec5c6c21e.accept(UPGRADE_TITLE);
         arg1_m68f3820ec5c6c21e.accept(CommonComponents.space().append(this.pattern.value().copyWithStyle(this.material)));
         arg1_m68f3820ec5c6c21e.accept(CommonComponents.space().append(this.material.value().description()));
      }
   }

   public ArmorTrim(Holder<TrimMaterial> arg0_mafdd6d752dc5ffe5, Holder<TrimPattern> arg1_mafdd6d752dc5ffe5) {
      this(arg0_mafdd6d752dc5ffe5, arg1_mafdd6d752dc5ffe5, true);
   }

   public ArmorTrim withTooltip(boolean arg0_m8c6ed92597f306e7) {
      return new ArmorTrim(this.material, this.pattern, arg0_m8c6ed92597f306e7);
   }
}
