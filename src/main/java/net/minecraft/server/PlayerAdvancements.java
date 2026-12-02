package net.minecraft.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonParseException;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSelectAdvancementsTabPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.advancements.AdvancementVisibilityEvaluator;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.GameRules;
import org.slf4j.Logger;

public class PlayerAdvancements {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private final PlayerList playerList;
   private final Path playerSavePath;
   private AdvancementTree tree;
   private final Map<AdvancementHolder, AdvancementProgress> progress = new LinkedHashMap<>();
   private final Set<AdvancementHolder> visible = new HashSet<>();
   private final Set<AdvancementHolder> progressChanged = new HashSet<>();
   private final Set<AdvancementNode> rootsToUpdate = new HashSet<>();
   private ServerPlayer player;
   @Nullable
   private AdvancementHolder lastSelectedTab;
   private boolean isFirstPacket = true;
   private final Codec<PlayerAdvancements.Data> codec;

   private void unregisterListeners(AdvancementHolder arg0_m13ef3b10bc02a685) {
      AdvancementProgress local2_1_m13ef3b10bc02a685 = this.getOrStartProgress(arg0_m13ef3b10bc02a685);

      for (Entry<String, Criterion<?>> local4_3_m13ef3b10bc02a685 : arg0_m13ef3b10bc02a685.value().criteria().entrySet()) {
         CriterionProgress local5_4_m13ef3b10bc02a685 = local2_1_m13ef3b10bc02a685.getCriterion(local4_3_m13ef3b10bc02a685.getKey());
         if (local5_4_m13ef3b10bc02a685 != null && (local5_4_m13ef3b10bc02a685.isDone() || local2_1_m13ef3b10bc02a685.isDone())) {
            this.removeListener(arg0_m13ef3b10bc02a685, local4_3_m13ef3b10bc02a685.getKey(), local4_3_m13ef3b10bc02a685.getValue());
         }
      }
   }

   public AdvancementProgress getOrStartProgress(AdvancementHolder arg0_m29637fb3d3b121a5) {
      AdvancementProgress local2_1_m29637fb3d3b121a5 = this.progress.get(arg0_m29637fb3d3b121a5);
      if (local2_1_m29637fb3d3b121a5 == null) {
         local2_1_m29637fb3d3b121a5 = new AdvancementProgress();
         this.startProgress(arg0_m29637fb3d3b121a5, local2_1_m29637fb3d3b121a5);
      }

      return local2_1_m29637fb3d3b121a5;
   }

   public void flushDirty(ServerPlayer arg0_m20d3c0998ffa1e94) {
      if (this.isFirstPacket || !this.rootsToUpdate.isEmpty() || !this.progressChanged.isEmpty()) {
         Map<ResourceLocation, AdvancementProgress> local2_2_m20d3c0998ffa1e94 = new HashMap<>();
         Set<AdvancementHolder> local3_3_m20d3c0998ffa1e94 = new HashSet<>();
         Set<ResourceLocation> local4_4_m20d3c0998ffa1e94 = new HashSet<>();

         for (AdvancementNode local6_6_m20d3c0998ffa1e94 : this.rootsToUpdate) {
            this.updateTreeVisibility(local6_6_m20d3c0998ffa1e94, local3_3_m20d3c0998ffa1e94, local4_4_m20d3c0998ffa1e94);
         }

         this.rootsToUpdate.clear();

         for (AdvancementHolder local6_10_m20d3c0998ffa1e94 : this.progressChanged) {
            if (this.visible.contains(local6_10_m20d3c0998ffa1e94)) {
               local2_2_m20d3c0998ffa1e94.put(local6_10_m20d3c0998ffa1e94.id(), this.progress.get(local6_10_m20d3c0998ffa1e94));
            }
         }

         this.progressChanged.clear();
         if (!local2_2_m20d3c0998ffa1e94.isEmpty() || !local3_3_m20d3c0998ffa1e94.isEmpty() || !local4_4_m20d3c0998ffa1e94.isEmpty()) {
            arg0_m20d3c0998ffa1e94.connection
               .send(
                  new ClientboundUpdateAdvancementsPacket(
                     this.isFirstPacket, local3_3_m20d3c0998ffa1e94, local4_4_m20d3c0998ffa1e94, local2_2_m20d3c0998ffa1e94
                  )
               );
         }
      }

      this.isFirstPacket = false;
   }

   private void startProgress(AdvancementHolder arg0_md20ea974f976d56f, AdvancementProgress arg1_md20ea974f976d56f) {
      arg1_md20ea974f976d56f.update(arg0_md20ea974f976d56f.value().requirements());
      this.progress.put(arg0_md20ea974f976d56f, arg1_md20ea974f976d56f);
   }

   public void reload(ServerAdvancementManager arg0_md676605e56b611c8) {
      this.stopListening();
      this.progress.clear();
      this.visible.clear();
      this.rootsToUpdate.clear();
      this.progressChanged.clear();
      this.isFirstPacket = true;
      this.lastSelectedTab = null;
      this.tree = arg0_md676605e56b611c8.tree();
      this.load(arg0_md676605e56b611c8);
   }

   private void applyFrom(ServerAdvancementManager arg0_m10eb8ef05c328ec1, PlayerAdvancements.Data arg1_m10eb8ef05c328ec1) {
      arg1_m10eb8ef05c328ec1.forEach((arg1_m7cef5c9abbb56309, arg2_m7cef5c9abbb56309) -> {
         AdvancementHolder local4_1_m7cef5c9abbb56309 = arg0_m10eb8ef05c328ec1.get(arg1_m7cef5c9abbb56309);
         if (local4_1_m7cef5c9abbb56309 == null) {
            LOGGER.warn("Ignored advancement '{}' in progress file {} - it doesn't exist anymore?", arg1_m7cef5c9abbb56309, this.playerSavePath);
         } else {
            this.startProgress(local4_1_m7cef5c9abbb56309, arg2_m7cef5c9abbb56309);
            this.progressChanged.add(local4_1_m7cef5c9abbb56309);
            this.markForVisibilityUpdate(local4_1_m7cef5c9abbb56309);
         }
      });
   }

   public void setSelectedTab(@Nullable AdvancementHolder arg0_mb84a84f76b300b6a) {
      AdvancementHolder local2_1_mb84a84f76b300b6a = this.lastSelectedTab;
      if (arg0_mb84a84f76b300b6a != null && arg0_mb84a84f76b300b6a.value().isRoot() && arg0_mb84a84f76b300b6a.value().display().isPresent()) {
         this.lastSelectedTab = arg0_mb84a84f76b300b6a;
      } else {
         this.lastSelectedTab = null;
      }

      if (local2_1_mb84a84f76b300b6a != this.lastSelectedTab) {
         this.player.connection.send(new ClientboundSelectAdvancementsTabPacket(this.lastSelectedTab == null ? null : this.lastSelectedTab.id()));
      }
   }

   public void stopListening() {
      for (CriterionTrigger<?> local2_2_m65d702bf509c76b1 : BuiltInRegistries.TRIGGER_TYPES) {
         local2_2_m65d702bf509c76b1.removePlayerListeners(this);
      }
   }

   public boolean revoke(AdvancementHolder arg0_mfcbe6f4b4c68f0db, String arg1_mfcbe6f4b4c68f0db) {
      boolean local3_1_mfcbe6f4b4c68f0db = false;
      AdvancementProgress local4_2_mfcbe6f4b4c68f0db = this.getOrStartProgress(arg0_mfcbe6f4b4c68f0db);
      boolean local5_3_mfcbe6f4b4c68f0db = local4_2_mfcbe6f4b4c68f0db.isDone();
      if (local4_2_mfcbe6f4b4c68f0db.revokeProgress(arg1_mfcbe6f4b4c68f0db)) {
         this.registerListeners(arg0_mfcbe6f4b4c68f0db);
         this.progressChanged.add(arg0_mfcbe6f4b4c68f0db);
         local3_1_mfcbe6f4b4c68f0db = true;
      }

      if (local5_3_mfcbe6f4b4c68f0db && !local4_2_mfcbe6f4b4c68f0db.isDone()) {
         this.markForVisibilityUpdate(arg0_mfcbe6f4b4c68f0db);
      }

      return local3_1_mfcbe6f4b4c68f0db;
   }

   public void save() {
      JsonElement local1_1_m4ca20edf117c68ab = this.codec.encodeStart(JsonOps.INSTANCE, this.asData()).getOrThrow();

      try {
         FileUtil.createDirectoriesSafe(this.playerSavePath.getParent());

         try (Writer local2_2_m4ca20edf117c68ab = Files.newBufferedWriter(this.playerSavePath, StandardCharsets.UTF_8)) {
            GSON.toJson(local1_1_m4ca20edf117c68ab, GSON.newJsonWriter(local2_2_m4ca20edf117c68ab));
         }
      } catch (JsonIOException | IOException local2_11_m4ca20edf117c68ab) {
         LOGGER.error("Couldn't save player advancements to {}", this.playerSavePath, local2_11_m4ca20edf117c68ab);
      }
   }

   public boolean award(AdvancementHolder arg0_m5b66d6aeb27263e4, String arg1_m5b66d6aeb27263e4) {
      boolean local3_1_m5b66d6aeb27263e4 = false;
      AdvancementProgress local4_2_m5b66d6aeb27263e4 = this.getOrStartProgress(arg0_m5b66d6aeb27263e4);
      boolean local5_3_m5b66d6aeb27263e4 = local4_2_m5b66d6aeb27263e4.isDone();
      if (local4_2_m5b66d6aeb27263e4.grantProgress(arg1_m5b66d6aeb27263e4)) {
         this.unregisterListeners(arg0_m5b66d6aeb27263e4);
         this.progressChanged.add(arg0_m5b66d6aeb27263e4);
         local3_1_m5b66d6aeb27263e4 = true;
         if (!local5_3_m5b66d6aeb27263e4 && local4_2_m5b66d6aeb27263e4.isDone()) {
            arg0_m5b66d6aeb27263e4.value().rewards().grant(this.player);
            arg0_m5b66d6aeb27263e4.value().display().ifPresent(arg1_m03dc35eeb2776777 -> {
               if (arg1_m03dc35eeb2776777.shouldAnnounceChat() && this.player.serverLevel().getGameRules().getBoolean(GameRules.RULE_ANNOUNCE_ADVANCEMENTS)) {
                  this.playerList.broadcastSystemMessage(arg1_m03dc35eeb2776777.getType().createAnnouncement(arg0_m5b66d6aeb27263e4, this.player), false);
               }
            });
         }
      }

      if (!local5_3_m5b66d6aeb27263e4 && local4_2_m5b66d6aeb27263e4.isDone()) {
         this.markForVisibilityUpdate(arg0_m5b66d6aeb27263e4);
      }

      return local3_1_m5b66d6aeb27263e4;
   }

   private <T extends CriterionTriggerInstance> void registerListener(
      AdvancementHolder arg0_md02c5365bcbda992, String arg1_md02c5365bcbda992, Criterion<T> arg2_md02c5365bcbda992
   ) {
      arg2_md02c5365bcbda992.trigger()
         .addPlayerListener(this, new CriterionTrigger.Listener<>(arg2_md02c5365bcbda992.triggerInstance(), arg0_md02c5365bcbda992, arg1_md02c5365bcbda992));
   }

   private void load(ServerAdvancementManager arg0_m60e9b97416300e44) {
      if (Files.isRegularFile(this.playerSavePath)) {
         try (JsonReader local2_2_m60e9b97416300e44 = new JsonReader(Files.newBufferedReader(this.playerSavePath, StandardCharsets.UTF_8))) {
            local2_2_m60e9b97416300e44.setLenient(false);
            JsonElement local3_3_m60e9b97416300e44 = Streams.parse(local2_2_m60e9b97416300e44);
            PlayerAdvancements.Data local4_4_m60e9b97416300e44 = this.codec
               .parse(JsonOps.INSTANCE, local3_3_m60e9b97416300e44)
               .getOrThrow(JsonParseException::new);
            this.applyFrom(arg0_m60e9b97416300e44, local4_4_m60e9b97416300e44);
         } catch (JsonIOException | IOException local2_13_m60e9b97416300e44) {
            LOGGER.error("Couldn't access player advancements in {}", this.playerSavePath, local2_13_m60e9b97416300e44);
         } catch (JsonParseException local2_16_m60e9b97416300e44) {
            LOGGER.error("Couldn't parse player advancements in {}", this.playerSavePath, local2_16_m60e9b97416300e44);
         }
      }

      this.checkForAutomaticTriggers(arg0_m60e9b97416300e44);
      this.registerListeners(arg0_m60e9b97416300e44);
   }

   public PlayerAdvancements(
      DataFixer arg0_mf70640c8eb3f281f,
      PlayerList arg1_mf70640c8eb3f281f,
      ServerAdvancementManager arg2_mf70640c8eb3f281f,
      Path arg3_mf70640c8eb3f281f,
      ServerPlayer arg4_mf70640c8eb3f281f
   ) {
      this.playerList = arg1_mf70640c8eb3f281f;
      this.playerSavePath = arg3_mf70640c8eb3f281f;
      this.player = arg4_mf70640c8eb3f281f;
      this.tree = arg2_mf70640c8eb3f281f.tree();
      int local6_1_mf70640c8eb3f281f = 1343;
      this.codec = DataFixTypes.ADVANCEMENTS.wrapCodec(PlayerAdvancements.Data.CODEC, arg0_mf70640c8eb3f281f, 1343);
      this.load(arg2_mf70640c8eb3f281f);
   }

   private void registerListeners(AdvancementHolder arg0_m68cc0a68216ed3f3) {
      AdvancementProgress local2_1_m68cc0a68216ed3f3 = this.getOrStartProgress(arg0_m68cc0a68216ed3f3);
      if (!local2_1_m68cc0a68216ed3f3.isDone()) {
         for (Entry<String, Criterion<?>> local4_3_m68cc0a68216ed3f3 : arg0_m68cc0a68216ed3f3.value().criteria().entrySet()) {
            CriterionProgress local5_4_m68cc0a68216ed3f3 = local2_1_m68cc0a68216ed3f3.getCriterion(local4_3_m68cc0a68216ed3f3.getKey());
            if (local5_4_m68cc0a68216ed3f3 != null && !local5_4_m68cc0a68216ed3f3.isDone()) {
               this.registerListener(arg0_m68cc0a68216ed3f3, local4_3_m68cc0a68216ed3f3.getKey(), local4_3_m68cc0a68216ed3f3.getValue());
            }
         }
      }
   }

   public void setPlayer(ServerPlayer arg0_m4c1ec99db8a30018) {
      this.player = arg0_m4c1ec99db8a30018;
   }

   private void updateTreeVisibility(
      AdvancementNode arg0_m95925dd2f8c63d4a, Set<AdvancementHolder> arg1_m95925dd2f8c63d4a, Set<ResourceLocation> arg2_m95925dd2f8c63d4a
   ) {
      AdvancementVisibilityEvaluator.evaluateVisibility(
         arg0_m95925dd2f8c63d4a,
         arg0_m7f01393a17902f5a -> this.getOrStartProgress(arg0_m7f01393a17902f5a.holder()).isDone(),
         (arg2_m62c4b92e71c1a2e9, arg3_m62c4b92e71c1a2e9) -> {
            AdvancementHolder local5_1_m62c4b92e71c1a2e9 = arg2_m62c4b92e71c1a2e9.holder();
            if (arg3_m62c4b92e71c1a2e9) {
               if (this.visible.add(local5_1_m62c4b92e71c1a2e9)) {
                  arg1_m95925dd2f8c63d4a.add(local5_1_m62c4b92e71c1a2e9);
                  if (this.progress.containsKey(local5_1_m62c4b92e71c1a2e9)) {
                     this.progressChanged.add(local5_1_m62c4b92e71c1a2e9);
                  }
               }
            } else if (this.visible.remove(local5_1_m62c4b92e71c1a2e9)) {
               arg2_m95925dd2f8c63d4a.add(local5_1_m62c4b92e71c1a2e9.id());
            }
         }
      );
   }

   private PlayerAdvancements.Data asData() {
      Map<ResourceLocation, AdvancementProgress> local1_1_m1adafff78a1ab1fe = new LinkedHashMap<>();
      this.progress.forEach((arg1_m00054259e8459025, arg2_m00054259e8459025) -> {
         if (arg2_m00054259e8459025.hasProgress()) {
            local1_1_m1adafff78a1ab1fe.put(arg1_m00054259e8459025.id(), arg2_m00054259e8459025);
         }
      });
      return new PlayerAdvancements.Data(local1_1_m1adafff78a1ab1fe);
   }

   private void markForVisibilityUpdate(AdvancementHolder arg0_mc710ebb0f8531088) {
      AdvancementNode local2_1_mc710ebb0f8531088 = this.tree.get(arg0_mc710ebb0f8531088);
      if (local2_1_mc710ebb0f8531088 != null) {
         this.rootsToUpdate.add(local2_1_mc710ebb0f8531088.root());
      }
   }

   private <T extends CriterionTriggerInstance> void removeListener(
      AdvancementHolder arg0_m263582d42ae26957, String arg1_m263582d42ae26957, Criterion<T> arg2_m263582d42ae26957
   ) {
      arg2_m263582d42ae26957.trigger()
         .removePlayerListener(this, new CriterionTrigger.Listener<>(arg2_m263582d42ae26957.triggerInstance(), arg0_m263582d42ae26957, arg1_m263582d42ae26957));
   }

   private void registerListeners(ServerAdvancementManager arg0_mf1bbd5d3292f23e8) {
      for (AdvancementHolder local3_2_mf1bbd5d3292f23e8 : arg0_mf1bbd5d3292f23e8.getAllAdvancements()) {
         this.registerListeners(local3_2_mf1bbd5d3292f23e8);
      }
   }

   private void checkForAutomaticTriggers(ServerAdvancementManager arg0_me57979d0644275da) {
      for (AdvancementHolder local3_2_me57979d0644275da : arg0_me57979d0644275da.getAllAdvancements()) {
         Advancement local4_3_me57979d0644275da = local3_2_me57979d0644275da.value();
         if (local4_3_me57979d0644275da.criteria().isEmpty()) {
            this.award(local3_2_me57979d0644275da, "");
            local4_3_me57979d0644275da.rewards().grant(this.player);
         }
      }
   }

   record Data(Map<ResourceLocation, AdvancementProgress> map) {
      public static final Codec<PlayerAdvancements.Data> CODEC = Codec.unboundedMap(ResourceLocation.CODEC, AdvancementProgress.CODEC)
         .xmap(PlayerAdvancements.Data::new, PlayerAdvancements.Data::map);

      public void forEach(BiConsumer<ResourceLocation, AdvancementProgress> var1) {
         this.map.entrySet().stream().sorted(Entry.comparingByValue()).forEach(var1x -> var1.accept(var1x.getKey(), var1x.getValue()));
      }
   }
}
