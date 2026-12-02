package net.minecraft.world.entity.ai.attributes;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import org.slf4j.Logger;

public record AttributeModifier(ResourceLocation id, double amount, AttributeModifier.Operation operation) {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final MapCodec<AttributeModifier> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m878824d5f32dddf1 -> arg0_m878824d5f32dddf1.group(
            ResourceLocation.CODEC.fieldOf("id").forGetter(AttributeModifier::id),
            Codec.DOUBLE.fieldOf("amount").forGetter(AttributeModifier::amount),
            AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(AttributeModifier::operation)
         )
         .apply(arg0_m878824d5f32dddf1, AttributeModifier::new)
   );
   public static final Codec<AttributeModifier> CODEC = MAP_CODEC.codec();
   public static final StreamCodec<ByteBuf, AttributeModifier> STREAM_CODEC = StreamCodec.composite(
      ResourceLocation.STREAM_CODEC,
      AttributeModifier::id,
      ByteBufCodecs.DOUBLE,
      AttributeModifier::amount,
      AttributeModifier.Operation.STREAM_CODEC,
      AttributeModifier::operation,
      AttributeModifier::new
   );

   public CompoundTag save() {
      DataResult<Tag> local1_1_mdbc25a5c2ef0fd0d = CODEC.encode(this, NbtOps.INSTANCE, new CompoundTag());
      return (CompoundTag)local1_1_mdbc25a5c2ef0fd0d.getOrThrow();
   }

   public boolean is(ResourceLocation arg0_m843ddbe3dc6753e0) {
      return arg0_m843ddbe3dc6753e0.equals(this.id);
   }

   @Nullable
   public static AttributeModifier load(CompoundTag arg0_m3130a5460ce62820) {
      DataResult<AttributeModifier> local1_1_m3130a5460ce62820 = CODEC.parse(NbtOps.INSTANCE, arg0_m3130a5460ce62820);
      if (local1_1_m3130a5460ce62820.isSuccess()) {
         return local1_1_m3130a5460ce62820.getOrThrow();
      }

      LOGGER.warn("Unable to create attribute: {}", local1_1_m3130a5460ce62820.error().get().message());
      return null;
   }

   public enum Operation implements StringRepresentable {
      ADD_VALUE("add_value", 0),
      ADD_MULTIPLIED_BASE("add_multiplied_base", 1),
      ADD_MULTIPLIED_TOTAL("add_multiplied_total", 2);

      public static final IntFunction<AttributeModifier.Operation> BY_ID = ByIdMap.continuous(
         AttributeModifier.Operation::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
      );
      public static final StreamCodec<ByteBuf, AttributeModifier.Operation> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, AttributeModifier.Operation::id);
      public static final Codec<AttributeModifier.Operation> CODEC = StringRepresentable.fromEnum(AttributeModifier.Operation::values);
      private final String name;
      private final int id;

      Operation(String arg2_m4a611b4f2011202c, int arg3_m4a611b4f2011202c) {
         this.name = arg2_m4a611b4f2011202c;
         this.id = arg3_m4a611b4f2011202c;
      }

      public int id() {
         return this.id;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
