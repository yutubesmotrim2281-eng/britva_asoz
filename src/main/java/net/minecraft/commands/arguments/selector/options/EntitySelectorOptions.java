package net.minecraft.commands.arguments.selector.options;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.WrappedMinMaxBounds;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;

public class EntitySelectorOptions {
   private static final Map<String, EntitySelectorOptions.Option> OPTIONS = Maps.newHashMap();
   public static final DynamicCommandExceptionType ERROR_UNKNOWN_OPTION = new DynamicCommandExceptionType(
      arg0_m4e7fd79b9c035996 -> Component.translatableEscape("argument.entity.options.unknown", arg0_m4e7fd79b9c035996)
   );
   public static final DynamicCommandExceptionType ERROR_INAPPLICABLE_OPTION = new DynamicCommandExceptionType(
      arg0_m4db17af224012059 -> Component.translatableEscape("argument.entity.options.inapplicable", arg0_m4db17af224012059)
   );
   public static final SimpleCommandExceptionType ERROR_RANGE_NEGATIVE = new SimpleCommandExceptionType(
      Component.translatable("argument.entity.options.distance.negative")
   );
   public static final SimpleCommandExceptionType ERROR_LEVEL_NEGATIVE = new SimpleCommandExceptionType(
      Component.translatable("argument.entity.options.level.negative")
   );
   public static final SimpleCommandExceptionType ERROR_LIMIT_TOO_SMALL = new SimpleCommandExceptionType(
      Component.translatable("argument.entity.options.limit.toosmall")
   );
   public static final DynamicCommandExceptionType ERROR_SORT_UNKNOWN = new DynamicCommandExceptionType(
      arg0_m5b48665a327a9fcc -> Component.translatableEscape("argument.entity.options.sort.irreversible", arg0_m5b48665a327a9fcc)
   );
   public static final DynamicCommandExceptionType ERROR_GAME_MODE_INVALID = new DynamicCommandExceptionType(
      arg0_m2043dc42d15cf53e -> Component.translatableEscape("argument.entity.options.mode.invalid", arg0_m2043dc42d15cf53e)
   );
   public static final DynamicCommandExceptionType ERROR_ENTITY_TYPE_INVALID = new DynamicCommandExceptionType(
      arg0_ma7a8e677b63cac57 -> Component.translatableEscape("argument.entity.options.type.invalid", arg0_ma7a8e677b63cac57)
   );

   public static void bootStrap() {
      if (OPTIONS.isEmpty()) {
         register(
            "name",
            arg0_m54849cccf058124f -> {
               int local1_1_m54849cccf058124f = arg0_m54849cccf058124f.getReader().getCursor();
               boolean local2_2_m54849cccf058124f = arg0_m54849cccf058124f.shouldInvertValue();
               String local3_3_m54849cccf058124f = arg0_m54849cccf058124f.getReader().readString();
               if (arg0_m54849cccf058124f.hasNameNotEquals() && !local2_2_m54849cccf058124f) {
                  arg0_m54849cccf058124f.getReader().setCursor(local1_1_m54849cccf058124f);
                  throw ERROR_INAPPLICABLE_OPTION.createWithContext(arg0_m54849cccf058124f.getReader(), "name");
               }

               if (local2_2_m54849cccf058124f) {
                  arg0_m54849cccf058124f.setHasNameNotEquals(true);
               } else {
                  arg0_m54849cccf058124f.setHasNameEquals(true);
               }

               arg0_m54849cccf058124f.addPredicate(
                  arg2_m60b34e4d94f9ef5f -> arg2_m60b34e4d94f9ef5f.getName().getString().equals(local3_3_m54849cccf058124f) != local2_2_m54849cccf058124f
               );
            },
            arg0_m7cbdc4ec7ade9aff -> !arg0_m7cbdc4ec7ade9aff.hasNameEquals(),
            Component.translatable("argument.entity.options.name.description")
         );
         register(
            "distance",
            arg0_m8fb4485586633ed7 -> {
               int local1_1_m8fb4485586633ed7 = arg0_m8fb4485586633ed7.getReader().getCursor();
               MinMaxBounds.Doubles local2_2_m8fb4485586633ed7 = MinMaxBounds.Doubles.fromReader(arg0_m8fb4485586633ed7.getReader());
               if (local2_2_m8fb4485586633ed7.min().isPresent() && local2_2_m8fb4485586633ed7.min().get() < 0.0
                  || local2_2_m8fb4485586633ed7.max().isPresent() && local2_2_m8fb4485586633ed7.max().get() < 0.0) {
                  arg0_m8fb4485586633ed7.getReader().setCursor(local1_1_m8fb4485586633ed7);
                  throw ERROR_RANGE_NEGATIVE.createWithContext(arg0_m8fb4485586633ed7.getReader());
               }

               arg0_m8fb4485586633ed7.setDistance(local2_2_m8fb4485586633ed7);
               arg0_m8fb4485586633ed7.setWorldLimited();
            },
            arg0_m126acb66b24eab49 -> arg0_m126acb66b24eab49.getDistance().isAny(),
            Component.translatable("argument.entity.options.distance.description")
         );
         register(
            "level",
            arg0_m7d0c37a9e163ddbc -> {
               int local1_1_m7d0c37a9e163ddbc = arg0_m7d0c37a9e163ddbc.getReader().getCursor();
               MinMaxBounds.Ints local2_2_m7d0c37a9e163ddbc = MinMaxBounds.Ints.fromReader(arg0_m7d0c37a9e163ddbc.getReader());
               if (local2_2_m7d0c37a9e163ddbc.min().isPresent() && local2_2_m7d0c37a9e163ddbc.min().get() < 0
                  || local2_2_m7d0c37a9e163ddbc.max().isPresent() && local2_2_m7d0c37a9e163ddbc.max().get() < 0) {
                  arg0_m7d0c37a9e163ddbc.getReader().setCursor(local1_1_m7d0c37a9e163ddbc);
                  throw ERROR_LEVEL_NEGATIVE.createWithContext(arg0_m7d0c37a9e163ddbc.getReader());
               }

               arg0_m7d0c37a9e163ddbc.setLevel(local2_2_m7d0c37a9e163ddbc);
               arg0_m7d0c37a9e163ddbc.setIncludesEntities(false);
            },
            arg0_m19fb8f2110ca5ddd -> arg0_m19fb8f2110ca5ddd.getLevel().isAny(),
            Component.translatable("argument.entity.options.level.description")
         );
         register("x", arg0_ma65d895c0e4469a4 -> {
            arg0_ma65d895c0e4469a4.setWorldLimited();
            arg0_ma65d895c0e4469a4.setX(arg0_ma65d895c0e4469a4.getReader().readDouble());
         }, arg0_m0b41f6f7144934c9 -> arg0_m0b41f6f7144934c9.getX() == null, Component.translatable("argument.entity.options.x.description"));
         register("y", arg0_m31ecc2e69d280355 -> {
            arg0_m31ecc2e69d280355.setWorldLimited();
            arg0_m31ecc2e69d280355.setY(arg0_m31ecc2e69d280355.getReader().readDouble());
         }, arg0_m7e0d527941c6a035 -> arg0_m7e0d527941c6a035.getY() == null, Component.translatable("argument.entity.options.y.description"));
         register("z", arg0_m2916dd19746084e7 -> {
            arg0_m2916dd19746084e7.setWorldLimited();
            arg0_m2916dd19746084e7.setZ(arg0_m2916dd19746084e7.getReader().readDouble());
         }, arg0_m8aff0fdbc8a166e7 -> arg0_m8aff0fdbc8a166e7.getZ() == null, Component.translatable("argument.entity.options.z.description"));
         register("dx", arg0_mf82f31e417071662 -> {
            arg0_mf82f31e417071662.setWorldLimited();
            arg0_mf82f31e417071662.setDeltaX(arg0_mf82f31e417071662.getReader().readDouble());
         }, arg0_m88dc85969d376b37 -> arg0_m88dc85969d376b37.getDeltaX() == null, Component.translatable("argument.entity.options.dx.description"));
         register("dy", arg0_m875d87a6e67b3d2f -> {
            arg0_m875d87a6e67b3d2f.setWorldLimited();
            arg0_m875d87a6e67b3d2f.setDeltaY(arg0_m875d87a6e67b3d2f.getReader().readDouble());
         }, arg0_mff3fb5c1fc02ab7d -> arg0_mff3fb5c1fc02ab7d.getDeltaY() == null, Component.translatable("argument.entity.options.dy.description"));
         register("dz", arg0_me7b59d3718ea34c8 -> {
            arg0_me7b59d3718ea34c8.setWorldLimited();
            arg0_me7b59d3718ea34c8.setDeltaZ(arg0_me7b59d3718ea34c8.getReader().readDouble());
         }, arg0_m2df0bf741d3a9c19 -> arg0_m2df0bf741d3a9c19.getDeltaZ() == null, Component.translatable("argument.entity.options.dz.description"));
         register(
            "x_rotation",
            arg0_m4d5f9372bb5a2daa -> arg0_m4d5f9372bb5a2daa.setRotX(WrappedMinMaxBounds.fromReader(arg0_m4d5f9372bb5a2daa.getReader(), true, Mth::wrapDegrees)),
            arg0_mee7587e32acd6398 -> arg0_mee7587e32acd6398.getRotX() == WrappedMinMaxBounds.ANY,
            Component.translatable("argument.entity.options.x_rotation.description")
         );
         register(
            "y_rotation",
            arg0_mde6a7e5613b68ea9 -> arg0_mde6a7e5613b68ea9.setRotY(WrappedMinMaxBounds.fromReader(arg0_mde6a7e5613b68ea9.getReader(), true, Mth::wrapDegrees)),
            arg0_m75983c5e970bfa2a -> arg0_m75983c5e970bfa2a.getRotY() == WrappedMinMaxBounds.ANY,
            Component.translatable("argument.entity.options.y_rotation.description")
         );
         register(
            "limit",
            arg0_me4afc8f54e648d51 -> {
               int local1_1_me4afc8f54e648d51 = arg0_me4afc8f54e648d51.getReader().getCursor();
               int local2_2_me4afc8f54e648d51 = arg0_me4afc8f54e648d51.getReader().readInt();
               if (local2_2_me4afc8f54e648d51 < 1) {
                  arg0_me4afc8f54e648d51.getReader().setCursor(local1_1_me4afc8f54e648d51);
                  throw ERROR_LIMIT_TOO_SMALL.createWithContext(arg0_me4afc8f54e648d51.getReader());
               }

               arg0_me4afc8f54e648d51.setMaxResults(local2_2_me4afc8f54e648d51);
               arg0_me4afc8f54e648d51.setLimited(true);
            },
            arg0_md6eec8383b80d8bd -> !arg0_md6eec8383b80d8bd.isCurrentEntity() && !arg0_md6eec8383b80d8bd.isLimited(),
            Component.translatable("argument.entity.options.limit.description")
         );
         register(
            "sort",
            arg0_maaad0e97f535c49f -> {
               int local1_1_maaad0e97f535c49f = arg0_maaad0e97f535c49f.getReader().getCursor();
               String local2_2_maaad0e97f535c49f = arg0_maaad0e97f535c49f.getReader().readUnquotedString();
               arg0_maaad0e97f535c49f.setSuggestions(
                  (arg0_m7eb849e6de1ad27b, arg1_m7eb849e6de1ad27b) -> SharedSuggestionProvider.suggest(
                     Arrays.asList("nearest", "furthest", "random", "arbitrary"), arg0_m7eb849e6de1ad27b
                  )
               );

               arg0_maaad0e97f535c49f.setOrder(switch (local2_2_maaad0e97f535c49f) {
                  case "nearest" -> EntitySelectorParser.ORDER_NEAREST;
                  case "furthest" -> EntitySelectorParser.ORDER_FURTHEST;
                  case "random" -> EntitySelectorParser.ORDER_RANDOM;
                  case "arbitrary" -> EntitySelector.ORDER_ARBITRARY;
                  default -> {
                     arg0_maaad0e97f535c49f.getReader().setCursor(local1_1_maaad0e97f535c49f);
                     throw ERROR_SORT_UNKNOWN.createWithContext(arg0_maaad0e97f535c49f.getReader(), local2_2_maaad0e97f535c49f);
                  }
               });
               arg0_maaad0e97f535c49f.setSorted(true);
            },
            arg0_m6f9d93a878cf7b5a -> !arg0_m6f9d93a878cf7b5a.isCurrentEntity() && !arg0_m6f9d93a878cf7b5a.isSorted(),
            Component.translatable("argument.entity.options.sort.description")
         );
         register(
            "gamemode",
            arg0_m4e484012653fbecc -> {
               arg0_m4e484012653fbecc.setSuggestions((arg1_m181f7ec48e0c993e, arg2_m181f7ec48e0c993e) -> {
                  String local3_1_m181f7ec48e0c993e = arg1_m181f7ec48e0c993e.getRemaining().toLowerCase(Locale.ROOT);
                  boolean local4_4_m181f7ec48e0c993e = !arg0_m4e484012653fbecc.hasGamemodeNotEquals();
                  boolean local5_5_m181f7ec48e0c993e = true;
                  if (!local3_1_m181f7ec48e0c993e.isEmpty()) {
                     if (local3_1_m181f7ec48e0c993e.charAt(0) == '!') {
                        local4_4_m181f7ec48e0c993e = false;
                        local3_1_m181f7ec48e0c993e = local3_1_m181f7ec48e0c993e.substring(1);
                     } else {
                        local5_5_m181f7ec48e0c993e = false;
                     }
                  }

                  for (GameType local9_9_m181f7ec48e0c993e : GameType.values()) {
                     if (local9_9_m181f7ec48e0c993e.getName().toLowerCase(Locale.ROOT).startsWith(local3_1_m181f7ec48e0c993e)) {
                        if (local5_5_m181f7ec48e0c993e) {
                           arg1_m181f7ec48e0c993e.suggest("!" + local9_9_m181f7ec48e0c993e.getName());
                        }

                        if (local4_4_m181f7ec48e0c993e) {
                           arg1_m181f7ec48e0c993e.suggest(local9_9_m181f7ec48e0c993e.getName());
                        }
                     }
                  }

                  return arg1_m181f7ec48e0c993e.buildFuture();
               });
               int local1_1_m4e484012653fbecc = arg0_m4e484012653fbecc.getReader().getCursor();
               boolean local2_2_m4e484012653fbecc = arg0_m4e484012653fbecc.shouldInvertValue();
               if (arg0_m4e484012653fbecc.hasGamemodeNotEquals() && !local2_2_m4e484012653fbecc) {
                  arg0_m4e484012653fbecc.getReader().setCursor(local1_1_m4e484012653fbecc);
                  throw ERROR_INAPPLICABLE_OPTION.createWithContext(arg0_m4e484012653fbecc.getReader(), "gamemode");
               }

               String local3_4_m4e484012653fbecc = arg0_m4e484012653fbecc.getReader().readUnquotedString();
               GameType local4_5_m4e484012653fbecc = GameType.byName(local3_4_m4e484012653fbecc, null);
               if (local4_5_m4e484012653fbecc == null) {
                  arg0_m4e484012653fbecc.getReader().setCursor(local1_1_m4e484012653fbecc);
                  throw ERROR_GAME_MODE_INVALID.createWithContext(arg0_m4e484012653fbecc.getReader(), local3_4_m4e484012653fbecc);
               }

               arg0_m4e484012653fbecc.setIncludesEntities(false);
               arg0_m4e484012653fbecc.addPredicate(
                  arg2_mc4bc7e58ab85cc7f -> {
                     if (!(arg2_mc4bc7e58ab85cc7f instanceof ServerPlayer)) {
                        return false;
                     }

                     GameType local3_2_mc4bc7e58ab85cc7f = ((ServerPlayer)arg2_mc4bc7e58ab85cc7f).gameMode.getGameModeForPlayer();
                     return local2_2_m4e484012653fbecc
                        ? local3_2_mc4bc7e58ab85cc7f != local4_5_m4e484012653fbecc
                        : local3_2_mc4bc7e58ab85cc7f == local4_5_m4e484012653fbecc;
                  }
               );
               if (local2_2_m4e484012653fbecc) {
                  arg0_m4e484012653fbecc.setHasGamemodeNotEquals(true);
               } else {
                  arg0_m4e484012653fbecc.setHasGamemodeEquals(true);
               }
            },
            arg0_m45b374c6b08faf6f -> !arg0_m45b374c6b08faf6f.hasGamemodeEquals(),
            Component.translatable("argument.entity.options.gamemode.description")
         );
         register("team", arg0_mb4cee75a46d14ea4 -> {
            boolean local1_1_mb4cee75a46d14ea4 = arg0_mb4cee75a46d14ea4.shouldInvertValue();
            String local2_2_mb4cee75a46d14ea4 = arg0_mb4cee75a46d14ea4.getReader().readUnquotedString();
            arg0_mb4cee75a46d14ea4.addPredicate(arg2_m6f69f22a6134b6b8 -> {
               if (!(arg2_m6f69f22a6134b6b8 instanceof LivingEntity)) {
                  return false;
               }

               Team local3_2_m6f69f22a6134b6b8 = arg2_m6f69f22a6134b6b8.getTeam();
               String local4_5_m6f69f22a6134b6b8 = local3_2_m6f69f22a6134b6b8 == null ? "" : local3_2_m6f69f22a6134b6b8.getName();
               return local4_5_m6f69f22a6134b6b8.equals(local2_2_mb4cee75a46d14ea4) != local1_1_mb4cee75a46d14ea4;
            });
            if (local1_1_mb4cee75a46d14ea4) {
               arg0_mb4cee75a46d14ea4.setHasTeamNotEquals(true);
            } else {
               arg0_mb4cee75a46d14ea4.setHasTeamEquals(true);
            }
         }, arg0_me9344aab3841b155 -> !arg0_me9344aab3841b155.hasTeamEquals(), Component.translatable("argument.entity.options.team.description"));
         register(
            "type",
            arg0_m3a8e45c4739b20e4 -> {
               arg0_m3a8e45c4739b20e4.setSuggestions(
                  (arg1_maafcd5d64230d733, arg2_maafcd5d64230d733) -> {
                     SharedSuggestionProvider.suggestResource(BuiltInRegistries.ENTITY_TYPE.keySet(), arg1_maafcd5d64230d733, String.valueOf('!'));
                     SharedSuggestionProvider.suggestResource(
                        BuiltInRegistries.ENTITY_TYPE.getTags().map(arg0_m40bdd0c794b7ef12 -> arg0_m40bdd0c794b7ef12.key().location()),
                        arg1_maafcd5d64230d733,
                        "!#"
                     );
                     if (!arg0_m3a8e45c4739b20e4.isTypeLimitedInversely()) {
                        SharedSuggestionProvider.suggestResource(BuiltInRegistries.ENTITY_TYPE.keySet(), arg1_maafcd5d64230d733);
                        SharedSuggestionProvider.suggestResource(
                           BuiltInRegistries.ENTITY_TYPE.getTags().map(arg0_m108342fe82ba7df2 -> arg0_m108342fe82ba7df2.key().location()),
                           arg1_maafcd5d64230d733,
                           String.valueOf('#')
                        );
                     }

                     return arg1_maafcd5d64230d733.buildFuture();
                  }
               );
               int local1_1_m3a8e45c4739b20e4 = arg0_m3a8e45c4739b20e4.getReader().getCursor();
               boolean local2_2_m3a8e45c4739b20e4 = arg0_m3a8e45c4739b20e4.shouldInvertValue();
               if (arg0_m3a8e45c4739b20e4.isTypeLimitedInversely() && !local2_2_m3a8e45c4739b20e4) {
                  arg0_m3a8e45c4739b20e4.getReader().setCursor(local1_1_m3a8e45c4739b20e4);
                  throw ERROR_INAPPLICABLE_OPTION.createWithContext(arg0_m3a8e45c4739b20e4.getReader(), "type");
               }

               if (local2_2_m3a8e45c4739b20e4) {
                  arg0_m3a8e45c4739b20e4.setTypeLimitedInversely();
               }

               if (arg0_m3a8e45c4739b20e4.isTag()) {
                  TagKey<EntityType<?>> local3_5_m3a8e45c4739b20e4 = TagKey.create(
                     Registries.ENTITY_TYPE, ResourceLocation.read(arg0_m3a8e45c4739b20e4.getReader())
                  );
                  arg0_m3a8e45c4739b20e4.addPredicate(
                     arg2_m28293d48141cdc81 -> arg2_m28293d48141cdc81.getType().is(local3_5_m3a8e45c4739b20e4) != local2_2_m3a8e45c4739b20e4
                  );
               } else {
                  ResourceLocation local3_8_m3a8e45c4739b20e4 = ResourceLocation.read(arg0_m3a8e45c4739b20e4.getReader());
                  EntityType<?> local4_9_m3a8e45c4739b20e4 = BuiltInRegistries.ENTITY_TYPE.getOptional(local3_8_m3a8e45c4739b20e4).orElseThrow(() -> {
                     arg0_m3a8e45c4739b20e4.getReader().setCursor(local1_1_m3a8e45c4739b20e4);
                     return ERROR_ENTITY_TYPE_INVALID.createWithContext(arg0_m3a8e45c4739b20e4.getReader(), local3_8_m3a8e45c4739b20e4.toString());
                  });
                  if (Objects.equals(EntityType.PLAYER, local4_9_m3a8e45c4739b20e4) && !local2_2_m3a8e45c4739b20e4) {
                     arg0_m3a8e45c4739b20e4.setIncludesEntities(false);
                  }

                  arg0_m3a8e45c4739b20e4.addPredicate(
                     arg2_m7a5a170daf6b6495 -> Objects.equals(local4_9_m3a8e45c4739b20e4, arg2_m7a5a170daf6b6495.getType()) != local2_2_m3a8e45c4739b20e4
                  );
                  if (!local2_2_m3a8e45c4739b20e4) {
                     arg0_m3a8e45c4739b20e4.limitToType(local4_9_m3a8e45c4739b20e4);
                  }
               }
            },
            arg0_m23d4917ba4b2e254 -> !arg0_m23d4917ba4b2e254.isTypeLimited(),
            Component.translatable("argument.entity.options.type.description")
         );
         register(
            "tag",
            arg0_m63125f325f11e3da -> {
               boolean local1_1_m63125f325f11e3da = arg0_m63125f325f11e3da.shouldInvertValue();
               String local2_2_m63125f325f11e3da = arg0_m63125f325f11e3da.getReader().readUnquotedString();
               arg0_m63125f325f11e3da.addPredicate(
                  arg2_m73108952f96f7a96 -> "".equals(local2_2_m63125f325f11e3da)
                     ? arg2_m73108952f96f7a96.getTags().isEmpty() != local1_1_m63125f325f11e3da
                     : arg2_m73108952f96f7a96.getTags().contains(local2_2_m63125f325f11e3da) != local1_1_m63125f325f11e3da
               );
            },
            arg0_mf3ea4fb5b0e08191 -> true,
            Component.translatable("argument.entity.options.tag.description")
         );
         register("nbt", arg0_m67abce8607b16cb1 -> {
            boolean local1_1_m67abce8607b16cb1 = arg0_m67abce8607b16cb1.shouldInvertValue();
            CompoundTag local2_2_m67abce8607b16cb1 = new TagParser(arg0_m67abce8607b16cb1.getReader()).readStruct();
            arg0_m67abce8607b16cb1.addPredicate(arg2_mf29f6ee88db371da -> {
               CompoundTag local3_1_mf29f6ee88db371da = arg2_mf29f6ee88db371da.saveWithoutId(new CompoundTag());
               if (arg2_mf29f6ee88db371da instanceof ServerPlayer local4_2_mf29f6ee88db371da) {
                  ItemStack local5_3_mf29f6ee88db371da = local4_2_mf29f6ee88db371da.getInventory().getSelected();
                  if (!local5_3_mf29f6ee88db371da.isEmpty()) {
                     local3_1_mf29f6ee88db371da.put("SelectedItem", local5_3_mf29f6ee88db371da.save(local4_2_mf29f6ee88db371da.registryAccess()));
                  }
               }

               return NbtUtils.compareNbt(local2_2_m67abce8607b16cb1, local3_1_mf29f6ee88db371da, true) != local1_1_m67abce8607b16cb1;
            });
         }, arg0_m2c8f36ace52e7902 -> true, Component.translatable("argument.entity.options.nbt.description"));
         register(
            "scores",
            arg0_mc847106f2273c03c -> {
               StringReader local1_1_mc847106f2273c03c = arg0_mc847106f2273c03c.getReader();
               Map<String, MinMaxBounds.Ints> local2_2_mc847106f2273c03c = Maps.newHashMap();
               local1_1_mc847106f2273c03c.expect('{');
               local1_1_mc847106f2273c03c.skipWhitespace();

               while (local1_1_mc847106f2273c03c.canRead() && local1_1_mc847106f2273c03c.peek() != '}') {
                  local1_1_mc847106f2273c03c.skipWhitespace();
                  String local3_4_mc847106f2273c03c = local1_1_mc847106f2273c03c.readUnquotedString();
                  local1_1_mc847106f2273c03c.skipWhitespace();
                  local1_1_mc847106f2273c03c.expect('=');
                  local1_1_mc847106f2273c03c.skipWhitespace();
                  MinMaxBounds.Ints local4_5_mc847106f2273c03c = MinMaxBounds.Ints.fromReader(local1_1_mc847106f2273c03c);
                  local2_2_mc847106f2273c03c.put(local3_4_mc847106f2273c03c, local4_5_mc847106f2273c03c);
                  local1_1_mc847106f2273c03c.skipWhitespace();
                  if (local1_1_mc847106f2273c03c.canRead() && local1_1_mc847106f2273c03c.peek() == ',') {
                     local1_1_mc847106f2273c03c.skip();
                  }
               }

               local1_1_mc847106f2273c03c.expect('}');
               if (!local2_2_mc847106f2273c03c.isEmpty()) {
                  arg0_mc847106f2273c03c.addPredicate(
                     arg1_m031134d334b8069c -> {
                        Scoreboard local2_1_m031134d334b8069c = arg1_m031134d334b8069c.getServer().getScoreboard();

                        for (Entry<String, MinMaxBounds.Ints> local4_3_m031134d334b8069c : local2_2_mc847106f2273c03c.entrySet()) {
                           Objective local5_4_m031134d334b8069c = local2_1_m031134d334b8069c.getObjective(local4_3_m031134d334b8069c.getKey());
                           if (local5_4_m031134d334b8069c == null) {
                              return false;
                           }

                           ReadOnlyScoreInfo local6_6_m031134d334b8069c = local2_1_m031134d334b8069c.getPlayerScoreInfo(
                              arg1_m031134d334b8069c, local5_4_m031134d334b8069c
                           );
                           if (local6_6_m031134d334b8069c == null) {
                              return false;
                           }

                           if (!local4_3_m031134d334b8069c.getValue().matches(local6_6_m031134d334b8069c.value())) {
                              return false;
                           }
                        }

                        return true;
                     }
                  );
               }

               arg0_mc847106f2273c03c.setHasScores(true);
            },
            arg0_mb146d90e711400bf -> !arg0_mb146d90e711400bf.hasScores(),
            Component.translatable("argument.entity.options.scores.description")
         );
         register(
            "advancements",
            arg0_mdd0b280f2e28756c -> {
               StringReader local1_1_mdd0b280f2e28756c = arg0_mdd0b280f2e28756c.getReader();
               Map<ResourceLocation, Predicate<AdvancementProgress>> local2_2_mdd0b280f2e28756c = Maps.newHashMap();
               local1_1_mdd0b280f2e28756c.expect('{');
               local1_1_mdd0b280f2e28756c.skipWhitespace();

               while (local1_1_mdd0b280f2e28756c.canRead() && local1_1_mdd0b280f2e28756c.peek() != '}') {
                  local1_1_mdd0b280f2e28756c.skipWhitespace();
                  ResourceLocation local3_4_mdd0b280f2e28756c = ResourceLocation.read(local1_1_mdd0b280f2e28756c);
                  local1_1_mdd0b280f2e28756c.skipWhitespace();
                  local1_1_mdd0b280f2e28756c.expect('=');
                  local1_1_mdd0b280f2e28756c.skipWhitespace();
                  if (local1_1_mdd0b280f2e28756c.canRead() && local1_1_mdd0b280f2e28756c.peek() == '{') {
                     Map<String, Predicate<CriterionProgress>> local4_5_mdd0b280f2e28756c = Maps.newHashMap();
                     local1_1_mdd0b280f2e28756c.skipWhitespace();
                     local1_1_mdd0b280f2e28756c.expect('{');
                     local1_1_mdd0b280f2e28756c.skipWhitespace();

                     while (local1_1_mdd0b280f2e28756c.canRead() && local1_1_mdd0b280f2e28756c.peek() != '}') {
                        local1_1_mdd0b280f2e28756c.skipWhitespace();
                        String local5_7_mdd0b280f2e28756c = local1_1_mdd0b280f2e28756c.readUnquotedString();
                        local1_1_mdd0b280f2e28756c.skipWhitespace();
                        local1_1_mdd0b280f2e28756c.expect('=');
                        local1_1_mdd0b280f2e28756c.skipWhitespace();
                        boolean local6_8_mdd0b280f2e28756c = local1_1_mdd0b280f2e28756c.readBoolean();
                        local4_5_mdd0b280f2e28756c.put(
                           local5_7_mdd0b280f2e28756c, arg1_mcd318368d929bd79 -> arg1_mcd318368d929bd79.isDone() == local6_8_mdd0b280f2e28756c
                        );
                        local1_1_mdd0b280f2e28756c.skipWhitespace();
                        if (local1_1_mdd0b280f2e28756c.canRead() && local1_1_mdd0b280f2e28756c.peek() == ',') {
                           local1_1_mdd0b280f2e28756c.skip();
                        }
                     }

                     local1_1_mdd0b280f2e28756c.skipWhitespace();
                     local1_1_mdd0b280f2e28756c.expect('}');
                     local1_1_mdd0b280f2e28756c.skipWhitespace();
                     local2_2_mdd0b280f2e28756c.put(local3_4_mdd0b280f2e28756c, arg1_mfdfb3302e290424a -> {
                        for (Entry<String, Predicate<CriterionProgress>> local3_2_mfdfb3302e290424a : local4_5_mdd0b280f2e28756c.entrySet()) {
                           CriterionProgress local4_3_mfdfb3302e290424a = arg1_mfdfb3302e290424a.getCriterion(local3_2_mfdfb3302e290424a.getKey());
                           if (local4_3_mfdfb3302e290424a == null || !local3_2_mfdfb3302e290424a.getValue().test(local4_3_mfdfb3302e290424a)) {
                              return false;
                           }
                        }

                        return true;
                     });
                  } else {
                     boolean local4_13_mdd0b280f2e28756c = local1_1_mdd0b280f2e28756c.readBoolean();
                     local2_2_mdd0b280f2e28756c.put(
                        local3_4_mdd0b280f2e28756c, arg1_m8fabe81ffcd7c402 -> arg1_m8fabe81ffcd7c402.isDone() == local4_13_mdd0b280f2e28756c
                     );
                  }

                  local1_1_mdd0b280f2e28756c.skipWhitespace();
                  if (local1_1_mdd0b280f2e28756c.canRead() && local1_1_mdd0b280f2e28756c.peek() == ',') {
                     local1_1_mdd0b280f2e28756c.skip();
                  }
               }

               local1_1_mdd0b280f2e28756c.expect('}');
               if (!local2_2_mdd0b280f2e28756c.isEmpty()) {
                  arg0_mdd0b280f2e28756c.addPredicate(
                     arg1_mda74dc6c6fa03f70 -> {
                        if (!(arg1_mda74dc6c6fa03f70 instanceof ServerPlayer local2_1_mda74dc6c6fa03f70)) {
                           return false;
                        } else {
                           PlayerAdvancements local3_4_mda74dc6c6fa03f70 = local2_1_mda74dc6c6fa03f70.getAdvancements();
                           ServerAdvancementManager local4_5_mda74dc6c6fa03f70 = local2_1_mda74dc6c6fa03f70.getServer().getAdvancements();

                           for (Entry<ResourceLocation, Predicate<AdvancementProgress>> local6_7_mda74dc6c6fa03f70 : local2_2_mdd0b280f2e28756c.entrySet()) {
                              AdvancementHolder local7_8_mda74dc6c6fa03f70 = local4_5_mda74dc6c6fa03f70.get(local6_7_mda74dc6c6fa03f70.getKey());
                              if (local7_8_mda74dc6c6fa03f70 == null
                                 || !local6_7_mda74dc6c6fa03f70.getValue().test(local3_4_mda74dc6c6fa03f70.getOrStartProgress(local7_8_mda74dc6c6fa03f70))) {
                                 return false;
                              }
                           }

                           return true;
                        }
                     }
                  );
                  arg0_mdd0b280f2e28756c.setIncludesEntities(false);
               }

               arg0_mdd0b280f2e28756c.setHasAdvancements(true);
            },
            arg0_mc4eb1e6f89f38c08 -> !arg0_mc4eb1e6f89f38c08.hasAdvancements(),
            Component.translatable("argument.entity.options.advancements.description")
         );
         register(
            "predicate",
            arg0_me1a5c2c028bdab15 -> {
               boolean local1_1_me1a5c2c028bdab15 = arg0_me1a5c2c028bdab15.shouldInvertValue();
               ResourceKey<LootItemCondition> local2_2_me1a5c2c028bdab15 = ResourceKey.create(
                  Registries.PREDICATE, ResourceLocation.read(arg0_me1a5c2c028bdab15.getReader())
               );
               arg0_me1a5c2c028bdab15.addPredicate(
                  arg2_mfd661a6405d223be -> {
                     if (!(arg2_mfd661a6405d223be.level() instanceof ServerLevel)) {
                        return false;
                     }

                     ServerLevel local3_2_mfd661a6405d223be = (ServerLevel)arg2_mfd661a6405d223be.level();
                     Optional<LootItemCondition> local4_3_mfd661a6405d223be = local3_2_mfd661a6405d223be.getServer()
                        .reloadableRegistries()
                        .lookup()
                        .get(local2_2_me1a5c2c028bdab15)
                        .map(Holder::value);
                     if (local4_3_mfd661a6405d223be.isEmpty()) {
                        return false;
                     }

                     LootParams local5_5_mfd661a6405d223be = new LootParams.Builder(local3_2_mfd661a6405d223be)
                        .withParameter(LootContextParams.THIS_ENTITY, arg2_mfd661a6405d223be)
                        .withParameter(LootContextParams.ORIGIN, arg2_mfd661a6405d223be.position())
                        .create(LootContextParamSets.SELECTOR);
                     LootContext local6_6_mfd661a6405d223be = new LootContext.Builder(local5_5_mfd661a6405d223be).create(Optional.empty());
                     local6_6_mfd661a6405d223be.pushVisitedElement(LootContext.createVisitedEntry(local4_3_mfd661a6405d223be.get()));
                     return local1_1_me1a5c2c028bdab15 ^ local4_3_mfd661a6405d223be.get().test(local6_6_mfd661a6405d223be);
                  }
               );
            },
            arg0_m2b0413084a1a183e -> true,
            Component.translatable("argument.entity.options.predicate.description")
         );
      }
   }

   private static void register(
      String arg0_ma9cb858e09588005,
      EntitySelectorOptions.Modifier arg1_ma9cb858e09588005,
      Predicate<EntitySelectorParser> arg2_ma9cb858e09588005,
      Component arg3_ma9cb858e09588005
   ) {
      OPTIONS.put(arg0_ma9cb858e09588005, new EntitySelectorOptions.Option(arg1_ma9cb858e09588005, arg2_ma9cb858e09588005, arg3_ma9cb858e09588005));
   }

   public static EntitySelectorOptions.Modifier get(EntitySelectorParser arg0_m5d1ff34d72df14ab, String arg1_m5d1ff34d72df14ab, int arg2_m5d1ff34d72df14ab) throws CommandSyntaxException {
      EntitySelectorOptions.Option local3_1_m5d1ff34d72df14ab = OPTIONS.get(arg1_m5d1ff34d72df14ab);
      if (local3_1_m5d1ff34d72df14ab != null) {
         if (local3_1_m5d1ff34d72df14ab.canUse.test(arg0_m5d1ff34d72df14ab)) {
            return local3_1_m5d1ff34d72df14ab.modifier;
         } else {
            throw ERROR_INAPPLICABLE_OPTION.createWithContext(arg0_m5d1ff34d72df14ab.getReader(), arg1_m5d1ff34d72df14ab);
         }
      } else {
         arg0_m5d1ff34d72df14ab.getReader().setCursor(arg2_m5d1ff34d72df14ab);
         throw ERROR_UNKNOWN_OPTION.createWithContext(arg0_m5d1ff34d72df14ab.getReader(), arg1_m5d1ff34d72df14ab);
      }
   }

   public static void suggestNames(EntitySelectorParser arg0_m5ea68bf9e3621402, SuggestionsBuilder arg1_m5ea68bf9e3621402) {
      String local2_1_m5ea68bf9e3621402 = arg1_m5ea68bf9e3621402.getRemaining().toLowerCase(Locale.ROOT);

      for (Entry<String, EntitySelectorOptions.Option> local4_3_m5ea68bf9e3621402 : OPTIONS.entrySet()) {
         if (local4_3_m5ea68bf9e3621402.getValue().canUse.test(arg0_m5ea68bf9e3621402)
            && local4_3_m5ea68bf9e3621402.getKey().toLowerCase(Locale.ROOT).startsWith(local2_1_m5ea68bf9e3621402)) {
            arg1_m5ea68bf9e3621402.suggest(local4_3_m5ea68bf9e3621402.getKey() + "=", local4_3_m5ea68bf9e3621402.getValue().description);
         }
      }
   }

   public interface Modifier {
      void handle(EntitySelectorParser var1) throws CommandSyntaxException;
   }

   record Option(EntitySelectorOptions.Modifier modifier, Predicate<EntitySelectorParser> canUse, Component description) {
   }
}
