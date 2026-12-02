package net.minecraft.util.monitoring.jmx;

import com.mojang.logging.LogUtils;
import java.lang.management.ManagementFactory;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import javax.management.Attribute;
import javax.management.AttributeList;
import javax.management.DynamicMBean;
import javax.management.InstanceAlreadyExistsException;
import javax.management.MBeanAttributeInfo;
import javax.management.MBeanInfo;
import javax.management.MBeanNotificationInfo;
import javax.management.MBeanRegistrationException;
import javax.management.MalformedObjectNameException;
import javax.management.NotCompliantMBeanException;
import javax.management.ObjectName;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;

public final class MinecraftServerStatistics implements DynamicMBean {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final MinecraftServer server;
   private final MBeanInfo mBeanInfo;
   private final Map<String, MinecraftServerStatistics.AttributeDescription> attributeDescriptionByName = Stream.of(
         new MinecraftServerStatistics.AttributeDescription("tickTimes", this::getTickTimes, "Historical tick times (ms)", long[].class),
         new MinecraftServerStatistics.AttributeDescription("averageTickTime", this::getAverageTickTime, "Current average tick time (ms)", long.class)
      )
      .collect(Collectors.toMap(arg0_m9e0a288afd4ba0eb -> arg0_m9e0a288afd4ba0eb.name, Function.identity()));

   @Nullable
   @Override
   public Object invoke(String arg0_m7912c09ec1de21f0, Object[] arg1_m7912c09ec1de21f0, String[] arg2_m7912c09ec1de21f0) {
      return null;
   }

   @Override
   public void setAttribute(Attribute arg0_m5ac0252df404ea9a) {
   }

   private long[] getTickTimes() {
      return this.server.getTickTimesNanos();
   }

   @Override
   public AttributeList setAttributes(AttributeList arg0_mcabff353c0526c1f) {
      return new AttributeList();
   }

   @Override
   public AttributeList getAttributes(String[] arg0_me1a982645388c87e) {
      List<Attribute> local2_1_me1a982645388c87e = Arrays.stream(arg0_me1a982645388c87e)
         .map(this.attributeDescriptionByName::get)
         .filter(Objects::nonNull)
         .map(arg0_mc7f99240778539c7 -> new Attribute(arg0_mc7f99240778539c7.name, arg0_mc7f99240778539c7.getter.get()))
         .collect(Collectors.toList());
      return new AttributeList(local2_1_me1a982645388c87e);
   }

   @Nullable
   @Override
   public Object getAttribute(String arg0_me0bfcca1c03658a6) {
      MinecraftServerStatistics.AttributeDescription local2_1_me0bfcca1c03658a6 = this.attributeDescriptionByName.get(arg0_me0bfcca1c03658a6);
      return local2_1_me0bfcca1c03658a6 == null ? null : local2_1_me0bfcca1c03658a6.getter.get();
   }

   public static void registerJmxMonitoring(MinecraftServer arg0_mbed65714826137c2) {
      try {
         ManagementFactory.getPlatformMBeanServer()
            .registerMBean(new MinecraftServerStatistics(arg0_mbed65714826137c2), new ObjectName("net.minecraft.server:type=Server"));
      } catch (InstanceAlreadyExistsException | MBeanRegistrationException | NotCompliantMBeanException | MalformedObjectNameException local1_3_mbed65714826137c2) {
         LOGGER.warn("Failed to initialise server as JMX bean", local1_3_mbed65714826137c2);
      }
   }

   private float getAverageTickTime() {
      return this.server.getCurrentSmoothedTickTime();
   }

   private MinecraftServerStatistics(MinecraftServer arg0_me47a6045bf706288) {
      this.server = arg0_me47a6045bf706288;
      MBeanAttributeInfo[] local2_1_me47a6045bf706288 = this.attributeDescriptionByName
         .values()
         .stream()
         .map(MinecraftServerStatistics.AttributeDescription::asMBeanAttributeInfo)
         .toArray(MBeanAttributeInfo[]::new);
      this.mBeanInfo = new MBeanInfo(
         MinecraftServerStatistics.class.getSimpleName(), "metrics for dedicated server", local2_1_me47a6045bf706288, null, null, new MBeanNotificationInfo[0]
      );
   }

   @Override
   public MBeanInfo getMBeanInfo() {
      return this.mBeanInfo;
   }

   static final class AttributeDescription {
      final String name;
      final Supplier<Object> getter;
      private final String description;
      private final Class<?> type;

      AttributeDescription(String var1, Supplier<Object> var2, String var3, Class<?> var4) {
         this.name = var1;
         this.getter = var2;
         this.description = var3;
         this.type = var4;
      }

      private MBeanAttributeInfo asMBeanAttributeInfo() {
         return new MBeanAttributeInfo(this.name, this.type.getSimpleName(), this.description, true, false, false);
      }
   }
}
