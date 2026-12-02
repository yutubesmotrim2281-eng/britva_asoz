package net.minecraft.stats;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.RecipeBookType;

public final class RecipeBookSettings {
   public static final StreamCodec<FriendlyByteBuf, RecipeBookSettings> STREAM_CODEC = StreamCodec.ofMember(RecipeBookSettings::write, RecipeBookSettings::read);
   private static final Map<RecipeBookType, Pair<String, String>> TAG_FIELDS = ImmutableMap.of(
      RecipeBookType.CRAFTING,
      Pair.of("isGuiOpen", "isFilteringCraftable"),
      RecipeBookType.FURNACE,
      Pair.of("isFurnaceGuiOpen", "isFurnaceFilteringCraftable"),
      RecipeBookType.BLAST_FURNACE,
      Pair.of("isBlastingFurnaceGuiOpen", "isBlastingFurnaceFilteringCraftable"),
      RecipeBookType.SMOKER,
      Pair.of("isSmokerGuiOpen", "isSmokerFilteringCraftable")
   );
   private final Map<RecipeBookType, RecipeBookSettings.TypeSettings> states;

   private RecipeBookSettings.TypeSettings getSettings(RecipeBookType arg0_m723b96acfee186e3) {
      return this.states.getOrDefault(arg0_m723b96acfee186e3, RecipeBookSettings.TypeSettings.DEFAULT);
   }

   private RecipeBookSettings(Map<RecipeBookType, RecipeBookSettings.TypeSettings> arg0_ma0d65681fa765f4e) {
      this.states = arg0_ma0d65681fa765f4e;
   }

   public boolean isOpen(RecipeBookType arg0_maaa3fb964fbdd0fd) {
      return this.getSettings(arg0_maaa3fb964fbdd0fd).open;
   }

   private void write(FriendlyByteBuf arg0_mf3eee2836bf8af6a) {
      for (RecipeBookType local5_2_mf3eee2836bf8af6a : RecipeBookType.values()) {
         RecipeBookSettings.TypeSettings local6_3_mf3eee2836bf8af6a = this.states
            .getOrDefault(local5_2_mf3eee2836bf8af6a, RecipeBookSettings.TypeSettings.DEFAULT);
         arg0_mf3eee2836bf8af6a.writeBoolean(local6_3_mf3eee2836bf8af6a.open);
         arg0_mf3eee2836bf8af6a.writeBoolean(local6_3_mf3eee2836bf8af6a.filtering);
      }
   }

   public RecipeBookSettings copy() {
      return new RecipeBookSettings(new EnumMap<>(this.states));
   }

   public static RecipeBookSettings read(CompoundTag arg0_m1141216bbef35fc3) {
      Map<RecipeBookType, RecipeBookSettings.TypeSettings> local1_1_m1141216bbef35fc3 = new EnumMap<>(RecipeBookType.class);
      TAG_FIELDS.forEach((arg2_mf16ef2dc3b0ebf7f, arg3_mf16ef2dc3b0ebf7f) -> {
         boolean local4_1_mf16ef2dc3b0ebf7f = arg0_m1141216bbef35fc3.getBoolean(arg3_mf16ef2dc3b0ebf7f.getFirst());
         boolean local5_2_mf16ef2dc3b0ebf7f = arg0_m1141216bbef35fc3.getBoolean(arg3_mf16ef2dc3b0ebf7f.getSecond());
         if (local4_1_mf16ef2dc3b0ebf7f || local5_2_mf16ef2dc3b0ebf7f) {
            local1_1_m1141216bbef35fc3.put(arg2_mf16ef2dc3b0ebf7f, new RecipeBookSettings.TypeSettings(local4_1_mf16ef2dc3b0ebf7f, local5_2_mf16ef2dc3b0ebf7f));
         }
      });
      return new RecipeBookSettings(local1_1_m1141216bbef35fc3);
   }

   public void setFiltering(RecipeBookType arg0_m5707e8991d44a961, boolean arg1_m5707e8991d44a961) {
      this.updateSettings(arg0_m5707e8991d44a961, arg1_mab1b7ed93daeac2b -> arg1_mab1b7ed93daeac2b.setFiltering(arg1_m5707e8991d44a961));
   }

   public void setOpen(RecipeBookType arg0_m8aac3153ab70f977, boolean arg1_m8aac3153ab70f977) {
      this.updateSettings(arg0_m8aac3153ab70f977, arg1_mdec58cbbaf873362 -> arg1_mdec58cbbaf873362.setOpen(arg1_m8aac3153ab70f977));
   }

   @Override
   public boolean equals(Object arg0_mabc9532de4c34868) {
      return this == arg0_mabc9532de4c34868
         || arg0_mabc9532de4c34868 instanceof RecipeBookSettings && this.states.equals(((RecipeBookSettings)arg0_mabc9532de4c34868).states);
   }

   public void replaceFrom(RecipeBookSettings arg0_ma14870050d718150) {
      this.states.clear();
      this.states.putAll(arg0_ma14870050d718150.states);
   }

   @Override
   public int hashCode() {
      return this.states.hashCode();
   }

   private static RecipeBookSettings read(FriendlyByteBuf arg0_m5d5a6d20dbe70e47) {
      Map<RecipeBookType, RecipeBookSettings.TypeSettings> local1_1_m5d5a6d20dbe70e47 = new EnumMap<>(RecipeBookType.class);

      for (RecipeBookType local5_3_m5d5a6d20dbe70e47 : RecipeBookType.values()) {
         boolean local6_4_m5d5a6d20dbe70e47 = arg0_m5d5a6d20dbe70e47.readBoolean();
         boolean local7_5_m5d5a6d20dbe70e47 = arg0_m5d5a6d20dbe70e47.readBoolean();
         if (local6_4_m5d5a6d20dbe70e47 || local7_5_m5d5a6d20dbe70e47) {
            local1_1_m5d5a6d20dbe70e47.put(
               local5_3_m5d5a6d20dbe70e47, new RecipeBookSettings.TypeSettings(local6_4_m5d5a6d20dbe70e47, local7_5_m5d5a6d20dbe70e47)
            );
         }
      }

      return new RecipeBookSettings(local1_1_m5d5a6d20dbe70e47);
   }

   public RecipeBookSettings() {
      this(new EnumMap<>(RecipeBookType.class));
   }

   private void updateSettings(RecipeBookType arg0_m0b1ab9f2dfbb11c6, UnaryOperator<RecipeBookSettings.TypeSettings> arg1_m0b1ab9f2dfbb11c6) {
      this.states.compute(arg0_m0b1ab9f2dfbb11c6, (arg1_m15324521f5318baa, arg2_m15324521f5318baa) -> {
         if (arg2_m15324521f5318baa == null) {
            arg2_m15324521f5318baa = RecipeBookSettings.TypeSettings.DEFAULT;
         }

         arg2_m15324521f5318baa = arg1_m0b1ab9f2dfbb11c6.apply(arg2_m15324521f5318baa);
         if (arg2_m15324521f5318baa.equals(RecipeBookSettings.TypeSettings.DEFAULT)) {
            arg2_m15324521f5318baa = null;
         }

         return arg2_m15324521f5318baa;
      });
   }

   public boolean isFiltering(RecipeBookType arg0_m1e12594bbc2d6b9a) {
      return this.getSettings(arg0_m1e12594bbc2d6b9a).filtering;
   }

   public void write(CompoundTag arg0_m2e51ac45308d808f) {
      TAG_FIELDS.forEach((arg1_mf51e266be1bb2499, arg2_mf51e266be1bb2499) -> {
         RecipeBookSettings.TypeSettings local4_1_mf51e266be1bb2499 = this.states.getOrDefault(arg1_mf51e266be1bb2499, RecipeBookSettings.TypeSettings.DEFAULT);
         arg0_m2e51ac45308d808f.putBoolean(arg2_mf51e266be1bb2499.getFirst(), local4_1_mf51e266be1bb2499.open);
         arg0_m2e51ac45308d808f.putBoolean(arg2_mf51e266be1bb2499.getSecond(), local4_1_mf51e266be1bb2499.filtering);
      });
   }

   record TypeSettings(boolean open, boolean filtering) {
      public static final RecipeBookSettings.TypeSettings DEFAULT = new RecipeBookSettings.TypeSettings(false, false);

      public RecipeBookSettings.TypeSettings setFiltering(boolean arg0_m808e22ebc380f942) {
         return new RecipeBookSettings.TypeSettings(this.open, arg0_m808e22ebc380f942);
      }

      @Override
      public String toString() {
         return "[open=" + this.open + ", filtering=" + this.filtering + "]";
      }

      public RecipeBookSettings.TypeSettings setOpen(boolean arg0_m68c0c2fde06432d3) {
         return new RecipeBookSettings.TypeSettings(arg0_m68c0c2fde06432d3, this.filtering);
      }
   }
}
