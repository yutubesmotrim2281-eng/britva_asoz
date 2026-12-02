package net.minecraft.gametest.framework;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface GameTest {
   int timeoutTicks() default 100;

   long setupTicks() default 0L;

   String batch() default "defaultBatch";

   boolean skyAccess() default false;

   int rotationSteps() default 0;

   int attempts() default 1;

   boolean manualOnly() default false;

   String template() default "";

   boolean required() default true;

   int requiredSuccesses() default 1;
}
