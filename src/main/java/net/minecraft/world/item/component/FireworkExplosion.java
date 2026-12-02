package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;

public record FireworkExplosion(FireworkExplosion.Shape shape, IntList colors, IntList fadeColors, boolean hasTrail, boolean hasTwinkle)
   implements TooltipProvider {
   public static final FireworkExplosion DEFAULT = new FireworkExplosion(FireworkExplosion.Shape.SMALL_BALL, IntList.of(), IntList.of(), false, false);
   public static final Codec<IntList> COLOR_LIST_CODEC = Codec.INT.listOf().xmap(IntArrayList::new, ArrayList::new);
   public static final Codec<FireworkExplosion> CODEC = RecordCodecBuilder.create(
      arg0_m452f8dd7c0ad84b9 -> arg0_m452f8dd7c0ad84b9.group(
            FireworkExplosion.Shape.CODEC.fieldOf("shape").forGetter(FireworkExplosion::shape),
            COLOR_LIST_CODEC.optionalFieldOf("colors", IntList.of()).forGetter(FireworkExplosion::colors),
            COLOR_LIST_CODEC.optionalFieldOf("fade_colors", IntList.of()).forGetter(FireworkExplosion::fadeColors),
            Codec.BOOL.optionalFieldOf("has_trail", false).forGetter(FireworkExplosion::hasTrail),
            Codec.BOOL.optionalFieldOf("has_twinkle", false).forGetter(FireworkExplosion::hasTwinkle)
         )
         .apply(arg0_m452f8dd7c0ad84b9, FireworkExplosion::new)
   );
   private static final StreamCodec<ByteBuf, IntList> COLOR_LIST_STREAM_CODEC = ByteBufCodecs.INT
      .apply(ByteBufCodecs.list())
      .map(IntArrayList::new, ArrayList::new);
   public static final StreamCodec<ByteBuf, FireworkExplosion> STREAM_CODEC = StreamCodec.composite(
      FireworkExplosion.Shape.STREAM_CODEC,
      FireworkExplosion::shape,
      COLOR_LIST_STREAM_CODEC,
      FireworkExplosion::colors,
      COLOR_LIST_STREAM_CODEC,
      FireworkExplosion::fadeColors,
      ByteBufCodecs.BOOL,
      FireworkExplosion::hasTrail,
      ByteBufCodecs.BOOL,
      FireworkExplosion::hasTwinkle,
      FireworkExplosion::new
   );
   private static final Component CUSTOM_COLOR_NAME = Component.translatable("item.minecraft.firework_star.custom_color");

   public void addAdditionalTooltip(Consumer<Component> arg0_m9350e20f33a6f44b) {
      if (!this.colors.isEmpty()) {
         arg0_m9350e20f33a6f44b.accept(appendColors(Component.empty().withStyle(ChatFormatting.GRAY), this.colors));
      }

      if (!this.fadeColors.isEmpty()) {
         arg0_m9350e20f33a6f44b.accept(
            appendColors(
               Component.translatable("item.minecraft.firework_star.fade_to").append(CommonComponents.SPACE).withStyle(ChatFormatting.GRAY), this.fadeColors
            )
         );
      }

      if (this.hasTrail) {
         arg0_m9350e20f33a6f44b.accept(Component.translatable("item.minecraft.firework_star.trail").withStyle(ChatFormatting.GRAY));
      }

      if (this.hasTwinkle) {
         arg0_m9350e20f33a6f44b.accept(Component.translatable("item.minecraft.firework_star.flicker").withStyle(ChatFormatting.GRAY));
      }
   }

   public void addShapeNameTooltip(Consumer<Component> arg0_mcac6e314aa10eca9) {
      arg0_mcac6e314aa10eca9.accept(this.shape.getName().withStyle(ChatFormatting.GRAY));
   }

   @Override
   public void addToTooltip(Item.TooltipContext arg0_m87bbf9f3a654ff88, Consumer<Component> arg1_m87bbf9f3a654ff88, TooltipFlag arg2_m87bbf9f3a654ff88) {
      this.addShapeNameTooltip(arg1_m87bbf9f3a654ff88);
      this.addAdditionalTooltip(arg1_m87bbf9f3a654ff88);
   }

   private static Component appendColors(MutableComponent arg0_m077032f863fcc87c, IntList arg1_m077032f863fcc87c) {
      for (int local2_1_m077032f863fcc87c = 0; local2_1_m077032f863fcc87c < arg1_m077032f863fcc87c.size(); local2_1_m077032f863fcc87c++) {
         if (local2_1_m077032f863fcc87c > 0) {
            arg0_m077032f863fcc87c.append(", ");
         }

         arg0_m077032f863fcc87c.append(getColorName(arg1_m077032f863fcc87c.getInt(local2_1_m077032f863fcc87c)));
      }

      return arg0_m077032f863fcc87c;
   }

   public FireworkExplosion withFadeColors(IntList arg0_m1c7025a1e36c47ca) {
      return new FireworkExplosion(this.shape, this.colors, new IntArrayList(arg0_m1c7025a1e36c47ca), this.hasTrail, this.hasTwinkle);
   }

   private static Component getColorName(int arg0_mf732be47660ccdec) {
      DyeColor local1_1_mf732be47660ccdec = DyeColor.byFireworkColor(arg0_mf732be47660ccdec);
      return local1_1_mf732be47660ccdec == null
         ? CUSTOM_COLOR_NAME
         : Component.translatable("item.minecraft.firework_star." + local1_1_mf732be47660ccdec.getName());
   }

   public enum Shape implements StringRepresentable {
      SMALL_BALL(0, "small_ball"),
      LARGE_BALL(1, "large_ball"),
      STAR(2, "star"),
      CREEPER(3, "creeper"),
      BURST(4, "burst");

      private static final IntFunction<FireworkExplosion.Shape> BY_ID = ByIdMap.continuous(
         FireworkExplosion.Shape::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO
      );
      public static final StreamCodec<ByteBuf, FireworkExplosion.Shape> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, FireworkExplosion.Shape::getId);
      public static final Codec<FireworkExplosion.Shape> CODEC = StringRepresentable.fromValues(FireworkExplosion.Shape::values);
      private final int id;
      private final String name;

      Shape(int arg2_mcb4395bfa0c29c53, String arg3_mcb4395bfa0c29c53) {
         this.id = arg2_mcb4395bfa0c29c53;
         this.name = arg3_mcb4395bfa0c29c53;
      }

      public MutableComponent getName() {
         return Component.translatable("item.minecraft.firework_star.shape." + this.name);
      }

      public int getId() {
         return this.id;
      }

      public static FireworkExplosion.Shape byId(int arg0_mcb0f9670860d8287) {
         return BY_ID.apply(arg0_mcb0f9670860d8287);
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
