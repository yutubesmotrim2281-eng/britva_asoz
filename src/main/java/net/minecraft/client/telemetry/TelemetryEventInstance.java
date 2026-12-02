package net.minecraft.client.telemetry;

import com.mojang.authlib.minecraft.TelemetryEvent;
import com.mojang.authlib.minecraft.TelemetrySession;
import com.mojang.serialization.Codec;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record TelemetryEventInstance(TelemetryEventType type, TelemetryPropertyMap properties) {
   public static final Codec<TelemetryEventInstance> CODEC = TelemetryEventType.CODEC.dispatchStable(TelemetryEventInstance::type, TelemetryEventType::codec);

   public TelemetryEvent export(TelemetrySession var1) {
      return this.type.export(var1, this.properties);
   }

   public TelemetryEventInstance(TelemetryEventType type, TelemetryPropertyMap properties) {
      properties.propertySet().forEach(var1x -> {
         if (!type.contains((TelemetryProperty<?>)var1x)) {
            throw new IllegalArgumentException("Property '" + var1x.id() + "' not expected for event: '" + type.id() + "'");
         }
      });
      this.type = type;
      this.properties = properties;
   }
}
