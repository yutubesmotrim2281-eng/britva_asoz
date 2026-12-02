package net.minecraft.world.entity.vehicle;

import java.util.function.Supplier;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class ChestBoat extends AbstractChestBoat {
   @Override
   protected double rideHeight(EntityDimensions var1) {
      return var1.height() / 3.0F;
   }

   public ChestBoat(EntityType<? extends net.minecraft.world.entity.vehicle.ChestBoat> var1, Level var2, Supplier<Item> var3) {
      super(var1, var2, var3);
   }
}
