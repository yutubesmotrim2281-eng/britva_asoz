package net.minecraft.commands.synchronization;

import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import org.slf4j.Logger;

public class ArgumentUtils {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final byte NUMBER_FLAG_MIN = 1;
   private static final byte NUMBER_FLAG_MAX = 2;

   private static <T> void findUsedArgumentTypes(
      CommandNode<T> arg0_m7068e14d817b4d5e, Set<ArgumentType<?>> arg1_m7068e14d817b4d5e, Set<CommandNode<T>> arg2_m7068e14d817b4d5e
   ) {
      if (arg2_m7068e14d817b4d5e.add(arg0_m7068e14d817b4d5e)) {
         if (arg0_m7068e14d817b4d5e instanceof ArgumentCommandNode<?, ?> local3_1_m7068e14d817b4d5e) {
            arg1_m7068e14d817b4d5e.add(local3_1_m7068e14d817b4d5e.getType());
         }

         arg0_m7068e14d817b4d5e.getChildren()
            .forEach(arg2_m4491c5985cca0c72 -> findUsedArgumentTypes((CommandNode<T>)arg2_m4491c5985cca0c72, arg1_m7068e14d817b4d5e, arg2_m7068e14d817b4d5e));
         CommandNode<T> local3_3_m7068e14d817b4d5e = arg0_m7068e14d817b4d5e.getRedirect();
         if (local3_3_m7068e14d817b4d5e != null) {
            findUsedArgumentTypes(local3_3_m7068e14d817b4d5e, arg1_m7068e14d817b4d5e, arg2_m7068e14d817b4d5e);
         }
      }
   }

   public static int createNumberFlags(boolean arg0_m55766224245293b2, boolean arg1_m55766224245293b2) {
      int local2_1_m55766224245293b2 = 0;
      if (arg0_m55766224245293b2) {
         local2_1_m55766224245293b2 |= 1;
      }

      if (arg1_m55766224245293b2) {
         local2_1_m55766224245293b2 |= 2;
      }

      return local2_1_m55766224245293b2;
   }

   public static boolean numberHasMin(byte arg0_m22d193cb29467d84) {
      return (arg0_m22d193cb29467d84 & 1) != 0;
   }

   public static <T> Set<ArgumentType<?>> findUsedArgumentTypes(CommandNode<T> arg0_mc05bcac16f14f85b) {
      Set<CommandNode<T>> local1_1_mc05bcac16f14f85b = Sets.newIdentityHashSet();
      Set<ArgumentType<?>> local2_2_mc05bcac16f14f85b = Sets.newHashSet();
      findUsedArgumentTypes(arg0_mc05bcac16f14f85b, local2_2_mc05bcac16f14f85b, local1_1_mc05bcac16f14f85b);
      return local2_2_mc05bcac16f14f85b;
   }

   public static <S> JsonObject serializeNodeToJson(CommandDispatcher<S> arg0_m71cd47905131b6e2, CommandNode<S> arg1_m71cd47905131b6e2) {
      JsonObject local2_1_m71cd47905131b6e2 = new JsonObject();
      if (arg1_m71cd47905131b6e2 instanceof RootCommandNode) {
         local2_1_m71cd47905131b6e2.addProperty("type", "root");
      } else if (arg1_m71cd47905131b6e2 instanceof LiteralCommandNode) {
         local2_1_m71cd47905131b6e2.addProperty("type", "literal");
      } else if (arg1_m71cd47905131b6e2 instanceof ArgumentCommandNode<?, ?> local3_4_m71cd47905131b6e2) {
         serializeArgumentToJson(local2_1_m71cd47905131b6e2, local3_4_m71cd47905131b6e2.getType());
      } else {
         LOGGER.error("Could not serialize node {} ({})!", arg1_m71cd47905131b6e2, arg1_m71cd47905131b6e2.getClass());
         local2_1_m71cd47905131b6e2.addProperty("type", "unknown");
      }

      JsonObject local3_7_m71cd47905131b6e2 = new JsonObject();

      for (CommandNode<S> local5_9_m71cd47905131b6e2 : arg1_m71cd47905131b6e2.getChildren()) {
         local3_7_m71cd47905131b6e2.add(local5_9_m71cd47905131b6e2.getName(), serializeNodeToJson(arg0_m71cd47905131b6e2, local5_9_m71cd47905131b6e2));
      }

      if (local3_7_m71cd47905131b6e2.size() > 0) {
         local2_1_m71cd47905131b6e2.add("children", local3_7_m71cd47905131b6e2);
      }

      if (arg1_m71cd47905131b6e2.getCommand() != null) {
         local2_1_m71cd47905131b6e2.addProperty("executable", true);
      }

      if (arg1_m71cd47905131b6e2.getRedirect() != null) {
         Collection<String> local4_14_m71cd47905131b6e2 = arg0_m71cd47905131b6e2.getPath(arg1_m71cd47905131b6e2.getRedirect());
         if (!local4_14_m71cd47905131b6e2.isEmpty()) {
            JsonArray local5_15_m71cd47905131b6e2 = new JsonArray();

            for (String local7_17_m71cd47905131b6e2 : local4_14_m71cd47905131b6e2) {
               local5_15_m71cd47905131b6e2.add(local7_17_m71cd47905131b6e2);
            }

            local2_1_m71cd47905131b6e2.add("redirect", local5_15_m71cd47905131b6e2);
         }
      }

      return local2_1_m71cd47905131b6e2;
   }

   private static <A extends ArgumentType<?>> void serializeCap(JsonObject arg0_mfa3f319fd00ecd15, ArgumentTypeInfo.Template<A> arg1_mfa3f319fd00ecd15) {
      serializeCap(arg0_mfa3f319fd00ecd15, arg1_mfa3f319fd00ecd15.type(), arg1_mfa3f319fd00ecd15);
   }

   public static boolean numberHasMax(byte arg0_m5e33b0666b981e94) {
      return (arg0_m5e33b0666b981e94 & 2) != 0;
   }

   private static <T extends ArgumentType<?>> void serializeArgumentToJson(JsonObject arg0_mca4c1a82bfff3c46, T arg1_mca4c1a82bfff3c46) {
      ArgumentTypeInfo.Template<T> local2_1_mca4c1a82bfff3c46 = ArgumentTypeInfos.unpack(arg1_mca4c1a82bfff3c46);
      arg0_mca4c1a82bfff3c46.addProperty("type", "argument");
      arg0_mca4c1a82bfff3c46.addProperty("parser", BuiltInRegistries.COMMAND_ARGUMENT_TYPE.getKey(local2_1_mca4c1a82bfff3c46.type()).toString());
      JsonObject local3_2_mca4c1a82bfff3c46 = new JsonObject();
      serializeCap(local3_2_mca4c1a82bfff3c46, local2_1_mca4c1a82bfff3c46);
      if (local3_2_mca4c1a82bfff3c46.size() > 0) {
         arg0_mca4c1a82bfff3c46.add("properties", local3_2_mca4c1a82bfff3c46);
      }
   }

   private static <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void serializeCap(
      JsonObject arg0_m2bade770a6940722, ArgumentTypeInfo<A, T> arg1_m2bade770a6940722, ArgumentTypeInfo.Template<A> arg2_m2bade770a6940722
   ) {
      arg1_m2bade770a6940722.serializeToJson((T)arg2_m2bade770a6940722, arg0_m2bade770a6940722);
   }
}
