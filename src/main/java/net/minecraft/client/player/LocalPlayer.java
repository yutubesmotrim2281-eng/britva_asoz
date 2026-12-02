package net.minecraft.client.player;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.SprintStateEvent;
import baritone.api.event.events.type.EventState;
import baritone.behavior.LookBehavior;
import baritone.utils.InputOverrideHandler;
import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.event.impl.MotionEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.impl.combat.KillAura;
import britva.client.module.impl.movement.NoPush;
import britva.client.module.impl.movement.Sprint;
import britva.client.module.impl.player.VBSuckerPerformanceProfiler;
import britva.client.util.rotation.CameraRotationHandler;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.CommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.client.gui.screens.inventory.JigsawBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.MinecartCommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.client.gui.screens.inventory.StructureBlockEditScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.resources.sounds.AmbientSoundHandler;
import net.minecraft.client.resources.sounds.BiomeAmbientSoundsHandler;
import net.minecraft.client.resources.sounds.BubbleColumnAmbientSoundHandler;
import net.minecraft.client.resources.sounds.ElytraOnPlayerSoundInstance;
import net.minecraft.client.resources.sounds.RidingMinecartSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.UnderwaterAmbientSoundHandler;
import net.minecraft.client.resources.sounds.UnderwaterAmbientSoundInstances;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundRecipeBookSeenRecipePacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.StatsCounter;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.TickThrottler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import sg.ClientTraceLog;
import sg.HitParticleBursts;
import sg.NeuroBoostCoordinator;
import sg.MovementTraceRecorder;
import sg.BotDebugLog;
import sg.InventorySnapshotRecovery;

@OnlyIn(Dist.CLIENT)
public class LocalPlayer extends AbstractClientPlayer {
   public static final Logger LOGGER = LogUtils.getLogger();
   private static final int POSITION_REMINDER_INTERVAL = 20;
   private static final int WATER_VISION_MAX_TIME = 600;
   private static final int WATER_VISION_QUICK_TIME = 100;
   private static final float WATER_VISION_QUICK_PERCENT = 0.6F;
   private static final double SUFFOCATING_COLLISION_CHECK_SCALE = 0.35;
   private static final double MINOR_COLLISION_ANGLE_THRESHOLD_RADIAN = 0.13962634F;
   public static final float USING_ITEM_SPEED_FACTOR = 0.2F;
   public final ClientPacketListener connection;
   private final StatsCounter stats;
   private final ClientRecipeBook recipeBook;
   private final TickThrottler dropSpamThrottler = new TickThrottler(20, 1280);
   private final List<AmbientSoundHandler> ambientSoundHandlers = Lists.newArrayList();
   private int permissionLevel = 0;
   private double xLast;
   private double yLast;
   private double zLast;
   private float yRotLast;
   private float xRotLast;
   private boolean lastOnGround;
   private boolean lastHorizontalCollision;
   private boolean crouching;
   private boolean wasShiftKeyDown;
   private boolean wasSprinting;
   private boolean sprintPrev;
   private int sprintHold;
   private int sprintUrgentTick = -1073741824;
   private static final int SPRINT_HOLD_MIN = 4;
   private static final int SPRINT_HOLD_MAX = 11;
   private static final double SPRINT_HOLD_SKIP = 0.3;
   private int positionReminder;
   private boolean flashOnSetHealth;
   public ClientInput input = new ClientInput();
   private Input lastSentInput = Input.EMPTY;
   protected final Minecraft minecraft;
   protected int sprintTriggerTime;
   public float yBob;
   public float xBob;
   public boolean serverSprintState;
   public float yBobO;
   public float xBobO;
   private int jumpRidingTicks;
   private float jumpRidingScale;
   public float spinningEffectIntensity;
   public float oSpinningEffectIntensity;
   private boolean startedUsingItem;
   @Nullable
   private InteractionHand usingItemHand;
   private boolean handsBusy;
   private boolean autoJumpEnabled = true;
   private int autoJumpTime;
   private boolean wasFallFlying;
   private int waterVisionTime;
   private boolean showDeathScreen = true;
   private boolean doLimitedCrafting = false;
   private double britvaLastSpeed;
   private long britvaStopAt;
   private long britvaRotOrderAt;
   private int britvaTickedAt = -1;
   private final MotionEvent motionEvent = new MotionEvent(0.0, 0.0, 0.0, 0.0F, 0.0F, false, null);

   @Override
   public void handleCreativeModeItemDrop(ItemStack arg0_ma2c9c8da665c259d) {
      this.minecraft.gameMode.handleCreativeModeItemDrop(arg0_ma2c9c8da665c259d);
   }

   private void sendPosition() {
      if (!sg.NeuroBoostCoordinator.isControlledPlayer(this)) {
         this.sendIsSprintingIfNeeded();
         BotSession local1_2_m71a12eae5dff0b2e = BotSessionManager.getInstance().findSessionForPlayer(this);
         if (this.isControlledCamera() || local1_2_m71a12eae5dff0b2e != null) {
            this.motionEvent.setX(this.getX());
            this.motionEvent.setY(this.getY());
            this.motionEvent.setZ(this.getZ());
            this.motionEvent.setYaw(this.getYRot());
            this.motionEvent.setPitch(this.getXRot());
            this.motionEvent.setOnGround(this.onGround());
            BritvaClient.getInstance().getEventBus().post(this.motionEvent);
            if (this.motionEvent.isCancelled()) {
               this.motionEvent.setCancelled(false);
               return;
            }

            double local2_5_m71a12eae5dff0b2e = this.motionEvent.getX() - this.xLast;
            double local4_6_m71a12eae5dff0b2e = this.motionEvent.getY() - this.yLast;
            double local6_7_m71a12eae5dff0b2e = this.motionEvent.getZ() - this.zLast;
            double local8_8_m71a12eae5dff0b2e = this.motionEvent.getYaw() - this.yRotLast;
            double local10_9_m71a12eae5dff0b2e = this.motionEvent.getPitch() - this.xRotLast;
            this.positionReminder++;
            boolean local12_13_m71a12eae5dff0b2e = Mth.lengthSquared(local2_5_m71a12eae5dff0b2e, local4_6_m71a12eae5dff0b2e, local6_7_m71a12eae5dff0b2e)
                  > Mth.square(2.0E-4)
               || this.positionReminder >= 20;
            boolean local13_17_m71a12eae5dff0b2e = local8_8_m71a12eae5dff0b2e != 0.0 || local10_9_m71a12eae5dff0b2e != 0.0;
            char local14_24_m71a12eae5dff0b2e = (char)(local12_13_m71a12eae5dff0b2e && local13_17_m71a12eae5dff0b2e
               ? 66
               : (
                  local12_13_m71a12eae5dff0b2e
                     ? 80
                     : (
                        local13_17_m71a12eae5dff0b2e
                           ? 82
                           : (this.lastOnGround == this.motionEvent.isOnGround() && this.lastHorizontalCollision == this.horizontalCollision ? 45 : 83)
                     )
               ));
            sg.MovementTraceRecorder.recordPacketPosition(
               this,
               this.motionEvent.getX(),
               this.motionEvent.getY(),
               this.motionEvent.getZ(),
               this.motionEvent.getYaw(),
               this.motionEvent.getPitch(),
               this.motionEvent.isOnGround(),
               local14_24_m71a12eae5dff0b2e
            );
            if (local12_13_m71a12eae5dff0b2e && local13_17_m71a12eae5dff0b2e) {
               this.connection
                  .send(
                     new ServerboundMovePlayerPacket.PosRot(
                        this.motionEvent.getX(),
                        this.motionEvent.getY(),
                        this.motionEvent.getZ(),
                        this.motionEvent.getYaw(),
                        this.motionEvent.getPitch(),
                        this.motionEvent.isOnGround(),
                        this.horizontalCollision
                     )
                  );
            } else if (local12_13_m71a12eae5dff0b2e) {
               this.connection
                  .send(
                     new ServerboundMovePlayerPacket.Pos(
                        this.motionEvent.getX(), this.motionEvent.getY(), this.motionEvent.getZ(), this.motionEvent.isOnGround(), this.horizontalCollision
                     )
                  );
            } else if (local13_17_m71a12eae5dff0b2e) {
               this.connection
                  .send(
                     new ServerboundMovePlayerPacket.Rot(
                        this.motionEvent.getYaw(), this.motionEvent.getPitch(), this.motionEvent.isOnGround(), this.horizontalCollision
                     )
                  );
            } else if (this.lastOnGround != this.motionEvent.isOnGround() || this.lastHorizontalCollision != this.horizontalCollision) {
               this.connection.send(new ServerboundMovePlayerPacket.StatusOnly(this.onGround(), this.horizontalCollision));
            }

            if (local12_13_m71a12eae5dff0b2e) {
               this.xLast = this.motionEvent.getX();
               this.yLast = this.motionEvent.getY();
               this.zLast = this.motionEvent.getZ();
               this.positionReminder = 0;
            }

            if (local13_17_m71a12eae5dff0b2e) {
               this.yRotLast = this.motionEvent.getYaw();
               this.xRotLast = this.motionEvent.getPitch();
            }

            this.lastOnGround = this.motionEvent.isOnGround();
            this.lastHorizontalCollision = this.horizontalCollision;
            this.autoJumpEnabled = this.minecraft.options.autoJump().get();
            if (local1_2_m71a12eae5dff0b2e != null) {
               local1_2_m71a12eae5dff0b2e.setLastMovementPacketAt(System.currentTimeMillis());
            }
         }
      }
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m800b825c21864910) {
      super.onSyncedDataUpdated(arg0_m800b825c21864910);
      if (DATA_LIVING_ENTITY_FLAGS.equals(arg0_m800b825c21864910)) {
         boolean local2_3_m800b825c21864910 = (this.entityData.get(DATA_LIVING_ENTITY_FLAGS) & 1) > 0;
         InteractionHand local3_6_m800b825c21864910 = (this.entityData.get(DATA_LIVING_ENTITY_FLAGS) & 2) > 0
            ? InteractionHand.OFF_HAND
            : InteractionHand.MAIN_HAND;
         if (local2_3_m800b825c21864910 && !this.startedUsingItem) {
            this.startUsingItem(local3_6_m800b825c21864910);
         } else if (!local2_3_m800b825c21864910 && this.startedUsingItem) {
            this.stopUsingItem();
         }
      }

      if (DATA_SHARED_FLAGS_ID.equals(arg0_m800b825c21864910) && this.isFallFlying() && !this.wasFallFlying && !BotSessionManager.getInstance().isContextSwapped()) {
         this.minecraft.getSoundManager().play(new ElytraOnPlayerSoundInstance(this));
      }
   }

   @Override
   public void openTextEdit(SignBlockEntity arg0_m1b5c2d1fe6e11727, boolean arg1_m1b5c2d1fe6e11727) {
      if (arg0_m1b5c2d1fe6e11727 instanceof HangingSignBlockEntity local3_1_m1b5c2d1fe6e11727) {
         this.minecraft.setScreen(new HangingSignEditScreen(local3_1_m1b5c2d1fe6e11727, arg1_m1b5c2d1fe6e11727, this.minecraft.isTextFilteringEnabled()));
      } else {
         this.minecraft.setScreen(new SignEditScreen(arg0_m1b5c2d1fe6e11727, arg1_m1b5c2d1fe6e11727, this.minecraft.isTextFilteringEnabled()));
      }
   }

   @Override
   public void playNotifySound(
      SoundEvent arg0_m275be0f288a6e006, SoundSource arg1_m275be0f288a6e006, float arg2_m275be0f288a6e006, float arg3_m275be0f288a6e006
   ) {
      this.level()
         .playLocalSound(
            this.getX(), this.getY(), this.getZ(), arg0_m275be0f288a6e006, arg1_m275be0f288a6e006, arg2_m275be0f288a6e006, arg3_m275be0f288a6e006, false
         );
   }

   private void handleConfusionTransitionEffect(boolean arg0_mf00b584f072f9ade) {
      this.oSpinningEffectIntensity = this.spinningEffectIntensity;
      float local2_1_mf00b584f072f9ade = 0.0F;
      if (arg0_mf00b584f072f9ade && this.portalProcess != null && this.portalProcess.isInsidePortalThisTick()) {
         if (this.minecraft.screen != null
            && !this.minecraft.screen.isPauseScreen()
            && !(this.minecraft.screen instanceof DeathScreen)
            && !(this.minecraft.screen instanceof WinScreen)) {
            if (this.minecraft.screen instanceof AbstractContainerScreen) {
               this.closeContainer();
            }

            this.minecraft.setScreen(null);
         }

         if (this.spinningEffectIntensity == 0.0F) {
            this.minecraft
               .getSoundManager()
               .play(SimpleSoundInstance.forLocalAmbience(SoundEvents.PORTAL_TRIGGER, this.random.nextFloat() * 0.4F + 0.8F, 0.25F));
         }

         local2_1_mf00b584f072f9ade = 0.0125F;
         this.portalProcess.setAsInsidePortalThisTick(false);
      } else if (this.hasEffect(MobEffects.CONFUSION) && !this.getEffect(MobEffects.CONFUSION).endsWithin(60)) {
         local2_1_mf00b584f072f9ade = 0.006666667F;
      } else if (this.spinningEffectIntensity > 0.0F) {
         local2_1_mf00b584f072f9ade = -0.05F;
      }

      this.spinningEffectIntensity = Mth.clamp(this.spinningEffectIntensity + local2_1_mf00b584f072f9ade, 0.0F, 1.0F);
   }

   @Nullable
   @Override
   public MobEffectInstance removeEffectNoUpdate(Holder<MobEffect> arg0_m991a8e20399c3e9f) {
      if (arg0_m991a8e20399c3e9f.is(MobEffects.CONFUSION)) {
         this.oSpinningEffectIntensity = 0.0F;
         this.spinningEffectIntensity = 0.0F;
      }

      return super.removeEffectNoUpdate(arg0_m991a8e20399c3e9f);
   }

   @Override
   public void openStructureBlock(StructureBlockEntity arg0_m93043c2a5b7c9ef1) {
      this.minecraft.setScreen(new StructureBlockEditScreen(arg0_m93043c2a5b7c9ef1));
   }

   public boolean isHandsBusy() {
      return this.handsBusy;
   }

   @Override
   public void handleEntityEvent(byte arg0_m9bbf3f2976ac1f8f) {
      if (arg0_m9bbf3f2976ac1f8f >= 24 && arg0_m9bbf3f2976ac1f8f <= 28) {
         this.setPermissionLevel(arg0_m9bbf3f2976ac1f8f - 24);
      } else {
         super.handleEntityEvent(arg0_m9bbf3f2976ac1f8f);
      }
   }

   public void resetPos() {
      this.setPose(Pose.STANDING);
      if (this.level() != null) {
         for (double local1_1_m42c050bbb7455145 = this.getY();
            local1_1_m42c050bbb7455145 > this.level().getMinY() && local1_1_m42c050bbb7455145 <= this.level().getMaxY();
            local1_1_m42c050bbb7455145++
         ) {
            this.setPos(this.getX(), local1_1_m42c050bbb7455145, this.getZ());
            if (this.level().noCollision(this)) {
               break;
            }
         }

         this.setDeltaMovement(Vec3.ZERO);
         this.setXRot(0.0F);
      }

      this.setHealth(this.getMaxHealth());
      this.deathTime = 0;
   }

   @Override
   public void stopUsingItem() {
      super.stopUsingItem();
      this.startedUsingItem = false;
   }

   private void britvaWatchRotOrder(float arg0_m33d11b164b1fb81b, float arg1_m33d11b164b1fb81b) {
      if (this.isFallFlying()) {
         float local3_2_m33d11b164b1fb81b = Math.abs(Mth.wrapDegrees(this.getYRot() - arg0_m33d11b164b1fb81b));
         float local4_3_m33d11b164b1fb81b = Math.abs(this.getXRot() - arg1_m33d11b164b1fb81b);
         if (!(local3_2_m33d11b164b1fb81b < 0.05F) || !(local4_3_m33d11b164b1fb81b < 0.05F)) {
            long local5_5_m33d11b164b1fb81b = System.currentTimeMillis();
            if (local5_5_m33d11b164b1fb81b - this.britvaRotOrderAt >= 1000L) {
               this.britvaRotOrderAt = local5_5_m33d11b164b1fb81b;
               sg.ClientTraceLog.log(
                  "rot",
                  String.format(
                     Locale.ROOT,
                     "угол переставлен ПОСЛЕ физики: летели по %.1f/%.1f, в пакет уйдёт %.1f/%.1f (разница %.1f/%.1f), скорость %.3f",
                     arg0_m33d11b164b1fb81b,
                     arg1_m33d11b164b1fb81b,
                     this.getYRot(),
                     this.getXRot(),
                     local3_2_m33d11b164b1fb81b,
                     local4_3_m33d11b164b1fb81b,
                     this.getDeltaMovement().length()
                  )
               );
            }
         }
      }
   }

   @Override
   public boolean canDropItems() {
      return this.dropSpamThrottler.isUnderThreshold();
   }

   @Override
   public void move(MoverType arg0_m09957f6bfb76ebd4, Vec3 arg1_m09957f6bfb76ebd4) {
      double local3_1_m09957f6bfb76ebd4 = this.getX();
      double local5_2_m09957f6bfb76ebd4 = this.getZ();
      super.move(arg0_m09957f6bfb76ebd4, arg1_m09957f6bfb76ebd4);
      float local7_3_m09957f6bfb76ebd4 = (float)(this.getX() - local3_1_m09957f6bfb76ebd4);
      float local8_4_m09957f6bfb76ebd4 = (float)(this.getZ() - local5_2_m09957f6bfb76ebd4);
      this.updateAutoJump(local7_3_m09957f6bfb76ebd4, local8_4_m09957f6bfb76ebd4);
      this.walkDist = this.walkDist + Mth.length(local7_3_m09957f6bfb76ebd4, local8_4_m09957f6bfb76ebd4) * 0.6F;
   }

   @Override
   public boolean isUsingItem() {
      return this.startedUsingItem;
   }

   private boolean baritoneTryFallFlying(LocalPlayer arg0_m0f6c823cc8060c28) {
      IBaritone local2_1_m0f6c823cc8060c28 = BaritoneAPI.getProvider().getBaritoneForPlayer(arg0_m0f6c823cc8060c28);
      return local2_1_m0f6c823cc8060c28 != null && local2_1_m0f6c823cc8060c28.getPathingBehavior().isPathing()
         ? false
         : arg0_m0f6c823cc8060c28.tryToStartFallFlying();
   }

   private boolean mayKeepSprinting() {
      return this.input.hasForwardImpulse()
         && this.hasEnoughFoodToStartSprinting()
         && (!this.horizontalCollision || this.minorHorizontalCollision)
         && (!this.isInWater() || this.isUnderWater());
   }

   @Override
   public boolean isSuppressingSlidingDownLadder() {
      return !this.getAbilities().flying && super.isSuppressingSlidingDownLadder();
   }

   private void steadySprint() {
      if (this.isInWater()) {
         this.sprintHold = 0;
         this.sprintPrev = this.isSprinting();
      } else if (!this.baritoneDrives()) {
         this.sprintHold = 0;
         this.sprintPrev = this.isSprinting();
      } else {
         boolean local1_3_mf9071e0a75ebe58c = this.isSprinting();
         if (local1_3_mf9071e0a75ebe58c != this.sprintPrev) {
            boolean local2_7_mf9071e0a75ebe58c = this.sprintUrgentTick == this.tickCount || !local1_3_mf9071e0a75ebe58c && !this.mayKeepSprinting();
            if (!local2_7_mf9071e0a75ebe58c && this.sprintHold > 0) {
               this.setSprinting(this.sprintPrev);
               local1_3_mf9071e0a75ebe58c = this.sprintPrev;
            } else if (this.random.nextDouble() < 0.3) {
               this.sprintHold = 0;
            } else {
               this.sprintHold = 4 + this.random.nextInt(8);
            }
         }

         if (this.sprintHold > 0) {
            this.sprintHold--;
         }

         this.sprintPrev = local1_3_mf9071e0a75ebe58c;
      }
   }

   public boolean shouldShowDeathScreen() {
      return this.showDeathScreen;
   }

   private boolean suffocatesAt(BlockPos arg0_md6b59a10d1c537c8) {
      NoPush local2_1_md6b59a10d1c537c8 = NoPush.INSTANCE.get();
      if (local2_1_md6b59a10d1c537c8.isEnabled()) {
         return false;
      }

      AABB local3_3_md6b59a10d1c537c8 = this.getBoundingBox();
      AABB local4_4_md6b59a10d1c537c8 = new AABB(
            arg0_md6b59a10d1c537c8.getX(),
            local3_3_md6b59a10d1c537c8.minY,
            arg0_md6b59a10d1c537c8.getZ(),
            arg0_md6b59a10d1c537c8.getX() + 1.0,
            local3_3_md6b59a10d1c537c8.maxY,
            arg0_md6b59a10d1c537c8.getZ() + 1.0
         )
         .deflate(1.0E-7);
      return this.level().collidesWithSuffocatingBlock(this, local4_4_md6b59a10d1c537c8);
   }

   @Override
   public float getViewXRot(float arg0_m9cd79b367a96ceb7) {
      return this.getXRot();
   }

   public void sprintCutUrgent() {
      this.sprintUrgentTick = this.tickCount;
   }

   public Portal.Transition getActivePortalLocalTransition() {
      return this.portalProcess == null ? Portal.Transition.NONE : this.portalProcess.getPortalLocalTransition();
   }

   private boolean isMoving() {
      Vec2 local1_1_m63556614f46174cf = this.input.getMoveVector();
      return local1_1_m63556614f46174cf.x != 0.0F || local1_1_m63556614f46174cf.y != 0.0F;
   }

   protected boolean isControlledCamera() {
      return this.minecraft.getCameraEntity() == this;
   }

   @Override
   public void openMinecartCommandBlock(BaseCommandBlock arg0_m7940dd29cf1de5cd) {
      this.minecraft.setScreen(new MinecartCommandBlockEditScreen(arg0_m7940dd29cf1de5cd));
   }

   @Override
   public void openItemGui(ItemStack arg0_m0b190e14965de349, InteractionHand arg1_m0b190e14965de349) {
      WritableBookContent local3_1_m0b190e14965de349 = arg0_m0b190e14965de349.get(DataComponents.WRITABLE_BOOK_CONTENT);
      if (local3_1_m0b190e14965de349 != null) {
         this.minecraft.setScreen(new BookEditScreen(this, arg0_m0b190e14965de349, arg1_m0b190e14965de349, local3_1_m0b190e14965de349));
      }
   }

   @Override
   public InteractionHand getUsedItemHand() {
      return Objects.requireNonNullElse(this.usingItemHand, InteractionHand.MAIN_HAND);
   }

   @Override
   public void removeVehicle() {
      super.removeVehicle();
      this.handsBusy = false;
   }

   @Override
   public void startUsingItem(InteractionHand arg0_mc3885dd80cc5eb34) {
      ItemStack local2_1_mc3885dd80cc5eb34 = this.getItemInHand(arg0_mc3885dd80cc5eb34);
      if (!local2_1_mc3885dd80cc5eb34.isEmpty() && !this.isUsingItem()) {
         super.startUsingItem(arg0_mc3885dd80cc5eb34);
         this.startedUsingItem = true;
         this.usingItemHand = arg0_mc3885dd80cc5eb34;
      }
   }

   private boolean hasEnoughImpulseToStartSprinting() {
      double local1_1_m3e69b5ea60a0b12e = 0.8;
      return this.isUnderWater() ? this.input.hasForwardImpulse() : this.input.forwardImpulse >= 0.8;
   }

   private boolean hasBlindness() {
      return this.hasEffect(MobEffects.BLINDNESS);
   }

   @Override
   public void openCommandBlock(CommandBlockEntity arg0_md80d6d50c4841e6a) {
      this.minecraft.setScreen(new CommandBlockEditScreen(arg0_md80d6d50c4841e6a));
   }

   public boolean drop(boolean arg0_md2666e72f5edb25a) {
      if (sg.NeuroBoostCoordinator.isControlledPlayer(this)) {
         return false;
      }

      ServerboundPlayerActionPacket.Action local2_4_md2666e72f5edb25a = arg0_md2666e72f5edb25a
         ? ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS
         : ServerboundPlayerActionPacket.Action.DROP_ITEM;
      ItemStack local3_5_md2666e72f5edb25a = this.getInventory().removeFromSelected(arg0_md2666e72f5edb25a);
      this.connection.send(new ServerboundPlayerActionPacket(local2_4_md2666e72f5edb25a, BlockPos.ZERO, Direction.DOWN));
      return !local3_5_md2666e72f5edb25a.isEmpty();
   }

   private boolean isRidingCamel() {
      return this.getVehicle() != null && this.getVehicle().getType() == EntityType.CAMEL;
   }

   public LocalPlayer(
      Minecraft arg0_m4d4ed9bfa1fd8044,
      ClientLevel arg1_m4d4ed9bfa1fd8044,
      ClientPacketListener arg2_m4d4ed9bfa1fd8044,
      StatsCounter arg3_m4d4ed9bfa1fd8044,
      ClientRecipeBook arg4_m4d4ed9bfa1fd8044,
      boolean arg5_m4d4ed9bfa1fd8044,
      boolean arg6_m4d4ed9bfa1fd8044
   ) {
      super(arg1_m4d4ed9bfa1fd8044, arg2_m4d4ed9bfa1fd8044.getLocalGameProfile());
      this.minecraft = arg0_m4d4ed9bfa1fd8044;
      this.connection = arg2_m4d4ed9bfa1fd8044;
      this.serverSprintState = arg6_m4d4ed9bfa1fd8044;
      this.stats = arg3_m4d4ed9bfa1fd8044;
      this.recipeBook = arg4_m4d4ed9bfa1fd8044;
      this.wasShiftKeyDown = arg5_m4d4ed9bfa1fd8044;
      this.wasSprinting = arg6_m4d4ed9bfa1fd8044;
      this.ambientSoundHandlers.add(new UnderwaterAmbientSoundHandler(this, arg0_m4d4ed9bfa1fd8044.getSoundManager()));
      this.ambientSoundHandlers.add(new BubbleColumnAmbientSoundHandler(this));
      this.ambientSoundHandlers.add(new BiomeAmbientSoundsHandler(this, arg0_m4d4ed9bfa1fd8044.getSoundManager(), arg1_m4d4ed9bfa1fd8044.getBiomeManager()));
   }

   public void sendOpenInventory() {
      this.connection.send(new ServerboundPlayerCommandPacket(this, ServerboundPlayerCommandPacket.Action.OPEN_INVENTORY));
   }

   @Override
   public void rideTick() {
      IBaritone local1_1_m0ebe91bc187a6553 = BaritoneAPI.getProvider().getBaritoneForPlayer(this);
      if (local1_1_m0ebe91bc187a6553 != null) {
         ((LookBehavior)local1_1_m0ebe91bc187a6553.getLookBehavior()).pig();
      }

      super.rideTick();
      this.handsBusy = false;
      if (this.getControlledVehicle() instanceof AbstractBoat local2_3_m0ebe91bc187a6553) {
         local2_3_m0ebe91bc187a6553.setInput(
            this.input.keyPresses.left(), this.input.keyPresses.right(), this.input.keyPresses.forward(), this.input.keyPresses.backward()
         );
         this.handsBusy = this.handsBusy
            | (this.input.keyPresses.left() || this.input.keyPresses.right() || this.input.keyPresses.forward() || this.input.keyPresses.backward());
      }
   }

   public boolean isServerSprintState() {
      return this.wasSprinting;
   }

   private void moveTowardsClosestSpace(double arg0_m606aae7bf2b139fa, double arg1_m606aae7bf2b139fa) {
      BlockPos local5_1_m606aae7bf2b139fa = BlockPos.containing(arg0_m606aae7bf2b139fa, this.getY(), arg1_m606aae7bf2b139fa);
      if (this.suffocatesAt(local5_1_m606aae7bf2b139fa)) {
         double local6_2_m606aae7bf2b139fa = arg0_m606aae7bf2b139fa - local5_1_m606aae7bf2b139fa.getX();
         double local8_3_m606aae7bf2b139fa = arg1_m606aae7bf2b139fa - local5_1_m606aae7bf2b139fa.getZ();
         Direction local10_4_m606aae7bf2b139fa = null;
         double local11_5_m606aae7bf2b139fa = Double.MAX_VALUE;
         Direction[] local13_6_m606aae7bf2b139fa = new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH};

         for (Direction local17_8_m606aae7bf2b139fa : local13_6_m606aae7bf2b139fa) {
            double local18_9_m606aae7bf2b139fa = local17_8_m606aae7bf2b139fa.getAxis().choose(local6_2_m606aae7bf2b139fa, 0.0, local8_3_m606aae7bf2b139fa);
            double local20_12_m606aae7bf2b139fa = local17_8_m606aae7bf2b139fa.getAxisDirection() == Direction.AxisDirection.POSITIVE
               ? 1.0 - local18_9_m606aae7bf2b139fa
               : local18_9_m606aae7bf2b139fa;
            if (local20_12_m606aae7bf2b139fa < local11_5_m606aae7bf2b139fa
               && !this.suffocatesAt(local5_1_m606aae7bf2b139fa.relative(local17_8_m606aae7bf2b139fa))) {
               local11_5_m606aae7bf2b139fa = local20_12_m606aae7bf2b139fa;
               local10_4_m606aae7bf2b139fa = local17_8_m606aae7bf2b139fa;
            }
         }

         if (local10_4_m606aae7bf2b139fa != null) {
            Vec3 local14_15_m606aae7bf2b139fa = this.getDeltaMovement();
            if (local10_4_m606aae7bf2b139fa.getAxis() == Direction.Axis.X) {
               this.setDeltaMovement(0.1 * local10_4_m606aae7bf2b139fa.getStepX(), local14_15_m606aae7bf2b139fa.y, local14_15_m606aae7bf2b139fa.z);
            } else {
               this.setDeltaMovement(local14_15_m606aae7bf2b139fa.x, local14_15_m606aae7bf2b139fa.y, 0.1 * local10_4_m606aae7bf2b139fa.getStepZ());
            }
         }
      }
   }

   @Override
   public Vec3 getRopeHoldPosition(float arg0_m03adbf710998609c) {
      if (this.minecraft.options.getCameraType().isFirstPerson()) {
         float local2_1_m03adbf710998609c = Mth.lerp(arg0_m03adbf710998609c * 0.5F, this.getYRot(), this.yRotO) * (float) (Math.PI / 180.0);
         float local3_2_m03adbf710998609c = Mth.lerp(arg0_m03adbf710998609c * 0.5F, this.getXRot(), this.xRotO) * (float) (Math.PI / 180.0);
         double local4_5_m03adbf710998609c = this.getMainArm() == HumanoidArm.RIGHT ? -1.0 : 1.0;
         Vec3 local6_6_m03adbf710998609c = new Vec3(0.39 * local4_5_m03adbf710998609c, -0.6, 0.3);
         return local6_6_m03adbf710998609c.xRot(-local3_2_m03adbf710998609c).yRot(-local2_1_m03adbf710998609c).add(this.getEyePosition(arg0_m03adbf710998609c));
      } else {
         return super.getRopeHoldPosition(arg0_m03adbf710998609c);
      }
   }

   @Override
   public void magicCrit(Entity arg0_m4393d26bc6aac7d2) {
      this.minecraft.particleEngine.createTrackingEmitter(arg0_m4393d26bc6aac7d2, ParticleTypes.ENCHANTED_HIT);
   }

   @Override
   public boolean startRiding(Entity arg0_m0e32dc2b9f5d32e6, boolean arg1_m0e32dc2b9f5d32e6) {
      if (!super.startRiding(arg0_m0e32dc2b9f5d32e6, arg1_m0e32dc2b9f5d32e6)) {
         return false;
      }

      if (arg0_m0e32dc2b9f5d32e6 instanceof AbstractMinecart) {
         this.minecraft.getSoundManager().play(new RidingMinecartSoundInstance(this, (AbstractMinecart)arg0_m0e32dc2b9f5d32e6, true));
         this.minecraft.getSoundManager().play(new RidingMinecartSoundInstance(this, (AbstractMinecart)arg0_m0e32dc2b9f5d32e6, false));
      }

      return true;
   }

   @Override
   public boolean isUnderWater() {
      return this.wasUnderwater;
   }

   @Override
   public boolean isShiftKeyDown() {
      return this.input.keyPresses.shift();
   }

   @Override
   public void tick() {
      int local1_1_mb6fafb56f844676b = BotSessionManager.getTickCount();
      if (this.britvaTickedAt == local1_1_mb6fafb56f844676b) {
         sg.BotDebugLog.logThrottled("tick", "двойной", 1000L, "ДВОЙНОЙ тик игрока " + this.getGameProfile().getName() + " — второй пропущен");
      } else {
         this.britvaTickedAt = local1_1_mb6fafb56f844676b;
         sg.InventorySnapshotRecovery.tick(this);
         this.britvaWatchStop();
         BritvaClient.getInstance().getEventBus().post(new PlayerUpdateEvent.PrePlayerTickEvent(MinecraftAccess.partialTick));
         this.tickClientLoadTimeout();
         if (this.hasClientLoaded()) {
            this.dropSpamThrottler.tick();
            float local2_3_mb6fafb56f844676b = this.getYRot();
            float local3_4_mb6fafb56f844676b = this.getXRot();
            super.tick();
            IBaritone local4_5_mb6fafb56f844676b = BaritoneAPI.getProvider().getBaritoneForPlayer(this);
            if (local4_5_mb6fafb56f844676b != null) {
               long local5_6_mb6fafb56f844676b = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.BARITONE);
               local4_5_mb6fafb56f844676b.getGameEventHandler().onPlayerUpdate(new baritone.api.event.events.PlayerUpdateEvent(EventState.PRE));
               VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.BARITONE, local5_6_mb6fafb56f844676b);
            }

            BritvaClient.getInstance().getEventBus().post(new PlayerUpdateEvent(MinecraftAccess.partialTick));
            this.britvaWatchRotOrder(local2_3_mb6fafb56f844676b, local3_4_mb6fafb56f844676b);
            if (sg.NeuroBoostCoordinator.isControlledPlayer(this)) {
               this.lastSentInput = this.input.keyPresses;
               this.wasShiftKeyDown = this.isShiftKeyDown();
               this.wasSprinting = this.isSprinting();
            } else {
               this.sendShiftKeyState();
               if (!this.lastSentInput.equals(this.input.keyPresses)) {
                  this.connection.send(new ServerboundPlayerInputPacket(this.input.keyPresses));
                  this.lastSentInput = this.input.keyPresses;
               }

               if (this.isPassenger()) {
                  this.connection.send(new ServerboundMovePlayerPacket.Rot(this.getYRot(), this.getXRot(), this.onGround(), this.horizontalCollision));
                  Entity local5_10_mb6fafb56f844676b = this.getRootVehicle();
                  if (local5_10_mb6fafb56f844676b != this && local5_10_mb6fafb56f844676b.isControlledByLocalInstance()) {
                     this.connection.send(ServerboundMoveVehiclePacket.fromEntity(local5_10_mb6fafb56f844676b));
                     this.sendIsSprintingIfNeeded();
                  }
               } else {
                  this.sendPosition();
               }
            }

            if (!BotSessionManager.getInstance().isContextSwapped()) {
               for (AmbientSoundHandler local6_15_mb6fafb56f844676b : this.ambientSoundHandlers) {
                  local6_15_mb6fafb56f844676b.tick();
               }
            }
         }

         BritvaClient.getInstance().getEventBus().post(new PlayerUpdateEvent.PostPlayerTickEvent(MinecraftAccess.partialTick));
      }
   }

   @Override
   public void playSound(SoundEvent arg0_ma03832975abf869b, float arg1_ma03832975abf869b, float arg2_ma03832975abf869b) {
      this.level()
         .playLocalSound(
            this.getX(), this.getY(), this.getZ(), arg0_ma03832975abf869b, this.getSoundSource(), arg1_ma03832975abf869b, arg2_ma03832975abf869b, false
         );
   }

   private boolean hasEnoughFoodToStartSprinting() {
      return this.isPassenger() || this.getFoodData().getFoodLevel() > 6.0F || this.getAbilities().mayfly;
   }

   @Override
   public void closeContainer() {
      this.connection.send(new ServerboundContainerClosePacket(this.containerMenu.containerId));
      this.clientSideCloseContainer();
   }

   @Override
   protected boolean isHorizontalCollisionMinor(Vec3 arg0_m2647aa2b35e3523e) {
      float local2_1_m2647aa2b35e3523e = this.getYRot() * (float) (Math.PI / 180.0);
      double local3_2_m2647aa2b35e3523e = Mth.sin(local2_1_m2647aa2b35e3523e);
      double local5_3_m2647aa2b35e3523e = Mth.cos(local2_1_m2647aa2b35e3523e);
      double local7_4_m2647aa2b35e3523e = this.xxa * local5_3_m2647aa2b35e3523e - this.zza * local3_2_m2647aa2b35e3523e;
      double local9_5_m2647aa2b35e3523e = this.zza * local5_3_m2647aa2b35e3523e + this.xxa * local3_2_m2647aa2b35e3523e;
      double local11_6_m2647aa2b35e3523e = Mth.square(local7_4_m2647aa2b35e3523e) + Mth.square(local9_5_m2647aa2b35e3523e);
      double local13_7_m2647aa2b35e3523e = Mth.square(arg0_m2647aa2b35e3523e.x) + Mth.square(arg0_m2647aa2b35e3523e.z);
      if (!(local11_6_m2647aa2b35e3523e < 1.0E-5F) && !(local13_7_m2647aa2b35e3523e < 1.0E-5F)) {
         double local15_8_m2647aa2b35e3523e = local7_4_m2647aa2b35e3523e * arg0_m2647aa2b35e3523e.x + local9_5_m2647aa2b35e3523e * arg0_m2647aa2b35e3523e.z;
         double local17_9_m2647aa2b35e3523e = Math.acos(local15_8_m2647aa2b35e3523e / Math.sqrt(local11_6_m2647aa2b35e3523e * local13_7_m2647aa2b35e3523e));
         return local17_9_m2647aa2b35e3523e < 0.13962634F;
      } else {
         return false;
      }
   }

   @Override
   public void updateTutorialInventoryAction(ItemStack arg0_md97b48eb47449e28, ItemStack arg1_md97b48eb47449e28, ClickAction arg2_md97b48eb47449e28) {
      this.minecraft.getTutorial().onInventoryAction(arg0_md97b48eb47449e28, arg1_md97b48eb47449e28, arg2_md97b48eb47449e28);
   }

   public void setPermissionLevel(int arg0_m23d35480d33b8f8e) {
      this.permissionLevel = arg0_m23d35480d33b8f8e;
   }

   @Override
   public boolean isTextFilteringEnabled() {
      return this.minecraft.isTextFilteringEnabled();
   }

   public void setExperienceValues(float arg0_m7185615f9d480dc0, int arg1_m7185615f9d480dc0, int arg2_m7185615f9d480dc0) {
      this.experienceProgress = arg0_m7185615f9d480dc0;
      this.totalExperience = arg1_m7185615f9d480dc0;
      this.experienceLevel = arg2_m7185615f9d480dc0;
   }

   public boolean isMovingSlowly() {
      return this.isCrouching() || this.isVisuallyCrawling();
   }

   private boolean canStartSprinting() {
      return !this.isSprinting()
         && this.hasEnoughImpulseToStartSprinting()
         && this.hasEnoughFoodToStartSprinting()
         && !this.isUsingItem()
         && !this.hasBlindness()
         && (!this.isPassenger() || this.vehicleCanSprint(this.getVehicle()))
         && !this.isFallFlying()
         && (!this.isMovingSlowly() || this.isUnderWater());
   }

   public boolean getDoLimitedCrafting() {
      return this.doLimitedCrafting;
   }

   public void hurtTo(float arg0_me9db2d2c73343344) {
      if (this.flashOnSetHealth) {
         float local2_1_me9db2d2c73343344 = this.getHealth() - arg0_me9db2d2c73343344;
         if (local2_1_me9db2d2c73343344 <= 0.0F) {
            this.setHealth(arg0_me9db2d2c73343344);
            if (local2_1_me9db2d2c73343344 < 0.0F) {
               this.invulnerableTime = 10;
            }
         } else {
            this.lastHurt = local2_1_me9db2d2c73343344;
            this.invulnerableTime = 20;
            this.setHealth(arg0_me9db2d2c73343344);
            this.hurtDuration = 10;
            this.hurtTime = this.hurtDuration;
         }
      } else {
         this.setHealth(arg0_me9db2d2c73343344);
         this.flashOnSetHealth = true;
      }
   }

   public void setDoLimitedCrafting(boolean arg0_m15d1ce54395cd628) {
      this.doLimitedCrafting = arg0_m15d1ce54395cd628;
   }

   public void setServerSprintState(boolean arg0_m9de29d94fe678ed2) {
      this.wasSprinting = arg0_m9de29d94fe678ed2;
   }

   private void britvaWatchStop() {
      double local1_1_m046cf244ddeea6cc = this.getDeltaMovement().length();
      double local3_2_m046cf244ddeea6cc = this.britvaLastSpeed;
      this.britvaLastSpeed = local1_1_m046cf244ddeea6cc;
      if (this.isFallFlying()) {
         if (!(local3_2_m046cf244ddeea6cc < 0.5) && !(local1_1_m046cf244ddeea6cc > 0.1)) {
            long local5_6_m046cf244ddeea6cc = System.currentTimeMillis();
            if (local5_6_m046cf244ddeea6cc - this.britvaStopAt >= 1000L) {
               this.britvaStopAt = local5_6_m046cf244ddeea6cc;
               sg.ClientTraceLog.log(
                  "tp",
                  String.format(
                     Locale.ROOT,
                     "СТОП в полёте: скорость %.3f -> %.3f, угол %.1f/%.1f, поз %.1f %.1f %.1f, земля=%s, в блоке=%s",
                     local3_2_m046cf244ddeea6cc,
                     local1_1_m046cf244ddeea6cc,
                     this.getYRot(),
                     this.getXRot(),
                     this.getX(),
                     this.getY(),
                     this.getZ(),
                     this.onGround(),
                     !this.level().getBlockState(this.blockPosition()).isAir()
                  )
               );
            }
         }
      }
   }

   public void clientSideCloseContainer() {
      super.closeContainer();
      this.minecraft.setScreen(null);
   }

   public float getJumpRidingScale() {
      return this.jumpRidingScale;
   }

   public ClientRecipeBook getRecipeBook() {
      return this.recipeBook;
   }

   @Override
   public boolean shouldRotateWithMinecart() {
      return this.minecraft.options.rotateWithMinecart().get();
   }

   public boolean isAutoJumpEnabled() {
      return this.autoJumpEnabled;
   }

   private boolean vehicleCanSprint(Entity arg0_ma26d9ec1f9fc4b19) {
      return arg0_ma26d9ec1f9fc4b19.canSprint() && arg0_ma26d9ec1f9fc4b19.isControlledByLocalInstance();
   }

   @Override
   public boolean canSpawnSprintParticle() {
      return !this.getAbilities().flying && super.canSpawnSprintParticle();
   }

   public float getWaterVision() {
      if (!this.isEyeInFluid(FluidTags.WATER)) {
         return 0.0F;
      }

      float local1_2_m89a6e4f4fa33a789 = 600.0F;
      float local2_3_m89a6e4f4fa33a789 = 100.0F;
      if (this.waterVisionTime >= 600.0F) {
         return 1.0F;
      }

      float local3_5_m89a6e4f4fa33a789 = Mth.clamp(this.waterVisionTime / 100.0F, 0.0F, 1.0F);
      float local4_8_m89a6e4f4fa33a789 = this.waterVisionTime < 100.0F ? 0.0F : Mth.clamp((this.waterVisionTime - 100.0F) / 500.0F, 0.0F, 1.0F);
      return local3_5_m89a6e4f4fa33a789 * 0.6F + local4_8_m89a6e4f4fa33a789 * 0.39999998F;
   }

   private boolean baritoneDrives() {
      IBaritone local1_1_m8afb2c2e530dd612 = BaritoneAPI.getProvider().getBaritoneForPlayer(this);
      return local1_1_m8afb2c2e530dd612 != null
         && (
            local1_1_m8afb2c2e530dd612.getPathingBehavior().isPathing()
               || InputOverrideHandler.MODULE_SPRINT
                  && local1_1_m8afb2c2e530dd612 instanceof Baritone local2_2_m8afb2c2e530dd612
                  && local2_2_m8afb2c2e530dd612.getInputOverrideHandler().moduleDrives()
         );
   }

   public void removeRecipeHighlight(RecipeDisplayId arg0_mad6ec7b52a2235f4) {
      if (this.recipeBook.willHighlight(arg0_mad6ec7b52a2235f4)) {
         this.recipeBook.removeHighlight(arg0_mad6ec7b52a2235f4);
         this.connection.send(new ServerboundRecipeBookSeenRecipePacket(arg0_mad6ec7b52a2235f4));
      }
   }

   private boolean canAutoJump() {
      return this.isAutoJumpEnabled()
         && this.autoJumpTime <= 0
         && this.onGround()
         && !this.isStayingOnGroundSurface()
         && !this.isPassenger()
         && this.isMoving()
         && this.getBlockJumpFactor() >= 1.0;
   }

   @Override
   protected boolean updateIsUnderwater() {
      boolean local1_1_m61524146a4a416cb = this.wasUnderwater;
      boolean local2_2_m61524146a4a416cb = super.updateIsUnderwater();
      if (this.isSpectator()) {
         return this.wasUnderwater;
      }

      if (!local1_1_m61524146a4a416cb && local2_2_m61524146a4a416cb) {
         this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.AMBIENT, 1.0F, 1.0F, false);
         this.minecraft.getSoundManager().play(new UnderwaterAmbientSoundInstances.UnderwaterAmbientSoundInstance(this));
      }

      if (local1_1_m61524146a4a416cb && !local2_2_m61524146a4a416cb) {
         this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.AMBIENT_UNDERWATER_EXIT, SoundSource.AMBIENT, 1.0F, 1.0F, false);
      }

      return this.wasUnderwater;
   }

   @Override
   public boolean isEffectiveAi() {
      return true;
   }

   @Override
   public boolean isLocalPlayer() {
      return true;
   }

   @Override
   public boolean isCrouching() {
      return this.crouching;
   }

   private boolean baritoneMayFly(Abilities arg0_m401ebef7c7d5f246) {
      IBaritone local2_1_m401ebef7c7d5f246 = BaritoneAPI.getProvider().getBaritoneForPlayer(this);
      return local2_1_m401ebef7c7d5f246 == null
         ? arg0_m401ebef7c7d5f246.mayfly
         : !local2_1_m401ebef7c7d5f246.getPathingBehavior().isPathing() && arg0_m401ebef7c7d5f246.mayfly;
   }

   public TickThrottler getDropSpamThrottler() {
      return this.dropSpamThrottler;
   }

   @Override
   public void serverAiStep() {
      super.serverAiStep();
      if (this.isControlledCamera()) {
         this.xxa = this.input.leftImpulse;
         this.zza = this.input.forwardImpulse;
         this.jumping = this.input.keyPresses.jump() && !KillAura.shouldSuppressJump();
         this.yBobO = this.yBob;
         this.xBobO = this.xBob;
         if (CameraRotationHandler.hasOwners()) {
            this.xBob = (float)(this.xBob + (Minecraft.getInstance().gameRenderer.getMainCamera().getXRot() - this.xBob) * 0.5);
            this.yBob = (float)(this.yBob + (Minecraft.getInstance().gameRenderer.getMainCamera().getYRot() - this.yBob) * 0.5);
         } else {
            this.xBob = (float)(this.xBob + (this.getXRot() - this.xBob) * 0.5);
            this.yBob = (float)(this.yBob + (this.getYRot() - this.yBob) * 0.5);
         }
      }
   }

   @Override
   public void displayClientMessage(Component arg0_m3bf3fec775127677, boolean arg1_m3bf3fec775127677) {
      this.minecraft.getChatListener().handleSystemMessage(arg0_m3bf3fec775127677, arg1_m3bf3fec775127677);
   }

   public void setShowDeathScreen(boolean arg0_m4362888dafae1c46) {
      this.showDeathScreen = arg0_m4362888dafae1c46;
   }

   private void sendIsSprintingIfNeeded() {
      boolean local1_1_mfd68ba662fa5a35f = this.isSprinting();
      if (local1_1_mfd68ba662fa5a35f != this.wasSprinting) {
         ServerboundPlayerCommandPacket.Action local2_4_mfd68ba662fa5a35f = local1_1_mfd68ba662fa5a35f
            ? ServerboundPlayerCommandPacket.Action.START_SPRINTING
            : ServerboundPlayerCommandPacket.Action.STOP_SPRINTING;
         this.connection.send(new ServerboundPlayerCommandPacket(this, local2_4_mfd68ba662fa5a35f));
         this.wasSprinting = local1_1_mfd68ba662fa5a35f;
      }
   }

   @Override
   public float getViewYRot(float arg0_m339b30d16d7cf202) {
      return this.isPassenger() ? super.getViewYRot(arg0_m339b30d16d7cf202) : this.getYRot();
   }

   private boolean shouldStopSprinting() {
      return this.isFallFlying()
         || this.hasBlindness()
         || this.isMovingSlowly()
         || this.isPassenger() && !this.isRidingCamel()
         || this.isUsingItem() && !this.isPassenger() && !this.isUnderWater();
   }

   @Override
   public void swing(InteractionHand arg0_m5abbe05e390c007d) {
      super.swing(arg0_m5abbe05e390c007d);
      if (!sg.NeuroBoostCoordinator.isControlledPlayer(this)) {
         this.connection.send(new ServerboundSwingPacket(arg0_m5abbe05e390c007d));
      }
   }

   protected void sendRidingJump() {
      this.connection
         .send(new ServerboundPlayerCommandPacket(this, ServerboundPlayerCommandPacket.Action.START_RIDING_JUMP, Mth.floor(this.getJumpRidingScale() * 100.0F)));
   }

   @Override
   public void respawn() {
      this.connection.send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
      KeyMapping.resetToggleKeys();
   }

   private boolean baritoneKeyDown(KeyMapping arg0_m3d668bb6de968fd8) {
      IBaritone local2_1_m3d668bb6de968fd8 = BaritoneAPI.getProvider().getBaritoneForPlayer(this);
      if (local2_1_m3d668bb6de968fd8 == null) {
         return arg0_m3d668bb6de968fd8.isDown();
      } else {
         SprintStateEvent local3_3_m3d668bb6de968fd8 = new SprintStateEvent();
         local2_1_m3d668bb6de968fd8.getGameEventHandler().onPlayerSprintState(local3_3_m3d668bb6de968fd8);
         if (local3_3_m3d668bb6de968fd8.getState() != null) {
            return local3_3_m3d668bb6de968fd8.getState();
         } else {
            return local2_1_m3d668bb6de968fd8 != BaritoneAPI.getProvider().getPrimaryBaritone() ? false : arg0_m3d668bb6de968fd8.isDown();
         }
      }
   }

   @Override
   public void onUpdateAbilities() {
      if (!sg.NeuroBoostCoordinator.isControlledPlayer(this)) {
         this.connection.send(new ServerboundPlayerAbilitiesPacket(this.getAbilities()));
      }
   }

   protected void updateAutoJump(float arg0_m22e811ec8043fc17, float arg1_m22e811ec8043fc17) {
      if (this.canAutoJump()) {
         Vec3 local3_1_m22e811ec8043fc17 = this.position();
         Vec3 local4_2_m22e811ec8043fc17 = local3_1_m22e811ec8043fc17.add(arg0_m22e811ec8043fc17, 0.0, arg1_m22e811ec8043fc17);
         Vec3 local5_3_m22e811ec8043fc17 = new Vec3(arg0_m22e811ec8043fc17, 0.0, arg1_m22e811ec8043fc17);
         float local6_4_m22e811ec8043fc17 = this.getSpeed();
         float local7_5_m22e811ec8043fc17 = (float)local5_3_m22e811ec8043fc17.lengthSqr();
         if (local7_5_m22e811ec8043fc17 <= 0.001F) {
            Vec2 local8_6_m22e811ec8043fc17 = this.input.getMoveVector();
            float local9_7_m22e811ec8043fc17 = local6_4_m22e811ec8043fc17 * local8_6_m22e811ec8043fc17.x;
            float local10_8_m22e811ec8043fc17 = local6_4_m22e811ec8043fc17 * local8_6_m22e811ec8043fc17.y;
            float local11_9_m22e811ec8043fc17 = Mth.sin(this.getYRot() * (float) (Math.PI / 180.0));
            float local12_10_m22e811ec8043fc17 = Mth.cos(this.getYRot() * (float) (Math.PI / 180.0));
            local5_3_m22e811ec8043fc17 = new Vec3(
               local9_7_m22e811ec8043fc17 * local12_10_m22e811ec8043fc17 - local10_8_m22e811ec8043fc17 * local11_9_m22e811ec8043fc17,
               local5_3_m22e811ec8043fc17.y,
               local10_8_m22e811ec8043fc17 * local12_10_m22e811ec8043fc17 + local9_7_m22e811ec8043fc17 * local11_9_m22e811ec8043fc17
            );
            local7_5_m22e811ec8043fc17 = (float)local5_3_m22e811ec8043fc17.lengthSqr();
            if (local7_5_m22e811ec8043fc17 <= 0.001F) {
               return;
            }
         }

         float local8_12_m22e811ec8043fc17 = Mth.invSqrt(local7_5_m22e811ec8043fc17);
         Vec3 local9_13_m22e811ec8043fc17 = local5_3_m22e811ec8043fc17.scale(local8_12_m22e811ec8043fc17);
         Vec3 local10_14_m22e811ec8043fc17 = this.getForward();
         float local11_15_m22e811ec8043fc17 = (float)(
            local10_14_m22e811ec8043fc17.x * local9_13_m22e811ec8043fc17.x + local10_14_m22e811ec8043fc17.z * local9_13_m22e811ec8043fc17.z
         );
         if (!(local11_15_m22e811ec8043fc17 < -0.15F)) {
            CollisionContext local12_16_m22e811ec8043fc17 = CollisionContext.of(this);
            BlockPos local13_17_m22e811ec8043fc17 = BlockPos.containing(this.getX(), this.getBoundingBox().maxY, this.getZ());
            BlockState local14_18_m22e811ec8043fc17 = this.level().getBlockState(local13_17_m22e811ec8043fc17);
            if (local14_18_m22e811ec8043fc17.getCollisionShape(this.level(), local13_17_m22e811ec8043fc17, local12_16_m22e811ec8043fc17).isEmpty()) {
               local13_17_m22e811ec8043fc17 = local13_17_m22e811ec8043fc17.above();
               BlockState local15_19_m22e811ec8043fc17 = this.level().getBlockState(local13_17_m22e811ec8043fc17);
               if (local15_19_m22e811ec8043fc17.getCollisionShape(this.level(), local13_17_m22e811ec8043fc17, local12_16_m22e811ec8043fc17).isEmpty()) {
                  float local16_20_m22e811ec8043fc17 = 7.0F;
                  float local17_21_m22e811ec8043fc17 = 1.2F;
                  if (this.hasEffect(MobEffects.JUMP)) {
                     local17_21_m22e811ec8043fc17 += (this.getEffect(MobEffects.JUMP).getAmplifier() + 1) * 0.75F;
                  }

                  float local18_23_m22e811ec8043fc17 = Math.max(local6_4_m22e811ec8043fc17 * 7.0F, 1.0F / local8_12_m22e811ec8043fc17);
                  Vec3 local19_24_m22e811ec8043fc17 = local4_2_m22e811ec8043fc17.add(local9_13_m22e811ec8043fc17.scale(local18_23_m22e811ec8043fc17));
                  float local20_25_m22e811ec8043fc17 = this.getBbWidth();
                  float local21_26_m22e811ec8043fc17 = this.getBbHeight();
                  AABB local22_27_m22e811ec8043fc17 = new AABB(
                        local3_1_m22e811ec8043fc17, local19_24_m22e811ec8043fc17.add(0.0, local21_26_m22e811ec8043fc17, 0.0)
                     )
                     .inflate(local20_25_m22e811ec8043fc17, 0.0, local20_25_m22e811ec8043fc17);
                  Vec3 local23_28_m22e811ec8043fc17 = local3_1_m22e811ec8043fc17.add(0.0, 0.51F, 0.0);
                  local19_24_m22e811ec8043fc17 = local19_24_m22e811ec8043fc17.add(0.0, 0.51F, 0.0);
                  Vec3 local24_29_m22e811ec8043fc17 = local9_13_m22e811ec8043fc17.cross(new Vec3(0.0, 1.0, 0.0));
                  Vec3 local25_30_m22e811ec8043fc17 = local24_29_m22e811ec8043fc17.scale(local20_25_m22e811ec8043fc17 * 0.5F);
                  Vec3 local26_31_m22e811ec8043fc17 = local23_28_m22e811ec8043fc17.subtract(local25_30_m22e811ec8043fc17);
                  Vec3 local27_32_m22e811ec8043fc17 = local19_24_m22e811ec8043fc17.subtract(local25_30_m22e811ec8043fc17);
                  Vec3 local28_33_m22e811ec8043fc17 = local23_28_m22e811ec8043fc17.add(local25_30_m22e811ec8043fc17);
                  Vec3 local29_34_m22e811ec8043fc17 = local19_24_m22e811ec8043fc17.add(local25_30_m22e811ec8043fc17);
                  Iterable<VoxelShape> local30_35_m22e811ec8043fc17 = this.level().getCollisions(this, local22_27_m22e811ec8043fc17);
                  Iterator<AABB> local31_36_m22e811ec8043fc17 = StreamSupport.stream(local30_35_m22e811ec8043fc17.spliterator(), false)
                     .flatMap(arg0_mc1c5e8481c141501 -> arg0_mc1c5e8481c141501.toAabbs().stream())
                     .iterator();
                  float local32_37_m22e811ec8043fc17 = Float.MIN_VALUE;

                  while (local31_36_m22e811ec8043fc17.hasNext()) {
                     AABB local33_38_m22e811ec8043fc17 = local31_36_m22e811ec8043fc17.next();
                     if (local33_38_m22e811ec8043fc17.intersects(local26_31_m22e811ec8043fc17, local27_32_m22e811ec8043fc17)
                        || local33_38_m22e811ec8043fc17.intersects(local28_33_m22e811ec8043fc17, local29_34_m22e811ec8043fc17)) {
                        local32_37_m22e811ec8043fc17 = (float)local33_38_m22e811ec8043fc17.maxY;
                        Vec3 local34_40_m22e811ec8043fc17 = local33_38_m22e811ec8043fc17.getCenter();
                        BlockPos local35_41_m22e811ec8043fc17 = BlockPos.containing(local34_40_m22e811ec8043fc17);

                        for (int local36_42_m22e811ec8043fc17 = 1; local36_42_m22e811ec8043fc17 < local17_21_m22e811ec8043fc17; local36_42_m22e811ec8043fc17++) {
                           BlockPos local37_43_m22e811ec8043fc17 = local35_41_m22e811ec8043fc17.above(local36_42_m22e811ec8043fc17);
                           BlockState local38_44_m22e811ec8043fc17 = this.level().getBlockState(local37_43_m22e811ec8043fc17);
                           VoxelShape local39_45_m22e811ec8043fc17;
                           if (!(local39_45_m22e811ec8043fc17 = local38_44_m22e811ec8043fc17.getCollisionShape(
                                 this.level(), local37_43_m22e811ec8043fc17, local12_16_m22e811ec8043fc17
                              ))
                              .isEmpty()) {
                              local32_37_m22e811ec8043fc17 = (float)local39_45_m22e811ec8043fc17.max(Direction.Axis.Y) + local37_43_m22e811ec8043fc17.getY();
                              if (local32_37_m22e811ec8043fc17 - this.getY() > local17_21_m22e811ec8043fc17) {
                                 return;
                              }
                           }

                           if (local36_42_m22e811ec8043fc17 > 1) {
                              local13_17_m22e811ec8043fc17 = local13_17_m22e811ec8043fc17.above();
                              BlockState local40_47_m22e811ec8043fc17 = this.level().getBlockState(local13_17_m22e811ec8043fc17);
                              if (!local40_47_m22e811ec8043fc17.getCollisionShape(this.level(), local13_17_m22e811ec8043fc17, local12_16_m22e811ec8043fc17)
                                 .isEmpty()) {
                                 return;
                              }
                           }
                        }
                        break;
                     }
                  }

                  if (local32_37_m22e811ec8043fc17 != Float.MIN_VALUE) {
                     float local33_52_m22e811ec8043fc17 = (float)(local32_37_m22e811ec8043fc17 - this.getY());
                     if (!(local33_52_m22e811ec8043fc17 <= 0.5F) && !(local33_52_m22e811ec8043fc17 > local17_21_m22e811ec8043fc17)) {
                        this.autoJumpTime = 1;
                     }
                  }
               }
            }
         }
      }
   }

   private void sendShiftKeyState() {
      boolean local1_1_m433186b17ea3dd05 = this.isShiftKeyDown();
      if (local1_1_m433186b17ea3dd05 != this.wasShiftKeyDown) {
         ServerboundPlayerCommandPacket.Action local2_4_m433186b17ea3dd05 = local1_1_m433186b17ea3dd05
            ? ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY
            : ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY;
         this.connection.send(new ServerboundPlayerCommandPacket(this, local2_4_m433186b17ea3dd05));
         this.wasShiftKeyDown = local1_1_m433186b17ea3dd05;
      }
   }

   @Override
   public float getVisualRotationYInDegrees() {
      return this.getYRot();
   }

   @Nullable
   public PlayerRideableJumping jumpableVehicle() {
      return this.getControlledVehicle() instanceof PlayerRideableJumping local1_1_m6b8863e8ec012d96 && local1_1_m6b8863e8ec012d96.canJump()
         ? local1_1_m6b8863e8ec012d96
         : null;
   }

   @Override
   public void openJigsawBlock(JigsawBlockEntity arg0_m5ce4508ad7b56a87) {
      this.minecraft.setScreen(new JigsawBlockEditScreen(arg0_m5ce4508ad7b56a87));
   }

   @Override
   public int getPermissionLevel() {
      return this.permissionLevel;
   }

   public void onGameModeChanged(GameType arg0_m87e135fc1e6a0471) {
      if (arg0_m87e135fc1e6a0471 == GameType.SPECTATOR) {
         this.setDeltaMovement(this.getDeltaMovement().with(Direction.Axis.Y, 0.0));
      }
   }

   public float getCurrentMood() {
      for (AmbientSoundHandler local2_2_m9225251257f113ef : this.ambientSoundHandlers) {
         if (local2_2_m9225251257f113ef instanceof BiomeAmbientSoundsHandler) {
            return ((BiomeAmbientSoundsHandler)local2_2_m9225251257f113ef).getMoodiness();
         }
      }

      return 0.0F;
   }

   @Override
   public void heal(float arg0_mda8c09139ca08248) {
   }

   public StatsCounter getStats() {
      return this.stats;
   }

   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (this.deathTime == 20) {
         this.remove(Entity.RemovalReason.KILLED);
      }
   }

   @Override
   public void crit(Entity arg0_mca2824192adbf307) {
      this.minecraft.particleEngine.createTrackingEmitter(arg0_mca2824192adbf307, ParticleTypes.CRIT);
      sg.HitParticleBursts.spawnForEntity(arg0_mca2824192adbf307, this.level().getGameTime());
   }

   @Override
   public void aiStep() {
      if (this.sprintTriggerTime > 0) {
         this.sprintTriggerTime--;
      }

      if (!(this.minecraft.screen instanceof ReceivingLevelScreen)) {
         this.handleConfusionTransitionEffect(this.getActivePortalLocalTransition() == Portal.Transition.CONFUSION);
         this.processPortalCooldown();
      }

      boolean local1_5_mc6462927b09621c3 = this.input.keyPresses.jump();
      boolean local2_6_mc6462927b09621c3 = this.input.keyPresses.shift();
      boolean local3_7_mc6462927b09621c3 = this.hasEnoughImpulseToStartSprinting();
      Abilities local4_8_mc6462927b09621c3 = this.getAbilities();
      this.crouching = !local4_8_mc6462927b09621c3.flying
         && !this.isSwimming()
         && !this.isPassenger()
         && this.canPlayerFitWithinBlocksAndEntitiesWhen(Pose.CROUCHING)
         && (this.isShiftKeyDown() || !this.isSleeping() && !this.canPlayerFitWithinBlocksAndEntitiesWhen(Pose.STANDING));
      this.input.tick();
      this.minecraft.getTutorial().onInput(this.input);
      if (this.shouldStopSprinting()) {
         this.setSprinting(false);
      }

      if (this.isUsingItem() && !this.isPassenger()) {
         this.input.leftImpulse *= 0.2F;
         this.input.forwardImpulse *= 0.2F;
         this.sprintTriggerTime = 0;
      }

      if (this.isMovingSlowly()) {
         float local5_14_mc6462927b09621c3 = (float)this.getAttributeValue(Attributes.SNEAKING_SPEED);
         this.input.leftImpulse *= local5_14_mc6462927b09621c3;
         this.input.forwardImpulse *= local5_14_mc6462927b09621c3;
      }

      boolean local5_16_mc6462927b09621c3 = false;
      if (this.autoJumpTime > 0) {
         this.autoJumpTime--;
         local5_16_mc6462927b09621c3 = true;
         this.input.makeJump();
      }

      if (!this.noPhysics) {
         this.moveTowardsClosestSpace(this.getX() - this.getBbWidth() * 0.35, this.getZ() + this.getBbWidth() * 0.35);
         this.moveTowardsClosestSpace(this.getX() - this.getBbWidth() * 0.35, this.getZ() - this.getBbWidth() * 0.35);
         this.moveTowardsClosestSpace(this.getX() + this.getBbWidth() * 0.35, this.getZ() - this.getBbWidth() * 0.35);
         this.moveTowardsClosestSpace(this.getX() + this.getBbWidth() * 0.35, this.getZ() + this.getBbWidth() * 0.35);
      }

      if (local2_6_mc6462927b09621c3) {
         this.sprintTriggerTime = 0;
      }

      boolean local6_20_mc6462927b09621c3 = this.canStartSprinting();
      boolean local7_23_mc6462927b09621c3 = this.isPassenger() ? this.getVehicle().onGround() : this.onGround();
      boolean local8_26_mc6462927b09621c3 = !local2_6_mc6462927b09621c3 && !local3_7_mc6462927b09621c3;
      if ((local7_23_mc6462927b09621c3 || this.isUnderWater()) && local8_26_mc6462927b09621c3 && local6_20_mc6462927b09621c3) {
         if (this.sprintTriggerTime <= 0 && !this.baritoneKeyDown(this.minecraft.options.keySprint)) {
            this.sprintTriggerTime = 7;
         } else {
            this.setSprinting(true);
         }
      }

      if ((!this.isInWater() || this.isUnderWater()) && local6_20_mc6462927b09621c3 && this.baritoneKeyDown(this.minecraft.options.keySprint)) {
         this.setSprinting(true);
      }

      if (Sprint.INSTANCE.get().isActiveForCurrentSession() && !this.baritoneDrives() && (!this.isInWater() || this.isUnderWater()) && local6_20_mc6462927b09621c3) {
         this.setSprinting(this.input.keyPresses.forward());
      }

      if (KillAura.consumeSprintSuppression()) {
         this.setSprinting(false);
      }

      if (this.isSprinting()) {
         boolean local9_38_mc6462927b09621c3 = !this.input.hasForwardImpulse() || !this.hasEnoughFoodToStartSprinting();
         boolean local10_43_mc6462927b09621c3 = local9_38_mc6462927b09621c3
            || this.horizontalCollision && !this.minorHorizontalCollision
            || this.isInWater() && !this.isUnderWater();
         if (this.isSwimming()) {
            if (!this.onGround() && !this.input.keyPresses.shift() && local9_38_mc6462927b09621c3 || !this.isInWater()) {
               this.setSprinting(false);
            }
         } else if (local10_43_mc6462927b09621c3) {
            this.setSprinting(false);
         }
      }

      this.steadySprint();
      boolean local9_48_mc6462927b09621c3 = false;
      if (this.baritoneMayFly(local4_8_mc6462927b09621c3)) {
         if (this.minecraft.gameMode.isAlwaysFlying()) {
            if (!local4_8_mc6462927b09621c3.flying) {
               local4_8_mc6462927b09621c3.flying = true;
               local9_48_mc6462927b09621c3 = true;
               this.onUpdateAbilities();
            }
         } else if (!local1_5_mc6462927b09621c3 && this.input.keyPresses.jump() && !local5_16_mc6462927b09621c3) {
            if (this.jumpTriggerTime == 0) {
               this.jumpTriggerTime = 7;
            } else if (!this.isSwimming()) {
               local4_8_mc6462927b09621c3.flying = !local4_8_mc6462927b09621c3.flying;
               if (local4_8_mc6462927b09621c3.flying && this.onGround()) {
                  this.jumpFromGround();
               }

               local9_48_mc6462927b09621c3 = true;
               this.onUpdateAbilities();
               this.jumpTriggerTime = 0;
            }
         }
      }

      if (this.input.keyPresses.jump()
         && !local9_48_mc6462927b09621c3
         && !local1_5_mc6462927b09621c3
         && !this.onClimbable()
         && this.baritoneTryFallFlying(this)) {
         this.connection.send(new ServerboundPlayerCommandPacket(this, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
      }

      this.wasFallFlying = this.isFallFlying();
      if (this.isInWater() && this.input.keyPresses.shift() && this.isAffectedByFluids()) {
         this.goDownInWater();
      }

      if (this.isEyeInFluid(FluidTags.WATER)) {
         int local10_59_mc6462927b09621c3 = this.isSpectator() ? 10 : 1;
         this.waterVisionTime = Mth.clamp(this.waterVisionTime + local10_59_mc6462927b09621c3, 0, 600);
      } else if (this.waterVisionTime > 0) {
         this.isEyeInFluid(FluidTags.WATER);
         this.waterVisionTime = Mth.clamp(this.waterVisionTime - 10, 0, 600);
      }

      if (local4_8_mc6462927b09621c3.flying && this.isControlledCamera()) {
         int local10_63_mc6462927b09621c3 = 0;
         if (this.input.keyPresses.shift()) {
            local10_63_mc6462927b09621c3--;
         }

         if (this.input.keyPresses.jump()) {
            local10_63_mc6462927b09621c3++;
         }

         if (local10_63_mc6462927b09621c3 != 0) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, local10_63_mc6462927b09621c3 * local4_8_mc6462927b09621c3.getFlyingSpeed() * 3.0F, 0.0));
         }
      }

      PlayerRideableJumping local10_67_mc6462927b09621c3 = this.jumpableVehicle();
      if (local10_67_mc6462927b09621c3 != null && local10_67_mc6462927b09621c3.getJumpCooldown() == 0) {
         if (this.jumpRidingTicks < 0) {
            this.jumpRidingTicks++;
            if (this.jumpRidingTicks == 0) {
               this.jumpRidingScale = 0.0F;
            }
         }

         if (local1_5_mc6462927b09621c3 && !this.input.keyPresses.jump()) {
            this.jumpRidingTicks = -10;
            local10_67_mc6462927b09621c3.onPlayerJump(Mth.floor(this.getJumpRidingScale() * 100.0F));
            this.sendRidingJump();
         } else if (!local1_5_mc6462927b09621c3 && this.input.keyPresses.jump()) {
            this.jumpRidingTicks = 0;
            this.jumpRidingScale = 0.0F;
         } else if (local1_5_mc6462927b09621c3) {
            this.jumpRidingTicks++;
            if (this.jumpRidingTicks < 10) {
               this.jumpRidingScale = this.jumpRidingTicks * 0.1F;
            } else {
               this.jumpRidingScale = 0.8F + 2.0F / (this.jumpRidingTicks - 9) * 0.1F;
            }
         }
      } else {
         this.jumpRidingScale = 0.0F;
      }

      super.aiStep();
      if (this.onGround() && local4_8_mc6462927b09621c3.flying && !this.minecraft.gameMode.isAlwaysFlying()) {
         local4_8_mc6462927b09621c3.flying = false;
         this.onUpdateAbilities();
      }
   }
}
