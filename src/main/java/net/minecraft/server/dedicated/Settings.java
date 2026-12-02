package net.minecraft.server.dedicated;

import com.google.common.base.MoreObjects;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.core.RegistryAccess;
import org.slf4j.Logger;

public abstract class Settings<T extends Settings<T>> {
   private static final Logger LOGGER = LogUtils.getLogger();
   protected final Properties properties;

   protected static <V> Function<String, V> dispatchNumberOrString(IntFunction<V> arg0_m0f1989cbe6feb7cd, Function<String, V> arg1_m0f1989cbe6feb7cd) {
      return arg2_m5bc8d84908a8dbde -> {
         try {
            return arg0_m0f1989cbe6feb7cd.apply(Integer.parseInt(arg2_m5bc8d84908a8dbde));
         } catch (NumberFormatException local3_3_m5bc8d84908a8dbde) {
            return arg1_m0f1989cbe6feb7cd.apply(arg2_m5bc8d84908a8dbde);
         }
      };
   }

   @Nullable
   private String getStringRaw(String arg0_mb10308f69575853a) {
      return (String)this.properties.get(arg0_mb10308f69575853a);
   }

   @Nullable
   protected Boolean getLegacyBoolean(String arg0_mb842ef41c1f95fec) {
      return this.getLegacy(arg0_mb842ef41c1f95fec, Boolean::valueOf);
   }

   @Nullable
   protected <V> V getLegacy(String arg0_mfc90ddaa9ec2251a, Function<String, V> arg1_mfc90ddaa9ec2251a) {
      String local3_1_mfc90ddaa9ec2251a = this.getStringRaw(arg0_mfc90ddaa9ec2251a);
      if (local3_1_mfc90ddaa9ec2251a == null) {
         return null;
      }

      this.properties.remove(arg0_mfc90ddaa9ec2251a);
      return arg1_mfc90ddaa9ec2251a.apply(local3_1_mfc90ddaa9ec2251a);
   }

   public static Properties loadFromFile(Path arg0_m9d25b75c7b8aba06) {
      try {
         try (InputStream local2_1_m9d25b75c7b8aba06 = Files.newInputStream(arg0_m9d25b75c7b8aba06)) {
            CharsetDecoder local3_2_m9d25b75c7b8aba06 = StandardCharsets.UTF_8
               .newDecoder()
               .onMalformedInput(CodingErrorAction.REPORT)
               .onUnmappableCharacter(CodingErrorAction.REPORT);
            Properties local4_3_m9d25b75c7b8aba06 = new Properties();
            local4_3_m9d25b75c7b8aba06.load(new InputStreamReader(local2_1_m9d25b75c7b8aba06, local3_2_m9d25b75c7b8aba06));
            return local4_3_m9d25b75c7b8aba06;
         } catch (CharacterCodingException local1_13_m9d25b75c7b8aba06) {
            LOGGER.info("Failed to load properties as UTF-8 from file {}, trying ISO_8859_1", arg0_m9d25b75c7b8aba06);

            try (Reader local3_14_m9d25b75c7b8aba06 = Files.newBufferedReader(arg0_m9d25b75c7b8aba06, StandardCharsets.ISO_8859_1)) {
               Properties local4_15_m9d25b75c7b8aba06 = new Properties();
               local4_15_m9d25b75c7b8aba06.load(local3_14_m9d25b75c7b8aba06);
               return local4_15_m9d25b75c7b8aba06;
            }
         }
      } catch (IOException local1_25_m9d25b75c7b8aba06) {
         LOGGER.error("Failed to load properties from file: {}", arg0_m9d25b75c7b8aba06, local1_25_m9d25b75c7b8aba06);
         return new Properties();
      }
   }

   protected Settings<T>.MutableValue<Integer> getMutable(String arg0_m7c32786d9a0e31bb, int arg1_m7c32786d9a0e31bb) {
      return this.getMutable(arg0_m7c32786d9a0e31bb, wrapNumberDeserializer(Integer::parseInt), arg1_m7c32786d9a0e31bb);
   }

   protected abstract T reload(RegistryAccess var1, Properties var2);

   protected <V> Settings<T>.MutableValue<V> getMutable(String arg0_mba5655284c3520ed, Function<String, V> arg1_mba5655284c3520ed, V arg2_mba5655284c3520ed) {
      return this.getMutable(arg0_mba5655284c3520ed, arg1_mba5655284c3520ed, Objects::toString, arg2_mba5655284c3520ed);
   }

   protected String get(String arg0_m1d88f4965743af67, String arg1_m1d88f4965743af67) {
      return this.get(arg0_m1d88f4965743af67, Function.identity(), Function.identity(), arg1_m1d88f4965743af67);
   }

   protected int get(String arg0_m01aa4529bb3f14ea, int arg1_m01aa4529bb3f14ea) {
      return this.get(arg0_m01aa4529bb3f14ea, wrapNumberDeserializer(Integer::parseInt), Integer.valueOf(arg1_m01aa4529bb3f14ea));
   }

   protected int get(String arg0_maa0656852e265d9f, UnaryOperator<Integer> arg1_maa0656852e265d9f, int arg2_maa0656852e265d9f) {
      return this.get(arg0_maa0656852e265d9f, wrapNumberDeserializer(Integer::parseInt), arg1_maa0656852e265d9f, Objects::toString, arg2_maa0656852e265d9f);
   }

   public Settings(Properties arg0_m0ea2c0f294157ca1) {
      this.properties = arg0_m0ea2c0f294157ca1;
   }

   protected boolean get(String arg0_m28b7e4fae622250a, boolean arg1_m28b7e4fae622250a) {
      return this.get(arg0_m28b7e4fae622250a, Boolean::valueOf, arg1_m28b7e4fae622250a);
   }

   protected long get(String arg0_me9bddbe301af27c7, long arg1_me9bddbe301af27c7) {
      return this.get(arg0_me9bddbe301af27c7, wrapNumberDeserializer(Long::parseLong), arg1_me9bddbe301af27c7);
   }

   protected Properties cloneProperties() {
      Properties local1_1_maa47dc68093aa772 = new Properties();
      local1_1_maa47dc68093aa772.putAll(this.properties);
      return local1_1_maa47dc68093aa772;
   }

   private static <V extends Number> Function<String, V> wrapNumberDeserializer(Function<String, V> arg0_mc28a4f61817df665) {
      return arg1_m9a52e6cc6c14cc1c -> {
         try {
            return arg0_mc28a4f61817df665.apply(arg1_m9a52e6cc6c14cc1c);
         } catch (NumberFormatException local2_3_m9a52e6cc6c14cc1c) {
            return null;
         }
      };
   }

   protected <V> V get(
      String arg0_maefc133979be56aa,
      Function<String, V> arg1_maefc133979be56aa,
      UnaryOperator<V> arg2_maefc133979be56aa,
      Function<V, String> arg3_maefc133979be56aa,
      V arg4_maefc133979be56aa
   ) {
      return this.get(arg0_maefc133979be56aa, arg2_mcc01d89036e4610f -> {
         V local3_1_mcc01d89036e4610f = arg1_maefc133979be56aa.apply(arg2_mcc01d89036e4610f);
         return local3_1_mcc01d89036e4610f != null ? arg2_maefc133979be56aa.apply(local3_1_mcc01d89036e4610f) : null;
      }, arg3_maefc133979be56aa, arg4_maefc133979be56aa);
   }

   protected <V> Settings<T>.MutableValue<V> getMutable(
      String arg0_mc5d4280b3379b495, Function<String, V> arg1_mc5d4280b3379b495, Function<V, String> arg2_mc5d4280b3379b495, V arg3_mc5d4280b3379b495
   ) {
      String local5_1_mc5d4280b3379b495 = this.getStringRaw(arg0_mc5d4280b3379b495);
      V local6_4_mc5d4280b3379b495 = MoreObjects.firstNonNull(
         local5_1_mc5d4280b3379b495 != null ? arg1_mc5d4280b3379b495.apply(local5_1_mc5d4280b3379b495) : null, arg3_mc5d4280b3379b495
      );
      this.properties.put(arg0_mc5d4280b3379b495, arg2_mc5d4280b3379b495.apply(local6_4_mc5d4280b3379b495));
      return new MutableValue<>(arg0_mc5d4280b3379b495, local6_4_mc5d4280b3379b495, arg2_mc5d4280b3379b495);
   }

   public void store(Path arg0_mf07581dd3dfdfe2e) {
      try (Writer local2_1_mf07581dd3dfdfe2e = Files.newBufferedWriter(arg0_mf07581dd3dfdfe2e, StandardCharsets.UTF_8)) {
         this.properties.store(local2_1_mf07581dd3dfdfe2e, "Minecraft server properties");
      } catch (IOException local2_10_mf07581dd3dfdfe2e) {
         LOGGER.error("Failed to store properties to file: {}", arg0_mf07581dd3dfdfe2e);
      }
   }

   protected Settings<T>.MutableValue<Boolean> getMutable(String arg0_m7b87fcda668ee30a, boolean arg1_m7b87fcda668ee30a) {
      return this.getMutable(arg0_m7b87fcda668ee30a, Boolean::valueOf, arg1_m7b87fcda668ee30a);
   }

   protected <V> V get(String arg0_mff44068fcd1f088e, Function<String, V> arg1_mff44068fcd1f088e, V arg2_mff44068fcd1f088e) {
      return this.get(arg0_mff44068fcd1f088e, arg1_mff44068fcd1f088e, Objects::toString, arg2_mff44068fcd1f088e);
   }

   @Nullable
   protected String getLegacyString(String arg0_mf8724fc288686461) {
      return this.getLegacy(arg0_mf8724fc288686461, Function.identity());
   }

   protected <V> V get(
      String arg0_mdd66eb9f7d9eae9e, Function<String, V> arg1_mdd66eb9f7d9eae9e, Function<V, String> arg2_mdd66eb9f7d9eae9e, V arg3_mdd66eb9f7d9eae9e
   ) {
      String local5_1_mdd66eb9f7d9eae9e = this.getStringRaw(arg0_mdd66eb9f7d9eae9e);
      V local6_4_mdd66eb9f7d9eae9e = MoreObjects.firstNonNull(
         local5_1_mdd66eb9f7d9eae9e != null ? arg1_mdd66eb9f7d9eae9e.apply(local5_1_mdd66eb9f7d9eae9e) : null, arg3_mdd66eb9f7d9eae9e
      );
      this.properties.put(arg0_mdd66eb9f7d9eae9e, arg2_mdd66eb9f7d9eae9e.apply(local6_4_mdd66eb9f7d9eae9e));
      return local6_4_mdd66eb9f7d9eae9e;
   }

   public class MutableValue<V> implements Supplier<V> {
      private final String key;
      private final V value;
      private final Function<V, String> serializer;

      MutableValue(String var2, V var3, Function<V, String> var4) {
         this.key = var2;
         this.value = (V)var3;
         this.serializer = var4;
      }

      @Override
      public V get() {
         return this.value;
      }

      public T update(RegistryAccess var1, V var2) {
         Properties var3 = Settings.this.cloneProperties();
         var3.put(this.key, this.serializer.apply((V)var2));
         return Settings.this.reload(var1, var3);
      }
   }
}
