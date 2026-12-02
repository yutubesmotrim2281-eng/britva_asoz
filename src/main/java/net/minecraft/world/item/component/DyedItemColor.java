package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public record DyedItemColor(int rgb, boolean showInTooltip) implements TooltipProvider {
   private static final Codec<DyedItemColor> FULL_CODEC = RecordCodecBuilder.create(
      arg0_maa4216fc43f8b08e -> arg0_maa4216fc43f8b08e.group(
            Codec.INT.fieldOf("rgb").forGetter(DyedItemColor::rgb), Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(DyedItemColor::showInTooltip)
         )
         .apply(arg0_maa4216fc43f8b08e, DyedItemColor::new)
   );
   public static final Codec<DyedItemColor> CODEC = Codec.withAlternative(
      FULL_CODEC, Codec.INT, arg0_m674d5e3a1f75adc7 -> new DyedItemColor(arg0_m674d5e3a1f75adc7, true)
   );
   public static final StreamCodec<ByteBuf, DyedItemColor> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.INT, DyedItemColor::rgb, ByteBufCodecs.BOOL, DyedItemColor::showInTooltip, DyedItemColor::new
   );
   public static final int LEATHER_COLOR = -6265536;

   @Override
   public void addToTooltip(Item.TooltipContext arg0_mc3cda017e4267a1a, Consumer<Component> arg1_mc3cda017e4267a1a, TooltipFlag arg2_mc3cda017e4267a1a) {
      if (this.showInTooltip) {
         if (arg2_mc3cda017e4267a1a.isAdvanced()) {
            arg1_mc3cda017e4267a1a.accept(Component.translatable("item.color", String.format(Locale.ROOT, "#%06X", this.rgb)).withStyle(ChatFormatting.GRAY));
         } else {
            arg1_mc3cda017e4267a1a.accept(Component.translatable("item.dyed").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
         }
      }
   }

   public static ItemStack applyDyes(ItemStack arg0_m12adc2e3c62ba4f1, List<DyeItem> arg1_m12adc2e3c62ba4f1) {
      if (!arg0_m12adc2e3c62ba4f1.is(ItemTags.DYEABLE)) {
         return ItemStack.EMPTY;
      }

      ItemStack local2_2_m12adc2e3c62ba4f1 = arg0_m12adc2e3c62ba4f1.copyWithCount(1);
      int local3_3_m12adc2e3c62ba4f1 = 0;
      int local4_4_m12adc2e3c62ba4f1 = 0;
      int local5_5_m12adc2e3c62ba4f1 = 0;
      int local6_6_m12adc2e3c62ba4f1 = 0;
      int local7_7_m12adc2e3c62ba4f1 = 0;
      DyedItemColor local8_8_m12adc2e3c62ba4f1 = local2_2_m12adc2e3c62ba4f1.get(DataComponents.DYED_COLOR);
      if (local8_8_m12adc2e3c62ba4f1 != null) {
         int local9_9_m12adc2e3c62ba4f1 = ARGB.red(local8_8_m12adc2e3c62ba4f1.rgb());
         int local10_10_m12adc2e3c62ba4f1 = ARGB.green(local8_8_m12adc2e3c62ba4f1.rgb());
         int local11_11_m12adc2e3c62ba4f1 = ARGB.blue(local8_8_m12adc2e3c62ba4f1.rgb());
         local6_6_m12adc2e3c62ba4f1 += Math.max(local9_9_m12adc2e3c62ba4f1, Math.max(local10_10_m12adc2e3c62ba4f1, local11_11_m12adc2e3c62ba4f1));
         local3_3_m12adc2e3c62ba4f1 += local9_9_m12adc2e3c62ba4f1;
         local4_4_m12adc2e3c62ba4f1 += local10_10_m12adc2e3c62ba4f1;
         local5_5_m12adc2e3c62ba4f1 += local11_11_m12adc2e3c62ba4f1;
         local7_7_m12adc2e3c62ba4f1++;
      }

      for (DyeItem local10_14_m12adc2e3c62ba4f1 : arg1_m12adc2e3c62ba4f1) {
         int local11_15_m12adc2e3c62ba4f1 = local10_14_m12adc2e3c62ba4f1.getDyeColor().getTextureDiffuseColor();
         int local12_16_m12adc2e3c62ba4f1 = ARGB.red(local11_15_m12adc2e3c62ba4f1);
         int local13_17_m12adc2e3c62ba4f1 = ARGB.green(local11_15_m12adc2e3c62ba4f1);
         int local14_18_m12adc2e3c62ba4f1 = ARGB.blue(local11_15_m12adc2e3c62ba4f1);
         local6_6_m12adc2e3c62ba4f1 += Math.max(local12_16_m12adc2e3c62ba4f1, Math.max(local13_17_m12adc2e3c62ba4f1, local14_18_m12adc2e3c62ba4f1));
         local3_3_m12adc2e3c62ba4f1 += local12_16_m12adc2e3c62ba4f1;
         local4_4_m12adc2e3c62ba4f1 += local13_17_m12adc2e3c62ba4f1;
         local5_5_m12adc2e3c62ba4f1 += local14_18_m12adc2e3c62ba4f1;
         local7_7_m12adc2e3c62ba4f1++;
      }

      int local9_21_m12adc2e3c62ba4f1 = local3_3_m12adc2e3c62ba4f1 / local7_7_m12adc2e3c62ba4f1;
      int local10_22_m12adc2e3c62ba4f1 = local4_4_m12adc2e3c62ba4f1 / local7_7_m12adc2e3c62ba4f1;
      int local11_23_m12adc2e3c62ba4f1 = local5_5_m12adc2e3c62ba4f1 / local7_7_m12adc2e3c62ba4f1;
      float local12_24_m12adc2e3c62ba4f1 = (float)local6_6_m12adc2e3c62ba4f1 / local7_7_m12adc2e3c62ba4f1;
      float local13_25_m12adc2e3c62ba4f1 = Math.max(local9_21_m12adc2e3c62ba4f1, Math.max(local10_22_m12adc2e3c62ba4f1, local11_23_m12adc2e3c62ba4f1));
      local9_21_m12adc2e3c62ba4f1 = (int)(local9_21_m12adc2e3c62ba4f1 * local12_24_m12adc2e3c62ba4f1 / local13_25_m12adc2e3c62ba4f1);
      local10_22_m12adc2e3c62ba4f1 = (int)(local10_22_m12adc2e3c62ba4f1 * local12_24_m12adc2e3c62ba4f1 / local13_25_m12adc2e3c62ba4f1);
      local11_23_m12adc2e3c62ba4f1 = (int)(local11_23_m12adc2e3c62ba4f1 * local12_24_m12adc2e3c62ba4f1 / local13_25_m12adc2e3c62ba4f1);
      int local14_26_m12adc2e3c62ba4f1 = ARGB.color(0, local9_21_m12adc2e3c62ba4f1, local10_22_m12adc2e3c62ba4f1, local11_23_m12adc2e3c62ba4f1);
      boolean local15_30_m12adc2e3c62ba4f1 = local8_8_m12adc2e3c62ba4f1 == null || local8_8_m12adc2e3c62ba4f1.showInTooltip();
      local2_2_m12adc2e3c62ba4f1.set(DataComponents.DYED_COLOR, new DyedItemColor(local14_26_m12adc2e3c62ba4f1, local15_30_m12adc2e3c62ba4f1));
      return local2_2_m12adc2e3c62ba4f1;
   }

   public DyedItemColor withTooltip(boolean arg0_mf036c66d1143da0e) {
      return new DyedItemColor(this.rgb, arg0_mf036c66d1143da0e);
   }

   public static int getOrDefault(ItemStack arg0_mb6b314a5970deaff, int arg1_mb6b314a5970deaff) {
      DyedItemColor local2_1_mb6b314a5970deaff = arg0_mb6b314a5970deaff.get(DataComponents.DYED_COLOR);
      return local2_1_mb6b314a5970deaff != null ? ARGB.opaque(local2_1_mb6b314a5970deaff.rgb()) : arg1_mb6b314a5970deaff;
   }
}
