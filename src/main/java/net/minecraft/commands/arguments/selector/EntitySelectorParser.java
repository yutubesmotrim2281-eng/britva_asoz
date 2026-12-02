package net.minecraft.commands.arguments.selector;

import com.google.common.primitives.Doubles;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import javax.annotation.Nullable;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.WrappedMinMaxBounds;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.selector.options.EntitySelectorOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EntitySelectorParser {
   public static final char SYNTAX_SELECTOR_START = '@';
   private static final char SYNTAX_OPTIONS_START = '[';
   private static final char SYNTAX_OPTIONS_END = ']';
   public static final char SYNTAX_OPTIONS_KEY_VALUE_SEPARATOR = '=';
   private static final char SYNTAX_OPTIONS_SEPARATOR = ',';
   public static final char SYNTAX_NOT = '!';
   public static final char SYNTAX_TAG = '#';
   private static final char SELECTOR_NEAREST_PLAYER = 'p';
   private static final char SELECTOR_ALL_PLAYERS = 'a';
   private static final char SELECTOR_RANDOM_PLAYERS = 'r';
   private static final char SELECTOR_CURRENT_ENTITY = 's';
   private static final char SELECTOR_ALL_ENTITIES = 'e';
   private static final char SELECTOR_NEAREST_ENTITY = 'n';
   public static final SimpleCommandExceptionType ERROR_INVALID_NAME_OR_UUID = new SimpleCommandExceptionType(Component.translatable("argument.entity.invalid"));
   public static final DynamicCommandExceptionType ERROR_UNKNOWN_SELECTOR_TYPE = new DynamicCommandExceptionType(
      arg0_mdbf0b373a0137a77 -> Component.translatableEscape("argument.entity.selector.unknown", arg0_mdbf0b373a0137a77)
   );
   public static final SimpleCommandExceptionType ERROR_SELECTORS_NOT_ALLOWED = new SimpleCommandExceptionType(
      Component.translatable("argument.entity.selector.not_allowed")
   );
   public static final SimpleCommandExceptionType ERROR_MISSING_SELECTOR_TYPE = new SimpleCommandExceptionType(
      Component.translatable("argument.entity.selector.missing")
   );
   public static final SimpleCommandExceptionType ERROR_EXPECTED_END_OF_OPTIONS = new SimpleCommandExceptionType(
      Component.translatable("argument.entity.options.unterminated")
   );
   public static final DynamicCommandExceptionType ERROR_EXPECTED_OPTION_VALUE = new DynamicCommandExceptionType(
      arg0_m69cd712405d09ac9 -> Component.translatableEscape("argument.entity.options.valueless", arg0_m69cd712405d09ac9)
   );
   public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_NEAREST = (arg0_m05d426ab6eb7c33a, arg1_m05d426ab6eb7c33a) -> arg1_m05d426ab6eb7c33a.sort(
      (arg1_m17153a8e23eed037, arg2_m17153a8e23eed037) -> Doubles.compare(
         arg1_m17153a8e23eed037.distanceToSqr(arg0_m05d426ab6eb7c33a), arg2_m17153a8e23eed037.distanceToSqr(arg0_m05d426ab6eb7c33a)
      )
   );
   public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_FURTHEST = (arg0_m0a74a09aa125a4a9, arg1_m0a74a09aa125a4a9) -> arg1_m0a74a09aa125a4a9.sort(
      (arg1_mbb5ba49e58b4c916, arg2_mbb5ba49e58b4c916) -> Doubles.compare(
         arg2_mbb5ba49e58b4c916.distanceToSqr(arg0_m0a74a09aa125a4a9), arg1_mbb5ba49e58b4c916.distanceToSqr(arg0_m0a74a09aa125a4a9)
      )
   );
   public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_RANDOM = (arg0_m6eee91ace96e4c0c, arg1_m6eee91ace96e4c0c) -> Collections.shuffle(
      arg1_m6eee91ace96e4c0c
   );
   public static final BiFunction<SuggestionsBuilder, Consumer<SuggestionsBuilder>, CompletableFuture<Suggestions>> SUGGEST_NOTHING = (arg0_m2a7a9c59b88c1d0e, arg1_m2a7a9c59b88c1d0e) -> arg0_m2a7a9c59b88c1d0e.buildFuture();
   private final StringReader reader;
   private final boolean allowSelectors;
   private int maxResults;
   private boolean includesEntities;
   private boolean worldLimited;
   private MinMaxBounds.Doubles distance = MinMaxBounds.Doubles.ANY;
   private MinMaxBounds.Ints level = MinMaxBounds.Ints.ANY;
   @Nullable
   private Double x;
   @Nullable
   private Double y;
   @Nullable
   private Double z;
   @Nullable
   private Double deltaX;
   @Nullable
   private Double deltaY;
   @Nullable
   private Double deltaZ;
   private WrappedMinMaxBounds rotX = WrappedMinMaxBounds.ANY;
   private WrappedMinMaxBounds rotY = WrappedMinMaxBounds.ANY;
   private final List<Predicate<Entity>> predicates = new ArrayList<>();
   private BiConsumer<Vec3, List<? extends Entity>> order = EntitySelector.ORDER_ARBITRARY;
   private boolean currentEntity;
   @Nullable
   private String playerName;
   private int startPosition;
   @Nullable
   private UUID entityUUID;
   private BiFunction<SuggestionsBuilder, Consumer<SuggestionsBuilder>, CompletableFuture<Suggestions>> suggestions = SUGGEST_NOTHING;
   private boolean hasNameEquals;
   private boolean hasNameNotEquals;
   private boolean isLimited;
   private boolean isSorted;
   private boolean hasGamemodeEquals;
   private boolean hasGamemodeNotEquals;
   private boolean hasTeamEquals;
   private boolean hasTeamNotEquals;
   @Nullable
   private EntityType<?> type;
   private boolean typeInverse;
   private boolean hasScores;
   private boolean hasAdvancements;
   private boolean usesSelectors;

   public boolean hasTeamNotEquals() {
      return this.hasTeamNotEquals;
   }

   public void setMaxResults(int arg0_m7d95af1899f66209) {
      this.maxResults = arg0_m7d95af1899f66209;
   }

   public void setDeltaX(double arg0_mc81b86866780fc45) {
      this.deltaX = arg0_mc81b86866780fc45;
   }

   private CompletableFuture<Suggestions> suggestOptionsKey(SuggestionsBuilder arg0_m9219273ac1401c4a, Consumer<SuggestionsBuilder> arg1_m9219273ac1401c4a) {
      EntitySelectorOptions.suggestNames(this, arg0_m9219273ac1401c4a);
      return arg0_m9219273ac1401c4a.buildFuture();
   }

   public boolean isSorted() {
      return this.isSorted;
   }

   private Predicate<Entity> createRotationPredicate(WrappedMinMaxBounds arg0_me4451f1ef9eb4654, ToDoubleFunction<Entity> arg1_me4451f1ef9eb4654) {
      double local3_3_me4451f1ef9eb4654 = Mth.wrapDegrees(arg0_me4451f1ef9eb4654.min() == null ? 0.0F : arg0_me4451f1ef9eb4654.min());
      double local5_6_me4451f1ef9eb4654 = Mth.wrapDegrees(arg0_me4451f1ef9eb4654.max() == null ? 359.0F : arg0_me4451f1ef9eb4654.max());
      return arg3_m05a8f59222e9fc29 -> {
         double local6_1_m05a8f59222e9fc29 = Mth.wrapDegrees(arg1_me4451f1ef9eb4654.applyAsDouble(arg3_m05a8f59222e9fc29));
         return local3_3_me4451f1ef9eb4654 > local5_6_me4451f1ef9eb4654
            ? local6_1_m05a8f59222e9fc29 >= local3_3_me4451f1ef9eb4654 || local6_1_m05a8f59222e9fc29 <= local5_6_me4451f1ef9eb4654
            : local6_1_m05a8f59222e9fc29 >= local3_3_me4451f1ef9eb4654 && local6_1_m05a8f59222e9fc29 <= local5_6_me4451f1ef9eb4654;
      };
   }

   @Nullable
   public Double getDeltaX() {
      return this.deltaX;
   }

   public MinMaxBounds.Doubles getDistance() {
      return this.distance;
   }

   public void setHasNameEquals(boolean arg0_m2d5d57be91edd94a) {
      this.hasNameEquals = arg0_m2d5d57be91edd94a;
   }

   protected void parseSelector() throws CommandSyntaxException {
      this.usesSelectors = true;
      this.suggestions = this::suggestSelector;
      if (!this.reader.canRead()) {
         throw ERROR_MISSING_SELECTOR_TYPE.createWithContext(this.reader);
      }

      label28: {
         int local1_2_m5ccdedcb9d64931f = this.reader.getCursor();
         char local2_3_m5ccdedcb9d64931f = this.reader.read();
         switch (local2_3_m5ccdedcb9d64931f) {
            case 'a':
               this.maxResults = Integer.MAX_VALUE;
               this.includesEntities = false;
               this.order = EntitySelector.ORDER_ARBITRARY;
               this.limitToType(EntityType.PLAYER);
               break label28;
            case 'b':
            case 'c':
            case 'd':
            case 'f':
            case 'g':
            case 'h':
            case 'i':
            case 'j':
            case 'k':
            case 'l':
            case 'm':
            case 'o':
            case 'q':
            default:
               this.reader.setCursor(local1_2_m5ccdedcb9d64931f);
               throw ERROR_UNKNOWN_SELECTOR_TYPE.createWithContext(this.reader, "@" + local2_3_m5ccdedcb9d64931f);
            case 'e':
               this.maxResults = Integer.MAX_VALUE;
               this.includesEntities = true;
               this.order = EntitySelector.ORDER_ARBITRARY;
               break;
            case 'n':
               this.maxResults = 1;
               this.includesEntities = true;
               this.order = ORDER_NEAREST;
               break;
            case 'p':
               this.maxResults = 1;
               this.includesEntities = false;
               this.order = ORDER_NEAREST;
               this.limitToType(EntityType.PLAYER);
               break label28;
            case 'r':
               this.maxResults = 1;
               this.includesEntities = false;
               this.order = ORDER_RANDOM;
               this.limitToType(EntityType.PLAYER);
               break label28;
            case 's':
               this.maxResults = 1;
               this.includesEntities = true;
               this.currentEntity = true;
               break label28;
         }

         this.predicates.add(Entity::isAlive);
      }

      this.suggestions = this::suggestOpenOptions;
      if (this.reader.canRead() && this.reader.peek() == '[') {
         this.reader.skip();
         this.suggestions = this::suggestOptionsKeyOrClose;
         this.parseOptions();
      }
   }

   public static <S> boolean allowSelectors(S arg0_m4b43644372f019dc) {
      return arg0_m4b43644372f019dc instanceof SharedSuggestionProvider local1_1_m4b43644372f019dc && local1_1_m4b43644372f019dc.hasPermission(2);
   }

   @Nullable
   public Double getX() {
      return this.x;
   }

   @Nullable
   public Double getZ() {
      return this.z;
   }

   public boolean hasTeamEquals() {
      return this.hasTeamEquals;
   }

   public EntitySelectorParser(StringReader arg0_ma2545d982490ec63, boolean arg1_ma2545d982490ec63) {
      this.reader = arg0_ma2545d982490ec63;
      this.allowSelectors = arg1_ma2545d982490ec63;
   }

   public void addPredicate(Predicate<Entity> arg0_m41ebfe6792312caf) {
      this.predicates.add(arg0_m41ebfe6792312caf);
   }

   private CompletableFuture<Suggestions> suggestName(SuggestionsBuilder arg0_m8a2cf3a95b9aa7ec, Consumer<SuggestionsBuilder> arg1_m8a2cf3a95b9aa7ec) {
      SuggestionsBuilder local3_1_m8a2cf3a95b9aa7ec = arg0_m8a2cf3a95b9aa7ec.createOffset(this.startPosition);
      arg1_m8a2cf3a95b9aa7ec.accept(local3_1_m8a2cf3a95b9aa7ec);
      return arg0_m8a2cf3a95b9aa7ec.add(local3_1_m8a2cf3a95b9aa7ec).buildFuture();
   }

   public boolean isTag() {
      this.reader.skipWhitespace();
      if (this.reader.canRead() && this.reader.peek() == '#') {
         this.reader.skip();
         this.reader.skipWhitespace();
         return true;
      } else {
         return false;
      }
   }

   public void setDeltaZ(double arg0_m935714d9a0970ba8) {
      this.deltaZ = arg0_m935714d9a0970ba8;
   }

   public void setY(double arg0_m52547bc92ba71a58) {
      this.y = arg0_m52547bc92ba71a58;
   }

   public WrappedMinMaxBounds getRotY() {
      return this.rotY;
   }

   public void setOrder(BiConsumer<Vec3, List<? extends Entity>> arg0_ma8a11c1937b7544e) {
      this.order = arg0_ma8a11c1937b7544e;
   }

   public void setLevel(MinMaxBounds.Ints arg0_mfe9b61b92ca0c568) {
      this.level = arg0_mfe9b61b92ca0c568;
   }

   public boolean hasNameEquals() {
      return this.hasNameEquals;
   }

   private static void fillSelectorSuggestions(SuggestionsBuilder arg0_m6be53133dbbbd871) {
      arg0_m6be53133dbbbd871.suggest("@p", Component.translatable("argument.entity.selector.nearestPlayer"));
      arg0_m6be53133dbbbd871.suggest("@a", Component.translatable("argument.entity.selector.allPlayers"));
      arg0_m6be53133dbbbd871.suggest("@r", Component.translatable("argument.entity.selector.randomPlayer"));
      arg0_m6be53133dbbbd871.suggest("@s", Component.translatable("argument.entity.selector.self"));
      arg0_m6be53133dbbbd871.suggest("@e", Component.translatable("argument.entity.selector.allEntities"));
      arg0_m6be53133dbbbd871.suggest("@n", Component.translatable("argument.entity.selector.nearestEntity"));
   }

   public BiConsumer<Vec3, List<? extends Entity>> getOrder() {
      return this.order;
   }

   public void setTypeLimitedInversely() {
      this.typeInverse = true;
   }

   public void setWorldLimited() {
      this.worldLimited = true;
   }

   public boolean hasNameNotEquals() {
      return this.hasNameNotEquals;
   }

   public void setDeltaY(double arg0_mb3dc11af6e3cb4a4) {
      this.deltaY = arg0_mb3dc11af6e3cb4a4;
   }

   public void setX(double arg0_mdedc22b114252335) {
      this.x = arg0_mdedc22b114252335;
   }

   public void setHasTeamNotEquals(boolean arg0_m7a94a71afd786c7d) {
      this.hasTeamNotEquals = arg0_m7a94a71afd786c7d;
   }

   public MinMaxBounds.Ints getLevel() {
      return this.level;
   }

   public StringReader getReader() {
      return this.reader;
   }

   public void setHasGamemodeNotEquals(boolean arg0_m17b36f7f26139b52) {
      this.hasGamemodeNotEquals = arg0_m17b36f7f26139b52;
   }

   public boolean hasGamemodeNotEquals() {
      return this.hasGamemodeNotEquals;
   }

   public boolean isCurrentEntity() {
      return this.currentEntity;
   }

   public void setSorted(boolean arg0_m75ec27d20d8ccc93) {
      this.isSorted = arg0_m75ec27d20d8ccc93;
   }

   private CompletableFuture<Suggestions> suggestSelector(SuggestionsBuilder arg0_m0e5098443a92f1dd, Consumer<SuggestionsBuilder> arg1_m0e5098443a92f1dd) {
      SuggestionsBuilder local3_1_m0e5098443a92f1dd = arg0_m0e5098443a92f1dd.createOffset(arg0_m0e5098443a92f1dd.getStart() - 1);
      fillSelectorSuggestions(local3_1_m0e5098443a92f1dd);
      arg0_m0e5098443a92f1dd.add(local3_1_m0e5098443a92f1dd);
      return arg0_m0e5098443a92f1dd.buildFuture();
   }

   public void setHasAdvancements(boolean arg0_m16ba739a91a0fd5b) {
      this.hasAdvancements = arg0_m16ba739a91a0fd5b;
   }

   public EntitySelector getSelector() {
      AABB local1_2_m229df8d4c2e511df;
      if (this.deltaX == null && this.deltaY == null && this.deltaZ == null) {
         if (this.distance.max().isPresent()) {
            double local2_1_m229df8d4c2e511df = this.distance.max().get();
            local1_2_m229df8d4c2e511df = new AABB(
               -local2_1_m229df8d4c2e511df,
               -local2_1_m229df8d4c2e511df,
               -local2_1_m229df8d4c2e511df,
               local2_1_m229df8d4c2e511df + 1.0,
               local2_1_m229df8d4c2e511df + 1.0,
               local2_1_m229df8d4c2e511df + 1.0
            );
         } else {
            local1_2_m229df8d4c2e511df = null;
         }
      } else {
         local1_2_m229df8d4c2e511df = this.createAabb(
            this.deltaX == null ? 0.0 : this.deltaX, this.deltaY == null ? 0.0 : this.deltaY, this.deltaZ == null ? 0.0 : this.deltaZ
         );
      }

      Function<Vec3, Vec3> local2_13_m229df8d4c2e511df;
      if (this.x == null && this.y == null && this.z == null) {
         local2_13_m229df8d4c2e511df = arg0_m1826952e59b06516 -> arg0_m1826952e59b06516;
      } else {
         local2_13_m229df8d4c2e511df = arg0_m073ca8c2109f40c3 -> new Vec3(
            this.x == null ? arg0_m073ca8c2109f40c3.x : this.x,
            this.y == null ? arg0_m073ca8c2109f40c3.y : this.y,
            this.z == null ? arg0_m073ca8c2109f40c3.z : this.z
         );
      }

      return new EntitySelector(
         this.maxResults,
         this.includesEntities,
         this.worldLimited,
         List.copyOf(this.predicates),
         this.distance,
         local2_13_m229df8d4c2e511df,
         local1_2_m229df8d4c2e511df,
         this.order,
         this.currentEntity,
         this.playerName,
         this.entityUUID,
         this.type,
         this.usesSelectors
      );
   }

   private CompletableFuture<Suggestions> suggestOptionsNextOrClose(
      SuggestionsBuilder arg0_mab9f48b3f339d5c8, Consumer<SuggestionsBuilder> arg1_mab9f48b3f339d5c8
   ) {
      arg0_mab9f48b3f339d5c8.suggest(String.valueOf(','));
      arg0_mab9f48b3f339d5c8.suggest(String.valueOf(']'));
      return arg0_mab9f48b3f339d5c8.buildFuture();
   }

   public void setHasTeamEquals(boolean arg0_m6a6a029c0d6e0d8d) {
      this.hasTeamEquals = arg0_m6a6a029c0d6e0d8d;
   }

   public WrappedMinMaxBounds getRotX() {
      return this.rotX;
   }

   @Nullable
   public Double getDeltaY() {
      return this.deltaY;
   }

   public void setLimited(boolean arg0_m274991fdae850c71) {
      this.isLimited = arg0_m274991fdae850c71;
   }

   public void setHasScores(boolean arg0_me9e55b10a1a5c305) {
      this.hasScores = arg0_me9e55b10a1a5c305;
   }

   public boolean isLimited() {
      return this.isLimited;
   }

   public boolean isTypeLimited() {
      return this.type != null;
   }

   protected void parseOptions() throws CommandSyntaxException {
      this.suggestions = this::suggestOptionsKey;
      this.reader.skipWhitespace();

      while (this.reader.canRead() && this.reader.peek() != ']') {
         this.reader.skipWhitespace();
         int local1_2_mc6a6e07773788133 = this.reader.getCursor();
         String local2_3_mc6a6e07773788133 = this.reader.readString();
         EntitySelectorOptions.Modifier local3_4_mc6a6e07773788133 = EntitySelectorOptions.get(this, local2_3_mc6a6e07773788133, local1_2_mc6a6e07773788133);
         this.reader.skipWhitespace();
         if (!this.reader.canRead() || this.reader.peek() != '=') {
            this.reader.setCursor(local1_2_mc6a6e07773788133);
            throw ERROR_EXPECTED_OPTION_VALUE.createWithContext(this.reader, local2_3_mc6a6e07773788133);
         }

         this.reader.skip();
         this.reader.skipWhitespace();
         this.suggestions = SUGGEST_NOTHING;
         local3_4_mc6a6e07773788133.handle(this);
         this.reader.skipWhitespace();
         this.suggestions = this::suggestOptionsNextOrClose;
         if (this.reader.canRead()) {
            if (this.reader.peek() != ',') {
               if (this.reader.peek() != ']') {
                  throw ERROR_EXPECTED_END_OF_OPTIONS.createWithContext(this.reader);
               }
               break;
            }

            this.reader.skip();
            this.suggestions = this::suggestOptionsKey;
         }
      }

      if (this.reader.canRead()) {
         this.reader.skip();
         this.suggestions = SUGGEST_NOTHING;
      } else {
         throw ERROR_EXPECTED_END_OF_OPTIONS.createWithContext(this.reader);
      }
   }

   protected void parseNameOrUUID() throws CommandSyntaxException {
      if (this.reader.canRead()) {
         this.suggestions = this::suggestName;
      }

      int local1_2_m0a0393756b0a227f = this.reader.getCursor();
      String local2_3_m0a0393756b0a227f = this.reader.readString();

      try {
         this.entityUUID = UUID.fromString(local2_3_m0a0393756b0a227f);
         this.includesEntities = true;
      } catch (IllegalArgumentException local3_6_m0a0393756b0a227f) {
         if (local2_3_m0a0393756b0a227f.isEmpty() || local2_3_m0a0393756b0a227f.length() > 16) {
            this.reader.setCursor(local1_2_m0a0393756b0a227f);
            throw ERROR_INVALID_NAME_OR_UUID.createWithContext(this.reader);
         }

         this.includesEntities = false;
         this.playerName = local2_3_m0a0393756b0a227f;
      }

      this.maxResults = 1;
   }

   public boolean hasScores() {
      return this.hasScores;
   }

   public CompletableFuture<Suggestions> fillSuggestions(SuggestionsBuilder arg0_mdc8e1dbd35472c57, Consumer<SuggestionsBuilder> arg1_mdc8e1dbd35472c57) {
      return this.suggestions.apply(arg0_mdc8e1dbd35472c57.createOffset(this.reader.getCursor()), arg1_mdc8e1dbd35472c57);
   }

   private void finalizePredicates() {
      if (this.rotX != WrappedMinMaxBounds.ANY) {
         this.predicates.add(this.createRotationPredicate(this.rotX, Entity::getXRot));
      }

      if (this.rotY != WrappedMinMaxBounds.ANY) {
         this.predicates.add(this.createRotationPredicate(this.rotY, Entity::getYRot));
      }

      if (!this.level.isAny()) {
         this.predicates
            .add(
               arg0_m410542e281dfb742 -> !(arg0_m410542e281dfb742 instanceof ServerPlayer)
                  ? false
                  : this.level.matches(((ServerPlayer)arg0_m410542e281dfb742).experienceLevel)
            );
      }
   }

   public void setHasNameNotEquals(boolean arg0_mc415c9861979ef64) {
      this.hasNameNotEquals = arg0_mc415c9861979ef64;
   }

   public boolean isTypeLimitedInversely() {
      return this.typeInverse;
   }

   private CompletableFuture<Suggestions> suggestEquals(SuggestionsBuilder arg0_mb37b819f662a9404, Consumer<SuggestionsBuilder> arg1_mb37b819f662a9404) {
      arg0_mb37b819f662a9404.suggest(String.valueOf('='));
      return arg0_mb37b819f662a9404.buildFuture();
   }

   public void setZ(double arg0_m5ffc598582a19df7) {
      this.z = arg0_m5ffc598582a19df7;
   }

   public void setSuggestions(BiFunction<SuggestionsBuilder, Consumer<SuggestionsBuilder>, CompletableFuture<Suggestions>> arg0_mb0398118a059261d) {
      this.suggestions = arg0_mb0398118a059261d;
   }

   public boolean hasGamemodeEquals() {
      return this.hasGamemodeEquals;
   }

   @Nullable
   public Double getDeltaZ() {
      return this.deltaZ;
   }

   public void setIncludesEntities(boolean arg0_m1e570ab915bb255a) {
      this.includesEntities = arg0_m1e570ab915bb255a;
   }

   private CompletableFuture<Suggestions> suggestOptionsKeyOrClose(
      SuggestionsBuilder arg0_mcf29ff770b04eb62, Consumer<SuggestionsBuilder> arg1_mcf29ff770b04eb62
   ) {
      arg0_mcf29ff770b04eb62.suggest(String.valueOf(']'));
      EntitySelectorOptions.suggestNames(this, arg0_mcf29ff770b04eb62);
      return arg0_mcf29ff770b04eb62.buildFuture();
   }

   public void setRotY(WrappedMinMaxBounds arg0_m014c4d93ce207ef1) {
      this.rotY = arg0_m014c4d93ce207ef1;
   }

   public void setHasGamemodeEquals(boolean arg0_m502674c825814565) {
      this.hasGamemodeEquals = arg0_m502674c825814565;
   }

   public void limitToType(EntityType<?> arg0_me224ba9068270b9f) {
      this.type = arg0_me224ba9068270b9f;
   }

   private AABB createAabb(double arg0_mb98ce3bf09c10339, double arg1_mb98ce3bf09c10339, double arg2_mb98ce3bf09c10339) {
      boolean local7_3_mb98ce3bf09c10339 = arg0_mb98ce3bf09c10339 < 0.0;
      boolean local8_6_mb98ce3bf09c10339 = arg1_mb98ce3bf09c10339 < 0.0;
      boolean local9_9_mb98ce3bf09c10339 = arg2_mb98ce3bf09c10339 < 0.0;
      double local10_12_mb98ce3bf09c10339 = local7_3_mb98ce3bf09c10339 ? arg0_mb98ce3bf09c10339 : 0.0;
      double local12_15_mb98ce3bf09c10339 = local8_6_mb98ce3bf09c10339 ? arg1_mb98ce3bf09c10339 : 0.0;
      double local14_18_mb98ce3bf09c10339 = local9_9_mb98ce3bf09c10339 ? arg2_mb98ce3bf09c10339 : 0.0;
      double local16_21_mb98ce3bf09c10339 = (local7_3_mb98ce3bf09c10339 ? 0.0 : arg0_mb98ce3bf09c10339) + 1.0;
      double local18_24_mb98ce3bf09c10339 = (local8_6_mb98ce3bf09c10339 ? 0.0 : arg1_mb98ce3bf09c10339) + 1.0;
      double local20_27_mb98ce3bf09c10339 = (local9_9_mb98ce3bf09c10339 ? 0.0 : arg2_mb98ce3bf09c10339) + 1.0;
      return new AABB(
         local10_12_mb98ce3bf09c10339,
         local12_15_mb98ce3bf09c10339,
         local14_18_mb98ce3bf09c10339,
         local16_21_mb98ce3bf09c10339,
         local18_24_mb98ce3bf09c10339,
         local20_27_mb98ce3bf09c10339
      );
   }

   public EntitySelector parse() throws CommandSyntaxException {
      this.startPosition = this.reader.getCursor();
      this.suggestions = this::suggestNameOrSelector;
      if (this.reader.canRead() && this.reader.peek() == '@') {
         if (!this.allowSelectors) {
            throw ERROR_SELECTORS_NOT_ALLOWED.createWithContext(this.reader);
         }

         this.reader.skip();
         this.parseSelector();
      } else {
         this.parseNameOrUUID();
      }

      this.finalizePredicates();
      return this.getSelector();
   }

   private CompletableFuture<Suggestions> suggestNameOrSelector(SuggestionsBuilder arg0_mb48f5165c00e70d7, Consumer<SuggestionsBuilder> arg1_mb48f5165c00e70d7) {
      arg1_mb48f5165c00e70d7.accept(arg0_mb48f5165c00e70d7);
      if (this.allowSelectors) {
         fillSelectorSuggestions(arg0_mb48f5165c00e70d7);
      }

      return arg0_mb48f5165c00e70d7.buildFuture();
   }

   public boolean shouldInvertValue() {
      this.reader.skipWhitespace();
      if (this.reader.canRead() && this.reader.peek() == '!') {
         this.reader.skip();
         this.reader.skipWhitespace();
         return true;
      } else {
         return false;
      }
   }

   public void setDistance(MinMaxBounds.Doubles arg0_m2de392cef275b88a) {
      this.distance = arg0_m2de392cef275b88a;
   }

   @Nullable
   public Double getY() {
      return this.y;
   }

   public boolean hasAdvancements() {
      return this.hasAdvancements;
   }

   public void setRotX(WrappedMinMaxBounds arg0_md5dd1b042c54a8ba) {
      this.rotX = arg0_md5dd1b042c54a8ba;
   }

   private CompletableFuture<Suggestions> suggestOpenOptions(SuggestionsBuilder arg0_mc0ad20b1c2b3c521, Consumer<SuggestionsBuilder> arg1_mc0ad20b1c2b3c521) {
      arg0_mc0ad20b1c2b3c521.suggest(String.valueOf('['));
      return arg0_mc0ad20b1c2b3c521.buildFuture();
   }
}
