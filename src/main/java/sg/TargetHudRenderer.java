package sg;

public final class TargetHudRenderer {
   public static final float К7 = 41.0F;
   private static final float Кщ = 26.0F;
   private static final float КЖ = 2.5F;
   private static final float КЩ = 7.0F;
   private static final float Кl = 3.0F;
   private static final float КВ = 70.0F;
   private static final long рэ = 280L;
   private static final long р1 = 300L;
   private static final int ей = -14275;
   private static final long рО = 520L;
   private static final float К9 = 7.0F;
   private static final String Йы = "Убит";
   private static final long рз = 900L;
   private static final float Кх = 15.0F;
   private static final int ев = 5;
   private static final int еФ = 40;
   private static final float КЫ = 4.5F;
   private static final int еш = -38328;
   private static final int еж = -7540134;
   private static final int еI = -218969780;
   private final sg.SpringFloatAnimation widthAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_260MS);
   private final sg.SpringFloatAnimation healthAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS);
   private final sg.SpringFloatAnimation damageTrailAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_600MS);
   private final sg.SpringFloatAnimation absorptionAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS);
   private final sg.SpringFloatAnimation skinSwapAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 1.0F);
   private sg.AnimatedTabularText healthNumberText = new sg.AnimatedTabularText();
   private long targetChangedMillis;
   private static final long рЗ = 700L;
   private final sg.UiTextTransition nameTransition;
   private final sg.SpringFloatAnimation[] itemVisibilityAnimations;
   private final Object[] currentItems;
   private final Object[] currentItemKeys;
   private final Object[] previousItems;
   private final long[] itemSwapStartedMillis;
   private static final long рЮ = 240L;
   private final sg.SpringFloatAnimation popVisibilityAnimation;
   private final sg.SpringFloatAnimation popPulseAnimation;
   private sg.AnimatedTabularText popNumberText;
   private final sg.SpringFloatAnimation deathAnimation;
   private final sg.SpringFloatAnimation deathIconAnimation;
   private Object currentSkin;
   private Object previousSkin;
   private float previousHealth;
   private long hurtStartedMillis;
   private final sg.SpringFloatAnimation hurtPulseAnimation;
   private final String[] floatingHealthTexts;
   private final int[] floatingHealthColors;
   private final long[] floatingHealthStartedMillis;
   private final float[] floatingHealthHorizontalOffsets;
   private final float[] floatingHealthScales;
   private final sg.SpringFloatAnimation[] floatingHealthStackAnimations;
   private int nextFloatingHealthIndex;
   private float previousCombinedHealth;
   private String previousTargetName;
   private long lastRenderMillis;
   private int previousPopCount;
   private long popStartedMillis;
   private long killStartedMillis;
   private boolean previousDead;
   private Object lastTotem;
   private final float[] particleVelocityX;
   private final float[] particleVelocityY;
   private final long[] particleStartedMillis;
   private final float[] particleLifetimeMillis;
   private final float[] particleSizes;
   private final int[] particleColors;
   private final float[] particleGravity;
   private int nextParticleIndex;
   private boolean particlesEnabled;
   private float previousReveal;
   private float previousAlpha;
   private float previousBlur;
   private boolean usingReveal;
   private static final long INITIAL_TARGET_CHANGED_MILLIS = -4611686018427387904L;
   private static final float INITIAL_PREVIOUS_HEALTH = -1.0F;
   private static final long INITIAL_HURT_STARTED_MILLIS = -4611686018427387904L;
   private static final float INITIAL_COMBINED_HEALTH = -1.0F;
   private static final long INITIAL_LAST_RENDER_MILLIS = -4611686018427387904L;
   private static final long INITIAL_POP_STARTED_MILLIS = -4611686018427387904L;
   private static final long INITIAL_KILL_STARTED_MILLIS = -4611686018427387904L;
   private static final float REVEAL_SCALE_CENTER_Y = 20.5F;
   private static final float REVEAL_BASE_SCALE = 0.94F;
   private static final float REVEAL_PROGRESS_SCALE = 0.06F;
   private static final float REVEAL_CLIP_HEIGHT = 41.0F;
   private static final float REVEAL_BLUR_GAIN = 3.0F;
   private static final float RESTORED_REVEAL_CLIP_HEIGHT = 41.0F;
   private static final long TARGET_CONTINUITY_MILLIS = 1000L;
   private static final int POP_PARTICLE_SECONDARY_COLOR = -7540134;
   private static final float POP_PARTICLE_MINIMUM_SPEED = 70.0F;
   private static final float POP_PARTICLE_MAXIMUM_SPEED = 140.0F;
   private static final float POP_PARTICLE_UPWARD_SPEED = 40.0F;
   private static final float POP_PARTICLE_GRAVITY = 160.0F;
   private static final float POP_PARTICLE_SIZE = 2.5F;
   private static final int KILL_PARTICLE_SECONDARY_COLOR = -42414;
   private static final float KILL_PARTICLE_MINIMUM_SPEED = 70.0F;
   private static final float KILL_PARTICLE_MAXIMUM_SPEED = 150.0F;
   private static final float KILL_PARTICLE_UPWARD_SPEED = 20.0F;
   private static final float KILL_PARTICLE_GRAVITY = 110.0F;
   private static final float KILL_PARTICLE_SIZE = 2.6F;
   private static final float HEALTH_NUMBER_MEASURE_SIZE = 6.2F;
   private static final float HEALTH_NUMBER_LABEL_GAP = 1.5F;
   private static final String HEALTH_SUFFIX_TEXT = "hp";
   private static final float HEALTH_SUFFIX_MEASURE_SIZE = 6.2F;
   private static final float HEALTH_ICON_MEASURE_SIZE = 6.8F;
   private static final float HEALTH_LABEL_TRAILING_GAP = 3.0F;
   private static final float NAME_MEASURE_TEXT_SIZE = 6.2F;
   private static final float POP_ITEM_MEASURE_SIZE = 9.0F;
   private static final String POP_MULTIPLY_SYMBOL = "×";
   private static final float POP_MULTIPLY_MEASURE_SIZE = 6.2F;
   private static final float POP_SYMBOL_NUMBER_GAP = 0.5F;
   private static final float POP_NUMBER_MEASURE_SIZE = 6.2F;
   private static final float EQUIPMENT_BASE_WIDTH = 57.0F;
   private static final float EQUIPMENT_POP_GAP = 10.0F;
   private static final float MINIMUM_CONTENT_WIDTH = 70.0F;
   private static final float NAME_STATUS_GAP = 10.0F;
   private static final float CONTENT_WIDTH_PADDING = 12.0F;
   private static final float MINIMUM_WIDGET_WIDTH = 100.0F;
   private static final float FACE_CONTENT_WIDTH = 38.0F;
   private static final float HURT_HEALTH_DROP_THRESHOLD = 0.4F;
   private static final long POP_HURT_PARTICLE_EXCLUSION_MILLIS = 60L;
   private static final int HURT_PARTICLE_SECONDARY_COLOR = -38328;
   private static final float HURT_PARTICLE_MINIMUM_SPEED = 60.0F;
   private static final float HURT_PARTICLE_MAXIMUM_SPEED = 130.0F;
   private static final float HURT_PARTICLE_UPWARD_SPEED = 20.0F;
   private static final float HURT_PARTICLE_GRAVITY = 120.0F;
   private static final float HURT_PARTICLE_SIZE = 2.4F;
   private static final float FLOATING_DAMAGE_THRESHOLD = -0.4F;
   private static final int DAMAGE_TEXT_COLOR = -42414;
   private static final float FLOATING_HEAL_THRESHOLD = 0.5F;
   private static final int HEAL_TEXT_COLOR = -11740828;
   private static final float POP_FLASH_DURATION_MILLIS = 520.0F;
   private static final float HURT_FLASH_DURATION_MILLIS = 280.0F;
   private static final float BACKGROUND_HEIGHT = 41.0F;
   private static final float POP_OUTLINE_VISIBILITY_THRESHOLD = 0.01F;
   private static final float POP_OUTLINE_HEIGHT = 41.0F;
   private static final float POP_OUTLINE_RADIUS = 8.0F;
   private static final float POP_OUTLINE_THICKNESS = 1.5F;
   private static final float POP_OUTLINE_ALPHA = 0.9F;
   private static final float KILL_FLASH_DURATION_MILLIS = 520.0F;
   private static final float KILL_OUTLINE_VISIBILITY_THRESHOLD = 0.01F;
   private static final float KILL_OUTLINE_HEIGHT = 41.0F;
   private static final float KILL_OUTLINE_RADIUS = 8.0F;
   private static final float KILL_OUTLINE_THICKNESS = 1.5F;
   private static final int KILL_OUTLINE_COLOR = -42414;
   private static final float KILL_OUTLINE_ALPHA = 0.9F;
   private static final float FACE_X_INSET = 4.0F;
   private static final float FACE_Y_INSET = 4.0F;
   private static final float DEAD_FACE_X_INSET = 4.0F;
   private static final float DEAD_FACE_Y_INSET = 4.0F;
   private static final float CONTENT_X_INSET = 4.0F;
   private static final float FACE_WIDTH_FOR_CONTENT = 26.0F;
   private static final float FACE_CONTENT_GAP = 4.0F;
   private static final float CONTENT_Y_INSET = 4.0F;
   private static final float CONTENT_RIGHT_INSET = 8.0F;
   private static final float CONTENT_FACE_WIDTH = 26.0F;
   private static final float CONTENT_END_INSET = 4.0F;
   private static final float CONTENT_HEIGHT = 26.0F;
   private static final float NAME_TEXT_CENTER_Y = 8.5F;
   private static final float NAME_TEXT_SLANT = 0.012F;
   private static final float STATUS_RIGHT_INSET = 6.0F;
   private static final float NAME_X_INSET = 6.0F;
   private static final float NAME_BASELINE_TEXT_SIZE = 6.2F;
   private static final float NAME_TEXT_SIZE = 6.2F;
   private static final float NAME_TRANSITION_SLIDE_DISTANCE = 10.0F;
   private static final float HEALTH_DEATH_FADE_PROGRESS = 0.45F;
   private static final float HEALTH_VISIBILITY_THRESHOLD = 0.004F;
   private static final String HP_SUFFIX_MEASURE_TEXT = "hp";
   private static final float HP_SUFFIX_MEASURE_SIZE = 6.2F;
   private static final String HP_SUFFIX_RENDER_TEXT = "hp";
   private static final float HP_SUFFIX_RENDER_SIZE = 6.2F;
   private static final int HP_SUFFIX_COLOR = -4210752;
   private static final float HEALTH_NUMBER_SLANT = 0.018F;
   private static final float HEALTH_NUMBER_RENDER_SIZE = 6.2F;
   private static final float HP_SUFFIX_NUMBER_GAP = 1.5F;
   private static final float HEALTH_NUMBER_BASELINE_SIZE = 6.2F;
   private static final float HEALTH_DIGITS_TEXT_SIZE = 6.2F;
   private static final float HEALTH_ICON_SIZE = 6.8F;
   private static final float HEALTH_ICON_HURT_SCALE_GAIN = 0.35F;
   private static final float HEALTH_ICON_NUMBER_GAP = 1.5F;
   private static final float HEALTH_ICON_SUFFIX_GAP = 3.0F;
   private static final int HEALTH_ICON_HURT_COLOR = -42414;
   private static final float HEALTH_ICON_HURT_COLOR_WEIGHT = 0.5F;
   private static final float FLOATING_HEALTH_SUFFIX_GAP = 1.5F;
   private static final float DEAD_BADGE_START_PROGRESS = 0.35F;
   private static final float DEAD_BADGE_PROGRESS_RANGE = 0.65F;
   private static final float DEAD_BADGE_VISIBILITY_THRESHOLD = 0.004F;
   private static final float EQUIPMENT_CONTENT_HEIGHT = 26.0F;
   private static final float EQUIPMENT_BOTTOM_INSET = 5.0F;
   private static final float EQUIPMENT_ITEM_SIZE = 7.0F;
   private static final float TOTEM_ITEM_VISIBILITY_THRESHOLD = 0.01F;
   private static final float TOTEM_POP_SCALE_GAIN = 0.32F;
   private static final float TOTEM_LABEL_VISIBILITY_THRESHOLD = 0.01F;
   private static final float TOTEM_LABEL_CENTER_Y = 3.5F;
   private static final float EQUIPMENT_X_INSET = 6.0F;
   private static final float HEALTH_BAR_X_INSET = 4.0F;
   private static final float HEALTH_BAR_WIDGET_HEIGHT = 41.0F;
   private static final float HEALTH_BAR_BOTTOM_INSET = 4.0F;
   private static final float HEALTH_BAR_LAYOUT_HEIGHT = 2.5F;
   private static final float HEALTH_BAR_WIDTH_PADDING = 8.0F;
   private static final float PARTICLE_CENTER_X_INSET = 4.0F;
   private static final float PARTICLE_CENTER_X_HALF_FACE = 13.0F;
   private static final float PARTICLE_CENTER_Y_INSET = 4.0F;
   private static final float PARTICLE_CENTER_Y_HALF_FACE = 13.0F;
   private static final float PARTICLE_ANGLE_JITTER = 0.7F;
   private static final float FULL_ROTATION_RADIANS = (float) (Math.PI * 2);
   private static final float PARTICLE_START_DELAY_RANGE_MILLIS = 45.0F;
   private static final float PARTICLE_BASE_LIFETIME_MILLIS = 380.0F;
   private static final float PARTICLE_LIFETIME_RANGE_MILLIS = 300.0F;
   private static final float PARTICLE_MINIMUM_SIZE_SCALE = 0.6F;
   private static final float PARTICLE_SIZE_SCALE_RANGE = 0.7F;
   private static final float PARTICLE_PRIMARY_COLOR_PROBABILITY = 0.55F;
   private static final long PARTICLE_RANDOM_TIME_MULTIPLIER = -7046029254386353131L;
   private static final long PARTICLE_RANDOM_INDEX_MULTIPLIER = -4658895280553007687L;
   private static final long PARTICLE_RANDOM_CHANNEL_MULTIPLIER = -7723592293110705685L;
   private static final long PARTICLE_RANDOM_HASH_MULTIPLIER = -2960836687051489901L;
   private static final float PARTICLE_RANDOM_NORMALIZATION = 1.6777216E7F;
   private static final float PARTICLE_FADE_IN_PROGRESS = 0.06F;
   private static final float PARTICLE_FADE_IN_DIVISOR = 0.06F;
   private static final float PARTICLE_SIZE_SHRINK = 0.6F;
   private static final float PARTICLE_TRAIL_DELAY_MILLIS = 14.0F;
   private static final float MILLIS_PER_SECOND = 1000.0F;
   private static final float PARTICLE_NEGATIVE_DRAG = -4.5F;
   private static final float PARTICLE_DRAG = 4.5F;
   private static final float PARTICLE_GRAVITY_HALF = 0.5F;
   private static final float PARTICLE_TRAIL_SIZE_DECAY = 0.25F;
   private static final float PARTICLE_FIRST_TRAIL_ALPHA = 0.45F;
   private static final float PARTICLE_SECOND_TRAIL_ALPHA = 0.2F;
   private static final float PARTICLE_GLOW_STRENGTH = 0.8F;
   private static final float HEALTH_CHANGE_INTEGER_THRESHOLD = 10.0F;
   private static final float HEALTH_CHANGE_INTEGER_EPSILON = 0.01F;
   private static final float FLOATING_TEXT_AMOUNT_SCALE = 0.45F;
   private static final float FLOATING_TEXT_AMOUNT_NORMALIZATION = 8.0F;
   private static final float FLOATING_TEXT_LEFT_DIRECTION = -1.0F;
   private static final float FLOATING_TEXT_BASE_OFFSET = 3.0F;
   private static final long FLOATING_TEXT_LIFETIME_MILLIS = 900L;
   private static final long FLOATING_TEXT_NEWER_LIFETIME_MILLIS = 900L;
   private static final float FLOATING_TEXT_STACK_STEP = 7.0F;
   private static final float FLOATING_TEXT_PROGRESS_DURATION_MILLIS = 900.0F;
   private static final float FLOATING_TEXT_SCALE_DURATION_MILLIS = 150.0F;
   private static final float FLOATING_TEXT_INITIAL_SCALE = 1.3F;
   private static final float FLOATING_TEXT_SCALE_DECAY = 0.3F;
   private static final float FLOATING_TEXT_FADE_IN_THRESHOLD = 0.1F;
   private static final float FLOATING_TEXT_FADE_IN_DIVISOR = 0.1F;
   private static final float FLOATING_TEXT_FADE_OUT_START = 0.45F;
   private static final float FLOATING_TEXT_FADE_OUT_RANGE = 0.55F;
   private static final float FLOATING_TEXT_BASE_SIZE = 6.2F;
   private static final float FLOATING_TEXT_Y_INSET = 7.0F;
   private static final float FLOATING_TEXT_TRAVEL_DISTANCE = 15.0F;
   private static final float FLOATING_TEXT_SLANT = 0.022F;
   private static final float TOTEM_COUNT_TEXT_SIZE = 6.2F;
   private static final String TOTEM_COUNT_MULTIPLY_MEASURE = "×";
   private static final float TOTEM_ITEM_SIZE = 9.0F;
   private static final float TOTEM_COUNT_SYMBOL_GAP = 0.5F;
   private static final float TOTEM_LABEL_BASE_SCALE = 0.9F;
   private static final float TOTEM_LABEL_VISIBILITY_SCALE = 0.1F;
   private static final float TOTEM_COUNT_SLANT = 0.018F;
   private static final String TOTEM_COUNT_MULTIPLY_RENDER = "×";
   private static final float TOTEM_COUNT_NUMBER_GAP = 0.5F;
   private static final int TOTEM_COUNT_MULTIPLY_COLOR = -4210752;
   private static final float TOTEM_ITEM_HALF_SIZE = 3.5F;
   private static final float TOTEM_SCALED_ITEM_SIZE = 7.0F;
   private static final float DEAD_BADGE_BASE_WIDTH = 13.5F;
   private static final String DEAD_BADGE_MEASURE_TEXT = "Убит";
   private static final float DEAD_BADGE_MEASURE_SIZE = 6.2F;
   private static final float DEAD_BADGE_TRAILING_GAP = 5.0F;
   private static final float DEAD_BADGE_HEIGHT = 10.0F;
   private static final float DEAD_BADGE_BASE_SCALE = 0.85F;
   private static final float DEAD_BADGE_VISIBILITY_SCALE = 0.15F;
   private static final float DEAD_BADGE_RADIUS = 3.0F;
   private static final int DEAD_BADGE_FILL = -42414;
   private static final float DEAD_BADGE_ICON_X_INSET = 5.0F;
   private static final float DEAD_BADGE_ICON_SIZE = 6.0F;
   private static final float DEAD_BADGE_TEXT_SLANT = 0.012F;
   private static final String DEAD_BADGE_RENDER_TEXT = "Убит";
   private static final float DEAD_BADGE_TEXT_X_INSET = 5.0F;
   private static final float DEAD_BADGE_TEXT_ICON_WIDTH = 6.0F;
   private static final float DEAD_BADGE_TEXT_GAP = 2.5F;
   private static final float DEAD_BADGE_TEXT_SIZE = 6.2F;
   private static final float DEAD_FACE_VISIBILITY_THRESHOLD = 0.004F;
   private static final float DEAD_FACE_WIDTH = 26.0F;
   private static final float DEAD_FACE_HEIGHT = 26.0F;
   private static final float DEAD_FACE_RADIUS = 4.5F;
   private static final int DEAD_FACE_COLOR = -15987698;
   private static final float DEAD_FACE_ALPHA = 0.62F;
   private static final float DEAD_FACE_ICON_BASE_SIZE = 13.0F;
   private static final float DEAD_FACE_ICON_VISIBILITY_THRESHOLD = 0.2F;
   private static final float DEAD_FACE_ICON_CENTER_X = 13.0F;
   private static final float DEAD_FACE_ICON_CENTER_Y = 13.0F;
   private static final float SMOOTHSTEP_THREE = 3.0F;
   private static final double FACE_HURT_SHAKE_FREQUENCY = 0.09;
   private static final float FACE_HURT_SHAKE_AMPLITUDE = 1.1F;
   private static final float SKIN_SWAP_COMPLETION_THRESHOLD = 0.999F;
   private static final float OLD_SKIN_FALL_DISTANCE = 5.0F;
   private static final float OLD_SKIN_SIZE = 26.0F;
   private static final float OLD_SKIN_RADIUS = 4.5F;
   private static final float NEW_SKIN_RISE_DISTANCE = 5.0F;
   private static final float NEW_SKIN_SIZE = 26.0F;
   private static final float NEW_SKIN_RADIUS = 4.5F;
   private static final float FACE_HURT_OVERLAY_THRESHOLD = 0.01F;
   private static final float FACE_HURT_OVERLAY_WIDTH = 26.0F;
   private static final float FACE_HURT_OVERLAY_HEIGHT = 26.0F;
   private static final float FACE_HURT_OVERLAY_RADIUS = 4.5F;
   private static final int FACE_HURT_OVERLAY_COLOR = 1946106672;
   private static final float FACE_POP_OVERLAY_THRESHOLD = 0.01F;
   private static final float FACE_POP_OVERLAY_WIDTH = 26.0F;
   private static final float FACE_POP_OVERLAY_HEIGHT = 26.0F;
   private static final float FACE_POP_OVERLAY_RADIUS = 4.5F;
   private static final float FACE_POP_BASE_ALPHA = 0.5F;
   private static final float FACE_STROKE_WIDTH = 26.0F;
   private static final float FACE_STROKE_HEIGHT = 26.0F;
   private static final float FACE_STROKE_RADIUS = 4.5F;
   private static final int FACE_STROKE_COLOR = 234881023;
   private static final float ITEM_SWAP_MINIMUM_VISIBLE_PROGRESS = 0.5F;
   private static final float HIDDEN_ITEM_VISIBILITY_THRESHOLD = 0.02F;
   private static final float EQUIPMENT_SLOT_SPACING = 10.0F;
   private static final float HIDDEN_ITEM_CENTER_X = 3.5F;
   private static final float HIDDEN_ITEM_CENTER_Y = 3.5F;
   private static final float HIDDEN_ITEM_RADIUS = 0.6F;
   private static final int HIDDEN_ITEM_COLOR = -7566191;
   private static final float HIDDEN_ITEM_ALPHA = 0.6F;
   private static final long DAMAGE_TRAIL_HOLD_MILLIS = 300L;
   private static final long TARGET_TRAIL_RESET_MILLIS = 700L;
   private static final float HEALTH_BAR_BACKGROUND_HEIGHT = 2.5F;
   private static final float HEALTH_BAR_BACKGROUND_RADIUS = 1.25F;
   private static final int HEALTH_BAR_BACKGROUND_COLOR = 536870911;
   private static final float ABSORPTION_VISIBILITY_THRESHOLD = 0.005F;
   private static final float ABSORPTION_MINIMUM_WIDTH = 2.5F;
   private static final float ABSORPTION_HEIGHT = 2.5F;
   private static final float ABSORPTION_RADIUS = 1.25F;
   private static final int ABSORPTION_FILL = -218969780;
   private static final float ABSORPTION_GLOW_HEIGHT = 2.5F;
   private static final float ABSORPTION_GLOW_RADIUS = 1.25F;
   private static final int ABSORPTION_GLOW_COLOR = -218969780;
   private static final float ABSORPTION_GLOW_STRENGTH = 0.35F;
   private static final float DAMAGE_FLASH_DURATION_MILLIS = 160.0F;
   private static final float DAMAGE_TRAIL_MINIMUM_GAP = 0.002F;
   private static final float DAMAGE_TRAIL_MINIMUM_WIDTH = 2.5F;
   private static final float DAMAGE_TRAIL_HEIGHT = 2.5F;
   private static final float DAMAGE_TRAIL_RADIUS = 1.25F;
   private static final int DAMAGE_TRAIL_FILL = -855638017;
   private static final float DAMAGE_GLOW_VISIBILITY_THRESHOLD = 0.01F;
   private static final float DAMAGE_GLOW_MINIMUM_WIDTH = 2.5F;
   private static final float DAMAGE_GLOW_HEIGHT = 2.5F;
   private static final float DAMAGE_GLOW_RADIUS = 1.25F;
   private static final float DAMAGE_GLOW_STRENGTH = 1.1F;
   private static final float HEALTH_BAR_VISIBILITY_THRESHOLD = 0.002F;
   private static final float HEALTH_BAR_MINIMUM_WIDTH = 2.5F;
   private static final float HEALTH_BAR_HEIGHT = 2.5F;
   private static final float HEALTH_BAR_RADIUS = 1.25F;
   private static final float HEALTH_BAR_WHITE_TINT_WEIGHT = 0.2F;
   private static final float HEALTH_GLOW_HEIGHT = 2.5F;
   private static final float HEALTH_GLOW_RADIUS = 1.25F;
   private static final float HEALTH_GLOW_STRENGTH = 0.45F;
   private static final float ITEM_SLOT_SPACING = 10.0F;
   private static final float ITEM_SWAP_DURATION_MILLIS = 240.0F;
   private static final float OLD_ITEM_FADE_PROGRESS_RANGE = 0.7F;
   private static final float OLD_ITEM_VISIBILITY_THRESHOLD = 0.01F;
   private static final float OLD_ITEM_FALL_DISTANCE = 2.5F;
   private static final float OLD_ITEM_SIZE = 7.0F;
   private static final float NEW_ITEM_APPEAR_START = 0.25F;
   private static final float NEW_ITEM_APPEAR_RANGE = 0.75F;
   private static final float NEW_ITEM_BASE_SIZE = 7.0F;
   private static final float NEW_ITEM_INITIAL_SCALE = 0.7F;
   private static final float NEW_ITEM_SCALE_GAIN = 0.3F;
   private static final float NEW_ITEM_VISIBILITY_THRESHOLD = 0.01F;
   private static final float NEW_ITEM_X_CENTER_SIZE = 7.0F;
   private static final float NEW_ITEM_Y_CENTER_SIZE = 7.0F;
   private static final float CURRENT_ITEM_VISIBILITY_THRESHOLD = 0.01F;
   private static final float CURRENT_ITEM_SIZE = 7.0F;

   private float measureDeadBadge(sg.UiRenderBackend backend) {
      return DEAD_BADGE_BASE_WIDTH + backend.textWidth(DEAD_BADGE_MEASURE_TEXT, DEAD_BADGE_MEASURE_SIZE) + DEAD_BADGE_TRAILING_GAP;
   }

   private void renderFloatingHealthChanges(
      sg.UiRenderBackend backend,
      float centerX,
      float centerY,
      long nowMillis,
      float visibility
   ) {
      for (int index = 0; index < 5; index++) {
         if (this.floatingHealthTexts[index] != null) {
            long ageMillis = nowMillis - this.floatingHealthStartedMillis[index];
            if (ageMillis < FLOATING_TEXT_LIFETIME_MILLIS && ageMillis >= 0L) {
               int newerCount = 0;

               for (int otherIndex = 0; otherIndex < 5; otherIndex++) {
                  if (otherIndex != index
                     && this.floatingHealthTexts[otherIndex] != null
                     && this.floatingHealthStartedMillis[otherIndex] > this.floatingHealthStartedMillis[index]
                     && nowMillis - this.floatingHealthStartedMillis[otherIndex] < FLOATING_TEXT_NEWER_LIFETIME_MILLIS) {
                     newerCount++;
                  }
               }

               float stackOffset = this.floatingHealthStackAnimations[index].update(newerCount * FLOATING_TEXT_STACK_STEP);
               float progress = (float)ageMillis / FLOATING_TEXT_PROGRESS_DURATION_MILLIS;
               float easedProgress = 1.0F
                  - (1.0F - progress) * (1.0F - progress) * (1.0F - progress);
               float scaleProgress = Math.min(1.0F, (float)ageMillis / FLOATING_TEXT_SCALE_DURATION_MILLIS);
               float scale = FLOATING_TEXT_INITIAL_SCALE - FLOATING_TEXT_SCALE_DECAY * (1.0F - (1.0F - scaleProgress) * (1.0F - scaleProgress));
               float alpha = progress < FLOATING_TEXT_FADE_IN_THRESHOLD
                  ? progress / FLOATING_TEXT_FADE_IN_DIVISOR
                  : 1.0F - smoothstep((progress - FLOATING_TEXT_FADE_OUT_START) / FLOATING_TEXT_FADE_OUT_RANGE);
               float textSize = FLOATING_TEXT_BASE_SIZE * this.floatingHealthScales[index];
               String text = this.floatingHealthTexts[index];
               float textWidth = backend.textWidth(text, textSize);
               float x = centerX + this.floatingHealthHorizontalOffsets[index] * easedProgress;
               float y = centerY - FLOATING_TEXT_Y_INSET - FLOATING_TEXT_TRAVEL_DISTANCE * easedProgress - stackOffset;
               backend.pushScale(x, y, scale);
               float previousSlant = backend.textSlant();
               float previousGlow = backend.glowStrength();
               backend.setTextSlant(FLOATING_TEXT_SLANT);
               backend.setGlowStrength(1.0F);
               backend.setGlowTint(0);
               sg.HudWidgetPrimitives.renderText(
                  backend,
                  text,
                  x - textWidth / 2.0F,
                  y,
                  textSize,
                  sg.UiTheme.multiplyAlpha(this.floatingHealthColors[index], alpha * visibility)
               );
               backend.setGlowStrength(previousGlow);
               backend.setTextSlant(previousSlant);
               backend.popTransform();
            } else {
               this.floatingHealthTexts[index] = null;
            }
         }
      }
   }

   private void addFloatingHealthChange(String text, int color, float amount, long nowMillis) {
      int index = this.nextFloatingHealthIndex;
      this.nextFloatingHealthIndex = (this.nextFloatingHealthIndex + 1) % 5;
      this.floatingHealthTexts[index] = text;
      this.floatingHealthColors[index] = color;
      this.floatingHealthStartedMillis[index] = nowMillis;
      this.floatingHealthScales[index] = 1.0F + FLOATING_TEXT_AMOUNT_SCALE * Math.min(1.0F, amount / FLOATING_TEXT_AMOUNT_NORMALIZATION);
      this.floatingHealthStackAnimations[index].snapTo(0.0F);
      this.floatingHealthHorizontalOffsets[index] = (index % 2 == 0 ? FLOATING_TEXT_LEFT_DIRECTION : 1.0F) * (FLOATING_TEXT_BASE_OFFSET + index % 3 * 2.0F);
   }

   private void renderEquipment(
      sg.UiRenderBackend backend,
      Object[] items,
      float x,
      float y,
      Object totem,
      float[] totemBounds
   ) {
      float[] slotVisibility = new float[6];
      long nowMillis = sg.UiAnimationClock.millis();

      for (int slot = 0; slot < 6; slot++) {
         Object item = items != null && slot < items.length
            ? items[slot]
            : null;
         if (item != null) {
            Object itemKey = backend.itemKey(item);
            if (this.currentItemKeys[slot] != null
               && !this.currentItemKeys[slot].equals(itemKey)
               && this.currentItems[slot] != null
               && this.itemVisibilityAnimations[slot].value() > ITEM_SWAP_MINIMUM_VISIBLE_PROGRESS) {
               this.previousItems[slot] = this.currentItems[slot];
               this.itemSwapStartedMillis[slot] = nowMillis;
            }

            this.currentItemKeys[slot] = itemKey;
            this.currentItems[slot] = item;
         }

         slotVisibility[slot] = Math.max(
            0.0F, Math.min(1.0F, this.itemVisibilityAnimations[slot].update(item != null ? 1.0F : 0.0F))
         );
         float hiddenProgress = 1.0F - slotVisibility[slot];
         if (hiddenProgress > HIDDEN_ITEM_VISIBILITY_THRESHOLD) {
            float slotX = x + slot * EQUIPMENT_SLOT_SPACING;
            backend.drawRoundedRect(
               slotX + HIDDEN_ITEM_CENTER_X - 1.0F,
               y + HIDDEN_ITEM_CENTER_Y - 1.0F,
               2.0F,
               2.0F,
               HIDDEN_ITEM_RADIUS,
               sg.UiTheme.multiplyAlpha(HIDDEN_ITEM_COLOR, HIDDEN_ITEM_ALPHA * hiddenProgress)
            );
         }
      }

      backend.submitItems(
         itemBackend -> {
            for (int itemSlot = 0; itemSlot < 6; itemSlot++) {
               float itemX = x + itemSlot * ITEM_SLOT_SPACING;
               float swapProgress = Math.min(1.0F, (float)(nowMillis - this.itemSwapStartedMillis[itemSlot]) / ITEM_SWAP_DURATION_MILLIS);
               if (swapProgress < 1.0F && this.previousItems[itemSlot] != null) {
                  float oldAlpha = 1.0F - smoothstep(swapProgress / OLD_ITEM_FADE_PROGRESS_RANGE);
                  if (oldAlpha > OLD_ITEM_VISIBILITY_THRESHOLD) {
                     itemBackend.drawItem(
                        this.previousItems[itemSlot],
                        itemX,
                        y + OLD_ITEM_FALL_DISTANCE * smoothstep(swapProgress),
                        OLD_ITEM_SIZE,
                        slotVisibility[itemSlot] * oldAlpha
                     );
                  }

                  float newProgress = smoothstep((swapProgress - NEW_ITEM_APPEAR_START) / NEW_ITEM_APPEAR_RANGE);
                  float newSize = NEW_ITEM_BASE_SIZE * (NEW_ITEM_INITIAL_SCALE + NEW_ITEM_SCALE_GAIN * newProgress);
                  if (newProgress > NEW_ITEM_VISIBILITY_THRESHOLD && this.currentItems[itemSlot] != null) {
                     itemBackend.drawItem(
                        this.currentItems[itemSlot],
                        itemX + (NEW_ITEM_X_CENTER_SIZE - newSize) / 2.0F,
                        y + (NEW_ITEM_Y_CENTER_SIZE - newSize) / 2.0F,
                        newSize,
                        slotVisibility[itemSlot] * newProgress
                     );
                  }
               } else {
                  this.previousItems[itemSlot] = null;
                  if (slotVisibility[itemSlot] > CURRENT_ITEM_VISIBILITY_THRESHOLD && this.currentItems[itemSlot] != null) {
                     itemBackend.drawItem(
                        this.currentItems[itemSlot],
                        itemX,
                        y,
                        CURRENT_ITEM_SIZE,
                        slotVisibility[itemSlot]
                     );
                  }
               }
            }

            if (totem != null && totemBounds != null) {
               itemBackend.drawItem(
                  totem, totemBounds[0], totemBounds[1], totemBounds[2], totemBounds[3]
               );
            }
         }
      );
   }

   private void renderSkinFace(
      sg.UiRenderBackend backend,
      Object skin,
      float x,
      float y,
      float hurtProgress,
      float popProgress,
      long nowMillis
   ) {
      if (skin != null && !skin.equals(this.currentSkin)) {
         this.previousSkin = this.currentSkin;
         this.currentSkin = skin;
         this.skinSwapAnimation.snapTo(this.previousSkin == null ? 1.0F : 0.0F);
      }

      float swapProgress = Math.max(0.0F, Math.min(1.0F, this.skinSwapAnimation.update(1.0F)));
      float shakeX = hurtProgress > 0.0F ? (float)Math.sin(nowMillis * FACE_HURT_SHAKE_FREQUENCY) * FACE_HURT_SHAKE_AMPLITUDE * hurtProgress : 0.0F;
      if (this.previousSkin != null && swapProgress < SKIN_SWAP_COMPLETION_THRESHOLD) {
         backend.drawSkinFace(
            this.previousSkin,
            x,
            y + OLD_SKIN_FALL_DISTANCE * swapProgress,
            OLD_SKIN_SIZE,
            OLD_SKIN_RADIUS,
            (1.0F - swapProgress) * (1.0F - swapProgress)
         );
      }

      if (this.currentSkin != null) {
         backend.drawSkinFace(
            this.currentSkin,
            x + shakeX,
            y - NEW_SKIN_RISE_DISTANCE * (1.0F - swapProgress),
            NEW_SKIN_SIZE,
            NEW_SKIN_RADIUS,
            swapProgress
         );
      }

      if (hurtProgress > FACE_HURT_OVERLAY_THRESHOLD) {
         backend.drawRoundedRect(x, y, FACE_HURT_OVERLAY_WIDTH, FACE_HURT_OVERLAY_HEIGHT, FACE_HURT_OVERLAY_RADIUS, sg.UiTheme.multiplyAlpha(FACE_HURT_OVERLAY_COLOR, hurtProgress));
      }

      if (popProgress > FACE_POP_OVERLAY_THRESHOLD) {
         backend.drawRoundedRect(
            x, y, FACE_POP_OVERLAY_WIDTH, FACE_POP_OVERLAY_HEIGHT, FACE_POP_OVERLAY_RADIUS, sg.UiTheme.multiplyAlpha(sg.UiTheme.multiplyAlpha(-14275, FACE_POP_BASE_ALPHA), popProgress)
         );
      }

      backend.drawRoundedStroke(x, y, FACE_STROKE_WIDTH, FACE_STROKE_HEIGHT, FACE_STROKE_RADIUS, 1.0F, FACE_STROKE_COLOR);
   }

   private static void renderDeadFaceOverlay(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float visibility,
      float iconScale
   ) {
      if (!(visibility <= DEAD_FACE_VISIBILITY_THRESHOLD)) {
         backend.drawRoundedRect(x, y, DEAD_FACE_WIDTH, DEAD_FACE_HEIGHT, DEAD_FACE_RADIUS, sg.UiTheme.multiplyAlpha(DEAD_FACE_COLOR, DEAD_FACE_ALPHA * visibility));
         float iconSize = DEAD_FACE_ICON_BASE_SIZE * Math.max(0.0F, iconScale);
         if (iconSize > DEAD_FACE_ICON_VISIBILITY_THRESHOLD) {
            sg.HudWidgetPrimitives.renderIcon(
               backend,
               116,
               x + DEAD_FACE_ICON_CENTER_X - iconSize / 2.0F,
               y + DEAD_FACE_ICON_CENTER_Y,
               iconSize,
               sg.UiTheme.multiplyAlpha(-1, visibility)
            );
         }
      }
   }

   public void beginReveal(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float width,
      float progress,
      boolean useReveal
   ) {
      float visibility = Math.max(0.0F, Math.min(1.0F, progress));
      this.usingReveal = useReveal;
      this.previousReveal = backend.revealProgress();
      this.previousAlpha = backend.alpha();
      this.previousBlur = backend.blur();
      backend.pushScale(x + width / 2.0F, y + REVEAL_SCALE_CENTER_Y, REVEAL_BASE_SCALE + REVEAL_PROGRESS_SCALE * progress);
      if (useReveal) {
         backend.setReveal(Math.min(this.previousReveal, visibility), x, y, width, REVEAL_CLIP_HEIGHT);
      } else {
         backend.setAlpha(this.previousAlpha * visibility);
         backend.setBlur(this.previousBlur + (1.0F - visibility) * (1.0F - visibility) * REVEAL_BLUR_GAIN);
      }
   }

   private void emitParticles(
      int count,
      long nowMillis,
      int primaryColor,
      int secondaryColor,
      float minimumSpeed,
      float maximumSpeed,
      float upwardSpeed,
      float gravity,
      float size
   ) {
      if (this.particlesEnabled) {
         for (int particleIndex = 0; particleIndex < count; particleIndex++) {
            int slot = this.nextParticleIndex;
            this.nextParticleIndex = (this.nextParticleIndex + 1) % 40;
            float angle = (particleIndex + PARTICLE_ANGLE_JITTER * particleRandom(nowMillis, particleIndex, 0))
               / count
               * FULL_ROTATION_RADIANS;
            float speed = minimumSpeed
               + (maximumSpeed - minimumSpeed) * particleRandom(nowMillis, particleIndex, 1);
            this.particleVelocityX[slot] = (float)Math.cos(angle) * speed;
            this.particleVelocityY[slot] = (float)Math.sin(angle) * speed - upwardSpeed;
            this.particleStartedMillis[slot] = nowMillis + (long)(particleRandom(nowMillis, particleIndex, 2) * PARTICLE_START_DELAY_RANGE_MILLIS);
            this.particleLifetimeMillis[slot] = PARTICLE_BASE_LIFETIME_MILLIS + PARTICLE_LIFETIME_RANGE_MILLIS * particleRandom(nowMillis, particleIndex, 3);
            this.particleSizes[slot] = size * (PARTICLE_MINIMUM_SIZE_SCALE + PARTICLE_SIZE_SCALE_RANGE * particleRandom(nowMillis, particleIndex, 4));
            this.particleColors[slot] = particleRandom(nowMillis, particleIndex, 5) < PARTICLE_PRIMARY_COLOR_PROBABILITY
               ? primaryColor
               : secondaryColor;
            this.particleGravity[slot] = gravity;
         }
      }
   }

   public float render(
      sg.UiRenderBackend backend, float x, float y, sg.TargetHudRenderer.Data data
   ) {
      long nowMillis = sg.UiAnimationClock.millis();
      boolean sameTarget = data.name().equals(this.previousTargetName) && nowMillis - this.lastRenderMillis < TARGET_CONTINUITY_MILLIS;
      this.lastRenderMillis = nowMillis;
      if (sameTarget && data.pops() > this.previousPopCount) {
         this.popStartedMillis = nowMillis;
         this.popPulseAnimation.setValue(1.0F);
         this.emitParticles(14, nowMillis, -14275, POP_PARTICLE_SECONDARY_COLOR, POP_PARTICLE_MINIMUM_SPEED, POP_PARTICLE_MAXIMUM_SPEED, POP_PARTICLE_UPWARD_SPEED, POP_PARTICLE_GRAVITY, POP_PARTICLE_SIZE);
      }

      if (sameTarget && data.dead() && !this.previousDead) {
         this.killStartedMillis = nowMillis;
         this.emitParticles(18, nowMillis, -1, KILL_PARTICLE_SECONDARY_COLOR, KILL_PARTICLE_MINIMUM_SPEED, KILL_PARTICLE_MAXIMUM_SPEED, KILL_PARTICLE_UPWARD_SPEED, KILL_PARTICLE_GRAVITY, KILL_PARTICLE_SIZE);
      }

      this.previousDead = data.dead();
      if (!sameTarget) {
         this.popNumberText = new sg.AnimatedTabularText();
         this.healthNumberText = new sg.AnimatedTabularText();
      }

      if (!sameTarget) {
         this.targetChangedMillis = nowMillis;
      }

      this.previousTargetName = data.name();
      this.previousPopCount = data.pops();
      if (data.totem() != null) {
         this.lastTotem = data.totem();
      }

      float deadProgress = Math.max(0.0F, Math.min(1.0F, this.deathAnimation.update(data.dead() ? 1.0F : 0.0F)));
      float deadIconScale = this.deathIconAnimation.update(data.dead() ? 1.0F : 0.0F);
      String healthText = String.valueOf(Math.round(data.hp()));
      float healthLabelWidth = sg.UiTextHelpers.measureTabularText(backend, healthText, HEALTH_NUMBER_MEASURE_SIZE)
         + HEALTH_NUMBER_LABEL_GAP
         + backend.textWidth(HEALTH_SUFFIX_TEXT, HEALTH_SUFFIX_MEASURE_SIZE)
         + HEALTH_ICON_MEASURE_SIZE
         + HEALTH_LABEL_TRAILING_GAP;
      float deadBadgeWidth = this.measureDeadBadge(backend);
      float nameWidth = backend.textWidth(data.name(), NAME_MEASURE_TEXT_SIZE);
      float popVisibility = Math.max(0.0F, Math.min(1.0F, this.popVisibilityAnimation.update(data.pops() > 0 ? 1.0F : 0.0F)));
      String popText = String.valueOf(Math.max(1, data.pops()));
      float popLabelWidth = POP_ITEM_MEASURE_SIZE
         + backend.textWidth(POP_MULTIPLY_SYMBOL, POP_MULTIPLY_MEASURE_SIZE)
         + POP_SYMBOL_NUMBER_GAP
         + sg.AnimatedTabularText.measureText(backend, popText, POP_NUMBER_MEASURE_SIZE);
      float equipmentWidth = EQUIPMENT_BASE_WIDTH + (EQUIPMENT_POP_GAP + popLabelWidth) * popVisibility;
      float statusWidth = healthLabelWidth
         + (Math.max(healthLabelWidth, deadBadgeWidth) - healthLabelWidth) * deadProgress;
      float contentWidth = Math.max(
         MINIMUM_CONTENT_WIDTH, Math.max(nameWidth + NAME_STATUS_GAP + statusWidth, equipmentWidth) + CONTENT_WIDTH_PADDING
      );
      float width = this.widthAnimation.update(Math.max(MINIMUM_WIDGET_WIDTH, FACE_CONTENT_WIDTH + contentWidth));
      if (sameTarget && this.previousHealth >= 0.0F && data.hp() < this.previousHealth - HURT_HEALTH_DROP_THRESHOLD) {
         this.hurtStartedMillis = nowMillis;
         this.hurtPulseAnimation.setValue(1.0F);
         if (nowMillis - this.popStartedMillis > POP_HURT_PARTICLE_EXCLUSION_MILLIS) {
            this.emitParticles(7 + Math.min(5, Math.round(this.previousHealth - data.hp())), nowMillis, -1, HURT_PARTICLE_SECONDARY_COLOR, HURT_PARTICLE_MINIMUM_SPEED, HURT_PARTICLE_MAXIMUM_SPEED, HURT_PARTICLE_UPWARD_SPEED, HURT_PARTICLE_GRAVITY, HURT_PARTICLE_SIZE);
         }
      }

      this.previousHealth = data.hp();
      float healthWithAbsorption = data.hp() + data.absorption();
      if (sameTarget && this.previousCombinedHealth >= 0.0F && !data.dead()) {
         float healthDelta = healthWithAbsorption - this.previousCombinedHealth;
         if (healthDelta <= FLOATING_DAMAGE_THRESHOLD) {
            this.addFloatingHealthChange("-" + formatHealthChange(-healthDelta), DAMAGE_TEXT_COLOR, -healthDelta, nowMillis);
         } else if (healthDelta >= FLOATING_HEAL_THRESHOLD) {
            this.addFloatingHealthChange("+" + formatHealthChange(healthDelta), HEAL_TEXT_COLOR, healthDelta, nowMillis);
         }
      }

      this.previousCombinedHealth = healthWithAbsorption;
      float popProgress = Math.max(0.0F, 1.0F - (float)(nowMillis - this.popStartedMillis) / POP_FLASH_DURATION_MILLIS);
      float hurtProgress = Math.max(0.0F, 1.0F - (float)(nowMillis - this.hurtStartedMillis) / HURT_FLASH_DURATION_MILLIS) * (1.0F - popProgress);
      sg.HudWidgetPrimitives.renderBackground(backend, x, y, width, BACKGROUND_HEIGHT);
      if (popProgress > POP_OUTLINE_VISIBILITY_THRESHOLD) {
         backend.drawRoundedStroke(
            x,
            y,
            width,
            POP_OUTLINE_HEIGHT,
            POP_OUTLINE_RADIUS,
            POP_OUTLINE_THICKNESS,
            sg.UiTheme.multiplyAlpha(-14275, POP_OUTLINE_ALPHA * popProgress * popProgress)
         );
      }

      float killProgress = Math.max(0.0F, 1.0F - (float)(nowMillis - this.killStartedMillis) / KILL_FLASH_DURATION_MILLIS);
      if (killProgress > KILL_OUTLINE_VISIBILITY_THRESHOLD) {
         backend.drawRoundedStroke(
            x,
            y,
            width,
            KILL_OUTLINE_HEIGHT,
            KILL_OUTLINE_RADIUS,
            KILL_OUTLINE_THICKNESS,
            sg.UiTheme.multiplyAlpha(KILL_OUTLINE_COLOR, KILL_OUTLINE_ALPHA * killProgress * killProgress)
         );
      }

      this.renderSkinFace(
         backend,
         data.skin(),
         x + FACE_X_INSET,
         y + FACE_Y_INSET,
         hurtProgress,
         popProgress,
         nowMillis
      );
      renderDeadFaceOverlay(backend, x + DEAD_FACE_X_INSET, y + DEAD_FACE_Y_INSET, deadProgress, deadIconScale);
      float contentX = x + CONTENT_X_INSET + FACE_WIDTH_FOR_CONTENT + FACE_CONTENT_GAP;
      float contentY = y + CONTENT_Y_INSET;
      float innerWidth = width - CONTENT_RIGHT_INSET - CONTENT_FACE_WIDTH - CONTENT_END_INSET;
      sg.HudWidgetPrimitives.renderContent(backend, contentX, contentY, innerWidth, CONTENT_HEIGHT, 1.0F);
      float textCenterY = contentY + NAME_TEXT_CENTER_Y;
      float previousSlant = backend.textSlant();
      backend.setTextSlant(NAME_TEXT_SLANT);
      float textRight = contentX + innerWidth - STATUS_RIGHT_INSET;
      this.nameTransition
         .drawClipped(
            backend,
            data.name(),
            contentX + NAME_X_INSET,
            sg.UiTextHelpers.centerToBaselineY(textCenterY, NAME_BASELINE_TEXT_SIZE),
            NAME_TEXT_SIZE,
            -1,
            0,
            textRight - statusWidth,
            NAME_TRANSITION_SLIDE_DISTANCE
         );
      float healthVisibility = 1.0F - smoothstep(deadProgress / HEALTH_DEATH_FADE_PROGRESS);
      if (healthVisibility > HEALTH_VISIBILITY_THRESHOLD) {
         float hpLabelWidth = backend.textWidth(HP_SUFFIX_MEASURE_TEXT, HP_SUFFIX_MEASURE_SIZE);
         sg.HudWidgetPrimitives.renderText(
            backend,
            HP_SUFFIX_RENDER_TEXT,
            textRight - hpLabelWidth,
            textCenterY,
            HP_SUFFIX_RENDER_SIZE,
            sg.UiTheme.multiplyAlpha(HP_SUFFIX_COLOR, healthVisibility)
         );
         backend.setTextSlant(HEALTH_NUMBER_SLANT);
         float healthNumberWidth = this.healthNumberText.measureAnimatedWidth(backend, healthText, HEALTH_NUMBER_RENDER_SIZE);
         this.healthNumberText
            .render(
               backend,
               healthText,
               textRight - hpLabelWidth - HP_SUFFIX_NUMBER_GAP,
               sg.UiTextHelpers.centerToBaselineY(textCenterY, HEALTH_NUMBER_BASELINE_SIZE),
               HEALTH_DIGITS_TEXT_SIZE,
               sg.UiTheme.multiplyAlpha(-1, healthVisibility),
               2
            );
         backend.setTextSlant(previousSlant);
         float healthIconSize = HEALTH_ICON_SIZE;
         float healthIconScale = 1.0F + HEALTH_ICON_HURT_SCALE_GAIN * Math.max(0.0F, this.hurtPulseAnimation.update(0.0F));
         float healthIconX = textRight
            - hpLabelWidth
            - HEALTH_ICON_NUMBER_GAP
            - healthNumberWidth
            - HEALTH_ICON_SUFFIX_GAP
            - healthIconSize;
         backend.pushScale(
            healthIconX + healthIconSize / 2.0F, textCenterY, healthIconScale
         );
         sg.HudWidgetPrimitives.renderIcon(
            backend,
            102,
            healthIconX,
            textCenterY,
            healthIconSize,
            sg.UiTheme.multiplyAlpha(sg.UiTheme.blendArgb(HEALTH_ICON_HURT_COLOR, -1, hurtProgress * HEALTH_ICON_HURT_COLOR_WEIGHT), healthVisibility)
         );
         backend.popTransform();
         this.renderFloatingHealthChanges(
            backend,
            textRight - hpLabelWidth - FLOATING_HEALTH_SUFFIX_GAP - healthNumberWidth / 2.0F,
            textCenterY,
            nowMillis,
            healthVisibility
         );
      }

      float deadBadgeProgress = smoothstep((deadProgress - DEAD_BADGE_START_PROGRESS) / DEAD_BADGE_PROGRESS_RANGE);
      if (deadBadgeProgress > DEAD_BADGE_VISIBILITY_THRESHOLD) {
         this.renderDeadBadge(backend, textRight, textCenterY, deadBadgeProgress);
      }

      float itemsY = contentY + EQUIPMENT_CONTENT_HEIGHT - EQUIPMENT_BOTTOM_INSET - EQUIPMENT_ITEM_SIZE;
      Object totem = popVisibility > TOTEM_ITEM_VISIBILITY_THRESHOLD ? this.lastTotem : null;
      float popScale = 1.0F + TOTEM_POP_SCALE_GAIN * Math.max(0.0F, this.popPulseAnimation.update(0.0F));
      float[] totemBounds = popVisibility > TOTEM_LABEL_VISIBILITY_THRESHOLD
         ? this.renderTotemCount(
            backend,
            popText,
            textRight,
            itemsY + TOTEM_LABEL_CENTER_Y,
            popVisibility,
            popScale,
            popProgress
         )
         : null;
      this.renderEquipment(
         backend,
         data.items(),
         contentX + EQUIPMENT_X_INSET,
         itemsY,
         totem,
         totemBounds
      );
      this.renderHealthBar(
         backend,
         x + HEALTH_BAR_X_INSET + 1.0F,
         y + HEALTH_BAR_WIDGET_HEIGHT - HEALTH_BAR_BOTTOM_INSET - HEALTH_BAR_LAYOUT_HEIGHT,
         width - HEALTH_BAR_WIDTH_PADDING - 2.0F,
         data
      );
      this.renderParticles(backend, x + PARTICLE_CENTER_X_INSET + PARTICLE_CENTER_X_HALF_FACE, y + PARTICLE_CENTER_Y_INSET + PARTICLE_CENTER_Y_HALF_FACE, nowMillis);
      return width;
   }

   private float[] renderTotemCount(
      sg.UiRenderBackend backend,
      String countText,
      float rightX,
      float centerY,
      float visibility,
      float pulseScale,
      float popProgress
   ) {
      float textSize = TOTEM_COUNT_TEXT_SIZE;
      float numberWidth = this.popNumberText.measureAnimatedWidth(backend, countText, textSize);
      float multiplyWidth = backend.textWidth(TOTEM_COUNT_MULTIPLY_MEASURE, textSize);
      float totalWidth = TOTEM_ITEM_SIZE + multiplyWidth + TOTEM_COUNT_SYMBOL_GAP + numberWidth;
      float scaleOriginX = rightX - totalWidth / 2.0F;
      float scale = pulseScale * (TOTEM_LABEL_BASE_SCALE + TOTEM_LABEL_VISIBILITY_SCALE * visibility);
      backend.pushScale(scaleOriginX, centerY, scale);
      float previousAlpha = backend.alpha();
      backend.setAlpha(previousAlpha * visibility);
      float previousSlant = backend.textSlant();
      backend.setTextSlant(TOTEM_COUNT_SLANT);
      this.popNumberText
         .render(
            backend,
            countText,
            rightX,
            sg.UiTextHelpers.centerToBaselineY(centerY, textSize),
            textSize,
            sg.UiTheme.blendArgb(-1, -14275, popProgress),
            2
         );
      backend.setTextSlant(previousSlant);
      sg.HudWidgetPrimitives.renderText(
         backend,
         TOTEM_COUNT_MULTIPLY_RENDER,
         rightX - numberWidth - TOTEM_COUNT_NUMBER_GAP - multiplyWidth,
         centerY,
         textSize,
         TOTEM_COUNT_MULTIPLY_COLOR
      );
      backend.setAlpha(previousAlpha);
      backend.popTransform();
      float itemX = rightX - totalWidth;
      float itemY = centerY - TOTEM_ITEM_HALF_SIZE;
      return new float[]{
         scaleOriginX + (itemX - scaleOriginX) * scale,
         centerY + (itemY - centerY) * scale,
         TOTEM_SCALED_ITEM_SIZE * scale,
         visibility
      };
   }

   private static String formatHealthChange(float amount) {
      float roundedAmount = Math.round(amount * 2.0F) / 2.0F;
      return !(roundedAmount >= HEALTH_CHANGE_INTEGER_THRESHOLD) && !(Math.abs(roundedAmount - Math.round(roundedAmount)) < HEALTH_CHANGE_INTEGER_EPSILON)
         ? String.valueOf(roundedAmount)
         : String.valueOf(Math.round(roundedAmount));
   }

   private static float particleRandom(long nowMillis, int index, int channel) {
      long hash = nowMillis * PARTICLE_RANDOM_TIME_MULTIPLIER + index * PARTICLE_RANDOM_INDEX_MULTIPLIER + channel * PARTICLE_RANDOM_CHANNEL_MULTIPLIER;
      hash ^= hash >>> 31;
      hash *= PARTICLE_RANDOM_HASH_MULTIPLIER;
      hash ^= hash >>> 32;
      return (float)(hash >>> 40) / PARTICLE_RANDOM_NORMALIZATION;
   }

   private static float smoothstep(float progress) {
      float clampedProgress = Math.max(0.0F, Math.min(1.0F, progress));
      return clampedProgress * clampedProgress * (SMOOTHSTEP_THREE - 2.0F * clampedProgress);
   }

   private void renderDeadBadge(sg.UiRenderBackend backend, float rightX, float centerY, float visibility) {
      float width = this.measureDeadBadge(backend);
      float height = DEAD_BADGE_HEIGHT;
      float x = rightX - width;
      backend.pushScale(rightX - width / 2.0F, centerY, DEAD_BADGE_BASE_SCALE + DEAD_BADGE_VISIBILITY_SCALE * visibility);
      float previousAlpha = backend.alpha();
      backend.setAlpha(previousAlpha * visibility);
      backend.drawRoundedRect(
         x,
         centerY - height / 2.0F,
         width,
         height,
         DEAD_BADGE_RADIUS,
         DEAD_BADGE_FILL
      );
      sg.HudWidgetPrimitives.renderIcon(backend, 116, x + DEAD_BADGE_ICON_X_INSET, centerY, DEAD_BADGE_ICON_SIZE, -1);
      float previousSlant = backend.textSlant();
      backend.setTextSlant(DEAD_BADGE_TEXT_SLANT);
      sg.HudWidgetPrimitives.renderText(backend, DEAD_BADGE_RENDER_TEXT, x + DEAD_BADGE_TEXT_X_INSET + DEAD_BADGE_TEXT_ICON_WIDTH + DEAD_BADGE_TEXT_GAP, centerY, DEAD_BADGE_TEXT_SIZE, -1);
      backend.setTextSlant(previousSlant);
      backend.setAlpha(previousAlpha);
      backend.popTransform();
   }

   public void endReveal(sg.UiRenderBackend backend, float x, float y, float width) {
      if (this.usingReveal) {
         backend.setReveal(this.previousReveal, x, y, width, RESTORED_REVEAL_CLIP_HEIGHT);
      } else {
         backend.setBlur(this.previousBlur);
         backend.setAlpha(this.previousAlpha);
      }

      backend.popTransform();
   }

   public TargetHudRenderer() {
      this.targetChangedMillis = INITIAL_TARGET_CHANGED_MILLIS;
      this.nameTransition = new sg.UiTextTransition();
      this.itemVisibilityAnimations = new sg.SpringFloatAnimation[6];
      this.currentItems = new Object[6];
      this.currentItemKeys = new Object[6];
      this.previousItems = new Object[6];
      this.itemSwapStartedMillis = new long[6];
      this.popVisibilityAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
      this.popPulseAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_380MS, 0.0F);
      this.popNumberText = new sg.AnimatedTabularText();
      this.deathAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
      this.deathIconAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_380MS, 0.0F);
      this.previousHealth = INITIAL_PREVIOUS_HEALTH;
      this.hurtStartedMillis = INITIAL_HURT_STARTED_MILLIS;
      this.hurtPulseAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_380MS, 0.0F);
      this.floatingHealthTexts = new String[5];
      this.floatingHealthColors = new int[5];
      this.floatingHealthStartedMillis = new long[5];
      this.floatingHealthHorizontalOffsets = new float[5];
      this.floatingHealthScales = new float[5];
      this.floatingHealthStackAnimations = new sg.SpringFloatAnimation[5];
      this.previousCombinedHealth = INITIAL_COMBINED_HEALTH;
      this.lastRenderMillis = INITIAL_LAST_RENDER_MILLIS;
      this.popStartedMillis = INITIAL_POP_STARTED_MILLIS;
      this.killStartedMillis = INITIAL_KILL_STARTED_MILLIS;
      this.particleVelocityX = new float[40];
      this.particleVelocityY = new float[40];
      this.particleStartedMillis = new long[40];
      this.particleLifetimeMillis = new float[40];
      this.particleSizes = new float[40];
      this.particleColors = new int[40];
      this.particleGravity = new float[40];
      this.particlesEnabled = true;
      this.previousReveal = 1.0F;
      this.previousAlpha = 1.0F;

      for (int itemSlot = 0; itemSlot < this.itemVisibilityAnimations.length; itemSlot++) {
         this.itemVisibilityAnimations[itemSlot] = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
      }

      for (int floatingTextSlot = 0; floatingTextSlot < 5; floatingTextSlot++) {
         this.floatingHealthStackAnimations[floatingTextSlot] = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_300MS, 0.0F);
      }
   }

   public void setParticlesEnabled(boolean enabled) {
      this.particlesEnabled = enabled;
   }

   private void renderHealthBar(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float width,
      sg.TargetHudRenderer.Data data
   ) {
      float maximumHealth = Math.max(1.0F, data.maxHp());
      float healthProgress = Math.max(0.0F, Math.min(1.0F, this.healthAnimation.update(data.hp() / maximumHealth)));
      boolean damageHold = sg.UiAnimationClock.millis() - this.hurtStartedMillis < DAMAGE_TRAIL_HOLD_MILLIS;
      float damageTrailProgress = this.damageTrailAnimation.update(damageHold ? this.damageTrailAnimation.value() : data.hp() / maximumHealth);
      if (damageTrailProgress < healthProgress || sg.UiAnimationClock.millis() - this.targetChangedMillis < TARGET_TRAIL_RESET_MILLIS) {
         this.damageTrailAnimation.snapTo(healthProgress);
         damageTrailProgress = healthProgress;
      }

      float absorptionProgress = Math.max(
         0.0F, Math.min(1.0F, this.absorptionAnimation.update(Math.min(1.0F, data.absorption() / maximumHealth)))
      );
      backend.drawRoundedRect(x, y, width, HEALTH_BAR_BACKGROUND_HEIGHT, HEALTH_BAR_BACKGROUND_RADIUS, HEALTH_BAR_BACKGROUND_COLOR);
      if (absorptionProgress > ABSORPTION_VISIBILITY_THRESHOLD) {
         float absorptionWidth = Math.max(ABSORPTION_MINIMUM_WIDTH, width * Math.min(1.0F, healthProgress + absorptionProgress));
         backend.drawRoundedRect(x, y, absorptionWidth, ABSORPTION_HEIGHT, ABSORPTION_RADIUS, ABSORPTION_FILL);
         backend.drawRoundedGlow(x, y, absorptionWidth, ABSORPTION_GLOW_HEIGHT, ABSORPTION_GLOW_RADIUS, ABSORPTION_GLOW_COLOR, ABSORPTION_GLOW_STRENGTH);
      }

      float damageFlash = Math.max(0.0F, 1.0F - (float)(sg.UiAnimationClock.millis() - this.hurtStartedMillis) / DAMAGE_FLASH_DURATION_MILLIS);
      if (damageTrailProgress > healthProgress + DAMAGE_TRAIL_MINIMUM_GAP) {
         backend.drawRoundedRect(
            x,
            y,
            Math.max(DAMAGE_TRAIL_MINIMUM_WIDTH, width * damageTrailProgress),
            DAMAGE_TRAIL_HEIGHT,
            DAMAGE_TRAIL_RADIUS,
            sg.UiTheme.blendArgb(DAMAGE_TRAIL_FILL, -1, damageFlash)
         );
         if (damageFlash > DAMAGE_GLOW_VISIBILITY_THRESHOLD) {
            backend.drawRoundedGlow(
               x + width * healthProgress,
               y,
               Math.max(DAMAGE_GLOW_MINIMUM_WIDTH, width * (damageTrailProgress - healthProgress)),
               DAMAGE_GLOW_HEIGHT,
               DAMAGE_GLOW_RADIUS,
               -1,
               DAMAGE_GLOW_STRENGTH * damageFlash
            );
         }
      }

      if (healthProgress > HEALTH_BAR_VISIBILITY_THRESHOLD) {
         float healthWidth = Math.max(HEALTH_BAR_MINIMUM_WIDTH, width * healthProgress);
         backend.drawTwoColorRoundedRect(
            x,
            y,
            healthWidth,
            HEALTH_BAR_HEIGHT,
            HEALTH_BAR_RADIUS,
            sg.UiTheme.tintTowardWhite(sg.UiTheme.accentColor, HEALTH_BAR_WHITE_TINT_WEIGHT),
            sg.UiTheme.accentColor
         );
         backend.drawRoundedGlow(x, y, healthWidth, HEALTH_GLOW_HEIGHT, HEALTH_GLOW_RADIUS, sg.UiTheme.accentColor, HEALTH_GLOW_STRENGTH);
      }
   }

   private void renderParticles(sg.UiRenderBackend backend, float centerX, float centerY, long nowMillis) {
      for (int index = 0; index < 40; index++) {
         if (!(this.particleLifetimeMillis[index] <= 0.0F)) {
            long ageMillis = nowMillis - this.particleStartedMillis[index];
            if (ageMillis >= 0L) {
               if ((float)ageMillis >= this.particleLifetimeMillis[index]) {
                  this.particleLifetimeMillis[index] = 0.0F;
               } else {
                  float progress = (float)ageMillis / this.particleLifetimeMillis[index];
                  float alpha = progress < PARTICLE_FADE_IN_PROGRESS
                     ? progress / PARTICLE_FADE_IN_DIVISOR
                     : 1.0F - progress * progress;
                  float size = this.particleSizes[index]
                     * (1.0F - PARTICLE_SIZE_SHRINK * progress * progress);

                  for (int trailIndex = 2; trailIndex >= 0; trailIndex--) {
                     float elapsedSeconds = Math.max(0.0F, (float)ageMillis - trailIndex * PARTICLE_TRAIL_DELAY_MILLIS) / MILLIS_PER_SECOND;
                     float motionProgress = (1.0F - (float)Math.exp(PARTICLE_NEGATIVE_DRAG * elapsedSeconds)) / PARTICLE_DRAG;
                     float x = centerX + this.particleVelocityX[index] * motionProgress;
                     float y = centerY
                        + this.particleVelocityY[index] * motionProgress
                        + PARTICLE_GRAVITY_HALF * this.particleGravity[index] * elapsedSeconds * elapsedSeconds;
                     float trailSize = size * (1.0F - PARTICLE_TRAIL_SIZE_DECAY * trailIndex);
                     int color = sg.UiTheme.multiplyAlpha(
                        this.particleColors[index],
                        alpha * (trailIndex == 0 ? 1.0F : (trailIndex == 1 ? PARTICLE_FIRST_TRAIL_ALPHA : PARTICLE_SECOND_TRAIL_ALPHA))
                     );
                     backend.drawRoundedRect(
                        x - trailSize / 2.0F,
                        y - trailSize / 2.0F,
                        trailSize,
                        trailSize,
                        trailSize / 2.0F,
                        color
                     );
                     if (trailIndex == 0) {
                        backend.drawRoundedGlow(
                           x - trailSize,
                           y - trailSize,
                           trailSize * 2.0F,
                           trailSize * 2.0F,
                           trailSize,
                           color,
                           PARTICLE_GLOW_STRENGTH
                        );
                     }
                  }
               }
            }
         }
      }
   }

   public record Data(String name, float hp, float maxHp, float absorption, Object skin, Object[] items, int pops, Object totem, boolean dead) {
      public Data(
         String name,
         float hp,
         float maxHp,
         float absorption,
         Object skin,
         Object[] items
      ) {
         this(
            name,
            hp,
            maxHp,
            absorption,
            skin,
            items,
            0,
            null,
            false
         );
      }
   }
}
