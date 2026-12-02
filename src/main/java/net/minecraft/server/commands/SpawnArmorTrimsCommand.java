package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.item.equipment.trim.TrimPatterns;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.equipment.EquipmentAsset;

public class SpawnArmorTrimsCommand {
   private static final List<ResourceKey<TrimPattern>> VANILLA_TRIM_PATTERNS = List.of(
      TrimPatterns.SENTRY,
      TrimPatterns.DUNE,
      TrimPatterns.COAST,
      TrimPatterns.WILD,
      TrimPatterns.WARD,
      TrimPatterns.EYE,
      TrimPatterns.VEX,
      TrimPatterns.TIDE,
      TrimPatterns.SNOUT,
      TrimPatterns.RIB,
      TrimPatterns.SPIRE,
      TrimPatterns.WAYFINDER,
      TrimPatterns.SHAPER,
      TrimPatterns.SILENCE,
      TrimPatterns.RAISER,
      TrimPatterns.HOST,
      TrimPatterns.FLOW,
      TrimPatterns.BOLT
   );
   private static final List<ResourceKey<TrimMaterial>> VANILLA_TRIM_MATERIALS = List.of(
      TrimMaterials.QUARTZ,
      TrimMaterials.IRON,
      TrimMaterials.NETHERITE,
      TrimMaterials.REDSTONE,
      TrimMaterials.COPPER,
      TrimMaterials.GOLD,
      TrimMaterials.EMERALD,
      TrimMaterials.DIAMOND,
      TrimMaterials.LAPIS,
      TrimMaterials.AMETHYST,
      TrimMaterials.RESIN
   );
   private static final ToIntFunction<ResourceKey<TrimPattern>> TRIM_PATTERN_ORDER = Util.createIndexLookup(VANILLA_TRIM_PATTERNS);
   private static final ToIntFunction<ResourceKey<TrimMaterial>> TRIM_MATERIAL_ORDER = Util.createIndexLookup(VANILLA_TRIM_MATERIALS);

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m3533db4f6b108c6d) {
      arg0_m3533db4f6b108c6d.register(
         Commands.literal("spawn_armor_trims")
            .requires(arg0_mb0c90166d7d711e5 -> arg0_mb0c90166d7d711e5.hasPermission(2))
            .executes(arg0_m3eaec79a80f68529 -> spawnArmorTrims(arg0_m3eaec79a80f68529.getSource(), arg0_m3eaec79a80f68529.getSource().getPlayerOrException()))
      );
   }

   private static int spawnArmorTrims(CommandSourceStack arg0_mf3159f7c107013ac, Player arg1_mf3159f7c107013ac) {
      Level local2_1_mf3159f7c107013ac = arg1_mf3159f7c107013ac.level();
      NonNullList<ArmorTrim> local3_2_mf3159f7c107013ac = NonNullList.create();
      Registry<TrimPattern> local4_3_mf3159f7c107013ac = local2_1_mf3159f7c107013ac.registryAccess().lookupOrThrow(Registries.TRIM_PATTERN);
      Registry<TrimMaterial> local5_4_mf3159f7c107013ac = local2_1_mf3159f7c107013ac.registryAccess().lookupOrThrow(Registries.TRIM_MATERIAL);
      HolderLookup<Item> local6_5_mf3159f7c107013ac = local2_1_mf3159f7c107013ac.holderLookup(Registries.ITEM);
      Map<ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset>, List<Item>> local7_6_mf3159f7c107013ac = local6_5_mf3159f7c107013ac.listElements()
         .map(Holder.Reference::value)
         .filter(
            arg0_m7068041c225587b2 -> {
               Equippable local1_1_m7068041c225587b2 = arg0_m7068041c225587b2.components().get(DataComponents.EQUIPPABLE);
               return local1_1_m7068041c225587b2 != null
                  && local1_1_m7068041c225587b2.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR
                  && local1_1_m7068041c225587b2.assetId().isPresent();
            }
         )
         .collect(Collectors.groupingBy(arg0_m666b16d7ea7db686 -> arg0_m666b16d7ea7db686.components().get(DataComponents.EQUIPPABLE).assetId().get()));
      local4_3_mf3159f7c107013ac.stream()
         .sorted(
            Comparator.comparing(
               arg1_me561ce0c246aab75 -> TRIM_PATTERN_ORDER.applyAsInt(local4_3_mf3159f7c107013ac.getResourceKey(arg1_me561ce0c246aab75).orElse(null))
            )
         )
         .forEachOrdered(
            arg3_m18b1174f52684d73 -> local5_4_mf3159f7c107013ac.stream()
               .sorted(
                  Comparator.comparing(
                     arg1_m02f6460682de4805 -> TRIM_MATERIAL_ORDER.applyAsInt(local5_4_mf3159f7c107013ac.getResourceKey(arg1_m02f6460682de4805).orElse(null))
                  )
               )
               .forEachOrdered(
                  arg4_m6608b8673a53c980 -> local3_2_mf3159f7c107013ac.add(
                     new ArmorTrim(
                        local5_4_mf3159f7c107013ac.wrapAsHolder(arg4_m6608b8673a53c980), local4_3_mf3159f7c107013ac.wrapAsHolder(arg3_m18b1174f52684d73)
                     )
                  )
               )
         );
      BlockPos local8_7_mf3159f7c107013ac = arg1_mf3159f7c107013ac.blockPosition().relative(arg1_mf3159f7c107013ac.getDirection(), 5);
      int local9_8_mf3159f7c107013ac = local7_6_mf3159f7c107013ac.size() - 1;
      double local10_9_mf3159f7c107013ac = 3.0;
      int local12_10_mf3159f7c107013ac = 0;
      int local13_11_mf3159f7c107013ac = 0;

      for (ArmorTrim local15_13_mf3159f7c107013ac : local3_2_mf3159f7c107013ac) {
         for (List<Item> local17_15_mf3159f7c107013ac : local7_6_mf3159f7c107013ac.values()) {
            double local18_16_mf3159f7c107013ac = local8_7_mf3159f7c107013ac.getX()
               + 0.5
               - local12_10_mf3159f7c107013ac % local5_4_mf3159f7c107013ac.size() * 3.0;
            double local20_17_mf3159f7c107013ac = local8_7_mf3159f7c107013ac.getY() + 0.5 + local13_11_mf3159f7c107013ac % local9_8_mf3159f7c107013ac * 3.0;
            double local22_18_mf3159f7c107013ac = local8_7_mf3159f7c107013ac.getZ()
               + 0.5
               + local12_10_mf3159f7c107013ac / local5_4_mf3159f7c107013ac.size() * 10;
            ArmorStand local24_19_mf3159f7c107013ac = new ArmorStand(
               local2_1_mf3159f7c107013ac, local18_16_mf3159f7c107013ac, local20_17_mf3159f7c107013ac, local22_18_mf3159f7c107013ac
            );
            local24_19_mf3159f7c107013ac.setYRot(180.0F);
            local24_19_mf3159f7c107013ac.setNoGravity(true);

            for (Item local26_21_mf3159f7c107013ac : local17_15_mf3159f7c107013ac) {
               Equippable local27_22_mf3159f7c107013ac = Objects.requireNonNull(local26_21_mf3159f7c107013ac.components().get(DataComponents.EQUIPPABLE));
               ItemStack local28_23_mf3159f7c107013ac = new ItemStack(local26_21_mf3159f7c107013ac);
               local28_23_mf3159f7c107013ac.set(DataComponents.TRIM, local15_13_mf3159f7c107013ac);
               local24_19_mf3159f7c107013ac.setItemSlot(local27_22_mf3159f7c107013ac.slot(), local28_23_mf3159f7c107013ac);
               if (local28_23_mf3159f7c107013ac.is(Items.TURTLE_HELMET)) {
                  local24_19_mf3159f7c107013ac.setCustomName(
                     local15_13_mf3159f7c107013ac.pattern()
                        .value()
                        .copyWithStyle(local15_13_mf3159f7c107013ac.material())
                        .copy()
                        .append(" ")
                        .append(local15_13_mf3159f7c107013ac.material().value().description())
                  );
                  local24_19_mf3159f7c107013ac.setCustomNameVisible(true);
               } else {
                  local24_19_mf3159f7c107013ac.setInvisible(true);
               }
            }

            local2_1_mf3159f7c107013ac.addFreshEntity(local24_19_mf3159f7c107013ac);
            local13_11_mf3159f7c107013ac++;
         }

         local12_10_mf3159f7c107013ac++;
      }

      arg0_mf3159f7c107013ac.sendSuccess(() -> Component.literal("Armorstands with trimmed armor spawned around you"), true);
      return 1;
   }
}
