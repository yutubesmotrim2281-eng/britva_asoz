package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public class BrushableBlock extends BaseEntityBlock implements Fallable {
   public static final MapCodec<BrushableBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m692a2b1075dea580 -> arg0_m692a2b1075dea580.group(
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("turns_into").forGetter(BrushableBlock::getTurnsInto),
            BuiltInRegistries.SOUND_EVENT.byNameCodec().fieldOf("brush_sound").forGetter(BrushableBlock::getBrushSound),
            BuiltInRegistries.SOUND_EVENT.byNameCodec().fieldOf("brush_completed_sound").forGetter(BrushableBlock::getBrushCompletedSound),
            propertiesCodec()
         )
         .apply(arg0_m692a2b1075dea580, BrushableBlock::new)
   );
   private static final IntegerProperty DUSTED = BlockStateProperties.DUSTED;
   public static final int TICK_DELAY = 2;
   private final Block turnsInto;
   private final SoundEvent brushSound;
   private final SoundEvent brushCompletedSound;

   public SoundEvent getBrushCompletedSound() {
      return this.brushCompletedSound;
   }

   @Override
   public BlockState updateShape(
      BlockState arg0_mda278fe11770684b,
      LevelReader arg1_mda278fe11770684b,
      ScheduledTickAccess arg2_mda278fe11770684b,
      BlockPos arg3_mda278fe11770684b,
      Direction arg4_mda278fe11770684b,
      BlockPos arg5_mda278fe11770684b,
      BlockState arg6_mda278fe11770684b,
      RandomSource arg7_mda278fe11770684b
   ) {
      arg2_mda278fe11770684b.scheduleTick(arg3_mda278fe11770684b, this, 2);
      return super.updateShape(
         arg0_mda278fe11770684b,
         arg1_mda278fe11770684b,
         arg2_mda278fe11770684b,
         arg3_mda278fe11770684b,
         arg4_mda278fe11770684b,
         arg5_mda278fe11770684b,
         arg6_mda278fe11770684b,
         arg7_mda278fe11770684b
      );
   }

   public Block getTurnsInto() {
      return this.turnsInto;
   }

   public SoundEvent getBrushSound() {
      return this.brushSound;
   }

   @Override
   public void tick(BlockState arg0_m15d5ef2f8de4a5eb, ServerLevel arg1_m15d5ef2f8de4a5eb, BlockPos arg2_m15d5ef2f8de4a5eb, RandomSource arg3_m15d5ef2f8de4a5eb) {
      if (arg1_m15d5ef2f8de4a5eb.getBlockEntity(arg2_m15d5ef2f8de4a5eb) instanceof BrushableBlockEntity local5_1_m15d5ef2f8de4a5eb) {
         local5_1_m15d5ef2f8de4a5eb.checkReset(arg1_m15d5ef2f8de4a5eb);
      }

      if (FallingBlock.isFree(arg1_m15d5ef2f8de4a5eb.getBlockState(arg2_m15d5ef2f8de4a5eb.below()))
         && arg2_m15d5ef2f8de4a5eb.getY() >= arg1_m15d5ef2f8de4a5eb.getMinY()) {
         FallingBlockEntity local5_3_m15d5ef2f8de4a5eb = FallingBlockEntity.fall(arg1_m15d5ef2f8de4a5eb, arg2_m15d5ef2f8de4a5eb, arg0_m15d5ef2f8de4a5eb);
         local5_3_m15d5ef2f8de4a5eb.disableDrop();
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m16202a7a90a501a2) {
      arg0_m16202a7a90a501a2.add(DUSTED);
   }

   @Override
   public void animateTick(
      BlockState arg0_m1fb3f12d59ff6604, Level arg1_m1fb3f12d59ff6604, BlockPos arg2_m1fb3f12d59ff6604, RandomSource arg3_m1fb3f12d59ff6604
   ) {
      if (arg3_m1fb3f12d59ff6604.nextInt(16) == 0) {
         BlockPos local5_1_m1fb3f12d59ff6604 = arg2_m1fb3f12d59ff6604.below();
         if (FallingBlock.isFree(arg1_m1fb3f12d59ff6604.getBlockState(local5_1_m1fb3f12d59ff6604))) {
            double local6_2_m1fb3f12d59ff6604 = arg2_m1fb3f12d59ff6604.getX() + arg3_m1fb3f12d59ff6604.nextDouble();
            double local8_3_m1fb3f12d59ff6604 = arg2_m1fb3f12d59ff6604.getY() - 0.05;
            double local10_4_m1fb3f12d59ff6604 = arg2_m1fb3f12d59ff6604.getZ() + arg3_m1fb3f12d59ff6604.nextDouble();
            arg1_m1fb3f12d59ff6604.addParticle(
               new BlockParticleOption(ParticleTypes.FALLING_DUST, arg0_m1fb3f12d59ff6604),
               local6_2_m1fb3f12d59ff6604,
               local8_3_m1fb3f12d59ff6604,
               local10_4_m1fb3f12d59ff6604,
               0.0,
               0.0,
               0.0
            );
         }
      }
   }

   @Override
   public MapCodec<BrushableBlock> codec() {
      return CODEC;
   }

   @Override
   public void onBrokenAfterFall(Level arg0_mbccdc9a67c8afeba, BlockPos arg1_mbccdc9a67c8afeba, FallingBlockEntity arg2_mbccdc9a67c8afeba) {
      Vec3 local4_1_mbccdc9a67c8afeba = arg2_mbccdc9a67c8afeba.getBoundingBox().getCenter();
      arg0_mbccdc9a67c8afeba.levelEvent(2001, BlockPos.containing(local4_1_mbccdc9a67c8afeba), Block.getId(arg2_mbccdc9a67c8afeba.getBlockState()));
      arg0_mbccdc9a67c8afeba.gameEvent(arg2_mbccdc9a67c8afeba, GameEvent.BLOCK_DESTROY, local4_1_mbccdc9a67c8afeba);
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_me52507f9db69f2a1, BlockState arg1_me52507f9db69f2a1) {
      return new BrushableBlockEntity(arg0_me52507f9db69f2a1, arg1_me52507f9db69f2a1);
   }

   public BrushableBlock(
      Block arg0_m687f7672d4428e09, SoundEvent arg1_m687f7672d4428e09, SoundEvent arg2_m687f7672d4428e09, BlockBehaviour.Properties arg3_m687f7672d4428e09
   ) {
      super(arg3_m687f7672d4428e09);
      this.turnsInto = arg0_m687f7672d4428e09;
      this.brushSound = arg1_m687f7672d4428e09;
      this.brushCompletedSound = arg2_m687f7672d4428e09;
      this.registerDefaultState(this.stateDefinition.any().setValue(DUSTED, 0));
   }

   @Override
   public void onPlace(
      BlockState arg0_m3142ee42cfce9ca8,
      Level arg1_m3142ee42cfce9ca8,
      BlockPos arg2_m3142ee42cfce9ca8,
      BlockState arg3_m3142ee42cfce9ca8,
      boolean arg4_m3142ee42cfce9ca8
   ) {
      arg1_m3142ee42cfce9ca8.scheduleTick(arg2_m3142ee42cfce9ca8, this, 2);
   }
}
