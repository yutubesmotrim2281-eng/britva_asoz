package sg;

import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.profile.ProfileRoleChecks;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;

public final class ClientTraceLog {
   private static final DateTimeFormatter ENTRY_TIME_FORMAT = DateTimeFormatter.ofPattern(sg.ClientTraceLog.ENTRY_TIME_PATTERN);
   private static final DateTimeFormatter START_TIME_FORMAT = DateTimeFormatter.ofPattern(sg.ClientTraceLog.START_TIME_PATTERN);
   private static boolean enabled = true;
   private static final AtomicInteger dispatchedPackets = new AtomicInteger();
   private static volatile String lastDispatchedPacket = sg.ClientTraceLog.INITIAL_PACKET_LABEL;
   private static volatile String lastDispatchListener = sg.ClientTraceLog.INITIAL_LISTENER_LABEL;
   private static final AtomicInteger primaryRawPackets = new AtomicInteger();
   private static final AtomicInteger backgroundRawPackets = new AtomicInteger();
   private static final AtomicInteger cancelledPackets = new AtomicInteger();
   private static volatile String lastCancelledPacket = sg.ClientTraceLog.INITIAL_CANCELLED_LABEL;
   private static final sg.ClientTraceLog.Sink traceSink = new sg.ClientTraceLog.Sink(sg.ClientTraceLog.TRACE_SINK_FILENAME);
   private static final sg.ClientTraceLog.Sink looterSink = new sg.ClientTraceLog.Sink(sg.ClientTraceLog.LOOTER_SINK_FILENAME);
   private static final String TRACE_FILENAME = "bot_trace.log";
   private static final String NO_SCREEN_LABEL = "нет";
   private static final String BACKGROUND_CONTEXT_LABEL = "фон";
   private static final String PRIMARY_CONTEXT_LABEL = "экран";
   private static final String NO_ACTIVE_SESSION_LABEL = "-";
   private static final String SESSIONS_PREFIX = "сессии[";
   private static final String CONNECTED_LABEL = ":соед=";
   private static final String LISTENER_LABEL = ",фаза=";
   private static final String NO_LISTENER_LABEL = "-";
   private static final String WORLD_LABEL = ",мир=";
   private static final String PLAYER_LABEL = ",игрок=";
   private static final String ACTIVE_SESSION_LABEL = ",АКТИВНАЯ";
   private static final String SESSION_SEPARATOR = " | ";
   private static final String LOOTER_FILENAME = "looter.log";
   private static final String ENTRY_TIME_PATTERN = "dd.MM HH:mm:ss.SSS";
   private static final String START_TIME_PATTERN = "dd.MM.yyyy HH:mm:ss";
   private static final String INITIAL_PACKET_LABEL = "-";
   private static final String INITIAL_LISTENER_LABEL = "-";
   private static final String INITIAL_CANCELLED_LABEL = "-";
   private static final String TRACE_SINK_FILENAME = "bot_trace.log";
   private static final String LOOTER_SINK_FILENAME = "looter.log";

   public static boolean toggleEnabled() {
      enabled = !enabled;
      return enabled;
   }

   public static void recordCancelled(Packet<?> packet) {
      if (enabled) {
         cancelledPackets.incrementAndGet();
         lastCancelledPacket = packet.getClass().getSimpleName();
      }
   }

   public static void log(String tag, String message) {
      if (enabled) {
         enqueueTrace("[" + tag + "] " + message + "  " + describeContext());
      }
   }

   public static void logLooter(String message) {
      if (enabled && ProfileRoleChecks.isAdmin()) {
         looterSink.enqueue(message + "  " + describeContext());
      }
   }

   public static void recordReceived(boolean primaryConnection, Packet<?> packet) {
      if (enabled) {
         (primaryConnection ? primaryRawPackets : backgroundRawPackets).incrementAndGet();
      }
   }

   private ClientTraceLog() {
   }

   public static boolean isEnabled() {
      return enabled;
   }

   private static String describeContext() {
      Minecraft minecraft = Minecraft.getInstance();
      BotSessionManager sessions = BotSessionManager.getInstance();
      return "{мир="
         + (minecraft.level != null)
         + " игрок="
         + (minecraft.player != null)
         + (
            minecraft.player == null
               ? ""
               : " хп="
                  + (int)minecraft.player.getHealth()
                  + "+"
                  + (int)minecraft.player.getAbsorptionAmount()
                  + " еда="
                  + minecraft.player.getFoodData().getFoodLevel()
         )
         + " gameMode="
         + (minecraft.gameMode != null)
         + " экран="
         + (minecraft.screen == null ? NO_SCREEN_LABEL : minecraft.screen.getClass().getSimpleName())
         + " контекст="
         + (sessions.isContextSwapped() ? BACKGROUND_CONTEXT_LABEL : PRIMARY_CONTEXT_LABEL)
         + " активный="
         + (sessions.getControlledSession() == null ? NO_ACTIVE_SESSION_LABEL : sessions.getControlledSession().getNickname())
         + " поток="
         + Thread.currentThread().getName()
         + "}";
   }

   public static File getLooterFile() {
      return new File(MinecraftAccess.clientDirectory, LOOTER_FILENAME);
   }

   public static File getTraceFile() {
      return new File(MinecraftAccess.clientDirectory, TRACE_FILENAME);
   }

   private static String describeSessions() {
      StringBuilder result = new StringBuilder(SESSIONS_PREFIX);

      for (BotSession session : BotSessionManager.getInstance().getSessions()) {
         Connection connection = session.getConnection();
         PacketListener listener = connection == null ? null : connection.getPacketListener();
         result.append(session.getNickname())
            .append(CONNECTED_LABEL)
            .append(connection != null && connection.isConnected())
            .append(LISTENER_LABEL)
            .append(listener == null ? NO_LISTENER_LABEL : listener.getClass().getSimpleName())
            .append(WORLD_LABEL)
            .append(session.getLevel() != null)
            .append(PLAYER_LABEL)
            .append(session.getPlayer() != null)
            .append(session == BotSessionManager.getInstance().getControlledSession() ? ACTIVE_SESSION_LABEL : "")
            .append(SESSION_SEPARATOR);
      }

      return result.append(']').toString();
   }

   public static void recordDispatched(PacketListener listener, Packet<?> packet) {
      if (enabled) {
         dispatchedPackets.incrementAndGet();
         lastDispatchedPacket = packet.getClass().getSimpleName();
         lastDispatchListener = listener.getClass().getSimpleName();
      }
   }

   public static void setEnabled(boolean newEnabled) {
      enabled = newEnabled;
   }

   public static void logTickSummary(String message) {
      if (enabled) {
         int dispatched = dispatchedPackets.getAndSet(0);
         int primaryReceived = primaryRawPackets.getAndSet(0);
         int backgroundReceived = backgroundRawPackets.getAndSet(0);
         int cancelled = cancelledPackets.getAndSet(0);
         enqueueTrace(
            "[tick] "
               + message
               + "  сырых(экран)="
               + primaryReceived
               + " сырых(фон)="
               + backgroundReceived
               + " отменено="
               + cancelled
               + "("
               + lastCancelledPacket
               + ") дошло="
               + dispatched
               + " последний="
               + lastDispatchedPacket
               + "@"
               + lastDispatchListener
               + "  "
               + describeContext()
               + "  "
               + describeSessions()
         );
      }
   }

   private static void enqueueTrace(String message) {
      traceSink.enqueue(message);
   }

   private static final class Sink {
      private final String filename;
      private final BlockingQueue<String> queue = new LinkedBlockingQueue<>(20000);
      private volatile boolean started;
      private static final long вТ = 67108864L;
      private static final int BUFFER_SIZE = 65536;
      private static final long FIRST_LINE_LENGTH_OVERHEAD = 2L;
      private static final long BATCH_LINE_LENGTH_OVERHEAD = 2L;
      private static final String WRITE_ERROR = "поток трассы в ошибке";
      private static final long ROTATE_LENGTH_THRESHOLD = 67108864L;
      private static final String LOG_SUFFIX = ".log";
      private static final String PREVIOUS_LOG_SUFFIX = ".prev.log";
      private static final long RETRY_DELAY_MS = 5000L;

      private void writeUntilRotation(File file, File previousFile) throws Exception {
         long approximateLength = file.exists() ? file.length() : 0L;

         try (PrintWriter writer = new PrintWriter(
               new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file, true), StandardCharsets.UTF_8), BUFFER_SIZE)
            )) {
            writer.println();
            writer.println("=== старт трассировки " + LocalDateTime.now().format(sg.ClientTraceLog.START_TIME_FORMAT) + " ===");
            writer.flush();

            do {
               String entry = this.queue.take();
               writer.println(entry);
               approximateLength += entry.length() + FIRST_LINE_LENGTH_OVERHEAD;

               String batchEntry;
               while ((batchEntry = this.queue.poll()) != null) {
                  writer.println(batchEntry);
                  approximateLength += batchEntry.length() + BATCH_LINE_LENGTH_OVERHEAD;
               }

               writer.flush();
               if (writer.checkError()) {
                  throw new IOException(WRITE_ERROR);
               }
            } while (approximateLength < ROTATE_LENGTH_THRESHOLD);
         }

         try {
            Files.move(file.toPath(), previousFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
         } catch (Exception rotationFailure) {
            file.delete();
         }
      }

      Sink(String filename) {
         this.filename = filename;
      }

      private synchronized void startIfNeeded() {
         if (!this.started) {
            this.started = true;
            Thread writerThread = new Thread(() -> {
               try {
                  File file = new File(MinecraftAccess.clientDirectory, this.filename);
                  if (!file.getParentFile().exists() && !file.getParentFile().mkdirs()) {
                     return;
                  }

                  File previousFile = new File(file.getParentFile(), this.filename.replace(LOG_SUFFIX, PREVIOUS_LOG_SUFFIX));
                  if (file.exists()) {
                     try {
                        Files.move(file.toPath(), previousFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                     } catch (Exception initialRotationFailure) {
                     }
                  }

                  while (true) {
                     try {
                        this.writeUntilRotation(file, previousFile);
                     } catch (InterruptedException writeInterrupted) {
                        Thread.currentThread().interrupt();
                        return;
                     } catch (Throwable writeFailure) {
                        Thread.sleep(RETRY_DELAY_MS);
                     }
                  }
               } catch (InterruptedException workerInterrupted) {
                  Thread.currentThread().interrupt();
               } catch (Exception workerSetupFailure) {
               }
            }, "britva-trace-" + this.filename);
            writerThread.setDaemon(true);
            writerThread.setPriority(1);
            writerThread.start();
         }
      }

      void enqueue(String message) {
         this.queue.offer(LocalDateTime.now().format(sg.ClientTraceLog.ENTRY_TIME_FORMAT) + "  " + message);
         this.startIfNeeded();
      }
   }
}
