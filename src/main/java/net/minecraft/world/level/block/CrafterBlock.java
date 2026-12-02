package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeCache;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class CrafterBlock extends BaseEntityBlock {
   public static final MapCodec<CrafterBlock> CODEC = simpleCodec(CrafterBlock::new);
   public static final BooleanProperty CRAFTING = BlockStateProperties.CRAFTING;
   public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
   private static final EnumProperty<FrontAndTop> ORIENTATION = BlockStateProperties.ORIENTATION;
   private static final int MAX_CRAFTING_TICKS = 6;
   private static final int CRAFTING_TICK_DELAY = 4;
   private static final RecipeCache RECIPE_CACHE = new RecipeCache(10);
   private static final int CRAFTER_ADVANCEMENT_DIAMETER = 17;

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m2c45e34fadeb1929, Level arg1_m2c45e34fadeb1929, BlockPos arg2_m2c45e34fadeb1929) {
      return arg1_m2c45e34fadeb1929.getBlockEntity(arg2_m2c45e34fadeb1929) instanceof CrafterBlockEntity local4_1_m2c45e34fadeb1929
         ? local4_1_m2c45e34fadeb1929.getRedstoneSignal()
         : 0;
   }

   @Override
   public void setPlacedBy(
      Level arg0_m818673d3d1b65e75,
      BlockPos arg1_m818673d3d1b65e75,
      BlockState arg2_m818673d3d1b65e75,
      LivingEntity arg3_m818673d3d1b65e75,
      ItemStack arg4_m818673d3d1b65e75
   ) {
      if (arg2_m818673d3d1b65e75.getValue(TRIGGERED)) {
         arg0_m818673d3d1b65e75.scheduleTick(arg1_m818673d3d1b65e75, this, 4);
      }
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m3d0b502526f6393c, BlockState arg1_m3d0b502526f6393c) {
      CrafterBlockEntity local3_1_m3d0b502526f6393c = new CrafterBlockEntity(arg0_m3d0b502526f6393c, arg1_m3d0b502526f6393c);
      local3_1_m3d0b502526f6393c.setTriggered(arg1_m3d0b502526f6393c.hasProperty(TRIGGERED) && arg1_m3d0b502526f6393c.getValue(TRIGGERED));
      return local3_1_m3d0b502526f6393c;
   }

   @Override
   protected MapCodec<CrafterBlock> codec() {
      return CODEC;
   }

   @Override
   protected BlockState mirror(BlockState arg0_m352dccc568f962eb, Mirror arg1_m352dccc568f962eb) {
      return arg0_m352dccc568f962eb.setValue(ORIENTATION, arg1_m352dccc568f962eb.rotation().rotate(arg0_m352dccc568f962eb.getValue(ORIENTATION)));
   }

   public static Optional<RecipeHolder<CraftingRecipe>> getPotentialResults(ServerLevel arg0_me374325f64291e14, CraftingInput arg1_me374325f64291e14) {
      return RECIPE_CACHE.get(arg0_me374325f64291e14, arg1_me374325f64291e14);
   }

   protected void dispenseFrom(BlockState arg0_m94e1664373cb2bc8, ServerLevel arg1_m94e1664373cb2bc8, BlockPos arg2_m94e1664373cb2bc8) {
      if (arg1_m94e1664373cb2bc8.getBlockEntity(arg2_m94e1664373cb2bc8) instanceof CrafterBlockEntity local4_1_m94e1664373cb2bc8) {
         CraftingInput local5_2_m94e1664373cb2bc8 = local4_1_m94e1664373cb2bc8.asCraftInput();
         Optional<RecipeHolder<CraftingRecipe>> local6_3_m94e1664373cb2bc8 = getPotentialResults(arg1_m94e1664373cb2bc8, local5_2_m94e1664373cb2bc8);
         if (local6_3_m94e1664373cb2bc8.isEmpty()) {
            arg1_m94e1664373cb2bc8.levelEvent(1050, arg2_m94e1664373cb2bc8, 0);
         } else {
            RecipeHolder<CraftingRecipe> local7_5_m94e1664373cb2bc8 = local6_3_m94e1664373cb2bc8.get();
            ItemStack local8_6_m94e1664373cb2bc8 = local7_5_m94e1664373cb2bc8.value()
               .assemble(local5_2_m94e1664373cb2bc8, arg1_m94e1664373cb2bc8.registryAccess());
            if (local8_6_m94e1664373cb2bc8.isEmpty()) {
               arg1_m94e1664373cb2bc8.levelEvent(1050, arg2_m94e1664373cb2bc8, 0);
            } else {
               local4_1_m94e1664373cb2bc8.setCraftingTicksRemaining(6);
               arg1_m94e1664373cb2bc8.setBlock(arg2_m94e1664373cb2bc8, arg0_m94e1664373cb2bc8.setValue(CRAFTING, true), 2);
               local8_6_m94e1664373cb2bc8.onCraftedBySystem(arg1_m94e1664373cb2bc8);
               this.dispenseItem(
                  arg1_m94e1664373cb2bc8,
                  arg2_m94e1664373cb2bc8,
                  local4_1_m94e1664373cb2bc8,
                  local8_6_m94e1664373cb2bc8,
                  arg0_m94e1664373cb2bc8,
                  local7_5_m94e1664373cb2bc8
               );

               for (ItemStack local10_9_m94e1664373cb2bc8 : local7_5_m94e1664373cb2bc8.value().getRemainingItems(local5_2_m94e1664373cb2bc8)) {
                  if (!local10_9_m94e1664373cb2bc8.isEmpty()) {
                     this.dispenseItem(
                        arg1_m94e1664373cb2bc8,
                        arg2_m94e1664373cb2bc8,
                        local4_1_m94e1664373cb2bc8,
                        local10_9_m94e1664373cb2bc8,
                        arg0_m94e1664373cb2bc8,
                        local7_5_m94e1664373cb2bc8
                     );
                  }
               }

               local4_1_m94e1664373cb2bc8.getItems().forEach(arg0_mc4ab48641b30ad66 -> {
                  if (!arg0_mc4ab48641b30ad66.isEmpty()) {
                     arg0_mc4ab48641b30ad66.shrink(1);
                  }
               });
               local4_1_m94e1664373cb2bc8.setChanged();
            }
         }
      }
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m860e3c7aca11a299,
      Level arg1_m860e3c7aca11a299,
      BlockPos arg2_m860e3c7aca11a299,
      Block arg3_m860e3c7aca11a299,
      @Nullable Orientation arg4_m860e3c7aca11a299,
      boolean arg5_m860e3c7aca11a299
   ) {
      boolean local7_1_m860e3c7aca11a299 = arg1_m860e3c7aca11a299.hasNeighborSignal(arg2_m860e3c7aca11a299);
      boolean local8_2_m860e3c7aca11a299 = arg0_m860e3c7aca11a299.getValue(TRIGGERED);
      BlockEntity local9_3_m860e3c7aca11a299 = arg1_m860e3c7aca11a299.getBlockEntity(arg2_m860e3c7aca11a299);
      if (local7_1_m860e3c7aca11a299 && !local8_2_m860e3c7aca11a299) {
         arg1_m860e3c7aca11a299.scheduleTick(arg2_m860e3c7aca11a299, this, 4);
         arg1_m860e3c7aca11a299.setBlock(arg2_m860e3c7aca11a299, arg0_m860e3c7aca11a299.setValue(TRIGGERED, true), 2);
         this.setBlockEntityTriggered(local9_3_m860e3c7aca11a299, true);
      } else if (!local7_1_m860e3c7aca11a299 && local8_2_m860e3c7aca11a299) {
         arg1_m860e3c7aca11a299.setBlock(arg2_m860e3c7aca11a299, arg0_m860e3c7aca11a299.setValue(TRIGGERED, false).setValue(CRAFTING, false), 2);
         this.setBlockEntityTriggered(local9_3_m860e3c7aca11a299, false);
      }
   }

   @Override
   protected BlockState rotate(BlockState arg0_mea309b725b01f1ac, Rotation arg1_mea309b725b01f1ac) {
      return arg0_mea309b725b01f1ac.setValue(ORIENTATION, arg1_mea309b725b01f1ac.rotation().rotate(arg0_mea309b725b01f1ac.getValue(ORIENTATION)));
   }

   public CrafterBlock(BlockBehaviour.Properties arg0_m5e315b0d42b9ef64) {
      super(arg0_m5e315b0d42b9ef64);
      this.registerDefaultState(this.stateDefinition.any().setValue(ORIENTATION, FrontAndTop.NORTH_UP).setValue(TRIGGERED, false).setValue(CRAFTING, false));
   }

   private void dispenseItem(
      ServerLevel arg0_m2f35b04b8b35249c,
      BlockPos arg1_m2f35b04b8b35249c,
      CrafterBlockEntity arg2_m2f35b04b8b35249c,
      ItemStack arg3_m2f35b04b8b35249c,
      BlockState arg4_m2f35b04b8b35249c,
      RecipeHolder<?> arg5_m2f35b04b8b35249c
   ) {
      Direction local7_1_m2f35b04b8b35249c = arg4_m2f35b04b8b35249c.getValue(ORIENTATION).front();
      Container local8_2_m2f35b04b8b35249c = HopperBlockEntity.getContainerAt(
         arg0_m2f35b04b8b35249c, arg1_m2f35b04b8b35249c.relative(local7_1_m2f35b04b8b35249c)
      );
      ItemStack local9_3_m2f35b04b8b35249c = arg3_m2f35b04b8b35249c.copy();
      if (local8_2_m2f35b04b8b35249c != null
         && (
            local8_2_m2f35b04b8b35249c instanceof CrafterBlockEntity
               || arg3_m2f35b04b8b35249c.getCount() > local8_2_m2f35b04b8b35249c.getMaxStackSize(arg3_m2f35b04b8b35249c)
         )) {
         while (!local9_3_m2f35b04b8b35249c.isEmpty()) {
            ItemStack local10_5_m2f35b04b8b35249c = local9_3_m2f35b04b8b35249c.copyWithCount(1);
            ItemStack local11_6_m2f35b04b8b35249c = HopperBlockEntity.addItem(
               arg2_m2f35b04b8b35249c, local8_2_m2f35b04b8b35249c, local10_5_m2f35b04b8b35249c, local7_1_m2f35b04b8b35249c.getOpposite()
            );
            if (!local11_6_m2f35b04b8b35249c.isEmpty()) {
               break;
            }

            local9_3_m2f35b04b8b35249c.shrink(1);
         }
      } else if (local8_2_m2f35b04b8b35249c != null) {
         while (!local9_3_m2f35b04b8b35249c.isEmpty()) {
            int local10_11_m2f35b04b8b35249c = local9_3_m2f35b04b8b35249c.getCount();
            local9_3_m2f35b04b8b35249c = HopperBlockEntity.addItem(
               arg2_m2f35b04b8b35249c, local8_2_m2f35b04b8b35249c, local9_3_m2f35b04b8b35249c, local7_1_m2f35b04b8b35249c.getOpposite()
            );
            if (local10_11_m2f35b04b8b35249c == local9_3_m2f35b04b8b35249c.getCount()) {
               break;
            }
         }
      }

      if (!local9_3_m2f35b04b8b35249c.isEmpty()) {
         Vec3 local10_14_m2f35b04b8b35249c = Vec3.atCenterOf(arg1_m2f35b04b8b35249c);
         Vec3 local11_15_m2f35b04b8b35249c = local10_14_m2f35b04b8b35249c.relative(local7_1_m2f35b04b8b35249c, 0.7);
         DefaultDispenseItemBehavior.spawnItem(arg0_m2f35b04b8b35249c, local9_3_m2f35b04b8b35249c, 6, local7_1_m2f35b04b8b35249c, local11_15_m2f35b04b8b35249c);

         for (ServerPlayer local13_17_m2f35b04b8b35249c : arg0_m2f35b04b8b35249c.getEntitiesOfClass(
            ServerPlayer.class, AABB.ofSize(local10_14_m2f35b04b8b35249c, 17.0, 17.0, 17.0)
         )) {
            CriteriaTriggers.CRAFTER_RECIPE_CRAFTED.trigger(local13_17_m2f35b04b8b35249c, arg5_m2f35b04b8b35249c.id(), arg2_m2f35b04b8b35249c.getItems());
         }

         arg0_m2f35b04b8b35249c.levelEvent(1049, arg1_m2f35b04b8b35249c, 0);
         arg0_m2f35b04b8b35249c.levelEvent(2010, arg1_m2f35b04b8b35249c, local7_1_m2f35b04b8b35249c.get3DDataValue());
      }
   }

   private void setBlockEntityTriggered(@Nullable BlockEntity arg0_mbdbc03cd35eecb7b, boolean arg1_mbdbc03cd35eecb7b) {
      if (arg0_mbdbc03cd35eecb7b instanceof CrafterBlockEntity local3_1_mbdbc03cd35eecb7b) {
         local3_1_mbdbc03cd35eecb7b.setTriggered(arg1_mbdbc03cd35eecb7b);
      }
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_mc81f8dba1c05980c) {
      return true;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m9a02ee92c6bd58a9,
      Level arg1_m9a02ee92c6bd58a9,
      BlockPos arg2_m9a02ee92c6bd58a9,
      Player arg3_m9a02ee92c6bd58a9,
      BlockHitResult arg4_m9a02ee92c6bd58a9
   ) {
      if (!arg1_m9a02ee92c6bd58a9.isClientSide
         && arg1_m9a02ee92c6bd58a9.getBlockEntity(arg2_m9a02ee92c6bd58a9) instanceof CrafterBlockEntity local6_1_m9a02ee92c6bd58a9) {
         arg3_m9a02ee92c6bd58a9.openMenu(local6_1_m9a02ee92c6bd58a9);
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_ma0bfe4d67765ab31) {
      Direction local2_1_ma0bfe4d67765ab31 = arg0_ma0bfe4d67765ab31.getNearestLookingDirection().getOpposite();

      Direction local3_7_ma0bfe4d67765ab31 = switch (local2_1_ma0bfe4d67765ab31) {
         case DOWN -> arg0_ma0bfe4d67765ab31.getHorizontalDirection().getOpposite();
         case UP -> arg0_ma0bfe4d67765ab31.getHorizontalDirection();
         case NORTH, SOUTH, WEST, EAST -> Direction.UP;
      };
      return this.defaultBlockState()
         .setValue(ORIENTATION, FrontAndTop.fromFrontAndTop(local2_1_ma0bfe4d67765ab31, local3_7_ma0bfe4d67765ab31))
         .setValue(TRIGGERED, arg0_ma0bfe4d67765ab31.getLevel().hasNeighborSignal(arg0_ma0bfe4d67765ab31.getClickedPos()));
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_mb49ec330c8bdc18d, BlockState arg1_mb49ec330c8bdc18d, BlockEntityType<T> arg2_mb49ec330c8bdc18d
   ) {
      return arg0_mb49ec330c8bdc18d.isClientSide ? null : createTickerHelper(arg2_mb49ec330c8bdc18d, BlockEntityType.CRAFTER, CrafterBlockEntity::serverTick);
   }

   @Override
   protected void onRemove(
      BlockState arg0_m98e2a8f69cf6839f,
      Level arg1_m98e2a8f69cf6839f,
      BlockPos arg2_m98e2a8f69cf6839f,
      BlockState arg3_m98e2a8f69cf6839f,
      boolean arg4_m98e2a8f69cf6839f
   ) {
      Containers.dropContentsOnDestroy(arg0_m98e2a8f69cf6839f, arg3_m98e2a8f69cf6839f, arg1_m98e2a8f69cf6839f, arg2_m98e2a8f69cf6839f);
      super.onRemove(arg0_m98e2a8f69cf6839f, arg1_m98e2a8f69cf6839f, arg2_m98e2a8f69cf6839f, arg3_m98e2a8f69cf6839f, arg4_m98e2a8f69cf6839f);
   }

   @Override
   protected void tick(
      BlockState arg0_m989b5e8c99be8cc1, ServerLevel arg1_m989b5e8c99be8cc1, BlockPos arg2_m989b5e8c99be8cc1, RandomSource arg3_m989b5e8c99be8cc1
   ) {
      this.dispenseFrom(arg0_m989b5e8c99be8cc1, arg1_m989b5e8c99be8cc1, arg2_m989b5e8c99be8cc1);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m94d4e045560c7f68) {
      arg0_m94d4e045560c7f68.add(ORIENTATION, TRIGGERED, CRAFTING);
   }
}
