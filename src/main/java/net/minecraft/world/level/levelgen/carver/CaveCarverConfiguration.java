package net.minecraft.world.level.levelgen.carver;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

public class CaveCarverConfiguration extends CarverConfiguration {
   public static final Codec<CaveCarverConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_mbba834243fa6d3df -> arg0_mbba834243fa6d3df.group(
            CarverConfiguration.CODEC.forGetter(arg0_m8634ce1dacf90746 -> arg0_m8634ce1dacf90746),
            FloatProvider.CODEC.fieldOf("horizontal_radius_multiplier").forGetter(arg0_me80b52e4200c8adb -> arg0_me80b52e4200c8adb.horizontalRadiusMultiplier),
            FloatProvider.CODEC.fieldOf("vertical_radius_multiplier").forGetter(arg0_m277010936317a3d7 -> arg0_m277010936317a3d7.verticalRadiusMultiplier),
            FloatProvider.codec(-1.0F, 1.0F).fieldOf("floor_level").forGetter(arg0_m631631207315a0a7 -> arg0_m631631207315a0a7.floorLevel)
         )
         .apply(arg0_mbba834243fa6d3df, CaveCarverConfiguration::new)
   );
   public final FloatProvider horizontalRadiusMultiplier;
   public final FloatProvider verticalRadiusMultiplier;
   final FloatProvider floorLevel;

   public CaveCarverConfiguration(
      float arg0_mdce8526f53ecb987,
      HeightProvider arg1_mdce8526f53ecb987,
      FloatProvider arg2_mdce8526f53ecb987,
      VerticalAnchor arg3_mdce8526f53ecb987,
      HolderSet<Block> arg4_mdce8526f53ecb987,
      FloatProvider arg5_mdce8526f53ecb987,
      FloatProvider arg6_mdce8526f53ecb987,
      FloatProvider arg7_mdce8526f53ecb987
   ) {
      this(
         arg0_mdce8526f53ecb987,
         arg1_mdce8526f53ecb987,
         arg2_mdce8526f53ecb987,
         arg3_mdce8526f53ecb987,
         CarverDebugSettings.DEFAULT,
         arg4_mdce8526f53ecb987,
         arg5_mdce8526f53ecb987,
         arg6_mdce8526f53ecb987,
         arg7_mdce8526f53ecb987
      );
   }

   public CaveCarverConfiguration(
      CarverConfiguration arg0_mb609db16f1748575,
      FloatProvider arg1_mb609db16f1748575,
      FloatProvider arg2_mb609db16f1748575,
      FloatProvider arg3_mb609db16f1748575
   ) {
      this(
         arg0_mb609db16f1748575.probability,
         arg0_mb609db16f1748575.y,
         arg0_mb609db16f1748575.yScale,
         arg0_mb609db16f1748575.lavaLevel,
         arg0_mb609db16f1748575.debugSettings,
         arg0_mb609db16f1748575.replaceable,
         arg1_mb609db16f1748575,
         arg2_mb609db16f1748575,
         arg3_mb609db16f1748575
      );
   }

   public CaveCarverConfiguration(
      float arg0_maed4bc934456e5e2,
      HeightProvider arg1_maed4bc934456e5e2,
      FloatProvider arg2_maed4bc934456e5e2,
      VerticalAnchor arg3_maed4bc934456e5e2,
      CarverDebugSettings arg4_maed4bc934456e5e2,
      HolderSet<Block> arg5_maed4bc934456e5e2,
      FloatProvider arg6_maed4bc934456e5e2,
      FloatProvider arg7_maed4bc934456e5e2,
      FloatProvider arg8_maed4bc934456e5e2
   ) {
      super(arg0_maed4bc934456e5e2, arg1_maed4bc934456e5e2, arg2_maed4bc934456e5e2, arg3_maed4bc934456e5e2, arg4_maed4bc934456e5e2, arg5_maed4bc934456e5e2);
      this.horizontalRadiusMultiplier = arg6_maed4bc934456e5e2;
      this.verticalRadiusMultiplier = arg7_maed4bc934456e5e2;
      this.floorLevel = arg8_maed4bc934456e5e2;
   }
}
