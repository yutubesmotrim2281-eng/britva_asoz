package baritone.api.utils;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public final class TypeUtils {
   private TypeUtils() {
   }

   public static Class<?> resolveBaseClass(Type arg0_m8d0ecfada660406f) {
      return arg0_m8d0ecfada660406f instanceof Class
         ? (Class)arg0_m8d0ecfada660406f
         : (arg0_m8d0ecfada660406f instanceof ParameterizedType ? (Class)((ParameterizedType)arg0_m8d0ecfada660406f).getRawType() : null);
   }
}
