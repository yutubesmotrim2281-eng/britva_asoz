package sg;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.phys.Vec3;

public class ExplosionParticleState {
   public final sg.ExplosionParticleState.Type type;
   public Vec3 position;
   public Vec3 previousPosition;
   public Vec3 velocity = Vec3.ZERO;
   public int ageTicks = 0;
   public int lifetimeTicks;
   public int delayTicks;
   public float startSize;
   public float endSize;
   public float rotationDegrees;
   public float angularVelocityDegrees;
   public float red = 1.0F;
   public float green = 1.0F;
   public float blue = 1.0F;
   public float alpha = 1.0F;
   public float gravity;
   public float drag;
   public boolean ЙЙ;
   public boolean onGround;
   public int frameCount = 1;
   public float frameOffset;
   public int seed;
   public Vec3 surfaceNormal = new Vec3(0.0, 1.0, 0.0);
   public TextureAtlasSprite sprite;

   public Vec3 interpolatedPosition(float partialTick) {
      return new Vec3(
         this.previousPosition.x + (this.position.x - this.previousPosition.x) * partialTick,
         this.previousPosition.y + (this.position.y - this.previousPosition.y) * partialTick,
         this.previousPosition.z + (this.position.z - this.previousPosition.z) * partialTick
      );
   }

   public ExplosionParticleState(sg.ExplosionParticleState.Type type, Vec3 position, int lifetimeTicks) {
      this.type = type;
      this.position = position;
      this.previousPosition = position;
      this.lifetimeTicks = lifetimeTicks;
   }

   public boolean hasStarted() {
      return this.delayTicks <= 0;
   }

   public float progress(float partialTick) {
      return Math.min(1.0F, (this.ageTicks - 1 + partialTick) / this.lifetimeTicks);
   }

   public enum Type {
      FLASH,
      FIREBALL,
      SHOCK_SPHERE,
      RING,
      SPARK,
      DEBRIS,
      SHARD,
      SMOKE,
      DUST,
      STEAM,
      FLAME,
      SCORCH;
   }
}
