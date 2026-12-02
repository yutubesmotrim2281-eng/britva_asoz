package britva.client.module.impl.combat;

import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.event.EventBus;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.MotionEvent;
import britva.client.event.impl.MovementInputEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.impl.movement.Sprint;
import britva.client.screen.gui.ClickGui;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.SliderSetting;
import britva.client.util.movement.FallPrediction;
import britva.client.util.movement.WrappedMovementCorrection;
import britva.client.util.rotation.CameraRotationHandler;
import britva.client.util.rotation.Rotation;
import britva.client.util.rotation.RotationController;
import britva.client.util.world.ClientWorldUtils;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import sg.LazyValue;
import sg.RotationNoise;
import sg.AuraCombatHelpers;
import sg.AuraBlockTapTask;
import sg.TargetFireflyOrbitRenderer;
import sg.RandomFloatRange;
import sg.ItemUseCameraGate;

public final class KillAura extends Module {
   private final float[] combatState;
   private final int[] weaponRestoreSlots;
   private static final float Фя = 3.0F;
   private static final double БЛ = 0.5;
   private static final double Б_ = 4.5;
   private static final double Бм = 0.3;
   private static final double БШ = 1.2;
   private static final int IД = 3;
   private static final float ФЭ = 42.0F;
   private static final float ФД = 32.0F;
   private static final float Ф弟 = 5.0F;
   private static final float Фт = 8.0F;
   private static final float Ф7 = 9.0F;
   private static final float Фщ = 12.0F;
   private static final float ФЖ = 62.0F;
   private static final float ФЩ = 78.0F;
   private static final float Фl = 0.7619048F;
   private static final float ФВ = 44.0F;
   private static final float Ф9 = 52.0F;
   private static final float Фх = 34.0F;
   private static final float ФЫ = 41.0F;
   private static final int I弟 = 3;
   private static final float ФУ = 40.0F;
   private static final float Ф8 = 15.0F;
   private static final int Iт = 2;
   private static final int I7 = 10;
   private static final String 西6 = "ФанТайм";
   private static final boolean Йх = false;
   private static final float Ф5 = 12.0F;
   private static final int Iщ = 7;
   private static final int IЖ = 15;
   private static final String 西г = "Клавишами";
   private static final int IЩ = 2;
   private static final int Il = 2;
   private static final int IВ = 3;
   private static final int I9 = 1;
   private static final float Ф衣 = 0.1F;
   private static final int Iх = 8;
   private static final int IЫ = 7;
   private static final int IУ = 4;
   private static final int I8 = 8;
   private static final double Бд = 2.7;
   private static final int I5 = 2;
   private static final int I衣 = 0;
   private static final float ФЪ = 0.45F;
   private static final float ФЧ = 0.85F;
   private static final float Фп = 0.8F;
   private static final float ФР = 0.15F;
   private static final float ФМ = 0.55F;
   private static final float Фб = 0.62F;
   private static final float ФГ = 1.5F;
   private static final double doubleValue12 = 1.2;
   static final boolean ЙЫ = true;
   private static final long ни = 1500L;
   private final SliderSetting extraRange;
   private final ModeSetting movementCorrection;
   private final ModeSetting targetPriority;
   private final MultiSelectSetting targetTypes;
   private final MultiSelectSetting attackSuppressionConditions;
   private final BooleanSetting criticalHitsOnly;
   private final BooleanSetting smartCriticals;
   private final float[] pitchHistory;
   private final RotationController rotationController;
   private final sg.TargetFireflyOrbitRenderer targetFireflies;
   private final sg.RotationNoise rotationNoise;
   private final sg.AuraBlockTapTask blockTapTask;
   public int ticksSinceAttack;
   private boolean syntheticSwingInProgress;
   private int forwardSuppressionTicks;
   private int sprintStoppedTick;
   private boolean serverSprinting;
   private int jumpSuppressionTicks;
   private int criticalDelayTick;
   private boolean criticalDelaySelected;
   private float cooldownThresholdOffset;
   private double firstYawNoiseFrequency;
   private double firstYawNoisePhase;
   private double firstYawNoiseAmplitude;
   private double secondYawNoiseFrequency;
   private double secondYawNoisePhase;
   private double secondYawNoiseAmplitude;
   private double firstPitchNoiseFrequency;
   private double firstPitchNoisePhase;
   private double firstPitchNoiseAmplitude;
   private double secondPitchNoiseFrequency;
   private double secondPitchNoisePhase;
   private double secondPitchNoiseAmplitude;
   private int preAttackSprintPauseTicks;
   private boolean preAttackSprintPauseArmed;
   private int attacksSinceSprintPauseArm;
   private float maxYawStep;
   private float maxPitchStep;
   private float minTurnStep;
   private float lowTurnThreshold;
   private float highTurnThreshold;
   private int serverAngleWaitStartedTick;
   private int aimTransitWaitStartedTick;
   private int attackScheduledTick;
   private Vec3 smoothedRelativeTargetVelocity;
   private LivingEntity velocityTarget;
   private float ledTargetYaw;
   private float ledTargetPitch;
   private String lastLoggedDecision;
   private long lastDecisionLogAt;
   private String pendingDecision;
   private boolean aimingAtCamera;
   private float aimYaw;
   private float aimPitch;
   private boolean itemUseCameraFollowing;
   private boolean willLandNextTick;
   private int ticksUntilLanding;
   private boolean requireMissForSyntheticSwing;
   private LivingEntity target;
   private double jumpPeakY;
   public static final sg.LazyValue<KillAura> INSTANCE = sg.LazyValue.of(() -> Module.getModule(KillAura.class));
   private static volatile String lastAttackTrace = "";
   private static volatile long lastAttackNanos;
   private static volatile boolean soundTraceEnabled;
   private float serverYaw;
   private float serverPitch;
   private static final float Ф0 = 0.3F;
   private static final float MIN_FIRST_YAW_NOISE_FREQUENCY = 0.34F;
   private static final float MAX_FIRST_YAW_NOISE_FREQUENCY = 0.46F;
   private static final float MIN_SECOND_YAW_NOISE_FREQUENCY = 0.81F;
   private static final float MAX_SECOND_YAW_NOISE_FREQUENCY = 1.09F;
   private static final float MIN_FIRST_PITCH_NOISE_FREQUENCY = 0.42F;
   private static final float MAX_FIRST_PITCH_NOISE_FREQUENCY = 0.58F;
   private static final float MIN_SECOND_PITCH_NOISE_FREQUENCY = 0.66F;
   private static final float MAX_SECOND_PITCH_NOISE_FREQUENCY = 0.9F;
   private static final float MAX_FIRST_YAW_NOISE_PHASE = 6.2831F;
   private static final float MAX_SECOND_YAW_NOISE_PHASE = 6.2831F;
   private static final float MAX_FIRST_PITCH_NOISE_PHASE = 6.2831F;
   private static final float MAX_SECOND_PITCH_NOISE_PHASE = 6.2831F;
   private static final float MIN_FIRST_YAW_NOISE_AMPLITUDE = 2.2F;
   private static final float MAX_FIRST_YAW_NOISE_AMPLITUDE = 3.8F;
   private static final float MIN_SECOND_YAW_NOISE_AMPLITUDE = 1.5F;
   private static final float MAX_SECOND_YAW_NOISE_AMPLITUDE = 2.5F;
   private static final float MIN_FIRST_PITCH_NOISE_AMPLITUDE = 0.37F;
   private static final float MAX_FIRST_PITCH_NOISE_AMPLITUDE = 0.63F;
   private static final float MIN_SECOND_PITCH_NOISE_AMPLITUDE = 1.1F;
   private static final float MAX_SECOND_PITCH_NOISE_AMPLITUDE = 1.9F;
   private static final float MIN_MAX_YAW_STEP = 44.0F;
   private static final float MAX_MAX_YAW_STEP = 52.0F;
   private static final float MIN_MAX_PITCH_STEP = 34.0F;
   private static final float MAX_MAX_PITCH_STEP = 41.0F;
   private static final float MIN_MIN_TURN_STEP = 5.0F;
   private static final float MAX_MIN_TURN_STEP = 8.0F;
   private static final float MIN_LOW_TURN_THRESHOLD = 9.0F;
   private static final float MAX_LOW_TURN_THRESHOLD = 12.0F;
   private static final float MIN_HIGH_TURN_THRESHOLD = 62.0F;
   private static final float MAX_HIGH_TURN_THRESHOLD = 78.0F;
   private static final float COOLDOWN_OFFSET_CHANCE = 0.33F;
   private static final float COOLDOWN_THRESHOLD_OFFSET = 0.015F;
   private static final float SPRINT_PAUSE_ARM_CHANCE = 0.1F;
   private static final String MODULE_NAME = "Aura";
   private static final String DESCRIPTION = "Автоматически атакует цели рядом с вами";
   private static final float мЩ = -1.0F;
   private static final float INITIAL_TARGET_BEARING_YAW = -1.0F;
   private static final float INITIAL_HIT_CYCLE_COUNTER = -1.0F;
   private static final float INITIAL_AIM_WINDOW_TICKS = -1.0F;
   private static final float INITIAL_POST_HIT_NOISE_TICKS = -1.0F;
   private static final float мЫ = -1.0F;
   private static final float мУ = -1.0F;
   private static final float INITIAL_AIM_GRACE_TICKS = -1.0F;
   private static final float INITIAL_BURST_LIMIT = -1.0F;
   private static final float м衣 = -1.0F;
   private static final float мЪ = -1.0F;
   private static final String EXTRA_RANGE_LABEL = "Дополнительная дистанция";
   private static final float DEFAULT_EXTRA_RANGE = 0.5F;
   private static final float MIN_EXTRA_RANGE = 0.1F;
   private static final float MAX_EXTRA_RANGE = 3.0F;
   private static final float EXTRA_RANGE_STEP = 0.1F;
   private static final String CORRECTION_LABEL = "Коррекция";
   private static final String DEFAULT_CORRECTION_MODE = "Сфокусированная";
   private static final String FOCUSED_CORRECTION_OPTION = "Сфокусированная";
   private static final String FREE_CORRECTION_OPTION = "Свободно";
   private static final String TARGET_PRIORITY_LABEL = "Приоритет цели";
   private static final String DEFAULT_TARGET_PRIORITY = "Умный";
   private static final String SMART_PRIORITY_OPTION = "Умный";
   private static final String DISTANCE_PRIORITY_OPTION = "Дистанция";
   private static final String HEALTH_PRIORITY_OPTION = "ХП";
   private static final String TARGET_TYPES_LABEL = "Цели для атаки";
   private static final String UNARMORED_TARGET_OPTION = "Голые";
   private static final String HOSTILE_TARGET_OPTION = "Мобы";
   private static final String ANIMAL_TARGET_OPTION = "Животные";
   private static final String FRIEND_TARGET_OPTION = "Друзья";
   private static final String PLAYER_TARGET_OPTION = "Игроки";
   private static final String SUPPRESSION_CONDITIONS_LABEL = "Не бить когда";
   private static final String EATING_SUPPRESSION_OPTION = "Когда ешь";
   private static final String INVENTORY_SUPPRESSION_OPTION = "Открыт инвентарь";
   private static final String OCCLUDED_SUPPRESSION_OPTION = "Игрок за стеной";
   private static final String CRITICAL_HITS_ONLY_LABEL = "Только критические удары";
   private static final String SMART_CRITICALS_LABEL = "Умные удары";
   private static final double DEFAULT_FIRST_YAW_NOISE_FREQUENCY = 0.4;
   private static final double DEFAULT_FIRST_YAW_NOISE_AMPLITUDE = 3.0;
   private static final double DEFAULT_SECOND_YAW_NOISE_FREQUENCY = 0.95;
   private static final double DEFAULT_SECOND_YAW_NOISE_PHASE = 1.4;
   private static final double DEFAULT_SECOND_YAW_NOISE_AMPLITUDE = 2.0;
   private static final double DEFAULT_FIRST_PITCH_NOISE_FREQUENCY = 0.5;
   private static final double DEFAULT_FIRST_PITCH_NOISE_PHASE = 0.7;
   private static final double DEFAULT_FIRST_PITCH_NOISE_AMPLITUDE = 0.5;
   private static final double DEFAULT_SECOND_PITCH_NOISE_FREQUENCY = 0.78;
   private static final double DEFAULT_SECOND_PITCH_NOISE_PHASE = 3.1;
   private static final double DEFAULT_SECOND_PITCH_NOISE_AMPLITUDE = 1.5;
   private static final float DEFAULT_MAX_YAW_STEP = 48.0F;
   private static final float DEFAULT_MAX_PITCH_STEP = 37.5F;
   private static final float DEFAULT_MIN_TURN_STEP = 12.0F;
   private static final float DEFAULT_LOW_TURN_THRESHOLD = 16.0F;
   private static final float DEFAULT_HIGH_TURN_THRESHOLD = 70.0F;
   private static final String DEFAULT_PLAYER_TARGET = "Игроки";
   private static final String DEFAULT_UNARMORED_TARGET = "Голые";
   private static final String DEFAULT_EATING_SUPPRESSION = "Когда ешь";
   private static final String DEFAULT_INVENTORY_SUPPRESSION = "Открыт инвентарь";
   private static final String DEFAULT_OCCLUDED_SUPPRESSION = "Игрок за стеной";
   private static final String ALIAS_KILL_AURA = "KillAura";
   private static final float MANUAL_HIT_MIN_NOISE_TICKS = 8.0F;
   private static final float MANUAL_HIT_MAX_NOISE_TICKS = 10.0F;
   private static final float MANUAL_HIT_MIN_BURST_LIMIT = 9.0F;
   private static final float MANUAL_HIT_MAX_BURST_LIMIT = 13.0F;
   private static final float UNINITIALIZED_MANUAL_HIT_COUNTER = -1.0F;
   private static final float Ша = 30.0F;
   private static final float Шо = 35.0F;
   private static final String ENABLE_PLAYER_TARGET = "Игроки";
   private static final String ENABLE_UNARMORED_TARGET = "Голые";
   private static final float UNINITIALIZED_BURST_LIMIT = -1.0F;
   private static final float ENABLE_MIN_BURST_LIMIT = 9.0F;
   private static final float ENABLE_MAX_BURST_LIMIT = 13.0F;
   private static final float DISABLED_STATE_SLOT0 = -1.0F;
   private static final float DISABLED_POST_HIT_NOISE_TICKS = -1.0F;
   private static final float DISABLED_BURST_LIMIT = -1.0F;
   private static final String FOCUSED_CORRECTION_KEY = "Сфокусированная";
   private static final double JUMP_HOLD_RANGE = 3.0;
   private static final float JUMP_HOLD_COOLDOWN_PARTIAL_TICK = 0.5F;
   private static final String JUMP_HOLD_TRACE_FORMAT = "[DTAura] ПРОБЕЛ ПРИДЕРЖАН | держим %d тик | до замаха >%d | дист %.2f";
   private static final double JUMP_BOTTOM_MIN_DISTANCE_SQUARED = 7.290000000000001;
   private static final double JUMP_BOTTOM_GRAVITY = 0.08000000049877275;
   private static final double JUMP_BOTTOM_VERTICAL_DRAG = 0.9799995837206814;
   private static final String JUMP_BOTTOM_TRACE_FORMAT = "[DTAura] ЖДЁМ НИЗ ПРЫЖКА | через %d тик | выше макушки на %.2f | дист %.2f";
   private static final String ATTACK_TRACE_FORMAT = "тик %d | цель %s | дист %.2f | замах %.2f | пад %.2f | земля %s | спринт %s | крит-можно %s | свой угол %.1f/%.1f луч %s | УГОЛ У СЕРВЕРА %.1f/%.1f луч %s";
   private static final float ATTACK_TRACE_PARTIAL_TICK = 0.5F;
   private static final String TRACE_ON_GROUND_YES = "да";
   private static final String TRACE_ON_GROUND_NO = "нет";
   private static final String TRACE_SPRINT_YES = "ДА";
   private static final String TRACE_SERVER_SPRINT_YES = "у сервера ДА";
   private static final String TRACE_SPRINT_NO = "нет";
   private static final String TRACE_CRITICAL_YES = "да";
   private static final String TRACE_CRITICAL_NO = "НЕТ";
   private static final double ATTACK_TRACE_CLIENT_RAY_RANGE = 3.0;
   private static final String TRACE_CLIENT_RAY_HIT = "в хитбоксе";
   private static final String TRACE_CLIENT_RAY_MISS = "МИМО";
   private static final double ATTACK_TRACE_SERVER_RAY_RANGE = 3.0;
   private static final String TRACE_SERVER_RAY_HIT = "в хитбоксе";
   private static final String TRACE_SERVER_RAY_MISS = "МИМО";
   private static final String POSITION_SOUND_LOCATION_FORMAT = "в точке %.1f %.1f %.1f";
   private static final long NANOS_PER_MILLI = 1000000L;
   private static final long SOUND_TRACE_WINDOW_MILLIS = 1500L;
   private static final String SOUND_TRACE_FORMAT = "[DTAura/звук] %s | %s | +%d мс | %s";
   private static final String ACCUMULATED_SNAPPING_EXPECTED_MODE = "ФанТайм";
   private static final String ACCUMULATED_SNAPPING_MODE = "Человечный";
   private static final String TARGET_RESELECT_OCCLUDED_KEY = "Игрок за стеной";
   private static final String FORWARD_SUPPRESSION_TRACE_FORMAT = "[DTAura] W ОТЖАТА заранее | держим %d/%d | дист %.2f | луч %b | замах через %d тика %.2f";
   private static final double FORWARD_SUPPRESSION_TRACE_RANGE = 3.0;
   private static final float FORWARD_SUPPRESSION_COOLDOWN_PARTIAL_TICK = 2.5F;
   private static final String SPRINT_PREPARATION_KEY_MODE = "Клавишами";
   private static final String SPRINT_PREPARATION_MODE = "Никогда";
   private static final float SPRINT_PREPARATION_COOLDOWN_PARTIAL_TICK = 2.5F;
   private static final double SPRINT_PREPARATION_RANGE = 3.0;
   private static final double SPRINT_PREPARATION_GRAVITY = 0.08;
   private static final double SPRINT_PREPARATION_VERTICAL_DRAG = 0.98;
   private static final String PRIORITY_ATTACK_DECISION = "УДАР";
   private static final long DECISION_REPEAT_INTERVAL_MILLIS = 2000L;
   private static final double TRACE_ABSENT_TARGET_DISTANCE = -1.0;
   private static final String DECISION_TRACE_FORMAT = "[DTAura] %s | замах %.2f | тиков с удара %d | дист %.2f | наводка %s | dyaw %+.1f | dpitch %+.1f | падение %.2f | земля %b | спринт %b | луч %b";
   private static final float DECISION_TRACE_PARTIAL_TICK = 0.5F;
   private static final String TRACE_CAMERA_AIM = "КАМЕРА";
   private static final String TRACE_TARGET_AIM = "цель";
   private static final double DECISION_TRACE_RAY_RANGE = 3.0;
   private static final String DECISION_TRACE_OCCLUDED_KEY = "Игрок за стеной";
   private static final double NEXT_TICK_VERTICAL_DRAG = 0.98;
   private static final double LANDING_PREDICTION_VERTICAL_DRAG = 0.98;
   private static final String DECISION_HELPER_BUSY = "уступаю хелперу";
   private static final double ATTACK_RAY_MIN_DISTANCE_SQUARED = 0.25;
   private static final double ATTACK_RAY_RANGE = 3.0;
   private static final String ATTACK_RAY_OCCLUDED_KEY = "Игрок за стеной";
   private static final String DECISION_RAY_MISS = "луч мимо";
   private static final String ATTACK_SPRINT_KEY_MODE = "Клавишами";
   private static final String ATTACK_SPRINT_MODE = "Никогда";
   private static final String DECISION_SPRINT_RESET = "сброс спринта, зазор до удара";
   private static final String SPRINT_GAP_KEY_MODE = "Клавишами";
   private static final String SPRINT_GAP_MODE = "Никогда";
   private static final String DECISION_SPRINT_STOP_GAP = "зазор после STOP_SPRINTING";
   private static final float ATTACK_DELAY_RANDOM_UPPER_BOUND = 0.999F;
   private static final String DECISION_ATTACK_DELAY = "жду задержку удара";
   private static final String DECISION_JUMP_BOTTOM_WAIT = "ждём низ прыжка";
   private static final String DECISION_AIM_TRANSIT_WAIT = "доводка в пути";
   private static final String SPRINT_RESUME_KEY_MODE = "Клавишами";
   private static final String SPRINT_RESUME_MODE = "Никогда";
   private static final String DECISION_ATTACK = "УДАР";
   private static final float ATTACK_MIN_NOISE_TICKS = 8.0F;
   private static final float ATTACK_MAX_NOISE_TICKS = 10.0F;
   private static final float ATTACK_MIN_BURST_LIMIT = 9.0F;
   private static final float ATTACK_MAX_BURST_LIMIT = 13.0F;
   private static final float UNINITIALIZED_ATTACK_COUNTER = -1.0F;
   private static final float да = 30.0F;
   private static final float до = 35.0F;
   private static final String CAN_ATTACK_EATING_KEY = "Когда ешь";
   private static final String DECISION_EATING = "ем";
   private static final String DECISION_INVENTORY_OPEN = "открыт инвентарь";
   private static final double CAN_ATTACK_REACH_RANGE = 3.0;
   private static final String DECISION_OUT_OF_RANGE = "не достаю";
   private static final double MACE_FALL_COOLDOWN_THRESHOLD = 1.5;
   private static final String DECISION_MACE_COOLDOWN = "кулдаун";
   private static final float MACE_COOLDOWN_PARTIAL_TICK = 0.5F;
   private static final float MACE_MIN_ATTACK_STRENGTH = 0.9F;
   private static final String DECISION_ITEM_COOLDOWN = "кулдаун";
   private static final float CAN_ATTACK_COOLDOWN_PARTIAL_TICK = 0.5F;
   private static final String DECISION_ATTACK_COOLDOWN = "кулдаун";
   private static final String DECISION_NO_CRITICAL = "нет крита";
   private static final float CRITICAL_DELAY_CHANCE = 0.3F;
   private static final String DECISION_CRITICAL_DELAY = "оттяжка";
   private static final double SERVER_ANGLE_RAY_RANGE = 3.0;
   private static final float SERVER_YAW_READY_TOLERANCE = 40.0F;
   private static final float SERVER_PITCH_READY_TOLERANCE = 40.0F;
   private static final String DECISION_SERVER_WAIT_EXPIRED = "сервер отстал, бьём всё равно";
   private static final String DECISION_SERVER_ANGLE_WAIT = "ждём угол у сервера";
   private static final String SERVER_ANGLE_TRACE_FORMAT = "[DTAura] СЕРВЕР ОТСТАЛ | yaw %.1f | pitch %.1f | порог %.0f | ждём %d тик | удар НЕ держим, только наводка";
   private static final float SERVER_ANGLE_TRACE_THRESHOLD = 40.0F;
   private static final double AIM_TRANSIT_RAY_RANGE = 3.0;
   private static final String AIM_TRANSIT_TRACE_FORMAT = "[DTAura] ДОВОДКА В ПУТИ | yaw %.1f | pitch %.1f | отпуск по лучу | ждём %d тик";
   private static final String INVENTORY_BLOCKING_KEY = "Открыт инвентарь";
   private static final float CRITICAL_ATTACK_STRENGTH = 0.91F;
   private static final float NORMAL_ATTACK_STRENGTH = 0.9F;
   private static final double MACE_FALL_RANGE_THRESHOLD = 1.5;
   private static final double MACE_FALL_RANGE_BONUS = 1.5;
   private static final float BASE_SELECTION_RANGE = 3.0F;
   private static final double MOTION_SELECTION_RANGE_SCALE = 3.0;
   private static final double SELECTION_RANGE_CAP = 4.5;
   private static final float BASE_VISIBLE_POINT_RANGE = 3.0F;
   private static final String DISTANCE_PRIORITY_KEY = "Дистанция";
   private static final String HEALTH_PRIORITY_KEY = "ХП";
   private static final String PLAYER_TARGET_KEY = "Игроки";
   private static final String FRIEND_TARGET_KEY = "Друзья";
   private static final String UNARMORED_TARGET_KEY = "Голые";
   private static final String HOSTILE_TARGET_KEY = "Мобы";
   private static final String ANIMAL_TARGET_KEY = "Животные";
   private static final String OCCLUDED_AIM_MODE = "ФанТайм";
   private static final String OCCLUDED_AIM_EXPECTED_MODE = "ФанТайм";
   private static final String OCCLUDED_AIM_KEY = "Игрок за стеной";
   private static final double AIM_DIRECTION_RANGE = 3.0;
   private static final double AIM_YAW_OFFSET = 90.0;
   private static final double OLD_RELATIVE_VELOCITY_WEIGHT = 0.5;
   private static final double NEW_RELATIVE_VELOCITY_WEIGHT = 0.5;
   private static final double VELOCITY_LEAD_SCALE = 1.5;
   private static final double LEAD_OFFSET_LENGTH_LIMIT = 1.2;
   private static final double CLAMPED_LEAD_OFFSET_LENGTH = 1.2;
   private static final double LED_YAW_OFFSET = 90.0;
   private static final double CAMERA_FOLLOW_MIN_DISTANCE_SQUARED = 0.09;
   private static final double CAMERA_FOLLOW_CLOSE_DISTANCE_SQUARED = 1.44;
   private static final float CAMERA_FOLLOW_COOLDOWN_PARTIAL_TICK = 3.5F;
   private static final double CAMERA_FOLLOW_RAY_RANGE = 3.0;
   private static final String CAMERA_FOLLOW_OCCLUDED_KEY = "Игрок за стеной";
   private static final float PITCH_TURN_AXIS_SCALE = 0.7619048F;
   private static final float YAW_SOFT_CLAMP_MAX_KNEE = 42.0F;
   private static final float YAW_SOFT_CLAMP_KNEE_SCALE = 0.8F;
   private static final float PITCH_SOFT_CLAMP_MAX_KNEE = 32.0F;
   private static final float PITCH_SOFT_CLAMP_KNEE_SCALE = 0.8F;
   private static final float LED_YAW_SOFT_CLAMP_MAX_KNEE = 42.0F;
   private static final float LED_YAW_SOFT_CLAMP_KNEE_SCALE = 0.8F;
   private static final float LED_PITCH_SOFT_CLAMP_MAX_KNEE = 32.0F;
   private static final float LED_PITCH_SOFT_CLAMP_KNEE_SCALE = 0.8F;
   private static final float SYNTHETIC_SWING_HEALTH_THRESHOLD = 6.0F;
   private static final float SYNTHETIC_SWING_COUNTER_HEALTH_EXEMPTION = 43.0F;
   private static final float SYNTHETIC_SWING_MIN_COUNTER = 33.0F;
   private static final double SYNTHETIC_SWING_CHANCE_THRESHOLD = 0.5;
   private static final double SYNTHETIC_SWING_GUARD_RAY_RANGE = 3.0;
   private static final double SYNTHETIC_SWING_RAY_RANGE = 3.0;
   private static final double SYNTHETIC_SWING_GUARD_TOGGLE_THRESHOLD = 0.5;
   private static final float MIN_RESET_HIT_CYCLE_COUNTER = -10.0F;
   private static final float MAX_RESET_HIT_CYCLE_COUNTER = 10.0F;
   private static final String ITEM_USE_CAMERA_FOLLOW_KEY = "Когда ешь";
   private static final float BLOCK_TAP_COOLDOWN_PARTIAL_TICK = 0.5F;
   private static final String BLOCK_TAP_ROTATION_MODE = "ФанТайм";
   private static final String BLOCK_TAP_EXCLUDED_ROTATION_MODE = "ФанТайм";
   private static final float BLOCK_TAP_FIRST_JITTER_FREQUENCY = 0.31F;
   private static final double BLOCK_TAP_FIRST_JITTER_AMPLITUDE = 0.5;
   private static final float BLOCK_TAP_SECOND_JITTER_FREQUENCY = 0.73F;
   private static final float BLOCK_TAP_SECOND_JITTER_PHASE = 1.1F;
   private static final double BLOCK_TAP_SECOND_JITTER_AMPLITUDE = 0.3000000314327426;
   private static final float BLOCK_TAP_THIRD_JITTER_FREQUENCY = 1.7F;
   private static final float BLOCK_TAP_THIRD_JITTER_PHASE = 2.6F;
   private static final double BLOCK_TAP_THIRD_JITTER_AMPLITUDE = 0.2000000098386085;
   private static final double BLOCK_TAP_JITTER_SCALE = 8.0;
   private static final float BLOCK_TAP_NOISE_TICKS_DIVISOR = 8.0F;
   private static final float BLOCK_TAP_YAW_INTERPOLATION = 0.8F;
   private static final float BLOCK_TAP_PITCH_INTERPOLATION = 0.8F;
   private static final float BLOCK_TAP_ROTATION_SPEED = 180.0F;
   private static final String ROTATION_MODE = "ФанТайм";
   private static final String FUN_TIME_ROTATION_OPTION = "ФанТайм";
   private static final String FUN_TIME_FOV_ROTATION_OPTION = "ФанТайм ФОВ";
   private static final String LEGIT_ROTATION_OPTION = "Легит";
   private static final String HUMANLIKE_ROTATION_OPTION = "Человечный";
   private static final String ROTATION_TRACE_FORMAT = "[DTAura/угол] тик %d | yaw %.3f | pitch %.3f | окно %b | земля %b";
   private static final double TARGET_BEARING_YAW_OFFSET = 90.0;
   private static final float DIRECT_YAW_INTERPOLATION = 0.8F;
   private static final float DIRECT_PITCH_INTERPOLATION = 0.8F;
   private static final float DIRECT_ROTATION_SPEED = 220.0F;
   private static final float FUN_TIME_MIN_WINDOW_INTERPOLATION = 0.45F;
   private static final float FUN_TIME_MIN_IDLE_INTERPOLATION = 0.15F;
   private static final float FUN_TIME_PITCH_NOISE_SCALE = 1.5F;
   private static final float FUN_TIME_MAX_WINDOW_PITCH_INTERPOLATION = 0.85F;
   private static final float FUN_TIME_MAX_IDLE_PITCH_INTERPOLATION = 0.62F;
   private static final float FUN_TIME_MAX_WINDOW_YAW_INTERPOLATION = 0.85F;
   private static final float FUN_TIME_MAX_IDLE_YAW_INTERPOLATION = 0.55F;
   private static final double FUN_TIME_CURRENT_RAY_RANGE = 3.0;
   private static final double FUN_TIME_TARGET_RAY_RANGE = 3.0;
   private static final double FUN_TIME_NOISE_RAY_RANGE = 3.0;
   private static final double FUN_TIME_NOISE_CURRENT_RAY_RANGE = 3.0;
   private static final float FUN_TIME_MIN_YAW_NOISE_CLAMP = -0.05F;
   private static final float FUN_TIME_MAX_YAW_NOISE_CLAMP = 0.05F;
   private static final float FUN_TIME_MIN_PITCH_NOISE_CLAMP = -0.05F;
   private static final float FUN_TIME_MAX_PITCH_NOISE_CLAMP = 0.05F;
   private static final String FUN_TIME_PITCH_MODE = "ФанТайм";
   private static final String FUN_TIME_PITCH_EXPECTED_MODE = "ФанТайм";
   private static final float FUN_TIME_ROTATION_SPEED = 220.0F;
   private static final float LEGIT_FIRST_JITTER_FREQUENCY = 0.31F;
   private static final double LEGIT_FIRST_JITTER_AMPLITUDE = 0.5;
   private static final float LEGIT_SECOND_JITTER_FREQUENCY = 1.7F;
   private static final float LEGIT_SECOND_JITTER_PHASE = 2.6F;
   private static final double LEGIT_SECOND_JITTER_AMPLITUDE = 0.2000000098386085;
   private static final double LEGIT_JITTER_SCALE = 8.0;
   private static final float LEGIT_NOISE_TICKS_DIVISOR = 4.0F;
   private static final float LEGIT_MIN_YAW_INTERPOLATION = 0.2F;
   private static final float LEGIT_MAX_YAW_INTERPOLATION = 0.35F;
   private static final float LEGIT_MIN_PITCH_INTERPOLATION = 0.15F;
   private static final float LEGIT_MAX_PITCH_INTERPOLATION = 0.25F;
   private static final float LEGIT_WINDOW_PITCH_INTERPOLATION = 0.35F;
   private static final float LEGIT_WINDOW_PITCH_NOISE_DIVISOR = 3.0F;
   private static final float LEGIT_WINDOW_YAW_NOISE_DIVISOR = 3.0F;
   private static final double LEGIT_CURRENT_RAY_RANGE = 3.0;
   private static final float LEGIT_WINDOW_MIN_YAW_INTERPOLATION = 0.7F;
   private static final double LEGIT_NOISE_RAY_RANGE = 3.0;
   private static final double LEGIT_TARGET_RAY_RANGE = 3.0;
   private static final float LEGIT_MIN_YAW_NOISE_CLAMP = -0.15F;
   private static final float LEGIT_MAX_YAW_NOISE_CLAMP = 0.15F;
   private static final float LEGIT_MIN_PITCH_NOISE_CLAMP = -0.15F;
   private static final float LEGIT_MAX_PITCH_NOISE_CLAMP = 0.15F;
   private static final float LEGIT_POST_HIT_YAW_NOISE_SCALE = 8.0F;
   private static final float LEGIT_PITCH_INVERSION_COUNTER_PERIOD = 5.0F;
   private static final float LEGIT_INVERTED_PITCH_INTERPOLATION = 0.05F;
   private static final float LEGIT_ROTATION_SPEED = 180.0F;
   private static final float HUMANLIKE_NOISE_SCALE = 12.0F;
   private static final float HUMANLIKE_COOLDOWN_PARTIAL_TICK = 0.5F;
   private static final float ROTATION_NOISE_SPEED = 220.0F;
   private static final double SMART_PRIORITY_MIN_COSINE = -1.0;

   private void aimDirectly(float targetYaw, float targetPitch) {
      boolean aimWindowActive = this.combatState[3] >= 0.0F;
      float interpolatedYaw = sg.AuraCombatHelpers.interpolateAngle(mc.player.getYRot(), aimWindowActive ? this.ledTargetYaw : targetYaw, DIRECT_YAW_INTERPOLATION);
      float interpolatedPitch = sg.AuraCombatHelpers.interpolateAngle(mc.player.getXRot(), aimWindowActive ? this.ledTargetPitch : targetPitch, DIRECT_PITCH_INTERPOLATION);
      this.rotationController.requestAim(new Rotation(interpolatedYaw, interpolatedPitch), DIRECT_ROTATION_SPEED, 1, 1);
   }

   private void aimLegit(float targetYaw, float targetPitch) {
      float tickTime = mc.player.tickCount + partialTick();
      float jitter = (float)(
            (Math.sin(tickTime * LEGIT_FIRST_JITTER_FREQUENCY) * LEGIT_FIRST_JITTER_AMPLITUDE + Math.sin(tickTime * LEGIT_SECOND_JITTER_FREQUENCY + LEGIT_SECOND_JITTER_PHASE) * LEGIT_SECOND_JITTER_AMPLITUDE) * LEGIT_JITTER_SCALE
         )
         / LEGIT_NOISE_TICKS_DIVISOR;
      float yawJitter = jitter;
      float pitchJitter = jitter;
      float interpolatedYaw = sg.AuraCombatHelpers.interpolateAngle(mc.player.getYRot(), targetYaw, sg.RandomFloatRange.between(LEGIT_MIN_YAW_INTERPOLATION, LEGIT_MAX_YAW_INTERPOLATION));
      float interpolatedPitch = sg.AuraCombatHelpers.interpolateAngle(mc.player.getXRot(), targetPitch, sg.RandomFloatRange.between(LEGIT_MIN_PITCH_INTERPOLATION, LEGIT_MAX_PITCH_INTERPOLATION));
      if (this.combatState[3] >= 0.0F) {
         interpolatedPitch = sg.AuraCombatHelpers.interpolateAngle(mc.player.getXRot(), targetPitch, LEGIT_WINDOW_PITCH_INTERPOLATION);
         pitchJitter /= LEGIT_WINDOW_PITCH_NOISE_DIVISOR;
         yawJitter /= LEGIT_WINDOW_YAW_NOISE_DIVISOR;
         if (!sg.AuraCombatHelpers.rayHitsTarget(mc.player.getYRot(), mc.player.getXRot(), LEGIT_CURRENT_RAY_RANGE, this.target, true)) {
            interpolatedYaw = sg.AuraCombatHelpers.interpolateAngle(mc.player.getYRot(), targetYaw, sg.RandomFloatRange.between(LEGIT_WINDOW_MIN_YAW_INTERPOLATION, 1.0F));
         }
      }

      if (!sg.AuraCombatHelpers.rayHitsTarget(
            interpolatedYaw + yawJitter, interpolatedPitch + pitchJitter, LEGIT_NOISE_RAY_RANGE, this.target, true
         )
         && sg.AuraCombatHelpers.rayHitsTarget(targetYaw, targetPitch, LEGIT_TARGET_RAY_RANGE, this.target, true)) {
         yawJitter = Mth.clamp(yawJitter, LEGIT_MIN_YAW_NOISE_CLAMP, LEGIT_MAX_YAW_NOISE_CLAMP);
         pitchJitter = Mth.clamp(pitchJitter, LEGIT_MIN_PITCH_NOISE_CLAMP, LEGIT_MAX_PITCH_NOISE_CLAMP);
      }

      if (this.combatState[5] >= 0.0F) {
         yawJitter *= LEGIT_POST_HIT_YAW_NOISE_SCALE;
         if (this.ticksSinceAttack >= 1 && this.combatState[2] % LEGIT_PITCH_INVERSION_COUNTER_PERIOD == 0.0F) {
            interpolatedPitch = sg.AuraCombatHelpers.interpolateAngle(mc.player.getXRot(), -targetPitch, LEGIT_INVERTED_PITCH_INTERPOLATION);
         }
      }

      this.rotationController
         .requestAim(new Rotation(interpolatedYaw + yawJitter, interpolatedPitch + pitchJitter), LEGIT_ROTATION_SPEED, 1, 1);
   }

   private void updateJumpPeak() {
      if (mc.player.onGround()) {
         this.jumpPeakY = mc.player.getY();
      } else {
         this.jumpPeakY = Math.max(this.jumpPeakY, mc.player.getY());
      }
   }

   private void restoreWeaponSlots() {
      if (this.weaponRestoreSlots[0] != -1) {
         mc.player.getInventory().selected = this.weaponRestoreSlots[0];
         this.weaponRestoreSlots[0] = -1;
      }

      if (this.weaponRestoreSlots[1] != -1) {
         this.swapInventoryWithHotbar(this.weaponRestoreSlots[1], mc.player.getInventory().selected);
         this.weaponRestoreSlots[1] = -1;
      }
   }

   private void tryAttack() {
      if (this.itemUseCameraFollowing) {
         this.recordDecision(DECISION_HELPER_BUSY);
      } else if (sg.AuraCombatHelpers.distanceToBoxSquared(this.target) > ATTACK_RAY_MIN_DISTANCE_SQUARED
         && !sg.AuraCombatHelpers.rayHitsTarget(mc.player.getYRot(), mc.player.getXRot(), ATTACK_RAY_RANGE, this.target, !this.attackSuppressionConditions.isSelected(ATTACK_RAY_OCCLUDED_KEY))) {
         this.recordDecision(DECISION_RAY_MISS);
         this.attackScheduledTick = -1;
      } else {
         boolean sprinting = mc.player.isSprinting() || this.serverSprinting && !BotSessionManager.getInstance().isContextSwapped();
         if (!this.preAttackSprintPauseArmed
            || ATTACK_SPRINT_KEY_MODE.equals(ATTACK_SPRINT_MODE)
            || !sprinting
            || !sg.AuraCombatHelpers.canCriticalHit()
            || !this.shouldPrepareSprintStop()
            || this.criticalHitsOnly.getValue() && this.ticksUntilLanding <= 2 && sg.AuraCombatHelpers.isFallingForCritical(this.fallHeightFromPeak())) {
            if (this.preAttackSprintPauseArmed && !SPRINT_GAP_KEY_MODE.equals(SPRINT_GAP_MODE) && this.sprintStoppedTick >= 0) {
               int ticksSinceSprintStop = currentTick() - this.sprintStoppedTick;
               if (ticksSinceSprintStop < 0) {
                  this.sprintStoppedTick = -1;
               } else if (ticksSinceSprintStop < 2) {
                  this.recordDecision(DECISION_SPRINT_STOP_GAP);
                  return;
               }
            }

            if (!this.canAttack(false)) {
               this.attackScheduledTick = -1;
            } else {
               if (this.attackScheduledTick < 0) {
                  this.attackScheduledTick = mc.player.tickCount + (int)sg.RandomFloatRange.between(0.0F, ATTACK_DELAY_RANDOM_UPPER_BOUND);
               }

               if (mc.player.tickCount < this.attackScheduledTick) {
                  this.recordDecision(DECISION_ATTACK_DELAY);
               } else if (this.shouldWaitForJumpBottom()) {
                  this.recordDecision(DECISION_JUMP_BOTTOM_WAIT);
               } else if (this.shouldWaitForAimTransit()) {
                  this.recordDecision(DECISION_AIM_TRANSIT_WAIT);
               } else {
                  if (mc.gameMode != null) {
                     boolean shouldResumeSprint = !this.preAttackSprintPauseArmed
                        && !SPRINT_RESUME_KEY_MODE.equals(SPRINT_RESUME_MODE)
                        && (mc.player.isSprinting() || this.serverSprinting)
                        && !mc.player.onGround()
                        && sg.AuraCombatHelpers.canCriticalHit();
                     if (shouldResumeSprint) {
                        mc.player.setServerSprintState(false);
                        mc.player.setSprinting(false);
                        mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.STOP_SPRINTING));
                     }

                     this.combatState[3] = 0.0F;
                     this.captureAttackTrace();
                     mc.gameMode.attack(mc.player, this.target);
                     mc.player.swing(InteractionHand.MAIN_HAND);
                     this.blockTapTask.recordHit();
                     this.rotationNoise.dampVelocity();
                     this.attackScheduledTick = -1;
                     this.recordDecision(DECISION_ATTACK);
                     this.ticksSinceAttack = 0;
                     this.randomizeTurnParameters();
                     this.combatState[5] = sg.RandomFloatRange.between(ATTACK_MIN_NOISE_TICKS, ATTACK_MAX_NOISE_TICKS);
                     this.combatState[9] = (int)sg.RandomFloatRange.between(ATTACK_MIN_BURST_LIMIT, ATTACK_MAX_BURST_LIMIT);
                     if (this.combatState[2] == UNINITIALIZED_ATTACK_COUNTER) {
                        this.combatState[4] = (int)sg.RandomFloatRange.between(да, до);
                     }

                     this.combatState[2]++;
                  }
               }
            }
         } else {
            this.forwardSuppressionTicks = Math.max(this.forwardSuppressionTicks, 2);
            this.recordDecision(DECISION_SPRINT_RESET);
         }
      }
   }

   private boolean isValidTarget(LivingEntity candidate) {
      if (candidate == null || !candidate.isAlive() || !this.isWithinSelectionRange(candidate)) {
         return false;
      }

      if (candidate instanceof Player) {
         boolean friend = BritvaClient.getInstance().getFriendManager().isFriend(candidate.getName().getString());
         boolean unarmored = Stream.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)
            .noneMatch(equipmentSlot -> candidate.getItemBySlot(equipmentSlot).getItem() instanceof ArmorItem);
         if (!this.targetTypes.isSelected(PLAYER_TARGET_KEY)) {
            return false;
         } else {
            return friend ? this.targetTypes.isSelected(FRIEND_TARGET_KEY) : !unarmored || this.targetTypes.isSelected(UNARMORED_TARGET_KEY);
         }
      } else if (candidate instanceof Monster
         || candidate instanceof Slime
         || candidate instanceof FlyingMob
         || candidate instanceof EnderDragon) {
         return this.targetTypes.isSelected(HOSTILE_TARGET_KEY);
      } else {
         return !(candidate instanceof AgeableMob)
               && !(candidate instanceof AbstractGolem)
               && !(candidate instanceof Allay)
               && !(candidate instanceof AmbientCreature)
            ? false
            : this.targetTypes.isSelected(ANIMAL_TARGET_KEY);
      }
   }

   private void randomizeNoiseParameters() {
      this.firstYawNoiseFrequency = sg.RandomFloatRange.between(MIN_FIRST_YAW_NOISE_FREQUENCY, MAX_FIRST_YAW_NOISE_FREQUENCY);
      this.secondYawNoiseFrequency = sg.RandomFloatRange.between(MIN_SECOND_YAW_NOISE_FREQUENCY, MAX_SECOND_YAW_NOISE_FREQUENCY);
      this.firstPitchNoiseFrequency = sg.RandomFloatRange.between(MIN_FIRST_PITCH_NOISE_FREQUENCY, MAX_FIRST_PITCH_NOISE_FREQUENCY);
      this.secondPitchNoiseFrequency = sg.RandomFloatRange.between(MIN_SECOND_PITCH_NOISE_FREQUENCY, MAX_SECOND_PITCH_NOISE_FREQUENCY);
      this.firstYawNoisePhase = sg.RandomFloatRange.between(0.0F, MAX_FIRST_YAW_NOISE_PHASE);
      this.secondYawNoisePhase = sg.RandomFloatRange.between(0.0F, MAX_SECOND_YAW_NOISE_PHASE);
      this.firstPitchNoisePhase = sg.RandomFloatRange.between(0.0F, MAX_FIRST_PITCH_NOISE_PHASE);
      this.secondPitchNoisePhase = sg.RandomFloatRange.between(0.0F, MAX_SECOND_PITCH_NOISE_PHASE);
      this.firstYawNoiseAmplitude = sg.RandomFloatRange.between(MIN_FIRST_YAW_NOISE_AMPLITUDE, MAX_FIRST_YAW_NOISE_AMPLITUDE);
      this.secondYawNoiseAmplitude = sg.RandomFloatRange.between(MIN_SECOND_YAW_NOISE_AMPLITUDE, MAX_SECOND_YAW_NOISE_AMPLITUDE);
      this.firstPitchNoiseAmplitude = sg.RandomFloatRange.between(MIN_FIRST_PITCH_NOISE_AMPLITUDE, MAX_FIRST_PITCH_NOISE_AMPLITUDE);
      this.secondPitchNoiseAmplitude = sg.RandomFloatRange.between(MIN_SECOND_PITCH_NOISE_AMPLITUDE, MAX_SECOND_PITCH_NOISE_AMPLITUDE);
   }

   @Subscribe
   public void onPrePlayerTick(PlayerUpdateEvent.PrePlayerTickEvent event) {
      if (mc.player != null && mc.level != null) {
         this.rotationController.setAccumulatedSnapping(ACCUMULATED_SNAPPING_EXPECTED_MODE.equals(ACCUMULATED_SNAPPING_MODE));
         this.itemUseCameraFollowing = sg.ItemUseCameraGate.shouldFollowCamera();
         this.rotationController.setCameraFollowing(this.itemUseCameraFollowing);
         this.rotationController.tick();
         this.ticksSinceAttack++;
         this.updateJumpPeak();
         this.updateLandingPrediction();
         boolean maceLandingAttack = FallPrediction.isHoldingMace()
            && !this.willLandNextTick
            && !mc.player.getCooldowns().isOnCooldown(Items.MACE.getDefaultInstance());
         if (!this.isValidTarget(this.target) || maceLandingAttack) {
            LivingEntity previousTarget = this.target;
            boolean previousTargetInvalid = !this.isValidTarget(previousTarget);
            this.target = previousTargetInvalid && this.attackSuppressionConditions.isSelected(TARGET_RESELECT_OCCLUDED_KEY)
               ? this.findTarget(false).or(() -> this.findTarget(true)).orElse(null)
               : this.findTarget(true).orElse(null);
            if (this.target != previousTarget && this.target != null) {
               this.combatState[10] = 0.0F;
               this.combatState[11] = 0.0F;
               Arrays.fill(this.pitchHistory, mc.player.getXRot());
            }
         }

         if (this.isActiveForPrimarySession()) {
            this.targetFireflies.updateTarget(this.target);
         }

         if (!this.itemUseCameraFollowing) {
            this.restoreWeaponSlots();
         }

         if (this.target == null) {
            this.preAttackSprintPauseTicks = 0;
            this.combatState[8] = 1.0F;
         } else {
            if (this.preAttackSprintPauseArmed && mc.player.isSprinting() && sg.AuraCombatHelpers.canCriticalHit() && this.shouldPrepareSprintStop() && this.preAttackSprintPauseTicks < 1) {
               this.forwardSuppressionTicks = Math.max(this.forwardSuppressionTicks, 2);
               this.preAttackSprintPauseTicks++;
               if (this.preAttackSprintPauseTicks == 1 || this.preAttackSprintPauseTicks == 1) {
                  System.out
                     .println(
                        String.format(
                           Locale.ROOT,
                           FORWARD_SUPPRESSION_TRACE_FORMAT,
                           this.preAttackSprintPauseTicks,
                           1,
                           Math.sqrt(sg.AuraCombatHelpers.distanceToBoxSquared(this.target)),
                           sg.AuraCombatHelpers.canReachClosestPoint(this.target, FORWARD_SUPPRESSION_TRACE_RANGE),
                           2,
                           mc.player.getAttackStrengthScale(FORWARD_SUPPRESSION_COOLDOWN_PARTIAL_TICK)
                        )
                     );
               }
            } else {
               this.preAttackSprintPauseTicks = 0;
            }

            this.tryAttack();
            this.updateAim();
            this.tryAttack();
            this.logPendingDecision();
         }
      }
   }

   private boolean isInventoryBlockingAttack() {
      return this.attackSuppressionConditions.isSelected(INVENTORY_BLOCKING_KEY) && mc.screen != null && !(mc.screen instanceof ClickGui);
   }

   private int findAxeSlot(int startSlot, int endSlot) {
      for (int slotIndex = startSlot; slotIndex < endSlot; slotIndex++) {
         if (mc.player.getInventory().getItem(slotIndex).getItem() instanceof AxeItem) {
            return slotIndex;
         }
      }

      return -1;
   }

   @Override
   protected void onDisabled() {
      super.onDisabled();
      this.rotationController.continueInBackground();
      this.targetFireflies.clear();
      this.rotationNoise.resetVelocity();
      this.blockTapTask.reset();
      this.combatState[0] = DISABLED_STATE_SLOT0;
      this.combatState[1] = 0.0F;
      this.combatState[2] = 0.0F;
      this.combatState[3] = 0.0F;
      this.combatState[5] = DISABLED_POST_HIT_NOISE_TICKS;
      this.combatState[8] = 1.0F;
      this.combatState[9] = DISABLED_BURST_LIMIT;
      this.combatState[10] = 0.0F;
      this.combatState[11] = 0.0F;
      this.ticksSinceAttack = 0;
      this.forwardSuppressionTicks = 0;
      this.preAttackSprintPauseTicks = 0;
      this.sprintStoppedTick = -1;
      this.attackScheduledTick = -1;
      this.serverAngleWaitStartedTick = -1;
      this.aimTransitWaitStartedTick = -1;
      this.randomizeTurnParameters();
      this.smoothedRelativeTargetVelocity = Vec3.ZERO;
      this.velocityTarget = null;
      this.target = null;
   }

   private boolean shouldWaitForJumpBottom() {
      if (this.target != null && mc.player != null) {
         if (sg.AuraCombatHelpers.distanceToBoxSquared(this.target) < JUMP_BOTTOM_MIN_DISTANCE_SQUARED) {
            return false;
         }

         double targetTopY = this.target.getBoundingBox().maxY;
         if (mc.player.getEyeY() <= targetTopY) {
            return false;
         }

         if (sg.AuraCombatHelpers.willLandNextTick()) {
            return false;
         }

         double predictedEyeY = mc.player.getEyeY();
         double predictedVerticalVelocity = mc.player.getDeltaMovement().y;

         for (int ticksAhead = 1; ticksAhead <= 2; ticksAhead++) {
            predictedVerticalVelocity = (predictedVerticalVelocity - JUMP_BOTTOM_GRAVITY) * JUMP_BOTTOM_VERTICAL_DRAG;
            predictedEyeY += predictedVerticalVelocity;
            if (predictedEyeY <= targetTopY) {
               System.out
                  .println(
                     String.format(
                        Locale.ROOT,
                        JUMP_BOTTOM_TRACE_FORMAT,
                        ticksAhead,
                        mc.player.getEyeY() - targetTopY,
                        Math.sqrt(sg.AuraCombatHelpers.distanceToBoxSquared(this.target))
                     )
                  );
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean isSprintModuleActive() {
      return Sprint.INSTANCE.get().isActiveForCurrentSession();
   }

   private void updateLandingPrediction() {
      if (mc.player.onGround()) {
         this.willLandNextTick = false;
         this.ticksUntilLanding = 0;
      } else {
         double nextVerticalVelocity = (mc.player.getDeltaMovement().y - mc.player.getGravity()) * NEXT_TICK_VERTICAL_DRAG;
         Vec3 nextCollisionMovement = Entity.collideBoundingBox(
            mc.player, new Vec3(0.0, nextVerticalVelocity, 0.0), mc.player.getBoundingBox(), mc.level, List.of()
         );
         this.willLandNextTick = nextVerticalVelocity < 0.0 && nextCollisionMovement.y != nextVerticalVelocity;
         this.ticksUntilLanding = 3;
         double predictedVerticalVelocity = mc.player.getDeltaMovement().y;
         AABB predictedBounds = mc.player.getBoundingBox();

         for (int ticksAhead = 1; ticksAhead <= 3; ticksAhead++) {
            predictedVerticalVelocity = (predictedVerticalVelocity - mc.player.getGravity()) * LANDING_PREDICTION_VERTICAL_DRAG;
            Vec3 collisionMovement = Entity.collideBoundingBox(
               mc.player, new Vec3(0.0, predictedVerticalVelocity, 0.0), predictedBounds, mc.level, List.of()
            );
            if (predictedVerticalVelocity < 0.0 && collisionMovement.y != predictedVerticalVelocity) {
               this.ticksUntilLanding = ticksAhead;
               return;
            }

            predictedBounds = predictedBounds.move(0.0, collisionMovement.y, 0.0);
         }
      }
   }

   public LivingEntity getTarget() {
      return this.target;
   }

   private void aimWithRotationNoise(float targetYaw, float targetPitch) {
      float[] noisyRotation = this.rotationNoise
         .stepToward(mc.player.getYRot(), mc.player.getXRot(), targetYaw, targetPitch, mc.player.tickCount + partialTick());
      this.rotationController.requestAim(new Rotation(noisyRotation[0], noisyRotation[1]), ROTATION_NOISE_SPEED, 1, 1);
   }

   private void swapInventoryWithHotbar(int inventorySlot, int hotbarSlot) {
      if (mc.gameMode != null && mc.player.containerMenu == mc.player.inventoryMenu) {
         if (inventorySlot >= 9 && inventorySlot <= 35 && hotbarSlot >= 0 && hotbarSlot <= 8) {
            mc.gameMode
               .handleInventoryMouseClick(mc.player.inventoryMenu.containerId, inventorySlot, hotbarSlot, ClickType.SWAP, mc.player);
         }
      }
   }

   private float requiredAttackStrength() {
      return this.criticalHitsOnly.getValue() ? CRITICAL_ATTACK_STRENGTH + this.cooldownThresholdOffset : NORMAL_ATTACK_STRENGTH;
   }

   public boolean canAttack() {
      return this.canAttack(true);
   }

   private boolean isTargetInHurtCooldown() {
      return this.target != null && this.target.invulnerableTime > 10;
   }

   private static float partialTick() {
      return mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
   }

   private boolean hasArmor(LivingEntity candidate) {
      return Stream.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)
         .anyMatch(equipmentSlot -> candidate.getItemBySlot(equipmentSlot).getItem() instanceof ArmorItem);
   }

   public KillAura() {
      super(MODULE_NAME, Category.Combat, -1, DESCRIPTION);
      this.combatState = new float[]{мЩ, INITIAL_TARGET_BEARING_YAW, INITIAL_HIT_CYCLE_COUNTER, INITIAL_AIM_WINDOW_TICKS, 0.0F, INITIAL_POST_HIT_NOISE_TICKS, мЫ, мУ, INITIAL_AIM_GRACE_TICKS, INITIAL_BURST_LIMIT, м衣, мЪ};
      this.weaponRestoreSlots = new int[]{-1, -1};
      this.extraRange = new SliderSetting(EXTRA_RANGE_LABEL, DEFAULT_EXTRA_RANGE, MIN_EXTRA_RANGE, MAX_EXTRA_RANGE, EXTRA_RANGE_STEP);
      this.movementCorrection = new ModeSetting(CORRECTION_LABEL, DEFAULT_CORRECTION_MODE, FOCUSED_CORRECTION_OPTION, FREE_CORRECTION_OPTION);
      this.targetPriority = new ModeSetting(TARGET_PRIORITY_LABEL, DEFAULT_TARGET_PRIORITY, SMART_PRIORITY_OPTION, DISTANCE_PRIORITY_OPTION, HEALTH_PRIORITY_OPTION);
      this.targetTypes = new MultiSelectSetting(TARGET_TYPES_LABEL, UNARMORED_TARGET_OPTION, HOSTILE_TARGET_OPTION, ANIMAL_TARGET_OPTION, FRIEND_TARGET_OPTION, PLAYER_TARGET_OPTION);
      this.attackSuppressionConditions = new MultiSelectSetting(SUPPRESSION_CONDITIONS_LABEL, EATING_SUPPRESSION_OPTION, INVENTORY_SUPPRESSION_OPTION, OCCLUDED_SUPPRESSION_OPTION);
      this.criticalHitsOnly = new BooleanSetting(CRITICAL_HITS_ONLY_LABEL, true);
      this.smartCriticals = new BooleanSetting(SMART_CRITICALS_LABEL, true).visibleWhen(this.criticalHitsOnly);
      this.pitchHistory = new float[30];
      this.rotationController = new RotationController();
      this.targetFireflies = new sg.TargetFireflyOrbitRenderer();
      this.rotationNoise = new sg.RotationNoise();
      this.blockTapTask = new sg.AuraBlockTapTask();
      this.sprintStoppedTick = -1;
      this.criticalDelayTick = -1;
      this.firstYawNoiseFrequency = DEFAULT_FIRST_YAW_NOISE_FREQUENCY;
      this.firstYawNoiseAmplitude = DEFAULT_FIRST_YAW_NOISE_AMPLITUDE;
      this.secondYawNoiseFrequency = DEFAULT_SECOND_YAW_NOISE_FREQUENCY;
      this.secondYawNoisePhase = DEFAULT_SECOND_YAW_NOISE_PHASE;
      this.secondYawNoiseAmplitude = DEFAULT_SECOND_YAW_NOISE_AMPLITUDE;
      this.firstPitchNoiseFrequency = DEFAULT_FIRST_PITCH_NOISE_FREQUENCY;
      this.firstPitchNoisePhase = DEFAULT_FIRST_PITCH_NOISE_PHASE;
      this.firstPitchNoiseAmplitude = DEFAULT_FIRST_PITCH_NOISE_AMPLITUDE;
      this.secondPitchNoiseFrequency = DEFAULT_SECOND_PITCH_NOISE_FREQUENCY;
      this.secondPitchNoisePhase = DEFAULT_SECOND_PITCH_NOISE_PHASE;
      this.secondPitchNoiseAmplitude = DEFAULT_SECOND_PITCH_NOISE_AMPLITUDE;
      this.maxYawStep = DEFAULT_MAX_YAW_STEP;
      this.maxPitchStep = DEFAULT_MAX_PITCH_STEP;
      this.minTurnStep = DEFAULT_MIN_TURN_STEP;
      this.lowTurnThreshold = DEFAULT_LOW_TURN_THRESHOLD;
      this.highTurnThreshold = DEFAULT_HIGH_TURN_THRESHOLD;
      this.serverAngleWaitStartedTick = -1;
      this.aimTransitWaitStartedTick = -1;
      this.attackScheduledTick = -1;
      this.smoothedRelativeTargetVelocity = Vec3.ZERO;
      this.lastLoggedDecision = "";
      this.addSettings(this.extraRange, this.movementCorrection, this.targetPriority, this.targetTypes, this.attackSuppressionConditions, this.criticalHitsOnly, this.smartCriticals);
      this.targetTypes.toggle(DEFAULT_PLAYER_TARGET);
      this.targetTypes.toggle(DEFAULT_UNARMORED_TARGET);
      this.attackSuppressionConditions.toggle(DEFAULT_EATING_SUPPRESSION);
      this.attackSuppressionConditions.toggle(DEFAULT_INVENTORY_SUPPRESSION);
      this.attackSuppressionConditions.toggle(DEFAULT_OCCLUDED_SUPPRESSION);
      EventBus.getInstance().register(this.targetFireflies);
      EventBus.getInstance().register(this.rotationController);
      this.addSearchAliases(ALIAS_KILL_AURA);
   }

   private boolean isServerAngleReady() {
      if (this.target == null || mc.player == null) {
         this.serverAngleWaitStartedTick = -1;
         return true;
      }

      if (sg.AuraCombatHelpers.rayHitsTarget(this.serverYaw, this.serverPitch, SERVER_ANGLE_RAY_RANGE, this.target, true)) {
         this.serverAngleWaitStartedTick = -1;
         return true;
      }

      float serverYawDelta = Math.abs(Mth.wrapDegrees(mc.player.getYRot() - this.serverYaw));
      float serverPitchDelta = Math.abs(mc.player.getXRot() - this.serverPitch);
      if (serverYawDelta < SERVER_YAW_READY_TOLERANCE && serverPitchDelta < SERVER_PITCH_READY_TOLERANCE) {
         this.serverAngleWaitStartedTick = -1;
         return true;
      }

      int tick = mc.player.tickCount;
      if (this.serverAngleWaitStartedTick < 0) {
         this.serverAngleWaitStartedTick = tick;
      }

      if (tick - this.serverAngleWaitStartedTick >= 3) {
         this.serverAngleWaitStartedTick = -1;
         this.recordDecision(DECISION_SERVER_WAIT_EXPIRED);
         return true;
      } else {
         this.recordDecision(DECISION_SERVER_ANGLE_WAIT);
         System.out
            .println(String.format(Locale.ROOT, SERVER_ANGLE_TRACE_FORMAT, serverYawDelta, serverPitchDelta, SERVER_ANGLE_TRACE_THRESHOLD, tick - this.serverAngleWaitStartedTick + 1));
         return false;
      }
   }

   @Subscribe
   public void onMovementInput(MovementInputEvent event) {
      if (mc.player != null) {
         if (!BotSessionManager.getInstance().isContextSwapped()) {
            if (this.target != null) {
               WrappedMovementCorrection.correct(event, this.movementCorrection.isSelected(FOCUSED_CORRECTION_KEY) ? this.combatState[1] : CameraRotationHandler.getYaw());
            } else if (this.rotationController.isWithinAimDuration()) {
               WrappedMovementCorrection.correct(event, CameraRotationHandler.getYaw());
            }

            if (this.forwardSuppressionTicks > 0 && !this.isSprintModuleActive()) {
               this.forwardSuppressionTicks--;
               event.setForwardImpulse(0.0F);
               event.setForward(false);
            }
         }
      }
   }

   private boolean isWithinSelectionRange(LivingEntity candidate) {
      double maceFallRangeBonus = this.hasMaceInInventory() && this.fallHeightFromPeak() > MACE_FALL_RANGE_THRESHOLD ? MACE_FALL_RANGE_BONUS : 0.0;
      double baseRange = BASE_SELECTION_RANGE + this.extraRange.getValue();
      double motionRangeBonus = mc.player.getDeltaMovement().length() * MOTION_SELECTION_RANGE_SCALE + maceFallRangeBonus;
      double selectionRange = Math.min(baseRange + motionRangeBonus, Math.max(SELECTION_RANGE_CAP, baseRange));
      return sg.AuraCombatHelpers.isWithinRange((Entity)candidate, selectionRange);
   }

   private Optional<LivingEntity> findTarget(boolean allowOccludedTargets) {
      if (mc.level != null && mc.player != null) {
         Vec3 eyePosition = mc.player.getEyePosition();
         double visiblePointRange = BASE_VISIBLE_POINT_RANGE + this.extraRange.getValue();
         Comparator<LivingEntity> targetComparator;
         if (FallPrediction.isHoldingMace()) {
            Vec3 landingPosition = FallPrediction.predictLandingPosition(mc.player, mc.level).orElse(null);
            Vec3 landingEyePosition = landingPosition != null ? landingPosition.add(0.0, mc.player.getEyeHeight(), 0.0) : null;
            targetComparator = Comparator.<LivingEntity, Boolean>comparing(
                  candidate -> !sg.AuraCombatHelpers.hasVisiblePoint(eyePosition, candidate, visiblePointRange)
                     && (
                        landingEyePosition == null
                           || !sg.AuraCombatHelpers.hasVisiblePoint(landingEyePosition, candidate, visiblePointRange)
                     )
               )
               .thenComparing(candidate -> this.fallHeightFromPeak() > 1.0 && !this.hasArmor(candidate))
               .thenComparingDouble(sg.AuraCombatHelpers::distanceToBoxSquared);
         } else {
            targetComparator = switch ((String)this.targetPriority.getValue()) {
               case DISTANCE_PRIORITY_KEY -> Comparator.comparingDouble(sg.AuraCombatHelpers::distanceToBoxSquared);
               case HEALTH_PRIORITY_KEY -> Comparator.comparingDouble(sg.AuraCombatHelpers::effectiveHealth);
               default -> Comparator.comparingDouble(
                  candidate -> Math.acos(
                     Mth.clamp(
                        Vec3.directionFromRotation(mc.player.getXRot(), mc.player.getYRot())
                           .dot(candidate.getBoundingBox().getCenter().subtract(eyePosition).normalize()),
                        SMART_PRIORITY_MIN_COSINE,
                        1.0
                     )
                  )
               );
            };
         }

         Stream<LivingEntity> candidates = StreamSupport.stream(mc.level.entitiesForRendering().spliterator(), false)
            .filter(LivingEntity.class::isInstance)
            .map(LivingEntity.class::cast)
            .filter(candidate -> candidate != mc.player && candidate.isAlive())
            .filter(this::isWithinSelectionRange)
            .filter(this::isValidTarget);
         if (!allowOccludedTargets) {
            candidates = candidates.filter(
               candidate -> sg.AuraCombatHelpers.hasVisiblePoint(eyePosition, candidate, visiblePointRange)
            );
         }

         return candidates.min(targetComparator);
      } else {
         return Optional.empty();
      }
   }

   @Override
   protected void onEnabled() {
      this.randomizeNoiseParameters();
      if (this.targetTypes.getValue().isEmpty()) {
         this.targetTypes.toggle(ENABLE_PLAYER_TARGET);
         this.targetTypes.toggle(ENABLE_UNARMORED_TARGET);
      }

      this.rotationController.stopBackgroundUpdates();
      if (this.combatState[9] == UNINITIALIZED_BURST_LIMIT) {
         this.combatState[9] = (int)sg.RandomFloatRange.between(ENABLE_MIN_BURST_LIMIT, ENABLE_MAX_BURST_LIMIT);
      }

      super.onEnabled();
      this.combatState[8] = 2.0F;
      this.combatState[10] = 0.0F;
      this.combatState[11] = 0.0F;
      Arrays.fill(this.pitchHistory, mc.player != null ? mc.player.getXRot() : 0.0F);
      this.jumpPeakY = mc.player != null ? mc.player.getY() : 0.0;
      this.target = null;
      this.rotationNoise.randomizePhases();
      this.blockTapTask.reset();
   }

   private float adaptTurnStep(float currentAngle, float targetAngle, float maxStep, float axisScale) {
      float absoluteDelta = Math.abs(Mth.wrapDegrees(targetAngle - currentAngle));
      float minimumStep = this.minTurnStep * axisScale;
      float lowThreshold = this.lowTurnThreshold * axisScale;
      float highThreshold = this.highTurnThreshold * axisScale;
      if (absoluteDelta >= highThreshold) {
         return maxStep;
      } else {
         return absoluteDelta <= lowThreshold
            ? Math.min(minimumStep, maxStep)
            : Math.min(
               maxStep,
               minimumStep
                  + (maxStep - minimumStep)
                     * (absoluteDelta - lowThreshold)
                     / (highThreshold - lowThreshold)
            );
      }
   }

   private void recordDecision(String decision) {
      if (this.pendingDecision == null || !this.pendingDecision.equals(PRIORITY_ATTACK_DECISION)) {
         this.pendingDecision = decision;
      }
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.isSend()
         && !BotSessionManager.getInstance().isContextSwapped()
         && event.getPacket() instanceof ServerboundPlayerCommandPacket sprintCommand) {
         if (sprintCommand.getAction() == ServerboundPlayerCommandPacket.Action.START_SPRINTING) {
            this.serverSprinting = true;
            this.sprintStoppedTick = -1;
         } else if (sprintCommand.getAction() == ServerboundPlayerCommandPacket.Action.STOP_SPRINTING) {
            this.serverSprinting = false;
            this.sprintStoppedTick = currentTick();
         }
      }

      if (!event.isSend()) {
         if (event.isReceive() && soundTraceEnabled) {
            String soundName;
            String soundLocation;
            if (event.getPacket() instanceof ClientboundSoundPacket positionSound) {
               soundName = positionSound.getSound().value().location().toString();
               soundLocation = String.format(
                  Locale.ROOT, POSITION_SOUND_LOCATION_FORMAT, positionSound.getX(), positionSound.getY(), positionSound.getZ()
               );
            } else {
               if (!(event.getPacket() instanceof ClientboundSoundEntityPacket entitySound)) {
                  return;
               }

               soundName = entitySound.getSound().value().location().toString();
               soundLocation = "у сущности " + entitySound.getId();
            }

            long millisSinceAttack = (System.nanoTime() - lastAttackNanos) / NANOS_PER_MILLI;
            if (millisSinceAttack <= SOUND_TRACE_WINDOW_MILLIS) {
               System.out.println(String.format(Locale.ROOT, SOUND_TRACE_FORMAT, soundName, soundLocation, millisSinceAttack, lastAttackTrace));
            }
         }
      } else {
         if (event.getPacket() instanceof ServerboundPlayerCommandPacket playerCommand) {
            ServerboundPlayerCommandPacket.Action action = playerCommand.getAction();
            if (action == ServerboundPlayerCommandPacket.Action.START_SPRINTING
               || action == ServerboundPlayerCommandPacket.Action.STOP_SPRINTING) {
               System.out.println("[DTAura/пакет] " + action + " | тик " + currentTick());
            }
         } else if (event.getPacket() instanceof ServerboundInteractPacket) {
            System.out.println("[DTAura/пакет] УДАР УШЁЛ | тик " + currentTick());
         }
      }
   }

   private void updateAim() {
      Vec3 eyePosition = mc.player.getEyePosition();
      boolean allowOccludedAim = OCCLUDED_AIM_MODE.contains(OCCLUDED_AIM_EXPECTED_MODE) || !this.attackSuppressionConditions.isSelected(OCCLUDED_AIM_KEY);
      Vec3 aimDirection = sg.AuraCombatHelpers.aimDirection(eyePosition, this.target, AIM_DIRECTION_RANGE, allowOccludedAim);
      float targetYaw = aimDirection == Vec3.ZERO
         ? CameraRotationHandler.getYaw()
         : (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(aimDirection.z, aimDirection.x)) - AIM_YAW_OFFSET);
      float targetPitch = aimDirection == Vec3.ZERO
         ? CameraRotationHandler.getPitch()
         : (float)(-Math.toDegrees(Math.atan2(aimDirection.y, Math.hypot(aimDirection.x, aimDirection.z))));
      this.ledTargetYaw = targetYaw;
      this.ledTargetPitch = targetPitch;
      if (aimDirection != Vec3.ZERO) {
         Vec3 relativeTargetVelocity = new Vec3(
               this.target.getX() - this.target.xOld,
               this.target.getY() - this.target.yOld,
               this.target.getZ() - this.target.zOld
            )
            .subtract(mc.player.getDeltaMovement());
         if (this.velocityTarget != this.target) {
            this.smoothedRelativeTargetVelocity = relativeTargetVelocity;
            this.velocityTarget = this.target;
         } else {
            this.smoothedRelativeTargetVelocity = this.smoothedRelativeTargetVelocity.scale(OLD_RELATIVE_VELOCITY_WEIGHT).add(relativeTargetVelocity.scale(NEW_RELATIVE_VELOCITY_WEIGHT));
         }

         Vec3 leadOffset = this.smoothedRelativeTargetVelocity.scale(VELOCITY_LEAD_SCALE);
         if (leadOffset.length() > LEAD_OFFSET_LENGTH_LIMIT) {
            leadOffset = leadOffset.normalize().scale(CLAMPED_LEAD_OFFSET_LENGTH);
         }

         Vec3 ledDirection = aimDirection.add(leadOffset);
         this.ledTargetYaw = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(ledDirection.z, ledDirection.x)) - LED_YAW_OFFSET);
         this.ledTargetPitch = (float)(-Math.toDegrees(Math.atan2(ledDirection.y, Math.hypot(ledDirection.x, ledDirection.z))));
      }

      double targetDistanceSquared = sg.AuraCombatHelpers.distanceToBoxSquared(this.target);
      boolean followCamera = targetDistanceSquared < CAMERA_FOLLOW_MIN_DISTANCE_SQUARED
         || targetDistanceSquared < CAMERA_FOLLOW_CLOSE_DISTANCE_SQUARED
            && mc.player.getAttackStrengthScale(CAMERA_FOLLOW_COOLDOWN_PARTIAL_TICK) < this.requiredAttackStrength()
            && sg.AuraCombatHelpers.rayHitsTarget(mc.player.getYRot(), mc.player.getXRot(), CAMERA_FOLLOW_RAY_RANGE, this.target, !this.attackSuppressionConditions.isSelected(CAMERA_FOLLOW_OCCLUDED_KEY));
      if (followCamera) {
         targetYaw = mc.player.getYRot();
         targetPitch = mc.player.getXRot();
         this.ledTargetYaw = targetYaw;
         this.ledTargetPitch = targetPitch;
      }

      float yawStep = this.adaptTurnStep(mc.player.getYRot(), targetYaw, this.maxYawStep, 1.0F);
      float pitchStep = this.adaptTurnStep(mc.player.getXRot(), targetPitch, this.maxPitchStep, PITCH_TURN_AXIS_SCALE);
      targetYaw = softClampAngleStep(
         mc.player.getYRot(), targetYaw, Math.min(YAW_SOFT_CLAMP_MAX_KNEE, yawStep * YAW_SOFT_CLAMP_KNEE_SCALE), yawStep
      );
      targetPitch = softClampAngleStep(
         mc.player.getXRot(), targetPitch, Math.min(PITCH_SOFT_CLAMP_MAX_KNEE, pitchStep * PITCH_SOFT_CLAMP_KNEE_SCALE), pitchStep
      );
      this.ledTargetYaw = softClampAngleStep(mc.player.getYRot(), this.ledTargetYaw, Math.min(LED_YAW_SOFT_CLAMP_MAX_KNEE, yawStep * LED_YAW_SOFT_CLAMP_KNEE_SCALE), yawStep);
      this.ledTargetPitch = softClampAngleStep(mc.player.getXRot(), this.ledTargetPitch, Math.min(LED_PITCH_SOFT_CLAMP_MAX_KNEE, pitchStep * LED_PITCH_SOFT_CLAMP_KNEE_SCALE), pitchStep);
      this.aimingAtCamera = aimDirection == Vec3.ZERO;
      this.aimYaw = targetYaw;
      this.aimPitch = targetPitch;
      System.arraycopy(this.pitchHistory, 0, this.pitchHistory, 1, 29);
      this.pitchHistory[0] = targetPitch;
      if (!this.itemUseCameraFollowing
         && this.target != null
         && this.ticksSinceAttack >= 2
         && (sg.AuraCombatHelpers.effectiveHealth(this.target) > SYNTHETIC_SWING_HEALTH_THRESHOLD || this.combatState[2] > SYNTHETIC_SWING_COUNTER_HEALTH_EXEMPTION)
         && this.combatState[2] >= SYNTHETIC_SWING_MIN_COUNTER
         && (this.ticksSinceAttack == 4 || Math.random() > SYNTHETIC_SWING_CHANCE_THRESHOLD)
         && (!this.requireMissForSyntheticSwing || !sg.AuraCombatHelpers.rayHitsTarget(mc.player.getYRot(), mc.player.getXRot(), SYNTHETIC_SWING_GUARD_RAY_RANGE, this.target, false))) {
         this.syntheticSwingInProgress = true;

         try {
            if (!sg.AuraCombatHelpers.rayHitsTarget(mc.player.getYRot(), mc.player.getXRot(), SYNTHETIC_SWING_RAY_RANGE, this.target, false)) {
               mc.startAttack();
               mc.player.resetAttackStrengthTicker();
            }
         } finally {
            this.syntheticSwingInProgress = false;
         }

         if (Math.random() > SYNTHETIC_SWING_GUARD_TOGGLE_THRESHOLD) {
            this.requireMissForSyntheticSwing = !this.requireMissForSyntheticSwing;
         }

         this.combatState[2] = (int)sg.RandomFloatRange.between(MIN_RESET_HIT_CYCLE_COUNTER, MAX_RESET_HIT_CYCLE_COUNTER);
      }

      boolean useOrInventoryBlocking = this.attackSuppressionConditions.isSelected(ITEM_USE_CAMERA_FOLLOW_KEY) && mc.player.isUsingItem() && mc.player.getUseItemRemainingTicks() > 0 && this.ticksSinceAttack >= 8
         || this.isInventoryBlockingAttack();
      if (this.combatState[3] <= 0.0F && this.canAttack() || sg.AuraCombatHelpers.shouldWaitForLanding(this.ticksSinceAttack, this.target, useOrInventoryBlocking)) {
         this.combatState[3] = 1.0F;
      }

      float attackStrength = mc.player.getAttackStrengthScale(BLOCK_TAP_COOLDOWN_PARTIAL_TICK);
      boolean blockTapActive = !this.itemUseCameraFollowing && this.blockTapTask.tick(7, 15, attackStrength);
      if (!blockTapActive && !BLOCK_TAP_ROTATION_MODE.contains(BLOCK_TAP_EXCLUDED_ROTATION_MODE) && this.hasMaceInInventory()) {
         float tickTime = mc.player.tickCount + partialTick();
         float jitter = (float)(
               (
                     Math.sin(tickTime * BLOCK_TAP_FIRST_JITTER_FREQUENCY) * BLOCK_TAP_FIRST_JITTER_AMPLITUDE
                        + Math.sin(tickTime * BLOCK_TAP_SECOND_JITTER_FREQUENCY + BLOCK_TAP_SECOND_JITTER_PHASE) * BLOCK_TAP_SECOND_JITTER_AMPLITUDE
                        + Math.sin(tickTime * BLOCK_TAP_THIRD_JITTER_FREQUENCY + BLOCK_TAP_THIRD_JITTER_PHASE) * BLOCK_TAP_THIRD_JITTER_AMPLITUDE
                  )
                  * BLOCK_TAP_JITTER_SCALE
            )
            / BLOCK_TAP_NOISE_TICKS_DIVISOR;
         float interpolatedYaw = sg.AuraCombatHelpers.interpolateAngle(mc.player.getYRot(), targetYaw, BLOCK_TAP_YAW_INTERPOLATION);
         float interpolatedPitch = sg.AuraCombatHelpers.interpolateAngle(mc.player.getXRot(), targetPitch, BLOCK_TAP_PITCH_INTERPOLATION);
         this.rotationController
            .requestAim(
               new Rotation(interpolatedYaw + jitter, interpolatedPitch + jitter),
               BLOCK_TAP_ROTATION_SPEED,
               1,
               2
            );
      }

      if (blockTapActive) {
         this.aimWithRotationNoise(this.blockTapTask.getTargetYaw(), this.blockTapTask.getTargetPitch());
      } else if (!ClientWorldUtils.matchesFunTimeTabContext()) {
         this.aimDirectly(targetYaw, targetPitch);
      } else {
         switch (ROTATION_MODE) {
            case FUN_TIME_ROTATION_OPTION:
            case FUN_TIME_FOV_ROTATION_OPTION:
               this.aimFunTime(targetYaw, targetPitch);
               break;
            case LEGIT_ROTATION_OPTION:
               this.aimLegit(targetYaw, targetPitch);
               break;
            case HUMANLIKE_ROTATION_OPTION:
               this.aimHumanlike(targetYaw, targetPitch);
         }
      }

      System.out
         .println(String.format(Locale.ROOT, ROTATION_TRACE_FORMAT, mc.player.tickCount, mc.player.getYRot(), mc.player.getXRot(), this.combatState[3] >= 0.0F, mc.player.onGround()));
      this.combatState[3]--;
      this.combatState[5]--;
      this.combatState[8]--;
      this.combatState[1] = (float)Mth.wrapDegrees(
         Math.toDegrees(Math.atan2(this.target.getZ() - mc.player.getZ(), this.target.getX() - mc.player.getX())) - TARGET_BEARING_YAW_OFFSET
      );
   }

   private void aimHumanlike(float targetYaw, float targetPitch) {
      float tickTime = mc.player.tickCount + partialTick();
      float noiseAmplitude = HUMANLIKE_NOISE_SCALE * sg.RotationNoise.getAttackEnvelope(mc.player.getAttackStrengthScale(HUMANLIKE_COOLDOWN_PARTIAL_TICK));
      this.aimWithRotationNoise(
         targetYaw + this.rotationNoise.sampleYaw(tickTime, noiseAmplitude),
         targetPitch + this.rotationNoise.samplePitch(tickTime, noiseAmplitude)
      );
   }

   private void recordTargetHit(Entity hitEntity) {
      if (hitEntity == this.target) {
         this.combatState[3] = 0.0F;
         this.blockTapTask.recordHit();
         this.rotationNoise.dampVelocity();
         this.ticksSinceAttack = 0;
         this.combatState[5] = sg.RandomFloatRange.between(MANUAL_HIT_MIN_NOISE_TICKS, MANUAL_HIT_MAX_NOISE_TICKS);
         this.combatState[9] = (int)sg.RandomFloatRange.between(MANUAL_HIT_MIN_BURST_LIMIT, MANUAL_HIT_MAX_BURST_LIMIT);
         if (this.combatState[2] == UNINITIALIZED_MANUAL_HIT_COUNTER) {
            this.combatState[4] = (int)sg.RandomFloatRange.between(Ша, Шо);
         }

         this.combatState[2]++;
      }
   }

   public static void notifyManualAttack(Entity hitEntity) {
      try {
         KillAura aura = INSTANCE.get();
         if (aura != null && !aura.syntheticSwingInProgress && aura.isActiveForCurrentSession()) {
            aura.recordTargetHit(hitEntity);
         }
      } catch (Throwable notificationFailure) {
      }
   }

   private boolean hasMaceInInventory() {
      for (int slotIndex = 0; slotIndex < 36; slotIndex++) {
         if (mc.player.getInventory().getItem(slotIndex).is(Items.MACE)) {
            return true;
         }
      }

      return false;
   }

   public static boolean shouldSuppressJump() {
      if (BotSessionManager.getInstance().isContextSwapped()) {
         return false;
      }

      KillAura aura = INSTANCE.get();
      return aura != null && aura.isActiveForCurrentSession() ? aura.shouldHoldJumpUntilCooldown() : false;
   }

   public static boolean consumeSprintSuppression() {
      if (BotSessionManager.getInstance().isContextSwapped()) {
         return false;
      } else {
         KillAura aura = INSTANCE.get();
         if (aura == null || aura.forwardSuppressionTicks <= 0) {
            return false;
         } else if (aura.isActiveForCurrentSession() && aura.isSprintModuleActive()) {
            aura.forwardSuppressionTicks--;
            return true;
         } else {
            return false;
         }
      }
   }

   @Subscribe
   public void onMotion(MotionEvent event) {
      this.serverYaw = event.getYaw();
      this.serverPitch = event.getPitch();
   }

   private void aimFunTime(float targetYaw, float targetPitch) {
      float tickTime = mc.player.tickCount + partialTick();
      float yawNoise = (float)(
         Math.sin(tickTime * this.firstYawNoiseFrequency + this.firstYawNoisePhase) * this.firstYawNoiseAmplitude
            + Math.sin(tickTime * this.secondYawNoiseFrequency + this.secondYawNoisePhase) * this.secondYawNoiseAmplitude
      );
      float pitchNoise = (float)(
         Math.cos(tickTime * this.firstPitchNoiseFrequency + this.firstPitchNoisePhase) * this.firstPitchNoiseAmplitude
            + Math.cos(tickTime * this.secondPitchNoiseFrequency + this.secondPitchNoisePhase) * this.secondPitchNoiseAmplitude
      );
      boolean aimWindowActive = this.combatState[3] >= 0.0F;
      float effectiveTargetYaw = aimWindowActive ? this.ledTargetYaw : targetYaw;
      float effectiveTargetPitch = aimWindowActive ? this.ledTargetPitch : targetPitch;
      float minInterpolation = aimWindowActive ? FUN_TIME_MIN_WINDOW_INTERPOLATION : FUN_TIME_MIN_IDLE_INTERPOLATION;
      float interpolatedPitch = sg.AuraCombatHelpers.interpolateAngle(
         mc.player.getXRot(),
         (aimWindowActive ? effectiveTargetPitch : this.pitchHistory[Mth.clamp(10 - this.ticksSinceAttack, 0, 29)]) + pitchNoise * FUN_TIME_PITCH_NOISE_SCALE,
         sg.RandomFloatRange.between(minInterpolation, aimWindowActive ? FUN_TIME_MAX_WINDOW_PITCH_INTERPOLATION : FUN_TIME_MAX_IDLE_PITCH_INTERPOLATION)
      );
      float interpolatedYaw = sg.AuraCombatHelpers.interpolateAngle(
         mc.player.getYRot(),
         effectiveTargetYaw + yawNoise,
         sg.RandomFloatRange.between(minInterpolation, aimWindowActive ? FUN_TIME_MAX_WINDOW_YAW_INTERPOLATION : FUN_TIME_MAX_IDLE_YAW_INTERPOLATION)
      );
      if (aimWindowActive) {
         if (!sg.AuraCombatHelpers.rayHitsTarget(mc.player.getYRot(), mc.player.getXRot(), FUN_TIME_CURRENT_RAY_RANGE, this.target, true) && this.combatState[8] <= 0.0F) {
            interpolatedYaw = effectiveTargetYaw;
         }

         if (!sg.AuraCombatHelpers.rayHitsTarget(effectiveTargetYaw, interpolatedPitch, FUN_TIME_TARGET_RAY_RANGE, this.target, true) && this.combatState[8] <= 0.0F) {
            interpolatedPitch = effectiveTargetPitch;
         }

         if (!sg.AuraCombatHelpers.rayHitsTarget(
               mc.player.getYRot() + yawNoise, mc.player.getYRot() + pitchNoise, FUN_TIME_NOISE_RAY_RANGE, this.target, true
            )
            && sg.AuraCombatHelpers.rayHitsTarget(mc.player.getYRot(), mc.player.getXRot(), FUN_TIME_NOISE_CURRENT_RAY_RANGE, this.target, true)) {
            yawNoise = Mth.clamp(yawNoise, FUN_TIME_MIN_YAW_NOISE_CLAMP, FUN_TIME_MAX_YAW_NOISE_CLAMP);
            pitchNoise = Mth.clamp(pitchNoise, FUN_TIME_MIN_PITCH_NOISE_CLAMP, FUN_TIME_MAX_PITCH_NOISE_CLAMP);
         }
      }

      if (this.ticksSinceAttack <= 4 && this.combatState[2] % 2.0F == 0.0F) {
         interpolatedYaw = mc.player.getYRot();
      }

      this.rotationController
         .requestAim(
            new Rotation(
               interpolatedYaw + yawNoise,
               (FUN_TIME_PITCH_MODE.equals(FUN_TIME_PITCH_EXPECTED_MODE) ? interpolatedPitch : CameraRotationHandler.getPitch()) + pitchNoise
            ),
            FUN_TIME_ROTATION_SPEED,
            1,
            1
         );
   }

   private boolean shouldPrepareSprintStop() {
      if (!SPRINT_PREPARATION_KEY_MODE.equals(SPRINT_PREPARATION_MODE) && this.target != null && mc.player != null) {
         if (mc.player.getAttackStrengthScale(SPRINT_PREPARATION_COOLDOWN_PARTIAL_TICK) < this.requiredAttackStrength()) {
            return false;
         }

         if (!sg.AuraCombatHelpers.isWithinRange((Entity)this.target, SPRINT_PREPARATION_RANGE)) {
            return false;
         }

         if (this.criticalHitsOnly.getValue() && sg.AuraCombatHelpers.canCriticalHit()) {
            if (this.smartCriticals.getValue() && mc.player.onGround() && !mc.player.input.keyPresses.jump()) {
               return true;
            }

            if (mc.player.onGround()) {
               return false;
            }

            double predictedVerticalVelocity = mc.player.getDeltaMovement().y;

            for (int ticksAhead = 0; ticksAhead < 2; ticksAhead++) {
               if (predictedVerticalVelocity <= 0.0) {
                  return true;
               }

               predictedVerticalVelocity = (predictedVerticalVelocity - SPRINT_PREPARATION_GRAVITY) * SPRINT_PREPARATION_VERTICAL_DRAG;
            }

            return predictedVerticalVelocity <= 0.0;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private static float softClampAngleStep(float currentAngle, float targetAngle, float knee, float maxStep) {
      float delta = Mth.wrapDegrees(targetAngle - currentAngle);
      float absoluteDelta = Math.abs(delta);
      if (absoluteDelta > knee) {
         float excessOverKnee = absoluteDelta - knee;
         float softRange = maxStep - knee;
         absoluteDelta = knee
            + softRange * excessOverKnee / (excessOverKnee + softRange);
      }

      return currentAngle + Math.copySign(absoluteDelta, delta);
   }

   public boolean canAttack(boolean checkServerAngle) {
      if (this.attackSuppressionConditions.isSelected(CAN_ATTACK_EATING_KEY) && mc.player.isUsingItem() && mc.player.getUseItemRemainingTicks() > 0 && this.ticksSinceAttack >= 8) {
         this.ticksSinceAttack = 8;
         this.recordDecision(DECISION_EATING);
         return false;
      }

      if (this.isInventoryBlockingAttack()) {
         this.recordDecision(DECISION_INVENTORY_OPEN);
         return false;
      }

      if (!sg.AuraCombatHelpers.canReachClosestPoint(this.target, CAN_ATTACK_REACH_RANGE)) {
         this.recordDecision(DECISION_OUT_OF_RANGE);
         return false;
      }

      double fallHeight = this.fallHeightFromPeak();
      if (fallHeight > MACE_FALL_COOLDOWN_THRESHOLD) {
         if (mc.player.getCooldowns().isOnCooldown(mc.player.getMainHandItem()) || this.ticksSinceAttack < 10 || this.isTargetInHurtCooldown()) {
            this.recordDecision(DECISION_MACE_COOLDOWN);
            return false;
         }
      } else if (FallPrediction.isHoldingMace()) {
         if (mc.player.getCooldowns().isOnCooldown(mc.player.getMainHandItem()) || mc.player.getAttackStrengthScale(MACE_COOLDOWN_PARTIAL_TICK) < MACE_MIN_ATTACK_STRENGTH) {
            this.recordDecision(DECISION_ITEM_COOLDOWN);
            return false;
         }
      } else if (mc.player.getAttackStrengthScale(CAN_ATTACK_COOLDOWN_PARTIAL_TICK) < this.requiredAttackStrength() || this.ticksSinceAttack < 10) {
         this.recordDecision(DECISION_ATTACK_COOLDOWN);
         return false;
      }

      if (this.criticalHitsOnly.getValue()) {
         boolean criticalAllowed = sg.AuraCombatHelpers.isFallingForCritical(fallHeight)
            || this.smartCriticals.getValue() && mc.player.onGround() && !mc.player.input.keyPresses.jump()
            || !sg.AuraCombatHelpers.canCriticalHit();
         if (!criticalAllowed) {
            this.recordDecision(DECISION_NO_CRITICAL);
            return false;
         }

         if (sg.AuraCombatHelpers.isFallingForCritical(fallHeight) && !this.willLandNextTick) {
            if (!this.criticalDelaySelected && sg.RandomFloatRange.between(0.0F, 1.0F) < CRITICAL_DELAY_CHANCE) {
               this.criticalDelaySelected = true;
               this.criticalDelayTick = mc.player.tickCount;
            }

            if (mc.player.tickCount == this.criticalDelayTick) {
               this.recordDecision(DECISION_CRITICAL_DELAY);
               return false;
            }
         }
      }

      return !checkServerAngle || this.isServerAngleReady();
   }

   private static int currentTick() {
      return mc.player == null ? -1 : mc.player.tickCount;
   }

   public double fallHeightFromPeak() {
      return mc.player != null && !mc.player.onGround() ? Math.max(0.0, this.jumpPeakY - mc.player.getY()) : 0.0;
   }

   private void captureAttackTrace() {
      if (mc.player != null && this.target != null) {
         lastAttackNanos = System.nanoTime();
         soundTraceEnabled = true;
         lastAttackTrace = String.format(
            Locale.ROOT,
            ATTACK_TRACE_FORMAT,
            mc.player.tickCount,
            this.target.getName().getString(),
            Math.sqrt(sg.AuraCombatHelpers.distanceToBoxSquared(this.target)),
            mc.player.getAttackStrengthScale(ATTACK_TRACE_PARTIAL_TICK),
            this.fallHeightFromPeak(),
            mc.player.onGround() ? TRACE_ON_GROUND_YES : TRACE_ON_GROUND_NO,
            mc.player.isSprinting() ? TRACE_SPRINT_YES : (this.serverSprinting ? TRACE_SERVER_SPRINT_YES : TRACE_SPRINT_NO),
            sg.AuraCombatHelpers.canCriticalHit() ? TRACE_CRITICAL_YES : TRACE_CRITICAL_NO,
            mc.player.getYRot(),
            mc.player.getXRot(),
            sg.AuraCombatHelpers.rayHitsTarget(mc.player.getYRot(), mc.player.getXRot(), ATTACK_TRACE_CLIENT_RAY_RANGE, this.target, true) ? TRACE_CLIENT_RAY_HIT : TRACE_CLIENT_RAY_MISS,
            this.serverYaw,
            this.serverPitch,
            sg.AuraCombatHelpers.rayHitsTarget(this.serverYaw, this.serverPitch, ATTACK_TRACE_SERVER_RAY_RANGE, this.target, true) ? TRACE_SERVER_RAY_HIT : TRACE_SERVER_RAY_MISS
         );
         System.out.println("[DTAura/удар] " + lastAttackTrace);
      }
   }

   private boolean shouldWaitForAimTransit() {
      if (this.target == null || mc.player == null) {
         this.aimTransitWaitStartedTick = -1;
         return false;
      }

      if (this.criticalHitsOnly.getValue() && this.willLandNextTick && sg.AuraCombatHelpers.isFallingForCritical(this.fallHeightFromPeak())) {
         this.aimTransitWaitStartedTick = -1;
         return false;
      }

      if (sg.AuraCombatHelpers.rayHitsTarget(this.serverYaw, this.serverPitch, AIM_TRANSIT_RAY_RANGE, this.target, true)) {
         this.aimTransitWaitStartedTick = -1;
         return false;
      }

      float serverYawDelta = Math.abs(Mth.wrapDegrees(mc.player.getYRot() - this.serverYaw));
      float serverPitchDelta = Math.abs(mc.player.getXRot() - this.serverPitch);
      int tick = mc.player.tickCount;
      if (this.aimTransitWaitStartedTick < 0) {
         this.aimTransitWaitStartedTick = tick;
      }

      if (tick - this.aimTransitWaitStartedTick >= 2) {
         this.aimTransitWaitStartedTick = -1;
         return false;
      } else {
         System.out.println(String.format(Locale.ROOT, AIM_TRANSIT_TRACE_FORMAT, serverYawDelta, serverPitchDelta, tick - this.aimTransitWaitStartedTick + 1));
         return true;
      }
   }

   private void logPendingDecision() {
      String decision = this.pendingDecision;
      this.pendingDecision = null;
      if (decision != null && mc.player != null) {
         long now = System.currentTimeMillis();
         if (!decision.equals(this.lastLoggedDecision) || now - this.lastDecisionLogAt >= DECISION_REPEAT_INTERVAL_MILLIS) {
            this.lastLoggedDecision = decision;
            this.lastDecisionLogAt = now;
            double targetDistance = this.target == null ? TRACE_ABSENT_TARGET_DISTANCE : Math.sqrt(sg.AuraCombatHelpers.distanceToBoxSquared(this.target));
            float aimYawDelta = this.target == null ? 0.0F : Mth.wrapDegrees(mc.player.getYRot() - this.aimYaw);
            float aimPitchDelta = this.target == null ? 0.0F : mc.player.getXRot() - this.aimPitch;
            System.out
               .println(
                  String.format(
                     Locale.ROOT,
                     DECISION_TRACE_FORMAT,
                     decision,
                     mc.player.getAttackStrengthScale(DECISION_TRACE_PARTIAL_TICK),
                     this.ticksSinceAttack,
                     targetDistance,
                     this.aimingAtCamera ? TRACE_CAMERA_AIM : TRACE_TARGET_AIM,
                     aimYawDelta,
                     aimPitchDelta,
                     this.fallHeightFromPeak(),
                     mc.player.onGround(),
                     mc.player.isSprinting(),
                     this.target != null && sg.AuraCombatHelpers.rayHitsTarget(mc.player.getYRot(), mc.player.getXRot(), DECISION_TRACE_RAY_RANGE, this.target, !this.attackSuppressionConditions.isSelected(DECISION_TRACE_OCCLUDED_KEY))
                  )
               );
         }
      }
   }

   private void randomizeTurnParameters() {
      this.maxYawStep = sg.RandomFloatRange.between(MIN_MAX_YAW_STEP, MAX_MAX_YAW_STEP);
      this.maxPitchStep = sg.RandomFloatRange.between(MIN_MAX_PITCH_STEP, MAX_MAX_PITCH_STEP);
      this.minTurnStep = sg.RandomFloatRange.between(MIN_MIN_TURN_STEP, MAX_MIN_TURN_STEP);
      this.lowTurnThreshold = sg.RandomFloatRange.between(MIN_LOW_TURN_THRESHOLD, MAX_LOW_TURN_THRESHOLD);
      this.highTurnThreshold = sg.RandomFloatRange.between(MIN_HIGH_TURN_THRESHOLD, MAX_HIGH_TURN_THRESHOLD);
      this.criticalDelaySelected = false;
      this.criticalDelayTick = -1;
      this.cooldownThresholdOffset = sg.RandomFloatRange.between(0.0F, 1.0F) < COOLDOWN_OFFSET_CHANCE ? COOLDOWN_THRESHOLD_OFFSET : 0.0F;
      this.attacksSinceSprintPauseArm++;
      this.preAttackSprintPauseArmed = this.attacksSinceSprintPauseArm >= 8 && sg.RandomFloatRange.between(0.0F, 1.0F) < SPRINT_PAUSE_ARM_CHANCE;
      if (this.preAttackSprintPauseArmed) {
         this.attacksSinceSprintPauseArm = 0;
      }
   }

   private boolean shouldHoldJumpUntilCooldown() {
      if (mc.player != null
         && this.criticalHitsOnly.getValue()
         && mc.player.onGround()
         && mc.player.input.keyPresses.jump()
         && this.target != null
         && sg.AuraCombatHelpers.isWithinRange((Entity)this.target, JUMP_HOLD_RANGE)
         && sg.AuraCombatHelpers.canCriticalHit()) {
         int ticksToCooldown = 0;

         while (ticksToCooldown <= 8 && mc.player.getAttackStrengthScale(JUMP_HOLD_COOLDOWN_PARTIAL_TICK + ticksToCooldown) < this.requiredAttackStrength()) {
            ticksToCooldown++;
         }

         if (ticksToCooldown > 8 && this.jumpSuppressionTicks < 4) {
            this.jumpSuppressionTicks++;
            System.out.println(String.format(Locale.ROOT, JUMP_HOLD_TRACE_FORMAT, this.jumpSuppressionTicks, 8, Math.sqrt(sg.AuraCombatHelpers.distanceToBoxSquared(this.target))));
            return true;
         } else {
            this.jumpSuppressionTicks = 0;
            return false;
         }
      } else {
         this.jumpSuppressionTicks = 0;
         return false;
      }
   }
}
