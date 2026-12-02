package net.minecraft.client.renderer.item.properties.select;

import com.ibm.icu.text.DateFormat;
import com.ibm.icu.text.SimpleDateFormat;
import com.ibm.icu.util.Calendar;
import com.ibm.icu.util.TimeZone;
import com.ibm.icu.util.ULocale;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Date;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LocalTime implements SelectItemModelProperty<String> {
   public static final String ROOT_LOCALE = "";
   private static final long UPDATE_INTERVAL_MS = TimeUnit.SECONDS.toMillis(1L);
   private static final Codec<TimeZone> TIME_ZONE_CODEC = Codec.STRING
      .comapFlatMap(
         arg0_mfc0319e289632fa1 -> {
            TimeZone local1_1_mfc0319e289632fa1 = TimeZone.getTimeZone(arg0_mfc0319e289632fa1);
            return local1_1_mfc0319e289632fa1.equals(TimeZone.UNKNOWN_ZONE)
               ? DataResult.error(() -> "Unknown timezone: " + arg0_mfc0319e289632fa1)
               : DataResult.success(local1_1_mfc0319e289632fa1);
         },
         TimeZone::getID
      );
   private static final MapCodec<LocalTime.Data> DATA_MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_mea25fdf0fd7d7a01 -> arg0_mea25fdf0fd7d7a01.group(
            Codec.STRING.fieldOf("pattern").forGetter(arg0_mad58d6559f2df95b -> arg0_mad58d6559f2df95b.format),
            Codec.STRING.optionalFieldOf("locale", "").forGetter(arg0_m560f89d9475c186d -> arg0_m560f89d9475c186d.localeId),
            TIME_ZONE_CODEC.optionalFieldOf("time_zone").forGetter(arg0_mead78bb5e4b1ec99 -> arg0_mead78bb5e4b1ec99.timeZone)
         )
         .apply(arg0_mea25fdf0fd7d7a01, LocalTime.Data::new)
   );
   public static final SelectItemModelProperty.Type<LocalTime, String> TYPE = SelectItemModelProperty.Type.create(
      DATA_MAP_CODEC.flatXmap(LocalTime::create, arg0_m01d33524b41f4278 -> DataResult.success(arg0_m01d33524b41f4278.data)), Codec.STRING
   );
   private final LocalTime.Data data;
   private final DateFormat parsedFormat;
   private long nextUpdateTimeMs;
   private String lastResult = "";

   private LocalTime(LocalTime.Data arg0_m3cd12c06aa9734f7, DateFormat arg1_m3cd12c06aa9734f7) {
      this.data = arg0_m3cd12c06aa9734f7;
      this.parsedFormat = arg1_m3cd12c06aa9734f7;
   }

   public static LocalTime create(String arg0_mcef9c3e45f7eaa99, String arg1_mcef9c3e45f7eaa99, Optional<TimeZone> arg2_mcef9c3e45f7eaa99) {
      return create(new LocalTime.Data(arg0_mcef9c3e45f7eaa99, arg1_mcef9c3e45f7eaa99, arg2_mcef9c3e45f7eaa99))
         .getOrThrow(arg0_mfda492ce32c3b1c3 -> new IllegalStateException("Failed to validate format: " + arg0_mfda492ce32c3b1c3));
   }

   @Override
   public SelectItemModelProperty.Type<LocalTime, String> type() {
      return TYPE;
   }

   private static DataResult<LocalTime> create(LocalTime.Data arg0_ma0558bc06115e038) {
      ULocale local1_1_ma0558bc06115e038 = new ULocale(arg0_ma0558bc06115e038.localeId);
      Calendar local2_2_ma0558bc06115e038 = arg0_ma0558bc06115e038.timeZone
         .<Calendar>map(arg1_mb8fa8435ba033af4 -> Calendar.getInstance(arg1_mb8fa8435ba033af4, local1_1_ma0558bc06115e038))
         .orElseGet(() -> Calendar.getInstance(local1_1_ma0558bc06115e038));
      SimpleDateFormat local3_3_ma0558bc06115e038 = new SimpleDateFormat(arg0_ma0558bc06115e038.format, local1_1_ma0558bc06115e038);
      local3_3_ma0558bc06115e038.setCalendar(local2_2_ma0558bc06115e038);

      try {
         local3_3_ma0558bc06115e038.format(new Date());
      } catch (Exception local4_7_ma0558bc06115e038) {
         return DataResult.error(() -> "Invalid time format '" + local3_3_ma0558bc06115e038 + "': " + local4_7_ma0558bc06115e038.getMessage());
      }

      return DataResult.success(new LocalTime(arg0_ma0558bc06115e038, local3_3_ma0558bc06115e038));
   }

   private String update() {
      return this.parsedFormat.format(new Date());
   }

   @Nullable
   public String get(
      ItemStack arg0_m7cc7a10038d8ca95,
      @Nullable ClientLevel arg1_m7cc7a10038d8ca95,
      @Nullable LivingEntity arg2_m7cc7a10038d8ca95,
      int arg3_m7cc7a10038d8ca95,
      ItemDisplayContext arg4_m7cc7a10038d8ca95
   ) {
      long local6_1_m7cc7a10038d8ca95 = Util.getMillis();
      if (local6_1_m7cc7a10038d8ca95 > this.nextUpdateTimeMs) {
         this.lastResult = this.update();
         this.nextUpdateTimeMs = local6_1_m7cc7a10038d8ca95 + UPDATE_INTERVAL_MS;
      }

      return this.lastResult;
   }

   @OnlyIn(Dist.CLIENT)
   record Data(String format, String localeId, Optional<TimeZone> timeZone) {
   }
}
