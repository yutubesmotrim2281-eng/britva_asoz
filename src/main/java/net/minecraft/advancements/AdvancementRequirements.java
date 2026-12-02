package net.minecraft.advancements;

import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.network.FriendlyByteBuf;

public record AdvancementRequirements(List<List<String>> requirements) {
   public static final Codec<AdvancementRequirements> CODEC = Codec.STRING
      .listOf()
      .listOf()
      .xmap(AdvancementRequirements::new, AdvancementRequirements::requirements);
   public static final AdvancementRequirements EMPTY = new AdvancementRequirements(List.of());

   public static AdvancementRequirements anyOf(Collection<String> arg0_m0cb3452c00c63834) {
      return new AdvancementRequirements(List.of(List.copyOf(arg0_m0cb3452c00c63834)));
   }

   @Override
   public String toString() {
      return this.requirements.toString();
   }

   public static AdvancementRequirements allOf(Collection<String> arg0_m5deff44cecb3d389) {
      return new AdvancementRequirements(arg0_m5deff44cecb3d389.stream().map(List::of).toList());
   }

   public DataResult<AdvancementRequirements> validate(Set<String> arg0_m2f2742a124111922) {
      Set<String> local2_1_m2f2742a124111922 = new ObjectOpenHashSet<>();

      for (List<String> local4_3_m2f2742a124111922 : this.requirements) {
         if (local4_3_m2f2742a124111922.isEmpty() && arg0_m2f2742a124111922.isEmpty()) {
            return DataResult.error(() -> "Requirement entry cannot be empty");
         }

         local2_1_m2f2742a124111922.addAll(local4_3_m2f2742a124111922);
      }

      if (!arg0_m2f2742a124111922.equals(local2_1_m2f2742a124111922)) {
         Set<String> local3_7_m2f2742a124111922 = Sets.difference(arg0_m2f2742a124111922, local2_1_m2f2742a124111922);
         Set<String> local4_8_m2f2742a124111922 = Sets.difference(local2_1_m2f2742a124111922, arg0_m2f2742a124111922);
         return DataResult.error(
            () -> "Advancement completion requirements did not exactly match specified criteria. Missing: "
               + local3_7_m2f2742a124111922
               + ". Unknown: "
               + local4_8_m2f2742a124111922
         );
      } else {
         return DataResult.success(this);
      }
   }

   public int count(Predicate<String> arg0_m02a3f8e16cd532e0) {
      int local2_1_m02a3f8e16cd532e0 = 0;

      for (List<String> local4_3_m02a3f8e16cd532e0 : this.requirements) {
         if (anyMatch(local4_3_m02a3f8e16cd532e0, arg0_m02a3f8e16cd532e0)) {
            local2_1_m02a3f8e16cd532e0++;
         }
      }

      return local2_1_m02a3f8e16cd532e0;
   }

   public boolean test(Predicate<String> arg0_m5525ca442a2eae09) {
      if (this.requirements.isEmpty()) {
         return false;
      }

      for (List<String> local3_3_m5525ca442a2eae09 : this.requirements) {
         if (!anyMatch(local3_3_m5525ca442a2eae09, arg0_m5525ca442a2eae09)) {
            return false;
         }
      }

      return true;
   }

   public Set<String> names() {
      Set<String> local1_1_m58b29da59bbaefb4 = new ObjectOpenHashSet<>();

      for (List<String> local3_3_m58b29da59bbaefb4 : this.requirements) {
         local1_1_m58b29da59bbaefb4.addAll(local3_3_m58b29da59bbaefb4);
      }

      return local1_1_m58b29da59bbaefb4;
   }

   public AdvancementRequirements(FriendlyByteBuf arg0_m039293d8c47dc930) {
      this(arg0_m039293d8c47dc930.readList(arg0_m044ede7444a2f2fa -> arg0_m044ede7444a2f2fa.readList(FriendlyByteBuf::readUtf)));
   }

   public boolean isEmpty() {
      return this.requirements.isEmpty();
   }

   private static boolean anyMatch(List<String> arg0_m3464197221dba6e2, Predicate<String> arg1_m3464197221dba6e2) {
      for (String local3_2_m3464197221dba6e2 : arg0_m3464197221dba6e2) {
         if (arg1_m3464197221dba6e2.test(local3_2_m3464197221dba6e2)) {
            return true;
         }
      }

      return false;
   }

   public void write(FriendlyByteBuf arg0_m4a6815c84d714c46) {
      arg0_m4a6815c84d714c46.writeCollection(
         this.requirements,
         (arg0_m086c495b27eae0ae, arg1_m086c495b27eae0ae) -> arg0_m086c495b27eae0ae.writeCollection(arg1_m086c495b27eae0ae, FriendlyByteBuf::writeUtf)
      );
   }

   public int size() {
      return this.requirements.size();
   }

   public interface Strategy {
      AdvancementRequirements.Strategy AND = AdvancementRequirements::allOf;
      AdvancementRequirements.Strategy OR = AdvancementRequirements::anyOf;

      AdvancementRequirements create(Collection<String> var1);
   }
}
