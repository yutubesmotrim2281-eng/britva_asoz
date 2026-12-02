package net.minecraft.world.item.enchantment;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.providers.EnchantmentProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableObject;

public class EnchantmentHelper {
   public static void stopLocationBasedEffects(ItemStack arg0_m3252c086b99dd587, LivingEntity arg1_m3252c086b99dd587, EquipmentSlot arg2_m3252c086b99dd587) {
      runIterationOnItem(
         arg0_m3252c086b99dd587,
         arg2_m3252c086b99dd587,
         arg1_m3252c086b99dd587,
         (arg1_m5e0aab29a9ecb679, arg2_m5e0aab29a9ecb679, arg3_m5e0aab29a9ecb679) -> arg1_m5e0aab29a9ecb679.value()
            .stopLocationBasedEffects(arg2_m5e0aab29a9ecb679, arg3_m5e0aab29a9ecb679, arg1_m3252c086b99dd587)
      );
   }

   public static void enchantItemFromProvider(
      ItemStack arg0_m5d7843bce90f23c0,
      RegistryAccess arg1_m5d7843bce90f23c0,
      ResourceKey<EnchantmentProvider> arg2_m5d7843bce90f23c0,
      DifficultyInstance arg3_m5d7843bce90f23c0,
      RandomSource arg4_m5d7843bce90f23c0
   ) {
      EnchantmentProvider local5_1_m5d7843bce90f23c0 = arg1_m5d7843bce90f23c0.lookupOrThrow(Registries.ENCHANTMENT_PROVIDER).getValue(arg2_m5d7843bce90f23c0);
      if (local5_1_m5d7843bce90f23c0 != null) {
         updateEnchantments(
            arg0_m5d7843bce90f23c0,
            arg4_m573b750d2c7f8340 -> local5_1_m5d7843bce90f23c0.enchant(
               arg0_m5d7843bce90f23c0, arg4_m573b750d2c7f8340, arg4_m5d7843bce90f23c0, arg3_m5d7843bce90f23c0
            )
         );
      }
   }

   public static void onProjectileSpawned(
      ServerLevel arg0_m062f43aa716abd1a, ItemStack arg1_m062f43aa716abd1a, Projectile arg2_m062f43aa716abd1a, Consumer<Item> arg3_m062f43aa716abd1a
   ) {
      LivingEntity local4_4_m062f43aa716abd1a = arg2_m062f43aa716abd1a.getOwner() instanceof LivingEntity local5_1_m062f43aa716abd1a
         ? local5_1_m062f43aa716abd1a
         : null;
      EnchantedItemInUse local5_5_m062f43aa716abd1a = new EnchantedItemInUse(arg1_m062f43aa716abd1a, null, local4_4_m062f43aa716abd1a, arg3_m062f43aa716abd1a);
      runIterationOnItem(
         arg1_m062f43aa716abd1a,
         (arg3_m721cda37c61dbc7a, arg4_m721cda37c61dbc7a) -> arg3_m721cda37c61dbc7a.value()
            .onProjectileSpawned(arg0_m062f43aa716abd1a, arg4_m721cda37c61dbc7a, local5_5_m062f43aa716abd1a, arg2_m062f43aa716abd1a)
      );
   }

   public static void setEnchantments(ItemStack arg0_m9801dcc988c621a2, ItemEnchantments arg1_m9801dcc988c621a2) {
      arg0_m9801dcc988c621a2.set(getComponentType(arg0_m9801dcc988c621a2), arg1_m9801dcc988c621a2);
   }

   public static void stopLocationBasedEffects(LivingEntity arg0_m3fbdb09720a30e25) {
      runIterationOnEquipment(
         arg0_m3fbdb09720a30e25,
         (arg1_me5ca237999254a57, arg2_me5ca237999254a57, arg3_me5ca237999254a57) -> arg1_me5ca237999254a57.value()
            .stopLocationBasedEffects(arg2_me5ca237999254a57, arg3_me5ca237999254a57, arg0_m3fbdb09720a30e25)
      );
   }

   public static float getFishingTimeReduction(ServerLevel arg0_ma43130217ce71258, ItemStack arg1_ma43130217ce71258, Entity arg2_ma43130217ce71258) {
      MutableFloat local3_1_ma43130217ce71258 = new MutableFloat(0.0F);
      runIterationOnItem(
         arg1_ma43130217ce71258,
         (arg4_m3e63b40ce3e9d422, arg5_m3e63b40ce3e9d422) -> arg4_m3e63b40ce3e9d422.value()
            .modifyFishingTimeReduction(
               arg0_ma43130217ce71258, arg5_m3e63b40ce3e9d422, arg1_ma43130217ce71258, arg2_ma43130217ce71258, local3_1_ma43130217ce71258
            )
      );
      return Math.max(0.0F, local3_1_ma43130217ce71258.floatValue());
   }

   public static boolean isImmuneToDamage(ServerLevel arg0_ma0ec90bb162b1366, LivingEntity arg1_ma0ec90bb162b1366, DamageSource arg2_ma0ec90bb162b1366) {
      MutableBoolean local3_1_ma0ec90bb162b1366 = new MutableBoolean();
      runIterationOnEquipment(
         arg1_ma0ec90bb162b1366,
         (arg4_m5d06a2d49cb29549, arg5_m5d06a2d49cb29549, arg6_m5d06a2d49cb29549) -> local3_1_ma0ec90bb162b1366.setValue(
            local3_1_ma0ec90bb162b1366.isTrue()
               || arg4_m5d06a2d49cb29549.value()
                  .isImmuneToDamage(arg0_ma0ec90bb162b1366, arg5_m5d06a2d49cb29549, arg1_ma0ec90bb162b1366, arg2_ma0ec90bb162b1366)
         )
      );
      return local3_1_ma0ec90bb162b1366.isTrue();
   }

   public static void filterCompatibleEnchantments(List<EnchantmentInstance> arg0_m4a24e0d5eb47bbba, EnchantmentInstance arg1_m4a24e0d5eb47bbba) {
      arg0_m4a24e0d5eb47bbba.removeIf(
         arg1_m025968ac9e20eaaf -> !Enchantment.areCompatible(arg1_m4a24e0d5eb47bbba.enchantment, arg1_m025968ac9e20eaaf.enchantment)
      );
   }

   public static List<EnchantmentInstance> selectEnchantment(
      RandomSource arg0_m786d644c12f48210, ItemStack arg1_m786d644c12f48210, int arg2_m786d644c12f48210, Stream<Holder<Enchantment>> arg3_m786d644c12f48210
   ) {
      List<EnchantmentInstance> local4_1_m786d644c12f48210 = Lists.newArrayList();
      Enchantable local5_2_m786d644c12f48210 = arg1_m786d644c12f48210.get(DataComponents.ENCHANTABLE);
      if (local5_2_m786d644c12f48210 == null) {
         return local4_1_m786d644c12f48210;
      }

      arg2_m786d644c12f48210 += 1
         + arg0_m786d644c12f48210.nextInt(local5_2_m786d644c12f48210.value() / 4 + 1)
         + arg0_m786d644c12f48210.nextInt(local5_2_m786d644c12f48210.value() / 4 + 1);
      float local6_4_m786d644c12f48210 = (arg0_m786d644c12f48210.nextFloat() + arg0_m786d644c12f48210.nextFloat() - 1.0F) * 0.15F;
      arg2_m786d644c12f48210 = Mth.clamp(Math.round(arg2_m786d644c12f48210 + arg2_m786d644c12f48210 * local6_4_m786d644c12f48210), 1, Integer.MAX_VALUE);
      List<EnchantmentInstance> local7_5_m786d644c12f48210 = getAvailableEnchantmentResults(
         arg2_m786d644c12f48210, arg1_m786d644c12f48210, arg3_m786d644c12f48210
      );
      if (!local7_5_m786d644c12f48210.isEmpty()) {
         WeightedRandom.getRandomItem(arg0_m786d644c12f48210, local7_5_m786d644c12f48210).ifPresent(local4_1_m786d644c12f48210::add);

         while (arg0_m786d644c12f48210.nextInt(50) <= arg2_m786d644c12f48210) {
            if (!local4_1_m786d644c12f48210.isEmpty()) {
               filterCompatibleEnchantments(local7_5_m786d644c12f48210, Util.lastOf(local4_1_m786d644c12f48210));
            }

            if (local7_5_m786d644c12f48210.isEmpty()) {
               break;
            }

            WeightedRandom.getRandomItem(arg0_m786d644c12f48210, local7_5_m786d644c12f48210).ifPresent(local4_1_m786d644c12f48210::add);
            arg2_m786d644c12f48210 /= 2;
         }
      }

      return local4_1_m786d644c12f48210;
   }

   public static int processMobExperience(
      ServerLevel arg0_m1521ffa1c68bf020, @Nullable Entity arg1_m1521ffa1c68bf020, Entity arg2_m1521ffa1c68bf020, int arg3_m1521ffa1c68bf020
   ) {
      if (arg1_m1521ffa1c68bf020 instanceof LivingEntity local4_1_m1521ffa1c68bf020) {
         MutableFloat local5_2_m1521ffa1c68bf020 = new MutableFloat(arg3_m1521ffa1c68bf020);
         runIterationOnEquipment(
            local4_1_m1521ffa1c68bf020,
            (arg3_ma0e389cc76d2a669, arg4_ma0e389cc76d2a669, arg5_ma0e389cc76d2a669) -> arg3_ma0e389cc76d2a669.value()
               .modifyMobExperience(
                  arg0_m1521ffa1c68bf020, arg4_ma0e389cc76d2a669, arg5_ma0e389cc76d2a669.itemStack(), arg2_m1521ffa1c68bf020, local5_2_m1521ffa1c68bf020
               )
         );
         return local5_2_m1521ffa1c68bf020.intValue();
      } else {
         return arg3_m1521ffa1c68bf020;
      }
   }

   public static float processProjectileSpread(
      ServerLevel arg0_m4c70293fdeb70d97, ItemStack arg1_m4c70293fdeb70d97, Entity arg2_m4c70293fdeb70d97, float arg3_m4c70293fdeb70d97
   ) {
      MutableFloat local4_1_m4c70293fdeb70d97 = new MutableFloat(arg3_m4c70293fdeb70d97);
      runIterationOnItem(
         arg1_m4c70293fdeb70d97,
         (arg4_m481deb03b9b91e0a, arg5_m481deb03b9b91e0a) -> arg4_m481deb03b9b91e0a.value()
            .modifyProjectileSpread(arg0_m4c70293fdeb70d97, arg5_m481deb03b9b91e0a, arg1_m4c70293fdeb70d97, arg2_m4c70293fdeb70d97, local4_1_m4c70293fdeb70d97)
      );
      return Math.max(0.0F, local4_1_m4c70293fdeb70d97.floatValue());
   }

   public static List<EnchantmentInstance> getAvailableEnchantmentResults(
      int arg0_m24e7b6acb152f19c, ItemStack arg1_m24e7b6acb152f19c, Stream<Holder<Enchantment>> arg2_m24e7b6acb152f19c
   ) {
      List<EnchantmentInstance> local3_1_m24e7b6acb152f19c = Lists.newArrayList();
      boolean local4_2_m24e7b6acb152f19c = arg1_m24e7b6acb152f19c.is(Items.BOOK);
      arg2_m24e7b6acb152f19c.filter(
            arg2_m5caf913f394b8cf9 -> arg2_m5caf913f394b8cf9.value().isPrimaryItem(arg1_m24e7b6acb152f19c) || local4_2_m24e7b6acb152f19c
         )
         .forEach(
            arg2_m13e18f05ea996f6b -> {
               Enchantment local3_1_m13e18f05ea996f6b = arg2_m13e18f05ea996f6b.value();

               for (int local4_2_m13e18f05ea996f6b = local3_1_m13e18f05ea996f6b.getMaxLevel();
                  local4_2_m13e18f05ea996f6b >= local3_1_m13e18f05ea996f6b.getMinLevel();
                  local4_2_m13e18f05ea996f6b--
               ) {
                  if (arg0_m24e7b6acb152f19c >= local3_1_m13e18f05ea996f6b.getMinCost(local4_2_m13e18f05ea996f6b)
                     && arg0_m24e7b6acb152f19c <= local3_1_m13e18f05ea996f6b.getMaxCost(local4_2_m13e18f05ea996f6b)) {
                     local3_1_m24e7b6acb152f19c.add(new EnchantmentInstance((Holder<Enchantment>)arg2_m13e18f05ea996f6b, local4_2_m13e18f05ea996f6b));
                     break;
                  }
               }
            }
         );
      return local3_1_m24e7b6acb152f19c;
   }

   public static int modifyDurabilityToRepairFromXp(ServerLevel arg0_me44051dc2d6e6dab, ItemStack arg1_me44051dc2d6e6dab, int arg2_me44051dc2d6e6dab) {
      MutableFloat local3_1_me44051dc2d6e6dab = new MutableFloat(arg2_me44051dc2d6e6dab);
      runIterationOnItem(
         arg1_me44051dc2d6e6dab,
         (arg3_mc37e32267d1831c3, arg4_mc37e32267d1831c3) -> arg3_mc37e32267d1831c3.value()
            .modifyDurabilityToRepairFromXp(arg0_me44051dc2d6e6dab, arg4_mc37e32267d1831c3, arg1_me44051dc2d6e6dab, local3_1_me44051dc2d6e6dab)
      );
      return Math.max(0, local3_1_me44051dc2d6e6dab.intValue());
   }

   @Nullable
   public static <T> Pair<T, Integer> getHighestLevel(ItemStack arg0_m32164d7c35703113, DataComponentType<T> arg1_m32164d7c35703113) {
      MutableObject<Pair<T, Integer>> local2_1_m32164d7c35703113 = new MutableObject<>();
      runIterationOnItem(arg0_m32164d7c35703113, (arg2_m8430b292f021acc8, arg3_m8430b292f021acc8) -> {
         if (local2_1_m32164d7c35703113.getValue() == null || local2_1_m32164d7c35703113.getValue().getSecond() < arg3_m8430b292f021acc8) {
            T local4_2_m8430b292f021acc8 = arg2_m8430b292f021acc8.value().effects().get(arg1_m32164d7c35703113);
            if (local4_2_m8430b292f021acc8 != null) {
               local2_1_m32164d7c35703113.setValue(Pair.of(local4_2_m8430b292f021acc8, arg3_m8430b292f021acc8));
            }
         }
      });
      return local2_1_m32164d7c35703113.getValue();
   }

   public static float getTridentSpinAttackStrength(ItemStack arg0_mcb0a4b1c5296a341, LivingEntity arg1_mcb0a4b1c5296a341) {
      MutableFloat local2_1_mcb0a4b1c5296a341 = new MutableFloat(0.0F);
      runIterationOnItem(
         arg0_mcb0a4b1c5296a341,
         (arg2_m2533697c9378c1bf, arg3_m2533697c9378c1bf) -> arg2_m2533697c9378c1bf.value()
            .modifyTridentSpinAttackStrength(arg1_mcb0a4b1c5296a341.getRandom(), arg3_m2533697c9378c1bf, local2_1_mcb0a4b1c5296a341)
      );
      return local2_1_mcb0a4b1c5296a341.floatValue();
   }

   private static void runIterationOnItem(ItemStack arg0_ma1acb6c7b953126c, EnchantmentHelper.EnchantmentVisitor arg1_ma1acb6c7b953126c) {
      ItemEnchantments local2_1_ma1acb6c7b953126c = arg0_ma1acb6c7b953126c.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);

      for (Entry<Holder<Enchantment>> local4_3_ma1acb6c7b953126c : local2_1_ma1acb6c7b953126c.entrySet()) {
         arg1_ma1acb6c7b953126c.accept(local4_3_ma1acb6c7b953126c.getKey(), local4_3_ma1acb6c7b953126c.getIntValue());
      }
   }

   public static float modifyArmorEffectiveness(
      ServerLevel arg0_m8657b7c583b9d06b,
      ItemStack arg1_m8657b7c583b9d06b,
      Entity arg2_m8657b7c583b9d06b,
      DamageSource arg3_m8657b7c583b9d06b,
      float arg4_m8657b7c583b9d06b
   ) {
      MutableFloat local5_1_m8657b7c583b9d06b = new MutableFloat(arg4_m8657b7c583b9d06b);
      runIterationOnItem(
         arg1_m8657b7c583b9d06b,
         (arg5_mba863e859726fa47, arg6_mba863e859726fa47) -> arg5_mba863e859726fa47.value()
            .modifyArmorEffectivness(
               arg0_m8657b7c583b9d06b,
               arg6_mba863e859726fa47,
               arg1_m8657b7c583b9d06b,
               arg2_m8657b7c583b9d06b,
               arg3_m8657b7c583b9d06b,
               local5_1_m8657b7c583b9d06b
            )
      );
      return local5_1_m8657b7c583b9d06b.floatValue();
   }

   public static void doPostAttackEffectsWithItemSourceOnBreak(
      ServerLevel arg0_m9ea96fe953f26b59,
      Entity arg1_m9ea96fe953f26b59,
      DamageSource arg2_m9ea96fe953f26b59,
      @Nullable ItemStack arg3_m9ea96fe953f26b59,
      @Nullable Consumer<Item> arg4_m9ea96fe953f26b59
   ) {
      if (arg1_m9ea96fe953f26b59 instanceof LivingEntity local5_1_m9ea96fe953f26b59) {
         runIterationOnEquipment(
            local5_1_m9ea96fe953f26b59,
            (arg3_m45be2f36e9b3dbde, arg4_m45be2f36e9b3dbde, arg5_m45be2f36e9b3dbde) -> arg3_m45be2f36e9b3dbde.value()
               .doPostAttack(
                  arg0_m9ea96fe953f26b59,
                  arg4_m45be2f36e9b3dbde,
                  arg5_m45be2f36e9b3dbde,
                  EnchantmentTarget.VICTIM,
                  arg1_m9ea96fe953f26b59,
                  arg2_m9ea96fe953f26b59
               )
         );
      }

      if (arg3_m9ea96fe953f26b59 != null) {
         if (arg2_m9ea96fe953f26b59.getEntity() instanceof LivingEntity local5_3_m9ea96fe953f26b59) {
            runIterationOnItem(
               arg3_m9ea96fe953f26b59,
               EquipmentSlot.MAINHAND,
               local5_3_m9ea96fe953f26b59,
               (arg3_m64346148774d31c0, arg4_m64346148774d31c0, arg5_m64346148774d31c0) -> arg3_m64346148774d31c0.value()
                  .doPostAttack(
                     arg0_m9ea96fe953f26b59,
                     arg4_m64346148774d31c0,
                     arg5_m64346148774d31c0,
                     EnchantmentTarget.ATTACKER,
                     arg1_m9ea96fe953f26b59,
                     arg2_m9ea96fe953f26b59
                  )
            );
         } else if (arg4_m9ea96fe953f26b59 != null) {
            EnchantedItemInUse local6_5_m9ea96fe953f26b59 = new EnchantedItemInUse(arg3_m9ea96fe953f26b59, null, null, arg4_m9ea96fe953f26b59);
            runIterationOnItem(
               arg3_m9ea96fe953f26b59,
               (arg4_mc984f11c4ef681f0, arg5_mc984f11c4ef681f0) -> arg4_mc984f11c4ef681f0.value()
                  .doPostAttack(
                     arg0_m9ea96fe953f26b59,
                     arg5_mc984f11c4ef681f0,
                     local6_5_m9ea96fe953f26b59,
                     EnchantmentTarget.ATTACKER,
                     arg1_m9ea96fe953f26b59,
                     arg2_m9ea96fe953f26b59
                  )
            );
         }
      }
   }

   public static int getPiercingCount(ServerLevel arg0_md0420c8b98b08e79, ItemStack arg1_md0420c8b98b08e79, ItemStack arg2_md0420c8b98b08e79) {
      MutableFloat local3_1_md0420c8b98b08e79 = new MutableFloat(0.0F);
      runIterationOnItem(
         arg1_md0420c8b98b08e79,
         (arg3_me827f73994636431, arg4_me827f73994636431) -> arg3_me827f73994636431.value()
            .modifyPiercingCount(arg0_md0420c8b98b08e79, arg4_me827f73994636431, arg2_md0420c8b98b08e79, local3_1_md0420c8b98b08e79)
      );
      return Math.max(0, local3_1_md0420c8b98b08e79.intValue());
   }

   public static int getTridentReturnToOwnerAcceleration(ServerLevel arg0_m7beb7ba6cd1b29f4, ItemStack arg1_m7beb7ba6cd1b29f4, Entity arg2_m7beb7ba6cd1b29f4) {
      MutableFloat local3_1_m7beb7ba6cd1b29f4 = new MutableFloat(0.0F);
      runIterationOnItem(
         arg1_m7beb7ba6cd1b29f4,
         (arg4_m7d27943fc075c701, arg5_m7d27943fc075c701) -> arg4_m7d27943fc075c701.value()
            .modifyTridentReturnToOwnerAcceleration(
               arg0_m7beb7ba6cd1b29f4, arg5_m7d27943fc075c701, arg1_m7beb7ba6cd1b29f4, arg2_m7beb7ba6cd1b29f4, local3_1_m7beb7ba6cd1b29f4
            )
      );
      return Math.max(0, local3_1_m7beb7ba6cd1b29f4.intValue());
   }

   private static void runIterationOnItem(
      ItemStack arg0_m25b9e55f23fdd84e,
      EquipmentSlot arg1_m25b9e55f23fdd84e,
      LivingEntity arg2_m25b9e55f23fdd84e,
      EnchantmentHelper.EnchantmentInSlotVisitor arg3_m25b9e55f23fdd84e
   ) {
      if (!arg0_m25b9e55f23fdd84e.isEmpty()) {
         ItemEnchantments local4_1_m25b9e55f23fdd84e = arg0_m25b9e55f23fdd84e.get(DataComponents.ENCHANTMENTS);
         if (local4_1_m25b9e55f23fdd84e != null && !local4_1_m25b9e55f23fdd84e.isEmpty()) {
            EnchantedItemInUse local5_2_m25b9e55f23fdd84e = new EnchantedItemInUse(arg0_m25b9e55f23fdd84e, arg1_m25b9e55f23fdd84e, arg2_m25b9e55f23fdd84e);

            for (Entry<Holder<Enchantment>> local7_4_m25b9e55f23fdd84e : local4_1_m25b9e55f23fdd84e.entrySet()) {
               Holder<Enchantment> local8_5_m25b9e55f23fdd84e = local7_4_m25b9e55f23fdd84e.getKey();
               if (local8_5_m25b9e55f23fdd84e.value().matchingSlot(arg1_m25b9e55f23fdd84e)) {
                  arg3_m25b9e55f23fdd84e.accept(local8_5_m25b9e55f23fdd84e, local7_4_m25b9e55f23fdd84e.getIntValue(), local5_2_m25b9e55f23fdd84e);
               }
            }
         }
      }
   }

   public static float modifyFallBasedDamage(
      ServerLevel arg0_m997976e20792391b,
      ItemStack arg1_m997976e20792391b,
      Entity arg2_m997976e20792391b,
      DamageSource arg3_m997976e20792391b,
      float arg4_m997976e20792391b
   ) {
      MutableFloat local5_1_m997976e20792391b = new MutableFloat(arg4_m997976e20792391b);
      runIterationOnItem(
         arg1_m997976e20792391b,
         (arg5_m8be875db52d6245d, arg6_m8be875db52d6245d) -> arg5_m8be875db52d6245d.value()
            .modifyFallBasedDamage(
               arg0_m997976e20792391b,
               arg6_m8be875db52d6245d,
               arg1_m997976e20792391b,
               arg2_m997976e20792391b,
               arg3_m997976e20792391b,
               local5_1_m997976e20792391b
            )
      );
      return local5_1_m997976e20792391b.floatValue();
   }

   public static void forEachModifier(
      ItemStack arg0_m492f1da3ee9d2ad0, EquipmentSlot arg1_m492f1da3ee9d2ad0, BiConsumer<Holder<Attribute>, AttributeModifier> arg2_m492f1da3ee9d2ad0
   ) {
      runIterationOnItem(
         arg0_m492f1da3ee9d2ad0,
         (arg2_m9e781583e77857e5, arg3_m9e781583e77857e5) -> arg2_m9e781583e77857e5.value()
            .getEffects(EnchantmentEffectComponents.ATTRIBUTES)
            .forEach(
               arg4_m4355ac671c3ca54d -> {
                  if (((Enchantment)arg2_m9e781583e77857e5.value()).matchingSlot(arg1_m492f1da3ee9d2ad0)) {
                     arg2_m492f1da3ee9d2ad0.accept(
                        arg4_m4355ac671c3ca54d.attribute(), arg4_m4355ac671c3ca54d.getModifier(arg3_m9e781583e77857e5, arg1_m492f1da3ee9d2ad0)
                     );
                  }
               }
            )
      );
   }

   public static int getEnchantmentCost(
      RandomSource arg0_m1b0e02443a7e90f9, int arg1_m1b0e02443a7e90f9, int arg2_m1b0e02443a7e90f9, ItemStack arg3_m1b0e02443a7e90f9
   ) {
      Enchantable local4_1_m1b0e02443a7e90f9 = arg3_m1b0e02443a7e90f9.get(DataComponents.ENCHANTABLE);
      if (local4_1_m1b0e02443a7e90f9 == null) {
         return 0;
      }

      if (arg2_m1b0e02443a7e90f9 > 15) {
         arg2_m1b0e02443a7e90f9 = 15;
      }

      int local5_4_m1b0e02443a7e90f9 = arg0_m1b0e02443a7e90f9.nextInt(8)
         + 1
         + (arg2_m1b0e02443a7e90f9 >> 1)
         + arg0_m1b0e02443a7e90f9.nextInt(arg2_m1b0e02443a7e90f9 + 1);
      if (arg1_m1b0e02443a7e90f9 == 0) {
         return Math.max(local5_4_m1b0e02443a7e90f9 / 3, 1);
      } else {
         return arg1_m1b0e02443a7e90f9 == 1 ? local5_4_m1b0e02443a7e90f9 * 2 / 3 + 1 : Math.max(local5_4_m1b0e02443a7e90f9, arg2_m1b0e02443a7e90f9 * 2);
      }
   }

   public static void doPostAttackEffectsWithItemSource(
      ServerLevel arg0_mcf0398f4521376c8, Entity arg1_mcf0398f4521376c8, DamageSource arg2_mcf0398f4521376c8, @Nullable ItemStack arg3_mcf0398f4521376c8
   ) {
      doPostAttackEffectsWithItemSourceOnBreak(arg0_mcf0398f4521376c8, arg1_mcf0398f4521376c8, arg2_mcf0398f4521376c8, arg3_mcf0398f4521376c8, null);
   }

   public static ItemEnchantments getEnchantmentsForCrafting(ItemStack arg0_m00b216d8c146b269) {
      return arg0_m00b216d8c146b269.getOrDefault(getComponentType(arg0_m00b216d8c146b269), ItemEnchantments.EMPTY);
   }

   public static float processEquipmentDropChance(
      ServerLevel arg0_m02438157d324e17d, LivingEntity arg1_m02438157d324e17d, DamageSource arg2_m02438157d324e17d, float arg3_m02438157d324e17d
   ) {
      MutableFloat local4_1_m02438157d324e17d = new MutableFloat(arg3_m02438157d324e17d);
      RandomSource local5_2_m02438157d324e17d = arg1_m02438157d324e17d.getRandom();
      runIterationOnEquipment(
         arg1_m02438157d324e17d,
         (arg5_mbae92da3f7755fea, arg6_mbae92da3f7755fea, arg7_mbae92da3f7755fea) -> {
            LootContext local8_1_mbae92da3f7755fea = Enchantment.damageContext(
               arg0_m02438157d324e17d, arg6_mbae92da3f7755fea, arg1_m02438157d324e17d, arg2_m02438157d324e17d
            );
            arg5_mbae92da3f7755fea.value()
               .getEffects(EnchantmentEffectComponents.EQUIPMENT_DROPS)
               .forEach(
                  arg4_mb3e39d9b1ed8b4b0 -> {
                     if (arg4_mb3e39d9b1ed8b4b0.enchanted() == EnchantmentTarget.VICTIM
                        && arg4_mb3e39d9b1ed8b4b0.affected() == EnchantmentTarget.VICTIM
                        && arg4_mb3e39d9b1ed8b4b0.matches(local8_1_mbae92da3f7755fea)) {
                        local4_1_m02438157d324e17d.setValue(
                           arg4_mb3e39d9b1ed8b4b0.effect().process(arg6_mbae92da3f7755fea, local5_2_m02438157d324e17d, local4_1_m02438157d324e17d.floatValue())
                        );
                     }
                  }
               );
         }
      );
      if (arg2_m02438157d324e17d.getEntity() instanceof LivingEntity local6_3_m02438157d324e17d) {
         runIterationOnEquipment(
            local6_3_m02438157d324e17d,
            (arg5_m6171b8fc599f14e8, arg6_m6171b8fc599f14e8, arg7_m6171b8fc599f14e8) -> {
               LootContext local8_1_m6171b8fc599f14e8 = Enchantment.damageContext(
                  arg0_m02438157d324e17d, arg6_m6171b8fc599f14e8, arg1_m02438157d324e17d, arg2_m02438157d324e17d
               );
               arg5_m6171b8fc599f14e8.value()
                  .getEffects(EnchantmentEffectComponents.EQUIPMENT_DROPS)
                  .forEach(
                     arg4_me6f8e253f04ba008 -> {
                        if (arg4_me6f8e253f04ba008.enchanted() == EnchantmentTarget.ATTACKER
                           && arg4_me6f8e253f04ba008.affected() == EnchantmentTarget.VICTIM
                           && arg4_me6f8e253f04ba008.matches(local8_1_m6171b8fc599f14e8)) {
                           local4_1_m02438157d324e17d.setValue(
                              arg4_me6f8e253f04ba008.effect()
                                 .process(arg6_m6171b8fc599f14e8, local5_2_m02438157d324e17d, local4_1_m02438157d324e17d.floatValue())
                           );
                        }
                     }
                  );
            }
         );
      }

      return local4_1_m02438157d324e17d.floatValue();
   }

   public static ItemStack enchantItem(
      RandomSource arg0_m288c23764e5a4422,
      ItemStack arg1_m288c23764e5a4422,
      int arg2_m288c23764e5a4422,
      RegistryAccess arg3_m288c23764e5a4422,
      Optional<? extends HolderSet<Enchantment>> arg4_m288c23764e5a4422
   ) {
      return enchantItem(
         arg0_m288c23764e5a4422,
         arg1_m288c23764e5a4422,
         arg2_m288c23764e5a4422,
         arg4_m288c23764e5a4422.map(HolderSet::stream)
            .orElseGet(
               () -> arg3_m288c23764e5a4422.lookupOrThrow(Registries.ENCHANTMENT)
                  .listElements()
                  .map(arg0_mee83e5d695952d57 -> (Holder<Enchantment>)arg0_mee83e5d695952d57)
            )
      );
   }

   public static int getItemEnchantmentLevel(Holder<Enchantment> arg0_mab0c4941e5474666, ItemStack arg1_mab0c4941e5474666) {
      ItemEnchantments local2_1_mab0c4941e5474666 = arg1_mab0c4941e5474666.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
      return local2_1_mab0c4941e5474666.getLevel(arg0_mab0c4941e5474666);
   }

   public static Optional<EnchantedItemInUse> getRandomItemWith(
      DataComponentType<?> arg0_mca219c252577bc09, LivingEntity arg1_mca219c252577bc09, Predicate<ItemStack> arg2_mca219c252577bc09
   ) {
      List<EnchantedItemInUse> local3_1_mca219c252577bc09 = new ArrayList<>();

      for (EquipmentSlot local5_3_mca219c252577bc09 : EquipmentSlot.VALUES) {
         ItemStack local6_4_mca219c252577bc09 = arg1_mca219c252577bc09.getItemBySlot(local5_3_mca219c252577bc09);
         if (arg2_mca219c252577bc09.test(local6_4_mca219c252577bc09)) {
            ItemEnchantments local7_5_mca219c252577bc09 = local6_4_mca219c252577bc09.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);

            for (Entry<Holder<Enchantment>> local9_7_mca219c252577bc09 : local7_5_mca219c252577bc09.entrySet()) {
               Holder<Enchantment> local10_8_mca219c252577bc09 = local9_7_mca219c252577bc09.getKey();
               if (local10_8_mca219c252577bc09.value().effects().has(arg0_mca219c252577bc09)
                  && local10_8_mca219c252577bc09.value().matchingSlot(local5_3_mca219c252577bc09)) {
                  local3_1_mca219c252577bc09.add(new EnchantedItemInUse(local6_4_mca219c252577bc09, local5_3_mca219c252577bc09, arg1_mca219c252577bc09));
               }
            }
         }
      }

      return Util.getRandomSafe(local3_1_mca219c252577bc09, arg1_mca219c252577bc09.getRandom());
   }

   private static void runIterationOnEquipment(LivingEntity arg0_ma1b0807ce260fcdf, EnchantmentHelper.EnchantmentInSlotVisitor arg1_ma1b0807ce260fcdf) {
      for (EquipmentSlot local3_2_ma1b0807ce260fcdf : EquipmentSlot.VALUES) {
         runIterationOnItem(
            arg0_ma1b0807ce260fcdf.getItemBySlot(local3_2_ma1b0807ce260fcdf), local3_2_ma1b0807ce260fcdf, arg0_ma1b0807ce260fcdf, arg1_ma1b0807ce260fcdf
         );
      }
   }

   public static int processProjectileCount(
      ServerLevel arg0_mf092d6821fb0ed1b, ItemStack arg1_mf092d6821fb0ed1b, Entity arg2_mf092d6821fb0ed1b, int arg3_mf092d6821fb0ed1b
   ) {
      MutableFloat local4_1_mf092d6821fb0ed1b = new MutableFloat(arg3_mf092d6821fb0ed1b);
      runIterationOnItem(
         arg1_mf092d6821fb0ed1b,
         (arg4_mab55ddcda486e4c3, arg5_mab55ddcda486e4c3) -> arg4_mab55ddcda486e4c3.value()
            .modifyProjectileCount(arg0_mf092d6821fb0ed1b, arg5_mab55ddcda486e4c3, arg1_mf092d6821fb0ed1b, arg2_mf092d6821fb0ed1b, local4_1_mf092d6821fb0ed1b)
      );
      return Math.max(0, local4_1_mf092d6821fb0ed1b.intValue());
   }

   public static float getDamageProtection(ServerLevel arg0_mb0c6f5e961a1ad17, LivingEntity arg1_mb0c6f5e961a1ad17, DamageSource arg2_mb0c6f5e961a1ad17) {
      MutableFloat local3_1_mb0c6f5e961a1ad17 = new MutableFloat(0.0F);
      runIterationOnEquipment(
         arg1_mb0c6f5e961a1ad17,
         (arg4_m000ad9df8c9e858a, arg5_m000ad9df8c9e858a, arg6_m000ad9df8c9e858a) -> arg4_m000ad9df8c9e858a.value()
            .modifyDamageProtection(
               arg0_mb0c6f5e961a1ad17,
               arg5_m000ad9df8c9e858a,
               arg6_m000ad9df8c9e858a.itemStack(),
               arg1_mb0c6f5e961a1ad17,
               arg2_mb0c6f5e961a1ad17,
               local3_1_mb0c6f5e961a1ad17
            )
      );
      return local3_1_mb0c6f5e961a1ad17.floatValue();
   }

   public static float modifyKnockback(
      ServerLevel arg0_mdb8d2bb1ff6060a7,
      ItemStack arg1_mdb8d2bb1ff6060a7,
      Entity arg2_mdb8d2bb1ff6060a7,
      DamageSource arg3_mdb8d2bb1ff6060a7,
      float arg4_mdb8d2bb1ff6060a7
   ) {
      MutableFloat local5_1_mdb8d2bb1ff6060a7 = new MutableFloat(arg4_mdb8d2bb1ff6060a7);
      runIterationOnItem(
         arg1_mdb8d2bb1ff6060a7,
         (arg5_md025c709b95a7599, arg6_md025c709b95a7599) -> arg5_md025c709b95a7599.value()
            .modifyKnockback(
               arg0_mdb8d2bb1ff6060a7,
               arg6_md025c709b95a7599,
               arg1_mdb8d2bb1ff6060a7,
               arg2_mdb8d2bb1ff6060a7,
               arg3_mdb8d2bb1ff6060a7,
               local5_1_mdb8d2bb1ff6060a7
            )
      );
      return local5_1_mdb8d2bb1ff6060a7.floatValue();
   }

   public static ItemStack enchantItem(
      RandomSource arg0_m86789c9cb84a8033, ItemStack arg1_m86789c9cb84a8033, int arg2_m86789c9cb84a8033, Stream<Holder<Enchantment>> arg3_m86789c9cb84a8033
   ) {
      List<EnchantmentInstance> local4_1_m86789c9cb84a8033 = selectEnchantment(
         arg0_m86789c9cb84a8033, arg1_m86789c9cb84a8033, arg2_m86789c9cb84a8033, arg3_m86789c9cb84a8033
      );
      if (arg1_m86789c9cb84a8033.is(Items.BOOK)) {
         arg1_m86789c9cb84a8033 = new ItemStack(Items.ENCHANTED_BOOK);
      }

      for (EnchantmentInstance local6_4_m86789c9cb84a8033 : local4_1_m86789c9cb84a8033) {
         arg1_m86789c9cb84a8033.enchant(local6_4_m86789c9cb84a8033.enchantment, local6_4_m86789c9cb84a8033.level);
      }

      return arg1_m86789c9cb84a8033;
   }

   public static float modifyDamage(
      ServerLevel arg0_mb85750dbf25df7b4,
      ItemStack arg1_mb85750dbf25df7b4,
      Entity arg2_mb85750dbf25df7b4,
      DamageSource arg3_mb85750dbf25df7b4,
      float arg4_mb85750dbf25df7b4
   ) {
      MutableFloat local5_1_mb85750dbf25df7b4 = new MutableFloat(arg4_mb85750dbf25df7b4);
      runIterationOnItem(
         arg1_mb85750dbf25df7b4,
         (arg5_md14c951583a214ba, arg6_md14c951583a214ba) -> arg5_md14c951583a214ba.value()
            .modifyDamage(
               arg0_mb85750dbf25df7b4,
               arg6_md14c951583a214ba,
               arg1_mb85750dbf25df7b4,
               arg2_mb85750dbf25df7b4,
               arg3_mb85750dbf25df7b4,
               local5_1_mb85750dbf25df7b4
            )
      );
      return local5_1_mb85750dbf25df7b4.floatValue();
   }

   public static void tickEffects(ServerLevel arg0_m91fdfa31e16fd0bb, LivingEntity arg1_m91fdfa31e16fd0bb) {
      runIterationOnEquipment(
         arg1_m91fdfa31e16fd0bb,
         (arg2_m031a495c0203a9c4, arg3_m031a495c0203a9c4, arg4_m031a495c0203a9c4) -> arg2_m031a495c0203a9c4.value()
            .tick(arg0_m91fdfa31e16fd0bb, arg3_m031a495c0203a9c4, arg4_m031a495c0203a9c4, arg1_m91fdfa31e16fd0bb)
      );
   }

   public static <T> Optional<T> pickHighestLevel(ItemStack arg0_m6ff8aef8d51318bd, DataComponentType<List<T>> arg1_m6ff8aef8d51318bd) {
      Pair<List<T>, Integer> local2_1_m6ff8aef8d51318bd = getHighestLevel(arg0_m6ff8aef8d51318bd, arg1_m6ff8aef8d51318bd);
      if (local2_1_m6ff8aef8d51318bd != null) {
         List<T> local3_2_m6ff8aef8d51318bd = local2_1_m6ff8aef8d51318bd.getFirst();
         int local4_3_m6ff8aef8d51318bd = local2_1_m6ff8aef8d51318bd.getSecond();
         return Optional.of(local3_2_m6ff8aef8d51318bd.get(Math.min(local4_3_m6ff8aef8d51318bd, local3_2_m6ff8aef8d51318bd.size()) - 1));
      } else {
         return Optional.empty();
      }
   }

   public static void onHitBlock(
      ServerLevel arg0_medf3fb5c0863cb9a,
      ItemStack arg1_medf3fb5c0863cb9a,
      @Nullable LivingEntity arg2_medf3fb5c0863cb9a,
      Entity arg3_medf3fb5c0863cb9a,
      @Nullable EquipmentSlot arg4_medf3fb5c0863cb9a,
      Vec3 arg5_medf3fb5c0863cb9a,
      BlockState arg6_medf3fb5c0863cb9a,
      Consumer<Item> arg7_medf3fb5c0863cb9a
   ) {
      EnchantedItemInUse local8_1_medf3fb5c0863cb9a = new EnchantedItemInUse(
         arg1_medf3fb5c0863cb9a, arg4_medf3fb5c0863cb9a, arg2_medf3fb5c0863cb9a, arg7_medf3fb5c0863cb9a
      );
      runIterationOnItem(
         arg1_medf3fb5c0863cb9a,
         (arg5_m8a443f9e9a4be768, arg6_m8a443f9e9a4be768) -> arg5_m8a443f9e9a4be768.value()
            .onHitBlock(
               arg0_medf3fb5c0863cb9a,
               arg6_m8a443f9e9a4be768,
               local8_1_medf3fb5c0863cb9a,
               arg3_medf3fb5c0863cb9a,
               arg5_medf3fb5c0863cb9a,
               arg6_medf3fb5c0863cb9a
            )
      );
   }

   public static boolean canStoreEnchantments(ItemStack arg0_mec2aaf5050b20304) {
      return arg0_mec2aaf5050b20304.has(getComponentType(arg0_mec2aaf5050b20304));
   }

   public static int getEnchantmentLevel(Holder<Enchantment> arg0_ma14fae835d32d359, LivingEntity arg1_ma14fae835d32d359) {
      Iterable<ItemStack> local2_1_ma14fae835d32d359 = arg0_ma14fae835d32d359.value().getSlotItems(arg1_ma14fae835d32d359).values();
      int local3_2_ma14fae835d32d359 = 0;

      for (ItemStack local5_4_ma14fae835d32d359 : local2_1_ma14fae835d32d359) {
         int local6_5_ma14fae835d32d359 = getItemEnchantmentLevel(arg0_ma14fae835d32d359, local5_4_ma14fae835d32d359);
         if (local6_5_ma14fae835d32d359 > local3_2_ma14fae835d32d359) {
            local3_2_ma14fae835d32d359 = local6_5_ma14fae835d32d359;
         }
      }

      return local3_2_ma14fae835d32d359;
   }

   public static int processBlockExperience(ServerLevel arg0_m0eb4e497bea511f2, ItemStack arg1_m0eb4e497bea511f2, int arg2_m0eb4e497bea511f2) {
      MutableFloat local3_1_m0eb4e497bea511f2 = new MutableFloat(arg2_m0eb4e497bea511f2);
      runIterationOnItem(
         arg1_m0eb4e497bea511f2,
         (arg3_m0b2b1cf4e5eb0755, arg4_m0b2b1cf4e5eb0755) -> arg3_m0b2b1cf4e5eb0755.value()
            .modifyBlockExperience(arg0_m0eb4e497bea511f2, arg4_m0b2b1cf4e5eb0755, arg1_m0eb4e497bea511f2, local3_1_m0eb4e497bea511f2)
      );
      return local3_1_m0eb4e497bea511f2.intValue();
   }

   public static int processAmmoUse(
      ServerLevel arg0_m3f73fc127d160204, ItemStack arg1_m3f73fc127d160204, ItemStack arg2_m3f73fc127d160204, int arg3_m3f73fc127d160204
   ) {
      MutableFloat local4_1_m3f73fc127d160204 = new MutableFloat(arg3_m3f73fc127d160204);
      runIterationOnItem(
         arg1_m3f73fc127d160204,
         (arg3_mec66c6241c7bcfd7, arg4_mec66c6241c7bcfd7) -> arg3_mec66c6241c7bcfd7.value()
            .modifyAmmoCount(arg0_m3f73fc127d160204, arg4_mec66c6241c7bcfd7, arg2_m3f73fc127d160204, local4_1_m3f73fc127d160204)
      );
      return local4_1_m3f73fc127d160204.intValue();
   }

   public static void runLocationChangedEffects(
      ServerLevel arg0_m460b20dde163da13, ItemStack arg1_m460b20dde163da13, LivingEntity arg2_m460b20dde163da13, EquipmentSlot arg3_m460b20dde163da13
   ) {
      runIterationOnItem(
         arg1_m460b20dde163da13,
         arg3_m460b20dde163da13,
         arg2_m460b20dde163da13,
         (arg2_m4cf255edfd464d7d, arg3_m4cf255edfd464d7d, arg4_m4cf255edfd464d7d) -> arg2_m4cf255edfd464d7d.value()
            .runLocationChangedEffects(arg0_m460b20dde163da13, arg3_m4cf255edfd464d7d, arg4_m4cf255edfd464d7d, arg2_m460b20dde163da13)
      );
   }

   public static boolean hasAnyEnchantments(ItemStack arg0_madb410cf44a0ca2b) {
      return !arg0_madb410cf44a0ca2b.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty()
         || !arg0_madb410cf44a0ca2b.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
   }

   public static void doPostAttackEffects(ServerLevel arg0_mcfc32c89a49e8224, Entity arg1_mcfc32c89a49e8224, DamageSource arg2_mcfc32c89a49e8224) {
      if (arg2_mcfc32c89a49e8224.getEntity() instanceof LivingEntity local3_1_mcfc32c89a49e8224) {
         doPostAttackEffectsWithItemSource(arg0_mcfc32c89a49e8224, arg1_mcfc32c89a49e8224, arg2_mcfc32c89a49e8224, local3_1_mcfc32c89a49e8224.getWeaponItem());
      } else {
         doPostAttackEffectsWithItemSource(arg0_mcfc32c89a49e8224, arg1_mcfc32c89a49e8224, arg2_mcfc32c89a49e8224, null);
      }
   }

   public static ItemEnchantments updateEnchantments(ItemStack arg0_mcd91174c9166ea59, Consumer<ItemEnchantments.Mutable> arg1_mcd91174c9166ea59) {
      DataComponentType<ItemEnchantments> local2_1_mcd91174c9166ea59 = getComponentType(arg0_mcd91174c9166ea59);
      ItemEnchantments local3_2_mcd91174c9166ea59 = arg0_mcd91174c9166ea59.get(local2_1_mcd91174c9166ea59);
      if (local3_2_mcd91174c9166ea59 == null) {
         return ItemEnchantments.EMPTY;
      }

      ItemEnchantments.Mutable local4_4_mcd91174c9166ea59 = new ItemEnchantments.Mutable(local3_2_mcd91174c9166ea59);
      arg1_mcd91174c9166ea59.accept(local4_4_mcd91174c9166ea59);
      ItemEnchantments local5_5_mcd91174c9166ea59 = local4_4_mcd91174c9166ea59.toImmutable();
      arg0_mcd91174c9166ea59.set(local2_1_mcd91174c9166ea59, local5_5_mcd91174c9166ea59);
      return local5_5_mcd91174c9166ea59;
   }

   public static boolean has(ItemStack arg0_m5cbba785cb90105b, DataComponentType<?> arg1_m5cbba785cb90105b) {
      MutableBoolean local2_1_m5cbba785cb90105b = new MutableBoolean(false);
      runIterationOnItem(arg0_m5cbba785cb90105b, (arg2_m084c471febd20ad0, arg3_m084c471febd20ad0) -> {
         if (arg2_m084c471febd20ad0.value().effects().has(arg1_m5cbba785cb90105b)) {
            local2_1_m5cbba785cb90105b.setTrue();
         }
      });
      return local2_1_m5cbba785cb90105b.booleanValue();
   }

   public static boolean hasTag(ItemStack arg0_m6f920168665ce753, TagKey<Enchantment> arg1_m6f920168665ce753) {
      ItemEnchantments local2_1_m6f920168665ce753 = arg0_m6f920168665ce753.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);

      for (Entry<Holder<Enchantment>> local4_3_m6f920168665ce753 : local2_1_m6f920168665ce753.entrySet()) {
         Holder<Enchantment> local5_4_m6f920168665ce753 = local4_3_m6f920168665ce753.getKey();
         if (local5_4_m6f920168665ce753.is(arg1_m6f920168665ce753)) {
            return true;
         }
      }

      return false;
   }

   public static void runLocationChangedEffects(ServerLevel arg0_m75a3b90675e943f7, LivingEntity arg1_m75a3b90675e943f7) {
      runIterationOnEquipment(
         arg1_m75a3b90675e943f7,
         (arg2_mddb08cb36f713bfc, arg3_mddb08cb36f713bfc, arg4_mddb08cb36f713bfc) -> arg2_mddb08cb36f713bfc.value()
            .runLocationChangedEffects(arg0_m75a3b90675e943f7, arg3_mddb08cb36f713bfc, arg4_mddb08cb36f713bfc, arg1_m75a3b90675e943f7)
      );
   }

   public static int processDurabilityChange(ServerLevel arg0_m91d6c1bb0c41bd64, ItemStack arg1_m91d6c1bb0c41bd64, int arg2_m91d6c1bb0c41bd64) {
      MutableFloat local3_1_m91d6c1bb0c41bd64 = new MutableFloat(arg2_m91d6c1bb0c41bd64);
      runIterationOnItem(
         arg1_m91d6c1bb0c41bd64,
         (arg3_m4a36626589a606e6, arg4_m4a36626589a606e6) -> arg3_m4a36626589a606e6.value()
            .modifyDurabilityChange(arg0_m91d6c1bb0c41bd64, arg4_m4a36626589a606e6, arg1_m91d6c1bb0c41bd64, local3_1_m91d6c1bb0c41bd64)
      );
      return local3_1_m91d6c1bb0c41bd64.intValue();
   }

   public static int getFishingLuckBonus(ServerLevel arg0_m399be574df6800f6, ItemStack arg1_m399be574df6800f6, Entity arg2_m399be574df6800f6) {
      MutableFloat local3_1_m399be574df6800f6 = new MutableFloat(0.0F);
      runIterationOnItem(
         arg1_m399be574df6800f6,
         (arg4_m7fe290dfcb6f3743, arg5_m7fe290dfcb6f3743) -> arg4_m7fe290dfcb6f3743.value()
            .modifyFishingLuckBonus(arg0_m399be574df6800f6, arg5_m7fe290dfcb6f3743, arg1_m399be574df6800f6, arg2_m399be574df6800f6, local3_1_m399be574df6800f6)
      );
      return Math.max(0, local3_1_m399be574df6800f6.intValue());
   }

   private static DataComponentType<ItemEnchantments> getComponentType(ItemStack arg0_m981cf610d0d16f55) {
      return arg0_m981cf610d0d16f55.is(Items.ENCHANTED_BOOK) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
   }

   public static void forEachModifier(
      ItemStack arg0_m2fee90406e75c062, EquipmentSlotGroup arg1_m2fee90406e75c062, BiConsumer<Holder<Attribute>, AttributeModifier> arg2_m2fee90406e75c062
   ) {
      runIterationOnItem(
         arg0_m2fee90406e75c062,
         (arg2_m915894c47587cbc3, arg3_m915894c47587cbc3) -> arg2_m915894c47587cbc3.value()
            .getEffects(EnchantmentEffectComponents.ATTRIBUTES)
            .forEach(
               arg4_m7b333e8f80496390 -> {
                  if (((Enchantment)arg2_m915894c47587cbc3.value()).definition().slots().contains(arg1_m2fee90406e75c062)) {
                     arg2_m2fee90406e75c062.accept(
                        arg4_m7b333e8f80496390.attribute(), arg4_m7b333e8f80496390.getModifier(arg3_m915894c47587cbc3, arg1_m2fee90406e75c062)
                     );
                  }
               }
            )
      );
   }

   public static boolean isEnchantmentCompatible(Collection<Holder<Enchantment>> arg0_m18bd270ee2a9ded9, Holder<Enchantment> arg1_m18bd270ee2a9ded9) {
      for (Holder<Enchantment> local3_2_m18bd270ee2a9ded9 : arg0_m18bd270ee2a9ded9) {
         if (!Enchantment.areCompatible(local3_2_m18bd270ee2a9ded9, arg1_m18bd270ee2a9ded9)) {
            return false;
         }
      }

      return true;
   }

   public static ItemStack createBook(EnchantmentInstance arg0_mde1114b1d655da7d) {
      ItemStack local1_1_mde1114b1d655da7d = new ItemStack(Items.ENCHANTED_BOOK);
      local1_1_mde1114b1d655da7d.enchant(arg0_mde1114b1d655da7d.enchantment, arg0_mde1114b1d655da7d.level);
      return local1_1_mde1114b1d655da7d;
   }

   public static float modifyCrossbowChargingTime(ItemStack arg0_md22c68365357a53f, LivingEntity arg1_md22c68365357a53f, float arg2_md22c68365357a53f) {
      MutableFloat local3_1_md22c68365357a53f = new MutableFloat(arg2_md22c68365357a53f);
      runIterationOnItem(
         arg0_md22c68365357a53f,
         (arg2_mf41ffc9818d7c5ba, arg3_mf41ffc9818d7c5ba) -> arg2_mf41ffc9818d7c5ba.value()
            .modifyCrossbowChargeTime(arg1_md22c68365357a53f.getRandom(), arg3_mf41ffc9818d7c5ba, local3_1_md22c68365357a53f)
      );
      return Math.max(0.0F, local3_1_md22c68365357a53f.floatValue());
   }

   @FunctionalInterface
   interface EnchantmentInSlotVisitor {
      void accept(Holder<Enchantment> var1, int var2, EnchantedItemInUse var3);
   }

   @FunctionalInterface
   interface EnchantmentVisitor {
      void accept(Holder<Enchantment> var1, int var2);
   }
}
