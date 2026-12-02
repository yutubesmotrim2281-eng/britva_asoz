package net.minecraft.network.chat.contents;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;

public class TranslatableContents implements ComponentContents {
   public static final Object[] NO_ARGS = new Object[0];
   private static final Codec<Object> PRIMITIVE_ARG_CODEC = ExtraCodecs.JAVA.validate(TranslatableContents::filterAllowedArguments);
   private static final Codec<Object> ARG_CODEC = Codec.either(PRIMITIVE_ARG_CODEC, ComponentSerialization.CODEC)
      .xmap(
         arg0_mebb3f69cf3566bd3 -> arg0_mebb3f69cf3566bd3.map(
            arg0_m1c08d882844a55e4 -> arg0_m1c08d882844a55e4,
            arg0_mc11ba593ddbb9f26 -> Objects.requireNonNullElse(arg0_mc11ba593ddbb9f26.tryCollapseToString(), arg0_mc11ba593ddbb9f26)
         ),
         arg0_mebeab7b3bd2e955e -> arg0_mebeab7b3bd2e955e instanceof Component local1_1_mebeab7b3bd2e955e
            ? Either.right(local1_1_mebeab7b3bd2e955e)
            : Either.left(arg0_mebeab7b3bd2e955e)
      );
   public static final MapCodec<TranslatableContents> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mb53552f9e4a79b9e -> arg0_mb53552f9e4a79b9e.group(
            Codec.STRING.fieldOf("translate").forGetter(arg0_me11bddd538afc27a -> arg0_me11bddd538afc27a.key),
            Codec.STRING.lenientOptionalFieldOf("fallback").forGetter(arg0_m9995927bac463544 -> Optional.ofNullable(arg0_m9995927bac463544.fallback)),
            ARG_CODEC.listOf().optionalFieldOf("with").forGetter(arg0_m28d94b82d57f018b -> adjustArgs(arg0_m28d94b82d57f018b.args))
         )
         .apply(arg0_mb53552f9e4a79b9e, TranslatableContents::create)
   );
   public static final ComponentContents.Type<TranslatableContents> TYPE = new ComponentContents.Type<>(CODEC, "translatable");
   private static final FormattedText TEXT_PERCENT = FormattedText.of("%");
   private static final FormattedText TEXT_NULL = FormattedText.of("null");
   private final String key;
   @Nullable
   private final String fallback;
   private final Object[] args;
   @Nullable
   private Language decomposedWith;
   private List<FormattedText> decomposedParts = ImmutableList.of();
   private static final Pattern FORMAT_PATTERN = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

   public Object[] getArgs() {
      return this.args;
   }

   private static Object[] adjustArgs(Optional<List<Object>> arg0_m358994910e472227) {
      return arg0_m358994910e472227.<Object[]>map(arg0_m186092954e16710e -> arg0_m186092954e16710e.isEmpty() ? NO_ARGS : arg0_m186092954e16710e.toArray())
         .orElse(NO_ARGS);
   }

   @Nullable
   public String getFallback() {
      return this.fallback;
   }

   private static Optional<List<Object>> adjustArgs(Object[] arg0_m8052687cd085849f) {
      return arg0_m8052687cd085849f.length == 0 ? Optional.empty() : Optional.of(Arrays.asList(arg0_m8052687cd085849f));
   }

   @Override
   public MutableComponent resolve(@Nullable CommandSourceStack arg0_m7d68dfb656d02747, @Nullable Entity arg1_m7d68dfb656d02747, int arg2_m7d68dfb656d02747) throws CommandSyntaxException {
      Object[] local4_1_m7d68dfb656d02747 = new Object[this.args.length];

      for (int local5_2_m7d68dfb656d02747 = 0; local5_2_m7d68dfb656d02747 < local4_1_m7d68dfb656d02747.length; local5_2_m7d68dfb656d02747++) {
         Object local6_3_m7d68dfb656d02747 = this.args[local5_2_m7d68dfb656d02747];
         if (local6_3_m7d68dfb656d02747 instanceof Component local7_4_m7d68dfb656d02747) {
            local4_1_m7d68dfb656d02747[local5_2_m7d68dfb656d02747] = ComponentUtils.updateForEntity(
               arg0_m7d68dfb656d02747, local7_4_m7d68dfb656d02747, arg1_m7d68dfb656d02747, arg2_m7d68dfb656d02747
            );
         } else {
            local4_1_m7d68dfb656d02747[local5_2_m7d68dfb656d02747] = local6_3_m7d68dfb656d02747;
         }
      }

      return MutableComponent.create(new TranslatableContents(this.key, this.fallback, local4_1_m7d68dfb656d02747));
   }

   private static TranslatableContents create(
      String arg0_m69a5ae5a2d055587, Optional<String> arg1_m69a5ae5a2d055587, Optional<List<Object>> arg2_m69a5ae5a2d055587
   ) {
      return new TranslatableContents(arg0_m69a5ae5a2d055587, arg1_m69a5ae5a2d055587.orElse(null), adjustArgs(arg2_m69a5ae5a2d055587));
   }

   public TranslatableContents(String arg0_mced949cf95ca33c6, @Nullable String arg1_mced949cf95ca33c6, Object[] arg2_mced949cf95ca33c6) {
      this.key = arg0_mced949cf95ca33c6;
      this.fallback = arg1_mced949cf95ca33c6;
      this.args = arg2_mced949cf95ca33c6;
   }

   @Override
   public <T> Optional<T> visit(FormattedText.ContentConsumer<T> arg0_m1a15f45dc138c4b6) {
      this.decompose();

      for (FormattedText local3_2_m1a15f45dc138c4b6 : this.decomposedParts) {
         Optional<T> local4_3_m1a15f45dc138c4b6 = local3_2_m1a15f45dc138c4b6.visit(arg0_m1a15f45dc138c4b6);
         if (local4_3_m1a15f45dc138c4b6.isPresent()) {
            return local4_3_m1a15f45dc138c4b6;
         }
      }

      return Optional.empty();
   }

   private FormattedText getArgument(int arg0_mba60cacb64ecbbfb) {
      if (arg0_mba60cacb64ecbbfb >= 0 && arg0_mba60cacb64ecbbfb < this.args.length) {
         Object local2_1_mba60cacb64ecbbfb = this.args[arg0_mba60cacb64ecbbfb];
         if (local2_1_mba60cacb64ecbbfb instanceof Component) {
            return (Component)local2_1_mba60cacb64ecbbfb;
         } else {
            return local2_1_mba60cacb64ecbbfb == null ? TEXT_NULL : FormattedText.of(local2_1_mba60cacb64ecbbfb.toString());
         }
      } else {
         throw new TranslatableFormatException(this, arg0_mba60cacb64ecbbfb);
      }
   }

   @Override
   public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> arg0_mfc0fac0b3778f42e, Style arg1_mfc0fac0b3778f42e) {
      this.decompose();

      for (FormattedText local4_2_mfc0fac0b3778f42e : this.decomposedParts) {
         Optional<T> local5_3_mfc0fac0b3778f42e = local4_2_mfc0fac0b3778f42e.visit(arg0_mfc0fac0b3778f42e, arg1_mfc0fac0b3778f42e);
         if (local5_3_mfc0fac0b3778f42e.isPresent()) {
            return local5_3_mfc0fac0b3778f42e;
         }
      }

      return Optional.empty();
   }

   public String getKey() {
      return this.key;
   }

   @Override
   public boolean equals(Object arg0_ma3f66699fadedf0d) {
      return this == arg0_ma3f66699fadedf0d
         ? true
         : arg0_ma3f66699fadedf0d instanceof TranslatableContents local2_2_ma3f66699fadedf0d
            && Objects.equals(this.key, local2_2_ma3f66699fadedf0d.key)
            && Objects.equals(this.fallback, local2_2_ma3f66699fadedf0d.fallback)
            && Arrays.equals(this.args, local2_2_ma3f66699fadedf0d.args);
   }

   private void decomposeTemplate(String arg0_mf6e1fa107d9ab836, Consumer<FormattedText> arg1_mf6e1fa107d9ab836) {
      Matcher local3_1_mf6e1fa107d9ab836 = FORMAT_PATTERN.matcher(arg0_mf6e1fa107d9ab836);

      try {
         int local4_2_mf6e1fa107d9ab836 = 0;
         int local5_3_mf6e1fa107d9ab836 = 0;

         while (local3_1_mf6e1fa107d9ab836.find(local5_3_mf6e1fa107d9ab836)) {
            int local6_4_mf6e1fa107d9ab836 = local3_1_mf6e1fa107d9ab836.start();
            int local7_5_mf6e1fa107d9ab836 = local3_1_mf6e1fa107d9ab836.end();
            if (local6_4_mf6e1fa107d9ab836 > local5_3_mf6e1fa107d9ab836) {
               String local8_6_mf6e1fa107d9ab836 = arg0_mf6e1fa107d9ab836.substring(local5_3_mf6e1fa107d9ab836, local6_4_mf6e1fa107d9ab836);
               if (local8_6_mf6e1fa107d9ab836.indexOf(37) != -1) {
                  throw new IllegalArgumentException();
               }

               arg1_mf6e1fa107d9ab836.accept(FormattedText.of(local8_6_mf6e1fa107d9ab836));
            }

            String local8_9_mf6e1fa107d9ab836 = local3_1_mf6e1fa107d9ab836.group(2);
            String local9_10_mf6e1fa107d9ab836 = arg0_mf6e1fa107d9ab836.substring(local6_4_mf6e1fa107d9ab836, local7_5_mf6e1fa107d9ab836);
            if ("%".equals(local8_9_mf6e1fa107d9ab836) && "%%".equals(local9_10_mf6e1fa107d9ab836)) {
               arg1_mf6e1fa107d9ab836.accept(TEXT_PERCENT);
            } else {
               if (!"s".equals(local8_9_mf6e1fa107d9ab836)) {
                  throw new TranslatableFormatException(this, "Unsupported format: '" + local9_10_mf6e1fa107d9ab836 + "'");
               }

               String local10_13_mf6e1fa107d9ab836 = local3_1_mf6e1fa107d9ab836.group(1);
               int local11_16_mf6e1fa107d9ab836 = local10_13_mf6e1fa107d9ab836 != null
                  ? Integer.parseInt(local10_13_mf6e1fa107d9ab836) - 1
                  : local4_2_mf6e1fa107d9ab836++;
               arg1_mf6e1fa107d9ab836.accept(this.getArgument(local11_16_mf6e1fa107d9ab836));
            }

            local5_3_mf6e1fa107d9ab836 = local7_5_mf6e1fa107d9ab836;
         }

         if (local5_3_mf6e1fa107d9ab836 < arg0_mf6e1fa107d9ab836.length()) {
            String local6_20_mf6e1fa107d9ab836 = arg0_mf6e1fa107d9ab836.substring(local5_3_mf6e1fa107d9ab836);
            if (local6_20_mf6e1fa107d9ab836.indexOf(37) != -1) {
               throw new IllegalArgumentException();
            }

            arg1_mf6e1fa107d9ab836.accept(FormattedText.of(local6_20_mf6e1fa107d9ab836));
         }
      } catch (IllegalArgumentException local4_24_mf6e1fa107d9ab836) {
         throw new TranslatableFormatException(this, local4_24_mf6e1fa107d9ab836);
      }
   }

   private void decompose() {
      Language local1_1_mef4b0caf73d7976e = Language.getInstance();
      if (local1_1_mef4b0caf73d7976e != this.decomposedWith) {
         this.decomposedWith = local1_1_mef4b0caf73d7976e;
         String local2_4_mef4b0caf73d7976e = this.fallback != null
            ? local1_1_mef4b0caf73d7976e.getOrDefault(this.key, this.fallback)
            : local1_1_mef4b0caf73d7976e.getOrDefault(this.key);

         try {
            Builder<FormattedText> local3_5_mef4b0caf73d7976e = ImmutableList.builder();
            this.decomposeTemplate(local2_4_mef4b0caf73d7976e, local3_5_mef4b0caf73d7976e::add);
            this.decomposedParts = local3_5_mef4b0caf73d7976e.build();
         } catch (TranslatableFormatException local3_8_mef4b0caf73d7976e) {
            this.decomposedParts = ImmutableList.of(FormattedText.of(local2_4_mef4b0caf73d7976e));
         }
      }
   }

   @Override
   public String toString() {
      return "translation{key='"
         + this.key
         + "'"
         + (this.fallback != null ? ", fallback='" + this.fallback + "'" : "")
         + ", args="
         + Arrays.toString(this.args)
         + "}";
   }

   private static DataResult<Object> filterAllowedArguments(@Nullable Object arg0_mf75b3d2874abe0b9) {
      return !isAllowedPrimitiveArgument(arg0_mf75b3d2874abe0b9)
         ? DataResult.error(() -> "This value needs to be parsed as component")
         : DataResult.success(arg0_mf75b3d2874abe0b9);
   }

   public static boolean isAllowedPrimitiveArgument(@Nullable Object arg0_mfb5fdd9ea469a273) {
      return arg0_mfb5fdd9ea469a273 instanceof Number || arg0_mfb5fdd9ea469a273 instanceof Boolean || arg0_mfb5fdd9ea469a273 instanceof String;
   }

   @Override
   public int hashCode() {
      int local1_1_mf45e401fe9a5423e = Objects.hashCode(this.key);
      local1_1_mf45e401fe9a5423e = 31 * local1_1_mf45e401fe9a5423e + Objects.hashCode(this.fallback);
      return 31 * local1_1_mf45e401fe9a5423e + Arrays.hashCode(this.args);
   }

   @Override
   public ComponentContents.Type<?> type() {
      return TYPE;
   }
}
