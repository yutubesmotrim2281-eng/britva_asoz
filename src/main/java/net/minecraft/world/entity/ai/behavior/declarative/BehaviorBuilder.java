package net.minecraft.world.entity.ai.behavior.declarative;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.Const;
import com.mojang.datafixers.kinds.IdF;
import com.mojang.datafixers.kinds.K1;
import com.mojang.datafixers.kinds.OptionalBox;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Unit;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class BehaviorBuilder<E extends LivingEntity, M> implements App<BehaviorBuilder.Mu<E>, M> {
   private final BehaviorBuilder.TriggerWithResult<E, M> trigger;

   static <E extends LivingEntity, M> BehaviorBuilder<E, M> create(BehaviorBuilder.TriggerWithResult<E, M> arg0_ma5be1f69904a8135) {
      return new BehaviorBuilder<>(arg0_ma5be1f69904a8135);
   }

   public static <E extends LivingEntity, M> BehaviorBuilder<E, M> unbox(App<BehaviorBuilder.Mu<E>, M> arg0_m1984a5689bb4e4c4) {
      return (BehaviorBuilder<E, M>)arg0_m1984a5689bb4e4c4;
   }

   public static <E extends LivingEntity> OneShot<E> sequence(Trigger<? super E> arg0_ma956501eb5fd9f7b, Trigger<? super E> arg1_ma956501eb5fd9f7b) {
      return create(
         arg2_m8193a6fe37d10773 -> arg2_m8193a6fe37d10773.group(arg2_m8193a6fe37d10773.ifTriggered(arg0_ma956501eb5fd9f7b))
            .apply(arg2_m8193a6fe37d10773, arg1_mc58d1a78ea6397fc -> arg1_ma956501eb5fd9f7b::trigger)
      );
   }

   public static <E extends LivingEntity> OneShot<E> create(
      Function<BehaviorBuilder.Instance<E>, ? extends App<BehaviorBuilder.Mu<E>, Trigger<E>>> arg0_mb950cd99f7aef95e
   ) {
      final BehaviorBuilder.TriggerWithResult<E, Trigger<E>> local1_1_mb950cd99f7aef95e = get(
         (App<BehaviorBuilder.Mu<E>, Trigger<E>>)arg0_mb950cd99f7aef95e.apply(instance())
      );
      return new OneShot<E>() {
         @Override
         public String toString() {
            return this.debugString();
         }

         @Override
         public boolean trigger(ServerLevel arg0_m9dd0d19a07f67f42, E arg1_m9dd0d19a07f67f42, long arg2_m9dd0d19a07f67f42) {
            Trigger<E> local5_1_m9dd0d19a07f67f42 = local1_1_mb950cd99f7aef95e.tryTrigger(
               arg0_m9dd0d19a07f67f42, arg1_m9dd0d19a07f67f42, arg2_m9dd0d19a07f67f42
            );
            return local5_1_m9dd0d19a07f67f42 == null
               ? false
               : local5_1_m9dd0d19a07f67f42.trigger(arg0_m9dd0d19a07f67f42, arg1_m9dd0d19a07f67f42, arg2_m9dd0d19a07f67f42);
         }

         @Override
         public String debugString() {
            return "OneShot[" + local1_1_mb950cd99f7aef95e.debugString() + "]";
         }
      };
   }

   static <E extends LivingEntity, M> BehaviorBuilder.TriggerWithResult<E, M> get(App<BehaviorBuilder.Mu<E>, M> arg0_m8a3f2919ff637938) {
      return unbox(arg0_m8a3f2919ff637938).trigger;
   }

   public static <E extends LivingEntity> OneShot<E> triggerIf(Predicate<E> arg0_ma6e40dcc205a567f) {
      return create(
         arg1_m2a6c66e51ec94dbc -> arg1_m2a6c66e51ec94dbc.point(
            (arg1_m4e47fc5811e23a17, arg2_m4e47fc5811e23a17, arg3_m4e47fc5811e23a17) -> arg0_ma6e40dcc205a567f.test(arg2_m4e47fc5811e23a17)
         )
      );
   }

   public static <E extends LivingEntity> BehaviorBuilder.Instance<E> instance() {
      return new BehaviorBuilder.Instance<>();
   }

   public static <E extends LivingEntity> OneShot<E> triggerIf(BiPredicate<ServerLevel, E> arg0_m47b252845edf9aba) {
      return create(
         arg1_mc158179b783411ab -> arg1_mc158179b783411ab.point(
            (arg1_m541c41ea8880be2f, arg2_m541c41ea8880be2f, arg3_m541c41ea8880be2f) -> arg0_m47b252845edf9aba.test(
               arg1_m541c41ea8880be2f, arg2_m541c41ea8880be2f
            )
         )
      );
   }

   BehaviorBuilder(BehaviorBuilder.TriggerWithResult<E, M> arg0_mcc39a87621cd9dff) {
      this.trigger = arg0_mcc39a87621cd9dff;
   }

   public static <E extends LivingEntity> OneShot<E> triggerIf(Predicate<E> arg0_m52a1aeb4aacd3620, OneShot<? super E> arg1_m52a1aeb4aacd3620) {
      return sequence(triggerIf(arg0_m52a1aeb4aacd3620), arg1_m52a1aeb4aacd3620);
   }

   static final class Constant<E extends LivingEntity, A> extends BehaviorBuilder<E, A> {
      Constant(final A var1, final Supplier<String> var2) {
         super(new BehaviorBuilder.TriggerWithResult<E, A>() {
            @Override
            public String debugString() {
               return (String)var2.get();
            }

            @Override
            public A tryTrigger(ServerLevel arg0_m97d8e3952b5a7dd7, E arg1_m97d8e3952b5a7dd7, long arg2_m97d8e3952b5a7dd7) {
               return (A)var1;
            }

            @Override
            public String toString() {
               return this.debugString();
            }
         });
      }

      Constant(A var1) {
         this((A)var1, () -> "C[" + var1 + "]");
      }
   }

   public static final class Instance<E extends LivingEntity> implements Applicative<BehaviorBuilder.Mu<E>, BehaviorBuilder.Instance.Mu<E>> {
      public <Value> BehaviorBuilder<E, MemoryAccessor<IdF.Mu, Value>> present(MemoryModuleType<Value> var1) {
         return new BehaviorBuilder.PureMemory<>(new MemoryCondition.Present<>(var1));
      }

      public <Value> BehaviorBuilder<E, MemoryAccessor<Const.Mu<Unit>, Value>> absent(MemoryModuleType<Value> var1) {
         return new BehaviorBuilder.PureMemory<>(new MemoryCondition.Absent<>(var1));
      }

      public <Value> Value get(MemoryAccessor<IdF.Mu, Value> var1) {
         return IdF.get(var1.value());
      }

      public BehaviorBuilder<E, Unit> ifTriggered(Trigger<? super E> var1) {
         return new BehaviorBuilder.TriggerWrapper<>(var1);
      }

      public <T1, T2, T3, T4, R> BehaviorBuilder<E, R> ap4(
         App<BehaviorBuilder.Mu<E>, Function4<T1, T2, T3, T4, R>> var1,
         App<BehaviorBuilder.Mu<E>, T1> var2,
         App<BehaviorBuilder.Mu<E>, T2> var3,
         App<BehaviorBuilder.Mu<E>, T3> var4,
         App<BehaviorBuilder.Mu<E>, T4> var5
      ) {
         final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,T1> var6 = BehaviorBuilder.get(var2);
         final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,T2> var7 = BehaviorBuilder.get(var3);
         final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,T3> var8 = BehaviorBuilder.get(var4);
         final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,T4> var9 = BehaviorBuilder.get(var5);
         final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,com.mojang.datafixers.util.Function4<T1,T2,T3,T4,R>> var10 = BehaviorBuilder.get(var1);
         return BehaviorBuilder.create(
            new BehaviorBuilder.TriggerWithResult<E, R>() {
               @Override
               public String toString() {
                  return this.debugString();
               }

               @Override
               public String debugString() {
                  return var10.debugString()
                     + " * "
                     + var6.debugString()
                     + " * "
                     + var7.debugString()
                     + " * "
                     + var8.debugString()
                     + " * "
                     + var9.debugString();
               }

               @Override
               public R tryTrigger(ServerLevel arg0_m65298c2a84f034bf, E arg1_m65298c2a84f034bf, long arg2_m65298c2a84f034bf) {
                  T1 local5_1_m65298c2a84f034bf = (T1)var6.tryTrigger(arg0_m65298c2a84f034bf, arg1_m65298c2a84f034bf, arg2_m65298c2a84f034bf);
                  if (local5_1_m65298c2a84f034bf == null) {
                     return null;
                  }

                  T2 local6_3_m65298c2a84f034bf = (T2)var7.tryTrigger(arg0_m65298c2a84f034bf, arg1_m65298c2a84f034bf, arg2_m65298c2a84f034bf);
                  if (local6_3_m65298c2a84f034bf == null) {
                     return null;
                  }

                  T3 local7_5_m65298c2a84f034bf = (T3)var8.tryTrigger(arg0_m65298c2a84f034bf, arg1_m65298c2a84f034bf, arg2_m65298c2a84f034bf);
                  if (local7_5_m65298c2a84f034bf == null) {
                     return null;
                  }

                  T4 local8_7_m65298c2a84f034bf = (T4)var9.tryTrigger(arg0_m65298c2a84f034bf, arg1_m65298c2a84f034bf, arg2_m65298c2a84f034bf);
                  if (local8_7_m65298c2a84f034bf == null) {
                     return null;
                  }

                  Function4<T1, T2, T3, T4, R> local9_9_m65298c2a84f034bf = (Function4<T1, T2, T3, T4, R>)var10.tryTrigger(
                     arg0_m65298c2a84f034bf, arg1_m65298c2a84f034bf, arg2_m65298c2a84f034bf
                  );
                  return local9_9_m65298c2a84f034bf == null
                     ? null
                     : local9_9_m65298c2a84f034bf.apply(
                        local5_1_m65298c2a84f034bf, local6_3_m65298c2a84f034bf, local7_5_m65298c2a84f034bf, local8_7_m65298c2a84f034bf
                     );
               }
            }
         );
      }

      public <T, R> BehaviorBuilder<E, R> map(final Function<? super T, ? extends R> var1, App<BehaviorBuilder.Mu<E>, T> var2) {
         final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,T> var3 = BehaviorBuilder.get(var2);
         return BehaviorBuilder.create(new BehaviorBuilder.TriggerWithResult<E, R>() {
            @Override
            public String debugString() {
               return var3.debugString() + ".map[" + var1 + "]";
            }

            @Override
            public R tryTrigger(ServerLevel arg0_mfecf0597b033406d, E arg1_mfecf0597b033406d, long arg2_mfecf0597b033406d) {
               T local5_1_mfecf0597b033406d = (T)var3.tryTrigger(arg0_mfecf0597b033406d, arg1_mfecf0597b033406d, arg2_mfecf0597b033406d);
               return (R)(local5_1_mfecf0597b033406d == null ? null : var1.apply(local5_1_mfecf0597b033406d));
            }

            @Override
            public String toString() {
               return this.debugString();
            }
         });
      }

      public <Value> BehaviorBuilder<E, MemoryAccessor<OptionalBox.Mu, Value>> registered(MemoryModuleType<Value> var1) {
         return new BehaviorBuilder.PureMemory<>(new MemoryCondition.Registered<>(var1));
      }

      @Override
      public <A, R> Function<App<BehaviorBuilder.Mu<E>, A>, App<BehaviorBuilder.Mu<E>, R>> lift1(App<BehaviorBuilder.Mu<E>, Function<A, R>> var1) {
         return var2 -> {
            final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,A> var3 = BehaviorBuilder.get(var2);
            final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,java.util.function.Function<A,R>> var4 = BehaviorBuilder.get(var1);
            return BehaviorBuilder.create(
               new BehaviorBuilder.TriggerWithResult<E, R>() {
                  @Override
                  public String debugString() {
                     return var4.debugString() + " * " + var3.debugString();
                  }

                  @Override
                  public String toString() {
                     return this.debugString();
                  }

                  @Override
                  public R tryTrigger(ServerLevel arg0_m9dbb0ecd486908a1, E arg1_m9dbb0ecd486908a1, long arg2_m9dbb0ecd486908a1) {
                     A local5_1_m9dbb0ecd486908a1 = (A)var3.tryTrigger(arg0_m9dbb0ecd486908a1, arg1_m9dbb0ecd486908a1, arg2_m9dbb0ecd486908a1);
                     if (local5_1_m9dbb0ecd486908a1 == null) {
                        return null;
                     }

                     Function<A, R> local6_3_m9dbb0ecd486908a1 = (Function<A, R>)var4.tryTrigger(
                        arg0_m9dbb0ecd486908a1, arg1_m9dbb0ecd486908a1, arg2_m9dbb0ecd486908a1
                     );
                     return (R)(local6_3_m9dbb0ecd486908a1 == null ? null : local6_3_m9dbb0ecd486908a1.apply(local5_1_m9dbb0ecd486908a1));
                  }
               }
            );
         };
      }

      public <A> BehaviorBuilder<E, A> point(Supplier<String> var1, A var2) {
         return new BehaviorBuilder.Constant<>((A)var2, var1);
      }

      public <Value> Optional<Value> tryGet(MemoryAccessor<OptionalBox.Mu, Value> var1) {
         return OptionalBox.unbox(var1.value());
      }

      public <A, B, R> BehaviorBuilder<E, R> ap2(
         App<BehaviorBuilder.Mu<E>, BiFunction<A, B, R>> var1, App<BehaviorBuilder.Mu<E>, A> var2, App<BehaviorBuilder.Mu<E>, B> var3
      ) {
         final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,A> var4 = BehaviorBuilder.get(var2);
         final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,B> var5 = BehaviorBuilder.get(var3);
         final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,java.util.function.BiFunction<A,B,R>> var6 = BehaviorBuilder.get(var1);
         return BehaviorBuilder.create(
            new BehaviorBuilder.TriggerWithResult<E, R>() {
               @Override
               public String debugString() {
                  return var6.debugString() + " * " + var4.debugString() + " * " + var5.debugString();
               }

               @Override
               public String toString() {
                  return this.debugString();
               }

               @Override
               public R tryTrigger(ServerLevel arg0_m6b22fae22ec425ec, E arg1_m6b22fae22ec425ec, long arg2_m6b22fae22ec425ec) {
                  A local5_1_m6b22fae22ec425ec = (A)var4.tryTrigger(arg0_m6b22fae22ec425ec, arg1_m6b22fae22ec425ec, arg2_m6b22fae22ec425ec);
                  if (local5_1_m6b22fae22ec425ec == null) {
                     return null;
                  }

                  B local6_3_m6b22fae22ec425ec = (B)var5.tryTrigger(arg0_m6b22fae22ec425ec, arg1_m6b22fae22ec425ec, arg2_m6b22fae22ec425ec);
                  if (local6_3_m6b22fae22ec425ec == null) {
                     return null;
                  }

                  BiFunction<A, B, R> local7_5_m6b22fae22ec425ec = (BiFunction<A, B, R>)var6.tryTrigger(
                     arg0_m6b22fae22ec425ec, arg1_m6b22fae22ec425ec, arg2_m6b22fae22ec425ec
                  );
                  return local7_5_m6b22fae22ec425ec == null ? null : local7_5_m6b22fae22ec425ec.apply(local5_1_m6b22fae22ec425ec, local6_3_m6b22fae22ec425ec);
               }
            }
         );
      }

      public <A> BehaviorBuilder<E, A> point(A var1) {
         return new BehaviorBuilder.Constant<>((A)var1);
      }

      public <T1, T2, T3, R> BehaviorBuilder<E, R> ap3(
         App<BehaviorBuilder.Mu<E>, Function3<T1, T2, T3, R>> var1,
         App<BehaviorBuilder.Mu<E>, T1> var2,
         App<BehaviorBuilder.Mu<E>, T2> var3,
         App<BehaviorBuilder.Mu<E>, T3> var4
      ) {
         final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,T1> var5 = BehaviorBuilder.get(var2);
         final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,T2> var6 = BehaviorBuilder.get(var3);
         final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,T3> var7 = BehaviorBuilder.get(var4);
         final net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder.TriggerWithResult<E,com.mojang.datafixers.util.Function3<T1,T2,T3,R>> var8 = BehaviorBuilder.get(var1);
         return BehaviorBuilder.create(
            new BehaviorBuilder.TriggerWithResult<E, R>() {
               @Override
               public String toString() {
                  return this.debugString();
               }

               @Override
               public String debugString() {
                  return var8.debugString() + " * " + var5.debugString() + " * " + var6.debugString() + " * " + var7.debugString();
               }

               @Override
               public R tryTrigger(ServerLevel arg0_m0c5dfaac4a1435a0, E arg1_m0c5dfaac4a1435a0, long arg2_m0c5dfaac4a1435a0) {
                  T1 local5_1_m0c5dfaac4a1435a0 = (T1)var5.tryTrigger(arg0_m0c5dfaac4a1435a0, arg1_m0c5dfaac4a1435a0, arg2_m0c5dfaac4a1435a0);
                  if (local5_1_m0c5dfaac4a1435a0 == null) {
                     return null;
                  }

                  T2 local6_3_m0c5dfaac4a1435a0 = (T2)var6.tryTrigger(arg0_m0c5dfaac4a1435a0, arg1_m0c5dfaac4a1435a0, arg2_m0c5dfaac4a1435a0);
                  if (local6_3_m0c5dfaac4a1435a0 == null) {
                     return null;
                  }

                  T3 local7_5_m0c5dfaac4a1435a0 = (T3)var7.tryTrigger(arg0_m0c5dfaac4a1435a0, arg1_m0c5dfaac4a1435a0, arg2_m0c5dfaac4a1435a0);
                  if (local7_5_m0c5dfaac4a1435a0 == null) {
                     return null;
                  }

                  Function3<T1, T2, T3, R> local8_7_m0c5dfaac4a1435a0 = (Function3<T1, T2, T3, R>)var8.tryTrigger(
                     arg0_m0c5dfaac4a1435a0, arg1_m0c5dfaac4a1435a0, arg2_m0c5dfaac4a1435a0
                  );
                  return local8_7_m0c5dfaac4a1435a0 == null
                     ? null
                     : local8_7_m0c5dfaac4a1435a0.apply(local5_1_m0c5dfaac4a1435a0, local6_3_m0c5dfaac4a1435a0, local7_5_m0c5dfaac4a1435a0);
               }
            }
         );
      }

      static final class Mu<E extends LivingEntity> implements Applicative.Mu {
         private Mu() {
         }
      }
   }

   public static final class Mu<E extends LivingEntity> implements K1 {
   }

   static final class PureMemory<E extends LivingEntity, F extends K1, Value> extends BehaviorBuilder<E, MemoryAccessor<F, Value>> {
      PureMemory(final MemoryCondition<F, Value> var1) {
         super(new BehaviorBuilder.TriggerWithResult<E, MemoryAccessor<F, Value>>() {
            @Override
            public String debugString() {
               return "M[" + var1 + "]";
            }

            @Override
            public String toString() {
               return this.debugString();
            }

            public MemoryAccessor<F, Value> tryTrigger(ServerLevel arg0_m0afe6549e706f994, E arg1_m0afe6549e706f994, long arg2_m0afe6549e706f994) {
               Brain<?> local5_1_m0afe6549e706f994 = arg1_m0afe6549e706f994.getBrain();
               Optional<Value> local6_2_m0afe6549e706f994 = local5_1_m0afe6549e706f994.getMemoryInternal(var1.memory());
               return local6_2_m0afe6549e706f994 == null ? null : var1.createAccessor(local5_1_m0afe6549e706f994, local6_2_m0afe6549e706f994);
            }
         });
      }
   }

   interface TriggerWithResult<E extends LivingEntity, R> {
      String debugString();

      @Nullable
      R tryTrigger(ServerLevel var1, E var2, long var3);
   }

   static final class TriggerWrapper<E extends LivingEntity> extends BehaviorBuilder<E, Unit> {
      TriggerWrapper(final Trigger<? super E> var1) {
         super(new BehaviorBuilder.TriggerWithResult<E, Unit>() {
            @Override
            public String debugString() {
               return "T[" + var1 + "]";
            }

            @Nullable
            public Unit tryTrigger(ServerLevel arg0_m9f3dac76bb6601fe, E arg1_m9f3dac76bb6601fe, long arg2_m9f3dac76bb6601fe) {
               return var1.trigger(arg0_m9f3dac76bb6601fe, arg1_m9f3dac76bb6601fe, arg2_m9f3dac76bb6601fe) ? Unit.INSTANCE : null;
            }
         });
      }
   }
}
