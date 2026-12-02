package britva.client.module.impl.player;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import britva.client.api.MinecraftAccess;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import sg.PlanningVector3;
import sg.MovementTraceRecorder;

final class VBSuckerTraceRecorder {
   private static final double кЖ = 64.0;
   private static final double кЩ = 32.0;
   private static final int Эц = 40;
   private static final int Эа = 30;
   private static final int Эо = 24;
   private static final int Эе = 48;
   private final VBSucker vBSucker;
   private File file;
   private BufferedWriter itemsWriter;
   private BufferedWriter flightsWriter;
   private BufferedWriter playersWriter;
   private BufferedWriter hitsWriter;
   private BufferedWriter terrainWriter;
   private BufferedWriter brainWriter;
   private BufferedWriter blocksWriter;
   private BufferedWriter inventoryWriter;
   private BufferedWriter frictionWriter;
   private BufferedWriter speedWriter;
   private String previousInventorySignature = "";
   private String previousSpeedStateSignature = "";
   private boolean recording;
   private boolean movementTraceStarted;
   private int tickCount;
   private long startedAtMillis;
   private final Map<Integer, VBSuckerTraceRecorder.Track> activeTracks = new HashMap<>();
   private final List<VBSuckerTraceRecorder.Track> completedTracks = new ArrayList<>();
   private final Map<Integer, Vec3> previousPlayerPositions = new HashMap<>();
   private final Map<Integer, Boolean> previousPlayerSwingStates = new HashMap<>();
   private final Map<String, VBSuckerTraceRecorder.PlayerStat> playerStats = new HashMap<>();
   private final ConcurrentLinkedQueue<Object[]> packetEvents = new ConcurrentLinkedQueue<>();
   private BlockPos terrainCenter;
   private int terrainScanIndex = -1;
   private int columnCount;
   private int magmaColumnCount;
   private int lavaColumnCount;
   private int unstandableColumnCount;
   private int minSurfaceY;
   private int maxSurfaceY;
   private int damageToUsCount;
   private double кl;
   private String statusMessage;
   private static final int INITIAL_MIN_SURFACE_Y = Integer.MAX_VALUE;
   private static final int INITIAL_MAX_SURFACE_Y = Integer.MIN_VALUE;
   private static final String DIRECTORY_DATE_FORMAT = "yyyyMMdd_HHmmss";
   private static final String ITEMS_FILENAME = "items.csv";
   private static final String ITEMS_HEADER = "id,type,name,count,tracked,firstTick,fx,fy,fz,fvx,fvy,fvz,airAtFirst,predX,predY,predZ,predTicks,landedTick,lx,ly,lz,landErrXZ,landErrTicks,lastTick,end,takenBy,takenTick,lyingTicks,ourDistAtEnd,ourPlanTicks";
   private static final String FLIGHTS_FILENAME = "flights.csv";
   private static final String FLIGHTS_HEADER = "id,tick,x,y,z,vx,vy,vz,onGround";
   private static final String PLAYERS_FILENAME = "players.csv";
   private static final String PLAYERS_HEADER = "tick,name,us,x,y,z,yaw,pitch,speed,sprint,sneak,onGround,swing,hurt,hand,hp,state";
   private static final String HITS_FILENAME = "hits.csv";
   private static final String HITS_HEADER = "tick,victim,victimIsUs,source,direct,type,vx,vy,vz,sx,sy,sz";
   private static final String TERRAIN_FILENAME = "terrain.csv";
   private static final String TERRAIN_HEADER = "x,z,surfaceY,block,fluid,stand,dxCenter,dzCenter";
   private static final String BRAIN_FILENAME = "brain.log";
   private static final String BRAIN_HEADER = "# rtick btick me=x,y,z v hp hd items rivals | decision | plan | notes | cands (см. LootBrain.debugLine)";
   private static final String BLOCKS_FILENAME = "blocks.csv";
   private static final String BLOCKS_HEADER = "x,z,segments";
   private static final String INVENTORY_FILENAME = "inventory.csv";
   private static final String INVENTORY_HEADER = "tick,free,gunpowder,gunpowderPartial,membrane,membranePartial,shell,shellPartial,dye,dyePartial";
   private static final String FRICTION_FILENAME = "slip.csv";
   private static final String FRICTION_HEADER = "x,y,z,friction";
   private static final String SPEED_FILENAME = "speed.csv";
   private static final String SPEED_HEADER = "tick,inWater,sprinting,attr,waterEff,modifiers,effects";
   private static final int RESET_MIN_SURFACE_Y = Integer.MAX_VALUE;
   private static final int RESET_MAX_SURFACE_Y = Integer.MIN_VALUE;
   private static final String SESSION_END_LABEL = "session-end";
   private static final String SUMMARY_FILENAME = "summary.txt";
   private static final String SESSION_JSON_START = "{\n";
   private static final String STARTED_AT_JSON_KEY = "  \"startedAt\": \"";
   private static final String SESSION_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
   private static final String STARTED_AT_JSON_END = "\",\n";
   private static final String PLAYER_JSON_KEY = "  \"player\": \"";
   private static final String PLAYER_JSON_END = "\",\n";
   private static final String SERVER_JSON_KEY = "  \"server\": \"";
   private static final String SERVER_JSON_END = "\",\n";
   private static final String TARGET_ITEMS_JSON_KEY = "  \"targetItems\": \"";
   private static final String TARGET_ITEMS_JSON_END = "\",\n";
   private static final String SEARCH_RANGE_JSON_KEY = "  \"searchRange\": ";
   private static final String SEARCH_RANGE_JSON_END = ",\n";
   private static final String REACTION_JSON_KEY = "  \"reaction\": ";
   private static final String REACTION_JSON_END = ",\n";
   private static final String EVADE_RADIUS_JSON_KEY = "  \"evadeRadius\": ";
   private static final String EVADE_RADIUS_JSON_END = ",\n";
   private static final String RETREAT_HP_JSON_KEY = "  \"retreatHp\": ";
   private static final String RETREAT_HP_JSON_END = ",\n";
   private static final String WALK_ON_MAGMA_JSON_KEY = "  \"allowWalkOnMagma\": ";
   private static final String WALK_ON_MAGMA_JSON_END = ",\n";
   private static final String PLAYER_FEAR_JSON_KEY = "  \"playerFear\": ";
   private static final String PLAYER_FEAR_JSON_END = ",\n";
   private static final String PERSONA_JSON_KEY = "  \"persona\": \"";
   private static final String SESSION_JSON_END = "\"\n}\n";
   private static final String SESSION_FILENAME = "session.json";
   private static final String JSON_BACKSLASH = "\\";
   private static final String JSON_ESCAPED_BACKSLASH = "\\\\";
   private static final String JSON_QUOTE = "\"";
   private static final String JSON_ESCAPED_QUOTE = "\\\"";
   private static final String TAKE_EVENT_TYPE = "take";
   private static final String DAMAGE_EVENT_TYPE = "hurt";
   private static final String DRAIN_TAKE_EVENT_TYPE = "take";
   private static final String TAKEN_BY_SELF_LABEL = "us";
   private static final String DRAIN_DAMAGE_EVENT_TYPE = "hurt";
   private static final String DAMAGE_ROW_FORMAT = "%d,%s,%d,%s,%s,%s,%s,%s";
   private static final String SELF_ENTITY_LABEL = "us";
   private static final String MISSING_POSITION_FIELDS = ",,";
   private static final String POSITION_FORMAT = "%.2f,%.2f,%.2f";
   private static final double ITEM_SCAN_RADIUS = 64.0;
   private static final double MIN_FLIGHT_HORIZONTAL_SPEED_SQUARED = 1.0E-4;
   private static final String FLIGHT_ROW_FORMAT = "%d,%d,%.3f,%.3f,%.3f,%.4f,%.4f,%.4f,%d";
   private static final String PICKED_END_REASON = "picked";
   private static final double OUT_OF_RANGE_DISTANCE = 58.0;
   private static final double OUT_OF_RANGE_HORIZONTAL_DISTANCE = 29.0;
   private static final String OUT_OF_RANGE_END_REASON = "out-of-range";
   private static final String VANISHED_END_REASON = "vanished";
   private static final double UNKNOWN_LANDING_ERROR = -1.0;
   private static final String ITEM_ROW_FORMAT = "%d,%s,%s,%d,%d,%d,%.2f,%.2f,%.2f,%.3f,%.3f,%.3f,%d,%s,%d,%d,%s,%.2f,%d,%d,%s,%s,%d,%d,%.2f,%d";
   private static final String MISSING_PREDICTION_FIELDS = ",,";
   private static final String PREDICTED_POSITION_FORMAT = "%.2f,%.2f,%.2f";
   private static final String MISSING_LANDING_FIELDS = ",,";
   private static final String LANDING_POSITION_FORMAT = "%.2f,%.2f,%.2f";
   private static final double MAX_PLAYER_DISTANCE_SQUARED = 4096.0;
   private static final String SELF_PLAYER_LABEL = "us";
   private static final double MIN_MOVEMENT_SPEED = 0.05;
   private static final String PLAYER_ROW_FORMAT = "%d,%s,%d,%.3f,%.3f,%.3f,%.1f,%.1f,%.3f,%d,%d,%d,%d,%d,%s,%s,%s";
   private static final String HEALTH_FORMAT = "%.1f";
   private static final int UNKNOWN_SURFACE_Y = Integer.MIN_VALUE;
   private static final String LAVA_FLUID_LABEL = "lava";
   private static final String WATER_FLUID_LABEL = "water";
   private static final int MISSING_SURFACE_Y = Integer.MIN_VALUE;
   private static final String MAGMA_BLOCK_MARKER = "magma";
   private static final String LAVA_COLUMN_LABEL = "lava";
   private static final String TERRAIN_ROW_FORMAT = "%d,%d,%d,%s,%s,%d,%d,%d";
   private static final float DEFAULT_BLOCK_FRICTION = 0.6F;
   private static final float MIN_FRICTION_DELTA = 1.0E-4F;
   private static final String FRICTION_ROW_FORMAT = "%d,%d,%d,%.3f";
   private static final double TALL_BLOCK_HEIGHT = 1.01;
   private static final double MIN_FULL_BLOCK_X = 0.01;
   private static final double MIN_FULL_BLOCK_Z = 0.01;
   private static final double MAX_FULL_BLOCK_X = 0.99;
   private static final double MAX_FULL_BLOCK_Z = 0.99;
   private static final double MIN_FULL_BLOCK_Y = 0.01;
   private static final double MAX_FULL_BLOCK_Y = 0.99;
   private static final double MAX_SLAB_HEIGHT = 0.51;
   private static final double MIN_TOP_BLOCK_HEIGHT = 0.49;
   private static final String MODIFIER_AMOUNT_FORMAT = "%+.4f";
   private static final String MODIFIER_SEPARATOR = ";";
   private static final String EFFECT_SEPARATOR = ";";
   private static final String EFFECT_DURATION_SEPARATOR = " ";
   private static final String EFFECT_TICK_SUFFIX = "t";
   private static final String EFFECT_SIGNATURE_SEPARATOR = ";";
   private static final String WATER_EFFICIENCY_SIGNATURE_FORMAT = "%.3f";
   private static final String MOVEMENT_ATTRIBUTE_FORMAT = "%.4f";
   private static final String WATER_EFFICIENCY_FORMAT = "%.3f";
   private static final int INITIAL_FIRST_ITEM_TICK = Integer.MAX_VALUE;
   private static final String SUMMARY_PICKED_REASON = "picked";
   private static final String SUMMARY_SELF_LABEL = "us";
   private static final String SUMMARY_VANISHED_REASON = "vanished";
   private static final String SUMMARY_OUT_OF_RANGE_REASON = "out-of-range";
   private static final double MIN_SUMMARY_MINUTES = 0.016666666666666666;
   private static final double TICKS_PER_MINUTE = 1200.0;
   private static final String ITEM_SUMMARY_FORMAT = "запись %.1f мин, тиков %d; предметов ивента %d (в воздухе при появлении %d, долетели до земли %d), это %.1f в минуту";
   private static final String PICKUP_SUMMARY_FORMAT = "подобрано: нами %d (%.1f в мин, из них в воздухе %d), другими %d, ушло из вида (дальше 32 блоков) %d, пропало %d; наша доля %.0f%%";
   private static final double PICKUP_PERCENTAGE_SCALE = 100.0;
   private static final String LYING_TIME_SUMMARY_FORMAT = "лежал до подбора: нами медиана %s тиков, другими медиана %s тиков";
   private static final String PREDICTION_SUMMARY_FORMAT = "предсказание падения: ошибка по месту медиана %.2f блока (90%% < %.2f), по времени медиана %s тиков, замеров %d";
   private static final double PREDICTION_PERCENTILE = 0.9;
   private static final String PICKUP_RANKING_LABEL = "кто сколько взял:";
   private static final String PLAYER_STATS_LABEL = "игроки (доля тиков в движении / медианная скорость на ходу / спринт / замахов / ударов по нам):";
   private static final String PLAYER_STATS_FORMAT = " %s: %.0f%%/%.3f/%.0f%%/%d/%d;";
   private static final double MOVEMENT_PERCENTAGE_SCALE = 100.0;
   private static final double SPRINT_PERCENTAGE_SCALE = 100.0;
   private static final String TERRAIN_SUMMARY_FORMAT = "урон по нам: событий %d; рельеф: колонок %d, высоты %d..%d, магмы %d, лавы %d, нельзя стоять %d";
   private static final int SUMMARY_UNKNOWN_MIN_Y = Integer.MAX_VALUE;
   private static final int SUMMARY_UNKNOWN_MAX_Y = Integer.MIN_VALUE;
   private static final String EMPTY_MEDIAN_LABEL = "-";

   void recordTick(VBSuckerTargetPlanner planner, VBSuckerPathingController pathing) {
      if (this.recording && MinecraftAccess.mc.player != null && MinecraftAccess.mc.level != null) {
         this.tickCount++;

         try {
            this.drainPacketEvents();
            this.recordItems(planner, pathing);
            this.recordPlayers(pathing);
            this.recordTerrain(planner);
            this.recordInventory();
            this.recordSpeed();
            if ((this.tickCount & 127) == 0) {
               this.flushWriters();
            }
         } catch (IOException writeFailure) {
            this.statusMessage = "ошибка записи: " + writeFailure.getMessage();
            this.stop();
         } catch (Throwable tickFailure) {
            this.statusMessage = "ошибка: " + tickFailure;
         }
      }
   }

   String getStatusMessage() {
      return this.statusMessage;
   }

   private static String formatMedianTicks(List<Integer> values) {
      if (values.isEmpty()) {
         return EMPTY_MEDIAN_LABEL;
      }

      List<Integer> sortedValues = new ArrayList<>(values);
      Collections.sort(sortedValues);
      return String.valueOf(sortedValues.get(sortedValues.size() / 2));
   }

   private void finishTrack(VBSuckerTraceRecorder.Track track) throws IOException {
      if (track.lastPosition != null && MinecraftAccess.mc.player != null) {
         track.distanceAtEnd = track.lastPosition.distanceTo(MinecraftAccess.mc.player.position());
      }

      double landingError = UNKNOWN_LANDING_ERROR;
      int flightTickError = -1000;
      if (track.predictedLanding != null && track.landingPosition != null) {
         landingError = Math.hypot(
            track.predictedLanding.x - track.landingPosition.x, track.predictedLanding.z - track.landingPosition.z
         );
         flightTickError = track.predictedFlightTicks - (track.landedTick - track.firstTick);
      }

      int lyingTicks = track.takenTick >= 0 && track.landedTick >= 0
         ? track.takenTick - track.landedTick
         : -1;
      this.itemsWriter
         .write(
            String.format(
               Locale.ROOT,
               ITEM_ROW_FORMAT,
               track.entityId,
               track.itemId,
               track.itemName,
               track.itemCount,
               track.trackedItem ? 1 : 0,
               track.firstTick,
               track.firstPosition.x,
               track.firstPosition.y,
               track.firstPosition.z,
               track.firstVelocity.x,
               track.firstVelocity.y,
               track.firstVelocity.z,
               track.airborneAtFirst ? 1 : 0,
               track.predictedLanding == null
                  ? MISSING_PREDICTION_FIELDS
                  : String.format(Locale.ROOT, PREDICTED_POSITION_FORMAT, track.predictedLanding.x, track.predictedLanding.y, track.predictedLanding.z),
               track.predictedFlightTicks,
               track.landedTick,
               track.landingPosition == null
                  ? MISSING_LANDING_FIELDS
                  : String.format(Locale.ROOT, LANDING_POSITION_FORMAT, track.landingPosition.x, track.landingPosition.y, track.landingPosition.z),
               landingError,
               flightTickError,
               track.lastTick,
               track.endReason,
               track.takenBy,
               track.takenTick,
               lyingTicks,
               track.distanceAtEnd,
               track.ourPlanTicks
            )
         );
      this.itemsWriter.newLine();
      this.completedTracks.add(track);
   }

   private void recordItems(VBSuckerTargetPlanner planner, VBSuckerPathingController pathing) throws IOException {
      AABB searchBounds = MinecraftAccess.mc.player.getBoundingBox().inflate(ITEM_SCAN_RADIUS);
      Integer plannedEntityId = pathing.getCurrentTargetId();

      for (ItemEntity item : MinecraftAccess.mc.level.getEntitiesOfClass(ItemEntity.class, searchBounds)) {
         VBSuckerTraceRecorder.Track track = this.activeTracks.get(item.getId());
         Vec3 position = item.position();
         Vec3 velocity = item.getDeltaMovement();
         if (track == null) {
            track = new VBSuckerTraceRecorder.Track();
            track.entityId = item.getId();
            track.itemId = BuiltInRegistries.ITEM.getKey(item.getItem().getItem()).toString();
            track.itemName = item.getItem().getHoverName().getString().replace(',', ' ').replace('§', ' ');
            track.itemCount = item.getItem().getCount();
            track.trackedItem = this.vBSucker.isCatalogItem(item.getItem().getItem());
            track.firstTick = this.tickCount;
            track.firstPosition = position;
            track.firstVelocity = velocity;
            track.airborneAtFirst = !item.onGround();
            if (!track.airborneAtFirst) {
               track.landedTick = this.tickCount;
               track.landingPosition = position;
            }

            this.activeTracks.put(track.entityId, track);
         }

         if (track.airborneAtFirst
            && track.predictedLanding == null
            && this.tickCount - track.firstTick == 2
            && !item.onGround()) {
            double[] prediction = planner.landingCoordinates(item);
            if (prediction != null) {
               track.predictedLanding = new Vec3(prediction[0], prediction[1], prediction[2]);
               track.predictedFlightTicks = (int)prediction[3] + 2;
            }
         }

         if (track.landedTick < 0 && item.onGround()) {
            track.landedTick = this.tickCount;
            track.landingPosition = position;
         }

         if (!item.onGround() || velocity.horizontalDistanceSqr() > MIN_FLIGHT_HORIZONTAL_SPEED_SQUARED) {
            this.flightsWriter
               .write(
                  String.format(
                     Locale.ROOT,
                     FLIGHT_ROW_FORMAT,
                     track.entityId,
                     this.tickCount,
                     position.x,
                     position.y,
                     position.z,
                     velocity.x,
                     velocity.y,
                     velocity.z,
                     item.onGround() ? 1 : 0
                  )
               );
            this.flightsWriter.newLine();
         }

         if (plannedEntityId != null && plannedEntityId == track.entityId) {
            track.ourPlanTicks++;
         }

         track.lastPosition = position;
         track.lastTick = this.tickCount;
      }

      List<VBSuckerTraceRecorder.Track> finishedTracks = new ArrayList<>();

      for (VBSuckerTraceRecorder.Track track : this.activeTracks.values()) {
         if (track.lastTick != this.tickCount) {
            if (!track.takenBy.isEmpty()) {
               track.endReason = PICKED_END_REASON;
            } else if (track.lastPosition == null
               || !(track.lastPosition.distanceTo(MinecraftAccess.mc.player.position()) > OUT_OF_RANGE_DISTANCE)
                  && !(
                     Math.hypot(
                           track.lastPosition.x - MinecraftAccess.mc.player.getX(),
                           track.lastPosition.z - MinecraftAccess.mc.player.getZ()
                        )
                        > OUT_OF_RANGE_HORIZONTAL_DISTANCE
                  )) {
               track.endReason = VANISHED_END_REASON;
            } else {
               track.endReason = OUT_OF_RANGE_END_REASON;
            }

            finishedTracks.add(track);
         }
      }

      for (VBSuckerTraceRecorder.Track track : finishedTracks) {
         this.activeTracks.remove(track.entityId);
         this.finishTrack(track);
      }
   }

   void stop() {
      if (this.recording) {
         this.recording = false;

         try {
            for (VBSuckerTraceRecorder.Track track : new ArrayList<>(this.activeTracks.values())) {
               track.endReason = SESSION_END_LABEL;
               this.finishTrack(track);
            }

            this.activeTracks.clear();
            List<String> summary = this.buildSummary();
            File summaryFile = new File(this.file, SUMMARY_FILENAME);
            Files.write(summaryFile.toPath(), summary, StandardCharsets.UTF_8);

            for (String line : summary) {
               sendSummaryMessage("§7[VBSucker] " + line);
            }
         } catch (IOException summaryFailure) {
         } finally {
            this.closeWriters();
            if (this.movementTraceStarted) {
               sg.MovementTraceRecorder.stopRecording();
               this.movementTraceStarted = false;
            }

            this.statusMessage = "остановлено: " + (this.file == null ? "" : this.file.getName());
         }
      }
   }

   void recordBrainDecision(String decision) {
      if (this.recording && this.brainWriter != null) {
         try {
            this.brainWriter.write(Integer.toString(this.tickCount + 1));
            this.brainWriter.write(32);
            this.brainWriter.write(decision);
            this.brainWriter.newLine();
         } catch (IOException writeFailure) {
            this.statusMessage = "ошибка записи: " + writeFailure.getMessage();
         }
      }
   }

   private static String getEntityLabel(Entity entity) {
      return entity == MinecraftAccess.mc.player ? SELF_ENTITY_LABEL : entity.getName().getString().replace(',', ' ');
   }

   private void recordPlayers(VBSuckerPathingController pathing) throws IOException {
      Vec3 ourPosition = MinecraftAccess.mc.player.position();

      for (Player player : MinecraftAccess.mc.level.players()) {
         if (player.isAlive() && !player.isSpectator()) {
            Vec3 position = player == MinecraftAccess.mc.player
               ? player.position()
               : new Vec3(player.lerpTargetX(), player.lerpTargetY(), player.lerpTargetZ());
            float yaw = player == MinecraftAccess.mc.player
               ? player.getYRot()
               : player.lerpTargetYRot();
            float pitch = player == MinecraftAccess.mc.player
               ? player.getXRot()
               : player.lerpTargetXRot();
            if (player != MinecraftAccess.mc.player && position.distanceToSqr(ourPosition) > MAX_PLAYER_DISTANCE_SQUARED) {
               this.previousPlayerPositions.remove(player.getId());
            } else {
               Vec3 previousPosition = this.previousPlayerPositions.put(player.getId(), position);
               double speed = previousPosition == null
                  ? 0.0
                  : Math.hypot(position.x - previousPosition.x, position.z - previousPosition.z);
               boolean swinging = player.swinging;
               Boolean previousSwinging = this.previousPlayerSwingStates.put(player.getId(), swinging);
               boolean swingStarted = swinging && (previousSwinging == null || !previousSwinging);
               String name = player == MinecraftAccess.mc.player
                  ? SELF_PLAYER_LABEL
                  : player.getGameProfile().getName();
               VBSuckerTraceRecorder.PlayerStat stats = this.playerStats
                  .computeIfAbsent(name, missingPlayerStatName -> new VBSuckerTraceRecorder.PlayerStat());
               stats.tickCount++;
               if (speed > MIN_MOVEMENT_SPEED) {
                  stats.movingTickCount++;
                  stats.totalMovementSpeed += speed;
                  if (speed > stats.maxMovementSpeed) {
                     stats.maxMovementSpeed = speed;
                  }
               }

               if (player.isSprinting()) {
                  stats.sprintingTickCount++;
               }

               if (swingStarted) {
                  stats.swingCount++;
               }

               String heldItemId = player.getMainHandItem().isEmpty()
                  ? ""
                  : BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()).getPath();
               this.playersWriter
                  .write(
                     String.format(
                        Locale.ROOT,
                        PLAYER_ROW_FORMAT,
                        this.tickCount,
                        name.replace(',', ' '),
                        player == MinecraftAccess.mc.player ? 1 : 0,
                        position.x,
                        position.y,
                        position.z,
                        yaw,
                        pitch,
                        speed,
                        player.isSprinting() ? 1 : 0,
                        player.isCrouching() ? 1 : 0,
                        player.onGround() ? 1 : 0,
                        swingStarted ? 1 : 0,
                        player.hurtTime > 0 ? 1 : 0,
                        heldItemId,
                        player == MinecraftAccess.mc.player
                           ? String.format(Locale.ROOT, HEALTH_FORMAT, player.getHealth() + player.getAbsorptionAmount())
                           : "",
                        player == MinecraftAccess.mc.player
                           ? pathing.getStatusText().replace(',', ' ') + " tgt=" + pathing.getCurrentTargetId()
                           : ""
                     )
                  );
               this.playersWriter.newLine();
            }
         }
      }
   }

   private char classifyBlock(BlockPos position) {
      BlockState blockState = MinecraftAccess.mc.level.getBlockState(position);
      FluidState fluidState = blockState.getFluidState();
      VoxelShape collisionShape = blockState.getCollisionShape(MinecraftAccess.mc.level, position);
      if (collisionShape.isEmpty()) {
         if (!fluidState.isEmpty()) {
            return (char)(fluidState.is(FluidTags.LAVA) ? 'V' : 'W');
         } else {
            return '.';
         }
      } else if (blockState.is(BlockTags.LEAVES)) {
         return 'L';
      } else {
         AABB bounds = collisionShape.bounds();
         if (bounds.maxY > TALL_BLOCK_HEIGHT) {
            return 'H';
         } else if (bounds.minX < MIN_FULL_BLOCK_X
            && bounds.minZ < MIN_FULL_BLOCK_Z
            && bounds.maxX > MAX_FULL_BLOCK_X
            && bounds.maxZ > MAX_FULL_BLOCK_Z
            && bounds.minY < MIN_FULL_BLOCK_Y
            && bounds.maxY > MAX_FULL_BLOCK_Y) {
            return 'F';
         } else if (bounds.maxY <= MAX_SLAB_HEIGHT) {
            return 'S';
         } else {
            return (char)(bounds.minY >= MIN_TOP_BLOCK_HEIGHT ? 'T' : 'P');
         }
      }
   }

   private void writeSessionMetadata() throws IOException {
      ServerData server = MinecraftAccess.mc.getCurrentServer();
      StringBuilder metadata = new StringBuilder(SESSION_JSON_START);
      metadata.append(STARTED_AT_JSON_KEY).append(new SimpleDateFormat(SESSION_DATE_FORMAT, Locale.ROOT).format(new Date())).append(STARTED_AT_JSON_END);
      metadata.append(PLAYER_JSON_KEY).append(escapeJson(MinecraftAccess.mc.player.getGameProfile().getName())).append(PLAYER_JSON_END);
      metadata.append(SERVER_JSON_KEY).append(escapeJson(server == null ? "" : server.ip)).append(SERVER_JSON_END);
      metadata.append(TARGET_ITEMS_JSON_KEY).append(escapeJson(String.valueOf(this.vBSucker.getLootItems().getValue()))).append(TARGET_ITEMS_JSON_END);
      metadata.append(SEARCH_RANGE_JSON_KEY).append(this.vBSucker.getSearchRadius().getValue()).append(SEARCH_RANGE_JSON_END);
      metadata.append(REACTION_JSON_KEY).append(this.vBSucker.getReactionTicks().getValue()).append(REACTION_JSON_END);
      metadata.append(EVADE_RADIUS_JSON_KEY).append(this.vBSucker.getAttackerRetreatDistance().getValue()).append(EVADE_RADIUS_JSON_END);
      metadata.append(RETREAT_HP_JSON_KEY).append(this.vBSucker.getRetreatHealth().getValue()).append(RETREAT_HP_JSON_END);
      metadata.append(WALK_ON_MAGMA_JSON_KEY).append(this.vBSucker.getWalkOnMagma().getValue()).append(WALK_ON_MAGMA_JSON_END);
      metadata.append(PLAYER_FEAR_JSON_KEY).append(this.vBSucker.getPlayerAvoidance().getValue()).append(PLAYER_FEAR_JSON_END);
      String persona = "";

      try {
         if (BaritoneAPI.getProvider().getPrimaryBaritone() instanceof Baritone baritone) {
            persona = baritone.persona().toString();
         }
      } catch (Throwable personaFailure) {
      }

      metadata.append(PERSONA_JSON_KEY).append(escapeJson(persona)).append(SESSION_JSON_END);
      Files.write(new File(this.file, SESSION_FILENAME).toPath(), metadata.toString().getBytes(StandardCharsets.UTF_8));
   }

   private void recordSpeed() throws IOException {
      if (this.speedWriter != null) {
         AttributeInstance movementAttribute = MinecraftAccess.mc.player.getAttribute(Attributes.MOVEMENT_SPEED);
         if (movementAttribute != null) {
            double waterEfficiency = MinecraftAccess.mc.player.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY);
            StringBuilder modifiers = new StringBuilder();
            List<String> modifierDescriptions = new ArrayList<>();

            for (AttributeModifier modifier : movementAttribute.getModifiers()) {
               modifierDescriptions.add(
                  modifier.id()
                     + " "
                     + String.format(Locale.ROOT, MODIFIER_AMOUNT_FORMAT, modifier.amount())
                     + " "
                     + modifier.operation().getSerializedName()
               );
            }

            Collections.sort(modifierDescriptions);

            for (String description : modifierDescriptions) {
               modifiers.append(modifiers.length() == 0 ? "" : MODIFIER_SEPARATOR).append(description);
            }

            StringBuilder effects = new StringBuilder();
            StringBuilder effectSignature = new StringBuilder();
            List<MobEffectInstance> activeEffects = new ArrayList<>(MinecraftAccess.mc.player.getActiveEffects());
            activeEffects.sort(
               (first, second) -> first.getEffect()
                  .getRegisteredName()
                  .compareTo(second.getEffect().getRegisteredName())
            );

            for (MobEffectInstance effect : activeEffects) {
               String effectName = effect.getEffect().getRegisteredName()
                  + " "
                  + (effect.getAmplifier() + 1);
               effects.append(effects.length() == 0 ? "" : EFFECT_SEPARATOR)
                  .append(effectName)
                  .append(EFFECT_DURATION_SEPARATOR)
                  .append(effect.getDuration())
                  .append(EFFECT_TICK_SUFFIX);
               effectSignature.append(effectSignature.length() == 0 ? "" : EFFECT_SIGNATURE_SEPARATOR).append(effectName);
            }

            boolean inWater = MinecraftAccess.mc.player.isInWater();
            String stateSignature = inWater
               + "|"
               + MinecraftAccess.mc.player.isSprinting()
               + "|"
               + String.format(Locale.ROOT, WATER_EFFICIENCY_SIGNATURE_FORMAT, waterEfficiency)
               + "|"
               + modifiers
               + "|"
               + effectSignature;
            if (!stateSignature.equals(this.previousSpeedStateSignature)) {
               this.previousSpeedStateSignature = stateSignature;
               this.speedWriter
                  .write(
                     this.tickCount
                        + ","
                        + (inWater ? 1 : 0)
                        + ","
                        + (MinecraftAccess.mc.player.isSprinting() ? 1 : 0)
                        + ","
                        + String.format(Locale.ROOT, MOVEMENT_ATTRIBUTE_FORMAT, movementAttribute.getValue())
                        + ","
                        + String.format(Locale.ROOT, WATER_EFFICIENCY_FORMAT, waterEfficiency)
                        + ",\""
                        + modifiers
                        + "\",\""
                        + effects
                        + "\""
                  );
               this.speedWriter.newLine();
            }
         }
      }
   }

   private BufferedWriter openCsv(String filename, String header) throws IOException {
      BufferedWriter writer = Files.newBufferedWriter(new File(this.file, filename).toPath(), StandardCharsets.UTF_8);
      writer.write(header);
      writer.newLine();
      return writer;
   }

   private void recordInventory() throws IOException {
      if (this.inventoryWriter != null) {
         Inventory inventory = MinecraftAccess.mc.player.getInventory();
         Item[] trackedItems = new Item[]{Items.GUNPOWDER, Items.PHANTOM_MEMBRANE, Items.NAUTILUS_SHELL, Items.GRAY_DYE};
         int freeSlots = 0;
         int[] itemCounts = new int[4];
         int[] partialStackCounts = new int[4];

         for (int slotIndex = 0; slotIndex < inventory.items.size(); slotIndex++) {
            ItemStack stack = inventory.items.get(slotIndex);
            if (stack.isEmpty()) {
               freeSlots++;
            } else {
               for (int itemIndex = 0; itemIndex < 4; itemIndex++) {
                  if (stack.is(trackedItems[itemIndex])) {
                     itemCounts[itemIndex] += stack.getCount();
                     if (stack.getCount() < stack.getMaxStackSize()) {
                        partialStackCounts[itemIndex]++;
                     }
                  }
               }
            }
         }

         String signature = freeSlots
            + ","
            + itemCounts[0]
            + ","
            + partialStackCounts[0]
            + ","
            + itemCounts[1]
            + ","
            + partialStackCounts[1]
            + ","
            + itemCounts[2]
            + ","
            + partialStackCounts[2]
            + ","
            + itemCounts[3]
            + ","
            + partialStackCounts[3];
         if (!signature.equals(this.previousInventorySignature)) {
            this.previousInventorySignature = signature;
            this.inventoryWriter.write(this.tickCount + "," + signature);
            this.inventoryWriter.newLine();
         }
      }
   }

   private static void sendSummaryMessage(String message) {
      try {
         if (MinecraftAccess.mc.gui != null) {
            MinecraftAccess.mc.gui.getChat().addMessage(Component.literal(message));
         }
      } catch (Throwable chatFailure) {
      }
   }

   private List<String> buildSummary() {
      List<String> summary = new ArrayList<>();
      int trackedItems = 0;
      int landedItems = 0;
      int pickedByUs = 0;
      int pickedByOthers = 0;
      int vanishedItems = 0;
      int outOfRangeItems = 0;
      int initiallyAirborne = 0;
      int pickedInAir = 0;
      List<Integer> ourLyingTicks = new ArrayList<>();
      List<Integer> otherLyingTicks = new ArrayList<>();
      List<Double> landingErrors = new ArrayList<>();
      List<Integer> flightTickErrors = new ArrayList<>();
      Map<String, Integer> pickupsByPlayer = new HashMap<>();
      int firstItemTick = INITIAL_FIRST_ITEM_TICK;
      int lastItemTick = 0;

      for (VBSuckerTraceRecorder.Track track : this.completedTracks) {
         if (track.trackedItem) {
            trackedItems++;
            firstItemTick = Math.min(firstItemTick, track.firstTick);
            lastItemTick = Math.max(lastItemTick, track.lastTick);
            if (track.airborneAtFirst) {
               initiallyAirborne++;
            }

            if (track.landedTick >= 0) {
               landedItems++;
            }

            if (SUMMARY_PICKED_REASON.equals(track.endReason)) {
               pickupsByPlayer.merge(track.takenBy, 1, Integer::sum);
               int lyingTicks = track.landedTick >= 0 ? track.takenTick - track.landedTick : -1;
               if (SUMMARY_SELF_LABEL.equals(track.takenBy)) {
                  pickedByUs++;
                  if (lyingTicks >= 0) {
                     ourLyingTicks.add(lyingTicks);
                  } else {
                     pickedInAir++;
                  }
               } else {
                  pickedByOthers++;
                  if (lyingTicks >= 0) {
                     otherLyingTicks.add(lyingTicks);
                  }
               }
            } else if (SUMMARY_VANISHED_REASON.equals(track.endReason)) {
               vanishedItems++;
            } else if (SUMMARY_OUT_OF_RANGE_REASON.equals(track.endReason)) {
               outOfRangeItems++;
            }

            if (track.predictedLanding != null && track.landingPosition != null) {
               landingErrors.add(
                  Math.hypot(
                     track.predictedLanding.x - track.landingPosition.x, track.predictedLanding.z - track.landingPosition.z
                  )
               );
               flightTickErrors.add(Math.abs(track.predictedFlightTicks - (track.landedTick - track.firstTick)));
            }
         }
      }

      double durationMinutes = Math.max(MIN_SUMMARY_MINUTES, this.tickCount / TICKS_PER_MINUTE);
      summary.add(
         String.format(
            Locale.ROOT,
            ITEM_SUMMARY_FORMAT,
            durationMinutes,
            this.tickCount,
            trackedItems,
            initiallyAirborne,
            landedItems,
            trackedItems / durationMinutes
         )
      );
      summary.add(
         String.format(
            Locale.ROOT,
            PICKUP_SUMMARY_FORMAT,
            pickedByUs,
            pickedByUs / durationMinutes,
            pickedInAir,
            pickedByOthers,
            outOfRangeItems,
            vanishedItems,
            pickedByUs + pickedByOthers > 0
               ? PICKUP_PERCENTAGE_SCALE * pickedByUs / (pickedByUs + pickedByOthers)
               : 0.0
         )
      );
      summary.add(String.format(Locale.ROOT, LYING_TIME_SUMMARY_FORMAT, formatMedianTicks(ourLyingTicks), formatMedianTicks(otherLyingTicks)));
      if (!landingErrors.isEmpty()) {
         List<Double> sortedLandingErrors = new ArrayList<>(landingErrors);
         Collections.sort(sortedLandingErrors);
         summary.add(
            String.format(
               Locale.ROOT,
               PREDICTION_SUMMARY_FORMAT,
               sortedLandingErrors.get(sortedLandingErrors.size() / 2),
               sortedLandingErrors.get((int)(sortedLandingErrors.size() * PREDICTION_PERCENTILE)),
               formatMedianTicks(flightTickErrors),
               landingErrors.size()
            )
         );
      }

      List<Entry<String, Integer>> pickupRanking = new ArrayList<>(pickupsByPlayer.entrySet());
      pickupRanking.sort(
         (first, second) -> second.getValue() - first.getValue()
      );
      StringBuilder pickupLine = new StringBuilder(PICKUP_RANKING_LABEL);

      for (int rankIndex = 0;
         rankIndex < Math.min(8, pickupRanking.size());
         rankIndex++
      ) {
         pickupLine.append(' ')
            .append(pickupRanking.get(rankIndex).getKey())
            .append('=')
            .append(pickupRanking.get(rankIndex).getValue());
      }

      summary.add(pickupLine.toString());
      StringBuilder playerLine = new StringBuilder(PLAYER_STATS_LABEL);
      List<Entry<String, VBSuckerTraceRecorder.PlayerStat>> playerRanking = new ArrayList<>(this.playerStats.entrySet());
      playerRanking.sort(
         (first, second) -> second.getValue().tickCount - first.getValue().tickCount
      );

      for (int playerIndex = 0;
         playerIndex < Math.min(8, playerRanking.size());
         playerIndex++
      ) {
         VBSuckerTraceRecorder.PlayerStat stats = playerRanking.get(playerIndex).getValue();
         playerLine.append(
            String.format(
               Locale.ROOT,
               PLAYER_STATS_FORMAT,
               playerRanking.get(playerIndex).getKey(),
               MOVEMENT_PERCENTAGE_SCALE * stats.movingTickCount / Math.max(1, stats.tickCount),
               stats.movingTickCount > 0 ? stats.totalMovementSpeed / stats.movingTickCount : 0.0,
               SPRINT_PERCENTAGE_SCALE * stats.sprintingTickCount / Math.max(1, stats.tickCount),
               stats.swingCount,
               stats.hitsOnUs
            )
         );
      }

      summary.add(playerLine.toString());
      summary.add(
         String.format(Locale.ROOT, TERRAIN_SUMMARY_FORMAT, this.damageToUsCount, this.columnCount, this.minSurfaceY == SUMMARY_UNKNOWN_MIN_Y ? 0 : this.minSurfaceY, this.maxSurfaceY == SUMMARY_UNKNOWN_MAX_Y ? 0 : this.maxSurfaceY, this.magmaColumnCount, this.lavaColumnCount, this.unstandableColumnCount)
      );
      summary.add("файлы: " + (this.file == null ? "" : "britva/vulcan/" + this.file.getName()));
      return summary;
   }

   File getSessionDirectory() {
      return this.file;
   }

   void recordPacket(Packet<?> packet) {
      if (this.recording) {
         if (packet instanceof ClientboundTakeItemEntityPacket takePacket) {
            this.packetEvents
               .add(new Object[]{TAKE_EVENT_TYPE, takePacket.getItemId(), takePacket.getPlayerId(), takePacket.getAmount()});
         } else if (packet instanceof ClientboundDamageEventPacket damagePacket) {
            String damageType = "";

            try {
               damageType = damagePacket.sourceType()
                  .unwrapKey()
                  .map(damageTypeKey -> damageTypeKey.location().toString())
                  .orElse("");
            } catch (Throwable damageTypeFailure) {
            }

            this.packetEvents
               .add(
                  new Object[]{
                     DAMAGE_EVENT_TYPE,
                     damagePacket.entityId(),
                     damagePacket.sourceCauseId(),
                     damagePacket.sourceDirectId(),
                     damageType
                  }
               );
         }
      }
   }

   private static String escapeJson(String text) {
      return text == null ? "" : text.replace(JSON_BACKSLASH, JSON_ESCAPED_BACKSLASH).replace(JSON_QUOTE, JSON_ESCAPED_QUOTE);
   }

   private void closeWriters() {
      for (BufferedWriter writer : new BufferedWriter[]{
         this.itemsWriter, this.flightsWriter, this.playersWriter, this.hitsWriter, this.terrainWriter, this.brainWriter, this.blocksWriter, this.inventoryWriter, this.frictionWriter, this.speedWriter
      }) {
         if (writer != null) {
            try {
               writer.flush();
               writer.close();
            } catch (IOException closeFailure) {
            }
         }
      }

      this.itemsWriter = this.flightsWriter = this.playersWriter = this.hitsWriter = this.terrainWriter = this.brainWriter = this.blocksWriter = this.inventoryWriter = this.frictionWriter = null;
   }

   boolean isRecording() {
      return this.recording;
   }

   private void recordTerrain(VBSuckerTargetPlanner planner) throws IOException {
      if (this.terrainScanIndex < 0) {
         sg.PlanningVector3 plannerCenter = planner.patrolAnchorVector();
         if (plannerCenter == null) {
            if (this.tickCount < 200) {
               return;
            }

            this.terrainCenter = MinecraftAccess.mc.player.blockPosition();
         } else {
            this.terrainCenter = BlockPos.containing(plannerCenter.x(), plannerCenter.y(), plannerCenter.z());
         }

         this.terrainScanIndex = 0;
      }

      int width = 81;
      int columnLimit = width * width;
      if (this.terrainScanIndex < columnLimit) {
         for (int batchEnd = Math.min(columnLimit, this.terrainScanIndex + 30); this.terrainScanIndex < batchEnd; this.terrainScanIndex++) {
            int offsetX = this.terrainScanIndex % width - 40;
            int offsetZ = this.terrainScanIndex / width - 40;
            int x = this.terrainCenter.getX() + offsetX;
            int z = this.terrainCenter.getZ() + offsetZ;
            int topY = this.terrainCenter.getY() + 24;
            int bottomY = Math.max(MinecraftAccess.mc.level.getMinY(), this.terrainCenter.getY() - 48);
            int surfaceY = UNKNOWN_SURFACE_Y;
            String blockId = "";
            String fluidId = "";
            boolean standable = false;

            for (int y = topY;
               y >= bottomY;
               y--
            ) {
               BlockPos position = new BlockPos(x, y, z);
               BlockState blockState = MinecraftAccess.mc.level.getBlockState(position);
               FluidState fluidState = blockState.getFluidState();
               if (!fluidState.isEmpty() && fluidId.isEmpty()) {
                  fluidId = fluidState.is(FluidTags.LAVA) ? LAVA_FLUID_LABEL : WATER_FLUID_LABEL;
               }

               if (!blockState.getCollisionShape(MinecraftAccess.mc.level, position).isEmpty()) {
                  surfaceY = y + 1;
                  blockId = BuiltInRegistries.BLOCK.getKey(blockState.getBlock()).getPath();
                  BlockPos standPosition = position.above();
                  standable = MinecraftAccess.mc
                        .level
                        .getBlockState(standPosition)
                        .getCollisionShape(MinecraftAccess.mc.level, standPosition)
                        .isEmpty()
                     && MinecraftAccess.mc
                        .level
                        .getBlockState(standPosition.above())
                        .getCollisionShape(MinecraftAccess.mc.level, standPosition.above())
                        .isEmpty()
                     && MinecraftAccess.mc.level.getFluidState(standPosition).isEmpty();
                  break;
               }
            }

            if (this.blocksWriter != null) {
               this.blocksWriter
                  .write(
                     x
                        + ","
                        + z
                        + ","
                        + this.describeColumn(
                           x, z, topY, bottomY
                        )
                  );
               this.blocksWriter.newLine();
            }

            if (surfaceY != MISSING_SURFACE_Y) {
               this.columnCount++;
               if (blockId.contains(MAGMA_BLOCK_MARKER)) {
                  this.magmaColumnCount++;
               }

               if (LAVA_COLUMN_LABEL.equals(fluidId)) {
                  this.lavaColumnCount++;
               }

               if (!standable) {
                  this.unstandableColumnCount++;
               }

               this.minSurfaceY = Math.min(this.minSurfaceY, surfaceY);
               this.maxSurfaceY = Math.max(this.maxSurfaceY, surfaceY);
               this.terrainWriter
                  .write(
                     String.format(
                        Locale.ROOT,
                        TERRAIN_ROW_FORMAT,
                        x,
                        z,
                        surfaceY,
                        blockId,
                        fluidId,
                        standable ? 1 : 0,
                        offsetX,
                        offsetZ
                     )
                  );
               this.terrainWriter.newLine();
            }
         }

         if (this.terrainScanIndex >= columnLimit) {
            this.terrainWriter.flush();
         }
      }
   }

   VBSuckerTraceRecorder(VBSucker vBSucker) {
      this.minSurfaceY = INITIAL_MIN_SURFACE_Y;
      this.maxSurfaceY = INITIAL_MAX_SURFACE_Y;
      this.statusMessage = "";
      this.vBSucker = vBSucker;
   }

   private void flushWriters() throws IOException {
      for (BufferedWriter writer : new BufferedWriter[]{
         this.itemsWriter, this.flightsWriter, this.playersWriter, this.hitsWriter, this.terrainWriter, this.brainWriter, this.blocksWriter, this.inventoryWriter, this.frictionWriter, this.speedWriter
      }) {
         if (writer != null) {
            writer.flush();
         }
      }
   }

   void start() {
      if (!this.recording && MinecraftAccess.mc.player != null && MinecraftAccess.mc.level != null) {
         String directoryName = new SimpleDateFormat(DIRECTORY_DATE_FORMAT, Locale.ROOT).format(new Date());
         this.file = new File(MinecraftAccess.mc.gameDirectory, "britva/vulcan/" + directoryName);

         try {
            if (!this.file.exists() && !this.file.mkdirs()) {
               this.statusMessage = "не удалось создать " + this.file;
               return;
            }

            this.itemsWriter = this.openCsv(ITEMS_FILENAME, ITEMS_HEADER);
            this.flightsWriter = this.openCsv(FLIGHTS_FILENAME, FLIGHTS_HEADER);
            this.playersWriter = this.openCsv(PLAYERS_FILENAME, PLAYERS_HEADER);
            this.hitsWriter = this.openCsv(HITS_FILENAME, HITS_HEADER);
            this.terrainWriter = this.openCsv(TERRAIN_FILENAME, TERRAIN_HEADER);
            this.brainWriter = this.openCsv(BRAIN_FILENAME, BRAIN_HEADER);
            this.blocksWriter = this.openCsv(BLOCKS_FILENAME, BLOCKS_HEADER);
            this.inventoryWriter = this.openCsv(INVENTORY_FILENAME, INVENTORY_HEADER);
            this.frictionWriter = this.openCsv(FRICTION_FILENAME, FRICTION_HEADER);
            this.speedWriter = this.openCsv(SPEED_FILENAME, SPEED_HEADER);
            this.previousInventorySignature = "";
            this.previousSpeedStateSignature = "";
            this.tickCount = 0;
            this.startedAtMillis = System.currentTimeMillis();
            this.activeTracks.clear();
            this.completedTracks.clear();
            this.previousPlayerPositions.clear();
            this.previousPlayerSwingStates.clear();
            this.playerStats.clear();
            this.packetEvents.clear();
            this.terrainCenter = null;
            this.terrainScanIndex = -1;
            this.columnCount = this.magmaColumnCount = this.lavaColumnCount = this.unstandableColumnCount = 0;
            this.minSurfaceY = RESET_MIN_SURFACE_Y;
            this.maxSurfaceY = RESET_MAX_SURFACE_Y;
            this.damageToUsCount = 0;
            this.кl = 0.0;
            this.writeSessionMetadata();
            if (!sg.MovementTraceRecorder.isRecording()) {
               this.movementTraceStarted = sg.MovementTraceRecorder.startRecording("vulcan_" + directoryName, MinecraftAccess.mc.player);
            }

            this.recording = true;
            this.statusMessage = "пишу в " + this.file.getName();
            sendSummaryMessage("§7[VBSucker] дебаг пишется в britva/vulcan/" + this.file.getName());
         } catch (IOException startFailure) {
            this.statusMessage = "запись недоступна: " + startFailure.getMessage();
            this.closeWriters();
         }
      }
   }

   private String describeColumn(int x, int z, int topY, int bottomY) throws IOException {
      StringBuilder segments = new StringBuilder();
      char previousKind = '.';
      int segmentTop = topY;

      for (int y = topY; y >= bottomY - 1; y--) {
         char kind = y < bottomY
            ? '.'
            : this.classifyBlock(new BlockPos(x, y, z));
         if (y >= bottomY && this.frictionWriter != null) {
            float friction = MinecraftAccess.mc
               .level
               .getBlockState(new BlockPos(x, y, z))
               .getBlock()
               .getFriction();
            if (Math.abs(friction - DEFAULT_BLOCK_FRICTION) > MIN_FRICTION_DELTA) {
               this.frictionWriter
                  .write(
                     String.format(Locale.ROOT, FRICTION_ROW_FORMAT, x, y, z, friction)
                  );
               this.frictionWriter.newLine();
            }
         }

         if (kind != previousKind) {
            if (previousKind != '.') {
               if (segments.length() > 0) {
                  segments.append('|');
               }

               segments.append(segmentTop)
                  .append(':')
                  .append(segmentTop - y)
                  .append(previousKind);
            }

            previousKind = kind;
            segmentTop = y;
         }
      }

      return segments.toString();
   }

   private static String formatPosition(Vec3 position) {
      return position == null
         ? MISSING_POSITION_FIELDS
         : String.format(Locale.ROOT, POSITION_FORMAT, position.x, position.y, position.z);
   }

   private void drainPacketEvents() throws IOException {
      Object[] event;
      while ((event = this.packetEvents.poll()) != null) {
         if (DRAIN_TAKE_EVENT_TYPE.equals(event[0])) {
            int itemEntityId = (Integer)event[1];
            int takerId = (Integer)event[2];
            VBSuckerTraceRecorder.Track track = this.activeTracks.get(itemEntityId);
            Entity taker = MinecraftAccess.mc.level.getEntity(takerId);
            String takerName = taker == null
               ? "#" + takerId
               : (taker == MinecraftAccess.mc.player ? TAKEN_BY_SELF_LABEL : taker.getName().getString());
            if (track != null) {
               track.takenBy = takerName;
               track.takenTick = this.tickCount;
            }
         } else if (DRAIN_DAMAGE_EVENT_TYPE.equals(event[0])) {
            int victimId = (Integer)event[1];
            int sourceId = (Integer)event[2];
            int directSourceId = (Integer)event[3];
            Entity victim = MinecraftAccess.mc.level.getEntity(victimId);
            Entity source = sourceId >= 0 ? MinecraftAccess.mc.level.getEntity(sourceId) : null;
            Entity directSource = directSourceId >= 0 ? MinecraftAccess.mc.level.getEntity(directSourceId) : null;
            boolean isUs = victim == MinecraftAccess.mc.player;
            if (isUs) {
               this.damageToUsCount++;
            }

            if (source instanceof Player && isUs) {
               this.playerStats.computeIfAbsent(source.getName().getString(), name -> new VBSuckerTraceRecorder.PlayerStat()).hitsOnUs++;
            }

            this.hitsWriter
               .write(
                  String.format(
                     Locale.ROOT,
                     DAMAGE_ROW_FORMAT,
                     this.tickCount,
                     victim == null ? "#" + victimId : getEntityLabel(victim),
                     isUs ? 1 : 0,
                     source == null
                        ? (sourceId >= 0 ? "#" + sourceId : "")
                        : getEntityLabel(source),
                     directSource == null
                        ? (directSourceId >= 0 ? "#" + directSourceId : "")
                        : getEntityLabel(directSource),
                     event[4],
                     formatPosition(victim == null ? null : victim.position()),
                     formatPosition(source == null ? null : source.position())
                  )
               );
            this.hitsWriter.newLine();
         }
      }
   }

   static final class PlayerStat {
      int tickCount;
      int movingTickCount;
      int sprintingTickCount;
      int swingCount;
      int hitsOnUs;
      double totalMovementSpeed;
      double maxMovementSpeed;
   }

   static final class Track {
      int entityId;
      String itemId = "";
      String itemName = "";
      int itemCount;
      boolean trackedItem;
      int firstTick;
      Vec3 firstPosition;
      Vec3 firstVelocity;
      Vec3 lastPosition;
      boolean airborneAtFirst;
      Vec3 predictedLanding;
      int predictedFlightTicks = -1;
      int landedTick = -1;
      Vec3 landingPosition;
      int lastTick;
      String takenBy = "";
      int takenTick = -1;
      double distanceAtEnd;
      int ourPlanTicks;
      String endReason;
      private static final double INITIAL_END_DISTANCE = -1.0;

      Track() {
         this.distanceAtEnd = INITIAL_END_DISTANCE;
         this.endReason = "";
      }
   }
}
