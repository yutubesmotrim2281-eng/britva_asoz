package net.minecraft.world.level.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public class EyeblossomBlock extends FlowerBlock {
   public static final MapCodec<EyeblossomBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m58ee11c30602b5a6 -> arg0_m58ee11c30602b5a6.group(
            Codec.BOOL.fieldOf("open").forGetter(arg0_m3e277d60bc2af5ed -> arg0_m3e277d60bc2af5ed.type.open), propertiesCodec()
         )
         .apply(arg0_m58ee11c30602b5a6, EyeblossomBlock::new)
   );
   private static final int EYEBLOSSOM_XZ_RANGE = 3;
   private static final int EYEBLOSSOM_Y_RANGE = 2;
   private final EyeblossomBlock.Type type;

   @Override
   public MobEffectInstance getBeeInteractionEffect() {
      return new MobEffectInstance(MobEffects.POISON, 25);
   }

   @Override
   public void animateTick(
      BlockState arg0_me94a313fdae11b76, Level arg1_me94a313fdae11b76, BlockPos arg2_me94a313fdae11b76, RandomSource arg3_me94a313fdae11b76
   ) {
      if (this.type.emitSounds() && arg3_me94a313fdae11b76.nextInt(700) == 0) {
         BlockState local5_1_me94a313fdae11b76 = arg1_me94a313fdae11b76.getBlockState(arg2_me94a313fdae11b76.below());
         if (local5_1_me94a313fdae11b76.is(Blocks.PALE_MOSS_BLOCK)) {
            arg1_me94a313fdae11b76.playLocalSound(
               arg2_me94a313fdae11b76.getX(),
               arg2_me94a313fdae11b76.getY(),
               arg2_me94a313fdae11b76.getZ(),
               SoundEvents.EYEBLOSSOM_IDLE,
               SoundSource.BLOCKS,
               1.0F,
               1.0F,
               false
            );
         }
      }
   }

   public EyeblossomBlock(boolean arg0_mba42ac8ee4ff7f46, BlockBehaviour.Properties arg1_mba42ac8ee4ff7f46) {
      super(
         EyeblossomBlock.Type.fromBoolean(arg0_mba42ac8ee4ff7f46).effect,
         EyeblossomBlock.Type.fromBoolean(arg0_mba42ac8ee4ff7f46).effectDuration,
         arg1_mba42ac8ee4ff7f46
      );
      this.type = EyeblossomBlock.Type.fromBoolean(arg0_mba42ac8ee4ff7f46);
   }

   @Override
   public MapCodec<? extends EyeblossomBlock> codec() {
      return CODEC;
   }

   @Override
   protected void entityInside(BlockState arg0_m828def65fa002e9a, Level arg1_m828def65fa002e9a, BlockPos arg2_m828def65fa002e9a, Entity arg3_m828def65fa002e9a) {
      if (!arg1_m828def65fa002e9a.isClientSide()
         && arg1_m828def65fa002e9a.getDifficulty() != Difficulty.PEACEFUL
         && arg3_m828def65fa002e9a instanceof Bee local5_1_m828def65fa002e9a
         && Bee.attractsBees(arg0_m828def65fa002e9a)
         && !local5_1_m828def65fa002e9a.hasEffect(MobEffects.POISON)) {
         local5_1_m828def65fa002e9a.addEffect(this.getBeeInteractionEffect());
      }
   }

   public EyeblossomBlock(EyeblossomBlock.Type arg0_m6a9c2e5e90c2afb3, BlockBehaviour.Properties arg1_m6a9c2e5e90c2afb3) {
      super(arg0_m6a9c2e5e90c2afb3.effect, arg0_m6a9c2e5e90c2afb3.effectDuration, arg1_m6a9c2e5e90c2afb3);
      this.type = arg0_m6a9c2e5e90c2afb3;
   }

   private boolean tryChangingState(
      BlockState arg0_m668f7d934216ca38, ServerLevel arg1_m668f7d934216ca38, BlockPos arg2_m668f7d934216ca38, RandomSource arg3_m668f7d934216ca38
   ) {
      if (!arg1_m668f7d934216ca38.dimensionType().natural()) {
         return false;
      }

      if (arg1_m668f7d934216ca38.isDay() != this.type.open) {
         return false;
      }

      EyeblossomBlock.Type local5_3_m668f7d934216ca38 = this.type.transform();
      arg1_m668f7d934216ca38.setBlock(arg2_m668f7d934216ca38, local5_3_m668f7d934216ca38.state(), 3);
      arg1_m668f7d934216ca38.gameEvent(GameEvent.BLOCK_CHANGE, arg2_m668f7d934216ca38, GameEvent.Context.of(arg0_m668f7d934216ca38));
      local5_3_m668f7d934216ca38.spawnTransformParticle(arg1_m668f7d934216ca38, arg2_m668f7d934216ca38, arg3_m668f7d934216ca38);
      BlockPos.betweenClosed(arg2_m668f7d934216ca38.offset(-3, -2, -3), arg2_m668f7d934216ca38.offset(3, 2, 3))
         .forEach(
            arg4_ma5bd5282d49884c4 -> {
               BlockState local5_1_ma5bd5282d49884c4 = arg1_m668f7d934216ca38.getBlockState(arg4_ma5bd5282d49884c4);
               if (local5_1_ma5bd5282d49884c4 == arg0_m668f7d934216ca38) {
                  double local6_2_ma5bd5282d49884c4 = Math.sqrt(arg2_m668f7d934216ca38.distSqr(arg4_ma5bd5282d49884c4));
                  int local8_3_ma5bd5282d49884c4 = arg3_m668f7d934216ca38.nextIntBetweenInclusive(
                     (int)(local6_2_ma5bd5282d49884c4 * 5.0), (int)(local6_2_ma5bd5282d49884c4 * 10.0)
                  );
                  arg1_m668f7d934216ca38.scheduleTick(arg4_ma5bd5282d49884c4, arg0_m668f7d934216ca38.getBlock(), local8_3_ma5bd5282d49884c4);
               }
            }
         );
      return true;
   }

   @Override
   protected void tick(
      BlockState arg0_m064950b03c0200ea, ServerLevel arg1_m064950b03c0200ea, BlockPos arg2_m064950b03c0200ea, RandomSource arg3_m064950b03c0200ea
   ) {
      if (this.tryChangingState(arg0_m064950b03c0200ea, arg1_m064950b03c0200ea, arg2_m064950b03c0200ea, arg3_m064950b03c0200ea)) {
         arg1_m064950b03c0200ea.playSound((Player)null, arg2_m064950b03c0200ea, this.type.transform().shortSwitchSound, SoundSource.BLOCKS, 1.0F, 1.0F);
      }

      super.tick(arg0_m064950b03c0200ea, arg1_m064950b03c0200ea, arg2_m064950b03c0200ea, arg3_m064950b03c0200ea);
   }

   @Override
   protected void randomTick(
      BlockState arg0_m4d932f3dc4cf1c4e, ServerLevel arg1_m4d932f3dc4cf1c4e, BlockPos arg2_m4d932f3dc4cf1c4e, RandomSource arg3_m4d932f3dc4cf1c4e
   ) {
      if (this.tryChangingState(arg0_m4d932f3dc4cf1c4e, arg1_m4d932f3dc4cf1c4e, arg2_m4d932f3dc4cf1c4e, arg3_m4d932f3dc4cf1c4e)) {
         arg1_m4d932f3dc4cf1c4e.playSound((Player)null, arg2_m4d932f3dc4cf1c4e, this.type.transform().longSwitchSound, SoundSource.BLOCKS, 1.0F, 1.0F);
      }

      super.randomTick(arg0_m4d932f3dc4cf1c4e, arg1_m4d932f3dc4cf1c4e, arg2_m4d932f3dc4cf1c4e, arg3_m4d932f3dc4cf1c4e);
   }

   public enum Type {
      OPEN(true, MobEffects.BLINDNESS, 11.0F, SoundEvents.EYEBLOSSOM_OPEN_LONG, SoundEvents.EYEBLOSSOM_OPEN, 16545810),
      CLOSED(false, MobEffects.CONFUSION, 7.0F, SoundEvents.EYEBLOSSOM_CLOSE_LONG, SoundEvents.EYEBLOSSOM_CLOSE, 6250335);

      final boolean open;
      final Holder<MobEffect> effect;
      final float effectDuration;
      final SoundEvent longSwitchSound;
      final SoundEvent shortSwitchSound;
      private final int particleColor;

      Type(
         boolean arg2_m55771b71fc87fd5b,
         Holder<MobEffect> arg3_m55771b71fc87fd5b,
         float arg4_m55771b71fc87fd5b,
         SoundEvent arg5_m55771b71fc87fd5b,
         SoundEvent arg6_m55771b71fc87fd5b,
         int arg7_m55771b71fc87fd5b
      ) {
         this.open = arg2_m55771b71fc87fd5b;
         this.effect = arg3_m55771b71fc87fd5b;
         this.effectDuration = arg4_m55771b71fc87fd5b;
         this.longSwitchSound = arg5_m55771b71fc87fd5b;
         this.shortSwitchSound = arg6_m55771b71fc87fd5b;
         this.particleColor = arg7_m55771b71fc87fd5b;
      }

      public Block block() {
         return this.open ? Blocks.OPEN_EYEBLOSSOM : Blocks.CLOSED_EYEBLOSSOM;
      }

      public BlockState state() {
         return this.block().defaultBlockState();
      }

      public EyeblossomBlock.Type transform() {
         return fromBoolean(!this.open);
      }

      public boolean emitSounds() {
         return this.open;
      }

      public static EyeblossomBlock.Type fromBoolean(boolean arg0_md92fabcd371d7673) {
         return arg0_md92fabcd371d7673 ? OPEN : CLOSED;
      }

      public void spawnTransformParticle(ServerLevel arg0_m530917b7437aedce, BlockPos arg1_m530917b7437aedce, RandomSource arg2_m530917b7437aedce) {
         Vec3 local4_1_m530917b7437aedce = arg1_m530917b7437aedce.getCenter();
         double local5_2_m530917b7437aedce = 0.5 + arg2_m530917b7437aedce.nextDouble();
         Vec3 local7_3_m530917b7437aedce = new Vec3(
            arg2_m530917b7437aedce.nextDouble() - 0.5, arg2_m530917b7437aedce.nextDouble() + 1.0, arg2_m530917b7437aedce.nextDouble() - 0.5
         );
         Vec3 local8_4_m530917b7437aedce = local4_1_m530917b7437aedce.add(local7_3_m530917b7437aedce.scale(local5_2_m530917b7437aedce));
         TrailParticleOption local9_5_m530917b7437aedce = new TrailParticleOption(
            local8_4_m530917b7437aedce, this.particleColor, (int)(20.0 * local5_2_m530917b7437aedce)
         );
         arg0_m530917b7437aedce.sendParticles(
            local9_5_m530917b7437aedce, local4_1_m530917b7437aedce.x, local4_1_m530917b7437aedce.y, local4_1_m530917b7437aedce.z, 1, 0.0, 0.0, 0.0, 0.0
         );
      }

      public SoundEvent longSwitchSound() {
         return this.longSwitchSound;
      }
   }
}
