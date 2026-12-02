package net.minecraft.world.level.block;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import java.util.IdentityHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.EquipmentDispenseItemBehavior;
import net.minecraft.core.dispenser.ProjectileDispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class DispenserBlock extends BaseEntityBlock {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final MapCodec<DispenserBlock> CODEC = simpleCodec(DispenserBlock::new);
   public static final EnumProperty<Direction> FACING = DirectionalBlock.FACING;
   public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
   private static final DefaultDispenseItemBehavior DEFAULT_BEHAVIOR = new DefaultDispenseItemBehavior();
   public static final Map<Item, DispenseItemBehavior> DISPENSER_REGISTRY = new IdentityHashMap<>();
   private static final int TRIGGER_DURATION = 4;

   protected DispenserBlock(BlockBehaviour.Properties arg0_m446ede66a0f631dc) {
      super(arg0_m446ede66a0f631dc);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(TRIGGERED, false));
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m0cea75ea5e36d962,
      Level arg1_m0cea75ea5e36d962,
      BlockPos arg2_m0cea75ea5e36d962,
      Player arg3_m0cea75ea5e36d962,
      BlockHitResult arg4_m0cea75ea5e36d962
   ) {
      if (!arg1_m0cea75ea5e36d962.isClientSide
         && arg1_m0cea75ea5e36d962.getBlockEntity(arg2_m0cea75ea5e36d962) instanceof DispenserBlockEntity local6_1_m0cea75ea5e36d962) {
         arg3_m0cea75ea5e36d962.openMenu(local6_1_m0cea75ea5e36d962);
         arg3_m0cea75ea5e36d962.awardStat(local6_1_m0cea75ea5e36d962 instanceof DropperBlockEntity ? Stats.INSPECT_DROPPER : Stats.INSPECT_DISPENSER);
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m9379191a4292bd85,
      Level arg1_m9379191a4292bd85,
      BlockPos arg2_m9379191a4292bd85,
      Block arg3_m9379191a4292bd85,
      @Nullable Orientation arg4_m9379191a4292bd85,
      boolean arg5_m9379191a4292bd85
   ) {
      boolean local7_4_m9379191a4292bd85 = arg1_m9379191a4292bd85.hasNeighborSignal(arg2_m9379191a4292bd85)
         || arg1_m9379191a4292bd85.hasNeighborSignal(arg2_m9379191a4292bd85.above());
      boolean local8_5_m9379191a4292bd85 = arg0_m9379191a4292bd85.getValue(TRIGGERED);
      if (local7_4_m9379191a4292bd85 && !local8_5_m9379191a4292bd85) {
         arg1_m9379191a4292bd85.scheduleTick(arg2_m9379191a4292bd85, this, 4);
         arg1_m9379191a4292bd85.setBlock(arg2_m9379191a4292bd85, arg0_m9379191a4292bd85.setValue(TRIGGERED, true), 2);
      } else if (!local7_4_m9379191a4292bd85 && local8_5_m9379191a4292bd85) {
         arg1_m9379191a4292bd85.setBlock(arg2_m9379191a4292bd85, arg0_m9379191a4292bd85.setValue(TRIGGERED, false), 2);
      }
   }

   public static Position getDispensePosition(BlockSource arg0_med4933d4fdac0bc5) {
      return getDispensePosition(arg0_med4933d4fdac0bc5, 0.7, Vec3.ZERO);
   }

   private static DispenseItemBehavior getDefaultDispenseMethod(ItemStack arg0_m29dccbd58b755773) {
      return arg0_m29dccbd58b755773.has(DataComponents.EQUIPPABLE) ? EquipmentDispenseItemBehavior.INSTANCE : DEFAULT_BEHAVIOR;
   }

   @Override
   protected BlockState mirror(BlockState arg0_meb1ffcdc27966e40, Mirror arg1_meb1ffcdc27966e40) {
      return arg0_meb1ffcdc27966e40.rotate(arg1_meb1ffcdc27966e40.getRotation(arg0_meb1ffcdc27966e40.getValue(FACING)));
   }

   public static void registerBehavior(ItemLike arg0_mdb06909fe1505946, DispenseItemBehavior arg1_mdb06909fe1505946) {
      DISPENSER_REGISTRY.put(arg0_mdb06909fe1505946.asItem(), arg1_mdb06909fe1505946);
   }

   @Override
   protected void tick(
      BlockState arg0_m9707a26fba84d776, ServerLevel arg1_m9707a26fba84d776, BlockPos arg2_m9707a26fba84d776, RandomSource arg3_m9707a26fba84d776
   ) {
      this.dispenseFrom(arg1_m9707a26fba84d776, arg0_m9707a26fba84d776, arg2_m9707a26fba84d776);
   }

   @Override
   public MapCodec<? extends DispenserBlock> codec() {
      return CODEC;
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m11bf6e3742922602, Level arg1_m11bf6e3742922602, BlockPos arg2_m11bf6e3742922602) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(arg1_m11bf6e3742922602.getBlockEntity(arg2_m11bf6e3742922602));
   }

   public static Position getDispensePosition(BlockSource arg0_me3a0716a56d30674, double arg1_me3a0716a56d30674, Vec3 arg2_me3a0716a56d30674) {
      Direction local4_1_me3a0716a56d30674 = arg0_me3a0716a56d30674.state().getValue(FACING);
      return arg0_me3a0716a56d30674.center()
         .add(
            arg1_me3a0716a56d30674 * local4_1_me3a0716a56d30674.getStepX() + arg2_me3a0716a56d30674.x(),
            arg1_me3a0716a56d30674 * local4_1_me3a0716a56d30674.getStepY() + arg2_me3a0716a56d30674.y(),
            arg1_me3a0716a56d30674 * local4_1_me3a0716a56d30674.getStepZ() + arg2_me3a0716a56d30674.z()
         );
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mf95dccec672feeb0) {
      arg0_mf95dccec672feeb0.add(FACING, TRIGGERED);
   }

   protected DispenseItemBehavior getDispenseMethod(Level arg0_m72bd41b0c7b1fac2, ItemStack arg1_m72bd41b0c7b1fac2) {
      if (!arg1_m72bd41b0c7b1fac2.isItemEnabled(arg0_m72bd41b0c7b1fac2.enabledFeatures())) {
         return DEFAULT_BEHAVIOR;
      }

      DispenseItemBehavior local3_2_m72bd41b0c7b1fac2 = DISPENSER_REGISTRY.get(arg1_m72bd41b0c7b1fac2.getItem());
      return local3_2_m72bd41b0c7b1fac2 != null ? local3_2_m72bd41b0c7b1fac2 : getDefaultDispenseMethod(arg1_m72bd41b0c7b1fac2);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_mb7f97c8d9df7a64f, BlockState arg1_mb7f97c8d9df7a64f) {
      return new DispenserBlockEntity(arg0_mb7f97c8d9df7a64f, arg1_mb7f97c8d9df7a64f);
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_mba55e1f64bb8bc0c) {
      return true;
   }

   public static void registerProjectileBehavior(ItemLike arg0_m758e4b625d4c60e4) {
      DISPENSER_REGISTRY.put(arg0_m758e4b625d4c60e4.asItem(), new ProjectileDispenseBehavior(arg0_m758e4b625d4c60e4.asItem()));
   }

   @Override
   protected BlockState rotate(BlockState arg0_mca5ea5750c330345, Rotation arg1_mca5ea5750c330345) {
      return arg0_mca5ea5750c330345.setValue(FACING, arg1_mca5ea5750c330345.rotate(arg0_mca5ea5750c330345.getValue(FACING)));
   }

   protected void dispenseFrom(ServerLevel arg0_m9326c0286a005d5a, BlockState arg1_m9326c0286a005d5a, BlockPos arg2_m9326c0286a005d5a) {
      DispenserBlockEntity local4_1_m9326c0286a005d5a = arg0_m9326c0286a005d5a.getBlockEntity(arg2_m9326c0286a005d5a, BlockEntityType.DISPENSER).orElse(null);
      if (local4_1_m9326c0286a005d5a == null) {
         LOGGER.warn("Ignoring dispensing attempt for Dispenser without matching block entity at {}", arg2_m9326c0286a005d5a);
      } else {
         BlockSource local5_3_m9326c0286a005d5a = new BlockSource(
            arg0_m9326c0286a005d5a, arg2_m9326c0286a005d5a, arg1_m9326c0286a005d5a, local4_1_m9326c0286a005d5a
         );
         int local6_4_m9326c0286a005d5a = local4_1_m9326c0286a005d5a.getRandomSlot(arg0_m9326c0286a005d5a.random);
         if (local6_4_m9326c0286a005d5a < 0) {
            arg0_m9326c0286a005d5a.levelEvent(1001, arg2_m9326c0286a005d5a, 0);
            arg0_m9326c0286a005d5a.gameEvent(GameEvent.BLOCK_ACTIVATE, arg2_m9326c0286a005d5a, GameEvent.Context.of(local4_1_m9326c0286a005d5a.getBlockState()));
         } else {
            ItemStack local7_6_m9326c0286a005d5a = local4_1_m9326c0286a005d5a.getItem(local6_4_m9326c0286a005d5a);
            DispenseItemBehavior local8_7_m9326c0286a005d5a = this.getDispenseMethod(arg0_m9326c0286a005d5a, local7_6_m9326c0286a005d5a);
            if (local8_7_m9326c0286a005d5a != DispenseItemBehavior.NOOP) {
               local4_1_m9326c0286a005d5a.setItem(
                  local6_4_m9326c0286a005d5a, local8_7_m9326c0286a005d5a.dispense(local5_3_m9326c0286a005d5a, local7_6_m9326c0286a005d5a)
               );
            }
         }
      }
   }

   @Override
   protected void onRemove(
      BlockState arg0_m513d792a85091b6e,
      Level arg1_m513d792a85091b6e,
      BlockPos arg2_m513d792a85091b6e,
      BlockState arg3_m513d792a85091b6e,
      boolean arg4_m513d792a85091b6e
   ) {
      Containers.dropContentsOnDestroy(arg0_m513d792a85091b6e, arg3_m513d792a85091b6e, arg1_m513d792a85091b6e, arg2_m513d792a85091b6e);
      super.onRemove(arg0_m513d792a85091b6e, arg1_m513d792a85091b6e, arg2_m513d792a85091b6e, arg3_m513d792a85091b6e, arg4_m513d792a85091b6e);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mda373b8db01077db) {
      return this.defaultBlockState().setValue(FACING, arg0_mda373b8db01077db.getNearestLookingDirection().getOpposite());
   }
}
