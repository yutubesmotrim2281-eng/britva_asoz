package net.minecraft.world.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;

public class AdventureModePredicate {
   private static final Codec<AdventureModePredicate> SIMPLE_CODEC = BlockPredicate.CODEC
      .flatComapMap(
         arg0_mffceac74e1aac51e -> new AdventureModePredicate(List.of(arg0_mffceac74e1aac51e), true),
         arg0_m6de057338485a53a -> DataResult.error(() -> "Cannot encode")
      );
   private static final Codec<AdventureModePredicate> FULL_CODEC = RecordCodecBuilder.create(
      arg0_m19dadc7338ee35fd -> arg0_m19dadc7338ee35fd.group(
            ExtraCodecs.nonEmptyList(BlockPredicate.CODEC.listOf())
               .fieldOf("predicates")
               .forGetter(arg0_m1df52148c4c9f469 -> arg0_m1df52148c4c9f469.predicates),
            Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(AdventureModePredicate::showInTooltip)
         )
         .apply(arg0_m19dadc7338ee35fd, AdventureModePredicate::new)
   );
   public static final Codec<AdventureModePredicate> CODEC = Codec.withAlternative(FULL_CODEC, SIMPLE_CODEC);
   public static final StreamCodec<RegistryFriendlyByteBuf, AdventureModePredicate> STREAM_CODEC = StreamCodec.composite(
      BlockPredicate.STREAM_CODEC.apply(ByteBufCodecs.list()),
      arg0_m14da2d10ffe88f9a -> arg0_m14da2d10ffe88f9a.predicates,
      ByteBufCodecs.BOOL,
      AdventureModePredicate::showInTooltip,
      AdventureModePredicate::new
   );
   public static final Component CAN_BREAK_HEADER = Component.translatable("item.canBreak").withStyle(ChatFormatting.GRAY);
   public static final Component CAN_PLACE_HEADER = Component.translatable("item.canPlace").withStyle(ChatFormatting.GRAY);
   private static final Component UNKNOWN_USE = Component.translatable("item.canUse.unknown").withStyle(ChatFormatting.GRAY);
   private final List<BlockPredicate> predicates;
   private final boolean showInTooltip;
   @Nullable
   private List<Component> cachedTooltip;
   @Nullable
   private BlockInWorld lastCheckedBlock;
   private boolean lastResult;
   private boolean checksBlockEntity;

   public AdventureModePredicate(List<BlockPredicate> arg0_m1ed03c59ab90d1ee, boolean arg1_m1ed03c59ab90d1ee) {
      this.predicates = arg0_m1ed03c59ab90d1ee;
      this.showInTooltip = arg1_m1ed03c59ab90d1ee;
   }

   private static List<Component> computeTooltip(List<BlockPredicate> arg0_mbe8fc98c0b6981c2) {
      for (BlockPredicate local2_2_mbe8fc98c0b6981c2 : arg0_mbe8fc98c0b6981c2) {
         if (local2_2_mbe8fc98c0b6981c2.blocks().isEmpty()) {
            return List.of(UNKNOWN_USE);
         }
      }

      return arg0_mbe8fc98c0b6981c2.stream()
         .flatMap(arg0_m8360b8afd45d6d8a -> arg0_m8360b8afd45d6d8a.blocks().orElseThrow().stream())
         .distinct()
         .<Component>map(arg0_m11cbc99ee183bcf8 -> arg0_m11cbc99ee183bcf8.value().getName().withStyle(ChatFormatting.DARK_GRAY))
         .toList();
   }

   @Override
   public String toString() {
      return "AdventureModePredicate{predicates=" + this.predicates + ", showInTooltip=" + this.showInTooltip + "}";
   }

   public AdventureModePredicate withTooltip(boolean arg0_mdc9880b7f2b44332) {
      return new AdventureModePredicate(this.predicates, arg0_mdc9880b7f2b44332);
   }

   private List<Component> tooltip() {
      if (this.cachedTooltip == null) {
         this.cachedTooltip = computeTooltip(this.predicates);
      }

      return this.cachedTooltip;
   }

   private static boolean areSameBlocks(BlockInWorld arg0_maecbb1e940a21ae5, @Nullable BlockInWorld arg1_maecbb1e940a21ae5, boolean arg2_maecbb1e940a21ae5) {
      if (arg1_maecbb1e940a21ae5 == null || arg0_maecbb1e940a21ae5.getState() != arg1_maecbb1e940a21ae5.getState()) {
         return false;
      } else if (!arg2_maecbb1e940a21ae5) {
         return true;
      } else if (arg0_maecbb1e940a21ae5.getEntity() == null && arg1_maecbb1e940a21ae5.getEntity() == null) {
         return true;
      } else if (arg0_maecbb1e940a21ae5.getEntity() != null && arg1_maecbb1e940a21ae5.getEntity() != null) {
         RegistryAccess local3_5_maecbb1e940a21ae5 = arg0_maecbb1e940a21ae5.getLevel().registryAccess();
         return Objects.equals(
            arg0_maecbb1e940a21ae5.getEntity().saveWithId(local3_5_maecbb1e940a21ae5),
            arg1_maecbb1e940a21ae5.getEntity().saveWithId(local3_5_maecbb1e940a21ae5)
         );
      } else {
         return false;
      }
   }

   public void addToTooltip(Consumer<Component> arg0_m79e42a27ca9de1f6) {
      this.tooltip().forEach(arg0_m79e42a27ca9de1f6);
   }

   @Override
   public boolean equals(Object arg0_m754cbd6904529fd4) {
      if (this == arg0_m754cbd6904529fd4) {
         return true;
      } else {
         return arg0_m754cbd6904529fd4 instanceof AdventureModePredicate local2_2_m754cbd6904529fd4
            ? this.predicates.equals(local2_2_m754cbd6904529fd4.predicates) && this.showInTooltip == local2_2_m754cbd6904529fd4.showInTooltip
            : false;
      }
   }

   public boolean test(BlockInWorld arg0_ma6ef83a443b733ab) {
      if (areSameBlocks(arg0_ma6ef83a443b733ab, this.lastCheckedBlock, this.checksBlockEntity)) {
         return this.lastResult;
      }

      this.lastCheckedBlock = arg0_ma6ef83a443b733ab;
      this.checksBlockEntity = false;

      for (BlockPredicate local3_3_ma6ef83a443b733ab : this.predicates) {
         if (local3_3_ma6ef83a443b733ab.matches(arg0_ma6ef83a443b733ab)) {
            this.checksBlockEntity = this.checksBlockEntity | local3_3_ma6ef83a443b733ab.requiresNbt();
            this.lastResult = true;
            return true;
         }
      }

      this.lastResult = false;
      return false;
   }

   public boolean showInTooltip() {
      return this.showInTooltip;
   }

   @Override
   public int hashCode() {
      return this.predicates.hashCode() * 31 + (this.showInTooltip ? 1 : 0);
   }
}
