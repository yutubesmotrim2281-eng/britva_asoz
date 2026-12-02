package net.minecraft.resources;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import java.lang.reflect.Type;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.GsonHelper;
import net.minecraft.ResourceLocationException;

public final class ResourceLocation implements Comparable<ResourceLocation> {
   public static final Codec<ResourceLocation> CODEC = Codec.STRING.<ResourceLocation>comapFlatMap(ResourceLocation::read, ResourceLocation::toString).stable();
   public static final StreamCodec<ByteBuf, ResourceLocation> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(ResourceLocation::parse, ResourceLocation::toString);
   public static final SimpleCommandExceptionType ERROR_INVALID = new SimpleCommandExceptionType(Component.translatable("argument.id.invalid"));
   public static final char NAMESPACE_SEPARATOR = ':';
   public static final String DEFAULT_NAMESPACE = "minecraft";
   public static final String REALMS_NAMESPACE = "realms";
   private final String namespace;
   private final String path;

   public static boolean isValidPath(String arg0_m8367e9f651cdf2f6) {
      for (int local1_1_m8367e9f651cdf2f6 = 0; local1_1_m8367e9f651cdf2f6 < arg0_m8367e9f651cdf2f6.length(); local1_1_m8367e9f651cdf2f6++) {
         if (!validPathChar(arg0_m8367e9f651cdf2f6.charAt(local1_1_m8367e9f651cdf2f6))) {
            return false;
         }
      }

      return true;
   }

   public static DataResult<ResourceLocation> read(String arg0_m886ac15f73f50d67) {
      try {
         return DataResult.success(parse(arg0_m886ac15f73f50d67));
      } catch (net.minecraft.ResourceLocationException local1_3_m886ac15f73f50d67) {
         return DataResult.error(() -> "Not a valid resource location: " + arg0_m886ac15f73f50d67 + " " + local1_3_m886ac15f73f50d67.getMessage());
      }
   }

   public static ResourceLocation parse(String arg0_m713ec4e378c67804) {
      return bySeparator(arg0_m713ec4e378c67804, ':');
   }

   @Override
   public int hashCode() {
      return 31 * this.namespace.hashCode() + this.path.hashCode();
   }

   private static boolean validNamespaceChar(char arg0_md0952bbed9443b76) {
      return arg0_md0952bbed9443b76 == '_'
         || arg0_md0952bbed9443b76 == '-'
         || arg0_md0952bbed9443b76 >= 'a' && arg0_md0952bbed9443b76 <= 'z'
         || arg0_md0952bbed9443b76 >= '0' && arg0_md0952bbed9443b76 <= '9'
         || arg0_md0952bbed9443b76 == '.';
   }

   @Override
   public boolean equals(Object arg0_mf54d53512ba9f050) {
      if (this == arg0_mf54d53512ba9f050) {
         return true;
      } else {
         return arg0_mf54d53512ba9f050 instanceof ResourceLocation local2_2_mf54d53512ba9f050
            ? this.namespace.equals(local2_2_mf54d53512ba9f050.namespace) && this.path.equals(local2_2_mf54d53512ba9f050.path)
            : false;
      }
   }

   private static String assertValidPath(String arg0_me412d84b7d254d13, String arg1_me412d84b7d254d13) {
      if (!isValidPath(arg1_me412d84b7d254d13)) {
         throw new net.minecraft.ResourceLocationException("Non [a-z0-9/._-] character in path of location: " + arg0_me412d84b7d254d13 + ":" + arg1_me412d84b7d254d13);
      } else {
         return arg1_me412d84b7d254d13;
      }
   }

   public ResourceLocation withPrefix(String arg0_mdaa3ba452d7dbffd) {
      return this.withPath(arg0_mdaa3ba452d7dbffd + this.path);
   }

   public static boolean isAllowedInResourceLocation(char arg0_m3a0f250f3a5a0e4f) {
      return arg0_m3a0f250f3a5a0e4f >= '0' && arg0_m3a0f250f3a5a0e4f <= '9'
         || arg0_m3a0f250f3a5a0e4f >= 'a' && arg0_m3a0f250f3a5a0e4f <= 'z'
         || arg0_m3a0f250f3a5a0e4f == '_'
         || arg0_m3a0f250f3a5a0e4f == ':'
         || arg0_m3a0f250f3a5a0e4f == '/'
         || arg0_m3a0f250f3a5a0e4f == '.'
         || arg0_m3a0f250f3a5a0e4f == '-';
   }

   public String toLanguageKey() {
      return this.namespace + "." + this.path;
   }

   public ResourceLocation withPath(UnaryOperator<String> arg0_m52979dae39bb5206) {
      return this.withPath(arg0_m52979dae39bb5206.apply(this.path));
   }

   public static ResourceLocation fromNamespaceAndPath(String arg0_m355c1e0cb6c307f8, String arg1_m355c1e0cb6c307f8) {
      return createUntrusted(arg0_m355c1e0cb6c307f8, arg1_m355c1e0cb6c307f8);
   }

   @Nullable
   public static ResourceLocation tryParse(String arg0_m52e6e5b5ccf38561) {
      return tryBySeparator(arg0_m52e6e5b5ccf38561, ':');
   }

   public ResourceLocation withPath(String arg0_mc1c6cbb8003c4d87) {
      return new ResourceLocation(this.namespace, assertValidPath(this.namespace, arg0_mc1c6cbb8003c4d87));
   }

   private static String assertValidNamespace(String arg0_m919d91c767edde39, String arg1_m919d91c767edde39) {
      if (!isValidNamespace(arg0_m919d91c767edde39)) {
         throw new net.minecraft.ResourceLocationException("Non [a-z0-9_.-] character in namespace of location: " + arg0_m919d91c767edde39 + ":" + arg1_m919d91c767edde39);
      } else {
         return arg0_m919d91c767edde39;
      }
   }

   public static boolean validPathChar(char arg0_m96ce8a5e622025bc) {
      return arg0_m96ce8a5e622025bc == '_'
         || arg0_m96ce8a5e622025bc == '-'
         || arg0_m96ce8a5e622025bc >= 'a' && arg0_m96ce8a5e622025bc <= 'z'
         || arg0_m96ce8a5e622025bc >= '0' && arg0_m96ce8a5e622025bc <= '9'
         || arg0_m96ce8a5e622025bc == '/'
         || arg0_m96ce8a5e622025bc == '.';
   }

   @Nullable
   public static ResourceLocation tryBuild(String arg0_m459e55b6783e8983, String arg1_m459e55b6783e8983) {
      return isValidNamespace(arg0_m459e55b6783e8983) && isValidPath(arg1_m459e55b6783e8983)
         ? new ResourceLocation(arg0_m459e55b6783e8983, arg1_m459e55b6783e8983)
         : null;
   }

   public ResourceLocation withSuffix(String arg0_m765010ca19ff563b) {
      return this.withPath(this.path + arg0_m765010ca19ff563b);
   }

   public static ResourceLocation readNonEmpty(StringReader arg0_ma88b64197e76bcd4) throws CommandSyntaxException {
      int local1_1_ma88b64197e76bcd4 = arg0_ma88b64197e76bcd4.getCursor();
      String local2_2_ma88b64197e76bcd4 = readGreedy(arg0_ma88b64197e76bcd4);
      if (local2_2_ma88b64197e76bcd4.isEmpty()) {
         throw ERROR_INVALID.createWithContext(arg0_ma88b64197e76bcd4);
      }

      try {
         return parse(local2_2_ma88b64197e76bcd4);
      } catch (net.minecraft.ResourceLocationException local3_6_ma88b64197e76bcd4) {
         arg0_ma88b64197e76bcd4.setCursor(local1_1_ma88b64197e76bcd4);
         throw ERROR_INVALID.createWithContext(arg0_ma88b64197e76bcd4);
      }
   }

   private ResourceLocation(String arg0_m805024267c2e0fbf, String arg1_m805024267c2e0fbf) {
      assert isValidNamespace(arg0_m805024267c2e0fbf);
      assert isValidPath(arg1_m805024267c2e0fbf);
      this.namespace = arg0_m805024267c2e0fbf;
      this.path = arg1_m805024267c2e0fbf;
   }

   public String toShortLanguageKey() {
      return this.namespace.equals("minecraft") ? this.path : this.toLanguageKey();
   }

   public String toDebugFileName() {
      return this.toString().replace('/', '_').replace(':', '_');
   }

   public String toLanguageKey(String arg0_mef507a0129f316fe, String arg1_mef507a0129f316fe) {
      return arg0_mef507a0129f316fe + "." + this.toLanguageKey() + "." + arg1_mef507a0129f316fe;
   }

   public String getNamespace() {
      return this.namespace;
   }

   public String toLanguageKey(String arg0_mb2d5dc8484d27e25) {
      return arg0_mb2d5dc8484d27e25 + "." + this.toLanguageKey();
   }

   public static boolean isValidNamespace(String arg0_m8991b15eaa499bda) {
      for (int local1_1_m8991b15eaa499bda = 0; local1_1_m8991b15eaa499bda < arg0_m8991b15eaa499bda.length(); local1_1_m8991b15eaa499bda++) {
         if (!validNamespaceChar(arg0_m8991b15eaa499bda.charAt(local1_1_m8991b15eaa499bda))) {
            return false;
         }
      }

      return true;
   }

   public static ResourceLocation bySeparator(String arg0_m471146492100acfe, char arg1_m471146492100acfe) {
      int local2_1_m471146492100acfe = arg0_m471146492100acfe.indexOf(arg1_m471146492100acfe);
      if (local2_1_m471146492100acfe >= 0) {
         String local3_2_m471146492100acfe = arg0_m471146492100acfe.substring(local2_1_m471146492100acfe + 1);
         if (local2_1_m471146492100acfe != 0) {
            String local4_3_m471146492100acfe = arg0_m471146492100acfe.substring(0, local2_1_m471146492100acfe);
            return createUntrusted(local4_3_m471146492100acfe, local3_2_m471146492100acfe);
         } else {
            return withDefaultNamespace(local3_2_m471146492100acfe);
         }
      } else {
         return withDefaultNamespace(arg0_m471146492100acfe);
      }
   }

   private static String readGreedy(StringReader arg0_m4860c547c12db451) {
      int local1_1_m4860c547c12db451 = arg0_m4860c547c12db451.getCursor();

      while (arg0_m4860c547c12db451.canRead() && isAllowedInResourceLocation(arg0_m4860c547c12db451.peek())) {
         arg0_m4860c547c12db451.skip();
      }

      return arg0_m4860c547c12db451.getString().substring(local1_1_m4860c547c12db451, arg0_m4860c547c12db451.getCursor());
   }

   public static ResourceLocation read(StringReader arg0_m03d3cb0eec00a270) throws CommandSyntaxException {
      int local1_1_m03d3cb0eec00a270 = arg0_m03d3cb0eec00a270.getCursor();
      String local2_2_m03d3cb0eec00a270 = readGreedy(arg0_m03d3cb0eec00a270);

      try {
         return parse(local2_2_m03d3cb0eec00a270);
      } catch (net.minecraft.ResourceLocationException local3_5_m03d3cb0eec00a270) {
         arg0_m03d3cb0eec00a270.setCursor(local1_1_m03d3cb0eec00a270);
         throw ERROR_INVALID.createWithContext(arg0_m03d3cb0eec00a270);
      }
   }

   public String getPath() {
      return this.path;
   }

   public int compareTo(ResourceLocation arg0_md427531243de144e) {
      int local2_1_md427531243de144e = this.path.compareTo(arg0_md427531243de144e.path);
      if (local2_1_md427531243de144e == 0) {
         local2_1_md427531243de144e = this.namespace.compareTo(arg0_md427531243de144e.namespace);
      }

      return local2_1_md427531243de144e;
   }

   private static ResourceLocation createUntrusted(String arg0_mf4101cacc83c818e, String arg1_mf4101cacc83c818e) {
      return new ResourceLocation(
         assertValidNamespace(arg0_mf4101cacc83c818e, arg1_mf4101cacc83c818e), assertValidPath(arg0_mf4101cacc83c818e, arg1_mf4101cacc83c818e)
      );
   }

   @Nullable
   public static ResourceLocation tryBySeparator(String arg0_m8a59136ede7b9a6d, char arg1_m8a59136ede7b9a6d) {
      int local2_1_m8a59136ede7b9a6d = arg0_m8a59136ede7b9a6d.indexOf(arg1_m8a59136ede7b9a6d);
      if (local2_1_m8a59136ede7b9a6d >= 0) {
         String local3_2_m8a59136ede7b9a6d = arg0_m8a59136ede7b9a6d.substring(local2_1_m8a59136ede7b9a6d + 1);
         if (!isValidPath(local3_2_m8a59136ede7b9a6d)) {
            return null;
         } else if (local2_1_m8a59136ede7b9a6d != 0) {
            String local4_4_m8a59136ede7b9a6d = arg0_m8a59136ede7b9a6d.substring(0, local2_1_m8a59136ede7b9a6d);
            return isValidNamespace(local4_4_m8a59136ede7b9a6d) ? new ResourceLocation(local4_4_m8a59136ede7b9a6d, local3_2_m8a59136ede7b9a6d) : null;
         } else {
            return new ResourceLocation("minecraft", local3_2_m8a59136ede7b9a6d);
         }
      } else {
         return isValidPath(arg0_m8a59136ede7b9a6d) ? new ResourceLocation("minecraft", arg0_m8a59136ede7b9a6d) : null;
      }
   }

   @Override
   public String toString() {
      return this.namespace + ":" + this.path;
   }

   public static ResourceLocation withDefaultNamespace(String arg0_m34f2e647c1237a8d) {
      return new ResourceLocation("minecraft", assertValidPath("minecraft", arg0_m34f2e647c1237a8d));
   }

   public static class Serializer implements JsonSerializer<ResourceLocation>, JsonDeserializer<ResourceLocation> {
      public JsonElement serialize(ResourceLocation var1, Type var2, JsonSerializationContext var3) {
         return new JsonPrimitive(var1.toString());
      }

      public ResourceLocation deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
         return ResourceLocation.parse(GsonHelper.convertToString(var1, "location"));
      }
   }
}
