package net.minecraft.world.item.trading;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public class MerchantOffers extends ArrayList<MerchantOffer> {
   public static final Codec<MerchantOffers> CODEC = MerchantOffer.CODEC
      .listOf()
      .optionalFieldOf("Recipes", List.of())
      .xmap(MerchantOffers::new, Function.identity())
      .codec();
   public static final StreamCodec<RegistryFriendlyByteBuf, MerchantOffers> STREAM_CODEC = MerchantOffer.STREAM_CODEC
      .apply(ByteBufCodecs.collection(MerchantOffers::new));

   public MerchantOffers() {
   }

   private MerchantOffers(int arg0_m05b53b6296f58412) {
      super(arg0_m05b53b6296f58412);
   }

   public MerchantOffers copy() {
      MerchantOffers local1_1_m2fefe62d9dcc0c83 = new MerchantOffers(this.size());

      for (MerchantOffer local3_3_m2fefe62d9dcc0c83 : this) {
         local1_1_m2fefe62d9dcc0c83.add(local3_3_m2fefe62d9dcc0c83.copy());
      }

      return local1_1_m2fefe62d9dcc0c83;
   }

   @Nullable
   public MerchantOffer getRecipeFor(ItemStack arg0_md082b53ed637a775, ItemStack arg1_md082b53ed637a775, int arg2_md082b53ed637a775) {
      if (arg2_md082b53ed637a775 > 0 && arg2_md082b53ed637a775 < this.size()) {
         MerchantOffer local4_1_md082b53ed637a775 = this.get(arg2_md082b53ed637a775);
         return local4_1_md082b53ed637a775.satisfiedBy(arg0_md082b53ed637a775, arg1_md082b53ed637a775) ? local4_1_md082b53ed637a775 : null;
      }

      for (int local4_5_md082b53ed637a775 = 0; local4_5_md082b53ed637a775 < this.size(); local4_5_md082b53ed637a775++) {
         MerchantOffer local5_6_md082b53ed637a775 = this.get(local4_5_md082b53ed637a775);
         if (local5_6_md082b53ed637a775.satisfiedBy(arg0_md082b53ed637a775, arg1_md082b53ed637a775)) {
            return local5_6_md082b53ed637a775;
         }
      }

      return null;
   }

   private MerchantOffers(Collection<MerchantOffer> arg0_m6b0ffa1ddc99459b) {
      super(arg0_m6b0ffa1ddc99459b);
   }
}
