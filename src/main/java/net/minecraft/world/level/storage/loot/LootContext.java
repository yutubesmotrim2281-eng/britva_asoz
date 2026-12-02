package net.minecraft.world.level.storage.loot;

import baritone.api.utils.BlockOptionalMeta;
import com.google.common.collect.Sets;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class LootContext {
   private final LootParams params;
   private final RandomSource random;
   private final HolderGetter.Provider lootDataResolver;
   private final Set<LootContext.VisitedEntry<?>> visitedElements = Sets.newLinkedHashSet();

   LootContext(LootParams var1, RandomSource var2, HolderGetter.Provider var3) {
      this.params = var1;
      this.random = var2;
      this.lootDataResolver = var3;
   }

   public static LootContext.VisitedEntry<LootItemFunction> createVisitedEntry(LootItemFunction var0) {
      return new LootContext.VisitedEntry<>(LootDataType.MODIFIER, var0);
   }

   public boolean hasVisitedElement(LootContext.VisitedEntry<?> var1) {
      return this.visitedElements.contains(var1);
   }

   public boolean pushVisitedElement(LootContext.VisitedEntry<?> var1) {
      return this.visitedElements.add(var1);
   }

   public static LootContext.VisitedEntry<LootTable> createVisitedEntry(LootTable var0) {
      return new LootContext.VisitedEntry<>(LootDataType.TABLE, var0);
   }

   public void popVisitedElement(LootContext.VisitedEntry<?> var1) {
      this.visitedElements.remove(var1);
   }

   public boolean hasParameter(ContextKey<?> var1) {
      return this.params.contextMap().has(var1);
   }

   public static LootContext.VisitedEntry<LootItemCondition> createVisitedEntry(LootItemCondition var0) {
      return new LootContext.VisitedEntry<>(LootDataType.PREDICATE, var0);
   }

   public float getLuck() {
      return this.params.getLuck();
   }

   public ServerLevel getLevel() {
      return this.params.getLevel();
   }

   public <T> T getParameter(ContextKey<T> var1) {
      return this.params.contextMap().getOrThrow(var1);
   }

   public void addDynamicDrops(ResourceLocation var1, Consumer<ItemStack> var2) {
      this.params.addDynamicDrops(var1, var2);
   }

   @Nullable
   public <T> T getOptionalParameter(ContextKey<T> var1) {
      return this.params.contextMap().getOptional(var1);
   }

   public RandomSource getRandom() {
      return this.random;
   }

   public HolderGetter.Provider getResolver() {
      return this.lootDataResolver;
   }

   public static class Builder {
      private final LootParams params;
      @Nullable
      private RandomSource random;

      public ServerLevel getLevel() {
         return this.params.getLevel();
      }

      public LootContext create(Optional<ResourceLocation> arg0_m533c31d8f6c06b5b) {
         ServerLevel local2_1_m533c31d8f6c06b5b = this.getLevel();
         MinecraftServer local3_2_m533c31d8f6c06b5b = local2_1_m533c31d8f6c06b5b.getServer();
         RandomSource local4_3_m533c31d8f6c06b5b = Optional.ofNullable(this.random)
            .or(() -> arg0_m533c31d8f6c06b5b.map(local2_1_m533c31d8f6c06b5b::getRandomSequence))
            .orElseGet(local2_1_m533c31d8f6c06b5b::getRandom);
         return new LootContext(this.params, local4_3_m533c31d8f6c06b5b, this.baritoneRegistries(local3_2_m533c31d8f6c06b5b).lookup());
      }

      public LootContext.Builder withOptionalRandomSeed(long arg0_m5cad210bf679865e) {
         if (arg0_m5cad210bf679865e != 0L) {
            this.random = RandomSource.create(arg0_m5cad210bf679865e);
         }

         return this;
      }

      public Builder(LootParams arg0_m393cbf522871e1ba) {
         this.params = arg0_m393cbf522871e1ba;
      }

      private ReloadableServerRegistries.Holder baritoneRegistries(MinecraftServer arg0_mdf22ba8a335a3ae0) {
         if (arg0_mdf22ba8a335a3ae0 != null) {
            return arg0_mdf22ba8a335a3ae0.reloadableRegistries();
         } else {
            return this.getLevel() instanceof BlockOptionalMeta.ServerLevelStub local2_2_mdf22ba8a335a3ae0 ? local2_2_mdf22ba8a335a3ae0.holder() : null;
         }
      }

      public LootContext.Builder withOptionalRandomSource(RandomSource arg0_m444e03fcd3118581) {
         this.random = arg0_m444e03fcd3118581;
         return this;
      }
   }

   public enum EntityTarget implements StringRepresentable {
      THIS("this", LootContextParams.THIS_ENTITY),
      ATTACKER("attacker", LootContextParams.ATTACKING_ENTITY),
      DIRECT_ATTACKER("direct_attacker", LootContextParams.DIRECT_ATTACKING_ENTITY),
      ATTACKING_PLAYER("attacking_player", LootContextParams.LAST_DAMAGE_PLAYER);

      public static final StringRepresentable.EnumCodec<LootContext.EntityTarget> CODEC = StringRepresentable.fromEnum(LootContext.EntityTarget::values);
      private final String name;
      private final ContextKey<? extends Entity> param;

      EntityTarget(String var3, ContextKey<? extends Entity> var4) {
         this.name = var3;
         this.param = var4;
      }

      public ContextKey<? extends Entity> getParam() {
         return this.param;
      }

      public static LootContext.EntityTarget getByName(String var0) {
         LootContext.EntityTarget var1 = CODEC.byName(var0);
         if (var1 != null) {
            return var1;
         } else {
            throw new IllegalArgumentException("Invalid entity target " + var0);
         }
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }

   public record VisitedEntry<T>(LootDataType<T> type, T value) {
   }
}
