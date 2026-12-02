package baritone.utils.player;

import baritone.Baritone;
import baritone.api.cache.IWorldData;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.IPlayerController;
import baritone.api.utils.RayTraceUtils;
import baritone.api.utils.Rotation;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public final class BaritonePlayerContext implements IPlayerContext {
   private final Baritone baritone;
   private final Minecraft mc;
   private final IPlayerController playerController;
   private BotSession session;

   @Override
   public Level world() {
      return this.session != null ? this.session.getLevel() : BotSessionManager.getInstance().getForegroundLevel();
   }

   @Override
   public LocalPlayer player() {
      return this.session != null ? this.session.getPlayer() : BotSessionManager.getInstance().getForegroundPlayer();
   }

   public BaritonePlayerContext(Baritone arg0_me2d3a70a4773fca7, Minecraft arg1_me2d3a70a4773fca7) {
      this.baritone = arg0_me2d3a70a4773fca7;
      this.mc = arg1_me2d3a70a4773fca7;
      this.playerController = new BaritonePlayerController(arg1_me2d3a70a4773fca7);
   }

   @Override
   public BetterBlockPos viewerPos() {
      Entity local1_1_m7f3af46c13209f04 = this.mc.getCameraEntity();
      return local1_1_m7f3af46c13209f04 == null ? this.playerFeet() : BetterBlockPos.from(local1_1_m7f3af46c13209f04.blockPosition());
   }

   @Override
   public IWorldData worldData() {
      return this.baritone.getWorldProvider().getCurrentWorld();
   }

   @Override
   public IPlayerController playerController() {
      return this.playerController;
   }

   public void britvaBindSession(BotSession arg0_macf89a9eadca68b8) {
      this.session = arg0_macf89a9eadca68b8;
   }

   @Override
   public Rotation playerRotations() {
      return this.baritone.getLookBehavior().getEffectiveRotation().orElseGet(() -> IPlayerContext.super.playerRotations());
   }

   @Override
   public HitResult objectMouseOver() {
      return RayTraceUtils.rayTraceTowards(this.player(), this.playerRotations(), this.playerController().getBlockReachDistance());
   }

   @Override
   public Minecraft minecraft() {
      return this.mc;
   }
}
