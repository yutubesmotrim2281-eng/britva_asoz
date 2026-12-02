package sg;

import java.util.ArrayList;
import java.util.List;

public final class SkinTrailParticleSystem {
   public static final int Ц3 = 0;
   public static final int ЦП = 1;
   public static final int Цэ = 2;
   public static final int Ц1 = 3;
   public static final int ЦО = 4;
   public static final int Цз = 2;
   public static final int ЦС = 3;
   public static final int ЦЗ = 15;
   private static final float[] PART_MIN_X = new float[]{sg.SkinTrailParticleSystem.HEAD_MIN_X, sg.SkinTrailParticleSystem.BODY_MIN_X, sg.SkinTrailParticleSystem.RIGHT_LEG_MIN_X, sg.SkinTrailParticleSystem.LEFT_LEG_MIN_X};
   private static final float[] PART_MIN_Y = new float[]{sg.SkinTrailParticleSystem.HEAD_MIN_Y, 0.0F, 0.0F, 0.0F};
   private static final float[] PART_MIN_Z = new float[]{sg.SkinTrailParticleSystem.HEAD_MIN_Z, sg.SkinTrailParticleSystem.BODY_MIN_Z, sg.SkinTrailParticleSystem.RIGHT_LEG_MIN_Z, sg.SkinTrailParticleSystem.LEFT_LEG_MIN_Z};
   private static final int[] PART_WIDTHS = new int[]{8, 8, 4, 4};
   private static final int[] PART_HEIGHTS = new int[]{8, 12, 12, 12};
   private static final int[] PART_DEPTHS = new int[]{8, 4, 4, 4};
   private static final int[] BASE_SKIN_U = new int[]{0, 16, 0, 16};
   private static final int[] BASE_SKIN_V = new int[]{0, 16, 16, 48};
   private static final int[] OVERLAY_SKIN_U = new int[]{32, 16, 0, 0};
   private static final int[] OVERLAY_SKIN_V = new int[]{0, 32, 32, 48};
   private static final float[] OVERLAY_INFLATION = new float[]{sg.SkinTrailParticleSystem.HEAD_OVERLAY_INFLATION, sg.SkinTrailParticleSystem.BODY_OVERLAY_INFLATION, sg.SkinTrailParticleSystem.RIGHT_LEG_OVERLAY_INFLATION, sg.SkinTrailParticleSystem.LEFT_LEG_OVERLAY_INFLATION};
   static final float ок = 7.0F;
   static final float ор = 3.0F;
   static final float ой = -2.3333333F;
   static final float ов = 0.9F;
   static final float оФ = 1.1F;
   static final float ош = 0.2F;
   static final float ож = 0.7F;
   static final float оI = 1.2F;
   static final float оК = 0.15F;
   static final float о4 = 3.0F;
   static final float оц = 8.0F;
   static final float оа = 0.004F;
   static final float оо = 0.004F;
   static final float ое = 0.3F;
   static final float ои = 0.5F;
   static final float о诶 = 5.0F;
   static final float о6 = 0.1F;
   static final double нЕ = 6.0;
   static final double ню = 1.0;
   static final double нТ = 1.8;
   static final float ог = 0.07F;
   static final float ол = 0.04F;
   static final float оХ = 0.18F;
   static final float оЦ = 0.25F;
   static final float оъ = 0.35F;
   static final float оя = 1.1F;
   static final float оЭ = 0.6F;
   static final float оД = 0.8F;
   static final float о弟 = 0.3F;
   static final float от = 0.22F;
   static final float о7 = 0.55F;
   static final float ощ = 0.95F;
   static final float оЖ = 0.1F;
   static final double нН = 8.0;
   static final int ЦЮ = 64;
   static final int ЦЛ = 900;
   static final int Ц_ = 9000;
   static final float оЩ = 2.5F;
   private static final float оl = 0.16169041F;
   private static final float оВ = 0.80845207F;
   private static final float о9 = -0.5659165F;
   private static final float ох = -0.16169041F;
   private static final float оЫ = 0.80845207F;
   private static final float оУ = 0.5659165F;
   public static float piecesPerBlock = sg.SkinTrailParticleSystem.DEFAULT_PIECES_PER_BLOCK;
   public static float idlePiecesPerSecond = sg.SkinTrailParticleSystem.DEFAULT_IDLE_PIECES_PER_SECOND;
   public static int sandSubdivision = 4;
   public static int piecePixelSize = 1;
   public static float pieceFlightSeconds = sg.SkinTrailParticleSystem.DEFAULT_PIECE_FLIGHT_SECONDS;
   public static float sandLifetimeSeconds = 1.0F;
   public static float pieceSpread = 1.0F;
   public static int spawnPartMask = 2;
   public static boolean useThemeSandColor;
   public static int sandColor = sg.SkinTrailParticleSystem.DEFAULT_SAND_COLOR;
   private static final List<sg.SkinTrailParticleSystem.Piece> activePieces = new ArrayList<>(256);
   private static final List<sg.SkinTrailParticleSystem.Piece> piecePool = new ArrayList<>(256);
   private static final sg.SkinTrailParticleSystem.Pose previousPose = new sg.SkinTrailParticleSystem.Pose();
   private static final float[] collisionNormal = new float[3];
   private static boolean hasPreviousPose;
   private static double emissionBudget;
   private static double simulationSeconds;
   private static int sandParticleCount;
   private static int randomState = sg.SkinTrailParticleSystem.INITIAL_RANDOM_STATE;
   private static final float[] UNIT_DIRECTIONS = new float[768];
   private static final sg.SkinTrailParticleSystem.Frame rotationFrame;
   private static final double MAX_POSE_JUMP_DISTANCE = 8.0;
   private static final float MIN_DELTA_SECONDS = 1.0E-4F;
   private static final float PATCH_HALF_SIZE_FACTOR = 0.5F;
   private static final float PATCH_CENTER_X_UNITS = 16.0F;
   private static final float PATCH_CENTER_Y_UNITS = 16.0F;
   private static final float PATCH_CENTER_Z_UNITS = 16.0F;
   private static final float PATCH_AXIS_X_UNITS = 16.0F;
   private static final float PATCH_AXIS_Y_UNITS = 16.0F;
   private static final float PATCH_AXIS_Z_UNITS = 16.0F;
   private static final float PATCH_SIDE_X_UNITS = 16.0F;
   private static final float PATCH_SIDE_Y_UNITS = 16.0F;
   private static final float PATCH_SIDE_Z_UNITS = 16.0F;
   private static final float MIN_NORMAL_LENGTH = 1.0E-6F;
   private static final float SPAWN_NORMAL_X_OFFSET = 0.004F;
   private static final float SPAWN_NORMAL_Y_OFFSET = 0.004F;
   private static final float SPAWN_NORMAL_Z_OFFSET = 0.004F;
   private static final float MIN_OUTWARD_SPEED = 0.9F;
   private static final float OUTWARD_SPEED_RANGE = 1.1F;
   private static final float MIN_UPWARD_SPEED = 0.2F;
   private static final float UPWARD_SPEED_RANGE = 0.7F;
   private static final float TANGENT_SPEED_CENTER = 0.5F;
   private static final float TANGENT_SPEED_RANGE = 1.2F;
   private static final float MIN_AXIS_LENGTH = 1.0E-6F;
   private static final float INHERITED_VELOCITY_X_FACTOR = 0.15F;
   private static final float INHERITED_VELOCITY_Y_FACTOR = 0.15F;
   private static final float INHERITED_VELOCITY_Z_FACTOR = 0.15F;
   private static final float SPIN_DIRECTION_INDEX_SCALE = 255.0F;
   private static final float MIN_SPIN_SPEED = 3.0F;
   private static final float SPIN_SPEED_RANGE = 8.0F;
   private static final float NEGATIVE_SPIN_CHANCE = 0.5F;
   private static final float NEGATIVE_SPIN_SIGN = -1.0F;
   private static final float SPIN_SCALE_BASE = 0.4F;
   private static final float SPIN_SCALE_RANGE = 0.6F;
   private static final float SPIN_SPREAD_CAP = 1.5F;
   private static final float DISSOLVE_FULL_TURN = (float) (Math.PI * 2);
   private static final float MIN_SAND_LIFETIME = 0.1F;
   private static final float MIN_FLIGHT_SECONDS = 0.05F;
   private static final float FLIGHT_TIME_BASE = 0.75F;
   private static final float FLIGHT_TIME_RANGE = 0.5F;
   private static final float LIFETIME_DISSOLVE_PIXEL_DELAY = 0.07F;
   private static final float LIFETIME_DISSOLVE_JITTER = 0.04F;
   private static final float LIFETIME_DISSOLVE_SMOOTHING = 0.18F;
   private static final float LIFETIME_SAND_FACTOR = 1.4000001F;
   private static final float LIFETIME_PADDING = 0.05F;
   private static final float COLLISION_TRACE_STEP = 0.1F;
   private static final float MIN_UPWARD_COLLISION_NORMAL = 0.5F;
   private static final float COLLISION_SEGMENT_STEP = 0.1F;
   private static final double FLOOR_RAY_START_OFFSET = 0.01;
   private static final double FLOOR_RAY_DEPTH = 6.0;
   private static final float MIN_FLOOR_NORMAL_Y = 0.5F;
   private static final double FLOOR_RAY_HIT_DEPTH = 6.0;
   private static final float IMPACT_DRAG_EXPONENT = -3.0F;
   private static final float IMPACT_TERMINAL_Y_SPEED = -2.3333333F;
   private static final float IMPACT_TERMINAL_Y_BASE = -2.3333333F;
   private static final float TANGENTIAL_X_DAMPING = 0.5F;
   private static final float NORMAL_X_RESTITUTION = 0.3F;
   private static final float TANGENTIAL_Y_DAMPING = 0.5F;
   private static final float NORMAL_Y_RESTITUTION = 0.3F;
   private static final float TANGENTIAL_Z_DAMPING = 0.5F;
   private static final float NORMAL_Z_RESTITUTION = 0.3F;
   private static final double COLLISION_X_OFFSET = 0.02;
   private static final double COLLISION_Y_OFFSET = 0.02;
   private static final double COLLISION_Z_OFFSET = 0.02;
   private static final double CEILING_TRACE_HEIGHT = 1.8;
   private static final double CEILING_HIT_HEIGHT = 1.8;
   private static final double FLOOR_CONTACT_OFFSET = 0.004F;
   private static final float FLOOR_SEARCH_STEP = 0.005F;
   private static final float FLOOR_BINARY_MID_FACTOR = 0.5F;
   private static final float ROTATED_HEIGHT_HALF_PATCH = 0.5F;
   private static final int OVERLAY_OPAQUE_ALPHA = -16777216;
   private static final int COMPOSITED_OPAQUE_ALPHA = -16777216;
   private static final float FLYING_CAMERA_TOLERANCE = -0.5F;
   private static final float FLYING_HALF_PATCH_FACTOR = 0.5F;
   private static final float FLYING_AXIS_HALF_X = 0.5F;
   private static final float FLYING_AXIS_HALF_Y = 0.5F;
   private static final float FLYING_AXIS_HALF_Z = 0.5F;
   private static final float FLYING_SIDE_HALF_X = 0.5F;
   private static final float FLYING_SIDE_HALF_Y = 0.5F;
   private static final float FLYING_SIDE_HALF_Z = 0.5F;
   private static final float FLYING_PIXEL_CENTER_X = 0.5F;
   private static final float FLYING_PIXEL_CENTER_Y = 0.5F;
   private static final float POST_IMPACT_DRAG_EXPONENT = -5.0F;
   private static final float POST_IMPACT_DRAG_DIVISOR = 5.0F;
   private static final double SAND_FLOOR_OFFSET = 0.004F;
   private static final float SAND_MIN_CENTER_HEIGHT_FACTOR = 0.5F;
   private static final float SAND_CAMERA_TOLERANCE = -2.5F;
   private static final float NO_SAND_FLOOR_HEIGHT = -Float.MAX_VALUE;
   private static final float SAND_FADE_OUT_LIFESPAN_FACTOR = 0.3F;
   private static final float SAND_PARTICLE_SIZE_FACTOR = 0.5F;
   private static final float ATTACHED_SAND_HALF_SIZE = 0.5F;
   private static final float PATCH_CENTER_FACTOR = 0.5F;
   private static final float SAND_SUBPIXEL_CENTER_X = 0.5F;
   private static final float SAND_SUBPIXEL_CENTER_Y = 0.5F;
   private static final float DISSOLVE_DIRECTION_CENTER = 0.5F;
   private static final float DISSOLVE_DELAY_PER_PIXEL = 0.07F;
   private static final float DISSOLVE_DELAY_JITTER = 0.04F;
   private static final float DISSOLVE_SMOOTHING_END = 0.18F;
   private static final float DISSOLVE_SMOOTHING_DIVISOR = 0.36F;
   private static final float DISSOLVE_LINEAR_OFFSET = 0.09F;
   private static final float SAND_LIFETIME_BASE = 0.6F;
   private static final float SAND_LIFETIME_RANGE = 0.8F;
   private static final float SAND_DIRECTION_INDEX_SCALE = 255.0F;
   private static final float SAND_MIN_DRIFT_SPEED = 0.25F;
   private static final float SAND_DRIFT_SPEED_RANGE = 0.35F;
   private static final float SAND_UPWARD_ACCELERATION = 0.55F;
   private static final float BILLBOARD_BLEND_DURATION = 0.22F;
   private static final float BILLBOARD_BLEND_CUBIC = 3.0F;
   private static final float SAND_SHRINK_BASE = 0.55F;
   private static final float SAND_SHRINK_RANGE = 0.45F;
   private static final float SAND_TARGET_BRIGHTNESS = 0.95F;
   private static final float SAND_COLOR_JITTER_CENTER = 0.5F;
   private static final float SAND_COLOR_JITTER_RANGE = 0.1F;
   private static final float THEME_BLEND_TIME_SCALE = 1.6F;
   private static final float THEME_BLEND_CUBIC = 3.0F;
   private static final float THEME_BLEND_MAX = 0.9F;
   private static final float SAND_ALPHA_SCALE = 255.0F;
   private static final float SAND_ALPHA_ROUNDING = 0.5F;
   private static final int SAND_RGB_MASK = 16777215;
   private static final float POSITIVE_BOUND_SENTINEL = Float.MAX_VALUE;
   private static final float NEGATIVE_BOUND_SENTINEL = -Float.MAX_VALUE;
   private static final float LIGHT_A_X = 0.16169041F;
   private static final float LIGHT_A_Y = 0.80845207F;
   private static final float LIGHT_A_Z = -0.5659165F;
   private static final float LIGHT_B_X = -0.16169041F;
   private static final float LIGHT_B_Y = 0.80845207F;
   private static final float LIGHT_B_Z = 0.5659165F;
   private static final float AMBIENT_LIGHT = 0.4F;
   private static final float DIRECTIONAL_LIGHT_FACTOR = 0.6F;
   private static final float SHADE_RED_ROUNDING = 0.5F;
   private static final float SHADE_GREEN_ROUNDING = 0.5F;
   private static final float SHADE_BLUE_ROUNDING = 0.5F;
   private static final int SHADE_ALPHA_MASK = -16777216;
   private static final int JITTER_ALPHA_MASK = -16777216;
   private static final int BLEND_ALPHA_MASK = -16777216;
   private static final int RANDOM_STATE_MULTIPLIER = 739982445;
   private static final int RANDOM_STATE_INCREMENT = 695872825;
   private static final int HASH_SEED_MULTIPLIER = -1640531527;
   private static final int HASH_CHANNEL_MULTIPLIER = -2048144789;
   private static final int HASH_FIRST_MIX_MULTIPLIER = 2146121005;
   private static final int HASH_SECOND_MIX_MULTIPLIER = -2073254261;
   private static final float HASH_UNIT_SCALE = 5.9604645E-8F;
   private static final float HEAD_MIN_X = -4.0F;
   private static final float BODY_MIN_X = -4.0F;
   private static final float RIGHT_LEG_MIN_X = -2.0F;
   private static final float LEFT_LEG_MIN_X = -2.0F;
   private static final float HEAD_MIN_Y = -8.0F;
   private static final float HEAD_MIN_Z = -4.0F;
   private static final float BODY_MIN_Z = -2.0F;
   private static final float RIGHT_LEG_MIN_Z = -2.0F;
   private static final float LEFT_LEG_MIN_Z = -2.0F;
   private static final float HEAD_OVERLAY_INFLATION = 0.5F;
   private static final float BODY_OVERLAY_INFLATION = 0.25F;
   private static final float RIGHT_LEG_OVERLAY_INFLATION = 0.25F;
   private static final float LEFT_LEG_OVERLAY_INFLATION = 0.25F;
   private static final float DEFAULT_PIECES_PER_BLOCK = 16.0F;
   private static final float DEFAULT_IDLE_PIECES_PER_SECOND = 4.0F;
   private static final float DEFAULT_PIECE_FLIGHT_SECONDS = 0.45F;
   private static final int DEFAULT_SAND_COLOR = 6199030;
   private static final int INITIAL_RANDOM_STATE = 625341585;
   private static final double DIRECTION_Y_SAMPLE_CENTER = 0.5;
   private static final double DIRECTION_Y_DIVISOR = 128.0;
   private static final double DIRECTION_GOLDEN_ANGLE = 2.399963229728653;

   static float hashUnit(int seed, int channel) {
      int hash = seed * HASH_SEED_MULTIPLIER + channel * HASH_CHANNEL_MULTIPLIER;
      hash ^= hash >>> 16;
      hash *= HASH_FIRST_MIX_MULTIPLIER;
      hash ^= hash >>> 15;
      hash *= HASH_SECOND_MIX_MULTIPLIER;
      hash ^= hash >>> 16;
      return (hash >>> 8) * HASH_UNIT_SCALE;
   }

   private static void emitPieces(
      double budget,
      sg.SkinTrailParticleSystem.Pose pose,
      sg.SkinTrailParticleSystem.Skin skin,
      sg.SkinTrailParticleSystem.World world,
      int light,
      float deltaSeconds,
      double deltaX,
      double deltaY,
      double deltaZ
   ) {
      int pixelSize = Math.max(1, Math.min(3, piecePixelSize));
      int subdivision = Math.max(1, Math.min(8, sandSubdivision));
      int pixelCount = pixelSize * pixelSize;
      int sandCount = pixelCount * subdivision * subdivision;
      double previousBudget = emissionBudget;
      emissionBudget += budget;
      int piecesDue = (int)(emissionBudget / pixelCount);
      if (piecesDue > 0) {
         emissionBudget -= (double)piecesDue * pixelCount;
         int emissionCount = Math.min(piecesDue, 64);
         float inverseDeltaSeconds = deltaSeconds > MIN_DELTA_SECONDS ? 1.0F / deltaSeconds : 0.0F;
         float velocityX = (float)deltaX * inverseDeltaSeconds;
         float velocityY = (float)deltaY * inverseDeltaSeconds;
         float velocityZ = (float)deltaZ * inverseDeltaSeconds;

         for (int pieceIndex = 0; pieceIndex < emissionCount; pieceIndex++) {
            if (activePieces.size() >= 900 || sandParticleCount + sandCount > 9000) {
               emissionBudget = Math.min(emissionBudget, pixelCount);
               return;
            }

            long budgetOrdinal = (long)(pieceIndex + 1) * piecesDue / emissionCount;
            float interpolation = (float)Math.max(
               0.0, Math.min(1.0, ((double)budgetOrdinal * pixelCount - previousBudget) / budget)
            );
            int seed = nextRandomSeed();
            sg.SkinTrailParticleSystem.Piece piece = piecePool.isEmpty() ? new sg.SkinTrailParticleSystem.Piece() : piecePool.remove(piecePool.size() - 1);
            if (!initializePiece(
               piece,
               seed,
               interpolation,
               pixelSize,
               subdivision,
               pose,
               skin,
               world,
               light,
               deltaSeconds,
               velocityX,
               velocityY,
               velocityZ
            )) {
               piecePool.add(piece);
            } else {
               activePieces.add(piece);
               sandParticleCount = sandParticleCount + piece.sandCount;
            }
         }
      }
   }

   public static void renderSand(
      double cameraX,
      double cameraY,
      double cameraZ,
      float lookX,
      float lookY,
      float lookZ,
      float billboardAxisX,
      float billboardAxisY,
      float billboardAxisZ,
      float billboardSideX,
      float billboardSideY,
      float billboardSideZ,
      sg.SkinTrailParticleSystem.Sink sink
   ) {
      sg.SkinTrailParticleSystem.Frame frame = rotationFrame;
      int themeColor = sandColor;
      boolean useThemeColor = useThemeSandColor;
      int pieceIndex = 0;

      for (int pieceCount = activePieces.size(); pieceIndex < pieceCount; pieceIndex++) {
         sg.SkinTrailParticleSystem.Piece piece = activePieces.get(pieceIndex);
         float age = (float)(simulationSeconds - piece.createdAtSeconds);
         if (!(age < piece.flightSeconds)) {
            float impactAge = age - piece.flightSeconds;
            float dragTime = (1.0F - (float)Math.exp(POST_IMPACT_DRAG_EXPONENT * impactAge)) / POST_IMPACT_DRAG_DIVISOR;
            frame.rotate(
               piece, piece.impactAngle + piece.spinSpeed * dragTime
            );
            double worldY = piece.impactY + piece.impactVelocityY * dragTime;
            boolean hasFloor = !Double.isNaN(piece.floorY);
            double floorY = hasFloor ? piece.floorY + SAND_FLOOR_OFFSET : Double.NEGATIVE_INFINITY;
            double minCenterY = floorY
               + (Math.abs(frame.axisY) + Math.abs(frame.sideY)) * piece.pixelSize * SAND_MIN_CENTER_HEIGHT_FACTOR;
            if (worldY < minCenterY) {
               worldY = minCenterY;
            }

            double worldX = Math.max(
               piece.minX,
               Math.min(piece.maxX, piece.impactX + piece.impactVelocityX * dragTime)
            );
            double worldZ = Math.max(
               piece.minZ,
               Math.min(piece.maxZ, piece.impactZ + piece.impactVelocityZ * dragTime)
            );
            worldY = Math.min(worldY, piece.maxY);
            float centerX = (float)(worldX - cameraX);
            float centerY = (float)(worldY - cameraY);
            float centerZ = (float)(worldZ - cameraZ);
            if (!(
               centerX * lookX
                     + centerY * lookY
                     + centerZ * lookZ
                  < SAND_CAMERA_TOLERANCE
            )) {
               float relativeFloorY = hasFloor ? (float)(floorY - cameraY) : NO_SAND_FLOOR_HEIGHT;
               float relativeMaxY = cameraRelativeBound(piece.maxY, cameraY);
               float relativeMinX = cameraRelativeBound(piece.minX, cameraX);
               float relativeMaxX = cameraRelativeBound(piece.maxX, cameraX);
               float relativeMinZ = cameraRelativeBound(piece.minZ, cameraZ);
               float relativeMaxZ = cameraRelativeBound(piece.maxZ, cameraZ);
               float brightness = sampleBrightness(
                  frame, centerX, centerY, centerZ
               );
               int pixelSize = piece.pixelSize;
               int subdivision = piece.subdivision;
               float sandLifetime = piece.sandLifetimeSeconds;
               float fadeDuration = SAND_FADE_OUT_LIFESPAN_FACTOR * sandLifetime;
               float sandHalfSize = (float)Math.sqrt(
                     piece.axisX * piece.axisX
                        + piece.axisY * piece.axisY
                        + piece.axisZ * piece.axisZ
                  )
                  * SAND_PARTICLE_SIZE_FACTOR
                  / subdivision;
               float attachedHalfSize = ATTACHED_SAND_HALF_SIZE / subdivision;
               float halfPatchSize = pixelSize * PATCH_CENTER_FACTOR;
               float inverseDissolveDirectionLength = 1.0F / (Math.abs(piece.dissolveDirectionX) + Math.abs(piece.dissolveDirectionY));
               int sandIndex = 0;

               for (int row = 0; row < pixelSize; row++) {
                  for (int column = 0; column < pixelSize; column++) {
                     int pixelColor = piece.colors[row * pixelSize
                        + column];
                     if (pixelColor >>> 24 == 0) {
                        sandIndex += subdivision * subdivision;
                     } else {
                        for (int subRow = 0; subRow < subdivision; subRow++) {
                           for (int subColumn = 0;
                              subColumn < subdivision;
                              sandIndex++
                           ) {
                              float pixelX = column
                                 + (subColumn + SAND_SUBPIXEL_CENTER_X) / subdivision
                                 - halfPatchSize;
                              float pixelY = row
                                 + (subRow + SAND_SUBPIXEL_CENTER_Y) / subdivision
                                 - halfPatchSize;
                              float dissolvePosition = DISSOLVE_DIRECTION_CENTER
                                 + (
                                       pixelX * piece.dissolveDirectionX
                                          + pixelY * piece.dissolveDirectionY
                                    )
                                    / pixelSize
                                    * inverseDissolveDirectionLength;
                              int seed = piece.seed * 31 + sandIndex;
                              float dissolveDelay = DISSOLVE_DELAY_PER_PIXEL * pixelSize * dissolvePosition
                                 + DISSOLVE_DELAY_JITTER * hashUnit(seed, 1);
                              float dissolveAge = impactAge - dissolveDelay;
                              float sandAge;
                              if (dissolveAge <= 0.0F) {
                                 sandAge = 0.0F;
                              } else if (dissolveAge < DISSOLVE_SMOOTHING_END) {
                                 sandAge = dissolveAge * dissolveAge / DISSOLVE_SMOOTHING_DIVISOR;
                              } else {
                                 sandAge = dissolveAge - DISSOLVE_LINEAR_OFFSET;
                              }

                              float particleLifetime = sandLifetime * (SAND_LIFETIME_BASE + SAND_LIFETIME_RANGE * hashUnit(seed, 2));
                              if (!(sandAge >= particleLifetime)) {
                                 float particleX = centerX
                                    + frame.axisX * pixelX
                                    + frame.sideX * pixelY;
                                 float particleY = centerY
                                    + frame.axisY * pixelX
                                    + frame.sideY * pixelY;
                                 float particleZ = centerZ
                                    + frame.axisZ * pixelX
                                    + frame.sideZ * pixelY;
                                 float alpha = 1.0F;
                                 float billboardBlend = 0.0F;
                                 float shrink = 1.0F;
                                 if (sandAge > 0.0F) {
                                    int directionOffset = (int)(hashUnit(seed, 3) * SAND_DIRECTION_INDEX_SCALE) * 3;
                                    float driftDistance = (SAND_MIN_DRIFT_SPEED + SAND_DRIFT_SPEED_RANGE * hashUnit(seed, 4)) * sandAge;
                                    particleX += UNIT_DIRECTIONS[directionOffset] * driftDistance;
                                    particleY += UNIT_DIRECTIONS[directionOffset + 1] * driftDistance
                                       + SAND_UPWARD_ACCELERATION * sandAge * sandAge;
                                    particleZ += UNIT_DIRECTIONS[directionOffset + 2] * driftDistance;
                                    alpha = Math.min(
                                       1.0F, (particleLifetime - sandAge) / fadeDuration
                                    );
                                    float blendProgress = Math.min(1.0F, sandAge / BILLBOARD_BLEND_DURATION);
                                    billboardBlend = blendProgress
                                       * blendProgress
                                       * (BILLBOARD_BLEND_CUBIC - 2.0F * blendProgress);
                                    shrink = SAND_SHRINK_BASE + SAND_SHRINK_RANGE * alpha;
                                    float collisionHalfSize = sandHalfSize * shrink;
                                    particleY = Math.max(
                                       relativeFloorY + collisionHalfSize,
                                       Math.min(relativeMaxY - collisionHalfSize, particleY)
                                    );
                                    particleX = Math.max(
                                       relativeMinX + collisionHalfSize,
                                       Math.min(relativeMaxX - collisionHalfSize, particleX)
                                    );
                                    particleZ = Math.max(
                                       relativeMinZ + collisionHalfSize,
                                       Math.min(relativeMaxZ - collisionHalfSize, particleZ)
                                    );
                                 }

                                 if (!(
                                    particleX * lookX
                                          + particleY * lookY
                                          + particleZ * lookZ
                                       <= 0.0F
                                 )) {
                                    float attachedAxisScale = attachedHalfSize
                                       * (1.0F - billboardBlend)
                                       * shrink;
                                    float billboardAxisScale = sandHalfSize
                                       * billboardBlend
                                       * shrink;
                                    int color;
                                    if (billboardBlend > 0.0F) {
                                       color = shadeColor(
                                          pixelColor,
                                          brightness + (SAND_TARGET_BRIGHTNESS - brightness) * billboardBlend
                                       );
                                       color = jitterBrightness(
                                          color, (hashUnit(seed, 5) - SAND_COLOR_JITTER_CENTER) * 2.0F * SAND_COLOR_JITTER_RANGE * billboardBlend
                                       );
                                       if (useThemeColor) {
                                          float themeProgress = Math.min(1.0F, sandAge / particleLifetime * THEME_BLEND_TIME_SCALE);
                                          color = blendColor(
                                             color,
                                             themeColor,
                                             themeProgress * themeProgress * (THEME_BLEND_CUBIC - 2.0F * themeProgress) * THEME_BLEND_MAX
                                          );
                                       }
                                    } else {
                                       color = shadeColor(pixelColor, brightness);
                                    }

                                    int packedAlpha = (int)(alpha * SAND_ALPHA_SCALE + SAND_ALPHA_ROUNDING);
                                    if (packedAlpha > 0) {
                                       sink.quad(
                                          particleX,
                                          particleY,
                                          particleZ,
                                          frame.axisX * attachedAxisScale + billboardAxisX * billboardAxisScale,
                                          frame.axisY * attachedAxisScale + billboardAxisY * billboardAxisScale,
                                          frame.axisZ * attachedAxisScale + billboardAxisZ * billboardAxisScale,
                                          frame.sideX * attachedAxisScale + billboardSideX * billboardAxisScale,
                                          frame.sideY * attachedAxisScale
                                             + billboardSideY * billboardAxisScale,
                                          frame.sideZ * attachedAxisScale
                                             + billboardSideZ * billboardAxisScale,
                                          color & SAND_RGB_MASK | packedAlpha << 24,
                                          piece.light
                                       );
                                    }
                                 }
                              }

                              subColumn++;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   static List<sg.SkinTrailParticleSystem.Piece> getPieces() {
      return activePieces;
   }

   private static void prepareCollision(sg.SkinTrailParticleSystem.Piece piece, float maxFlightSeconds, sg.SkinTrailParticleSystem.World world) {
      sg.SkinTrailParticleSystem.Piece trajectory = piece;
      float flightSeconds = maxFlightSeconds;
      float normalX = 0.0F;
      float normalY = 0.0F;
      float normalZ = 0.0F;
      boolean collided = false;
      double floorY = Double.NaN;
      if (world != null) {
         for (float segmentStart = 0.0F; segmentStart < flightSeconds; segmentStart += COLLISION_SEGMENT_STEP) {
            float segmentEnd = Math.min(flightSeconds, segmentStart + COLLISION_TRACE_STEP);
            double hitFraction = world.clipFraction(
               trajectory.getX(segmentStart),
               trajectory.getY(segmentStart),
               trajectory.getZ(segmentStart),
               trajectory.getX(segmentEnd),
               trajectory.getY(segmentEnd),
               trajectory.getZ(segmentEnd),
               collisionNormal
            );
            if (!Double.isNaN(hitFraction)) {
               collided = true;
               normalX = collisionNormal[0];
               normalY = collisionNormal[1];
               normalZ = collisionNormal[2];
               flightSeconds = segmentStart
                  + (float)hitFraction * (segmentEnd - segmentStart);
               if (normalY > MIN_UPWARD_COLLISION_NORMAL) {
                  floorY = trajectory.getY(segmentStart)
                     + hitFraction
                        * (trajectory.getY(segmentEnd) - trajectory.getY(segmentStart));
               }
               break;
            }
         }

         if (Double.isNaN(floorY)) {
            double floorRayStartY = trajectory.getY(flightSeconds) + FLOOR_RAY_START_OFFSET;
            double floorHitFraction = world.clipFraction(
               trajectory.getX(flightSeconds),
               floorRayStartY,
               trajectory.getZ(flightSeconds),
               trajectory.getX(flightSeconds),
               floorRayStartY - FLOOR_RAY_DEPTH,
               trajectory.getZ(flightSeconds),
               collisionNormal
            );
            if (!Double.isNaN(floorHitFraction) && collisionNormal[1] > MIN_FLOOR_NORMAL_Y) {
               floorY = floorRayStartY - floorHitFraction * FLOOR_RAY_HIT_DEPTH;
            }
         }

         if (!Double.isNaN(floorY)) {
            float floorContactTime = findFloorContactTime(trajectory, floorY, flightSeconds);
            if (!Float.isNaN(floorContactTime)) {
               flightSeconds = floorContactTime;
               collided = true;
               normalX = 0.0F;
               normalY = 1.0F;
               normalZ = 0.0F;
            }
         }
      }

      trajectory.collided = collided;
      trajectory.flightSeconds = flightSeconds;
      trajectory.impactX = trajectory.getX(flightSeconds);
      trajectory.impactY = trajectory.getY(flightSeconds);
      trajectory.impactZ = trajectory.getZ(flightSeconds);
      float dragFactor = (float)Math.exp(IMPACT_DRAG_EXPONENT * flightSeconds);
      float velocityX = trajectory.initialVelocityX * dragFactor;
      float velocityY = IMPACT_TERMINAL_Y_SPEED + (trajectory.initialVelocityY - IMPACT_TERMINAL_Y_BASE) * dragFactor;
      float velocityZ = trajectory.initialVelocityZ * dragFactor;
      if (collided) {
         float normalVelocity = velocityX * normalX
            + velocityY * normalY
            + velocityZ * normalZ;
         if (normalVelocity < 0.0F) {
            float tangentVelocityX = velocityX - normalVelocity * normalX;
            float tangentVelocityY = velocityY - normalVelocity * normalY;
            float tangentVelocityZ = velocityZ - normalVelocity * normalZ;
            velocityX = tangentVelocityX * TANGENTIAL_X_DAMPING - normalVelocity * NORMAL_X_RESTITUTION * normalX;
            velocityY = tangentVelocityY * TANGENTIAL_Y_DAMPING - normalVelocity * NORMAL_Y_RESTITUTION * normalY;
            velocityZ = tangentVelocityZ * TANGENTIAL_Z_DAMPING - normalVelocity * NORMAL_Z_RESTITUTION * normalZ;
         }
      }

      trajectory.impactVelocityX = velocityX;
      trajectory.impactVelocityY = velocityY;
      trajectory.impactVelocityZ = velocityZ;
      trajectory.impactAngle = trajectory.spinSpeed * flightSeconds;
      trajectory.floorY = floorY;
      calculateCollisionBounds(
         trajectory,
         world,
         collided ? normalX : 0.0F,
         collided ? normalY : 0.0F,
         collided ? normalZ : 0.0F
      );
   }

   static float rotatedHalfHeight(sg.SkinTrailParticleSystem.Piece piece, float angle) {
      float cosine = (float)Math.cos(angle);
      float sine = (float)Math.sin(angle);
      float oneMinusCosine = 1.0F - cosine;
      float spinAxisX = piece.spinAxisX;
      float spinAxisY = piece.spinAxisY;
      float spinAxisZ = piece.spinAxisZ;
      float axisProjection = (
            spinAxisX * piece.axisX
               + spinAxisY * piece.axisY
               + spinAxisZ * piece.axisZ
         )
         * oneMinusCosine;
      float sideProjection = (
            spinAxisX * piece.sideX
               + spinAxisY * piece.sideY
               + spinAxisZ * piece.sideZ
         )
         * oneMinusCosine;
      float rotatedAxisY = piece.axisY * cosine
         + (spinAxisZ * piece.axisX - spinAxisX * piece.axisZ) * sine
         + spinAxisY * axisProjection;
      float rotatedSideY = piece.sideY * cosine
         + (spinAxisZ * piece.sideX - spinAxisX * piece.sideZ) * sine
         + spinAxisY * sideProjection;
      return (Math.abs(rotatedAxisY) + Math.abs(rotatedSideY)) * piece.pixelSize * ROTATED_HEIGHT_HALF_PATCH;
   }

   private static int selectSpawnPart(float randomValue) {
      int totalArea = 0;

      for (int areaPartIndex = 0; areaPartIndex < 4; areaPartIndex++) {
         if ((spawnPartMask & 1 << areaPartIndex) != 0) {
            totalArea += PART_WIDTHS[areaPartIndex] * PART_HEIGHTS[areaPartIndex];
         }
      }

      if (totalArea == 0) {
         return -1;
      }

      int selectedArea = (int)(randomValue * totalArea);

      for (int selectedPartIndex = 0; selectedPartIndex < 4; selectedPartIndex++) {
         if ((spawnPartMask & 1 << selectedPartIndex) != 0) {
            selectedArea -= PART_WIDTHS[selectedPartIndex] * PART_HEIGHTS[selectedPartIndex];
            if (selectedArea < 0) {
               return selectedPartIndex;
            }
         }
      }

      return 1;
   }

   public static void renderFlyingPieces(
      double cameraX,
      double cameraY,
      double cameraZ,
      float lookX,
      float lookY,
      float lookZ,
      sg.SkinTrailParticleSystem.Sink sink
   ) {
      sg.SkinTrailParticleSystem.Frame frame = rotationFrame;
      int pieceIndex = 0;

      for (int pieceCount = activePieces.size(); pieceIndex < pieceCount; pieceIndex++) {
         sg.SkinTrailParticleSystem.Piece piece = activePieces.get(pieceIndex);
         float age = (float)(simulationSeconds - piece.createdAtSeconds);
         if (!(age < 0.0F) && !(age >= piece.flightSeconds)) {
            float centerX = (float)(piece.getX(age) - cameraX);
            float centerY = (float)(piece.getY(age) - cameraY);
            float centerZ = (float)(piece.getZ(age) - cameraZ);
            if (!(
               centerX * lookX
                     + centerY * lookY
                     + centerZ * lookZ
                  < FLYING_CAMERA_TOLERANCE
            )) {
               frame.rotate(piece, piece.spinSpeed * age);
               float brightness = sampleBrightness(
                  frame, centerX, centerY, centerZ
               );
               int pixelSize = piece.pixelSize;
               float halfPixelSize = pixelSize * FLYING_HALF_PATCH_FACTOR;
               float halfAxisX = frame.axisX * FLYING_AXIS_HALF_X;
               float halfAxisY = frame.axisY * FLYING_AXIS_HALF_Y;
               float halfAxisZ = frame.axisZ * FLYING_AXIS_HALF_Z;
               float halfSideX = frame.sideX * FLYING_SIDE_HALF_X;
               float halfSideY = frame.sideY * FLYING_SIDE_HALF_Y;
               float halfSideZ = frame.sideZ * FLYING_SIDE_HALF_Z;

               for (int row = 0; row < pixelSize; row++) {
                  for (int column = 0; column < pixelSize; column++) {
                     int pixelColor = piece.colors[row * pixelSize
                        + column];
                     if (pixelColor >>> 24 != 0) {
                        float pixelX = column + FLYING_PIXEL_CENTER_X - halfPixelSize;
                        float pixelY = row + FLYING_PIXEL_CENTER_Y - halfPixelSize;
                        sink.quad(
                           centerX
                              + frame.axisX * pixelX
                              + frame.sideX * pixelY,
                           centerY
                              + frame.axisY * pixelX
                              + frame.sideY * pixelY,
                           centerZ
                              + frame.axisZ * pixelX
                              + frame.sideZ * pixelY,
                           halfAxisX,
                           halfAxisY,
                           halfAxisZ,
                           halfSideX,
                           halfSideY,
                           halfSideZ,
                           shadeColor(pixelColor, brightness),
                           piece.light
                        );
                     }
                  }
               }
            }
         }
      }
   }

   public static void reset() {
      piecePool.addAll(activePieces);
      activePieces.clear();
      hasPreviousPose = false;
      emissionBudget = 0.0;
      sandParticleCount = 0;
   }

   private static int shadeColor(int color, float brightness) {
      int red = (int)((color >> 16 & 0xFF) * brightness + SHADE_RED_ROUNDING);
      int green = (int)((color >> 8 & 0xFF) * brightness + SHADE_GREEN_ROUNDING);
      int blue = (int)((color & 0xFF) * brightness + SHADE_BLUE_ROUNDING);
      return color & SHADE_ALPHA_MASK | red << 16 | green << 8 | blue;
   }

   private static void calculateCollisionBounds(
      sg.SkinTrailParticleSystem.Piece piece,
      sg.SkinTrailParticleSystem.World world,
      float normalX,
      float normalY,
      float normalZ
   ) {
      sg.SkinTrailParticleSystem.Piece trajectory = piece;
      trajectory.minX = Double.NEGATIVE_INFINITY;
      trajectory.maxX = Double.POSITIVE_INFINITY;
      trajectory.minZ = Double.NEGATIVE_INFINITY;
      trajectory.maxZ = Double.POSITIVE_INFINITY;
      trajectory.maxY = Double.POSITIVE_INFINITY;
      if (world != null) {
         double traceX = trajectory.impactX + normalX * COLLISION_X_OFFSET;
         double traceY = trajectory.impactY + normalY * COLLISION_Y_OFFSET;
         double traceZ = trajectory.impactZ + normalZ * COLLISION_Z_OFFSET;
         double hitFraction = world.clipFraction(
            traceX,
            traceY,
            traceZ,
            traceX - 1.0,
            traceY,
            traceZ,
            collisionNormal
         );
         trajectory.minX = Double.isNaN(hitFraction)
            ? Double.NEGATIVE_INFINITY
            : traceX - 1.0 * hitFraction;
         hitFraction = world.clipFraction(
            traceX,
            traceY,
            traceZ,
            traceX + 1.0,
            traceY,
            traceZ,
            collisionNormal
         );
         trajectory.maxX = Double.isNaN(hitFraction)
            ? Double.POSITIVE_INFINITY
            : traceX + 1.0 * hitFraction;
         hitFraction = world.clipFraction(
            traceX,
            traceY,
            traceZ,
            traceX,
            traceY,
            traceZ - 1.0,
            collisionNormal
         );
         trajectory.minZ = Double.isNaN(hitFraction)
            ? Double.NEGATIVE_INFINITY
            : traceZ - 1.0 * hitFraction;
         hitFraction = world.clipFraction(
            traceX,
            traceY,
            traceZ,
            traceX,
            traceY,
            traceZ + 1.0,
            collisionNormal
         );
         trajectory.maxZ = Double.isNaN(hitFraction)
            ? Double.POSITIVE_INFINITY
            : traceZ + 1.0 * hitFraction;
         hitFraction = world.clipFraction(
            traceX,
            traceY,
            traceZ,
            traceX,
            traceY + CEILING_TRACE_HEIGHT,
            traceZ,
            collisionNormal
         );
         trajectory.maxY = Double.isNaN(hitFraction)
            ? Double.POSITIVE_INFINITY
            : traceY + CEILING_HIT_HEIGHT * hitFraction;
      }
   }

   private static float cameraRelativeBound(double bound, double cameraCoordinate) {
      if (bound == Double.POSITIVE_INFINITY) {
         return POSITIVE_BOUND_SENTINEL;
      } else {
         return bound == Double.NEGATIVE_INFINITY ? NEGATIVE_BOUND_SENTINEL : (float)(bound - cameraCoordinate);
      }
   }

   static int compositeOverlay(int baseColor, int overlayColor) {
      int overlayAlpha = overlayColor >>> 24;
      if (overlayAlpha == 0) {
         return baseColor;
      } else if (overlayAlpha != 255 && baseColor >>> 24 != 0) {
         int red = (
               (overlayColor >> 16 & 0xFF) * overlayAlpha + (baseColor >> 16 & 0xFF) * (255 - overlayAlpha)
            )
            / 255;
         int green = (
               (overlayColor >> 8 & 0xFF) * overlayAlpha + (baseColor >> 8 & 0xFF) * (255 - overlayAlpha)
            )
            / 255;
         int blue = (
               (overlayColor & 0xFF) * overlayAlpha + (baseColor & 0xFF) * (255 - overlayAlpha)
            )
            / 255;
         return COMPOSITED_OPAQUE_ALPHA | red << 16 | green << 8 | blue;
      } else {
         return overlayColor | OVERLAY_OPAQUE_ALPHA;
      }
   }

   public static int getPieceCount() {
      return activePieces.size();
   }

   static {
      for (int directionIndex = 0; directionIndex < 256; directionIndex++) {
         double y = 1.0 - (directionIndex + DIRECTION_Y_SAMPLE_CENTER) / DIRECTION_Y_DIVISOR;
         double radialLength = Math.sqrt(Math.max(0.0, 1.0 - y * y));
         double azimuth = directionIndex * DIRECTION_GOLDEN_ANGLE;
         UNIT_DIRECTIONS[directionIndex * 3] = (float)(Math.cos(azimuth) * radialLength);
         UNIT_DIRECTIONS[directionIndex * 3 + 1] = (float)y;
         UNIT_DIRECTIONS[directionIndex * 3 + 2] = (float)(Math.sin(azimuth) * radialLength);
      }

      rotationFrame = new sg.SkinTrailParticleSystem.Frame();
   }

   public static void update(
      double nowSeconds,
      float deltaSeconds,
      sg.SkinTrailParticleSystem.Pose pose,
      sg.SkinTrailParticleSystem.Skin skin,
      sg.SkinTrailParticleSystem.World world,
      int light,
      boolean spawnAllowed
   ) {
      simulationSeconds = nowSeconds;

      for (int pieceIndex = activePieces.size() - 1; pieceIndex >= 0; pieceIndex--) {
         sg.SkinTrailParticleSystem.Piece piece = activePieces.get(pieceIndex);
         if (simulationSeconds - piece.createdAtSeconds > piece.totalLifetimeSeconds) {
            sandParticleCount = sandParticleCount - piece.sandCount;
            int lastIndex = activePieces.size() - 1;
            activePieces.set(pieceIndex, activePieces.get(lastIndex));
            activePieces.remove(lastIndex);
            piecePool.add(piece);
         }
      }

      if (spawnAllowed && pose != null && pose.valid && skin != null) {
         if (hasPreviousPose) {
            double deltaX = pose.playerX - previousPose.playerX;
            double deltaY = pose.playerY - previousPose.playerY;
            double deltaZ = pose.playerZ - previousPose.playerZ;
            double poseDistance = Math.sqrt(
               deltaX * deltaX
                  + deltaY * deltaY
                  + deltaZ * deltaZ
            );
            if (poseDistance > MAX_POSE_JUMP_DISTANCE) {
               hasPreviousPose = false;
               emissionBudget = 0.0;
            } else {
               double budget = poseDistance * piecesPerBlock + deltaSeconds * idlePiecesPerSecond;
               if (budget > 0.0) {
                  emitPieces(
                     budget,
                     pose,
                     skin,
                     world,
                     light,
                     deltaSeconds,
                     deltaX,
                     deltaY,
                     deltaZ
                  );
               }
            }
         }

         previousPose.copyFrom(pose);
         hasPreviousPose = true;
      } else {
         hasPreviousPose = false;
         emissionBudget = 0.0;
      }
   }

   private static int blendColor(int color, int targetColor, float blend) {
      int red = (int)(
         (color >> 16 & 0xFF) + ((targetColor >> 16 & 0xFF) - (color >> 16 & 0xFF)) * blend
      );
      int green = (int)(
         (color >> 8 & 0xFF) + ((targetColor >> 8 & 0xFF) - (color >> 8 & 0xFF)) * blend
      );
      int blue = (int)(
         (color & 0xFF) + ((targetColor & 0xFF) - (color & 0xFF)) * blend
      );
      return color & BLEND_ALPHA_MASK | red << 16 | green << 8 | blue;
   }

   private SkinTrailParticleSystem() {
   }

   public static int getSandParticleCount() {
      return sandParticleCount;
   }

   private static float sampleBrightness(
      sg.SkinTrailParticleSystem.Frame frame, float centerX, float centerY, float centerZ
   ) {
      float normalX = frame.normalX;
      float normalY = frame.normalY;
      float normalZ = frame.normalZ;
      if (normalX * centerX
            + normalY * centerY
            + normalZ * centerZ
         > 0.0F) {
         normalX = -normalX;
         normalY = -normalY;
         normalZ = -normalZ;
      }

      float directionalLight = Math.max(0.0F, normalX * LIGHT_A_X + normalY * LIGHT_A_Y + normalZ * LIGHT_A_Z)
         + Math.max(0.0F, normalX * LIGHT_B_X + normalY * LIGHT_B_Y + normalZ * LIGHT_B_Z);
      return Math.min(1.0F, AMBIENT_LIGHT + DIRECTIONAL_LIGHT_FACTOR * directionalLight);
   }

   private static int nextRandomSeed() {
      randomState = randomState * RANDOM_STATE_MULTIPLIER + RANDOM_STATE_INCREMENT;
      return randomState;
   }

   private static float findFloorContactTime(sg.SkinTrailParticleSystem.Piece piece, double floorY, float maxFlightSeconds) {
      double contactY = floorY + FLOOR_CONTACT_OFFSET;
      float timeStep = FLOOR_SEARCH_STEP;
      float searchStart = Math.min(maxFlightSeconds, piece.getApexTime());
      float previousTime = searchStart;
      if (piece.getY(searchStart) - rotatedHalfHeight(piece, piece.spinSpeed * searchStart)
         <= contactY) {
         return searchStart;
      }

      for (float sampleTime = searchStart + timeStep;
         sampleTime < maxFlightSeconds + timeStep;
         sampleTime += timeStep
      ) {
         float clampedTime = Math.min(sampleTime, maxFlightSeconds);
         if (piece.getY(clampedTime) - rotatedHalfHeight(piece, piece.spinSpeed * clampedTime)
            <= contactY) {
            float lowerTime = previousTime;
            float upperTime = clampedTime;

            for (int refinement = 0; refinement < 8; refinement++) {
               float midTime = (lowerTime + upperTime) * FLOOR_BINARY_MID_FACTOR;
               if (piece.getY(midTime) - rotatedHalfHeight(piece, piece.spinSpeed * midTime)
                  <= contactY) {
                  upperTime = midTime;
               } else {
                  lowerTime = midTime;
               }
            }

            return lowerTime;
         }

         previousTime = clampedTime;
      }

      return Float.NaN;
   }

   private static boolean initializePiece(
      sg.SkinTrailParticleSystem.Piece piece,
      int seed,
      float interpolation,
      int pixelSize,
      int subdivision,
      sg.SkinTrailParticleSystem.Pose pose,
      sg.SkinTrailParticleSystem.Skin skin,
      sg.SkinTrailParticleSystem.World world,
      int light,
      float deltaSeconds,
      float velocityX,
      float velocityY,
      float velocityZ
   ) {
      int selectedPart = -1;
      int patchColumn = 0;
      int patchRow = 0;
      boolean hasOverlayPixels = false;
      int[] colors = piece.colors;
      if (colors == null) {
         colors = new int[9];
         piece.colors = colors;
      }

      for (int selectionAttempt = 0; selectionAttempt < 4 && selectedPart < 0; selectionAttempt++) {
         int partIndex = selectSpawnPart(hashUnit(seed, 10 + selectionAttempt));
         if (partIndex < 0) {
            return false;
         }

         int partWidth = PART_WIDTHS[partIndex];
         int partHeight = PART_HEIGHTS[partIndex];
         int candidatePixelSize = Math.min(pixelSize, Math.min(partWidth, partHeight));
         int candidateColumn = (int)(
            hashUnit(seed, 20 + selectionAttempt) * (partWidth - candidatePixelSize + 1)
         );
         int candidateRow = (int)(
            hashUnit(seed, 30 + selectionAttempt) * (partHeight - candidatePixelSize + 1)
         );
         boolean layerVisible = pose.layerVisible[partIndex];
         boolean hasOpaquePixels = false;
         boolean hasOpaqueOverlayPixels = false;

         for (int sampleRow = 0; sampleRow < candidatePixelSize; sampleRow++) {
            for (int sampleColumn = 0; sampleColumn < candidatePixelSize; sampleColumn++) {
               int skinU = PART_DEPTHS[partIndex] * 2
                  + partWidth
                  + candidateColumn
                  + sampleColumn;
               int skinV = PART_DEPTHS[partIndex] + candidateRow + sampleRow;
               int baseColor = skin.sample(
                  BASE_SKIN_U[partIndex] + skinU, BASE_SKIN_V[partIndex] + skinV
               );
               int overlayColor = layerVisible
                  ? skin.sample(
                     OVERLAY_SKIN_U[partIndex] + skinU, OVERLAY_SKIN_V[partIndex] + skinV
                  )
                  : 0;
               int compositedColor = compositeOverlay(baseColor, overlayColor);
               colors[sampleRow * candidatePixelSize + sampleColumn] = compositedColor;
               hasOpaquePixels |= compositedColor >>> 24 != 0;
               hasOpaqueOverlayPixels |= overlayColor >>> 24 != 0;
            }
         }

         if (hasOpaquePixels) {
            selectedPart = partIndex;
            patchColumn = candidateColumn;
            patchRow = candidateRow;
            hasOverlayPixels = hasOpaqueOverlayPixels;
            pixelSize = candidatePixelSize;
         }
      }

      if (selectedPart < 0) {
         return false;
      }

      int selectedPartWidth = PART_WIDTHS[selectedPart];
      int selectedPartHeight = PART_HEIGHTS[selectedPart];
      float inflation = hasOverlayPixels ? OVERLAY_INFLATION[selectedPart] : 0.0F;
      float widthScale = (selectedPartWidth + 2.0F * inflation) / selectedPartWidth;
      float heightScale = (selectedPartHeight + 2.0F * inflation) / selectedPartHeight;
      float halfPixelSize = pixelSize * PATCH_HALF_SIZE_FACTOR;
      float patchModelX = PART_MIN_X[selectedPart]
         + selectedPartWidth
         + inflation
         - (patchColumn + halfPixelSize) * widthScale;
      float patchModelY = PART_MIN_Y[selectedPart]
         - inflation
         + (patchRow + halfPixelSize) * heightScale;
      float patchModelZ = PART_MIN_Z[selectedPart] + PART_DEPTHS[selectedPart] + inflation;
      float[] currentMatrices = pose.partMatrices;
      float[] previousMatrices = previousPose.partMatrices;
      int matrixOffset = selectedPart * 16;
      float patchX = patchModelX / PATCH_CENTER_X_UNITS;
      float patchY = patchModelY / PATCH_CENTER_Y_UNITS;
      float patchZ = patchModelZ / PATCH_CENTER_Z_UNITS;
      double currentWorldX = pose.cameraX
         + (
            currentMatrices[matrixOffset] * patchX
               + currentMatrices[matrixOffset + 4] * patchY
               + currentMatrices[matrixOffset + 8] * patchZ
               + currentMatrices[matrixOffset + 12]
         );
      double currentWorldY = pose.cameraY
         + (
            currentMatrices[matrixOffset + 1] * patchX
               + currentMatrices[matrixOffset + 5] * patchY
               + currentMatrices[matrixOffset + 9] * patchZ
               + currentMatrices[matrixOffset + 13]
         );
      double currentWorldZ = pose.cameraZ
         + (
            currentMatrices[matrixOffset + 2] * patchX
               + currentMatrices[matrixOffset + 6] * patchY
               + currentMatrices[matrixOffset + 10] * patchZ
               + currentMatrices[matrixOffset + 14]
         );
      double previousWorldX = previousPose.cameraX
         + (
            previousMatrices[matrixOffset] * patchX
               + previousMatrices[matrixOffset + 4] * patchY
               + previousMatrices[matrixOffset + 8] * patchZ
               + previousMatrices[matrixOffset + 12]
         );
      double previousWorldY = previousPose.cameraY
         + (
            previousMatrices[matrixOffset + 1] * patchX
               + previousMatrices[matrixOffset + 5] * patchY
               + previousMatrices[matrixOffset + 9] * patchZ
               + previousMatrices[matrixOffset + 13]
         );
      double previousWorldZ = previousPose.cameraZ
         + (
            previousMatrices[matrixOffset + 2] * patchX
               + previousMatrices[matrixOffset + 6] * patchY
               + previousMatrices[matrixOffset + 10] * patchZ
               + previousMatrices[matrixOffset + 14]
         );
      float axisX = -currentMatrices[matrixOffset] * widthScale / PATCH_AXIS_X_UNITS;
      float axisY = -currentMatrices[matrixOffset + 1] * widthScale / PATCH_AXIS_Y_UNITS;
      float axisZ = -currentMatrices[matrixOffset + 2] * widthScale / PATCH_AXIS_Z_UNITS;
      float sideX = currentMatrices[matrixOffset + 4] * heightScale / PATCH_SIDE_X_UNITS;
      float sideY = currentMatrices[matrixOffset + 5] * heightScale / PATCH_SIDE_Y_UNITS;
      float sideZ = currentMatrices[matrixOffset + 6] * heightScale / PATCH_SIDE_Z_UNITS;
      float normalX = currentMatrices[matrixOffset + 8];
      float normalY = currentMatrices[matrixOffset + 9];
      float normalZ = currentMatrices[matrixOffset + 10];
      float normalLength = (float)Math.sqrt(
         normalX * normalX
            + normalY * normalY
            + normalZ * normalZ
      );
      if (normalLength < MIN_NORMAL_LENGTH) {
         return false;
      }

      normalX /= normalLength;
      normalY /= normalLength;
      normalZ /= normalLength;
      sg.SkinTrailParticleSystem.Piece initializedPiece = piece;
      initializedPiece.seed = seed;
      initializedPiece.pixelSize = pixelSize;
      initializedPiece.subdivision = subdivision;
      initializedPiece.sandCount = pixelSize * pixelSize * subdivision * subdivision;
      initializedPiece.light = light;
      initializedPiece.createdAtSeconds = simulationSeconds - (1.0 - interpolation) * deltaSeconds;
      initializedPiece.startX = previousWorldX
         + (currentWorldX - previousWorldX) * interpolation
         + normalX * SPAWN_NORMAL_X_OFFSET;
      initializedPiece.startY = previousWorldY
         + (currentWorldY - previousWorldY) * interpolation
         + normalY * SPAWN_NORMAL_Y_OFFSET;
      initializedPiece.startZ = previousWorldZ
         + (currentWorldZ - previousWorldZ) * interpolation
         + normalZ * SPAWN_NORMAL_Z_OFFSET;
      initializedPiece.axisX = axisX;
      initializedPiece.axisY = axisY;
      initializedPiece.axisZ = axisZ;
      initializedPiece.sideX = sideX;
      initializedPiece.sideY = sideY;
      initializedPiece.sideZ = sideZ;
      initializedPiece.normalX = normalX;
      initializedPiece.normalY = normalY;
      initializedPiece.normalZ = normalZ;
      float axisLength = (float)Math.sqrt(
         axisX * axisX
            + axisY * axisY
            + axisZ * axisZ
      );
      float spread = pieceSpread;
      float outwardSpeed = (MIN_OUTWARD_SPEED + OUTWARD_SPEED_RANGE * hashUnit(seed, 1)) * spread;
      float upwardSpeed = (MIN_UPWARD_SPEED + UPWARD_SPEED_RANGE * hashUnit(seed, 2)) * spread;
      float tangentSpeedScale = (hashUnit(seed, 3) - TANGENT_SPEED_CENTER)
         * TANGENT_SPEED_RANGE
         * spread
         / Math.max(axisLength, MIN_AXIS_LENGTH);
      initializedPiece.initialVelocityX = normalX * outwardSpeed
         + axisX * tangentSpeedScale
         + velocityX * INHERITED_VELOCITY_X_FACTOR;
      initializedPiece.initialVelocityY = normalY * outwardSpeed
         + upwardSpeed
         + axisY * tangentSpeedScale
         + velocityY * INHERITED_VELOCITY_Y_FACTOR;
      initializedPiece.initialVelocityZ = normalZ * outwardSpeed
         + axisZ * tangentSpeedScale
         + velocityZ * INHERITED_VELOCITY_Z_FACTOR;
      int spinDirectionOffset = (int)(hashUnit(seed, 4) * SPIN_DIRECTION_INDEX_SCALE) * 3;
      initializedPiece.spinAxisX = UNIT_DIRECTIONS[spinDirectionOffset];
      initializedPiece.spinAxisY = UNIT_DIRECTIONS[spinDirectionOffset + 1];
      initializedPiece.spinAxisZ = UNIT_DIRECTIONS[spinDirectionOffset + 2];
      initializedPiece.spinSpeed = (MIN_SPIN_SPEED + SPIN_SPEED_RANGE * hashUnit(seed, 5))
         * (hashUnit(seed, 6) < NEGATIVE_SPIN_CHANCE ? NEGATIVE_SPIN_SIGN : 1.0F)
         * (SPIN_SCALE_BASE + SPIN_SCALE_RANGE * Math.min(spread, SPIN_SPREAD_CAP));
      float dissolveAngle = hashUnit(seed, 7) * DISSOLVE_FULL_TURN;
      initializedPiece.dissolveDirectionX = (float)Math.cos(dissolveAngle);
      initializedPiece.dissolveDirectionY = (float)Math.sin(dissolveAngle);
      initializedPiece.sandLifetimeSeconds = Math.max(MIN_SAND_LIFETIME, sandLifetimeSeconds);
      prepareCollision(initializedPiece, Math.max(MIN_FLIGHT_SECONDS, pieceFlightSeconds) * (FLIGHT_TIME_BASE + FLIGHT_TIME_RANGE * hashUnit(seed, 8)), world);
      initializedPiece.totalLifetimeSeconds = initializedPiece.flightSeconds
         + LIFETIME_DISSOLVE_PIXEL_DELAY * pixelSize
         + LIFETIME_DISSOLVE_JITTER
         + LIFETIME_DISSOLVE_SMOOTHING
         + initializedPiece.sandLifetimeSeconds * LIFETIME_SAND_FACTOR
         + LIFETIME_PADDING;
      return true;
   }

   private static int jitterBrightness(int color, float jitter) {
      float brightness = 1.0F + jitter;
      int red = Math.min(255, (int)((color >> 16 & 0xFF) * brightness));
      int green = Math.min(255, (int)((color >> 8 & 0xFF) * brightness));
      int blue = Math.min(255, (int)((color & 0xFF) * brightness));
      return color & JITTER_ALPHA_MASK | red << 16 | green << 8 | blue;
   }

   private static final class Frame {
      float axisX;
      float axisY;
      float axisZ;
      float sideX;
      float sideY;
      float sideZ;
      float normalX;
      float normalY;
      float normalZ;

      void rotate(sg.SkinTrailParticleSystem.Piece piece, float angle) {
         float cosine = (float)Math.cos(angle);
         float sine = (float)Math.sin(angle);
         float oneMinusCosine = 1.0F - cosine;
         float spinAxisX = piece.spinAxisX;
         float spinAxisY = piece.spinAxisY;
         float spinAxisZ = piece.spinAxisZ;
         float projection = (
               spinAxisX * piece.axisX
                  + spinAxisY * piece.axisY
                  + spinAxisZ * piece.axisZ
            )
            * oneMinusCosine;
         this.axisX = piece.axisX * cosine
            + (spinAxisY * piece.axisZ - spinAxisZ * piece.axisY) * sine
            + spinAxisX * projection;
         this.axisY = piece.axisY * cosine
            + (spinAxisZ * piece.axisX - spinAxisX * piece.axisZ) * sine
            + spinAxisY * projection;
         this.axisZ = piece.axisZ * cosine
            + (spinAxisX * piece.axisY - spinAxisY * piece.axisX) * sine
            + spinAxisZ * projection;
         projection = (
               spinAxisX * piece.sideX
                  + spinAxisY * piece.sideY
                  + spinAxisZ * piece.sideZ
            )
            * oneMinusCosine;
         this.sideX = piece.sideX * cosine
            + (spinAxisY * piece.sideZ - spinAxisZ * piece.sideY) * sine
            + spinAxisX * projection;
         this.sideY = piece.sideY * cosine
            + (spinAxisZ * piece.sideX - spinAxisX * piece.sideZ) * sine
            + spinAxisY * projection;
         this.sideZ = piece.sideZ * cosine
            + (spinAxisX * piece.sideY - spinAxisY * piece.sideX) * sine
            + spinAxisZ * projection;
         projection = (
               spinAxisX * piece.normalX
                  + spinAxisY * piece.normalY
                  + spinAxisZ * piece.normalZ
            )
            * oneMinusCosine;
         this.normalX = piece.normalX * cosine
            + (spinAxisY * piece.normalZ - spinAxisZ * piece.normalY) * sine
            + spinAxisX * projection;
         this.normalY = piece.normalY * cosine
            + (spinAxisZ * piece.normalX - spinAxisX * piece.normalZ) * sine
            + spinAxisY * projection;
         this.normalZ = piece.normalZ * cosine
            + (spinAxisX * piece.normalY - spinAxisY * piece.normalX) * sine
            + spinAxisZ * projection;
      }
   }

   static final class Piece {
      int seed;
      int pixelSize;
      int subdivision;
      int sandCount;
      int light;
      int[] colors;
      double createdAtSeconds;
      double startX;
      double startY;
      double startZ;
      float axisX;
      float axisY;
      float axisZ;
      float sideX;
      float sideY;
      float sideZ;
      float normalX;
      float normalY;
      float normalZ;
      float initialVelocityX;
      float initialVelocityY;
      float initialVelocityZ;
      float spinAxisX;
      float spinAxisY;
      float spinAxisZ;
      float spinSpeed;
      float dissolveDirectionX;
      float dissolveDirectionY;
      double floorY;
      boolean collided;
      double minX;
      double maxX;
      double minZ;
      double maxZ;
      double maxY;
      float flightSeconds;
      double impactX;
      double impactY;
      double impactZ;
      float impactVelocityX;
      float impactVelocityY;
      float impactVelocityZ;
      float impactAngle;
      float sandLifetimeSeconds;
      float totalLifetimeSeconds;
      private static final float TERMINAL_Y_SPEED = -2.3333333F;
      private static final float TERMINAL_Y_BASE = -2.3333333F;
      private static final float APEX_TERMINAL_Y_BASE = -2.3333333F;
      private static final float APEX_TERMINAL_SPEED = 2.3333333F;
      private static final float APEX_DRAG_DIVISOR = 3.0F;
      private static final float TRAJECTORY_DRAG_EXPONENT = -3.0F;
      private static final float TRAJECTORY_DRAG_DIVISOR = 3.0F;

      private static float dragTime(float timeSeconds) {
         return (1.0F - (float)Math.exp(TRAJECTORY_DRAG_EXPONENT * timeSeconds)) / TRAJECTORY_DRAG_DIVISOR;
      }

      double getZ(float timeSeconds) {
         return this.startZ + this.initialVelocityZ * dragTime(timeSeconds);
      }

      float getApexTime() {
         return this.initialVelocityY <= 0.0F ? 0.0F : (float)Math.log((this.initialVelocityY - APEX_TERMINAL_Y_BASE) / APEX_TERMINAL_SPEED) / APEX_DRAG_DIVISOR;
      }

      double getY(float timeSeconds) {
         return this.startY + TERMINAL_Y_SPEED * timeSeconds + (this.initialVelocityY - TERMINAL_Y_BASE) * dragTime(timeSeconds);
      }

      double getX(float timeSeconds) {
         return this.startX + this.initialVelocityX * dragTime(timeSeconds);
      }
   }

   public static final class Pose {
      public double cameraX;
      public double cameraY;
      public double cameraZ;
      public double playerX;
      public double playerY;
      public double playerZ;
      public final float[] partMatrices = new float[64];
      public final boolean[] layerVisible = new boolean[4];
      public boolean valid;

      void copyFrom(sg.SkinTrailParticleSystem.Pose pose) {
         this.cameraX = pose.cameraX;
         this.cameraY = pose.cameraY;
         this.cameraZ = pose.cameraZ;
         this.playerX = pose.playerX;
         this.playerY = pose.playerY;
         this.playerZ = pose.playerZ;
         System.arraycopy(pose.partMatrices, 0, this.partMatrices, 0, this.partMatrices.length);
         System.arraycopy(pose.layerVisible, 0, this.layerVisible, 0, this.layerVisible.length);
         this.valid = pose.valid;
      }
   }

   public interface Sink {
      void quad(float centerX, float centerY, float centerZ, float halfAxisX, float halfAxisY, float halfAxisZ, float halfSideX, float halfSideY, float halfSideZ, int color, int light);
   }

   public static final class Skin {
      final int[] pixels;
      final int width;
      final int height;

      int sample(int skinX, int skinY) {
         int pixelX = skinX * this.width / 64;
         int pixelY = skinY * this.height / 64;
         return pixelX >= 0
               && pixelY >= 0
               && pixelX < this.width
               && pixelY < this.height
            ? this.pixels[pixelY * this.width + pixelX]
            : 0;
      }

      public Skin(int[] pixels, int width, int height) {
         this.pixels = pixels;
         this.width = width;
         this.height = height;
      }
   }

   public interface World {
      double clipFraction(double startX, double startY, double startZ, double endX, double endY, double endZ, float[] normal);
   }
}
