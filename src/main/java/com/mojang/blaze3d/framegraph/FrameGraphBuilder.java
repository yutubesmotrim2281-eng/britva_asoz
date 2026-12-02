package com.mojang.blaze3d.framegraph;

import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceHandle;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.blaze3d.resource.ResourceDescriptor;

@OnlyIn(Dist.CLIENT)
public class FrameGraphBuilder {
   private final List<FrameGraphBuilder.InternalVirtualResource<?>> internalResources = new ArrayList<>();
   private final List<FrameGraphBuilder.ExternalResource<?>> externalResources = new ArrayList<>();
   private final List<FrameGraphBuilder.Pass> passes = new ArrayList<>();

   public FramePass addPass(String arg0_m16727e517612b3fb) {
      FrameGraphBuilder.Pass local2_1_m16727e517612b3fb = new FrameGraphBuilder.Pass(this.passes.size(), arg0_m16727e517612b3fb);
      this.passes.add(local2_1_m16727e517612b3fb);
      return local2_1_m16727e517612b3fb;
   }

   private void discoverAllRequiredPasses(
      FrameGraphBuilder.Pass arg0_m4b48785786cfda9e, BitSet arg1_m4b48785786cfda9e, Deque<FrameGraphBuilder.Pass> arg2_m4b48785786cfda9e
   ) {
      arg2_m4b48785786cfda9e.add(arg0_m4b48785786cfda9e);

      while (!arg2_m4b48785786cfda9e.isEmpty()) {
         FrameGraphBuilder.Pass local4_2_m4b48785786cfda9e = arg2_m4b48785786cfda9e.poll();
         if (!arg1_m4b48785786cfda9e.get(local4_2_m4b48785786cfda9e.id)) {
            arg1_m4b48785786cfda9e.set(local4_2_m4b48785786cfda9e.id);

            for (int local5_3_m4b48785786cfda9e = local4_2_m4b48785786cfda9e.requiredPassIds.nextSetBit(0);
               local5_3_m4b48785786cfda9e >= 0;
               local5_3_m4b48785786cfda9e = local4_2_m4b48785786cfda9e.requiredPassIds.nextSetBit(local5_3_m4b48785786cfda9e + 1)
            ) {
               arg2_m4b48785786cfda9e.add(this.passes.get(local5_3_m4b48785786cfda9e));
            }
         }
      }
   }

   public <T> ResourceHandle<T> createInternal(String arg0_mbecdf1175214188e, com.mojang.blaze3d.resource.ResourceDescriptor<T> arg1_mbecdf1175214188e) {
      return this.createInternalResource(arg0_mbecdf1175214188e, arg1_mbecdf1175214188e, null).handle;
   }

   private void assignResourceLifetimes(Collection<FrameGraphBuilder.Pass> arg0_m3cb8593fb8c01db4) {
      FrameGraphBuilder.Pass[] local2_1_m3cb8593fb8c01db4 = new FrameGraphBuilder.Pass[this.internalResources.size()];

      for (FrameGraphBuilder.Pass local4_3_m3cb8593fb8c01db4 : arg0_m3cb8593fb8c01db4) {
         for (int local5_4_m3cb8593fb8c01db4 = local4_3_m3cb8593fb8c01db4.requiredResourceIds.nextSetBit(0);
            local5_4_m3cb8593fb8c01db4 >= 0;
            local5_4_m3cb8593fb8c01db4 = local4_3_m3cb8593fb8c01db4.requiredResourceIds.nextSetBit(local5_4_m3cb8593fb8c01db4 + 1)
         ) {
            FrameGraphBuilder.InternalVirtualResource<?> local6_5_m3cb8593fb8c01db4 = this.internalResources.get(local5_4_m3cb8593fb8c01db4);
            FrameGraphBuilder.Pass local7_6_m3cb8593fb8c01db4 = local2_1_m3cb8593fb8c01db4[local5_4_m3cb8593fb8c01db4];
            local2_1_m3cb8593fb8c01db4[local5_4_m3cb8593fb8c01db4] = local4_3_m3cb8593fb8c01db4;
            if (local7_6_m3cb8593fb8c01db4 == null) {
               local4_3_m3cb8593fb8c01db4.resourcesToAcquire.add(local6_5_m3cb8593fb8c01db4);
            } else {
               local7_6_m3cb8593fb8c01db4.resourcesToRelease.clear(local5_4_m3cb8593fb8c01db4);
            }

            local4_3_m3cb8593fb8c01db4.resourcesToRelease.set(local5_4_m3cb8593fb8c01db4);
         }
      }
   }

   public <T> ResourceHandle<T> importExternal(String arg0_mbc34c96ac06fecf6, T arg1_mbc34c96ac06fecf6) {
      FrameGraphBuilder.ExternalResource<T> local3_1_mbc34c96ac06fecf6 = new FrameGraphBuilder.ExternalResource<>(
         arg0_mbc34c96ac06fecf6, null, arg1_mbc34c96ac06fecf6
      );
      this.externalResources.add(local3_1_mbc34c96ac06fecf6);
      return local3_1_mbc34c96ac06fecf6.handle;
   }

   <T> FrameGraphBuilder.InternalVirtualResource<T> createInternalResource(
      String arg0_m5544853c1b038c32, com.mojang.blaze3d.resource.ResourceDescriptor<T> arg1_m5544853c1b038c32, @Nullable FrameGraphBuilder.Pass arg2_m5544853c1b038c32
   ) {
      int local4_1_m5544853c1b038c32 = this.internalResources.size();
      FrameGraphBuilder.InternalVirtualResource<T> local5_2_m5544853c1b038c32 = new FrameGraphBuilder.InternalVirtualResource<>(
         local4_1_m5544853c1b038c32, arg0_m5544853c1b038c32, arg2_m5544853c1b038c32, arg1_m5544853c1b038c32
      );
      this.internalResources.add(local5_2_m5544853c1b038c32);
      return local5_2_m5544853c1b038c32;
   }

   public void execute(GraphicsResourceAllocator arg0_mee7bbc3dd9db785a) {
      this.execute(arg0_mee7bbc3dd9db785a, FrameGraphBuilder.Inspector.NONE);
   }

   private BitSet identifyPassesToKeep() {
      Deque<FrameGraphBuilder.Pass> local1_1_m7481e1a7c759e87e = new ArrayDeque<>(this.passes.size());
      BitSet local2_2_m7481e1a7c759e87e = new BitSet(this.passes.size());

      for (FrameGraphBuilder.VirtualResource<?> local4_4_m7481e1a7c759e87e : this.externalResources) {
         FrameGraphBuilder.Pass local5_5_m7481e1a7c759e87e = local4_4_m7481e1a7c759e87e.handle.createdBy;
         if (local5_5_m7481e1a7c759e87e != null) {
            this.discoverAllRequiredPasses(local5_5_m7481e1a7c759e87e, local2_2_m7481e1a7c759e87e, local1_1_m7481e1a7c759e87e);
         }
      }

      for (FrameGraphBuilder.Pass local4_9_m7481e1a7c759e87e : this.passes) {
         if (local4_9_m7481e1a7c759e87e.disableCulling) {
            this.discoverAllRequiredPasses(local4_9_m7481e1a7c759e87e, local2_2_m7481e1a7c759e87e, local1_1_m7481e1a7c759e87e);
         }
      }

      return local2_2_m7481e1a7c759e87e;
   }

   private void resolvePassOrder(
      FrameGraphBuilder.Pass arg0_m650d055dd56767b2,
      BitSet arg1_m650d055dd56767b2,
      BitSet arg2_m650d055dd56767b2,
      List<FrameGraphBuilder.Pass> arg3_m650d055dd56767b2
   ) {
      if (arg2_m650d055dd56767b2.get(arg0_m650d055dd56767b2.id)) {
         String local5_1_m650d055dd56767b2 = arg2_m650d055dd56767b2.stream()
            .mapToObj(arg0_m726674e2846a0cb1 -> this.passes.get(arg0_m726674e2846a0cb1).name)
            .collect(Collectors.joining(", "));
         throw new IllegalStateException("Frame graph cycle detected between " + local5_1_m650d055dd56767b2);
      }

      if (arg1_m650d055dd56767b2.get(arg0_m650d055dd56767b2.id)) {
         arg2_m650d055dd56767b2.set(arg0_m650d055dd56767b2.id);
         arg1_m650d055dd56767b2.clear(arg0_m650d055dd56767b2.id);

         for (int local5_3_m650d055dd56767b2 = arg0_m650d055dd56767b2.requiredPassIds.nextSetBit(0);
            local5_3_m650d055dd56767b2 >= 0;
            local5_3_m650d055dd56767b2 = arg0_m650d055dd56767b2.requiredPassIds.nextSetBit(local5_3_m650d055dd56767b2 + 1)
         ) {
            this.resolvePassOrder(this.passes.get(local5_3_m650d055dd56767b2), arg1_m650d055dd56767b2, arg2_m650d055dd56767b2, arg3_m650d055dd56767b2);
         }

         for (FrameGraphBuilder.Handle<?> local6_6_m650d055dd56767b2 : arg0_m650d055dd56767b2.writesFrom) {
            for (int local7_7_m650d055dd56767b2 = local6_6_m650d055dd56767b2.readBy.nextSetBit(0);
               local7_7_m650d055dd56767b2 >= 0;
               local7_7_m650d055dd56767b2 = local6_6_m650d055dd56767b2.readBy.nextSetBit(local7_7_m650d055dd56767b2 + 1)
            ) {
               if (local7_7_m650d055dd56767b2 != arg0_m650d055dd56767b2.id) {
                  this.resolvePassOrder(this.passes.get(local7_7_m650d055dd56767b2), arg1_m650d055dd56767b2, arg2_m650d055dd56767b2, arg3_m650d055dd56767b2);
               }
            }
         }

         arg3_m650d055dd56767b2.add(arg0_m650d055dd56767b2);
         arg2_m650d055dd56767b2.clear(arg0_m650d055dd56767b2.id);
      }
   }

   public void execute(GraphicsResourceAllocator arg0_mcc1e3220e69026bf, FrameGraphBuilder.Inspector arg1_mcc1e3220e69026bf) {
      BitSet local3_1_mcc1e3220e69026bf = this.identifyPassesToKeep();
      List<FrameGraphBuilder.Pass> local4_2_mcc1e3220e69026bf = new ArrayList<>(local3_1_mcc1e3220e69026bf.cardinality());
      BitSet local5_3_mcc1e3220e69026bf = new BitSet(this.passes.size());

      for (FrameGraphBuilder.Pass local7_5_mcc1e3220e69026bf : this.passes) {
         this.resolvePassOrder(local7_5_mcc1e3220e69026bf, local3_1_mcc1e3220e69026bf, local5_3_mcc1e3220e69026bf, local4_2_mcc1e3220e69026bf);
      }

      this.assignResourceLifetimes(local4_2_mcc1e3220e69026bf);

      for (FrameGraphBuilder.Pass local7_9_mcc1e3220e69026bf : local4_2_mcc1e3220e69026bf) {
         for (FrameGraphBuilder.InternalVirtualResource<?> local9_11_mcc1e3220e69026bf : local7_9_mcc1e3220e69026bf.resourcesToAcquire) {
            arg1_mcc1e3220e69026bf.acquireResource(local9_11_mcc1e3220e69026bf.name);
            local9_11_mcc1e3220e69026bf.acquire(arg0_mcc1e3220e69026bf);
         }

         arg1_mcc1e3220e69026bf.beforeExecutePass(local7_9_mcc1e3220e69026bf.name);
         local7_9_mcc1e3220e69026bf.task.run();
         arg1_mcc1e3220e69026bf.afterExecutePass(local7_9_mcc1e3220e69026bf.name);

         for (int local8_14_mcc1e3220e69026bf = local7_9_mcc1e3220e69026bf.resourcesToRelease.nextSetBit(0);
            local8_14_mcc1e3220e69026bf >= 0;
            local8_14_mcc1e3220e69026bf = local7_9_mcc1e3220e69026bf.resourcesToRelease.nextSetBit(local8_14_mcc1e3220e69026bf + 1)
         ) {
            FrameGraphBuilder.InternalVirtualResource<?> local9_15_mcc1e3220e69026bf = this.internalResources.get(local8_14_mcc1e3220e69026bf);
            arg1_mcc1e3220e69026bf.releaseResource(local9_15_mcc1e3220e69026bf.name);
            local9_15_mcc1e3220e69026bf.release(arg0_mcc1e3220e69026bf);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class ExternalResource<T> extends FrameGraphBuilder.VirtualResource<T> {
      private final T resource;

      public ExternalResource(String arg0_m68c80754917e8e11, @Nullable FrameGraphBuilder.Pass arg1_m68c80754917e8e11, T arg2_m68c80754917e8e11) {
         super(arg0_m68c80754917e8e11, arg1_m68c80754917e8e11);
         this.resource = arg2_m68c80754917e8e11;
      }

      @Override
      public T get() {
         return this.resource;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class Handle<T> implements ResourceHandle<T> {
      final FrameGraphBuilder.VirtualResource<T> holder;
      private final int version;
      @Nullable
      final FrameGraphBuilder.Pass createdBy;
      final BitSet readBy = new BitSet();
      @Nullable
      private FrameGraphBuilder.Handle<T> aliasedBy;

      FrameGraphBuilder.Handle<T> writeAndAlias(FrameGraphBuilder.Pass arg0_m08535789ba27b0e9) {
         if (this.holder.handle != this) {
            throw new IllegalStateException("Handle " + this + " is no longer valid, as its contents were moved into " + this.aliasedBy);
         }

         FrameGraphBuilder.Handle<T> local2_2_m08535789ba27b0e9 = new FrameGraphBuilder.Handle<>(this.holder, this.version + 1, arg0_m08535789ba27b0e9);
         this.holder.handle = local2_2_m08535789ba27b0e9;
         this.aliasedBy = local2_2_m08535789ba27b0e9;
         return local2_2_m08535789ba27b0e9;
      }

      Handle(FrameGraphBuilder.VirtualResource<T> arg0_m759be713c68abea5, int arg1_m759be713c68abea5, @Nullable FrameGraphBuilder.Pass arg2_m759be713c68abea5) {
         this.holder = arg0_m759be713c68abea5;
         this.version = arg1_m759be713c68abea5;
         this.createdBy = arg2_m759be713c68abea5;
      }

      @Override
      public T get() {
         return this.holder.get();
      }

      @Override
      public String toString() {
         return this.createdBy != null ? this.holder + "#" + this.version + " (from " + this.createdBy + ")" : this.holder + "#" + this.version;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface Inspector {
      FrameGraphBuilder.Inspector NONE = new FrameGraphBuilder.Inspector() {};

      default void acquireResource(String arg0_ma2445f8386dc25f5) {
      }

      default void beforeExecutePass(String arg0_mfb0721c55203ce19) {
      }

      default void afterExecutePass(String arg0_m776007de1f798069) {
      }

      default void releaseResource(String arg0_m383fd58761afa817) {
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class InternalVirtualResource<T> extends FrameGraphBuilder.VirtualResource<T> {
      final int id;
      private final com.mojang.blaze3d.resource.ResourceDescriptor<T> descriptor;
      @Nullable
      private T physicalResource;

      public void acquire(GraphicsResourceAllocator arg0_m99d0e431e7608ba4) {
         if (this.physicalResource != null) {
            throw new IllegalStateException("Tried to acquire physical resource, but it was already assigned");
         }

         this.physicalResource = arg0_m99d0e431e7608ba4.acquire(this.descriptor);
      }

      @Override
      public T get() {
         return Objects.requireNonNull(this.physicalResource, "Resource is not currently available");
      }

      public InternalVirtualResource(
         int arg0_meb8b4a46f1878cff,
         String arg1_meb8b4a46f1878cff,
         @Nullable FrameGraphBuilder.Pass arg2_meb8b4a46f1878cff,
         com.mojang.blaze3d.resource.ResourceDescriptor<T> arg3_meb8b4a46f1878cff
      ) {
         super(arg1_meb8b4a46f1878cff, arg2_meb8b4a46f1878cff);
         this.id = arg0_meb8b4a46f1878cff;
         this.descriptor = arg3_meb8b4a46f1878cff;
      }

      public void release(GraphicsResourceAllocator arg0_m11a360fdcde1f9de) {
         if (this.physicalResource == null) {
            throw new IllegalStateException("Tried to release physical resource that was not allocated");
         }

         arg0_m11a360fdcde1f9de.release(this.descriptor, this.physicalResource);
         this.physicalResource = null;
      }
   }

   @OnlyIn(Dist.CLIENT)
   class Pass implements FramePass {
      final int id;
      final String name;
      final List<FrameGraphBuilder.Handle<?>> writesFrom = new ArrayList<>();
      final BitSet requiredResourceIds = new BitSet();
      final BitSet requiredPassIds = new BitSet();
      Runnable task = () -> {};
      final List<FrameGraphBuilder.InternalVirtualResource<?>> resourcesToAcquire = new ArrayList<>();
      final BitSet resourcesToRelease = new BitSet();
      boolean disableCulling;

      @Override
      public void executes(Runnable arg0_m3e38d3df24f987d9) {
         this.task = arg0_m3e38d3df24f987d9;
      }

      private <T> FrameGraphBuilder.Handle<T> _readsAndWrites(FrameGraphBuilder.Handle<T> arg0_m955490cff951a801) {
         this.writesFrom.add(arg0_m955490cff951a801);
         this._reads(arg0_m955490cff951a801);
         return arg0_m955490cff951a801.writeAndAlias(this);
      }

      @Override
      public String toString() {
         return this.name;
      }

      @Override
      public void disableCulling() {
         this.disableCulling = true;
      }

      private void markPassRequired(FrameGraphBuilder.Pass arg0_m25c2fce80586575b) {
         this.requiredPassIds.set(arg0_m25c2fce80586575b.id);
      }

      private <T> void _reads(FrameGraphBuilder.Handle<T> arg0_m2447c57d6b639b5a) {
         this.markResourceRequired(arg0_m2447c57d6b639b5a);
         if (arg0_m2447c57d6b639b5a.createdBy != null) {
            this.markPassRequired(arg0_m2447c57d6b639b5a.createdBy);
         }

         arg0_m2447c57d6b639b5a.readBy.set(this.id);
      }

      @Override
      public <T> ResourceHandle<T> readsAndWrites(ResourceHandle<T> arg0_m602d1f5e3c93fd7b) {
         return this._readsAndWrites((FrameGraphBuilder.Handle<T>)arg0_m602d1f5e3c93fd7b);
      }

      public Pass(int arg1_m684f59019264c3ff, String arg2_m684f59019264c3ff) {
         this.id = arg1_m684f59019264c3ff;
         this.name = arg2_m684f59019264c3ff;
      }

      private <T> void markResourceRequired(FrameGraphBuilder.Handle<T> arg0_mb0732831b7f97287) {
         if (arg0_mb0732831b7f97287.holder instanceof FrameGraphBuilder.InternalVirtualResource<?> local2_1_mb0732831b7f97287) {
            this.requiredResourceIds.set(local2_1_mb0732831b7f97287.id);
         }
      }

      @Override
      public <T> ResourceHandle<T> createsInternal(String arg0_ma51832d8c4969f70, com.mojang.blaze3d.resource.ResourceDescriptor<T> arg1_ma51832d8c4969f70) {
         FrameGraphBuilder.InternalVirtualResource<T> local3_1_ma51832d8c4969f70 = FrameGraphBuilder.this.createInternalResource(
            arg0_ma51832d8c4969f70, arg1_ma51832d8c4969f70, this
         );
         this.requiredResourceIds.set(local3_1_ma51832d8c4969f70.id);
         return local3_1_ma51832d8c4969f70.handle;
      }

      @Override
      public <T> void reads(ResourceHandle<T> arg0_m782746e86510b750) {
         this._reads((FrameGraphBuilder.Handle<T>)arg0_m782746e86510b750);
      }

      @Override
      public void requires(FramePass arg0_m378c7bf00272ad34) {
         this.requiredPassIds.set(((FrameGraphBuilder.Pass)arg0_m378c7bf00272ad34).id);
      }
   }

   @OnlyIn(Dist.CLIENT)
   abstract static class VirtualResource<T> {
      public final String name;
      public FrameGraphBuilder.Handle<T> handle;

      public abstract T get();

      @Override
      public String toString() {
         return this.name;
      }

      public VirtualResource(String arg0_mf5baaefdc69f8c9d, @Nullable FrameGraphBuilder.Pass arg1_mf5baaefdc69f8c9d) {
         this.name = arg0_mf5baaefdc69f8c9d;
         this.handle = new FrameGraphBuilder.Handle<>(this, 0, arg1_mf5baaefdc69f8c9d);
      }
   }
}
