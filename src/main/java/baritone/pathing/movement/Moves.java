package baritone.pathing.movement;

import baritone.api.utils.BetterBlockPos;
import baritone.pathing.movement.movements.MovementAscend;
import baritone.pathing.movement.movements.MovementDescend;
import baritone.pathing.movement.movements.MovementDiagonal;
import baritone.pathing.movement.movements.MovementDownward;
import baritone.pathing.movement.movements.MovementFall;
import baritone.pathing.movement.movements.MovementFly;
import baritone.pathing.movement.movements.MovementParkour;
import baritone.pathing.movement.movements.MovementPillar;
import baritone.pathing.movement.movements.MovementTraverse;
import baritone.utils.pathing.MutableMoveResult;
import net.minecraft.core.Direction;

public enum Moves {
   DOWNWARD(0, -1, 0) {
      @Override
      public Movement apply0(CalculationContext arg0_m0f0928be1a52d5bc, BetterBlockPos arg1_m0f0928be1a52d5bc) {
         return new MovementDownward(arg0_m0f0928be1a52d5bc.getBaritone(), arg1_m0f0928be1a52d5bc, arg1_m0f0928be1a52d5bc.below());
      }

      @Override
      public double cost(CalculationContext arg0_ma7f72650930ad88d, int arg1_ma7f72650930ad88d, int arg2_ma7f72650930ad88d, int arg3_ma7f72650930ad88d) {
         return MovementDownward.cost(arg0_ma7f72650930ad88d, arg1_ma7f72650930ad88d, arg2_ma7f72650930ad88d, arg3_ma7f72650930ad88d);
      }
   },
   PILLAR(0, 1, 0) {
      @Override
      public Movement apply0(CalculationContext arg0_md069de276059973e, BetterBlockPos arg1_md069de276059973e) {
         return new MovementPillar(arg0_md069de276059973e.getBaritone(), arg1_md069de276059973e, arg1_md069de276059973e.above());
      }

      @Override
      public double cost(CalculationContext arg0_m620aa2c474c5a1e9, int arg1_m620aa2c474c5a1e9, int arg2_m620aa2c474c5a1e9, int arg3_m620aa2c474c5a1e9) {
         return MovementPillar.cost(arg0_m620aa2c474c5a1e9, arg1_m620aa2c474c5a1e9, arg2_m620aa2c474c5a1e9, arg3_m620aa2c474c5a1e9);
      }
   },
   TRAVERSE_NORTH(0, 0, -1) {
      @Override
      public Movement apply0(CalculationContext arg0_mcdac07858ef0fd39, BetterBlockPos arg1_mcdac07858ef0fd39) {
         return new MovementTraverse(arg0_mcdac07858ef0fd39.getBaritone(), arg1_mcdac07858ef0fd39, arg1_mcdac07858ef0fd39.north());
      }

      @Override
      public double cost(CalculationContext arg0_m0a8b85852165f236, int arg1_m0a8b85852165f236, int arg2_m0a8b85852165f236, int arg3_m0a8b85852165f236) {
         return MovementTraverse.cost(
            arg0_m0a8b85852165f236, arg1_m0a8b85852165f236, arg2_m0a8b85852165f236, arg3_m0a8b85852165f236, arg1_m0a8b85852165f236, arg3_m0a8b85852165f236 - 1
         );
      }
   },
   TRAVERSE_SOUTH(0, 0, 1) {
      @Override
      public Movement apply0(CalculationContext arg0_m1c2ad0ffffd97227, BetterBlockPos arg1_m1c2ad0ffffd97227) {
         return new MovementTraverse(arg0_m1c2ad0ffffd97227.getBaritone(), arg1_m1c2ad0ffffd97227, arg1_m1c2ad0ffffd97227.south());
      }

      @Override
      public double cost(CalculationContext arg0_m5be1e6245bbeb322, int arg1_m5be1e6245bbeb322, int arg2_m5be1e6245bbeb322, int arg3_m5be1e6245bbeb322) {
         return MovementTraverse.cost(
            arg0_m5be1e6245bbeb322, arg1_m5be1e6245bbeb322, arg2_m5be1e6245bbeb322, arg3_m5be1e6245bbeb322, arg1_m5be1e6245bbeb322, arg3_m5be1e6245bbeb322 + 1
         );
      }
   },
   TRAVERSE_EAST(1, 0, 0) {
      @Override
      public Movement apply0(CalculationContext arg0_m549e20f0246869bd, BetterBlockPos arg1_m549e20f0246869bd) {
         return new MovementTraverse(arg0_m549e20f0246869bd.getBaritone(), arg1_m549e20f0246869bd, arg1_m549e20f0246869bd.east());
      }

      @Override
      public double cost(CalculationContext arg0_m78141d9f2ffcec2b, int arg1_m78141d9f2ffcec2b, int arg2_m78141d9f2ffcec2b, int arg3_m78141d9f2ffcec2b) {
         return MovementTraverse.cost(
            arg0_m78141d9f2ffcec2b, arg1_m78141d9f2ffcec2b, arg2_m78141d9f2ffcec2b, arg3_m78141d9f2ffcec2b, arg1_m78141d9f2ffcec2b + 1, arg3_m78141d9f2ffcec2b
         );
      }
   },
   TRAVERSE_WEST(-1, 0, 0) {
      @Override
      public Movement apply0(CalculationContext arg0_mf1dc830b4b7922bd, BetterBlockPos arg1_mf1dc830b4b7922bd) {
         return new MovementTraverse(arg0_mf1dc830b4b7922bd.getBaritone(), arg1_mf1dc830b4b7922bd, arg1_mf1dc830b4b7922bd.west());
      }

      @Override
      public double cost(CalculationContext arg0_ma98dc4afbb6f4628, int arg1_ma98dc4afbb6f4628, int arg2_ma98dc4afbb6f4628, int arg3_ma98dc4afbb6f4628) {
         return MovementTraverse.cost(
            arg0_ma98dc4afbb6f4628, arg1_ma98dc4afbb6f4628, arg2_ma98dc4afbb6f4628, arg3_ma98dc4afbb6f4628, arg1_ma98dc4afbb6f4628 - 1, arg3_ma98dc4afbb6f4628
         );
      }
   },
   ASCEND_NORTH(0, 1, -1) {
      @Override
      public Movement apply0(CalculationContext arg0_m847d170ca3fa6b2c, BetterBlockPos arg1_m847d170ca3fa6b2c) {
         return new MovementAscend(
            arg0_m847d170ca3fa6b2c.getBaritone(),
            arg1_m847d170ca3fa6b2c,
            new BetterBlockPos(arg1_m847d170ca3fa6b2c.x, arg1_m847d170ca3fa6b2c.y + 1, arg1_m847d170ca3fa6b2c.z - 1)
         );
      }

      @Override
      public double cost(CalculationContext arg0_mbe3d914ac0e05bb2, int arg1_mbe3d914ac0e05bb2, int arg2_mbe3d914ac0e05bb2, int arg3_mbe3d914ac0e05bb2) {
         return MovementAscend.cost(
            arg0_mbe3d914ac0e05bb2, arg1_mbe3d914ac0e05bb2, arg2_mbe3d914ac0e05bb2, arg3_mbe3d914ac0e05bb2, arg1_mbe3d914ac0e05bb2, arg3_mbe3d914ac0e05bb2 - 1
         );
      }
   },
   ASCEND_SOUTH(0, 1, 1) {
      @Override
      public Movement apply0(CalculationContext arg0_m181f3be71056d742, BetterBlockPos arg1_m181f3be71056d742) {
         return new MovementAscend(
            arg0_m181f3be71056d742.getBaritone(),
            arg1_m181f3be71056d742,
            new BetterBlockPos(arg1_m181f3be71056d742.x, arg1_m181f3be71056d742.y + 1, arg1_m181f3be71056d742.z + 1)
         );
      }

      @Override
      public double cost(CalculationContext arg0_md0c7f4dccf0e3cec, int arg1_md0c7f4dccf0e3cec, int arg2_md0c7f4dccf0e3cec, int arg3_md0c7f4dccf0e3cec) {
         return MovementAscend.cost(
            arg0_md0c7f4dccf0e3cec, arg1_md0c7f4dccf0e3cec, arg2_md0c7f4dccf0e3cec, arg3_md0c7f4dccf0e3cec, arg1_md0c7f4dccf0e3cec, arg3_md0c7f4dccf0e3cec + 1
         );
      }
   },
   ASCEND_EAST(1, 1, 0) {
      @Override
      public Movement apply0(CalculationContext arg0_m8d0653bc36a2ed4c, BetterBlockPos arg1_m8d0653bc36a2ed4c) {
         return new MovementAscend(
            arg0_m8d0653bc36a2ed4c.getBaritone(),
            arg1_m8d0653bc36a2ed4c,
            new BetterBlockPos(arg1_m8d0653bc36a2ed4c.x + 1, arg1_m8d0653bc36a2ed4c.y + 1, arg1_m8d0653bc36a2ed4c.z)
         );
      }

      @Override
      public double cost(CalculationContext arg0_m55431219a0b173b1, int arg1_m55431219a0b173b1, int arg2_m55431219a0b173b1, int arg3_m55431219a0b173b1) {
         return MovementAscend.cost(
            arg0_m55431219a0b173b1, arg1_m55431219a0b173b1, arg2_m55431219a0b173b1, arg3_m55431219a0b173b1, arg1_m55431219a0b173b1 + 1, arg3_m55431219a0b173b1
         );
      }
   },
   ASCEND_WEST(-1, 1, 0) {
      @Override
      public Movement apply0(CalculationContext arg0_m655f1b905e1dab4a, BetterBlockPos arg1_m655f1b905e1dab4a) {
         return new MovementAscend(
            arg0_m655f1b905e1dab4a.getBaritone(),
            arg1_m655f1b905e1dab4a,
            new BetterBlockPos(arg1_m655f1b905e1dab4a.x - 1, arg1_m655f1b905e1dab4a.y + 1, arg1_m655f1b905e1dab4a.z)
         );
      }

      @Override
      public double cost(CalculationContext arg0_m76776e84e871c983, int arg1_m76776e84e871c983, int arg2_m76776e84e871c983, int arg3_m76776e84e871c983) {
         return MovementAscend.cost(
            arg0_m76776e84e871c983, arg1_m76776e84e871c983, arg2_m76776e84e871c983, arg3_m76776e84e871c983, arg1_m76776e84e871c983 - 1, arg3_m76776e84e871c983
         );
      }
   },
   DESCEND_EAST(1, -1, 0, false, true) {
      @Override
      public Movement apply0(CalculationContext arg0_m6ed84e41b1a08394, BetterBlockPos arg1_m6ed84e41b1a08394) {
         MutableMoveResult local3_1_m6ed84e41b1a08394 = new MutableMoveResult();
         this.apply(arg0_m6ed84e41b1a08394, arg1_m6ed84e41b1a08394.x, arg1_m6ed84e41b1a08394.y, arg1_m6ed84e41b1a08394.z, local3_1_m6ed84e41b1a08394);
         return local3_1_m6ed84e41b1a08394.y == arg1_m6ed84e41b1a08394.y - 1
            ? new MovementDescend(
               arg0_m6ed84e41b1a08394.getBaritone(),
               arg1_m6ed84e41b1a08394,
               new BetterBlockPos(local3_1_m6ed84e41b1a08394.x, local3_1_m6ed84e41b1a08394.y, local3_1_m6ed84e41b1a08394.z)
            )
            : new MovementFall(
               arg0_m6ed84e41b1a08394.getBaritone(),
               arg1_m6ed84e41b1a08394,
               new BetterBlockPos(local3_1_m6ed84e41b1a08394.x, local3_1_m6ed84e41b1a08394.y, local3_1_m6ed84e41b1a08394.z)
            );
      }

      @Override
      public void apply(
         CalculationContext arg0_mc711790004769148,
         int arg1_mc711790004769148,
         int arg2_mc711790004769148,
         int arg3_mc711790004769148,
         MutableMoveResult arg4_mc711790004769148
      ) {
         MovementDescend.cost(
            arg0_mc711790004769148,
            arg1_mc711790004769148,
            arg2_mc711790004769148,
            arg3_mc711790004769148,
            arg1_mc711790004769148 + 1,
            arg3_mc711790004769148,
            arg4_mc711790004769148
         );
      }
   },
   DESCEND_WEST(-1, -1, 0, false, true) {
      @Override
      public Movement apply0(CalculationContext arg0_mf6afe84df11f6ca9, BetterBlockPos arg1_mf6afe84df11f6ca9) {
         MutableMoveResult local3_1_mf6afe84df11f6ca9 = new MutableMoveResult();
         this.apply(arg0_mf6afe84df11f6ca9, arg1_mf6afe84df11f6ca9.x, arg1_mf6afe84df11f6ca9.y, arg1_mf6afe84df11f6ca9.z, local3_1_mf6afe84df11f6ca9);
         return local3_1_mf6afe84df11f6ca9.y == arg1_mf6afe84df11f6ca9.y - 1
            ? new MovementDescend(
               arg0_mf6afe84df11f6ca9.getBaritone(),
               arg1_mf6afe84df11f6ca9,
               new BetterBlockPos(local3_1_mf6afe84df11f6ca9.x, local3_1_mf6afe84df11f6ca9.y, local3_1_mf6afe84df11f6ca9.z)
            )
            : new MovementFall(
               arg0_mf6afe84df11f6ca9.getBaritone(),
               arg1_mf6afe84df11f6ca9,
               new BetterBlockPos(local3_1_mf6afe84df11f6ca9.x, local3_1_mf6afe84df11f6ca9.y, local3_1_mf6afe84df11f6ca9.z)
            );
      }

      @Override
      public void apply(
         CalculationContext arg0_m479c0674b41fa7ba,
         int arg1_m479c0674b41fa7ba,
         int arg2_m479c0674b41fa7ba,
         int arg3_m479c0674b41fa7ba,
         MutableMoveResult arg4_m479c0674b41fa7ba
      ) {
         MovementDescend.cost(
            arg0_m479c0674b41fa7ba,
            arg1_m479c0674b41fa7ba,
            arg2_m479c0674b41fa7ba,
            arg3_m479c0674b41fa7ba,
            arg1_m479c0674b41fa7ba - 1,
            arg3_m479c0674b41fa7ba,
            arg4_m479c0674b41fa7ba
         );
      }
   },
   DESCEND_NORTH(0, -1, -1, false, true) {
      @Override
      public Movement apply0(CalculationContext arg0_mf42f389a999f903a, BetterBlockPos arg1_mf42f389a999f903a) {
         MutableMoveResult local3_1_mf42f389a999f903a = new MutableMoveResult();
         this.apply(arg0_mf42f389a999f903a, arg1_mf42f389a999f903a.x, arg1_mf42f389a999f903a.y, arg1_mf42f389a999f903a.z, local3_1_mf42f389a999f903a);
         return local3_1_mf42f389a999f903a.y == arg1_mf42f389a999f903a.y - 1
            ? new MovementDescend(
               arg0_mf42f389a999f903a.getBaritone(),
               arg1_mf42f389a999f903a,
               new BetterBlockPos(local3_1_mf42f389a999f903a.x, local3_1_mf42f389a999f903a.y, local3_1_mf42f389a999f903a.z)
            )
            : new MovementFall(
               arg0_mf42f389a999f903a.getBaritone(),
               arg1_mf42f389a999f903a,
               new BetterBlockPos(local3_1_mf42f389a999f903a.x, local3_1_mf42f389a999f903a.y, local3_1_mf42f389a999f903a.z)
            );
      }

      @Override
      public void apply(
         CalculationContext arg0_m54b16f862cc539a1,
         int arg1_m54b16f862cc539a1,
         int arg2_m54b16f862cc539a1,
         int arg3_m54b16f862cc539a1,
         MutableMoveResult arg4_m54b16f862cc539a1
      ) {
         MovementDescend.cost(
            arg0_m54b16f862cc539a1,
            arg1_m54b16f862cc539a1,
            arg2_m54b16f862cc539a1,
            arg3_m54b16f862cc539a1,
            arg1_m54b16f862cc539a1,
            arg3_m54b16f862cc539a1 - 1,
            arg4_m54b16f862cc539a1
         );
      }
   },
   DESCEND_SOUTH(0, -1, 1, false, true) {
      @Override
      public Movement apply0(CalculationContext arg0_m80a62e9ff7526c77, BetterBlockPos arg1_m80a62e9ff7526c77) {
         MutableMoveResult local3_1_m80a62e9ff7526c77 = new MutableMoveResult();
         this.apply(arg0_m80a62e9ff7526c77, arg1_m80a62e9ff7526c77.x, arg1_m80a62e9ff7526c77.y, arg1_m80a62e9ff7526c77.z, local3_1_m80a62e9ff7526c77);
         return local3_1_m80a62e9ff7526c77.y == arg1_m80a62e9ff7526c77.y - 1
            ? new MovementDescend(
               arg0_m80a62e9ff7526c77.getBaritone(),
               arg1_m80a62e9ff7526c77,
               new BetterBlockPos(local3_1_m80a62e9ff7526c77.x, local3_1_m80a62e9ff7526c77.y, local3_1_m80a62e9ff7526c77.z)
            )
            : new MovementFall(
               arg0_m80a62e9ff7526c77.getBaritone(),
               arg1_m80a62e9ff7526c77,
               new BetterBlockPos(local3_1_m80a62e9ff7526c77.x, local3_1_m80a62e9ff7526c77.y, local3_1_m80a62e9ff7526c77.z)
            );
      }

      @Override
      public void apply(
         CalculationContext arg0_mb95862b9f4361d45,
         int arg1_mb95862b9f4361d45,
         int arg2_mb95862b9f4361d45,
         int arg3_mb95862b9f4361d45,
         MutableMoveResult arg4_mb95862b9f4361d45
      ) {
         MovementDescend.cost(
            arg0_mb95862b9f4361d45,
            arg1_mb95862b9f4361d45,
            arg2_mb95862b9f4361d45,
            arg3_mb95862b9f4361d45,
            arg1_mb95862b9f4361d45,
            arg3_mb95862b9f4361d45 + 1,
            arg4_mb95862b9f4361d45
         );
      }
   },
   DIAGONAL_NORTHEAST(1, 0, -1, false, true) {
      @Override
      public Movement apply0(CalculationContext arg0_mc742013f751a1282, BetterBlockPos arg1_mc742013f751a1282) {
         MutableMoveResult local3_1_mc742013f751a1282 = new MutableMoveResult();
         this.apply(arg0_mc742013f751a1282, arg1_mc742013f751a1282.x, arg1_mc742013f751a1282.y, arg1_mc742013f751a1282.z, local3_1_mc742013f751a1282);
         return new MovementDiagonal(
            arg0_mc742013f751a1282.getBaritone(),
            arg1_mc742013f751a1282,
            Direction.NORTH,
            Direction.EAST,
            local3_1_mc742013f751a1282.y - arg1_mc742013f751a1282.y
         );
      }

      @Override
      public void apply(
         CalculationContext arg0_m98273a9f8ca8e563,
         int arg1_m98273a9f8ca8e563,
         int arg2_m98273a9f8ca8e563,
         int arg3_m98273a9f8ca8e563,
         MutableMoveResult arg4_m98273a9f8ca8e563
      ) {
         MovementDiagonal.cost(
            arg0_m98273a9f8ca8e563,
            arg1_m98273a9f8ca8e563,
            arg2_m98273a9f8ca8e563,
            arg3_m98273a9f8ca8e563,
            arg1_m98273a9f8ca8e563 + 1,
            arg3_m98273a9f8ca8e563 - 1,
            arg4_m98273a9f8ca8e563
         );
      }
   },
   DIAGONAL_NORTHWEST(-1, 0, -1, false, true) {
      @Override
      public Movement apply0(CalculationContext arg0_med609a9b68743162, BetterBlockPos arg1_med609a9b68743162) {
         MutableMoveResult local3_1_med609a9b68743162 = new MutableMoveResult();
         this.apply(arg0_med609a9b68743162, arg1_med609a9b68743162.x, arg1_med609a9b68743162.y, arg1_med609a9b68743162.z, local3_1_med609a9b68743162);
         return new MovementDiagonal(
            arg0_med609a9b68743162.getBaritone(),
            arg1_med609a9b68743162,
            Direction.NORTH,
            Direction.WEST,
            local3_1_med609a9b68743162.y - arg1_med609a9b68743162.y
         );
      }

      @Override
      public void apply(
         CalculationContext arg0_mead5ae1cb71cb8f9,
         int arg1_mead5ae1cb71cb8f9,
         int arg2_mead5ae1cb71cb8f9,
         int arg3_mead5ae1cb71cb8f9,
         MutableMoveResult arg4_mead5ae1cb71cb8f9
      ) {
         MovementDiagonal.cost(
            arg0_mead5ae1cb71cb8f9,
            arg1_mead5ae1cb71cb8f9,
            arg2_mead5ae1cb71cb8f9,
            arg3_mead5ae1cb71cb8f9,
            arg1_mead5ae1cb71cb8f9 - 1,
            arg3_mead5ae1cb71cb8f9 - 1,
            arg4_mead5ae1cb71cb8f9
         );
      }
   },
   DIAGONAL_SOUTHEAST(1, 0, 1, false, true) {
      @Override
      public Movement apply0(CalculationContext arg0_mb0e1406a14a169b7, BetterBlockPos arg1_mb0e1406a14a169b7) {
         MutableMoveResult local3_1_mb0e1406a14a169b7 = new MutableMoveResult();
         this.apply(arg0_mb0e1406a14a169b7, arg1_mb0e1406a14a169b7.x, arg1_mb0e1406a14a169b7.y, arg1_mb0e1406a14a169b7.z, local3_1_mb0e1406a14a169b7);
         return new MovementDiagonal(
            arg0_mb0e1406a14a169b7.getBaritone(),
            arg1_mb0e1406a14a169b7,
            Direction.SOUTH,
            Direction.EAST,
            local3_1_mb0e1406a14a169b7.y - arg1_mb0e1406a14a169b7.y
         );
      }

      @Override
      public void apply(
         CalculationContext arg0_m2f234c2708e81bd3,
         int arg1_m2f234c2708e81bd3,
         int arg2_m2f234c2708e81bd3,
         int arg3_m2f234c2708e81bd3,
         MutableMoveResult arg4_m2f234c2708e81bd3
      ) {
         MovementDiagonal.cost(
            arg0_m2f234c2708e81bd3,
            arg1_m2f234c2708e81bd3,
            arg2_m2f234c2708e81bd3,
            arg3_m2f234c2708e81bd3,
            arg1_m2f234c2708e81bd3 + 1,
            arg3_m2f234c2708e81bd3 + 1,
            arg4_m2f234c2708e81bd3
         );
      }
   },
   DIAGONAL_SOUTHWEST(-1, 0, 1, false, true) {
      @Override
      public Movement apply0(CalculationContext arg0_me3c1e232a0cfeaa9, BetterBlockPos arg1_me3c1e232a0cfeaa9) {
         MutableMoveResult local3_1_me3c1e232a0cfeaa9 = new MutableMoveResult();
         this.apply(arg0_me3c1e232a0cfeaa9, arg1_me3c1e232a0cfeaa9.x, arg1_me3c1e232a0cfeaa9.y, arg1_me3c1e232a0cfeaa9.z, local3_1_me3c1e232a0cfeaa9);
         return new MovementDiagonal(
            arg0_me3c1e232a0cfeaa9.getBaritone(),
            arg1_me3c1e232a0cfeaa9,
            Direction.SOUTH,
            Direction.WEST,
            local3_1_me3c1e232a0cfeaa9.y - arg1_me3c1e232a0cfeaa9.y
         );
      }

      @Override
      public void apply(
         CalculationContext arg0_mfdbdc045bbd5d76e,
         int arg1_mfdbdc045bbd5d76e,
         int arg2_mfdbdc045bbd5d76e,
         int arg3_mfdbdc045bbd5d76e,
         MutableMoveResult arg4_mfdbdc045bbd5d76e
      ) {
         MovementDiagonal.cost(
            arg0_mfdbdc045bbd5d76e,
            arg1_mfdbdc045bbd5d76e,
            arg2_mfdbdc045bbd5d76e,
            arg3_mfdbdc045bbd5d76e,
            arg1_mfdbdc045bbd5d76e - 1,
            arg3_mfdbdc045bbd5d76e + 1,
            arg4_mfdbdc045bbd5d76e
         );
      }
   },
   PARKOUR_NORTH(0, 0, -4, true, true) {
      @Override
      public Movement apply0(CalculationContext arg0_ma62d8cfd46af60f6, BetterBlockPos arg1_ma62d8cfd46af60f6) {
         return MovementParkour.cost(arg0_ma62d8cfd46af60f6, arg1_ma62d8cfd46af60f6, Direction.NORTH);
      }

      @Override
      public void apply(
         CalculationContext arg0_m0135f548a200d0cd,
         int arg1_m0135f548a200d0cd,
         int arg2_m0135f548a200d0cd,
         int arg3_m0135f548a200d0cd,
         MutableMoveResult arg4_m0135f548a200d0cd
      ) {
         MovementParkour.cost(
            arg0_m0135f548a200d0cd, arg1_m0135f548a200d0cd, arg2_m0135f548a200d0cd, arg3_m0135f548a200d0cd, Direction.NORTH, arg4_m0135f548a200d0cd
         );
      }
   },
   PARKOUR_SOUTH(0, 0, 4, true, true) {
      @Override
      public Movement apply0(CalculationContext arg0_ma6e0c24f96cfd693, BetterBlockPos arg1_ma6e0c24f96cfd693) {
         return MovementParkour.cost(arg0_ma6e0c24f96cfd693, arg1_ma6e0c24f96cfd693, Direction.SOUTH);
      }

      @Override
      public void apply(
         CalculationContext arg0_mb496f4662d3b63cf,
         int arg1_mb496f4662d3b63cf,
         int arg2_mb496f4662d3b63cf,
         int arg3_mb496f4662d3b63cf,
         MutableMoveResult arg4_mb496f4662d3b63cf
      ) {
         MovementParkour.cost(
            arg0_mb496f4662d3b63cf, arg1_mb496f4662d3b63cf, arg2_mb496f4662d3b63cf, arg3_mb496f4662d3b63cf, Direction.SOUTH, arg4_mb496f4662d3b63cf
         );
      }
   },
   PARKOUR_EAST(4, 0, 0, true, true) {
      @Override
      public Movement apply0(CalculationContext arg0_mb77237e9265d866d, BetterBlockPos arg1_mb77237e9265d866d) {
         return MovementParkour.cost(arg0_mb77237e9265d866d, arg1_mb77237e9265d866d, Direction.EAST);
      }

      @Override
      public void apply(
         CalculationContext arg0_mdb9f7123a35b3bc5,
         int arg1_mdb9f7123a35b3bc5,
         int arg2_mdb9f7123a35b3bc5,
         int arg3_mdb9f7123a35b3bc5,
         MutableMoveResult arg4_mdb9f7123a35b3bc5
      ) {
         MovementParkour.cost(
            arg0_mdb9f7123a35b3bc5, arg1_mdb9f7123a35b3bc5, arg2_mdb9f7123a35b3bc5, arg3_mdb9f7123a35b3bc5, Direction.EAST, arg4_mdb9f7123a35b3bc5
         );
      }
   },
   PARKOUR_WEST(-4, 0, 0, true, true) {
      @Override
      public Movement apply0(CalculationContext arg0_mbf475eda1b6dca7c, BetterBlockPos arg1_mbf475eda1b6dca7c) {
         return MovementParkour.cost(arg0_mbf475eda1b6dca7c, arg1_mbf475eda1b6dca7c, Direction.WEST);
      }

      @Override
      public void apply(
         CalculationContext arg0_mfe92dd0a843c2bf9,
         int arg1_mfe92dd0a843c2bf9,
         int arg2_mfe92dd0a843c2bf9,
         int arg3_mfe92dd0a843c2bf9,
         MutableMoveResult arg4_mfe92dd0a843c2bf9
      ) {
         MovementParkour.cost(
            arg0_mfe92dd0a843c2bf9, arg1_mfe92dd0a843c2bf9, arg2_mfe92dd0a843c2bf9, arg3_mfe92dd0a843c2bf9, Direction.WEST, arg4_mfe92dd0a843c2bf9
         );
      }
   },
   FLY_UP(0, 1, 0) {
      @Override
      public Movement apply0(CalculationContext arg0_m879709b82ec3e352, BetterBlockPos arg1_m879709b82ec3e352) {
         return new MovementFly(arg0_m879709b82ec3e352.getBaritone(), arg1_m879709b82ec3e352, arg1_m879709b82ec3e352.above());
      }

      @Override
      public double cost(CalculationContext arg0_mce35dce075c5c64e, int arg1_mce35dce075c5c64e, int arg2_mce35dce075c5c64e, int arg3_mce35dce075c5c64e) {
         return MovementFly.cost(
            arg0_mce35dce075c5c64e,
            arg1_mce35dce075c5c64e,
            arg2_mce35dce075c5c64e,
            arg3_mce35dce075c5c64e,
            arg1_mce35dce075c5c64e,
            arg2_mce35dce075c5c64e + 1,
            arg3_mce35dce075c5c64e
         );
      }
   },
   FLY_DOWN(0, -1, 0) {
      @Override
      public Movement apply0(CalculationContext arg0_m077487a9b8acf926, BetterBlockPos arg1_m077487a9b8acf926) {
         return new MovementFly(arg0_m077487a9b8acf926.getBaritone(), arg1_m077487a9b8acf926, arg1_m077487a9b8acf926.below());
      }

      @Override
      public double cost(CalculationContext arg0_ma33f25b0459ace04, int arg1_ma33f25b0459ace04, int arg2_ma33f25b0459ace04, int arg3_ma33f25b0459ace04) {
         return MovementFly.cost(
            arg0_ma33f25b0459ace04,
            arg1_ma33f25b0459ace04,
            arg2_ma33f25b0459ace04,
            arg3_ma33f25b0459ace04,
            arg1_ma33f25b0459ace04,
            arg2_ma33f25b0459ace04 - 1,
            arg3_ma33f25b0459ace04
         );
      }
   },
   FLY_NORTH(0, 0, -1) {
      @Override
      public Movement apply0(CalculationContext arg0_me74235e385952113, BetterBlockPos arg1_me74235e385952113) {
         return new MovementFly(arg0_me74235e385952113.getBaritone(), arg1_me74235e385952113, arg1_me74235e385952113.north());
      }

      @Override
      public double cost(CalculationContext arg0_m737b257a09edbd40, int arg1_m737b257a09edbd40, int arg2_m737b257a09edbd40, int arg3_m737b257a09edbd40) {
         return MovementFly.cost(
            arg0_m737b257a09edbd40,
            arg1_m737b257a09edbd40,
            arg2_m737b257a09edbd40,
            arg3_m737b257a09edbd40,
            arg1_m737b257a09edbd40,
            arg2_m737b257a09edbd40,
            arg3_m737b257a09edbd40 - 1
         );
      }
   },
   FLY_SOUTH(0, 0, 1) {
      @Override
      public Movement apply0(CalculationContext arg0_m79d558e8fe6e5419, BetterBlockPos arg1_m79d558e8fe6e5419) {
         return new MovementFly(arg0_m79d558e8fe6e5419.getBaritone(), arg1_m79d558e8fe6e5419, arg1_m79d558e8fe6e5419.south());
      }

      @Override
      public double cost(CalculationContext arg0_m2e118892c99dfa43, int arg1_m2e118892c99dfa43, int arg2_m2e118892c99dfa43, int arg3_m2e118892c99dfa43) {
         return MovementFly.cost(
            arg0_m2e118892c99dfa43,
            arg1_m2e118892c99dfa43,
            arg2_m2e118892c99dfa43,
            arg3_m2e118892c99dfa43,
            arg1_m2e118892c99dfa43,
            arg2_m2e118892c99dfa43,
            arg3_m2e118892c99dfa43 + 1
         );
      }
   },
   FLY_EAST(1, 0, 0) {
      @Override
      public Movement apply0(CalculationContext arg0_m650d3c59a6d8cc46, BetterBlockPos arg1_m650d3c59a6d8cc46) {
         return new MovementFly(arg0_m650d3c59a6d8cc46.getBaritone(), arg1_m650d3c59a6d8cc46, arg1_m650d3c59a6d8cc46.east());
      }

      @Override
      public double cost(CalculationContext arg0_m4cab990308d163da, int arg1_m4cab990308d163da, int arg2_m4cab990308d163da, int arg3_m4cab990308d163da) {
         return MovementFly.cost(
            arg0_m4cab990308d163da,
            arg1_m4cab990308d163da,
            arg2_m4cab990308d163da,
            arg3_m4cab990308d163da,
            arg1_m4cab990308d163da + 1,
            arg2_m4cab990308d163da,
            arg3_m4cab990308d163da
         );
      }
   },
   FLY_WEST(-1, 0, 0) {
      @Override
      public Movement apply0(CalculationContext arg0_m5c4c87dcc6306905, BetterBlockPos arg1_m5c4c87dcc6306905) {
         return new MovementFly(arg0_m5c4c87dcc6306905.getBaritone(), arg1_m5c4c87dcc6306905, arg1_m5c4c87dcc6306905.west());
      }

      @Override
      public double cost(CalculationContext arg0_mfd152ee4099b0dbe, int arg1_mfd152ee4099b0dbe, int arg2_mfd152ee4099b0dbe, int arg3_mfd152ee4099b0dbe) {
         return MovementFly.cost(
            arg0_mfd152ee4099b0dbe,
            arg1_mfd152ee4099b0dbe,
            arg2_mfd152ee4099b0dbe,
            arg3_mfd152ee4099b0dbe,
            arg1_mfd152ee4099b0dbe - 1,
            arg2_mfd152ee4099b0dbe,
            arg3_mfd152ee4099b0dbe
         );
      }
   };

   public final boolean dynamicXZ;
   public final boolean dynamicY;
   public final int xOffset;
   public final int yOffset;
   public final int zOffset;

   Moves(int arg2_m81ba5fc7effb171c, int arg3_m81ba5fc7effb171c, int arg4_m81ba5fc7effb171c, boolean arg5_m81ba5fc7effb171c, boolean arg6_m81ba5fc7effb171c) {
      this.xOffset = arg2_m81ba5fc7effb171c;
      this.yOffset = arg3_m81ba5fc7effb171c;
      this.zOffset = arg4_m81ba5fc7effb171c;
      this.dynamicXZ = arg5_m81ba5fc7effb171c;
      this.dynamicY = arg6_m81ba5fc7effb171c;
   }

   Moves(int arg2_m48734caf2f6893bb, int arg3_m48734caf2f6893bb, int arg4_m48734caf2f6893bb) {
      this(arg2_m48734caf2f6893bb, arg3_m48734caf2f6893bb, arg4_m48734caf2f6893bb, false, false);
   }

   public abstract Movement apply0(CalculationContext var1, BetterBlockPos var2);

   public void apply(
      CalculationContext arg0_m431d13637d954f95,
      int arg1_m431d13637d954f95,
      int arg2_m431d13637d954f95,
      int arg3_m431d13637d954f95,
      MutableMoveResult arg4_m431d13637d954f95
   ) {
      if (!this.dynamicXZ && !this.dynamicY) {
         arg4_m431d13637d954f95.x = arg1_m431d13637d954f95 + this.xOffset;
         arg4_m431d13637d954f95.y = arg2_m431d13637d954f95 + this.yOffset;
         arg4_m431d13637d954f95.z = arg3_m431d13637d954f95 + this.zOffset;
         arg4_m431d13637d954f95.cost = this.cost(arg0_m431d13637d954f95, arg1_m431d13637d954f95, arg2_m431d13637d954f95, arg3_m431d13637d954f95);
      } else {
         throw new UnsupportedOperationException("Movements with dynamic offset must override `apply`");
      }
   }

   public double cost(CalculationContext arg0_m76ba8251fb650c31, int arg1_m76ba8251fb650c31, int arg2_m76ba8251fb650c31, int arg3_m76ba8251fb650c31) {
      throw new UnsupportedOperationException("Movements must override `cost` or `apply`");
   }
}
