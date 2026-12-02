package net.minecraft.world.level.block;

import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ShulkerBoxBlock extends BaseEntityBlock {
   public static final MapCodec<ShulkerBoxBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m306193bdddbcbbbe -> arg0_m306193bdddbcbbbe.group(
            DyeColor.CODEC.optionalFieldOf("color").forGetter(arg0_m752a927029da94a8 -> Optional.ofNullable(arg0_m752a927029da94a8.color)), propertiesCodec()
         )
         .apply(
            arg0_m306193bdddbcbbbe,
            (arg0_mba890b4d8e2e442d, arg1_mba890b4d8e2e442d) -> new ShulkerBoxBlock(arg0_mba890b4d8e2e442d.orElse(null), arg1_mba890b4d8e2e442d)
         )
   );
   private static final Component UNKNOWN_CONTENTS = Component.translatable("container.shulkerBox.unknownContents");
   private static final float OPEN_AABB_SIZE = 1.0F;
   private static final VoxelShape UP_OPEN_AABB = Block.box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape DOWN_OPEN_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
   private static final VoxelShape WES_OPEN_AABB = Block.box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0);
   private static final VoxelShape EAST_OPEN_AABB = Block.box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape NORTH_OPEN_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);
   private static final VoxelShape SOUTH_OPEN_AABB = Block.box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);
   private static final Map<Direction, VoxelShape> OPEN_SHAPE_BY_DIRECTION = Util.make(Maps.newEnumMap(Direction.class), arg0_mee7fd7278a06c914 -> {
      arg0_mee7fd7278a06c914.put(Direction.NORTH, NORTH_OPEN_AABB);
      arg0_mee7fd7278a06c914.put(Direction.EAST, EAST_OPEN_AABB);
      arg0_mee7fd7278a06c914.put(Direction.SOUTH, SOUTH_OPEN_AABB);
      arg0_mee7fd7278a06c914.put(Direction.WEST, WES_OPEN_AABB);
      arg0_mee7fd7278a06c914.put(Direction.UP, UP_OPEN_AABB);
      arg0_mee7fd7278a06c914.put(Direction.DOWN, DOWN_OPEN_AABB);
   });
   public static final EnumProperty<Direction> FACING = DirectionalBlock.FACING;
   public static final ResourceLocation CONTENTS = ResourceLocation.withDefaultNamespace("contents");
   @Nullable
   private final DyeColor color;

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_md220f9ad1cc3e21b) {
      return true;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m16228541409a9341,
      Level arg1_m16228541409a9341,
      BlockPos arg2_m16228541409a9341,
      Player arg3_m16228541409a9341,
      BlockHitResult arg4_m16228541409a9341
   ) {
      if (arg1_m16228541409a9341 instanceof ServerLevel local6_1_m16228541409a9341
         && arg1_m16228541409a9341.getBlockEntity(arg2_m16228541409a9341) instanceof ShulkerBoxBlockEntity local7_2_m16228541409a9341
         && canOpen(arg0_m16228541409a9341, arg1_m16228541409a9341, arg2_m16228541409a9341, local7_2_m16228541409a9341)) {
         arg3_m16228541409a9341.openMenu(local7_2_m16228541409a9341);
         arg3_m16228541409a9341.awardStat(Stats.OPEN_SHULKER_BOX);
         PiglinAi.angerNearbyPiglins(local6_1_m16228541409a9341, arg3_m16228541409a9341, true);
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   public void appendHoverText(
      ItemStack arg0_m6428d098ab0cf201, Item.TooltipContext arg1_m6428d098ab0cf201, List<Component> arg2_m6428d098ab0cf201, TooltipFlag arg3_m6428d098ab0cf201
   ) {
      super.appendHoverText(arg0_m6428d098ab0cf201, arg1_m6428d098ab0cf201, arg2_m6428d098ab0cf201, arg3_m6428d098ab0cf201);
      if (arg0_m6428d098ab0cf201.has(DataComponents.CONTAINER_LOOT)) {
         arg2_m6428d098ab0cf201.add(UNKNOWN_CONTENTS);
      }

      int local5_2_m6428d098ab0cf201 = 0;
      int local6_3_m6428d098ab0cf201 = 0;

      for (ItemStack local8_5_m6428d098ab0cf201 : arg0_m6428d098ab0cf201.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems()) {
         local6_3_m6428d098ab0cf201++;
         if (local5_2_m6428d098ab0cf201 <= 4) {
            local5_2_m6428d098ab0cf201++;
            arg2_m6428d098ab0cf201.add(
               Component.translatable("container.shulkerBox.itemCount", local8_5_m6428d098ab0cf201.getHoverName(), local8_5_m6428d098ab0cf201.getCount())
            );
         }
      }

      if (local6_3_m6428d098ab0cf201 - local5_2_m6428d098ab0cf201 > 0) {
         arg2_m6428d098ab0cf201.add(
            Component.translatable("container.shulkerBox.more", local6_3_m6428d098ab0cf201 - local5_2_m6428d098ab0cf201).withStyle(ChatFormatting.ITALIC)
         );
      }
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m9a1e020b20ae6d56, Level arg1_m9a1e020b20ae6d56, BlockPos arg2_m9a1e020b20ae6d56) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(arg1_m9a1e020b20ae6d56.getBlockEntity(arg2_m9a1e020b20ae6d56));
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_mfbe1a5b9ac6bd607, BlockState arg1_mfbe1a5b9ac6bd607) {
      return new ShulkerBoxBlockEntity(this.color, arg0_mfbe1a5b9ac6bd607, arg1_mfbe1a5b9ac6bd607);
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m26e531da732e2534, BlockState arg1_m26e531da732e2534, BlockEntityType<T> arg2_m26e531da732e2534
   ) {
      return createTickerHelper(arg2_m26e531da732e2534, BlockEntityType.SHULKER_BOX, ShulkerBoxBlockEntity::tick);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mbbe47ad8a0b2f929, BlockGetter arg1_mbbe47ad8a0b2f929, BlockPos arg2_mbbe47ad8a0b2f929, CollisionContext arg3_mbbe47ad8a0b2f929
   ) {
      return arg1_mbbe47ad8a0b2f929.getBlockEntity(arg2_mbbe47ad8a0b2f929) instanceof ShulkerBoxBlockEntity local5_1_mbbe47ad8a0b2f929
         ? Shapes.create(local5_1_mbbe47ad8a0b2f929.getBoundingBox(arg0_mbbe47ad8a0b2f929))
         : Shapes.block();
   }

   public ShulkerBoxBlock(@Nullable DyeColor arg0_m70daf05b00c6a4ec, BlockBehaviour.Properties arg1_m70daf05b00c6a4ec) {
      super(arg1_m70daf05b00c6a4ec);
      this.color = arg0_m70daf05b00c6a4ec;
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
   }

   @Override
   protected VoxelShape getBlockSupportShape(BlockState arg0_m354fb4636f055de0, BlockGetter arg1_m354fb4636f055de0, BlockPos arg2_m354fb4636f055de0) {
      return arg1_m354fb4636f055de0.getBlockEntity(arg2_m354fb4636f055de0) instanceof ShulkerBoxBlockEntity local4_1_m354fb4636f055de0
            && !local4_1_m354fb4636f055de0.isClosed()
         ? OPEN_SHAPE_BY_DIRECTION.get(arg0_m354fb4636f055de0.getValue(FACING).getOpposite())
         : Shapes.block();
   }

   public static ItemStack getColoredItemStack(@Nullable DyeColor arg0_mc3f0ee9e1c89ca17) {
      return new ItemStack(getBlockByColor(arg0_mc3f0ee9e1c89ca17));
   }

   public static Block getBlockByColor(@Nullable DyeColor arg0_m74d50867206910b6) {
      if (arg0_m74d50867206910b6 == null) {
         return Blocks.SHULKER_BOX;
      }

      return switch (arg0_m74d50867206910b6) {
         case WHITE -> Blocks.WHITE_SHULKER_BOX;
         case ORANGE -> Blocks.ORANGE_SHULKER_BOX;
         case MAGENTA -> Blocks.MAGENTA_SHULKER_BOX;
         case LIGHT_BLUE -> Blocks.LIGHT_BLUE_SHULKER_BOX;
         case YELLOW -> Blocks.YELLOW_SHULKER_BOX;
         case LIME -> Blocks.LIME_SHULKER_BOX;
         case PINK -> Blocks.PINK_SHULKER_BOX;
         case GRAY -> Blocks.GRAY_SHULKER_BOX;
         case LIGHT_GRAY -> Blocks.LIGHT_GRAY_SHULKER_BOX;
         case CYAN -> Blocks.CYAN_SHULKER_BOX;
         case BLUE -> Blocks.BLUE_SHULKER_BOX;
         case BROWN -> Blocks.BROWN_SHULKER_BOX;
         case GREEN -> Blocks.GREEN_SHULKER_BOX;
         case RED -> Blocks.RED_SHULKER_BOX;
         case BLACK -> Blocks.BLACK_SHULKER_BOX;
         case PURPLE -> Blocks.PURPLE_SHULKER_BOX;
      };
   }

   @Override
   public BlockState playerWillDestroy(
      Level arg0_m329f05aa5c513892, BlockPos arg1_m329f05aa5c513892, BlockState arg2_m329f05aa5c513892, Player arg3_m329f05aa5c513892
   ) {
      BlockEntity local5_1_m329f05aa5c513892 = arg0_m329f05aa5c513892.getBlockEntity(arg1_m329f05aa5c513892);
      if (local5_1_m329f05aa5c513892 instanceof ShulkerBoxBlockEntity local6_2_m329f05aa5c513892) {
         if (!arg0_m329f05aa5c513892.isClientSide && arg3_m329f05aa5c513892.isCreative() && !local6_2_m329f05aa5c513892.isEmpty()) {
            ItemStack local7_3_m329f05aa5c513892 = getColoredItemStack(this.getColor());
            local7_3_m329f05aa5c513892.applyComponents(local5_1_m329f05aa5c513892.collectComponents());
            ItemEntity local8_4_m329f05aa5c513892 = new ItemEntity(
               arg0_m329f05aa5c513892,
               arg1_m329f05aa5c513892.getX() + 0.5,
               arg1_m329f05aa5c513892.getY() + 0.5,
               arg1_m329f05aa5c513892.getZ() + 0.5,
               local7_3_m329f05aa5c513892
            );
            local8_4_m329f05aa5c513892.setDefaultPickUpDelay();
            arg0_m329f05aa5c513892.addFreshEntity(local8_4_m329f05aa5c513892);
         } else {
            local6_2_m329f05aa5c513892.unpackLootTable(arg3_m329f05aa5c513892);
         }
      }

      return super.playerWillDestroy(arg0_m329f05aa5c513892, arg1_m329f05aa5c513892, arg2_m329f05aa5c513892, arg3_m329f05aa5c513892);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mc673b2518bf4e0c7) {
      arg0_mc673b2518bf4e0c7.add(FACING);
   }

   private static boolean canOpen(
      BlockState arg0_m6a2cfd8ac9f49533, Level arg1_m6a2cfd8ac9f49533, BlockPos arg2_m6a2cfd8ac9f49533, ShulkerBoxBlockEntity arg3_m6a2cfd8ac9f49533
   ) {
      if (arg3_m6a2cfd8ac9f49533.getAnimationStatus() != ShulkerBoxBlockEntity.AnimationStatus.CLOSED) {
         return true;
      }

      AABB local4_2_m6a2cfd8ac9f49533 = Shulker.getProgressDeltaAabb(
            1.0F, arg0_m6a2cfd8ac9f49533.getValue(FACING), 0.0F, 0.5F, arg2_m6a2cfd8ac9f49533.getBottomCenter()
         )
         .deflate(1.0E-6);
      return arg1_m6a2cfd8ac9f49533.noCollision(local4_2_m6a2cfd8ac9f49533);
   }

   @Override
   public MapCodec<ShulkerBoxBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean propagatesSkylightDown(BlockState arg0_m7034d6352cb8e362) {
      return false;
   }

   @Override
   protected BlockState rotate(BlockState arg0_m88aaf6c30b715a07, Rotation arg1_m88aaf6c30b715a07) {
      return arg0_m88aaf6c30b715a07.setValue(FACING, arg1_m88aaf6c30b715a07.rotate(arg0_m88aaf6c30b715a07.getValue(FACING)));
   }

   @Override
   protected BlockState mirror(BlockState arg0_m7cc2b15d5e410b65, Mirror arg1_m7cc2b15d5e410b65) {
      return arg0_m7cc2b15d5e410b65.rotate(arg1_m7cc2b15d5e410b65.getRotation(arg0_m7cc2b15d5e410b65.getValue(FACING)));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m803ee1663bf52710) {
      return this.defaultBlockState().setValue(FACING, arg0_m803ee1663bf52710.getClickedFace());
   }

   @Override
   protected List<ItemStack> getDrops(BlockState arg0_m10ffebd7fb6fce16, LootParams.Builder arg1_m10ffebd7fb6fce16) {
      BlockEntity local3_1_m10ffebd7fb6fce16 = arg1_m10ffebd7fb6fce16.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
      if (local3_1_m10ffebd7fb6fce16 instanceof ShulkerBoxBlockEntity local4_2_m10ffebd7fb6fce16) {
         arg1_m10ffebd7fb6fce16 = arg1_m10ffebd7fb6fce16.withDynamicDrop(CONTENTS, arg1_mc7616910e4b64c0a -> {
            for (int local2_1_mc7616910e4b64c0a = 0; local2_1_mc7616910e4b64c0a < local4_2_m10ffebd7fb6fce16.getContainerSize(); local2_1_mc7616910e4b64c0a++) {
               arg1_mc7616910e4b64c0a.accept(local4_2_m10ffebd7fb6fce16.getItem(local2_1_mc7616910e4b64c0a));
            }
         });
      }

      return super.getDrops(arg0_m10ffebd7fb6fce16, arg1_m10ffebd7fb6fce16);
   }

   @Override
   protected void onRemove(
      BlockState arg0_m63723f5e572e1597,
      Level arg1_m63723f5e572e1597,
      BlockPos arg2_m63723f5e572e1597,
      BlockState arg3_m63723f5e572e1597,
      boolean arg4_m63723f5e572e1597
   ) {
      if (!arg0_m63723f5e572e1597.is(arg3_m63723f5e572e1597.getBlock())) {
         BlockEntity local6_1_m63723f5e572e1597 = arg1_m63723f5e572e1597.getBlockEntity(arg2_m63723f5e572e1597);
         super.onRemove(arg0_m63723f5e572e1597, arg1_m63723f5e572e1597, arg2_m63723f5e572e1597, arg3_m63723f5e572e1597, arg4_m63723f5e572e1597);
         if (local6_1_m63723f5e572e1597 instanceof ShulkerBoxBlockEntity) {
            arg1_m63723f5e572e1597.updateNeighbourForOutputSignal(arg2_m63723f5e572e1597, arg0_m63723f5e572e1597.getBlock());
         }
      }
   }

   @Nullable
   public DyeColor getColor() {
      return this.color;
   }
}
