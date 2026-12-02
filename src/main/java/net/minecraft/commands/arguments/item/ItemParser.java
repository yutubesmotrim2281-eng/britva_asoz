package net.minecraft.commands.arguments.item;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.mutable.MutableObject;

public class ItemParser {
   static final DynamicCommandExceptionType ERROR_UNKNOWN_ITEM = new DynamicCommandExceptionType(
      arg0_mbfe7b83e5678c4f9 -> Component.translatableEscape("argument.item.id.invalid", arg0_mbfe7b83e5678c4f9)
   );
   static final DynamicCommandExceptionType ERROR_UNKNOWN_COMPONENT = new DynamicCommandExceptionType(
      arg0_mbb08e205671dc7cf -> Component.translatableEscape("arguments.item.component.unknown", arg0_mbb08e205671dc7cf)
   );
   static final Dynamic2CommandExceptionType ERROR_MALFORMED_COMPONENT = new Dynamic2CommandExceptionType(
      (arg0_m0dcae2a9f9c59be7, arg1_m0dcae2a9f9c59be7) -> Component.translatableEscape(
         "arguments.item.component.malformed", arg0_m0dcae2a9f9c59be7, arg1_m0dcae2a9f9c59be7
      )
   );
   static final SimpleCommandExceptionType ERROR_EXPECTED_COMPONENT = new SimpleCommandExceptionType(
      Component.translatable("arguments.item.component.expected")
   );
   static final DynamicCommandExceptionType ERROR_REPEATED_COMPONENT = new DynamicCommandExceptionType(
      arg0_m31450682c4066fc8 -> Component.translatableEscape("arguments.item.component.repeated", arg0_m31450682c4066fc8)
   );
   private static final DynamicCommandExceptionType ERROR_MALFORMED_ITEM = new DynamicCommandExceptionType(
      arg0_mc79a65d8b23abbf2 -> Component.translatableEscape("arguments.item.malformed", arg0_mc79a65d8b23abbf2)
   );
   public static final char SYNTAX_START_COMPONENTS = '[';
   public static final char SYNTAX_END_COMPONENTS = ']';
   public static final char SYNTAX_COMPONENT_SEPARATOR = ',';
   public static final char SYNTAX_COMPONENT_ASSIGNMENT = '=';
   public static final char SYNTAX_REMOVED_COMPONENT = '!';
   static final Function<SuggestionsBuilder, CompletableFuture<Suggestions>> SUGGEST_NOTHING = SuggestionsBuilder::buildFuture;
   final HolderLookup.RegistryLookup<Item> items;
   final DynamicOps<Tag> registryOps;

   public ItemParser.ItemResult parse(StringReader arg0_m568104dde6455bf9) throws CommandSyntaxException {
      final MutableObject<Holder<Item>> local2_1_m568104dde6455bf9 = new MutableObject<>();
      final DataComponentPatch.Builder local3_2_m568104dde6455bf9 = DataComponentPatch.builder();
      this.parse(arg0_m568104dde6455bf9, new ItemParser.Visitor() {
         @Override
         public void visitItem(Holder<Item> var1) {
            local2_1_m568104dde6455bf9.setValue(var1);
         }

         @Override
         public <T> void visitComponent(DataComponentType<T> var1, T var2) {
            local3_2_m568104dde6455bf9.set(var1, var2);
         }

         @Override
         public <T> void visitRemovedComponent(DataComponentType<T> var1) {
            local3_2_m568104dde6455bf9.remove(var1);
         }
      });
      Holder<Item> local4_3_m568104dde6455bf9 = Objects.requireNonNull(local2_1_m568104dde6455bf9.getValue(), "Parser gave no item");
      DataComponentPatch local5_4_m568104dde6455bf9 = local3_2_m568104dde6455bf9.build();
      validateComponents(arg0_m568104dde6455bf9, local4_3_m568104dde6455bf9, local5_4_m568104dde6455bf9);
      return new ItemParser.ItemResult(local4_3_m568104dde6455bf9, local5_4_m568104dde6455bf9);
   }

   private static void validateComponents(StringReader arg0_m5a660d8f2009d966, Holder<Item> arg1_m5a660d8f2009d966, DataComponentPatch arg2_m5a660d8f2009d966) throws CommandSyntaxException {
      DataComponentMap local3_1_m5a660d8f2009d966 = PatchedDataComponentMap.fromPatch(arg1_m5a660d8f2009d966.value().components(), arg2_m5a660d8f2009d966);
      DataResult<Unit> local4_2_m5a660d8f2009d966 = ItemStack.validateComponents(local3_1_m5a660d8f2009d966);
      local4_2_m5a660d8f2009d966.getOrThrow(arg1_m4b46f39370c61e2f -> ERROR_MALFORMED_ITEM.createWithContext(arg0_m5a660d8f2009d966, arg1_m4b46f39370c61e2f));
   }

   public CompletableFuture<Suggestions> fillSuggestions(SuggestionsBuilder arg0_m3b831934b22c98b1) {
      StringReader local2_1_m3b831934b22c98b1 = new StringReader(arg0_m3b831934b22c98b1.getInput());
      local2_1_m3b831934b22c98b1.setCursor(arg0_m3b831934b22c98b1.getStart());
      ItemParser.SuggestionsVisitor local3_2_m3b831934b22c98b1 = new ItemParser.SuggestionsVisitor();
      ItemParser.State local4_3_m3b831934b22c98b1 = new ItemParser.State(local2_1_m3b831934b22c98b1, local3_2_m3b831934b22c98b1);

      try {
         local4_3_m3b831934b22c98b1.parse();
      } catch (CommandSyntaxException var6) {
      }

      return local3_2_m3b831934b22c98b1.resolveSuggestions(arg0_m3b831934b22c98b1, local2_1_m3b831934b22c98b1);
   }

   public void parse(StringReader arg0_m5449c4864928b035, ItemParser.Visitor arg1_m5449c4864928b035) throws CommandSyntaxException {
      int local3_1_m5449c4864928b035 = arg0_m5449c4864928b035.getCursor();

      try {
         new ItemParser.State(arg0_m5449c4864928b035, arg1_m5449c4864928b035).parse();
      } catch (CommandSyntaxException local4_4_m5449c4864928b035) {
         arg0_m5449c4864928b035.setCursor(local3_1_m5449c4864928b035);
         throw local4_4_m5449c4864928b035;
      }
   }

   public ItemParser(HolderLookup.Provider arg0_m66ca7bd76d30e4bf) {
      this.items = arg0_m66ca7bd76d30e4bf.lookupOrThrow(Registries.ITEM);
      this.registryOps = arg0_m66ca7bd76d30e4bf.createSerializationContext(NbtOps.INSTANCE);
   }

   public record ItemResult(Holder<Item> item, DataComponentPatch components) {
   }

   class State {
      private final StringReader reader;
      private final ItemParser.Visitor visitor;

      private CompletableFuture<Suggestions> suggestItem(SuggestionsBuilder arg0_m14fa749d8c42ba8d) {
         return SharedSuggestionProvider.suggestResource(ItemParser.this.items.listElementIds().map(ResourceKey::location), arg0_m14fa749d8c42ba8d);
      }

      private CompletableFuture<Suggestions> suggestStartComponents(SuggestionsBuilder arg0_mb8f029acdc23186e) {
         if (arg0_mb8f029acdc23186e.getRemaining().isEmpty()) {
            arg0_mb8f029acdc23186e.suggest(String.valueOf('['));
         }

         return arg0_mb8f029acdc23186e.buildFuture();
      }

      private CompletableFuture<Suggestions> suggestComponentAssignmentOrRemoval(SuggestionsBuilder arg0_m490db13f6c3c6548) {
         arg0_m490db13f6c3c6548.suggest(String.valueOf('!'));
         return this.suggestComponent(arg0_m490db13f6c3c6548, String.valueOf('='));
      }

      private CompletableFuture<Suggestions> suggestNextOrEndComponents(SuggestionsBuilder arg0_m6b4ce64127e6c1aa) {
         if (arg0_m6b4ce64127e6c1aa.getRemaining().isEmpty()) {
            arg0_m6b4ce64127e6c1aa.suggest(String.valueOf(','));
            arg0_m6b4ce64127e6c1aa.suggest(String.valueOf(']'));
         }

         return arg0_m6b4ce64127e6c1aa.buildFuture();
      }

      public void parse() throws CommandSyntaxException {
         this.visitor.visitSuggestions(this::suggestItem);
         this.readItem();
         this.visitor.visitSuggestions(this::suggestStartComponents);
         if (this.reader.canRead() && this.reader.peek() == '[') {
            this.visitor.visitSuggestions(ItemParser.SUGGEST_NOTHING);
            this.readComponents();
         }
      }

      private CompletableFuture<Suggestions> suggestComponent(SuggestionsBuilder arg0_m96795c318a41e00b, String arg1_m96795c318a41e00b) {
         String local3_1_m96795c318a41e00b = arg0_m96795c318a41e00b.getRemaining().toLowerCase(Locale.ROOT);
         SharedSuggestionProvider.filterResources(
            BuiltInRegistries.DATA_COMPONENT_TYPE.entrySet(),
            local3_1_m96795c318a41e00b,
            arg0_mac88fe61b7b35575 -> arg0_mac88fe61b7b35575.getKey().location(),
            arg2_meaaa3ae1e5be29eb -> {
               DataComponentType<?> local3_1_meaaa3ae1e5be29eb = arg2_meaaa3ae1e5be29eb.getValue();
               if (local3_1_meaaa3ae1e5be29eb.codec() != null) {
                  ResourceLocation local4_2_meaaa3ae1e5be29eb = arg2_meaaa3ae1e5be29eb.getKey().location();
                  arg0_m96795c318a41e00b.suggest(local4_2_meaaa3ae1e5be29eb + arg1_m96795c318a41e00b);
               }
            }
         );
         return arg0_m96795c318a41e00b.buildFuture();
      }

      private void readComponents() throws CommandSyntaxException {
         this.reader.expect('[');
         this.visitor.visitSuggestions(this::suggestComponentAssignmentOrRemoval);
         Set<DataComponentType<?>> local1_1_mba0c8a053d7439ba = new ReferenceArraySet<>();

         while (this.reader.canRead() && this.reader.peek() != ']') {
            this.reader.skipWhitespace();
            if (this.reader.canRead() && this.reader.peek() == '!') {
               this.reader.skip();
               this.visitor.visitSuggestions(this::suggestComponent);
               DataComponentType<?> local2_2_mba0c8a053d7439ba = readComponentType(this.reader);
               if (!local1_1_mba0c8a053d7439ba.add(local2_2_mba0c8a053d7439ba)) {
                  throw ItemParser.ERROR_REPEATED_COMPONENT.create(local2_2_mba0c8a053d7439ba);
               }

               this.visitor.visitRemovedComponent(local2_2_mba0c8a053d7439ba);
               this.visitor.visitSuggestions(ItemParser.SUGGEST_NOTHING);
               this.reader.skipWhitespace();
            } else {
               DataComponentType<?> local2_6_mba0c8a053d7439ba = readComponentType(this.reader);
               if (!local1_1_mba0c8a053d7439ba.add(local2_6_mba0c8a053d7439ba)) {
                  throw ItemParser.ERROR_REPEATED_COMPONENT.create(local2_6_mba0c8a053d7439ba);
               }

               this.visitor.visitSuggestions(this::suggestAssignment);
               this.reader.skipWhitespace();
               this.reader.expect('=');
               this.visitor.visitSuggestions(ItemParser.SUGGEST_NOTHING);
               this.reader.skipWhitespace();
               this.readComponent(local2_6_mba0c8a053d7439ba);
               this.reader.skipWhitespace();
            }

            this.visitor.visitSuggestions(this::suggestNextOrEndComponents);
            if (!this.reader.canRead() || this.reader.peek() != ',') {
               break;
            }

            this.reader.skip();
            this.reader.skipWhitespace();
            this.visitor.visitSuggestions(this::suggestComponentAssignmentOrRemoval);
            if (!this.reader.canRead()) {
               throw ItemParser.ERROR_EXPECTED_COMPONENT.createWithContext(this.reader);
            }
         }

         this.reader.expect(']');
         this.visitor.visitSuggestions(ItemParser.SUGGEST_NOTHING);
      }

      private <T> void readComponent(DataComponentType<T> arg0_m77ecf466ac829452) throws CommandSyntaxException {
         int local2_1_m77ecf466ac829452 = this.reader.getCursor();
         Tag local3_2_m77ecf466ac829452 = new TagParser(this.reader).readValue();
         DataResult<T> local4_3_m77ecf466ac829452 = arg0_m77ecf466ac829452.codecOrThrow().parse(ItemParser.this.registryOps, local3_2_m77ecf466ac829452);
         this.visitor.visitComponent(arg0_m77ecf466ac829452, local4_3_m77ecf466ac829452.getOrThrow(arg2_md6ac58e325838025 -> {
            this.reader.setCursor(local2_1_m77ecf466ac829452);
            return ItemParser.ERROR_MALFORMED_COMPONENT.createWithContext(this.reader, arg0_m77ecf466ac829452.toString(), arg2_md6ac58e325838025);
         }));
      }

      private CompletableFuture<Suggestions> suggestAssignment(SuggestionsBuilder arg0_m58abe8747416f605) {
         if (arg0_m58abe8747416f605.getRemaining().isEmpty()) {
            arg0_m58abe8747416f605.suggest(String.valueOf('='));
         }

         return arg0_m58abe8747416f605.buildFuture();
      }

      private CompletableFuture<Suggestions> suggestComponent(SuggestionsBuilder arg0_m5a07afdf6901aa29) {
         return this.suggestComponent(arg0_m5a07afdf6901aa29, "");
      }

      private void readItem() throws CommandSyntaxException {
         int local1_1_m5e46fcd1fa27c081 = this.reader.getCursor();
         ResourceLocation local2_2_m5e46fcd1fa27c081 = ResourceLocation.read(this.reader);
         this.visitor.visitItem(ItemParser.this.items.get(ResourceKey.create(Registries.ITEM, local2_2_m5e46fcd1fa27c081)).orElseThrow(() -> {
            this.reader.setCursor(local1_1_m5e46fcd1fa27c081);
            return ItemParser.ERROR_UNKNOWN_ITEM.createWithContext(this.reader, local2_2_m5e46fcd1fa27c081);
         }));
      }

      public static DataComponentType<?> readComponentType(StringReader arg0_mbcbde0b44e8b70ce) throws CommandSyntaxException {
         if (!arg0_mbcbde0b44e8b70ce.canRead()) {
            throw ItemParser.ERROR_EXPECTED_COMPONENT.createWithContext(arg0_mbcbde0b44e8b70ce);
         }

         int local1_2_mbcbde0b44e8b70ce = arg0_mbcbde0b44e8b70ce.getCursor();
         ResourceLocation local2_3_mbcbde0b44e8b70ce = ResourceLocation.read(arg0_mbcbde0b44e8b70ce);
         DataComponentType<?> local3_4_mbcbde0b44e8b70ce = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(local2_3_mbcbde0b44e8b70ce);
         if (local3_4_mbcbde0b44e8b70ce != null && !local3_4_mbcbde0b44e8b70ce.isTransient()) {
            return local3_4_mbcbde0b44e8b70ce;
         }

         arg0_mbcbde0b44e8b70ce.setCursor(local1_2_mbcbde0b44e8b70ce);
         throw ItemParser.ERROR_UNKNOWN_COMPONENT.createWithContext(arg0_mbcbde0b44e8b70ce, local2_3_mbcbde0b44e8b70ce);
      }

      State(StringReader arg1_m9865869caac25a04, ItemParser.Visitor arg2_m9865869caac25a04) {
         this.reader = arg1_m9865869caac25a04;
         this.visitor = arg2_m9865869caac25a04;
      }
   }

   static class SuggestionsVisitor implements ItemParser.Visitor {
      private Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions = ItemParser.SUGGEST_NOTHING;

      public CompletableFuture<Suggestions> resolveSuggestions(SuggestionsBuilder var1, StringReader var2) {
         return this.suggestions.apply(var1.createOffset(var2.getCursor()));
      }

      @Override
      public void visitSuggestions(Function<SuggestionsBuilder, CompletableFuture<Suggestions>> var1) {
         this.suggestions = var1;
      }
   }

   public interface Visitor {
      default void visitSuggestions(Function<SuggestionsBuilder, CompletableFuture<Suggestions>> var1) {
      }

      default void visitItem(Holder<Item> var1) {
      }

      default <T> void visitComponent(DataComponentType<T> var1, T var2) {
      }

      default <T> void visitRemovedComponent(DataComponentType<T> var1) {
      }
   }
}
