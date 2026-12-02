package net.minecraft.world.item.crafting.display;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.flag.FeatureFlagSet;

public record ShapedCraftingRecipeDisplay(int width, int height, List<SlotDisplay> ingredients, SlotDisplay result, SlotDisplay craftingStation)
   implements RecipeDisplay {
   public static final MapCodec<ShapedCraftingRecipeDisplay> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_ma821c7558eb87241 -> arg0_ma821c7558eb87241.group(
            Codec.INT.fieldOf("width").forGetter(ShapedCraftingRecipeDisplay::width),
            Codec.INT.fieldOf("height").forGetter(ShapedCraftingRecipeDisplay::height),
            SlotDisplay.CODEC.listOf().fieldOf("ingredients").forGetter(ShapedCraftingRecipeDisplay::ingredients),
            SlotDisplay.CODEC.fieldOf("result").forGetter(ShapedCraftingRecipeDisplay::result),
            SlotDisplay.CODEC.fieldOf("crafting_station").forGetter(ShapedCraftingRecipeDisplay::craftingStation)
         )
         .apply(arg0_ma821c7558eb87241, ShapedCraftingRecipeDisplay::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ShapedCraftingRecipeDisplay> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      ShapedCraftingRecipeDisplay::width,
      ByteBufCodecs.VAR_INT,
      ShapedCraftingRecipeDisplay::height,
      SlotDisplay.STREAM_CODEC.apply(ByteBufCodecs.list()),
      ShapedCraftingRecipeDisplay::ingredients,
      SlotDisplay.STREAM_CODEC,
      ShapedCraftingRecipeDisplay::result,
      SlotDisplay.STREAM_CODEC,
      ShapedCraftingRecipeDisplay::craftingStation,
      ShapedCraftingRecipeDisplay::new
   );
   public static final RecipeDisplay.Type<ShapedCraftingRecipeDisplay> TYPE = new RecipeDisplay.Type<>(MAP_CODEC, STREAM_CODEC);

   @Override
   public RecipeDisplay.Type<ShapedCraftingRecipeDisplay> type() {
      return TYPE;
   }

   @Override
   public boolean isEnabled(FeatureFlagSet arg0_m60915705dcc0b0c5) {
      return this.ingredients.stream().allMatch(arg1_m8e5f43fb1486f139 -> arg1_m8e5f43fb1486f139.isEnabled(arg0_m60915705dcc0b0c5))
         && RecipeDisplay.super.isEnabled(arg0_m60915705dcc0b0c5);
   }

   public ShapedCraftingRecipeDisplay {
      if (ingredients.size() != width * height) {
         throw new IllegalArgumentException("Invalid shaped recipe display contents");
      }
   }
}
