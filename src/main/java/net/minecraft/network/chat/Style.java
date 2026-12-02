package net.minecraft.network.chat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

public class Style {
   public static final Style EMPTY = new Style(null, null, null, null, null, null, null, null, null, null, null);
   public static final ResourceLocation DEFAULT_FONT = ResourceLocation.withDefaultNamespace("default");
   @Nullable
   final TextColor color;
   @Nullable
   final Integer shadowColor;
   @Nullable
   final Boolean bold;
   @Nullable
   final Boolean italic;
   @Nullable
   final Boolean underlined;
   @Nullable
   final Boolean strikethrough;
   @Nullable
   final Boolean obfuscated;
   @Nullable
   final ClickEvent clickEvent;
   @Nullable
   final HoverEvent hoverEvent;
   @Nullable
   final String insertion;
   @Nullable
   final ResourceLocation font;

   public Style withClickEvent(@Nullable ClickEvent arg0_m4faaa1f1380bf8e2) {
      return Objects.equals(this.clickEvent, arg0_m4faaa1f1380bf8e2)
         ? this
         : checkEmptyAfterChange(
            new Style(
               this.color,
               this.shadowColor,
               this.bold,
               this.italic,
               this.underlined,
               this.strikethrough,
               this.obfuscated,
               arg0_m4faaa1f1380bf8e2,
               this.hoverEvent,
               this.insertion,
               this.font
            ),
            this.clickEvent,
            arg0_m4faaa1f1380bf8e2
         );
   }

   public Style withColor(@Nullable ChatFormatting arg0_m173e24c05c08491f) {
      return this.withColor(arg0_m173e24c05c08491f != null ? TextColor.fromLegacyFormat(arg0_m173e24c05c08491f) : null);
   }

   public Style withUnderlined(@Nullable Boolean arg0_mebdd2cccc38baaa4) {
      return Objects.equals(this.underlined, arg0_mebdd2cccc38baaa4)
         ? this
         : checkEmptyAfterChange(
            new Style(
               this.color,
               this.shadowColor,
               this.bold,
               this.italic,
               arg0_mebdd2cccc38baaa4,
               this.strikethrough,
               this.obfuscated,
               this.clickEvent,
               this.hoverEvent,
               this.insertion,
               this.font
            ),
            this.underlined,
            arg0_mebdd2cccc38baaa4
         );
   }

   private Style(
      @Nullable TextColor arg0_m48df127eb7d79682,
      @Nullable Integer arg1_m48df127eb7d79682,
      @Nullable Boolean arg2_m48df127eb7d79682,
      @Nullable Boolean arg3_m48df127eb7d79682,
      @Nullable Boolean arg4_m48df127eb7d79682,
      @Nullable Boolean arg5_m48df127eb7d79682,
      @Nullable Boolean arg6_m48df127eb7d79682,
      @Nullable ClickEvent arg7_m48df127eb7d79682,
      @Nullable HoverEvent arg8_m48df127eb7d79682,
      @Nullable String arg9_m48df127eb7d79682,
      @Nullable ResourceLocation arg10_m48df127eb7d79682
   ) {
      this.color = arg0_m48df127eb7d79682;
      this.shadowColor = arg1_m48df127eb7d79682;
      this.bold = arg2_m48df127eb7d79682;
      this.italic = arg3_m48df127eb7d79682;
      this.underlined = arg4_m48df127eb7d79682;
      this.strikethrough = arg5_m48df127eb7d79682;
      this.obfuscated = arg6_m48df127eb7d79682;
      this.clickEvent = arg7_m48df127eb7d79682;
      this.hoverEvent = arg8_m48df127eb7d79682;
      this.insertion = arg9_m48df127eb7d79682;
      this.font = arg10_m48df127eb7d79682;
   }

   public Style withItalic(@Nullable Boolean arg0_mf9a8048f4a4d5ae1) {
      return Objects.equals(this.italic, arg0_mf9a8048f4a4d5ae1)
         ? this
         : checkEmptyAfterChange(
            new Style(
               this.color,
               this.shadowColor,
               this.bold,
               arg0_mf9a8048f4a4d5ae1,
               this.underlined,
               this.strikethrough,
               this.obfuscated,
               this.clickEvent,
               this.hoverEvent,
               this.insertion,
               this.font
            ),
            this.italic,
            arg0_mf9a8048f4a4d5ae1
         );
   }

   @Override
   public String toString() {
      final StringBuilder local1_1_m7709070d52a3fbee = new StringBuilder("{");

      class Collector {
         private boolean isNotFirst;

         Collector(Style var1) {
         }

         void addValueString(String var1, @Nullable Object var2) {
            if (var2 != null) {
               this.prependSeparator();
               local1_1_m7709070d52a3fbee.append(var1);
               local1_1_m7709070d52a3fbee.append('=');
               local1_1_m7709070d52a3fbee.append(var2);
            }
         }

         private void prependSeparator() {
            if (this.isNotFirst) {
               local1_1_m7709070d52a3fbee.append(',');
            }

            this.isNotFirst = true;
         }

         void addFlagString(String var1, @Nullable Boolean var2) {
            if (var2 != null) {
               this.prependSeparator();
               if (!var2) {
                  local1_1_m7709070d52a3fbee.append('!');
               }

               local1_1_m7709070d52a3fbee.append(var1);
            }
         }
      }

      Collector local2_2_m7709070d52a3fbee = new Collector(this);
      local2_2_m7709070d52a3fbee.addValueString("color", this.color);
      local2_2_m7709070d52a3fbee.addValueString("shadowColor", this.shadowColor);
      local2_2_m7709070d52a3fbee.addFlagString("bold", this.bold);
      local2_2_m7709070d52a3fbee.addFlagString("italic", this.italic);
      local2_2_m7709070d52a3fbee.addFlagString("underlined", this.underlined);
      local2_2_m7709070d52a3fbee.addFlagString("strikethrough", this.strikethrough);
      local2_2_m7709070d52a3fbee.addFlagString("obfuscated", this.obfuscated);
      local2_2_m7709070d52a3fbee.addValueString("clickEvent", this.clickEvent);
      local2_2_m7709070d52a3fbee.addValueString("hoverEvent", this.hoverEvent);
      local2_2_m7709070d52a3fbee.addValueString("insertion", this.insertion);
      local2_2_m7709070d52a3fbee.addValueString("font", this.font);
      local1_1_m7709070d52a3fbee.append("}");
      return local1_1_m7709070d52a3fbee.toString();
   }

   public ResourceLocation getFont() {
      return this.font != null ? this.font : DEFAULT_FONT;
   }

   public Style withStrikethrough(@Nullable Boolean arg0_m48e6cf628e41cf7b) {
      return Objects.equals(this.strikethrough, arg0_m48e6cf628e41cf7b)
         ? this
         : checkEmptyAfterChange(
            new Style(
               this.color,
               this.shadowColor,
               this.bold,
               this.italic,
               this.underlined,
               arg0_m48e6cf628e41cf7b,
               this.obfuscated,
               this.clickEvent,
               this.hoverEvent,
               this.insertion,
               this.font
            ),
            this.strikethrough,
            arg0_m48e6cf628e41cf7b
         );
   }

   public boolean isStrikethrough() {
      return this.strikethrough == Boolean.TRUE;
   }

   @Override
   public boolean equals(Object arg0_m8a6be892c6eec9ff) {
      if (this == arg0_m8a6be892c6eec9ff) {
         return true;
      } else {
         return arg0_m8a6be892c6eec9ff instanceof Style local2_2_m8a6be892c6eec9ff
            ? this.bold == local2_2_m8a6be892c6eec9ff.bold
               && Objects.equals(this.getColor(), local2_2_m8a6be892c6eec9ff.getColor())
               && Objects.equals(this.getShadowColor(), local2_2_m8a6be892c6eec9ff.getShadowColor())
               && this.italic == local2_2_m8a6be892c6eec9ff.italic
               && this.obfuscated == local2_2_m8a6be892c6eec9ff.obfuscated
               && this.strikethrough == local2_2_m8a6be892c6eec9ff.strikethrough
               && this.underlined == local2_2_m8a6be892c6eec9ff.underlined
               && Objects.equals(this.clickEvent, local2_2_m8a6be892c6eec9ff.clickEvent)
               && Objects.equals(this.hoverEvent, local2_2_m8a6be892c6eec9ff.hoverEvent)
               && Objects.equals(this.insertion, local2_2_m8a6be892c6eec9ff.insertion)
               && Objects.equals(this.font, local2_2_m8a6be892c6eec9ff.font)
            : false;
      }
   }

   public Style applyFormats(ChatFormatting... arg0_m4f5be6aa1afc223f) {
      TextColor local2_1_m4f5be6aa1afc223f = this.color;
      Boolean local3_2_m4f5be6aa1afc223f = this.bold;
      Boolean local4_3_m4f5be6aa1afc223f = this.italic;
      Boolean local5_4_m4f5be6aa1afc223f = this.strikethrough;
      Boolean local6_5_m4f5be6aa1afc223f = this.underlined;
      Boolean local7_6_m4f5be6aa1afc223f = this.obfuscated;

      for (ChatFormatting local11_8_m4f5be6aa1afc223f : arg0_m4f5be6aa1afc223f) {
         switch (local11_8_m4f5be6aa1afc223f) {
            case OBFUSCATED:
               local7_6_m4f5be6aa1afc223f = true;
               break;
            case BOLD:
               local3_2_m4f5be6aa1afc223f = true;
               break;
            case STRIKETHROUGH:
               local5_4_m4f5be6aa1afc223f = true;
               break;
            case UNDERLINE:
               local6_5_m4f5be6aa1afc223f = true;
               break;
            case ITALIC:
               local4_3_m4f5be6aa1afc223f = true;
               break;
            case RESET:
               return EMPTY;
            default:
               local2_1_m4f5be6aa1afc223f = TextColor.fromLegacyFormat(local11_8_m4f5be6aa1afc223f);
         }
      }

      return new Style(
         local2_1_m4f5be6aa1afc223f,
         this.shadowColor,
         local3_2_m4f5be6aa1afc223f,
         local4_3_m4f5be6aa1afc223f,
         local6_5_m4f5be6aa1afc223f,
         local5_4_m4f5be6aa1afc223f,
         local7_6_m4f5be6aa1afc223f,
         this.clickEvent,
         this.hoverEvent,
         this.insertion,
         this.font
      );
   }

   public Style applyLegacyFormat(ChatFormatting arg0_m91cb779cf359f8f0) {
      TextColor local2_1_m91cb779cf359f8f0 = this.color;
      Boolean local3_2_m91cb779cf359f8f0 = this.bold;
      Boolean local4_3_m91cb779cf359f8f0 = this.italic;
      Boolean local5_4_m91cb779cf359f8f0 = this.strikethrough;
      Boolean local6_5_m91cb779cf359f8f0 = this.underlined;
      Boolean local7_6_m91cb779cf359f8f0 = this.obfuscated;
      switch (arg0_m91cb779cf359f8f0) {
         case OBFUSCATED:
            local7_6_m91cb779cf359f8f0 = true;
            break;
         case BOLD:
            local3_2_m91cb779cf359f8f0 = true;
            break;
         case STRIKETHROUGH:
            local5_4_m91cb779cf359f8f0 = true;
            break;
         case UNDERLINE:
            local6_5_m91cb779cf359f8f0 = true;
            break;
         case ITALIC:
            local4_3_m91cb779cf359f8f0 = true;
            break;
         case RESET:
            return EMPTY;
         default:
            local7_6_m91cb779cf359f8f0 = false;
            local3_2_m91cb779cf359f8f0 = false;
            local5_4_m91cb779cf359f8f0 = false;
            local6_5_m91cb779cf359f8f0 = false;
            local4_3_m91cb779cf359f8f0 = false;
            local2_1_m91cb779cf359f8f0 = TextColor.fromLegacyFormat(arg0_m91cb779cf359f8f0);
      }

      return new Style(
         local2_1_m91cb779cf359f8f0,
         this.shadowColor,
         local3_2_m91cb779cf359f8f0,
         local4_3_m91cb779cf359f8f0,
         local6_5_m91cb779cf359f8f0,
         local5_4_m91cb779cf359f8f0,
         local7_6_m91cb779cf359f8f0,
         this.clickEvent,
         this.hoverEvent,
         this.insertion,
         this.font
      );
   }

   private static <T> Style checkEmptyAfterChange(Style arg0_m9cdbb0a59c3f8c3d, @Nullable T arg1_m9cdbb0a59c3f8c3d, @Nullable T arg2_m9cdbb0a59c3f8c3d) {
      return arg1_m9cdbb0a59c3f8c3d != null && arg2_m9cdbb0a59c3f8c3d == null && arg0_m9cdbb0a59c3f8c3d.equals(EMPTY) ? EMPTY : arg0_m9cdbb0a59c3f8c3d;
   }

   public boolean isItalic() {
      return this.italic == Boolean.TRUE;
   }

   public boolean isObfuscated() {
      return this.obfuscated == Boolean.TRUE;
   }

   public Style withColor(@Nullable TextColor arg0_m372042de9f658c1d) {
      return Objects.equals(this.color, arg0_m372042de9f658c1d)
         ? this
         : checkEmptyAfterChange(
            new Style(
               arg0_m372042de9f658c1d,
               this.shadowColor,
               this.bold,
               this.italic,
               this.underlined,
               this.strikethrough,
               this.obfuscated,
               this.clickEvent,
               this.hoverEvent,
               this.insertion,
               this.font
            ),
            this.color,
            arg0_m372042de9f658c1d
         );
   }

   public boolean isEmpty() {
      return this == EMPTY;
   }

   public Style withBold(@Nullable Boolean arg0_mdfeb22145cc065a7) {
      return Objects.equals(this.bold, arg0_mdfeb22145cc065a7)
         ? this
         : checkEmptyAfterChange(
            new Style(
               this.color,
               this.shadowColor,
               arg0_mdfeb22145cc065a7,
               this.italic,
               this.underlined,
               this.strikethrough,
               this.obfuscated,
               this.clickEvent,
               this.hoverEvent,
               this.insertion,
               this.font
            ),
            this.bold,
            arg0_mdfeb22145cc065a7
         );
   }

   public Style withObfuscated(@Nullable Boolean arg0_m1e3653cfec243fb3) {
      return Objects.equals(this.obfuscated, arg0_m1e3653cfec243fb3)
         ? this
         : checkEmptyAfterChange(
            new Style(
               this.color,
               this.shadowColor,
               this.bold,
               this.italic,
               this.underlined,
               this.strikethrough,
               arg0_m1e3653cfec243fb3,
               this.clickEvent,
               this.hoverEvent,
               this.insertion,
               this.font
            ),
            this.obfuscated,
            arg0_m1e3653cfec243fb3
         );
   }

   public Style withHoverEvent(@Nullable HoverEvent arg0_mf4a0a3001baa7b85) {
      return Objects.equals(this.hoverEvent, arg0_mf4a0a3001baa7b85)
         ? this
         : checkEmptyAfterChange(
            new Style(
               this.color,
               this.shadowColor,
               this.bold,
               this.italic,
               this.underlined,
               this.strikethrough,
               this.obfuscated,
               this.clickEvent,
               arg0_mf4a0a3001baa7b85,
               this.insertion,
               this.font
            ),
            this.hoverEvent,
            arg0_mf4a0a3001baa7b85
         );
   }

   private static Style create(
      Optional<TextColor> arg0_m96226597d22cf422,
      Optional<Integer> arg1_m96226597d22cf422,
      Optional<Boolean> arg2_m96226597d22cf422,
      Optional<Boolean> arg3_m96226597d22cf422,
      Optional<Boolean> arg4_m96226597d22cf422,
      Optional<Boolean> arg5_m96226597d22cf422,
      Optional<Boolean> arg6_m96226597d22cf422,
      Optional<ClickEvent> arg7_m96226597d22cf422,
      Optional<HoverEvent> arg8_m96226597d22cf422,
      Optional<String> arg9_m96226597d22cf422,
      Optional<ResourceLocation> arg10_m96226597d22cf422
   ) {
      Style local11_1_m96226597d22cf422 = new Style(
         arg0_m96226597d22cf422.orElse(null),
         arg1_m96226597d22cf422.orElse(null),
         arg2_m96226597d22cf422.orElse(null),
         arg3_m96226597d22cf422.orElse(null),
         arg4_m96226597d22cf422.orElse(null),
         arg5_m96226597d22cf422.orElse(null),
         arg6_m96226597d22cf422.orElse(null),
         arg7_m96226597d22cf422.orElse(null),
         arg8_m96226597d22cf422.orElse(null),
         arg9_m96226597d22cf422.orElse(null),
         arg10_m96226597d22cf422.orElse(null)
      );
      return local11_1_m96226597d22cf422.equals(EMPTY) ? EMPTY : local11_1_m96226597d22cf422;
   }

   public boolean isBold() {
      return this.bold == Boolean.TRUE;
   }

   @Override
   public int hashCode() {
      return Objects.hash(
         this.color,
         this.shadowColor,
         this.bold,
         this.italic,
         this.underlined,
         this.strikethrough,
         this.obfuscated,
         this.clickEvent,
         this.hoverEvent,
         this.insertion
      );
   }

   public Style withColor(int arg0_m5e99c7451add4a1f) {
      return this.withColor(TextColor.fromRgb(arg0_m5e99c7451add4a1f));
   }

   public boolean isUnderlined() {
      return this.underlined == Boolean.TRUE;
   }

   public Style applyFormat(ChatFormatting arg0_m23000717d0ee3815) {
      TextColor local2_1_m23000717d0ee3815 = this.color;
      Boolean local3_2_m23000717d0ee3815 = this.bold;
      Boolean local4_3_m23000717d0ee3815 = this.italic;
      Boolean local5_4_m23000717d0ee3815 = this.strikethrough;
      Boolean local6_5_m23000717d0ee3815 = this.underlined;
      Boolean local7_6_m23000717d0ee3815 = this.obfuscated;
      switch (arg0_m23000717d0ee3815) {
         case OBFUSCATED:
            local7_6_m23000717d0ee3815 = true;
            break;
         case BOLD:
            local3_2_m23000717d0ee3815 = true;
            break;
         case STRIKETHROUGH:
            local5_4_m23000717d0ee3815 = true;
            break;
         case UNDERLINE:
            local6_5_m23000717d0ee3815 = true;
            break;
         case ITALIC:
            local4_3_m23000717d0ee3815 = true;
            break;
         case RESET:
            return EMPTY;
         default:
            local2_1_m23000717d0ee3815 = TextColor.fromLegacyFormat(arg0_m23000717d0ee3815);
      }

      return new Style(
         local2_1_m23000717d0ee3815,
         this.shadowColor,
         local3_2_m23000717d0ee3815,
         local4_3_m23000717d0ee3815,
         local6_5_m23000717d0ee3815,
         local5_4_m23000717d0ee3815,
         local7_6_m23000717d0ee3815,
         this.clickEvent,
         this.hoverEvent,
         this.insertion,
         this.font
      );
   }

   @Nullable
   public Integer getShadowColor() {
      return this.shadowColor;
   }

   @Nullable
   public HoverEvent getHoverEvent() {
      return this.hoverEvent;
   }

   @Nullable
   public String getInsertion() {
      return this.insertion;
   }

   public Style withInsertion(@Nullable String arg0_m44786b573f51e090) {
      return Objects.equals(this.insertion, arg0_m44786b573f51e090)
         ? this
         : checkEmptyAfterChange(
            new Style(
               this.color,
               this.shadowColor,
               this.bold,
               this.italic,
               this.underlined,
               this.strikethrough,
               this.obfuscated,
               this.clickEvent,
               this.hoverEvent,
               arg0_m44786b573f51e090,
               this.font
            ),
            this.insertion,
            arg0_m44786b573f51e090
         );
   }

   @Nullable
   public ClickEvent getClickEvent() {
      return this.clickEvent;
   }

   public Style withShadowColor(int arg0_m9984ab65c816c958) {
      return checkEmptyAfterChange(
         new Style(
            this.color,
            arg0_m9984ab65c816c958,
            this.bold,
            this.italic,
            this.underlined,
            this.strikethrough,
            this.obfuscated,
            this.clickEvent,
            this.hoverEvent,
            this.insertion,
            this.font
         ),
         this.shadowColor,
         arg0_m9984ab65c816c958
      );
   }

   public Style applyTo(Style arg0_m6614a314bb9b85df) {
      if (this == EMPTY) {
         return arg0_m6614a314bb9b85df;
      } else {
         return arg0_m6614a314bb9b85df == EMPTY
            ? this
            : new Style(
               this.color != null ? this.color : arg0_m6614a314bb9b85df.color,
               this.shadowColor != null ? this.shadowColor : arg0_m6614a314bb9b85df.shadowColor,
               this.bold != null ? this.bold : arg0_m6614a314bb9b85df.bold,
               this.italic != null ? this.italic : arg0_m6614a314bb9b85df.italic,
               this.underlined != null ? this.underlined : arg0_m6614a314bb9b85df.underlined,
               this.strikethrough != null ? this.strikethrough : arg0_m6614a314bb9b85df.strikethrough,
               this.obfuscated != null ? this.obfuscated : arg0_m6614a314bb9b85df.obfuscated,
               this.clickEvent != null ? this.clickEvent : arg0_m6614a314bb9b85df.clickEvent,
               this.hoverEvent != null ? this.hoverEvent : arg0_m6614a314bb9b85df.hoverEvent,
               this.insertion != null ? this.insertion : arg0_m6614a314bb9b85df.insertion,
               this.font != null ? this.font : arg0_m6614a314bb9b85df.font
            );
      }
   }

   public Style withFont(@Nullable ResourceLocation arg0_m010c51a6be9d3b15) {
      return Objects.equals(this.font, arg0_m010c51a6be9d3b15)
         ? this
         : checkEmptyAfterChange(
            new Style(
               this.color,
               this.shadowColor,
               this.bold,
               this.italic,
               this.underlined,
               this.strikethrough,
               this.obfuscated,
               this.clickEvent,
               this.hoverEvent,
               this.insertion,
               arg0_m010c51a6be9d3b15
            ),
            this.font,
            arg0_m010c51a6be9d3b15
         );
   }

   @Nullable
   public TextColor getColor() {
      return this.color;
   }

   public static class Serializer {
      public static final MapCodec<Style> MAP_CODEC = RecordCodecBuilder.mapCodec(
         var0 -> var0.group(
               TextColor.CODEC.optionalFieldOf("color").forGetter(var0x -> Optional.ofNullable(var0x.color)),
               ExtraCodecs.ARGB_COLOR_CODEC.optionalFieldOf("shadow_color").forGetter(var0x -> Optional.ofNullable(var0x.shadowColor)),
               Codec.BOOL.optionalFieldOf("bold").forGetter(var0x -> Optional.ofNullable(var0x.bold)),
               Codec.BOOL.optionalFieldOf("italic").forGetter(var0x -> Optional.ofNullable(var0x.italic)),
               Codec.BOOL.optionalFieldOf("underlined").forGetter(var0x -> Optional.ofNullable(var0x.underlined)),
               Codec.BOOL.optionalFieldOf("strikethrough").forGetter(var0x -> Optional.ofNullable(var0x.strikethrough)),
               Codec.BOOL.optionalFieldOf("obfuscated").forGetter(var0x -> Optional.ofNullable(var0x.obfuscated)),
               ClickEvent.CODEC.optionalFieldOf("clickEvent").forGetter(var0x -> Optional.ofNullable(var0x.clickEvent)),
               HoverEvent.CODEC.optionalFieldOf("hoverEvent").forGetter(var0x -> Optional.ofNullable(var0x.hoverEvent)),
               Codec.STRING.optionalFieldOf("insertion").forGetter(var0x -> Optional.ofNullable(var0x.insertion)),
               ResourceLocation.CODEC.optionalFieldOf("font").forGetter(var0x -> Optional.ofNullable(var0x.font))
            )
            .apply(var0, Style::create)
      );
      public static final Codec<Style> CODEC = MAP_CODEC.codec();
      public static final StreamCodec<RegistryFriendlyByteBuf, Style> TRUSTED_STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistriesTrusted(CODEC);
   }
}
