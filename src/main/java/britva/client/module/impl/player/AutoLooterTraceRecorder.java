package britva.client.module.impl.player;

import baritone.api.IBaritone;
import baritone.api.pathing.goals.Goal;
import baritone.api.utils.interfaces.IGoalRenderPos;
import britva.client.api.MinecraftAccess;
import britva.client.profile.ProfileRoleChecks;
import britva.client.util.movement.MovementDirectionUtils;
import britva.client.util.world.ClientWorldUtils;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import sg.MovementTraceRecorder;

final class AutoLooterTraceRecorder {
   private static final int Йл = 64;
   private static final int ЙХ = 8;
   private static final int ЙЦ = 16;
   private static final int Йъ = 3;
   private static final int Йя = 5;
   private final AutoLooter autoLooter;
   private File file;
   private BufferedWriter ticksWriter;
   private BufferedWriter phasesWriter;
   private BufferedWriter chestsWriter;
   private BufferedWriter windowsWriter;
   private BufferedWriter inventoryWriter;
   private BufferedWriter actionsWriter;
   private BufferedWriter chatWriter;
   private BufferedWriter anarchyWriter;
   private BufferedWriter notesWriter;
   private BufferedWriter blocksWriter;
   private boolean recording;
   private boolean movementTraceStarted;
   private int tickCount;
   private long startedAtMillis;
   private int flushTickCounter;
   private String statusMessage = "";
   private AutoLooter.Phase recordedPhase;
   private long phaseStartedAtMillis;
   private final Map<BlockPos, AutoLooterTraceRecorder.ChestShot> chestSnapshots = new HashMap<>();
   private String previousInventorySignature = "";
   private Map<String, Integer> previousInventoryCounts = new TreeMap<>();
   private int freeSlots;
   private int goldenCarrotCount;
   private int speedPotionCount;
   private int invisibilityPotionCount;
   private int windowId = -1;
   private String windowTitle = "";
   private long windowOpenedAtMillis;
   private int freeSlotsBeforeWindow;
   private int currentAnarchy;
   private boolean inHub;
   private boolean wasDead;
   private String tickNotes;
   private long lastTickAtMillis;
   private static final long Б9 = 3000L;
   private final Set<Long> recordedColumns;
   private Object recordedWorld;
   private int noteCount;
   private int lootWindowCount;
   private int missedChestCount;
   private int deathCount;
   private int restockWindowCount;
   private int depositWindowCount;
   private int hubEntryCount;
   private int actionCount;
   private final Map<AutoLooter.Phase, Long> phaseDurationsMillis;
   private final Map<AutoLooter.Phase, Long> phaseTickCounts;
   private int phaseStartedAtTick;
   private static final char к = '.';
   private static final char р = '|';
   private static final char й = ':';
   private static final int INITIAL_ANARCHY = Integer.MIN_VALUE;
   private static final String ADMIN_ONLY_STATUS = "выключено: записи доступны только администратору";
   private static final String INVALID_DIRECTORY_CHARACTERS = "[^A-Za-z0-9А-Яа-яЁё_-]";
   private static final String DIRECTORY_CHARACTER_REPLACEMENT = "_";
   private static final String DIRECTORY_DATE_FORMAT = "yyyyMMdd_HHmmss";
   private static final String TICKS_FILENAME = "ticks.csv";
   private static final String TICKS_HEADER = "tick,ms,phase,phaseMs,x,y,z,yaw,pitch,onGround,sprint,sneak,hp,food,speedSec,invisSec,free,carrots,speedPots,invisPots,hand,window,moving,pathing,calc,goal,proc,pvp,hub,anarchy,chests,soonMs,target,targetDist,aiming,brushing,carry,looted,pots,sands,env,keys,hcol,warden,note";
   private static final String PHASES_FILENAME = "phases.csv";
   private static final String PHASES_HEADER = "tick,ms,from,to,heldMs,x,y,z,anarchy,hp,free,reason";
   private static final String CHESTS_FILENAME = "chests.csv";
   private static final String CHESTS_HEADER = "tick,ms,event,x,y,z,openInMs,misses,dist,phase,note";
   private static final String WINDOWS_FILENAME = "windows.csv";
   private static final String WINDOWS_HEADER = "tick,ms,event,title,slots,size,heldMs,phase,freeBefore,freeAfter";
   private static final String INVENTORY_FILENAME = "inventory.csv";
   private static final String INVENTORY_HEADER = "tick,ms,free,carrots,speedPots,invisPots,valuables,junk,delta";
   private static final String ACTIONS_FILENAME = "actions.csv";
   private static final String ACTIONS_HEADER = "tick,ms,phase,action,arg";
   private static final String CHAT_FILENAME = "chat.csv";
   private static final String CHAT_HEADER = "tick,ms,phase,matched,text";
   private static final String ANARCHY_FILENAME = "anarchy.csv";
   private static final String ANARCHY_HEADER = "tick,ms,event,from,to,phase,note";
   private static final String NOTES_FILENAME = "notes.log";
   private static final String NOTES_HEADER = "# tick <сообщение trace() модуля>";
   private static final String BLOCKS_FILENAME = "blocks.csv";
   private static final String BLOCKS_HEADER = "an,x,z,top,segments";
   private static final int RESET_ANARCHY = Integer.MIN_VALUE;
   private static final String SELF_PLAYER_ALIAS = "я";
   private static final String SUMMARY_FILENAME = "summary.txt";
   private static final String SESSION_JSON_START = "{\n";
   private static final String STARTED_AT_JSON_KEY = "  \"startedAt\": \"";
   private static final String SESSION_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
   private static final String STARTED_AT_JSON_END = "\",\n";
   private static final String PLAYER_JSON_KEY = "  \"player\": \"";
   private static final String PLAYER_JSON_END = "\",\n";
   private static final String NICK_JSON_KEY = "  \"nick\": \"";
   private static final String NICK_JSON_END = "\",\n";
   private static final String SERVER_JSON_KEY = "  \"server\": \"";
   private static final String SERVER_JSON_END = "\",\n";
   private static final String SESSION_JSON_END = "\n}\n";
   private static final String SESSION_FILENAME = "session.json";
   private static final String JSON_BACKSLASH = "\\";
   private static final String JSON_ESCAPED_BACKSLASH = "\\\\";
   private static final String JSON_QUOTE = "\"";
   private static final String JSON_ESCAPED_QUOTE = "\\\"";
   private static final long NANOS_PER_MILLI = 1000000L;
   private static final String UNKNOWN_PHASE = "-";
   private static final String INITIAL_PHASE_LABEL = "старт";
   private static final int UNKNOWN_ANARCHY = Integer.MIN_VALUE;
   private static final String HUB_ENTER_LABEL = "хаб-вошёл";
   private static final String HUB_EXIT_LABEL = "хаб-вышел";
   private static final String DEATH_LABEL = "смерть";
   private static final String RESPAWN_LABEL = "возрождение";
   private static final String CHEST_FOUND_LABEL = "найден";
   private static final String CHEST_TIMER_LABEL = "таймер";
   private static final String UNKNOWN_CHEST_TIMER = "-";
   private static final long TIMER_MILLIS_PER_SECOND = 1000L;
   private static final String CHEST_MISS_LABEL = "промах";
   private static final String CHEST_BLACKLIST_LABEL = "чёрный-список";
   private static final long BLACKLIST_MILLIS_PER_SECOND = 1000L;
   private static final String DISTANCE_FORMAT = "%.1f";
   private static final String GOLDEN_CARROT_ID = "golden_carrot";
   private static final String INVENTORY_DELTA_SEPARATOR = " ";
   private static final String POSITIVE_DELTA_PREFIX = "+";
   private static final String REMOVED_ITEM_SEPARATOR = " ";
   private static final long COLUMN_X_MASK = 67108863L;
   private static final long COLUMN_Z_MASK = 67108863L;
   private static final double TALL_BLOCK_HEIGHT = 1.01;
   private static final double MIN_FULL_BLOCK_X = 0.01;
   private static final double MIN_FULL_BLOCK_Z = 0.01;
   private static final double MAX_FULL_BLOCK_X = 0.99;
   private static final double MAX_FULL_BLOCK_Z = 0.99;
   private static final double MIN_FULL_BLOCK_Y = 0.01;
   private static final double MAX_FULL_BLOCK_Y = 0.99;
   private static final double MAX_SLAB_HEIGHT = 0.51;
   private static final double MIN_TOP_BLOCK_HEIGHT = 0.49;
   private static final double MAX_WARDEN_DISTANCE_SQUARED = 2304.0;
   private static final String WARDEN_FORMAT = "%.1f:%d:%.1f:%.1f:%.1f";
   private static final String NO_INPUT_LABEL = "-";
   private static final String EMPTY_INPUT_LABEL = "-";
   private static final long CLIENT_IDLE_WARNING_MILLIS = 3000L;
   private static final long IDLE_MILLIS_PER_SECOND = 1000L;
   private static final String POSITION_ROTATION_FORMAT = "%.2f,%.2f,%.2f,%.1f,%.1f";
   private static final String TARGET_DISTANCE_FORMAT = "%.1f";
   private static final long INITIAL_EARLIEST_OPENING = Long.MAX_VALUE;
   private static final long SUMMARY_MILLIS_PER_SECOND = 1000L;
   private static final String PHASE_SHARE_LABEL = "Время по фазам (по тикам):";
   private static final long IDLE_TOTAL_MILLIS_PER_SECOND = 1000L;
   private static final long MIN_SUMMARY_IDLE_SECONDS = 30L;
   private static final long IDLE_REPORT_MILLIS_PER_SECOND = 1000L;
   private static final long PERCENTAGE_SCALE = 100L;
   private static final String CHEST_FORGOTTEN_LABEL = "забыт";

   void recordAction(String action, String argument) {
      if (this.recording && this.actionsWriter != null) {
         this.actionCount++;
         this.writeLine(this.actionsWriter, this.tickCount + "," + this.getElapsedMillis() + "," + this.getPhaseName() + "," + sanitizeCsv(action) + "," + sanitizeCsv(argument));
      }
   }

   void recordTick() {
      if (this.recording && MinecraftAccess.mc.player != null && MinecraftAccess.mc.level != null) {
         this.tickCount++;
         AutoLooter.State state = this.autoLooter.getTraceState();
         long nowMillis = monotonicMillis();

         try {
            this.recordPhaseChange(state, nowMillis);
            this.recordWorldTransitions(state);
            this.recordWindow(state);
            this.recordChestChanges(state, nowMillis);
            this.recordInventory();
            this.recordNearbyColumns();
            this.recordTickSnapshot(state, nowMillis);
            if (++this.flushTickCounter % 64 == 0) {
               this.flushWriters();
            }
         } catch (IOException writeFailure) {
            this.statusMessage = "ошибка записи: " + writeFailure.getMessage();
         }

         this.tickNotes = "";
      }
   }

   int getNoteCount() {
      return this.noteCount;
   }

   private void recordInventory() {
      Inventory inventory = MinecraftAccess.mc.player.getInventory();
      Map<String, Integer> counts = new TreeMap<>();
      int freeSlots = 0;

      for (int slotIndex = 0; slotIndex < 36; slotIndex++) {
         ItemStack stack = inventory.getItem(slotIndex);
         if (stack.isEmpty()) {
            freeSlots++;
         } else {
            counts.merge(
               BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath(), stack.getCount(), Integer::sum
            );
         }
      }

      String signature = counts.toString();
      if (!signature.equals(this.previousInventorySignature)) {
         int valuableCount = 0;
         int junkCount = 0;

         for (int slotIndex = 0; slotIndex < 36; slotIndex++) {
            ItemStack stack = inventory.getItem(slotIndex);
            if (!stack.isEmpty()) {
               if (this.autoLooter.isSelectedLootStack(stack)) {
                  valuableCount += stack.getCount();
               } else {
                  junkCount += stack.getCount();
               }
            }
         }

         this.freeSlots = freeSlots;
         this.goldenCarrotCount = counts.getOrDefault(GOLDEN_CARROT_ID, 0);
         this.speedPotionCount = this.autoLooter.getTraceSpeedPotionCount();
         this.invisibilityPotionCount = this.autoLooter.getInventoryInvisibilityCount();
         StringBuilder delta = new StringBuilder();

         for (Entry<String, Integer> entry : counts.entrySet()) {
            int previousCount = this.previousInventoryCounts.getOrDefault(entry.getKey(), 0);
            if (previousCount != entry.getValue()) {
               delta.append(delta.length() == 0 ? "" : INVENTORY_DELTA_SEPARATOR)
                  .append(entry.getValue() > previousCount ? POSITIVE_DELTA_PREFIX : "")
                  .append(entry.getValue() - previousCount)
                  .append(' ')
                  .append(entry.getKey());
            }
         }

         for (Entry<String, Integer> entry : this.previousInventoryCounts.entrySet()) {
            if (!counts.containsKey(entry.getKey())) {
               delta.append(delta.length() == 0 ? "" : REMOVED_ITEM_SEPARATOR)
                  .append('-')
                  .append(entry.getValue())
                  .append(' ')
                  .append(entry.getKey());
            }
         }

         this.writeLine(
            this.inventoryWriter,
            this.tickCount
               + ","
               + this.getElapsedMillis()
               + ","
               + this.freeSlots
               + ","
               + this.goldenCarrotCount
               + ","
               + this.speedPotionCount
               + ","
               + this.invisibilityPotionCount
               + ","
               + valuableCount
               + ","
               + junkCount
               + ","
               + sanitizeCsv(delta.toString())
         );
         this.previousInventorySignature = signature;
         this.previousInventoryCounts = counts;
      }
   }

   private static boolean isCombatActive() {
      try {
         return ClientWorldUtils.isInCombat();
      } catch (Throwable combatFailure) {
         return false;
      }
   }

   private void recordChestEvent(
      String event,
      BlockPos position,
      AutoLooter.ChestInfo info,
      long nowMillis,
      String note
   ) {
      double distance = Math.sqrt(MinecraftAccess.mc.player.distanceToSqr(Vec3.atCenterOf(position)));
      this.writeLine(
         this.chestsWriter,
         this.tickCount
            + ","
            + this.getElapsedMillis()
            + ","
            + event
            + ","
            + position.getX()
            + ","
            + position.getY()
            + ","
            + position.getZ()
            + ","
            + (info != null && info.readyAtMillis > 0L ? info.readyAtMillis - nowMillis : "")
            + ","
            + (info == null ? "" : info.lootMissCount)
            + ","
            + String.format(Locale.ROOT, DISTANCE_FORMAT, distance)
            + ","
            + this.getPhaseName()
            + ","
            + sanitizeCsv(note)
      );
   }

   private String getPhaseName() {
      AutoLooter.State state = this.autoLooter.getTraceState();
      return state != null && state.phase != null ? state.phase.name() : UNKNOWN_PHASE;
   }

   private static char classifyBlock(BlockPos position) {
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

   private static BlockPos getPhaseTarget(AutoLooter.State state) {
      return switch (state.phase) {
         case TOUR -> state.tourChestPosition;
         case RUSH -> state.raceChestPosition;
         case LOOT -> state.currentLootChestPosition;
         case RESTOCK -> state.supplyContainerPosition;
         case DEPOSIT -> state.lootDepositChestPosition;
         case END_POTS -> state.endTargetPosition;
         default -> null;
      };
   }

   private void writeSessionMetadata() throws IOException {
      ServerData server = MinecraftAccess.mc.getCurrentServer();
      StringBuilder metadata = new StringBuilder(SESSION_JSON_START);
      metadata.append(STARTED_AT_JSON_KEY).append(new SimpleDateFormat(SESSION_DATE_FORMAT, Locale.ROOT).format(new Date())).append(STARTED_AT_JSON_END);
      metadata.append(PLAYER_JSON_KEY).append(escapeJson(MinecraftAccess.mc.player.getGameProfile().getName())).append(PLAYER_JSON_END);
      metadata.append(NICK_JSON_KEY).append(escapeJson(this.autoLooter.getTraceAccountName())).append(NICK_JSON_END);
      metadata.append(SERVER_JSON_KEY).append(escapeJson(server == null ? "" : server.ip)).append(SERVER_JSON_END);
      metadata.append(this.autoLooter.getTraceConfigJsonFields());
      metadata.append(SESSION_JSON_END);
      Files.write(new File(this.file, SESSION_FILENAME).toPath(), metadata.toString().getBytes(StandardCharsets.UTF_8));
   }

   private void closeWriters() {
      for (BufferedWriter writer : new BufferedWriter[]{
         this.ticksWriter, this.phasesWriter, this.chestsWriter, this.windowsWriter, this.inventoryWriter, this.actionsWriter, this.chatWriter, this.anarchyWriter, this.notesWriter, this.blocksWriter
      }) {
         if (writer != null) {
            try {
               writer.flush();
               writer.close();
            } catch (IOException closeFailure) {
            }
         }
      }

      this.ticksWriter = this.phasesWriter = this.chestsWriter = this.windowsWriter = this.inventoryWriter = this.actionsWriter = this.chatWriter = this.anarchyWriter = this.notesWriter = null;
      this.blocksWriter = null;
   }

   private static String describeKeys() {
      Input input = MinecraftAccess.mc.player.input != null ? MinecraftAccess.mc.player.input.keyPresses : null;
      if (input == null) {
         return NO_INPUT_LABEL;
      }

      StringBuilder keys = new StringBuilder(6);
      if (input.forward()) {
         keys.append('W');
      }

      if (input.backward()) {
         keys.append('S');
      }

      if (input.left()) {
         keys.append('A');
      }

      if (input.right()) {
         keys.append('D');
      }

      if (input.jump()) {
         keys.append('J');
      }

      if (input.shift()) {
         keys.append('C');
      }

      return keys.length() == 0 ? EMPTY_INPUT_LABEL : keys.toString();
   }

   private static String sanitizeCsv(String text) {
      if (text != null && !text.isEmpty()) {
         StringBuilder sanitized = new StringBuilder(text.length());

         for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            sanitized.append(
               character != ',' && character != '\n' && character != '\r' ? character : ' '
            );
         }

         return sanitized.toString();
      } else {
         return "";
      }
   }

   void recordChat(String message, boolean matched) {
      if (this.recording && this.chatWriter != null) {
         this.writeLine(this.chatWriter, this.tickCount + "," + this.getElapsedMillis() + "," + this.getPhaseName() + "," + (matched ? 1 : 0) + "," + sanitizeCsv(message));
      }
   }

   void recordNote(String note) {
      if (this.recording && this.notesWriter != null && note != null) {
         try {
            this.notesWriter.write(Integer.toString(this.tickCount));
            this.notesWriter.write(32);
            this.notesWriter.write(note);
            this.notesWriter.newLine();
         } catch (IOException writeFailure) {
            this.statusMessage = "ошибка записи: " + writeFailure.getMessage();
         }

         this.tickNotes = this.tickNotes.isEmpty() ? note : this.tickNotes + " | " + note;
         this.noteCount++;
      }
   }

   private static String escapeJson(String text) {
      return text == null ? "" : text.replace(JSON_BACKSLASH, JSON_ESCAPED_BACKSLASH).replace(JSON_QUOTE, JSON_ESCAPED_QUOTE);
   }

   private static long monotonicMillis() {
      return System.nanoTime() / NANOS_PER_MILLI;
   }

   File getSessionDirectory() {
      return this.file;
   }

   private void flushWriters() throws IOException {
      for (BufferedWriter writer : new BufferedWriter[]{
         this.ticksWriter, this.phasesWriter, this.chestsWriter, this.windowsWriter, this.inventoryWriter, this.actionsWriter, this.chatWriter, this.anarchyWriter, this.notesWriter, this.blocksWriter
      }) {
         if (writer != null) {
            writer.flush();
         }
      }
   }

   private BufferedWriter openCsv(String filename, String header) throws IOException {
      BufferedWriter writer = Files.newBufferedWriter(new File(this.file, filename).toPath(), StandardCharsets.UTF_8);
      writer.write(header);
      writer.newLine();
      return writer;
   }

   private static String describeEnvironment() {
      BlockPos position = MinecraftAccess.mc.player.blockPosition();
      StringBuilder environment = new StringBuilder(7);
      environment.append(classifyBlock(position.below()));
      environment.append(classifyBlock(position));
      environment.append(classifyBlock(position.above()));
      environment.append(classifyBlock(position.north()));
      environment.append(classifyBlock(position.east()));
      environment.append(classifyBlock(position.south()));
      environment.append(classifyBlock(position.west()));
      return environment.toString();
   }

   private static int countOccupiedContainerSlots(AbstractContainerMenu menu) {
      int containerSlots = getContainerSlotCount(menu);
      int occupiedSlots = 0;

      for (int slotIndex = 0;
         slotIndex < containerSlots && slotIndex < menu.slots.size();
         slotIndex++
      ) {
         if (!menu.getSlot(slotIndex).getItem().isEmpty()) {
            occupiedSlots++;
         }
      }

      return occupiedSlots;
   }

   private long getElapsedMillis() {
      return monotonicMillis() - this.startedAtMillis;
   }

   private void recordNearbyColumns() {
      if (this.blocksWriter != null) {
         if (this.recordedWorld != MinecraftAccess.mc.level) {
            this.recordedWorld = MinecraftAccess.mc.level;
            this.recordedColumns.clear();
         }

         BlockPos position = MinecraftAccess.mc.player.blockPosition();
         int anarchy = this.autoLooter.getTraceCurrentAnarchy();
         int remainingColumns = 16;

         for (int radius = 0; radius <= 8 && remainingColumns > 0; radius++) {
            for (int offsetX = -radius;
               offsetX <= radius && remainingColumns > 0;
               offsetX++
            ) {
               for (int offsetZ = -radius;
                  offsetZ <= radius && remainingColumns > 0;
                  offsetZ++
               ) {
                  if (Math.max(Math.abs(offsetX), Math.abs(offsetZ)) == radius) {
                     int x = position.getX() + offsetX;
                     int z = position.getZ() + offsetZ;
                     long columnKey = (x & COLUMN_X_MASK) << 38
                        | (z & COLUMN_Z_MASK) << 12
                        | position.getY() >> 3 & 4095;
                     if (this.recordedColumns.add(columnKey)) {
                        if (!MinecraftAccess.mc
                           .level
                           .hasChunkAt(new BlockPos(x, position.getY(), z))) {
                           this.recordedColumns.remove(columnKey);
                        } else {
                           remainingColumns--;
                           int topY = position.getY() + 3;
                           this.writeLine(
                              this.blocksWriter,
                              anarchy
                                 + ","
                                 + x
                                 + ","
                                 + z
                                 + ","
                                 + topY
                                 + ","
                                 + describeColumn(
                                    x,
                                    z,
                                    topY,
                                    position.getY() - 5
                                 )
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static int getContainerSlotCount(AbstractContainerMenu menu) {
      return menu instanceof ChestMenu chestMenu
         ? chestMenu.getContainer().getContainerSize()
         : Math.max(0, menu.slots.size() - 36);
   }

   private static String describeWardens() {
      try {
         List<Warden> wardens = new ArrayList<>();

         for (Entity entity : MinecraftAccess.mc.level.entitiesForRendering()) {
            if (entity instanceof Warden scannedWarden
               && scannedWarden.isAlive()
               && MinecraftAccess.mc.player.distanceToSqr(scannedWarden) <= MAX_WARDEN_DISTANCE_SQUARED) {
               wardens.add(scannedWarden);
            }
         }

         if (wardens.isEmpty()) {
            return "";
         }

         wardens.sort(Comparator.comparingDouble(distanceCandidateWarden -> MinecraftAccess.mc.player.distanceToSqr(distanceCandidateWarden)));
         StringBuilder description = new StringBuilder();

         for (int wardenIndex = 0; wardenIndex < Math.min(3, wardens.size()); wardenIndex++) {
            Warden rankedWarden = wardens.get(wardenIndex);
            if (wardenIndex > 0) {
               description.append(';');
            }

            description.append(
               String.format(
                  Locale.ROOT,
                  WARDEN_FORMAT,
                  Math.sqrt(MinecraftAccess.mc.player.distanceToSqr(rankedWarden)),
                  rankedWarden.getClientAngerLevel(),
                  rankedWarden.getX(),
                  rankedWarden.getY(),
                  rankedWarden.getZ()
               )
            );
         }

         return description.toString();
      } catch (Throwable wardenFailure) {
         return "";
      }
   }

   private void recordWindow(AutoLooter.State state) {
      AbstractContainerMenu menu = MinecraftAccess.mc.player.containerMenu;
      boolean open = menu != null && menu != MinecraftAccess.mc.player.inventoryMenu;
      int windowId = open ? menu.containerId : -1;
      if (windowId != this.windowId) {
         long nowMillis = monotonicMillis();
         int freeSlots = this.autoLooter.getTraceEmptyInventorySlots();
         if (this.windowId != -1) {
            this.writeLine(
               this.windowsWriter,
               this.tickCount
                  + ","
                  + this.getElapsedMillis()
                  + ",закрыл,"
                  + sanitizeCsv(this.windowTitle)
                  + ",,,"
                  + (nowMillis - this.windowOpenedAtMillis)
                  + ","
                  + this.getPhaseName()
                  + ","
                  + this.freeSlotsBeforeWindow
                  + ","
                  + freeSlots
            );
         }

         if (open) {
            this.windowTitle = MinecraftAccess.mc.screen == null ? "" : MinecraftAccess.mc.screen.getTitle().getString();
            this.windowOpenedAtMillis = nowMillis;
            this.freeSlotsBeforeWindow = freeSlots;
            this.writeLine(
               this.windowsWriter,
               this.tickCount
                  + ","
                  + this.getElapsedMillis()
                  + ",открыл,"
                  + sanitizeCsv(this.windowTitle)
                  + ","
                  + countOccupiedContainerSlots(menu)
                  + ","
                  + getContainerSlotCount(menu)
                  + ",,"
                  + this.getPhaseName()
                  + ","
                  + freeSlots
                  + ","
            );
            if (state.phase == AutoLooter.Phase.LOOT || state.phase == AutoLooter.Phase.RUSH) {
               this.lootWindowCount++;
            }

            if (state.phase == AutoLooter.Phase.RESTOCK) {
               this.restockWindowCount++;
            }

            if (state.phase == AutoLooter.Phase.DEPOSIT) {
               this.depositWindowCount++;
            }
         } else {
            this.windowTitle = "";
         }

         this.windowId = windowId;
      }
   }

   private void writeLine(BufferedWriter writer, String line) {
      if (writer != null) {
         try {
            writer.write(line);
            writer.newLine();
         } catch (IOException writeFailure) {
            this.statusMessage = "ошибка записи: " + writeFailure.getMessage();
         }
      }
   }

   private void recordPhaseChange(AutoLooter.State state, long nowMillis) {
      if (state.phase != this.recordedPhase) {
         long heldMillis = this.recordedPhase == null ? 0L : nowMillis - this.phaseStartedAtMillis;
         if (this.recordedPhase != null) {
            this.phaseDurationsMillis.merge(this.recordedPhase, heldMillis, Long::sum);
            this.phaseTickCounts.merge(this.recordedPhase, (long)(this.tickCount - this.phaseStartedAtTick), Long::sum);
         }

         this.writeLine(
            this.phasesWriter,
            this.tickCount
               + ","
               + this.getElapsedMillis()
               + ","
               + (this.recordedPhase == null ? INITIAL_PHASE_LABEL : this.recordedPhase.name())
               + ","
               + state.phase.name()
               + ","
               + heldMillis
               + ","
               + (int)MinecraftAccess.mc.player.getX()
               + ","
               + (int)MinecraftAccess.mc.player.getY()
               + ","
               + (int)MinecraftAccess.mc.player.getZ()
               + ","
               + this.autoLooter.getTraceCurrentAnarchy()
               + ","
               + (int)MinecraftAccess.mc.player.getHealth()
               + ","
               + this.autoLooter.getTraceEmptyInventorySlots()
               + ","
               + sanitizeCsv(this.tickNotes)
         );
         this.recordedPhase = state.phase;
         this.phaseStartedAtMillis = nowMillis;
         this.phaseStartedAtTick = this.tickCount;
      }
   }

   private void recordTickSnapshot(AutoLooter.State state, long nowMillis) {
      if (this.lastTickAtMillis != 0L && nowMillis - this.lastTickAtMillis > CLIENT_IDLE_WARNING_MILLIS) {
         this.recordNote("КЛИЕНТ НЕ ТИКАЛ " + (nowMillis - this.lastTickAtMillis) / IDLE_MILLIS_PER_SECOND + " с — это простой игры, а не работа модуля");
      }

      this.lastTickAtMillis = nowMillis;
      BlockPos target = getPhaseTarget(state);
      BlockPos soonestChest = findSoonestChest(state, nowMillis);
      String goalDescription = "";
      String processName = "";
      boolean calculating = false;

      try {
         IBaritone baritone = this.autoLooter.getTraceBaritone();
         if (baritone != null) {
            calculating = baritone.getPathingBehavior().getInProgress().isPresent();
            processName = baritone.getPathingControlManager()
               .mostRecentInControl()
               .map(process -> process.getClass().getSimpleName())
               .orElse("");
            Goal goal = baritone.getPathingBehavior().getGoal();
            if (goal instanceof IGoalRenderPos renderGoal) {
               BlockPos goalPosition = renderGoal.getGoalPos();
               goalDescription = goalPosition.getX()
                  + " "
                  + goalPosition.getY()
                  + " "
                  + goalPosition.getZ();
            } else if (goal != null) {
               goalDescription = goal.getClass().getSimpleName();
            }
         }
      } catch (Throwable pathingFailure) {
      }

      this.writeLine(
         this.ticksWriter,
         this.tickCount
            + ","
            + this.getElapsedMillis()
            + ","
            + state.phase.name()
            + ","
            + (state.phaseStartedAtMillis == 0L ? 0L : nowMillis - state.phaseStartedAtMillis)
            + ","
            + String.format(
               Locale.ROOT,
               POSITION_ROTATION_FORMAT,
               MinecraftAccess.mc.player.getX(),
               MinecraftAccess.mc.player.getY(),
               MinecraftAccess.mc.player.getZ(),
               MinecraftAccess.mc.player.getYRot(),
               MinecraftAccess.mc.player.getXRot()
            )
            + ","
            + (MinecraftAccess.mc.player.onGround() ? 1 : 0)
            + ","
            + (MinecraftAccess.mc.player.isSprinting() ? 1 : 0)
            + ","
            + (state.forcedSneaking ? 1 : 0)
            + ","
            + (int)MinecraftAccess.mc.player.getHealth()
            + ","
            + MinecraftAccess.mc.player.getFoodData().getFoodLevel()
            + ","
            + this.autoLooter.getEffectRemainingSeconds(MobEffects.MOVEMENT_SPEED)
            + ","
            + this.autoLooter.getEffectRemainingSeconds(MobEffects.INVISIBILITY)
            + ","
            + this.freeSlots
            + ","
            + this.goldenCarrotCount
            + ","
            + this.speedPotionCount
            + ","
            + this.invisibilityPotionCount
            + ","
            + sanitizeCsv(this.autoLooter.getTraceMainHandItemId())
            + ","
            + sanitizeCsv(this.windowTitle)
            + ","
            + (isMoving() ? 1 : 0)
            + ","
            + (this.autoLooter.getTracePathingActive() ? 1 : 0)
            + ","
            + (calculating ? 1 : 0)
            + ","
            + sanitizeCsv(goalDescription)
            + ","
            + sanitizeCsv(processName)
            + ","
            + (isCombatActive() ? 1 : 0)
            + ","
            + (BossHealthOverlay.isHub ? 1 : 0)
            + ","
            + this.autoLooter.getTraceCurrentAnarchy()
            + ","
            + state.chestInfos.size()
            + ","
            + (
               soonestChest == null
                  ? ""
                  : String.valueOf(state.chestInfos.get(soonestChest).readyAtMillis - nowMillis)
            )
            + ","
            + (
               target == null
                  ? ""
                  : target.getX() + " " + target.getY() + " " + target.getZ()
            )
            + ","
            + (
               target == null
                  ? ""
                  : String.format(Locale.ROOT, TARGET_DISTANCE_FORMAT, Math.sqrt(MinecraftAccess.mc.player.distanceToSqr(Vec3.atCenterOf(target))))
            )
            + ","
            + (state.aimingAtInteractionTarget ? 1 : 0)
            + ","
            + (state.brushingHeld ? 1 : 0)
            + ","
            + (state.saveRequested ? 1 : 0)
            + ","
            + state.lootedChestCount
            + ","
            + state.lootedPotCount
            + ","
            + state.brushedSandCount
            + ","
            + describeEnvironment()
            + ","
            + describeKeys()
            + ","
            + (MinecraftAccess.mc.player.horizontalCollision ? 1 : 0)
            + ","
            + describeWardens()
            + ","
            + sanitizeCsv(this.tickNotes)
      );
      sg.MovementTraceRecorder.setState(
         state.phase.name()
            + (
               target == null
                  ? ""
                  : " tgt=" + target.getX() + " " + target.getY() + " " + target.getZ()
            )
      );
   }

   AutoLooterTraceRecorder(AutoLooter autoLooter) {
      this.currentAnarchy = INITIAL_ANARCHY;
      this.tickNotes = "";
      this.lastTickAtMillis = 0L;
      this.recordedColumns = new HashSet<>();
      this.phaseDurationsMillis = new LinkedHashMap<>();
      this.phaseTickCounts = new LinkedHashMap<>();
      this.autoLooter = autoLooter;
   }

   void start() {
      if (!this.recording && MinecraftAccess.mc.player != null && MinecraftAccess.mc.level != null) {
         if (!ProfileRoleChecks.isAdmin()) {
            this.statusMessage = ADMIN_ONLY_STATUS;
         } else {
            String safeNick = this.autoLooter.getTraceAccountName().replaceAll(INVALID_DIRECTORY_CHARACTERS, DIRECTORY_CHARACTER_REPLACEMENT);
            String directoryName = new SimpleDateFormat(DIRECTORY_DATE_FORMAT, Locale.ROOT).format(new Date()) + "_" + safeNick;
            this.file = new File(MinecraftAccess.mc.gameDirectory, "britva/looter/" + directoryName);

            try {
               if (!this.file.exists() && !this.file.mkdirs()) {
                  this.statusMessage = "не удалось создать " + this.file;
                  return;
               }

               this.ticksWriter = this.openCsv(TICKS_FILENAME, TICKS_HEADER);
               this.phasesWriter = this.openCsv(PHASES_FILENAME, PHASES_HEADER);
               this.chestsWriter = this.openCsv(CHESTS_FILENAME, CHESTS_HEADER);
               this.windowsWriter = this.openCsv(WINDOWS_FILENAME, WINDOWS_HEADER);
               this.inventoryWriter = this.openCsv(INVENTORY_FILENAME, INVENTORY_HEADER);
               this.actionsWriter = this.openCsv(ACTIONS_FILENAME, ACTIONS_HEADER);
               this.chatWriter = this.openCsv(CHAT_FILENAME, CHAT_HEADER);
               this.anarchyWriter = this.openCsv(ANARCHY_FILENAME, ANARCHY_HEADER);
               this.notesWriter = this.openCsv(NOTES_FILENAME, NOTES_HEADER);
               this.blocksWriter = this.openCsv(BLOCKS_FILENAME, BLOCKS_HEADER);
               this.tickCount = 0;
               this.flushTickCounter = 0;
               this.startedAtMillis = monotonicMillis();
               this.chestSnapshots.clear();
               this.previousInventoryCounts = new TreeMap<>();
               this.previousInventorySignature = "";
               this.freeSlots = this.goldenCarrotCount = this.speedPotionCount = this.invisibilityPotionCount = 0;
               this.recordedPhase = null;
               this.phaseStartedAtMillis = this.startedAtMillis;
               this.phaseStartedAtTick = 0;
               this.windowId = -1;
               this.windowTitle = "";
               this.windowOpenedAtMillis = 0L;
               this.freeSlotsBeforeWindow = 0;
               this.currentAnarchy = RESET_ANARCHY;
               this.inHub = false;
               this.wasDead = false;
               this.tickNotes = "";
               this.recordedColumns.clear();
               this.recordedWorld = null;
               this.noteCount = 0;
               this.lootWindowCount = this.missedChestCount = this.deathCount = this.restockWindowCount = this.depositWindowCount = this.hubEntryCount = this.actionCount = 0;
               this.phaseDurationsMillis.clear();
               this.phaseTickCounts.clear();
               this.writeSessionMetadata();
               String nick = this.autoLooter.getTraceAccountName();
               String playerName = MinecraftAccess.mc.player.getGameProfile().getName();
               if (sg.MovementTraceRecorder.isRecording() || !nick.equals(playerName) && !SELF_PLAYER_ALIAS.equals(nick)) {
                  if (!sg.MovementTraceRecorder.isRecording()) {
                     this.statusMessage = "пишу в " + this.file.getName() + " (без .mtrace: на экране " + playerName + ")";
                  }
               } else {
                  this.movementTraceStarted = sg.MovementTraceRecorder.startRecording("looter_" + directoryName, MinecraftAccess.mc.player);
               }

               this.recording = true;
               this.statusMessage = "пишу в " + this.file.getName();
            } catch (IOException startFailure) {
               this.statusMessage = "запись недоступна: " + startFailure.getMessage();
               this.closeWriters();
            }
         }
      }
   }

   String getStatusMessage() {
      return this.statusMessage;
   }

   private static BlockPos findSoonestChest(AutoLooter.State state, long nowMillis) {
      BlockPos soonestChest = null;
      long earliestOpening = INITIAL_EARLIEST_OPENING;

      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : state.chestInfos.entrySet()) {
         AutoLooter.ChestInfo info = entry.getValue();
         if (info.readyAtMillis > 0L
            && nowMillis >= info.retryNotBeforeMillis
            && info.readyAtMillis < earliestOpening) {
            earliestOpening = info.readyAtMillis;
            soonestChest = entry.getKey();
         }
      }

      return soonestChest;
   }

   private static String describeColumn(int x, int z, int topY, int bottomY) {
      StringBuilder segments = new StringBuilder();
      char previousKind = '.';
      int segmentTop = topY;

      for (int y = topY; y >= bottomY - 1; y--) {
         char kind = y < bottomY
            ? '.'
            : classifyBlock(new BlockPos(x, y, z));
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

   void stop() {
      if (this.recording) {
         this.recording = false;

         try {
            Files.write(new File(this.file, SUMMARY_FILENAME).toPath(), this.buildSummary(), StandardCharsets.UTF_8);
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

   private static boolean isMoving() {
      try {
         return MovementDirectionUtils.isMoving();
      } catch (Throwable movementFailure) {
         return false;
      }
   }

   private void recordWorldTransitions(AutoLooter.State state) {
      int anarchy = this.autoLooter.getTraceCurrentAnarchy();
      if (anarchy != this.currentAnarchy) {
         this.writeLine(
            this.anarchyWriter,
            this.tickCount + "," + this.getElapsedMillis() + ",мир," + (this.currentAnarchy == UNKNOWN_ANARCHY ? "" : this.currentAnarchy) + "," + anarchy + "," + this.getPhaseName() + "," + sanitizeCsv(this.tickNotes)
         );
         this.currentAnarchy = anarchy;
      }

      boolean inHub = BossHealthOverlay.isHub;
      if (inHub != this.inHub) {
         if (inHub) {
            this.hubEntryCount++;
         }

         this.writeLine(
            this.anarchyWriter,
            this.tickCount
               + ","
               + this.getElapsedMillis()
               + ","
               + (inHub ? HUB_ENTER_LABEL : HUB_EXIT_LABEL)
               + ",,,"
               + this.getPhaseName()
               + ",повторов "
               + state.hubJoinRetryAttempts
               + " отказов "
               + state.joinThrottleFailures
         );
         this.inHub = inHub;
      }

      boolean dead = state.deathDetected || MinecraftAccess.mc.player.isDeadOrDying();
      if (dead != this.wasDead) {
         if (dead) {
            this.deathCount++;
         }

         this.writeLine(this.anarchyWriter, this.tickCount + "," + this.getElapsedMillis() + "," + (dead ? DEATH_LABEL : RESPAWN_LABEL) + ",,," + this.getPhaseName() + ",");
         this.wasDead = dead;
      }
   }

   private void recordChestChanges(AutoLooter.State state, long nowMillis) {
      for (Entry<BlockPos, AutoLooter.ChestInfo> entry : state.chestInfos.entrySet()) {
         BlockPos position = entry.getKey();
         AutoLooter.ChestInfo info = entry.getValue();
         AutoLooterTraceRecorder.ChestShot snapshot = this.chestSnapshots.get(position);
         if (snapshot == null) {
            snapshot = new AutoLooterTraceRecorder.ChestShot();
            snapshot.opensAtMillis = info.readyAtMillis;
            snapshot.missCount = info.lootMissCount;
            snapshot.blacklistedUntilMillis = info.retryNotBeforeMillis;
            this.chestSnapshots.put(position, snapshot);
            this.recordChestEvent(CHEST_FOUND_LABEL, position, info, nowMillis, "");
         } else {
            if (snapshot.opensAtMillis != info.readyAtMillis) {
               this.recordChestEvent(
                  CHEST_TIMER_LABEL,
                  position,
                  info,
                  nowMillis,
                  "было " + (snapshot.opensAtMillis <= 0L ? UNKNOWN_CHEST_TIMER : (snapshot.opensAtMillis - nowMillis) / TIMER_MILLIS_PER_SECOND + "с")
               );
               snapshot.opensAtMillis = info.readyAtMillis;
            }

            if (snapshot.missCount != info.lootMissCount) {
               this.missedChestCount++;
               this.recordChestEvent(CHEST_MISS_LABEL, position, info, nowMillis, "промахов " + info.lootMissCount);
               snapshot.missCount = info.lootMissCount;
            }

            if (snapshot.blacklistedUntilMillis != info.retryNotBeforeMillis) {
               if (info.retryNotBeforeMillis > nowMillis) {
                  this.recordChestEvent(
                     CHEST_BLACKLIST_LABEL,
                     position,
                     info,
                     nowMillis,
                     "на " + (info.retryNotBeforeMillis - nowMillis) / BLACKLIST_MILLIS_PER_SECOND + "с"
                  );
               }

               snapshot.blacklistedUntilMillis = info.retryNotBeforeMillis;
            }
         }
      }

      if (this.chestSnapshots.size() != state.chestInfos.size()) {
         this.chestSnapshots.keySet().removeIf(position -> {
            if (state.chestInfos.containsKey(position)) {
               return false;
            }

            this.recordChestEvent(CHEST_FORGOTTEN_LABEL, position, null, nowMillis, "");
            return true;
         });
      }
   }

   boolean isRecording() {
      return this.recording;
   }

   private List<String> buildSummary() {
      List<String> summary = new ArrayList<>();
      long durationMillis = Math.max(1L, monotonicMillis() - this.startedAtMillis);
      summary.add("Запись: " + (this.file == null ? "" : this.file.getName()));
      summary.add("Длительность: " + durationMillis / SUMMARY_MILLIS_PER_SECOND + " с, тиков " + this.tickCount);
      summary.add("Сундуков открыто: " + this.lootWindowCount + ", промахов " + this.missedChestCount);
      summary.add("Заправок у бочки: " + this.restockWindowCount + ", сдач в сундук: " + this.depositWindowCount);
      summary.add("Смертей: " + this.deathCount + ", выкидываний в хаб: " + this.hubEntryCount + ", команд: " + this.actionCount);
      if (this.recordedPhase != null) {
         this.phaseDurationsMillis.merge(this.recordedPhase, monotonicMillis() - this.phaseStartedAtMillis, Long::sum);
         this.phaseTickCounts.merge(this.recordedPhase, (long)(this.tickCount - this.phaseStartedAtTick), Long::sum);
      }

      StringBuilder phaseShare = new StringBuilder(PHASE_SHARE_LABEL);
      long totalPhaseTicks = Math.max(1L, this.phaseTickCounts.values().stream().mapToLong(Long::longValue).sum());
      this.phaseTickCounts
         .entrySet()
         .stream()
         .sorted((first, second) -> Long.compare(second.getValue(), first.getValue()))
         .forEach(
            entry -> phaseShare.append(' ')
               .append(entry.getKey().name())
               .append('=')
               .append(entry.getValue() * PERCENTAGE_SCALE / totalPhaseTicks)
               .append('%')
         );
      summary.add(phaseShare.toString());
      long idleSeconds = durationMillis / IDLE_TOTAL_MILLIS_PER_SECOND - this.tickCount / 20;
      if (idleSeconds > MIN_SUMMARY_IDLE_SECONDS) {
         summary.add(
            "Клиент не тикал "
               + idleSeconds
               + " с из "
               + durationMillis / IDLE_REPORT_MILLIS_PER_SECOND
               + " — столько игра стояла свёрнутой или спала; по часам доли фаз врут"
         );
      }

      return summary;
   }

   private static final class ChestShot {
      long opensAtMillis;
      int missCount;
      long blacklistedUntilMillis;
   }
}
