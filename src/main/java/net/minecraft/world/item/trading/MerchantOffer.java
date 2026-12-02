package net.minecraft.world.item.trading;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class MerchantOffer {
   public static final Codec<MerchantOffer> CODEC = RecordCodecBuilder.create(
      arg0_m630349b1b5288424 -> arg0_m630349b1b5288424.group(
            ItemCost.CODEC.fieldOf("buy").forGetter(arg0_m5d9c1dfe70bec304 -> arg0_m5d9c1dfe70bec304.baseCostA),
            ItemCost.CODEC.lenientOptionalFieldOf("buyB").forGetter(arg0_md9b796502c9158ba -> arg0_md9b796502c9158ba.costB),
            ItemStack.CODEC.fieldOf("sell").forGetter(arg0_m58ab442d31dc9825 -> arg0_m58ab442d31dc9825.result),
            Codec.INT.lenientOptionalFieldOf("uses", 0).forGetter(arg0_m9a133d9a43df8889 -> arg0_m9a133d9a43df8889.uses),
            Codec.INT.lenientOptionalFieldOf("maxUses", 4).forGetter(arg0_ma7d7bc08ab56502f -> arg0_ma7d7bc08ab56502f.maxUses),
            Codec.BOOL.lenientOptionalFieldOf("rewardExp", true).forGetter(arg0_me90ca637851ea624 -> arg0_me90ca637851ea624.rewardExp),
            Codec.INT.lenientOptionalFieldOf("specialPrice", 0).forGetter(arg0_m4f9810595c3473d9 -> arg0_m4f9810595c3473d9.specialPriceDiff),
            Codec.INT.lenientOptionalFieldOf("demand", 0).forGetter(arg0_m316c350af481b99e -> arg0_m316c350af481b99e.demand),
            Codec.FLOAT.lenientOptionalFieldOf("priceMultiplier", 0.0F).forGetter(arg0_ma667c5f40f9ac843 -> arg0_ma667c5f40f9ac843.priceMultiplier),
            Codec.INT.lenientOptionalFieldOf("xp", 1).forGetter(arg0_m60a157392ff791c1 -> arg0_m60a157392ff791c1.xp)
         )
         .apply(arg0_m630349b1b5288424, MerchantOffer::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, MerchantOffer> STREAM_CODEC = StreamCodec.of(
      MerchantOffer::writeToStream, MerchantOffer::createFromStream
   );
   private final ItemCost baseCostA;
   private final Optional<ItemCost> costB;
   private final ItemStack result;
   private int uses;
   private final int maxUses;
   private final boolean rewardExp;
   private int specialPriceDiff;
   private int demand;
   private final float priceMultiplier;
   private final int xp;

   public void resetUses() {
      this.uses = 0;
   }

   public static MerchantOffer createFromStream(RegistryFriendlyByteBuf arg0_m7516975cc56e487f) {
      ItemCost local1_1_m7516975cc56e487f = ItemCost.STREAM_CODEC.decode(arg0_m7516975cc56e487f);
      ItemStack local2_2_m7516975cc56e487f = ItemStack.STREAM_CODEC.decode(arg0_m7516975cc56e487f);
      Optional<ItemCost> local3_3_m7516975cc56e487f = ItemCost.OPTIONAL_STREAM_CODEC.decode(arg0_m7516975cc56e487f);
      boolean local4_4_m7516975cc56e487f = arg0_m7516975cc56e487f.readBoolean();
      int local5_5_m7516975cc56e487f = arg0_m7516975cc56e487f.readInt();
      int local6_6_m7516975cc56e487f = arg0_m7516975cc56e487f.readInt();
      int local7_7_m7516975cc56e487f = arg0_m7516975cc56e487f.readInt();
      int local8_8_m7516975cc56e487f = arg0_m7516975cc56e487f.readInt();
      float local9_9_m7516975cc56e487f = arg0_m7516975cc56e487f.readFloat();
      int local10_10_m7516975cc56e487f = arg0_m7516975cc56e487f.readInt();
      MerchantOffer local11_11_m7516975cc56e487f = new MerchantOffer(
         local1_1_m7516975cc56e487f,
         local3_3_m7516975cc56e487f,
         local2_2_m7516975cc56e487f,
         local5_5_m7516975cc56e487f,
         local6_6_m7516975cc56e487f,
         local7_7_m7516975cc56e487f,
         local9_9_m7516975cc56e487f,
         local10_10_m7516975cc56e487f
      );
      if (local4_4_m7516975cc56e487f) {
         local11_11_m7516975cc56e487f.setToOutOfStock();
      }

      local11_11_m7516975cc56e487f.setSpecialPriceDiff(local8_8_m7516975cc56e487f);
      return local11_11_m7516975cc56e487f;
   }

   public boolean take(ItemStack arg0_m66aece66c2c9bac1, ItemStack arg1_m66aece66c2c9bac1) {
      if (!this.satisfiedBy(arg0_m66aece66c2c9bac1, arg1_m66aece66c2c9bac1)) {
         return false;
      }

      arg0_m66aece66c2c9bac1.shrink(this.getCostA().getCount());
      if (!this.getCostB().isEmpty()) {
         arg1_m66aece66c2c9bac1.shrink(this.getCostB().getCount());
      }

      return true;
   }

   public void setSpecialPriceDiff(int arg0_m53c6223cb934dfc5) {
      this.specialPriceDiff = arg0_m53c6223cb934dfc5;
   }

   private static void writeToStream(RegistryFriendlyByteBuf arg0_m358953791f53e98e, MerchantOffer arg1_m358953791f53e98e) {
      ItemCost.STREAM_CODEC.encode(arg0_m358953791f53e98e, arg1_m358953791f53e98e.getItemCostA());
      ItemStack.STREAM_CODEC.encode(arg0_m358953791f53e98e, arg1_m358953791f53e98e.getResult());
      ItemCost.OPTIONAL_STREAM_CODEC.encode(arg0_m358953791f53e98e, arg1_m358953791f53e98e.getItemCostB());
      arg0_m358953791f53e98e.writeBoolean(arg1_m358953791f53e98e.isOutOfStock());
      arg0_m358953791f53e98e.writeInt(arg1_m358953791f53e98e.getUses());
      arg0_m358953791f53e98e.writeInt(arg1_m358953791f53e98e.getMaxUses());
      arg0_m358953791f53e98e.writeInt(arg1_m358953791f53e98e.getXp());
      arg0_m358953791f53e98e.writeInt(arg1_m358953791f53e98e.getSpecialPriceDiff());
      arg0_m358953791f53e98e.writeFloat(arg1_m358953791f53e98e.getPriceMultiplier());
      arg0_m358953791f53e98e.writeInt(arg1_m358953791f53e98e.getDemand());
   }

   public ItemStack getCostB() {
      return this.costB.map(ItemCost::itemStack).orElse(ItemStack.EMPTY);
   }

   public ItemStack getResult() {
      return this.result;
   }

   public MerchantOffer(
      ItemCost arg0_m7755d1f9b818d8bf,
      Optional<ItemCost> arg1_m7755d1f9b818d8bf,
      ItemStack arg2_m7755d1f9b818d8bf,
      int arg3_m7755d1f9b818d8bf,
      int arg4_m7755d1f9b818d8bf,
      int arg5_m7755d1f9b818d8bf,
      float arg6_m7755d1f9b818d8bf,
      int arg7_m7755d1f9b818d8bf
   ) {
      this(
         arg0_m7755d1f9b818d8bf,
         arg1_m7755d1f9b818d8bf,
         arg2_m7755d1f9b818d8bf,
         arg3_m7755d1f9b818d8bf,
         arg4_m7755d1f9b818d8bf,
         true,
         0,
         arg7_m7755d1f9b818d8bf,
         arg6_m7755d1f9b818d8bf,
         arg5_m7755d1f9b818d8bf
      );
   }

   public void updateDemand() {
      this.demand = this.demand + this.uses - (this.maxUses - this.uses);
   }

   public ItemStack getCostA() {
      return this.baseCostA.itemStack().copyWithCount(this.getModifiedCostCount(this.baseCostA));
   }

   public boolean shouldRewardExp() {
      return this.rewardExp;
   }

   public void increaseUses() {
      this.uses++;
   }

   public boolean isOutOfStock() {
      return this.uses >= this.maxUses;
   }

   public int getMaxUses() {
      return this.maxUses;
   }

   public Optional<ItemCost> getItemCostB() {
      return this.costB;
   }

   public ItemCost getItemCostA() {
      return this.baseCostA;
   }

   public int getDemand() {
      return this.demand;
   }

   public MerchantOffer copy() {
      return new MerchantOffer(this);
   }

   private MerchantOffer(
      ItemCost arg0_mc8225820f0a4aa2e,
      Optional<ItemCost> arg1_mc8225820f0a4aa2e,
      ItemStack arg2_mc8225820f0a4aa2e,
      int arg3_mc8225820f0a4aa2e,
      int arg4_mc8225820f0a4aa2e,
      boolean arg5_mc8225820f0a4aa2e,
      int arg6_mc8225820f0a4aa2e,
      int arg7_mc8225820f0a4aa2e,
      float arg8_mc8225820f0a4aa2e,
      int arg9_mc8225820f0a4aa2e
   ) {
      this.baseCostA = arg0_mc8225820f0a4aa2e;
      this.costB = arg1_mc8225820f0a4aa2e;
      this.result = arg2_mc8225820f0a4aa2e;
      this.uses = arg3_mc8225820f0a4aa2e;
      this.maxUses = arg4_mc8225820f0a4aa2e;
      this.rewardExp = arg5_mc8225820f0a4aa2e;
      this.specialPriceDiff = arg6_mc8225820f0a4aa2e;
      this.demand = arg7_mc8225820f0a4aa2e;
      this.priceMultiplier = arg8_mc8225820f0a4aa2e;
      this.xp = arg9_mc8225820f0a4aa2e;
   }

   public float getPriceMultiplier() {
      return this.priceMultiplier;
   }

   public MerchantOffer(
      ItemCost arg0_md702eff91e7404f7, ItemStack arg1_md702eff91e7404f7, int arg2_md702eff91e7404f7, int arg3_md702eff91e7404f7, float arg4_md702eff91e7404f7
   ) {
      this(arg0_md702eff91e7404f7, Optional.empty(), arg1_md702eff91e7404f7, arg2_md702eff91e7404f7, arg3_md702eff91e7404f7, arg4_md702eff91e7404f7);
   }

   public void resetSpecialPriceDiff() {
      this.specialPriceDiff = 0;
   }

   public int getUses() {
      return this.uses;
   }

   public void setToOutOfStock() {
      this.uses = this.maxUses;
   }

   public int getXp() {
      return this.xp;
   }

   private int getModifiedCostCount(ItemCost arg0_md2715d51eb2bf425) {
      int local2_1_md2715d51eb2bf425 = arg0_md2715d51eb2bf425.count();
      int local3_2_md2715d51eb2bf425 = Math.max(0, Mth.floor(local2_1_md2715d51eb2bf425 * this.demand * this.priceMultiplier));
      return Mth.clamp(local2_1_md2715d51eb2bf425 + local3_2_md2715d51eb2bf425 + this.specialPriceDiff, 1, arg0_md2715d51eb2bf425.itemStack().getMaxStackSize());
   }

   public void addToSpecialPriceDiff(int arg0_m06c7eea51dba1315) {
      this.specialPriceDiff += arg0_m06c7eea51dba1315;
   }

   public ItemStack assemble() {
      return this.result.copy();
   }

   public boolean satisfiedBy(ItemStack arg0_mfde5fcad1e076bc4, ItemStack arg1_mfde5fcad1e076bc4) {
      if (this.baseCostA.test(arg0_mfde5fcad1e076bc4) && arg0_mfde5fcad1e076bc4.getCount() >= this.getModifiedCostCount(this.baseCostA)) {
         return !this.costB.isPresent()
            ? arg1_mfde5fcad1e076bc4.isEmpty()
            : this.costB.get().test(arg1_mfde5fcad1e076bc4) && arg1_mfde5fcad1e076bc4.getCount() >= this.costB.get().count();
      } else {
         return false;
      }
   }

   private MerchantOffer(MerchantOffer arg0_m12e66aae9f3ac2ec) {
      this(
         arg0_m12e66aae9f3ac2ec.baseCostA,
         arg0_m12e66aae9f3ac2ec.costB,
         arg0_m12e66aae9f3ac2ec.result.copy(),
         arg0_m12e66aae9f3ac2ec.uses,
         arg0_m12e66aae9f3ac2ec.maxUses,
         arg0_m12e66aae9f3ac2ec.rewardExp,
         arg0_m12e66aae9f3ac2ec.specialPriceDiff,
         arg0_m12e66aae9f3ac2ec.demand,
         arg0_m12e66aae9f3ac2ec.priceMultiplier,
         arg0_m12e66aae9f3ac2ec.xp
      );
   }

   public boolean needsRestock() {
      return this.uses > 0;
   }

   public MerchantOffer(
      ItemCost arg0_m0060ca1e4f04b724,
      Optional<ItemCost> arg1_m0060ca1e4f04b724,
      ItemStack arg2_m0060ca1e4f04b724,
      int arg3_m0060ca1e4f04b724,
      int arg4_m0060ca1e4f04b724,
      float arg5_m0060ca1e4f04b724
   ) {
      this(arg0_m0060ca1e4f04b724, arg1_m0060ca1e4f04b724, arg2_m0060ca1e4f04b724, 0, arg3_m0060ca1e4f04b724, arg4_m0060ca1e4f04b724, arg5_m0060ca1e4f04b724);
   }

   public MerchantOffer(
      ItemCost arg0_maab3efbf03895610,
      Optional<ItemCost> arg1_maab3efbf03895610,
      ItemStack arg2_maab3efbf03895610,
      int arg3_maab3efbf03895610,
      int arg4_maab3efbf03895610,
      int arg5_maab3efbf03895610,
      float arg6_maab3efbf03895610
   ) {
      this(
         arg0_maab3efbf03895610,
         arg1_maab3efbf03895610,
         arg2_maab3efbf03895610,
         arg3_maab3efbf03895610,
         arg4_maab3efbf03895610,
         arg5_maab3efbf03895610,
         arg6_maab3efbf03895610,
         0
      );
   }

   public int getSpecialPriceDiff() {
      return this.specialPriceDiff;
   }

   public ItemStack getBaseCostA() {
      return this.baseCostA.itemStack();
   }
}
