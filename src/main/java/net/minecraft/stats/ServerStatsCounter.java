package net.minecraft.stats;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.player.Player;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;

public class ServerStatsCounter extends StatsCounter {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final MinecraftServer server;
   private final File file;
   private final Set<Stat<?>> dirty = Sets.newHashSet();

   public void save() {
      try {
         FileUtils.writeStringToFile(this.file, this.toJson());
      } catch (IOException local1_3_m12aa2af4095ec4b4) {
         LOGGER.error("Couldn't save stats", local1_3_m12aa2af4095ec4b4);
      }
   }

   public void parseLocal(DataFixer arg0_m5f0a7e373f244653, String arg1_m5f0a7e373f244653) {
      try (JsonReader local3_1_m5f0a7e373f244653 = new JsonReader(new StringReader(arg1_m5f0a7e373f244653))) {
         local3_1_m5f0a7e373f244653.setLenient(false);
         JsonElement local4_2_m5f0a7e373f244653 = Streams.parse(local3_1_m5f0a7e373f244653);
         if (local4_2_m5f0a7e373f244653.isJsonNull()) {
            LOGGER.error("Unable to parse Stat data from {}", this.file);
         } else {
            CompoundTag local5_3_m5f0a7e373f244653 = fromJson(local4_2_m5f0a7e373f244653.getAsJsonObject());
            local5_3_m5f0a7e373f244653 = DataFixTypes.STATS
               .updateToCurrentVersion(arg0_m5f0a7e373f244653, local5_3_m5f0a7e373f244653, NbtUtils.getDataVersion(local5_3_m5f0a7e373f244653, 1343));
            if (local5_3_m5f0a7e373f244653.contains("stats", 10)) {
               CompoundTag local6_7_m5f0a7e373f244653 = local5_3_m5f0a7e373f244653.getCompound("stats");

               for (String local8_9_m5f0a7e373f244653 : local6_7_m5f0a7e373f244653.getAllKeys()) {
                  if (local6_7_m5f0a7e373f244653.contains(local8_9_m5f0a7e373f244653, 10)) {
                     Util.ifElse(
                        BuiltInRegistries.STAT_TYPE.getOptional(ResourceLocation.parse(local8_9_m5f0a7e373f244653)),
                        arg2_m73888cd8d0dfbefb -> {
                           CompoundTag local4_1_m73888cd8d0dfbefb = local6_7_m5f0a7e373f244653.getCompound(local8_9_m5f0a7e373f244653);

                           for (String local6_3_m73888cd8d0dfbefb : local4_1_m73888cd8d0dfbefb.getAllKeys()) {
                              if (local4_1_m73888cd8d0dfbefb.contains(local6_3_m73888cd8d0dfbefb, 99)) {
                                 Util.ifElse(
                                    this.getStat(arg2_m73888cd8d0dfbefb, local6_3_m73888cd8d0dfbefb),
                                    arg2_mb238e05fb2ead0c4 -> this.stats
                                       .put(arg2_mb238e05fb2ead0c4, local4_1_m73888cd8d0dfbefb.getInt(local6_3_m73888cd8d0dfbefb)),
                                    () -> LOGGER.warn("Invalid statistic in {}: Don't know what {} is", this.file, local6_3_m73888cd8d0dfbefb)
                                 );
                              } else {
                                 LOGGER.warn(
                                    "Invalid statistic value in {}: Don't know what {} is for key {}",
                                    this.file,
                                    local4_1_m73888cd8d0dfbefb.get(local6_3_m73888cd8d0dfbefb),
                                    local6_3_m73888cd8d0dfbefb
                                 );
                              }
                           }
                        },
                        () -> LOGGER.warn("Invalid statistic type in {}: Don't know what {} is", this.file, local8_9_m5f0a7e373f244653)
                     );
                  }
               }
            }
         }
      } catch (IOException | JsonParseException local3_22_m5f0a7e373f244653) {
         LOGGER.error("Unable to parse Stat data from {}", this.file, local3_22_m5f0a7e373f244653);
      }
   }

   public ServerStatsCounter(MinecraftServer arg0_m70405828a8d1914f, File arg1_m70405828a8d1914f) {
      this.server = arg0_m70405828a8d1914f;
      this.file = arg1_m70405828a8d1914f;
      if (arg1_m70405828a8d1914f.isFile()) {
         try {
            this.parseLocal(arg0_m70405828a8d1914f.getFixerUpper(), FileUtils.readFileToString(arg1_m70405828a8d1914f));
         } catch (IOException local3_4_m70405828a8d1914f) {
            LOGGER.error("Couldn't read statistics file {}", arg1_m70405828a8d1914f, local3_4_m70405828a8d1914f);
         } catch (JsonParseException local3_7_m70405828a8d1914f) {
            LOGGER.error("Couldn't parse statistics file {}", arg1_m70405828a8d1914f, local3_7_m70405828a8d1914f);
         }
      }
   }

   public void sendStats(ServerPlayer arg0_mc6ee10dbed759cc6) {
      Object2IntMap<Stat<?>> local2_1_mc6ee10dbed759cc6 = new Object2IntOpenHashMap<>();

      for (Stat<?> local4_3_mc6ee10dbed759cc6 : this.getDirty()) {
         local2_1_mc6ee10dbed759cc6.put(local4_3_mc6ee10dbed759cc6, this.getValue(local4_3_mc6ee10dbed759cc6));
      }

      arg0_mc6ee10dbed759cc6.connection.send(new ClientboundAwardStatsPacket(local2_1_mc6ee10dbed759cc6));
   }

   private static CompoundTag fromJson(JsonObject arg0_m2e14d1e2f9b168ff) {
      CompoundTag local1_1_m2e14d1e2f9b168ff = new CompoundTag();

      for (Entry<String, JsonElement> local3_3_m2e14d1e2f9b168ff : arg0_m2e14d1e2f9b168ff.entrySet()) {
         JsonElement local4_4_m2e14d1e2f9b168ff = local3_3_m2e14d1e2f9b168ff.getValue();
         if (local4_4_m2e14d1e2f9b168ff.isJsonObject()) {
            local1_1_m2e14d1e2f9b168ff.put(local3_3_m2e14d1e2f9b168ff.getKey(), fromJson(local4_4_m2e14d1e2f9b168ff.getAsJsonObject()));
         } else if (local4_4_m2e14d1e2f9b168ff.isJsonPrimitive()) {
            JsonPrimitive local5_6_m2e14d1e2f9b168ff = local4_4_m2e14d1e2f9b168ff.getAsJsonPrimitive();
            if (local5_6_m2e14d1e2f9b168ff.isNumber()) {
               local1_1_m2e14d1e2f9b168ff.putInt(local3_3_m2e14d1e2f9b168ff.getKey(), local5_6_m2e14d1e2f9b168ff.getAsInt());
            }
         }
      }

      return local1_1_m2e14d1e2f9b168ff;
   }

   private <T> Optional<Stat<T>> getStat(StatType<T> arg0_m8743305153aef082, String arg1_m8743305153aef082) {
      return Optional.ofNullable(ResourceLocation.tryParse(arg1_m8743305153aef082))
         .flatMap(arg0_m8743305153aef082.getRegistry()::getOptional)
         .map(arg0_m8743305153aef082::get);
   }

   protected String toJson() {
      Map<StatType<?>, JsonObject> local1_1_m06db7c5452afb2ca = Maps.newHashMap();

      for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<Stat<?>> local3_3_m06db7c5452afb2ca : this.stats.object2IntEntrySet()) {
         Stat<?> local4_4_m06db7c5452afb2ca = local3_3_m06db7c5452afb2ca.getKey();
         local1_1_m06db7c5452afb2ca.computeIfAbsent(local4_4_m06db7c5452afb2ca.getType(), arg0_m81ff7c9d403beda9 -> new JsonObject())
            .addProperty(getKey(local4_4_m06db7c5452afb2ca).toString(), local3_3_m06db7c5452afb2ca.getIntValue());
      }

      JsonObject local2_7_m06db7c5452afb2ca = new JsonObject();

      for (Entry<StatType<?>, JsonObject> local4_9_m06db7c5452afb2ca : local1_1_m06db7c5452afb2ca.entrySet()) {
         local2_7_m06db7c5452afb2ca.add(
            BuiltInRegistries.STAT_TYPE.getKey(local4_9_m06db7c5452afb2ca.getKey()).toString(), local4_9_m06db7c5452afb2ca.getValue()
         );
      }

      JsonObject local3_12_m06db7c5452afb2ca = new JsonObject();
      local3_12_m06db7c5452afb2ca.add("stats", local2_7_m06db7c5452afb2ca);
      local3_12_m06db7c5452afb2ca.addProperty("DataVersion", SharedConstants.getCurrentVersion().getDataVersion().getVersion());
      return local3_12_m06db7c5452afb2ca.toString();
   }

   @Override
   public void setValue(Player arg0_m18066d4c0efa5db7, Stat<?> arg1_m18066d4c0efa5db7, int arg2_m18066d4c0efa5db7) {
      super.setValue(arg0_m18066d4c0efa5db7, arg1_m18066d4c0efa5db7, arg2_m18066d4c0efa5db7);
      this.dirty.add(arg1_m18066d4c0efa5db7);
   }

   private static <T> ResourceLocation getKey(Stat<T> arg0_m566ec3e19abee631) {
      return arg0_m566ec3e19abee631.getType().getRegistry().getKey(arg0_m566ec3e19abee631.getValue());
   }

   private Set<Stat<?>> getDirty() {
      Set<Stat<?>> local1_1_m30937ef867473374 = Sets.newHashSet(this.dirty);
      this.dirty.clear();
      return local1_1_m30937ef867473374;
   }

   public void markAllDirty() {
      this.dirty.addAll(this.stats.keySet());
   }
}
