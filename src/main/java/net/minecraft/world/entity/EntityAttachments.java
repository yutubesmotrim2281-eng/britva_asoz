package net.minecraft.world.entity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class EntityAttachments {
   private final Map<EntityAttachment, List<Vec3>> attachments;

   public Vec3 get(EntityAttachment arg0_mf4348c8c1dc04479, int arg1_mf4348c8c1dc04479, float arg2_mf4348c8c1dc04479) {
      Vec3 local4_1_mf4348c8c1dc04479 = this.getNullable(arg0_mf4348c8c1dc04479, arg1_mf4348c8c1dc04479, arg2_mf4348c8c1dc04479);
      if (local4_1_mf4348c8c1dc04479 == null) {
         throw new IllegalStateException("Had no attachment point of type: " + arg0_mf4348c8c1dc04479 + " for index: " + arg1_mf4348c8c1dc04479);
      } else {
         return local4_1_mf4348c8c1dc04479;
      }
   }

   private static List<Vec3> scalePoints(
      List<Vec3> arg0_m2585294b33de6a19, float arg1_m2585294b33de6a19, float arg2_m2585294b33de6a19, float arg3_m2585294b33de6a19
   ) {
      List<Vec3> local4_1_m2585294b33de6a19 = new ArrayList<>(arg0_m2585294b33de6a19.size());

      for (Vec3 local6_3_m2585294b33de6a19 : arg0_m2585294b33de6a19) {
         local4_1_m2585294b33de6a19.add(local6_3_m2585294b33de6a19.multiply(arg1_m2585294b33de6a19, arg2_m2585294b33de6a19, arg3_m2585294b33de6a19));
      }

      return local4_1_m2585294b33de6a19;
   }

   public static EntityAttachments createDefault(float arg0_ma757107f08e75aca, float arg1_ma757107f08e75aca) {
      return builder().build(arg0_ma757107f08e75aca, arg1_ma757107f08e75aca);
   }

   public Vec3 getClamped(EntityAttachment arg0_m5df3e6884173a768, int arg1_m5df3e6884173a768, float arg2_m5df3e6884173a768) {
      List<Vec3> local4_1_m5df3e6884173a768 = this.attachments.get(arg0_m5df3e6884173a768);
      if (local4_1_m5df3e6884173a768.isEmpty()) {
         throw new IllegalStateException("Had no attachment points of type: " + arg0_m5df3e6884173a768);
      }

      Vec3 local5_3_m5df3e6884173a768 = local4_1_m5df3e6884173a768.get(Mth.clamp(arg1_m5df3e6884173a768, 0, local4_1_m5df3e6884173a768.size() - 1));
      return transformPoint(local5_3_m5df3e6884173a768, arg2_m5df3e6884173a768);
   }

   public EntityAttachments scale(float arg0_me5ce00410b63d6e9, float arg1_me5ce00410b63d6e9, float arg2_me5ce00410b63d6e9) {
      Map<EntityAttachment, List<Vec3>> local4_1_me5ce00410b63d6e9 = new EnumMap<>(EntityAttachment.class);

      for (Entry<EntityAttachment, List<Vec3>> local6_3_me5ce00410b63d6e9 : this.attachments.entrySet()) {
         local4_1_me5ce00410b63d6e9.put(
            local6_3_me5ce00410b63d6e9.getKey(),
            scalePoints(local6_3_me5ce00410b63d6e9.getValue(), arg0_me5ce00410b63d6e9, arg1_me5ce00410b63d6e9, arg2_me5ce00410b63d6e9)
         );
      }

      return new EntityAttachments(local4_1_me5ce00410b63d6e9);
   }

   @Nullable
   public Vec3 getNullable(EntityAttachment arg0_m5b84ec82bf301bf0, int arg1_m5b84ec82bf301bf0, float arg2_m5b84ec82bf301bf0) {
      List<Vec3> local4_1_m5b84ec82bf301bf0 = this.attachments.get(arg0_m5b84ec82bf301bf0);
      return arg1_m5b84ec82bf301bf0 >= 0 && arg1_m5b84ec82bf301bf0 < local4_1_m5b84ec82bf301bf0.size()
         ? transformPoint(local4_1_m5b84ec82bf301bf0.get(arg1_m5b84ec82bf301bf0), arg2_m5b84ec82bf301bf0)
         : null;
   }

   private static Vec3 transformPoint(Vec3 arg0_mdc7d0eb9f96ca891, float arg1_mdc7d0eb9f96ca891) {
      return arg0_mdc7d0eb9f96ca891.yRot(-arg1_mdc7d0eb9f96ca891 * (float) (Math.PI / 180.0));
   }

   public static EntityAttachments.Builder builder() {
      return new EntityAttachments.Builder();
   }

   EntityAttachments(Map<EntityAttachment, List<Vec3>> arg0_m6c92c648ff0a081d) {
      this.attachments = arg0_m6c92c648ff0a081d;
   }

   public static class Builder {
      private final Map<EntityAttachment, List<Vec3>> attachments = new EnumMap<>(EntityAttachment.class);

      public EntityAttachments.Builder attach(EntityAttachment arg0_maf54838d771783a1, Vec3 arg1_maf54838d771783a1) {
         this.attachments.computeIfAbsent(arg0_maf54838d771783a1, arg0_m0a3a5794e5e28721 -> new ArrayList<>(1)).add(arg1_maf54838d771783a1);
         return this;
      }

      public EntityAttachments build(float arg0_m50a847d7371c4c71, float arg1_m50a847d7371c4c71) {
         Map<EntityAttachment, List<Vec3>> local3_1_m50a847d7371c4c71 = new EnumMap<>(EntityAttachment.class);

         for (EntityAttachment local7_3_m50a847d7371c4c71 : EntityAttachment.values()) {
            List<Vec3> local8_4_m50a847d7371c4c71 = this.attachments.get(local7_3_m50a847d7371c4c71);
            local3_1_m50a847d7371c4c71.put(
               local7_3_m50a847d7371c4c71,
               local8_4_m50a847d7371c4c71 != null
                  ? List.copyOf(local8_4_m50a847d7371c4c71)
                  : local7_3_m50a847d7371c4c71.createFallbackPoints(arg0_m50a847d7371c4c71, arg1_m50a847d7371c4c71)
            );
         }

         return new EntityAttachments(local3_1_m50a847d7371c4c71);
      }

      Builder() {
      }

      public EntityAttachments.Builder attach(
         EntityAttachment arg0_mfd547e8ecb6a18f5, float arg1_mfd547e8ecb6a18f5, float arg2_mfd547e8ecb6a18f5, float arg3_mfd547e8ecb6a18f5
      ) {
         return this.attach(arg0_mfd547e8ecb6a18f5, new Vec3(arg1_mfd547e8ecb6a18f5, arg2_mfd547e8ecb6a18f5, arg3_mfd547e8ecb6a18f5));
      }
   }
}
