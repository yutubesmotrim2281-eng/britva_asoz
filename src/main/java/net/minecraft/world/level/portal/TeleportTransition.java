package net.minecraft.world.level.portal;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.phys.Vec3;

public record TeleportTransition(
   ServerLevel newLevel,
   Vec3 position,
   Vec3 deltaMovement,
   float yRot,
   float xRot,
   boolean missingRespawnBlock,
   boolean asPassenger,
   Set<Relative> relatives,
   TeleportTransition.PostTeleportTransition postTeleportTransition
) {
   public static final TeleportTransition.PostTeleportTransition DO_NOTHING = arg0_mdce2d13638174212 -> {};
   public static final TeleportTransition.PostTeleportTransition PLAY_PORTAL_SOUND = TeleportTransition::playPortalSound;
   public static final TeleportTransition.PostTeleportTransition PLACE_PORTAL_TICKET = TeleportTransition::placePortalTicket;

   public TeleportTransition(
      ServerLevel arg0_mfc521a9be4f603c3,
      Vec3 arg1_mfc521a9be4f603c3,
      Vec3 arg2_mfc521a9be4f603c3,
      float arg3_mfc521a9be4f603c3,
      float arg4_mfc521a9be4f603c3,
      TeleportTransition.PostTeleportTransition arg5_mfc521a9be4f603c3
   ) {
      this(
         arg0_mfc521a9be4f603c3,
         arg1_mfc521a9be4f603c3,
         arg2_mfc521a9be4f603c3,
         arg3_mfc521a9be4f603c3,
         arg4_mfc521a9be4f603c3,
         Set.of(),
         arg5_mfc521a9be4f603c3
      );
   }

   public TeleportTransition(
      ServerLevel arg0_m9c5057dd91bbfab6,
      Vec3 arg1_m9c5057dd91bbfab6,
      Vec3 arg2_m9c5057dd91bbfab6,
      float arg3_m9c5057dd91bbfab6,
      float arg4_m9c5057dd91bbfab6,
      Set<Relative> arg5_m9c5057dd91bbfab6,
      TeleportTransition.PostTeleportTransition arg6_m9c5057dd91bbfab6
   ) {
      this(
         arg0_m9c5057dd91bbfab6,
         arg1_m9c5057dd91bbfab6,
         arg2_m9c5057dd91bbfab6,
         arg3_m9c5057dd91bbfab6,
         arg4_m9c5057dd91bbfab6,
         false,
         false,
         arg5_m9c5057dd91bbfab6,
         arg6_m9c5057dd91bbfab6
      );
   }

   public TeleportTransition transitionAsPassenger() {
      return new TeleportTransition(
         this.newLevel(),
         this.position(),
         this.deltaMovement(),
         this.yRot(),
         this.xRot(),
         this.missingRespawnBlock(),
         true,
         this.relatives(),
         this.postTeleportTransition()
      );
   }

   private static Vec3 findAdjustedSharedSpawnPos(ServerLevel arg0_mce9789f6cef8db5a, Entity arg1_mce9789f6cef8db5a) {
      return arg1_mce9789f6cef8db5a.adjustSpawnLocation(arg0_mce9789f6cef8db5a, arg0_mce9789f6cef8db5a.getSharedSpawnPos()).getBottomCenter();
   }

   public TeleportTransition withPosition(Vec3 arg0_m4ac4d9980c4018a1) {
      return new TeleportTransition(
         this.newLevel(),
         arg0_m4ac4d9980c4018a1,
         this.deltaMovement(),
         this.yRot(),
         this.xRot(),
         this.missingRespawnBlock(),
         this.asPassenger(),
         this.relatives(),
         this.postTeleportTransition()
      );
   }

   public TeleportTransition(
      ServerLevel arg0_m9f9784311426eb97, Entity arg1_m9f9784311426eb97, TeleportTransition.PostTeleportTransition arg2_m9f9784311426eb97
   ) {
      this(
         arg0_m9f9784311426eb97,
         findAdjustedSharedSpawnPos(arg0_m9f9784311426eb97, arg1_m9f9784311426eb97),
         Vec3.ZERO,
         0.0F,
         0.0F,
         false,
         false,
         Set.of(),
         arg2_m9f9784311426eb97
      );
   }

   public static TeleportTransition missingRespawnBlock(
      ServerLevel arg0_m9b46cd39f588f082, Entity arg1_m9b46cd39f588f082, TeleportTransition.PostTeleportTransition arg2_m9b46cd39f588f082
   ) {
      return new TeleportTransition(
         arg0_m9b46cd39f588f082,
         findAdjustedSharedSpawnPos(arg0_m9b46cd39f588f082, arg1_m9b46cd39f588f082),
         Vec3.ZERO,
         0.0F,
         0.0F,
         true,
         false,
         Set.of(),
         arg2_m9b46cd39f588f082
      );
   }

   private static void playPortalSound(Entity arg0_m826f83f904e84313) {
      if (arg0_m826f83f904e84313 instanceof ServerPlayer local1_1_m826f83f904e84313) {
         local1_1_m826f83f904e84313.connection.send(new ClientboundLevelEventPacket(1032, BlockPos.ZERO, 0, false));
      }
   }

   public TeleportTransition withRotation(float arg0_m8c8642e2c8d4dd85, float arg1_m8c8642e2c8d4dd85) {
      return new TeleportTransition(
         this.newLevel(),
         this.position(),
         this.deltaMovement(),
         arg0_m8c8642e2c8d4dd85,
         arg1_m8c8642e2c8d4dd85,
         this.missingRespawnBlock(),
         this.asPassenger(),
         this.relatives(),
         this.postTeleportTransition()
      );
   }

   private static void placePortalTicket(Entity arg0_m3b309aeab3c83f4e) {
      arg0_m3b309aeab3c83f4e.placePortalTicket(BlockPos.containing(arg0_m3b309aeab3c83f4e.position()));
   }

   @FunctionalInterface
   public interface PostTeleportTransition {
      void onTransition(Entity var1);

      default TeleportTransition.PostTeleportTransition then(TeleportTransition.PostTeleportTransition var1) {
         return var2 -> {
            this.onTransition(var2);
            var1.onTransition(var2);
         };
      }
   }
}
