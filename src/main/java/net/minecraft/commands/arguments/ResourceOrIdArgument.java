package net.minecraft.commands.arguments;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.serialization.Codec;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class ResourceOrIdArgument<T> implements ArgumentType<Holder<T>> {
   private static final Collection<String> EXAMPLES = List.of("foo", "foo:bar", "012", "{}", "true");
   public static final DynamicCommandExceptionType ERROR_FAILED_TO_PARSE = new DynamicCommandExceptionType(
      arg0_m8005514a4814792a -> Component.translatableEscape("argument.resource_or_id.failed_to_parse", arg0_m8005514a4814792a)
   );
   private static final SimpleCommandExceptionType ERROR_INVALID = new SimpleCommandExceptionType(Component.translatable("argument.resource_or_id.invalid"));
   private final HolderLookup.Provider registryLookup;
   private final boolean hasRegistry;
   private final Codec<Holder<T>> codec;

   public static ResourceOrIdArgument.LootModifierArgument lootModifier(CommandBuildContext arg0_mc105d6ac0f0f7212) {
      return new ResourceOrIdArgument.LootModifierArgument(arg0_mc105d6ac0f0f7212);
   }

   public static Holder<LootItemCondition> getLootPredicate(CommandContext<CommandSourceStack> arg0_mc41d126c2c2a59b4, String arg1_mc41d126c2c2a59b4) {
      return getResource(arg0_mc41d126c2c2a59b4, arg1_mc41d126c2c2a59b4);
   }

   @Nullable
   public Holder<T> parse(StringReader arg0_m894771a904e4dca7) throws CommandSyntaxException {
      Tag local2_1_m894771a904e4dca7 = parseInlineOrId(arg0_m894771a904e4dca7);
      if (!this.hasRegistry) {
         return null;
      }

      RegistryOps<Tag> local3_3_m894771a904e4dca7 = this.registryLookup.createSerializationContext(NbtOps.INSTANCE);
      return this.codec
         .parse(local3_3_m894771a904e4dca7, local2_1_m894771a904e4dca7)
         .getOrThrow(arg1_m2977aeaa9353a734 -> ERROR_FAILED_TO_PARSE.createWithContext(arg0_m894771a904e4dca7, arg1_m2977aeaa9353a734));
   }

   public static ResourceOrIdArgument.LootTableArgument lootTable(CommandBuildContext arg0_meb4d4ec430f9f293) {
      return new ResourceOrIdArgument.LootTableArgument(arg0_meb4d4ec430f9f293);
   }

   @VisibleForTesting
   static Tag parseInlineOrId(StringReader arg0_mcd87c0a10a73d64a) throws CommandSyntaxException {
      int local1_1_mcd87c0a10a73d64a = arg0_mcd87c0a10a73d64a.getCursor();
      Tag local2_2_mcd87c0a10a73d64a = new TagParser(arg0_mcd87c0a10a73d64a).readValue();
      if (hasConsumedWholeArg(arg0_mcd87c0a10a73d64a)) {
         return local2_2_mcd87c0a10a73d64a;
      }

      arg0_mcd87c0a10a73d64a.setCursor(local1_1_mcd87c0a10a73d64a);
      ResourceLocation local3_4_mcd87c0a10a73d64a = ResourceLocation.read(arg0_mcd87c0a10a73d64a);
      if (hasConsumedWholeArg(arg0_mcd87c0a10a73d64a)) {
         return StringTag.valueOf(local3_4_mcd87c0a10a73d64a.toString());
      }

      arg0_mcd87c0a10a73d64a.setCursor(local1_1_mcd87c0a10a73d64a);
      throw ERROR_INVALID.createWithContext(arg0_mcd87c0a10a73d64a);
   }

   protected ResourceOrIdArgument(
      CommandBuildContext arg0_m5a7b50b40f482190, ResourceKey<Registry<T>> arg1_m5a7b50b40f482190, Codec<Holder<T>> arg2_m5a7b50b40f482190
   ) {
      this.registryLookup = arg0_m5a7b50b40f482190;
      this.hasRegistry = arg0_m5a7b50b40f482190.lookup(arg1_m5a7b50b40f482190).isPresent();
      this.codec = arg2_m5a7b50b40f482190;
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public static Holder<LootItemFunction> getLootModifier(CommandContext<CommandSourceStack> arg0_mf908ad5f7a83ff2d, String arg1_mf908ad5f7a83ff2d) {
      return getResource(arg0_mf908ad5f7a83ff2d, arg1_mf908ad5f7a83ff2d);
   }

   private static <T> Holder<T> getResource(CommandContext<CommandSourceStack> arg0_m9b2279df8e666ccc, String arg1_m9b2279df8e666ccc) {
      return arg0_m9b2279df8e666ccc.getArgument(arg1_m9b2279df8e666ccc, Holder.class);
   }

   private static boolean hasConsumedWholeArg(StringReader arg0_mc34ffb34e4a73eb2) {
      return !arg0_mc34ffb34e4a73eb2.canRead() || arg0_mc34ffb34e4a73eb2.peek() == ' ';
   }

   public static Holder<LootTable> getLootTable(CommandContext<CommandSourceStack> arg0_m5eb96d90153dda3d, String arg1_m5eb96d90153dda3d) throws CommandSyntaxException {
      return getResource(arg0_m5eb96d90153dda3d, arg1_m5eb96d90153dda3d);
   }

   public static ResourceOrIdArgument.LootPredicateArgument lootPredicate(CommandBuildContext arg0_m343a2e5ac24512ae) {
      return new ResourceOrIdArgument.LootPredicateArgument(arg0_m343a2e5ac24512ae);
   }

   public static class LootModifierArgument extends ResourceOrIdArgument<LootItemFunction> {
      protected LootModifierArgument(CommandBuildContext var1) {
         super(var1, Registries.ITEM_MODIFIER, LootItemFunctions.CODEC);
      }
   }

   public static class LootPredicateArgument extends ResourceOrIdArgument<LootItemCondition> {
      protected LootPredicateArgument(CommandBuildContext var1) {
         super(var1, Registries.PREDICATE, LootItemCondition.CODEC);
      }
   }

   public static class LootTableArgument extends ResourceOrIdArgument<LootTable> {
      protected LootTableArgument(CommandBuildContext var1) {
         super(var1, Registries.LOOT_TABLE, LootTable.CODEC);
      }
   }
}
