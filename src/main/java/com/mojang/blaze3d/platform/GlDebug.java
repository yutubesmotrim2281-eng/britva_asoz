package com.mojang.blaze3d.platform;

import com.google.common.collect.EvictingQueue;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Queue;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.opengl.ARBDebugOutput;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.opengl.GLDebugMessageARBCallback;
import org.lwjgl.opengl.GLDebugMessageCallback;
import org.lwjgl.opengl.KHRDebug;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class GlDebug {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int CIRCULAR_LOG_SIZE = 10;
   private static final Queue<GlDebug.LogEntry> MESSAGE_BUFFER = EvictingQueue.create(10);
   @Nullable
   private static volatile GlDebug.LogEntry lastEntry;
   private static final List<Integer> DEBUG_LEVELS = ImmutableList.of(37190, 37191, 37192, 33387);
   private static final List<Integer> DEBUG_LEVELS_ARB = ImmutableList.of(37190, 37191, 37192);
   private static boolean debugEnabled;

   public static boolean isDebugEnabled() {
      return debugEnabled;
   }

   public static String typeToString(int arg0_m233b185253985cf7) {
      switch (arg0_m233b185253985cf7) {
         case 33356:
            return "ERROR";
         case 33357:
            return "DEPRECATED BEHAVIOR";
         case 33358:
            return "UNDEFINED BEHAVIOR";
         case 33359:
            return "PORTABILITY";
         case 33360:
            return "PERFORMANCE";
         case 33361:
            return "OTHER";
         case 33384:
            return "MARKER";
         default:
            return printUnknownToken(arg0_m233b185253985cf7);
      }
   }

   public static String severityToString(int arg0_mb270f416c7c31c8a) {
      switch (arg0_mb270f416c7c31c8a) {
         case 33387:
            return "NOTIFICATION";
         case 37190:
            return "HIGH";
         case 37191:
            return "MEDIUM";
         case 37192:
            return "LOW";
         default:
            return printUnknownToken(arg0_mb270f416c7c31c8a);
      }
   }

   public static void enableDebugCallback(int arg0_mc07e0c7eb31f8b5b, boolean arg1_mc07e0c7eb31f8b5b) {
      if (arg0_mc07e0c7eb31f8b5b > 0) {
         GLCapabilities local2_1_mc07e0c7eb31f8b5b = GL.getCapabilities();
         if (local2_1_mc07e0c7eb31f8b5b.GL_KHR_debug) {
            debugEnabled = true;
            GL11.glEnable(37600);
            if (arg1_mc07e0c7eb31f8b5b) {
               GL11.glEnable(33346);
            }

            for (int local3_3_mc07e0c7eb31f8b5b = 0; local3_3_mc07e0c7eb31f8b5b < DEBUG_LEVELS.size(); local3_3_mc07e0c7eb31f8b5b++) {
               boolean local4_6_mc07e0c7eb31f8b5b = local3_3_mc07e0c7eb31f8b5b < arg0_mc07e0c7eb31f8b5b;
               KHRDebug.glDebugMessageControl(4352, 4352, DEBUG_LEVELS.get(local3_3_mc07e0c7eb31f8b5b), (int[])null, local4_6_mc07e0c7eb31f8b5b);
            }

            KHRDebug.glDebugMessageCallback(GLX.make(GLDebugMessageCallback.create(GlDebug::printDebugLog), DebugMemoryUntracker::untrack), 0L);
         } else if (local2_1_mc07e0c7eb31f8b5b.GL_ARB_debug_output) {
            debugEnabled = true;
            if (arg1_mc07e0c7eb31f8b5b) {
               GL11.glEnable(33346);
            }

            for (int local3_11_mc07e0c7eb31f8b5b = 0; local3_11_mc07e0c7eb31f8b5b < DEBUG_LEVELS_ARB.size(); local3_11_mc07e0c7eb31f8b5b++) {
               boolean local4_14_mc07e0c7eb31f8b5b = local3_11_mc07e0c7eb31f8b5b < arg0_mc07e0c7eb31f8b5b;
               ARBDebugOutput.glDebugMessageControlARB(4352, 4352, DEBUG_LEVELS_ARB.get(local3_11_mc07e0c7eb31f8b5b), (int[])null, local4_14_mc07e0c7eb31f8b5b);
            }

            ARBDebugOutput.glDebugMessageCallbackARB(GLX.make(GLDebugMessageARBCallback.create(GlDebug::printDebugLog), DebugMemoryUntracker::untrack), 0L);
         }
      }
   }

   private static String printUnknownToken(int arg0_m8ef4f48731cf3b0a) {
      return "Unknown (0x" + Integer.toHexString(arg0_m8ef4f48731cf3b0a).toUpperCase() + ")";
   }

   public static String sourceToString(int arg0_m39b276754ca0282c) {
      switch (arg0_m39b276754ca0282c) {
         case 33350:
            return "API";
         case 33351:
            return "WINDOW SYSTEM";
         case 33352:
            return "SHADER COMPILER";
         case 33353:
            return "THIRD PARTY";
         case 33354:
            return "APPLICATION";
         case 33355:
            return "OTHER";
         default:
            return printUnknownToken(arg0_m39b276754ca0282c);
      }
   }

   public static List<String> getLastOpenGlDebugMessages() {
      synchronized (MESSAGE_BUFFER) {
         List<String> local1_1_m87a6eaa7687ebf26 = Lists.newArrayListWithCapacity(MESSAGE_BUFFER.size());

         for (GlDebug.LogEntry local3_3_m87a6eaa7687ebf26 : MESSAGE_BUFFER) {
            local1_1_m87a6eaa7687ebf26.add(local3_3_m87a6eaa7687ebf26 + " x " + local3_3_m87a6eaa7687ebf26.count);
         }

         return local1_1_m87a6eaa7687ebf26;
      }
   }

   private static void printDebugLog(
      int arg0_m65e5b07d40f2d07f,
      int arg1_m65e5b07d40f2d07f,
      int arg2_m65e5b07d40f2d07f,
      int arg3_m65e5b07d40f2d07f,
      int arg4_m65e5b07d40f2d07f,
      long arg5_m65e5b07d40f2d07f,
      long arg6_m65e5b07d40f2d07f
   ) {
      String local9_1_m65e5b07d40f2d07f = GLDebugMessageCallback.getMessage(arg4_m65e5b07d40f2d07f, arg5_m65e5b07d40f2d07f);
      GlDebug.LogEntry local10_3_m65e5b07d40f2d07f;
      synchronized (MESSAGE_BUFFER) {
         local10_3_m65e5b07d40f2d07f = lastEntry;
         if (local10_3_m65e5b07d40f2d07f != null
            && local10_3_m65e5b07d40f2d07f.isSame(
               arg0_m65e5b07d40f2d07f, arg1_m65e5b07d40f2d07f, arg2_m65e5b07d40f2d07f, arg3_m65e5b07d40f2d07f, local9_1_m65e5b07d40f2d07f
            )) {
            local10_3_m65e5b07d40f2d07f.count++;
         } else {
            local10_3_m65e5b07d40f2d07f = new GlDebug.LogEntry(
               arg0_m65e5b07d40f2d07f, arg1_m65e5b07d40f2d07f, arg2_m65e5b07d40f2d07f, arg3_m65e5b07d40f2d07f, local9_1_m65e5b07d40f2d07f
            );
            MESSAGE_BUFFER.add(local10_3_m65e5b07d40f2d07f);
            lastEntry = local10_3_m65e5b07d40f2d07f;
         }
      }

      LOGGER.info("OpenGL debug message: {}", local10_3_m65e5b07d40f2d07f);
   }

   @OnlyIn(Dist.CLIENT)
   static class LogEntry {
      private final int id;
      private final int source;
      private final int type;
      private final int severity;
      private final String message;
      int count = 1;

      boolean isSame(
         int arg0_ma35caa95c9032eb7, int arg1_ma35caa95c9032eb7, int arg2_ma35caa95c9032eb7, int arg3_ma35caa95c9032eb7, String arg4_ma35caa95c9032eb7
      ) {
         return arg1_ma35caa95c9032eb7 == this.type
            && arg0_ma35caa95c9032eb7 == this.source
            && arg2_ma35caa95c9032eb7 == this.id
            && arg3_ma35caa95c9032eb7 == this.severity
            && arg4_ma35caa95c9032eb7.equals(this.message);
      }

      @Override
      public String toString() {
         return "id="
            + this.id
            + ", source="
            + GlDebug.sourceToString(this.source)
            + ", type="
            + GlDebug.typeToString(this.type)
            + ", severity="
            + GlDebug.severityToString(this.severity)
            + ", message='"
            + this.message
            + "'";
      }

      LogEntry(int arg0_m07a904e7af370f20, int arg1_m07a904e7af370f20, int arg2_m07a904e7af370f20, int arg3_m07a904e7af370f20, String arg4_m07a904e7af370f20) {
         this.id = arg2_m07a904e7af370f20;
         this.source = arg0_m07a904e7af370f20;
         this.type = arg1_m07a904e7af370f20;
         this.severity = arg3_m07a904e7af370f20;
         this.message = arg4_m07a904e7af370f20;
      }
   }
}
