package sg;

import britva.client.autobuy.AutoBuyItem;
import java.util.Arrays;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class AutoBuyItemTemplates {
   public ItemStack amethystShardTemplate;
   public ItemStack featherTemplate;
   public ItemStack punisherTalismanTemplate;
   public ItemStack crusherTalismanTemplate;
   public ItemStack whirlwindTalismanTemplate;
   public ItemStack tyrantTalismanTemplate;
   public ItemStack discordTalismanTemplate;
   public ItemStack demonTalismanTemplate;
   public ItemStack rageTalismanTemplate;
   public ItemStack darknessTalismanTemplate;
   public ItemStack tokenCaseKeyTemplate;
   public ItemStack privilegeCaseKeyTemplate;
   public ItemStack sphereLockpickTemplate;
   public ItemStack resourceLockpickTemplate;
   private static sg.AutoBuyItemTemplates cachedTemplates;
   private static final String AMETHYST_SHARD_ITEM_MODEL_ID = "minecraft:amethyst_shard";
   private static final String FEATHER_ITEM_MODEL_ID = "minecraft:feather";
   private static final float PUNISHER_CUSTOM_MODEL_ID = 7.0F;
   private static final String PUNISHER_ITEM_MODEL_ID = "minecraft:totem_of_undying";
   private static final String PUNISHER_ATTACK_DAMAGE_MODIFIER_ID = "238a9aed-c7ad-43d7-9905-b0ccc5d1c44e";
   private static final double PUNISHER_ATTACK_DAMAGE_AMOUNT = 7.0;
   private static final String PUNISHER_MAX_HEALTH_MODIFIER_ID = "e4927fc9-e5b5-4c71-be0c-cda182679da3";
   private static final double PUNISHER_MAX_HEALTH_AMOUNT = -4.0;
   private static final String PUNISHER_MOVEMENT_SPEED_MODIFIER_ID = "abf08635-66e1-46ce-8159-e8db4d593263";
   private static final double PUNISHER_MOVEMENT_SPEED_MULTIPLIER = 0.1;
   private static final float CRUSHER_CUSTOM_MODEL_ID = 6.0F;
   private static final String CRUSHER_ITEM_MODEL_ID = "minecraft:totem_of_undying";
   private static final String CRUSHER_MAX_HEALTH_MODIFIER_ID = "4c0a12bf-eead-42c1-a9ac-f1246cc50d4f";
   private static final double CRUSHER_MAX_HEALTH_AMOUNT = 4.0;
   private static final String CRUSHER_ATTACK_DAMAGE_MODIFIER_ID = "210a2043-914d-4b53-a712-85226fa2cbee";
   private static final double CRUSHER_ATTACK_DAMAGE_AMOUNT = 3.0;
   private static final String CRUSHER_ARMOR_TOUGHNESS_MODIFIER_ID = "0cfcec30-3f19-4859-88d2-9a22fc00caa7";
   private static final double CRUSHER_ARMOR_TOUGHNESS_AMOUNT = 2.0;
   private static final String CRUSHER_ARMOR_MODIFIER_ID = "e86c37c8-8ac0-4d0e-85c7-6f3fefb41cee";
   private static final double CRUSHER_ARMOR_AMOUNT = 2.0;
   private static final String WHIRLWIND_ITEM_MODEL_ID = "minecraft:totem_of_undying";
   private static final String WHIRLWIND_MAX_HEALTH_MODIFIER_ID = "d00e91ca-6aec-4ac1-952d-c0db863ab5da";
   private static final double WHIRLWIND_MAX_HEALTH_AMOUNT = 2.0;
   private static final String WHIRLWIND_MOVEMENT_SPEED_MODIFIER_ID = "ef000661-ec21-4d64-95dd-0393b5f6aeff";
   private static final double WHIRLWIND_MOVEMENT_SPEED_MULTIPLIER = 0.15;
   private static final String WHIRLWIND_ATTACK_SPEED_MODIFIER_ID = "971df6c4-a69f-458e-b72e-6ffb82026ac7";
   private static final double WHIRLWIND_ATTACK_SPEED_MULTIPLIER = 0.15;
   private static final float TYRANT_CUSTOM_MODEL_ID = 8.0F;
   private static final String TYRANT_ITEM_MODEL_ID = "minecraft:totem_of_undying";
   private static final String TYRANT_ATTACK_DAMAGE_MODIFIER_ID = "d9bfbef4-9ce8-362b-aa34-93c5ce9b6e9c";
   private static final double TYRANT_ATTACK_DAMAGE_AMOUNT = 2.0;
   private static final String TYRANT_ARMOR_MODIFIER_ID = "5781879d-0671-3f3b-9572-0ab386a325c5";
   private static final double TYRANT_ARMOR_AMOUNT = 2.0;
   private static final String TYRANT_MAX_HEALTH_MODIFIER_ID = "673c881f-4886-3a40-acbb-b70ffbc8fbec";
   private static final double TYRANT_MAX_HEALTH_AMOUNT = -4.0;
   private static final float DISCORD_CUSTOM_MODEL_ID = 4.0F;
   private static final String DISCORD_ITEM_MODEL_ID = "minecraft:totem_of_undying";
   private static final String DISCORD_ATTACK_DAMAGE_MODIFIER_ID = "d9bfbef4-9ce8-362b-aa34-93c5ce9b6e9c";
   private static final double DISCORD_ATTACK_DAMAGE_AMOUNT = 4.0;
   private static final String DISCORD_MAX_HEALTH_MODIFIER_ID = "673c881f-4886-3a40-acbb-b70ffbc8fbec";
   private static final double DISCORD_MAX_HEALTH_AMOUNT = 2.0;
   private static final String DISCORD_MOVEMENT_SPEED_MODIFIER_ID = "9f2df2a4-cfaf-3f7b-976d-4a62afe70562";
   private static final double DISCORD_MOVEMENT_SPEED_MULTIPLIER = 0.1;
   private static final String DISCORD_ATTACK_SPEED_MODIFIER_ID = "a6bcda2d-866d-30b1-85fa-b79785664c98";
   private static final double DISCORD_ATTACK_SPEED_MULTIPLIER = 0.1;
   private static final String DISCORD_ARMOR_MODIFIER_ID = "5781879d-0671-3f3b-9572-0ab386a325c5";
   private static final double DISCORD_ARMOR_AMOUNT = -3.0;
   private static final float DEMON_CUSTOM_MODEL_ID = 3.0F;
   private static final String DEMON_ITEM_MODEL_ID = "minecraft:totem_of_undying";
   private static final String DEMON_ATTACK_DAMAGE_MODIFIER_ID = "d9bfbef4-9ce8-362b-aa34-93c5ce9b6e9c";
   private static final double DEMON_ATTACK_DAMAGE_AMOUNT = 2.5;
   private static final String DEMON_ATTACK_SPEED_MODIFIER_ID = "a6bcda2d-866d-30b1-85fa-b79785664c98";
   private static final double DEMON_ATTACK_SPEED_MULTIPLIER = 0.1;
   private static final float RAGE_CUSTOM_MODEL_ID = 5.0F;
   private static final String RAGE_ITEM_MODEL_ID = "minecraft:totem_of_undying";
   private static final String RAGE_ATTACK_DAMAGE_MODIFIER_ID = "012efa56-7812-4cb3-8ade-247b3c5f69a5";
   private static final double RAGE_ATTACK_DAMAGE_AMOUNT = 5.0;
   private static final String RAGE_MAX_HEALTH_MODIFIER_ID = "9f1baedc-ae93-4bd0-8566-979fc9e16a1b";
   private static final double RAGE_MAX_HEALTH_AMOUNT = -4.0;
   private static final String DARKNESS_ITEM_MODEL_ID = "minecraft:totem_of_undying";
   private static final String DARKNESS_ARMOR_MODIFIER_ID = "91831997-359e-4ec2-add5-d2eb094b4ebd";
   private static final double DARKNESS_ARMOR_AMOUNT = 1.5;
   private static final String DARKNESS_MAX_HEALTH_MODIFIER_ID = "0e04fed1-9d7d-4f1b-b677-5d8c3ae69612";
   private static final double DARKNESS_MAX_HEALTH_AMOUNT = 1.5;
   private static final float TOKEN_CASE_KEY_CUSTOM_MODEL_ID = 4.0F;
   private static final String TOKEN_CASE_KEY_ITEM_MODEL_ID = "minecraft:trial_key";
   private static final float PRIVILEGE_CASE_KEY_CUSTOM_MODEL_ID = 5.0F;
   private static final String PRIVILEGE_CASE_KEY_ITEM_MODEL_ID = "minecraft:trial_key";
   private static final float SPHERE_LOCKPICK_CUSTOM_MODEL_ID = 5.0F;
   private static final String SPHERE_LOCKPICK_ITEM_MODEL_ID = "minecraft:tripwire_hook";
   private static final String RESOURCE_LOCKPICK_ITEM_MODEL_ID = "minecraft:tripwire_hook";
   private static final String PUNISHER_DISPLAY_NAME = "Талисман Карателя";
   private static final String CRUSHER_DISPLAY_NAME = "Талисман Крушителя";
   private static final String WHIRLWIND_DISPLAY_NAME = "Талисман Вихря";
   private static final String TYRANT_DISPLAY_NAME = "Талисман Тирана";
   private static final String DISCORD_DISPLAY_NAME = "Талисман Раздора";
   private static final String DEMON_DISPLAY_NAME = "Талисман Демона";
   private static final String RAGE_DISPLAY_NAME = "Талисман Ярости";
   private static final String DARKNESS_DISPLAY_NAME = "Талисман Мрака";
   private static final String PRIVILEGE_CASE_KEY_DISPLAY_NAME = "Ключ от кейса с Привилег";
   private static final String TOKEN_CASE_KEY_DISPLAY_NAME = "Ключ от кейса с Токенами";
   private static final String SPHERE_LOCKPICK_DISPLAY_NAME = "Отмычка к сферам";
   private static final String RESOURCE_LOCKPICK_DISPLAY_NAME = "Отмычка к ресурсам";

   public static synchronized ItemStack getDisplayStack(AutoBuyItem autoBuyItem) {
      if (cachedTemplates == null) {
         cachedTemplates = new sg.AutoBuyItemTemplates();
      }

      String displayName = autoBuyItem.getName();
      if (displayName.equals(PUNISHER_DISPLAY_NAME)) {
         return cachedTemplates.punisherTalismanTemplate.copy();
      } else if (displayName.equals(CRUSHER_DISPLAY_NAME)) {
         return cachedTemplates.crusherTalismanTemplate.copy();
      } else if (displayName.equals(WHIRLWIND_DISPLAY_NAME)) {
         return cachedTemplates.whirlwindTalismanTemplate.copy();
      } else if (displayName.equals(TYRANT_DISPLAY_NAME)) {
         return cachedTemplates.tyrantTalismanTemplate.copy();
      } else if (displayName.equals(DISCORD_DISPLAY_NAME)) {
         return cachedTemplates.discordTalismanTemplate.copy();
      } else if (displayName.equals(DEMON_DISPLAY_NAME)) {
         return cachedTemplates.demonTalismanTemplate.copy();
      } else if (displayName.equals(RAGE_DISPLAY_NAME)) {
         return cachedTemplates.rageTalismanTemplate.copy();
      } else if (displayName.equals(DARKNESS_DISPLAY_NAME)) {
         return cachedTemplates.darknessTalismanTemplate.copy();
      } else if (displayName.equals(PRIVILEGE_CASE_KEY_DISPLAY_NAME)) {
         return cachedTemplates.privilegeCaseKeyTemplate.copy();
      } else if (displayName.equals(TOKEN_CASE_KEY_DISPLAY_NAME)) {
         return cachedTemplates.tokenCaseKeyTemplate.copy();
      } else if (displayName.equals(SPHERE_LOCKPICK_DISPLAY_NAME)) {
         return cachedTemplates.sphereLockpickTemplate.copy();
      } else if (displayName.equals(RESOURCE_LOCKPICK_DISPLAY_NAME)) {
         return cachedTemplates.resourceLockpickTemplate.copy();
      } else {
         ItemStack baseStack = autoBuyItem.createDisplayStack();
         if (baseStack.getItem() == Items.AMETHYST_SHARD) {
            return cachedTemplates.amethystShardTemplate.copy();
         } else {
            return baseStack.getItem() == Items.FEATHER ? cachedTemplates.featherTemplate.copy() : baseStack;
         }
      }
   }

   public AutoBuyItemTemplates() {
      this.amethystShardTemplate = new ItemStack(
         Items.AMETHYST_SHARD.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 1)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(1.0F), Arrays.asList(true), Arrays.asList(""), Arrays.asList(1)))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String SERVER_ITEM_TYPE_KEY = "minecraft:ftid";
                     private static final String SERVER_ITEM_TYPE_ID = "modificator-fix";
                     private static final String SERVER_ITEM_SIGNATURE_KEY = "minecraft:s";

                     {
                        this.put(SERVER_ITEM_TYPE_KEY, StringTag.valueOf(SERVER_ITEM_TYPE_ID));
                        this.put(SERVER_ITEM_SIGNATURE_KEY, new ByteArrayTag(new byte[]{-69, 117, -53, -36, -31, 47, 66, -12, -126, 1, 7, 15, 61, 33, -103, -86}));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = 669251661;
                     private static final String COMPONENT_1_KEY = "1";
                     private static final int COMPONENT_1_HASH = 1565579036;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = 655449084;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = 2007278159;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = -1057541056;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_1_KEY, COMPONENT_1_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 902);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.COMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(AMETHYST_SHARD_ITEM_MODEL_ID))
            .set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder().build())
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
      this.featherTemplate = new ItemStack(
         Items.FEATHER.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 1)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(1.0F), Arrays.asList(), Arrays.asList(), Arrays.asList()))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String AUCTION_ITEM_UUID_KEY = "auctions:if-uuid";

                     {
                        this.put(AUCTION_ITEM_UUID_KEY, new ByteArrayTag(new byte[]{-99, -12, -7, -39, -96, 104, 72, -12, -120, -54, -103, -110, 95, -89, 112, -127}));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = -261130737;
                     private static final String COMPONENT_1_KEY = "1";
                     private static final int COMPONENT_1_HASH = 1565579036;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = -1482656019;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = 2007278159;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = -1901462619;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_1_KEY, COMPONENT_1_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 949);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.COMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(FEATHER_ITEM_MODEL_ID))
            .set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder().build())
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
      this.punisherTalismanTemplate = new ItemStack(
         Items.TOTEM_OF_UNDYING.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 1)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(PUNISHER_CUSTOM_MODEL_ID), Arrays.asList(), Arrays.asList(), Arrays.asList()))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String AUCTION_ITEM_UUID_KEY = "auctions:if-uuid";

                     {
                        this.put(AUCTION_ITEM_UUID_KEY, new ByteArrayTag(new byte[]{-42, 55, -54, -124, -65, 61, 69, 27, -98, 109, -46, -124, 63, -66, 103, 119}));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = -508435098;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = -433570267;
                     private static final String COMPONENT_16_KEY = "16";
                     private static final int COMPONENT_16_HASH = 1109871677;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = -233828525;
                     private static final String COMPONENT_21_KEY = "21";
                     private static final int COMPONENT_21_HASH = -1019818302;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = 283925714;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_16_KEY, COMPONENT_16_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_21_KEY, COMPONENT_21_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 1303);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.UNCOMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(PUNISHER_ITEM_MODEL_ID))
            .set(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.ATTACK_DAMAGE,
                     new AttributeModifier(ResourceLocation.parse(PUNISHER_ATTACK_DAMAGE_MODIFIER_ID), PUNISHER_ATTACK_DAMAGE_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.MAX_HEALTH,
                     new AttributeModifier(ResourceLocation.parse(PUNISHER_MAX_HEALTH_MODIFIER_ID), PUNISHER_MAX_HEALTH_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.MOVEMENT_SPEED,
                     new AttributeModifier(ResourceLocation.parse(PUNISHER_MOVEMENT_SPEED_MODIFIER_ID), PUNISHER_MOVEMENT_SPEED_MULTIPLIER, AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .build()
            )
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
      this.crusherTalismanTemplate = new ItemStack(
         Items.TOTEM_OF_UNDYING.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 1)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(CRUSHER_CUSTOM_MODEL_ID), Arrays.asList(), Arrays.asList(), Arrays.asList()))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String AUCTION_ITEM_UUID_KEY = "auctions:if-uuid";

                     {
                        this.put(AUCTION_ITEM_UUID_KEY, new ByteArrayTag(new byte[]{-67, 68, -25, 12, 118, 113, 66, 52, -108, 46, -110, 14, -62, -12, -87, 117}));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = 1156294752;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = -1167689226;
                     private static final String COMPONENT_16_KEY = "16";
                     private static final int COMPONENT_16_HASH = -1375009917;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = -1069301899;
                     private static final String COMPONENT_21_KEY = "21";
                     private static final int COMPONENT_21_HASH = -1019818302;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = 868201658;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_16_KEY, COMPONENT_16_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_21_KEY, COMPONENT_21_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 1303);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.UNCOMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(CRUSHER_ITEM_MODEL_ID))
            .set(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.MAX_HEALTH,
                     new AttributeModifier(ResourceLocation.parse(CRUSHER_MAX_HEALTH_MODIFIER_ID), CRUSHER_MAX_HEALTH_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.ATTACK_DAMAGE,
                     new AttributeModifier(ResourceLocation.parse(CRUSHER_ATTACK_DAMAGE_MODIFIER_ID), CRUSHER_ATTACK_DAMAGE_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.ARMOR_TOUGHNESS,
                     new AttributeModifier(ResourceLocation.parse(CRUSHER_ARMOR_TOUGHNESS_MODIFIER_ID), CRUSHER_ARMOR_TOUGHNESS_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.ARMOR,
                     new AttributeModifier(ResourceLocation.parse(CRUSHER_ARMOR_MODIFIER_ID), CRUSHER_ARMOR_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .build()
            )
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
      this.whirlwindTalismanTemplate = new ItemStack(
         Items.TOTEM_OF_UNDYING.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 1)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(2.0F), Arrays.asList(), Arrays.asList(), Arrays.asList()))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String AUCTION_ITEM_UUID_KEY = "auctions:if-uuid";

                     {
                        this.put(AUCTION_ITEM_UUID_KEY, new ByteArrayTag(new byte[]{119, -66, -75, -89, -5, 74, 75, 93, -121, 23, 5, -119, -125, -5, -41, 95}));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = 947155796;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = 1798776090;
                     private static final String COMPONENT_16_KEY = "16";
                     private static final int COMPONENT_16_HASH = -1438473085;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = 1839865761;
                     private static final String COMPONENT_21_KEY = "21";
                     private static final int COMPONENT_21_HASH = -1019818302;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = -976870081;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_16_KEY, COMPONENT_16_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_21_KEY, COMPONENT_21_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 1303);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.UNCOMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(WHIRLWIND_ITEM_MODEL_ID))
            .set(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.MAX_HEALTH,
                     new AttributeModifier(ResourceLocation.parse(WHIRLWIND_MAX_HEALTH_MODIFIER_ID), WHIRLWIND_MAX_HEALTH_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.MOVEMENT_SPEED,
                     new AttributeModifier(ResourceLocation.parse(WHIRLWIND_MOVEMENT_SPEED_MODIFIER_ID), WHIRLWIND_MOVEMENT_SPEED_MULTIPLIER, AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.ATTACK_SPEED,
                     new AttributeModifier(ResourceLocation.parse(WHIRLWIND_ATTACK_SPEED_MODIFIER_ID), WHIRLWIND_ATTACK_SPEED_MULTIPLIER, AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .build()
            )
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
      this.tyrantTalismanTemplate = new ItemStack(
         Items.TOTEM_OF_UNDYING.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 1)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(TYRANT_CUSTOM_MODEL_ID), Arrays.asList(), Arrays.asList(), Arrays.asList()))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String DONATION_ITEM_KEY = "minecraft:don-item";
                     private static final String DONATION_ITEM_ID = "tal-tirana";
                     private static final String SERVER_ITEM_TYPE_KEY = "minecraft:ftid";
                     private static final String SERVER_ITEM_TYPE_ID = "tal-tirana";
                     private static final String SERVER_ITEM_SIGNATURE_KEY = "minecraft:s";
                     private static final String SERVER_ITEM_TIER_KEY = "minecraft:tslevel";

                     {
                        this.put(DONATION_ITEM_KEY, StringTag.valueOf(DONATION_ITEM_ID));
                        this.put(SERVER_ITEM_TYPE_KEY, StringTag.valueOf(SERVER_ITEM_TYPE_ID));
                        this.put(SERVER_ITEM_SIGNATURE_KEY, new ByteArrayTag(new byte[]{3, 118, 96, -69, -64, -47, 67, -38, -119, 108, 100, 57, -36, 125, -3, -106}));
                        this.put(SERVER_ITEM_TIER_KEY, IntTag.valueOf(3));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = -5111607;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = -1808107329;
                     private static final String COMPONENT_16_KEY = "16";
                     private static final int COMPONENT_16_HASH = -734058752;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = -86251424;
                     private static final String COMPONENT_21_KEY = "21";
                     private static final int COMPONENT_21_HASH = -1019818302;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = -618327182;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_16_KEY, COMPONENT_16_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_21_KEY, COMPONENT_21_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 1303);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.UNCOMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(TYRANT_ITEM_MODEL_ID))
            .set(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.ATTACK_DAMAGE,
                     new AttributeModifier(ResourceLocation.parse(TYRANT_ATTACK_DAMAGE_MODIFIER_ID), TYRANT_ATTACK_DAMAGE_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.ARMOR,
                     new AttributeModifier(ResourceLocation.parse(TYRANT_ARMOR_MODIFIER_ID), TYRANT_ARMOR_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.MAX_HEALTH,
                     new AttributeModifier(ResourceLocation.parse(TYRANT_MAX_HEALTH_MODIFIER_ID), TYRANT_MAX_HEALTH_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .build()
            )
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
      this.discordTalismanTemplate = new ItemStack(
         Items.TOTEM_OF_UNDYING.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 1)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(DISCORD_CUSTOM_MODEL_ID), Arrays.asList(), Arrays.asList(), Arrays.asList()))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String DONATION_ITEM_KEY = "minecraft:don-item";
                     private static final String DONATION_ITEM_ID = "tal-razdora";
                     private static final String SERVER_ITEM_TYPE_KEY = "minecraft:ftid";
                     private static final String SERVER_ITEM_TYPE_ID = "tal-razdora";
                     private static final String SERVER_ITEM_SIGNATURE_KEY = "minecraft:s";
                     private static final String SERVER_ITEM_TIER_KEY = "minecraft:tslevel";

                     {
                        this.put(DONATION_ITEM_KEY, StringTag.valueOf(DONATION_ITEM_ID));
                        this.put(SERVER_ITEM_TYPE_KEY, StringTag.valueOf(SERVER_ITEM_TYPE_ID));
                        this.put(SERVER_ITEM_SIGNATURE_KEY, new ByteArrayTag(new byte[]{-31, 114, 35, 97, -68, -37, 64, 30, -125, -110, 90, -74, -76, 8, 97, -34}));
                        this.put(SERVER_ITEM_TIER_KEY, IntTag.valueOf(3));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = -1091361747;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = -1916433413;
                     private static final String COMPONENT_16_KEY = "16";
                     private static final int COMPONENT_16_HASH = -68206563;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = -1528504519;
                     private static final String COMPONENT_21_KEY = "21";
                     private static final int COMPONENT_21_HASH = -1019818302;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = -1308755349;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_16_KEY, COMPONENT_16_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_21_KEY, COMPONENT_21_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 1303);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.UNCOMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(DISCORD_ITEM_MODEL_ID))
            .set(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.ATTACK_DAMAGE,
                     new AttributeModifier(ResourceLocation.parse(DISCORD_ATTACK_DAMAGE_MODIFIER_ID), DISCORD_ATTACK_DAMAGE_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.MAX_HEALTH,
                     new AttributeModifier(ResourceLocation.parse(DISCORD_MAX_HEALTH_MODIFIER_ID), DISCORD_MAX_HEALTH_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.MOVEMENT_SPEED,
                     new AttributeModifier(ResourceLocation.parse(DISCORD_MOVEMENT_SPEED_MODIFIER_ID), DISCORD_MOVEMENT_SPEED_MULTIPLIER, AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.ATTACK_SPEED,
                     new AttributeModifier(ResourceLocation.parse(DISCORD_ATTACK_SPEED_MODIFIER_ID), DISCORD_ATTACK_SPEED_MULTIPLIER, AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.ARMOR,
                     new AttributeModifier(ResourceLocation.parse(DISCORD_ARMOR_MODIFIER_ID), DISCORD_ARMOR_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .build()
            )
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
      this.demonTalismanTemplate = new ItemStack(
         Items.TOTEM_OF_UNDYING.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 1)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(DEMON_CUSTOM_MODEL_ID), Arrays.asList(), Arrays.asList(), Arrays.asList()))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String DONATION_ITEM_KEY = "minecraft:don-item";
                     private static final String DONATION_ITEM_ID = "tal-demona";
                     private static final String SERVER_ITEM_TYPE_KEY = "minecraft:ftid";
                     private static final String SERVER_ITEM_TYPE_ID = "tal-demona";
                     private static final String SERVER_ITEM_SIGNATURE_KEY = "minecraft:s";
                     private static final String SERVER_ITEM_TIER_KEY = "minecraft:tslevel";

                     {
                        this.put(DONATION_ITEM_KEY, StringTag.valueOf(DONATION_ITEM_ID));
                        this.put(SERVER_ITEM_TYPE_KEY, StringTag.valueOf(SERVER_ITEM_TYPE_ID));
                        this.put(SERVER_ITEM_SIGNATURE_KEY, new ByteArrayTag(new byte[]{-89, 83, -9, -54, -74, -48, 79, 115, -107, 86, -33, -106, -77, 11, -32, 94}));
                        this.put(SERVER_ITEM_TIER_KEY, IntTag.valueOf(3));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = -169048379;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = 1387139589;
                     private static final String COMPONENT_16_KEY = "16";
                     private static final int COMPONENT_16_HASH = -1395576857;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = 151879661;
                     private static final String COMPONENT_21_KEY = "21";
                     private static final int COMPONENT_21_HASH = -1019818302;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = -164250468;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_16_KEY, COMPONENT_16_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_21_KEY, COMPONENT_21_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 1303);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.UNCOMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(DEMON_ITEM_MODEL_ID))
            .set(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.ATTACK_DAMAGE,
                     new AttributeModifier(ResourceLocation.parse(DEMON_ATTACK_DAMAGE_MODIFIER_ID), DEMON_ATTACK_DAMAGE_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.ATTACK_SPEED,
                     new AttributeModifier(ResourceLocation.parse(DEMON_ATTACK_SPEED_MODIFIER_ID), DEMON_ATTACK_SPEED_MULTIPLIER, AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .build()
            )
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
      this.rageTalismanTemplate = new ItemStack(
         Items.TOTEM_OF_UNDYING.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 1)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(RAGE_CUSTOM_MODEL_ID), Arrays.asList(), Arrays.asList(), Arrays.asList()))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String AUCTION_ITEM_UUID_KEY = "auctions:if-uuid";

                     {
                        this.put(AUCTION_ITEM_UUID_KEY, new ByteArrayTag(new byte[]{-84, 91, 63, -8, 111, -88, 79, -101, -67, 54, 26, -76, 57, -105, 44, 90}));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = 2108272720;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = 5395838;
                     private static final String COMPONENT_16_KEY = "16";
                     private static final int COMPONENT_16_HASH = 473468783;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = -1766363361;
                     private static final String COMPONENT_21_KEY = "21";
                     private static final int COMPONENT_21_HASH = -1019818302;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = 1262757718;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_16_KEY, COMPONENT_16_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_21_KEY, COMPONENT_21_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 1303);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.UNCOMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(RAGE_ITEM_MODEL_ID))
            .set(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.ATTACK_DAMAGE,
                     new AttributeModifier(ResourceLocation.parse(RAGE_ATTACK_DAMAGE_MODIFIER_ID), RAGE_ATTACK_DAMAGE_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.MAX_HEALTH,
                     new AttributeModifier(ResourceLocation.parse(RAGE_MAX_HEALTH_MODIFIER_ID), RAGE_MAX_HEALTH_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .build()
            )
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
      this.darknessTalismanTemplate = new ItemStack(
         Items.TOTEM_OF_UNDYING.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 1)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(1.0F), Arrays.asList(), Arrays.asList(), Arrays.asList()))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String AUCTION_ITEM_UUID_KEY = "auctions:if-uuid";

                     {
                        this.put(AUCTION_ITEM_UUID_KEY, new ByteArrayTag(new byte[]{-45, 84, -82, 105, -115, 4, 73, 126, -102, -24, -67, -107, 50, 105, 48, 4}));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = -1674802137;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = -185679402;
                     private static final String COMPONENT_16_KEY = "16";
                     private static final int COMPONENT_16_HASH = -803665624;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = 2007278159;
                     private static final String COMPONENT_21_KEY = "21";
                     private static final int COMPONENT_21_HASH = -1019818302;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = -469497125;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_16_KEY, COMPONENT_16_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_21_KEY, COMPONENT_21_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 1303);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.UNCOMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(DARKNESS_ITEM_MODEL_ID))
            .set(
               DataComponents.ATTRIBUTE_MODIFIERS,
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.ARMOR,
                     new AttributeModifier(ResourceLocation.parse(DARKNESS_ARMOR_MODIFIER_ID), DARKNESS_ARMOR_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .add(
                     Attributes.MAX_HEALTH,
                     new AttributeModifier(ResourceLocation.parse(DARKNESS_MAX_HEALTH_MODIFIER_ID), DARKNESS_MAX_HEALTH_AMOUNT, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.OFFHAND
                  )
                  .build()
            )
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
      this.tokenCaseKeyTemplate = new ItemStack(
         Items.TRIAL_KEY.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 1)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(TOKEN_CASE_KEY_CUSTOM_MODEL_ID), Arrays.asList(), Arrays.asList(), Arrays.asList()))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String AUCTION_ITEM_UUID_KEY = "auctions:if-uuid";

                     {
                        this.put(AUCTION_ITEM_UUID_KEY, new ByteArrayTag(new byte[]{123, -120, -79, -60, 86, 56, 74, -45, -114, -87, -101, 26, 43, 101, 17, 1}));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = -2059569245;
                     private static final String COMPONENT_1_KEY = "1";
                     private static final int COMPONENT_1_HASH = 1565579036;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = 2069040490;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = -1528504519;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = 1129181523;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_1_KEY, COMPONENT_1_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 1501);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.COMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(TOKEN_CASE_KEY_ITEM_MODEL_ID))
            .set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder().build())
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
      this.privilegeCaseKeyTemplate = new ItemStack(
         Items.TRIAL_KEY.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 1)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(PRIVILEGE_CASE_KEY_CUSTOM_MODEL_ID), Arrays.asList(), Arrays.asList(), Arrays.asList()))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String AUCTION_ITEM_UUID_KEY = "auctions:if-uuid";

                     {
                        this.put(AUCTION_ITEM_UUID_KEY, new ByteArrayTag(new byte[]{18, -58, -82, -108, -101, 106, 77, 2, -108, 88, 88, -67, -75, -26, -46, -77}));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = -689739197;
                     private static final String COMPONENT_1_KEY = "1";
                     private static final int COMPONENT_1_HASH = 1565579036;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = -328692446;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = -1766363361;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = 1556672337;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_1_KEY, COMPONENT_1_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 1501);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.COMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(PRIVILEGE_CASE_KEY_ITEM_MODEL_ID))
            .set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder().build())
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
      this.sphereLockpickTemplate = new ItemStack(
         Items.TRIPWIRE_HOOK.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 64)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(SPHERE_LOCKPICK_CUSTOM_MODEL_ID), Arrays.asList(), Arrays.asList(), Arrays.asList()))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String AUCTION_ITEM_UUID_KEY = "auctions:if-uuid";

                     {
                        this.put(AUCTION_ITEM_UUID_KEY, new ByteArrayTag(new byte[]{-81, -37, 81, 60, -16, -82, 77, 12, -115, 39, 42, 56, -4, 37, 94, 28}));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = -1661724083;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = 21416750;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = -1766363361;
                     private static final String COMPONENT_21_KEY = "21";
                     private static final int COMPONENT_21_HASH = -1019818302;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = -213424195;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_21_KEY, COMPONENT_21_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 744);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.COMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(SPHERE_LOCKPICK_ITEM_MODEL_ID))
            .set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder().build())
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
      this.resourceLockpickTemplate = new ItemStack(
         Items.TRIPWIRE_HOOK.builtInRegistryHolder(),
         1,
         DataComponentPatch.builder()
            .set(DataComponents.MAX_STACK_SIZE, 64)
            .set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Arrays.asList(1.0F), Arrays.asList(), Arrays.asList(), Arrays.asList()))
            .set(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag() {
               private static final String PUBLIC_BUKKIT_VALUES_KEY = "PublicBukkitValues";
               private static final String PROTOCOL_ORIGINAL_HASHES_KEY = "VB|Protocol1_21_11To1_21_9|original_hashes";

               {
                  this.put(PUBLIC_BUKKIT_VALUES_KEY, new CompoundTag() {
                     private static final String AUCTION_ITEM_UUID_KEY = "auctions:if-uuid";

                     {
                        this.put(AUCTION_ITEM_UUID_KEY, new ByteArrayTag(new byte[]{-29, 7, -25, -88, -36, -87, 77, -45, -113, -54, -36, -72, 52, -76, 118, 0}));
                     }
                  });
                  this.put(PROTOCOL_ORIGINAL_HASHES_KEY, new CompoundTag() {
                     private static final String COMPONENT_0_KEY = "0";
                     private static final int COMPONENT_0_HASH = 712588931;
                     private static final String COMPONENT_11_KEY = "11";
                     private static final int COMPONENT_11_HASH = 459852783;
                     private static final String COMPONENT_17_KEY = "17";
                     private static final int COMPONENT_17_HASH = 2007278159;
                     private static final String COMPONENT_21_KEY = "21";
                     private static final int COMPONENT_21_HASH = -1019818302;
                     private static final String COMPONENT_6_KEY = "6";
                     private static final int COMPONENT_6_HASH = 892061232;
                     private static final String ITEM_ID_KEY = "id";
                     private static final String REMOVED_COMPONENTS_KEY = "removed";

                     {
                        this.putInt(COMPONENT_0_KEY, COMPONENT_0_HASH);
                        this.putInt(COMPONENT_11_KEY, COMPONENT_11_HASH);
                        this.putInt(COMPONENT_17_KEY, COMPONENT_17_HASH);
                        this.putInt(COMPONENT_21_KEY, COMPONENT_21_HASH);
                        this.putInt(COMPONENT_6_KEY, COMPONENT_6_HASH);
                        this.putInt(ITEM_ID_KEY, 744);
                        this.put(REMOVED_COMPONENTS_KEY, new IntArrayTag(new int[0]));
                     }
                  });
               }
            }))
            .set(DataComponents.RARITY, Rarity.COMMON)
            .set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            .set(DataComponents.ITEM_MODEL, ResourceLocation.parse(RESOURCE_LOCKPICK_ITEM_MODEL_ID))
            .set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder().build())
            .set(DataComponents.REPAIR_COST, 0)
            .build()
      );
   }
}
