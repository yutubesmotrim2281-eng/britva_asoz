package net.minecraft.gametest.framework;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.LongStream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.gametest.framework.GameTestAssertException;

public class GameTestHelper {
   private final GameTestInfo testInfo;
   private boolean finalCheckAdded;

   public void assertAtTickTimeContainerEmpty(long arg0_m3e6bfa6dd61f14e9, BlockPos arg1_m3e6bfa6dd61f14e9) {
      this.runAtTickTime(arg0_m3e6bfa6dd61f14e9, () -> this.assertContainerEmpty(arg1_m3e6bfa6dd61f14e9));
   }

   public void fail(String arg0_m6c4b710c3b9797d2) {
      throw new net.minecraft.gametest.framework.GameTestAssertException(arg0_m6c4b710c3b9797d2);
   }

   public void setDayTime(int arg0_m71e6bf35c72189aa) {
      this.getLevel().setDayTime(arg0_m71e6bf35c72189aa);
   }

   public BlockPos absolutePos(BlockPos arg0_m076c6f835f38fe46) {
      BlockPos local2_1_m076c6f835f38fe46 = this.testInfo.getTestOrigin();
      BlockPos local3_2_m076c6f835f38fe46 = local2_1_m076c6f835f38fe46.offset(arg0_m076c6f835f38fe46);
      return StructureTemplate.transform(local3_2_m076c6f835f38fe46, Mirror.NONE, this.testInfo.getRotation(), local2_1_m076c6f835f38fe46);
   }

   public <E extends Entity> List<E> findEntities(
      EntityType<E> arg0_mc4790486fdfc4947, int arg1_mc4790486fdfc4947, int arg2_mc4790486fdfc4947, int arg3_mc4790486fdfc4947, double arg4_mc4790486fdfc4947
   ) {
      return this.findEntities(
         arg0_mc4790486fdfc4947,
         Vec3.atBottomCenterOf(new BlockPos(arg1_mc4790486fdfc4947, arg2_mc4790486fdfc4947, arg3_mc4790486fdfc4947)),
         arg4_mc4790486fdfc4947
      );
   }

   public LivingEntity withLowHealth(LivingEntity arg0_m2b1a5a7a7818c7bb) {
      arg0_m2b1a5a7a7818c7bb.setHealth(0.25F);
      return arg0_m2b1a5a7a7818c7bb;
   }

   public void failIf(Runnable arg0_m183e30df36de09c5) {
      this.testInfo.createSequence().thenWaitUntil(arg0_m183e30df36de09c5).thenFail(() -> new net.minecraft.gametest.framework.GameTestAssertException("Fail conditions met"));
   }

   public void succeedWhenEntityPresent(
      EntityType<?> arg0_m13b84a3d2520eaa3, int arg1_m13b84a3d2520eaa3, int arg2_m13b84a3d2520eaa3, int arg3_m13b84a3d2520eaa3
   ) {
      this.succeedWhenEntityPresent(arg0_m13b84a3d2520eaa3, new BlockPos(arg1_m13b84a3d2520eaa3, arg2_m13b84a3d2520eaa3, arg3_m13b84a3d2520eaa3));
   }

   public void assertBlockPresent(Block arg0_md7dee311bf958d64, int arg1_md7dee311bf958d64, int arg2_md7dee311bf958d64, int arg3_md7dee311bf958d64) {
      this.assertBlockPresent(arg0_md7dee311bf958d64, new BlockPos(arg1_md7dee311bf958d64, arg2_md7dee311bf958d64, arg3_md7dee311bf958d64));
   }

   public GameTestHelper(GameTestInfo arg0_mdb63310e167cbbf5) {
      this.testInfo = arg0_mdb63310e167cbbf5;
   }

   public void assertEntityTouching(
      EntityType<?> arg0_m9285e26990197d7f, double arg1_m9285e26990197d7f, double arg2_m9285e26990197d7f, double arg3_m9285e26990197d7f
   ) {
      Vec3 local8_1_m9285e26990197d7f = new Vec3(arg1_m9285e26990197d7f, arg2_m9285e26990197d7f, arg3_m9285e26990197d7f);
      Vec3 local9_2_m9285e26990197d7f = this.absoluteVec(local8_1_m9285e26990197d7f);
      Predicate<? super Entity> local10_3_m9285e26990197d7f = arg1_mf18d6169adbb5d33 -> arg1_mf18d6169adbb5d33.getBoundingBox()
         .intersects(local9_2_m9285e26990197d7f, local9_2_m9285e26990197d7f);
      List<? extends Entity> local11_4_m9285e26990197d7f = this.getLevel().getEntities(arg0_m9285e26990197d7f, this.getBounds(), local10_3_m9285e26990197d7f);
      if (local11_4_m9285e26990197d7f.isEmpty()) {
         throw new net.minecraft.gametest.framework.GameTestAssertException(
            "Expected " + arg0_m9285e26990197d7f.toShortString() + " to touch " + local9_2_m9285e26990197d7f + " (relative " + local8_1_m9285e26990197d7f + ")"
         );
      }
   }

   public <N> void assertValueEqual(N arg0_m11d7244f287fb6ca, N arg1_m11d7244f287fb6ca, String arg2_m11d7244f287fb6ca) {
      if (!arg0_m11d7244f287fb6ca.equals(arg1_m11d7244f287fb6ca)) {
         throw new net.minecraft.gametest.framework.GameTestAssertException("Expected " + arg2_m11d7244f287fb6ca + " to be " + arg1_m11d7244f287fb6ca + ", but was " + arg0_m11d7244f287fb6ca);
      }
   }

   public <E extends Entity> E spawn(EntityType<E> arg0_m0ac0ff53149d59e6, BlockPos arg1_m0ac0ff53149d59e6) {
      return this.spawn(arg0_m0ac0ff53149d59e6, Vec3.atBottomCenterOf(arg1_m0ac0ff53149d59e6));
   }

   public void moveTo(Mob arg0_m9bdfcc1a27f7284b, float arg1_m9bdfcc1a27f7284b, float arg2_m9bdfcc1a27f7284b, float arg3_m9bdfcc1a27f7284b) {
      Vec3 local5_1_m9bdfcc1a27f7284b = this.absoluteVec(new Vec3(arg1_m9bdfcc1a27f7284b, arg2_m9bdfcc1a27f7284b, arg3_m9bdfcc1a27f7284b));
      arg0_m9bdfcc1a27f7284b.moveTo(
         local5_1_m9bdfcc1a27f7284b.x,
         local5_1_m9bdfcc1a27f7284b.y,
         local5_1_m9bdfcc1a27f7284b.z,
         arg0_m9bdfcc1a27f7284b.getYRot(),
         arg0_m9bdfcc1a27f7284b.getXRot()
      );
   }

   public void assertItemEntityPresent(Item arg0_m21e3559405b5d529, BlockPos arg1_m21e3559405b5d529, double arg2_m21e3559405b5d529) {
      BlockPos local5_1_m21e3559405b5d529 = this.absolutePos(arg1_m21e3559405b5d529);

      for (Entity local7_3_m21e3559405b5d529 : this.getLevel()
         .getEntities(EntityType.ITEM, new AABB(local5_1_m21e3559405b5d529).inflate(arg2_m21e3559405b5d529), Entity::isAlive)) {
         ItemEntity local8_4_m21e3559405b5d529 = (ItemEntity)local7_3_m21e3559405b5d529;
         if (local8_4_m21e3559405b5d529.getItem().getItem().equals(arg0_m21e3559405b5d529)) {
            return;
         }
      }

      throw new GameTestAssertPosException(
         "Expected " + arg0_m21e3559405b5d529.getName().getString() + " item", local5_1_m21e3559405b5d529, arg1_m21e3559405b5d529, this.testInfo.getTick()
      );
   }

   public <E extends Entity, T> void succeedWhenEntityData(
      BlockPos arg0_ma1acd0fcbc9654a7, EntityType<E> arg1_ma1acd0fcbc9654a7, Function<E, T> arg2_ma1acd0fcbc9654a7, T arg3_ma1acd0fcbc9654a7
   ) {
      this.succeedWhen(() -> this.assertEntityData(arg0_ma1acd0fcbc9654a7, arg1_ma1acd0fcbc9654a7, arg2_ma1acd0fcbc9654a7, arg3_ma1acd0fcbc9654a7));
   }

   public void runAtTickTime(long arg0_m750edb6f37fef134, Runnable arg1_m750edb6f37fef134) {
      this.testInfo.setRunAtTickTime(arg0_m750edb6f37fef134, arg1_m750edb6f37fef134);
   }

   public int getHeight(Heightmap.Types arg0_mb31546c72996632b, int arg1_mb31546c72996632b, int arg2_mb31546c72996632b) {
      BlockPos local4_1_mb31546c72996632b = this.absolutePos(new BlockPos(arg1_mb31546c72996632b, 0, arg2_mb31546c72996632b));
      return this.relativePos(this.getLevel().getHeightmapPos(arg0_mb31546c72996632b, local4_1_mb31546c72996632b)).getY();
   }

   public void succeedWhenEntityNotPresent(EntityType<?> arg0_ma2e96c6c59cb082a, BlockPos arg1_ma2e96c6c59cb082a) {
      this.succeedWhen(() -> this.assertEntityNotPresent(arg0_ma2e96c6c59cb082a, arg1_ma2e96c6c59cb082a));
   }

   public void assertRedstoneSignal(
      BlockPos arg0_mc3ea347f5eb53ab2, Direction arg1_mc3ea347f5eb53ab2, IntPredicate arg2_mc3ea347f5eb53ab2, Supplier<String> arg3_mc3ea347f5eb53ab2
   ) {
      BlockPos local5_1_mc3ea347f5eb53ab2 = this.absolutePos(arg0_mc3ea347f5eb53ab2);
      ServerLevel local6_2_mc3ea347f5eb53ab2 = this.getLevel();
      BlockState local7_3_mc3ea347f5eb53ab2 = local6_2_mc3ea347f5eb53ab2.getBlockState(local5_1_mc3ea347f5eb53ab2);
      int local8_4_mc3ea347f5eb53ab2 = local7_3_mc3ea347f5eb53ab2.getSignal(local6_2_mc3ea347f5eb53ab2, local5_1_mc3ea347f5eb53ab2, arg1_mc3ea347f5eb53ab2);
      if (!arg2_mc3ea347f5eb53ab2.test(local8_4_mc3ea347f5eb53ab2)) {
         throw new GameTestAssertPosException(arg3_mc3ea347f5eb53ab2.get(), local5_1_mc3ea347f5eb53ab2, arg0_mc3ea347f5eb53ab2, this.testInfo.getTick());
      }
   }

   public void assertEntityInstancePresent(Entity arg0_m7353ed9296424e72, int arg1_m7353ed9296424e72, int arg2_m7353ed9296424e72, int arg3_m7353ed9296424e72) {
      this.assertEntityInstancePresent(arg0_m7353ed9296424e72, new BlockPos(arg1_m7353ed9296424e72, arg2_m7353ed9296424e72, arg3_m7353ed9296424e72));
   }

   public void succeed() {
      this.testInfo.succeed();
   }

   public void randomTick(BlockPos arg0_m834dc56b7f088da5) {
      BlockPos local2_1_m834dc56b7f088da5 = this.absolutePos(arg0_m834dc56b7f088da5);
      ServerLevel local3_2_m834dc56b7f088da5 = this.getLevel();
      local3_2_m834dc56b7f088da5.getBlockState(local2_1_m834dc56b7f088da5)
         .randomTick(local3_2_m834dc56b7f088da5, local2_1_m834dc56b7f088da5, local3_2_m834dc56b7f088da5.random);
   }

   public void pullLever(BlockPos arg0_mbda2c9ff7b971ff6) {
      this.assertBlockPresent(Blocks.LEVER, arg0_mbda2c9ff7b971ff6);
      BlockPos local2_1_mbda2c9ff7b971ff6 = this.absolutePos(arg0_mbda2c9ff7b971ff6);
      BlockState local3_2_mbda2c9ff7b971ff6 = this.getLevel().getBlockState(local2_1_mbda2c9ff7b971ff6);
      LeverBlock local4_3_mbda2c9ff7b971ff6 = (LeverBlock)local3_2_mbda2c9ff7b971ff6.getBlock();
      local4_3_mbda2c9ff7b971ff6.pull(local3_2_mbda2c9ff7b971ff6, this.getLevel(), local2_1_mbda2c9ff7b971ff6, null);
   }

   public void assertEntityPresent(EntityType<?> arg0_m78ec3115d779f6d0, BlockPos arg1_m78ec3115d779f6d0) {
      BlockPos local3_1_m78ec3115d779f6d0 = this.absolutePos(arg1_m78ec3115d779f6d0);
      List<? extends Entity> local4_2_m78ec3115d779f6d0 = this.getLevel()
         .getEntities(arg0_m78ec3115d779f6d0, new AABB(local3_1_m78ec3115d779f6d0), Entity::isAlive);
      if (local4_2_m78ec3115d779f6d0.isEmpty()) {
         throw new GameTestAssertPosException(
            "Expected " + arg0_m78ec3115d779f6d0.toShortString(), local3_1_m78ec3115d779f6d0, arg1_m78ec3115d779f6d0, this.testInfo.getTick()
         );
      }
   }

   public void setBiome(ResourceKey<Biome> arg0_m619557ae17aae5a1) {
      AABB local2_1_m619557ae17aae5a1 = this.getBounds();
      BlockPos local3_2_m619557ae17aae5a1 = BlockPos.containing(
         local2_1_m619557ae17aae5a1.minX, local2_1_m619557ae17aae5a1.minY, local2_1_m619557ae17aae5a1.minZ
      );
      BlockPos local4_3_m619557ae17aae5a1 = BlockPos.containing(
         local2_1_m619557ae17aae5a1.maxX, local2_1_m619557ae17aae5a1.maxY, local2_1_m619557ae17aae5a1.maxZ
      );
      Either<Integer, CommandSyntaxException> local5_4_m619557ae17aae5a1 = FillBiomeCommand.fill(
         this.getLevel(),
         local3_2_m619557ae17aae5a1,
         local4_3_m619557ae17aae5a1,
         this.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(arg0_m619557ae17aae5a1)
      );
      if (local5_4_m619557ae17aae5a1.right().isPresent()) {
         this.fail("Failed to set biome for test");
      }
   }

   public void assertTrue(boolean arg0_m742b9df3849aadb6, String arg1_m742b9df3849aadb6) {
      if (!arg0_m742b9df3849aadb6) {
         throw new net.minecraft.gametest.framework.GameTestAssertException(arg1_m742b9df3849aadb6);
      }
   }

   public void assertBlockState(BlockPos arg0_m4c9ce54b5b33e069, Predicate<BlockState> arg1_m4c9ce54b5b33e069, Supplier<String> arg2_m4c9ce54b5b33e069) {
      BlockState local4_1_m4c9ce54b5b33e069 = this.getBlockState(arg0_m4c9ce54b5b33e069);
      if (!arg1_m4c9ce54b5b33e069.test(local4_1_m4c9ce54b5b33e069)) {
         throw new GameTestAssertPosException(
            arg2_m4c9ce54b5b33e069.get(), this.absolutePos(arg0_m4c9ce54b5b33e069), arg0_m4c9ce54b5b33e069, this.testInfo.getTick()
         );
      }
   }

   public void setBlock(int arg0_m26b24e3cb374f01c, int arg1_m26b24e3cb374f01c, int arg2_m26b24e3cb374f01c, BlockState arg3_m26b24e3cb374f01c) {
      this.setBlock(new BlockPos(arg0_m26b24e3cb374f01c, arg1_m26b24e3cb374f01c, arg2_m26b24e3cb374f01c), arg3_m26b24e3cb374f01c);
   }

   private void ensureSingleFinalCheck() {
      if (this.finalCheckAdded) {
         throw new IllegalStateException("This test already has final clause");
      }

      this.finalCheckAdded = true;
   }

   public <E extends Entity> E spawn(EntityType<E> arg0_me870538567773554, int arg1_me870538567773554, int arg2_me870538567773554, int arg3_me870538567773554) {
      return this.spawn(arg0_me870538567773554, new BlockPos(arg1_me870538567773554, arg2_me870538567773554, arg3_me870538567773554));
   }

   public void assertItemEntityCountIs(Item arg0_m6c9d104df3c27dc0, BlockPos arg1_m6c9d104df3c27dc0, double arg2_m6c9d104df3c27dc0, int arg3_m6c9d104df3c27dc0) {
      BlockPos local6_1_m6c9d104df3c27dc0 = this.absolutePos(arg1_m6c9d104df3c27dc0);
      List<ItemEntity> local7_2_m6c9d104df3c27dc0 = this.getLevel()
         .getEntities(EntityType.ITEM, new AABB(local6_1_m6c9d104df3c27dc0).inflate(arg2_m6c9d104df3c27dc0), Entity::isAlive);
      int local8_3_m6c9d104df3c27dc0 = 0;

      for (ItemEntity local10_5_m6c9d104df3c27dc0 : local7_2_m6c9d104df3c27dc0) {
         ItemStack local11_6_m6c9d104df3c27dc0 = local10_5_m6c9d104df3c27dc0.getItem();
         if (local11_6_m6c9d104df3c27dc0.is(arg0_m6c9d104df3c27dc0)) {
            local8_3_m6c9d104df3c27dc0 += local11_6_m6c9d104df3c27dc0.getCount();
         }
      }

      if (local8_3_m6c9d104df3c27dc0 != arg3_m6c9d104df3c27dc0) {
         throw new GameTestAssertPosException(
            "Expected "
               + arg3_m6c9d104df3c27dc0
               + " "
               + arg0_m6c9d104df3c27dc0.getName().getString()
               + " items to exist (found "
               + local8_3_m6c9d104df3c27dc0
               + ")",
            local6_1_m6c9d104df3c27dc0,
            arg1_m6c9d104df3c27dc0,
            this.testInfo.getTick()
         );
      }
   }

   public LivingEntity makeAboutToDrown(LivingEntity arg0_m5db233b4ae9232c9) {
      arg0_m5db233b4ae9232c9.setAirSupply(0);
      arg0_m5db233b4ae9232c9.setHealth(0.25F);
      return arg0_m5db233b4ae9232c9;
   }

   public void assertEntitiesPresent(
      EntityType<?> arg0_m3c4e5f9d1f0def7f, BlockPos arg1_m3c4e5f9d1f0def7f, int arg2_m3c4e5f9d1f0def7f, double arg3_m3c4e5f9d1f0def7f
   ) {
      BlockPos local6_1_m3c4e5f9d1f0def7f = this.absolutePos(arg1_m3c4e5f9d1f0def7f);
      List<? extends Entity> local7_2_m3c4e5f9d1f0def7f = this.getEntities(
         (EntityType<? extends Entity>)arg0_m3c4e5f9d1f0def7f, arg1_m3c4e5f9d1f0def7f, arg3_m3c4e5f9d1f0def7f
      );
      if (local7_2_m3c4e5f9d1f0def7f.size() != arg2_m3c4e5f9d1f0def7f) {
         throw new GameTestAssertPosException(
            "Expected "
               + arg2_m3c4e5f9d1f0def7f
               + " entities of type "
               + arg0_m3c4e5f9d1f0def7f.toShortString()
               + ", actual number of entities found="
               + local7_2_m3c4e5f9d1f0def7f.size(),
            local6_1_m3c4e5f9d1f0def7f,
            arg1_m3c4e5f9d1f0def7f,
            this.testInfo.getTick()
         );
      }
   }

   public <T extends Comparable<T>> void assertBlockProperty(BlockPos arg0_me068753f13804c93, Property<T> arg1_me068753f13804c93, T arg2_me068753f13804c93) {
      BlockState local4_1_me068753f13804c93 = this.getBlockState(arg0_me068753f13804c93);
      boolean local5_2_me068753f13804c93 = local4_1_me068753f13804c93.hasProperty(arg1_me068753f13804c93);
      if (!local5_2_me068753f13804c93 || !local4_1_me068753f13804c93.<T>getValue(arg1_me068753f13804c93).equals(arg2_me068753f13804c93)) {
         String local6_6_me068753f13804c93 = local5_2_me068753f13804c93
            ? "was " + local4_1_me068753f13804c93.getValue(arg1_me068753f13804c93)
            : "property " + arg1_me068753f13804c93.getName() + " is missing";
         String local7_7_me068753f13804c93 = String.format(
            Locale.ROOT, "Expected property %s to be %s, %s", arg1_me068753f13804c93.getName(), arg2_me068753f13804c93, local6_6_me068753f13804c93
         );
         throw new GameTestAssertPosException(
            local7_7_me068753f13804c93, this.absolutePos(arg0_me068753f13804c93), arg0_me068753f13804c93, this.testInfo.getTick()
         );
      }
   }

   public void fail(String arg0_m1cc6d00fa9a1405f, BlockPos arg1_m1cc6d00fa9a1405f) {
      throw new GameTestAssertPosException(arg0_m1cc6d00fa9a1405f, this.absolutePos(arg1_m1cc6d00fa9a1405f), arg1_m1cc6d00fa9a1405f, this.getTick());
   }

   public void succeedWhen(Runnable arg0_m2d01c66c83cc86aa) {
      this.ensureSingleFinalCheck();
      this.testInfo.createSequence().thenWaitUntil(arg0_m2d01c66c83cc86aa).thenSucceed();
   }

   public <E extends Entity> E findClosestEntity(
      EntityType<E> arg0_mfc20d619e77cf9d0, int arg1_mfc20d619e77cf9d0, int arg2_mfc20d619e77cf9d0, int arg3_mfc20d619e77cf9d0, double arg4_mfc20d619e77cf9d0
   ) {
      List<E> local7_1_mfc20d619e77cf9d0 = this.findEntities(
         arg0_mfc20d619e77cf9d0, arg1_mfc20d619e77cf9d0, arg2_mfc20d619e77cf9d0, arg3_mfc20d619e77cf9d0, arg4_mfc20d619e77cf9d0
      );
      if (local7_1_mfc20d619e77cf9d0.isEmpty()) {
         throw new net.minecraft.gametest.framework.GameTestAssertException(
            "Expected "
               + arg0_mfc20d619e77cf9d0.toShortString()
               + " to exist around "
               + arg1_mfc20d619e77cf9d0
               + ","
               + arg2_mfc20d619e77cf9d0
               + ","
               + arg3_mfc20d619e77cf9d0
         );
      }

      if (local7_1_mfc20d619e77cf9d0.size() > 1) {
         throw new net.minecraft.gametest.framework.GameTestAssertException(
            "Expected only one "
               + arg0_mfc20d619e77cf9d0.toShortString()
               + " to exist around "
               + arg1_mfc20d619e77cf9d0
               + ","
               + arg2_mfc20d619e77cf9d0
               + ","
               + arg3_mfc20d619e77cf9d0
               + ", but found "
               + local7_1_mfc20d619e77cf9d0.size()
         );
      }

      Vec3 local8_4_mfc20d619e77cf9d0 = this.absoluteVec(new Vec3(arg1_mfc20d619e77cf9d0, arg2_mfc20d619e77cf9d0, arg3_mfc20d619e77cf9d0));
      local7_1_mfc20d619e77cf9d0.sort((arg1_m8ed1490864c2b366, arg2_m8ed1490864c2b366) -> {
         double local3_1_m8ed1490864c2b366 = arg1_m8ed1490864c2b366.position().distanceTo(local8_4_mfc20d619e77cf9d0);
         double local5_2_m8ed1490864c2b366 = arg2_m8ed1490864c2b366.position().distanceTo(local8_4_mfc20d619e77cf9d0);
         return Double.compare(local3_1_m8ed1490864c2b366, local5_2_m8ed1490864c2b366);
      });
      return local7_1_mfc20d619e77cf9d0.get(0);
   }

   public <E extends Entity, T> void assertEntityProperty(
      E arg0_m36504226d4e863d7, Function<E, T> arg1_m36504226d4e863d7, String arg2_m36504226d4e863d7, T arg3_m36504226d4e863d7
   ) {
      T local5_1_m36504226d4e863d7 = arg1_m36504226d4e863d7.apply(arg0_m36504226d4e863d7);
      if (!local5_1_m36504226d4e863d7.equals(arg3_m36504226d4e863d7)) {
         throw new net.minecraft.gametest.framework.GameTestAssertException(
            "Entity "
               + arg0_m36504226d4e863d7
               + " value "
               + arg2_m36504226d4e863d7
               + "="
               + local5_1_m36504226d4e863d7
               + " is not equal to expected "
               + arg3_m36504226d4e863d7
         );
      }
   }

   public void assertEntityPresent(EntityType<?> arg0_mcc630aa3622e12c2, BlockPos arg1_mcc630aa3622e12c2, double arg2_mcc630aa3622e12c2) {
      List<? extends Entity> local5_1_mcc630aa3622e12c2 = this.getEntities(
         (EntityType<? extends Entity>)arg0_mcc630aa3622e12c2, arg1_mcc630aa3622e12c2, arg2_mcc630aa3622e12c2
      );
      if (local5_1_mcc630aa3622e12c2.isEmpty()) {
         BlockPos local6_2_mcc630aa3622e12c2 = this.absolutePos(arg1_mcc630aa3622e12c2);
         throw new GameTestAssertPosException(
            "Expected " + arg0_mcc630aa3622e12c2.toShortString(), local6_2_mcc630aa3622e12c2, arg1_mcc630aa3622e12c2, this.testInfo.getTick()
         );
      }
   }

   public void tickPrecipitation(BlockPos arg0_m47fd390559406076) {
      BlockPos local2_1_m47fd390559406076 = this.absolutePos(arg0_m47fd390559406076);
      ServerLevel local3_2_m47fd390559406076 = this.getLevel();
      local3_2_m47fd390559406076.tickPrecipitation(local2_1_m47fd390559406076);
   }

   public <E extends Entity> E spawn(EntityType<E> arg0_mc8690d0ad0195bdc, Vec3 arg1_mc8690d0ad0195bdc) {
      ServerLevel local3_1_mc8690d0ad0195bdc = this.getLevel();
      E local4_2_mc8690d0ad0195bdc = arg0_mc8690d0ad0195bdc.create(local3_1_mc8690d0ad0195bdc, EntitySpawnReason.STRUCTURE);
      if (local4_2_mc8690d0ad0195bdc == null) {
         throw new NullPointerException("Failed to create entity " + arg0_mc8690d0ad0195bdc.builtInRegistryHolder().key().location());
      }

      if (local4_2_mc8690d0ad0195bdc instanceof Mob local5_4_mc8690d0ad0195bdc) {
         local5_4_mc8690d0ad0195bdc.setPersistenceRequired();
      }

      Vec3 local5_6_mc8690d0ad0195bdc = this.absoluteVec(arg1_mc8690d0ad0195bdc);
      local4_2_mc8690d0ad0195bdc.moveTo(
         local5_6_mc8690d0ad0195bdc.x,
         local5_6_mc8690d0ad0195bdc.y,
         local5_6_mc8690d0ad0195bdc.z,
         local4_2_mc8690d0ad0195bdc.getYRot(),
         local4_2_mc8690d0ad0195bdc.getXRot()
      );
      local3_1_mc8690d0ad0195bdc.addFreshEntity(local4_2_mc8690d0ad0195bdc);
      return local4_2_mc8690d0ad0195bdc;
   }

   private AABB getRelativeBounds() {
      AABB local1_1_m699d41acbf80ca29 = this.testInfo.getStructureBounds();
      Rotation local2_2_m699d41acbf80ca29 = this.testInfo.getRotation();
      switch (local2_2_m699d41acbf80ca29) {
         case COUNTERCLOCKWISE_90:
         case CLOCKWISE_90:
            return new AABB(0.0, 0.0, 0.0, local1_1_m699d41acbf80ca29.getZsize(), local1_1_m699d41acbf80ca29.getYsize(), local1_1_m699d41acbf80ca29.getXsize());
         default:
            return new AABB(0.0, 0.0, 0.0, local1_1_m699d41acbf80ca29.getXsize(), local1_1_m699d41acbf80ca29.getYsize(), local1_1_m699d41acbf80ca29.getZsize());
      }
   }

   public <E extends Entity> List<E> findEntities(EntityType<E> arg0_m72cf96371267a774, Vec3 arg1_m72cf96371267a774, double arg2_m72cf96371267a774) {
      ServerLevel local5_1_m72cf96371267a774 = this.getLevel();
      Vec3 local6_2_m72cf96371267a774 = this.absoluteVec(arg1_m72cf96371267a774);
      AABB local7_3_m72cf96371267a774 = this.testInfo.getStructureBounds();
      AABB local8_4_m72cf96371267a774 = new AABB(
         local6_2_m72cf96371267a774.add(-arg2_m72cf96371267a774, -arg2_m72cf96371267a774, -arg2_m72cf96371267a774),
         local6_2_m72cf96371267a774.add(arg2_m72cf96371267a774, arg2_m72cf96371267a774, arg2_m72cf96371267a774)
      );
      return local5_1_m72cf96371267a774.getEntities(
         arg0_m72cf96371267a774,
         local7_3_m72cf96371267a774,
         arg1_m235da302619800d6 -> arg1_m235da302619800d6.getBoundingBox().intersects(local8_4_m72cf96371267a774) && arg1_m235da302619800d6.isAlive()
      );
   }

   public void assertEntitiesPresent(EntityType<?> arg0_mb9d0074ab9cc21b8, int arg1_mb9d0074ab9cc21b8) {
      List<? extends Entity> local3_1_mb9d0074ab9cc21b8 = this.getLevel().getEntities(arg0_mb9d0074ab9cc21b8, this.getBounds(), Entity::isAlive);
      if (local3_1_mb9d0074ab9cc21b8.size() != arg1_mb9d0074ab9cc21b8) {
         throw new net.minecraft.gametest.framework.GameTestAssertException(
            "Expected "
               + arg1_mb9d0074ab9cc21b8
               + " of type "
               + arg0_mb9d0074ab9cc21b8.toShortString()
               + " to exist, found "
               + local3_1_mb9d0074ab9cc21b8.size()
         );
      }
   }

   public void setBlock(BlockPos arg0_me18ae269ab226c17, Block arg1_me18ae269ab226c17) {
      this.setBlock(arg0_me18ae269ab226c17, arg1_me18ae269ab226c17.defaultBlockState());
   }

   @Deprecated(forRemoval = true)
   public ServerPlayer makeMockServerPlayerInLevel() {
      CommonListenerCookie local1_1_m582f293cf88f2958 = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "test-mock-player"), false);
      ServerPlayer local2_2_m582f293cf88f2958 = new ServerPlayer(
         this.getLevel().getServer(), this.getLevel(), local1_1_m582f293cf88f2958.gameProfile(), local1_1_m582f293cf88f2958.clientInformation()
      ) {
         @Override
         public boolean isCreative() {
            return true;
         }

         @Override
         public boolean isSpectator() {
            return false;
         }
      };
      Connection local3_3_m582f293cf88f2958 = new Connection(PacketFlow.SERVERBOUND);
      new EmbeddedChannel(local3_3_m582f293cf88f2958);
      this.getLevel().getServer().getPlayerList().placeNewPlayer(local3_3_m582f293cf88f2958, local2_2_m582f293cf88f2958, local1_1_m582f293cf88f2958);
      return local2_2_m582f293cf88f2958;
   }

   public void useBlock(BlockPos arg0_mca03f5c2c7bab621, Player arg1_mca03f5c2c7bab621, BlockHitResult arg2_mca03f5c2c7bab621) {
      BlockPos local4_1_mca03f5c2c7bab621 = this.absolutePos(arg0_mca03f5c2c7bab621);
      BlockState local5_2_mca03f5c2c7bab621 = this.getLevel().getBlockState(local4_1_mca03f5c2c7bab621);
      InteractionHand local6_3_mca03f5c2c7bab621 = InteractionHand.MAIN_HAND;
      InteractionResult local7_4_mca03f5c2c7bab621 = local5_2_mca03f5c2c7bab621.useItemOn(
         arg1_mca03f5c2c7bab621.getItemInHand(local6_3_mca03f5c2c7bab621),
         this.getLevel(),
         arg1_mca03f5c2c7bab621,
         local6_3_mca03f5c2c7bab621,
         arg2_mca03f5c2c7bab621
      );
      if (!local7_4_mca03f5c2c7bab621.consumesAction()
         && (
            !(local7_4_mca03f5c2c7bab621 instanceof InteractionResult.TryEmptyHandInteraction)
               || !local5_2_mca03f5c2c7bab621.useWithoutItem(this.getLevel(), arg1_mca03f5c2c7bab621, arg2_mca03f5c2c7bab621).consumesAction()
         )) {
         UseOnContext local8_6_mca03f5c2c7bab621 = new UseOnContext(arg1_mca03f5c2c7bab621, local6_3_mca03f5c2c7bab621, arg2_mca03f5c2c7bab621);
         arg1_mca03f5c2c7bab621.getItemInHand(local6_3_mca03f5c2c7bab621).useOn(local8_6_mca03f5c2c7bab621);
      }
   }

   public void succeedWhenBlockPresent(Block arg0_m76fc7f068884e6c6, int arg1_m76fc7f068884e6c6, int arg2_m76fc7f068884e6c6, int arg3_m76fc7f068884e6c6) {
      this.succeedWhenBlockPresent(arg0_m76fc7f068884e6c6, new BlockPos(arg1_m76fc7f068884e6c6, arg2_m76fc7f068884e6c6, arg3_m76fc7f068884e6c6));
   }

   public long getTick() {
      return this.testInfo.getTick();
   }

   public <E extends Entity, T> void assertEntityData(
      BlockPos arg0_mefbdf643e1fef86a, EntityType<E> arg1_mefbdf643e1fef86a, Function<? super E, T> arg2_mefbdf643e1fef86a, @Nullable T arg3_mefbdf643e1fef86a
   ) {
      BlockPos local5_1_mefbdf643e1fef86a = this.absolutePos(arg0_mefbdf643e1fef86a);
      List<E> local6_2_mefbdf643e1fef86a = this.getLevel().getEntities(arg1_mefbdf643e1fef86a, new AABB(local5_1_mefbdf643e1fef86a), Entity::isAlive);
      if (local6_2_mefbdf643e1fef86a.isEmpty()) {
         throw new GameTestAssertPosException(
            "Expected " + arg1_mefbdf643e1fef86a.toShortString(), local5_1_mefbdf643e1fef86a, arg0_mefbdf643e1fef86a, this.testInfo.getTick()
         );
      }

      for (E local8_5_mefbdf643e1fef86a : local6_2_mefbdf643e1fef86a) {
         T local9_6_mefbdf643e1fef86a = arg2_mefbdf643e1fef86a.apply(local8_5_mefbdf643e1fef86a);
         if (!Objects.equals(local9_6_mefbdf643e1fef86a, arg3_mefbdf643e1fef86a)) {
            throw new net.minecraft.gametest.framework.GameTestAssertException("Expected entity data to be: " + arg3_mefbdf643e1fef86a + ", but was: " + local9_6_mefbdf643e1fef86a);
         }
      }
   }

   public void succeedOnTickWhen(int arg0_medef1e5a5e9bc70b, Runnable arg1_medef1e5a5e9bc70b) {
      this.ensureSingleFinalCheck();
      this.testInfo.createSequence().thenWaitUntil(arg0_medef1e5a5e9bc70b, arg1_medef1e5a5e9bc70b).thenSucceed();
   }

   public AABB relativeAABB(AABB arg0_m6d381ca7c231fb05) {
      Vec3 local2_1_m6d381ca7c231fb05 = this.relativeVec(arg0_m6d381ca7c231fb05.getMinPosition());
      Vec3 local3_2_m6d381ca7c231fb05 = this.relativeVec(arg0_m6d381ca7c231fb05.getMaxPosition());
      return new AABB(local2_1_m6d381ca7c231fb05, local3_2_m6d381ca7c231fb05);
   }

   public void assertContainerEmpty(BlockPos arg0_me068505f5a081c23) {
      BlockPos local2_1_me068505f5a081c23 = this.absolutePos(arg0_me068505f5a081c23);
      BlockEntity local3_2_me068505f5a081c23 = this.getLevel().getBlockEntity(local2_1_me068505f5a081c23);
      if (local3_2_me068505f5a081c23 instanceof BaseContainerBlockEntity && !((BaseContainerBlockEntity)local3_2_me068505f5a081c23).isEmpty()) {
         throw new net.minecraft.gametest.framework.GameTestAssertException("Container should be empty");
      }
   }

   public void onEachTick(Runnable arg0_m33363a9d33c30162) {
      LongStream.range(this.testInfo.getTick(), this.testInfo.getTimeoutTicks())
         .forEach(arg1_m29abd9128010f280 -> this.testInfo.setRunAtTickTime(arg1_m29abd9128010f280, arg0_m33363a9d33c30162::run));
   }

   public void runAfterDelay(long arg0_maf009791436df31e, Runnable arg1_maf009791436df31e) {
      this.runAtTickTime(this.testInfo.getTick() + arg0_maf009791436df31e, arg1_maf009791436df31e);
   }

   public Rotation getTestRotation() {
      return this.testInfo.getRotation();
   }

   public void setBlock(int arg0_mdcd2dec3549974db, int arg1_mdcd2dec3549974db, int arg2_mdcd2dec3549974db, Block arg3_mdcd2dec3549974db) {
      this.setBlock(new BlockPos(arg0_mdcd2dec3549974db, arg1_mdcd2dec3549974db, arg2_mdcd2dec3549974db), arg3_mdcd2dec3549974db);
   }

   public void succeedWhenEntityPresent(EntityType<?> arg0_m4b4907704e62e908, BlockPos arg1_m4b4907704e62e908) {
      this.succeedWhen(() -> this.assertEntityPresent(arg0_m4b4907704e62e908, arg1_m4b4907704e62e908));
   }

   public void assertEntityNotPresent(EntityType<?> arg0_m07842cc7370f69f8, BlockPos arg1_m07842cc7370f69f8) {
      BlockPos local3_1_m07842cc7370f69f8 = this.absolutePos(arg1_m07842cc7370f69f8);
      List<? extends Entity> local4_2_m07842cc7370f69f8 = this.getLevel()
         .getEntities(arg0_m07842cc7370f69f8, new AABB(local3_1_m07842cc7370f69f8), Entity::isAlive);
      if (!local4_2_m07842cc7370f69f8.isEmpty()) {
         throw new GameTestAssertPosException(
            "Did not expect " + arg0_m07842cc7370f69f8.toShortString(), local3_1_m07842cc7370f69f8, arg1_m07842cc7370f69f8, this.testInfo.getTick()
         );
      }
   }

   public <E extends Mob> E spawnWithNoFreeWill(
      EntityType<E> arg0_m82d47a8f2fbebf2d, int arg1_m82d47a8f2fbebf2d, int arg2_m82d47a8f2fbebf2d, int arg3_m82d47a8f2fbebf2d
   ) {
      return this.spawnWithNoFreeWill(arg0_m82d47a8f2fbebf2d, new BlockPos(arg1_m82d47a8f2fbebf2d, arg2_m82d47a8f2fbebf2d, arg3_m82d47a8f2fbebf2d));
   }

   public void assertBlockPresent(Block arg0_me50cc9e09a93fe8c, BlockPos arg1_me50cc9e09a93fe8c) {
      BlockState local3_1_me50cc9e09a93fe8c = this.getBlockState(arg1_me50cc9e09a93fe8c);
      this.assertBlock(
         arg1_me50cc9e09a93fe8c,
         arg2_mdf358559fd8f0c23 -> local3_1_me50cc9e09a93fe8c.is(arg0_me50cc9e09a93fe8c),
         "Expected " + arg0_me50cc9e09a93fe8c.getName().getString() + ", got " + local3_1_me50cc9e09a93fe8c.getBlock().getName().getString()
      );
   }

   public <E extends Entity> E spawn(
      EntityType<E> arg0_m76ee47976302f027, float arg1_m76ee47976302f027, float arg2_m76ee47976302f027, float arg3_m76ee47976302f027
   ) {
      return this.spawn(arg0_m76ee47976302f027, new Vec3(arg1_m76ee47976302f027, arg2_m76ee47976302f027, arg3_m76ee47976302f027));
   }

   public GameTestSequence walkTo(Mob arg0_m78564d3820d48a8f, BlockPos arg1_m78564d3820d48a8f, float arg2_m78564d3820d48a8f) {
      return this.startSequence().thenExecuteAfter(2, () -> {
         Path local4_1_m4a2492a68437e306 = arg0_m78564d3820d48a8f.getNavigation().createPath(this.absolutePos(arg1_m78564d3820d48a8f), 0);
         arg0_m78564d3820d48a8f.getNavigation().moveTo(local4_1_m4a2492a68437e306, arg2_m78564d3820d48a8f);
      });
   }

   public void assertSameBlockState(BlockPos arg0_ma47e0005fe0d5545, BlockPos arg1_ma47e0005fe0d5545) {
      BlockState local3_1_ma47e0005fe0d5545 = this.getBlockState(arg0_ma47e0005fe0d5545);
      BlockState local4_2_ma47e0005fe0d5545 = this.getBlockState(arg1_ma47e0005fe0d5545);
      if (local3_1_ma47e0005fe0d5545 != local4_2_ma47e0005fe0d5545) {
         this.fail("Incorrect state. Expected " + local4_2_ma47e0005fe0d5545 + ", got " + local3_1_ma47e0005fe0d5545, arg0_ma47e0005fe0d5545);
      }
   }

   public void pressButton(int arg0_m743c3a18d93a812c, int arg1_m743c3a18d93a812c, int arg2_m743c3a18d93a812c) {
      this.pressButton(new BlockPos(arg0_m743c3a18d93a812c, arg1_m743c3a18d93a812c, arg2_m743c3a18d93a812c));
   }

   public void destroyBlock(BlockPos arg0_m450c55918d00862f) {
      this.getLevel().destroyBlock(this.absolutePos(arg0_m450c55918d00862f), false, null);
   }

   public Player makeMockPlayer(final GameType arg0_m036e41c59192f44c) {
      return new Player(this.getLevel(), BlockPos.ZERO, 0.0F, new GameProfile(UUID.randomUUID(), "test-mock-player")) {
         @Override
         public boolean isLocalPlayer() {
            return true;
         }

         @Override
         public boolean isCreative() {
            return arg0_m036e41c59192f44c.isCreative();
         }

         @Override
         public boolean isSpectator() {
            return arg0_m036e41c59192f44c == GameType.SPECTATOR;
         }
      };
   }

   public void tickPrecipitation() {
      AABB local1_1_m5235962eca955528 = this.getRelativeBounds();
      int local2_2_m5235962eca955528 = (int)Math.floor(local1_1_m5235962eca955528.maxX);
      int local3_3_m5235962eca955528 = (int)Math.floor(local1_1_m5235962eca955528.maxZ);
      int local4_4_m5235962eca955528 = (int)Math.floor(local1_1_m5235962eca955528.maxY);

      for (int local5_5_m5235962eca955528 = (int)Math.floor(local1_1_m5235962eca955528.minX);
         local5_5_m5235962eca955528 < local2_2_m5235962eca955528;
         local5_5_m5235962eca955528++
      ) {
         for (int local6_6_m5235962eca955528 = (int)Math.floor(local1_1_m5235962eca955528.minZ);
            local6_6_m5235962eca955528 < local3_3_m5235962eca955528;
            local6_6_m5235962eca955528++
         ) {
            this.tickPrecipitation(new BlockPos(local5_5_m5235962eca955528, local4_4_m5235962eca955528, local6_6_m5235962eca955528));
         }
      }
   }

   public void assertEntityNotPresent(EntityType<?> arg0_mec06a243c4ee505e, AABB arg1_mec06a243c4ee505e) {
      AABB local3_1_mec06a243c4ee505e = this.absoluteAABB(arg1_mec06a243c4ee505e);
      List<? extends Entity> local4_2_mec06a243c4ee505e = this.getLevel().getEntities(arg0_mec06a243c4ee505e, local3_1_mec06a243c4ee505e, Entity::isAlive);
      if (!local4_2_mec06a243c4ee505e.isEmpty()) {
         throw new GameTestAssertPosException(
            "Did not expect " + arg0_mec06a243c4ee505e.toShortString(),
            BlockPos.containing(local3_1_mec06a243c4ee505e.getCenter()),
            BlockPos.containing(arg1_mec06a243c4ee505e.getCenter()),
            this.testInfo.getTick()
         );
      }
   }

   public ItemEntity spawnItem(Item arg0_m5be7e814d687126c, BlockPos arg1_m5be7e814d687126c) {
      return this.spawnItem(arg0_m5be7e814d687126c, arg1_m5be7e814d687126c.getX(), arg1_m5be7e814d687126c.getY(), arg1_m5be7e814d687126c.getZ());
   }

   public <E extends Entity> E findOneEntity(EntityType<E> arg0_m514aeb1a497b2396) {
      return this.findClosestEntity(arg0_m514aeb1a497b2396, 0, 0, 0, 2.147483647E9);
   }

   public void failIfEver(Runnable arg0_me143ec823da9793d) {
      LongStream.range(this.testInfo.getTick(), this.testInfo.getTimeoutTicks())
         .forEach(arg1_m1b3539ca40035455 -> this.testInfo.setRunAtTickTime(arg1_m1b3539ca40035455, arg0_me143ec823da9793d::run));
   }

   public void assertEntityPresent(EntityType<?> arg0_ma5aef661de53a821, int arg1_ma5aef661de53a821, int arg2_ma5aef661de53a821, int arg3_ma5aef661de53a821) {
      this.assertEntityPresent(arg0_ma5aef661de53a821, new BlockPos(arg1_ma5aef661de53a821, arg2_ma5aef661de53a821, arg3_ma5aef661de53a821));
   }

   public <E extends Entity, T> void assertEntityData(
      BlockPos arg0_m9796abc3d52fcfce, EntityType<E> arg1_m9796abc3d52fcfce, Predicate<E> arg2_m9796abc3d52fcfce
   ) {
      BlockPos local4_1_m9796abc3d52fcfce = this.absolutePos(arg0_m9796abc3d52fcfce);
      List<E> local5_2_m9796abc3d52fcfce = this.getLevel().getEntities(arg1_m9796abc3d52fcfce, new AABB(local4_1_m9796abc3d52fcfce), Entity::isAlive);
      if (local5_2_m9796abc3d52fcfce.isEmpty()) {
         throw new GameTestAssertPosException(
            "Expected " + arg1_m9796abc3d52fcfce.toShortString(), local4_1_m9796abc3d52fcfce, arg0_m9796abc3d52fcfce, this.testInfo.getTick()
         );
      }

      for (E local7_5_m9796abc3d52fcfce : local5_2_m9796abc3d52fcfce) {
         if (!arg2_m9796abc3d52fcfce.test(local7_5_m9796abc3d52fcfce)) {
            throw new net.minecraft.gametest.framework.GameTestAssertException("Test failed for entity " + local7_5_m9796abc3d52fcfce);
         }
      }
   }

   public void assertItemEntityNotPresent(Item arg0_m84a1491e4c7c9861, BlockPos arg1_m84a1491e4c7c9861, double arg2_m84a1491e4c7c9861) {
      BlockPos local5_1_m84a1491e4c7c9861 = this.absolutePos(arg1_m84a1491e4c7c9861);

      for (Entity local7_3_m84a1491e4c7c9861 : this.getLevel()
         .getEntities(EntityType.ITEM, new AABB(local5_1_m84a1491e4c7c9861).inflate(arg2_m84a1491e4c7c9861), Entity::isAlive)) {
         ItemEntity local8_4_m84a1491e4c7c9861 = (ItemEntity)local7_3_m84a1491e4c7c9861;
         if (local8_4_m84a1491e4c7c9861.getItem().getItem().equals(arg0_m84a1491e4c7c9861)) {
            throw new GameTestAssertPosException(
               "Did not expect " + arg0_m84a1491e4c7c9861.getName().getString() + " item",
               local5_1_m84a1491e4c7c9861,
               arg1_m84a1491e4c7c9861,
               this.testInfo.getTick()
            );
         }
      }
   }

   public void succeedWhenEntityNotPresent(
      EntityType<?> arg0_mabf259ae6d9dc6e7, int arg1_mabf259ae6d9dc6e7, int arg2_mabf259ae6d9dc6e7, int arg3_mabf259ae6d9dc6e7
   ) {
      this.succeedWhenEntityNotPresent(arg0_mabf259ae6d9dc6e7, new BlockPos(arg1_mabf259ae6d9dc6e7, arg2_mabf259ae6d9dc6e7, arg3_mabf259ae6d9dc6e7));
   }

   public void assertBlock(BlockPos arg0_m5df77a6d5a8259d0, Predicate<Block> arg1_m5df77a6d5a8259d0, String arg2_m5df77a6d5a8259d0) {
      this.assertBlock(arg0_m5df77a6d5a8259d0, arg1_m5df77a6d5a8259d0, () -> arg2_m5df77a6d5a8259d0);
   }

   public void assertEntityPresent(EntityType<?> arg0_maf2c12125f4acb94, AABB arg1_maf2c12125f4acb94) {
      AABB local3_1_maf2c12125f4acb94 = this.absoluteAABB(arg1_maf2c12125f4acb94);
      List<? extends Entity> local4_2_maf2c12125f4acb94 = this.getLevel().getEntities(arg0_maf2c12125f4acb94, local3_1_maf2c12125f4acb94, Entity::isAlive);
      if (local4_2_maf2c12125f4acb94.isEmpty()) {
         throw new GameTestAssertPosException(
            "Expected " + arg0_maf2c12125f4acb94.toShortString(),
            BlockPos.containing(local3_1_maf2c12125f4acb94.getCenter()),
            BlockPos.containing(arg1_maf2c12125f4acb94.getCenter()),
            this.testInfo.getTick()
         );
      }
   }

   public GameTestSequence startSequence() {
      return this.testInfo.createSequence();
   }

   public void assertEntityNotPresent(EntityType<?> arg0_m9e2ebaaa9f1e450e, int arg1_m9e2ebaaa9f1e450e, int arg2_m9e2ebaaa9f1e450e, int arg3_m9e2ebaaa9f1e450e) {
      this.assertEntityNotPresent(arg0_m9e2ebaaa9f1e450e, new BlockPos(arg1_m9e2ebaaa9f1e450e, arg2_m9e2ebaaa9f1e450e, arg3_m9e2ebaaa9f1e450e));
   }

   public ServerLevel getLevel() {
      return this.testInfo.getLevel();
   }

   public <E extends LivingEntity> void assertEntityIsHolding(
      BlockPos arg0_m93f2188e80914be5, EntityType<E> arg1_m93f2188e80914be5, Item arg2_m93f2188e80914be5
   ) {
      BlockPos local4_1_m93f2188e80914be5 = this.absolutePos(arg0_m93f2188e80914be5);
      List<E> local5_2_m93f2188e80914be5 = this.getLevel().getEntities(arg1_m93f2188e80914be5, new AABB(local4_1_m93f2188e80914be5), Entity::isAlive);
      if (local5_2_m93f2188e80914be5.isEmpty()) {
         throw new GameTestAssertPosException(
            "Expected entity of type: " + arg1_m93f2188e80914be5, local4_1_m93f2188e80914be5, arg0_m93f2188e80914be5, this.getTick()
         );
      }

      for (E local7_5_m93f2188e80914be5 : local5_2_m93f2188e80914be5) {
         if (local7_5_m93f2188e80914be5.isHolding(arg2_m93f2188e80914be5)) {
            return;
         }
      }

      throw new GameTestAssertPosException(
         "Entity should be holding: " + arg2_m93f2188e80914be5, local4_1_m93f2188e80914be5, arg0_m93f2188e80914be5, this.getTick()
      );
   }

   public void assertBlockNotPresent(Block arg0_m0bf649baaca7cf5c, BlockPos arg1_m0bf649baaca7cf5c) {
      this.assertBlock(
         arg1_m0bf649baaca7cf5c,
         arg2_m93e2aaebbdfa36ed -> !this.getBlockState(arg1_m0bf649baaca7cf5c).is(arg0_m0bf649baaca7cf5c),
         "Did not expect " + arg0_m0bf649baaca7cf5c.getName().getString()
      );
   }

   public void assertEntityInstancePresent(Entity arg0_m8e417e7505eb69c0, BlockPos arg1_m8e417e7505eb69c0) {
      BlockPos local3_1_m8e417e7505eb69c0 = this.absolutePos(arg1_m8e417e7505eb69c0);
      List<? extends Entity> local4_2_m8e417e7505eb69c0 = this.getLevel()
         .getEntities(arg0_m8e417e7505eb69c0.getType(), new AABB(local3_1_m8e417e7505eb69c0), Entity::isAlive);
      local4_2_m8e417e7505eb69c0.stream()
         .filter(arg1_m7a443599d51c26f8 -> arg1_m7a443599d51c26f8 == arg0_m8e417e7505eb69c0)
         .findFirst()
         .orElseThrow(
            () -> new GameTestAssertPosException(
               "Expected " + arg0_m8e417e7505eb69c0.getType().toShortString(), local3_1_m8e417e7505eb69c0, arg1_m8e417e7505eb69c0, this.testInfo.getTick()
            )
         );
   }

   public BlockPos relativePos(BlockPos arg0_m932279f69dfe7722) {
      BlockPos local2_1_m932279f69dfe7722 = this.testInfo.getTestOrigin();
      Rotation local3_2_m932279f69dfe7722 = this.testInfo.getRotation().getRotated(Rotation.CLOCKWISE_180);
      BlockPos local4_3_m932279f69dfe7722 = StructureTemplate.transform(
         arg0_m932279f69dfe7722, Mirror.NONE, local3_2_m932279f69dfe7722, local2_1_m932279f69dfe7722
      );
      return local4_3_m932279f69dfe7722.subtract(local2_1_m932279f69dfe7722);
   }

   public void assertItemEntityNotPresent(Item arg0_m428a6308a75a1a2a) {
      for (Entity local3_2_m428a6308a75a1a2a : this.getLevel().getEntities(EntityType.ITEM, this.getBounds(), Entity::isAlive)) {
         ItemEntity local4_3_m428a6308a75a1a2a = (ItemEntity)local3_2_m428a6308a75a1a2a;
         if (local4_3_m428a6308a75a1a2a.getItem().getItem().equals(arg0_m428a6308a75a1a2a)) {
            throw new net.minecraft.gametest.framework.GameTestAssertException("Did not expect " + arg0_m428a6308a75a1a2a.getName().getString() + " item");
         }
      }
   }

   public void assertSameBlockStates(BoundingBox arg0_me4dde8c5244d8a3b, BlockPos arg1_me4dde8c5244d8a3b) {
      BlockPos.betweenClosedStream(arg0_me4dde8c5244d8a3b)
         .forEach(
            arg2_mf149d0be35403319 -> {
               BlockPos local4_1_mf149d0be35403319 = arg1_me4dde8c5244d8a3b.offset(
                  arg2_mf149d0be35403319.getX() - arg0_me4dde8c5244d8a3b.minX(),
                  arg2_mf149d0be35403319.getY() - arg0_me4dde8c5244d8a3b.minY(),
                  arg2_mf149d0be35403319.getZ() - arg0_me4dde8c5244d8a3b.minZ()
               );
               this.assertSameBlockState(arg2_mf149d0be35403319, local4_1_mf149d0be35403319);
            }
         );
   }

   public <T extends BlockEntity> T getBlockEntity(BlockPos arg0_mda12bf7799da0f3d) {
      BlockEntity local2_1_mda12bf7799da0f3d = this.getLevel().getBlockEntity(this.absolutePos(arg0_mda12bf7799da0f3d));
      if (local2_1_mda12bf7799da0f3d == null) {
         throw new GameTestAssertPosException("Missing block entity", this.absolutePos(arg0_mda12bf7799da0f3d), arg0_mda12bf7799da0f3d, this.testInfo.getTick());
      } else {
         return (T)local2_1_mda12bf7799da0f3d;
      }
   }

   public void fail(String arg0_m6119e712e42070b7, Entity arg1_m6119e712e42070b7) {
      throw new GameTestAssertPosException(
         arg0_m6119e712e42070b7, arg1_m6119e712e42070b7.blockPosition(), this.relativePos(arg1_m6119e712e42070b7.blockPosition()), this.getTick()
      );
   }

   public AABB absoluteAABB(AABB arg0_m77411cc40dd571dc) {
      Vec3 local2_1_m77411cc40dd571dc = this.absoluteVec(arg0_m77411cc40dd571dc.getMinPosition());
      Vec3 local3_2_m77411cc40dd571dc = this.absoluteVec(arg0_m77411cc40dd571dc.getMaxPosition());
      return new AABB(local2_1_m77411cc40dd571dc, local3_2_m77411cc40dd571dc);
   }

   public void killAllEntities() {
      this.killAllEntitiesOfClass(Entity.class);
   }

   public AABB getBounds() {
      return this.testInfo.getStructureBounds();
   }

   public void assertEntityNotTouching(
      EntityType<?> arg0_m69d480911f16f850, double arg1_m69d480911f16f850, double arg2_m69d480911f16f850, double arg3_m69d480911f16f850
   ) {
      Vec3 local8_1_m69d480911f16f850 = new Vec3(arg1_m69d480911f16f850, arg2_m69d480911f16f850, arg3_m69d480911f16f850);
      Vec3 local9_2_m69d480911f16f850 = this.absoluteVec(local8_1_m69d480911f16f850);
      Predicate<? super Entity> local10_3_m69d480911f16f850 = arg1_mc45d9792f45aee5d -> !arg1_mc45d9792f45aee5d.getBoundingBox()
         .intersects(local9_2_m69d480911f16f850, local9_2_m69d480911f16f850);
      List<? extends Entity> local11_4_m69d480911f16f850 = this.getLevel().getEntities(arg0_m69d480911f16f850, this.getBounds(), local10_3_m69d480911f16f850);
      if (local11_4_m69d480911f16f850.isEmpty()) {
         throw new net.minecraft.gametest.framework.GameTestAssertException(
            "Did not expect "
               + arg0_m69d480911f16f850.toShortString()
               + " to touch "
               + local9_2_m69d480911f16f850
               + " (relative "
               + local8_1_m69d480911f16f850
               + ")"
         );
      }
   }

   public <E extends Entity> void assertEntityProperty(E arg0_mede30dab0b5092cf, Predicate<E> arg1_mede30dab0b5092cf, String arg2_mede30dab0b5092cf) {
      if (!arg1_mede30dab0b5092cf.test(arg0_mede30dab0b5092cf)) {
         throw new net.minecraft.gametest.framework.GameTestAssertException("Entity " + arg0_mede30dab0b5092cf + " failed " + arg2_mede30dab0b5092cf + " test");
      }
   }

   public void pulseRedstone(BlockPos arg0_m16ce79a121494673, long arg1_m16ce79a121494673) {
      this.setBlock(arg0_m16ce79a121494673, Blocks.REDSTONE_BLOCK);
      this.runAfterDelay(arg1_m16ce79a121494673, () -> this.setBlock(arg0_m16ce79a121494673, Blocks.AIR));
   }

   public void kill(Entity arg0_mb42c48d2c2f0e60e) {
      arg0_mb42c48d2c2f0e60e.kill(this.getLevel());
   }

   public <T extends BlockEntity> void assertBlockEntityData(
      BlockPos arg0_m0c8c1387b15bbfe1, Predicate<T> arg1_m0c8c1387b15bbfe1, Supplier<String> arg2_m0c8c1387b15bbfe1
   ) {
      T local4_1_m0c8c1387b15bbfe1 = this.getBlockEntity(arg0_m0c8c1387b15bbfe1);
      if (!arg1_m0c8c1387b15bbfe1.test(local4_1_m0c8c1387b15bbfe1)) {
         throw new GameTestAssertPosException(
            arg2_m0c8c1387b15bbfe1.get(), this.absolutePos(arg0_m0c8c1387b15bbfe1), arg0_m0c8c1387b15bbfe1, this.testInfo.getTick()
         );
      }
   }

   public <E extends Mob> E spawnWithNoFreeWill(
      EntityType<E> arg0_mbb877063802492b5, float arg1_mbb877063802492b5, float arg2_mbb877063802492b5, float arg3_mbb877063802492b5
   ) {
      return this.spawnWithNoFreeWill(arg0_mbb877063802492b5, new Vec3(arg1_mbb877063802492b5, arg2_mbb877063802492b5, arg3_mbb877063802492b5));
   }

   public <T extends Comparable<T>> void assertBlockProperty(
      BlockPos arg0_m8db2748cae04f14e, Property<T> arg1_m8db2748cae04f14e, Predicate<T> arg2_m8db2748cae04f14e, String arg3_m8db2748cae04f14e
   ) {
      this.assertBlockState(arg0_m8db2748cae04f14e, arg2_m70d02722b2b02f83 -> {
         if (!arg2_m70d02722b2b02f83.hasProperty(arg1_m8db2748cae04f14e)) {
            return false;
         }

         T local3_2_m70d02722b2b02f83 = arg2_m70d02722b2b02f83.getValue(arg1_m8db2748cae04f14e);
         return arg2_m8db2748cae04f14e.test(local3_2_m70d02722b2b02f83);
      }, () -> arg3_m8db2748cae04f14e);
   }

   public void setBlock(BlockPos arg0_m84cc56cf510a0594, BlockState arg1_m84cc56cf510a0594) {
      this.getLevel().setBlock(this.absolutePos(arg0_m84cc56cf510a0594), arg1_m84cc56cf510a0594, 3);
   }

   public void assertEntityPosition(Entity arg0_m8f2c3d79d3e111df, AABB arg1_m8f2c3d79d3e111df, String arg2_m8f2c3d79d3e111df) {
      if (!arg1_m8f2c3d79d3e111df.contains(this.relativeVec(arg0_m8f2c3d79d3e111df.position()))) {
         this.fail(arg2_m8f2c3d79d3e111df);
      }
   }

   public void placeAt(Player arg0_mc0aff34f7a53ffd0, ItemStack arg1_mc0aff34f7a53ffd0, BlockPos arg2_mc0aff34f7a53ffd0, Direction arg3_mc0aff34f7a53ffd0) {
      BlockPos local5_1_mc0aff34f7a53ffd0 = this.absolutePos(arg2_mc0aff34f7a53ffd0.relative(arg3_mc0aff34f7a53ffd0));
      BlockHitResult local6_2_mc0aff34f7a53ffd0 = new BlockHitResult(
         Vec3.atCenterOf(local5_1_mc0aff34f7a53ffd0), arg3_mc0aff34f7a53ffd0, local5_1_mc0aff34f7a53ffd0, false
      );
      UseOnContext local7_3_mc0aff34f7a53ffd0 = new UseOnContext(arg0_mc0aff34f7a53ffd0, InteractionHand.MAIN_HAND, local6_2_mc0aff34f7a53ffd0);
      arg1_mc0aff34f7a53ffd0.useOn(local7_3_mc0aff34f7a53ffd0);
   }

   public void forEveryBlockInStructure(Consumer<BlockPos> arg0_m68bae7de3b5743a7) {
      AABB local2_1_m68bae7de3b5743a7 = this.getRelativeBounds().contract(1.0, 1.0, 1.0);
      BlockPos.MutableBlockPos.betweenClosedStream(local2_1_m68bae7de3b5743a7).forEach(arg0_m68bae7de3b5743a7);
   }

   public Vec3 absoluteVec(Vec3 arg0_m24e601b365cf3336) {
      Vec3 local2_1_m24e601b365cf3336 = Vec3.atLowerCornerOf(this.testInfo.getTestOrigin());
      return StructureTemplate.transform(
         local2_1_m24e601b365cf3336.add(arg0_m24e601b365cf3336), Mirror.NONE, this.testInfo.getRotation(), this.testInfo.getTestOrigin()
      );
   }

   public void assertLivingEntityHasMobEffect(LivingEntity arg0_mecf62e21e2754c28, Holder<MobEffect> arg1_mecf62e21e2754c28, int arg2_mecf62e21e2754c28) {
      MobEffectInstance local4_1_mecf62e21e2754c28 = arg0_mecf62e21e2754c28.getEffect(arg1_mecf62e21e2754c28);
      if (local4_1_mecf62e21e2754c28 == null || local4_1_mecf62e21e2754c28.getAmplifier() != arg2_mecf62e21e2754c28) {
         int local5_3_mecf62e21e2754c28 = arg2_mecf62e21e2754c28 + 1;
         throw new net.minecraft.gametest.framework.GameTestAssertException(
            "Entity "
               + arg0_mecf62e21e2754c28
               + " failed has "
               + arg1_mecf62e21e2754c28.value().getDescriptionId()
               + " x "
               + local5_3_mecf62e21e2754c28
               + " test"
         );
      }
   }

   public void assertContainerContains(BlockPos arg0_m0f86ba77c8cf4133, Item arg1_m0f86ba77c8cf4133) {
      BlockPos local3_1_m0f86ba77c8cf4133 = this.absolutePos(arg0_m0f86ba77c8cf4133);
      BlockEntity local4_2_m0f86ba77c8cf4133 = this.getLevel().getBlockEntity(local3_1_m0f86ba77c8cf4133);
      if (!(local4_2_m0f86ba77c8cf4133 instanceof BaseContainerBlockEntity)) {
         ResourceLocation local5_5_m0f86ba77c8cf4133 = local4_2_m0f86ba77c8cf4133 != null
            ? BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(local4_2_m0f86ba77c8cf4133.getType())
            : null;
         throw new net.minecraft.gametest.framework.GameTestAssertException("Expected a container at " + arg0_m0f86ba77c8cf4133 + ", found " + local5_5_m0f86ba77c8cf4133);
      }

      if (((BaseContainerBlockEntity)local4_2_m0f86ba77c8cf4133).countItem(arg1_m0f86ba77c8cf4133) != 1) {
         throw new net.minecraft.gametest.framework.GameTestAssertException("Container should contain: " + arg1_m0f86ba77c8cf4133);
      }
   }

   public void assertEntityNotPresent(EntityType<?> arg0_m1278cdd006ee128e) {
      List<? extends Entity> local2_1_m1278cdd006ee128e = this.getLevel().getEntities(arg0_m1278cdd006ee128e, this.getBounds(), Entity::isAlive);
      if (!local2_1_m1278cdd006ee128e.isEmpty()) {
         throw new net.minecraft.gametest.framework.GameTestAssertException("Did not expect " + arg0_m1278cdd006ee128e.toShortString() + " to exist");
      }
   }

   public ItemEntity spawnItem(Item arg0_m0a6b36ec177aec3a, Vec3 arg1_m0a6b36ec177aec3a) {
      ServerLevel local3_1_m0a6b36ec177aec3a = this.getLevel();
      Vec3 local4_2_m0a6b36ec177aec3a = this.absoluteVec(arg1_m0a6b36ec177aec3a);
      ItemEntity local5_3_m0a6b36ec177aec3a = new ItemEntity(
         local3_1_m0a6b36ec177aec3a,
         local4_2_m0a6b36ec177aec3a.x,
         local4_2_m0a6b36ec177aec3a.y,
         local4_2_m0a6b36ec177aec3a.z,
         new ItemStack(arg0_m0a6b36ec177aec3a, 1)
      );
      local5_3_m0a6b36ec177aec3a.setDeltaMovement(0.0, 0.0, 0.0);
      local3_1_m0a6b36ec177aec3a.addFreshEntity(local5_3_m0a6b36ec177aec3a);
      return local5_3_m0a6b36ec177aec3a;
   }

   public void assertBlock(BlockPos arg0_m94b60890a449ae9e, Predicate<Block> arg1_m94b60890a449ae9e, Supplier<String> arg2_m94b60890a449ae9e) {
      this.assertBlockState(
         arg0_m94b60890a449ae9e, arg1_mcbdbcaad417b276f -> arg1_m94b60890a449ae9e.test(arg1_mcbdbcaad417b276f.getBlock()), arg2_m94b60890a449ae9e
      );
   }

   public <E extends Mob> E spawnWithNoFreeWill(EntityType<E> arg0_md508263df9d090fd, BlockPos arg1_md508263df9d090fd) {
      E local3_1_md508263df9d090fd = (E)this.spawn(arg0_md508263df9d090fd, arg1_md508263df9d090fd);
      local3_1_md508263df9d090fd.removeFreeWill();
      return local3_1_md508263df9d090fd;
   }

   public void succeedWhenBlockPresent(Block arg0_m294836a6132ca189, BlockPos arg1_m294836a6132ca189) {
      this.succeedWhen(() -> this.assertBlockPresent(arg0_m294836a6132ca189, arg1_m294836a6132ca189));
   }

   public void assertEntityPresent(EntityType<?> arg0_m56dbfd0e294dd1f1) {
      List<? extends Entity> local2_1_m56dbfd0e294dd1f1 = this.getLevel().getEntities(arg0_m56dbfd0e294dd1f1, this.getBounds(), Entity::isAlive);
      if (local2_1_m56dbfd0e294dd1f1.isEmpty()) {
         throw new net.minecraft.gametest.framework.GameTestAssertException("Expected " + arg0_m56dbfd0e294dd1f1.toShortString() + " to exist");
      }
   }

   public <E extends Mob> E spawnWithNoFreeWill(EntityType<E> arg0_mda0888102c809c43, Vec3 arg1_mda0888102c809c43) {
      E local3_1_mda0888102c809c43 = (E)this.spawn(arg0_mda0888102c809c43, arg1_mda0888102c809c43);
      local3_1_mda0888102c809c43.removeFreeWill();
      return local3_1_mda0888102c809c43;
   }

   public BlockState getBlockState(BlockPos arg0_mb1eac11540dca42b) {
      return this.getLevel().getBlockState(this.absolutePos(arg0_mb1eac11540dca42b));
   }

   public void assertItemEntityPresent(Item arg0_m198e51df7a762d28) {
      for (Entity local3_2_m198e51df7a762d28 : this.getLevel().getEntities(EntityType.ITEM, this.getBounds(), Entity::isAlive)) {
         ItemEntity local4_3_m198e51df7a762d28 = (ItemEntity)local3_2_m198e51df7a762d28;
         if (local4_3_m198e51df7a762d28.getItem().getItem().equals(arg0_m198e51df7a762d28)) {
            return;
         }
      }

      throw new net.minecraft.gametest.framework.GameTestAssertException("Expected " + arg0_m198e51df7a762d28.getName().getString() + " item");
   }

   public void useBlock(BlockPos arg0_me87c0dc44b9653c1, Player arg1_me87c0dc44b9653c1) {
      BlockPos local3_1_me87c0dc44b9653c1 = this.absolutePos(arg0_me87c0dc44b9653c1);
      this.useBlock(
         arg0_me87c0dc44b9653c1,
         arg1_me87c0dc44b9653c1,
         new BlockHitResult(Vec3.atCenterOf(local3_1_me87c0dc44b9653c1), Direction.NORTH, local3_1_me87c0dc44b9653c1, true)
      );
   }

   public Vec3 relativeVec(Vec3 arg0_me542820489ae8772) {
      Vec3 local2_1_me542820489ae8772 = Vec3.atLowerCornerOf(this.testInfo.getTestOrigin());
      return StructureTemplate.transform(
         arg0_me542820489ae8772.subtract(local2_1_me542820489ae8772), Mirror.NONE, this.testInfo.getRotation(), this.testInfo.getTestOrigin()
      );
   }

   public void assertBlockNotPresent(Block arg0_m911e524e56683c16, int arg1_m911e524e56683c16, int arg2_m911e524e56683c16, int arg3_m911e524e56683c16) {
      this.assertBlockNotPresent(arg0_m911e524e56683c16, new BlockPos(arg1_m911e524e56683c16, arg2_m911e524e56683c16, arg3_m911e524e56683c16));
   }

   public void pullLever(int arg0_ma8d7f0d58d62b7bb, int arg1_ma8d7f0d58d62b7bb, int arg2_ma8d7f0d58d62b7bb) {
      this.pullLever(new BlockPos(arg0_ma8d7f0d58d62b7bb, arg1_ma8d7f0d58d62b7bb, arg2_ma8d7f0d58d62b7bb));
   }

   public void setNight() {
      this.setDayTime(13000);
   }

   public void assertAtTickTimeContainerContains(long arg0_mdf1812a725d20524, BlockPos arg1_mdf1812a725d20524, Item arg2_mdf1812a725d20524) {
      this.runAtTickTime(arg0_mdf1812a725d20524, () -> this.assertContainerContains(arg1_mdf1812a725d20524, arg2_mdf1812a725d20524));
   }

   public void useBlock(BlockPos arg0_m77595838644b0bd9) {
      this.useBlock(arg0_m77595838644b0bd9, this.makeMockPlayer(GameType.CREATIVE));
   }

   public void succeedIf(Runnable arg0_mb392f0a19499ceed) {
      this.ensureSingleFinalCheck();
      this.testInfo.createSequence().thenWaitUntil(0L, arg0_mb392f0a19499ceed).thenSucceed();
   }

   public void assertFalse(boolean arg0_m493a70f5ce457a0c, String arg1_m493a70f5ce457a0c) {
      if (arg0_m493a70f5ce457a0c) {
         throw new net.minecraft.gametest.framework.GameTestAssertException(arg1_m493a70f5ce457a0c);
      }
   }

   public <T extends Entity> List<T> getEntities(EntityType<T> arg0_m7edd178b3e74661d, BlockPos arg1_m7edd178b3e74661d, double arg2_m7edd178b3e74661d) {
      BlockPos local5_1_m7edd178b3e74661d = this.absolutePos(arg1_m7edd178b3e74661d);
      return this.getLevel().getEntities(arg0_m7edd178b3e74661d, new AABB(local5_1_m7edd178b3e74661d).inflate(arg2_m7edd178b3e74661d), Entity::isAlive);
   }

   public <T extends Entity> List<T> getEntities(EntityType<T> arg0_m519101268043e537) {
      return this.getLevel().getEntities(arg0_m519101268043e537, this.getBounds(), Entity::isAlive);
   }

   public void pressButton(BlockPos arg0_m0f2b35f9ec9a1e3d) {
      this.assertBlockState(arg0_m0f2b35f9ec9a1e3d, arg0_m924a6264aa2809a5 -> arg0_m924a6264aa2809a5.is(BlockTags.BUTTONS), () -> "Expected button");
      BlockPos local2_1_m0f2b35f9ec9a1e3d = this.absolutePos(arg0_m0f2b35f9ec9a1e3d);
      BlockState local3_2_m0f2b35f9ec9a1e3d = this.getLevel().getBlockState(local2_1_m0f2b35f9ec9a1e3d);
      ButtonBlock local4_3_m0f2b35f9ec9a1e3d = (ButtonBlock)local3_2_m0f2b35f9ec9a1e3d.getBlock();
      local4_3_m0f2b35f9ec9a1e3d.press(local3_2_m0f2b35f9ec9a1e3d, this.getLevel(), local2_1_m0f2b35f9ec9a1e3d, null);
   }

   public ItemEntity spawnItem(Item arg0_m541c3ce0e6d3fd78, float arg1_m541c3ce0e6d3fd78, float arg2_m541c3ce0e6d3fd78, float arg3_m541c3ce0e6d3fd78) {
      return this.spawnItem(arg0_m541c3ce0e6d3fd78, new Vec3(arg1_m541c3ce0e6d3fd78, arg2_m541c3ce0e6d3fd78, arg3_m541c3ce0e6d3fd78));
   }

   public <E extends Entity & InventoryCarrier> void assertEntityInventoryContains(
      BlockPos arg0_m028a4c08a5986ce1, EntityType<E> arg1_m028a4c08a5986ce1, Item arg2_m028a4c08a5986ce1
   ) {
      BlockPos local4_1_m028a4c08a5986ce1 = this.absolutePos(arg0_m028a4c08a5986ce1);
      List<E> local5_2_m028a4c08a5986ce1 = this.getLevel()
         .getEntities(arg1_m028a4c08a5986ce1, new AABB(local4_1_m028a4c08a5986ce1), arg0_m13352d224758ce60 -> arg0_m13352d224758ce60.isAlive());
      if (local5_2_m028a4c08a5986ce1.isEmpty()) {
         throw new GameTestAssertPosException(
            "Expected " + arg1_m028a4c08a5986ce1.toShortString() + " to exist", local4_1_m028a4c08a5986ce1, arg0_m028a4c08a5986ce1, this.getTick()
         );
      }

      for (E local7_5_m028a4c08a5986ce1 : local5_2_m028a4c08a5986ce1) {
         if (local7_5_m028a4c08a5986ce1.getInventory().hasAnyMatching(arg1_m8c66cf410754e9ae -> arg1_m8c66cf410754e9ae.is(arg2_m028a4c08a5986ce1))) {
            return;
         }
      }

      throw new GameTestAssertPosException(
         "Entity inventory should contain: " + arg2_m028a4c08a5986ce1, local4_1_m028a4c08a5986ce1, arg0_m028a4c08a5986ce1, this.getTick()
      );
   }

   public void killAllEntitiesOfClass(Class arg0_m723b294aaa609bc7) {
      AABB local2_1_m723b294aaa609bc7 = this.getBounds();
      List<Entity> local3_2_m723b294aaa609bc7 = this.getLevel()
         .getEntitiesOfClass(
            arg0_m723b294aaa609bc7, local2_1_m723b294aaa609bc7.inflate(1.0), arg0_m878d094cb7dfa76d -> !(arg0_m878d094cb7dfa76d instanceof Player)
         );
      local3_2_m723b294aaa609bc7.forEach(arg0_m46da86a2c5b65553 -> arg0_m46da86a2c5b65553.kill(this.getLevel()));
   }

   public void hurt(Entity arg0_m2c3b985c1bcee46a, DamageSource arg1_m2c3b985c1bcee46a, float arg2_m2c3b985c1bcee46a) {
      arg0_m2c3b985c1bcee46a.hurtServer(this.getLevel(), arg1_m2c3b985c1bcee46a, arg2_m2c3b985c1bcee46a);
   }
}
