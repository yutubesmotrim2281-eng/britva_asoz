package net.minecraft.network.chat;

import com.google.common.collect.Lists;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.DataFixUtils;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.Entity;

public class ComponentUtils {
   public static final String DEFAULT_SEPARATOR_TEXT = ", ";
   public static final Component DEFAULT_SEPARATOR = Component.literal(", ").withStyle(ChatFormatting.GRAY);
   public static final Component DEFAULT_NO_STYLE_SEPARATOR = Component.literal(", ");

   public static <T extends Comparable<T>> Component formatAndSortList(Collection<T> arg0_mf9c3d8f90865f710, Function<T, Component> arg1_mf9c3d8f90865f710) {
      if (arg0_mf9c3d8f90865f710.isEmpty()) {
         return CommonComponents.EMPTY;
      }

      if (arg0_mf9c3d8f90865f710.size() == 1) {
         return arg1_mf9c3d8f90865f710.apply(arg0_mf9c3d8f90865f710.iterator().next());
      }

      List<T> local2_3_mf9c3d8f90865f710 = Lists.newArrayList(arg0_mf9c3d8f90865f710);
      local2_3_mf9c3d8f90865f710.sort(Comparable::compareTo);
      return formatList(local2_3_mf9c3d8f90865f710, arg1_mf9c3d8f90865f710);
   }

   public static MutableComponent updateForEntity(
      @Nullable CommandSourceStack arg0_m516b3215a14b4a0a,
      Component arg1_m516b3215a14b4a0a,
      @Nullable Entity arg2_m516b3215a14b4a0a,
      int arg3_m516b3215a14b4a0a
   ) throws CommandSyntaxException {
      if (arg3_m516b3215a14b4a0a > 100) {
         return arg1_m516b3215a14b4a0a.copy();
      }

      MutableComponent local4_2_m516b3215a14b4a0a = arg1_m516b3215a14b4a0a.getContents()
         .resolve(arg0_m516b3215a14b4a0a, arg2_m516b3215a14b4a0a, arg3_m516b3215a14b4a0a + 1);

      for (Component local6_4_m516b3215a14b4a0a : arg1_m516b3215a14b4a0a.getSiblings()) {
         local4_2_m516b3215a14b4a0a.append(
            updateForEntity(arg0_m516b3215a14b4a0a, local6_4_m516b3215a14b4a0a, arg2_m516b3215a14b4a0a, arg3_m516b3215a14b4a0a + 1)
         );
      }

      return local4_2_m516b3215a14b4a0a.withStyle(
         resolveStyle(arg0_m516b3215a14b4a0a, arg1_m516b3215a14b4a0a.getStyle(), arg2_m516b3215a14b4a0a, arg3_m516b3215a14b4a0a)
      );
   }

   public static boolean isTranslationResolvable(@Nullable Component arg0_m7910b4f415b830f8) {
      if (arg0_m7910b4f415b830f8 != null && arg0_m7910b4f415b830f8.getContents() instanceof TranslatableContents local1_1_m7910b4f415b830f8) {
         String local2_2_m7910b4f415b830f8 = local1_1_m7910b4f415b830f8.getKey();
         String local3_3_m7910b4f415b830f8 = local1_1_m7910b4f415b830f8.getFallback();
         return local3_3_m7910b4f415b830f8 != null || Language.getInstance().has(local2_2_m7910b4f415b830f8);
      } else {
         return true;
      }
   }

   public static Component formatList(Collection<String> arg0_m6ecb40dd36019c63) {
      return formatAndSortList(arg0_m6ecb40dd36019c63, arg0_m2c2ef15ff7b3ee14 -> Component.literal(arg0_m2c2ef15ff7b3ee14).withStyle(ChatFormatting.GREEN));
   }

   public static MutableComponent mergeStyles(MutableComponent arg0_mbd7bcdeda218b171, Style arg1_mbd7bcdeda218b171) {
      if (arg1_mbd7bcdeda218b171.isEmpty()) {
         return arg0_mbd7bcdeda218b171;
      } else {
         Style local2_2_mbd7bcdeda218b171 = arg0_mbd7bcdeda218b171.getStyle();
         if (local2_2_mbd7bcdeda218b171.isEmpty()) {
            return arg0_mbd7bcdeda218b171.setStyle(arg1_mbd7bcdeda218b171);
         } else {
            return local2_2_mbd7bcdeda218b171.equals(arg1_mbd7bcdeda218b171)
               ? arg0_mbd7bcdeda218b171
               : arg0_mbd7bcdeda218b171.setStyle(local2_2_mbd7bcdeda218b171.applyTo(arg1_mbd7bcdeda218b171));
         }
      }
   }

   public static Component fromMessage(Message arg0_mcad0c0c97214ed8a) {
      return arg0_mcad0c0c97214ed8a instanceof Component ? (Component)arg0_mcad0c0c97214ed8a : Component.literal(arg0_mcad0c0c97214ed8a.getString());
   }

   public static MutableComponent copyOnClickText(String arg0_me6f1f407ae446c94) {
      return wrapInSquareBrackets(
         Component.literal(arg0_me6f1f407ae446c94)
            .withStyle(
               arg1_mfd94061e79c8cceb -> arg1_mfd94061e79c8cceb.withColor(ChatFormatting.GREEN)
                  .withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, arg0_me6f1f407ae446c94))
                  .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("chat.copy.click")))
                  .withInsertion(arg0_me6f1f407ae446c94)
            )
      );
   }

   public static <T> Component formatList(Collection<? extends T> arg0_mab27692c72b6846e, Function<T, Component> arg1_mab27692c72b6846e) {
      return formatList(arg0_mab27692c72b6846e, DEFAULT_SEPARATOR, arg1_mab27692c72b6846e);
   }

   public static <T> MutableComponent formatList(
      Collection<? extends T> arg0_mf390e3ca5d1e4745, Component arg1_mf390e3ca5d1e4745, Function<T, Component> arg2_mf390e3ca5d1e4745
   ) {
      if (arg0_mf390e3ca5d1e4745.isEmpty()) {
         return Component.empty();
      }

      if (arg0_mf390e3ca5d1e4745.size() == 1) {
         return arg2_mf390e3ca5d1e4745.apply((T)arg0_mf390e3ca5d1e4745.iterator().next()).copy();
      }

      MutableComponent local3_3_mf390e3ca5d1e4745 = Component.empty();
      boolean local4_4_mf390e3ca5d1e4745 = true;

      for (T local6_6_mf390e3ca5d1e4745 : arg0_mf390e3ca5d1e4745) {
         if (!local4_4_mf390e3ca5d1e4745) {
            local3_3_mf390e3ca5d1e4745.append(arg1_mf390e3ca5d1e4745);
         }

         local3_3_mf390e3ca5d1e4745.append(arg2_mf390e3ca5d1e4745.apply(local6_6_mf390e3ca5d1e4745));
         local4_4_mf390e3ca5d1e4745 = false;
      }

      return local3_3_mf390e3ca5d1e4745;
   }

   public static <T> MutableComponent formatList(
      Collection<? extends T> arg0_mb989b96e00942253, Optional<? extends Component> arg1_mb989b96e00942253, Function<T, Component> arg2_mb989b96e00942253
   ) {
      return formatList(arg0_mb989b96e00942253, DataFixUtils.orElse(arg1_mb989b96e00942253, DEFAULT_SEPARATOR), arg2_mb989b96e00942253);
   }

   private static Style resolveStyle(
      @Nullable CommandSourceStack arg0_m7632b0d97495ba61, Style arg1_m7632b0d97495ba61, @Nullable Entity arg2_m7632b0d97495ba61, int arg3_m7632b0d97495ba61
   ) throws CommandSyntaxException {
      HoverEvent local4_1_m7632b0d97495ba61 = arg1_m7632b0d97495ba61.getHoverEvent();
      if (local4_1_m7632b0d97495ba61 != null) {
         Component local5_2_m7632b0d97495ba61 = local4_1_m7632b0d97495ba61.getValue(HoverEvent.Action.SHOW_TEXT);
         if (local5_2_m7632b0d97495ba61 != null) {
            HoverEvent local6_3_m7632b0d97495ba61 = new HoverEvent(
               HoverEvent.Action.SHOW_TEXT,
               updateForEntity(arg0_m7632b0d97495ba61, local5_2_m7632b0d97495ba61, arg2_m7632b0d97495ba61, arg3_m7632b0d97495ba61 + 1)
            );
            return arg1_m7632b0d97495ba61.withHoverEvent(local6_3_m7632b0d97495ba61);
         }
      }

      return arg1_m7632b0d97495ba61;
   }

   public static Optional<MutableComponent> updateForEntity(
      @Nullable CommandSourceStack arg0_m4efd74a56016e36f,
      Optional<Component> arg1_m4efd74a56016e36f,
      @Nullable Entity arg2_m4efd74a56016e36f,
      int arg3_m4efd74a56016e36f
   ) throws CommandSyntaxException {
      return arg1_m4efd74a56016e36f.isPresent()
         ? Optional.of(updateForEntity(arg0_m4efd74a56016e36f, arg1_m4efd74a56016e36f.get(), arg2_m4efd74a56016e36f, arg3_m4efd74a56016e36f))
         : Optional.empty();
   }

   public static MutableComponent wrapInSquareBrackets(Component arg0_m218ee45afb7aaabb) {
      return Component.translatable("chat.square_brackets", arg0_m218ee45afb7aaabb);
   }

   public static Component formatList(Collection<? extends Component> arg0_md79072d8a4ac1d3b, Component arg1_md79072d8a4ac1d3b) {
      return formatList(arg0_md79072d8a4ac1d3b, arg1_md79072d8a4ac1d3b, Function.identity());
   }
}
