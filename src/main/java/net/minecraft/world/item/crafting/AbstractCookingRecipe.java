package net.minecraft.world.item.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

public abstract class AbstractCookingRecipe extends SingleItemRecipe {
   private final CookingBookCategory category;
   private final float experience;
   private final int cookingTime;

   public float experience() {
      return this.experience;
   }

   @Override
   public List<RecipeDisplay> display() {
      return List.of(
         new FurnaceRecipeDisplay(
            this.input().display(),
            SlotDisplay.AnyFuel.INSTANCE,
            new SlotDisplay.ItemStackSlotDisplay(this.result()),
            new SlotDisplay.ItemSlotDisplay(this.furnaceIcon()),
            this.cookingTime,
            this.experience
         )
      );
   }

   @Override
   public abstract RecipeSerializer<? extends AbstractCookingRecipe> getSerializer();

   public int cookingTime() {
      return this.cookingTime;
   }

   public AbstractCookingRecipe(
      String arg0_m3190dfee8183609c,
      CookingBookCategory arg1_m3190dfee8183609c,
      Ingredient arg2_m3190dfee8183609c,
      ItemStack arg3_m3190dfee8183609c,
      float arg4_m3190dfee8183609c,
      int arg5_m3190dfee8183609c
   ) {
      super(arg0_m3190dfee8183609c, arg2_m3190dfee8183609c, arg3_m3190dfee8183609c);
      this.category = arg1_m3190dfee8183609c;
      this.experience = arg4_m3190dfee8183609c;
      this.cookingTime = arg5_m3190dfee8183609c;
   }

   @Override
   public abstract RecipeType<? extends AbstractCookingRecipe> getType();

   public CookingBookCategory category() {
      return this.category;
   }

   protected abstract Item furnaceIcon();

   @FunctionalInterface
   public interface Factory<T extends AbstractCookingRecipe> {
      T create(String var1, CookingBookCategory var2, Ingredient var3, ItemStack var4, float var5, int var6);
   }

   public static class Serializer<T extends AbstractCookingRecipe> implements RecipeSerializer<T> {
      private final MapCodec<T> codec;
      private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

      @Override
      public MapCodec<T> codec() {
         return this.codec;
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
         return this.streamCodec;
      }

      public Serializer(AbstractCookingRecipe.Factory<T> arg0_m06146a7535913dfd, int arg1_m06146a7535913dfd) {
         this.codec = RecordCodecBuilder.mapCodec(
            arg2_m849babf1d71017de -> arg2_m849babf1d71017de.group(
                  Codec.STRING.optionalFieldOf("group", "").forGetter(SingleItemRecipe::group),
                  CookingBookCategory.CODEC.fieldOf("category").orElse(CookingBookCategory.MISC).forGetter(AbstractCookingRecipe::category),
                  Ingredient.CODEC.fieldOf("ingredient").forGetter(SingleItemRecipe::input),
                  ItemStack.STRICT_SINGLE_ITEM_CODEC.fieldOf("result").forGetter(SingleItemRecipe::result),
                  Codec.FLOAT.fieldOf("experience").orElse(0.0F).forGetter(AbstractCookingRecipe::experience),
                  Codec.INT.fieldOf("cookingtime").orElse(arg1_m06146a7535913dfd).forGetter(AbstractCookingRecipe::cookingTime)
               )
               .apply(arg2_m849babf1d71017de, arg0_m06146a7535913dfd::create)
         );
         this.streamCodec = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            SingleItemRecipe::group,
            CookingBookCategory.STREAM_CODEC,
            AbstractCookingRecipe::category,
            Ingredient.CONTENTS_STREAM_CODEC,
            SingleItemRecipe::input,
            ItemStack.STREAM_CODEC,
            SingleItemRecipe::result,
            ByteBufCodecs.FLOAT,
            AbstractCookingRecipe::experience,
            ByteBufCodecs.INT,
            AbstractCookingRecipe::cookingTime,
            arg0_m06146a7535913dfd::create
         );
      }
   }
}
