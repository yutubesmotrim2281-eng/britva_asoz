package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

public class NoteBlock extends Block {
   public static final MapCodec<NoteBlock> CODEC = simpleCodec(NoteBlock::new);
   public static final EnumProperty<NoteBlockInstrument> INSTRUMENT = BlockStateProperties.NOTEBLOCK_INSTRUMENT;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final IntegerProperty NOTE = BlockStateProperties.NOTE;
   public static final int NOTE_VOLUME = 3;

   private BlockState setInstrument(LevelReader arg0_mc06d0066b91b9b03, BlockPos arg1_mc06d0066b91b9b03, BlockState arg2_mc06d0066b91b9b03) {
      NoteBlockInstrument local4_1_mc06d0066b91b9b03 = arg0_mc06d0066b91b9b03.getBlockState(arg1_mc06d0066b91b9b03.above()).instrument();
      if (local4_1_mc06d0066b91b9b03.worksAboveNoteBlock()) {
         return arg2_mc06d0066b91b9b03.setValue(INSTRUMENT, local4_1_mc06d0066b91b9b03);
      }

      NoteBlockInstrument local5_3_mc06d0066b91b9b03 = arg0_mc06d0066b91b9b03.getBlockState(arg1_mc06d0066b91b9b03.below()).instrument();
      NoteBlockInstrument local6_6_mc06d0066b91b9b03 = local5_3_mc06d0066b91b9b03.worksAboveNoteBlock() ? NoteBlockInstrument.HARP : local5_3_mc06d0066b91b9b03;
      return arg2_mc06d0066b91b9b03.setValue(INSTRUMENT, local6_6_mc06d0066b91b9b03);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m57fc4791ac9176cc) {
      arg0_m57fc4791ac9176cc.add(INSTRUMENT, POWERED, NOTE);
   }

   @Override
   protected boolean triggerEvent(
      BlockState arg0_mcbff9ed7234e9f5b, Level arg1_mcbff9ed7234e9f5b, BlockPos arg2_mcbff9ed7234e9f5b, int arg3_mcbff9ed7234e9f5b, int arg4_mcbff9ed7234e9f5b
   ) {
      NoteBlockInstrument local6_1_mcbff9ed7234e9f5b = arg0_mcbff9ed7234e9f5b.getValue(INSTRUMENT);
      float local7_3_mcbff9ed7234e9f5b;
      if (local6_1_mcbff9ed7234e9f5b.isTunable()) {
         int local8_2_mcbff9ed7234e9f5b = arg0_mcbff9ed7234e9f5b.getValue(NOTE);
         local7_3_mcbff9ed7234e9f5b = getPitchFromNote(local8_2_mcbff9ed7234e9f5b);
         arg1_mcbff9ed7234e9f5b.addParticle(
            ParticleTypes.NOTE,
            arg2_mcbff9ed7234e9f5b.getX() + 0.5,
            arg2_mcbff9ed7234e9f5b.getY() + 1.2,
            arg2_mcbff9ed7234e9f5b.getZ() + 0.5,
            local8_2_mcbff9ed7234e9f5b / 24.0,
            0.0,
            0.0
         );
      } else {
         local7_3_mcbff9ed7234e9f5b = 1.0F;
      }

      Holder<SoundEvent> local8_9_mcbff9ed7234e9f5b;
      if (local6_1_mcbff9ed7234e9f5b.hasCustomSound()) {
         ResourceLocation local9_7_mcbff9ed7234e9f5b = this.getCustomSoundId(arg1_mcbff9ed7234e9f5b, arg2_mcbff9ed7234e9f5b);
         if (local9_7_mcbff9ed7234e9f5b == null) {
            return false;
         }

         local8_9_mcbff9ed7234e9f5b = Holder.direct(SoundEvent.createVariableRangeEvent(local9_7_mcbff9ed7234e9f5b));
      } else {
         local8_9_mcbff9ed7234e9f5b = local6_1_mcbff9ed7234e9f5b.getSoundEvent();
      }

      arg1_mcbff9ed7234e9f5b.playSeededSound(
         null,
         arg2_mcbff9ed7234e9f5b.getX() + 0.5,
         arg2_mcbff9ed7234e9f5b.getY() + 0.5,
         arg2_mcbff9ed7234e9f5b.getZ() + 0.5,
         local8_9_mcbff9ed7234e9f5b,
         SoundSource.RECORDS,
         3.0F,
         local7_3_mcbff9ed7234e9f5b,
         arg1_mcbff9ed7234e9f5b.random.nextLong()
      );
      return true;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m16d4c5034de1a207,
      LevelReader arg1_m16d4c5034de1a207,
      ScheduledTickAccess arg2_m16d4c5034de1a207,
      BlockPos arg3_m16d4c5034de1a207,
      Direction arg4_m16d4c5034de1a207,
      BlockPos arg5_m16d4c5034de1a207,
      BlockState arg6_m16d4c5034de1a207,
      RandomSource arg7_m16d4c5034de1a207
   ) {
      boolean local9_3_m16d4c5034de1a207 = arg4_m16d4c5034de1a207.getAxis() == Direction.Axis.Y;
      return local9_3_m16d4c5034de1a207
         ? this.setInstrument(arg1_m16d4c5034de1a207, arg3_m16d4c5034de1a207, arg0_m16d4c5034de1a207)
         : super.updateShape(
            arg0_m16d4c5034de1a207,
            arg1_m16d4c5034de1a207,
            arg2_m16d4c5034de1a207,
            arg3_m16d4c5034de1a207,
            arg4_m16d4c5034de1a207,
            arg5_m16d4c5034de1a207,
            arg6_m16d4c5034de1a207,
            arg7_m16d4c5034de1a207
         );
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_mb7b772747d7eac8f,
      BlockState arg1_mb7b772747d7eac8f,
      Level arg2_mb7b772747d7eac8f,
      BlockPos arg3_mb7b772747d7eac8f,
      Player arg4_mb7b772747d7eac8f,
      InteractionHand arg5_mb7b772747d7eac8f,
      BlockHitResult arg6_mb7b772747d7eac8f
   ) {
      return arg0_mb7b772747d7eac8f.is(ItemTags.NOTE_BLOCK_TOP_INSTRUMENTS) && arg6_mb7b772747d7eac8f.getDirection() == Direction.UP
         ? InteractionResult.PASS
         : super.useItemOn(
            arg0_mb7b772747d7eac8f,
            arg1_mb7b772747d7eac8f,
            arg2_mb7b772747d7eac8f,
            arg3_mb7b772747d7eac8f,
            arg4_mb7b772747d7eac8f,
            arg5_mb7b772747d7eac8f,
            arg6_mb7b772747d7eac8f
         );
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_md2a5c7ac11a74d67) {
      return this.setInstrument(arg0_md2a5c7ac11a74d67.getLevel(), arg0_md2a5c7ac11a74d67.getClickedPos(), this.defaultBlockState());
   }

   public static float getPitchFromNote(int arg0_m05c223fae78dc3ef) {
      return (float)Math.pow(2.0, (arg0_m05c223fae78dc3ef - 12) / 12.0);
   }

   @Nullable
   private ResourceLocation getCustomSoundId(Level arg0_me34feabda3d354c9, BlockPos arg1_me34feabda3d354c9) {
      return arg0_me34feabda3d354c9.getBlockEntity(arg1_me34feabda3d354c9.above()) instanceof SkullBlockEntity local3_1_me34feabda3d354c9
         ? local3_1_me34feabda3d354c9.getNoteBlockSound()
         : null;
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m2dbf490db0af1a32,
      Level arg1_m2dbf490db0af1a32,
      BlockPos arg2_m2dbf490db0af1a32,
      Block arg3_m2dbf490db0af1a32,
      @Nullable Orientation arg4_m2dbf490db0af1a32,
      boolean arg5_m2dbf490db0af1a32
   ) {
      boolean local7_1_m2dbf490db0af1a32 = arg1_m2dbf490db0af1a32.hasNeighborSignal(arg2_m2dbf490db0af1a32);
      if (local7_1_m2dbf490db0af1a32 != arg0_m2dbf490db0af1a32.getValue(POWERED)) {
         if (local7_1_m2dbf490db0af1a32) {
            this.playNote(null, arg0_m2dbf490db0af1a32, arg1_m2dbf490db0af1a32, arg2_m2dbf490db0af1a32);
         }

         arg1_m2dbf490db0af1a32.setBlock(arg2_m2dbf490db0af1a32, arg0_m2dbf490db0af1a32.setValue(POWERED, local7_1_m2dbf490db0af1a32), 3);
      }
   }

   @Override
   protected void attack(BlockState arg0_m760008a692130efa, Level arg1_m760008a692130efa, BlockPos arg2_m760008a692130efa, Player arg3_m760008a692130efa) {
      if (!arg1_m760008a692130efa.isClientSide) {
         this.playNote(arg3_m760008a692130efa, arg0_m760008a692130efa, arg1_m760008a692130efa, arg2_m760008a692130efa);
         arg3_m760008a692130efa.awardStat(Stats.PLAY_NOTEBLOCK);
      }
   }

   @Override
   public MapCodec<NoteBlock> codec() {
      return CODEC;
   }

   private void playNote(
      @Nullable Entity arg0_mfb7913af8bf8ce2f, BlockState arg1_mfb7913af8bf8ce2f, Level arg2_mfb7913af8bf8ce2f, BlockPos arg3_mfb7913af8bf8ce2f
   ) {
      if (arg1_mfb7913af8bf8ce2f.getValue(INSTRUMENT).worksAboveNoteBlock() || arg2_mfb7913af8bf8ce2f.getBlockState(arg3_mfb7913af8bf8ce2f.above()).isAir()) {
         arg2_mfb7913af8bf8ce2f.blockEvent(arg3_mfb7913af8bf8ce2f, this, 0, 0);
         arg2_mfb7913af8bf8ce2f.gameEvent(arg0_mfb7913af8bf8ce2f, GameEvent.NOTE_BLOCK_PLAY, arg3_mfb7913af8bf8ce2f);
      }
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_mb1afe6c7d52a1530,
      Level arg1_mb1afe6c7d52a1530,
      BlockPos arg2_mb1afe6c7d52a1530,
      Player arg3_mb1afe6c7d52a1530,
      BlockHitResult arg4_mb1afe6c7d52a1530
   ) {
      if (!arg1_mb1afe6c7d52a1530.isClientSide) {
         arg0_mb1afe6c7d52a1530 = arg0_mb1afe6c7d52a1530.cycle(NOTE);
         arg1_mb1afe6c7d52a1530.setBlock(arg2_mb1afe6c7d52a1530, arg0_mb1afe6c7d52a1530, 3);
         this.playNote(arg3_mb1afe6c7d52a1530, arg0_mb1afe6c7d52a1530, arg1_mb1afe6c7d52a1530, arg2_mb1afe6c7d52a1530);
         arg3_mb1afe6c7d52a1530.awardStat(Stats.TUNE_NOTEBLOCK);
      }

      return InteractionResult.SUCCESS;
   }

   public NoteBlock(BlockBehaviour.Properties arg0_m371fac281754eb82) {
      super(arg0_m371fac281754eb82);
      this.registerDefaultState(this.stateDefinition.any().setValue(INSTRUMENT, NoteBlockInstrument.HARP).setValue(NOTE, 0).setValue(POWERED, false));
   }
}
