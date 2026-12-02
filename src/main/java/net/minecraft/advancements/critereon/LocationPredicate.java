package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.levelgen.structure.Structure;

public record LocationPredicate(
   Optional<LocationPredicate.PositionPredicate> position,
   Optional<HolderSet<Biome>> biomes,
   Optional<HolderSet<Structure>> structures,
   Optional<ResourceKey<Level>> dimension,
   Optional<Boolean> smokey,
   Optional<LightPredicate> light,
   Optional<BlockPredicate> block,
   Optional<FluidPredicate> fluid,
   Optional<Boolean> canSeeSky
) {
   public static final Codec<LocationPredicate> CODEC = RecordCodecBuilder.create(
      arg0_m59bdd0f06e806c1b -> arg0_m59bdd0f06e806c1b.group(
            LocationPredicate.PositionPredicate.CODEC.optionalFieldOf("position").forGetter(LocationPredicate::position),
            RegistryCodecs.homogeneousList(Registries.BIOME).optionalFieldOf("biomes").forGetter(LocationPredicate::biomes),
            RegistryCodecs.homogeneousList(Registries.STRUCTURE).optionalFieldOf("structures").forGetter(LocationPredicate::structures),
            ResourceKey.codec(Registries.DIMENSION).optionalFieldOf("dimension").forGetter(LocationPredicate::dimension),
            Codec.BOOL.optionalFieldOf("smokey").forGetter(LocationPredicate::smokey),
            LightPredicate.CODEC.optionalFieldOf("light").forGetter(LocationPredicate::light),
            BlockPredicate.CODEC.optionalFieldOf("block").forGetter(LocationPredicate::block),
            FluidPredicate.CODEC.optionalFieldOf("fluid").forGetter(LocationPredicate::fluid),
            Codec.BOOL.optionalFieldOf("can_see_sky").forGetter(LocationPredicate::canSeeSky)
         )
         .apply(arg0_m59bdd0f06e806c1b, LocationPredicate::new)
   );

   public boolean matches(ServerLevel arg0_m903d1659a75b558c, double arg1_m903d1659a75b558c, double arg2_m903d1659a75b558c, double arg3_m903d1659a75b558c) {
      if (this.position.isPresent() && !this.position.get().matches(arg1_m903d1659a75b558c, arg2_m903d1659a75b558c, arg3_m903d1659a75b558c)) {
         return false;
      }

      if (this.dimension.isPresent() && this.dimension.get() != arg0_m903d1659a75b558c.dimension()) {
         return false;
      }

      BlockPos local8_3_m903d1659a75b558c = BlockPos.containing(arg1_m903d1659a75b558c, arg2_m903d1659a75b558c, arg3_m903d1659a75b558c);
      boolean local9_4_m903d1659a75b558c = arg0_m903d1659a75b558c.isLoaded(local8_3_m903d1659a75b558c);
      if (!this.biomes.isPresent() || local9_4_m903d1659a75b558c && this.biomes.get().contains(arg0_m903d1659a75b558c.getBiome(local8_3_m903d1659a75b558c))) {
         if (!this.structures.isPresent()
            || local9_4_m903d1659a75b558c
               && arg0_m903d1659a75b558c.structureManager().getStructureWithPieceAt(local8_3_m903d1659a75b558c, this.structures.get()).isValid()) {
            if (!this.smokey.isPresent()
               || local9_4_m903d1659a75b558c && this.smokey.get() == CampfireBlock.isSmokeyPos(arg0_m903d1659a75b558c, local8_3_m903d1659a75b558c)) {
               if (this.light.isPresent() && !this.light.get().matches(arg0_m903d1659a75b558c, local8_3_m903d1659a75b558c)) {
                  return false;
               } else if (this.block.isPresent() && !this.block.get().matches(arg0_m903d1659a75b558c, local8_3_m903d1659a75b558c)) {
                  return false;
               } else {
                  return this.fluid.isPresent() && !this.fluid.get().matches(arg0_m903d1659a75b558c, local8_3_m903d1659a75b558c)
                     ? false
                     : !this.canSeeSky.isPresent() || this.canSeeSky.get() == arg0_m903d1659a75b558c.canSeeSky(local8_3_m903d1659a75b558c);
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static class Builder {
      private MinMaxBounds.Doubles x = MinMaxBounds.Doubles.ANY;
      private MinMaxBounds.Doubles y = MinMaxBounds.Doubles.ANY;
      private MinMaxBounds.Doubles z = MinMaxBounds.Doubles.ANY;
      private Optional<HolderSet<Biome>> biomes = Optional.empty();
      private Optional<HolderSet<Structure>> structures = Optional.empty();
      private Optional<ResourceKey<Level>> dimension = Optional.empty();
      private Optional<Boolean> smokey = Optional.empty();
      private Optional<LightPredicate> light = Optional.empty();
      private Optional<BlockPredicate> block = Optional.empty();
      private Optional<FluidPredicate> fluid = Optional.empty();
      private Optional<Boolean> canSeeSky = Optional.empty();

      public static LocationPredicate.Builder inStructure(Holder<Structure> arg0_mf92cf89563205eea) {
         return location().setStructures(HolderSet.direct(arg0_mf92cf89563205eea));
      }

      public LocationPredicate.Builder setX(MinMaxBounds.Doubles arg0_mf7ff4259d8b21e5c) {
         this.x = arg0_mf7ff4259d8b21e5c;
         return this;
      }

      public LocationPredicate build() {
         Optional<LocationPredicate.PositionPredicate> local1_1_m8038fb2afd00d8eb = LocationPredicate.PositionPredicate.of(this.x, this.y, this.z);
         return new LocationPredicate(
            local1_1_m8038fb2afd00d8eb, this.biomes, this.structures, this.dimension, this.smokey, this.light, this.block, this.fluid, this.canSeeSky
         );
      }

      public LocationPredicate.Builder setZ(MinMaxBounds.Doubles arg0_m4ea7a41b69146342) {
         this.z = arg0_m4ea7a41b69146342;
         return this;
      }

      public LocationPredicate.Builder setBlock(BlockPredicate.Builder arg0_m6ff3ea951bfe3c07) {
         this.block = Optional.of(arg0_m6ff3ea951bfe3c07.build());
         return this;
      }

      public LocationPredicate.Builder setStructures(HolderSet<Structure> arg0_m9d72e2e3a529af82) {
         this.structures = Optional.of(arg0_m9d72e2e3a529af82);
         return this;
      }

      public LocationPredicate.Builder setCanSeeSky(boolean arg0_m2a7f17616df52b89) {
         this.canSeeSky = Optional.of(arg0_m2a7f17616df52b89);
         return this;
      }

      public LocationPredicate.Builder setFluid(FluidPredicate.Builder arg0_m41ff37140dadcfd3) {
         this.fluid = Optional.of(arg0_m41ff37140dadcfd3.build());
         return this;
      }

      public LocationPredicate.Builder setY(MinMaxBounds.Doubles arg0_m25739e3368850fcb) {
         this.y = arg0_m25739e3368850fcb;
         return this;
      }

      public static LocationPredicate.Builder location() {
         return new LocationPredicate.Builder();
      }

      public LocationPredicate.Builder setLight(LightPredicate.Builder arg0_mc46a0a80fc4007cf) {
         this.light = Optional.of(arg0_mc46a0a80fc4007cf.build());
         return this;
      }

      public LocationPredicate.Builder setDimension(ResourceKey<Level> arg0_m4e1056c6db0fa8dc) {
         this.dimension = Optional.of(arg0_m4e1056c6db0fa8dc);
         return this;
      }

      public static LocationPredicate.Builder inDimension(ResourceKey<Level> arg0_m6f8a21401692e6d3) {
         return location().setDimension(arg0_m6f8a21401692e6d3);
      }

      public LocationPredicate.Builder setSmokey(boolean arg0_m446339e44cbef4aa) {
         this.smokey = Optional.of(arg0_m446339e44cbef4aa);
         return this;
      }

      public LocationPredicate.Builder setBiomes(HolderSet<Biome> arg0_mba970048c02686d7) {
         this.biomes = Optional.of(arg0_mba970048c02686d7);
         return this;
      }

      public static LocationPredicate.Builder atYLocation(MinMaxBounds.Doubles arg0_m27419affb08b2306) {
         return location().setY(arg0_m27419affb08b2306);
      }

      public static LocationPredicate.Builder inBiome(Holder<Biome> arg0_mfa067f00a61ec084) {
         return location().setBiomes(HolderSet.direct(arg0_mfa067f00a61ec084));
      }
   }

   record PositionPredicate(MinMaxBounds.Doubles x, MinMaxBounds.Doubles y, MinMaxBounds.Doubles z) {
      public static final Codec<LocationPredicate.PositionPredicate> CODEC = RecordCodecBuilder.create(
         arg0_m4badadc433e57ffd -> arg0_m4badadc433e57ffd.group(
               MinMaxBounds.Doubles.CODEC.optionalFieldOf("x", MinMaxBounds.Doubles.ANY).forGetter(LocationPredicate.PositionPredicate::x),
               MinMaxBounds.Doubles.CODEC.optionalFieldOf("y", MinMaxBounds.Doubles.ANY).forGetter(LocationPredicate.PositionPredicate::y),
               MinMaxBounds.Doubles.CODEC.optionalFieldOf("z", MinMaxBounds.Doubles.ANY).forGetter(LocationPredicate.PositionPredicate::z)
            )
            .apply(arg0_m4badadc433e57ffd, LocationPredicate.PositionPredicate::new)
      );

      public boolean matches(double arg0_m567f10520a14e292, double arg1_m567f10520a14e292, double arg2_m567f10520a14e292) {
         return this.x.matches(arg0_m567f10520a14e292) && this.y.matches(arg1_m567f10520a14e292) && this.z.matches(arg2_m567f10520a14e292);
      }

      static Optional<LocationPredicate.PositionPredicate> of(
         MinMaxBounds.Doubles arg0_mcb982b768616be7d, MinMaxBounds.Doubles arg1_mcb982b768616be7d, MinMaxBounds.Doubles arg2_mcb982b768616be7d
      ) {
         return arg0_mcb982b768616be7d.isAny() && arg1_mcb982b768616be7d.isAny() && arg2_mcb982b768616be7d.isAny()
            ? Optional.empty()
            : Optional.of(new LocationPredicate.PositionPredicate(arg0_mcb982b768616be7d, arg1_mcb982b768616be7d, arg2_mcb982b768616be7d));
      }
   }
}
