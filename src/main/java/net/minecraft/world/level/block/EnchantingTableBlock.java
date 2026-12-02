package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class EnchantingTableBlock extends BaseEntityBlock {
   public static final MapCodec<EnchantingTableBlock> CODEC = simpleCodec(EnchantingTableBlock::new);
   protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0);
   public static final List<BlockPos> BOOKSHELF_OFFSETS = BlockPos.betweenClosedStream(-2, 0, -2, 2, 1, 2)
      .filter(arg0_m43449c4c212b7b7a -> Math.abs(arg0_m43449c4c212b7b7a.getX()) == 2 || Math.abs(arg0_m43449c4c212b7b7a.getZ()) == 2)
      .map(BlockPos::immutable)
      .toList();

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m76b4bded07c553d9, BlockState arg1_m76b4bded07c553d9) {
      return new EnchantingTableBlockEntity(arg0_m76b4bded07c553d9, arg1_m76b4bded07c553d9);
   }

   @Override
   public void animateTick(
      BlockState arg0_mc4bbec00776e2b8b, Level arg1_mc4bbec00776e2b8b, BlockPos arg2_mc4bbec00776e2b8b, RandomSource arg3_mc4bbec00776e2b8b
   ) {
      super.animateTick(arg0_mc4bbec00776e2b8b, arg1_mc4bbec00776e2b8b, arg2_mc4bbec00776e2b8b, arg3_mc4bbec00776e2b8b);

      for (BlockPos local6_2_mc4bbec00776e2b8b : BOOKSHELF_OFFSETS) {
         if (arg3_mc4bbec00776e2b8b.nextInt(16) == 0 && isValidBookShelf(arg1_mc4bbec00776e2b8b, arg2_mc4bbec00776e2b8b, local6_2_mc4bbec00776e2b8b)) {
            arg1_mc4bbec00776e2b8b.addParticle(
               ParticleTypes.ENCHANT,
               arg2_mc4bbec00776e2b8b.getX() + 0.5,
               arg2_mc4bbec00776e2b8b.getY() + 2.0,
               arg2_mc4bbec00776e2b8b.getZ() + 0.5,
               local6_2_mc4bbec00776e2b8b.getX() + arg3_mc4bbec00776e2b8b.nextFloat() - 0.5,
               local6_2_mc4bbec00776e2b8b.getY() - arg3_mc4bbec00776e2b8b.nextFloat() - 1.0F,
               local6_2_mc4bbec00776e2b8b.getZ() + arg3_mc4bbec00776e2b8b.nextFloat() - 0.5
            );
         }
      }
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m3b42e00cacb1d918,
      Level arg1_m3b42e00cacb1d918,
      BlockPos arg2_m3b42e00cacb1d918,
      Player arg3_m3b42e00cacb1d918,
      BlockHitResult arg4_m3b42e00cacb1d918
   ) {
      if (!arg1_m3b42e00cacb1d918.isClientSide) {
         arg3_m3b42e00cacb1d918.openMenu(arg0_m3b42e00cacb1d918.getMenuProvider(arg1_m3b42e00cacb1d918, arg2_m3b42e00cacb1d918));
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   public MapCodec<EnchantingTableBlock> codec() {
      return CODEC;
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m208ac047372083b9, BlockState arg1_m208ac047372083b9, BlockEntityType<T> arg2_m208ac047372083b9
   ) {
      return arg0_m208ac047372083b9.isClientSide
         ? createTickerHelper(arg2_m208ac047372083b9, BlockEntityType.ENCHANTING_TABLE, EnchantingTableBlockEntity::bookAnimationTick)
         : null;
   }

   public static boolean isValidBookShelf(Level arg0_md2c17e18823b3c50, BlockPos arg1_md2c17e18823b3c50, BlockPos arg2_md2c17e18823b3c50) {
      return arg0_md2c17e18823b3c50.getBlockState(arg1_md2c17e18823b3c50.offset(arg2_md2c17e18823b3c50)).is(BlockTags.ENCHANTMENT_POWER_PROVIDER)
         && arg0_md2c17e18823b3c50.getBlockState(
               arg1_md2c17e18823b3c50.offset(arg2_md2c17e18823b3c50.getX() / 2, arg2_md2c17e18823b3c50.getY(), arg2_md2c17e18823b3c50.getZ() / 2)
            )
            .is(BlockTags.ENCHANTMENT_POWER_TRANSMITTER);
   }

   protected EnchantingTableBlock(BlockBehaviour.Properties arg0_m3ced1f0bf8850daa) {
      super(arg0_m3ced1f0bf8850daa);
   }

   @Override
   protected boolean useShapeForLightOcclusion(BlockState arg0_m142d9e6fef747f13) {
      return true;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mf0ed770e3a5b9842, BlockGetter arg1_mf0ed770e3a5b9842, BlockPos arg2_mf0ed770e3a5b9842, CollisionContext arg3_mf0ed770e3a5b9842
   ) {
      return SHAPE;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_mbd48a7afee473ab0, PathComputationType arg1_mbd48a7afee473ab0) {
      return false;
   }

   @Nullable
   @Override
   protected MenuProvider getMenuProvider(BlockState arg0_m3cfa1455bae8584d, Level arg1_m3cfa1455bae8584d, BlockPos arg2_m3cfa1455bae8584d) {
      BlockEntity local4_1_m3cfa1455bae8584d = arg1_m3cfa1455bae8584d.getBlockEntity(arg2_m3cfa1455bae8584d);
      if (local4_1_m3cfa1455bae8584d instanceof EnchantingTableBlockEntity) {
         Component local5_2_m3cfa1455bae8584d = ((Nameable)local4_1_m3cfa1455bae8584d).getDisplayName();
         return new SimpleMenuProvider(
            (arg2_m4b40408de3d29b25, arg3_m4b40408de3d29b25, arg4_m4b40408de3d29b25) -> new EnchantmentMenu(
               arg2_m4b40408de3d29b25, arg3_m4b40408de3d29b25, ContainerLevelAccess.create(arg1_m3cfa1455bae8584d, arg2_m3cfa1455bae8584d)
            ),
            local5_2_m3cfa1455bae8584d
         );
      } else {
         return null;
      }
   }
}
