package net.minecraft.client.player;

import com.mojang.authlib.GameProfile;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractClientPlayer extends Player {
   @Nullable
   private PlayerInfo playerInfo;
   protected Vec3 deltaMovementOnPreviousTick = Vec3.ZERO;
   public float elytraRotX;
   public float elytraRotY;
   public float elytraRotZ;
   public final ClientLevel clientLevel;
   public float walkDistO;
   public float walkDist;

   @Nullable
   protected PlayerInfo getPlayerInfo() {
      if (this.playerInfo == null) {
         this.playerInfo = Minecraft.getInstance().getConnection().getPlayerInfo(this.getUUID());
      }

      return this.playerInfo;
   }

   public PlayerSkin getSkin() {
      PlayerInfo local1_1_m38d406f8109d2da6 = this.getPlayerInfo();
      return local1_1_m38d406f8109d2da6 == null ? DefaultPlayerSkin.get(this.getUUID()) : local1_1_m38d406f8109d2da6.getSkin();
   }

   @Override
   public boolean isSpectator() {
      PlayerInfo local1_1_m171223e18ed826ce = this.getPlayerInfo();
      return local1_1_m171223e18ed826ce != null && local1_1_m171223e18ed826ce.getGameMode() == GameType.SPECTATOR;
   }

   public AbstractClientPlayer(ClientLevel arg0_md75c7dc105111872, GameProfile arg1_md75c7dc105111872) {
      super(arg0_md75c7dc105111872, arg0_md75c7dc105111872.getSharedSpawnPos(), arg0_md75c7dc105111872.getSharedSpawnAngle(), arg1_md75c7dc105111872);
      this.clientLevel = arg0_md75c7dc105111872;
   }

   public float getFieldOfViewModifier(boolean arg0_md7b044cdfd1c5623, float arg1_md7b044cdfd1c5623) {
      float local3_1_md7b044cdfd1c5623 = 1.0F;
      if (this.getAbilities().flying) {
         local3_1_md7b044cdfd1c5623 *= 1.1F;
      }

      float local4_3_md7b044cdfd1c5623 = this.getAbilities().getWalkingSpeed();
      if (local4_3_md7b044cdfd1c5623 != 0.0F) {
         float local5_4_md7b044cdfd1c5623 = (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED) / local4_3_md7b044cdfd1c5623;
         local3_1_md7b044cdfd1c5623 *= (local5_4_md7b044cdfd1c5623 + 1.0F) / 2.0F;
      }

      if (this.isUsingItem()) {
         if (this.getUseItem().is(Items.BOW)) {
            float local5_6_md7b044cdfd1c5623 = Math.min(this.getTicksUsingItem() / 20.0F, 1.0F);
            local3_1_md7b044cdfd1c5623 *= 1.0F - Mth.square(local5_6_md7b044cdfd1c5623) * 0.15F;
         } else if (arg0_md7b044cdfd1c5623 && this.isScoping()) {
            return 0.1F;
         }
      }

      return Mth.lerp(arg1_md7b044cdfd1c5623, 1.0F, local3_1_md7b044cdfd1c5623);
   }

   @Override
   public void tick() {
      this.walkDistO = this.walkDist;
      this.deltaMovementOnPreviousTick = this.getDeltaMovement();
      super.tick();
   }

   public Vec3 getDeltaMovementLerped(float arg0_m74deed341b547ef8) {
      return this.deltaMovementOnPreviousTick.lerp(this.getDeltaMovement(), arg0_m74deed341b547ef8);
   }

   @Override
   public boolean isCreative() {
      PlayerInfo local1_1_m58a16bf02a2b14c4 = this.getPlayerInfo();
      return local1_1_m58a16bf02a2b14c4 != null && local1_1_m58a16bf02a2b14c4.getGameMode() == GameType.CREATIVE;
   }
}
