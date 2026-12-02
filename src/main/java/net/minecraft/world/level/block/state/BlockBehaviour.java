package net.minecraft.world.level.block.state;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.resources.DependantName;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class BlockBehaviour implements FeatureElement {
   protected static final Direction[] UPDATE_SHAPE_ORDER = new Direction[]{
      Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP
   };
   protected final boolean hasCollision;
   protected final float explosionResistance;
   protected final boolean isRandomlyTicking;
   protected final SoundType soundType;
   protected final float friction;
   protected final float speedFactor;
   protected final float jumpFactor;
   protected final boolean dynamicShape;
   protected final FeatureFlagSet requiredFeatures;
   protected final BlockBehaviour.Properties properties;
   protected final Optional<ResourceKey<LootTable>> drops;
   protected final String descriptionId;

   public final String getDescriptionId() {
      return this.descriptionId;
   }

   protected boolean isRandomlyTicking(BlockState arg0_md5c73730182f42df) {
      return this.isRandomlyTicking;
   }

   @Override
   public FeatureFlagSet requiredFeatures() {
      return this.requiredFeatures;
   }

   protected static <B extends Block> RecordCodecBuilder<B, BlockBehaviour.Properties> propertiesCodec() {
      return BlockBehaviour.Properties.CODEC.fieldOf("properties").forGetter(BlockBehaviour::properties);
   }

   protected InteractionResult useWithoutItem(
      BlockState arg0_m5527b41ca3229392,
      Level arg1_m5527b41ca3229392,
      BlockPos arg2_m5527b41ca3229392,
      Player arg3_m5527b41ca3229392,
      BlockHitResult arg4_m5527b41ca3229392
   ) {
      return InteractionResult.PASS;
   }

   protected BlockState mirror(BlockState arg0_m6da0109b8310a479, Mirror arg1_m6da0109b8310a479) {
      return arg0_m6da0109b8310a479;
   }

   protected InteractionResult useItemOn(
      ItemStack arg0_m2411b6db69c60d1a,
      BlockState arg1_m2411b6db69c60d1a,
      Level arg2_m2411b6db69c60d1a,
      BlockPos arg3_m2411b6db69c60d1a,
      Player arg4_m2411b6db69c60d1a,
      InteractionHand arg5_m2411b6db69c60d1a,
      BlockHitResult arg6_m2411b6db69c60d1a
   ) {
      return InteractionResult.TRY_WITH_EMPTY_HAND;
   }

   public static <B extends Block> MapCodec<B> simpleCodec(Function<BlockBehaviour.Properties, B> arg0_m9ae38e364953be25) {
      return RecordCodecBuilder.mapCodec(
         arg1_m31edcebd7a0eace3 -> arg1_m31edcebd7a0eace3.group(propertiesCodec()).apply(arg1_m31edcebd7a0eace3, arg0_m9ae38e364953be25)
      );
   }

   protected boolean useShapeForLightOcclusion(BlockState arg0_m2483abe2232bd908) {
      return false;
   }

   protected void updateIndirectNeighbourShapes(
      BlockState arg0_m6b0b49645f6b79af,
      LevelAccessor arg1_m6b0b49645f6b79af,
      BlockPos arg2_m6b0b49645f6b79af,
      int arg3_m6b0b49645f6b79af,
      int arg4_m6b0b49645f6b79af
   ) {
   }

   protected int getAnalogOutputSignal(BlockState arg0_mf8874095de5d2e29, Level arg1_mf8874095de5d2e29, BlockPos arg2_mf8874095de5d2e29) {
      return 0;
   }

   protected boolean triggerEvent(
      BlockState arg0_m3cc69ffd3b3dc43e, Level arg1_m3cc69ffd3b3dc43e, BlockPos arg2_m3cc69ffd3b3dc43e, int arg3_m3cc69ffd3b3dc43e, int arg4_m3cc69ffd3b3dc43e
   ) {
      return false;
   }

   protected float getMaxHorizontalOffset() {
      return 0.25F;
   }

   protected boolean canSurvive(BlockState arg0_m40e887519019a060, LevelReader arg1_m40e887519019a060, BlockPos arg2_m40e887519019a060) {
      return true;
   }

   protected float getMaxVerticalOffset() {
      return 0.2F;
   }

   public BlockBehaviour(BlockBehaviour.Properties arg0_m84633b7f47009b83) {
      this.hasCollision = arg0_m84633b7f47009b83.hasCollision;
      this.drops = arg0_m84633b7f47009b83.effectiveDrops();
      this.descriptionId = arg0_m84633b7f47009b83.effectiveDescriptionId();
      this.explosionResistance = arg0_m84633b7f47009b83.explosionResistance;
      this.isRandomlyTicking = arg0_m84633b7f47009b83.isRandomlyTicking;
      this.soundType = arg0_m84633b7f47009b83.soundType;
      this.friction = arg0_m84633b7f47009b83.friction;
      this.speedFactor = arg0_m84633b7f47009b83.speedFactor;
      this.jumpFactor = arg0_m84633b7f47009b83.jumpFactor;
      this.dynamicShape = arg0_m84633b7f47009b83.dynamicShape;
      this.requiredFeatures = arg0_m84633b7f47009b83.requiredFeatures;
      this.properties = arg0_m84633b7f47009b83;
   }

   protected void onProjectileHit(
      Level arg0_md1d55de6f875c5e6, BlockState arg1_md1d55de6f875c5e6, BlockHitResult arg2_md1d55de6f875c5e6, Projectile arg3_md1d55de6f875c5e6
   ) {
   }

   protected FluidState getFluidState(BlockState arg0_m20eabd687b5282db) {
      return Fluids.EMPTY.defaultFluidState();
   }

   protected float getShadeBrightness(BlockState arg0_m85274375413f4c05, BlockGetter arg1_m85274375413f4c05, BlockPos arg2_m85274375413f4c05) {
      return arg0_m85274375413f4c05.isCollisionShapeFullBlock(arg1_m85274375413f4c05, arg2_m85274375413f4c05) ? 0.2F : 1.0F;
   }

   protected void tick(
      BlockState arg0_mae9cb95136b11db2, ServerLevel arg1_mae9cb95136b11db2, BlockPos arg2_mae9cb95136b11db2, RandomSource arg3_mae9cb95136b11db2
   ) {
   }

   protected boolean propagatesSkylightDown(BlockState arg0_m0d8fb2bf7122cd9a) {
      return !Block.isShapeFullBlock(arg0_m0d8fb2bf7122cd9a.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO))
         && arg0_m0d8fb2bf7122cd9a.getFluidState().isEmpty();
   }

   protected SoundType getSoundType(BlockState arg0_m46d2df25233ebfec) {
      return this.soundType;
   }

   protected void onRemove(
      BlockState arg0_me165e09dd34f3a18,
      Level arg1_me165e09dd34f3a18,
      BlockPos arg2_me165e09dd34f3a18,
      BlockState arg3_me165e09dd34f3a18,
      boolean arg4_me165e09dd34f3a18
   ) {
      if (arg0_me165e09dd34f3a18.hasBlockEntity() && !arg0_me165e09dd34f3a18.is(arg3_me165e09dd34f3a18.getBlock())) {
         arg1_me165e09dd34f3a18.removeBlockEntity(arg2_me165e09dd34f3a18);
      }
   }

   protected ItemStack getCloneItemStack(
      LevelReader arg0_m1158d274121ea8a7, BlockPos arg1_m1158d274121ea8a7, BlockState arg2_m1158d274121ea8a7, boolean arg3_m1158d274121ea8a7
   ) {
      return new ItemStack(this.asItem());
   }

   public abstract Item asItem();

   protected boolean hasAnalogOutputSignal(BlockState arg0_mee99b3e4ba522708) {
      return false;
   }

   protected void spawnAfterBreak(
      BlockState arg0_m5a971634f402bef2,
      ServerLevel arg1_m5a971634f402bef2,
      BlockPos arg2_m5a971634f402bef2,
      ItemStack arg3_m5a971634f402bef2,
      boolean arg4_m5a971634f402bef2
   ) {
   }

   protected void entityInside(BlockState arg0_me558fa9de7840a80, Level arg1_me558fa9de7840a80, BlockPos arg2_me558fa9de7840a80, Entity arg3_me558fa9de7840a80) {
   }

   protected VoxelShape getBlockSupportShape(BlockState arg0_m093ab32da4f8120d, BlockGetter arg1_m093ab32da4f8120d, BlockPos arg2_m093ab32da4f8120d) {
      return this.getCollisionShape(arg0_m093ab32da4f8120d, arg1_m093ab32da4f8120d, arg2_m093ab32da4f8120d, CollisionContext.empty());
   }

   protected VoxelShape getInteractionShape(BlockState arg0_m076b4a4d1cf4dce3, BlockGetter arg1_m076b4a4d1cf4dce3, BlockPos arg2_m076b4a4d1cf4dce3) {
      return Shapes.empty();
   }

   protected VoxelShape getVisualShape(
      BlockState arg0_m5d3ade08b540b038, BlockGetter arg1_m5d3ade08b540b038, BlockPos arg2_m5d3ade08b540b038, CollisionContext arg3_m5d3ade08b540b038
   ) {
      return this.getCollisionShape(arg0_m5d3ade08b540b038, arg1_m5d3ade08b540b038, arg2_m5d3ade08b540b038, arg3_m5d3ade08b540b038);
   }

   protected abstract Block asBlock();

   protected long getSeed(BlockState arg0_m5a1521a390b51b15, BlockPos arg1_m5a1521a390b51b15) {
      return Mth.getSeed(arg1_m5a1521a390b51b15);
   }

   protected int getSignal(
      BlockState arg0_mbf651691fec1bc69, BlockGetter arg1_mbf651691fec1bc69, BlockPos arg2_mbf651691fec1bc69, Direction arg3_mbf651691fec1bc69
   ) {
      return 0;
   }

   protected VoxelShape getOcclusionShape(BlockState arg0_m23fcb5b71f4dcafd) {
      return arg0_m23fcb5b71f4dcafd.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
   }

   protected RenderShape getRenderShape(BlockState arg0_maa0f9cb58d066439) {
      return RenderShape.MODEL;
   }

   protected VoxelShape getEntityInsideCollisionShape(BlockState arg0_mf4dc4444930df86b, Level arg1_mf4dc4444930df86b, BlockPos arg2_mf4dc4444930df86b) {
      return Shapes.block();
   }

   protected abstract MapCodec<? extends Block> codec();

   protected BlockState rotate(BlockState arg0_m7f5c80b3200437b5, Rotation arg1_m7f5c80b3200437b5) {
      return arg0_m7f5c80b3200437b5;
   }

   protected VoxelShape getCollisionShape(
      BlockState arg0_m5fbc873dd55ef4c5, BlockGetter arg1_m5fbc873dd55ef4c5, BlockPos arg2_m5fbc873dd55ef4c5, CollisionContext arg3_m5fbc873dd55ef4c5
   ) {
      return this.hasCollision ? arg0_m5fbc873dd55ef4c5.getShape(arg1_m5fbc873dd55ef4c5, arg2_m5fbc873dd55ef4c5) : Shapes.empty();
   }

   public float defaultDestroyTime() {
      return this.properties.destroyTime;
   }

   protected boolean isCollisionShapeFullBlock(BlockState arg0_mad1b784b0bb56c65, BlockGetter arg1_mad1b784b0bb56c65, BlockPos arg2_mad1b784b0bb56c65) {
      return Block.isShapeFullBlock(arg0_mad1b784b0bb56c65.getCollisionShape(arg1_mad1b784b0bb56c65, arg2_mad1b784b0bb56c65));
   }

   protected void onPlace(
      BlockState arg0_m5ccc890bd05caec0,
      Level arg1_m5ccc890bd05caec0,
      BlockPos arg2_m5ccc890bd05caec0,
      BlockState arg3_m5ccc890bd05caec0,
      boolean arg4_m5ccc890bd05caec0
   ) {
   }

   public BlockBehaviour.Properties properties() {
      return this.properties;
   }

   @Nullable
   protected MenuProvider getMenuProvider(BlockState arg0_m54ce688de692a347, Level arg1_m54ce688de692a347, BlockPos arg2_m54ce688de692a347) {
      return null;
   }

   protected List<ItemStack> getDrops(BlockState arg0_mdb429fc70280b670, LootParams.Builder arg1_mdb429fc70280b670) {
      if (this.drops.isEmpty()) {
         return Collections.emptyList();
      }

      LootParams local3_2_mdb429fc70280b670 = arg1_mdb429fc70280b670.withParameter(LootContextParams.BLOCK_STATE, arg0_mdb429fc70280b670)
         .create(LootContextParamSets.BLOCK);
      ServerLevel local4_3_mdb429fc70280b670 = local3_2_mdb429fc70280b670.getLevel();
      LootTable local5_4_mdb429fc70280b670 = local4_3_mdb429fc70280b670.getServer().reloadableRegistries().getLootTable(this.drops.get());
      return local5_4_mdb429fc70280b670.getRandomItems(local3_2_mdb429fc70280b670);
   }

   protected boolean skipRendering(BlockState arg0_mc35b528f5f9b27c9, BlockState arg1_mc35b528f5f9b27c9, Direction arg2_mc35b528f5f9b27c9) {
      return false;
   }

   protected BlockState updateShape(
      BlockState arg0_m5356117ca42ae98f,
      LevelReader arg1_m5356117ca42ae98f,
      ScheduledTickAccess arg2_m5356117ca42ae98f,
      BlockPos arg3_m5356117ca42ae98f,
      Direction arg4_m5356117ca42ae98f,
      BlockPos arg5_m5356117ca42ae98f,
      BlockState arg6_m5356117ca42ae98f,
      RandomSource arg7_m5356117ca42ae98f
   ) {
      return arg0_m5356117ca42ae98f;
   }

   public final Optional<ResourceKey<LootTable>> getLootTable() {
      return this.drops;
   }

   protected boolean isSignalSource(BlockState arg0_mbc878bc9f2ff4e60) {
      return false;
   }

   protected int getLightBlock(BlockState arg0_m54b51862ff00ff37) {
      if (arg0_m54b51862ff00ff37.isSolidRender()) {
         return 15;
      } else {
         return arg0_m54b51862ff00ff37.propagatesSkylightDown() ? 0 : 1;
      }
   }

   protected VoxelShape getShape(
      BlockState arg0_mf4eda47bc09b7ac8, BlockGetter arg1_mf4eda47bc09b7ac8, BlockPos arg2_mf4eda47bc09b7ac8, CollisionContext arg3_mf4eda47bc09b7ac8
   ) {
      return Shapes.block();
   }

   protected void attack(BlockState arg0_m275f18c30e5a54bc, Level arg1_m275f18c30e5a54bc, BlockPos arg2_m275f18c30e5a54bc, Player arg3_m275f18c30e5a54bc) {
   }

   protected void randomTick(
      BlockState arg0_me210df7b9c41d5e6, ServerLevel arg1_me210df7b9c41d5e6, BlockPos arg2_me210df7b9c41d5e6, RandomSource arg3_me210df7b9c41d5e6
   ) {
   }

   protected int getDirectSignal(
      BlockState arg0_m8fe8cf34ab9062ef, BlockGetter arg1_m8fe8cf34ab9062ef, BlockPos arg2_m8fe8cf34ab9062ef, Direction arg3_m8fe8cf34ab9062ef
   ) {
      return 0;
   }

   protected void neighborChanged(
      BlockState arg0_m5989aa1e91383cca,
      Level arg1_m5989aa1e91383cca,
      BlockPos arg2_m5989aa1e91383cca,
      Block arg3_m5989aa1e91383cca,
      @Nullable Orientation arg4_m5989aa1e91383cca,
      boolean arg5_m5989aa1e91383cca
   ) {
   }

   public MapColor defaultMapColor() {
      return this.properties.mapColor.apply(this.asBlock().defaultBlockState());
   }

   protected boolean isPathfindable(BlockState arg0_mc7ff0fcc4c7f18a4, PathComputationType arg1_mc7ff0fcc4c7f18a4) {
      switch (arg1_mc7ff0fcc4c7f18a4) {
         case LAND:
            return !arg0_mc7ff0fcc4c7f18a4.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
         case WATER:
            return arg0_mc7ff0fcc4c7f18a4.getFluidState().is(FluidTags.WATER);
         case AIR:
            return !arg0_mc7ff0fcc4c7f18a4.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
         default:
            return false;
      }
   }

   protected boolean canBeReplaced(BlockState arg0_m2784704cca2266b7, Fluid arg1_m2784704cca2266b7) {
      return arg0_m2784704cca2266b7.canBeReplaced() || !arg0_m2784704cca2266b7.isSolid();
   }

   protected void onExplosionHit(
      BlockState arg0_m1d68f60b2321d5f8,
      ServerLevel arg1_m1d68f60b2321d5f8,
      BlockPos arg2_m1d68f60b2321d5f8,
      Explosion arg3_m1d68f60b2321d5f8,
      BiConsumer<ItemStack, BlockPos> arg4_m1d68f60b2321d5f8
   ) {
      if (!arg0_m1d68f60b2321d5f8.isAir() && arg3_m1d68f60b2321d5f8.getBlockInteraction() != Explosion.BlockInteraction.TRIGGER_BLOCK) {
         Block local6_1_m1d68f60b2321d5f8 = arg0_m1d68f60b2321d5f8.getBlock();
         boolean local7_2_m1d68f60b2321d5f8 = arg3_m1d68f60b2321d5f8.getIndirectSourceEntity() instanceof Player;
         if (local6_1_m1d68f60b2321d5f8.dropFromExplosion(arg3_m1d68f60b2321d5f8)) {
            BlockEntity local8_5_m1d68f60b2321d5f8 = arg0_m1d68f60b2321d5f8.hasBlockEntity()
               ? arg1_m1d68f60b2321d5f8.getBlockEntity(arg2_m1d68f60b2321d5f8)
               : null;
            LootParams.Builder local9_6_m1d68f60b2321d5f8 = new LootParams.Builder(arg1_m1d68f60b2321d5f8)
               .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(arg2_m1d68f60b2321d5f8))
               .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
               .withOptionalParameter(LootContextParams.BLOCK_ENTITY, local8_5_m1d68f60b2321d5f8)
               .withOptionalParameter(LootContextParams.THIS_ENTITY, arg3_m1d68f60b2321d5f8.getDirectSourceEntity());
            if (arg3_m1d68f60b2321d5f8.getBlockInteraction() == Explosion.BlockInteraction.DESTROY_WITH_DECAY) {
               local9_6_m1d68f60b2321d5f8.withParameter(LootContextParams.EXPLOSION_RADIUS, arg3_m1d68f60b2321d5f8.radius());
            }

            arg0_m1d68f60b2321d5f8.spawnAfterBreak(arg1_m1d68f60b2321d5f8, arg2_m1d68f60b2321d5f8, ItemStack.EMPTY, local7_2_m1d68f60b2321d5f8);
            arg0_m1d68f60b2321d5f8.getDrops(local9_6_m1d68f60b2321d5f8)
               .forEach(arg2_mc79ce6999aa8c4c1 -> arg4_m1d68f60b2321d5f8.accept(arg2_mc79ce6999aa8c4c1, arg2_m1d68f60b2321d5f8));
         }

         arg1_m1d68f60b2321d5f8.setBlock(arg2_m1d68f60b2321d5f8, Blocks.AIR.defaultBlockState(), 3);
         local6_1_m1d68f60b2321d5f8.wasExploded(arg1_m1d68f60b2321d5f8, arg2_m1d68f60b2321d5f8, arg3_m1d68f60b2321d5f8);
      }
   }

   protected boolean canBeReplaced(BlockState arg0_md4ef77a4e98e123b, BlockPlaceContext arg1_md4ef77a4e98e123b) {
      return arg0_md4ef77a4e98e123b.canBeReplaced()
         && (arg1_md4ef77a4e98e123b.getItemInHand().isEmpty() || !arg1_md4ef77a4e98e123b.getItemInHand().is(this.asItem()));
   }

   protected float getDestroyProgress(
      BlockState arg0_m9d0bc1690633c750, Player arg1_m9d0bc1690633c750, BlockGetter arg2_m9d0bc1690633c750, BlockPos arg3_m9d0bc1690633c750
   ) {
      float local5_1_m9d0bc1690633c750 = arg0_m9d0bc1690633c750.getDestroySpeed(arg2_m9d0bc1690633c750, arg3_m9d0bc1690633c750);
      if (local5_1_m9d0bc1690633c750 == -1.0F) {
         return 0.0F;
      }

      int local6_5_m9d0bc1690633c750 = arg1_m9d0bc1690633c750.hasCorrectToolForDrops(arg0_m9d0bc1690633c750) ? 30 : 100;
      return arg1_m9d0bc1690633c750.getDestroySpeed(arg0_m9d0bc1690633c750) / local5_1_m9d0bc1690633c750 / local6_5_m9d0bc1690633c750;
   }

   public abstract static class BlockStateBase extends StateHolder<Block, BlockState> {
      private static final Direction[] DIRECTIONS = Direction.values();
      private static final VoxelShape[] EMPTY_OCCLUSION_SHAPES = Util.make(
         new VoxelShape[DIRECTIONS.length], arg0_m1027b0449dbb64ca -> Arrays.fill(arg0_m1027b0449dbb64ca, Shapes.empty())
      );
      private static final VoxelShape[] FULL_BLOCK_OCCLUSION_SHAPES = Util.make(
         new VoxelShape[DIRECTIONS.length], arg0_mde03ee501ac68c3b -> Arrays.fill(arg0_mde03ee501ac68c3b, Shapes.block())
      );
      private final int lightEmission;
      private final boolean useShapeForLightOcclusion;
      private final boolean isAir;
      private final boolean ignitedByLava;
      @Deprecated
      private final boolean liquid;
      @Deprecated
      private boolean legacySolid;
      private final PushReaction pushReaction;
      private final MapColor mapColor;
      private final float destroySpeed;
      private final boolean requiresCorrectToolForDrops;
      private final boolean canOcclude;
      private final BlockBehaviour.StatePredicate isRedstoneConductor;
      private final BlockBehaviour.StatePredicate isSuffocating;
      private final BlockBehaviour.StatePredicate isViewBlocking;
      private final BlockBehaviour.StatePredicate hasPostProcess;
      private final BlockBehaviour.StatePredicate emissiveRendering;
      @Nullable
      private final BlockBehaviour.OffsetFunction offsetFunction;
      private final boolean spawnTerrainParticles;
      private final NoteBlockInstrument instrument;
      private final boolean replaceable;
      @Nullable
      private BlockBehaviour.BlockStateBase.Cache cache;
      private FluidState fluidState = Fluids.EMPTY.defaultFluidState();
      private boolean isRandomlyTicking;
      private boolean solidRender;
      private VoxelShape occlusionShape;
      private VoxelShape[] occlusionShapesByFace;
      private boolean propagatesSkylightDown;
      private int lightBlock;

      public boolean emissiveRendering(BlockGetter arg0_m446de13392e2af46, BlockPos arg1_m446de13392e2af46) {
         return this.emissiveRendering.test(this.asState(), arg0_m446de13392e2af46, arg1_m446de13392e2af46);
      }

      public VoxelShape getShape(BlockGetter arg0_me15565d7301126a6, BlockPos arg1_me15565d7301126a6, CollisionContext arg2_me15565d7301126a6) {
         return this.getBlock().getShape(this.asState(), arg0_me15565d7301126a6, arg1_me15565d7301126a6, arg2_me15565d7301126a6);
      }

      public boolean propagatesSkylightDown() {
         return this.propagatesSkylightDown;
      }

      public void randomTick(ServerLevel arg0_m13f90dafbff0d507, BlockPos arg1_m13f90dafbff0d507, RandomSource arg2_m13f90dafbff0d507) {
         this.getBlock().randomTick(this.asState(), arg0_m13f90dafbff0d507, arg1_m13f90dafbff0d507, arg2_m13f90dafbff0d507);
      }

      public List<ItemStack> getDrops(LootParams.Builder arg0_me28b51e03d372c8e) {
         return this.getBlock().getDrops(this.asState(), arg0_me28b51e03d372c8e);
      }

      public Vec3 getOffset(BlockPos arg0_m4e4c2e665558b6b4) {
         BlockBehaviour.OffsetFunction local2_1_m4e4c2e665558b6b4 = this.offsetFunction;
         return local2_1_m4e4c2e665558b6b4 != null ? local2_1_m4e4c2e665558b6b4.evaluate(this.asState(), arg0_m4e4c2e665558b6b4) : Vec3.ZERO;
      }

      public void initCache() {
         this.fluidState = this.owner.getFluidState(this.asState());
         this.isRandomlyTicking = this.owner.isRandomlyTicking(this.asState());
         if (!this.getBlock().hasDynamicShape()) {
            this.cache = new BlockBehaviour.BlockStateBase.Cache(this.asState());
         }

         this.legacySolid = this.calculateSolid();
         this.occlusionShape = this.canOcclude ? this.owner.getOcclusionShape(this.asState()) : Shapes.empty();
         this.solidRender = Block.isShapeFullBlock(this.occlusionShape);
         if (this.occlusionShape.isEmpty()) {
            this.occlusionShapesByFace = EMPTY_OCCLUSION_SHAPES;
         } else if (this.solidRender) {
            this.occlusionShapesByFace = FULL_BLOCK_OCCLUSION_SHAPES;
         } else {
            this.occlusionShapesByFace = new VoxelShape[DIRECTIONS.length];

            for (Direction local4_7_mb1894939c7c2bd50 : DIRECTIONS) {
               this.occlusionShapesByFace[local4_7_mb1894939c7c2bd50.ordinal()] = this.occlusionShape.getFaceShape(local4_7_mb1894939c7c2bd50);
            }
         }

         this.propagatesSkylightDown = this.owner.propagatesSkylightDown(this.asState());
         this.lightBlock = this.owner.getLightBlock(this.asState());
      }

      public void spawnAfterBreak(
         ServerLevel arg0_mbc3c701d6392edce, BlockPos arg1_mbc3c701d6392edce, ItemStack arg2_mbc3c701d6392edce, boolean arg3_mbc3c701d6392edce
      ) {
         this.getBlock().spawnAfterBreak(this.asState(), arg0_mbc3c701d6392edce, arg1_mbc3c701d6392edce, arg2_mbc3c701d6392edce, arg3_mbc3c701d6392edce);
      }

      public RenderShape getRenderShape() {
         return this.getBlock().getRenderShape(this.asState());
      }

      public InteractionResult useWithoutItem(Level arg0_m2abb32ae5f1b554e, Player arg1_m2abb32ae5f1b554e, BlockHitResult arg2_m2abb32ae5f1b554e) {
         return this.getBlock()
            .useWithoutItem(this.asState(), arg0_m2abb32ae5f1b554e, arg2_m2abb32ae5f1b554e.getBlockPos(), arg1_m2abb32ae5f1b554e, arg2_m2abb32ae5f1b554e);
      }

      public VoxelShape getFaceOcclusionShape(Direction arg0_ma6a7d38e8b1de31f) {
         return this.occlusionShapesByFace[arg0_ma6a7d38e8b1de31f.ordinal()];
      }

      @Deprecated
      public boolean blocksMotion() {
         Block local1_1_m1fd87f389ed7fcb4 = this.getBlock();
         return local1_1_m1fd87f389ed7fcb4 != Blocks.COBWEB && local1_1_m1fd87f389ed7fcb4 != Blocks.BAMBOO_SAPLING && this.isSolid();
      }

      public boolean is(ResourceKey<Block> arg0_m660ed4d06f9efa65) {
         return this.getBlock().builtInRegistryHolder().is(arg0_m660ed4d06f9efa65);
      }

      public void onRemove(Level arg0_m851c9922aa62c236, BlockPos arg1_m851c9922aa62c236, BlockState arg2_m851c9922aa62c236, boolean arg3_m851c9922aa62c236) {
         this.getBlock().onRemove(this.asState(), arg0_m851c9922aa62c236, arg1_m851c9922aa62c236, arg2_m851c9922aa62c236, arg3_m851c9922aa62c236);
      }

      public boolean isFaceSturdy(
         BlockGetter arg0_mc0a89613f77f8112, BlockPos arg1_mc0a89613f77f8112, Direction arg2_mc0a89613f77f8112, SupportType arg3_mc0a89613f77f8112
      ) {
         return this.cache != null
            ? this.cache.isFaceSturdy(arg2_mc0a89613f77f8112, arg3_mc0a89613f77f8112)
            : arg3_mc0a89613f77f8112.isSupporting(this.asState(), arg0_mc0a89613f77f8112, arg1_mc0a89613f77f8112, arg2_mc0a89613f77f8112);
      }

      public boolean is(TagKey<Block> arg0_mb84da1c91a51c0d0, Predicate<BlockBehaviour.BlockStateBase> arg1_mb84da1c91a51c0d0) {
         return this.is(arg0_mb84da1c91a51c0d0) && arg1_mb84da1c91a51c0d0.test(this);
      }

      public Block getBlock() {
         return this.owner;
      }

      public long getSeed(BlockPos arg0_m22fd4ef1d4410a4f) {
         return this.getBlock().getSeed(this.asState(), arg0_m22fd4ef1d4410a4f);
      }

      public boolean hasLargeCollisionShape() {
         return this.cache == null || this.cache.largeCollisionShape;
      }

      public float getShadeBrightness(BlockGetter arg0_m245dd2a145b0c596, BlockPos arg1_m245dd2a145b0c596) {
         return this.getBlock().getShadeBrightness(this.asState(), arg0_m245dd2a145b0c596, arg1_m245dd2a145b0c596);
      }

      public ItemStack getCloneItemStack(LevelReader arg0_m951cbb723cbcf21c, BlockPos arg1_m951cbb723cbcf21c, boolean arg2_m951cbb723cbcf21c) {
         return this.getBlock().getCloneItemStack(arg0_m951cbb723cbcf21c, arg1_m951cbb723cbcf21c, this.asState(), arg2_m951cbb723cbcf21c);
      }

      public FluidState getFluidState() {
         return this.fluidState;
      }

      public boolean isAir() {
         return this.isAir;
      }

      public int getSignal(BlockGetter arg0_m9385e6482afb9d78, BlockPos arg1_m9385e6482afb9d78, Direction arg2_m9385e6482afb9d78) {
         return this.getBlock().getSignal(this.asState(), arg0_m9385e6482afb9d78, arg1_m9385e6482afb9d78, arg2_m9385e6482afb9d78);
      }

      public void attack(Level arg0_m358b0bf1fa1c1d92, BlockPos arg1_m358b0bf1fa1c1d92, Player arg2_m358b0bf1fa1c1d92) {
         this.getBlock().attack(this.asState(), arg0_m358b0bf1fa1c1d92, arg1_m358b0bf1fa1c1d92, arg2_m358b0bf1fa1c1d92);
      }

      public boolean isSolidRender() {
         return this.solidRender;
      }

      public boolean ignitedByLava() {
         return this.ignitedByLava;
      }

      public boolean isViewBlocking(BlockGetter arg0_m92946815997c223d, BlockPos arg1_m92946815997c223d) {
         return this.isViewBlocking.test(this.asState(), arg0_m92946815997c223d, arg1_m92946815997c223d);
      }

      @Nullable
      public MenuProvider getMenuProvider(Level arg0_mfd29e8bf43c5ad70, BlockPos arg1_mfd29e8bf43c5ad70) {
         return this.getBlock().getMenuProvider(this.asState(), arg0_mfd29e8bf43c5ad70, arg1_mfd29e8bf43c5ad70);
      }

      public boolean shouldSpawnTerrainParticles() {
         return this.spawnTerrainParticles;
      }

      public boolean isRedstoneConductor(BlockGetter arg0_m22efdc9fcac90aa7, BlockPos arg1_m22efdc9fcac90aa7) {
         return this.isRedstoneConductor.test(this.asState(), arg0_m22efdc9fcac90aa7, arg1_m22efdc9fcac90aa7);
      }

      public VoxelShape getVisualShape(BlockGetter arg0_m2b676df3a183b263, BlockPos arg1_m2b676df3a183b263, CollisionContext arg2_m2b676df3a183b263) {
         return this.getBlock().getVisualShape(this.asState(), arg0_m2b676df3a183b263, arg1_m2b676df3a183b263, arg2_m2b676df3a183b263);
      }

      public int getLightBlock() {
         return this.lightBlock;
      }

      public boolean isRandomlyTicking() {
         return this.isRandomlyTicking;
      }

      public boolean hasAnalogOutputSignal() {
         return this.getBlock().hasAnalogOutputSignal(this.asState());
      }

      public VoxelShape getShape(BlockGetter arg0_m05a37ecdba8bd5dc, BlockPos arg1_m05a37ecdba8bd5dc) {
         return this.getShape(arg0_m05a37ecdba8bd5dc, arg1_m05a37ecdba8bd5dc, CollisionContext.empty());
      }

      public void handleNeighborChanged(
         Level arg0_m7d0406109da05287,
         BlockPos arg1_m7d0406109da05287,
         Block arg2_m7d0406109da05287,
         @Nullable Orientation arg3_m7d0406109da05287,
         boolean arg4_m7d0406109da05287
      ) {
         DebugPackets.sendNeighborsUpdatePacket(arg0_m7d0406109da05287, arg1_m7d0406109da05287);
         this.getBlock()
            .neighborChanged(
               this.asState(), arg0_m7d0406109da05287, arg1_m7d0406109da05287, arg2_m7d0406109da05287, arg3_m7d0406109da05287, arg4_m7d0406109da05287
            );
      }

      private boolean calculateSolid() {
         if (this.owner.properties.forceSolidOn) {
            return true;
         }

         if (this.owner.properties.forceSolidOff) {
            return false;
         }

         if (this.cache == null) {
            return false;
         }

         VoxelShape local1_4_m0b7438fabde95fd4 = this.cache.collisionShape;
         if (local1_4_m0b7438fabde95fd4.isEmpty()) {
            return false;
         }

         AABB local2_6_m0b7438fabde95fd4 = local1_4_m0b7438fabde95fd4.bounds();
         return local2_6_m0b7438fabde95fd4.getSize() >= 0.7291666666666666 ? true : local2_6_m0b7438fabde95fd4.getYsize() >= 1.0;
      }

      public int getLightEmission() {
         return this.lightEmission;
      }

      public BlockState mirror(Mirror arg0_m9fbe6b17098c5e18) {
         return this.getBlock().mirror(this.asState(), arg0_m9fbe6b17098c5e18);
      }

      public boolean hasPostProcess(BlockGetter arg0_m960eea7e86052088, BlockPos arg1_m960eea7e86052088) {
         return this.hasPostProcess.test(this.asState(), arg0_m960eea7e86052088, arg1_m960eea7e86052088);
      }

      public void onExplosionHit(
         ServerLevel arg0_m505321c64f71fe30,
         BlockPos arg1_m505321c64f71fe30,
         Explosion arg2_m505321c64f71fe30,
         BiConsumer<ItemStack, BlockPos> arg3_m505321c64f71fe30
      ) {
         this.getBlock().onExplosionHit(this.asState(), arg0_m505321c64f71fe30, arg1_m505321c64f71fe30, arg2_m505321c64f71fe30, arg3_m505321c64f71fe30);
      }

      public boolean isSignalSource() {
         return this.getBlock().isSignalSource(this.asState());
      }

      public void onPlace(Level arg0_md0c1427163b98c76, BlockPos arg1_md0c1427163b98c76, BlockState arg2_md0c1427163b98c76, boolean arg3_md0c1427163b98c76) {
         this.getBlock().onPlace(this.asState(), arg0_md0c1427163b98c76, arg1_md0c1427163b98c76, arg2_md0c1427163b98c76, arg3_md0c1427163b98c76);
      }

      public boolean skipRendering(BlockState arg0_m05c7db105f2f486d, Direction arg1_m05c7db105f2f486d) {
         return this.getBlock().skipRendering(this.asState(), arg0_m05c7db105f2f486d, arg1_m05c7db105f2f486d);
      }

      public final boolean entityCanStandOn(BlockGetter arg0_m9ca0b877df13c09e, BlockPos arg1_m9ca0b877df13c09e, Entity arg2_m9ca0b877df13c09e) {
         return this.entityCanStandOnFace(arg0_m9ca0b877df13c09e, arg1_m9ca0b877df13c09e, arg2_m9ca0b877df13c09e, Direction.UP);
      }

      public PushReaction getPistonPushReaction() {
         return this.pushReaction;
      }

      public boolean canBeReplaced() {
         return this.replaceable;
      }

      public boolean triggerEvent(Level arg0_mdc848c43ceeb104e, BlockPos arg1_mdc848c43ceeb104e, int arg2_mdc848c43ceeb104e, int arg3_mdc848c43ceeb104e) {
         return this.getBlock().triggerEvent(this.asState(), arg0_mdc848c43ceeb104e, arg1_mdc848c43ceeb104e, arg2_mdc848c43ceeb104e, arg3_mdc848c43ceeb104e);
      }

      public BlockState rotate(Rotation arg0_ma2a7634799a3981d) {
         return this.getBlock().rotate(this.asState(), arg0_ma2a7634799a3981d);
      }

      public boolean is(TagKey<Block> arg0_m3476c44b9e14dce9) {
         return this.getBlock().builtInRegistryHolder().is(arg0_m3476c44b9e14dce9);
      }

      public Stream<TagKey<Block>> getTags() {
         return this.getBlock().builtInRegistryHolder().tags();
      }

      public boolean is(HolderSet<Block> arg0_m1dd4ecdd93691357) {
         return arg0_m1dd4ecdd93691357.contains(this.getBlock().builtInRegistryHolder());
      }

      public boolean canBeReplaced(Fluid arg0_m062224b7a96be59f) {
         return this.getBlock().canBeReplaced(this.asState(), arg0_m062224b7a96be59f);
      }

      public VoxelShape getBlockSupportShape(BlockGetter arg0_m77ffab30b756544b, BlockPos arg1_m77ffab30b756544b) {
         return this.getBlock().getBlockSupportShape(this.asState(), arg0_m77ffab30b756544b, arg1_m77ffab30b756544b);
      }

      public boolean is(Holder<Block> arg0_ma159de9ed76e082d) {
         return this.is(arg0_ma159de9ed76e082d.value());
      }

      public int getAnalogOutputSignal(Level arg0_m80651d081e9fd797, BlockPos arg1_m80651d081e9fd797) {
         return this.getBlock().getAnalogOutputSignal(this.asState(), arg0_m80651d081e9fd797, arg1_m80651d081e9fd797);
      }

      public NoteBlockInstrument instrument() {
         return this.instrument;
      }

      public float getDestroySpeed(BlockGetter arg0_m8eb1616959b8d8c4, BlockPos arg1_m8eb1616959b8d8c4) {
         return this.destroySpeed;
      }

      public InteractionResult useItemOn(
         ItemStack arg0_m287f00c8e5432064,
         Level arg1_m287f00c8e5432064,
         Player arg2_m287f00c8e5432064,
         InteractionHand arg3_m287f00c8e5432064,
         BlockHitResult arg4_m287f00c8e5432064
      ) {
         return this.getBlock()
            .useItemOn(
               arg0_m287f00c8e5432064,
               this.asState(),
               arg1_m287f00c8e5432064,
               arg4_m287f00c8e5432064.getBlockPos(),
               arg2_m287f00c8e5432064,
               arg3_m287f00c8e5432064,
               arg4_m287f00c8e5432064
            );
      }

      public final void updateIndirectNeighbourShapes(LevelAccessor arg0_m50a6ce294276caf5, BlockPos arg1_m50a6ce294276caf5, int arg2_m50a6ce294276caf5) {
         this.updateIndirectNeighbourShapes(arg0_m50a6ce294276caf5, arg1_m50a6ce294276caf5, arg2_m50a6ce294276caf5, 512);
      }

      public void entityInside(Level arg0_m742fd894ab8887ff, BlockPos arg1_m742fd894ab8887ff, Entity arg2_m742fd894ab8887ff) {
         this.getBlock().entityInside(this.asState(), arg0_m742fd894ab8887ff, arg1_m742fd894ab8887ff, arg2_m742fd894ab8887ff);
      }

      public boolean isPathfindable(PathComputationType arg0_m6f37075c47ef0553) {
         return this.getBlock().isPathfindable(this.asState(), arg0_m6f37075c47ef0553);
      }

      @Deprecated
      public boolean isSolid() {
         return this.legacySolid;
      }

      public boolean hasBlockEntity() {
         return this.getBlock() instanceof EntityBlock;
      }

      public VoxelShape getCollisionShape(BlockGetter arg0_m488fb6c40548e85f, BlockPos arg1_m488fb6c40548e85f, CollisionContext arg2_m488fb6c40548e85f) {
         return this.getBlock().getCollisionShape(this.asState(), arg0_m488fb6c40548e85f, arg1_m488fb6c40548e85f, arg2_m488fb6c40548e85f);
      }

      @Nullable
      public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level arg0_md45d940b99d78e89, BlockEntityType<T> arg1_md45d940b99d78e89) {
         return this.getBlock() instanceof EntityBlock
            ? ((EntityBlock)this.getBlock()).getTicker(arg0_md45d940b99d78e89, this.asState(), arg1_md45d940b99d78e89)
            : null;
      }

      @Deprecated
      public boolean liquid() {
         return this.liquid;
      }

      public boolean isSuffocating(BlockGetter arg0_m21e08e9f82a4c6ea, BlockPos arg1_m21e08e9f82a4c6ea) {
         return this.isSuffocating.test(this.asState(), arg0_m21e08e9f82a4c6ea, arg1_m21e08e9f82a4c6ea);
      }

      public SoundType getSoundType() {
         return this.getBlock().getSoundType(this.asState());
      }

      public boolean hasOffsetFunction() {
         return this.offsetFunction != null;
      }

      public VoxelShape getCollisionShape(BlockGetter arg0_m2df4e08d4483712b, BlockPos arg1_m2df4e08d4483712b) {
         return this.cache != null
            ? this.cache.collisionShape
            : this.getCollisionShape(arg0_m2df4e08d4483712b, arg1_m2df4e08d4483712b, CollisionContext.empty());
      }

      protected BlockStateBase(
         Block arg0_m012fe41075e14ddf, Reference2ObjectArrayMap<Property<?>, Comparable<?>> arg1_m012fe41075e14ddf, MapCodec<BlockState> arg2_m012fe41075e14ddf
      ) {
         super(arg0_m012fe41075e14ddf, arg1_m012fe41075e14ddf, arg2_m012fe41075e14ddf);
         BlockBehaviour.Properties local4_1_m012fe41075e14ddf = arg0_m012fe41075e14ddf.properties;
         this.lightEmission = local4_1_m012fe41075e14ddf.lightEmission.applyAsInt(this.asState());
         this.useShapeForLightOcclusion = arg0_m012fe41075e14ddf.useShapeForLightOcclusion(this.asState());
         this.isAir = local4_1_m012fe41075e14ddf.isAir;
         this.ignitedByLava = local4_1_m012fe41075e14ddf.ignitedByLava;
         this.liquid = local4_1_m012fe41075e14ddf.liquid;
         this.pushReaction = local4_1_m012fe41075e14ddf.pushReaction;
         this.mapColor = local4_1_m012fe41075e14ddf.mapColor.apply(this.asState());
         this.destroySpeed = local4_1_m012fe41075e14ddf.destroyTime;
         this.requiresCorrectToolForDrops = local4_1_m012fe41075e14ddf.requiresCorrectToolForDrops;
         this.canOcclude = local4_1_m012fe41075e14ddf.canOcclude;
         this.isRedstoneConductor = local4_1_m012fe41075e14ddf.isRedstoneConductor;
         this.isSuffocating = local4_1_m012fe41075e14ddf.isSuffocating;
         this.isViewBlocking = local4_1_m012fe41075e14ddf.isViewBlocking;
         this.hasPostProcess = local4_1_m012fe41075e14ddf.hasPostProcess;
         this.emissiveRendering = local4_1_m012fe41075e14ddf.emissiveRendering;
         this.offsetFunction = local4_1_m012fe41075e14ddf.offsetFunction;
         this.spawnTerrainParticles = local4_1_m012fe41075e14ddf.spawnTerrainParticles;
         this.instrument = local4_1_m012fe41075e14ddf.instrument;
         this.replaceable = local4_1_m012fe41075e14ddf.replaceable;
      }

      public int getDirectSignal(BlockGetter arg0_m6a7c215b9db5345c, BlockPos arg1_m6a7c215b9db5345c, Direction arg2_m6a7c215b9db5345c) {
         return this.getBlock().getDirectSignal(this.asState(), arg0_m6a7c215b9db5345c, arg1_m6a7c215b9db5345c, arg2_m6a7c215b9db5345c);
      }

      public void onProjectileHit(
         Level arg0_m3b988526fe6cdd06, BlockState arg1_m3b988526fe6cdd06, BlockHitResult arg2_m3b988526fe6cdd06, Projectile arg3_m3b988526fe6cdd06
      ) {
         this.getBlock().onProjectileHit(arg0_m3b988526fe6cdd06, arg1_m3b988526fe6cdd06, arg2_m3b988526fe6cdd06, arg3_m3b988526fe6cdd06);
      }

      public VoxelShape getInteractionShape(BlockGetter arg0_m9d51514363885b58, BlockPos arg1_m9d51514363885b58) {
         return this.getBlock().getInteractionShape(this.asState(), arg0_m9d51514363885b58, arg1_m9d51514363885b58);
      }

      public boolean useShapeForLightOcclusion() {
         return this.useShapeForLightOcclusion;
      }

      public void updateIndirectNeighbourShapes(
         LevelAccessor arg0_m48745d375fa63c04, BlockPos arg1_m48745d375fa63c04, int arg2_m48745d375fa63c04, int arg3_m48745d375fa63c04
      ) {
         this.getBlock()
            .updateIndirectNeighbourShapes(this.asState(), arg0_m48745d375fa63c04, arg1_m48745d375fa63c04, arg2_m48745d375fa63c04, arg3_m48745d375fa63c04);
      }

      public VoxelShape getEntityInsideCollisionShape(Level arg0_mc7c4dfd073b98c5b, BlockPos arg1_mc7c4dfd073b98c5b) {
         return this.getBlock().getEntityInsideCollisionShape(this.asState(), arg0_mc7c4dfd073b98c5b, arg1_mc7c4dfd073b98c5b);
      }

      public boolean requiresCorrectToolForDrops() {
         return this.requiresCorrectToolForDrops;
      }

      public boolean canSurvive(LevelReader arg0_m6853fb56e3588974, BlockPos arg1_m6853fb56e3588974) {
         return this.getBlock().canSurvive(this.asState(), arg0_m6853fb56e3588974, arg1_m6853fb56e3588974);
      }

      public float getDestroyProgress(Player arg0_m4e44e41adee68aed, BlockGetter arg1_m4e44e41adee68aed, BlockPos arg2_m4e44e41adee68aed) {
         return this.getBlock().getDestroyProgress(this.asState(), arg0_m4e44e41adee68aed, arg1_m4e44e41adee68aed, arg2_m4e44e41adee68aed);
      }

      public boolean canBeReplaced(BlockPlaceContext arg0_m825ed0b4fa19bc3b) {
         return this.getBlock().canBeReplaced(this.asState(), arg0_m825ed0b4fa19bc3b);
      }

      public final void updateNeighbourShapes(
         LevelAccessor arg0_m777becfe61b324c6, BlockPos arg1_m777becfe61b324c6, int arg2_m777becfe61b324c6, int arg3_m777becfe61b324c6
      ) {
         BlockPos.MutableBlockPos local5_1_m777becfe61b324c6 = new BlockPos.MutableBlockPos();

         for (Direction local9_3_m777becfe61b324c6 : BlockBehaviour.UPDATE_SHAPE_ORDER) {
            local5_1_m777becfe61b324c6.setWithOffset(arg1_m777becfe61b324c6, local9_3_m777becfe61b324c6);
            arg0_m777becfe61b324c6.neighborShapeChanged(
               local9_3_m777becfe61b324c6.getOpposite(),
               local5_1_m777becfe61b324c6,
               arg1_m777becfe61b324c6,
               this.asState(),
               arg2_m777becfe61b324c6,
               arg3_m777becfe61b324c6
            );
         }
      }

      public boolean isFaceSturdy(BlockGetter arg0_m7dea95524e5fab13, BlockPos arg1_m7dea95524e5fab13, Direction arg2_m7dea95524e5fab13) {
         return this.isFaceSturdy(arg0_m7dea95524e5fab13, arg1_m7dea95524e5fab13, arg2_m7dea95524e5fab13, SupportType.FULL);
      }

      public MapColor getMapColor(BlockGetter arg0_mbfda5c0740c1af54, BlockPos arg1_mbfda5c0740c1af54) {
         return this.mapColor;
      }

      public void tick(ServerLevel arg0_m8d3f98819c91b6e0, BlockPos arg1_m8d3f98819c91b6e0, RandomSource arg2_m8d3f98819c91b6e0) {
         this.getBlock().tick(this.asState(), arg0_m8d3f98819c91b6e0, arg1_m8d3f98819c91b6e0, arg2_m8d3f98819c91b6e0);
      }

      public VoxelShape getOcclusionShape() {
         return this.occlusionShape;
      }

      public boolean is(Block arg0_m186b92411a03512e) {
         return this.getBlock() == arg0_m186b92411a03512e;
      }

      public boolean isValidSpawn(BlockGetter arg0_mbfeaf932f53fd0c0, BlockPos arg1_mbfeaf932f53fd0c0, EntityType<?> arg2_mbfeaf932f53fd0c0) {
         return this.getBlock().properties.isValidSpawn.test(this.asState(), arg0_mbfeaf932f53fd0c0, arg1_mbfeaf932f53fd0c0, arg2_mbfeaf932f53fd0c0);
      }

      public Holder<Block> getBlockHolder() {
         return this.owner.builtInRegistryHolder();
      }

      public boolean canOcclude() {
         return this.canOcclude;
      }

      public boolean isCollisionShapeFullBlock(BlockGetter arg0_m7847ccd27d58578d, BlockPos arg1_m7847ccd27d58578d) {
         return this.cache != null
            ? this.cache.isCollisionShapeFullBlock
            : this.getBlock().isCollisionShapeFullBlock(this.asState(), arg0_m7847ccd27d58578d, arg1_m7847ccd27d58578d);
      }

      protected abstract BlockState asState();

      public final void updateNeighbourShapes(LevelAccessor arg0_md417f3db01644ceb, BlockPos arg1_md417f3db01644ceb, int arg2_md417f3db01644ceb) {
         this.updateNeighbourShapes(arg0_md417f3db01644ceb, arg1_md417f3db01644ceb, arg2_md417f3db01644ceb, 512);
      }

      public final boolean entityCanStandOnFace(
         BlockGetter arg0_m8ffbd0bdaa6743c9, BlockPos arg1_m8ffbd0bdaa6743c9, Entity arg2_m8ffbd0bdaa6743c9, Direction arg3_m8ffbd0bdaa6743c9
      ) {
         return Block.isFaceFull(
            this.getCollisionShape(arg0_m8ffbd0bdaa6743c9, arg1_m8ffbd0bdaa6743c9, CollisionContext.of(arg2_m8ffbd0bdaa6743c9)), arg3_m8ffbd0bdaa6743c9
         );
      }

      public BlockState updateShape(
         LevelReader arg0_mfe3cd63a288cf0e1,
         ScheduledTickAccess arg1_mfe3cd63a288cf0e1,
         BlockPos arg2_mfe3cd63a288cf0e1,
         Direction arg3_mfe3cd63a288cf0e1,
         BlockPos arg4_mfe3cd63a288cf0e1,
         BlockState arg5_mfe3cd63a288cf0e1,
         RandomSource arg6_mfe3cd63a288cf0e1
      ) {
         return this.getBlock()
            .updateShape(
               this.asState(),
               arg0_mfe3cd63a288cf0e1,
               arg1_mfe3cd63a288cf0e1,
               arg2_mfe3cd63a288cf0e1,
               arg3_mfe3cd63a288cf0e1,
               arg4_mfe3cd63a288cf0e1,
               arg5_mfe3cd63a288cf0e1,
               arg6_mfe3cd63a288cf0e1
            );
      }

      static final class Cache {
         private static final Direction[] DIRECTIONS = Direction.values();
         private static final int SUPPORT_TYPE_COUNT = SupportType.values().length;
         protected final VoxelShape collisionShape;
         protected final boolean largeCollisionShape;
         private final boolean[] faceSturdy;
         protected final boolean isCollisionShapeFullBlock;

         public boolean isFaceSturdy(Direction var1, SupportType var2) {
            return this.faceSturdy[getFaceSupportIndex(var1, var2)];
         }

         private static int getFaceSupportIndex(Direction var0, SupportType var1) {
            return var0.ordinal() * SUPPORT_TYPE_COUNT + var1.ordinal();
         }

         Cache(BlockState var1) {
            Block var2 = var1.getBlock();
            this.collisionShape = var2.getCollisionShape(var1, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
            if (!this.collisionShape.isEmpty() && var1.hasOffsetFunction()) {
               throw new IllegalStateException(
                  String.format(
                     Locale.ROOT,
                     "%s has a collision shape and an offset type, but is not marked as dynamicShape in its properties.",
                     BuiltInRegistries.BLOCK.getKey(var2)
                  )
               );
            }

            this.largeCollisionShape = Arrays.stream(Direction.Axis.values())
               .anyMatch(var1x -> this.collisionShape.min(var1x) < 0.0 || this.collisionShape.max(var1x) > 1.0);
            this.faceSturdy = new boolean[DIRECTIONS.length * SUPPORT_TYPE_COUNT];

            for (Direction var6 : DIRECTIONS) {
               for (SupportType var10 : SupportType.values()) {
                  this.faceSturdy[getFaceSupportIndex(var6, var10)] = var10.isSupporting(var1, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, var6);
               }
            }

            this.isCollisionShapeFullBlock = Block.isShapeFullBlock(var1.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
         }
      }
   }

   @FunctionalInterface
   public interface OffsetFunction {
      Vec3 evaluate(BlockState var1, BlockPos var2);
   }

   public enum OffsetType {
      NONE,
      XZ,
      XYZ;
   }

   public static class Properties {
      public static final Codec<BlockBehaviour.Properties> CODEC = Codec.unit(() -> of());
      Function<BlockState, MapColor> mapColor = arg0_m1afdf0add8697b1d -> MapColor.NONE;
      boolean hasCollision = true;
      SoundType soundType = SoundType.STONE;
      ToIntFunction<BlockState> lightEmission = arg0_mb633b2e110919dbd -> 0;
      float explosionResistance;
      float destroyTime;
      boolean requiresCorrectToolForDrops;
      boolean isRandomlyTicking;
      float friction = 0.6F;
      float speedFactor = 1.0F;
      float jumpFactor = 1.0F;
      @Nullable
      private ResourceKey<Block> id;
      private DependantName<Block, Optional<ResourceKey<LootTable>>> drops = arg0_mfb407a71008e9ac9 -> Optional.of(
         ResourceKey.create(Registries.LOOT_TABLE, arg0_mfb407a71008e9ac9.location().withPrefix("blocks/"))
      );
      private DependantName<Block, String> descriptionId = arg0_mf26918ae88fb5824 -> Util.makeDescriptionId("block", arg0_mf26918ae88fb5824.location());
      boolean canOcclude = true;
      boolean isAir;
      boolean ignitedByLava;
      @Deprecated
      boolean liquid;
      @Deprecated
      boolean forceSolidOff;
      boolean forceSolidOn;
      PushReaction pushReaction = PushReaction.NORMAL;
      boolean spawnTerrainParticles = true;
      NoteBlockInstrument instrument = NoteBlockInstrument.HARP;
      boolean replaceable;
      BlockBehaviour.StateArgumentPredicate<EntityType<?>> isValidSpawn = (arg0_m29279c921792f883, arg1_m29279c921792f883, arg2_m29279c921792f883, arg3_m29279c921792f883) -> arg0_m29279c921792f883.isFaceSturdy(
            arg1_m29279c921792f883, arg2_m29279c921792f883, Direction.UP
         )
         && arg0_m29279c921792f883.getLightEmission() < 14;
      BlockBehaviour.StatePredicate isRedstoneConductor = (arg0_mc81c9436803af704, arg1_mc81c9436803af704, arg2_mc81c9436803af704) -> arg0_mc81c9436803af704.isCollisionShapeFullBlock(
         arg1_mc81c9436803af704, arg2_mc81c9436803af704
      );
      BlockBehaviour.StatePredicate isSuffocating = (arg0_mfa1985b85d754c2b, arg1_mfa1985b85d754c2b, arg2_mfa1985b85d754c2b) -> arg0_mfa1985b85d754c2b.blocksMotion()
         && arg0_mfa1985b85d754c2b.isCollisionShapeFullBlock(arg1_mfa1985b85d754c2b, arg2_mfa1985b85d754c2b);
      BlockBehaviour.StatePredicate isViewBlocking = this.isSuffocating;
      BlockBehaviour.StatePredicate hasPostProcess = (arg0_m6af24d0ba7741569, arg1_m6af24d0ba7741569, arg2_m6af24d0ba7741569) -> false;
      BlockBehaviour.StatePredicate emissiveRendering = (arg0_ma3939872c7d9d142, arg1_ma3939872c7d9d142, arg2_ma3939872c7d9d142) -> false;
      boolean dynamicShape;
      FeatureFlagSet requiredFeatures = FeatureFlags.VANILLA_SET;
      @Nullable
      BlockBehaviour.OffsetFunction offsetFunction;

      public BlockBehaviour.Properties setId(ResourceKey<Block> arg0_ma8d70edcfa5a2b35) {
         this.id = arg0_ma8d70edcfa5a2b35;
         return this;
      }

      public BlockBehaviour.Properties forceSolidOn() {
         this.forceSolidOn = true;
         return this;
      }

      public BlockBehaviour.Properties overrideLootTable(Optional<ResourceKey<LootTable>> arg0_m85eaa2e18ae732b9) {
         this.drops = DependantName.fixed(arg0_m85eaa2e18ae732b9);
         return this;
      }

      public BlockBehaviour.Properties isSuffocating(BlockBehaviour.StatePredicate arg0_m10e51e06b3310efd) {
         this.isSuffocating = arg0_m10e51e06b3310efd;
         return this;
      }

      public BlockBehaviour.Properties mapColor(Function<BlockState, MapColor> arg0_mffdb0d7761535440) {
         this.mapColor = arg0_mffdb0d7761535440;
         return this;
      }

      public BlockBehaviour.Properties requiredFeatures(FeatureFlag... arg0_m780c60d53d928ea9) {
         this.requiredFeatures = FeatureFlags.REGISTRY.subset(arg0_m780c60d53d928ea9);
         return this;
      }

      public BlockBehaviour.Properties overrideDescription(String arg0_m63ae12a4c5db4f00) {
         this.descriptionId = DependantName.fixed(arg0_m63ae12a4c5db4f00);
         return this;
      }

      public BlockBehaviour.Properties mapColor(DyeColor arg0_mfd6a125336149e97) {
         this.mapColor = arg1_ma4e60c6c12caefac -> arg0_mfd6a125336149e97.getMapColor();
         return this;
      }

      public BlockBehaviour.Properties jumpFactor(float arg0_m69897f2bb5d4a74d) {
         this.jumpFactor = arg0_m69897f2bb5d4a74d;
         return this;
      }

      public BlockBehaviour.Properties destroyTime(float arg0_ma9dfa08e42271554) {
         this.destroyTime = arg0_ma9dfa08e42271554;
         return this;
      }

      public BlockBehaviour.Properties strength(float arg0_m8aff86507adfbda1) {
         this.strength(arg0_m8aff86507adfbda1, arg0_m8aff86507adfbda1);
         return this;
      }

      public BlockBehaviour.Properties speedFactor(float arg0_m0a8d9389bbd51196) {
         this.speedFactor = arg0_m0a8d9389bbd51196;
         return this;
      }

      public BlockBehaviour.Properties hasPostProcess(BlockBehaviour.StatePredicate arg0_m053d1255c70dbb01) {
         this.hasPostProcess = arg0_m053d1255c70dbb01;
         return this;
      }

      public BlockBehaviour.Properties randomTicks() {
         this.isRandomlyTicking = true;
         return this;
      }

      public BlockBehaviour.Properties explosionResistance(float arg0_m60019c177abb4111) {
         this.explosionResistance = Math.max(0.0F, arg0_m60019c177abb4111);
         return this;
      }

      public BlockBehaviour.Properties liquid() {
         this.liquid = true;
         return this;
      }

      public BlockBehaviour.Properties dynamicShape() {
         this.dynamicShape = true;
         return this;
      }

      public BlockBehaviour.Properties isRedstoneConductor(BlockBehaviour.StatePredicate arg0_m3d8906a79b532142) {
         this.isRedstoneConductor = arg0_m3d8906a79b532142;
         return this;
      }

      public static BlockBehaviour.Properties of() {
         return new BlockBehaviour.Properties();
      }

      public BlockBehaviour.Properties requiresCorrectToolForDrops() {
         this.requiresCorrectToolForDrops = true;
         return this;
      }

      public BlockBehaviour.Properties noOcclusion() {
         this.canOcclude = false;
         return this;
      }

      public BlockBehaviour.Properties sound(SoundType arg0_md58d4c2445b91313) {
         this.soundType = arg0_md58d4c2445b91313;
         return this;
      }

      public BlockBehaviour.Properties offsetType(BlockBehaviour.OffsetType arg0_m32e3ba28f96185a3) {
         this.offsetFunction = switch (arg0_m32e3ba28f96185a3) {
            case NONE -> null;
            case XZ -> (arg0_m347c71b5d1eb811e, arg1_m347c71b5d1eb811e) -> {
               Block local2_1_m347c71b5d1eb811e = arg0_m347c71b5d1eb811e.getBlock();
               long local3_2_m347c71b5d1eb811e = Mth.getSeed(arg1_m347c71b5d1eb811e.getX(), 0, arg1_m347c71b5d1eb811e.getZ());
               float local5_3_m347c71b5d1eb811e = local2_1_m347c71b5d1eb811e.getMaxHorizontalOffset();
               double local6_4_m347c71b5d1eb811e = Mth.clamp(
                  ((float)(local3_2_m347c71b5d1eb811e & 15L) / 15.0F - 0.5) * 0.5, -local5_3_m347c71b5d1eb811e, local5_3_m347c71b5d1eb811e
               );
               double local8_5_m347c71b5d1eb811e = Mth.clamp(
                  ((float)(local3_2_m347c71b5d1eb811e >> 8 & 15L) / 15.0F - 0.5) * 0.5, -local5_3_m347c71b5d1eb811e, local5_3_m347c71b5d1eb811e
               );
               return new Vec3(local6_4_m347c71b5d1eb811e, 0.0, local8_5_m347c71b5d1eb811e);
            };
            case XYZ -> (arg0_m8719f61e6b6c7f02, arg1_m8719f61e6b6c7f02) -> {
               Block local2_1_m8719f61e6b6c7f02 = arg0_m8719f61e6b6c7f02.getBlock();
               long local3_2_m8719f61e6b6c7f02 = Mth.getSeed(arg1_m8719f61e6b6c7f02.getX(), 0, arg1_m8719f61e6b6c7f02.getZ());
               double local5_3_m8719f61e6b6c7f02 = ((float)(local3_2_m8719f61e6b6c7f02 >> 4 & 15L) / 15.0F - 1.0)
                  * local2_1_m8719f61e6b6c7f02.getMaxVerticalOffset();
               float local7_4_m8719f61e6b6c7f02 = local2_1_m8719f61e6b6c7f02.getMaxHorizontalOffset();
               double local8_5_m8719f61e6b6c7f02 = Mth.clamp(
                  ((float)(local3_2_m8719f61e6b6c7f02 & 15L) / 15.0F - 0.5) * 0.5, -local7_4_m8719f61e6b6c7f02, local7_4_m8719f61e6b6c7f02
               );
               double local10_6_m8719f61e6b6c7f02 = Mth.clamp(
                  ((float)(local3_2_m8719f61e6b6c7f02 >> 8 & 15L) / 15.0F - 0.5) * 0.5, -local7_4_m8719f61e6b6c7f02, local7_4_m8719f61e6b6c7f02
               );
               return new Vec3(local8_5_m8719f61e6b6c7f02, local5_3_m8719f61e6b6c7f02, local10_6_m8719f61e6b6c7f02);
            };
         };
         return this;
      }

      public BlockBehaviour.Properties friction(float arg0_m6bc4a742c1331052) {
         this.friction = arg0_m6bc4a742c1331052;
         return this;
      }

      protected String effectiveDescriptionId() {
         return this.descriptionId.get(Objects.requireNonNull(this.id, "Block id not set"));
      }

      public BlockBehaviour.Properties instrument(NoteBlockInstrument arg0_m6d2dce941b74589b) {
         this.instrument = arg0_m6d2dce941b74589b;
         return this;
      }

      public BlockBehaviour.Properties mapColor(MapColor arg0_md4330cba8e64c508) {
         this.mapColor = arg1_m8ff3f708671a759d -> arg0_md4330cba8e64c508;
         return this;
      }

      @Deprecated
      public static BlockBehaviour.Properties ofLegacyCopy(BlockBehaviour arg0_ma8c347974a14e104) {
         BlockBehaviour.Properties local1_1_ma8c347974a14e104 = new BlockBehaviour.Properties();
         BlockBehaviour.Properties local2_2_ma8c347974a14e104 = arg0_ma8c347974a14e104.properties;
         local1_1_ma8c347974a14e104.destroyTime = local2_2_ma8c347974a14e104.destroyTime;
         local1_1_ma8c347974a14e104.explosionResistance = local2_2_ma8c347974a14e104.explosionResistance;
         local1_1_ma8c347974a14e104.hasCollision = local2_2_ma8c347974a14e104.hasCollision;
         local1_1_ma8c347974a14e104.isRandomlyTicking = local2_2_ma8c347974a14e104.isRandomlyTicking;
         local1_1_ma8c347974a14e104.lightEmission = local2_2_ma8c347974a14e104.lightEmission;
         local1_1_ma8c347974a14e104.mapColor = local2_2_ma8c347974a14e104.mapColor;
         local1_1_ma8c347974a14e104.soundType = local2_2_ma8c347974a14e104.soundType;
         local1_1_ma8c347974a14e104.friction = local2_2_ma8c347974a14e104.friction;
         local1_1_ma8c347974a14e104.speedFactor = local2_2_ma8c347974a14e104.speedFactor;
         local1_1_ma8c347974a14e104.dynamicShape = local2_2_ma8c347974a14e104.dynamicShape;
         local1_1_ma8c347974a14e104.canOcclude = local2_2_ma8c347974a14e104.canOcclude;
         local1_1_ma8c347974a14e104.isAir = local2_2_ma8c347974a14e104.isAir;
         local1_1_ma8c347974a14e104.ignitedByLava = local2_2_ma8c347974a14e104.ignitedByLava;
         local1_1_ma8c347974a14e104.liquid = local2_2_ma8c347974a14e104.liquid;
         local1_1_ma8c347974a14e104.forceSolidOff = local2_2_ma8c347974a14e104.forceSolidOff;
         local1_1_ma8c347974a14e104.forceSolidOn = local2_2_ma8c347974a14e104.forceSolidOn;
         local1_1_ma8c347974a14e104.pushReaction = local2_2_ma8c347974a14e104.pushReaction;
         local1_1_ma8c347974a14e104.requiresCorrectToolForDrops = local2_2_ma8c347974a14e104.requiresCorrectToolForDrops;
         local1_1_ma8c347974a14e104.offsetFunction = local2_2_ma8c347974a14e104.offsetFunction;
         local1_1_ma8c347974a14e104.spawnTerrainParticles = local2_2_ma8c347974a14e104.spawnTerrainParticles;
         local1_1_ma8c347974a14e104.requiredFeatures = local2_2_ma8c347974a14e104.requiredFeatures;
         local1_1_ma8c347974a14e104.emissiveRendering = local2_2_ma8c347974a14e104.emissiveRendering;
         local1_1_ma8c347974a14e104.instrument = local2_2_ma8c347974a14e104.instrument;
         local1_1_ma8c347974a14e104.replaceable = local2_2_ma8c347974a14e104.replaceable;
         return local1_1_ma8c347974a14e104;
      }

      public BlockBehaviour.Properties noLootTable() {
         this.drops = DependantName.fixed(Optional.empty());
         return this;
      }

      public BlockBehaviour.Properties isValidSpawn(BlockBehaviour.StateArgumentPredicate<EntityType<?>> arg0_m105525463b7525af) {
         this.isValidSpawn = arg0_m105525463b7525af;
         return this;
      }

      @Deprecated
      public BlockBehaviour.Properties forceSolidOff() {
         this.forceSolidOff = true;
         return this;
      }

      public BlockBehaviour.Properties lightLevel(ToIntFunction<BlockState> arg0_m3aec101019ce4062) {
         this.lightEmission = arg0_m3aec101019ce4062;
         return this;
      }

      private Properties() {
      }

      public BlockBehaviour.Properties noCollission() {
         this.hasCollision = false;
         this.canOcclude = false;
         return this;
      }

      public BlockBehaviour.Properties ignitedByLava() {
         this.ignitedByLava = true;
         return this;
      }

      public BlockBehaviour.Properties strength(float arg0_m493e450548f7be07, float arg1_m493e450548f7be07) {
         return this.destroyTime(arg0_m493e450548f7be07).explosionResistance(arg1_m493e450548f7be07);
      }

      public static BlockBehaviour.Properties ofFullCopy(BlockBehaviour arg0_m9286897464462049) {
         BlockBehaviour.Properties local1_1_m9286897464462049 = ofLegacyCopy(arg0_m9286897464462049);
         BlockBehaviour.Properties local2_2_m9286897464462049 = arg0_m9286897464462049.properties;
         local1_1_m9286897464462049.jumpFactor = local2_2_m9286897464462049.jumpFactor;
         local1_1_m9286897464462049.isRedstoneConductor = local2_2_m9286897464462049.isRedstoneConductor;
         local1_1_m9286897464462049.isValidSpawn = local2_2_m9286897464462049.isValidSpawn;
         local1_1_m9286897464462049.hasPostProcess = local2_2_m9286897464462049.hasPostProcess;
         local1_1_m9286897464462049.isSuffocating = local2_2_m9286897464462049.isSuffocating;
         local1_1_m9286897464462049.isViewBlocking = local2_2_m9286897464462049.isViewBlocking;
         local1_1_m9286897464462049.drops = local2_2_m9286897464462049.drops;
         local1_1_m9286897464462049.descriptionId = local2_2_m9286897464462049.descriptionId;
         return local1_1_m9286897464462049;
      }

      public BlockBehaviour.Properties replaceable() {
         this.replaceable = true;
         return this;
      }

      public BlockBehaviour.Properties pushReaction(PushReaction arg0_m9c58c13b1e2efca3) {
         this.pushReaction = arg0_m9c58c13b1e2efca3;
         return this;
      }

      protected Optional<ResourceKey<LootTable>> effectiveDrops() {
         return this.drops.get(Objects.requireNonNull(this.id, "Block id not set"));
      }

      public BlockBehaviour.Properties isViewBlocking(BlockBehaviour.StatePredicate arg0_meafc2e2b476cac4b) {
         this.isViewBlocking = arg0_meafc2e2b476cac4b;
         return this;
      }

      public BlockBehaviour.Properties air() {
         this.isAir = true;
         return this;
      }

      public BlockBehaviour.Properties noTerrainParticles() {
         this.spawnTerrainParticles = false;
         return this;
      }

      public BlockBehaviour.Properties instabreak() {
         return this.strength(0.0F);
      }

      public BlockBehaviour.Properties emissiveRendering(BlockBehaviour.StatePredicate arg0_mf416ba9d58b9387d) {
         this.emissiveRendering = arg0_mf416ba9d58b9387d;
         return this;
      }
   }

   @FunctionalInterface
   public interface StateArgumentPredicate<A> {
      boolean test(BlockState var1, BlockGetter var2, BlockPos var3, A var4);
   }

   @FunctionalInterface
   public interface StatePredicate {
      boolean test(BlockState var1, BlockGetter var2, BlockPos var3);
   }
}
