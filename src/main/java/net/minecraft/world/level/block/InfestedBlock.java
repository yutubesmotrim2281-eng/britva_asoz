package net.minecraft.world.level.block;

import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class InfestedBlock extends Block {
   public static final MapCodec<InfestedBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m0d7082c8abcd456e -> arg0_m0d7082c8abcd456e.group(
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("host").forGetter(InfestedBlock::getHostBlock), propertiesCodec()
         )
         .apply(arg0_m0d7082c8abcd456e, InfestedBlock::new)
   );
   private final Block hostBlock;
   private static final Map<Block, Block> BLOCK_BY_HOST_BLOCK = Maps.newIdentityHashMap();
   private static final Map<BlockState, BlockState> HOST_TO_INFESTED_STATES = Maps.newIdentityHashMap();
   private static final Map<BlockState, BlockState> INFESTED_TO_HOST_STATES = Maps.newIdentityHashMap();

   public static boolean isCompatibleHostBlock(BlockState arg0_m0ad2e4aee2e1e03a) {
      return BLOCK_BY_HOST_BLOCK.containsKey(arg0_m0ad2e4aee2e1e03a.getBlock());
   }

   @Override
   protected void spawnAfterBreak(
      BlockState arg0_ma451c81b672f7885,
      ServerLevel arg1_ma451c81b672f7885,
      BlockPos arg2_ma451c81b672f7885,
      ItemStack arg3_ma451c81b672f7885,
      boolean arg4_ma451c81b672f7885
   ) {
      super.spawnAfterBreak(arg0_ma451c81b672f7885, arg1_ma451c81b672f7885, arg2_ma451c81b672f7885, arg3_ma451c81b672f7885, arg4_ma451c81b672f7885);
      if (arg1_ma451c81b672f7885.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)
         && !EnchantmentHelper.hasTag(arg3_ma451c81b672f7885, EnchantmentTags.PREVENTS_INFESTED_SPAWNS)) {
         this.spawnInfestation(arg1_ma451c81b672f7885, arg2_ma451c81b672f7885);
      }
   }

   @Override
   public MapCodec<? extends InfestedBlock> codec() {
      return CODEC;
   }

   private static BlockState getNewStateWithProperties(
      Map<BlockState, BlockState> arg0_m09bc5d0db635b051, BlockState arg1_m09bc5d0db635b051, Supplier<BlockState> arg2_m09bc5d0db635b051
   ) {
      return arg0_m09bc5d0db635b051.computeIfAbsent(
         arg1_m09bc5d0db635b051,
         arg1_m27ba97674746686c -> {
            BlockState local2_1_m27ba97674746686c = arg2_m09bc5d0db635b051.get();

            for (net.minecraft.world.level.block.state.properties.Property<?> local4_3_m27ba97674746686c : arg1_m27ba97674746686c.getProperties()) {
               local2_1_m27ba97674746686c = local2_1_m27ba97674746686c.hasProperty(local4_3_m27ba97674746686c)
                  ? local2_1_m27ba97674746686c.setValue((Property)local4_3_m27ba97674746686c, arg1_m27ba97674746686c.getValue(local4_3_m27ba97674746686c))
                  : local2_1_m27ba97674746686c;
            }

            return local2_1_m27ba97674746686c;
         }
      );
   }

   public Block getHostBlock() {
      return this.hostBlock;
   }

   public BlockState hostStateByInfested(BlockState arg0_m783bc8f4a4eca707) {
      return getNewStateWithProperties(INFESTED_TO_HOST_STATES, arg0_m783bc8f4a4eca707, () -> this.getHostBlock().defaultBlockState());
   }

   private void spawnInfestation(ServerLevel arg0_m4859742ee2d368d6, BlockPos arg1_m4859742ee2d368d6) {
      Silverfish local3_1_m4859742ee2d368d6 = EntityType.SILVERFISH.create(arg0_m4859742ee2d368d6, EntitySpawnReason.TRIGGERED);
      if (local3_1_m4859742ee2d368d6 != null) {
         local3_1_m4859742ee2d368d6.moveTo(arg1_m4859742ee2d368d6.getX() + 0.5, arg1_m4859742ee2d368d6.getY(), arg1_m4859742ee2d368d6.getZ() + 0.5, 0.0F, 0.0F);
         arg0_m4859742ee2d368d6.addFreshEntity(local3_1_m4859742ee2d368d6);
         local3_1_m4859742ee2d368d6.spawnAnim();
      }
   }

   public static BlockState infestedStateByHost(BlockState arg0_m44ec764486222687) {
      return getNewStateWithProperties(
         HOST_TO_INFESTED_STATES, arg0_m44ec764486222687, () -> BLOCK_BY_HOST_BLOCK.get(arg0_m44ec764486222687.getBlock()).defaultBlockState()
      );
   }

   public InfestedBlock(Block arg0_m730941d8da572709, BlockBehaviour.Properties arg1_m730941d8da572709) {
      super(arg1_m730941d8da572709.destroyTime(arg0_m730941d8da572709.defaultDestroyTime() / 2.0F).explosionResistance(0.75F));
      this.hostBlock = arg0_m730941d8da572709;
      BLOCK_BY_HOST_BLOCK.put(arg0_m730941d8da572709, this);
   }
}
