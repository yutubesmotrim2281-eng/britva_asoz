package net.minecraft.world.item;

import baritone.api.utils.accessor.IItemStack;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.DataResult.Error;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.NullOps;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.DamageResistant;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.saveddata.maps.MapId;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.slf4j.Logger;

public final class ItemStack implements DataComponentHolder, IItemStack {
   private static final List<Component> OP_NBT_WARNING = List.of(
      Component.translatable("item.op_warning.line1").withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
      Component.translatable("item.op_warning.line2").withStyle(ChatFormatting.RED),
      Component.translatable("item.op_warning.line3").withStyle(ChatFormatting.RED)
   );
   public static final Codec<ItemStack> CODEC = Codec.lazyInitialized(
      () -> RecordCodecBuilder.create(
         arg0_me8989fc1b9d01b59 -> arg0_me8989fc1b9d01b59.group(
               Item.CODEC.fieldOf("id").forGetter(ItemStack::getItemHolder),
               ExtraCodecs.intRange(1, 99).fieldOf("count").orElse(1).forGetter(ItemStack::getCount),
               DataComponentPatch.CODEC
                  .optionalFieldOf("components", DataComponentPatch.EMPTY)
                  .forGetter(arg0_mb73032503a04d0e4 -> arg0_mb73032503a04d0e4.components.asPatch())
            )
            .apply(arg0_me8989fc1b9d01b59, ItemStack::new)
      )
   );
   public static final Codec<ItemStack> SINGLE_ITEM_CODEC = Codec.lazyInitialized(
      () -> RecordCodecBuilder.create(
         arg0_m475bfff7741c0c82 -> arg0_m475bfff7741c0c82.group(
               Item.CODEC.fieldOf("id").forGetter(ItemStack::getItemHolder),
               DataComponentPatch.CODEC
                  .optionalFieldOf("components", DataComponentPatch.EMPTY)
                  .forGetter(arg0_m04c7ccb3b2e69449 -> arg0_m04c7ccb3b2e69449.components.asPatch())
            )
            .apply(arg0_m475bfff7741c0c82, (arg0_mb8bd3d930abcd97f, arg1_mb8bd3d930abcd97f) -> new ItemStack(arg0_mb8bd3d930abcd97f, 1, arg1_mb8bd3d930abcd97f))
      )
   );
   private int baritoneHash;
   public static final Codec<ItemStack> STRICT_CODEC = CODEC.validate(ItemStack::validateStrict);
   public static final Codec<ItemStack> STRICT_SINGLE_ITEM_CODEC = SINGLE_ITEM_CODEC.validate(ItemStack::validateStrict);
   public static final Codec<ItemStack> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC)
      .xmap(
         arg0_mbe205f1d2204ee81 -> arg0_mbe205f1d2204ee81.orElse(ItemStack.EMPTY),
         arg0_m397025459c9ed013 -> arg0_m397025459c9ed013.isEmpty() ? Optional.empty() : Optional.of(arg0_m397025459c9ed013)
      );
   public static final Codec<ItemStack> SIMPLE_ITEM_CODEC = Item.CODEC.xmap(ItemStack::new, ItemStack::getItemHolder);
   public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> OPTIONAL_STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, ItemStack>() {
      private static final StreamCodec<RegistryFriendlyByteBuf, Holder<Item>> ITEM_STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.ITEM);

      public void encode(RegistryFriendlyByteBuf arg0_m017f26fa214016dd, ItemStack arg1_m017f26fa214016dd) {
         if (arg1_m017f26fa214016dd.isEmpty()) {
            arg0_m017f26fa214016dd.writeVarInt(0);
         } else {
            arg0_m017f26fa214016dd.writeVarInt(arg1_m017f26fa214016dd.getCount());
            ITEM_STREAM_CODEC.encode(arg0_m017f26fa214016dd, arg1_m017f26fa214016dd.getItemHolder());
            DataComponentPatch.STREAM_CODEC.encode(arg0_m017f26fa214016dd, arg1_m017f26fa214016dd.components.asPatch());
         }
      }

      public ItemStack decode(RegistryFriendlyByteBuf arg0_m6bc1dcc18f8899c9) {
         int local2_1_m6bc1dcc18f8899c9 = arg0_m6bc1dcc18f8899c9.readVarInt();
         if (local2_1_m6bc1dcc18f8899c9 <= 0) {
            return ItemStack.EMPTY;
         }

         Holder<Item> local3_3_m6bc1dcc18f8899c9 = ITEM_STREAM_CODEC.decode(arg0_m6bc1dcc18f8899c9);
         DataComponentPatch local4_4_m6bc1dcc18f8899c9 = DataComponentPatch.STREAM_CODEC.decode(arg0_m6bc1dcc18f8899c9);
         return new ItemStack(local3_3_m6bc1dcc18f8899c9, local2_1_m6bc1dcc18f8899c9, local4_4_m6bc1dcc18f8899c9);
      }
   };
   public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, ItemStack>() {
      public void encode(RegistryFriendlyByteBuf var1, ItemStack var2) {
         if (var2.isEmpty()) {
            throw new EncoderException("Empty ItemStack not allowed");
         }

         ItemStack.OPTIONAL_STREAM_CODEC.encode(var1, var2);
      }

      public ItemStack decode(RegistryFriendlyByteBuf var1) {
         ItemStack var2 = ItemStack.OPTIONAL_STREAM_CODEC.decode(var1);
         if (var2.isEmpty()) {
            throw new DecoderException("Empty ItemStack not allowed");
         } else {
            return var2;
         }
      }
   };
   public static final StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> OPTIONAL_LIST_STREAM_CODEC = OPTIONAL_STREAM_CODEC.apply(
      ByteBufCodecs.collection(NonNullList::createWithCapacity)
   );
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final ItemStack EMPTY = new ItemStack((Void)null);
   private static final Component DISABLED_ITEM_TOOLTIP = Component.translatable("item.disabled").withStyle(ChatFormatting.RED);
   private int count;
   private int popTime;
   @Nullable
   @Deprecated
   private final Item item;
   final PatchedDataComponentMap components;
   @Nullable
   private Entity entityRepresentation;

   public static int hashItemAndComponents(@Nullable ItemStack arg0_mc2b07141cd0ac81d) {
      if (arg0_mc2b07141cd0ac81d != null) {
         int local1_1_mc2b07141cd0ac81d = 31 + arg0_mc2b07141cd0ac81d.getItem().hashCode();
         return 31 * local1_1_mc2b07141cd0ac81d + arg0_mc2b07141cd0ac81d.getComponents().hashCode();
      } else {
         return 0;
      }
   }

   public void enchant(Holder<Enchantment> arg0_mf5d131dbcf210eb7, int arg1_mf5d131dbcf210eb7) {
      EnchantmentHelper.updateEnchantments(this, arg2_m9621dfda70871ece -> arg2_m9621dfda70871ece.upgrade(arg0_mf5d131dbcf210eb7, arg1_mf5d131dbcf210eb7));
   }

   public int getMaxDamage() {
      return this.getOrDefault(DataComponents.MAX_DAMAGE, 0);
   }

   public ItemStack split(int arg0_mfd0d41116d815182) {
      int local2_1_mfd0d41116d815182 = Math.min(arg0_mfd0d41116d815182, this.getCount());
      ItemStack local3_2_mfd0d41116d815182 = this.copyWithCount(local2_1_mfd0d41116d815182);
      this.shrink(local2_1_mfd0d41116d815182);
      return local3_2_mfd0d41116d815182;
   }

   public int getMaxStackSize() {
      return this.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
   }

   private void addModifierTooltip(
      Consumer<Component> arg0_m0a1638b7e113e1b9,
      @Nullable Player arg1_m0a1638b7e113e1b9,
      Holder<Attribute> arg2_m0a1638b7e113e1b9,
      AttributeModifier arg3_m0a1638b7e113e1b9
   ) {
      double local5_1_m0a1638b7e113e1b9 = arg3_m0a1638b7e113e1b9.amount();
      boolean local7_2_m0a1638b7e113e1b9 = false;
      if (arg1_m0a1638b7e113e1b9 != null) {
         if (arg3_m0a1638b7e113e1b9.is(Item.BASE_ATTACK_DAMAGE_ID)) {
            local5_1_m0a1638b7e113e1b9 += arg1_m0a1638b7e113e1b9.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
            local7_2_m0a1638b7e113e1b9 = true;
         } else if (arg3_m0a1638b7e113e1b9.is(Item.BASE_ATTACK_SPEED_ID)) {
            local5_1_m0a1638b7e113e1b9 += arg1_m0a1638b7e113e1b9.getAttributeBaseValue(Attributes.ATTACK_SPEED);
            local7_2_m0a1638b7e113e1b9 = true;
         }
      }

      double local8_6_m0a1638b7e113e1b9;
      if (arg3_m0a1638b7e113e1b9.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE
         || arg3_m0a1638b7e113e1b9.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
         local8_6_m0a1638b7e113e1b9 = local5_1_m0a1638b7e113e1b9 * 100.0;
      } else if (arg2_m0a1638b7e113e1b9.is(Attributes.KNOCKBACK_RESISTANCE)) {
         local8_6_m0a1638b7e113e1b9 = local5_1_m0a1638b7e113e1b9 * 10.0;
      } else {
         local8_6_m0a1638b7e113e1b9 = local5_1_m0a1638b7e113e1b9;
      }

      if (local7_2_m0a1638b7e113e1b9) {
         arg0_m0a1638b7e113e1b9.accept(
            CommonComponents.space()
               .append(
                  Component.translatable(
                     "attribute.modifier.equals." + arg3_m0a1638b7e113e1b9.operation().id(),
                     ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(local8_6_m0a1638b7e113e1b9),
                     Component.translatable(arg2_m0a1638b7e113e1b9.value().getDescriptionId())
                  )
               )
               .withStyle(ChatFormatting.DARK_GREEN)
         );
      } else if (local5_1_m0a1638b7e113e1b9 > 0.0) {
         arg0_m0a1638b7e113e1b9.accept(
            Component.translatable(
                  "attribute.modifier.plus." + arg3_m0a1638b7e113e1b9.operation().id(),
                  ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(local8_6_m0a1638b7e113e1b9),
                  Component.translatable(arg2_m0a1638b7e113e1b9.value().getDescriptionId())
               )
               .withStyle(arg2_m0a1638b7e113e1b9.value().getStyle(true))
         );
      } else if (local5_1_m0a1638b7e113e1b9 < 0.0) {
         arg0_m0a1638b7e113e1b9.accept(
            Component.translatable(
                  "attribute.modifier.take." + arg3_m0a1638b7e113e1b9.operation().id(),
                  ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(-local8_6_m0a1638b7e113e1b9),
                  Component.translatable(arg2_m0a1638b7e113e1b9.value().getDescriptionId())
               )
               .withStyle(arg2_m0a1638b7e113e1b9.value().getStyle(false))
         );
      }
   }

   private void recalculateHash() {
      this.baritoneHash = this.item == null ? -1 : this.item.hashCode() + this.getDamageValue();
   }

   public ItemStack finishUsingItem(Level arg0_m524f0332d26a08d1, LivingEntity arg1_m524f0332d26a08d1) {
      ItemStack local3_1_m524f0332d26a08d1 = this.copy();
      ItemStack local4_2_m524f0332d26a08d1 = this.getItem().finishUsingItem(this, arg0_m524f0332d26a08d1, arg1_m524f0332d26a08d1);
      return local4_2_m524f0332d26a08d1.applyAfterUseComponentSideEffects(arg1_m524f0332d26a08d1, local3_1_m524f0332d26a08d1);
   }

   public boolean useOnRelease() {
      return this.getItem().useOnRelease(this);
   }

   public boolean is(Holder<Item> arg0_ma2335c0ab6a96274) {
      return this.getItem().builtInRegistryHolder() == arg0_ma2335c0ab6a96274;
   }

   public void forEachModifier(EquipmentSlot arg0_m4aa802d00c9688c5, BiConsumer<Holder<Attribute>, AttributeModifier> arg1_m4aa802d00c9688c5) {
      ItemAttributeModifiers local3_1_m4aa802d00c9688c5 = this.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
      local3_1_m4aa802d00c9688c5.forEach(arg0_m4aa802d00c9688c5, arg1_m4aa802d00c9688c5);
      EnchantmentHelper.forEachModifier(this, arg0_m4aa802d00c9688c5, arg1_m4aa802d00c9688c5);
   }

   @Deprecated
   public static int hashStackList(List<ItemStack> arg0_mbbcf69cad0884594) {
      int local1_1_mbbcf69cad0884594 = 0;

      for (ItemStack local3_3_mbbcf69cad0884594 : arg0_mbbcf69cad0884594) {
         local1_1_mbbcf69cad0884594 = local1_1_mbbcf69cad0884594 * 31 + hashItemAndComponents(local3_3_mbbcf69cad0884594);
      }

      return local1_1_mbbcf69cad0884594;
   }

   public ItemStack(ItemLike arg0_m443251f4be3a75aa) {
      this(arg0_m443251f4be3a75aa, 1);
   }

   @Override
   public DataComponentMap getComponents() {
      return !this.isEmpty() ? this.components : DataComponentMap.EMPTY;
   }

   public boolean overrideOtherStackedOnMe(
      ItemStack arg0_m43190037f00f4dc4,
      Slot arg1_m43190037f00f4dc4,
      ClickAction arg2_m43190037f00f4dc4,
      Player arg3_m43190037f00f4dc4,
      SlotAccess arg4_m43190037f00f4dc4
   ) {
      return this.getItem()
         .overrideOtherStackedOnMe(this, arg0_m43190037f00f4dc4, arg1_m43190037f00f4dc4, arg2_m43190037f00f4dc4, arg3_m43190037f00f4dc4, arg4_m43190037f00f4dc4);
   }

   public Component getStyledHoverName() {
      MutableComponent local1_1_m78bcfcb6a4763a38 = Component.empty().append(this.getHoverName()).withStyle(this.getRarity().color());
      if (this.has(DataComponents.CUSTOM_NAME)) {
         local1_1_m78bcfcb6a4763a38.withStyle(ChatFormatting.ITALIC);
      }

      return local1_1_m78bcfcb6a4763a38;
   }

   public Tag save(HolderLookup.Provider arg0_mfa6978e5b5cc9dc8) {
      if (this.isEmpty()) {
         throw new IllegalStateException("Cannot encode empty ItemStack");
      } else {
         return CODEC.encodeStart(arg0_mfa6978e5b5cc9dc8.createSerializationContext(NbtOps.INSTANCE), this).getOrThrow();
      }
   }

   public boolean canBreakBlockInAdventureMode(BlockInWorld arg0_m7d1f890f5339494b) {
      AdventureModePredicate local2_1_m7d1f890f5339494b = this.get(DataComponents.CAN_BREAK);
      return local2_1_m7d1f890f5339494b != null && local2_1_m7d1f890f5339494b.test(arg0_m7d1f890f5339494b);
   }

   public void applyComponentsAndValidate(DataComponentPatch arg0_mf8c6822fad133f08) {
      DataComponentPatch local2_1_mf8c6822fad133f08 = this.components.asPatch();
      this.components.applyPatch(arg0_mf8c6822fad133f08);
      Optional<Error<ItemStack>> local3_2_mf8c6822fad133f08 = validateStrict(this).error();
      if (local3_2_mf8c6822fad133f08.isPresent()) {
         LOGGER.error("Failed to apply component patch '{}' to item: '{}'", arg0_mf8c6822fad133f08, local3_2_mf8c6822fad133f08.get().message());
         this.components.restorePatch(local2_1_mf8c6822fad133f08);
      } else {
         this.getItem().verifyComponentsAfterLoad(this);
      }
   }

   @Nullable
   public ItemFrame getFrame() {
      return this.entityRepresentation instanceof ItemFrame ? (ItemFrame)this.getEntityRepresentation() : null;
   }

   public boolean hasFoil() {
      Boolean local1_1_m999c4795c10432c9 = this.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
      return local1_1_m999c4795c10432c9 != null ? local1_1_m999c4795c10432c9 : this.getItem().isFoil(this);
   }

   public boolean isFramed() {
      return this.entityRepresentation instanceof ItemFrame;
   }

   public void hurtAndBreak(
      int arg0_m7799dfe64f9dc62d, ServerLevel arg1_m7799dfe64f9dc62d, @Nullable ServerPlayer arg2_m7799dfe64f9dc62d, Consumer<Item> arg3_m7799dfe64f9dc62d
   ) {
      int local5_1_m7799dfe64f9dc62d = this.processDurabilityChange(arg0_m7799dfe64f9dc62d, arg1_m7799dfe64f9dc62d, arg2_m7799dfe64f9dc62d);
      if (local5_1_m7799dfe64f9dc62d != 0) {
         this.applyDamage(this.getDamageValue() + local5_1_m7799dfe64f9dc62d, arg2_m7799dfe64f9dc62d, arg3_m7799dfe64f9dc62d);
      }
   }

   public void setDamageValue(int arg0_m7b721338f1638b72) {
      this.set(DataComponents.DAMAGE, Mth.clamp(arg0_m7b721338f1638b72, 0, this.getMaxDamage()));
      this.recalculateHash();
   }

   private <T extends TooltipProvider> void addToTooltip(
      DataComponentType<T> arg0_m64e1e8fdf707af71,
      Item.TooltipContext arg1_m64e1e8fdf707af71,
      Consumer<Component> arg2_m64e1e8fdf707af71,
      TooltipFlag arg3_m64e1e8fdf707af71
   ) {
      T local5_1_m64e1e8fdf707af71 = (T)this.get(arg0_m64e1e8fdf707af71);
      if (local5_1_m64e1e8fdf707af71 != null) {
         local5_1_m64e1e8fdf707af71.addToTooltip(arg1_m64e1e8fdf707af71, arg2_m64e1e8fdf707af71, arg3_m64e1e8fdf707af71);
      }
   }

   public void grow(int arg0_mca227b2c569e1bf5) {
      this.setCount(this.getCount() + arg0_mca227b2c569e1bf5);
   }

   public static boolean matches(ItemStack arg0_m4c0d7a745e1fff2d, ItemStack arg1_m4c0d7a745e1fff2d) {
      if (arg0_m4c0d7a745e1fff2d == arg1_m4c0d7a745e1fff2d) {
         return true;
      } else {
         return arg0_m4c0d7a745e1fff2d.getCount() != arg1_m4c0d7a745e1fff2d.getCount()
            ? false
            : isSameItemSameComponents(arg0_m4c0d7a745e1fff2d, arg1_m4c0d7a745e1fff2d);
      }
   }

   public InteractionResult use(Level arg0_m525d665e75ec95e5, Player arg1_m525d665e75ec95e5, InteractionHand arg2_m525d665e75ec95e5) {
      ItemStack local4_1_m525d665e75ec95e5 = this.copy();
      boolean local5_4_m525d665e75ec95e5 = this.getUseDuration(arg1_m525d665e75ec95e5) <= 0;
      InteractionResult local6_5_m525d665e75ec95e5 = this.getItem().use(arg0_m525d665e75ec95e5, arg1_m525d665e75ec95e5, arg2_m525d665e75ec95e5);
      return local5_4_m525d665e75ec95e5 && local6_5_m525d665e75ec95e5 instanceof InteractionResult.Success local7_6_m525d665e75ec95e5
         ? local7_6_m525d665e75ec95e5.heldItemTransformedTo(
            local7_6_m525d665e75ec95e5.heldItemTransformedTo() == null
               ? this.applyAfterUseComponentSideEffects(arg1_m525d665e75ec95e5, local4_1_m525d665e75ec95e5)
               : local7_6_m525d665e75ec95e5.heldItemTransformedTo().applyAfterUseComponentSideEffects(arg1_m525d665e75ec95e5, local4_1_m525d665e75ec95e5)
         )
         : local6_5_m525d665e75ec95e5;
   }

   public void mineBlock(Level arg0_m80f5c6ff8bc642e0, BlockState arg1_m80f5c6ff8bc642e0, BlockPos arg2_m80f5c6ff8bc642e0, Player arg3_m80f5c6ff8bc642e0) {
      Item local5_1_m80f5c6ff8bc642e0 = this.getItem();
      if (local5_1_m80f5c6ff8bc642e0.mineBlock(this, arg0_m80f5c6ff8bc642e0, arg1_m80f5c6ff8bc642e0, arg2_m80f5c6ff8bc642e0, arg3_m80f5c6ff8bc642e0)) {
         arg3_m80f5c6ff8bc642e0.awardStat(Stats.ITEM_USED.get(local5_1_m80f5c6ff8bc642e0));
      }
   }

   @Nullable
   public Component getCustomName() {
      Component local1_1_m9975029ba03ad4c4 = this.get(DataComponents.CUSTOM_NAME);
      if (local1_1_m9975029ba03ad4c4 != null) {
         return local1_1_m9975029ba03ad4c4;
      }

      WrittenBookContent local2_3_m9975029ba03ad4c4 = this.get(DataComponents.WRITTEN_BOOK_CONTENT);
      if (local2_3_m9975029ba03ad4c4 != null) {
         String local3_4_m9975029ba03ad4c4 = local2_3_m9975029ba03ad4c4.title().raw();
         if (!StringUtil.isBlank(local3_4_m9975029ba03ad4c4)) {
            return Component.literal(local3_4_m9975029ba03ad4c4);
         }
      }

      return null;
   }

   public void hurtAndBreak(int arg0_m09a4331acf21154e, LivingEntity arg1_m09a4331acf21154e, EquipmentSlot arg2_m09a4331acf21154e) {
      if (arg1_m09a4331acf21154e.level() instanceof ServerLevel local4_1_m09a4331acf21154e) {
         this.hurtAndBreak(
            arg0_m09a4331acf21154e,
            local4_1_m09a4331acf21154e,
            arg1_m09a4331acf21154e instanceof ServerPlayer local5_2_m09a4331acf21154e ? local5_2_m09a4331acf21154e : null,
            arg2_m69cb7e56c3e452e2 -> arg1_m09a4331acf21154e.onEquippedItemBroken(arg2_m69cb7e56c3e452e2, arg2_m09a4331acf21154e)
         );
      }
   }

   public void inventoryTick(Level arg0_m119ead3734524b82, Entity arg1_m119ead3734524b82, int arg2_m119ead3734524b82, boolean arg3_m119ead3734524b82) {
      if (this.popTime > 0) {
         this.popTime--;
      }

      if (this.getItem() != null) {
         this.getItem().inventoryTick(this, arg0_m119ead3734524b82, arg1_m119ead3734524b82, arg2_m119ead3734524b82, arg3_m119ead3734524b82);
      }
   }

   public boolean is(TagKey<Item> arg0_m4ddea448c92e4649) {
      return this.getItem().builtInRegistryHolder().is(arg0_m4ddea448c92e4649);
   }

   public void releaseUsing(Level arg0_m5da2b70391169ae4, LivingEntity arg1_m5da2b70391169ae4, int arg2_m5da2b70391169ae4) {
      ItemStack local4_1_m5da2b70391169ae4 = this.copy();
      if (this.getItem().releaseUsing(this, arg0_m5da2b70391169ae4, arg1_m5da2b70391169ae4, arg2_m5da2b70391169ae4)) {
         ItemStack local5_2_m5da2b70391169ae4 = this.applyAfterUseComponentSideEffects(arg1_m5da2b70391169ae4, local4_1_m5da2b70391169ae4);
         if (local5_2_m5da2b70391169ae4 != this) {
            arg1_m5da2b70391169ae4.setItemInHand(arg1_m5da2b70391169ae4.getUsedItemHand(), local5_2_m5da2b70391169ae4);
         }
      }
   }

   @Override
   public String toString() {
      return this.getCount() + " " + this.getItem();
   }

   public void applyComponents(DataComponentMap arg0_mea6e76744f2d44e4) {
      this.components.setAll(arg0_mea6e76744f2d44e4);
      this.getItem().verifyComponentsAfterLoad(this);
   }

   public void applyComponents(DataComponentPatch arg0_ma85cc404e5ce2552) {
      this.components.applyPatch(arg0_ma85cc404e5ce2552);
      this.getItem().verifyComponentsAfterLoad(this);
   }

   public ItemStack(Holder<Item> arg0_m80e77d5556941de0, int arg1_m80e77d5556941de0) {
      this(arg0_m80e77d5556941de0.value(), arg1_m80e77d5556941de0);
   }

   public static DataResult<Unit> validateComponents(DataComponentMap arg0_m7e3d2175a10fde24) {
      if (arg0_m7e3d2175a10fde24.has(DataComponents.MAX_DAMAGE) && arg0_m7e3d2175a10fde24.getOrDefault(DataComponents.MAX_STACK_SIZE, 1) > 1) {
         return DataResult.error(() -> "Item cannot be both damageable and stackable");
      }

      ItemContainerContents local1_2_m7e3d2175a10fde24 = arg0_m7e3d2175a10fde24.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);

      for (ItemStack local3_4_m7e3d2175a10fde24 : local1_2_m7e3d2175a10fde24.nonEmptyItems()) {
         int local4_5_m7e3d2175a10fde24 = local3_4_m7e3d2175a10fde24.getCount();
         int local5_6_m7e3d2175a10fde24 = local3_4_m7e3d2175a10fde24.getMaxStackSize();
         if (local4_5_m7e3d2175a10fde24 > local5_6_m7e3d2175a10fde24) {
            return DataResult.error(() -> "Item stack with count of " + local4_5_m7e3d2175a10fde24 + " was larger than maximum: " + local5_6_m7e3d2175a10fde24);
         }
      }

      return DataResult.success(Unit.INSTANCE);
   }

   public void forEachModifier(EquipmentSlotGroup arg0_mf95f346e2b50a2b5, BiConsumer<Holder<Attribute>, AttributeModifier> arg1_mf95f346e2b50a2b5) {
      ItemAttributeModifiers local3_1_mf95f346e2b50a2b5 = this.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
      local3_1_mf95f346e2b50a2b5.forEach(arg0_mf95f346e2b50a2b5, arg1_mf95f346e2b50a2b5);
      EnchantmentHelper.forEachModifier(this, arg0_mf95f346e2b50a2b5, arg1_mf95f346e2b50a2b5);
   }

   public float getDestroySpeed(BlockState arg0_m8b6b450e17deefb0) {
      return this.getItem().getDestroySpeed(this, arg0_m8b6b450e17deefb0);
   }

   public int getBarColor() {
      return this.getItem().getBarColor(this);
   }

   public boolean is(HolderSet<Item> arg0_mb06a71f3ac57fd37) {
      return arg0_mb06a71f3ac57fd37.contains(this.getItemHolder());
   }

   public Component getDisplayName() {
      MutableComponent local1_1_md09d3082dd164910 = Component.empty().append(this.getHoverName());
      if (this.has(DataComponents.CUSTOM_NAME)) {
         local1_1_md09d3082dd164910.withStyle(ChatFormatting.ITALIC);
      }

      MutableComponent local2_3_md09d3082dd164910 = ComponentUtils.wrapInSquareBrackets(local1_1_md09d3082dd164910);
      if (!this.isEmpty()) {
         local2_3_md09d3082dd164910.withStyle(this.getRarity().color())
            .withStyle(
               arg0_mb2177f48674a7468 -> arg0_mb2177f48674a7468.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new HoverEvent.ItemStackInfo(this)))
            );
      }

      return local2_3_md09d3082dd164910;
   }

   @Override
   public int getBaritoneHash() {
      if (this.baritoneHash == 0) {
         this.recalculateHash();
      }

      return this.baritoneHash;
   }

   public Stream<TagKey<Item>> getTags() {
      return this.getItem().builtInRegistryHolder().tags();
   }

   public void limitSize(int arg0_m8d0ec5c46a846d61) {
      if (!this.isEmpty() && this.getCount() > arg0_m8d0ec5c46a846d61) {
         this.setCount(arg0_m8d0ec5c46a846d61);
      }
   }

   public void setEntityRepresentation(@Nullable Entity arg0_m6dea38f8bfc171d8) {
      if (!this.isEmpty()) {
         this.entityRepresentation = arg0_m6dea38f8bfc171d8;
      }
   }

   public ItemStack copyWithCount(int arg0_m22a01e2529d8b7f7) {
      if (this.isEmpty()) {
         return EMPTY;
      }

      ItemStack local2_2_m22a01e2529d8b7f7 = this.copy();
      local2_2_m22a01e2529d8b7f7.setCount(arg0_m22a01e2529d8b7f7);
      return local2_2_m22a01e2529d8b7f7;
   }

   private int processDurabilityChange(int arg0_m8aec21a099004367, ServerLevel arg1_m8aec21a099004367, @Nullable ServerPlayer arg2_m8aec21a099004367) {
      if (!this.isDamageableItem()) {
         return 0;
      } else if (arg2_m8aec21a099004367 != null && arg2_m8aec21a099004367.hasInfiniteMaterials()) {
         return 0;
      } else {
         return arg0_m8aec21a099004367 > 0
            ? EnchantmentHelper.processDurabilityChange(arg1_m8aec21a099004367, this, arg0_m8aec21a099004367)
            : arg0_m8aec21a099004367;
      }
   }

   public InteractionResult interactLivingEntity(Player arg0_m8522899ed6336222, LivingEntity arg1_m8522899ed6336222, InteractionHand arg2_m8522899ed6336222) {
      return this.getItem().interactLivingEntity(this, arg0_m8522899ed6336222, arg1_m8522899ed6336222, arg2_m8522899ed6336222);
   }

   public boolean isDamaged() {
      return this.isDamageableItem() && this.getDamageValue() > 0;
   }

   public Holder<Item> getItemHolder() {
      return this.getItem().builtInRegistryHolder();
   }

   public ItemStack copyAndClear() {
      if (this.isEmpty()) {
         return EMPTY;
      }

      ItemStack local1_2_m3469f4bd593c2cfa = this.copy();
      this.setCount(0);
      return local1_2_m3469f4bd593c2cfa;
   }

   public static Optional<ItemStack> parse(HolderLookup.Provider arg0_m36f1e7acf9939ffe, Tag arg1_m36f1e7acf9939ffe) {
      return CODEC.parse(arg0_m36f1e7acf9939ffe.createSerializationContext(NbtOps.INSTANCE), arg1_m36f1e7acf9939ffe)
         .resultOrPartial(arg0_m028d42e1701d9a11 -> LOGGER.error("Tried to load invalid item: '{}'", arg0_m028d42e1701d9a11));
   }

   public boolean isBroken() {
      return this.isDamageableItem() && this.getDamageValue() >= this.getMaxDamage();
   }

   public int getDamageValue() {
      return Mth.clamp(this.getOrDefault(DataComponents.DAMAGE, 0), 0, this.getMaxDamage());
   }

   public boolean isDamageableItem() {
      return this.has(DataComponents.MAX_DAMAGE) && !this.has(DataComponents.UNBREAKABLE) && this.has(DataComponents.DAMAGE);
   }

   public boolean overrideStackedOnOther(Slot arg0_m7c46cea43ce10c02, ClickAction arg1_m7c46cea43ce10c02, Player arg2_m7c46cea43ce10c02) {
      return this.getItem().overrideStackedOnOther(this, arg0_m7c46cea43ce10c02, arg1_m7c46cea43ce10c02, arg2_m7c46cea43ce10c02);
   }

   private void applyDamage(int arg0_m8c7787ac4dcbc271, @Nullable ServerPlayer arg1_m8c7787ac4dcbc271, Consumer<Item> arg2_m8c7787ac4dcbc271) {
      if (arg1_m8c7787ac4dcbc271 != null) {
         CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(arg1_m8c7787ac4dcbc271, this, arg0_m8c7787ac4dcbc271);
      }

      this.setDamageValue(arg0_m8c7787ac4dcbc271);
      if (this.isBroken()) {
         Item local4_2_m8c7787ac4dcbc271 = this.getItem();
         this.shrink(1);
         arg2_m8c7787ac4dcbc271.accept(local4_2_m8c7787ac4dcbc271);
      }
   }

   public int getCount() {
      return this.isEmpty() ? 0 : this.count;
   }

   public ItemStack(Holder<Item> arg0_mb9fdfb4b30dd5582) {
      this(arg0_mb9fdfb4b30dd5582.value(), 1);
   }

   @Nullable
   public <T> T update(DataComponentType<T> arg0_m36d2117ae8e45234, T arg1_m36d2117ae8e45234, UnaryOperator<T> arg2_m36d2117ae8e45234) {
      T local4_1_m36d2117ae8e45234 = this.getOrDefault(arg0_m36d2117ae8e45234, arg1_m36d2117ae8e45234);
      return this.set(arg0_m36d2117ae8e45234, arg2_m36d2117ae8e45234.apply(local4_1_m36d2117ae8e45234));
   }

   public void onDestroyed(ItemEntity arg0_mf39a42dfe7ad1f78) {
      this.getItem().onDestroyed(arg0_mf39a42dfe7ad1f78);
   }

   public boolean nextDamageWillBreak() {
      return this.isDamageableItem() && this.getDamageValue() >= this.getMaxDamage() - 1;
   }

   public ItemUseAnimation getUseAnimation() {
      return this.getItem().getUseAnimation(this);
   }

   public boolean isBarVisible() {
      return this.getItem().isBarVisible(this);
   }

   public List<Component> getTooltipLines(
      Item.TooltipContext arg0_ma6799debd05d4659, @Nullable Player arg1_ma6799debd05d4659, TooltipFlag arg2_ma6799debd05d4659
   ) {
      boolean local4_1_ma6799debd05d4659 = this.getItem().shouldPrintOpWarning(this, arg1_ma6799debd05d4659);
      if (!arg2_ma6799debd05d4659.isCreative() && this.has(DataComponents.HIDE_TOOLTIP)) {
         return local4_1_ma6799debd05d4659 ? OP_NBT_WARNING : List.of();
      }

      List<Component> local5_5_ma6799debd05d4659 = Lists.newArrayList();
      local5_5_ma6799debd05d4659.add(this.getStyledHoverName());
      if (!arg2_ma6799debd05d4659.isAdvanced() && !this.has(DataComponents.CUSTOM_NAME)) {
         MapId local6_6_ma6799debd05d4659 = this.get(DataComponents.MAP_ID);
         if (local6_6_ma6799debd05d4659 != null) {
            local5_5_ma6799debd05d4659.add(MapItem.getTooltipForId(local6_6_ma6799debd05d4659));
         }
      }

      Consumer<Component> local6_8_ma6799debd05d4659 = local5_5_ma6799debd05d4659::add;
      if (!this.has(DataComponents.HIDE_ADDITIONAL_TOOLTIP)) {
         this.getItem().appendHoverText(this, arg0_ma6799debd05d4659, local5_5_ma6799debd05d4659, arg2_ma6799debd05d4659);
      }

      this.addToTooltip(DataComponents.JUKEBOX_PLAYABLE, arg0_ma6799debd05d4659, local6_8_ma6799debd05d4659, arg2_ma6799debd05d4659);
      this.addToTooltip(DataComponents.TRIM, arg0_ma6799debd05d4659, local6_8_ma6799debd05d4659, arg2_ma6799debd05d4659);
      this.addToTooltip(DataComponents.STORED_ENCHANTMENTS, arg0_ma6799debd05d4659, local6_8_ma6799debd05d4659, arg2_ma6799debd05d4659);
      this.addToTooltip(DataComponents.ENCHANTMENTS, arg0_ma6799debd05d4659, local6_8_ma6799debd05d4659, arg2_ma6799debd05d4659);
      this.addToTooltip(DataComponents.DYED_COLOR, arg0_ma6799debd05d4659, local6_8_ma6799debd05d4659, arg2_ma6799debd05d4659);
      this.addToTooltip(DataComponents.LORE, arg0_ma6799debd05d4659, local6_8_ma6799debd05d4659, arg2_ma6799debd05d4659);
      this.addAttributeTooltips(local6_8_ma6799debd05d4659, arg1_ma6799debd05d4659);
      this.addToTooltip(DataComponents.UNBREAKABLE, arg0_ma6799debd05d4659, local6_8_ma6799debd05d4659, arg2_ma6799debd05d4659);
      this.addToTooltip(DataComponents.OMINOUS_BOTTLE_AMPLIFIER, arg0_ma6799debd05d4659, local6_8_ma6799debd05d4659, arg2_ma6799debd05d4659);
      this.addToTooltip(DataComponents.SUSPICIOUS_STEW_EFFECTS, arg0_ma6799debd05d4659, local6_8_ma6799debd05d4659, arg2_ma6799debd05d4659);
      AdventureModePredicate local7_10_ma6799debd05d4659 = this.get(DataComponents.CAN_BREAK);
      if (local7_10_ma6799debd05d4659 != null && local7_10_ma6799debd05d4659.showInTooltip()) {
         local6_8_ma6799debd05d4659.accept(CommonComponents.EMPTY);
         local6_8_ma6799debd05d4659.accept(AdventureModePredicate.CAN_BREAK_HEADER);
         local7_10_ma6799debd05d4659.addToTooltip(local6_8_ma6799debd05d4659);
      }

      AdventureModePredicate local8_12_ma6799debd05d4659 = this.get(DataComponents.CAN_PLACE_ON);
      if (local8_12_ma6799debd05d4659 != null && local8_12_ma6799debd05d4659.showInTooltip()) {
         local6_8_ma6799debd05d4659.accept(CommonComponents.EMPTY);
         local6_8_ma6799debd05d4659.accept(AdventureModePredicate.CAN_PLACE_HEADER);
         local8_12_ma6799debd05d4659.addToTooltip(local6_8_ma6799debd05d4659);
      }

      if (arg2_ma6799debd05d4659.isAdvanced()) {
         if (this.isDamaged()) {
            local5_5_ma6799debd05d4659.add(Component.translatable("item.durability", this.getMaxDamage() - this.getDamageValue(), this.getMaxDamage()));
         }

         local5_5_ma6799debd05d4659.add(Component.literal(BuiltInRegistries.ITEM.getKey(this.getItem()).toString()).withStyle(ChatFormatting.DARK_GRAY));
         int local9_15_ma6799debd05d4659 = this.components.size();
         if (local9_15_ma6799debd05d4659 > 0) {
            local5_5_ma6799debd05d4659.add(Component.translatable("item.components", local9_15_ma6799debd05d4659).withStyle(ChatFormatting.DARK_GRAY));
         }
      }

      if (arg1_ma6799debd05d4659 != null && !this.getItem().isEnabled(arg1_ma6799debd05d4659.level().enabledFeatures())) {
         local5_5_ma6799debd05d4659.add(DISABLED_ITEM_TOOLTIP);
      }

      if (local4_1_ma6799debd05d4659) {
         local5_5_ma6799debd05d4659.addAll(OP_NBT_WARNING);
      }

      return local5_5_ma6799debd05d4659;
   }

   public ItemStack consumeAndReturn(int arg0_m820b54d7e29182a6, @Nullable LivingEntity arg1_m820b54d7e29182a6) {
      ItemStack local3_1_m820b54d7e29182a6 = this.copyWithCount(arg0_m820b54d7e29182a6);
      this.consume(arg0_m820b54d7e29182a6, arg1_m820b54d7e29182a6);
      return local3_1_m820b54d7e29182a6;
   }

   public boolean is(Item arg0_ma48113b708e1bb56) {
      return this.getItem() == arg0_ma48113b708e1bb56;
   }

   public boolean hasNonDefault(DataComponentType<?> arg0_mbb9ae4f23daa012f) {
      return !this.isEmpty() && this.components.hasNonDefault(arg0_mbb9ae4f23daa012f);
   }

   public void onUseTick(Level arg0_m8764698b54676c46, LivingEntity arg1_m8764698b54676c46, int arg2_m8764698b54676c46) {
      Consumable local4_1_m8764698b54676c46 = this.get(DataComponents.CONSUMABLE);
      if (local4_1_m8764698b54676c46 != null && local4_1_m8764698b54676c46.shouldEmitParticlesAndSounds(arg2_m8764698b54676c46)) {
         local4_1_m8764698b54676c46.emitParticlesAndSounds(arg1_m8764698b54676c46.getRandom(), arg1_m8764698b54676c46, this, 5);
      }

      this.getItem().onUseTick(arg0_m8764698b54676c46, arg1_m8764698b54676c46, this, arg2_m8764698b54676c46);
   }

   public Optional<TooltipComponent> getTooltipImage() {
      return this.getItem().getTooltipImage(this);
   }

   public Item getItem() {
      return this.isEmpty() ? Items.AIR : this.item;
   }

   public boolean isStackable() {
      return this.getMaxStackSize() > 1 && (!this.isDamageableItem() || !this.isDamaged());
   }

   private ItemStack(ItemLike arg0_m12f3ed580398d945, int arg1_m12f3ed580398d945, PatchedDataComponentMap arg2_m12f3ed580398d945) {
      this.item = arg0_m12f3ed580398d945.asItem();
      this.count = arg1_m12f3ed580398d945;
      this.components = arg2_m12f3ed580398d945;
      this.getItem().verifyComponentsAfterLoad(this);
   }

   public boolean canPlaceOnBlockInAdventureMode(BlockInWorld arg0_mb1187ff082c5cfd3) {
      AdventureModePredicate local2_1_mb1187ff082c5cfd3 = this.get(DataComponents.CAN_PLACE_ON);
      return local2_1_mb1187ff082c5cfd3 != null && local2_1_mb1187ff082c5cfd3.test(arg0_mb1187ff082c5cfd3);
   }

   public ItemStack transmuteCopy(ItemLike arg0_m97991c5b22f7f3f8, int arg1_m97991c5b22f7f3f8) {
      return this.isEmpty() ? EMPTY : this.transmuteCopyIgnoreEmpty(arg0_m97991c5b22f7f3f8, arg1_m97991c5b22f7f3f8);
   }

   public boolean hurtEnemy(LivingEntity arg0_m71fd1951f9de7c39, LivingEntity arg1_m71fd1951f9de7c39) {
      Item local3_1_m71fd1951f9de7c39 = this.getItem();
      if (local3_1_m71fd1951f9de7c39.hurtEnemy(this, arg0_m71fd1951f9de7c39, arg1_m71fd1951f9de7c39)) {
         if (arg1_m71fd1951f9de7c39 instanceof Player local4_2_m71fd1951f9de7c39) {
            local4_2_m71fd1951f9de7c39.awardStat(Stats.ITEM_USED.get(local3_1_m71fd1951f9de7c39));
         }

         return true;
      } else {
         return false;
      }
   }

   @Deprecated
   public static boolean listMatches(List<ItemStack> arg0_mfd11cb68ba2c37f4, List<ItemStack> arg1_mfd11cb68ba2c37f4) {
      if (arg0_mfd11cb68ba2c37f4.size() != arg1_mfd11cb68ba2c37f4.size()) {
         return false;
      }

      for (int local2_2_mfd11cb68ba2c37f4 = 0; local2_2_mfd11cb68ba2c37f4 < arg0_mfd11cb68ba2c37f4.size(); local2_2_mfd11cb68ba2c37f4++) {
         if (!matches(arg0_mfd11cb68ba2c37f4.get(local2_2_mfd11cb68ba2c37f4), arg1_mfd11cb68ba2c37f4.get(local2_2_mfd11cb68ba2c37f4))) {
            return false;
         }
      }

      return true;
   }

   public boolean canBeHurtBy(DamageSource arg0_m06c6753c0ecd4470) {
      DamageResistant local2_1_m06c6753c0ecd4470 = this.get(DataComponents.DAMAGE_RESISTANT);
      return local2_1_m06c6753c0ecd4470 == null || !local2_1_m06c6753c0ecd4470.isResistantTo(arg0_m06c6753c0ecd4470);
   }

   public Component getHoverName() {
      Component local1_1_m3808a3ef025dcfab = this.getCustomName();
      return local1_1_m3808a3ef025dcfab != null ? local1_1_m3808a3ef025dcfab : this.getItemName();
   }

   public DataComponentPatch getComponentsPatch() {
      return !this.isEmpty() ? this.components.asPatch() : DataComponentPatch.EMPTY;
   }

   public static StreamCodec<RegistryFriendlyByteBuf, ItemStack> validatedStreamCodec(
      final StreamCodec<RegistryFriendlyByteBuf, ItemStack> arg0_m9419ac911cced081
   ) {
      return new StreamCodec<RegistryFriendlyByteBuf, ItemStack>() {
         public ItemStack decode(RegistryFriendlyByteBuf var1) {
            ItemStack var2 = arg0_m9419ac911cced081.decode(var1);
            if (!var2.isEmpty()) {
               net.minecraft.resources.RegistryOps<net.minecraft.util.Unit> var3 = var1.registryAccess().createSerializationContext(NullOps.INSTANCE);
               ItemStack.CODEC.encodeStart(var3, var2).getOrThrow(DecoderException::new);
            }

            return var2;
         }

         public void encode(RegistryFriendlyByteBuf var1, ItemStack var2) {
            arg0_m9419ac911cced081.encode(var1, var2);
         }
      };
   }

   @Nullable
   public <T, U> T update(
      DataComponentType<T> arg0_mbd457f42d440028c, T arg1_mbd457f42d440028c, U arg2_mbd457f42d440028c, BiFunction<T, U, T> arg3_mbd457f42d440028c
   ) {
      return this.set(
         arg0_mbd457f42d440028c, arg3_mbd457f42d440028c.apply(this.getOrDefault(arg0_mbd457f42d440028c, arg1_mbd457f42d440028c), arg2_mbd457f42d440028c)
      );
   }

   public boolean isEnchanted() {
      return !this.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
   }

   public Tag saveOptional(HolderLookup.Provider arg0_m9de5ff7553163e58) {
      return this.isEmpty() ? new CompoundTag() : this.save(arg0_m9de5ff7553163e58, new CompoundTag());
   }

   @Nullable
   public Entity getEntityRepresentation() {
      return !this.isEmpty() ? this.entityRepresentation : null;
   }

   public int getUseDuration(LivingEntity arg0_m6571e9cbe92d7889) {
      return this.getItem().getUseDuration(this, arg0_m6571e9cbe92d7889);
   }

   public ItemStack(ItemLike arg0_mc9bea96b2f37ebea, int arg1_mc9bea96b2f37ebea) {
      this(arg0_mc9bea96b2f37ebea, arg1_mc9bea96b2f37ebea, new PatchedDataComponentMap(arg0_mc9bea96b2f37ebea.asItem().components()));
   }

   public void consume(int arg0_meddd9e0375b10268, @Nullable LivingEntity arg1_meddd9e0375b10268) {
      if (arg1_meddd9e0375b10268 == null || !arg1_meddd9e0375b10268.hasInfiniteMaterials()) {
         this.shrink(arg0_meddd9e0375b10268);
      }
   }

   public ItemEnchantments getEnchantments() {
      return this.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
   }

   public void postHurtEnemy(LivingEntity arg0_mbb920401e0db6011, LivingEntity arg1_mbb920401e0db6011) {
      this.getItem().postHurtEnemy(this, arg0_mbb920401e0db6011, arg1_mbb920401e0db6011);
   }

   public DataComponentMap getPrototype() {
      return !this.isEmpty() ? this.getItem().components() : DataComponentMap.EMPTY;
   }

   private static DataResult<ItemStack> validateStrict(ItemStack arg0_m1bf294683f48322f) {
      DataResult<Unit> local1_1_m1bf294683f48322f = validateComponents(arg0_m1bf294683f48322f.getComponents());
      if (local1_1_m1bf294683f48322f.isError()) {
         return local1_1_m1bf294683f48322f.map(arg1_m309da07b4e82c47a -> arg0_m1bf294683f48322f);
      } else {
         return arg0_m1bf294683f48322f.getCount() > arg0_m1bf294683f48322f.getMaxStackSize()
            ? DataResult.error(
               () -> "Item stack with stack size of "
                  + arg0_m1bf294683f48322f.getCount()
                  + " was larger than maximum: "
                  + arg0_m1bf294683f48322f.getMaxStackSize()
            )
            : DataResult.success(arg0_m1bf294683f48322f);
      }
   }

   public Tag save(HolderLookup.Provider arg0_m16d179e4106ab131, Tag arg1_m16d179e4106ab131) {
      if (this.isEmpty()) {
         throw new IllegalStateException("Cannot encode empty ItemStack");
      } else {
         return CODEC.encode(this, arg0_m16d179e4106ab131.createSerializationContext(NbtOps.INSTANCE), arg1_m16d179e4106ab131).getOrThrow();
      }
   }

   public int getPopTime() {
      return this.popTime;
   }

   private ItemStack transmuteCopyIgnoreEmpty(ItemLike arg0_m959210958d2e8301, int arg1_m959210958d2e8301) {
      return new ItemStack(arg0_m959210958d2e8301.asItem().builtInRegistryHolder(), arg1_m959210958d2e8301, this.components.asPatch());
   }

   public void hurtWithoutBreaking(int arg0_m6693640aca3df1f6, Player arg1_m6693640aca3df1f6) {
      if (arg1_m6693640aca3df1f6 instanceof ServerPlayer local3_1_m6693640aca3df1f6) {
         int local4_2_m6693640aca3df1f6 = this.processDurabilityChange(
            arg0_m6693640aca3df1f6, local3_1_m6693640aca3df1f6.serverLevel(), local3_1_m6693640aca3df1f6
         );
         if (local4_2_m6693640aca3df1f6 == 0) {
            return;
         }

         int local5_4_m6693640aca3df1f6 = Math.min(this.getDamageValue() + local4_2_m6693640aca3df1f6, this.getMaxDamage() - 1);
         this.applyDamage(local5_4_m6693640aca3df1f6, local3_1_m6693640aca3df1f6, arg0_m9d02d374e9394c03 -> {});
      }
   }

   private void addAttributeTooltips(Consumer<Component> arg0_mbd9571b3ff7fb8ef, @Nullable Player arg1_mbd9571b3ff7fb8ef) {
      ItemAttributeModifiers local3_1_mbd9571b3ff7fb8ef = this.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
      if (local3_1_mbd9571b3ff7fb8ef.showInTooltip()) {
         for (EquipmentSlotGroup local7_3_mbd9571b3ff7fb8ef : EquipmentSlotGroup.values()) {
            MutableBoolean local8_4_mbd9571b3ff7fb8ef = new MutableBoolean(true);
            this.forEachModifier(
               local7_3_mbd9571b3ff7fb8ef,
               (arg4_m2f68373846614b4d, arg5_m2f68373846614b4d) -> {
                  if (local8_4_mbd9571b3ff7fb8ef.isTrue()) {
                     arg0_mbd9571b3ff7fb8ef.accept(CommonComponents.EMPTY);
                     arg0_mbd9571b3ff7fb8ef.accept(
                        Component.translatable("item.modifiers." + local7_3_mbd9571b3ff7fb8ef.getSerializedName()).withStyle(ChatFormatting.GRAY)
                     );
                     local8_4_mbd9571b3ff7fb8ef.setFalse();
                  }

                  this.addModifierTooltip(arg0_mbd9571b3ff7fb8ef, arg1_mbd9571b3ff7fb8ef, arg4_m2f68373846614b4d, arg5_m2f68373846614b4d);
               }
            );
         }
      }
   }

   public void shrink(int arg0_m873479c858dc0bec) {
      this.grow(-arg0_m873479c858dc0bec);
   }

   public boolean isEnchantable() {
      if (!this.has(DataComponents.ENCHANTABLE)) {
         return false;
      }

      ItemEnchantments local1_2_m15ffac6aabbdc334 = this.get(DataComponents.ENCHANTMENTS);
      return local1_2_m15ffac6aabbdc334 != null && local1_2_m15ffac6aabbdc334.isEmpty();
   }

   private ItemStack applyAfterUseComponentSideEffects(LivingEntity arg0_maa8e49caa6ada46d, ItemStack arg1_maa8e49caa6ada46d) {
      UseRemainder local3_1_maa8e49caa6ada46d = arg1_maa8e49caa6ada46d.get(DataComponents.USE_REMAINDER);
      UseCooldown local4_2_maa8e49caa6ada46d = arg1_maa8e49caa6ada46d.get(DataComponents.USE_COOLDOWN);
      int local5_3_maa8e49caa6ada46d = arg1_maa8e49caa6ada46d.getCount();
      ItemStack local6_4_maa8e49caa6ada46d = this;
      if (local3_1_maa8e49caa6ada46d != null) {
         local6_4_maa8e49caa6ada46d = local3_1_maa8e49caa6ada46d.convertIntoRemainder(
            this, local5_3_maa8e49caa6ada46d, arg0_maa8e49caa6ada46d.hasInfiniteMaterials(), arg0_maa8e49caa6ada46d::handleExtraItemsCreatedOnUse
         );
      }

      if (local4_2_maa8e49caa6ada46d != null) {
         local4_2_maa8e49caa6ada46d.apply(arg1_maa8e49caa6ada46d, arg0_maa8e49caa6ada46d);
      }

      return local6_4_maa8e49caa6ada46d;
   }

   public boolean isValidRepairItem(ItemStack arg0_mb0c84db0f0859a48) {
      Repairable local2_1_mb0c84db0f0859a48 = this.get(DataComponents.REPAIRABLE);
      return local2_1_mb0c84db0f0859a48 != null && local2_1_mb0c84db0f0859a48.isValidRepairItem(arg0_mb0c84db0f0859a48);
   }

   @Nullable
   public <T> T remove(DataComponentType<? extends T> arg0_m94dc15a951e88031) {
      return this.components.remove(arg0_m94dc15a951e88031);
   }

   public ItemStack(Holder<Item> arg0_m0861a92608996762, int arg1_m0861a92608996762, DataComponentPatch arg2_m0861a92608996762) {
      this(
         arg0_m0861a92608996762.value(),
         arg1_m0861a92608996762,
         PatchedDataComponentMap.fromPatch(arg0_m0861a92608996762.value().components(), arg2_m0861a92608996762)
      );
   }

   @Nullable
   public <T> T set(DataComponentType<? super T> arg0_ma7962c0cb3fd9fe0, @Nullable T arg1_ma7962c0cb3fd9fe0) {
      return this.components.set(arg0_ma7962c0cb3fd9fe0, arg1_ma7962c0cb3fd9fe0);
   }

   public Rarity getRarity() {
      Rarity local1_1_m5e5ca5fc057dfebe = this.getOrDefault(DataComponents.RARITY, Rarity.COMMON);
      if (!this.isEnchanted()) {
         return local1_1_m5e5ca5fc057dfebe;
      }

      return switch (local1_1_m5e5ca5fc057dfebe) {
         case COMMON, UNCOMMON -> Rarity.RARE;
         case RARE -> Rarity.EPIC;
         default -> local1_1_m5e5ca5fc057dfebe;
      };
   }

   public InteractionResult useOn(UseOnContext arg0_m8b9e1ed6c7f4cb01) {
      Player local2_1_m8b9e1ed6c7f4cb01 = arg0_m8b9e1ed6c7f4cb01.getPlayer();
      BlockPos local3_2_m8b9e1ed6c7f4cb01 = arg0_m8b9e1ed6c7f4cb01.getClickedPos();
      if (local2_1_m8b9e1ed6c7f4cb01 != null
         && !local2_1_m8b9e1ed6c7f4cb01.getAbilities().mayBuild
         && !this.canPlaceOnBlockInAdventureMode(new BlockInWorld(arg0_m8b9e1ed6c7f4cb01.getLevel(), local3_2_m8b9e1ed6c7f4cb01, false))) {
         return InteractionResult.PASS;
      }

      Item local4_4_m8b9e1ed6c7f4cb01 = this.getItem();
      InteractionResult local5_5_m8b9e1ed6c7f4cb01 = local4_4_m8b9e1ed6c7f4cb01.useOn(arg0_m8b9e1ed6c7f4cb01);
      if (local2_1_m8b9e1ed6c7f4cb01 != null
         && local5_5_m8b9e1ed6c7f4cb01 instanceof InteractionResult.Success local6_6_m8b9e1ed6c7f4cb01
         && local6_6_m8b9e1ed6c7f4cb01.wasItemInteraction()) {
         local2_1_m8b9e1ed6c7f4cb01.awardStat(Stats.ITEM_USED.get(local4_4_m8b9e1ed6c7f4cb01));
      }

      return local5_5_m8b9e1ed6c7f4cb01;
   }

   public static boolean isSameItemSameComponents(ItemStack arg0_m1906b8f4ed1b66b0, ItemStack arg1_m1906b8f4ed1b66b0) {
      if (!arg0_m1906b8f4ed1b66b0.is(arg1_m1906b8f4ed1b66b0.getItem())) {
         return false;
      } else {
         return arg0_m1906b8f4ed1b66b0.isEmpty() && arg1_m1906b8f4ed1b66b0.isEmpty()
            ? true
            : Objects.equals(arg0_m1906b8f4ed1b66b0.components, arg1_m1906b8f4ed1b66b0.components);
      }
   }

   public Component getItemName() {
      return this.getItem().getName(this);
   }

   public ItemStack copy() {
      if (this.isEmpty()) {
         return EMPTY;
      }

      ItemStack local1_2_mda0372edcd588c0b = new ItemStack(this.getItem(), this.count, this.components.copy());
      local1_2_mda0372edcd588c0b.setPopTime(this.getPopTime());
      return local1_2_mda0372edcd588c0b;
   }

   public boolean isCorrectToolForDrops(BlockState arg0_mb974d2a5d4c9bb09) {
      return this.getItem().isCorrectToolForDrops(this, arg0_mb974d2a5d4c9bb09);
   }

   public boolean is(Predicate<Holder<Item>> arg0_m73f8a207565e2872) {
      return arg0_m73f8a207565e2872.test(this.getItem().builtInRegistryHolder());
   }

   public void onCraftedBySystem(Level arg0_m6c5a7d53dcd9032f) {
      this.getItem().onCraftedPostProcess(this, arg0_m6c5a7d53dcd9032f);
   }

   public static MapCodec<ItemStack> lenientOptionalFieldOf(String arg0_me00dff2040c6ef48) {
      return CODEC.lenientOptionalFieldOf(arg0_me00dff2040c6ef48)
         .xmap(
            arg0_mde62af93aadf7c0c -> arg0_mde62af93aadf7c0c.orElse(EMPTY),
            arg0_mc5c538c6bca63a02 -> arg0_mc5c538c6bca63a02.isEmpty() ? Optional.empty() : Optional.of(arg0_mc5c538c6bca63a02)
         );
   }

   public static boolean isSameItem(ItemStack arg0_m24066b75b244215a, ItemStack arg1_m24066b75b244215a) {
      return arg0_m24066b75b244215a.is(arg1_m24066b75b244215a.getItem());
   }

   public boolean isEmpty() {
      return this == EMPTY || this.item == Items.AIR || this.count <= 0;
   }

   public void onCraftedBy(Level arg0_m2f17d0ca0090bf0d, Player arg1_m2f17d0ca0090bf0d, int arg2_m2f17d0ca0090bf0d) {
      arg1_m2f17d0ca0090bf0d.awardStat(Stats.ITEM_CRAFTED.get(this.getItem()), arg2_m2f17d0ca0090bf0d);
      this.getItem().onCraftedBy(this, arg0_m2f17d0ca0090bf0d, arg1_m2f17d0ca0090bf0d);
   }

   public ItemStack transmuteCopy(ItemLike arg0_mcfb2ae79a94cf731) {
      return this.transmuteCopy(arg0_mcfb2ae79a94cf731, this.getCount());
   }

   public void setPopTime(int arg0_m076679ac77f320a1) {
      this.popTime = arg0_m076679ac77f320a1;
   }

   public static ItemStack parseOptional(HolderLookup.Provider arg0_me2f066bb747dec37, CompoundTag arg1_me2f066bb747dec37) {
      return arg1_me2f066bb747dec37.isEmpty() ? EMPTY : parse(arg0_me2f066bb747dec37, arg1_me2f066bb747dec37).orElse(EMPTY);
   }

   private ItemStack(@Nullable Void arg0_mcde78a5eb243b679) {
      this.item = null;
      this.components = new PatchedDataComponentMap(DataComponentMap.EMPTY);
   }

   public ItemStack hurtAndConvertOnBreak(
      int arg0_m8672aa0e6ddf0e30, ItemLike arg1_m8672aa0e6ddf0e30, LivingEntity arg2_m8672aa0e6ddf0e30, EquipmentSlot arg3_m8672aa0e6ddf0e30
   ) {
      this.hurtAndBreak(arg0_m8672aa0e6ddf0e30, arg2_m8672aa0e6ddf0e30, arg3_m8672aa0e6ddf0e30);
      if (this.isEmpty()) {
         ItemStack local5_1_m8672aa0e6ddf0e30 = this.transmuteCopyIgnoreEmpty(arg1_m8672aa0e6ddf0e30, 1);
         if (local5_1_m8672aa0e6ddf0e30.isDamageableItem()) {
            local5_1_m8672aa0e6ddf0e30.setDamageValue(0);
         }

         return local5_1_m8672aa0e6ddf0e30;
      } else {
         return this;
      }
   }

   public boolean isItemEnabled(FeatureFlagSet arg0_m74c855153572a902) {
      return this.isEmpty() || this.getItem().isEnabled(arg0_m74c855153572a902);
   }

   public void setCount(int arg0_mac1214036234f3f0) {
      this.count = arg0_mac1214036234f3f0;
   }

   public SoundEvent getBreakingSound() {
      return this.getItem().getBreakingSound();
   }

   public int getBarWidth() {
      return this.getItem().getBarWidth(this);
   }

   public DataComponentMap immutableComponents() {
      return !this.isEmpty() ? this.components.toImmutableMap() : DataComponentMap.EMPTY;
   }
}
