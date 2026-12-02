package baritone.api.schematic;

public abstract class AbstractSchematic implements ISchematic {
   protected int x;
   protected int y;
   protected int z;

   public AbstractSchematic() {
      this(0, 0, 0);
   }

   @Override
   public int lengthZ() {
      return this.z;
   }

   @Override
   public int heightY() {
      return this.y;
   }

   @Override
   public int widthX() {
      return this.x;
   }

   public AbstractSchematic(int arg0_m8a2ad3e41cda5350, int arg1_m8a2ad3e41cda5350, int arg2_m8a2ad3e41cda5350) {
      this.x = arg0_m8a2ad3e41cda5350;
      this.y = arg1_m8a2ad3e41cda5350;
      this.z = arg2_m8a2ad3e41cda5350;
   }
}
