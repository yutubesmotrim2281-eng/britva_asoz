package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.world.level.dimension.DimensionType;

public interface VerticalAnchor {
   Codec<VerticalAnchor> CODEC = Codec.xor(VerticalAnchor.Absolute.CODEC, Codec.xor(VerticalAnchor.AboveBottom.CODEC, VerticalAnchor.BelowTop.CODEC))
      .xmap(VerticalAnchor::merge, VerticalAnchor::split);
   VerticalAnchor BOTTOM = aboveBottom(0);
   VerticalAnchor TOP = belowTop(0);

   static VerticalAnchor absolute(int arg0_m56855636ff8d584c) {
      return new VerticalAnchor.Absolute(arg0_m56855636ff8d584c);
   }

   static VerticalAnchor aboveBottom(int arg0_mb3467da301fd2064) {
      return new VerticalAnchor.AboveBottom(arg0_mb3467da301fd2064);
   }

   static VerticalAnchor bottom() {
      return BOTTOM;
   }

   static VerticalAnchor belowTop(int arg0_mb28bbdd2d2e24309) {
      return new VerticalAnchor.BelowTop(arg0_mb28bbdd2d2e24309);
   }

   static VerticalAnchor top() {
      return TOP;
   }

   private static VerticalAnchor merge(Either<VerticalAnchor.Absolute, Either<VerticalAnchor.AboveBottom, VerticalAnchor.BelowTop>> arg0_m9d462a9e78e26ff5) {
      return arg0_m9d462a9e78e26ff5.map(Function.identity(), Either::unwrap);
   }

   private static Either<VerticalAnchor.Absolute, Either<VerticalAnchor.AboveBottom, VerticalAnchor.BelowTop>> split(VerticalAnchor arg0_mc2cc558794d64645) {
      return arg0_mc2cc558794d64645 instanceof VerticalAnchor.Absolute
         ? Either.left((VerticalAnchor.Absolute)arg0_mc2cc558794d64645)
         : Either.right(
            arg0_mc2cc558794d64645 instanceof VerticalAnchor.AboveBottom
               ? Either.left((VerticalAnchor.AboveBottom)arg0_mc2cc558794d64645)
               : Either.right((VerticalAnchor.BelowTop)arg0_mc2cc558794d64645)
         );
   }

   int resolveY(WorldGenerationContext var1);

   record AboveBottom(int offset) implements VerticalAnchor {
      public static final Codec<VerticalAnchor.AboveBottom> CODEC = Codec.intRange(DimensionType.MIN_Y, DimensionType.MAX_Y)
         .fieldOf("above_bottom")
         .xmap(VerticalAnchor.AboveBottom::new, VerticalAnchor.AboveBottom::offset)
         .codec();

      @Override
      public String toString() {
         return this.offset + " above bottom";
      }

      @Override
      public int resolveY(WorldGenerationContext arg0_m67d45b7c0391afb4) {
         return arg0_m67d45b7c0391afb4.getMinGenY() + this.offset;
      }
   }

   record Absolute(int y) implements VerticalAnchor {
      public static final Codec<VerticalAnchor.Absolute> CODEC = Codec.intRange(DimensionType.MIN_Y, DimensionType.MAX_Y)
         .fieldOf("absolute")
         .xmap(VerticalAnchor.Absolute::new, VerticalAnchor.Absolute::y)
         .codec();

      @Override
      public int resolveY(WorldGenerationContext arg0_m2bef61a9d795f2f7) {
         return this.y;
      }

      @Override
      public String toString() {
         return this.y + " absolute";
      }
   }

   record BelowTop(int offset) implements VerticalAnchor {
      public static final Codec<VerticalAnchor.BelowTop> CODEC = Codec.intRange(DimensionType.MIN_Y, DimensionType.MAX_Y)
         .fieldOf("below_top")
         .xmap(VerticalAnchor.BelowTop::new, VerticalAnchor.BelowTop::offset)
         .codec();

      @Override
      public String toString() {
         return this.offset + " below top";
      }

      @Override
      public int resolveY(WorldGenerationContext arg0_m42b5ad6fbc129ef3) {
         return arg0_m42b5ad6fbc129ef3.getGenDepth() - 1 + arg0_m42b5ad6fbc129ef3.getMinGenY() - this.offset;
      }
   }
}
