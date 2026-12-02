package net.minecraft.world.level.chunk.storage;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.InflaterInputStream;
import javax.annotation.Nullable;
import net.jpountz.lz4.LZ4BlockInputStream;
import net.jpountz.lz4.LZ4BlockOutputStream;
import net.minecraft.util.FastBufferedInputStream;
import org.slf4j.Logger;

public class RegionFileVersion {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Int2ObjectMap<RegionFileVersion> VERSIONS = new Int2ObjectOpenHashMap<>();
   private static final Object2ObjectMap<String, RegionFileVersion> VERSIONS_BY_NAME = new Object2ObjectOpenHashMap<>();
   public static final RegionFileVersion VERSION_GZIP = register(
      new RegionFileVersion(
         1,
         null,
         arg0_m52168879c35bce83 -> new FastBufferedInputStream(new GZIPInputStream(arg0_m52168879c35bce83)),
         arg0_m1609632610949bc1 -> new BufferedOutputStream(new GZIPOutputStream(arg0_m1609632610949bc1))
      )
   );
   public static final RegionFileVersion VERSION_DEFLATE = register(
      new RegionFileVersion(
         2,
         "deflate",
         arg0_m23f97ebc0b9c4e89 -> new FastBufferedInputStream(new InflaterInputStream(arg0_m23f97ebc0b9c4e89)),
         arg0_m63f94cab39843d97 -> new BufferedOutputStream(new DeflaterOutputStream(arg0_m63f94cab39843d97))
      )
   );
   public static final RegionFileVersion VERSION_NONE = register(new RegionFileVersion(3, "none", FastBufferedInputStream::new, BufferedOutputStream::new));
   public static final RegionFileVersion VERSION_LZ4 = register(
      new RegionFileVersion(
         4,
         "lz4",
         arg0_m8a18b2d0db01645f -> new FastBufferedInputStream(new LZ4BlockInputStream(arg0_m8a18b2d0db01645f)),
         arg0_mb6058e3a045ecc6b -> new BufferedOutputStream(new LZ4BlockOutputStream(arg0_mb6058e3a045ecc6b))
      )
   );
   public static final RegionFileVersion VERSION_CUSTOM = register(new RegionFileVersion(127, null, arg0_mf1588c8380b618d3 -> {
      throw new UnsupportedOperationException();
   }, arg0_mf92aadf8b1de34c1 -> {
      throw new UnsupportedOperationException();
   }));
   public static final RegionFileVersion DEFAULT = VERSION_DEFLATE;
   private static volatile RegionFileVersion selected = DEFAULT;
   private final int id;
   @Nullable
   private final String optionName;
   private final RegionFileVersion.StreamWrapper<InputStream> inputWrapper;
   private final RegionFileVersion.StreamWrapper<OutputStream> outputWrapper;

   @Nullable
   public static RegionFileVersion fromId(int arg0_m9e53ae9c0ff7fa4e) {
      return VERSIONS.get(arg0_m9e53ae9c0ff7fa4e);
   }

   public InputStream wrap(InputStream arg0_mf56026b4526b5ad3) throws IOException {
      return this.inputWrapper.wrap(arg0_mf56026b4526b5ad3);
   }

   public static void configure(String arg0_mab80fd397e474d60) {
      RegionFileVersion local1_1_mab80fd397e474d60 = VERSIONS_BY_NAME.get(arg0_mab80fd397e474d60);
      if (local1_1_mab80fd397e474d60 != null) {
         selected = local1_1_mab80fd397e474d60;
      } else {
         LOGGER.error(
            "Invalid `region-file-compression` value `{}` in server.properties. Please use one of: {}",
            arg0_mab80fd397e474d60,
            String.join(", ", VERSIONS_BY_NAME.keySet())
         );
      }
   }

   public static RegionFileVersion getSelected() {
      return selected;
   }

   public static boolean isValidVersion(int arg0_m16e5071eeb2d0e08) {
      return VERSIONS.containsKey(arg0_m16e5071eeb2d0e08);
   }

   public OutputStream wrap(OutputStream arg0_me910152a57175490) throws IOException {
      return this.outputWrapper.wrap(arg0_me910152a57175490);
   }

   private RegionFileVersion(
      int arg0_mb850c1fea133e3d0,
      @Nullable String arg1_mb850c1fea133e3d0,
      RegionFileVersion.StreamWrapper<InputStream> arg2_mb850c1fea133e3d0,
      RegionFileVersion.StreamWrapper<OutputStream> arg3_mb850c1fea133e3d0
   ) {
      this.id = arg0_mb850c1fea133e3d0;
      this.optionName = arg1_mb850c1fea133e3d0;
      this.inputWrapper = arg2_mb850c1fea133e3d0;
      this.outputWrapper = arg3_mb850c1fea133e3d0;
   }

   private static RegionFileVersion register(RegionFileVersion arg0_me04dbf7940893b27) {
      VERSIONS.put(arg0_me04dbf7940893b27.id, arg0_me04dbf7940893b27);
      if (arg0_me04dbf7940893b27.optionName != null) {
         VERSIONS_BY_NAME.put(arg0_me04dbf7940893b27.optionName, arg0_me04dbf7940893b27);
      }

      return arg0_me04dbf7940893b27;
   }

   public int getId() {
      return this.id;
   }

   @FunctionalInterface
   interface StreamWrapper<O> {
      O wrap(O var1) throws IOException;
   }
}
