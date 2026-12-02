package net.minecraft.client.telemetry;

import com.mojang.authlib.minecraft.TelemetryEvent;
import com.mojang.authlib.minecraft.TelemetrySession;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TelemetryEventType {
   static final Map<String, TelemetryEventType> REGISTRY = new Object2ObjectLinkedOpenHashMap<>();
   public static final Codec<TelemetryEventType> CODEC = Codec.STRING
      .comapFlatMap(
         arg0_m5fc1110f39f083f0 -> {
            TelemetryEventType local1_1_m5fc1110f39f083f0 = REGISTRY.get(arg0_m5fc1110f39f083f0);
            return local1_1_m5fc1110f39f083f0 != null
               ? DataResult.success(local1_1_m5fc1110f39f083f0)
               : DataResult.error(() -> "No TelemetryEventType with key: '" + arg0_m5fc1110f39f083f0 + "'");
         },
         TelemetryEventType::id
      );
   private static final List<TelemetryProperty<?>> GLOBAL_PROPERTIES = List.of(
      TelemetryProperty.USER_ID,
      TelemetryProperty.CLIENT_ID,
      TelemetryProperty.MINECRAFT_SESSION_ID,
      TelemetryProperty.GAME_VERSION,
      TelemetryProperty.OPERATING_SYSTEM,
      TelemetryProperty.PLATFORM,
      TelemetryProperty.CLIENT_MODDED,
      TelemetryProperty.LAUNCHER_NAME,
      TelemetryProperty.EVENT_TIMESTAMP_UTC,
      TelemetryProperty.OPT_IN
   );
   private static final List<TelemetryProperty<?>> WORLD_SESSION_PROPERTIES = Stream.concat(
         GLOBAL_PROPERTIES.stream(), Stream.of(TelemetryProperty.WORLD_SESSION_ID, TelemetryProperty.SERVER_MODDED, TelemetryProperty.SERVER_TYPE)
      )
      .toList();
   public static final TelemetryEventType WORLD_LOADED = builder("world_loaded", "WorldLoaded")
      .defineAll(WORLD_SESSION_PROPERTIES)
      .define(TelemetryProperty.GAME_MODE)
      .define(TelemetryProperty.REALMS_MAP_CONTENT)
      .register();
   public static final TelemetryEventType PERFORMANCE_METRICS = builder("performance_metrics", "PerformanceMetrics")
      .defineAll(WORLD_SESSION_PROPERTIES)
      .define(TelemetryProperty.FRAME_RATE_SAMPLES)
      .define(TelemetryProperty.RENDER_TIME_SAMPLES)
      .define(TelemetryProperty.USED_MEMORY_SAMPLES)
      .define(TelemetryProperty.NUMBER_OF_SAMPLES)
      .define(TelemetryProperty.RENDER_DISTANCE)
      .define(TelemetryProperty.DEDICATED_MEMORY_KB)
      .optIn()
      .register();
   public static final TelemetryEventType WORLD_LOAD_TIMES = builder("world_load_times", "WorldLoadTimes")
      .defineAll(WORLD_SESSION_PROPERTIES)
      .define(TelemetryProperty.WORLD_LOAD_TIME_MS)
      .define(TelemetryProperty.NEW_WORLD)
      .optIn()
      .register();
   public static final TelemetryEventType WORLD_UNLOADED = builder("world_unloaded", "WorldUnloaded")
      .defineAll(WORLD_SESSION_PROPERTIES)
      .define(TelemetryProperty.SECONDS_SINCE_LOAD)
      .define(TelemetryProperty.TICKS_SINCE_LOAD)
      .register();
   public static final TelemetryEventType ADVANCEMENT_MADE = builder("advancement_made", "AdvancementMade")
      .defineAll(WORLD_SESSION_PROPERTIES)
      .define(TelemetryProperty.ADVANCEMENT_ID)
      .define(TelemetryProperty.ADVANCEMENT_GAME_TIME)
      .optIn()
      .register();
   public static final TelemetryEventType GAME_LOAD_TIMES = builder("game_load_times", "GameLoadTimes")
      .defineAll(GLOBAL_PROPERTIES)
      .define(TelemetryProperty.LOAD_TIME_TOTAL_TIME_MS)
      .define(TelemetryProperty.LOAD_TIME_PRE_WINDOW_MS)
      .define(TelemetryProperty.LOAD_TIME_BOOTSTRAP_MS)
      .define(TelemetryProperty.LOAD_TIME_LOADING_OVERLAY_MS)
      .optIn()
      .register();
   private final String id;
   private final String exportKey;
   private final List<TelemetryProperty<?>> properties;
   private final boolean isOptIn;
   private final MapCodec<TelemetryEventInstance> codec;

   public MapCodec<TelemetryEventInstance> codec() {
      return this.codec;
   }

   public MutableComponent description() {
      return this.makeTranslation("description");
   }

   TelemetryEventType(
      String arg0_me98a0039ad7e7a4f, String arg1_me98a0039ad7e7a4f, List<TelemetryProperty<?>> arg2_me98a0039ad7e7a4f, boolean arg3_me98a0039ad7e7a4f
   ) {
      this.id = arg0_me98a0039ad7e7a4f;
      this.exportKey = arg1_me98a0039ad7e7a4f;
      this.properties = arg2_me98a0039ad7e7a4f;
      this.isOptIn = arg3_me98a0039ad7e7a4f;
      this.codec = TelemetryPropertyMap.createCodec(arg2_me98a0039ad7e7a4f)
         .xmap(arg0_md5ee0d045c789be1 -> new TelemetryEventInstance(this, arg0_md5ee0d045c789be1), TelemetryEventInstance::properties);
   }

   public static TelemetryEventType.Builder builder(String arg0_m5af29d7654a464d2, String arg1_m5af29d7654a464d2) {
      return new TelemetryEventType.Builder(arg0_m5af29d7654a464d2, arg1_m5af29d7654a464d2);
   }

   public TelemetryEvent export(TelemetrySession arg0_m40dbd9ab25dc89e5, TelemetryPropertyMap arg1_m40dbd9ab25dc89e5) {
      TelemetryEvent local3_1_m40dbd9ab25dc89e5 = arg0_m40dbd9ab25dc89e5.createNewEvent(this.exportKey);

      for (TelemetryProperty<?> local5_3_m40dbd9ab25dc89e5 : this.properties) {
         local5_3_m40dbd9ab25dc89e5.export(arg1_m40dbd9ab25dc89e5, local3_1_m40dbd9ab25dc89e5);
      }

      return local3_1_m40dbd9ab25dc89e5;
   }

   @Override
   public String toString() {
      return "TelemetryEventType[" + this.id + "]";
   }

   public MutableComponent title() {
      return this.makeTranslation("title");
   }

   private MutableComponent makeTranslation(String arg0_m26a292ef733b001d) {
      return Component.translatable("telemetry.event." + this.id + "." + arg0_m26a292ef733b001d);
   }

   public String id() {
      return this.id;
   }

   public List<TelemetryProperty<?>> properties() {
      return this.properties;
   }

   public boolean isOptIn() {
      return this.isOptIn;
   }

   public <T> boolean contains(TelemetryProperty<T> arg0_md5916de6abc88829) {
      return this.properties.contains(arg0_md5916de6abc88829);
   }

   public static List<TelemetryEventType> values() {
      return List.copyOf(REGISTRY.values());
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      private final String id;
      private final String exportKey;
      private final List<TelemetryProperty<?>> properties = new ArrayList<>();
      private boolean isOptIn;

      public TelemetryEventType register() {
         TelemetryEventType var1 = new TelemetryEventType(this.id, this.exportKey, List.copyOf(this.properties), this.isOptIn);
         if (TelemetryEventType.REGISTRY.putIfAbsent(this.id, var1) != null) {
            throw new IllegalStateException("Duplicate TelemetryEventType with key: '" + this.id + "'");
         } else {
            return var1;
         }
      }

      public TelemetryEventType.Builder optIn() {
         this.isOptIn = true;
         return this;
      }

      public <T> TelemetryEventType.Builder define(TelemetryProperty<T> var1) {
         this.properties.add(var1);
         return this;
      }

      Builder(String var1, String var2) {
         this.id = var1;
         this.exportKey = var2;
      }

      public TelemetryEventType.Builder defineAll(List<TelemetryProperty<?>> var1) {
         this.properties.addAll(var1);
         return this;
      }
   }
}
