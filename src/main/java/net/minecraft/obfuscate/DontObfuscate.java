package net.minecraft.obfuscate;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import javax.annotation.meta.TypeQualifierDefault;

@Retention(RetentionPolicy.CLASS)
@TypeQualifierDefault({ElementType.TYPE, ElementType.METHOD})
public @interface DontObfuscate {
}
