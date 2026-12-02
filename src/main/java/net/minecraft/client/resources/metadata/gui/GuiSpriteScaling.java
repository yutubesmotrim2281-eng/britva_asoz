package net.minecraft.client.resources.metadata.gui;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.OptionalInt;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface GuiSpriteScaling {
   Codec<GuiSpriteScaling> CODEC = GuiSpriteScaling.Type.CODEC.dispatch(GuiSpriteScaling::type, GuiSpriteScaling.Type::codec);
   GuiSpriteScaling DEFAULT = new GuiSpriteScaling.Stretch();

   GuiSpriteScaling.Type type();

   @OnlyIn(Dist.CLIENT)
   record NineSlice(int width, int height, GuiSpriteScaling.NineSlice.Border border, boolean stretchInner) implements GuiSpriteScaling {
      public static final MapCodec<GuiSpriteScaling.NineSlice> CODEC = RecordCodecBuilder.<GuiSpriteScaling.NineSlice>mapCodec(
            arg0_m70be4d6bc6cedfc3 -> arg0_m70be4d6bc6cedfc3.group(
                  ExtraCodecs.POSITIVE_INT.fieldOf("width").forGetter(GuiSpriteScaling.NineSlice::width),
                  ExtraCodecs.POSITIVE_INT.fieldOf("height").forGetter(GuiSpriteScaling.NineSlice::height),
                  GuiSpriteScaling.NineSlice.Border.CODEC.fieldOf("border").forGetter(GuiSpriteScaling.NineSlice::border),
                  Codec.BOOL.optionalFieldOf("stretch_inner", false).forGetter(GuiSpriteScaling.NineSlice::stretchInner)
               )
               .apply(arg0_m70be4d6bc6cedfc3, GuiSpriteScaling.NineSlice::new)
         )
         .validate(GuiSpriteScaling.NineSlice::validate);

      @Override
      public GuiSpriteScaling.Type type() {
         return GuiSpriteScaling.Type.NINE_SLICE;
      }

      private static DataResult<GuiSpriteScaling.NineSlice> validate(GuiSpriteScaling.NineSlice arg0_mca5b27c9953d59ea) {
         GuiSpriteScaling.NineSlice.Border local1_1_mca5b27c9953d59ea = arg0_mca5b27c9953d59ea.border();
         if (local1_1_mca5b27c9953d59ea.left() + local1_1_mca5b27c9953d59ea.right() >= arg0_mca5b27c9953d59ea.width()) {
            return DataResult.error(
               () -> "Nine-sliced texture has no horizontal center slice: "
                  + local1_1_mca5b27c9953d59ea.left()
                  + " + "
                  + local1_1_mca5b27c9953d59ea.right()
                  + " >= "
                  + arg0_mca5b27c9953d59ea.width()
            );
         } else {
            return local1_1_mca5b27c9953d59ea.top() + local1_1_mca5b27c9953d59ea.bottom() >= arg0_mca5b27c9953d59ea.height()
               ? DataResult.error(
                  () -> "Nine-sliced texture has no vertical center slice: "
                     + local1_1_mca5b27c9953d59ea.top()
                     + " + "
                     + local1_1_mca5b27c9953d59ea.bottom()
                     + " >= "
                     + arg0_mca5b27c9953d59ea.height()
               )
               : DataResult.success(arg0_mca5b27c9953d59ea);
         }
      }

      @OnlyIn(Dist.CLIENT)
      public record Border(int left, int top, int right, int bottom) {
         private static final Codec<GuiSpriteScaling.NineSlice.Border> VALUE_CODEC = ExtraCodecs.POSITIVE_INT
            .flatComapMap(
               arg0_m0176573e0418e70b -> new GuiSpriteScaling.NineSlice.Border(
                  arg0_m0176573e0418e70b, arg0_m0176573e0418e70b, arg0_m0176573e0418e70b, arg0_m0176573e0418e70b
               ),
               arg0_m0c2ba7b904c14e15 -> {
                  OptionalInt local1_1_m0c2ba7b904c14e15 = arg0_m0c2ba7b904c14e15.unpackValue();
                  return local1_1_m0c2ba7b904c14e15.isPresent()
                     ? DataResult.success(local1_1_m0c2ba7b904c14e15.getAsInt())
                     : DataResult.error(() -> "Border has different side sizes");
               }
            );
         private static final Codec<GuiSpriteScaling.NineSlice.Border> RECORD_CODEC = RecordCodecBuilder.create(
            arg0_m41a033f94c387662 -> arg0_m41a033f94c387662.group(
                  ExtraCodecs.NON_NEGATIVE_INT.fieldOf("left").forGetter(GuiSpriteScaling.NineSlice.Border::left),
                  ExtraCodecs.NON_NEGATIVE_INT.fieldOf("top").forGetter(GuiSpriteScaling.NineSlice.Border::top),
                  ExtraCodecs.NON_NEGATIVE_INT.fieldOf("right").forGetter(GuiSpriteScaling.NineSlice.Border::right),
                  ExtraCodecs.NON_NEGATIVE_INT.fieldOf("bottom").forGetter(GuiSpriteScaling.NineSlice.Border::bottom)
               )
               .apply(arg0_m41a033f94c387662, GuiSpriteScaling.NineSlice.Border::new)
         );
         static final Codec<GuiSpriteScaling.NineSlice.Border> CODEC = Codec.either(VALUE_CODEC, RECORD_CODEC)
            .xmap(
               Either::unwrap,
               arg0_mf58db7637bc46ab3 -> arg0_mf58db7637bc46ab3.unpackValue().isPresent()
                  ? Either.left(arg0_mf58db7637bc46ab3)
                  : Either.right(arg0_mf58db7637bc46ab3)
            );

         private OptionalInt unpackValue() {
            return this.left() == this.top() && this.top() == this.right() && this.right() == this.bottom() ? OptionalInt.of(this.left()) : OptionalInt.empty();
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   record Stretch() implements GuiSpriteScaling {
      public static final MapCodec<GuiSpriteScaling.Stretch> CODEC = MapCodec.unit(GuiSpriteScaling.Stretch::new);

      @Override
      public GuiSpriteScaling.Type type() {
         return GuiSpriteScaling.Type.STRETCH;
      }
   }

   @OnlyIn(Dist.CLIENT)
   record Tile(int width, int height) implements GuiSpriteScaling {
      public static final MapCodec<GuiSpriteScaling.Tile> CODEC = RecordCodecBuilder.mapCodec(
         arg0_md8b2658b22b83e53 -> arg0_md8b2658b22b83e53.group(
               ExtraCodecs.POSITIVE_INT.fieldOf("width").forGetter(GuiSpriteScaling.Tile::width),
               ExtraCodecs.POSITIVE_INT.fieldOf("height").forGetter(GuiSpriteScaling.Tile::height)
            )
            .apply(arg0_md8b2658b22b83e53, GuiSpriteScaling.Tile::new)
      );

      @Override
      public GuiSpriteScaling.Type type() {
         return GuiSpriteScaling.Type.TILE;
      }
   }

   @OnlyIn(Dist.CLIENT)
   enum Type implements StringRepresentable {
      STRETCH("stretch", GuiSpriteScaling.Stretch.CODEC),
      TILE("tile", GuiSpriteScaling.Tile.CODEC),
      NINE_SLICE("nine_slice", GuiSpriteScaling.NineSlice.CODEC);

      public static final Codec<GuiSpriteScaling.Type> CODEC = StringRepresentable.fromEnum(GuiSpriteScaling.Type::values);
      private final String key;
      private final MapCodec<? extends GuiSpriteScaling> codec;

      Type(String var3, MapCodec<? extends GuiSpriteScaling> var4) {
         this.key = var3;
         this.codec = var4;
      }

      @Override
      public String getSerializedName() {
         return this.key;
      }

      public MapCodec<? extends GuiSpriteScaling> codec() {
         return this.codec;
      }
   }
}
