package net.minecraft.world.item;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.DependantName;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.DamageResistant;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class Item implements ItemLike, FeatureElement {
   public static final Codec<Holder<Item>> CODEC = BuiltInRegistries.ITEM
      .holderByNameCodec()
      .validate(
         arg0_ma4104c7adf0c8aec -> arg0_ma4104c7adf0c8aec.is(Items.AIR.builtInRegistryHolder())
            ? DataResult.error(() -> "Item must not be minecraft:air")
            : DataResult.success(arg0_ma4104c7adf0c8aec)
      );
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final Map<Block, Item> BY_BLOCK = Maps.newHashMap();
   public static final ResourceLocation BASE_ATTACK_DAMAGE_ID = ResourceLocation.withDefaultNamespace("base_attack_damage");
   public static final ResourceLocation BASE_ATTACK_SPEED_ID = ResourceLocation.withDefaultNamespace("base_attack_speed");
   public static final int DEFAULT_MAX_STACK_SIZE = 64;
   public static final int ABSOLUTE_MAX_STACK_SIZE = 99;
   public static final int MAX_BAR_WIDTH = 13;
   private final Holder.Reference<Item> builtInRegistryHolder = BuiltInRegistries.ITEM.createIntrusiveHolder(this);
   private final DataComponentMap components;
   @Nullable
   private final Item craftingRemainingItem;
   protected final String descriptionId;
   private final FeatureFlagSet requiredFeatures;

   public InteractionResult use(Level arg0_mf5f7e4eb8ab53279, Player arg1_mf5f7e4eb8ab53279, InteractionHand arg2_mf5f7e4eb8ab53279) {
      ItemStack local4_1_mf5f7e4eb8ab53279 = arg1_mf5f7e4eb8ab53279.getItemInHand(arg2_mf5f7e4eb8ab53279);
      Consumable local5_2_mf5f7e4eb8ab53279 = local4_1_mf5f7e4eb8ab53279.get(DataComponents.CONSUMABLE);
      if (local5_2_mf5f7e4eb8ab53279 != null) {
         return local5_2_mf5f7e4eb8ab53279.startConsuming(arg1_mf5f7e4eb8ab53279, local4_1_mf5f7e4eb8ab53279, arg2_mf5f7e4eb8ab53279);
      }

      Equippable local6_4_mf5f7e4eb8ab53279 = local4_1_mf5f7e4eb8ab53279.get(DataComponents.EQUIPPABLE);
      return local6_4_mf5f7e4eb8ab53279 != null && local6_4_mf5f7e4eb8ab53279.swappable()
         ? local6_4_mf5f7e4eb8ab53279.swapWithEquipmentSlot(local4_1_mf5f7e4eb8ab53279, arg1_mf5f7e4eb8ab53279)
         : InteractionResult.PASS;
   }

   @Override
   public String toString() {
      return BuiltInRegistries.ITEM.wrapAsHolder(this).getRegisteredName();
   }

   public boolean mineBlock(
      ItemStack arg0_m85471610abc6672d,
      Level arg1_m85471610abc6672d,
      BlockState arg2_m85471610abc6672d,
      BlockPos arg3_m85471610abc6672d,
      LivingEntity arg4_m85471610abc6672d
   ) {
      Tool local6_1_m85471610abc6672d = arg0_m85471610abc6672d.get(DataComponents.TOOL);
      if (local6_1_m85471610abc6672d == null) {
         return false;
      }

      if (!arg1_m85471610abc6672d.isClientSide
         && arg2_m85471610abc6672d.getDestroySpeed(arg1_m85471610abc6672d, arg3_m85471610abc6672d) != 0.0F
         && local6_1_m85471610abc6672d.damagePerBlock() > 0) {
         arg0_m85471610abc6672d.hurtAndBreak(local6_1_m85471610abc6672d.damagePerBlock(), arg4_m85471610abc6672d, EquipmentSlot.MAINHAND);
      }

      return true;
   }

   @VisibleForTesting
   public final String getDescriptionId() {
      return this.descriptionId;
   }

   public void verifyComponentsAfterLoad(ItemStack arg0_m5de2acabe9815460) {
   }

   @Deprecated
   public Holder.Reference<Item> builtInRegistryHolder() {
      return this.builtInRegistryHolder;
   }

   @Nullable
   public DamageSource getDamageSource(LivingEntity arg0_mb910569dfe5704f3) {
      return null;
   }

   public static int getId(Item arg0_m3669f889b81043cc) {
      return arg0_m3669f889b81043cc == null ? 0 : BuiltInRegistries.ITEM.getId(arg0_m3669f889b81043cc);
   }

   public ItemStack finishUsingItem(ItemStack arg0_md49cc0c759e8ee6f, Level arg1_md49cc0c759e8ee6f, LivingEntity arg2_md49cc0c759e8ee6f) {
      Consumable local4_1_md49cc0c759e8ee6f = arg0_md49cc0c759e8ee6f.get(DataComponents.CONSUMABLE);
      return local4_1_md49cc0c759e8ee6f != null
         ? local4_1_md49cc0c759e8ee6f.onConsume(arg1_md49cc0c759e8ee6f, arg2_md49cc0c759e8ee6f, arg0_md49cc0c759e8ee6f)
         : arg0_md49cc0c759e8ee6f;
   }

   @Deprecated
   public static Item byBlock(Block arg0_mca65b94f86780935) {
      return BY_BLOCK.getOrDefault(arg0_mca65b94f86780935, Items.AIR);
   }

   public boolean releaseUsing(ItemStack arg0_me61e4de6a4656f3e, Level arg1_me61e4de6a4656f3e, LivingEntity arg2_me61e4de6a4656f3e, int arg3_me61e4de6a4656f3e) {
      return false;
   }

   public boolean isBarVisible(ItemStack arg0_m90131c4f6ff34717) {
      return arg0_m90131c4f6ff34717.isDamaged();
   }

   public SoundEvent getBreakingSound() {
      return SoundEvents.ITEM_BREAK;
   }

   public InteractionResult useOn(UseOnContext arg0_m3db715ca105bfa30) {
      return InteractionResult.PASS;
   }

   @Override
   public FeatureFlagSet requiredFeatures() {
      return this.requiredFeatures;
   }

   public ItemStack getDefaultInstance() {
      return new ItemStack(this);
   }

   public void postHurtEnemy(ItemStack arg0_m6dd5a9b43e0c3c24, LivingEntity arg1_m6dd5a9b43e0c3c24, LivingEntity arg2_m6dd5a9b43e0c3c24) {
   }

   public boolean isCorrectToolForDrops(ItemStack arg0_m81d453a8cfd06eb3, BlockState arg1_m81d453a8cfd06eb3) {
      Tool local3_1_m81d453a8cfd06eb3 = arg0_m81d453a8cfd06eb3.get(DataComponents.TOOL);
      return local3_1_m81d453a8cfd06eb3 != null && local3_1_m81d453a8cfd06eb3.isCorrectForDrops(arg1_m81d453a8cfd06eb3);
   }

   public final Component getName() {
      return this.components.getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY);
   }

   public boolean shouldPrintOpWarning(ItemStack arg0_m7708e371e836c004, @Nullable Player arg1_m7708e371e836c004) {
      return false;
   }

   public boolean overrideOtherStackedOnMe(
      ItemStack arg0_m2a26718c8eba568b,
      ItemStack arg1_m2a26718c8eba568b,
      Slot arg2_m2a26718c8eba568b,
      ClickAction arg3_m2a26718c8eba568b,
      Player arg4_m2a26718c8eba568b,
      SlotAccess arg5_m2a26718c8eba568b
   ) {
      return false;
   }

   public int getBarColor(ItemStack arg0_m1f47769dd0d6f5b0) {
      int local2_1_m1f47769dd0d6f5b0 = arg0_m1f47769dd0d6f5b0.getMaxDamage();
      float local3_2_m1f47769dd0d6f5b0 = Math.max(
         0.0F, ((float)local2_1_m1f47769dd0d6f5b0 - arg0_m1f47769dd0d6f5b0.getDamageValue()) / local2_1_m1f47769dd0d6f5b0
      );
      return Mth.hsvToRgb(local3_2_m1f47769dd0d6f5b0 / 3.0F, 1.0F, 1.0F);
   }

   public boolean hurtEnemy(ItemStack arg0_m148daa5cb56c98e9, LivingEntity arg1_m148daa5cb56c98e9, LivingEntity arg2_m148daa5cb56c98e9) {
      return false;
   }

   public DataComponentMap components() {
      return this.components;
   }

   public final ItemStack getCraftingRemainder() {
      return this.craftingRemainingItem == null ? ItemStack.EMPTY : new ItemStack(this.craftingRemainingItem);
   }

   public static Item byId(int arg0_maa95e9b9975a24b4) {
      return BuiltInRegistries.ITEM.byId(arg0_maa95e9b9975a24b4);
   }

   public int getBarWidth(ItemStack arg0_ma4445a3422adaf04) {
      return Mth.clamp(Math.round(13.0F - arg0_ma4445a3422adaf04.getDamageValue() * 13.0F / arg0_ma4445a3422adaf04.getMaxDamage()), 0, 13);
   }

   public boolean useOnRelease(ItemStack arg0_m84cb36fd9d9179c3) {
      return false;
   }

   public void inventoryTick(
      ItemStack arg0_m444e8668921ff95b, Level arg1_m444e8668921ff95b, Entity arg2_m444e8668921ff95b, int arg3_m444e8668921ff95b, boolean arg4_m444e8668921ff95b
   ) {
   }

   public int getDefaultMaxStackSize() {
      return this.components.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
   }

   public ItemUseAnimation getUseAnimation(ItemStack arg0_md9feedf22aa1924a) {
      Consumable local2_1_md9feedf22aa1924a = arg0_md9feedf22aa1924a.get(DataComponents.CONSUMABLE);
      return local2_1_md9feedf22aa1924a != null ? local2_1_md9feedf22aa1924a.animation() : ItemUseAnimation.NONE;
   }

   public int getUseDuration(ItemStack arg0_m45eb3836de701121, LivingEntity arg1_m45eb3836de701121) {
      Consumable local3_1_m45eb3836de701121 = arg0_m45eb3836de701121.get(DataComponents.CONSUMABLE);
      return local3_1_m45eb3836de701121 != null ? local3_1_m45eb3836de701121.consumeTicks() : 0;
   }

   public void onUseTick(Level arg0_m82f96f83a47ffe87, LivingEntity arg1_m82f96f83a47ffe87, ItemStack arg2_m82f96f83a47ffe87, int arg3_m82f96f83a47ffe87) {
   }

   public boolean canFitInsideContainerItems() {
      return true;
   }

   public boolean canAttackBlock(
      BlockState arg0_mcf403bbd3e24a3e4, Level arg1_mcf403bbd3e24a3e4, BlockPos arg2_mcf403bbd3e24a3e4, Player arg3_mcf403bbd3e24a3e4
   ) {
      return true;
   }

   public boolean isFoil(ItemStack arg0_m8e6eb1f51175f39f) {
      return arg0_m8e6eb1f51175f39f.isEnchanted();
   }

   public void onDestroyed(ItemEntity arg0_m3406404f7e5ab813) {
   }

   public float getDestroySpeed(ItemStack arg0_m65c7057fac898d50, BlockState arg1_m65c7057fac898d50) {
      Tool local3_1_m65c7057fac898d50 = arg0_m65c7057fac898d50.get(DataComponents.TOOL);
      return local3_1_m65c7057fac898d50 != null ? local3_1_m65c7057fac898d50.getMiningSpeed(arg1_m65c7057fac898d50) : 1.0F;
   }

   public void appendHoverText(
      ItemStack arg0_m0ad6c85f22922d12, Item.TooltipContext arg1_m0ad6c85f22922d12, List<Component> arg2_m0ad6c85f22922d12, TooltipFlag arg3_m0ad6c85f22922d12
   ) {
   }

   public boolean overrideStackedOnOther(
      ItemStack arg0_m4b099559f4fa4306, Slot arg1_m4b099559f4fa4306, ClickAction arg2_m4b099559f4fa4306, Player arg3_m4b099559f4fa4306
   ) {
      return false;
   }

   protected static BlockHitResult getPlayerPOVHitResult(Level arg0_mab5a52f9d4c8df6e, Player arg1_mab5a52f9d4c8df6e, ClipContext.Fluid arg2_mab5a52f9d4c8df6e) {
      Vec3 local3_1_mab5a52f9d4c8df6e = arg1_mab5a52f9d4c8df6e.getEyePosition();
      Vec3 local4_2_mab5a52f9d4c8df6e = local3_1_mab5a52f9d4c8df6e.add(
         arg1_mab5a52f9d4c8df6e.calculateViewVector(arg1_mab5a52f9d4c8df6e.getXRot(), arg1_mab5a52f9d4c8df6e.getYRot())
            .scale(arg1_mab5a52f9d4c8df6e.blockInteractionRange())
      );
      return arg0_mab5a52f9d4c8df6e.clip(
         new ClipContext(local3_1_mab5a52f9d4c8df6e, local4_2_mab5a52f9d4c8df6e, ClipContext.Block.OUTLINE, arg2_mab5a52f9d4c8df6e, arg1_mab5a52f9d4c8df6e)
      );
   }

   public void onCraftedPostProcess(ItemStack arg0_m5390020fe125fb06, Level arg1_m5390020fe125fb06) {
   }

   public void onCraftedBy(ItemStack arg0_m8827da0022bb530a, Level arg1_m8827da0022bb530a, Player arg2_m8827da0022bb530a) {
      this.onCraftedPostProcess(arg0_m8827da0022bb530a, arg1_m8827da0022bb530a);
   }

   public Item(Item.Properties arg0_m49f69783c9ff5cdc) {
      this.descriptionId = arg0_m49f69783c9ff5cdc.effectiveDescriptionId();
      this.components = arg0_m49f69783c9ff5cdc.buildAndValidateComponents(Component.translatable(this.descriptionId), arg0_m49f69783c9ff5cdc.effectiveModel());
      this.craftingRemainingItem = arg0_m49f69783c9ff5cdc.craftingRemainingItem;
      this.requiredFeatures = arg0_m49f69783c9ff5cdc.requiredFeatures;
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         String local2_1_m49f69783c9ff5cdc = this.getClass().getSimpleName();
         if (!local2_1_m49f69783c9ff5cdc.endsWith("Item")) {
            LOGGER.error("Item classes should end with Item and {} doesn't.", local2_1_m49f69783c9ff5cdc);
         }
      }
   }

   public float getAttackDamageBonus(Entity arg0_me2d62b5983784920, float arg1_me2d62b5983784920, DamageSource arg2_me2d62b5983784920) {
      return 0.0F;
   }

   public InteractionResult interactLivingEntity(
      ItemStack arg0_maad35e4850ff229e, Player arg1_maad35e4850ff229e, LivingEntity arg2_maad35e4850ff229e, InteractionHand arg3_maad35e4850ff229e
   ) {
      return InteractionResult.PASS;
   }

   public Optional<TooltipComponent> getTooltipImage(ItemStack arg0_m18c6fe87f7ab81ff) {
      return Optional.empty();
   }

   @Override
   public Item asItem() {
      return this;
   }

   public Component getName(ItemStack arg0_m5f4276844cca85ca) {
      return arg0_m5f4276844cca85ca.getComponents().getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY);
   }

   public static class Properties {
      private static final DependantName<Item, String> BLOCK_DESCRIPTION_ID = arg0_m063c7c111681ea53 -> Util.makeDescriptionId(
         "block", arg0_m063c7c111681ea53.location()
      );
      private static final DependantName<Item, String> ITEM_DESCRIPTION_ID = arg0_mf748dabc0959c720 -> Util.makeDescriptionId(
         "item", arg0_mf748dabc0959c720.location()
      );
      private final DataComponentMap.Builder components = DataComponentMap.builder().addAll(DataComponents.COMMON_ITEM_COMPONENTS);
      @Nullable
      Item craftingRemainingItem;
      FeatureFlagSet requiredFeatures = FeatureFlags.VANILLA_SET;
      @Nullable
      private ResourceKey<Item> id;
      private DependantName<Item, String> descriptionId = ITEM_DESCRIPTION_ID;
      private DependantName<Item, ResourceLocation> model = ResourceKey::location;

      public Item.Properties fireResistant() {
         return this.component(DataComponents.DAMAGE_RESISTANT, new DamageResistant(DamageTypeTags.IS_FIRE));
      }

      public Item.Properties repairable(Item arg0_mfa756138efbacb10) {
         return this.component(DataComponents.REPAIRABLE, new Repairable(HolderSet.direct(arg0_mfa756138efbacb10.builtInRegistryHolder())));
      }

      public Item.Properties setId(ResourceKey<Item> arg0_m36dd1365f32fb501) {
         this.id = arg0_m36dd1365f32fb501;
         return this;
      }

      public Item.Properties useBlockDescriptionPrefix() {
         this.descriptionId = BLOCK_DESCRIPTION_ID;
         return this;
      }

      public Item.Properties repairable(TagKey<Item> arg0_m15d06524628a3b3b) {
         HolderGetter<Item> local2_1_m15d06524628a3b3b = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.ITEM);
         return this.component(DataComponents.REPAIRABLE, new Repairable(local2_1_m15d06524628a3b3b.getOrThrow(arg0_m15d06524628a3b3b)));
      }

      public Item.Properties useCooldown(float arg0_m4f1f1796645a0d1f) {
         return this.component(DataComponents.USE_COOLDOWN, new UseCooldown(arg0_m4f1f1796645a0d1f));
      }

      public Item.Properties requiredFeatures(FeatureFlag... arg0_m983c02c9e14f3fb2) {
         this.requiredFeatures = FeatureFlags.REGISTRY.subset(arg0_m983c02c9e14f3fb2);
         return this;
      }

      public Item.Properties overrideDescription(String arg0_mf62aadfee0d4a491) {
         this.descriptionId = DependantName.fixed(arg0_mf62aadfee0d4a491);
         return this;
      }

      public Item.Properties attributes(ItemAttributeModifiers arg0_m46aef9b5f5f83bf6) {
         return this.component(DataComponents.ATTRIBUTE_MODIFIERS, arg0_m46aef9b5f5f83bf6);
      }

      public Item.Properties food(FoodProperties arg0_mcfecfc461a37f15a) {
         return this.food(arg0_mcfecfc461a37f15a, Consumables.DEFAULT_FOOD);
      }

      public Item.Properties useItemDescriptionPrefix() {
         this.descriptionId = ITEM_DESCRIPTION_ID;
         return this;
      }

      public Item.Properties durability(int arg0_mdfc564500abb5671) {
         this.component(DataComponents.MAX_DAMAGE, arg0_mdfc564500abb5671);
         this.component(DataComponents.MAX_STACK_SIZE, 1);
         this.component(DataComponents.DAMAGE, 0);
         return this;
      }

      public Item.Properties enchantable(int arg0_m379c675e6a211e32) {
         return this.component(DataComponents.ENCHANTABLE, new Enchantable(arg0_m379c675e6a211e32));
      }

      public Item.Properties food(FoodProperties arg0_m33c2d73f1d2e4bec, Consumable arg1_m33c2d73f1d2e4bec) {
         return this.component(DataComponents.FOOD, arg0_m33c2d73f1d2e4bec).component(DataComponents.CONSUMABLE, arg1_m33c2d73f1d2e4bec);
      }

      protected String effectiveDescriptionId() {
         return this.descriptionId.get(Objects.requireNonNull(this.id, "Item id not set"));
      }

      public ResourceLocation effectiveModel() {
         return this.model.get(Objects.requireNonNull(this.id, "Item id not set"));
      }

      public Item.Properties equippable(EquipmentSlot arg0_m923ce9722487ce5c) {
         return this.component(DataComponents.EQUIPPABLE, Equippable.builder(arg0_m923ce9722487ce5c).build());
      }

      public Item.Properties stacksTo(int arg0_ma46f6acc642c9b64) {
         return this.component(DataComponents.MAX_STACK_SIZE, arg0_ma46f6acc642c9b64);
      }

      public <T> Item.Properties component(DataComponentType<T> arg0_mccb70dc1d96f1539, T arg1_mccb70dc1d96f1539) {
         this.components.set(arg0_mccb70dc1d96f1539, arg1_mccb70dc1d96f1539);
         return this;
      }

      public Item.Properties rarity(Rarity arg0_m78c2c6748d28c2cf) {
         return this.component(DataComponents.RARITY, arg0_m78c2c6748d28c2cf);
      }

      public Item.Properties equippableUnswappable(EquipmentSlot arg0_mf048c286876ccc81) {
         return this.component(DataComponents.EQUIPPABLE, Equippable.builder(arg0_mf048c286876ccc81).setSwappable(false).build());
      }

      public Item.Properties jukeboxPlayable(ResourceKey<JukeboxSong> arg0_m44a1ef5f82fbdd98) {
         return this.component(DataComponents.JUKEBOX_PLAYABLE, new JukeboxPlayable(new EitherHolder<>(arg0_m44a1ef5f82fbdd98), true));
      }

      public Item.Properties usingConvertsTo(Item arg0_mfad0ebe8aee72414) {
         return this.component(DataComponents.USE_REMAINDER, new UseRemainder(new ItemStack(arg0_mfad0ebe8aee72414)));
      }

      public Item.Properties craftRemainder(Item arg0_m1c98c21a303c870c) {
         this.craftingRemainingItem = arg0_m1c98c21a303c870c;
         return this;
      }

      DataComponentMap buildAndValidateComponents(Component arg0_m022586dfa682cee7, ResourceLocation arg1_m022586dfa682cee7) {
         DataComponentMap local3_1_m022586dfa682cee7 = this.components
            .set(DataComponents.ITEM_NAME, arg0_m022586dfa682cee7)
            .set(DataComponents.ITEM_MODEL, arg1_m022586dfa682cee7)
            .build();
         if (local3_1_m022586dfa682cee7.has(DataComponents.DAMAGE) && local3_1_m022586dfa682cee7.getOrDefault(DataComponents.MAX_STACK_SIZE, 1) > 1) {
            throw new IllegalStateException("Item cannot have both durability and be stackable");
         } else {
            return local3_1_m022586dfa682cee7;
         }
      }
   }

   public interface TooltipContext {
      Item.TooltipContext EMPTY = new Item.TooltipContext() {
         @Nullable
         @Override
         public MapItemSavedData mapData(MapId var1) {
            return null;
         }

         @Override
         public float tickRate() {
            return 20.0F;
         }

         @Nullable
         @Override
         public HolderLookup.Provider registries() {
            return null;
         }
      };

      float tickRate();

      @Nullable
      MapItemSavedData mapData(MapId var1);

      @Nullable
      HolderLookup.Provider registries();

      static Item.TooltipContext of(@Nullable final Level var0) {
         return var0 == null ? EMPTY : new Item.TooltipContext() {
            @Override
            public HolderLookup.Provider registries() {
               return var0.registryAccess();
            }

            @Override
            public float tickRate() {
               return var0.tickRateManager().tickrate();
            }

            @Override
            public MapItemSavedData mapData(MapId var1) {
               return var0.getMapData(var1);
            }
         };
      }

      static Item.TooltipContext of(final HolderLookup.Provider var0) {
         return new Item.TooltipContext() {
            @Nullable
            @Override
            public MapItemSavedData mapData(MapId var1) {
               return null;
            }

            @Override
            public float tickRate() {
               return 20.0F;
            }

            @Override
            public HolderLookup.Provider registries() {
               return var0;
            }
         };
      }
   }
}
