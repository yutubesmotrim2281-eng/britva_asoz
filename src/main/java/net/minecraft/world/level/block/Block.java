package net.minecraft.world.level.block;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMapper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.Logger;

public class Block extends BlockBehaviour implements ItemLike {
   public static final MapCodec<Block> CODEC = simpleCodec(Block::new);
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Holder.Reference<Block> builtInRegistryHolder = BuiltInRegistries.BLOCK.createIntrusiveHolder(this);
   public static final IdMapper<BlockState> BLOCK_STATE_REGISTRY = new IdMapper<>();
   private static final LoadingCache<VoxelShape, Boolean> SHAPE_FULL_BLOCK_CACHE = CacheBuilder.newBuilder()
      .maximumSize(512L)
      .weakKeys()
      .build(new CacheLoader<VoxelShape, Boolean>() {
         public Boolean load(VoxelShape var1) {
            return !Shapes.joinIsNotEmpty(Shapes.block(), var1, BooleanOp.NOT_SAME);
         }
      });
   public static final int UPDATE_NEIGHBORS = 1;
   public static final int UPDATE_CLIENTS = 2;
   public static final int UPDATE_INVISIBLE = 4;
   public static final int UPDATE_IMMEDIATE = 8;
   public static final int UPDATE_KNOWN_SHAPE = 16;
   public static final int UPDATE_SUPPRESS_DROPS = 32;
   public static final int UPDATE_MOVE_BY_PISTON = 64;
   public static final int UPDATE_SKIP_SHAPE_UPDATE_ON_WIRE = 128;
   public static final int UPDATE_NONE = 4;
   public static final int UPDATE_ALL = 3;
   public static final int UPDATE_ALL_IMMEDIATE = 11;
   public static final float INDESTRUCTIBLE = -1.0F;
   public static final float INSTANT = 0.0F;
   public static final int UPDATE_LIMIT = 512;
   protected final StateDefinition<Block, BlockState> stateDefinition;
   private BlockState defaultBlockState;
   @Nullable
   private Item item;
   private static final int CACHE_SIZE = 256;
   private static final ThreadLocal<Object2ByteLinkedOpenHashMap<Block.ShapePairKey>> OCCLUSION_CACHE = ThreadLocal.withInitial(() -> {
      Object2ByteLinkedOpenHashMap<Block.ShapePairKey> local0_0_ma721fdc8d970e7dd = new Object2ByteLinkedOpenHashMap<Block.ShapePairKey>(256, 0.25F) {
         @Override
         protected void rehash(int arg0_m3b15106dc2848a57) {
         }
      };
      local0_0_ma721fdc8d970e7dd.defaultReturnValue((byte)127);
      return local0_0_ma721fdc8d970e7dd;
   });

   public void animateTick(
      BlockState arg0_m49f5e2da43516243, Level arg1_m49f5e2da43516243, BlockPos arg2_m49f5e2da43516243, RandomSource arg3_m49f5e2da43516243
   ) {
   }

   public void wasExploded(ServerLevel arg0_me7e186f25268ad0b, BlockPos arg1_me7e186f25268ad0b, Explosion arg2_me7e186f25268ad0b) {
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m014ed09bd6295474) {
      return this.defaultBlockState();
   }

   public float getFriction() {
      return this.friction;
   }

   private static <T extends Comparable<T>> BlockState copyProperty(
      BlockState arg0_m6f45bccba3127367, BlockState arg1_m6f45bccba3127367, Property<T> arg2_m6f45bccba3127367
   ) {
      return arg1_m6f45bccba3127367.setValue(arg2_m6f45bccba3127367, arg0_m6f45bccba3127367.getValue(arg2_m6f45bccba3127367));
   }

   public static BlockState stateById(int arg0_m1ffee2a5ecce9b54) {
      BlockState local1_1_m1ffee2a5ecce9b54 = BLOCK_STATE_REGISTRY.byId(arg0_m1ffee2a5ecce9b54);
      return local1_1_m1ffee2a5ecce9b54 == null ? Blocks.AIR.defaultBlockState() : local1_1_m1ffee2a5ecce9b54;
   }

   public static VoxelShape box(
      double arg0_mc205c581999feb27,
      double arg1_mc205c581999feb27,
      double arg2_mc205c581999feb27,
      double arg3_mc205c581999feb27,
      double arg4_mc205c581999feb27,
      double arg5_mc205c581999feb27
   ) {
      return Shapes.box(
         arg0_mc205c581999feb27 / 16.0,
         arg1_mc205c581999feb27 / 16.0,
         arg2_mc205c581999feb27 / 16.0,
         arg3_mc205c581999feb27 / 16.0,
         arg4_mc205c581999feb27 / 16.0,
         arg5_mc205c581999feb27 / 16.0
      );
   }

   public static List<ItemStack> getDrops(
      BlockState arg0_mb2b41e6b5ebe01c3, ServerLevel arg1_mb2b41e6b5ebe01c3, BlockPos arg2_mb2b41e6b5ebe01c3, @Nullable BlockEntity arg3_mb2b41e6b5ebe01c3
   ) {
      LootParams.Builder local4_1_mb2b41e6b5ebe01c3 = new LootParams.Builder(arg1_mb2b41e6b5ebe01c3)
         .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(arg2_mb2b41e6b5ebe01c3))
         .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
         .withOptionalParameter(LootContextParams.BLOCK_ENTITY, arg3_mb2b41e6b5ebe01c3);
      return arg0_mb2b41e6b5ebe01c3.getDrops(local4_1_mb2b41e6b5ebe01c3);
   }

   public static List<ItemStack> getDrops(
      BlockState arg0_me563073e28c63008,
      ServerLevel arg1_me563073e28c63008,
      BlockPos arg2_me563073e28c63008,
      @Nullable BlockEntity arg3_me563073e28c63008,
      @Nullable Entity arg4_me563073e28c63008,
      ItemStack arg5_me563073e28c63008
   ) {
      LootParams.Builder local6_1_me563073e28c63008 = new LootParams.Builder(arg1_me563073e28c63008)
         .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(arg2_me563073e28c63008))
         .withParameter(LootContextParams.TOOL, arg5_me563073e28c63008)
         .withOptionalParameter(LootContextParams.THIS_ENTITY, arg4_me563073e28c63008)
         .withOptionalParameter(LootContextParams.BLOCK_ENTITY, arg3_me563073e28c63008);
      return arg0_me563073e28c63008.getDrops(local6_1_me563073e28c63008);
   }

   public static boolean shouldRenderFace(BlockState arg0_m3f2750cf0169fdf1, BlockState arg1_m3f2750cf0169fdf1, Direction arg2_m3f2750cf0169fdf1) {
      VoxelShape local3_1_m3f2750cf0169fdf1 = arg1_m3f2750cf0169fdf1.getFaceOcclusionShape(arg2_m3f2750cf0169fdf1.getOpposite());
      if (local3_1_m3f2750cf0169fdf1 == Shapes.block()) {
         return false;
      }

      if (arg0_m3f2750cf0169fdf1.skipRendering(arg1_m3f2750cf0169fdf1, arg2_m3f2750cf0169fdf1)) {
         return false;
      }

      if (local3_1_m3f2750cf0169fdf1 == Shapes.empty()) {
         return true;
      }

      VoxelShape local4_5_m3f2750cf0169fdf1 = arg0_m3f2750cf0169fdf1.getFaceOcclusionShape(arg2_m3f2750cf0169fdf1);
      if (local4_5_m3f2750cf0169fdf1 == Shapes.empty()) {
         return true;
      }

      Block.ShapePairKey local5_7_m3f2750cf0169fdf1 = new Block.ShapePairKey(local4_5_m3f2750cf0169fdf1, local3_1_m3f2750cf0169fdf1);
      Object2ByteLinkedOpenHashMap<Block.ShapePairKey> local6_8_m3f2750cf0169fdf1 = OCCLUSION_CACHE.get();
      byte local7_9_m3f2750cf0169fdf1 = local6_8_m3f2750cf0169fdf1.getAndMoveToFirst(local5_7_m3f2750cf0169fdf1);
      if (local7_9_m3f2750cf0169fdf1 != 127) {
         return local7_9_m3f2750cf0169fdf1 != 0;
      }

      boolean local8_13_m3f2750cf0169fdf1 = Shapes.joinIsNotEmpty(local4_5_m3f2750cf0169fdf1, local3_1_m3f2750cf0169fdf1, BooleanOp.ONLY_FIRST);
      if (local6_8_m3f2750cf0169fdf1.size() == 256) {
         local6_8_m3f2750cf0169fdf1.removeLastByte();
      }

      local6_8_m3f2750cf0169fdf1.putAndMoveToFirst(local5_7_m3f2750cf0169fdf1, (byte)(local8_13_m3f2750cf0169fdf1 ? 1 : 0));
      return local8_13_m3f2750cf0169fdf1;
   }

   public static void updateOrDestroy(
      BlockState arg0_mb78b92722867e735,
      BlockState arg1_mb78b92722867e735,
      LevelAccessor arg2_mb78b92722867e735,
      BlockPos arg3_mb78b92722867e735,
      int arg4_mb78b92722867e735
   ) {
      updateOrDestroy(arg0_mb78b92722867e735, arg1_mb78b92722867e735, arg2_mb78b92722867e735, arg3_mb78b92722867e735, arg4_mb78b92722867e735, 512);
   }

   public void appendHoverText(
      ItemStack arg0_m51f5c733f9cd9683, Item.TooltipContext arg1_m51f5c733f9cd9683, List<Component> arg2_m51f5c733f9cd9683, TooltipFlag arg3_m51f5c733f9cd9683
   ) {
   }

   public static void popResource(Level arg0_m5d73c37d10b4d1a5, BlockPos arg1_m5d73c37d10b4d1a5, ItemStack arg2_m5d73c37d10b4d1a5) {
      double local3_1_m5d73c37d10b4d1a5 = EntityType.ITEM.getHeight() / 2.0;
      double local5_2_m5d73c37d10b4d1a5 = arg1_m5d73c37d10b4d1a5.getX() + 0.5 + Mth.nextDouble(arg0_m5d73c37d10b4d1a5.random, -0.25, 0.25);
      double local7_3_m5d73c37d10b4d1a5 = arg1_m5d73c37d10b4d1a5.getY()
         + 0.5
         + Mth.nextDouble(arg0_m5d73c37d10b4d1a5.random, -0.25, 0.25)
         - local3_1_m5d73c37d10b4d1a5;
      double local9_4_m5d73c37d10b4d1a5 = arg1_m5d73c37d10b4d1a5.getZ() + 0.5 + Mth.nextDouble(arg0_m5d73c37d10b4d1a5.random, -0.25, 0.25);
      popResource(
         arg0_m5d73c37d10b4d1a5,
         () -> new ItemEntity(
            arg0_m5d73c37d10b4d1a5, local5_2_m5d73c37d10b4d1a5, local7_3_m5d73c37d10b4d1a5, local9_4_m5d73c37d10b4d1a5, arg2_m5d73c37d10b4d1a5
         ),
         arg2_m5d73c37d10b4d1a5
      );
   }

   public boolean isPossibleToRespawnInThis(BlockState arg0_m936b6e6d3011d01d) {
      return !arg0_m936b6e6d3011d01d.isSolid() && !arg0_m936b6e6d3011d01d.liquid();
   }

   public static boolean isShapeFullBlock(VoxelShape arg0_mac16b0dd972cc83a) {
      return SHAPE_FULL_BLOCK_CACHE.getUnchecked(arg0_mac16b0dd972cc83a);
   }

   public boolean hasDynamicShape() {
      return this.dynamicShape;
   }

   protected void spawnDestroyParticles(
      Level arg0_m8c4fb92939863018, Player arg1_m8c4fb92939863018, BlockPos arg2_m8c4fb92939863018, BlockState arg3_m8c4fb92939863018
   ) {
      arg0_m8c4fb92939863018.levelEvent(arg1_m8c4fb92939863018, 2001, arg2_m8c4fb92939863018, getId(arg3_m8c4fb92939863018));
   }

   public static boolean isFaceFull(VoxelShape arg0_m1a2bff35fd94cddd, Direction arg1_m1a2bff35fd94cddd) {
      VoxelShape local2_1_m1a2bff35fd94cddd = arg0_m1a2bff35fd94cddd.getFaceShape(arg1_m1a2bff35fd94cddd);
      return isShapeFullBlock(local2_1_m1a2bff35fd94cddd);
   }

   public float getSpeedFactor() {
      return this.speedFactor;
   }

   private static void popResource(Level arg0_mb298ba220e1df60c, Supplier<ItemEntity> arg1_mb298ba220e1df60c, ItemStack arg2_mb298ba220e1df60c) {
      if (arg0_mb298ba220e1df60c instanceof ServerLevel local3_1_mb298ba220e1df60c
         && !arg2_mb298ba220e1df60c.isEmpty()
         && local3_1_mb298ba220e1df60c.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
         ItemEntity local4_2_mb298ba220e1df60c = arg1_mb298ba220e1df60c.get();
         local4_2_mb298ba220e1df60c.setDefaultPickUpDelay();
         arg0_mb298ba220e1df60c.addFreshEntity(local4_2_mb298ba220e1df60c);
      }
   }

   public final BlockState withPropertiesOf(BlockState arg0_me2bbba648999b8e5) {
      BlockState local2_1_me2bbba648999b8e5 = this.defaultBlockState();

      for (Property<?> local4_3_me2bbba648999b8e5 : arg0_me2bbba648999b8e5.getBlock().getStateDefinition().getProperties()) {
         if (local2_1_me2bbba648999b8e5.hasProperty(local4_3_me2bbba648999b8e5)) {
            local2_1_me2bbba648999b8e5 = copyProperty(arg0_me2bbba648999b8e5, local2_1_me2bbba648999b8e5, local4_3_me2bbba648999b8e5);
         }
      }

      return local2_1_me2bbba648999b8e5;
   }

   public BlockState playerWillDestroy(
      Level arg0_m4df3af01555e8064, BlockPos arg1_m4df3af01555e8064, BlockState arg2_m4df3af01555e8064, Player arg3_m4df3af01555e8064
   ) {
      this.spawnDestroyParticles(arg0_m4df3af01555e8064, arg3_m4df3af01555e8064, arg1_m4df3af01555e8064, arg2_m4df3af01555e8064);
      if (arg2_m4df3af01555e8064.is(BlockTags.GUARDED_BY_PIGLINS) && arg0_m4df3af01555e8064 instanceof ServerLevel local5_1_m4df3af01555e8064) {
         PiglinAi.angerNearbyPiglins(local5_1_m4df3af01555e8064, arg3_m4df3af01555e8064, false);
      }

      arg0_m4df3af01555e8064.gameEvent(GameEvent.BLOCK_DESTROY, arg1_m4df3af01555e8064, GameEvent.Context.of(arg3_m4df3af01555e8064, arg2_m4df3af01555e8064));
      return arg2_m4df3af01555e8064;
   }

   @Override
   protected Block asBlock() {
      return this;
   }

   public float getExplosionResistance() {
      return this.explosionResistance;
   }

   public static boolean canSupportRigidBlock(BlockGetter arg0_m4fa16fb5ee57f4d6, BlockPos arg1_m4fa16fb5ee57f4d6) {
      return arg0_m4fa16fb5ee57f4d6.getBlockState(arg1_m4fa16fb5ee57f4d6)
         .isFaceSturdy(arg0_m4fa16fb5ee57f4d6, arg1_m4fa16fb5ee57f4d6, Direction.UP, SupportType.RIGID);
   }

   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mb0d16d73cd6711b4) {
   }

   public static void dropResources(
      BlockState arg0_mbf090523a323ab61,
      Level arg1_mbf090523a323ab61,
      BlockPos arg2_mbf090523a323ab61,
      @Nullable BlockEntity arg3_mbf090523a323ab61,
      @Nullable Entity arg4_mbf090523a323ab61,
      ItemStack arg5_mbf090523a323ab61
   ) {
      if (arg1_mbf090523a323ab61 instanceof ServerLevel) {
         getDrops(
               arg0_mbf090523a323ab61,
               (ServerLevel)arg1_mbf090523a323ab61,
               arg2_mbf090523a323ab61,
               arg3_mbf090523a323ab61,
               arg4_mbf090523a323ab61,
               arg5_mbf090523a323ab61
            )
            .forEach(arg2_m103df5fa6c49409d -> popResource(arg1_mbf090523a323ab61, arg2_mbf090523a323ab61, arg2_m103df5fa6c49409d));
         arg0_mbf090523a323ab61.spawnAfterBreak((ServerLevel)arg1_mbf090523a323ab61, arg2_mbf090523a323ab61, arg5_mbf090523a323ab61, true);
      }
   }

   public static void dropResources(BlockState arg0_m50c8a6a3235f2670, Level arg1_m50c8a6a3235f2670, BlockPos arg2_m50c8a6a3235f2670) {
      if (arg1_m50c8a6a3235f2670 instanceof ServerLevel) {
         getDrops(arg0_m50c8a6a3235f2670, (ServerLevel)arg1_m50c8a6a3235f2670, arg2_m50c8a6a3235f2670, null)
            .forEach(arg2_m7d50ad1f1aec0f91 -> popResource(arg1_m50c8a6a3235f2670, arg2_m50c8a6a3235f2670, arg2_m7d50ad1f1aec0f91));
         arg0_m50c8a6a3235f2670.spawnAfterBreak((ServerLevel)arg1_m50c8a6a3235f2670, arg2_m50c8a6a3235f2670, ItemStack.EMPTY, true);
      }
   }

   public static BlockState updateFromNeighbourShapes(BlockState arg0_m8f91c782faf76d80, LevelAccessor arg1_m8f91c782faf76d80, BlockPos arg2_m8f91c782faf76d80) {
      BlockState local3_1_m8f91c782faf76d80 = arg0_m8f91c782faf76d80;
      BlockPos.MutableBlockPos local4_2_m8f91c782faf76d80 = new BlockPos.MutableBlockPos();

      for (Direction local8_4_m8f91c782faf76d80 : UPDATE_SHAPE_ORDER) {
         local4_2_m8f91c782faf76d80.setWithOffset(arg2_m8f91c782faf76d80, local8_4_m8f91c782faf76d80);
         local3_1_m8f91c782faf76d80 = local3_1_m8f91c782faf76d80.updateShape(
            arg1_m8f91c782faf76d80,
            arg1_m8f91c782faf76d80,
            arg2_m8f91c782faf76d80,
            local8_4_m8f91c782faf76d80,
            local4_2_m8f91c782faf76d80,
            arg1_m8f91c782faf76d80.getBlockState(local4_2_m8f91c782faf76d80),
            arg1_m8f91c782faf76d80.getRandom()
         );
      }

      return local3_1_m8f91c782faf76d80;
   }

   public static BlockState pushEntitiesUp(
      BlockState arg0_m91cca04a254e56f9, BlockState arg1_m91cca04a254e56f9, LevelAccessor arg2_m91cca04a254e56f9, BlockPos arg3_m91cca04a254e56f9
   ) {
      VoxelShape local4_1_m91cca04a254e56f9 = Shapes.joinUnoptimized(
            arg0_m91cca04a254e56f9.getCollisionShape(arg2_m91cca04a254e56f9, arg3_m91cca04a254e56f9),
            arg1_m91cca04a254e56f9.getCollisionShape(arg2_m91cca04a254e56f9, arg3_m91cca04a254e56f9),
            BooleanOp.ONLY_SECOND
         )
         .move(arg3_m91cca04a254e56f9.getX(), arg3_m91cca04a254e56f9.getY(), arg3_m91cca04a254e56f9.getZ());
      if (local4_1_m91cca04a254e56f9.isEmpty()) {
         return arg1_m91cca04a254e56f9;
      }

      for (Entity local6_4_m91cca04a254e56f9 : arg2_m91cca04a254e56f9.getEntities(null, local4_1_m91cca04a254e56f9.bounds())) {
         double local7_5_m91cca04a254e56f9 = Shapes.collide(
            Direction.Axis.Y, local6_4_m91cca04a254e56f9.getBoundingBox().move(0.0, 1.0, 0.0), List.of(local4_1_m91cca04a254e56f9), -1.0
         );
         local6_4_m91cca04a254e56f9.teleportRelative(0.0, 1.0 + local7_5_m91cca04a254e56f9, 0.0);
      }

      return arg1_m91cca04a254e56f9;
   }

   public static boolean isExceptionForConnection(BlockState arg0_m405f83f619f807f5) {
      return arg0_m405f83f619f807f5.getBlock() instanceof LeavesBlock
         || arg0_m405f83f619f807f5.is(Blocks.BARRIER)
         || arg0_m405f83f619f807f5.is(Blocks.CARVED_PUMPKIN)
         || arg0_m405f83f619f807f5.is(Blocks.JACK_O_LANTERN)
         || arg0_m405f83f619f807f5.is(Blocks.MELON)
         || arg0_m405f83f619f807f5.is(Blocks.PUMPKIN)
         || arg0_m405f83f619f807f5.is(BlockTags.SHULKER_BOXES);
   }

   @Override
   public Item asItem() {
      if (this.item == null) {
         this.item = Item.byBlock(this);
      }

      return this.item;
   }

   @Deprecated
   public Holder.Reference<Block> builtInRegistryHolder() {
      return this.builtInRegistryHolder;
   }

   @Override
   public String toString() {
      return "Block{" + BuiltInRegistries.BLOCK.wrapAsHolder(this).getRegisteredName() + "}";
   }

   public static void dropResources(
      BlockState arg0_mdf3aa25c16aedbb0, LevelAccessor arg1_mdf3aa25c16aedbb0, BlockPos arg2_mdf3aa25c16aedbb0, @Nullable BlockEntity arg3_mdf3aa25c16aedbb0
   ) {
      if (arg1_mdf3aa25c16aedbb0 instanceof ServerLevel) {
         getDrops(arg0_mdf3aa25c16aedbb0, (ServerLevel)arg1_mdf3aa25c16aedbb0, arg2_mdf3aa25c16aedbb0, arg3_mdf3aa25c16aedbb0)
            .forEach(arg2_m64d449cbfc4797cb -> popResource((ServerLevel)arg1_mdf3aa25c16aedbb0, arg2_mdf3aa25c16aedbb0, arg2_m64d449cbfc4797cb));
         arg0_mdf3aa25c16aedbb0.spawnAfterBreak((ServerLevel)arg1_mdf3aa25c16aedbb0, arg2_mdf3aa25c16aedbb0, ItemStack.EMPTY, true);
      }
   }

   public void stepOn(Level arg0_m4c7fbad0c1ac1c3d, BlockPos arg1_m4c7fbad0c1ac1c3d, BlockState arg2_m4c7fbad0c1ac1c3d, Entity arg3_m4c7fbad0c1ac1c3d) {
   }

   public static Block byItem(@Nullable Item arg0_m0f862b183be229e2) {
      return arg0_m0f862b183be229e2 instanceof BlockItem ? ((BlockItem)arg0_m0f862b183be229e2).getBlock() : Blocks.AIR;
   }

   protected void popExperience(ServerLevel arg0_mc764fc437a612e64, BlockPos arg1_mc764fc437a612e64, int arg2_mc764fc437a612e64) {
      if (arg0_mc764fc437a612e64.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
         ExperienceOrb.award(arg0_mc764fc437a612e64, Vec3.atCenterOf(arg1_mc764fc437a612e64), arg2_mc764fc437a612e64);
      }
   }

   public void handlePrecipitation(
      BlockState arg0_mc8a55fdba0835d06, Level arg1_mc8a55fdba0835d06, BlockPos arg2_mc8a55fdba0835d06, Biome.Precipitation arg3_mc8a55fdba0835d06
   ) {
   }

   public void destroy(LevelAccessor arg0_mdfa672a569b31374, BlockPos arg1_mdfa672a569b31374, BlockState arg2_mdfa672a569b31374) {
   }

   protected ImmutableMap<BlockState, VoxelShape> getShapeForEachState(Function<BlockState, VoxelShape> arg0_m3bce1a8496b217da) {
      return this.stateDefinition.getPossibleStates().stream().collect(ImmutableMap.toImmutableMap(Function.identity(), arg0_m3bce1a8496b217da));
   }

   protected void tryDropExperience(
      ServerLevel arg0_m72de7f03a3be063c, BlockPos arg1_m72de7f03a3be063c, ItemStack arg2_m72de7f03a3be063c, IntProvider arg3_m72de7f03a3be063c
   ) {
      int local5_1_m72de7f03a3be063c = EnchantmentHelper.processBlockExperience(
         arg0_m72de7f03a3be063c, arg2_m72de7f03a3be063c, arg3_m72de7f03a3be063c.sample(arg0_m72de7f03a3be063c.getRandom())
      );
      if (local5_1_m72de7f03a3be063c > 0) {
         this.popExperience(arg0_m72de7f03a3be063c, arg1_m72de7f03a3be063c, local5_1_m72de7f03a3be063c);
      }
   }

   public void fallOn(
      Level arg0_ma70e2b6591239f3c,
      BlockState arg1_ma70e2b6591239f3c,
      BlockPos arg2_ma70e2b6591239f3c,
      Entity arg3_ma70e2b6591239f3c,
      float arg4_ma70e2b6591239f3c
   ) {
      arg3_ma70e2b6591239f3c.causeFallDamage(arg4_ma70e2b6591239f3c, 1.0F, arg3_ma70e2b6591239f3c.damageSources().fall());
   }

   public MutableComponent getName() {
      return Component.translatable(this.getDescriptionId());
   }

   public float getJumpFactor() {
      return this.jumpFactor;
   }

   public StateDefinition<Block, BlockState> getStateDefinition() {
      return this.stateDefinition;
   }

   public final BlockState defaultBlockState() {
      return this.defaultBlockState;
   }

   public void updateEntityMovementAfterFallOn(BlockGetter arg0_m5b8a9dd63222182d, Entity arg1_m5b8a9dd63222182d) {
      arg1_m5b8a9dd63222182d.setDeltaMovement(arg1_m5b8a9dd63222182d.getDeltaMovement().multiply(1.0, 0.0, 1.0));
   }

   public static void popResourceFromFace(
      Level arg0_m5f7449c86528f645, BlockPos arg1_m5f7449c86528f645, Direction arg2_m5f7449c86528f645, ItemStack arg3_m5f7449c86528f645
   ) {
      int local4_1_m5f7449c86528f645 = arg2_m5f7449c86528f645.getStepX();
      int local5_2_m5f7449c86528f645 = arg2_m5f7449c86528f645.getStepY();
      int local6_3_m5f7449c86528f645 = arg2_m5f7449c86528f645.getStepZ();
      double local7_4_m5f7449c86528f645 = EntityType.ITEM.getWidth() / 2.0;
      double local9_5_m5f7449c86528f645 = EntityType.ITEM.getHeight() / 2.0;
      double local11_8_m5f7449c86528f645 = arg1_m5f7449c86528f645.getX()
         + 0.5
         + (
            local4_1_m5f7449c86528f645 == 0
               ? Mth.nextDouble(arg0_m5f7449c86528f645.random, -0.25, 0.25)
               : local4_1_m5f7449c86528f645 * (0.5 + local7_4_m5f7449c86528f645)
         );
      double local13_11_m5f7449c86528f645 = arg1_m5f7449c86528f645.getY()
         + 0.5
         + (
            local5_2_m5f7449c86528f645 == 0
               ? Mth.nextDouble(arg0_m5f7449c86528f645.random, -0.25, 0.25)
               : local5_2_m5f7449c86528f645 * (0.5 + local9_5_m5f7449c86528f645)
         )
         - local9_5_m5f7449c86528f645;
      double local15_14_m5f7449c86528f645 = arg1_m5f7449c86528f645.getZ()
         + 0.5
         + (
            local6_3_m5f7449c86528f645 == 0
               ? Mth.nextDouble(arg0_m5f7449c86528f645.random, -0.25, 0.25)
               : local6_3_m5f7449c86528f645 * (0.5 + local7_4_m5f7449c86528f645)
         );
      double local17_17_m5f7449c86528f645 = local4_1_m5f7449c86528f645 == 0
         ? Mth.nextDouble(arg0_m5f7449c86528f645.random, -0.1, 0.1)
         : local4_1_m5f7449c86528f645 * 0.1;
      double local19_20_m5f7449c86528f645 = local5_2_m5f7449c86528f645 == 0
         ? Mth.nextDouble(arg0_m5f7449c86528f645.random, 0.0, 0.1)
         : local5_2_m5f7449c86528f645 * 0.1 + 0.1;
      double local21_23_m5f7449c86528f645 = local6_3_m5f7449c86528f645 == 0
         ? Mth.nextDouble(arg0_m5f7449c86528f645.random, -0.1, 0.1)
         : local6_3_m5f7449c86528f645 * 0.1;
      popResource(
         arg0_m5f7449c86528f645,
         () -> new ItemEntity(
            arg0_m5f7449c86528f645,
            local11_8_m5f7449c86528f645,
            local13_11_m5f7449c86528f645,
            local15_14_m5f7449c86528f645,
            arg3_m5f7449c86528f645,
            local17_17_m5f7449c86528f645,
            local19_20_m5f7449c86528f645,
            local21_23_m5f7449c86528f645
         ),
         arg3_m5f7449c86528f645
      );
   }

   public Block(BlockBehaviour.Properties arg0_ma53492fbc99121f6) {
      super(arg0_ma53492fbc99121f6);
      StateDefinition.Builder<Block, BlockState> local2_1_ma53492fbc99121f6 = new StateDefinition.Builder<>(this);
      this.createBlockStateDefinition(local2_1_ma53492fbc99121f6);
      this.stateDefinition = local2_1_ma53492fbc99121f6.create(Block::defaultBlockState, BlockState::new);
      this.registerDefaultState(this.stateDefinition.any());
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         String local3_2_ma53492fbc99121f6 = this.getClass().getSimpleName();
         if (!local3_2_ma53492fbc99121f6.endsWith("Block")) {
            LOGGER.error("Block classes should end with Block and {} doesn't.", local3_2_ma53492fbc99121f6);
         }
      }
   }

   public static void updateOrDestroy(
      BlockState arg0_me0a974fdc11df8f2,
      BlockState arg1_me0a974fdc11df8f2,
      LevelAccessor arg2_me0a974fdc11df8f2,
      BlockPos arg3_me0a974fdc11df8f2,
      int arg4_me0a974fdc11df8f2,
      int arg5_me0a974fdc11df8f2
   ) {
      if (arg1_me0a974fdc11df8f2 != arg0_me0a974fdc11df8f2) {
         if (arg1_me0a974fdc11df8f2.isAir()) {
            if (!arg2_me0a974fdc11df8f2.isClientSide()) {
               arg2_me0a974fdc11df8f2.destroyBlock(arg3_me0a974fdc11df8f2, (arg4_me0a974fdc11df8f2 & 32) == 0, null, arg5_me0a974fdc11df8f2);
            }
         } else {
            arg2_me0a974fdc11df8f2.setBlock(arg3_me0a974fdc11df8f2, arg1_me0a974fdc11df8f2, arg4_me0a974fdc11df8f2 & -33, arg5_me0a974fdc11df8f2);
         }
      }
   }

   public static int getId(@Nullable BlockState arg0_m923c262d3fc1a81d) {
      if (arg0_m923c262d3fc1a81d == null) {
         return 0;
      }

      int local1_2_m923c262d3fc1a81d = BLOCK_STATE_REGISTRY.getId(arg0_m923c262d3fc1a81d);
      return local1_2_m923c262d3fc1a81d == -1 ? 0 : local1_2_m923c262d3fc1a81d;
   }

   @Override
   protected MapCodec<? extends Block> codec() {
      return CODEC;
   }

   public static boolean canSupportCenter(LevelReader arg0_m0c580ae4ebe6d60e, BlockPos arg1_m0c580ae4ebe6d60e, Direction arg2_m0c580ae4ebe6d60e) {
      BlockState local3_1_m0c580ae4ebe6d60e = arg0_m0c580ae4ebe6d60e.getBlockState(arg1_m0c580ae4ebe6d60e);
      return arg2_m0c580ae4ebe6d60e == Direction.DOWN && local3_1_m0c580ae4ebe6d60e.is(BlockTags.UNSTABLE_BOTTOM_CENTER)
         ? false
         : local3_1_m0c580ae4ebe6d60e.isFaceSturdy(arg0_m0c580ae4ebe6d60e, arg1_m0c580ae4ebe6d60e, arg2_m0c580ae4ebe6d60e, SupportType.CENTER);
   }

   public boolean dropFromExplosion(Explosion arg0_m01924f3cc61ed730) {
      return true;
   }

   protected final void registerDefaultState(BlockState arg0_md44f98b4ca0e23eb) {
      this.defaultBlockState = arg0_md44f98b4ca0e23eb;
   }

   public void playerDestroy(
      Level arg0_mddf36bcf246567e7,
      Player arg1_mddf36bcf246567e7,
      BlockPos arg2_mddf36bcf246567e7,
      BlockState arg3_mddf36bcf246567e7,
      @Nullable BlockEntity arg4_mddf36bcf246567e7,
      ItemStack arg5_mddf36bcf246567e7
   ) {
      arg1_mddf36bcf246567e7.awardStat(Stats.BLOCK_MINED.get(this));
      arg1_mddf36bcf246567e7.causeFoodExhaustion(0.005F);
      dropResources(
         arg3_mddf36bcf246567e7, arg0_mddf36bcf246567e7, arg2_mddf36bcf246567e7, arg4_mddf36bcf246567e7, arg1_mddf36bcf246567e7, arg5_mddf36bcf246567e7
      );
   }

   public void setPlacedBy(
      Level arg0_m850ae104907f16fc,
      BlockPos arg1_m850ae104907f16fc,
      BlockState arg2_m850ae104907f16fc,
      @Nullable LivingEntity arg3_m850ae104907f16fc,
      ItemStack arg4_m850ae104907f16fc
   ) {
   }

   record ShapePairKey(VoxelShape first, VoxelShape second) {
      @Override
      public int hashCode() {
         return System.identityHashCode(this.first) * 31 + System.identityHashCode(this.second);
      }

      @Override
      public boolean equals(Object var1) {
         return var1 instanceof Block.ShapePairKey var2 && this.first == var2.first && this.second == var2.second;
      }
   }
}
