package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public record EnchantmentPredicate(Optional<HolderSet<Enchantment>> enchantments, MinMaxBounds.Ints level) {
   public static final Codec<EnchantmentPredicate> CODEC = RecordCodecBuilder.create(
      arg0_m0d795b1e70be00f9 -> arg0_m0d795b1e70be00f9.group(
            RegistryCodecs.homogeneousList(Registries.ENCHANTMENT).optionalFieldOf("enchantments").forGetter(EnchantmentPredicate::enchantments),
            MinMaxBounds.Ints.CODEC.optionalFieldOf("levels", MinMaxBounds.Ints.ANY).forGetter(EnchantmentPredicate::level)
         )
         .apply(arg0_m0d795b1e70be00f9, EnchantmentPredicate::new)
   );

   public boolean containedIn(ItemEnchantments arg0_m30ffe05632033a2c) {
      if (this.enchantments.isPresent()) {
         for (Holder<Enchantment> local3_2_m30ffe05632033a2c : this.enchantments.get()) {
            if (this.matchesEnchantment(arg0_m30ffe05632033a2c, local3_2_m30ffe05632033a2c)) {
               return true;
            }
         }

         return false;
      } else if (this.level != MinMaxBounds.Ints.ANY) {
         for (Entry<Holder<Enchantment>> local3_7_m30ffe05632033a2c : arg0_m30ffe05632033a2c.entrySet()) {
            if (this.level.matches(local3_7_m30ffe05632033a2c.getIntValue())) {
               return true;
            }
         }

         return false;
      } else {
         return !arg0_m30ffe05632033a2c.isEmpty();
      }
   }

   public EnchantmentPredicate(Holder<Enchantment> arg0_mba5c798f57f086f9, MinMaxBounds.Ints arg1_mba5c798f57f086f9) {
      this(Optional.of(HolderSet.direct(arg0_mba5c798f57f086f9)), arg1_mba5c798f57f086f9);
   }

   public EnchantmentPredicate(HolderSet<Enchantment> arg0_meac64010b70f1874, MinMaxBounds.Ints arg1_meac64010b70f1874) {
      this(Optional.of(arg0_meac64010b70f1874), arg1_meac64010b70f1874);
   }

   private boolean matchesEnchantment(ItemEnchantments arg0_md9662ca66c80d7eb, Holder<Enchantment> arg1_md9662ca66c80d7eb) {
      int local3_1_md9662ca66c80d7eb = arg0_md9662ca66c80d7eb.getLevel(arg1_md9662ca66c80d7eb);
      if (local3_1_md9662ca66c80d7eb == 0) {
         return false;
      } else {
         return this.level == MinMaxBounds.Ints.ANY ? true : this.level.matches(local3_1_md9662ca66c80d7eb);
      }
   }
}
