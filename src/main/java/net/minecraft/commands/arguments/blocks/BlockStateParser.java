package net.minecraft.commands.arguments.blocks;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.datafixers.util.Either;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;

public class BlockStateParser {
   public static final SimpleCommandExceptionType ERROR_NO_TAGS_ALLOWED = new SimpleCommandExceptionType(
      Component.translatable("argument.block.tag.disallowed")
   );
   public static final DynamicCommandExceptionType ERROR_UNKNOWN_BLOCK = new DynamicCommandExceptionType(
      arg0_mf352bb5094d4604a -> Component.translatableEscape("argument.block.id.invalid", arg0_mf352bb5094d4604a)
   );
   public static final Dynamic2CommandExceptionType ERROR_UNKNOWN_PROPERTY = new Dynamic2CommandExceptionType(
      (arg0_m5b0fc43864950860, arg1_m5b0fc43864950860) -> Component.translatableEscape(
         "argument.block.property.unknown", arg0_m5b0fc43864950860, arg1_m5b0fc43864950860
      )
   );
   public static final Dynamic2CommandExceptionType ERROR_DUPLICATE_PROPERTY = new Dynamic2CommandExceptionType(
      (arg0_mf4ff2ab66b423b93, arg1_mf4ff2ab66b423b93) -> Component.translatableEscape(
         "argument.block.property.duplicate", arg1_mf4ff2ab66b423b93, arg0_mf4ff2ab66b423b93
      )
   );
   public static final Dynamic3CommandExceptionType ERROR_INVALID_VALUE = new Dynamic3CommandExceptionType(
      (arg0_m0e8ad0bdfcd23cdc, arg1_m0e8ad0bdfcd23cdc, arg2_m0e8ad0bdfcd23cdc) -> Component.translatableEscape(
         "argument.block.property.invalid", arg0_m0e8ad0bdfcd23cdc, arg2_m0e8ad0bdfcd23cdc, arg1_m0e8ad0bdfcd23cdc
      )
   );
   public static final Dynamic2CommandExceptionType ERROR_EXPECTED_VALUE = new Dynamic2CommandExceptionType(
      (arg0_m4a86263f6147c702, arg1_m4a86263f6147c702) -> Component.translatableEscape(
         "argument.block.property.novalue", arg0_m4a86263f6147c702, arg1_m4a86263f6147c702
      )
   );
   public static final SimpleCommandExceptionType ERROR_EXPECTED_END_OF_PROPERTIES = new SimpleCommandExceptionType(
      Component.translatable("argument.block.property.unclosed")
   );
   public static final DynamicCommandExceptionType ERROR_UNKNOWN_TAG = new DynamicCommandExceptionType(
      arg0_mb6ab90b74801a98a -> Component.translatableEscape("arguments.block.tag.unknown", arg0_mb6ab90b74801a98a)
   );
   private static final char SYNTAX_START_PROPERTIES = '[';
   private static final char SYNTAX_START_NBT = '{';
   private static final char SYNTAX_END_PROPERTIES = ']';
   private static final char SYNTAX_EQUALS = '=';
   private static final char SYNTAX_PROPERTY_SEPARATOR = ',';
   private static final char SYNTAX_TAG = '#';
   private static final Function<SuggestionsBuilder, CompletableFuture<Suggestions>> SUGGEST_NOTHING = SuggestionsBuilder::buildFuture;
   private final HolderLookup<Block> blocks;
   private final StringReader reader;
   private final boolean forTesting;
   private final boolean allowNbt;
   private final Map<Property<?>, Comparable<?>> properties = Maps.newHashMap();
   private final Map<String, String> vagueProperties = Maps.newHashMap();
   private ResourceLocation id = ResourceLocation.withDefaultNamespace("");
   @Nullable
   private StateDefinition<Block, BlockState> definition;
   @Nullable
   private BlockState state;
   @Nullable
   private CompoundTag nbt;
   @Nullable
   private HolderSet<Block> tag;
   private Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions = SUGGEST_NOTHING;

   public static Either<BlockStateParser.BlockResult, BlockStateParser.TagResult> parseForTesting(
      HolderLookup<Block> arg0_m4ef27cdb7276fc07, StringReader arg1_m4ef27cdb7276fc07, boolean arg2_m4ef27cdb7276fc07
   ) throws CommandSyntaxException {
      int local3_1_m4ef27cdb7276fc07 = arg1_m4ef27cdb7276fc07.getCursor();

      try {
         BlockStateParser local4_2_m4ef27cdb7276fc07 = new BlockStateParser(arg0_m4ef27cdb7276fc07, arg1_m4ef27cdb7276fc07, true, arg2_m4ef27cdb7276fc07);
         local4_2_m4ef27cdb7276fc07.parse();
         return local4_2_m4ef27cdb7276fc07.tag != null
            ? Either.right(
               new BlockStateParser.TagResult(local4_2_m4ef27cdb7276fc07.tag, local4_2_m4ef27cdb7276fc07.vagueProperties, local4_2_m4ef27cdb7276fc07.nbt)
            )
            : Either.left(
               new BlockStateParser.BlockResult(local4_2_m4ef27cdb7276fc07.state, local4_2_m4ef27cdb7276fc07.properties, local4_2_m4ef27cdb7276fc07.nbt)
            );
      } catch (CommandSyntaxException local4_6_m4ef27cdb7276fc07) {
         arg1_m4ef27cdb7276fc07.setCursor(local3_1_m4ef27cdb7276fc07);
         throw local4_6_m4ef27cdb7276fc07;
      }
   }

   private CompletableFuture<Suggestions> suggestPropertyName(SuggestionsBuilder arg0_m4f84a5b1dc1ec7c2) {
      String local2_1_m4f84a5b1dc1ec7c2 = arg0_m4f84a5b1dc1ec7c2.getRemaining().toLowerCase(Locale.ROOT);

      for (Property<?> local4_3_m4f84a5b1dc1ec7c2 : this.state.getProperties()) {
         if (!this.properties.containsKey(local4_3_m4f84a5b1dc1ec7c2) && local4_3_m4f84a5b1dc1ec7c2.getName().startsWith(local2_1_m4f84a5b1dc1ec7c2)) {
            arg0_m4f84a5b1dc1ec7c2.suggest(local4_3_m4f84a5b1dc1ec7c2.getName() + "=");
         }
      }

      return arg0_m4f84a5b1dc1ec7c2.buildFuture();
   }

   private CompletableFuture<Suggestions> suggestPropertyNameOrEnd(SuggestionsBuilder arg0_m00fbe6f8886d51a4) {
      if (arg0_m00fbe6f8886d51a4.getRemaining().isEmpty()) {
         arg0_m00fbe6f8886d51a4.suggest(String.valueOf(']'));
      }

      return this.suggestPropertyName(arg0_m00fbe6f8886d51a4);
   }

   private boolean hasBlockEntity() {
      if (this.state != null) {
         return this.state.hasBlockEntity();
      }

      if (this.tag != null) {
         for (Holder<Block> local2_3_m317f2bea477e659c : this.tag) {
            if (local2_3_m317f2bea477e659c.value().defaultBlockState().hasBlockEntity()) {
               return true;
            }
         }
      }

      return false;
   }

   private static <T extends Comparable<T>> void appendProperty(
      StringBuilder arg0_m240e4ed22ba245a7, Property<T> arg1_m240e4ed22ba245a7, Comparable<?> arg2_m240e4ed22ba245a7
   ) {
      arg0_m240e4ed22ba245a7.append(arg1_m240e4ed22ba245a7.getName());
      arg0_m240e4ed22ba245a7.append('=');
      arg0_m240e4ed22ba245a7.append(arg1_m240e4ed22ba245a7.getName((T)arg2_m240e4ed22ba245a7));
   }

   private BlockStateParser(
      HolderLookup<Block> arg0_mb7f6a7c0ec6bff41, StringReader arg1_mb7f6a7c0ec6bff41, boolean arg2_mb7f6a7c0ec6bff41, boolean arg3_mb7f6a7c0ec6bff41
   ) {
      this.blocks = arg0_mb7f6a7c0ec6bff41;
      this.reader = arg1_mb7f6a7c0ec6bff41;
      this.forTesting = arg2_mb7f6a7c0ec6bff41;
      this.allowNbt = arg3_mb7f6a7c0ec6bff41;
   }

   private void parse() throws CommandSyntaxException {
      if (this.forTesting) {
         this.suggestions = this::suggestBlockIdOrTag;
      } else {
         this.suggestions = this::suggestItem;
      }

      if (this.reader.canRead() && this.reader.peek() == '#') {
         this.readTag();
         this.suggestions = this::suggestOpenVaguePropertiesOrNbt;
         if (this.reader.canRead() && this.reader.peek() == '[') {
            this.readVagueProperties();
            this.suggestions = this::suggestOpenNbt;
         }
      } else {
         this.readBlock();
         this.suggestions = this::suggestOpenPropertiesOrNbt;
         if (this.reader.canRead() && this.reader.peek() == '[') {
            this.readProperties();
            this.suggestions = this::suggestOpenNbt;
         }
      }

      if (this.allowNbt && this.reader.canRead() && this.reader.peek() == '{') {
         this.suggestions = SUGGEST_NOTHING;
         this.readNbt();
      }
   }

   public static BlockStateParser.BlockResult parseForBlock(
      HolderLookup<Block> arg0_m7c537eeb7858f132, String arg1_m7c537eeb7858f132, boolean arg2_m7c537eeb7858f132
   ) throws CommandSyntaxException {
      return parseForBlock(arg0_m7c537eeb7858f132, new StringReader(arg1_m7c537eeb7858f132), arg2_m7c537eeb7858f132);
   }

   private void readNbt() throws CommandSyntaxException {
      this.nbt = new TagParser(this.reader).readStruct();
   }

   private CompletableFuture<Suggestions> suggestOpenNbt(SuggestionsBuilder arg0_mf25493d94f8a84f8) {
      if (arg0_mf25493d94f8a84f8.getRemaining().isEmpty() && this.hasBlockEntity()) {
         arg0_mf25493d94f8a84f8.suggest(String.valueOf('{'));
      }

      return arg0_mf25493d94f8a84f8.buildFuture();
   }

   private CompletableFuture<Suggestions> suggestVaguePropertyNameOrEnd(SuggestionsBuilder arg0_m38eab4ee82e96034) {
      if (arg0_m38eab4ee82e96034.getRemaining().isEmpty()) {
         arg0_m38eab4ee82e96034.suggest(String.valueOf(']'));
      }

      return this.suggestVaguePropertyName(arg0_m38eab4ee82e96034);
   }

   private void readVagueProperties() throws CommandSyntaxException {
      this.reader.skip();
      this.suggestions = this::suggestVaguePropertyNameOrEnd;
      int local1_1_m1b0ae232f6c92b7f = -1;
      this.reader.skipWhitespace();

      while (this.reader.canRead() && this.reader.peek() != ']') {
         this.reader.skipWhitespace();
         int local2_3_m1b0ae232f6c92b7f = this.reader.getCursor();
         String local3_4_m1b0ae232f6c92b7f = this.reader.readString();
         if (this.vagueProperties.containsKey(local3_4_m1b0ae232f6c92b7f)) {
            this.reader.setCursor(local2_3_m1b0ae232f6c92b7f);
            throw ERROR_DUPLICATE_PROPERTY.createWithContext(this.reader, this.id.toString(), local3_4_m1b0ae232f6c92b7f);
         }

         this.reader.skipWhitespace();
         if (!this.reader.canRead() || this.reader.peek() != '=') {
            this.reader.setCursor(local2_3_m1b0ae232f6c92b7f);
            throw ERROR_EXPECTED_VALUE.createWithContext(this.reader, this.id.toString(), local3_4_m1b0ae232f6c92b7f);
         }

         this.reader.skip();
         this.reader.skipWhitespace();
         this.suggestions = arg1_m612c4ff932c51667 -> this.suggestVaguePropertyValue(arg1_m612c4ff932c51667, local3_4_m1b0ae232f6c92b7f);
         local1_1_m1b0ae232f6c92b7f = this.reader.getCursor();
         String local4_8_m1b0ae232f6c92b7f = this.reader.readString();
         this.vagueProperties.put(local3_4_m1b0ae232f6c92b7f, local4_8_m1b0ae232f6c92b7f);
         this.reader.skipWhitespace();
         if (this.reader.canRead()) {
            local1_1_m1b0ae232f6c92b7f = -1;
            if (this.reader.peek() != ',') {
               if (this.reader.peek() != ']') {
                  throw ERROR_EXPECTED_END_OF_PROPERTIES.createWithContext(this.reader);
               }
               break;
            }

            this.reader.skip();
            this.suggestions = this::suggestVaguePropertyName;
         }
      }

      if (this.reader.canRead()) {
         this.reader.skip();
      } else {
         if (local1_1_m1b0ae232f6c92b7f >= 0) {
            this.reader.setCursor(local1_1_m1b0ae232f6c92b7f);
         }

         throw ERROR_EXPECTED_END_OF_PROPERTIES.createWithContext(this.reader);
      }
   }

   public static String serialize(BlockState arg0_m1fb152d25dbab412) {
      StringBuilder local1_1_m1fb152d25dbab412 = new StringBuilder(
         arg0_m1fb152d25dbab412.getBlockHolder().unwrapKey().map(arg0_mb4eea28b6f945868 -> arg0_mb4eea28b6f945868.location().toString()).orElse("air")
      );
      if (!arg0_m1fb152d25dbab412.getProperties().isEmpty()) {
         local1_1_m1fb152d25dbab412.append('[');
         boolean local2_2_m1fb152d25dbab412 = false;

         for (Entry<Property<?>, Comparable<?>> local4_4_m1fb152d25dbab412 : arg0_m1fb152d25dbab412.getValues().entrySet()) {
            if (local2_2_m1fb152d25dbab412) {
               local1_1_m1fb152d25dbab412.append(',');
            }

            appendProperty(local1_1_m1fb152d25dbab412, local4_4_m1fb152d25dbab412.getKey(), local4_4_m1fb152d25dbab412.getValue());
            local2_2_m1fb152d25dbab412 = true;
         }

         local1_1_m1fb152d25dbab412.append(']');
      }

      return local1_1_m1fb152d25dbab412.toString();
   }

   public static Either<BlockStateParser.BlockResult, BlockStateParser.TagResult> parseForTesting(
      HolderLookup<Block> arg0_m2a3c5fd6119035f8, String arg1_m2a3c5fd6119035f8, boolean arg2_m2a3c5fd6119035f8
   ) throws CommandSyntaxException {
      return parseForTesting(arg0_m2a3c5fd6119035f8, new StringReader(arg1_m2a3c5fd6119035f8), arg2_m2a3c5fd6119035f8);
   }

   public static CompletableFuture<Suggestions> fillSuggestions(
      HolderLookup<Block> arg0_m32be7576049e59bc, SuggestionsBuilder arg1_m32be7576049e59bc, boolean arg2_m32be7576049e59bc, boolean arg3_m32be7576049e59bc
   ) {
      StringReader local4_1_m32be7576049e59bc = new StringReader(arg1_m32be7576049e59bc.getInput());
      local4_1_m32be7576049e59bc.setCursor(arg1_m32be7576049e59bc.getStart());
      BlockStateParser local5_2_m32be7576049e59bc = new BlockStateParser(
         arg0_m32be7576049e59bc, local4_1_m32be7576049e59bc, arg2_m32be7576049e59bc, arg3_m32be7576049e59bc
      );

      try {
         local5_2_m32be7576049e59bc.parse();
      } catch (CommandSyntaxException var7) {
      }

      return local5_2_m32be7576049e59bc.suggestions.apply(arg1_m32be7576049e59bc.createOffset(local4_1_m32be7576049e59bc.getCursor()));
   }

   private CompletableFuture<Suggestions> suggestOpenVaguePropertiesOrNbt(SuggestionsBuilder arg0_ma3aa6b5badcedbe7) {
      if (arg0_ma3aa6b5badcedbe7.getRemaining().isEmpty() && this.tag != null) {
         boolean local2_1_ma3aa6b5badcedbe7 = false;
         boolean local3_2_ma3aa6b5badcedbe7 = false;

         for (Holder<Block> local5_4_ma3aa6b5badcedbe7 : this.tag) {
            Block local6_5_ma3aa6b5badcedbe7 = local5_4_ma3aa6b5badcedbe7.value();
            local2_1_ma3aa6b5badcedbe7 |= !local6_5_ma3aa6b5badcedbe7.getStateDefinition().getProperties().isEmpty();
            local3_2_ma3aa6b5badcedbe7 |= local6_5_ma3aa6b5badcedbe7.defaultBlockState().hasBlockEntity();
            if (local2_1_ma3aa6b5badcedbe7 && local3_2_ma3aa6b5badcedbe7) {
               break;
            }
         }

         if (local2_1_ma3aa6b5badcedbe7) {
            arg0_ma3aa6b5badcedbe7.suggest(String.valueOf('['));
         }

         if (local3_2_ma3aa6b5badcedbe7) {
            arg0_ma3aa6b5badcedbe7.suggest(String.valueOf('{'));
         }
      }

      return arg0_ma3aa6b5badcedbe7.buildFuture();
   }

   private CompletableFuture<Suggestions> suggestTag(SuggestionsBuilder arg0_m6b999bc33df067ff) {
      return SharedSuggestionProvider.suggestResource(this.blocks.listTagIds().map(TagKey::location), arg0_m6b999bc33df067ff, String.valueOf('#'));
   }

   private static <T extends Comparable<T>> SuggestionsBuilder addSuggestions(SuggestionsBuilder arg0_m0dc455de6a3f9ee2, Property<T> arg1_m0dc455de6a3f9ee2) {
      for (T local3_2_m0dc455de6a3f9ee2 : arg1_m0dc455de6a3f9ee2.getPossibleValues()) {
         if (local3_2_m0dc455de6a3f9ee2 instanceof Integer local4_3_m0dc455de6a3f9ee2) {
            arg0_m0dc455de6a3f9ee2.suggest(local4_3_m0dc455de6a3f9ee2);
         } else {
            arg0_m0dc455de6a3f9ee2.suggest(arg1_m0dc455de6a3f9ee2.getName(local3_2_m0dc455de6a3f9ee2));
         }
      }

      return arg0_m0dc455de6a3f9ee2;
   }

   private void readProperties() throws CommandSyntaxException {
      this.reader.skip();
      this.suggestions = this::suggestPropertyNameOrEnd;
      this.reader.skipWhitespace();

      while (this.reader.canRead() && this.reader.peek() != ']') {
         this.reader.skipWhitespace();
         int local1_2_m9650e8fbbc4279ff = this.reader.getCursor();
         String local2_3_m9650e8fbbc4279ff = this.reader.readString();
         Property<?> local3_4_m9650e8fbbc4279ff = this.definition.getProperty(local2_3_m9650e8fbbc4279ff);
         if (local3_4_m9650e8fbbc4279ff == null) {
            this.reader.setCursor(local1_2_m9650e8fbbc4279ff);
            throw ERROR_UNKNOWN_PROPERTY.createWithContext(this.reader, this.id.toString(), local2_3_m9650e8fbbc4279ff);
         }

         if (this.properties.containsKey(local3_4_m9650e8fbbc4279ff)) {
            this.reader.setCursor(local1_2_m9650e8fbbc4279ff);
            throw ERROR_DUPLICATE_PROPERTY.createWithContext(this.reader, this.id.toString(), local2_3_m9650e8fbbc4279ff);
         }

         this.reader.skipWhitespace();
         this.suggestions = this::suggestEquals;
         if (!this.reader.canRead() || this.reader.peek() != '=') {
            throw ERROR_EXPECTED_VALUE.createWithContext(this.reader, this.id.toString(), local2_3_m9650e8fbbc4279ff);
         }

         this.reader.skip();
         this.reader.skipWhitespace();
         this.suggestions = arg1_m2edf20124127448f -> addSuggestions(arg1_m2edf20124127448f, local3_4_m9650e8fbbc4279ff).buildFuture();
         int local4_9_m9650e8fbbc4279ff = this.reader.getCursor();
         this.setValue(local3_4_m9650e8fbbc4279ff, this.reader.readString(), local4_9_m9650e8fbbc4279ff);
         this.suggestions = this::suggestNextPropertyOrEnd;
         this.reader.skipWhitespace();
         if (this.reader.canRead()) {
            if (this.reader.peek() != ',') {
               if (this.reader.peek() != ']') {
                  throw ERROR_EXPECTED_END_OF_PROPERTIES.createWithContext(this.reader);
               }
               break;
            }

            this.reader.skip();
            this.suggestions = this::suggestPropertyName;
         }
      }

      if (this.reader.canRead()) {
         this.reader.skip();
      } else {
         throw ERROR_EXPECTED_END_OF_PROPERTIES.createWithContext(this.reader);
      }
   }

   private CompletableFuture<Suggestions> suggestVaguePropertyValue(SuggestionsBuilder arg0_ma33ba1dc665faada, String arg1_ma33ba1dc665faada) {
      boolean local3_1_ma33ba1dc665faada = false;
      if (this.tag != null) {
         for (Holder<Block> local5_3_ma33ba1dc665faada : this.tag) {
            Block local6_4_ma33ba1dc665faada = local5_3_ma33ba1dc665faada.value();
            Property<?> local7_5_ma33ba1dc665faada = local6_4_ma33ba1dc665faada.getStateDefinition().getProperty(arg1_ma33ba1dc665faada);
            if (local7_5_ma33ba1dc665faada != null) {
               addSuggestions(arg0_ma33ba1dc665faada, local7_5_ma33ba1dc665faada);
            }

            if (!local3_1_ma33ba1dc665faada) {
               for (Property<?> local9_8_ma33ba1dc665faada : local6_4_ma33ba1dc665faada.getStateDefinition().getProperties()) {
                  if (!this.vagueProperties.containsKey(local9_8_ma33ba1dc665faada.getName())) {
                     local3_1_ma33ba1dc665faada = true;
                     break;
                  }
               }
            }
         }
      }

      if (local3_1_ma33ba1dc665faada) {
         arg0_ma33ba1dc665faada.suggest(String.valueOf(','));
      }

      arg0_ma33ba1dc665faada.suggest(String.valueOf(']'));
      return arg0_ma33ba1dc665faada.buildFuture();
   }

   private CompletableFuture<Suggestions> suggestNextPropertyOrEnd(SuggestionsBuilder arg0_m11e2f7f8517bc48f) {
      if (arg0_m11e2f7f8517bc48f.getRemaining().isEmpty()) {
         arg0_m11e2f7f8517bc48f.suggest(String.valueOf(']'));
      }

      if (arg0_m11e2f7f8517bc48f.getRemaining().isEmpty() && this.properties.size() < this.state.getProperties().size()) {
         arg0_m11e2f7f8517bc48f.suggest(String.valueOf(','));
      }

      return arg0_m11e2f7f8517bc48f.buildFuture();
   }

   private CompletableFuture<Suggestions> suggestOpenPropertiesOrNbt(SuggestionsBuilder arg0_ma095d918b62bb687) {
      if (arg0_ma095d918b62bb687.getRemaining().isEmpty()) {
         if (!this.definition.getProperties().isEmpty()) {
            arg0_ma095d918b62bb687.suggest(String.valueOf('['));
         }

         if (this.state.hasBlockEntity()) {
            arg0_ma095d918b62bb687.suggest(String.valueOf('{'));
         }
      }

      return arg0_ma095d918b62bb687.buildFuture();
   }

   private CompletableFuture<Suggestions> suggestVaguePropertyName(SuggestionsBuilder arg0_m605c00ef43a0b899) {
      String local2_1_m605c00ef43a0b899 = arg0_m605c00ef43a0b899.getRemaining().toLowerCase(Locale.ROOT);
      if (this.tag != null) {
         for (Holder<Block> local4_3_m605c00ef43a0b899 : this.tag) {
            for (Property<?> local6_5_m605c00ef43a0b899 : local4_3_m605c00ef43a0b899.value().getStateDefinition().getProperties()) {
               if (!this.vagueProperties.containsKey(local6_5_m605c00ef43a0b899.getName())
                  && local6_5_m605c00ef43a0b899.getName().startsWith(local2_1_m605c00ef43a0b899)) {
                  arg0_m605c00ef43a0b899.suggest(local6_5_m605c00ef43a0b899.getName() + "=");
               }
            }
         }
      }

      return arg0_m605c00ef43a0b899.buildFuture();
   }

   public static BlockStateParser.BlockResult parseForBlock(
      HolderLookup<Block> arg0_m01eb2836c4e0fe01, StringReader arg1_m01eb2836c4e0fe01, boolean arg2_m01eb2836c4e0fe01
   ) throws CommandSyntaxException {
      int local3_1_m01eb2836c4e0fe01 = arg1_m01eb2836c4e0fe01.getCursor();

      try {
         BlockStateParser local4_2_m01eb2836c4e0fe01 = new BlockStateParser(arg0_m01eb2836c4e0fe01, arg1_m01eb2836c4e0fe01, false, arg2_m01eb2836c4e0fe01);
         local4_2_m01eb2836c4e0fe01.parse();
         return new BlockStateParser.BlockResult(local4_2_m01eb2836c4e0fe01.state, local4_2_m01eb2836c4e0fe01.properties, local4_2_m01eb2836c4e0fe01.nbt);
      } catch (CommandSyntaxException local4_5_m01eb2836c4e0fe01) {
         arg1_m01eb2836c4e0fe01.setCursor(local3_1_m01eb2836c4e0fe01);
         throw local4_5_m01eb2836c4e0fe01;
      }
   }

   private void readTag() throws CommandSyntaxException {
      if (!this.forTesting) {
         throw ERROR_NO_TAGS_ALLOWED.createWithContext(this.reader);
      }

      int local1_2_m42199f8adfbb180f = this.reader.getCursor();
      this.reader.expect('#');
      this.suggestions = this::suggestTag;
      ResourceLocation local2_3_m42199f8adfbb180f = ResourceLocation.read(this.reader);
      this.tag = this.blocks.get(TagKey.create(Registries.BLOCK, local2_3_m42199f8adfbb180f)).orElseThrow(() -> {
         this.reader.setCursor(local1_2_m42199f8adfbb180f);
         return ERROR_UNKNOWN_TAG.createWithContext(this.reader, local2_3_m42199f8adfbb180f.toString());
      });
   }

   private CompletableFuture<Suggestions> suggestBlockIdOrTag(SuggestionsBuilder arg0_md873901b40136074) {
      this.suggestTag(arg0_md873901b40136074);
      this.suggestItem(arg0_md873901b40136074);
      return arg0_md873901b40136074.buildFuture();
   }

   private CompletableFuture<Suggestions> suggestEquals(SuggestionsBuilder arg0_m12bffde475675e9a) {
      if (arg0_m12bffde475675e9a.getRemaining().isEmpty()) {
         arg0_m12bffde475675e9a.suggest(String.valueOf('='));
      }

      return arg0_m12bffde475675e9a.buildFuture();
   }

   private void readBlock() throws CommandSyntaxException {
      int local1_1_m9527bc87dd565581 = this.reader.getCursor();
      this.id = ResourceLocation.read(this.reader);
      Block local2_2_m9527bc87dd565581 = this.blocks.get(ResourceKey.create(Registries.BLOCK, this.id)).orElseThrow(() -> {
         this.reader.setCursor(local1_1_m9527bc87dd565581);
         return ERROR_UNKNOWN_BLOCK.createWithContext(this.reader, this.id.toString());
      }).value();
      this.definition = local2_2_m9527bc87dd565581.getStateDefinition();
      this.state = local2_2_m9527bc87dd565581.defaultBlockState();
   }

   private CompletableFuture<Suggestions> suggestItem(SuggestionsBuilder arg0_m1f4e181d9eb20b7a) {
      return SharedSuggestionProvider.suggestResource(this.blocks.listElementIds().map(ResourceKey::location), arg0_m1f4e181d9eb20b7a);
   }

   private <T extends Comparable<T>> void setValue(Property<T> arg0_mf0ad828eb6c3919b, String arg1_mf0ad828eb6c3919b, int arg2_mf0ad828eb6c3919b) throws CommandSyntaxException {
      Optional<T> local4_1_mf0ad828eb6c3919b = arg0_mf0ad828eb6c3919b.getValue(arg1_mf0ad828eb6c3919b);
      if (local4_1_mf0ad828eb6c3919b.isPresent()) {
         this.state = this.state.setValue(arg0_mf0ad828eb6c3919b, local4_1_mf0ad828eb6c3919b.get());
         this.properties.put(arg0_mf0ad828eb6c3919b, local4_1_mf0ad828eb6c3919b.get());
      } else {
         this.reader.setCursor(arg2_mf0ad828eb6c3919b);
         throw ERROR_INVALID_VALUE.createWithContext(this.reader, this.id.toString(), arg0_mf0ad828eb6c3919b.getName(), arg1_mf0ad828eb6c3919b);
      }
   }

   public record BlockResult(BlockState blockState, Map<Property<?>, Comparable<?>> properties, @Nullable CompoundTag nbt) {
   }

   public record TagResult(HolderSet<Block> tag, Map<String, String> vagueProperties, @Nullable CompoundTag nbt) {
   }
}
