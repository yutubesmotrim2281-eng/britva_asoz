package net.minecraft.world.level.material;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class FluidState extends StateHolder<Fluid, FluidState> {
   public static final Codec<FluidState> CODEC = codec(BuiltInRegistries.FLUID.byNameCodec(), Fluid::defaultFluidState).stable();
   public static final int AMOUNT_MAX = 9;
   public static final int AMOUNT_FULL = 8;

   public void tick(ServerLevel arg0_m072c006853ec1273, BlockPos arg1_m072c006853ec1273, BlockState arg2_m072c006853ec1273) {
      this.getType().tick(arg0_m072c006853ec1273, arg1_m072c006853ec1273, arg2_m072c006853ec1273, this);
   }

   public FluidState(
      Fluid arg0_m8c96504cb1ec5c6c, Reference2ObjectArrayMap<Property<?>, Comparable<?>> arg1_m8c96504cb1ec5c6c, MapCodec<FluidState> arg2_m8c96504cb1ec5c6c
   ) {
      super(arg0_m8c96504cb1ec5c6c, arg1_m8c96504cb1ec5c6c, arg2_m8c96504cb1ec5c6c);
   }

   public boolean isEmpty() {
      return this.getType().isEmpty();
   }

   public boolean is(HolderSet<Fluid> arg0_meb03fdda86e52337) {
      return arg0_meb03fdda86e52337.contains(this.getType().builtInRegistryHolder());
   }

   public boolean isRandomlyTicking() {
      return this.getType().isRandomlyTicking();
   }

   public float getHeight(BlockGetter arg0_mb959978e0dc140c4, BlockPos arg1_mb959978e0dc140c4) {
      return this.getType().getHeight(this, arg0_mb959978e0dc140c4, arg1_mb959978e0dc140c4);
   }

   public int getAmount() {
      return this.getType().getAmount(this);
   }

   public boolean canBeReplacedWith(
      BlockGetter arg0_m47e593886c506dd1, BlockPos arg1_m47e593886c506dd1, Fluid arg2_m47e593886c506dd1, Direction arg3_m47e593886c506dd1
   ) {
      return this.getType().canBeReplacedWith(this, arg0_m47e593886c506dd1, arg1_m47e593886c506dd1, arg2_m47e593886c506dd1, arg3_m47e593886c506dd1);
   }

   public boolean isSource() {
      return this.getType().isSource(this);
   }

   public Vec3 getFlow(BlockGetter arg0_mfea91d9b14e5bd45, BlockPos arg1_mfea91d9b14e5bd45) {
      return this.getType().getFlow(arg0_mfea91d9b14e5bd45, arg1_mfea91d9b14e5bd45, this);
   }

   public boolean shouldRenderBackwardUpFace(BlockGetter arg0_mdcfa886ad0a40d54, BlockPos arg1_mdcfa886ad0a40d54) {
      for (int local3_1_mdcfa886ad0a40d54 = -1; local3_1_mdcfa886ad0a40d54 <= 1; local3_1_mdcfa886ad0a40d54++) {
         for (int local4_2_mdcfa886ad0a40d54 = -1; local4_2_mdcfa886ad0a40d54 <= 1; local4_2_mdcfa886ad0a40d54++) {
            BlockPos local5_3_mdcfa886ad0a40d54 = arg1_mdcfa886ad0a40d54.offset(local3_1_mdcfa886ad0a40d54, 0, local4_2_mdcfa886ad0a40d54);
            FluidState local6_4_mdcfa886ad0a40d54 = arg0_mdcfa886ad0a40d54.getFluidState(local5_3_mdcfa886ad0a40d54);
            if (!local6_4_mdcfa886ad0a40d54.getType().isSame(this.getType())
               && !arg0_mdcfa886ad0a40d54.getBlockState(local5_3_mdcfa886ad0a40d54).isSolidRender()) {
               return true;
            }
         }
      }

      return false;
   }

   public void randomTick(ServerLevel arg0_m82e4c64265565b8b, BlockPos arg1_m82e4c64265565b8b, RandomSource arg2_m82e4c64265565b8b) {
      this.getType().randomTick(arg0_m82e4c64265565b8b, arg1_m82e4c64265565b8b, this, arg2_m82e4c64265565b8b);
   }

   public float getExplosionResistance() {
      return this.getType().getExplosionResistance();
   }

   public Stream<TagKey<Fluid>> getTags() {
      return this.owner.builtInRegistryHolder().tags();
   }

   public void animateTick(Level arg0_m329ea4e86e904bc0, BlockPos arg1_m329ea4e86e904bc0, RandomSource arg2_m329ea4e86e904bc0) {
      this.getType().animateTick(arg0_m329ea4e86e904bc0, arg1_m329ea4e86e904bc0, this, arg2_m329ea4e86e904bc0);
   }

   public BlockState createLegacyBlock() {
      return this.getType().createLegacyBlock(this);
   }

   public Holder<Fluid> holder() {
      return this.owner.builtInRegistryHolder();
   }

   public Fluid getType() {
      return this.owner;
   }

   @Nullable
   public ParticleOptions getDripParticle() {
      return this.getType().getDripParticle();
   }

   public boolean is(Fluid arg0_m2018c04a9d99cfd4) {
      return this.getType() == arg0_m2018c04a9d99cfd4;
   }

   public boolean isSourceOfType(Fluid arg0_m24b590ac1d34b846) {
      return this.owner == arg0_m24b590ac1d34b846 && this.owner.isSource(this);
   }

   public float getOwnHeight() {
      return this.getType().getOwnHeight(this);
   }

   public boolean is(TagKey<Fluid> arg0_m224f394d8c3b1987) {
      return this.getType().builtInRegistryHolder().is(arg0_m224f394d8c3b1987);
   }

   public VoxelShape getShape(BlockGetter arg0_m03dc694786da386e, BlockPos arg1_m03dc694786da386e) {
      return this.getType().getShape(this, arg0_m03dc694786da386e, arg1_m03dc694786da386e);
   }
}
