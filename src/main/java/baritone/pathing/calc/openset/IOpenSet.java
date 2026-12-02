package baritone.pathing.calc.openset;

import baritone.pathing.calc.PathNode;

public interface IOpenSet {
   void update(PathNode var1);

   void insert(PathNode var1);

   PathNode removeLowest();

   boolean isEmpty();
}
