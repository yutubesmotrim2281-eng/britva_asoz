package net.minecraft.world.level;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DynamicLike;
import java.util.Comparator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import org.slf4j.Logger;

public class GameRules {
   public static final int DEFAULT_RANDOM_TICK_SPEED = 3;
   static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<GameRules.Key<?>, GameRules.Type<?>> GAME_RULE_TYPES = Maps.newTreeMap(
      Comparator.comparing(arg0_m3a4b3099454e194c -> arg0_m3a4b3099454e194c.id)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DOFIRETICK = register(
      "doFireTick", GameRules.Category.UPDATES, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_MOBGRIEFING = register(
      "mobGriefing", GameRules.Category.MOBS, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_KEEPINVENTORY = register(
      "keepInventory", GameRules.Category.PLAYER, GameRules.BooleanValue.create(false)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DOMOBSPAWNING = register(
      "doMobSpawning", GameRules.Category.SPAWNING, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DOMOBLOOT = register(
      "doMobLoot", GameRules.Category.DROPS, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_PROJECTILESCANBREAKBLOCKS = register(
      "projectilesCanBreakBlocks", GameRules.Category.DROPS, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DOBLOCKDROPS = register(
      "doTileDrops", GameRules.Category.DROPS, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DOENTITYDROPS = register(
      "doEntityDrops", GameRules.Category.DROPS, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_COMMANDBLOCKOUTPUT = register(
      "commandBlockOutput", GameRules.Category.CHAT, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_NATURAL_REGENERATION = register(
      "naturalRegeneration", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DAYLIGHT = register(
      "doDaylightCycle", GameRules.Category.UPDATES, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_LOGADMINCOMMANDS = register(
      "logAdminCommands", GameRules.Category.CHAT, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_SHOWDEATHMESSAGES = register(
      "showDeathMessages", GameRules.Category.CHAT, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.IntegerValue> RULE_RANDOMTICKING = register(
      "randomTickSpeed", GameRules.Category.UPDATES, GameRules.IntegerValue.create(3)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_SENDCOMMANDFEEDBACK = register(
      "sendCommandFeedback", GameRules.Category.CHAT, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_REDUCEDDEBUGINFO = register(
      "reducedDebugInfo", GameRules.Category.MISC, GameRules.BooleanValue.create(false, (arg0_m6d5230b084f94762, arg1_m6d5230b084f94762) -> {
         byte local2_3_m6d5230b084f94762 = (byte)(arg1_m6d5230b084f94762.get() ? 22 : 23);

         for (ServerPlayer local4_5_m6d5230b084f94762 : arg0_m6d5230b084f94762.getPlayerList().getPlayers()) {
            local4_5_m6d5230b084f94762.connection.send(new ClientboundEntityEventPacket(local4_5_m6d5230b084f94762, local2_3_m6d5230b084f94762));
         }
      })
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_SPECTATORSGENERATECHUNKS = register(
      "spectatorsGenerateChunks", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.IntegerValue> RULE_SPAWN_RADIUS = register(
      "spawnRadius", GameRules.Category.PLAYER, GameRules.IntegerValue.create(10)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DISABLE_PLAYER_MOVEMENT_CHECK = register(
      "disablePlayerMovementCheck", GameRules.Category.PLAYER, GameRules.BooleanValue.create(false)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DISABLE_ELYTRA_MOVEMENT_CHECK = register(
      "disableElytraMovementCheck", GameRules.Category.PLAYER, GameRules.BooleanValue.create(false)
   );
   public static final GameRules.Key<GameRules.IntegerValue> RULE_MAX_ENTITY_CRAMMING = register(
      "maxEntityCramming", GameRules.Category.MOBS, GameRules.IntegerValue.create(24)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_WEATHER_CYCLE = register(
      "doWeatherCycle", GameRules.Category.UPDATES, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_LIMITED_CRAFTING = register(
      "doLimitedCrafting",
      GameRules.Category.PLAYER,
      GameRules.BooleanValue.create(
         false,
         (arg0_m83f0de8cf081ab67, arg1_m83f0de8cf081ab67) -> {
            for (ServerPlayer local3_2_m83f0de8cf081ab67 : arg0_m83f0de8cf081ab67.getPlayerList().getPlayers()) {
               local3_2_m83f0de8cf081ab67.connection
                  .send(new ClientboundGameEventPacket(ClientboundGameEventPacket.LIMITED_CRAFTING, arg1_m83f0de8cf081ab67.get() ? 1.0F : 0.0F));
            }
         }
      )
   );
   public static final GameRules.Key<GameRules.IntegerValue> RULE_MAX_COMMAND_CHAIN_LENGTH = register(
      "maxCommandChainLength", GameRules.Category.MISC, GameRules.IntegerValue.create(65536)
   );
   public static final GameRules.Key<GameRules.IntegerValue> RULE_MAX_COMMAND_FORK_COUNT = register(
      "maxCommandForkCount", GameRules.Category.MISC, GameRules.IntegerValue.create(65536)
   );
   public static final GameRules.Key<GameRules.IntegerValue> RULE_COMMAND_MODIFICATION_BLOCK_LIMIT = register(
      "commandModificationBlockLimit", GameRules.Category.MISC, GameRules.IntegerValue.create(32768)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_ANNOUNCE_ADVANCEMENTS = register(
      "announceAdvancements", GameRules.Category.CHAT, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DISABLE_RAIDS = register(
      "disableRaids", GameRules.Category.MOBS, GameRules.BooleanValue.create(false)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DOINSOMNIA = register(
      "doInsomnia", GameRules.Category.SPAWNING, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DO_IMMEDIATE_RESPAWN = register(
      "doImmediateRespawn",
      GameRules.Category.PLAYER,
      GameRules.BooleanValue.create(
         false,
         (arg0_mad1b81a1afb5d294, arg1_mad1b81a1afb5d294) -> {
            for (ServerPlayer local3_2_mad1b81a1afb5d294 : arg0_mad1b81a1afb5d294.getPlayerList().getPlayers()) {
               local3_2_mad1b81a1afb5d294.connection
                  .send(new ClientboundGameEventPacket(ClientboundGameEventPacket.IMMEDIATE_RESPAWN, arg1_mad1b81a1afb5d294.get() ? 1.0F : 0.0F));
            }
         }
      )
   );
   public static final GameRules.Key<GameRules.IntegerValue> RULE_PLAYERS_NETHER_PORTAL_DEFAULT_DELAY = register(
      "playersNetherPortalDefaultDelay", GameRules.Category.PLAYER, GameRules.IntegerValue.create(80)
   );
   public static final GameRules.Key<GameRules.IntegerValue> RULE_PLAYERS_NETHER_PORTAL_CREATIVE_DELAY = register(
      "playersNetherPortalCreativeDelay", GameRules.Category.PLAYER, GameRules.IntegerValue.create(0)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DROWNING_DAMAGE = register(
      "drowningDamage", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_FALL_DAMAGE = register(
      "fallDamage", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_FIRE_DAMAGE = register(
      "fireDamage", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_FREEZE_DAMAGE = register(
      "freezeDamage", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DO_PATROL_SPAWNING = register(
      "doPatrolSpawning", GameRules.Category.SPAWNING, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DO_TRADER_SPAWNING = register(
      "doTraderSpawning", GameRules.Category.SPAWNING, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DO_WARDEN_SPAWNING = register(
      "doWardenSpawning", GameRules.Category.SPAWNING, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_FORGIVE_DEAD_PLAYERS = register(
      "forgiveDeadPlayers", GameRules.Category.MOBS, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_UNIVERSAL_ANGER = register(
      "universalAnger", GameRules.Category.MOBS, GameRules.BooleanValue.create(false)
   );
   public static final GameRules.Key<GameRules.IntegerValue> RULE_PLAYERS_SLEEPING_PERCENTAGE = register(
      "playersSleepingPercentage", GameRules.Category.PLAYER, GameRules.IntegerValue.create(100)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_BLOCK_EXPLOSION_DROP_DECAY = register(
      "blockExplosionDropDecay", GameRules.Category.DROPS, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_MOB_EXPLOSION_DROP_DECAY = register(
      "mobExplosionDropDecay", GameRules.Category.DROPS, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_TNT_EXPLOSION_DROP_DECAY = register(
      "tntExplosionDropDecay", GameRules.Category.DROPS, GameRules.BooleanValue.create(false)
   );
   public static final GameRules.Key<GameRules.IntegerValue> RULE_SNOW_ACCUMULATION_HEIGHT = register(
      "snowAccumulationHeight", GameRules.Category.UPDATES, GameRules.IntegerValue.create(1)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_WATER_SOURCE_CONVERSION = register(
      "waterSourceConversion", GameRules.Category.UPDATES, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_LAVA_SOURCE_CONVERSION = register(
      "lavaSourceConversion", GameRules.Category.UPDATES, GameRules.BooleanValue.create(false)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_GLOBAL_SOUND_EVENTS = register(
      "globalSoundEvents", GameRules.Category.MISC, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_DO_VINES_SPREAD = register(
      "doVinesSpread", GameRules.Category.UPDATES, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.BooleanValue> RULE_ENDER_PEARLS_VANISH_ON_DEATH = register(
      "enderPearlsVanishOnDeath", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true)
   );
   public static final GameRules.Key<GameRules.IntegerValue> RULE_MINECART_MAX_SPEED = register(
      "minecartMaxSpeed",
      GameRules.Category.MISC,
      GameRules.IntegerValue.create(8, 1, 1000, FeatureFlagSet.of(FeatureFlags.MINECART_IMPROVEMENTS), (arg0_m064dd94d368ae0e0, arg1_m064dd94d368ae0e0) -> {})
   );
   public static final GameRules.Key<GameRules.IntegerValue> RULE_SPAWN_CHUNK_RADIUS = register(
      "spawnChunkRadius",
      GameRules.Category.MISC,
      GameRules.IntegerValue.create(2, 0, 32, FeatureFlagSet.of(), (arg0_mdd54f8acbb7b2d5d, arg1_mdd54f8acbb7b2d5d) -> {
         ServerLevel local2_1_mdd54f8acbb7b2d5d = arg0_mdd54f8acbb7b2d5d.overworld();
         local2_1_mdd54f8acbb7b2d5d.setDefaultSpawnPos(local2_1_mdd54f8acbb7b2d5d.getSharedSpawnPos(), local2_1_mdd54f8acbb7b2d5d.getSharedSpawnAngle());
      })
   );
   private final Map<GameRules.Key<?>, GameRules.Value<?>> rules;
   private final FeatureFlagSet enabledFeatures;

   private static <T extends GameRules.Value<T>> GameRules.Key<T> register(
      String arg0_mc502e5b33f715dc2, GameRules.Category arg1_mc502e5b33f715dc2, GameRules.Type<T> arg2_mc502e5b33f715dc2
   ) {
      GameRules.Key<T> local3_1_mc502e5b33f715dc2 = new GameRules.Key<>(arg0_mc502e5b33f715dc2, arg1_mc502e5b33f715dc2);
      GameRules.Type<?> local4_2_mc502e5b33f715dc2 = GAME_RULE_TYPES.put(local3_1_mc502e5b33f715dc2, arg2_mc502e5b33f715dc2);
      if (local4_2_mc502e5b33f715dc2 != null) {
         throw new IllegalStateException("Duplicate game rule registration for " + arg0_mc502e5b33f715dc2);
      } else {
         return local3_1_mc502e5b33f715dc2;
      }
   }

   public boolean getBoolean(GameRules.Key<GameRules.BooleanValue> arg0_medab2262214ec8b4) {
      return this.getRule(arg0_medab2262214ec8b4).get();
   }

   public GameRules(FeatureFlagSet arg0_mc88072e0086dd28b) {
      this(
         availableRules(arg0_mc88072e0086dd28b)
            .collect(ImmutableMap.toImmutableMap(Entry::getKey, arg0_m719ca3aceb74e098 -> arg0_m719ca3aceb74e098.getValue().createRule())),
         arg0_mc88072e0086dd28b
      );
   }

   public <T extends GameRules.Value<T>> T getRule(GameRules.Key<T> arg0_m7259b502f286f3a1) {
      T local2_1_m7259b502f286f3a1 = (T)this.rules.get(arg0_m7259b502f286f3a1);
      if (local2_1_m7259b502f286f3a1 == null) {
         throw new IllegalArgumentException("Tried to access invalid game rule");
      } else {
         return local2_1_m7259b502f286f3a1;
      }
   }

   public int getInt(GameRules.Key<GameRules.IntegerValue> arg0_mc44a2e66a86f9208) {
      return this.getRule(arg0_mc44a2e66a86f9208).get();
   }

   private void loadFromTag(DynamicLike<?> arg0_md23ae0e093f58897) {
      this.rules
         .forEach(
            (arg1_mde2987a07ac9e6b4, arg2_mde2987a07ac9e6b4) -> arg0_md23ae0e093f58897.get(arg1_mde2987a07ac9e6b4.id)
               .asString()
               .ifSuccess(arg2_mde2987a07ac9e6b4::deserialize)
         );
   }

   private static Stream<Entry<GameRules.Key<?>, GameRules.Type<?>>> availableRules(FeatureFlagSet arg0_m2257c79529c65037) {
      return GAME_RULE_TYPES.entrySet()
         .stream()
         .filter(arg1_m82e0357548b579e1 -> arg1_m82e0357548b579e1.getValue().requiredFeatures.isSubsetOf(arg0_m2257c79529c65037));
   }

   private GameRules(Map<GameRules.Key<?>, GameRules.Value<?>> arg0_m3abb8e762fccd0f0, FeatureFlagSet arg1_m3abb8e762fccd0f0) {
      this.rules = arg0_m3abb8e762fccd0f0;
      this.enabledFeatures = arg1_m3abb8e762fccd0f0;
   }

   public CompoundTag createTag() {
      CompoundTag local1_1_md1c7fa663d3f9b2c = new CompoundTag();
      this.rules
         .forEach(
            (arg1_mac1aa5e0d6fe0bc9, arg2_mac1aa5e0d6fe0bc9) -> local1_1_md1c7fa663d3f9b2c.putString(
               arg1_mac1aa5e0d6fe0bc9.id, arg2_mac1aa5e0d6fe0bc9.serialize()
            )
         );
      return local1_1_md1c7fa663d3f9b2c;
   }

   public GameRules copy(FeatureFlagSet arg0_m1a2c53313a32ed21) {
      return new GameRules(
         availableRules(arg0_m1a2c53313a32ed21)
            .collect(
               ImmutableMap.toImmutableMap(
                  Entry::getKey,
                  arg0_m54e1bfea2744caab -> this.rules.containsKey(arg0_m54e1bfea2744caab.getKey())
                     ? this.rules.get(arg0_m54e1bfea2744caab.getKey())
                     : arg0_m54e1bfea2744caab.getValue().createRule()
               )
            ),
         arg0_m1a2c53313a32ed21
      );
   }

   public GameRules(FeatureFlagSet arg0_ma1f9be84a1c5ca89, DynamicLike<?> arg1_ma1f9be84a1c5ca89) {
      this(arg0_ma1f9be84a1c5ca89);
      this.loadFromTag(arg1_ma1f9be84a1c5ca89);
   }

   public void visitGameRuleTypes(GameRules.GameRuleTypeVisitor arg0_mf5f5e8a8428e4e0d) {
      GAME_RULE_TYPES.forEach(
         (arg1_m1bd403f97bab18eb, arg2_m1bd403f97bab18eb) -> this.callVisitorCap(
            arg0_mf5f5e8a8428e4e0d, (GameRules.Key<?>)arg1_m1bd403f97bab18eb, (GameRules.Type<?>)arg2_m1bd403f97bab18eb
         )
      );
   }

   private <T extends GameRules.Value<T>> void assignCap(
      GameRules.Key<T> arg0_m2e1cfd970babf07c, GameRules arg1_m2e1cfd970babf07c, @Nullable MinecraftServer arg2_m2e1cfd970babf07c
   ) {
      T local4_1_m2e1cfd970babf07c = arg1_m2e1cfd970babf07c.getRule(arg0_m2e1cfd970babf07c);
      this.<T>getRule(arg0_m2e1cfd970babf07c).setFrom(local4_1_m2e1cfd970babf07c, arg2_m2e1cfd970babf07c);
   }

   private <T extends GameRules.Value<T>> void callVisitorCap(
      GameRules.GameRuleTypeVisitor arg0_md88b434d95221d74, GameRules.Key<?> arg1_md88b434d95221d74, GameRules.Type<?> arg2_md88b434d95221d74
   ) {
      if (arg2_md88b434d95221d74.requiredFeatures.isSubsetOf(this.enabledFeatures)) {
         arg0_md88b434d95221d74.visit((GameRules.Key<T>)arg1_md88b434d95221d74, (GameRules.Type<T>)arg2_md88b434d95221d74);
         ((GameRules.Type<T>)arg2_md88b434d95221d74).callVisitor(arg0_md88b434d95221d74, (GameRules.Key<T>)arg1_md88b434d95221d74);
      }
   }

   public void assignFrom(GameRules arg0_m6a3bc38d463048cf, @Nullable MinecraftServer arg1_m6a3bc38d463048cf) {
      arg0_m6a3bc38d463048cf.rules
         .keySet()
         .forEach(arg2_mb18b6443d7f4d8b5 -> this.assignCap((GameRules.Key<?>)arg2_mb18b6443d7f4d8b5, arg0_m6a3bc38d463048cf, arg1_m6a3bc38d463048cf));
   }

   public static class BooleanValue extends GameRules.Value<GameRules.BooleanValue> {
      private boolean value;

      protected GameRules.BooleanValue getSelf() {
         return this;
      }

      @Override
      protected void updateFromArgument(CommandContext<CommandSourceStack> arg0_m94449fca7b43a166, String arg1_m94449fca7b43a166) {
         this.value = BoolArgumentType.getBool(arg0_m94449fca7b43a166, arg1_m94449fca7b43a166);
      }

      public BooleanValue(GameRules.Type<GameRules.BooleanValue> arg0_mcd5ec0c0ff80300e, boolean arg1_mcd5ec0c0ff80300e) {
         super(arg0_mcd5ec0c0ff80300e);
         this.value = arg1_mcd5ec0c0ff80300e;
      }

      protected GameRules.BooleanValue copy() {
         return new GameRules.BooleanValue(this.type, this.value);
      }

      public void set(boolean arg0_m3a732769751be006, @Nullable MinecraftServer arg1_m3a732769751be006) {
         this.value = arg0_m3a732769751be006;
         this.onChanged(arg1_m3a732769751be006);
      }

      @Override
      protected void deserialize(String arg0_m0e598fabf3771a9f) {
         this.value = Boolean.parseBoolean(arg0_m0e598fabf3771a9f);
      }

      static GameRules.Type<GameRules.BooleanValue> create(boolean arg0_mf6aa7053c21bb37a) {
         return create(arg0_mf6aa7053c21bb37a, (arg0_m018d5e468b45bf96, arg1_m018d5e468b45bf96) -> {});
      }

      public boolean get() {
         return this.value;
      }

      @Override
      public int getCommandResult() {
         return this.value ? 1 : 0;
      }

      @Override
      public String serialize() {
         return Boolean.toString(this.value);
      }

      public void setFrom(GameRules.BooleanValue arg0_m82d1b5ff3232417c, @Nullable MinecraftServer arg1_m82d1b5ff3232417c) {
         this.value = arg0_m82d1b5ff3232417c.value;
         this.onChanged(arg1_m82d1b5ff3232417c);
      }

      static GameRules.Type<GameRules.BooleanValue> create(
         boolean arg0_maf8fd970d5649dd8, BiConsumer<MinecraftServer, GameRules.BooleanValue> arg1_maf8fd970d5649dd8
      ) {
         return new GameRules.Type<>(
            BoolArgumentType::bool,
            arg1_m6799b5c01bde1a74 -> new GameRules.BooleanValue(arg1_m6799b5c01bde1a74, arg0_maf8fd970d5649dd8),
            arg1_maf8fd970d5649dd8,
            GameRules.GameRuleTypeVisitor::visitBoolean,
            FeatureFlagSet.of()
         );
      }
   }

   public enum Category {
      PLAYER("gamerule.category.player"),
      MOBS("gamerule.category.mobs"),
      SPAWNING("gamerule.category.spawning"),
      DROPS("gamerule.category.drops"),
      UPDATES("gamerule.category.updates"),
      CHAT("gamerule.category.chat"),
      MISC("gamerule.category.misc");

      private final String descriptionId;

      Category(String var3) {
         this.descriptionId = var3;
      }

      public String getDescriptionId() {
         return this.descriptionId;
      }
   }

   public interface GameRuleTypeVisitor {
      default <T extends GameRules.Value<T>> void visit(GameRules.Key<T> var1, GameRules.Type<T> var2) {
      }

      default void visitInteger(GameRules.Key<GameRules.IntegerValue> var1, GameRules.Type<GameRules.IntegerValue> var2) {
      }

      default void visitBoolean(GameRules.Key<GameRules.BooleanValue> var1, GameRules.Type<GameRules.BooleanValue> var2) {
      }
   }

   public static class IntegerValue extends GameRules.Value<GameRules.IntegerValue> {
      private int value;

      @Override
      public int getCommandResult() {
         return this.value;
      }

      static GameRules.Type<GameRules.IntegerValue> create(int arg0_m31be092109d97376) {
         return create(arg0_m31be092109d97376, (arg0_madcac872436e371b, arg1_madcac872436e371b) -> {});
      }

      static GameRules.Type<GameRules.IntegerValue> create(
         int arg0_mdcb5dd234df95dd1,
         int arg1_mdcb5dd234df95dd1,
         int arg2_mdcb5dd234df95dd1,
         FeatureFlagSet arg3_mdcb5dd234df95dd1,
         BiConsumer<MinecraftServer, GameRules.IntegerValue> arg4_mdcb5dd234df95dd1
      ) {
         return new GameRules.Type<>(
            () -> IntegerArgumentType.integer(arg1_mdcb5dd234df95dd1, arg2_mdcb5dd234df95dd1),
            arg1_mff72f782575d1e6c -> new GameRules.IntegerValue(arg1_mff72f782575d1e6c, arg0_mdcb5dd234df95dd1),
            arg4_mdcb5dd234df95dd1,
            GameRules.GameRuleTypeVisitor::visitInteger,
            arg3_mdcb5dd234df95dd1
         );
      }

      public void setFrom(GameRules.IntegerValue arg0_m76570ac69d75d796, @Nullable MinecraftServer arg1_m76570ac69d75d796) {
         this.value = arg0_m76570ac69d75d796.value;
         this.onChanged(arg1_m76570ac69d75d796);
      }

      public int get() {
         return this.value;
      }

      protected GameRules.IntegerValue copy() {
         return new GameRules.IntegerValue(this.type, this.value);
      }

      private static int safeParse(String arg0_mf64b4a80c5d20600) {
         if (!arg0_mf64b4a80c5d20600.isEmpty()) {
            try {
               return Integer.parseInt(arg0_mf64b4a80c5d20600);
            } catch (NumberFormatException local1_4_mf64b4a80c5d20600) {
               GameRules.LOGGER.warn("Failed to parse integer {}", arg0_mf64b4a80c5d20600);
            }
         }

         return 0;
      }

      private static GameRules.Type<GameRules.IntegerValue> create(
         int arg0_m4415a1fe830df804, BiConsumer<MinecraftServer, GameRules.IntegerValue> arg1_m4415a1fe830df804
      ) {
         return new GameRules.Type<>(
            IntegerArgumentType::integer,
            arg1_m9ef70aab85799200 -> new GameRules.IntegerValue(arg1_m9ef70aab85799200, arg0_m4415a1fe830df804),
            arg1_m4415a1fe830df804,
            GameRules.GameRuleTypeVisitor::visitInteger,
            FeatureFlagSet.of()
         );
      }

      public boolean tryDeserialize(String arg0_mdf0671faf8d15ab2) {
         try {
            StringReader local2_1_mdf0671faf8d15ab2 = new StringReader(arg0_mdf0671faf8d15ab2);
            this.value = (Integer)this.type.argument.get().parse(local2_1_mdf0671faf8d15ab2);
            return !local2_1_mdf0671faf8d15ab2.canRead();
         } catch (CommandSyntaxException local2_5_mdf0671faf8d15ab2) {
            return false;
         }
      }

      @Override
      protected void updateFromArgument(CommandContext<CommandSourceStack> arg0_m190d8ff2fc5dc314, String arg1_m190d8ff2fc5dc314) {
         this.value = IntegerArgumentType.getInteger(arg0_m190d8ff2fc5dc314, arg1_m190d8ff2fc5dc314);
      }

      protected GameRules.IntegerValue getSelf() {
         return this;
      }

      @Override
      public String serialize() {
         return Integer.toString(this.value);
      }

      public IntegerValue(GameRules.Type<GameRules.IntegerValue> arg0_ma04033310be82854, int arg1_ma04033310be82854) {
         super(arg0_ma04033310be82854);
         this.value = arg1_ma04033310be82854;
      }

      @Override
      protected void deserialize(String arg0_m2e5517955e31165b) {
         this.value = safeParse(arg0_m2e5517955e31165b);
      }

      public void set(int arg0_mfc9060dad5d8dde2, @Nullable MinecraftServer arg1_mfc9060dad5d8dde2) {
         this.value = arg0_mfc9060dad5d8dde2;
         this.onChanged(arg1_mfc9060dad5d8dde2);
      }
   }

   public static final class Key<T extends GameRules.Value<T>> {
      final String id;
      private final GameRules.Category category;

      public Key(String var1, GameRules.Category var2) {
         this.id = var1;
         this.category = var2;
      }

      @Override
      public int hashCode() {
         return this.id.hashCode();
      }

      public GameRules.Category getCategory() {
         return this.category;
      }

      public String getId() {
         return this.id;
      }

      @Override
      public String toString() {
         return this.id;
      }

      @Override
      public boolean equals(Object var1) {
         return this == var1 ? true : var1 instanceof GameRules.Key && ((GameRules.Key)var1).id.equals(this.id);
      }

      public String getDescriptionId() {
         return "gamerule." + this.id;
      }
   }

   public static class Type<T extends GameRules.Value<T>> {
      final Supplier<ArgumentType<?>> argument;
      private final Function<GameRules.Type<T>, T> constructor;
      final BiConsumer<MinecraftServer, T> callback;
      private final GameRules.VisitorCaller<T> visitorCaller;
      final FeatureFlagSet requiredFeatures;

      Type(
         Supplier<ArgumentType<?>> var1,
         Function<GameRules.Type<T>, T> var2,
         BiConsumer<MinecraftServer, T> var3,
         GameRules.VisitorCaller<T> var4,
         FeatureFlagSet var5
      ) {
         this.argument = var1;
         this.constructor = var2;
         this.callback = var3;
         this.visitorCaller = var4;
         this.requiredFeatures = var5;
      }

      public RequiredArgumentBuilder<CommandSourceStack, ?> createArgument(String var1) {
         return Commands.argument(var1, this.argument.get());
      }

      public FeatureFlagSet requiredFeatures() {
         return this.requiredFeatures;
      }

      public void callVisitor(GameRules.GameRuleTypeVisitor var1, GameRules.Key<T> var2) {
         this.visitorCaller.call(var1, var2, this);
      }

      public T createRule() {
         return this.constructor.apply(this);
      }
   }

   public abstract static class Value<T extends GameRules.Value<T>> {
      protected final GameRules.Type<T> type;

      public abstract int getCommandResult();

      @Override
      public String toString() {
         return this.serialize();
      }

      protected abstract void deserialize(String var1);

      public abstract String serialize();

      protected void onChanged(@Nullable MinecraftServer var1) {
         if (var1 != null) {
            this.type.callback.accept(var1, this.getSelf());
         }
      }

      protected abstract T getSelf();

      public void setFromArgument(CommandContext<CommandSourceStack> var1, String var2) {
         this.updateFromArgument(var1, var2);
         this.onChanged(((CommandSourceStack)var1.getSource()).getServer());
      }

      protected abstract T copy();

      public abstract void setFrom(T var1, @Nullable MinecraftServer var2);

      public Value(GameRules.Type<T> var1) {
         this.type = var1;
      }

      protected abstract void updateFromArgument(CommandContext<CommandSourceStack> var1, String var2);
   }

   interface VisitorCaller<T extends GameRules.Value<T>> {
      void call(GameRules.GameRuleTypeVisitor var1, GameRules.Key<T> var2, GameRules.Type<T> var3);
   }
}
