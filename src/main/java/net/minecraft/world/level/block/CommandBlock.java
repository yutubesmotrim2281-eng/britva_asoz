package net.minecraft.world.level.block;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import org.slf4j.Logger;

public class CommandBlock extends BaseEntityBlock implements GameMasterBlock {
   public static final MapCodec<CommandBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m17d7c9da032825cc -> arg0_m17d7c9da032825cc.group(
            Codec.BOOL.fieldOf("automatic").forGetter(arg0_mee76ea154c93e949 -> arg0_mee76ea154c93e949.automatic), propertiesCodec()
         )
         .apply(arg0_m17d7c9da032825cc, CommandBlock::new)
   );
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final EnumProperty<Direction> FACING = DirectionalBlock.FACING;
   public static final BooleanProperty CONDITIONAL = BlockStateProperties.CONDITIONAL;
   private final boolean automatic;

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_mdd715603f1244b23, BlockState arg1_mdd715603f1244b23) {
      CommandBlockEntity local3_1_mdd715603f1244b23 = new CommandBlockEntity(arg0_mdd715603f1244b23, arg1_mdd715603f1244b23);
      local3_1_mdd715603f1244b23.setAutomatic(this.automatic);
      return local3_1_mdd715603f1244b23;
   }

   private static void executeChain(ServerLevel arg0_meceed6aa8c9a1332, BlockPos arg1_meceed6aa8c9a1332, Direction arg2_meceed6aa8c9a1332) {
      BlockPos.MutableBlockPos local3_1_meceed6aa8c9a1332 = arg1_meceed6aa8c9a1332.mutable();
      GameRules local4_2_meceed6aa8c9a1332 = arg0_meceed6aa8c9a1332.getGameRules();
      int local5_3_meceed6aa8c9a1332 = local4_2_meceed6aa8c9a1332.getInt(GameRules.RULE_MAX_COMMAND_CHAIN_LENGTH);

      while (local5_3_meceed6aa8c9a1332-- > 0) {
         local3_1_meceed6aa8c9a1332.move(arg2_meceed6aa8c9a1332);
         BlockState local6_4_meceed6aa8c9a1332 = arg0_meceed6aa8c9a1332.getBlockState(local3_1_meceed6aa8c9a1332);
         Block local7_5_meceed6aa8c9a1332 = local6_4_meceed6aa8c9a1332.getBlock();
         if (!local6_4_meceed6aa8c9a1332.is(Blocks.CHAIN_COMMAND_BLOCK)
            || !(arg0_meceed6aa8c9a1332.getBlockEntity(local3_1_meceed6aa8c9a1332) instanceof CommandBlockEntity local8_6_meceed6aa8c9a1332)
            || local8_6_meceed6aa8c9a1332.getMode() != CommandBlockEntity.Mode.SEQUENCE) {
            break;
         }

         if (local8_6_meceed6aa8c9a1332.isPowered() || local8_6_meceed6aa8c9a1332.isAutomatic()) {
            BaseCommandBlock local9_9_meceed6aa8c9a1332 = local8_6_meceed6aa8c9a1332.getCommandBlock();
            if (local8_6_meceed6aa8c9a1332.markConditionMet()) {
               if (!local9_9_meceed6aa8c9a1332.performCommand(arg0_meceed6aa8c9a1332)) {
                  break;
               }

               arg0_meceed6aa8c9a1332.updateNeighbourForOutputSignal(local3_1_meceed6aa8c9a1332, local7_5_meceed6aa8c9a1332);
            } else if (local8_6_meceed6aa8c9a1332.isConditional()) {
               local9_9_meceed6aa8c9a1332.setSuccessCount(0);
            }
         }

         arg2_meceed6aa8c9a1332 = local6_4_meceed6aa8c9a1332.getValue(FACING);
      }

      if (local5_3_meceed6aa8c9a1332 <= 0) {
         int local6_15_meceed6aa8c9a1332 = Math.max(local4_2_meceed6aa8c9a1332.getInt(GameRules.RULE_MAX_COMMAND_CHAIN_LENGTH), 0);
         LOGGER.warn("Command Block chain tried to execute more than {} steps!", local6_15_meceed6aa8c9a1332);
      }
   }

   @Override
   public void setPlacedBy(
      Level arg0_mc7486dea9ef46182,
      BlockPos arg1_mc7486dea9ef46182,
      BlockState arg2_mc7486dea9ef46182,
      LivingEntity arg3_mc7486dea9ef46182,
      ItemStack arg4_mc7486dea9ef46182
   ) {
      if (arg0_mc7486dea9ef46182.getBlockEntity(arg1_mc7486dea9ef46182) instanceof CommandBlockEntity local6_1_mc7486dea9ef46182) {
         BaseCommandBlock local7_2_mc7486dea9ef46182 = local6_1_mc7486dea9ef46182.getCommandBlock();
         if (arg0_mc7486dea9ef46182 instanceof ServerLevel local8_3_mc7486dea9ef46182) {
            if (!arg4_mc7486dea9ef46182.has(DataComponents.BLOCK_ENTITY_DATA)) {
               local7_2_mc7486dea9ef46182.setTrackOutput(local8_3_mc7486dea9ef46182.getGameRules().getBoolean(GameRules.RULE_SENDCOMMANDFEEDBACK));
               local6_1_mc7486dea9ef46182.setAutomatic(this.automatic);
            }

            boolean local9_5_mc7486dea9ef46182 = arg0_mc7486dea9ef46182.hasNeighborSignal(arg1_mc7486dea9ef46182);
            this.setPoweredAndUpdate(arg0_mc7486dea9ef46182, arg1_mc7486dea9ef46182, local6_1_mc7486dea9ef46182, local9_5_mc7486dea9ef46182);
         }
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mfda794d3fe36c29b) {
      return this.defaultBlockState().setValue(FACING, arg0_mfda794d3fe36c29b.getNearestLookingDirection().getOpposite());
   }

   @Override
   protected BlockState rotate(BlockState arg0_m0eeccccd0ae372a4, Rotation arg1_m0eeccccd0ae372a4) {
      return arg0_m0eeccccd0ae372a4.setValue(FACING, arg1_m0eeccccd0ae372a4.rotate(arg0_m0eeccccd0ae372a4.getValue(FACING)));
   }

   @Override
   public MapCodec<CommandBlock> codec() {
      return CODEC;
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m35763e80ebee840f,
      Level arg1_m35763e80ebee840f,
      BlockPos arg2_m35763e80ebee840f,
      Block arg3_m35763e80ebee840f,
      @Nullable Orientation arg4_m35763e80ebee840f,
      boolean arg5_m35763e80ebee840f
   ) {
      if (!arg1_m35763e80ebee840f.isClientSide
         && arg1_m35763e80ebee840f.getBlockEntity(arg2_m35763e80ebee840f) instanceof CommandBlockEntity local7_1_m35763e80ebee840f) {
         this.setPoweredAndUpdate(
            arg1_m35763e80ebee840f, arg2_m35763e80ebee840f, local7_1_m35763e80ebee840f, arg1_m35763e80ebee840f.hasNeighborSignal(arg2_m35763e80ebee840f)
         );
      }
   }

   @Override
   protected void tick(
      BlockState arg0_mded757abd0a013ac, ServerLevel arg1_mded757abd0a013ac, BlockPos arg2_mded757abd0a013ac, RandomSource arg3_mded757abd0a013ac
   ) {
      if (arg1_mded757abd0a013ac.getBlockEntity(arg2_mded757abd0a013ac) instanceof CommandBlockEntity local5_1_mded757abd0a013ac) {
         BaseCommandBlock local6_2_mded757abd0a013ac = local5_1_mded757abd0a013ac.getCommandBlock();
         boolean local7_5_mded757abd0a013ac = !StringUtil.isNullOrEmpty(local6_2_mded757abd0a013ac.getCommand());
         CommandBlockEntity.Mode local8_6_mded757abd0a013ac = local5_1_mded757abd0a013ac.getMode();
         boolean local9_7_mded757abd0a013ac = local5_1_mded757abd0a013ac.wasConditionMet();
         if (local8_6_mded757abd0a013ac == CommandBlockEntity.Mode.AUTO) {
            local5_1_mded757abd0a013ac.markConditionMet();
            if (local9_7_mded757abd0a013ac) {
               this.execute(arg0_mded757abd0a013ac, arg1_mded757abd0a013ac, arg2_mded757abd0a013ac, local6_2_mded757abd0a013ac, local7_5_mded757abd0a013ac);
            } else if (local5_1_mded757abd0a013ac.isConditional()) {
               local6_2_mded757abd0a013ac.setSuccessCount(0);
            }

            if (local5_1_mded757abd0a013ac.isPowered() || local5_1_mded757abd0a013ac.isAutomatic()) {
               arg1_mded757abd0a013ac.scheduleTick(arg2_mded757abd0a013ac, this, 1);
            }
         } else if (local8_6_mded757abd0a013ac == CommandBlockEntity.Mode.REDSTONE) {
            if (local9_7_mded757abd0a013ac) {
               this.execute(arg0_mded757abd0a013ac, arg1_mded757abd0a013ac, arg2_mded757abd0a013ac, local6_2_mded757abd0a013ac, local7_5_mded757abd0a013ac);
            } else if (local5_1_mded757abd0a013ac.isConditional()) {
               local6_2_mded757abd0a013ac.setSuccessCount(0);
            }
         }

         arg1_mded757abd0a013ac.updateNeighbourForOutputSignal(arg2_mded757abd0a013ac, this);
      }
   }

   private void setPoweredAndUpdate(
      Level arg0_mbb25bc40f94b20a3, BlockPos arg1_mbb25bc40f94b20a3, CommandBlockEntity arg2_mbb25bc40f94b20a3, boolean arg3_mbb25bc40f94b20a3
   ) {
      boolean local5_1_mbb25bc40f94b20a3 = arg2_mbb25bc40f94b20a3.isPowered();
      if (arg3_mbb25bc40f94b20a3 != local5_1_mbb25bc40f94b20a3) {
         arg2_mbb25bc40f94b20a3.setPowered(arg3_mbb25bc40f94b20a3);
         if (arg3_mbb25bc40f94b20a3) {
            if (arg2_mbb25bc40f94b20a3.isAutomatic() || arg2_mbb25bc40f94b20a3.getMode() == CommandBlockEntity.Mode.SEQUENCE) {
               return;
            }

            arg2_mbb25bc40f94b20a3.markConditionMet();
            arg0_mbb25bc40f94b20a3.scheduleTick(arg1_mbb25bc40f94b20a3, this, 1);
         }
      }
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m43f23dfa8159f3e2, Level arg1_m43f23dfa8159f3e2, BlockPos arg2_m43f23dfa8159f3e2) {
      BlockEntity local4_1_m43f23dfa8159f3e2 = arg1_m43f23dfa8159f3e2.getBlockEntity(arg2_m43f23dfa8159f3e2);
      return local4_1_m43f23dfa8159f3e2 instanceof CommandBlockEntity
         ? ((CommandBlockEntity)local4_1_m43f23dfa8159f3e2).getCommandBlock().getSuccessCount()
         : 0;
   }

   private void execute(
      BlockState arg0_m633fcd5c09e124ec,
      ServerLevel arg1_m633fcd5c09e124ec,
      BlockPos arg2_m633fcd5c09e124ec,
      BaseCommandBlock arg3_m633fcd5c09e124ec,
      boolean arg4_m633fcd5c09e124ec
   ) {
      if (arg4_m633fcd5c09e124ec) {
         arg3_m633fcd5c09e124ec.performCommand(arg1_m633fcd5c09e124ec);
      } else {
         arg3_m633fcd5c09e124ec.setSuccessCount(0);
      }

      executeChain(arg1_m633fcd5c09e124ec, arg2_m633fcd5c09e124ec, arg0_m633fcd5c09e124ec.getValue(FACING));
   }

   @Override
   protected BlockState mirror(BlockState arg0_m0f4044dbf173df9a, Mirror arg1_m0f4044dbf173df9a) {
      return arg0_m0f4044dbf173df9a.rotate(arg1_m0f4044dbf173df9a.getRotation(arg0_m0f4044dbf173df9a.getValue(FACING)));
   }

   public CommandBlock(boolean arg0_ma353098a858a150b, BlockBehaviour.Properties arg1_ma353098a858a150b) {
      super(arg1_ma353098a858a150b);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CONDITIONAL, false));
      this.automatic = arg0_ma353098a858a150b;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_mdad3e148cb548481,
      Level arg1_mdad3e148cb548481,
      BlockPos arg2_mdad3e148cb548481,
      Player arg3_mdad3e148cb548481,
      BlockHitResult arg4_mdad3e148cb548481
   ) {
      BlockEntity local6_1_mdad3e148cb548481 = arg1_mdad3e148cb548481.getBlockEntity(arg2_mdad3e148cb548481);
      if (local6_1_mdad3e148cb548481 instanceof CommandBlockEntity && arg3_mdad3e148cb548481.canUseGameMasterBlocks()) {
         arg3_mdad3e148cb548481.openCommandBlock((CommandBlockEntity)local6_1_mdad3e148cb548481);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mc503a2075452bf3c) {
      arg0_mc503a2075452bf3c.add(FACING, CONDITIONAL);
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m50f5bcd05e6ff182) {
      return true;
   }
}
