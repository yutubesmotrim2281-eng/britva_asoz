package net.minecraft.client.gui.components;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.ComponentCollector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ComponentRenderUtils {
   private static final FormattedCharSequence INDENT = FormattedCharSequence.codepoint(32, Style.EMPTY);

   public static List<FormattedCharSequence> wrapComponents(FormattedText arg0_m9aaadf4ca70f32ad, int arg1_m9aaadf4ca70f32ad, Font arg2_m9aaadf4ca70f32ad) {
      ComponentCollector local3_1_m9aaadf4ca70f32ad = new ComponentCollector();
      arg0_m9aaadf4ca70f32ad.visit((arg1_mf9b85f08d8f16dac, arg2_mf9b85f08d8f16dac) -> {
         local3_1_m9aaadf4ca70f32ad.append(FormattedText.of(stripColor(arg2_mf9b85f08d8f16dac), arg1_mf9b85f08d8f16dac));
         return Optional.empty();
      }, Style.EMPTY);
      List<FormattedCharSequence> local4_2_m9aaadf4ca70f32ad = Lists.newArrayList();
      arg2_m9aaadf4ca70f32ad.getSplitter()
         .splitLines(
            local3_1_m9aaadf4ca70f32ad.getResultOrEmpty(),
            arg1_m9aaadf4ca70f32ad,
            Style.EMPTY,
            (arg1_m8679313843cfaa6d, arg2_m8679313843cfaa6d) -> {
               FormattedCharSequence local3_1_m8679313843cfaa6d = Language.getInstance().getVisualOrder(arg1_m8679313843cfaa6d);
               local4_2_m9aaadf4ca70f32ad.add(
                  arg2_m8679313843cfaa6d ? FormattedCharSequence.composite(INDENT, local3_1_m8679313843cfaa6d) : local3_1_m8679313843cfaa6d
               );
            }
         );
      return local4_2_m9aaadf4ca70f32ad.isEmpty() ? Lists.newArrayList(FormattedCharSequence.EMPTY) : local4_2_m9aaadf4ca70f32ad;
   }

   private static String stripColor(String arg0_mc9aca8c67f6a92c6) {
      return Minecraft.getInstance().options.chatColors().get() ? arg0_mc9aca8c67f6a92c6 : ChatFormatting.stripFormatting(arg0_mc9aca8c67f6a92c6);
   }
}
