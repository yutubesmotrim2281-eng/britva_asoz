package net.minecraft.world.level.levelgen.carver;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class CarverDebugSettings {
   public static final CarverDebugSettings DEFAULT = new CarverDebugSettings(
      false,
      Blocks.ACACIA_BUTTON.defaultBlockState(),
      Blocks.CANDLE.defaultBlockState(),
      Blocks.ORANGE_STAINED_GLASS.defaultBlockState(),
      Blocks.GLASS.defaultBlockState()
   );
   public static final Codec<CarverDebugSettings> CODEC = RecordCodecBuilder.create(
      arg0_m512705f50f9274a7 -> arg0_m512705f50f9274a7.group(
            Codec.BOOL.optionalFieldOf("debug_mode", false).forGetter(CarverDebugSettings::isDebugMode),
            BlockState.CODEC.optionalFieldOf("air_state", DEFAULT.getAirState()).forGetter(CarverDebugSettings::getAirState),
            BlockState.CODEC.optionalFieldOf("water_state", DEFAULT.getAirState()).forGetter(CarverDebugSettings::getWaterState),
            BlockState.CODEC.optionalFieldOf("lava_state", DEFAULT.getAirState()).forGetter(CarverDebugSettings::getLavaState),
            BlockState.CODEC.optionalFieldOf("barrier_state", DEFAULT.getAirState()).forGetter(CarverDebugSettings::getBarrierState)
         )
         .apply(arg0_m512705f50f9274a7, CarverDebugSettings::new)
   );
   private final boolean debugMode;
   private final BlockState airState;
   private final BlockState waterState;
   private final BlockState lavaState;
   private final BlockState barrierState;

   public BlockState getBarrierState() {
      return this.barrierState;
   }

   public BlockState getLavaState() {
      return this.lavaState;
   }

   public static CarverDebugSettings of(boolean arg0_mc650c15215daa9ed, BlockState arg1_mc650c15215daa9ed) {
      return new CarverDebugSettings(arg0_mc650c15215daa9ed, arg1_mc650c15215daa9ed, DEFAULT.getWaterState(), DEFAULT.getLavaState(), DEFAULT.getBarrierState());
   }

   public static CarverDebugSettings of(
      BlockState arg0_m8e4b0e9f01232e28, BlockState arg1_m8e4b0e9f01232e28, BlockState arg2_m8e4b0e9f01232e28, BlockState arg3_m8e4b0e9f01232e28
   ) {
      return new CarverDebugSettings(false, arg0_m8e4b0e9f01232e28, arg1_m8e4b0e9f01232e28, arg2_m8e4b0e9f01232e28, arg3_m8e4b0e9f01232e28);
   }

   public boolean isDebugMode() {
      return this.debugMode;
   }

   private CarverDebugSettings(
      boolean arg0_m4ae560a835dd1e42,
      BlockState arg1_m4ae560a835dd1e42,
      BlockState arg2_m4ae560a835dd1e42,
      BlockState arg3_m4ae560a835dd1e42,
      BlockState arg4_m4ae560a835dd1e42
   ) {
      this.debugMode = arg0_m4ae560a835dd1e42;
      this.airState = arg1_m4ae560a835dd1e42;
      this.waterState = arg2_m4ae560a835dd1e42;
      this.lavaState = arg3_m4ae560a835dd1e42;
      this.barrierState = arg4_m4ae560a835dd1e42;
   }

   public BlockState getWaterState() {
      return this.waterState;
   }

   public BlockState getAirState() {
      return this.airState;
   }

   public static CarverDebugSettings of(
      boolean arg0_m2e3b4704e2ffa7a9,
      BlockState arg1_m2e3b4704e2ffa7a9,
      BlockState arg2_m2e3b4704e2ffa7a9,
      BlockState arg3_m2e3b4704e2ffa7a9,
      BlockState arg4_m2e3b4704e2ffa7a9
   ) {
      return new CarverDebugSettings(arg0_m2e3b4704e2ffa7a9, arg1_m2e3b4704e2ffa7a9, arg2_m2e3b4704e2ffa7a9, arg3_m2e3b4704e2ffa7a9, arg4_m2e3b4704e2ffa7a9);
   }
}
