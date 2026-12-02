package net.minecraft.world.item.crafting;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

public class ShapedRecipe implements CraftingRecipe {
   final ShapedRecipePattern pattern;
   final ItemStack result;
   final String group;
   final CraftingBookCategory category;
   final boolean showNotification;
   @Nullable
   private PlacementInfo placementInfo;

   @Override
   public CraftingBookCategory category() {
      return this.category;
   }

   public int getWidth() {
      return this.pattern.width();
   }

   @Override
   public PlacementInfo placementInfo() {
      if (this.placementInfo == null) {
         this.placementInfo = PlacementInfo.createFromOptionals(this.pattern.ingredients());
      }

      return this.placementInfo;
   }

   @Override
   public String group() {
      return this.group;
   }

   public ShapedRecipe(
      String arg0_ma0424d6f3b399fd3, CraftingBookCategory arg1_ma0424d6f3b399fd3, ShapedRecipePattern arg2_ma0424d6f3b399fd3, ItemStack arg3_ma0424d6f3b399fd3
   ) {
      this(arg0_ma0424d6f3b399fd3, arg1_ma0424d6f3b399fd3, arg2_ma0424d6f3b399fd3, arg3_ma0424d6f3b399fd3, true);
   }

   public boolean matches(CraftingInput arg0_md7fbaf6808de5ea4, Level arg1_md7fbaf6808de5ea4) {
      return this.pattern.matches(arg0_md7fbaf6808de5ea4);
   }

   public ItemStack assemble(CraftingInput arg0_m61ba1ff143b10121, HolderLookup.Provider arg1_m61ba1ff143b10121) {
      return this.result.copy();
   }

   @Override
   public boolean showNotification() {
      return this.showNotification;
   }

   @Override
   public List<RecipeDisplay> display() {
      return List.of(
         new ShapedCraftingRecipeDisplay(
            this.pattern.width(),
            this.pattern.height(),
            this.pattern
               .ingredients()
               .stream()
               .map(arg0_m2910d344c5afbaf6 -> arg0_m2910d344c5afbaf6.map(Ingredient::display).orElse(SlotDisplay.Empty.INSTANCE))
               .toList(),
            new SlotDisplay.ItemStackSlotDisplay(this.result),
            new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)
         )
      );
   }

   @VisibleForTesting
   public List<Optional<Ingredient>> getIngredients() {
      return this.pattern.ingredients();
   }

   public ShapedRecipe(
      String arg0_m6be1a8fda46e1cb5,
      CraftingBookCategory arg1_m6be1a8fda46e1cb5,
      ShapedRecipePattern arg2_m6be1a8fda46e1cb5,
      ItemStack arg3_m6be1a8fda46e1cb5,
      boolean arg4_m6be1a8fda46e1cb5
   ) {
      this.group = arg0_m6be1a8fda46e1cb5;
      this.category = arg1_m6be1a8fda46e1cb5;
      this.pattern = arg2_m6be1a8fda46e1cb5;
      this.result = arg3_m6be1a8fda46e1cb5;
      this.showNotification = arg4_m6be1a8fda46e1cb5;
   }

   public int getHeight() {
      return this.pattern.height();
   }

   @Override
   public RecipeSerializer<? extends ShapedRecipe> getSerializer() {
      return RecipeSerializer.SHAPED_RECIPE;
   }

   public static class Serializer implements RecipeSerializer<ShapedRecipe> {
      public static final MapCodec<ShapedRecipe> CODEC = RecordCodecBuilder.mapCodec(
         arg0_m23eac7cc3dec18e0 -> arg0_m23eac7cc3dec18e0.group(
               Codec.STRING.optionalFieldOf("group", "").forGetter(arg0_m8602b6ec0c89a08f -> arg0_m8602b6ec0c89a08f.group),
               CraftingBookCategory.CODEC
                  .fieldOf("category")
                  .orElse(CraftingBookCategory.MISC)
                  .forGetter(arg0_m6c22af64dd6d3b24 -> arg0_m6c22af64dd6d3b24.category),
               ShapedRecipePattern.MAP_CODEC.forGetter(arg0_mf27cdee8d48aca57 -> arg0_mf27cdee8d48aca57.pattern),
               ItemStack.STRICT_CODEC.fieldOf("result").forGetter(arg0_m5fb7e885fef8710f -> arg0_m5fb7e885fef8710f.result),
               Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(arg0_m75b82929397826a6 -> arg0_m75b82929397826a6.showNotification)
            )
            .apply(arg0_m23eac7cc3dec18e0, ShapedRecipe::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, ShapedRecipe> STREAM_CODEC = StreamCodec.of(
         ShapedRecipe.Serializer::toNetwork, ShapedRecipe.Serializer::fromNetwork
      );

      private static void toNetwork(RegistryFriendlyByteBuf arg0_mf53adfa752bd49dd, ShapedRecipe arg1_mf53adfa752bd49dd) {
         arg0_mf53adfa752bd49dd.writeUtf(arg1_mf53adfa752bd49dd.group);
         arg0_mf53adfa752bd49dd.writeEnum(arg1_mf53adfa752bd49dd.category);
         ShapedRecipePattern.STREAM_CODEC.encode(arg0_mf53adfa752bd49dd, arg1_mf53adfa752bd49dd.pattern);
         ItemStack.STREAM_CODEC.encode(arg0_mf53adfa752bd49dd, arg1_mf53adfa752bd49dd.result);
         arg0_mf53adfa752bd49dd.writeBoolean(arg1_mf53adfa752bd49dd.showNotification);
      }

      private static ShapedRecipe fromNetwork(RegistryFriendlyByteBuf arg0_ma44613dbf907dac7) {
         String local1_1_ma44613dbf907dac7 = arg0_ma44613dbf907dac7.readUtf();
         CraftingBookCategory local2_2_ma44613dbf907dac7 = arg0_ma44613dbf907dac7.readEnum(CraftingBookCategory.class);
         ShapedRecipePattern local3_3_ma44613dbf907dac7 = ShapedRecipePattern.STREAM_CODEC.decode(arg0_ma44613dbf907dac7);
         ItemStack local4_4_ma44613dbf907dac7 = ItemStack.STREAM_CODEC.decode(arg0_ma44613dbf907dac7);
         boolean local5_5_ma44613dbf907dac7 = arg0_ma44613dbf907dac7.readBoolean();
         return new ShapedRecipe(
            local1_1_ma44613dbf907dac7, local2_2_ma44613dbf907dac7, local3_3_ma44613dbf907dac7, local4_4_ma44613dbf907dac7, local5_5_ma44613dbf907dac7
         );
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, ShapedRecipe> streamCodec() {
         return STREAM_CODEC;
      }

      @Override
      public MapCodec<ShapedRecipe> codec() {
         return CODEC;
      }
   }
}
