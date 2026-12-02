package net.minecraft.network.chat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.function.IntFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

public record ChatTypeDecoration(String translationKey, List<ChatTypeDecoration.Parameter> parameters, Style style) {
   public static final Codec<ChatTypeDecoration> CODEC = RecordCodecBuilder.create(
      arg0_med7b628ef8ae870b -> arg0_med7b628ef8ae870b.group(
            Codec.STRING.fieldOf("translation_key").forGetter(ChatTypeDecoration::translationKey),
            ChatTypeDecoration.Parameter.CODEC.listOf().fieldOf("parameters").forGetter(ChatTypeDecoration::parameters),
            Style.Serializer.CODEC.optionalFieldOf("style", Style.EMPTY).forGetter(ChatTypeDecoration::style)
         )
         .apply(arg0_med7b628ef8ae870b, ChatTypeDecoration::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ChatTypeDecoration> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.STRING_UTF8,
      ChatTypeDecoration::translationKey,
      ChatTypeDecoration.Parameter.STREAM_CODEC.apply(ByteBufCodecs.list()),
      ChatTypeDecoration::parameters,
      Style.Serializer.TRUSTED_STREAM_CODEC,
      ChatTypeDecoration::style,
      ChatTypeDecoration::new
   );

   private Component[] resolveParameters(Component arg0_m2a102b926c6935ce, ChatType.Bound arg1_m2a102b926c6935ce) {
      Component[] local3_1_m2a102b926c6935ce = new Component[this.parameters.size()];

      for (int local4_2_m2a102b926c6935ce = 0; local4_2_m2a102b926c6935ce < local3_1_m2a102b926c6935ce.length; local4_2_m2a102b926c6935ce++) {
         ChatTypeDecoration.Parameter local5_3_m2a102b926c6935ce = this.parameters.get(local4_2_m2a102b926c6935ce);
         local3_1_m2a102b926c6935ce[local4_2_m2a102b926c6935ce] = local5_3_m2a102b926c6935ce.select(arg0_m2a102b926c6935ce, arg1_m2a102b926c6935ce);
      }

      return local3_1_m2a102b926c6935ce;
   }

   public static ChatTypeDecoration teamMessage(String arg0_md7750710326dd759) {
      return new ChatTypeDecoration(
         arg0_md7750710326dd759,
         List.of(ChatTypeDecoration.Parameter.TARGET, ChatTypeDecoration.Parameter.SENDER, ChatTypeDecoration.Parameter.CONTENT),
         Style.EMPTY
      );
   }

   public static ChatTypeDecoration withSender(String arg0_m1fb73de961e05419) {
      return new ChatTypeDecoration(arg0_m1fb73de961e05419, List.of(ChatTypeDecoration.Parameter.SENDER, ChatTypeDecoration.Parameter.CONTENT), Style.EMPTY);
   }

   public static ChatTypeDecoration outgoingDirectMessage(String arg0_meb645f3e6bd7b82f) {
      Style local1_1_meb645f3e6bd7b82f = Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true);
      return new ChatTypeDecoration(
         arg0_meb645f3e6bd7b82f, List.of(ChatTypeDecoration.Parameter.TARGET, ChatTypeDecoration.Parameter.CONTENT), local1_1_meb645f3e6bd7b82f
      );
   }

   public Component decorate(Component arg0_mce034a024b940c71, ChatType.Bound arg1_mce034a024b940c71) {
      Object[] local3_1_mce034a024b940c71 = this.resolveParameters(arg0_mce034a024b940c71, arg1_mce034a024b940c71);
      return Component.translatable(this.translationKey, local3_1_mce034a024b940c71).withStyle(this.style);
   }

   public static ChatTypeDecoration incomingDirectMessage(String arg0_m652283e7b40c39eb) {
      Style local1_1_m652283e7b40c39eb = Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true);
      return new ChatTypeDecoration(
         arg0_m652283e7b40c39eb, List.of(ChatTypeDecoration.Parameter.SENDER, ChatTypeDecoration.Parameter.CONTENT), local1_1_m652283e7b40c39eb
      );
   }

   public enum Parameter implements StringRepresentable {
      SENDER(0, "sender", (arg0_m28930bf72c9a34ce, arg1_m28930bf72c9a34ce) -> arg1_m28930bf72c9a34ce.name()),
      TARGET(1, "target", (arg0_m792578789d5e5d50, arg1_m792578789d5e5d50) -> arg1_m792578789d5e5d50.targetName().orElse(CommonComponents.EMPTY)),
      CONTENT(2, "content", (arg0_me648784ce8ed6828, arg1_me648784ce8ed6828) -> arg0_me648784ce8ed6828);

      private static final IntFunction<ChatTypeDecoration.Parameter> BY_ID = ByIdMap.continuous(
         arg0_m56e46a67520e0fd5 -> arg0_m56e46a67520e0fd5.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
      );
      public static final Codec<ChatTypeDecoration.Parameter> CODEC = StringRepresentable.fromEnum(ChatTypeDecoration.Parameter::values);
      public static final StreamCodec<ByteBuf, ChatTypeDecoration.Parameter> STREAM_CODEC = ByteBufCodecs.idMapper(
         BY_ID, arg0_m4db0fa576c9fcdeb -> arg0_m4db0fa576c9fcdeb.id
      );
      private final int id;
      private final String name;
      private final ChatTypeDecoration.Parameter.Selector selector;

      Parameter(int arg2_m0b1e322dbd01f128, String arg3_m0b1e322dbd01f128, ChatTypeDecoration.Parameter.Selector arg4_m0b1e322dbd01f128) {
         this.id = arg2_m0b1e322dbd01f128;
         this.name = arg3_m0b1e322dbd01f128;
         this.selector = arg4_m0b1e322dbd01f128;
      }

      public Component select(Component arg0_mc0be5baf05bb7014, ChatType.Bound arg1_mc0be5baf05bb7014) {
         return this.selector.select(arg0_mc0be5baf05bb7014, arg1_mc0be5baf05bb7014);
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      public interface Selector {
         Component select(Component var1, ChatType.Bound var2);
      }
   }
}
