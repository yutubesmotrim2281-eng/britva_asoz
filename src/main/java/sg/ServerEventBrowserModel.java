package sg;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class ServerEventBrowserModel {
   private static final long REFRESH_INTERVAL_MS = 30000L;
   private static final long IDLE_TIMEOUT_MS = 180000L;
   private sg.ServerEventBrowserModel.Type type = sg.ServerEventBrowserModel.Type.ALL;
   private sg.ServerEventBrowserModel.Scope scope = sg.ServerEventBrowserModel.Scope.CURRENT;
   private sg.ServerEventBrowserModel.State state = sg.ServerEventBrowserModel.State.LOADING;
   private String error = "";
   private List<sg.ServerEvent> events = new ArrayList<>();
   private final Set<sg.ServerEventKind> selectedKinds = EnumSet.noneOf(sg.ServerEventKind.class);
   private final Set<sg.ServerEventLootTier> selectedLootTiers = EnumSet.noneOf(sg.ServerEventLootTier.class);
   private final Set<sg.ServerEventPhase> selectedPhases = EnumSet.noneOf(sg.ServerEventPhase.class);
   private String search = "";
   private List<sg.ServerEventGroup> groups = new ArrayList<>();
   private long lastRequestAt;
   private long lastResponseAt;
   private long groupsChangedAt;
   private long lastActiveAt;
   private long lastTickAt;
   private boolean refreshing;
   private boolean currentServerUnknown;
   private int requestGeneration;
   private static final long RESUME_GAP_MS = 1000L;
   private static final long PERIODIC_REFRESH_INTERVAL_MS = 30000L;
   private static final long ACTIVE_IDLE_TIMEOUT_MS = 180000L;
   private static final String ALL_SCOPE_SERVER_KEY = "all";
   private static final String UNKNOWN_CURRENT_SERVER_FALLBACK_KEY = "all";

   private void rebuildGroups(boolean recordChange) {
      List<sg.ServerEvent> filteredEvents = new ArrayList<>();
      boolean hasKnownEvents = false;

      for (sg.ServerEvent event : this.events) {
         if (this.matchesFilters(event)) {
            filteredEvents.add(event);
            if (!event.unknown()) {
               hasKnownEvents = true;
            }
         }
      }

      List<sg.ServerEvent> groupingEvents = filteredEvents;
      if (hasKnownEvents) {
         groupingEvents = new ArrayList<>();

         for (sg.ServerEvent knownEvent : filteredEvents) {
            if (!knownEvent.unknown()) {
               groupingEvents.add(knownEvent);
            }
         }
      }

      this.groups = sg.ServerEventGroup.group(groupingEvents);
      if (recordChange) {
         this.groupsChangedAt = System.currentTimeMillis();
      }
   }

   public List<sg.ServerEvent> getEvents() {
      return this.events;
   }

   public boolean isRefreshing() {
      return this.refreshing;
   }

   public boolean isKindSelected(sg.ServerEventKind kind) {
      return this.selectedKinds.contains(kind);
   }

   public void togglePhase(sg.ServerEventPhase phase) {
      if (!this.selectedPhases.remove(phase)) {
         this.selectedPhases.add(phase);
      }

      this.saveFilters();
      this.rebuildGroups(true);
   }

   public void setType(sg.ServerEventBrowserModel.Type type) {
      if (this.type != type) {
         this.type = type;
         this.saveFilters();
         this.requestRefresh(false, true);
      }
   }

   private boolean matchesFilters(sg.ServerEvent event) {
      if (!this.selectedKinds.isEmpty() && !this.selectedKinds.contains(event.kind())) {
         return false;
      } else if (!this.selectedLootTiers.isEmpty() && !this.selectedLootTiers.contains(event.lootLevel())) {
         return false;
      } else if (!this.selectedPhases.isEmpty() && !this.selectedPhases.contains(event.phase())) {
         return false;
      } else {
         return this.search.isEmpty()
            ? true
            : this.matchesSearch(event.title())
               || this.matchesSearch(event.serverName())
               || this.matchesSearch(event.server())
               || this.matchesSearch(event.lootName())
               || event.phase() != null && this.matchesSearch(event.phase().getDisplayName());
      }
   }

   public sg.ServerEventBrowserModel.Type getType() {
      return this.type;
   }

   public void tick() {
      long nowMillis = System.currentTimeMillis();
      if (nowMillis - this.lastTickAt > RESUME_GAP_MS) {
         this.markActive();
      }

      this.lastTickAt = nowMillis;
      if (this.lastRequestAt == 0L) {
         this.requestRefresh(false, true);
      } else if (!this.refreshing) {
         if (nowMillis - this.lastRequestAt >= PERIODIC_REFRESH_INTERVAL_MS) {
            if (!this.isInactive()) {
               this.requestRefresh(false, false);
            }
         }
      }
   }

   public void toggleLootTier(sg.ServerEventLootTier lootTier) {
      if (!this.selectedLootTiers.remove(lootTier)) {
         this.selectedLootTiers.add(lootTier);
      }

      this.saveFilters();
      this.rebuildGroups(true);
   }

   public long getLastResponseAt() {
      return this.lastResponseAt;
   }

   private void restoreFilters() {
      sg.FunTimeApiConfigStore config = sg.FunTimeApiConfigStore.getInstance();

      for (sg.ServerEventBrowserModel.Scope storedScope : sg.ServerEventBrowserModel.Scope.values()) {
         if (storedScope.getKey().equals(config.getScope())) {
            this.scope = storedScope;
         }
      }

      for (sg.ServerEventBrowserModel.Type storedType : sg.ServerEventBrowserModel.Type.values()) {
         if (storedType.getKey().equals(config.getType())) {
            this.type = storedType;
         }
      }

      for (String kindAlias : config.getKinds()) {
         for (sg.ServerEventKind kind : sg.ServerEventKind.values()) {
            if (kind.getPrimaryAlias().equals(kindAlias)) {
               this.selectedKinds.add(kind);
            }
         }
      }

      for (String lootAlias : config.getLoots()) {
         for (sg.ServerEventLootTier lootTier : sg.ServerEventLootTier.values()) {
            if (lootTier.getPrimaryAlias().equals(lootAlias)) {
               this.selectedLootTiers.add(lootTier);
            }
         }
      }

      for (String phaseKey : config.getPhases()) {
         for (sg.ServerEventPhase phase : sg.ServerEventPhase.values()) {
            if (phase.getWireKey().equals(phaseKey)) {
               this.selectedPhases.add(phase);
            }
         }
      }
   }

   private void saveFilters() {
      List<String> kindAliases = new ArrayList<>();
      this.selectedKinds.forEach(kind -> kindAliases.add(kind.getPrimaryAlias()));
      List<String> lootAliases = new ArrayList<>();
      this.selectedLootTiers.forEach(lootTier -> lootAliases.add(lootTier.getPrimaryAlias()));
      List<String> phaseKeys = new ArrayList<>();
      this.selectedPhases.forEach(phase -> phaseKeys.add(phase.getWireKey()));
      sg.FunTimeApiConfigStore.getInstance()
         .setCapabilities(this.scope.getKey(), this.type.getKey(), kindAliases, lootAliases, phaseKeys);
   }

   public boolean hasActiveFilters() {
      return !this.search.isEmpty() || !this.selectedKinds.isEmpty() || !this.selectedLootTiers.isEmpty() || !this.selectedPhases.isEmpty();
   }

   public void setScope(sg.ServerEventBrowserModel.Scope scope) {
      if (this.scope != scope) {
         this.scope = scope;
         this.saveFilters();
         this.requestRefresh(false, true);
      }
   }

   public void markActive() {
      this.lastActiveAt = System.currentTimeMillis();
   }

   public sg.ServerEventBrowserModel.Scope getScope() {
      return this.scope;
   }

   public String getError() {
      return this.error;
   }

   public long getGroupsChangedAt() {
      return this.groupsChangedAt;
   }

   private void requestRefresh(boolean showLoading, boolean recordGroupChange) {
      if (!sg.FunTimeApiKeyPool.hasAnyKey()) {
         this.state = sg.ServerEventBrowserModel.State.NO_TOKEN;
         this.refreshing = false;
         this.events = new ArrayList<>();
         this.rebuildGroups(false);
         this.lastRequestAt = System.currentTimeMillis();
      } else {
         this.lastRequestAt = System.currentTimeMillis();
         this.refreshing = true;
         if (this.events.isEmpty() || showLoading) {
            this.state = sg.ServerEventBrowserModel.State.LOADING;
         }

         String serverTypes = this.scope == sg.ServerEventBrowserModel.Scope.ALL ? ALL_SCOPE_SERVER_KEY : sg.AnarchyServerNames.currentServer();
         this.currentServerUnknown = this.scope == sg.ServerEventBrowserModel.Scope.CURRENT && serverTypes.isEmpty();
         if (serverTypes.isEmpty()) {
            serverTypes = UNKNOWN_CURRENT_SERVER_FALLBACK_KEY;
         }

         boolean wasEmpty = this.events.isEmpty();
         int generation = ++this.requestGeneration;
         sg.FunTimeApiClient.requestEvents(this.type.getKey(), serverTypes, result -> {
            if (generation == this.requestGeneration) {
               this.refreshing = false;
               this.lastResponseAt = System.currentTimeMillis();
               if (!result.ok()) {
                  this.state = sg.ServerEventBrowserModel.State.ERROR;
                  this.error = result.error();
               } else {
                  this.state = sg.ServerEventBrowserModel.State.OK;
                  this.error = result.error();
                  List<sg.ServerEvent> supportedEvents = new ArrayList<>();

                  for (sg.ServerEvent event : sg.ServerEvent.parse(result.response())) {
                     if (!sg.AnarchyServerNames.isTwoDigitAnarchy(event.server())) {
                        supportedEvents.add(event);
                     }
                  }

                  this.events = supportedEvents;
                  this.rebuildGroups(recordGroupChange || wasEmpty);
               }
            }
         });
      }
   }

   public List<sg.ServerEventGroup> getGroups() {
      return this.groups;
   }

   public boolean isLootTierSelected(sg.ServerEventLootTier lootTier) {
      return this.selectedLootTiers.contains(lootTier);
   }

   public void toggleKind(sg.ServerEventKind kind) {
      if (!this.selectedKinds.remove(kind)) {
         this.selectedKinds.add(kind);
      }

      this.saveFilters();
      this.rebuildGroups(true);
   }

   private boolean matchesSearch(String searchText) {
      return searchText != null && searchText.toLowerCase(Locale.ROOT).contains(this.search);
   }

   public boolean isInactive() {
      return System.currentTimeMillis() - this.lastActiveAt > ACTIVE_IDLE_TIMEOUT_MS;
   }

   public boolean isCurrentServerUnknown() {
      return this.currentServerUnknown;
   }

   public sg.ServerEventBrowserModel.State getState() {
      return this.state;
   }

   public boolean isPhaseSelected(sg.ServerEventPhase phase) {
      return this.selectedPhases.contains(phase);
   }

   ServerEventBrowserModel() {
      this.restoreFilters();
   }

   public void setSearch(String searchText) {
      String normalizedSearch = searchText == null ? "" : searchText.trim().toLowerCase(Locale.ROOT);
      if (!normalizedSearch.equals(this.search)) {
         this.search = normalizedSearch;
         this.rebuildGroups(true);
      }
   }

   public void clearFacetFilters() {
      this.selectedKinds.clear();
      this.selectedLootTiers.clear();
      this.selectedPhases.clear();
      this.saveFilters();
      this.rebuildGroups(true);
   }

   public enum Scope {
      CURRENT("current", "Моя анархия"),
      ALL("all", "Все серверы");

      private final String key;
      private final String label;

      Scope(String key, String label) {
         this.key = key;
         this.label = label;
      }

      public String getKey() {
         return this.key;
      }

      public String getLabel() {
         return this.label;
      }
   }

   public enum State {
      NO_TOKEN,
      LOADING,
      OK,
      ERROR;
   }

   public enum Type {
      ALL("all", "Все", "E"),
      SYSTEM("system", "Системные", "w"),
      USER("user", "Игроков", "i");

      private final String key;
      private final String label;
      private final String icon;

      Type(String key, String label, String icon) {
         this.key = key;
         this.label = label;
         this.icon = icon;
      }

      public String getKey() {
         return this.key;
      }

      public String getLabel() {
         return this.label;
      }

      public String getIcon() {
         return this.icon;
      }
   }
}
