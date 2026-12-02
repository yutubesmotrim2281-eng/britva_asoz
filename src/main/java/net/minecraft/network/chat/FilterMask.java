package net.minecraft.network.chat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.BitSet;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import org.apache.commons.lang3.StringUtils;

public class FilterMask {
   public static final Codec<FilterMask> CODEC = StringRepresentable.fromEnum(FilterMask.Type::values).dispatch(FilterMask::type, FilterMask.Type::codec);
   public static final FilterMask FULLY_FILTERED = new FilterMask(new BitSet(0), FilterMask.Type.FULLY_FILTERED);
   public static final FilterMask PASS_THROUGH = new FilterMask(new BitSet(0), FilterMask.Type.PASS_THROUGH);
   public static final Style FILTERED_STYLE = Style.EMPTY
      .withColor(ChatFormatting.DARK_GRAY)
      .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("chat.filtered")));
   static final MapCodec<FilterMask> PASS_THROUGH_CODEC = MapCodec.unit(PASS_THROUGH);
   static final MapCodec<FilterMask> FULLY_FILTERED_CODEC = MapCodec.unit(FULLY_FILTERED);
   static final MapCodec<FilterMask> PARTIALLY_FILTERED_CODEC = ExtraCodecs.BIT_SET.xmap(FilterMask::new, FilterMask::mask).fieldOf("value");
   private static final char HASH = '#';
   private final BitSet mask;
   private final FilterMask.Type type;

   @Override
   public int hashCode() {
      int local1_1_m99f0a6f858ac0de5 = this.mask.hashCode();
      return 31 * local1_1_m99f0a6f858ac0de5 + this.type.hashCode();
   }

   public boolean isEmpty() {
      return this.type == FilterMask.Type.PASS_THROUGH;
   }

   @Nullable
   public String apply(String arg0_md5cc0f2a32c70955) {
      return switch (this.type) {
         case PASS_THROUGH -> arg0_md5cc0f2a32c70955;
         case FULLY_FILTERED -> null;
         case PARTIALLY_FILTERED -> {
            char[] local2_5_md5cc0f2a32c70955 = arg0_md5cc0f2a32c70955.toCharArray();

            for (int local3_6_md5cc0f2a32c70955 = 0;
               local3_6_md5cc0f2a32c70955 < local2_5_md5cc0f2a32c70955.length && local3_6_md5cc0f2a32c70955 < this.mask.length();
               local3_6_md5cc0f2a32c70955++
            ) {
               if (this.mask.get(local3_6_md5cc0f2a32c70955)) {
                  local2_5_md5cc0f2a32c70955[local3_6_md5cc0f2a32c70955] = '#';
               }
            }

            yield new String(local2_5_md5cc0f2a32c70955);
         }
      };
   }

   public boolean isFullyFiltered() {
      return this.type == FilterMask.Type.FULLY_FILTERED;
   }

   private FilterMask.Type type() {
      return this.type;
   }

   @Override
   public boolean equals(Object arg0_m2b24faf70dbbec8c) {
      if (this == arg0_m2b24faf70dbbec8c) {
         return true;
      } else if (arg0_m2b24faf70dbbec8c != null && this.getClass() == arg0_m2b24faf70dbbec8c.getClass()) {
         FilterMask local2_2_m2b24faf70dbbec8c = (FilterMask)arg0_m2b24faf70dbbec8c;
         return this.mask.equals(local2_2_m2b24faf70dbbec8c.mask) && this.type == local2_2_m2b24faf70dbbec8c.type;
      } else {
         return false;
      }
   }

   public void setFiltered(int arg0_m38cc2d111e925c54) {
      this.mask.set(arg0_m38cc2d111e925c54);
   }

   public FilterMask(int arg0_m8804f1c016d1bf26) {
      this(new BitSet(arg0_m8804f1c016d1bf26), FilterMask.Type.PARTIALLY_FILTERED);
   }

   private BitSet mask() {
      return this.mask;
   }

   private FilterMask(BitSet arg0_m00fed3151e88642b, FilterMask.Type arg1_m00fed3151e88642b) {
      this.mask = arg0_m00fed3151e88642b;
      this.type = arg1_m00fed3151e88642b;
   }

   private FilterMask(BitSet arg0_ma7dac2c89d69b69c) {
      this.mask = arg0_ma7dac2c89d69b69c;
      this.type = FilterMask.Type.PARTIALLY_FILTERED;
   }

   @Nullable
   public Component applyWithFormatting(String arg0_m8c4a5f95a78dccfe) {
      return switch (this.type) {
         case PASS_THROUGH -> Component.literal(arg0_m8c4a5f95a78dccfe);
         case FULLY_FILTERED -> null;
         case PARTIALLY_FILTERED -> {
            MutableComponent local2_5_m8c4a5f95a78dccfe = Component.empty();
            int local3_6_m8c4a5f95a78dccfe = 0;
            boolean local4_7_m8c4a5f95a78dccfe = this.mask.get(0);

            while (true) {
               int local5_10_m8c4a5f95a78dccfe = local4_7_m8c4a5f95a78dccfe
                  ? this.mask.nextClearBit(local3_6_m8c4a5f95a78dccfe)
                  : this.mask.nextSetBit(local3_6_m8c4a5f95a78dccfe);
               local5_10_m8c4a5f95a78dccfe = local5_10_m8c4a5f95a78dccfe < 0 ? arg0_m8c4a5f95a78dccfe.length() : local5_10_m8c4a5f95a78dccfe;
               if (local5_10_m8c4a5f95a78dccfe == local3_6_m8c4a5f95a78dccfe) {
                  yield local2_5_m8c4a5f95a78dccfe;
               }

               if (local4_7_m8c4a5f95a78dccfe) {
                  local2_5_m8c4a5f95a78dccfe.append(
                     Component.literal(StringUtils.repeat('#', local5_10_m8c4a5f95a78dccfe - local3_6_m8c4a5f95a78dccfe)).withStyle(FILTERED_STYLE)
                  );
               } else {
                  local2_5_m8c4a5f95a78dccfe.append(arg0_m8c4a5f95a78dccfe.substring(local3_6_m8c4a5f95a78dccfe, local5_10_m8c4a5f95a78dccfe));
               }

               local4_7_m8c4a5f95a78dccfe = !local4_7_m8c4a5f95a78dccfe;
               local3_6_m8c4a5f95a78dccfe = local5_10_m8c4a5f95a78dccfe;
            }
         }
      };
   }

   public static FilterMask read(FriendlyByteBuf arg0_md011fc667b11aee9) {
      FilterMask.Type local1_1_md011fc667b11aee9 = arg0_md011fc667b11aee9.readEnum(FilterMask.Type.class);

      return switch (local1_1_md011fc667b11aee9) {
         case PASS_THROUGH -> PASS_THROUGH;
         case FULLY_FILTERED -> FULLY_FILTERED;
         case PARTIALLY_FILTERED -> new FilterMask(arg0_md011fc667b11aee9.readBitSet(), FilterMask.Type.PARTIALLY_FILTERED);
      };
   }

   public static void write(FriendlyByteBuf arg0_ma7b623485fdb9264, FilterMask arg1_ma7b623485fdb9264) {
      arg0_ma7b623485fdb9264.writeEnum(arg1_ma7b623485fdb9264.type);
      if (arg1_ma7b623485fdb9264.type == FilterMask.Type.PARTIALLY_FILTERED) {
         arg0_ma7b623485fdb9264.writeBitSet(arg1_ma7b623485fdb9264.mask);
      }
   }

   enum Type implements StringRepresentable {
      PASS_THROUGH("pass_through", () -> FilterMask.PASS_THROUGH_CODEC),
      FULLY_FILTERED("fully_filtered", () -> FilterMask.FULLY_FILTERED_CODEC),
      PARTIALLY_FILTERED("partially_filtered", () -> FilterMask.PARTIALLY_FILTERED_CODEC);

      private final String serializedName;
      private final Supplier<MapCodec<FilterMask>> codec;

      Type(String var3, Supplier<MapCodec<FilterMask>> var4) {
         this.serializedName = var3;
         this.codec = var4;
      }

      @Override
      public String getSerializedName() {
         return this.serializedName;
      }

      private MapCodec<FilterMask> codec() {
         return this.codec.get();
      }
   }
}
