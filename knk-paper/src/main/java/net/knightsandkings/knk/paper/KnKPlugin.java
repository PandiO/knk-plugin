package net.knightsandkings.knk.paper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import net.knightsandkings.knk.api.auth.ApiKeyAuthProvider;
import net.knightsandkings.knk.api.auth.AuthProvider;
import net.knightsandkings.knk.api.auth.BearerAuthProvider;
import net.knightsandkings.knk.api.auth.NoAuthProvider;
import net.knightsandkings.knk.api.client.KnkApiClient;
import net.knightsandkings.knk.core.dataaccess.TownsDataAccess;
import net.knightsandkings.knk.core.dataaccess.UsersDataAccess;
import net.knightsandkings.knk.api.GateStructuresApi;
import net.knightsandkings.knk.api.GateDoorsApi;
import net.knightsandkings.knk.core.ports.api.DistrictsQueryApi;
import net.knightsandkings.knk.core.ports.api.DomainsQueryApi;
import net.knightsandkings.knk.core.ports.api.LocationsQueryApi;
import net.knightsandkings.knk.core.ports.api.EnchantmentDefinitionsQueryApi;
import net.knightsandkings.knk.core.ports.api.ItemBlueprintsQueryApi;
import net.knightsandkings.knk.core.ports.api.KitsQueryApi;
import net.knightsandkings.knk.core.ports.api.KitsCommandApi;
import net.knightsandkings.knk.core.ports.api.MenuTemplatesQueryApi;
import net.knightsandkings.knk.core.ports.api.MinecraftMaterialRefsQueryApi;
import net.knightsandkings.knk.core.ports.api.GradesQueryApi;
import net.knightsandkings.knk.core.ports.api.TagsQueryApi;
import net.knightsandkings.knk.core.ports.api.DomainCatalogQueryApi;
import net.knightsandkings.knk.core.ports.api.StreetsQueryApi;
import net.knightsandkings.knk.core.dataaccess.TownsDataAccess;
import net.knightsandkings.knk.core.dataaccess.UsersDataAccess;
import net.knightsandkings.knk.core.dataaccess.EnchantmentDefinitionsDataAccess;
import net.knightsandkings.knk.core.dataaccess.ItemBlueprintsDataAccess;
import net.knightsandkings.knk.core.dataaccess.KitsDataAccess;
import net.knightsandkings.knk.core.dataaccess.PermissionsDataAccess;
import net.knightsandkings.knk.core.dataaccess.MenuTemplatesDataAccess;
import net.knightsandkings.knk.core.dataaccess.MinecraftMaterialRefsDataAccess;
import net.knightsandkings.knk.core.dataaccess.GradesDataAccess;
import net.knightsandkings.knk.core.domain.item.GradeCatalog;
import net.knightsandkings.knk.core.dataaccess.TagsDataAccess;
import net.knightsandkings.knk.core.dataaccess.DomainCatalogDataAccess;
import net.knightsandkings.knk.core.menu.ActionRegistry;
import net.knightsandkings.knk.core.menu.ConditionRegistry;
import net.knightsandkings.knk.core.menu.MenuContentSourceRegistry;
import net.knightsandkings.knk.core.menu.MenuRefreshSchedule;
import net.knightsandkings.knk.core.menu.MenuSessionRegistry;
import net.knightsandkings.knk.core.menu.MenuVariableProviderRegistry;
import net.knightsandkings.knk.paper.menu.AnvilCaptureManager;
import net.knightsandkings.knk.paper.menu.MenuActionContext;
import net.knightsandkings.knk.paper.menu.MenuActionHandlers;
import net.knightsandkings.knk.paper.menu.MenuClickListener;
import net.knightsandkings.knk.paper.menu.MenuConditionHandlers;
import net.knightsandkings.knk.paper.menu.MenuContentSourceContext;
import net.knightsandkings.knk.paper.menu.MenuContentSourceHandlers;
import net.knightsandkings.knk.paper.menu.MenuControlHintListener;
import net.knightsandkings.knk.paper.menu.MenuAutoRefreshTask;
import net.knightsandkings.knk.paper.menu.MenuDefinitionValidationRunner;
import net.knightsandkings.knk.paper.menu.MenuFeature;
import net.knightsandkings.knk.paper.menu.MenuFeatureRegistries;
import net.knightsandkings.knk.paper.menu.MenuVariableContext;
import net.knightsandkings.knk.paper.menu.example.ExampleDomainMenuFeature;
import net.knightsandkings.knk.paper.menu.content.HubMenuFeature;
import net.knightsandkings.knk.paper.menu.MenuLifecycleListener;
import net.knightsandkings.knk.paper.menu.MenuRenderer;
import net.knightsandkings.knk.paper.menu.MenuService;
import net.knightsandkings.knk.paper.menu.OpenMenuContextRegistry;
import net.knightsandkings.knk.core.ports.api.StructuresQueryApi;
import net.knightsandkings.knk.core.ports.api.TownsQueryApi;
import net.knightsandkings.knk.core.ports.api.UserAccountApi;
import net.knightsandkings.knk.core.domain.users.ActiveMode;
import net.knightsandkings.knk.core.ports.api.UsersCommandApi;
import net.knightsandkings.knk.core.ports.api.UsersQueryApi;
import net.knightsandkings.knk.core.ports.api.PermissionsApi;
import net.knightsandkings.knk.core.ports.api.WorldTasksApi;
import net.knightsandkings.knk.core.ports.gates.GateControlPort;
import net.knightsandkings.knk.core.gates.GateManager;
import net.knightsandkings.knk.core.regions.RegionDomainResolver;
import net.knightsandkings.knk.core.regions.RegionTransitionService;
import net.knightsandkings.knk.core.regions.SimpleRegionTransitionService;
import net.knightsandkings.knk.paper.gates.DistrictGateLoader;
import net.knightsandkings.knk.paper.cache.CacheManager;
import net.knightsandkings.knk.paper.chat.ChatCaptureManager;
import net.knightsandkings.knk.paper.bootstrap.EnchantmentBootstrap;
import net.knightsandkings.knk.paper.commands.AccountCommandRegistry;
import net.knightsandkings.knk.paper.commands.KnkAdminCommand;
import net.knightsandkings.knk.paper.commands.ModeCommand;
import net.knightsandkings.knk.paper.config.ConfigLoader;
import net.knightsandkings.knk.paper.config.KnkConfig;
import net.knightsandkings.knk.paper.dataaccess.DataAccessFactory;
import net.knightsandkings.knk.paper.gates.PaperGateControlAdapter;
import net.knightsandkings.knk.paper.gates.GateLoaderAdapter;
import net.knightsandkings.knk.paper.gates.GateAnimationTask;
import net.knightsandkings.knk.paper.gates.GateDisplayManager;
import net.knightsandkings.knk.paper.gates.GateDisplayOrphanCleanupTask;
import net.knightsandkings.knk.paper.gates.GateDisplayUpdateTask;
import net.knightsandkings.knk.paper.gates.GateDoorHitService;
import net.knightsandkings.knk.paper.gates.GateCrackVisuals;
import net.knightsandkings.knk.paper.gates.GateCrackVisualsTask;
import net.knightsandkings.knk.paper.gates.GateFireDamageTask;
import net.knightsandkings.knk.paper.gates.GateFireSystem;
import net.knightsandkings.knk.paper.gates.GatePassThroughService;
import net.knightsandkings.knk.paper.gates.GateStateSyncTask;
import net.knightsandkings.knk.paper.gates.HealthSystem;
import net.knightsandkings.knk.paper.http.RegionHttpServer;
import net.knightsandkings.knk.paper.listeners.ChatCaptureListener;
import net.knightsandkings.knk.paper.listeners.GateDamageConsequenceListener;
import net.knightsandkings.knk.paper.listeners.GateEventListener;
import net.knightsandkings.knk.paper.listeners.GatePassThroughConsequenceListener;
import net.knightsandkings.knk.paper.listeners.JoinLoadingRestrictionListener;
import net.knightsandkings.knk.paper.listeners.ModeListener;
import net.knightsandkings.knk.paper.listeners.PlayerListener;
import net.knightsandkings.knk.paper.listeners.RegionTaskEventListener;
import net.knightsandkings.knk.paper.listeners.UserAccountListener;
import net.knightsandkings.knk.paper.listeners.WorldGuardRegionListener;
import net.knightsandkings.knk.paper.listeners.WorldTaskChatListener;
import net.knightsandkings.knk.paper.listeners.WorldTaskLocationSelectionListener;
import net.knightsandkings.knk.paper.modes.ModeService;
import net.knightsandkings.knk.paper.permissions.KnkPermissible;
import net.knightsandkings.knk.paper.regions.CombatSafezoneCheck;
import net.knightsandkings.knk.paper.regions.WorldGuardRegionTracker;
import net.knightsandkings.knk.paper.regions.managed.ManagedRegionsBootstrap;
import net.knightsandkings.knk.paper.regions.WorldGuardCombatSafezones;
import net.knightsandkings.knk.paper.integration.WorldGuardIntegration;
import net.knightsandkings.knk.paper.tasks.TempRegionRetentionTask;
import net.knightsandkings.knk.paper.tasks.WgRegionIdTaskHandler;
import net.knightsandkings.knk.paper.tasks.LocationTaskHandler;
import net.knightsandkings.knk.paper.tasks.WorldTaskHandlerRegistry;
import net.knightsandkings.knk.paper.tasks.HeadlessWorldTaskPoller;
import net.knightsandkings.knk.paper.tasks.PlayerNotificationPoller;
import net.knightsandkings.knk.paper.tasks.GateBlockScanTaskHandler;
import net.knightsandkings.knk.paper.tasks.MinecraftCatalogScanTaskHandler;
import net.knightsandkings.knk.paper.tasks.GateDoorRegionCaptureHandler;
import net.knightsandkings.knk.paper.tasks.ItemScanTaskHandler;
import net.knightsandkings.knk.paper.tasks.KitScanTaskHandler;
import net.knightsandkings.knk.paper.user.JoinLoadingGuard;
import net.knightsandkings.knk.paper.user.UserManager;
import net.knightsandkings.knk.paper.siege.SiegePlayerVault;
import net.knightsandkings.knk.paper.siege.SiegeService;
import net.knightsandkings.knk.paper.commands.SiegeCommand;
import net.knightsandkings.knk.paper.listeners.SiegeSessionListener;
import net.knightsandkings.knk.paper.utils.CommandCooldownManager;

public class KnKPlugin extends JavaPlugin {
    private KnkApiClient apiClient;
    private RegionHttpServer regionHttpServer;
    /** KNG-232: performance metrics endpoint, sampler and instruments; null until onEnable reads the config. */
    private net.knightsandkings.knk.paper.metrics.MetricsService metricsService;
    // NPC navigation (PandiO/knk-workspace#358): /knk npc, metrics, the Citizens adapter when present.
    private net.knightsandkings.knk.paper.npc.nav.NpcNavigationModule npcNavigation;
    /** PandiO/knk-workspace#533: the realtime path's re-warm of the roads' region domains (null without roads). */
    private net.knightsandkings.knk.paper.navigation.DomainCacheRewarm navigationDomainRewarm;
    private KnkConfig config;
    private CacheManager cacheManager;
    /** KNG-58: last-known account, freeze, mode and permission answers on disk, for when the API is down. */
    private net.knightsandkings.knk.core.offline.OfflineSecurityStore offlineSecurity;
    /**
     * Realtime S5 (PandiO/knk-workspace#184): what each feature deletes about an erased account. Features add their step
     * while they start; only the realtime erasure sync runs them (realtime.enabled), so with the hub off nothing changes.
     */
    private final net.knightsandkings.knk.core.privacy.LocalDataEraser localDataEraser =
        new net.knightsandkings.knk.core.privacy.LocalDataEraser();
    private volatile net.knightsandkings.knk.core.privacy.AccountErasureService accountErasureService;
    /** PandiO/knk-workspace#486: erased accounts' players whose next join is a first join; null with the hub off. */
    private volatile net.knightsandkings.knk.core.privacy.ErasedPlayerMarks erasedPlayerMarks;
    /** PandiO/knk-workspace#486: how long a join waits at pre-login for the first erasure catch-up of this run. */
    private static final java.time.Duration ERASURE_JOIN_WAIT = java.time.Duration.ofSeconds(5);
    private net.knightsandkings.knk.paper.hub.HubService hubService;
    private DataAccessFactory dataAccessFactory;
    private TownsQueryApi townsQueryApi;
    private LocationsQueryApi locationsQueryApi;
    private EnchantmentDefinitionsQueryApi enchantmentDefinitionsQueryApi;
    private ItemBlueprintsQueryApi itemBlueprintsQueryApi;
    private KitsQueryApi kitsQueryApi;
    private KitsCommandApi kitsCommandApi;
    private MenuTemplatesQueryApi menuTemplatesQueryApi;
    private MinecraftMaterialRefsQueryApi minecraftMaterialRefsQueryApi;
    private DistrictsQueryApi districtsQueryApi;
    private StreetsQueryApi streetsQueryApi;
    private StructuresQueryApi structuresQueryApi;
    private DomainsQueryApi domainsQueryApi;
    private GradesQueryApi gradesQueryApi;
    private TagsQueryApi tagsQueryApi;
    private DomainCatalogQueryApi domainCatalogQueryApi;
    private UsersQueryApi usersQueryApi;
    private UsersCommandApi usersCommandApi;
    private UserAccountApi userAccountApi;
    private PermissionsApi permissionsApi;
    private UsersDataAccess usersDataAccess;
    private TownsDataAccess townsDataAccess;
    private EnchantmentDefinitionsDataAccess enchantmentDefinitionsDataAccess;
    private ItemBlueprintsDataAccess itemBlueprintsDataAccess;
    private KitsDataAccess kitsDataAccess;
    private MenuTemplatesDataAccess menuTemplatesDataAccess;
    private net.knightsandkings.knk.paper.kit.KitGrantFlow kitGrantFlow;
    // #261: hands over kits staff granted from the web app (join, notification, after a siege).
    private net.knightsandkings.knk.paper.kit.KitGrantDelivery kitGrantDelivery;
    private net.knightsandkings.knk.core.dataaccess.TitleBracketsDataAccess titleBracketsDataAccess;
    private net.knightsandkings.knk.core.dataaccess.PermissionGroupsDataAccess permissionGroupsDataAccess;
    private net.knightsandkings.knk.paper.user.UserAdminService userAdminService;
    // Currency ledger Phase 3: /pay, /balance, /baltop, /transactions and /knk user <player> history.
    private net.knightsandkings.knk.paper.currency.PlayerCurrencyService playerCurrencyService;
    private net.knightsandkings.knk.paper.user.SalaryPayoutScheduler salaryPayoutScheduler;
    // Lootboxes Phase 3 (docs/specs/lootboxes/IMPLEMENTATION_PLAN.md)
    private net.knightsandkings.knk.paper.lootbox.LootboxRuntime lootboxRuntime;
    private net.knightsandkings.knk.paper.lootbox.LootboxSpawnScheduler lootboxSpawnScheduler;
    private net.knightsandkings.knk.paper.commands.LootboxAdminCommand lootboxAdminCommand;
    private net.knightsandkings.knk.paper.commands.LootboxCommand lootboxCommand;
    private net.knightsandkings.knk.paper.lootbox.LootboxTokenDelivery lootboxTokenDelivery;
    private net.knightsandkings.knk.paper.lootbox.LootboxOpening lootboxOpening;
    private net.knightsandkings.knk.paper.discovery.DiscoveryEligibility discoveryEligibility;
    private net.knightsandkings.knk.paper.discovery.DiscoveryFlushTask discoveryFlushTask;
    private net.knightsandkings.knk.core.discovery.DiscoveryTracker discoveryTracker;
    private net.knightsandkings.knk.core.discovery.DiscoverySpool discoverySpool;
    private net.knightsandkings.knk.paper.discovery.DomainDiscoveryListener discoveryListener;
    private net.knightsandkings.knk.paper.menu.content.DiscoveriesMenuFeature discoveriesMenuFeature;
    private net.knightsandkings.knk.paper.statistics.StatisticsService statisticsService;
    // KNG-34 link 4: gate-damage statistics; null when statistics or statistics.gates are off.
    private net.knightsandkings.knk.paper.statistics.GateDamageStatisticsSink statisticsGateSink;
    private net.knightsandkings.knk.paper.statistics.StatisticsFlushTask statisticsFlushTask;
    // Diagnostic telemetry (KNG-34 link 6); null when telemetry.enabled is false.
    private net.knightsandkings.knk.paper.telemetry.TelemetryEmitter telemetryEmitter;
    private net.knightsandkings.knk.paper.telemetry.TelemetryHooks telemetryHooks;
    private net.knightsandkings.knk.paper.telemetry.TelemetryFlushTask telemetryFlushTask;
    private net.knightsandkings.knk.paper.analytics.WorldAnalyticsFlushTask worldAnalyticsFlushTask;
    private net.knightsandkings.knk.paper.analytics.MenuFunnelRecorder menuFunnelRecorder;
    private net.knightsandkings.knk.paper.analytics.DomainInteractionRecorder domainInteractionRecorder;
    private net.knightsandkings.knk.paper.menu.content.StatisticsVisibilityMenuFeature statisticsVisibilityMenuFeature;
    // KNG-34 link 5: read surfaces (statistics.main, leaderboards); null when menus failed to start.
    private net.knightsandkings.knk.paper.menu.content.StatisticsMenuFeature statisticsMenuFeature;
    private net.knightsandkings.knk.paper.menu.content.LeaderboardsMenuFeature leaderboardsMenuFeature;
    private MinecraftMaterialRefsDataAccess minecraftMaterialRefsDataAccess;
    private PermissionsDataAccess permissionsDataAccess;
    private KnkPermissible knkPermissible;
    private net.knightsandkings.knk.paper.commands.support.CommandPermissions commandPermissions;
    private JoinLoadingGuard joinLoadingGuard;
    /** A brand-new player's first minutes: first-join welcome, held discovery announcements (KNG-128). */
    private net.knightsandkings.knk.paper.onboarding.NewPlayerWindow newPlayerWindow;
    private ModeService modeService;
    private net.knightsandkings.knk.paper.user.AdminFreezeManager adminFreezeManager;
    private net.knightsandkings.knk.paper.freeze.FreezeFlightGuard freezeFlightGuard;
    private net.knightsandkings.knk.paper.user.MessagingService messagingService;
    private net.knightsandkings.knk.paper.user.SpyService spyService;
    private net.knightsandkings.knk.paper.user.IgnoreService ignoreService;
    private net.knightsandkings.knk.paper.user.PrivateMessageLogger privateMessageLogger;
    private net.knightsandkings.knk.paper.user.ApiPrivateMessageLog apiPrivateMessageLog;
    private net.knightsandkings.knk.paper.chat.PrivateMessageCommandLogFilter privateMessageCommandLogFilter;
    private net.knightsandkings.knk.paper.commands.support.VisiblePlayers visiblePlayers;
    private net.knightsandkings.knk.paper.commands.support.RankHierarchy rankHierarchy;
    private GradesDataAccess gradesDataAccess;
    private TagsDataAccess tagsDataAccess;
    private DomainCatalogDataAccess domainCatalogDataAccess;
    private MenuSessionRegistry menuSessionRegistry;
    private OpenMenuContextRegistry openMenuContextRegistry;
    private MenuService menuService;
    /** Siege shop L6 (#871): the menu item's situations; Siege Survival provides siege.survival.match at its merge. */
    private final net.knightsandkings.knk.core.menu.opener.MenuItemSituations menuItemSituations =
        new net.knightsandkings.knk.core.menu.opener.MenuItemSituations();
    /** Siege shop L6 (#871): config.yml, then the game settings' menuItem; null when the menu engine is off. */
    private net.knightsandkings.knk.paper.menu.opener.MenuItemSettingsSync menuItemSettings;
    private ActionRegistry<MenuActionContext> menuActionRegistry;
    private ConditionRegistry<MenuActionContext> menuConditionRegistry;
    private MenuContentSourceRegistry<MenuContentSourceContext> menuContentSourceRegistry;
    private MenuVariableProviderRegistry<org.bukkit.entity.Player> menuVariableRegistry;
    private WorldTasksApi worldTasksApi;
    private GateStructuresApi gateStructuresApi;
    private GateDoorsApi gateDoorsApi;
    private GateDoorRegionCaptureHandler gateDoorRegionCaptureHandler;
    private GateManager gateManager;
    // Road navigation (KNG-27, Phase 3). regionDomainResolver / regionTracker were locals of onEnable
    // before; the road builder (domain tagging) and navigation read them, so they are fields now (R7, R8).
    private RegionDomainResolver regionDomainResolver;
    /** PandiO/knk-workspace#985 (LD15): which landmarks show enter and leave messages. */
    private final net.knightsandkings.knk.core.landmarks.LandmarkMessageSettings landmarkMessageSettings =
        new net.knightsandkings.knk.core.landmarks.LandmarkMessageSettings();
    private WorldGuardRegionTracker regionTracker;
    private net.knightsandkings.knk.core.dataaccess.LocationsDataAccess locationsDataAccess;
    private net.knightsandkings.knk.core.dataaccess.StreetsDataAccess streetsDataAccess;
    private net.knightsandkings.knk.core.dataaccess.DistrictsDataAccess districtsDataAccess;
    private net.knightsandkings.knk.core.dataaccess.StructuresDataAccess structuresDataAccess;
    private net.knightsandkings.knk.paper.roads.RoadNetworkCache roadNetworkCache;
    // Road navigation Phase 4 (/navigate); null while navigation is disabled.
    private net.knightsandkings.knk.paper.navigation.NavigationService navigationService;
    private net.knightsandkings.knk.paper.roads.LiveEdgeTags liveEdgeTags;
    private net.knightsandkings.knk.paper.navigation.NavigationDestinations navigationDestinations;
    // Destination engine P2 (PandiO/knk-workspace#103): the navigation model and its snapshot; nothing reads it before P3.
    private net.knightsandkings.knk.paper.navigation.model.NavigationModelRuntime navigationModel;
    /** {@code navigation.landmarks} (off-road phase 5.1, #708); see {@link #landmarksConfig()}. */
    private net.knightsandkings.knk.paper.navigation.engine.LandmarksConfig landmarksConfig;
    private net.knightsandkings.knk.paper.navigation.NavigationCompassService navigationCompass;
    /** Destination engine phase 3 (PandiO/knk-workspace#69): set only with navigation.destination-engine on. */
    private net.knightsandkings.knk.paper.navigation.engine.PlayerNavigationEngine navigationEngine;
    /** Rev. 7 Part C road-access answers: the catalogue's, or the navigation model's with the engine on (E19). */
    private net.knightsandkings.knk.paper.navigation.engine.RoadAccessAnswers navigationRoadAccess;
    private java.util.concurrent.ExecutorService navigationRouting;
    // KNG-51 walkable last-mile paths; null while navigation.walk.enabled is false.
    private net.knightsandkings.knk.paper.navigation.walk.WalkSnapshotService walkSnapshots;
    private java.util.concurrent.ExecutorService walkSearches;
    /** Off-road phase 2 (#705): the block-change hook of the walk links; null with navigation.walk-links off. */
    private net.knightsandkings.knk.paper.navigation.walk.WalkTerrainListener walkTerrainListener;
    /** Link C1 (PandiO/knk-workspace#700): the walk navigator's parts NPCs plan their off-road legs with; null when off. */
    private net.knightsandkings.knk.paper.npc.nav.NpcWalkPlanner.Sources npcWalkSources;
    private net.knightsandkings.knk.paper.navigation.walk.WalkAccessFactory walkAccessFactory;
    private net.knightsandkings.knk.paper.roads.RoadDirtyTracker roadDirtyTracker;
    private net.knightsandkings.knk.paper.roads.RoadBuildQueue roadBuildQueue;
    private net.knightsandkings.knk.paper.roads.RoadSurveyService roadSurveyService;
    private net.knightsandkings.knk.paper.roads.RoadOverlayRenderer roadOverlayRenderer;
    private net.knightsandkings.knk.paper.roads.RoadProposals roadProposals;
    private GateStateSyncTask gateStateSyncTask;
    private final net.knightsandkings.knk.paper.worlds.KnkWorlds knkWorlds = new net.knightsandkings.knk.paper.worlds.KnkWorlds();
    private GateDisplayManager gateDisplayManager;
    private DistrictGateLoader districtGateLoader;
    /** Realtime S3 (#182): reloads one gate structure on GateChanged. */
    private GateLoaderAdapter gateLoaderAdapter;
    private WorldTaskHandlerRegistry worldTaskHandlerRegistry;
    private HeadlessWorldTaskPoller headlessWorldTaskPoller;
    // PandiO/knk-workspace#180: the claims this server holds (heartbeat, release on cancel/quit/disable/restart)
    private net.knightsandkings.knk.paper.tasks.WorldTaskLeases worldTaskLeases;
    private org.bukkit.scheduler.BukkitTask worldTaskHeartbeatTask;
    private PlayerNotificationPoller playerNotificationPoller;
    private UserManager userManager;
    private ChatCaptureManager chatCaptureManager;
    private AnvilCaptureManager anvilCaptureManager;
    private CommandCooldownManager cooldownManager;
    private EnchantmentBootstrap.EnchantmentRuntime enchantmentRuntime;
    private ExecutorService regionLookupExecutor;
    // Item identity (PandiO/knk-workspace#141); null unless items.identity.enabled.
    private net.knightsandkings.knk.paper.items.identity.ItemIdentityService itemIdentityService;
    /** Territory (PandiO/knk-workspace#689): null unless production.enabled. */
    private net.knightsandkings.knk.paper.territory.TerritoryModule territoryModule;
    /** Yield-area surveys (PandiO/knk-workspace#679): null unless production.enabled. */
    private net.knightsandkings.knk.paper.production.SurveyModule surveyModule;
    private net.knightsandkings.knk.paper.production.AreaOutlineRenderer areaOutlineRenderer;
    /** Transport lanes (PandiO/knk-workspace#681): null unless production.enabled. */
    private net.knightsandkings.knk.paper.production.LaneModule laneModule;
    // Storage terminals, displays and structure menus (PandiO/knk-workspace#74): only with production.enabled.
    private net.knightsandkings.knk.paper.production.terminal.StorageTerminalModule storageTerminalModule;
    // Reward inbox, /inbox and kit/lootbox leftovers to the inbox (PandiO/knk-workspace#684): only with production.enabled.
    private net.knightsandkings.knk.paper.production.inbox.InboxModule inboxModule;
    // Shop menus, the sell menu and /knk shop (PandiO/knk-workspace#687): only with production.enabled.
    private net.knightsandkings.knk.paper.production.shop.ShopService shopService;
    private net.knightsandkings.knk.paper.production.shop.SellModule sellModule;
    // Display stalls and /knk shop display (PandiO/knk-workspace#250): only with production.enabled.
    private net.knightsandkings.knk.paper.production.shop.ShopDisplayModule shopDisplayModule;
    // Player harvesting in yield areas and block regeneration (PandiO/knk-workspace#134): only with production.enabled.
    private volatile net.knightsandkings.knk.paper.production.harvest.HarvestModule harvestModule;
    private net.knightsandkings.knk.paper.menu.content.StructuresMenuFeature structuresMenuFeature;
    private TempRegionRetentionTask tempRegionRetentionTask;
    private ManagedRegionsBootstrap managedRegions;
    /** Overview map reports (PandiO/knk-workspace#735); off unless map.reporting.enabled. */
    private net.knightsandkings.knk.core.map.MapReportingService mapReporting;
    /** KNG-56: domain AllowEntry/AllowExit as WorldGuard flags (synced from the API, enforced by a WG session handler). */
    private net.knightsandkings.knk.paper.regions.access.DomainAccessFlagSync domainAccessSync;
    private net.knightsandkings.knk.paper.regions.access.DomainAccessService domainAccess;
    private net.knightsandkings.knk.paper.hub.HubOutageService hubOutageService;
    /** "This durable spool is empty" checks: the backlog is synced after an outage (the outage timer's reset). */
    private final java.util.List<java.util.function.BooleanSupplier> outageBacklogChecks = new java.util.concurrent.CopyOnWriteArrayList<>();
    private net.knightsandkings.knk.paper.teleport.TeleportService teleportService;
    private net.knightsandkings.knk.paper.commands.StaffTeleportCommand staffTeleportCommand;
    private net.knightsandkings.knk.paper.teleport.TeleportRequestService teleportRequestService;
    private net.knightsandkings.knk.paper.commands.TeleportRequestCommand teleportRequestCommand;
    private net.knightsandkings.knk.paper.teleport.SpawnDestinationResolver spawnDestinationResolver;
    /** Global Game Settings (KNG-52); null without the API client. */
    private net.knightsandkings.knk.paper.settings.GameSettingsManager gameSettingsManager;
    /** Chat hashtag tokens (PandiO/knk-workspace#233); null without the API. */
    private net.knightsandkings.knk.paper.chat.tokens.ChatTokenService chatTokenService;
    private net.knightsandkings.knk.paper.commands.SpawnCommand spawnCommand;
    /** {@code /hub [<player>]} (KNG-188); null without the teleport engine. */
    private net.knightsandkings.knk.paper.commands.HubTeleportCommand hubTeleportCommand;
    private net.knightsandkings.knk.core.dataaccess.TeleportDestinationsDataAccess teleportDestinationsDataAccess;
    private net.knightsandkings.knk.paper.commands.WarpCommand warpCommand;
    private net.knightsandkings.knk.paper.teleport.BackService backService;
    private net.knightsandkings.knk.paper.commands.BackCommand backCommand;
    /** What the teleport menu uses; set once the teleport engine started (after the menu registries lock). */
    private volatile net.knightsandkings.knk.paper.menu.content.TeleportMenuFeature.Teleports teleportMenuParts;
    private SiegeService siegeService;
    /** Siege shop L3 (PandiO/knk-workspace#868): null with siege.shop.enabled off (or siege points off). */
    private volatile net.knightsandkings.knk.paper.siege.shop.SiegeShopService siegeShop;
    /** The siege gate lockdowns (Phase 7a); read-only for road navigation (KNG-27 plan R24). Null without the gate system. */
    private net.knightsandkings.knk.paper.siege.SiegeGateController siegeGates;
    private net.knightsandkings.knk.core.siege.SiegeMatchRecorder siegeMatchRecorder;
    /**
     * PandiO/knk-workspace#31 / #182: the siege's startup-only API work; a step that failed at startup runs again when
     * the API is back (connectivity UP, a fallback retry, or the realtime (re)connect's resync step "siege startup
     * work"), all through {@link #siegeStartupRetry}, until it got through.
     */
    private final net.knightsandkings.knk.core.realtime.PendingStartupWork siegeStartupWork =
        new net.knightsandkings.knk.core.realtime.PendingStartupWork();
    /** #31: when {@link #siegeStartupWork} runs again, with or without the hub; null until the siege started. */
    private net.knightsandkings.knk.core.realtime.StartupWorkRetry siegeStartupRetry;
    private net.knightsandkings.knk.paper.realtime.UserStateSync userStateSync;
    private net.knightsandkings.knk.paper.realtime.GateRealtimeSync gateRealtimeSync;
    /** Kept for the siege gate controller (Phase 7a), which respawns doors a match destroyed. */
    private HealthSystem gateHealthSystem;
    // How area enchantments (chaos, flash_chaos) damage gate doors in range; NONE until the gates start.
    private volatile net.knightsandkings.knk.paper.enchantment.GateAreaDamage gateAreaDamage =
        net.knightsandkings.knk.paper.enchantment.GateAreaDamage.NONE;
    private net.knightsandkings.knk.paper.connectivity.ApiConnectivityMonitor apiConnectivityMonitor;
    // Realtime channel (PandiO/knk-workspace#178): off unless realtime.enabled; counters always kept for /knk health.
    private final net.knightsandkings.knk.core.realtime.RealtimeStats realtimeStats = new net.knightsandkings.knk.core.realtime.RealtimeStats();
    private net.knightsandkings.knk.paper.realtime.RealtimeService realtimeService;
    // Realtime S2 (#179): realtime.fallback-poll-multiplier, read in initializeRealtime; the periodic re-syncs the hub's
    // events cover run this many times slower while it is connected (DESIGN §7.2, Q4).
    private volatile int realtimePollMultiplier = net.knightsandkings.knk.core.realtime.FallbackPolling.DEFAULT_MULTIPLIER;
    private final net.knightsandkings.knk.core.realtime.FallbackPolling fallbackPolling =
        new net.knightsandkings.knk.core.realtime.FallbackPolling(
            () -> realtimeService != null && realtimeService.isConnected(), () -> realtimePollMultiplier);
    private volatile boolean skipApiWhileDown = true;
    /** Kept for the siege non-member pass-through (Phase 7b, TELEPORT mode only). */
    private net.knightsandkings.knk.paper.gates.GatePassThroughService gatePassThroughService;
    
    /**
     * KNG-56: the domain access flags must be in WorldGuard's flag registry before it loads its
     * regions (WorldGuard is a hard dependency, so its onLoad has run).
     */
    @Override
    public void onLoad() {
        net.knightsandkings.knk.paper.regions.access.DomainAccessFlags.register(getLogger());
        // KNG-258: the creation timestamp and orphan mark must survive a restart (read back by name either way)
        net.knightsandkings.knk.paper.regions.RegionBookkeepingFlags.register(getLogger());
        // PandiO/knk-workspace#162: knk-effect-damage allow|deny on a domain's region
        net.knightsandkings.knk.paper.regions.EffectDamageFlag.register(getLogger());
    }

    @Override
    public void onEnable() {
        // PandiO/knk-workspace#136: which build this server runs (plugin.yml version, stamped at build time).
        getLogger().info(net.knightsandkings.knk.paper.bootstrap.PluginBuildInfo
            .fromVersion(getPluginMeta().getVersion()).startupLine(getPluginMeta().getName()));
        try {
            // Load and validate config
            saveDefaultConfig();
            config = ConfigLoader.load(getConfig());
            getLogger().info("Configuration loaded successfully");
            // PandiO/knk-workspace#212: one maximum lore line width for blueprint items and every menu.
            net.knightsandkings.knk.core.util.LoreWrap.setMaxWidth(
                getConfig().getInt("lore.max-width", net.knightsandkings.knk.core.util.LoreWrap.DEFAULT_MAX_WIDTH));
            // First, so the API calls of the rest of startup are timed as well (KNG-232).
            metricsService = new net.knightsandkings.knk.paper.metrics.MetricsService(this, config.metrics());
            metricsService.start();
            newPlayerWindow = new net.knightsandkings.knk.paper.onboarding.NewPlayerWindow(
                java.time.Clock.systemUTC(), config.onboarding().discoveryQuiet());
            // KNG-114: load the worlds in worlds.load first, so gates, region repair, Game Settings and admission all
            // start with every world there (hub DESIGN §16 decision 1: a minimal KnK loader, no Multiverse).
            knkWorlds.loadAndGuard(this);
            getLogger().info("API Base URL: " + config.api().baseUrl());
            if (config.web().hasPublicUrl()) {
                getLogger().info("Web app: " + config.web().publicUrl());
            } else {
                getLogger().warning("web.public-url is not set: /account link can't tell players where to register."
                    + " Add a top-level 'web:' section with 'public-url:' to config.yml.");
            }
            
            // Create auth provider based on config
            AuthProvider authProvider = createAuthProvider(config.api().auth());
            
            // Build API client
            var apiConnectivitySettings = net.knightsandkings.knk.paper.connectivity.ApiConnectivitySettings.fromConfig(getConfig());
            apiClient = KnkApiClient.builder()
                .baseUrl(config.api().baseUrl())
                .authProvider(authProvider)
                .connectTimeout(config.api().timeouts().connectDuration())
                .readTimeout(config.api().timeouts().readDuration())
                .writeTimeout(config.api().timeouts().writeDuration())
                .debugLogging(config.api().debugLogging())
                .allowUntrustedSsl(config.api().allowUntrustedSsl())
                .healthRootUrl(apiConnectivitySettings.healthRootUrl())
                .healthProbeTimeout(apiConnectivitySettings.probeTimeout())
                .build();
            
            getLogger().info("API client initialized");
            // KNG-115: one service-wide UP/DOWN view of the API (ApiConnectivityChangedEvent on change)
            apiConnectivityMonitor = net.knightsandkings.knk.paper.connectivity.ApiConnectivityMonitor.start(
                this, apiClient.getHealthApi(), apiConnectivitySettings);
            skipApiWhileDown = apiConnectivitySettings.skipApiWhileDown();
            if (config.api().allowUntrustedSsl()) {
                getLogger().warning("WARNING: SSL certificate validation is DISABLED. Only use in development!");
            }
            
            // Wire TownsQueryApi from client
            this.townsQueryApi = apiClient.getTownsQueryApi();
            this.locationsQueryApi = apiClient.getLocationsQueryApi();
            this.enchantmentDefinitionsQueryApi = apiClient.getEnchantmentDefinitionsQueryApi();
            this.itemBlueprintsQueryApi = apiClient.getItemBlueprintsQueryApi();
            this.kitsQueryApi = apiClient.getKitsQueryApi();
            this.kitsCommandApi = apiClient.getKitsCommandApi();
            this.menuTemplatesQueryApi = apiClient.getMenuTemplatesQueryApi();
            this.minecraftMaterialRefsQueryApi = apiClient.getMinecraftMaterialRefsQueryApi();
            this.districtsQueryApi = apiClient.getDistrictsQueryApi();
            this.streetsQueryApi = apiClient.getStreetsQueryApi();
            this.structuresQueryApi = apiClient.getStructuresQueryApi();
            this.domainsQueryApi = apiClient.getDomainsQueryApi();
            this.gradesQueryApi = apiClient.getGradesQueryApi();
            this.tagsQueryApi = apiClient.getTagsQueryApi();
            this.domainCatalogQueryApi = apiClient.getDomainCatalogQueryApi();
            this.usersQueryApi = apiClient.getUsersQueryApi();
            this.usersCommandApi = apiClient.getUsersCommandApi();
            this.userAccountApi = apiClient.getUserAccountApi();
            this.permissionsApi = apiClient.getPermissionsApi();
            // #180: handlers, commands and the headless poller go through the lease-tracking wrapper, which sends this
            // server's id and keeps the held claims heartbeated.
            this.worldTaskLeases = new net.knightsandkings.knk.paper.tasks.WorldTaskLeases(
                apiClient.getWorldTasksApi(), worldTaskServerId());
            this.worldTasksApi = new net.knightsandkings.knk.paper.tasks.LeaseTrackingWorldTasksApi(
                apiClient.getWorldTasksApi(), worldTaskLeases);
            this.gateStructuresApi = apiClient.getGateStructuresApi();
            this.gateDoorsApi = apiClient.getGateDoorsApi();
            this.gateDoorRegionCaptureHandler = new GateDoorRegionCaptureHandler(this, this.gateDoorsApi);
            getLogger().info("TownsQueryApi wired from API client");
            getLogger().info("LocationsQueryApi wired from API client");
            getLogger().info("EnchantmentDefinitionsQueryApi wired from API client");
            getLogger().info("ItemBlueprintsQueryApi wired from API client");
            getLogger().info("MenuTemplatesQueryApi wired from API client");
            getLogger().info("MinecraftMaterialRefsQueryApi wired from API client");
            getLogger().info("DistrictsQueryApi wired from API client");
            getLogger().info("StreetsQueryApi wired from API client");
            getLogger().info("StructuresQueryApi wired from API client");
            getLogger().info("DomainsQueryApi wired from API client");
            getLogger().info("GradesQueryApi wired from API client");
            getLogger().info("TagsQueryApi wired from API client");
            getLogger().info("DomainCatalogQueryApi wired from API client");
            getLogger().info("UsersQueryApi wired from API client");
            getLogger().info("UsersCommandApi wired from API client");
            getLogger().info("PermissionsApi wired from API client");
            getLogger().info("WorldTasksApi wired from API client");
            getLogger().info("GateStructuresApi wired from API client");
            
            // Initialize GateManager (no-arg constructor for dependency injection flexibility)
            this.gateManager = new GateManager();
            getLogger().info("GateManager initialized");

            // Mechanism 1 kill switch (Decision 5, ROTATION_GAP_FILL_DESIGN.md): default on, lets
            // an admin disable the automatic rasterized gap-fill server-wide without a code
            // deploy, since it runs unconditionally for every diagonal-hinge ROTATION gate.
            // Read once here and reused for GateAnimationTask and GateStateSyncTask below.
            boolean rotationGapFillRasterizationEnabled =
                getConfig().getBoolean("gates.rotationGapFill.rasterization-enabled", true);

            // World/DB sync (docs/features/gate-structure-animation/GATE_WORLD_SYNC_DESIGN.md):
            // the periodic health-check (Mechanism C) never forces a chunk load, so its cost
            // tracks currently-active gates, not total gate count - safe to run fairly often.
            int gateStateSyncIntervalSeconds = getConfig().getInt("gates.state-sync-interval-seconds", 120);
            long worldSyncHealthCheckIntervalSeconds =
                getConfig().getLong("gates.world-sync.health-check-interval-seconds", 300L);
            int worldSyncHealthCheckBatchSize =
                getConfig().getInt("gates.world-sync.health-check-batch-size", 15);
            this.gateStateSyncTask = new GateStateSyncTask(
                gateManager, gateDoorsApi, this, gateStateSyncIntervalSeconds, org.bukkit.Material.STONE,
                rotationGapFillRasterizationEnabled, worldSyncHealthCheckIntervalSeconds, worldSyncHealthCheckBatchSize
            );

            // Constructed after gateStateSyncTask: DistrictGateLoader hands it every district's
            // freshly-(re)loaded gates for a world/DB sync check-and-fix pass (Mechanism B) -
            // the primary correction path, bounded to whatever district a player just entered.
            // KNG-113: a door without a world in its anchor point belongs to the main (level-name) world
            // KNG-193 (DRAWBRIDGE_KEYFRAME_ANIMATION.md, D6): the keyframed plank of every drawbridge,
            // built at load; false = today's per-block rotation path. Read once, at startup.
            boolean rotationKeyframesEnabled = getConfig().getBoolean("gates.rotation.keyframes-enabled", true);
            GateLoaderAdapter gateLoader = new GateLoaderAdapter(gateManager,
                territoryDefaultWorld(),
                rotationKeyframesEnabled);
            gateManager.setReloadAction(() -> gateLoader.loadAll(gateStructuresApi));
            this.gateLoaderAdapter = gateLoader;
            this.districtGateLoader = new DistrictGateLoader(gateLoader, gateStructuresApi, gateStateSyncTask);

            this.gateDisplayManager = new GateDisplayManager(this);
            getLogger().info("GateDisplayManager initialized");

            gateManager.reloadGates().whenComplete((unused, error) -> {
                if (error != null) {
                    getLogger().warning("Failed to load gates from API: " + error.getMessage());
                } else {
                    getLogger().info("Loaded " + gateManager.getAllGates().size() + " gate(s) from API");
                    // Block edits and entity spawning must happen on the main thread; the reload future may complete off it.
                    getServer().getScheduler().runTask(this, () -> {
                        // Mechanism A: diagnose-only - logs mismatches for whatever's already
                        // loaded (typically spawn-adjacent), never forces a chunk load or a
                        // block write. Correction is left to Mechanism B (district-load) or
                        // Mechanism C (periodic health-check, started below via gateStateSyncTask.start()).
                        gateStateSyncTask.logStartupSyncDiagnostics();
                        for (org.bukkit.World world : getServer().getWorlds()) {
                            gateDisplayManager.cleanupOrphans(world, gateManager);
                        }
                        gateDisplayManager.syncAll(gateManager);
                        getLogger().info("Gate info displays synced for " + gateManager.getAllGates().size() + " gate(s)");
                    });
                }
            });

            
            // Initialize cache manager
            this.cacheManager = new CacheManager(config.cache().ttl());
            getLogger().info("Cache manager initialized with TTL: " + config.cache().ttl());
            
                        // Initialize UserManager for account management (Phase 2)
                        this.userManager = new UserManager(
                            this,
                            userAccountApi,
                            usersQueryApi,
                            cacheManager.getUserCache(),  // the same user cache PlayerListener and usersDataAccess use
                            getLogger(),
                            config.account(),
                            config.messages()
                        );
                        getLogger().info("UserManager initialized for account management");
            
            // Initialize ChatCaptureManager for secure input (Phase 3)
            this.chatCaptureManager = new ChatCaptureManager(this, config, getLogger());
            getLogger().info("ChatCaptureManager initialized for secure chat input");
            
            // Initialize CommandCooldownManager for rate limiting (Phase 5)
            this.cooldownManager = new CommandCooldownManager(getLogger());
            getLogger().info("CommandCooldownManager initialized for rate limiting");
            
            // Start cooldown cleanup task (runs every N minutes as configured)
            int cleanupInterval = config.account().cooldowns().cleanupIntervalMinutes();
            int cleanupTicks = cleanupInterval * 60 * 20; // Convert minutes to ticks (20 ticks/sec)
            getServer().getScheduler().runTaskTimerAsynchronously(
                this,
                () -> cooldownManager.cleanup(3600), // Remove cooldowns older than 1 hour
                cleanupTicks,
                cleanupTicks
            );
            getLogger().info("Cooldown cleanup task scheduled (every " + cleanupInterval + " minutes)");
            
            // Register chat capture listener
            getServer().getPluginManager().registerEvents(
                new ChatCaptureListener(chatCaptureManager),
                this
            );
            getLogger().info("ChatCaptureListener registered");

            // Initialize WorldTask handler registry and register handlers
            this.worldTaskHandlerRegistry = new WorldTaskHandlerRegistry();
            // #180: in-game cancel hands a task back, discard cancels it; a claim the API took back stops its handler.
            worldTaskHandlerRegistry.setLifecycle(worldTaskLeases);
            worldTaskLeases.setOnLost((held, status) -> getServer().getScheduler().runTask(this, () -> {
                org.bukkit.entity.Player holder = held.playerId() == null ? null : getServer().getPlayer(held.playerId());
                if (holder != null && worldTaskHandlerRegistry.stopTask(holder, held.taskId())) {
                    holder.sendMessage(org.bukkit.ChatColor.YELLOW + "[WorldTask] Task " + held.taskId()
                        + ("Cancelled".equalsIgnoreCase(status) ? " was cancelled in the web app."
                            : " is no longer yours" + (status != null ? " (" + status + ")" : "") + "."));
                }
            }));
            
            // Register WgRegionId handler: by the field name WgRegionId (older form configurations) and, since
            // PandiO/knk-workspace#944, by task type, so the region task runs on any field (the Landmark form's RegionId)
            WgRegionIdTaskHandler wgRegionIdHandler = new WgRegionIdTaskHandler(worldTasksApi, this);
            wgRegionIdHandler.registerWith(worldTaskHandlerRegistry);

            // Overview map L4 (PandiO/knk-workspace#738): the live player snapshot reads these services when it runs.
            this.mapReporting = net.knightsandkings.knk.paper.map.MapReporting.create(getConfig(), () -> realtimeService,
                new net.knightsandkings.knk.paper.map.PaperOnlinePlayerSnapshot(() -> getServer().getOnlinePlayers(),
                    uuid -> statisticsService != null && statisticsService.isAfk(uuid),
                    player -> modeService != null ? modeService.getActiveMode(player)
                        : net.knightsandkings.knk.core.domain.users.ActiveMode.NONE,
                    uuid -> siegeService == null || siegeService.runningMatchOf(uuid).isEmpty() ? null
                        : new net.knightsandkings.knk.paper.map.PaperOnlinePlayerSnapshot.MinigameMatch("siege",
                            siegeService.runningMatchApiId(uuid))),
                getLogger());
            // Managed WorldGuard regions: parent + priority + category flags for Town/District/Structure/Gate regions,
            // applied when a world task's region gets its final name and repaired at every startup
            // (docs/architecture/managed-worldguard-regions.md).
            // PandiO/knk-workspace#985: and the landmarks' own regions (LANDMARK kind, LD13)
            this.managedRegions = new ManagedRegionsBootstrap(this, ManagedRegionsBootstrap.readConfig(this),
                townsQueryApi, districtsQueryApi, structuresQueryApi, domainCatalogQueryApi, apiClient.getLandmarksApi());
            // KNG-56: every domain's AllowEntry/AllowExit onto its region as flags WorldGuard saves, so the rules hold
            // while the API is down. Startup + periodic sync; a newly finalized region is synced right away.
            this.domainAccessSync = new net.knightsandkings.knk.paper.regions.access.DomainAccessFlagSync(this,
                apiClient.getDomainAccessRulesApi(),
                net.knightsandkings.knk.paper.regions.access.DomainAccessFlagSync.Settings.read(this));
            wgRegionIdHandler.setRegionFinalizer((regionId, domainType, parentRegionId, world) -> {
                managedRegions.finalizeNewRegion(regionId, domainType, parentRegionId, world);
                domainAccessSync.syncNow().exceptionally(error -> null);
            });
            // KNG-255: a new sub-region is already a copy of its main region; the access sync adds knk-domain-id. It
            // waits a few seconds: the API stores the sub-region's final name only after this rename answered, and a sync
            // before that would see a region with access flags that no domain lists yet and clear them.
            wgRegionIdHandler.setSubRegionFinalizer((subRegionId, mainRegionId, world) ->
                getServer().getScheduler().runTaskLater(this, () -> domainAccessSync.syncNow().exceptionally(error -> null), 100L));
            // Overview map L1 (PandiO/knk-workspace#735): domain region outlines to the API, only with map.reporting.enabled.
            if (mapReporting.enabled()) {
                managedRegions.afterRepair(specs -> mapReporting.reportDomainRegions(
                    net.knightsandkings.knk.paper.map.MapReporting.domainRegions(specs)));
                wgRegionIdHandler.setRenameListener(mapReporting::regionRenamed);
                // PandiO/knk-workspace#750: the repair never sees sub-regions; every access sync lists them.
                domainAccessSync.afterSync(rules -> mapReporting.reportSubRegions(
                    net.knightsandkings.knk.paper.map.MapReporting.subRegions(rules)));
            }
            managedRegions.scheduleStartupRepair();
            domainAccessSync.setFallbackPolling(fallbackPolling); // S3 (#182): DomainAccessChanged is pushed
            domainAccessSync.schedule();
            // KNG-112: domains from before the API stored worlds get theirs from where their regions are.
            new net.knightsandkings.knk.paper.regions.DomainWorldBackfillReporter(this, apiClient.getDomainWorldBackfillApi())
                .schedule(net.knightsandkings.knk.paper.regions.access.DomainAccessFlagSync.Settings.read(this).delayTicks());
            
            // Register Location handler
            LocationTaskHandler locationHandler = new LocationTaskHandler(worldTasksApi, this);
            worldTaskHandlerRegistry.registerHandler(locationHandler);
            worldTaskHandlerRegistry.registerHandler("LocationSelection", locationHandler);

            // Register ItemScan handler (docs/specs/items/IMPLEMENTATION_PLAN.md §5) - player-
            // driven, not headless (see ItemScanTaskHandler's javadoc), so it's registered here
            // alongside Location/WgRegionId rather than on headlessWorldTaskPoller below.
            // ItemBlueprint has no dedicated "scan result" field the way GateDoor has
            // BlockSnapshots, so the live FormConfiguration binds the WorldTask panel onto the
            // real DefaultDisplayName field instead (see ACTIVE_SESSIONS.md's Items Phase 4/5
            // row) - meaning the FormField's own fieldName ("defaultDisplayName") will never
            // match this handler's field-name registration. Also register by taskType
            // ("ItemScan"), the same dual-registration WorldTaskHandlerRegistry.getHandler
            // already supports and LocationTaskHandler already uses (its "LocationSelection"
            // alias below) for exactly this kind of mismatch.
            ItemScanTaskHandler itemScanHandler = new ItemScanTaskHandler(worldTasksApi, this);
            worldTaskHandlerRegistry.registerHandler(itemScanHandler);
            worldTaskHandlerRegistry.registerHandler("ItemScan", itemScanHandler);

            // Register KitScan handler (docs/specs/kits/DESIGN.md §6) - player-driven like
            // ItemScan. This registration is what makes the generic /knk task-claim <linkCode>
            // work for KitScan (/knk kitscan claim is only a shortcut into the same claim
            // command). Registered by taskType too, for the same reason as ItemScan above: the
            // Kit form binds the WorldTask panel onto a real Kit field, so the claimed task's
            // fieldName won't be "KitScan" and KnkTaskClaimCommand resolves by taskType first.
            KitScanTaskHandler kitScanHandler = new KitScanTaskHandler(worldTasksApi, this);
            worldTaskHandlerRegistry.registerHandler(kitScanHandler);
            worldTaskHandlerRegistry.registerHandler("KitScan", kitScanHandler);

            // Start lightweight HTTP server for the API's region callbacks (region-http.bind-address/port,
            // default 127.0.0.1:8081). With api.auth.api-key set, callers must send it as X-API-Key.
            regionHttpServer = new RegionHttpServer(this, wgRegionIdHandler,
                config.regionHttp().bindAddress(), config.regionHttp().port(), config.api().auth().apiKey());
            // P2c (PandiO/knk-workspace#677): the territory lookup for the API's InsideTerritory rule, answered from the
            // territory cache; 503 ("territory unavailable", a warning in the API) while production.enabled is off.
            regionHttpServer.setTerritoryLookup(new net.knightsandkings.knk.paper.http.TerritoryLookupHandler(
                () -> territoryModule == null ? null : territoryModule.service(),
                new net.knightsandkings.knk.paper.regions.RegionUnionOutlines(
                    () -> com.sk89q.worldguard.WorldGuard.getInstance().getPlatform().getRegionContainer().getLoaded()),
                () -> getServer().getWorlds().isEmpty() ? null : getServer().getWorlds().get(0).getName(),
                runnable -> getServer().getScheduler().runTask(this, runnable)));
            regionHttpServer.start();

            // Start temp region retention task (regions.temp-retention.days, default 14; never deletes a region a domain
            // or, since PandiO/knk-workspace#34, a lootbox spawn area, since #946 a production area uses; a landmark is a
            // domain since #985). KNG-258: also orphaned domain sub-regions, counted from when they were orphaned.
            tempRegionRetentionTask = new TempRegionRetentionTask(this,
                    Math.max(1, getConfig().getLong("regions.temp-retention.days", 14)), managedRegions::protectsFromCleanup,
                    TempRegionRetentionTask.regionUsageVia(domainsQueryApi, apiClient.getLootboxesQueryApi(),
                        apiClient.getProductionSurveyApi()),
                    domainAccessSync::listsSubRegion);
            // PandiO/knk-workspace#269: temp regions the API released (abandoned drafts) go without the 14-day wait.
            tempRegionRetentionTask.setReleasePass(new net.knightsandkings.knk.paper.tasks.TempRegionReleasePass(
                    apiClient.getTempRegionReleasesApi(), worldTaskLeases.serverId(),
                    net.knightsandkings.knk.paper.tasks.TempRegionReleasePass.worldGuard(this), managedRegions::protectsFromCleanup,
                    TempRegionRetentionTask.regionUsageVia(domainsQueryApi, apiClient.getLootboxesQueryApi(),
                        apiClient.getProductionSurveyApi()),
                    wgRegionIdHandler::isHandlingTask),
                    getConfig().getLong("regions.temp-retention.release-interval-minutes", 5));
            tempRegionRetentionTask.start();

            // Item identity (PandiO/knk-workspace#141): off by default (items.identity.enabled /.convert-on-obtain);
            // with both off, items are built and handled exactly as before.
            var itemIdentitySettings = net.knightsandkings.knk.paper.items.identity.ItemIdentitySettings.fromConfig(getConfig());
            if (itemIdentitySettings.enabled()) {
                itemIdentityService = new net.knightsandkings.knk.paper.items.identity.ItemIdentityService(
                    this, apiClient.getItemIdentityApi(), itemIdentitySettings, getLogger());
                itemIdentityService.start();
                if (itemIdentitySettings.convertOnObtain()) {
                    getServer().getPluginManager().registerEvents(
                        new net.knightsandkings.knk.paper.items.identity.ItemConversionListener(itemIdentityService), this);
                }
            }

            // Territory (PandiO/knk-workspace#689): chunk cache, lookup on chunk crossings, conflict report; only with
            // production.enabled (default false, A21). Off, nothing is built, listened to or sent.
            var territorySettings = net.knightsandkings.knk.paper.territory.TerritoryConfig.read(getConfig());
            if (territorySettings.enabled()) {
                territoryModule = new net.knightsandkings.knk.paper.territory.TerritoryModule(this, territorySettings,
                    apiClient.getTerritoryApi(), structuresQueryApi,
                    (method, argument) -> realtimeService != null && realtimeService.send(method, argument));
                territoryModule.start();
            }

            // Yield-area surveys (PandiO/knk-workspace#679): the survey queue, async chunk snapshot surveys, notable-change
            // requests and the CaptureRadius world task; only with production.enabled (default false, A21).
            var surveySettings = net.knightsandkings.knk.paper.production.SurveyConfig.read(getConfig());
            areaOutlineRenderer = new net.knightsandkings.knk.paper.production.AreaOutlineRenderer(this);
            if (surveySettings.enabled()) {
                surveyModule = new net.knightsandkings.knk.paper.production.SurveyModule(this, surveySettings,
                    apiClient.getProductionSurveyApi(), harvestPlaceholders()); // #134: regenerating blocks count
                surveyModule.start();
                if (worldTaskHandlerRegistry != null && worldTasksApi != null) {
                    worldTaskHandlerRegistry.registerHandler(net.knightsandkings.knk.core.production.survey.CaptureRadius.TASK_TYPE,
                        new net.knightsandkings.knk.paper.production.CaptureRadiusTaskHandler(worldTasksApi, areaOutlineRenderer,
                            task -> getServer().getScheduler().runTask(this, task)));
                }
            }

            // Transport lanes (PandiO/knk-workspace#681): the headless lane measurer over the road snapshot (read-only) and the
            // road connections; only with production.enabled (default false, A21).
            var laneSettings = net.knightsandkings.knk.paper.production.LaneConfig.read(getConfig());
            if (laneSettings.enabled()) {
                laneModule = new net.knightsandkings.knk.paper.production.LaneModule(this, laneSettings,
                    apiClient.getTransportLanesApi(),
                    world -> roadNetworkCache == null ? null : roadNetworkCache.snapshot(world),
                    () -> config == null ? null : config.navigation().routerParameters());
                laneModule.start();
            }

            // Start headless WorldTask poller (webapp-initiated tasks that need no player)
            headlessWorldTaskPoller = new HeadlessWorldTaskPoller(worldTasksApi, this, worldTaskLeases.serverId());
            headlessWorldTaskPoller.registerHandler(new GateBlockScanTaskHandler(gateDoorsApi, worldTasksApi, this));
            headlessWorldTaskPoller.registerHandler(new MinecraftCatalogScanTaskHandler(
                apiClient.getMinecraftCatalogApi(), worldTasksApi, this));
            headlessWorldTaskPoller.start();

            // #180: renew the claims this server holds (the API releases a claim after 3 min without a heartbeat), and
            // hand back what the API still has this server holding from before a restart.
            long heartbeatTicks = Math.max(10L, getConfig().getLong("world-tasks.heartbeat-interval-seconds", 60L)) * 20L;
            worldTaskHeartbeatTask = getServer().getScheduler().runTaskTimerAsynchronously(this,
                () -> worldTaskLeases.heartbeatAll(), heartbeatTicks, heartbeatTicks);
            worldTaskLeases.releaseOrphans()
                .thenAccept(count -> {
                    if (count > 0) {
                        getLogger().info("Handed back " + count + " world task(s) this server held before it restarted");
                    }
                })
                .exceptionally(ex -> {
                    getLogger().warning("World task resync failed (the API releases them when their lease runs out): " + ex.getMessage());
                    return null;
                });

            // Promotion effects etc. for writes made through the web app (not a plugin command)
            playerNotificationPoller = new PlayerNotificationPoller(
                apiClient.getPlayerNotificationsApi(), this);
            // Realtime S2 (#179): no HTTP poll while the hub pushes; a drain on every (re)connect instead.
            playerNotificationPoller.setHubConnected(fallbackPolling::connected);
            playerNotificationPoller.start();
            // PandiO/knk-workspace#485: while the hub pushes (no poll), a join drains what waited for this player.
            final PlayerNotificationPoller joinDrainPoller = playerNotificationPoller;
            getServer().getPluginManager().registerEvents(new net.knightsandkings.knk.paper.tasks.NotificationJoinDrain(
                fallbackPolling::connected, joinDrainPoller::drainNow,
                drain -> getServer().getScheduler().runTaskLater(this, drain,
                    net.knightsandkings.knk.paper.tasks.NotificationJoinDrain.DELAY_TICKS)), this);
            
            getLogger().info("WorldTaskHandlerRegistry initialized with handlers");
            
            // Data access factory over the one CacheManager built above. A second CacheManager used to be
            // created here: UserManager kept the first one's user cache while everything else (usersDataAccess,
            // PlayerListener, KnkPermissible, ModeService, metrics, clearAll) used this one (KNG-81).
            // KNG-171: while connectivity is DOWN, gateway reads answer from the caches without calling the API.
            this.dataAccessFactory = new DataAccessFactory(config.cache().entities(), this::isApiSkippedWhileDown);
            this.usersDataAccess = dataAccessFactory.createUsersDataAccess(
                cacheManager.getUserCache(),
                usersQueryApi,
                usersCommandApi
            );
            this.townsDataAccess = dataAccessFactory.createTownsDataAccess(
                cacheManager.getTownCache(),
                townsQueryApi
            );
            this.enchantmentDefinitionsDataAccess = dataAccessFactory.createEnchantmentDefinitionsDataAccess(
                config.cache().ttl(),
                enchantmentDefinitionsQueryApi
            );
            // KNG-262: its own entities.itemBlueprints TTL; /knk cache refresh drops it after a web-app edit.
            this.itemBlueprintsDataAccess = dataAccessFactory.createItemBlueprintsDataAccess(itemBlueprintsQueryApi);
            cacheManager.registerRefreshHook("item blueprints", itemBlueprintsDataAccess::invalidateAll);
            this.kitsDataAccess = dataAccessFactory.createKitsDataAccess(
                config.cache().ttl(),
                kitsQueryApi
            );
            this.menuTemplatesDataAccess = dataAccessFactory.createMenuTemplatesDataAccess(
                config.cache().ttl(),
                menuTemplatesQueryApi
            );
            this.permissionsDataAccess = dataAccessFactory.createPermissionsDataAccess(permissionsApi);
            if (getConfig().getBoolean("cache.entities.permissions.resolve-from-effective-set", true)) {
                // KNG-107: one API call per player per TTL instead of one per node checked.
                permissionsDataAccess.resolveFromEffectiveSets(java.time.Duration.ofSeconds(
                    Math.max(0, getConfig().getInt("cache.entities.permissions.effective-set-stale-seconds", 90))));
            }
            this.offlineSecurity = createOfflineSecurity();
            this.knkPermissible = new KnkPermissible(cacheManager.getUserCache(), permissionsDataAccess, offlineSecurity);
            // Gate pass-through (and navigation's gate verdicts) honour KnK's permission model as well as Bukkit's.
            net.knightsandkings.knk.paper.gates.GatePassThroughRules.setPermissionCheck((player, node) ->
                player.hasPermission(node) || (knkPermissible != null && knkPermissible.hasPermission(player, node)));
            // So do menu items' visibility/action permissions and the permission-node condition (PandiO/knk-workspace#158).
            net.knightsandkings.knk.paper.menu.MenuPermissions.setCheck((player, node) ->
                player.hasPermission(node) || (knkPermissible != null && knkPermissible.hasPermission(player, node)));
            // A grant or group change made in the web app shows in game within the 30 s cache time;
            // /knk cache refresh applies it at once.
            cacheManager.registerRefreshHook("permissions", permissionsDataAccess::invalidateAll);
            // Hands back the world's Game Settings default mode when the hold ends; the manager is
            // created later (initializeGameSettings), so it's read when a hold ends.
            this.joinLoadingGuard = new JoinLoadingGuard(this, knkPermissible, player -> gameSettingsManager != null
                ? gameSettingsManager.gameModeFor(player.getWorld()) : org.bukkit.GameMode.SURVIVAL);
            this.modeService = new ModeService(this, knkPermissible, cacheManager.getUserCache(), usersCommandApi);
            this.adminFreezeManager = new net.knightsandkings.knk.paper.user.AdminFreezeManager();
            modeService.setOfflineStore(offlineSecurity);
            adminFreezeManager.setOfflineStore(offlineSecurity);
            // PandiO/knk-workspace#155: frozen players get flight allowed while frozen (not kicked for hanging in the air)
            this.freezeFlightGuard = new net.knightsandkings.knk.paper.freeze.FreezeFlightGuard(this);
            getServer().getPluginManager().registerEvents(freezeFlightGuard, this);
            adminFreezeManager.setFreezeHook((uuid, frozenNow) -> {
                if (frozenNow) {
                    freezeFlightGuard.frozen(uuid, net.knightsandkings.knk.core.freeze.FreezeFlightLedger.Source.ADMIN);
                } else {
                    freezeFlightGuard.released(uuid, net.knightsandkings.knk.core.freeze.FreezeFlightLedger.Source.ADMIN);
                }
                // destination engine phase 4 (#62, DESIGN § 8): a freeze change re-checks running routes at once
                // (any thread; nothing happens with navigation.destination-engine off)
                if (navigationService != null) {
                    navigationService.revalidateSoon();
                }
                // PandiO/knk-workspace#170: a static red "Frozen by <staff> for: <reason>" boss bar while staff hold
                // the player (any thread).
                if (enchantmentRuntime != null) {
                    var bars = enchantmentRuntime.effectBossBars();
                    String label = net.knightsandkings.knk.paper.enchantment.display.EffectBossBars.staffFreezeLabel(
                            adminFreezeManager.frozenBy(uuid), adminFreezeManager.reasonFor(uuid));
                    if (getServer().isPrimaryThread()) {
                        bars.staffFrozen(uuid, frozenNow, label);
                    } else if (isEnabled()) {
                        getServer().getScheduler().runTask(this, () -> bars.staffFrozen(uuid, frozenNow, label));
                    }
                }
            });
            startOfflineSecurityTasks();
            initPrivateMessaging();
            initChatTokens();
            this.rankHierarchy = new net.knightsandkings.knk.paper.commands.support.RankHierarchy(usersQueryApi);
            this.minecraftMaterialRefsDataAccess = dataAccessFactory.createMinecraftMaterialRefsDataAccess(
                config.cache().ttl(),
                minecraftMaterialRefsQueryApi
            );
            this.gradesDataAccess = dataAccessFactory.createGradesDataAccess(
                config.cache().ttl(),
                gradesQueryApi
            );
            // KNG-6: the grade table (enchant-book level-cap divisors), readable synchronously from click handlers.
            startGradeCatalogRefresh();
            this.tagsDataAccess = dataAccessFactory.createTagsDataAccess(
                config.cache().ttl(),
                tagsQueryApi
            );
            this.domainCatalogDataAccess = dataAccessFactory.createDomainCatalogDataAccess(
                config.cache().ttl(),
                domainCatalogQueryApi
            );
            getLogger().info("Cache manager initialized with TTL: " + config.cache().ttl());
            getLogger().info("Data access factory initialized with entity-specific settings");

            // InventoryMenu Phase 7 (docs/specs/inventory-menu/IMPLEMENTATION_PLAN.md,
            // DESIGN_REVIEW.md §2.1 (updated)/§2.5): the in-house anvil-capture
            // component replacing ChatCaptureManager for InventoryMenu's search/
            // filter text input specifically - built before MenuService since
            // MenuService now depends on it directly.
            this.anvilCaptureManager = new AnvilCaptureManager(this);
            getServer().getPluginManager().registerEvents(anvilCaptureManager, this);
            getLogger().info("InventoryMenu anvil-capture component initialized (Phase 7)");

            // InventoryMenu Phase 2 (docs/specs/inventory-menu/IMPLEMENTATION_PLAN.md):
            // rendering engine wiring, built on Phase 1's menuTemplatesDataAccess above.
            this.menuSessionRegistry = new MenuSessionRegistry();
            this.openMenuContextRegistry = new OpenMenuContextRegistry();
            // InventoryMenu Phase 8 (docs/specs/inventory-menu/IMPLEMENTATION_PLAN.md):
            // MenuContentSourceRegistry wired before MenuRenderer since it now
            // depends on it directly - a content-source-backed section's page
            // content comes from a real paged/cursor query against the
            // registered source, not from an in-memory items() list. The one
            // real source shipped with this phase is backed by the already-
            // existing itemBlueprintsDataAccess gateway above, not a synthetic
            // dataset.
            this.menuContentSourceRegistry = new MenuContentSourceRegistry<>();
            // InventoryMenu Phase 6 (docs/specs/inventory-menu/IMPLEMENTATION_PLAN.md,
            // DESIGN_REVIEW.md §2.2) action/condition registries; Phase 7 extends the
            // same two in place with the preset library.
            this.menuActionRegistry = new ActionRegistry<>();
            this.menuConditionRegistry = new ConditionRegistry<>();
            // InventoryMenu Phase 9 (E2): getter-chain roots ($player$ + feature roots).
            this.menuVariableRegistry = new MenuVariableProviderRegistry<>();
            MenuFeatureRegistries menuRegistries = new MenuFeatureRegistries(
                menuActionRegistry, menuConditionRegistry, menuContentSourceRegistry, menuVariableRegistry
            );

            // InventoryMenu Phase 9 (E2): every menu feature registers its roots,
            // content sources, actions and conditions HERE - before
            // MenuDefinitionValidationRunner below, which locks all four registries
            // (a later registration throws). Engine defaults first. Siege Phase 8b:
            // add the SiegeMenuFeature to this list.
            // Content port CP2: /kit and the kits.overview menu share one grant path.
            this.kitGrantFlow = new net.knightsandkings.knk.paper.kit.KitGrantFlow(
                MenuService.mainThreadExecutor(this), kitsCommandApi, itemBlueprintsDataAccess,
                minecraftMaterialRefsDataAccess, knkPermissible, cacheManager.getUserCache()
            );
            initializeKitGrantDelivery();
            // Reward inbox (#684): read per grant, so kits place exactly as before while production.enabled is off.
            this.kitGrantFlow.setRewardRouter(this::kitRewardRouter);
            // Content port CP3/CP8: title brackets are seeded data - cache the list for 10 minutes.
            this.titleBracketsDataAccess = new net.knightsandkings.knk.core.dataaccess.TitleBracketsDataAccess(
                apiClient.getTitleBracketsQueryApi(), java.time.Duration.ofMinutes(10)
            );
            this.permissionGroupsDataAccess = new net.knightsandkings.knk.core.dataaccess.PermissionGroupsDataAccess(
                apiClient.getPermissionGroupsQueryApi(), java.time.Duration.ofMinutes(2), java.time.Clock.systemUTC()
            );
            // Content port CP8: /knk user, /freeze|/unfreeze and the Player manager share one service.
            this.userAdminService = new net.knightsandkings.knk.paper.user.UserAdminService(
                MenuService.mainThreadExecutor(this), usersDataAccess, usersCommandApi, apiClient.getPermissionGroupsQueryApi(),
                rankHierarchy, modeService, adminFreezeManager,
                // After a group/title change: redraw the target's tab-list team and footer (KNG-7).
                (player, summary) -> net.knightsandkings.knk.paper.utils.ScoreboardUtil.setScoreboard(List.of(player), knkPermissible, summary)
            );
            // KNG-24: knk.admin.user.* checked through KnkPermissible as well as Bukkit.
            this.userAdminService.setPermissions(commandPermissions());
            if (permissionsDataAccess != null) {
                // KNG-107: a change made in game applies at once instead of after the set's TTL.
                this.userAdminService.setPermissionsChanged(userId -> {
                    permissionsDataAccess.invalidateEffective(userId);
                    return permissionsDataAccess.preload(userId);
                });
            }
            // Salary on join (offline gap) and every hour online; the scoreboard is redrawn after a payout.
            this.salaryPayoutScheduler = new net.knightsandkings.knk.paper.user.SalaryPayoutScheduler(
                this, usersCommandApi, cacheManager.getUserCache(), usersDataAccess,
                (player, summary) -> net.knightsandkings.knk.paper.utils.ScoreboardUtil.setScoreboard(List.of(player), knkPermissible, summary)
            );
            getServer().getPluginManager().registerEvents(salaryPayoutScheduler, this);
            salaryPayoutScheduler.start();
            startTelemetry();
            startWorldAnalytics();
            startDomainDiscovery();
            startStatistics();
            // Rank changes made outside the plugin (web app, expiring temporary rank) show right away.
            if (playerNotificationPoller != null) {
                playerNotificationPoller.setRankChangedHandler(userAdminService::resyncDisplay);
            }
            // Domain discovery (KNG-20): registered even with discovery.enabled false - the hub's
            // Discoveries tile reads its root, and the menu still lists past discoveries. Discovery staff
            // see types switched off in the web app tagged "Disabled" in the menu head.
            String discoveryStaffNode = net.knightsandkings.knk.paper.commands.DiscoveryAdminCommand.NODE;
            this.discoveriesMenuFeature = new net.knightsandkings.knk.paper.menu.content.DiscoveriesMenuFeature(
                apiClient.getDiscoveriesApi(), cacheManager.getUserCache(), java.time.Clock.systemUTC(),
                player -> player.hasPermission(discoveryStaffNode)
                    || (knkPermissible != null && knkPermissible.hasPermission(player, discoveryStaffNode))
            );
            // A discovery reset made in the web app: drop the cached menu data and re-sync the online
            // player's tracking (the same path /knk discovery reset takes, see its afterReset below).
            if (playerNotificationPoller != null) {
                playerNotificationPoller.setDiscoveryResetHandler(this::afterDiscoveryReset);
            }
            // Currency ledger Phase 3: player payments. Name lookups are vanish-safe (VisiblePlayers).
            var currencySettings = net.knightsandkings.knk.paper.currency.CurrencySettings.from(getConfig());
            this.playerCurrencyService = new net.knightsandkings.knk.paper.currency.PlayerCurrencyService(
                MenuService.mainThreadExecutor(this), apiClient.getCurrencyApi(), usersDataAccess, cacheManager.getUserCache(),
                knkPermissible::checkAsync,
                new net.knightsandkings.knk.paper.currency.VisiblePlayers(org.bukkit.Bukkit::getPlayerExact, org.bukkit.Bukkit::getOnlinePlayers),
                currencySettings, java.time.Clock.systemUTC(),
                // The /pay confirmation expiry notice (main thread; cancelled when settled or on quit).
                (delay, task) -> getServer().getScheduler().runTaskLater(this, task, Math.max(1L, delay.toMillis() / 50L))::cancel
            );
            // KNG-107: tab completion offers only what the player holds (cached; a miss is asked in the background).
            this.playerCurrencyService.setCachedPermissions(commandPermissions()::hasForCompletion);
            if (playerNotificationPoller != null) {
                // "You received N coins from X" - right away when online, else on the next join.
                var paymentHandler = new net.knightsandkings.knk.paper.currency.PaymentNotificationHandler(
                    currencySettings, uuid -> usersDataAccess.refreshAsync(uuid));
                playerNotificationPoller.setPaymentReceivedHandler(paymentHandler::handle);
                // Currency Phase 5: anomaly alerts for online staff with knk.admin.currency.alerts.
                var alertNotifier = new net.knightsandkings.knk.paper.currency.CurrencyAlertNotifier(
                    currencySettings, knkPermissible::checkAsync, org.bukkit.Bukkit::getOnlinePlayers,
                    MenuService.mainThreadExecutor(this));
                playerNotificationPoller.setCurrencyAlertHandler(alertNotifier::handle);
            }
            // Player statistics (KNG-34): the privacy menu is registered even with statistics.enabled
            // false - choosing who sees your statistics records nothing.
            this.statisticsVisibilityMenuFeature = new net.knightsandkings.knk.paper.menu.content.StatisticsVisibilityMenuFeature(
                apiClient.getStatisticsApi(), cacheManager.getUserCache(), MenuService.mainThreadExecutor(this),
                java.time.Clock.systemUTC()
            );
            getServer().getPluginManager().registerEvents(statisticsVisibilityMenuFeature, this);
            // KNG-34 link 5: statistics and leaderboard menus - reads only, also with statistics.enabled false.
            this.statisticsMenuFeature = new net.knightsandkings.knk.paper.menu.content.StatisticsMenuFeature(
                apiClient.getStatisticsApi(), cacheManager.getUserCache(), java.time.Clock.systemUTC());
            this.leaderboardsMenuFeature = new net.knightsandkings.knk.paper.menu.content.LeaderboardsMenuFeature(
                apiClient.getLeaderboardsApi(), cacheManager.getUserCache(), java.time.Clock.systemUTC());
            getServer().getPluginManager().registerEvents(statisticsMenuFeature, this);
            getServer().getPluginManager().registerEvents(leaderboardsMenuFeature, this);
            // Storage terminals, displays and structure menus (PandiO/knk-workspace#74). The menu feature is always
            // registered so the seeded menus validate; with production.enabled off its menus are blocked below (A21) and the
            // terminal module is not built.
            initializeStorageTerminals();
            // Reward inbox (PandiO/knk-workspace#684): only with production.enabled (A21).
            initializeRewardInbox();
            // Shop menus and the sell menu (PandiO/knk-workspace#687): only with production.enabled (A21).
            initializeShops();
            // Player harvesting and block regeneration (PandiO/knk-workspace#134): only with production.enabled (A21).
            initializeHarvesting();
            this.structuresMenuFeature = new net.knightsandkings.knk.paper.menu.content.StructuresMenuFeature(
                apiClient.getStructureMenusApi(), cacheManager.getUserCache(), java.time.Clock.systemUTC(),
                MenuService.mainThreadExecutor(this),
                player -> player.hasPermission(net.knightsandkings.knk.paper.menu.content.StructuresMenuFeature.STAFF_NODE)
                    || (knkPermissible != null && knkPermissible.hasPermission(player,
                        net.knightsandkings.knk.paper.menu.content.StructuresMenuFeature.STAFF_NODE)),
                this::townAt, structuresStaffTools(), () -> menuService);
            List<MenuFeature> menuFeatures = List.of(
                registries -> {
                    MenuVariableContext.registerDefaults(registries.variables());
                    MenuContentSourceHandlers.registerDefaults(registries.contentSources(), itemBlueprintsDataAccess);
                    MenuActionHandlers.registerDefaults(registries.actions());
                    MenuConditionHandlers.registerDefaults(registries.conditions());
                },
                new ExampleDomainMenuFeature(),
                new HubMenuFeature(),
                new net.knightsandkings.knk.paper.menu.content.KitsMenuFeature(
                    kitsDataAccess, itemBlueprintsDataAccess, minecraftMaterialRefsDataAccess, kitGrantFlow,
                    java.time.Clock.systemUTC()),
                new net.knightsandkings.knk.paper.menu.content.ProfileMenuFeature(
                    usersQueryApi, cacheManager.getUserCache(), titleBracketsDataAccess),
                new net.knightsandkings.knk.paper.menu.content.ItemsCatalogMenuFeature(
                    itemBlueprintsDataAccess, minecraftMaterialRefsDataAccess, apiClient.getCategoriesQueryApi(),
                    java.time.Clock.systemUTC()),
                new net.knightsandkings.knk.paper.menu.content.PremiumMenuFeature(
                    permissionGroupsDataAccess, usersQueryApi, cacheManager.getUserCache()),
                new net.knightsandkings.knk.paper.menu.content.UserManagerMenuFeature(
                    userAdminService, usersQueryApi, cacheManager.getUserCache(), titleBracketsDataAccess,
                    permissionGroupsDataAccess, org.bukkit.Bukkit::getOnlinePlayers, this::askStaffReason),
                discoveriesMenuFeature,
                // Teleport menu (KNG-17 Phase 6): the engine starts later in onEnable, hence the supplier.
                new net.knightsandkings.knk.paper.menu.content.TeleportMenuFeature(() -> teleportMenuParts),
                // Siege Phase 8b: the siege menus. SiegeService is created later (initializeSiege),
                // so the feature looks it up on every call.
                new net.knightsandkings.knk.paper.siege.SiegeMenuFeature(() -> siegeService),
                // Siege shop L3 (#868): the shop menus' ids, always registered so the seeds validate; the service is
                // created later (initializeSiegeShop) and null with siege.shop.enabled off.
                new net.knightsandkings.knk.paper.siege.shop.SiegeShopMenuFeature(() -> siegeShop),
                // Siege shop L4 (#869): the Siege unlocks menu (coins and title level; refused during a match).
                new net.knightsandkings.knk.paper.siege.unlocks.SiegeUnlocksMenuFeature(
                    apiClient.getSiegeWeaponUnlocksApi(),
                    uuid -> cacheManager.getUserCache().getStale(uuid)
                        .map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null),
                    uuid -> siegeService != null && siegeService.runningMatchOf(uuid).isPresent(),
                    MenuService.mainThreadExecutor(this), java.time.Clock.systemUTC()),
                statisticsVisibilityMenuFeature,
                statisticsMenuFeature,
                leaderboardsMenuFeature,
                structuresMenuFeature,
                // Shop menus (PandiO/knk-workspace#687): always registered so the seeded menus validate; blocked below when off.
                new net.knightsandkings.knk.paper.production.shop.ShopMenuFeature(() -> shopService, () -> sellModule)
            );
            menuFeatures.forEach(feature -> feature.registerMenuHandlers(menuRegistries));

            MenuRenderer menuRenderer = new MenuRenderer(
                minecraftMaterialRefsDataAccess, menuContentSourceRegistry, menuConditionRegistry, menuVariableRegistry,
                MenuService.mainThreadExecutor(this)
            );
            this.menuService = new MenuService(
                this, menuTemplatesDataAccess, menuSessionRegistry, openMenuContextRegistry, menuRenderer,
                anvilCaptureManager, new MenuRefreshSchedule()
            );
            // Alpha cross-play finding 2026-10-24: delayed menu switches for Bedrock (Floodgate) players.
            java.util.function.Predicate<java.util.UUID> bedrockPlayers = net.knightsandkings.knk.paper.menu.FloodgatePlayers.detect(
                getServer().getPluginManager().getPlugin("floodgate"), getLogger());
            int bedrockTransitionTicks = Math.min(20, getConfig().getInt("menus.bedrock-transition-delay-ticks", 3));
            menuService.configureBedrockTransitions(bedrockPlayers, bedrockTransitionTicks);
            initializeMenuOpenerItem(bedrockPlayers, bedrockTransitionTicks);
            initializeBedrockBlockResync(bedrockPlayers);
            getLogger().info("InventoryMenu rendering engine initialized (Phase 2 + 9)");
            if (telemetryHooks != null) {
                menuService.addObserver(telemetryHooks); // menu.opened / menu.action / menu.click (KNG-34 link 6)
            }
            // PandiO/knk-workspace#74: the overview's Town filter starts on the player's town; off, the menus are blocked.
            menuService.addObserver(structuresMenuFeature);
            if (!getConfig().getBoolean(net.knightsandkings.knk.paper.production.SurveyConfig.ENABLED_KEY, false)) {
                net.knightsandkings.knk.paper.menu.content.StructuresMenuFeature.MENU_KEYS.forEach(
                    key -> menuService.blockMenu(key, "production is switched off (production.enabled: false)"));
                // PandiO/knk-workspace#687: the shop menus too.
                net.knightsandkings.knk.core.production.shop.ShopMenuKeys.MENU_KEYS.forEach(
                    key -> menuService.blockMenu(key, "production is switched off (production.enabled: false)"));
            }
            if (menuFunnelRecorder != null) {
                menuService.addObserver(menuFunnelRecorder); // anonymous menu funnels (KNG-34 link 7)
            }

            getServer().getPluginManager().registerEvents(
                new MenuClickListener(
                    openMenuContextRegistry, menuSessionRegistry, menuActionRegistry, menuConditionRegistry, menuService,
                    menuVariableRegistry
                ), this
            );
            getServer().getPluginManager().registerEvents(
                new MenuLifecycleListener(menuService, openMenuContextRegistry), this
            );
            getServer().getPluginManager().registerEvents(
                new MenuControlHintListener(openMenuContextRegistry), this
            );
            // InventoryMenu Phase 9 (E4): one sync task repaints every due open menu per tick.
            new MenuAutoRefreshTask(menuService).runTaskTimer(this, 1L, 1L);
            getLogger().info("InventoryMenu conditional actions + preset library initialized (Phase 6 + 7)");

            // InventoryMenu Phase 3 (docs/specs/inventory-menu/IMPLEMENTATION_PLAN.md,
            // DESIGN_REVIEW.md §1) + Phase 6: validate every registered menu's variable
            // bindings and action/condition registry references now, at enable, not
            // lazily on first render - a broken menu is blocked in menuService and
            // refuses to open for any player, rather than surfacing as a silent blank/
            // literal-text tooltip or a click-time failure the first time someone
            // happens to open it or click it.
            MenuDefinitionValidationRunner.runAtStartup(menuTemplatesDataAccess, menuService, getLogger(), menuRegistries);
            // Playtest 2026-10-24: menus skipped while the API was down are validated as soon as it is back.
            getServer().getPluginManager().registerEvents(new net.knightsandkings.knk.paper.menu.MenuValidationRecoveryListener(menuService), this);
            getLogger().info("InventoryMenu variable resolution + load-time validation initialized (Phase 3 + 6 + 8 + 9)");

            // Create domain resolver for mapping WG region IDs to domain entities. Built before the
            // enchantment runtime, whose Town/District combat safezones (KNG-11) read it; the
            // constructor does no I/O.
            this.regionDomainResolver = new RegionDomainResolver(
                townsQueryApi,
                districtsQueryApi,
                structuresQueryApi,
                domainsQueryApi,
                cacheManager.getTownCache(),
                cacheManager.getDistrictCache(),
                cacheManager.getStructureCache()
            );
            
            // Wire resolver into cache manager for metrics tracking
            cacheManager.setRegionResolver(regionDomainResolver);
            // KNG-104: /knk cache refresh forgets the region → domain map too (registered before the navigation hooks)
            cacheManager.registerRefreshHook("region domains", regionDomainResolver::clearRegionCache);

            // KNG-11: hits the siege rules allow stay exempt, so enchantments keep working in sieges fought
            // in towns. siegeService is created later (initializeSiege), so it's read per hit.
            initializeEnchantmentRuntime(new WorldGuardCombatSafezones(regionDomainResolver,
                (attacker, victim) -> siegeService != null && siegeService.allowsCombat(attacker, victim)));
            // PandiO/knk-workspace#162: no effect damage (fire, poison, wither, ...) for players in domains unless
            // knk-effect-damage or pvp allows it there; siege members keep the siege's rules (read per hit).
            getServer().getPluginManager().registerEvents(new net.knightsandkings.knk.paper.regions.DomainEffectDamageListener(
                () -> getConfig().getBoolean(net.knightsandkings.knk.paper.regions.DomainEffectDamageListener.ENABLED_PATH, true),
                net.knightsandkings.knk.paper.regions.DomainEffectDamageListener.causes(
                    getConfig().getStringList(net.knightsandkings.knk.paper.regions.DomainEffectDamageListener.CAUSES_PATH),
                    getLogger()::warning),
                regionDomainResolver,
                player -> siegeService != null && siegeService.activeLobbyOf(player.getUniqueId()).isPresent()), this);
            getLogger().info("Registered custom enchantment runtime listeners and /ce command");

            // Teleport engine + staff teleports (docs/specs/teleport, Phase 1) - before the commands,
            // /knk tp delegates to /tp.
            initializeTeleports();

            // Global Game Settings (docs/specs/game-settings, KNG-52) - after the teleports (it shares the
            // /spawn resolver), before registerEvents (PlayerListener uses it).
            initializeGameSettings();

            // Lootboxes Phase 3: world boxes, claims and delivery; commands registered in registerCommands().
            initializeLootboxes();

            // Register commands
            registerCommands();
            takeOverCommandLabels();

            // Register region listeners (WorldGuard)
            // Dedicated executor for region lookup (API prefetch); daemon threads to avoid blocking shutdown.
            regionLookupExecutor = Executors.newFixedThreadPool(
                Math.max(2, Runtime.getRuntime().availableProcessors() / 2),
                r -> {
                    Thread t = new Thread(r, "knk-region-lookup");
                    t.setDaemon(true);
                    return t;
                }
            );
            
            // Create gate control adapter for handling gate open/close
            GateControlPort gateControlPort = new PaperGateControlAdapter(this);
            
            // Create region transition service with both resolver and gate control. The third
            // argument loads a District's gates on demand the first time a player is resolved
            // into it, so a gate created/edited after server start doesn't need a manual
            // /knk gate admin reload - see DistrictGateLoader.
            // Describe-only (accessChecks=false): WorldGuard enforces AllowEntry/AllowExit since KNG-56.
            SimpleRegionTransitionService regionTransitionService = new SimpleRegionTransitionService(
                regionDomainResolver, gateControlPort,
                enteredDomains -> enteredDomains.stream()
                    .filter(domain -> "District".equalsIgnoreCase(domain.domainType()))
                    .forEach(domain -> {
                        if (domain.id() == null) {
                            getLogger().warning("Entered district '" + domain.name()
                                + "' (wgRegionId=" + domain.wgRegionId()
                                + ") resolved with a null domain id; cannot load its gates.");
                            return;
                        }
                        districtGateLoader.loadIfNotAlreadyLoaded(domain.id());
                    }),
                false
            );
            // PandiO/knk-workspace#985 (LD15): a landmark's enter and leave messages only when it has them on
            regionTransitionService.setLandmarkMessages(landmarkMessageSettings);
            landmarkMessageSettings.refresh(apiClient.getLandmarksApi());
            
            // Wire tracker and listener
            this.regionTracker = new WorldGuardRegionTracker(
                regionTransitionService,
                regionDomainResolver,
                regionLookupExecutor,
                this,  // Plugin instance for scheduler access
                Logger.getLogger(WorldGuardRegionTracker.class.getName()),
                true  // Enable console logging; set to false to disable
            );
            registerEvents(regionTracker);
            wireDomainAccess();
            initializeHub();
            initializeAdmission();

            HealthSystem healthSystem = new HealthSystem(gateDoorsApi, this, gateDisplayManager, gateManager);
            this.gateHealthSystem = healthSystem;
            GateDoorHitService gateDoorHitService = new GateDoorHitService(gateManager);

            long fireDurationMillis = getConfig().getLong("gates.fire-duration-seconds", 8) * 1000L;
            double fireDamagePerTick = getConfig().getDouble("gates.fire-damage-per-tick", 2.0);
            GateFireSystem gateFireSystem = new GateFireSystem(healthSystem, gateManager, fireDurationMillis, fireDamagePerTick);
            // KNG-34: effective gate HP loss credited to players (reads the loss only; HP outcomes unchanged).
            // Alpha run 1 (PandiO/knk-workspace#165): the same losses also count towards the siege gate damage reward
            // (siegeService is created later, so the siege sink reads it per hit).
            net.knightsandkings.knk.paper.gates.GateDamageSink gateDamageSink =
                net.knightsandkings.knk.paper.gates.CompositeGateDamageSink.of(
                    statisticsGateSink,
                    new net.knightsandkings.knk.paper.siege.SiegeGateDamageSink(() -> siegeService));
            gateFireSystem.setDamageSink(gateDamageSink);

            this.gateAreaDamage = new net.knightsandkings.knk.paper.gates.GateAreaDamageService(gateManager, gateDoorHitService,
                getConfig().getDouble("gates.area-enchantment-radius-blocks", 5.0));
            // A defender who hits a burning door block with a freeze weapon puts that block's fire out. The
            // siege controller starts later, so it's read per hit; without a lockdown nobody is a defender.
            net.knightsandkings.knk.paper.gates.GateFreezeExtinguisher freezeExtinguisher = enchantmentRuntime == null ? null
                : new net.knightsandkings.knk.paper.gates.GateFreezeExtinguisher(gateFireSystem, enchantmentRuntime.enchantmentRepository(),
                    (player, door) -> siegeGates != null && siegeGates.isDefender(player, door.getGateStructureId()));
            // Siege playtest 2026-10-24: a Fire Aspect weapon's hits may set the door alight; the Cleaving custom
            // enchantment boosts melee hits on doors and adds the charged right-click strike (per-player cooldown).
            net.knightsandkings.knk.paper.gates.GateFireAspect gateFireAspect = new net.knightsandkings.knk.paper.gates.GateFireAspect(
                getConfig().getDouble("gates.fire-aspect.ignite-chance-per-level", 0.15));
            net.knightsandkings.knk.paper.gates.GateCleaving gateCleaving = enchantmentRuntime == null ? null
                : new net.knightsandkings.knk.paper.gates.GateCleaving(enchantmentRuntime.enchantmentRepository(),
                    enchantmentRuntime.cooldownManager(), gateDoorHitService); // #259: numbers are combat values
            getServer().getPluginManager().registerEvents(new GateEventListener(gateDoorHitService, freezeExtinguisher,
                getConfig().getBoolean("gates.melee-damage.from-held-item", true)
                    ? new net.knightsandkings.knk.paper.gates.GateMeleeDamage(getConfig().getDouble("gates.melee-damage.multiplier", 1.0))
                    : null, gateFireAspect, gateCleaving), this);
            getServer().getPluginManager().registerEvents(new GateDamageConsequenceListener(healthSystem, gateFireSystem, gateDamageSink), this);

            int passThroughInstantOpenRadius = getConfig().getInt("gates.passthrough-instant-open-radius-blocks", 1);
            int passThroughInstantOpenTimeoutSeconds = getConfig().getInt("gates.passthrough-instant-open-timeout-seconds", 5);
            GatePassThroughService gatePassThroughService = new GatePassThroughService(
                gateManager, this,
                passThroughInstantOpenRadius, passThroughInstantOpenTimeoutSeconds);
            this.gatePassThroughService = gatePassThroughService;
            getServer().getPluginManager().registerEvents(
                new GatePassThroughConsequenceListener(gatePassThroughService, userManager), this);

            int fireTickIntervalSeconds = getConfig().getInt("gates.fire-tick-interval-seconds", 1);
            long fireTickIntervalTicks = Math.max(1L, fireTickIntervalSeconds) * 20L;
            new GateFireDamageTask(gateFireSystem).runTaskTimer(this, fireTickIntervalTicks, fireTickIntervalTicks);

            // A damaged gate's door blocks show vanilla's block-breaking cracks (10 stages over its HP).
            if (getConfig().getBoolean("gates.damage-cracks.enabled", true)) {
                GateCrackVisuals gateCrackVisuals = new GateCrackVisuals(gateManager);
                healthSystem.setCrackVisuals(gateCrackVisuals);
                new GateCrackVisualsTask(gateCrackVisuals).runTaskTimer(this, GateCrackVisualsTask.PERIOD_TICKS, GateCrackVisualsTask.PERIOD_TICKS);
            }

            WorldGuardIntegration worldGuardIntegration = new WorldGuardIntegration(this);
            // KNG-113: one animation task per world, also for a world loaded later; stopped when its world unloads
            boolean rasterize = rotationGapFillRasterizationEnabled;
            var gateWorldTasks = new net.knightsandkings.knk.paper.gates.GateWorldTasks(world ->
                new GateAnimationTask(gateManager, world, org.bukkit.Material.STONE, worldGuardIntegration,
                    gateDoorsApi, this, gateDisplayManager, rasterize)
                    .runTaskTimer(this, 1L, 1L));
            getServer().getWorlds().forEach(gateWorldTasks::start);
            getServer().getPluginManager().registerEvents(gateWorldTasks, this);
            new GateDisplayUpdateTask(gateDisplayManager, gateManager).runTaskTimer(this, 20L, 20L);
            // KNG-106: anyone found inside gate door blocks is moved out instead of suffocating.
            getServer().getPluginManager().registerEvents(new net.knightsandkings.knk.paper.gates.GateSuffocationGuard(
                this, gateManager, getConfig().getBoolean("gates.safety.door-suffocation-damage", false)), this);

            int gateDisplayCleanupIntervalSeconds = getConfig().getInt("gates.display-cleanup-interval-seconds", 60);
            long gateDisplayCleanupIntervalTicks = Math.max(20L, gateDisplayCleanupIntervalSeconds * 20L);
            new GateDisplayOrphanCleanupTask(gateDisplayManager, gateManager)
                .runTaskTimer(this, gateDisplayCleanupIntervalTicks, gateDisplayCleanupIntervalTicks);
            getLogger().info("Gate display orphan cleanup scheduled (interval=" + gateDisplayCleanupIntervalSeconds + "s)");

            getLogger().info("Registered gate event listener, animation tasks, and display refresh task for " + getServer().getWorlds().size() + " world(s)");
            gateStateSyncTask.start();
            
            // Register task event listeners (wired after handler registration)
            var retrievedWgRegionHandler = (WgRegionIdTaskHandler) 
                worldTaskHandlerRegistry.getHandler("WgRegionId").orElse(null);
            if (retrievedWgRegionHandler != null) {
                getServer().getPluginManager().registerEvents(
                    new RegionTaskEventListener(retrievedWgRegionHandler),
                    this
                );
                getLogger().info("Registered RegionTaskEventListener for WgRegionId handler");
            }
            
            // Register world task chat listener for handling chat input during tasks
            getServer().getPluginManager().registerEvents(
                new WorldTaskChatListener(this, worldTaskHandlerRegistry, gateDoorRegionCaptureHandler),
                this
            );
            getLogger().info("Registered WorldTaskChatListener for task chat input handling");
            if (worldTaskLeases != null) {
                // #180: a player who leaves hands their world tasks back
                getServer().getPluginManager().registerEvents(
                    new net.knightsandkings.knk.paper.listeners.WorldTaskQuitListener(worldTaskHandlerRegistry, worldTaskLeases), this);
            }

            getServer().getPluginManager().registerEvents(
                new WorldTaskLocationSelectionListener(locationHandler),
                this
            );
            getLogger().info("Registered WorldTaskLocationSelectionListener for block selection");
            
            getLogger().info("Region transition service initialized with domain resolver and gate control");

            initializeSiege();
            initializeSiegeStartupRetry();

            // Road navigation (KNG-27) Phase 3: the admin side (survey, build, review); Phase 4: /navigate.
            initializeRoads();
            initializeNavigation();

            // Last, so every refresh path the resync calls exists (PandiO/knk-workspace#178).
            initializeRealtime();
            // Overview map L4 (PandiO/knk-workspace#738): live player report, only with map.reporting.enabled.
            net.knightsandkings.knk.paper.map.MapReporting.startPlayerReports(this, mapReporting);

            getLogger().info("KnightsAndKings Plugin Enabled!");
            
        } catch (Exception e) {
            getLogger().severe("Failed to initialize plugin: " + e.getMessage());
            getLogger().severe("Plugin will be disabled. Please fix your config.yml");
            e.printStackTrace();
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    /**
     * The Player manager's reason prompt for staged balance changes (currency Phase 4, D9): one line
     * of chat through ChatCaptureManager, answered on the main thread (chat arrives off it).
     */
    private boolean askStaffReason(org.bukkit.entity.Player player, String prompt,
                                   java.util.function.Consumer<String> onReason, Runnable onCancel) {
        ChatCaptureManager capture = this.chatCaptureManager;
        if (capture == null) {
            return false;
        }
        java.util.concurrent.Executor main = MenuService.mainThreadExecutor(this);
        capture.startTextCapture(player, prompt, text -> main.execute(() -> onReason.accept(text)), () -> main.execute(onCancel));
        return true;
    }

    /** Item identity (PandiO/knk-workspace#141): the one item resolver; null while items.identity.enabled is off. */
    public net.knightsandkings.knk.paper.items.identity.ItemIdentityService getItemIdentityService() {
        return itemIdentityService;
    }

    /**
     * P2c (PandiO/knk-workspace#677): the world a territory lookup without {@code world} is in: the server's first
     * (default) world, read once on the main thread.
     */
    private java.util.function.Supplier<String> territoryDefaultWorld() {
        String world = getServer().getWorlds().isEmpty() ? null : getServer().getWorlds().get(0).getName();
        return () -> world;
    }

    /** Territory (PandiO/knk-workspace#689): the running module; null while production.enabled is off. */
    public net.knightsandkings.knk.paper.territory.TerritoryModule getTerritoryModule() {
        return territoryModule;
    }

    /** Yield-area surveys (PandiO/knk-workspace#679): the running module; null while production.enabled is off. */
    public net.knightsandkings.knk.paper.production.SurveyModule getSurveyModule() {
        return surveyModule;
    }

    /** Player harvesting (PandiO/knk-workspace#134): the running module; null while production.enabled is off. */
    public net.knightsandkings.knk.paper.production.harvest.HarvestModule getHarvestModule() {
        return harvestModule;
    }

    /** Surveys read blocks waiting to regenerate as their original (#134, L12); nothing while harvesting is off. */
    private net.knightsandkings.knk.core.production.survey.PlaceholderOverlay harvestPlaceholders() {
        return (world, x, y, z) -> {
            var harvest = harvestModule;
            return harvest == null ? null : harvest.overlay().originalAt(world, x, y, z);
        };
    }

    /**
     * Player harvesting in yield areas and block regeneration (PandiO/knk-workspace#134, PRODUCTION_KINDS § 6-§ 7): the
     * harvest listener, placeholders and the persisted regeneration queue, batched harvest reports and the worker's share.
     * Only with production.enabled (A21); off, breaks in production areas behave as before.
     */
    private void initializeHarvesting() {
        var settings = net.knightsandkings.knk.paper.production.harvest.HarvestConfig.read(getConfig());
        if (!settings.enabled() || apiClient == null) {
            return;
        }
        var permissions = commandPermissions();
        var requirements = new net.knightsandkings.knk.paper.production.harvest.HarvestRequirements(permissions::has,
            uuid -> cacheManager.getUserCache().getStale(uuid)
                .map(net.knightsandkings.knk.core.domain.users.UserSummary::experiencePoints).orElse(null),
            () -> apiClient.getTitleBracketsQueryApi().listAll());
        harvestModule = new net.knightsandkings.knk.paper.production.harvest.HarvestModule(this, settings,
            apiClient.getHarvestApi(),
            new net.knightsandkings.knk.paper.production.terminal.BlueprintItems(itemBlueprintsDataAccess,
                minecraftMaterialRefsDataAccess),
            uuid -> cacheManager.getUserCache().getStale(uuid)
                .map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null),
            requirements, requirements::refresh,
            new net.knightsandkings.knk.paper.production.SurveyRegionShapes(),
            player -> permissions.has(player, net.knightsandkings.knk.paper.commands.ProductionAdminCommand.PERMISSION),
            (player, nodes) -> permissions.warm(player, nodes, () -> { }),
            worldTaskLeases != null ? worldTaskLeases.serverId() : getServer().getName(),
            getDataFolder().toPath().resolve("production").resolve("harvest"),
            java.time.Clock.systemUTC());
        harvestModule.start();
    }

    @Override
    public void onDisable() {
        if (harvestModule != null) { // player harvesting (#134): saves the regeneration queue and the report outbox
            harvestModule.stop();
            harvestModule = null;
        }
        if (laneModule != null) { // transport lanes (#681)
            laneModule.stop();
            laneModule = null;
        }
        if (storageTerminalModule != null) { // storage terminals (#74)
            storageTerminalModule.stop();
            storageTerminalModule = null;
        }
        if (inboxModule != null) { // reward inbox (#684)
            inboxModule.stop();
            inboxModule = null;
        }
        if (shopDisplayModule != null) { // display stalls (#250): their non-persistent entities go now
            shopDisplayModule.stop();
            shopDisplayModule = null;
        }
        if (sellModule != null) { // shop sell menu (#687); picked items never leave the inventory before a sale
            sellModule.stop();
            sellModule = null;
        }
        shopService = null;
        if (surveyModule != null) {
            surveyModule.stop();
            surveyModule = null;
        }
        if (areaOutlineRenderer != null) {
            areaOutlineRenderer.stopAll();
        }
        if (territoryModule != null) {
            territoryModule.stop();
            territoryModule = null;
        }
        if (itemIdentityService != null) {
            itemIdentityService.stop();
            itemIdentityService = null;
        }
        if (navigationModel != null) {
            navigationModel.stop();
            navigationModel = null;
        }
        if (npcNavigation != null) {
            try {
                npcNavigation.stop();
            } catch (RuntimeException | LinkageError e) {
                getLogger().log(java.util.logging.Level.WARNING, "[NPC] navigation shutdown failed", e);
            }
            npcNavigation = null;
        }
        if (siegeStartupRetry != null) {
            siegeStartupRetry.stop();
            siegeStartupRetry = null;
        }
        if (realtimeService != null) {
            realtimeService.stop();
            realtimeService = null;
        }
        if (accountErasureService != null) {
            accountErasureService.close();
            accountErasureService = null;
        }
        if (apiConnectivityMonitor != null) {
            apiConnectivityMonitor.stop();
        }
        // #169/#170: hand back real scoreboards behind a name-tag blackout and hide the effect boss bars.
        if (enchantmentRuntime != null) {
            try {
                enchantmentRuntime.nameTagBlackout().showAll();
                enchantmentRuntime.effectBossBars().hideAll();
                // #211: everyone sees invisible ability users' armour and items again (and they turn visible).
                enchantmentRuntime.invisibleEquipment().revealAll();
            } catch (RuntimeException e) {
                getLogger().log(java.util.logging.Level.SEVERE, "Clearing effect displays failed", e);
            }
            net.knightsandkings.knk.paper.utils.ViewerScoreboards.setOverlay(null);
        }
        // #155: frozen players get their own flight setting back before they are saved.
        if (freezeFlightGuard != null) {
            try {
                freezeFlightGuard.releaseAll();
            } catch (RuntimeException e) {
                getLogger().log(java.util.logging.Level.SEVERE, "Handing back frozen players' flight failed", e);
            }
        }
        if (gameSettingsManager != null) {
            gameSettingsManager.stop();
        }
        // Players still loading their account would otherwise be saved in the hold's ADVENTURE
        // mode with the invulnerable flag set.
        if (joinLoadingGuard != null) {
            try {
                joinLoadingGuard.releaseAll();
            } catch (RuntimeException e) {
                getLogger().log(java.util.logging.Level.SEVERE, "Releasing join-loading holds failed", e);
            }
        }
        // Siege first (DESIGN §5.1/§9.2): stops every lobby with SERVER_RESTART, which aborts running
        // matches and restores every member's vault while the players and the API client still exist.
        if (siegeService != null) {
            try {
                siegeService.shutdown();
            } catch (RuntimeException e) {
                getLogger().log(java.util.logging.Level.SEVERE, "Siege shutdown failed", e);
            }
        }
        // Phase 6: match results still being sent (incl. the shutdown aborts above) go to the spool,
        // replayed on the next enable.
        if (siegeMatchRecorder != null) {
            try {
                siegeMatchRecorder.spoolInFlight();
            } catch (RuntimeException e) {
                getLogger().log(java.util.logging.Level.SEVERE, "Spooling in-flight siege results failed", e);
            }
        }
        if (gateStateSyncTask != null) {
            gateStateSyncTask.stop();
            getLogger().info("Persisting final gate states before shutdown...");
            gateStateSyncTask.persistAllGateStates();
        }
        if (gateDisplayManager != null) {
            gateDisplayManager.removeAll();
        }
        if (headlessWorldTaskPoller != null) {
            headlessWorldTaskPoller.stop();
        }
        // #180: every claim this server holds goes back to Pending (task code kept), bounded so a dead API can't hang
        // the shutdown; what doesn't get through is released by the API once its lease runs out.
        if (worldTaskHeartbeatTask != null) {
            worldTaskHeartbeatTask.cancel();
        }
        if (worldTaskLeases != null && !worldTaskLeases.held().isEmpty()) {
            try {
                worldTaskLeases.releaseAll("The game server stopped").get(5, java.util.concurrent.TimeUnit.SECONDS);
            } catch (java.util.concurrent.TimeoutException e) {
                getLogger().warning("World tasks still being handed back at shutdown; the API releases them after their lease");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (java.util.concurrent.ExecutionException e) {
                getLogger().log(java.util.logging.Level.WARNING, "Handing back world tasks at shutdown failed", e);
            }
        }
        if (playerNotificationPoller != null) {
            playerNotificationPoller.stop();
        }
        if (tempRegionRetentionTask != null) {
            tempRegionRetentionTask.stop();
        }
        if (teleportService != null) {
            teleportService.cancelAll(net.knightsandkings.knk.core.teleport.WarmupCancelReason.SHUTDOWN);
            // Paid teleports caught between their charge and the teleport: refund them (or void their
            // keys) while the API client still runs - bounded, so a dead API can't hang the shutdown.
            try {
                teleportService.abandonOpenCharges("the server shut down").get(5, java.util.concurrent.TimeUnit.SECONDS);
            } catch (java.util.concurrent.TimeoutException e) {
                getLogger().warning("Teleport charges still being refunded at shutdown - see the [KnK Teleport] refund warnings");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (java.util.concurrent.ExecutionException e) {
                getLogger().log(java.util.logging.Level.WARNING, "Refunding open teleport charges at shutdown failed", e);
            }
        }
        if (salaryPayoutScheduler != null) {
            salaryPayoutScheduler.stop();
        }
        if (lootboxOpening != null) {
            lootboxOpening.finishAll(); // items on a spinning reel are handed over before the stop
        }
        if (lootboxSpawnScheduler != null) {
            lootboxSpawnScheduler.stop();
        }
        if (lootboxRuntime != null) {
            lootboxRuntime.stop(); // removes the (non-persistent) box entities
        }
        // Road navigation (KNG-27): running surveys are discarded (nothing to spool), the build queue
        // stops (progress lives in the API's BuiltAt), the dirty tracker flushes once synchronously
        // when the API is reachable - all before apiClient.shutdown() below.
        if (navigationService != null) {
            navigationService.stop();
        }
        if (navigationRouting != null) {
            navigationRouting.shutdownNow();
        }
        if (walkTerrainListener != null) {
            walkTerrainListener.stop();
            walkTerrainListener = null;
        }
        if (walkSnapshots != null) {
            walkSnapshots.stop();
        }
        if (walkSearches != null) {
            walkSearches.shutdownNow();
        }
        if (roadSurveyService != null) {
            roadSurveyService.shutdown();
        }
        if (roadBuildQueue != null) {
            roadBuildQueue.stop();
        }
        if (roadOverlayRenderer != null) {
            roadOverlayRenderer.clear();
        }
        if (roadNetworkCache != null) {
            roadNetworkCache.stop();
        }
        if (roadDirtyTracker != null) {
            try {
                roadDirtyTracker.stop();
            } catch (RuntimeException e) {
                getLogger().log(java.util.logging.Level.WARNING, "Road dirty-tracker shutdown flush failed", e);
            }
        }
        if (discoveryFlushTask != null) {
            // Unsent candidates and grants still in flight go to the spool, replayed on the next start.
            discoveryFlushTask.stop();
            discoveryFlushTask.spoolEverything();
        }
        if (statisticsFlushTask != null) {
            // Sessions end with ServerStop; the last batches are sent (bounded wait) or spooled.
            statisticsFlushTask.stop();
            statisticsFlushTask.shutdown();
        }
        if (worldAnalyticsFlushTask != null) {
            // World analytics: the open window is posted with a short bounded wait; nothing is spooled.
            worldAnalyticsFlushTask.shutdown();
        }
        if (telemetryFlushTask != null) {
            // Diagnostics: one last send with a short bounded wait; nothing is spooled.
            telemetryFlushTask.shutdown();
            net.knightsandkings.knk.api.impl.BaseApiImpl.setFailureObserver(null);
        }
        if (offlineSecurity != null) {
            offlineSecurity.flushIfDirty();
        }
        if (cacheManager != null) {
            getLogger().info("Logging final cache metrics...");
            cacheManager.logMetrics();
            cacheManager.clearAll();
        }
        if (privateMessageLogger != null) {
            // Before the API client: the API sink sends what is queued (or spools it) on close.
            privateMessageLogger.close();
        }
        if (apiClient != null) {
            getLogger().info("Shutting down API client...");
            apiClient.shutdown();
        }
        if (regionHttpServer != null) {
            regionHttpServer.stop();
        }
        if (metricsService != null) {
            metricsService.stop();
        }
        if (regionLookupExecutor != null) {
            regionLookupExecutor.shutdownNow();
        }
        if (privateMessageCommandLogFilter != null) {
            privateMessageCommandLogFilter.uninstall();
        }
        getLogger().info("KnightsAndKings Plugin Disabled!");
    }

    /**
     * Player statistics (KNG-34, knk-workspace docs/specs/player-statistics IMPLEMENTATION_PLAN.md §5):
     * sessions, active/AFK playtime, distance and falls, sent in batches off the main thread and
     * spooled while the API can't take them. {@code statistics.enabled: false} registers no listener
     * or task, and {@code /afk} only answers that AFK is disabled. Needs the user cache, so it starts
     * after the salary scheduler; the Siege service (context) is looked up on every call.
     */
    /**
     * Diagnostic telemetry (KNG-34 link 6, docs/specs/player-statistics IMPLEMENTATION_PLAN.md §5.2):
     * a bounded in-memory buffer of baseline events (and enhanced ones for owner-picked players/test
     * runs) sent every few seconds off the main thread, never spooled. {@code telemetry.enabled: false}
     * creates nothing: no listener, observer, timer or correlation header - today's behaviour. Started
     * before discovery, statistics, menus and Siege so their hooks can be attached as they start.
     */
    private void startTelemetry() {
        KnkConfig.TelemetryConfig telemetryConfig = config.telemetry();
        if (!telemetryConfig.enabled()) {
            getLogger().info("Diagnostic telemetry disabled (telemetry.enabled: false)");
            return;
        }
        this.telemetryEmitter = new net.knightsandkings.knk.paper.telemetry.TelemetryEmitter(
            new net.knightsandkings.knk.core.telemetry.TelemetryBuffer(telemetryConfig.maxBufferEvents()),
            java.time.Clock.systemUTC(), getServer().getName() + " " + getServer().getPort(), getPluginMeta().getVersion());
        telemetryEmitter.setUserIds(uuid -> cacheManager.getUserCache().getByUuid(uuid)
            .map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null));
        this.telemetryHooks = new net.knightsandkings.knk.paper.telemetry.TelemetryHooks(telemetryEmitter);
        net.knightsandkings.knk.api.impl.BaseApiImpl.setFailureObserver(telemetryHooks);
        getServer().getPluginManager().registerEvents(new net.knightsandkings.knk.paper.telemetry.TelemetryListener(
            telemetryEmitter, task -> getServer().getScheduler().runTask(this, task)), this);
        long sampleTicks = Math.max(1, telemetryConfig.enhancedMovementSampleSeconds()) * 20L;
        getServer().getScheduler().runTaskTimer(this, net.knightsandkings.knk.core.metrics.PluginMetrics.timed("telemetry.movement_sample", new net.knightsandkings.knk.paper.telemetry.EnhancedMovementSampler(
            telemetryEmitter, () -> getServer().getOnlinePlayers())), sampleTicks, sampleTicks);
        this.telemetryFlushTask = new net.knightsandkings.knk.paper.telemetry.TelemetryFlushTask(
            telemetryEmitter, apiClient.getTelemetryApi());
        telemetryFlushTask.setFallbackPolling(fallbackPolling); // S3 (#182): TelemetryConfigChanged is pushed
        telemetryFlushTask.start(this, telemetryConfig.flushIntervalSeconds(), telemetryConfig.configPollSeconds());
        getLogger().info("Diagnostic telemetry started (flush every " + telemetryConfig.flushIntervalSeconds()
            + " s, buffer " + telemetryConfig.maxBufferEvents() + " events)");
    }

    /**
     * World analytics (KNG-34 link 7, docs/specs/player-statistics IMPLEMENTATION_PLAN.md §5): anonymous
     * movement heatmap cells (a timer, never a move listener), menu funnels (a {@code MenuObserver},
     * attached when the menu service starts) and domain interactions (region events + discovery grants,
     * attached when discovery starts), posted every {@code flush-interval-seconds} off the main thread and
     * never across a local midnight. {@code world-analytics.enabled: false} creates nothing - today's
     * behaviour. AFK comes from player statistics when they run (looked up on every sample).
     */
    private void startWorldAnalytics() {
        KnkConfig.WorldAnalyticsConfig analyticsConfig = config.worldAnalytics();
        if (!analyticsConfig.enabled()) {
            getLogger().info("World analytics disabled (world-analytics.enabled: false)");
            return;
        }
        net.knightsandkings.knk.core.analytics.WorldAnalyticsWindow window = new net.knightsandkings.knk.core.analytics.WorldAnalyticsWindow(
            analyticsConfig.cellSize(), java.time.Clock.systemUTC(), java.time.ZoneId.of("Europe/Amsterdam"),
            analyticsConfig.maxPendingBatches());
        if (analyticsConfig.movement()) {
            long sampleTicks = analyticsConfig.movementSampleSeconds() * 20L;
            getServer().getScheduler().runTaskTimer(this, net.knightsandkings.knk.core.metrics.PluginMetrics.timed(
                "analytics.movement_sample", new net.knightsandkings.knk.paper.analytics.MovementSampler(
                window, () -> getServer().getOnlinePlayers(),
                uuid -> statisticsService != null && statisticsService.isAfk(uuid),
                analyticsConfig.excludedGameModes())), sampleTicks, sampleTicks);
        }
        if (analyticsConfig.menuFunnels()) {
            this.menuFunnelRecorder = new net.knightsandkings.knk.paper.analytics.MenuFunnelRecorder(window);
        }
        if (analyticsConfig.domainInteractions()) {
            this.domainInteractionRecorder = new net.knightsandkings.knk.paper.analytics.DomainInteractionRecorder(window);
            getServer().getPluginManager().registerEvents(domainInteractionRecorder, this);
        }
        this.worldAnalyticsFlushTask = new net.knightsandkings.knk.paper.analytics.WorldAnalyticsFlushTask(
            window, apiClient.getWorldAnalyticsApi(), getServer().getName() + " " + getServer().getPort());
        worldAnalyticsFlushTask.start(this, analyticsConfig.flushIntervalSeconds(), () -> apiClient.getStatisticsApi().getCatalog());
        getLogger().info("World analytics started (flush every " + analyticsConfig.flushIntervalSeconds()
            + " s, movement " + (analyticsConfig.movement() ? "every " + analyticsConfig.movementSampleSeconds() + " s" : "off")
            + ", menu funnels " + (analyticsConfig.menuFunnels() ? "on" : "off")
            + ", domain interactions " + (analyticsConfig.domainInteractions() ? "on" : "off") + ")");
    }

    private void startStatistics() {
        KnkConfig.StatisticsConfig statisticsConfig = config.statistics();
        if (!statisticsConfig.enabled()) {
            registerTabCommand("afk", new net.knightsandkings.knk.paper.commands.AfkCommand(null, false));
            getLogger().info("Player statistics disabled (statistics.enabled: false)");
            return;
        }
        java.time.Clock clock = java.time.Clock.systemUTC();
        apiClient.setStatisticsSource(getServer().getName() + " " + getServer().getPort(), getPluginMeta().getVersion());
        net.knightsandkings.knk.core.statistics.StatisticsSpool statisticsSpool = new net.knightsandkings.knk.core.statistics.StatisticsSpool(
            new java.io.File(getDataFolder(), statisticsConfig.spoolDirectory()).toPath(), getLogger()
        );
        outageBacklogChecks.add(statisticsSpool::isEmpty);
        localDataEraser.register("statistics spool", net.knightsandkings.knk.core.privacy.LocalDataEraser.Where.WORKER, account -> statisticsSpool.removeUser(account.userId()));
        net.knightsandkings.knk.core.statistics.StatisticsRecorder statisticsRecorder = new net.knightsandkings.knk.core.statistics.StatisticsRecorder(
            apiClient.getStatisticsApi(), net.knightsandkings.knk.core.dataaccess.RetryPolicy.defaultPolicy(), statisticsSpool, getLogger()
        );
        this.statisticsService = new net.knightsandkings.knk.paper.statistics.StatisticsService(
            statisticsConfig, new net.knightsandkings.knk.core.statistics.StatisticsBuffer(),
            net.knightsandkings.knk.paper.statistics.StatisticsContextResolver.siege(() -> siegeService),
            new net.knightsandkings.knk.paper.statistics.AfkPresentation(
                statisticsConfig.afk().tabListMarker(), statisticsConfig.afk().markerText()),
            clock
        );
        // A player who joined while the API was down: their user id is looked up by UUID on the replay timer.
        this.statisticsFlushTask = new net.knightsandkings.knk.paper.statistics.StatisticsFlushTask(
            this, statisticsService, statisticsRecorder,
            uuid -> usersQueryApi.getByUuid(uuid).thenApply(summary -> {
                if (summary == null) {
                    return java.util.Optional.<Integer>empty();
                }
                cacheManager.getUserCache().put(summary);
                return java.util.Optional.ofNullable(summary.id());
            })
        );
        var sessionListener = new net.knightsandkings.knk.paper.statistics.StatisticsSessionListener(statisticsService);
        getServer().getPluginManager().registerEvents(sessionListener, this);
        if (statisticsConfig.afk().enabled()) {
            getServer().getPluginManager().registerEvents(new net.knightsandkings.knk.paper.statistics.AfkActivityListener(
                statisticsService, task -> getServer().getScheduler().runTask(this, task), clock), this);
        }
        if (statisticsConfig.movement().enabled()) {
            getServer().getPluginManager().registerEvents(new net.knightsandkings.knk.paper.statistics.MovementStatisticsListener(
                statisticsService, statisticsConfig.movement().maxSegmentBlocks()), this);
        }
        if (statisticsConfig.fall().enabled()) {
            getServer().getPluginManager().registerEvents(
                new net.knightsandkings.knk.paper.statistics.FallStatisticsListener(statisticsService), this);
        }
        if (statisticsConfig.combat().enabled()) {
            getServer().getPluginManager().registerEvents(new net.knightsandkings.knk.paper.statistics.CombatStatisticsListener(
                statisticsService, statisticsConfig.combat(),
                net.knightsandkings.knk.paper.statistics.CombatStatisticsListener.siegeHeadshots(() -> siegeService)), this);
        }
        if (statisticsConfig.gates().enabled()) {
            // Installed into the gate fire system and consequence listener when the gates start (below).
            this.statisticsGateSink = new net.knightsandkings.knk.paper.statistics.GateDamageStatisticsSink(
                statisticsService, statisticsConfig.gates().fireAttribution());
        }
        registerTabCommand("afk", new net.knightsandkings.knk.paper.commands.AfkCommand(
            statisticsService, statisticsConfig.afk().enabled() && statisticsConfig.afk().commandEnabled()));
        if (telemetryHooks != null) {
            statisticsService.setAfkObserver(telemetryHooks);
            telemetryEmitter.setSessionKeys(statisticsService::sessionKeyOf);
        }
        statisticsFlushTask.start();
        sessionListener.startOnlinePlayers(uuid -> cacheManager.getUserCache().getByUuid(uuid)
            .map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null));
        getLogger().info("Player statistics started (flush every " + statisticsConfig.flushIntervalSeconds()
            + " s, spool: " + statisticsSpool.directory() + ")");
    }

    /** Player statistics (KNG-34); null when statistics are disabled. Link 4's combat listeners record through it. */
    public net.knightsandkings.knk.paper.statistics.StatisticsService getStatisticsService() {
        return statisticsService;
    }

    /**
     * Domain discovery (KNG-20, docs/specs/domain-discovery DESIGN.md §3.6): first entry into a Town,
     * District or Structure is granted by the API once, with sound, particles and the reward lines.
     * Needs the user cache, mode/freeze/loading state and the scoreboard refresher, so it starts after
     * the salary scheduler.
     */
    private void startDomainDiscovery() {
        KnkConfig.DiscoveryConfig discoveryConfig = config.discovery();
        if (!discoveryConfig.enabled()) {
            getLogger().info("Domain discovery disabled (discovery.enabled: false)");
            return;
        }
        java.time.Clock clock = java.time.Clock.systemUTC();
        this.discoveryEligibility = new net.knightsandkings.knk.paper.discovery.DiscoveryEligibility(
            true, joinLoadingGuard::isLoading, modeService::getActiveMode, adminFreezeManager::isFrozen,
            discoveryConfig.excludedGameModes(), discoveryConfig.excludeSiegeParticipants()
        );
        // Siege members discover nothing (discovery.exclude-siege-participants). siegeService is
        // created later (initializeSiege), so the check reads it on every call.
        discoveryEligibility.setSiegeParticipantCheck(
            net.knightsandkings.knk.paper.discovery.DiscoveryEligibility.siegeParticipants(() -> siegeService));
        this.discoveryTracker =
            new net.knightsandkings.knk.core.discovery.DiscoveryTracker(discoveryConfig.maxRequestsPerMinute());
        this.discoverySpool = new net.knightsandkings.knk.core.discovery.DiscoverySpool(
            new java.io.File(getDataFolder(), discoveryConfig.spoolDirectory()).toPath(), getLogger()
        );
        outageBacklogChecks.add(discoverySpool::isEmpty);
        var erasureDiscoverySpool = discoverySpool;
        localDataEraser.register("discovery spool", net.knightsandkings.knk.core.privacy.LocalDataEraser.Where.WORKER,
            account -> erasureDiscoverySpool.deleteAccount(account.formerUuid(), account.userId()));
        // A player who joined while the API was down has no user id: the recorder looks it up by UUID
        // before sending (null = no such user, a failure = still unreachable).
        net.knightsandkings.knk.core.discovery.DiscoveryRecorder discoveryRecorder = new net.knightsandkings.knk.core.discovery.DiscoveryRecorder(
            apiClient.getDiscoveriesApi(), net.knightsandkings.knk.core.dataaccess.RetryPolicy.defaultPolicy(), discoverySpool, getLogger(),
            uuid -> usersQueryApi.getByUuid(uuid).thenApply(summary -> {
                if (summary == null) {
                    return java.util.Optional.<Integer>empty();
                }
                cacheManager.getUserCache().put(summary);
                return java.util.Optional.ofNullable(summary.id());
            })
        );
        net.knightsandkings.knk.paper.discovery.DiscoveryEffects discoveryEffects = new net.knightsandkings.knk.paper.discovery.DiscoveryEffects(
            this, discoveryConfig, usersDataAccess,
            (player, summary) -> net.knightsandkings.knk.paper.utils.ScoreboardUtil.setScoreboard(List.of(player), knkPermissible, summary)
        );
        discoveryEffects.holdWhileQuiet(newPlayerWindow::isQuiet, config.onboarding().discoverySettledSummary());
        this.discoveryFlushTask = new net.knightsandkings.knk.paper.discovery.DiscoveryFlushTask(
            this, discoveryTracker, discoveryRecorder, discoveryEffects, clock,
            discoveryConfig.batchWindowTicks(), discoveryConfig.replayIntervalSeconds()
        );
        this.discoveryListener =
            new net.knightsandkings.knk.paper.discovery.DomainDiscoveryListener(
                this, discoveryTracker, discoveryRecorder, apiClient.getDiscoveriesApi(), discoveryEligibility,
                discoveryFlushTask, clock
            );
        getServer().getPluginManager().registerEvents(discoveryListener, this);
        if (telemetryHooks != null) {
            discoveryEffects.setGrantObserver(telemetryHooks::discoveriesGranted);
        }
        if (domainInteractionRecorder != null) {
            discoveryEffects.addGrantObserver(domainInteractionRecorder::discoveriesGranted);
        }
        discoveryFlushTask.start();
        discoveryListener.startOnlinePlayers(uuid -> cacheManager.getUserCache().getByUuid(uuid)
            .map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null));
        getLogger().info("Domain discovery started (spool: " + discoverySpool.directory() + ")");
    }

    /**
     * After one of an online player's discoveries was reset (web app notification or
     * {@code /knk discovery reset}): drops their cached discoveries menu data and re-syncs their
     * discovery tracking so the place is discovered again, even standing still. Main thread.
     */
    private void afterDiscoveryReset(org.bukkit.entity.Player player) {
        if (discoveriesMenuFeature != null) {
            discoveriesMenuFeature.invalidate(player.getUniqueId());
        }
        if (discoveryListener != null) {
            discoveryListener.resync(player);
        }
    }

    /**
     * The menu item (alpha test run 1, PandiO/knk-workspace#160): an inventory item that opens {@code /menu}, for
     * console and Bedrock players. Settings in {@code menus.menu-item} until the API's game settings answer; then
     * the game settings page's Menu item card, applied without a restart (siege shop L6, #871, P26). A click runs
     * its action for the player's situation; the hub menu still opens through {@code /menu} itself, so its
     * permission ({@code knk.menu}) and every command rule apply.
     */
    private void initializeMenuOpenerItem(java.util.function.Predicate<java.util.UUID> bedrockPlayers, int bedrockDelayTicks) {
        net.knightsandkings.knk.core.menu.opener.MenuOpenerSettings settings =
            net.knightsandkings.knk.paper.menu.opener.MenuOpenerConfig.read(
                getConfig().getConfigurationSection("menus.menu-item"), getLogger());
        this.menuItemSettings = new net.knightsandkings.knk.paper.menu.opener.MenuItemSettingsSync(settings,
            menuItemSituations, MenuService.mainThreadExecutor(this)::execute, getServer()::getOnlinePlayers);
        net.knightsandkings.knk.paper.menu.opener.MenuItemActionRunner actions =
            new net.knightsandkings.knk.paper.menu.opener.MenuItemActionRunner((player, key) -> {
                if (menuService == null || !menuService.isMenuAvailable(key)) {
                    if (menuService != null) menuService.requestValidation(key);
                    return false;
                }
                menuService.openMenu(player, key);
                return true;
            });
        net.knightsandkings.knk.paper.menu.opener.MenuOpenerService service =
            new net.knightsandkings.knk.paper.menu.opener.MenuOpenerService(
                menuItemSettings, bedrockPlayers, new net.knightsandkings.knk.paper.menu.opener.BukkitMenuOpenerItems(),
                new net.knightsandkings.knk.core.menu.opener.MenuItemActionResolver(menuItemSituations), actions,
                (task, ticks) -> getServer().getScheduler().runTaskLater(this, task, ticks),
                System::currentTimeMillis, bedrockDelayTicks);
        menuItemSettings.attach(service);
        getServer().getPluginManager().registerEvents(
            new net.knightsandkings.knk.paper.menu.opener.MenuOpenerListener(service), this);
        // a reload (or a config change) reaches players already online, not only the next joins
        for (org.bukkit.entity.Player online : getServer().getOnlinePlayers()) {
            service.ensureLater(online, settings.giveOnJoin());
        }
        getLogger().info("Menu item " + (settings.enabled()
            ? "on (" + settings.material() + " in slot " + settings.slot() + ", for " + settings.audience() + " players)"
            : "off") + " from config.yml until the game settings answer");
    }

    /**
     * Ghost blocks on Bedrock clients (alpha test run 1, PandiO/knk-workspace#161): a refused break is sent to a
     * Bedrock (Floodgate) player again while they keep mining. Settings in {@code crossplay.block-resync}.
     */
    private void initializeBedrockBlockResync(java.util.function.Predicate<java.util.UUID> bedrockPlayers) {
        org.bukkit.configuration.ConfigurationSection section = getConfig().getConfigurationSection("crossplay.block-resync");
        boolean enabled = section == null || section.getBoolean("enabled", true);
        if (!enabled) {
            getLogger().info("Bedrock block resync off (crossplay.block-resync.enabled)");
            return;
        }
        boolean allPlayers = section != null && section.getBoolean("all-players", false);
        int window = section == null ? 30 : Math.max(1, Math.min(200, section.getInt("window-ticks", 30)));
        int interval = section == null ? 5 : Math.max(1, Math.min(40, section.getInt("interval-ticks", 5)));
        net.knightsandkings.knk.paper.crossplay.BedrockBlockResync resync = new net.knightsandkings.knk.paper.crossplay.BedrockBlockResync(
            new net.knightsandkings.knk.core.crossplay.BlockResyncWatch(window, interval, 16),
            allPlayers ? id -> true : bedrockPlayers, getServer()::getPlayer);
        getServer().getPluginManager().registerEvents(resync, this);
        getServer().getScheduler().runTaskTimer(this, resync::tick, 1L, 1L);
        getLogger().info("Bedrock block resync on (" + (allPlayers ? "all players" : "Bedrock players") + ", window "
            + window + " ticks, every " + interval + ")");
    }

    /**
     * Road navigation (KNG-27, docs/specs/navigation/DESIGN.md §4, §5, §7; plan Phase 3): the network cache,
     * the dirty tracker, the build queue, the survey service and the overlay. Only when
     * {@code navigation.enabled}; {@code /knk road} is registered regardless and answers "disabled" otherwise.
     * Runs after {@code initializeSiege()} because the build job reads the gate manager's closed footprints
     * and the survey/build code reads the region tracker's WorldGuard query (R8).
     *
     */
    /**
     * The plaza-line options for a world (off-road navigation phase 7, PandiO/knk-workspace#712): which junctions are
     * plazas and how far a plaza reaches by the NPC side's {@code corridor-half-width} and {@code plaza-corridor-blocks}
     * for that world (O19, DESIGN § 8.7: shared keys), the walk trail's {@code wall-clearance}, and {@code plaza-pull}
     * and {@code plaza-guide-cost}.
     */
    private net.knightsandkings.knk.core.navigation.shape.PlazaCurve.Options plazaLineOptions(String world) {
        net.knightsandkings.knk.core.npc.nav.NavigationSettings npc =
            net.knightsandkings.knk.paper.npc.nav.NpcNavigationConfig.from(getConfig().getConfigurationSection(
                net.knightsandkings.knk.paper.npc.nav.NpcNavigationConfig.PATH)).settings();
        var scope = net.knightsandkings.knk.core.npc.nav.NavigationSettings.Scope.of(world);
        net.knightsandkings.knk.paper.config.NavigationConfig navigation = config.navigation();
        return new net.knightsandkings.knk.core.navigation.shape.PlazaCurve.Options(
            npc.value(net.knightsandkings.knk.core.npc.nav.NavigationSettings.CORRIDOR_HALF_WIDTH, scope),
            navigation.walk().wallClearance(),
            npc.value(net.knightsandkings.knk.core.npc.nav.NavigationSettings.PLAZA_CORRIDOR_BLOCKS, scope),
            navigation.plazaLines().pull(), navigation.plazaLines().guideCost(),
            Math.max(0.35, Math.min(2, navigation.plazaLines().curveClearance())));
    }

    private void initializeRoads() {
        net.knightsandkings.knk.paper.config.NavigationConfig navigation = config.navigation();
        if (!navigation.enabled()) {
            getLogger().info("Road navigation disabled (navigation.enabled: false)");
            return;
        }
        java.util.concurrent.Executor mainThread = MenuService.mainThreadExecutor(this);
        ensureDomainDataAccesses();

        var queryApi = apiClient.getRoadNetworkQueryApi();
        var commandApi = apiClient.getRoadNetworkCommandApi();
        java.nio.file.Path roadsDirectory = new java.io.File(getDataFolder(), "roads").toPath();
        this.roadNetworkCache = new net.knightsandkings.knk.paper.roads.RoadNetworkCache(
            this, queryApi, roadsDirectory, regionDomainResolver, mainThread);

        var dirtyTiles = new net.knightsandkings.knk.paper.roads.DirtyTiles();
        this.roadDirtyTracker = new net.knightsandkings.knk.paper.roads.RoadDirtyTracker(
            this, commandApi, dirtyTiles, () -> apiClient != null);
        // The dirty tracker's "does this block matter" needs the profile materials and the road cells of the
        // current snapshot; both follow every snapshot swap.
        roadNetworkCache.addListener(world -> {
            dirtyTiles.setRoadMaterials(roadNetworkCache.roadMaterialNames());
            dirtyTiles.setRoadCells(net.knightsandkings.knk.paper.roads.DirtyTiles.RoadCells.of(roadNetworkCache.snapshot(world)));
        });

        this.roadOverlayRenderer = new net.knightsandkings.knk.paper.roads.RoadOverlayRenderer(this, roadNetworkCache::snapshot);

        var regionIds = regionTracker.regionIds();
        this.roadBuildQueue = new net.knightsandkings.knk.paper.roads.RoadBuildQueue(
            this, navigation, queryApi, commandApi, roadNetworkCache, gateManager, regionIds, regionDomainResolver,
            mainThread, net.knightsandkings.knk.paper.utils.TickBudget.server());
        // Curated tiles (rev. 6 Part B, plan §5.7): builds of Curated tiles become proposals to review.
        this.roadProposals = new net.knightsandkings.knk.paper.roads.RoadProposals(
            queryApi, commandApi, roadNetworkCache, () -> navigation.builder().buildParameters(), mainThread);
        roadBuildQueue.setProposals(roadProposals);
        roadOverlayRenderer.setProposals(roadProposals::pendingItems);
        this.roadSurveyService = new net.knightsandkings.knk.paper.roads.RoadSurveyService(
            this, navigation, queryApi, commandApi, roadNetworkCache, regionIds, mainThread,
            player -> cacheManager.getUserCache().getStale(player.getUniqueId())
                .map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null));
        roadSurveyService.setGateCells(world -> net.knightsandkings.knk.paper.roads.GateCellsIndex.of(gateManager, world));

        roadNetworkCache.setFallbackPolling(fallbackPolling); // S3 (#182): RoadNetworkChanged is pushed
        roadNetworkCache.start();
        roadDirtyTracker.start();
        roadBuildQueue.start();
        roadSurveyService.start();
        getLogger().info("Road navigation (admin side) initialized: /knk road, tile cache at " + roadsDirectory);
    }

    /**
     * Road navigation Phase 4 (docs/specs/navigation/DESIGN.md §6): {@code /navigate}. Runs after
     * {@link #initializeRoads()} and needs its cache; the destination catalogue, the per-player access
     * policy (gates R5/R24/R39, pass-through R25, domains R6/R7/R8 with the region tracker's
     * knk.region.bypass predicate), eligibility (R23), trail (R9/R11), HUD, the live re-route triggers
     * (gate listener R4, siege observer R24, domain cache refresh, network snapshot swaps) and the
     * listener that ends sessions on quit/death/world change/teleport.
     */
    private void initializeNavigation() {
        if (roadNetworkCache == null || regionTracker == null || regionDomainResolver == null || gateManager == null
                || domainCatalogDataAccess == null) {
            getLogger().info("/navigate not started - road navigation is disabled or its services failed to initialize");
            return;
        }
        net.knightsandkings.knk.paper.config.NavigationConfig navigation = config.navigation();
        java.util.concurrent.Executor mainThread = MenuService.mainThreadExecutor(this);
        ensureDomainDataAccesses();
        net.knightsandkings.knk.core.dataaccess.FetchPolicy lookup = net.knightsandkings.knk.core.dataaccess.FetchPolicy.API_THEN_CACHE_REFRESH;
        var domainLocations = new net.knightsandkings.knk.core.navigation.DomainLocationResolver(
            id -> locationsDataAccess.getByIdAsync(id, lookup).thenApply(r -> r != null ? r.value() : java.util.Optional.empty()),
            id -> townsDataAccess.getByIdAsync(id, lookup).thenApply(r -> r != null ? r.value() : java.util.Optional.empty()),
            id -> districtsDataAccess.getByIdAsync(id, lookup).thenApply(r -> r != null ? r.value() : java.util.Optional.empty()),
            id -> structuresDataAccess.getByIdAsync(id, lookup).thenApply(r -> r != null ? r.value() : java.util.Optional.empty()));
        this.navigationDestinations = new net.knightsandkings.knk.paper.navigation.NavigationDestinations(
            domainCatalogDataAccess, locationsDataAccess, domainLocations, roadNetworkCache::snapshot, System::currentTimeMillis);
        navigationDestinations.refresh();
        cacheManager.registerRefreshHook("navigation destinations", navigationDestinations::refresh);
        startNavigationModel(domainLocations);
        // Destination engine phase 3 (#69): navigation.destination-engine (default false) switches /navigate, its
        // completion, the compass and NavigationService to the engine and the road-access answers to the model (E19)
        var destinationEngine = net.knightsandkings.knk.paper.navigation.engine.DestinationEngineConfig.from(getConfig());
        this.navigationRoadAccess = new net.knightsandkings.knk.paper.navigation.engine.RoadAccessAnswers(
            destinationEngine.enabled(), () -> navigationDestinations,
            () -> navigationModel == null ? null : navigationModel.holder());

        var access = new net.knightsandkings.knk.paper.navigation.NavigationAccess(
            gateManager, () -> siegeGates, regionTracker.regionIds(), regionDomainResolver,
            this::hasRegionBypass, new net.knightsandkings.knk.core.regions.DomainAccessEvaluator(),
            // rev. 7 Part C (KNG-92): the catalogue knows which domains' rules are lifted off the roads
            domain -> domain.id() == null || !navigationRoadAccess.roadAccessIgnored(domain.id()));
        var eligibility = new net.knightsandkings.knk.paper.navigation.NavigationEligibility(
            uuid -> joinLoadingGuard != null && joinLoadingGuard.isLoading(uuid),
            uuid -> adminFreezeManager != null && adminFreezeManager.isFrozen(uuid),
            // KNG-234: members of a running match navigate (the navigation compass); lobby and hub members don't
            net.knightsandkings.knk.paper.navigation.NavigationEligibility.siegeMembersOutsideMatch(() -> siegeService));
        this.navigationRouting = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "knk-navigation-routing");
            t.setDaemon(true);
            return t;
        });
        net.knightsandkings.knk.paper.navigation.NavigationService.Walk walk = initializeWalkPaths(navigation, access);
        var hud = new net.knightsandkings.knk.paper.navigation.NavigationHud(
            new net.knightsandkings.knk.core.roads.route.EtaEstimator(navigation.sessionParameters().sprintSpeed()));
        // KNG-74: the arrow keeps off the action bar while a domain-access refusal there is fresh.
        hud.yieldActionBarWhile(uuid -> domainAccess != null && domainAccess.holdsActionBar(uuid));
        // #202: the navigation bar stays on top of the effect and cooldown bars (the enchantments start later).
        hud.afterBarShown(player -> {
            if (enchantmentRuntime != null) {
                enchantmentRuntime.effectBossBars().reshowBelow(player);
            }
        });
        // KNG-76: the route trail keeps to the middle of the road (road cells = the profiles' floor materials);
        // KNG-110: of its free part, where a region the player may not enter covers part of the road
        var trailRegions = regionTracker.regionIds();
        var trail = new net.knightsandkings.knk.paper.navigation.TrailRenderer(navigation.trail(),
            net.knightsandkings.knk.paper.utils.TickBudget.server(),
            net.knightsandkings.knk.paper.navigation.TrailRenderer.roadSurface(roadNetworkCache::roadMaterialNames),
            trailRegions == null ? null : trailRegions::at,
            player -> navigationService == null ? null : navigationService.trailRule(player), System::currentTimeMillis);
        this.liveEdgeTags = startLiveEdgeTags(mainThread);
        this.navigationService = new net.knightsandkings.knk.paper.navigation.NavigationService(
            new net.knightsandkings.knk.paper.navigation.NavigationService.Deps(
                this, navigation, liveEdgeTags::snapshot, access,
                new net.knightsandkings.knk.paper.navigation.WorldGuardRegionShapes(), eligibility, hud, trail,
                mainThread, navigationRouting, () -> (long) org.bukkit.Bukkit.getCurrentTick(),
                event -> getServer().getPluginManager().callEvent(event), getLogger(), walk));

        // Live changes (DESIGN §6.7, plan D13): gate state (R4, fired on any thread), siege lockdowns (R24),
        // domain cache refreshes and network snapshot swaps all re-check the active routes on the main thread.
        gateManager.addStateListener(doorId -> mainThread.execute(() -> navigationService.onGateChanged(doorId)));
        if (siegeService != null) {
            siegeService.addObserver(navigationService);
        }
        roadNetworkCache.addListener(navigationService::onNetworkChanged);
        cacheManager.registerRefreshHook("navigation routes", navigationService::onAvailabilityChanged);
        if (regionDomainResolver != null && roadNetworkCache != null) {
            // PandiO/knk-workspace#506: the refresh forgot the region -> domain map, so the NPC rule checks saw every
            // district as open; warm the map again for the roads' regions, then tell navigation once more (only while
            // NPC navigation runs). PandiO/knk-workspace#724: the NPC checks keep the last known answers until then
            // (the clear holds them); once the answers are in, the NPC guards look, the hold ends, then the event
            cacheManager.registerRefreshHook("navigation region domains",
                new net.knightsandkings.knk.paper.navigation.DomainCacheRewarm(
                    () -> npcNavigation != null && npcNavigation.navigating(),
                    () -> org.bukkit.Bukkit.getWorlds().stream().map(org.bukkit.World::getName).toList(),
                    world -> roadNetworkCache.snapshot(world).regionIds(), regionDomainResolver::warmCache, mainThread,
                    navigationService::onAvailabilityChanged, getLogger(), regionDomainResolver::holdGeneration,
                    this::npcGuardsLookBeforeRulesChange, regionDomainResolver::releaseLastKnown));
            // PandiO/knk-workspace#533, #593: a realtime domain change (EntityChanged, DomainAccessChanged) asks the
            // roads' regions again in place and then tells navigation (registerConfigSync; only while NPC navigation runs)
            this.navigationDomainRewarm = new net.knightsandkings.knk.paper.navigation.DomainCacheRewarm(
                () -> npcNavigation != null && npcNavigation.navigating(),
                () -> org.bukkit.Bukkit.getWorlds().stream().map(org.bukkit.World::getName).toList(),
                world -> roadNetworkCache.snapshot(world).regionIds(), regionDomainResolver::refreshRegions, mainThread,
                navigationService::onAvailabilityChanged, getLogger(), regionDomainResolver::holdGeneration,
                this::npcGuardsLookBeforeRulesChange, regionDomainResolver::releaseLastKnown);
        }
        getServer().getPluginManager().registerEvents(
            new net.knightsandkings.knk.paper.navigation.NavigationListener(navigationService), this);
        // Off-road navigation phase 7 step 2 (PandiO/knk-workspace#712): plaza lines on the trail, with
        // navigation.plaza-lines on (read per redraw; off draws today's trail)
        navigationService.setPlazaLines(() -> new net.knightsandkings.knk.paper.npc.nav.BukkitNavWorld(
            regionTracker == null ? null : regionTracker.regionIds()), this::plazaLineOptions);
        startWalkLinks(navigation, walk, access);
        // Off-road navigation phase 5.2 (PandiO/knk-workspace#709): landmark preference weights on walk legs in the
        // preferred mode and landmarks as walk-link ends, with navigation.landmarks on (off: nothing changes)
        if (landmarksConfig().enabled()) {
            navigationService.setLandmarks(new net.knightsandkings.knk.paper.navigation.engine.ModelLandmarks(
                () -> navigationModel == null ? null : navigationModel.holder(),
                new net.knightsandkings.knk.paper.navigation.WorldGuardRegionShapes(),
                landmarksConfig().preferenceMax()));
        }
        navigationService.start();

        // KNG-234: the navigation compass - any item matching the web app's material + display name rule.
        var compassSettings = new net.knightsandkings.knk.paper.navigation.CompassSettingsStore(
            apiClient.getNavigationCompassSettingsApi(), System::currentTimeMillis);
        compassSettings.refresh();
        cacheManager.registerRefreshHook("navigation compass settings", compassSettings::refresh);
        this.navigationCompass = new net.knightsandkings.knk.paper.navigation.NavigationCompassService(
            destinationEngine.enabled() ? () -> engineCompassSettings(compassSettings) : compassSettings::get,
            () -> navigationService, () -> navigationDestinations, () -> siegeService,
            (player, node) -> knkPermissible != null && knkPermissible.hasPermission(player, node),
            mainThread, System::currentTimeMillis, new net.knightsandkings.knk.paper.navigation.BukkitCompassItems());
        getServer().getPluginManager().registerEvents(
            new net.knightsandkings.knk.paper.navigation.NavigationCompassListener(navigationCompass), this);
        // PandiO/knk-workspace#176: an objective behind a closed gate is navigated to the gate in the way
        navigationCompass.setGateApproaches((objective, team) -> gateManager == null ? java.util.Optional.empty()
            : net.knightsandkings.knk.paper.navigation.SiegeGateApproaches.of(gateManager).approach(objective, team));
        if (siegeService != null) {
            // KNG-234: sieges that want it give the compass at the hub
            siegeService.addObserver(navigationCompass);
        }
        navigationService.setMatchScope(navigationCompass);
        if (destinationEngine.enabled()) {
            startDestinationEngine(compassSettings);
        }
        getLogger().info("Road navigation (/navigate) initialized");
    }

    /**
     * Destination engine phase 3 (DESIGN § 5, § 10, PandiO/knk-workspace#69), only with
     * {@code navigation.destination-engine: true}: one engine over the catalogue provider (the navigation model's
     * domains and Locations, the road network's streets and nodes) and the siege match provider (the compass's
     * objectives and team spawn, the gate approach of #176); /navigate, its completion and the compass ask it, and
     * NavigationService starts a session only from its handle (A20).
     */
    private void startDestinationEngine(net.knightsandkings.knk.paper.navigation.CompassSettingsStore compassSettings) {
        net.knightsandkings.knk.core.navigation.model.NavigationModelHolder holder = navigationModel == null
            ? new net.knightsandkings.knk.core.navigation.model.NavigationModelHolder() : navigationModel.holder();
        var catalogue = new net.knightsandkings.knk.core.navigation.engine.CatalogueProvider(holder::current,
            roadNetworkCache::snapshot);
        var match = new net.knightsandkings.knk.core.navigation.engine.SiegeMatchProvider(
            net.knightsandkings.knk.paper.navigation.engine.PlayerNavigationEngine.matchesOf(() -> siegeService),
            (objective, team) -> gateManager == null ? java.util.Optional.empty()
                : net.knightsandkings.knk.paper.navigation.SiegeGateApproaches.of(gateManager).approach(objective, team),
            net.knightsandkings.knk.paper.navigation.CompassMessages::siegeDetail);
        // off-road phase 5.1 (#708, destination engine § 3.2): the landmarks are one more World provider, only with
        // navigation.landmarks on (never through the old catalogue)
        java.util.List<net.knightsandkings.knk.core.navigation.destinations.Provider> worldProviders =
            new java.util.ArrayList<>(java.util.List.of(catalogue));
        if (landmarksConfig().enabled()) {
            worldProviders.add(new net.knightsandkings.knk.core.navigation.engine.LandmarkProvider(holder::current));
        }
        this.navigationEngine = net.knightsandkings.knk.paper.navigation.engine.PlayerNavigationEngine.create(
            java.util.List.copyOf(worldProviders), match,
            new net.knightsandkings.knk.paper.navigation.engine.PlayerNavigationEngine.Sources(
                uuid -> joinLoadingGuard != null && joinLoadingGuard.isLoading(uuid),
                uuid -> adminFreezeManager != null && adminFreezeManager.isFrozen(uuid),
                player -> modeService != null ? modeService.getActiveMode(player)
                    : net.knightsandkings.knk.core.domain.users.ActiveMode.NONE,
                (player, node) -> player.hasPermission(node) || (knkPermissible != null && knkPermissible.hasPermission(player, node)),
                () -> siegeService, () -> engineCompassSettings(compassSettings), holder::version,
                () -> navigationModel == null
                    ? net.knightsandkings.knk.core.navigation.model.ModelFreshness.of(null, java.time.Instant.now(), null)
                    : navigationModel.freshness()));
        navigationService.setHandleOnly(true);
        // phase 4 (#62, DESIGN § 8): running sessions are re-checked against the list every 2 s and at once on a
        // siege event (NavigationService's observer), a mode change, a freeze change (the freeze hook) and a model
        // refresh; a destination that left the list ends with the scope's reason (DESTINATION_NOT_ALLOWED)
        navigationService.setRevalidator(navigationEngine::revalidate);
        holder.onChange(model -> navigationService.revalidateSoon());
        if (modeService != null) {
            modeService.addModeListener((player, mode) -> navigationService.revalidateSoon());
        }
        navigationCompass.setEngine(() -> navigationEngine);
        getLogger().info("[Navigation] Destination engine on (navigation.destination-engine): /navigate, completion, "
            + "the compass and road access use the navigation model");
    }

    /** {@code navigation.landmarks} (off-road phase 5.1, #708), read once at start-up. */
    private net.knightsandkings.knk.paper.navigation.engine.LandmarksConfig landmarksConfig() {
        if (landmarksConfig == null) {
            landmarksConfig = net.knightsandkings.knk.paper.navigation.engine.LandmarksConfig.from(getConfig());
        }
        return landmarksConfig;
    }

    /** With the engine on: the compass settings of the navigation model (persisted, E1), else the live store's. */
    private net.knightsandkings.knk.core.navigation.compass.CompassSettings engineCompassSettings(
            net.knightsandkings.knk.paper.navigation.CompassSettingsStore store) {
        var model = navigationModel == null ? null : navigationModel.holder().current();
        return model != null ? model.compass() : store.get();
    }

    /**
     * Destination engine phase 2 (DESIGN § 7, PandiO/knk-workspace#103): the navigation model (domain places,
     * Locations, compass settings, road-access answers, an empty landmarks section) from its snapshot
     * {@code offline/navigation-model.json}, refreshed in the background with a paced per-domain fallback. Nothing
     * reads it before phase 3 (#69): /navigate, completion, the compass and NavigationService are unchanged.
     */
    private void startNavigationModel(net.knightsandkings.knk.core.navigation.DomainLocationResolver domainLocations) {
        try {
            this.navigationModel = net.knightsandkings.knk.paper.navigation.model.NavigationModelRuntime.create(
                net.knightsandkings.knk.paper.navigation.model.NavigationModelRuntime.source(
                    domainCatalogDataAccess, locationsDataAccess, apiClient.getNavigationCompassSettingsApi(),
                    // off-road phase 5.1 (#708): the landmarks section only with navigation.landmarks on
                    landmarksConfig().enabled() ? apiClient.getLandmarksApi() : null),
                net.knightsandkings.knk.paper.navigation.model.NavigationModelRuntime.placeLookup(domainLocations),
                getDataFolder().toPath(),
                net.knightsandkings.knk.paper.navigation.model.NavigationModelConfig.from(getConfig()));
            navigationModel.start();
            cacheManager.registerRefreshHook("navigation model", navigationModel::refreshNow);
        } catch (RuntimeException e) {
            getLogger().log(java.util.logging.Level.WARNING, "[Navigation] Navigation model not started", e);
            this.navigationModel = null;
        }
    }

    /**
     * Live edge tags for the router (KNG-27 live test 2026-10-08, findings N3/N4): the WorldGuard regions and
     * gate doors each edge passes now, added to the stored tags - a domain region made after the build or a
     * gate a recording missed counts without a rebuild. Re-tagged when a world's network changes and every
     * minute, a budgeted number of region lookups per tick; a change re-checks the active routes.
     */
    private net.knightsandkings.knk.paper.roads.LiveEdgeTags startLiveEdgeTags(java.util.concurrent.Executor mainThread) {
        var regionIds = regionTracker.regionIds();
        var budget = net.knightsandkings.knk.paper.utils.TickBudget.server();
        var surface = net.knightsandkings.knk.paper.navigation.TrailRenderer.roadSurface(roadNetworkCache::roadMaterialNames);
        var evaluator = new net.knightsandkings.knk.core.regions.DomainAccessEvaluator();
        var tags = new net.knightsandkings.knk.paper.roads.LiveEdgeTags(roadNetworkCache::snapshot,
            new net.knightsandkings.knk.paper.roads.LiveEdgeTags.Probe() {
                @Override
                public java.util.Set<String> regionsAt(String world, int x, int feetY, int z) {
                    org.bukkit.World w = org.bukkit.Bukkit.getWorld(world);
                    return w == null || regionIds == null ? java.util.Set.of() : regionIds.at(w, x, feetY, z);
                }

                @Override
                public net.knightsandkings.knk.core.roads.build.GateCells gates(String world) {
                    return net.knightsandkings.knk.paper.roads.GateCellsIndex.of(gateManager, world);
                }

                // KNG-110: the road's width where a region covers part of it - the trail's road cells
                @Override
                public net.knightsandkings.knk.core.roads.route.TrailCentring.Ground ground(String world) {
                    org.bukkit.World w = org.bukkit.Bukkit.getWorld(world);
                    return w == null ? null : surface.apply(w);
                }

                @Override
                public boolean loaded(String world, int x, int z) {
                    org.bukkit.World w = org.bukkit.Bukkit.getWorld(world);
                    return w != null && w.isChunkLoaded(x >> 4, z >> 4);
                }

                @Override
                public void load(String world, int x, int z, Runnable then) {
                    org.bukkit.World w = org.bukkit.Bukkit.getWorld(world);
                    if (w == null) {
                        then.run();
                        return;
                    }
                    // Paper completes on the main thread: read the chunk at once, before it may unload again
                    w.getChunkAtAsync(x >> 4, z >> 4, false).whenComplete((chunk, error) -> {
                        if (org.bukkit.Bukkit.isPrimaryThread()) {
                            then.run();
                        } else {
                            mainThread.execute(then);
                        }
                    });
                }
            },
            () -> budget.perTick(net.knightsandkings.knk.paper.roads.LiveEdgeTags.LOOKUPS_PER_TICK,
                net.knightsandkings.knk.paper.roads.LiveEdgeTags.LOOKUPS_PER_TICK_LAGGING),
            task -> org.bukkit.Bukkit.getScheduler().runTaskAsynchronously(this, task), mainThread,
            world -> {
                if (navigationService != null) {
                    navigationService.onNetworkChanged(world);
                }
            },
            (world, regions) -> regionDomainResolver.warmCache(world, regions), System::currentTimeMillis,
            // rev. 7 Part C: a region whose domain's rule is "Ignored" for roads (houses, shops) does not cut roads;
            // read from the /navigate catalogue, which carries each domain's region (not the region → domain cache,
            // which /knk cache refresh clears)
            regionId -> navigationRoadAccess == null || !navigationRoadAccess.roadsIgnoreRegion(regionId),
            // KNG-110: a region whose domain keeps someone off the road, or one the domain cache does not know, makes
            // the pass look across the road; elsewhere the centre line decides, as before
            net.knightsandkings.knk.paper.roads.LiveEdgeTags.restrictsByDomainInWorld(
                regionDomainResolver::getDomainByRegionIdNoRefresh, evaluator));
        roadNetworkCache.addListener(tags::refresh);
        if (navigationRoadAccess != null) {
            // a changed "Ignored" set recuts the roads at once (else at the next pass, up to a minute later)
            navigationRoadAccess.onRoadAccessChanged(() -> mainThread.execute(() -> tags.refreshAll(
                org.bukkit.Bukkit.getWorlds().stream().map(org.bukkit.World::getName).toList())));
        }
        org.bukkit.Bukkit.getScheduler().runTaskTimer(this, net.knightsandkings.knk.core.metrics.PluginMetrics.timed("nametags.tick", tags::tick), 1L, 1L);
        org.bukkit.Bukkit.getScheduler().runTaskTimer(this,
            () -> tags.refreshAll(org.bukkit.Bukkit.getWorlds().stream().map(org.bukkit.World::getName).toList()),
            net.knightsandkings.knk.paper.roads.LiveEdgeTags.INTERVAL_TICKS, net.knightsandkings.knk.paper.roads.LiveEdgeTags.INTERVAL_TICKS);
        return tags;
    }

    /**
     * KNG-51 (docs/specs/navigation/LAST_MILE_PATHFINDING.md §3, §8): walkable paths for direct mode -
     * the shared chunk capture (main thread, tick budget, TTL cache), the player's gate/door/region
     * access and one stateless search on its own executor of {@code max-concurrent-searches} threads
     * (not the road router's single thread: a walk search may wait for domain lookups). Null - straight
     * lines, exactly as before KNG-51 - when {@code navigation.walk.enabled} is false (the kill switch).
     */
    private net.knightsandkings.knk.paper.navigation.NavigationService.Walk initializeWalkPaths(
            net.knightsandkings.knk.paper.config.NavigationConfig navigation,
            net.knightsandkings.knk.paper.navigation.NavigationAccess access) {
        if (!navigation.walk().enabled()) {
            getLogger().info("Walkable navigation paths disabled (navigation.walk.enabled: false) - direct mode draws straight lines");
            return null;
        }
        this.walkSnapshots = new net.knightsandkings.knk.paper.navigation.walk.WalkSnapshotService(
            navigation.passabilityRules(net.knightsandkings.knk.paper.roads.ChunkSnapshotSurfaceGrid.bukkitCollidable()),
            navigation.walk(), net.knightsandkings.knk.paper.utils.TickBudget.server(), System::currentTimeMillis);
        walkSnapshots.start(this);
        java.util.concurrent.atomic.AtomicInteger walkThreads = new java.util.concurrent.atomic.AtomicInteger();
        this.walkSearches = Executors.newFixedThreadPool(navigation.walk().maxConcurrentSearches(), r -> {
            Thread t = new Thread(r, "knk-navigation-walk-" + walkThreads.incrementAndGet());
            t.setDaemon(true);
            return t;
        });
        this.walkAccessFactory = net.knightsandkings.knk.paper.navigation.walk.WorldGuardWalkAccess.factory(access);
        var preparer = net.knightsandkings.knk.paper.navigation.walk.WalkLegPreparer.server(walkSnapshots,
            walkAccessFactory, navigation.walk(), navigation.guidanceV2(), gateManager);
        var search = new net.knightsandkings.knk.core.roads.walk.WalkSearch();
        // link C1: NPCs call the same capture, access and search for their off-road legs
        this.npcWalkSources = new net.knightsandkings.knk.paper.npc.nav.NpcWalkPlanner.Sources(walkSnapshots,
            world -> net.knightsandkings.knk.paper.roads.GateCellsIndex.of(gateManager, world),
            net.knightsandkings.knk.paper.navigation.walk.WalkSnapshotService::of, navigation.walk(), search,
            walkSearches, task -> org.bukkit.Bukkit.getScheduler().runTask(this, task), org.bukkit.Bukkit::getWorld);
        return new net.knightsandkings.knk.paper.navigation.NavigationService.Walk(preparer, search, walkSearches);
    }

    /**
     * Off-road navigation phase 2 (PandiO/knk-workspace#705): with {@code navigation.walk-links} on (and walk paths on),
     * the walk-link cache, its tagger (WorldGuard regions at the path, the gate cells' doors) and the block-change hook
     * (O18) are set up; off, nothing is made and navigation routes exactly as before.
     */
    private void startWalkLinks(net.knightsandkings.knk.paper.config.NavigationConfig navigation,
                                net.knightsandkings.knk.paper.navigation.NavigationService.Walk walk,
                                net.knightsandkings.knk.paper.navigation.NavigationAccess access) {
        if (!navigation.walkLinks().enabled()) {
            return;
        }
        if (walk == null) {
            getLogger().warning("navigation.walk-links is on but walk paths are off (navigation.walk.enabled: false):"
                + " walk links stay off");
            return;
        }
        var cache = new net.knightsandkings.knk.core.roads.links.WalkLinkCache(System::currentTimeMillis,
            navigation.walkLinks().ttlSeconds(), navigation.walkLinks().retrySeconds(),
            net.knightsandkings.knk.core.roads.links.WalkLinkCache.DEFAULT_MAX_ENTRIES);
        navigationService.setWalkLinks(new net.knightsandkings.knk.paper.navigation.NavigationService.WalkLinks(
            navigation.walkLinks(), cache, new net.knightsandkings.knk.core.roads.links.WalkLinkCounters(),
            new net.knightsandkings.knk.paper.navigation.walk.WalkLinkTagger(access::regionsAt,
                world -> net.knightsandkings.knk.paper.roads.GateCellsIndex.of(gateManager, world))));
        this.walkTerrainListener = new net.knightsandkings.knk.paper.navigation.walk.WalkTerrainListener(cache);
        walkTerrainListener.start(this);
        getLogger().info("Walk links on (navigation.walk-links): range " + navigation.walkLinks().range()
            + ", ratio " + navigation.walkLinks().ratio() + ", road-first share " + navigation.walkLinks().roadFirstShare()
            + " / max ratio " + navigation.walkLinks().roadFirstMaxRatio());
    }

    /**
     * R18 (road navigation plan §2): the Location/Street/District/Structure data accesses were never
     * constructed on trunk before KNG-17 and KNG-27; both build them here, once, as fields - /spawn
     * (KNG-17) and the road code share them. Safe to call more than once.
     */
    private void ensureDomainDataAccesses() {
        if (locationsDataAccess == null) {
            locationsDataAccess = dataAccessFactory.createLocationsDataAccess(config.cache().ttl(), locationsQueryApi);
        }
        if (streetsDataAccess == null) {
            // CacheManager has no street cache (streets were never read by the plugin before): one here.
            streetsDataAccess = dataAccessFactory.createStreetsDataAccess(
                new net.knightsandkings.knk.core.cache.StreetCache(config.cache().ttl()), streetsQueryApi);
        }
        if (districtsDataAccess == null) {
            districtsDataAccess = dataAccessFactory.createDistrictsDataAccess(cacheManager.getDistrictCache(), districtsQueryApi);
        }
        if (structuresDataAccess == null) {
            structuresDataAccess = dataAccessFactory.createStructuresDataAccess(cacheManager.getStructureCache(), structuresQueryApi);
        }
    }

    /** The road network cache (null while navigation is disabled); Phase 4's /navigate reads it. */
    public net.knightsandkings.knk.paper.roads.RoadNetworkCache getRoadNetworkCache() {
        return roadNetworkCache;
    }

    /** The WorldGuard region tracker (R8: its {@code regionIds()} is the shared region lookup). */
    public WorldGuardRegionTracker getRegionTracker() {
        return regionTracker;
    }

    public RegionDomainResolver getRegionDomainResolver() {
        return regionDomainResolver;
    }

    /** Domain discovery's exclusions; null when discovery is disabled. */
    public net.knightsandkings.knk.paper.discovery.DiscoveryEligibility getDiscoveryEligibility() {
        return discoveryEligibility;
    }

    /**
     * KNG-18 Phase 1 (docs/specs/private-messages/DESIGN.md §3.3): /msg, /reply, social spy and the
     * local PM log; Phase 2: ignore lists; Phase 3: knk-web-api's PM log and the command-log filter.
     * Needs knkPermissible, adminFreezeManager, the user cache and the API client.
     */
    private void initPrivateMessaging() {
        KnkConfig.PrivateMessagesConfig pmConfig = config.privateMessages();
        java.time.Clock clock = java.time.Clock.systemDefaultZone();
        this.visiblePlayers = net.knightsandkings.knk.paper.commands.support.VisiblePlayers.bukkit();
        this.spyService = new net.knightsandkings.knk.paper.user.SpyService(
            knkPermissible, new org.bukkit.NamespacedKey(this, "socialspy"), org.bukkit.Bukkit::getOnlinePlayers);
        // Realtime S2 (#179): permission changes reach the audience as events; the timer slows down while connected.
        spyService.start(this, pmConfig.spyRefreshSeconds(), fallbackPolling);
        this.ignoreService = new net.knightsandkings.knk.paper.user.IgnoreService(
            apiClient.getUserIgnoresApi(),
            uuid -> cacheManager.getUserCache().getStale(uuid)
                .map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null),
            uuid -> {
                org.bukkit.entity.Player online = org.bukkit.Bukkit.getPlayer(uuid);
                return online != null && online.isOnline();
            },
            clock, offlineSecurity);
        // Players already online after a reload: load their lists (joins load their own).
        getServer().getScheduler().runTaskLater(this, () -> org.bukkit.Bukkit.getOnlinePlayers()
            .forEach(online -> ignoreService.load(online.getUniqueId())), 20L);
        java.util.List<net.knightsandkings.knk.paper.user.PrivateMessageLogger> pmLogSinks = new java.util.ArrayList<>();
        if (pmConfig.log().localEnabled()) {
            var localLog = new net.knightsandkings.knk.paper.user.LocalFilePrivateMessageLog(
                getDataFolder().toPath().resolve("logs"), pmConfig.log().localRetentionDays(), clock);
            localLog.start();
            pmLogSinks.add(localLog);
            localDataEraser.register("private message log file", net.knightsandkings.knk.core.privacy.LocalDataEraser.Where.WORKER, account -> localLog.purge(account.formerUuid()));
        }
        // Phase 3: knk-web-api's PM log (POST api/private-message-log/batch needs the service key).
        if (pmConfig.log().apiEnabled()) {
            this.apiPrivateMessageLog = new net.knightsandkings.knk.paper.user.ApiPrivateMessageLog(
                new net.knightsandkings.knk.core.messaging.PrivateMessageLogShipper(
                    apiClient.getPrivateMessageLogApi(),
                    getDataFolder().toPath().resolve("private-messages-spool.jsonl"),
                    net.knightsandkings.knk.core.messaging.PrivateMessageLogShipper.DEFAULT_CAPACITY,
                    net.knightsandkings.knk.core.messaging.PrivateMessageLogShipper.DEFAULT_BATCH_SIZE,
                    java.time.Duration.ofSeconds(pmConfig.log().flushSeconds()),
                    clock));
            apiPrivateMessageLog.start();
            pmLogSinks.add(apiPrivateMessageLog);
            var erasurePmQueue = apiPrivateMessageLog;
            localDataEraser.register("private message queue", net.knightsandkings.knk.core.privacy.LocalDataEraser.Where.WORKER, account -> erasurePmQueue.purge(account.formerUuid()));
            if (!"apikey".equalsIgnoreCase(config.api().auth().type())) {
                getLogger().warning("private-messages.log.api-enabled is on but api.auth.type is not apikey: knk-web-api "
                    + "will refuse the PM log (401) and messages will pile up in the queue.");
            }
        }
        this.privateMessageLogger = net.knightsandkings.knk.paper.user.PrivateMessageLogger.all(pmLogSinks);
        // Only with a PM log in place: otherwise the server log would be the only record.
        if (pmConfig.log().filterCommandLog() && !pmLogSinks.isEmpty()) {
            var filter = new net.knightsandkings.knk.paper.chat.PrivateMessageCommandLogFilter();
            if (filter.install()) {
                this.privateMessageCommandLogFilter = filter;
                getLogger().info("Private messages are filtered out of the server command log");
            }
        }
        this.messagingService = new net.knightsandkings.knk.paper.user.MessagingService(
            pmConfig, knkPermissible, adminFreezeManager, spyService, privateMessageLogger, ignoreService, visiblePlayers,
            // Same rank colour as the player's tab-list name (KNG-7); cache-only checks, display only.
            player -> net.knightsandkings.knk.paper.utils.TabListTeam.resolve(
                knkPermissible.hasPermission(player, ModeService.OWNER_NODE),
                knkPermissible.hasPermission(player, ModeService.STAFF_NODE),
                cacheManager.getUserCache().getStale(player.getUniqueId()).orElse(null)).color(),
            org.bukkit.Bukkit::getConsoleSender, MenuService.mainThreadExecutor(this), clock
        );
    }

    /**
     * Chat hashtag tokens (PandiO/knk-workspace#233): #hand, #kills, #kills@Steve, … in public chat, private
     * messages and staff chat. Needs the API (statistics and the user lookup); the Game Settings limits are read per
     * message because the settings manager starts later.
     */
    private void initChatTokens() {
        if (apiClient == null || cacheManager == null || usersDataAccess == null || knkPermissible == null) {
            getLogger().warning("Chat tokens not enabled - the API, user cache or permissions failed to initialize");
            return;
        }
        var statisticsApi = apiClient.getStatisticsApi();
        var consent = new net.knightsandkings.knk.core.chat.tokens.ShareConsent();
        var consentFile = new net.knightsandkings.knk.paper.chat.tokens.ShareConsentFile(getDataFolder(), consent);
        consentFile.load();
        var userCache = cacheManager.getUserCache();
        this.chatTokenService = new net.knightsandkings.knk.paper.chat.tokens.ChatTokenService(
            MenuService.mainThreadExecutor(this),
            knkPermissible::hasPermission,
            () -> gameSettingsManager != null && gameSettingsManager.current() != null
                ? gameSettingsManager.current().chatTokens()
                : net.knightsandkings.knk.core.domain.settings.KnkChatTokenSettings.off(),
            userCache::getStale,
            name -> usersDataAccess.getByUsernameAsync(name)
                .thenApply(result -> result != null && result.isSuccess() ? result.value() : java.util.Optional.<net.knightsandkings.knk.core.domain.users.UserSummary>empty()),
            org.bukkit.Bukkit::getPlayerExact,
            // #kills@Steve: Steve's name in his tab-list colour (KNG-7), also when he is offline.
            user -> {
                if (user.uuid() == null) {
                    return net.knightsandkings.knk.paper.utils.TabListTeam.resolve(false, false, user).color();
                }
                org.bukkit.OfflinePlayer target = org.bukkit.Bukkit.getPlayer(user.uuid());
                if (target == null) {
                    target = org.bukkit.Bukkit.getOfflinePlayer(user.uuid());
                }
                return net.knightsandkings.knk.paper.utils.TabListTeam.resolve(
                    knkPermissible.hasPermission(target, ModeService.OWNER_NODE),
                    knkPermissible.hasPermission(target, ModeService.STAFF_NODE), user).color();
            },
            new net.knightsandkings.knk.paper.chat.tokens.ChatStatisticsCache(statisticsApi::getPublicStatistics, System::nanoTime),
            statisticsApi, consent, consentFile::save, java.time.Clock.systemUTC());
        if (messagingService != null) {
            messagingService.setTokenExpander(chatTokenService);
        }
    }

    private void registerEvents(WorldGuardRegionTracker regionTracker) {
        var pluginManager = getServer().getPluginManager();
        if (chatTokenService != null) {
            var plugin = this;
            pluginManager.registerEvents(new net.knightsandkings.knk.paper.chat.tokens.ChatTokenListener(chatTokenService,
                MenuService.mainThreadExecutor(this),
                task -> getServer().getScheduler().runTaskLaterAsynchronously(plugin, task, 100L)), this);
            // #kills@ + Tab offers the players the viewer can see (staff/owner mode respected).
            var completions = new net.knightsandkings.knk.paper.chat.tokens.ChatTokenCompletionSync(
                knkPermissible::hasPermission, org.bukkit.Bukkit::getOnlinePlayers,
                task -> getServer().getScheduler().runTask(plugin, task));
            pluginManager.registerEvents(completions, this);
            getServer().getScheduler().runTaskTimer(this, completions::refreshAll,
                net.knightsandkings.knk.paper.chat.tokens.ChatTokenCompletionSync.REFRESH_TICKS,
                net.knightsandkings.knk.paper.chat.tokens.ChatTokenCompletionSync.REFRESH_TICKS);
        }
        // Event registration moved to onEnable after region transition service setup

        pluginManager.registerEvents(new WorldGuardRegionListener(regionTracker), this);
        // QOL hotfix 2026-10-25: where only __global__ applies, default players neither build nor use decorations and
        // crafting blocks, and explosions break nothing (regions.global.protection; doors and storage stay usable).
        var globalProtection = new net.knightsandkings.knk.paper.regions.GlobalRegionProtectionListener(
            () -> getConfig().getBoolean(net.knightsandkings.knk.paper.regions.GlobalRegionProtectionListener.CONFIG_PATH, true),
            net.knightsandkings.knk.paper.regions.GlobalRegionProtectionListener.craftingBlocks(
                getConfig().getStringList(net.knightsandkings.knk.paper.regions.GlobalRegionProtectionListener.CRAFTING_BLOCKS_PATH),
                getLogger()::warning),
            regionTracker.regionIds()::at,
            player -> hasRegionBypass(player) || hasWorldGuardRegionBypass(player));
        // Player harvesting (#134): a qualified harvest in a yield area outside every region (a logger's radius) passes.
        globalProtection.setAllowedBreaks(net.knightsandkings.knk.paper.production.harvest.HarvestModule::anyAllowsBreak);
        pluginManager.registerEvents(globalProtection, this);
        // PandiO/knk-workspace#157: storage in regions that refuse it (towns and other domains) for players in staff or
        // owner mode and holders of knk.region.bypass.containers (Moderator and Admin), before WorldGuard's own check.
        pluginManager.registerEvents(new net.knightsandkings.knk.paper.regions.ContainerAccessWorldGuardListener(
            new net.knightsandkings.knk.paper.regions.ContainerAccessBypass(
                player -> modeService != null
                    && modeService.getActiveMode(player) != net.knightsandkings.knk.core.domain.users.ActiveMode.NONE,
                player -> player.hasPermission(net.knightsandkings.knk.paper.regions.ContainerAccessBypass.NODE)
                    || (knkPermissible != null
                        && knkPermissible.hasPermission(player, net.knightsandkings.knk.paper.regions.ContainerAccessBypass.NODE)))), this);
        if (gameSettingsManager != null) {
            pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.GameSettingsWorldListener(this, gameSettingsManager), this);
            pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.GameSettingsMotdListener(gameSettingsManager), this);
            pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.GameSettingsWeatherCommandListener(gameSettingsManager), this);
        }
        PlayerListener playerListener = new PlayerListener(usersDataAccess, gameSettingsManager, this.getCacheManager(), knkPermissible, usersCommandApi, kitsCommandApi, itemBlueprintsDataAccess, minecraftMaterialRefsDataAccess, ignoreService, newPlayerWindow);
        playerListener.setKitRewardRouter(this::kitRewardRouter); // first-join kits through the reward inbox (#684)
        playerListener.setHubAdmitted(uuid -> hubService != null && hubService.consumeAdmitted(uuid));
        // #486: read when a player connects (the realtime erasure sync is set up later in onEnable).
        playerListener.setBeforeAccountLookup(uuid -> {
            var erasures = accountErasureService;
            if (erasures != null) {
                erasures.awaitCaughtUp(ERASURE_JOIN_WAIT);
            }
        });
        pluginManager.registerEvents(playerListener, this);
        if (playerCurrencyService != null) {
            // Drops a leaving player's open /pay confirmation and its expiry notice.
            pluginManager.registerEvents(playerCurrencyService, this);
        }
        UserAccountListener userAccountListener = new UserAccountListener(this, userManager, joinLoadingGuard, config.messages(), getLogger(),
            playerCurrencyService, newPlayerWindow, config.onboarding());
        // #486: the first join is decided once the join's sync knows the account: the erasure mark (set later in onEnable,
        // read at the join) and the first-join kits follow that one decision, as do the welcome and the quiet minutes.
        userAccountListener.setFirstJoinHooks(uuid -> {
            var marks = erasedPlayerMarks;
            return marks != null && marks.take(uuid);
        }, playerListener::requestFirstJoinKits);
        if (userManager != null && newPlayerWindow != null) {
            userManager.setAccountCreatedListener(newPlayerWindow::accountCreated);
        }
        pluginManager.registerEvents(userAccountListener, this);
        getLogger().info("Registered UserAccountListener for account management");
        pluginManager.registerEvents(new JoinLoadingRestrictionListener(joinLoadingGuard), this);
        pluginManager.registerEvents(new ModeListener(modeService), this);
        getLogger().info("Registered ModeListener for owner/staff mode restore");
        pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.VanishServerListListener(modeService::isVanished), this);
        pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.AdminFreezeListener(this, adminFreezeManager, usersDataAccess), this);
        getLogger().info("Registered AdminFreezeListener for /freeze enforcement");
        pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.PrivateMessageSessionListener(
            this, messagingService, spyService, ignoreService), this);
        // KNG-25: /minecraft:tell and /minecraft:w broke the typing player's secure chat (always on -
        // the plugin's tell/w aliases shadow the vanilla redirects whether or not the block below runs).
        pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.ShadowedVanillaCommandListener(), this);
        if (config.privateMessages().blockVanillaCommands()) {
            pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.VanillaMessagingBlockListener(), this);
            getLogger().info("Registered VanillaMessagingBlockListener (/minecraft:msg|tell|w -> /msg; /teammsg, /tm, /me off)");
        }
    }
    
    /** KNG-115 service-wide API up/down state; null when api.connectivity.enabled is false. */
    public net.knightsandkings.knk.core.connectivity.ApiConnectivity getApiConnectivity() {
        var monitor = apiConnectivityMonitor;
        return monitor == null ? null : monitor.connectivity();
    }

    /**
     * KNG-171: true while gateway reads skip knk-web-api - the connectivity state is DOWN and
     * {@code api.connectivity.skip-api-while-down} is on. Reads the current monitor on every call.
     */
    public boolean isApiSkippedWhileDown() {
        var connectivity = getApiConnectivity();
        return skipApiWhileDown && connectivity != null && connectivity.isApiDown();
    }

    /** {@code api.connectivity.skip-api-while-down} (KNG-171). */
    public boolean isSkipApiWhileDownEnabled() {
        return skipApiWhileDown;
    }

    /**
     * The realtime channel to knk-web-api's game hub (PandiO/knk-workspace#178, DESIGN §4.4). With
     * {@code realtime.enabled: false} (the default) it only logs that it is off. On every (re)connect it sends the
     * roster and runs these existing refresh paths, in order (P3): the {@code /knk cache refresh} hooks (permissions,
     * item blueprints, game settings, teleport, navigation, region domains, ...), the domain access flag sync, the
     * lootbox runtime refresh, then (S2, #179) a re-read of every online player and one drain of the notification queue.
     */
    private void initializeRealtime() {
        try {
            var settings = net.knightsandkings.knk.paper.realtime.RealtimeSettings.fromConfig(getConfig());
            var hooks = new net.knightsandkings.knk.core.realtime.ResyncHooks();
            if (cacheManager != null) {
                hooks.register("cache refresh hooks", cacheManager::runRefreshHooks);
            }
            if (domainAccessSync != null) {
                hooks.register("domain access flags", () -> domainAccessSync.syncNow().exceptionally(error -> null));
            }
            if (lootboxRuntime != null) {
                hooks.register("lootbox runtime", () -> lootboxRuntime.refresh().exceptionally(error -> null));
            }
            if (mapReporting != null && mapReporting.enabled()) {
                hooks.register("map region outlines", mapReporting::resendAll);
            }
            realtimePollMultiplier = settings.fallbackPollMultiplier();
            realtimeService = new net.knightsandkings.knk.paper.realtime.RealtimeService(this, settings,
                config.api().baseUrl(), createAuthProvider(config.api().auth()), hooks, realtimeStats,
                uuid -> cacheManager == null ? null
                    : cacheManager.getUserCache().getStale(uuid).map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null));
            registerUserStateSync(hooks);
            registerWorldTaskSync(hooks);
            registerConfigSync(hooks);
            registerErasureSync(hooks);
            registerModerationSync();
            registerGateCommandSync(); // overview map L7 (#741): web gate commands (API flag Map:GateCommands:Enabled)
            registerRegionQuerySync(); // #988: region geometry (always) and weapon spot site check (siege.weapons.enabled)
            registerTerritorySync(hooks); // territory (#689): TerritoryChanged, only with production.enabled
            if (metricsService != null) {
                metricsService.register(realtimeStats);
            }
            realtimeService.start();
        } catch (RuntimeException e) {
            // The channel is optional: polls and TTLs keep working without it (P5).
            getLogger().log(java.util.logging.Level.SEVERE, "Realtime channel failed to start; polls and TTLs as before", e);
        }
    }

    /**
     * Realtime S2 (PandiO/knk-workspace#179, DESIGN §6.1): the user-state handlers (permissions, groups, balances,
     * freeze, mode, user, pushed notifications) on the dispatcher, before the client starts; and two resync steps
     * after the S1 ones: re-read every online player, then drain the notification queue once.
     */
    private void registerUserStateSync(net.knightsandkings.knk.core.realtime.ResyncHooks hooks) {
        if (cacheManager == null || usersDataAccess == null) {
            getLogger().warning("Realtime: user-state events not handled (user cache not ready)");
            return;
        }
        java.util.concurrent.Executor main = runnable -> {
            if (!isEnabled()) {
                return;
            }
            if (org.bukkit.Bukkit.isPrimaryThread()) {
                runnable.run();
            } else {
                org.bukkit.Bukkit.getScheduler().runTask(this, runnable);
            }
        };
        var display = new net.knightsandkings.knk.paper.realtime.BukkitUserStateDisplay(
            (player, summary) -> net.knightsandkings.knk.paper.utils.ScoreboardUtil.setScoreboard(List.of(player), knkPermissible, summary),
            modeService, spyService, getLogger());
        var sync = new net.knightsandkings.knk.paper.realtime.UserStateSync(main, org.bukkit.Bukkit::getPlayer,
            org.bukkit.Bukkit::getOnlinePlayers, cacheManager.getUserCache(), usersDataAccess, permissionsDataAccess,
            permissionGroupsDataAccess, offlineSecurity, adminFreezeManager, display,
            playerNotificationPoller == null ? null : playerNotificationPoller::deliverPushed, getLogger());
        sync.register(realtimeService.dispatcher());
        this.userStateSync = sync;
        hooks.register("online users", sync::resyncOnlinePlayers);
        if (playerNotificationPoller != null) {
            hooks.register("player notifications", playerNotificationPoller::drainNow);
        }
    }

    /**
     * Kick and ban from the web app (PandiO/knk-workspace#574, DESIGN §6.10): {@code PlayerKick} kicks an online player,
     * {@code PlayerBan} adds the profile to Paper's ban list (permanent) and kicks them if online; texts from
     * {@code realtime.moderation.*}. No resync step: the API keeps no kick/ban state to re-read.
     */
    private void registerModerationSync() {
        java.util.concurrent.Executor main = runnable -> {
            if (!isEnabled()) {
                return;
            }
            if (org.bukkit.Bukkit.isPrimaryThread()) {
                runnable.run();
            } else {
                org.bukkit.Bukkit.getScheduler().runTask(this, runnable);
            }
        };
        new net.knightsandkings.knk.paper.realtime.ModerationRealtimeSync(main, org.bukkit.Bukkit::getPlayer,
            new net.knightsandkings.knk.paper.realtime.BukkitProfileBans(),
            net.knightsandkings.knk.paper.realtime.ModerationSettings.fromConfig(getConfig()),
            new net.knightsandkings.knk.core.realtime.RecentActionIds(), getLogger())
            .register(realtimeService.dispatcher());
    }

    /**
     * Overview map L7 (PandiO/knk-workspace#741, OVERVIEW_MAP_DESIGN § 7.1.3, O17): {@code GateCommand} from the web app
     * runs the existing gate operations (open, close, toggle, the {@code /gate repair} repair) with the normal animation
     * and answers {@code GateCommandResult}. A gate held by a siege lockdown refuses. The API's
     * {@code Map:GateCommands:Enabled} (off by default) decides whether commands are sent at all; no plugin key.
     */
    private void registerGateCommandSync() {
        if (gateManager == null) {
            getLogger().warning("Realtime: web gate commands not handled (gates not loaded)");
            return;
        }
        java.util.concurrent.Executor main = runnable -> {
            if (!isEnabled()) {
                return;
            }
            if (org.bukkit.Bukkit.isPrimaryThread()) {
                runnable.run();
            } else {
                org.bukkit.Bukkit.getScheduler().runTask(this, runnable);
            }
        };
        var gateSupport = new net.knightsandkings.knk.paper.commands.GateCommandSupport(gateManager, gateStructuresApi,
            gateDoorsApi, new net.knightsandkings.knk.paper.gates.GateTargeting(gateManager));
        var handler = new net.knightsandkings.knk.core.gates.command.GateCommandHandler(gateManager,
            structureId -> siegeGates != null && siegeGates.lobbyIdOf(structureId) != null, gateSupport::repair);
        var service = realtimeService;
        new net.knightsandkings.knk.paper.realtime.GateCommandRealtimeSync(main, handler, service::send,
            new net.knightsandkings.knk.core.realtime.RecentActionIds(), getLogger())
            .register(service.dispatcher());
    }

    /**
     * PandiO/knk-workspace#988: the API's region queries over the game hub. {@code RegionGeometryQuery} (world, kind, min
     * and max corner, points of a WorldGuard region) is answered always; {@code SpotSiteCheckQuery} (a siege weapon spot's
     * floor and space) only with {@code siege.weapons.enabled}. The API's {@code RegionQueries:Enabled} decides whether it
     * asks at all. Both only read the world.
     */
    private void registerRegionQuerySync() {
        java.util.concurrent.Executor main = runnable -> {
            if (!isEnabled()) {
                return;
            }
            if (org.bukkit.Bukkit.isPrimaryThread()) {
                runnable.run();
            } else {
                org.bukkit.Bukkit.getScheduler().runTask(this, runnable);
            }
        };
        var service = realtimeService;
        var lookup = new net.knightsandkings.knk.paper.regions.WorldGuardShapeLookup();
        net.knightsandkings.knk.paper.realtime.RegionQueryRealtimeSync.geometry(main, lookup, service::send, getLogger())
            .register(service.dispatcher());
        net.knightsandkings.knk.paper.siege.weapons.SiegeWeaponsModule.registerSiteCheck(
            net.knightsandkings.knk.paper.siege.weapons.SiegeWeaponsSettings.from(getConfig()), service.dispatcher(), main,
            lookup, world -> {
                org.bukkit.World w = org.bukkit.Bukkit.getWorld(world);
                return w == null ? null : new net.knightsandkings.knk.paper.siege.weapons.BukkitBlockProbe(w);
            }, service::send, getLogger());
    }

    /**
     * Realtime S5 (PandiO/knk-workspace#184, DESIGN §7.4): {@code AccountErased} kicks an online player with a neutral
     * message and then deletes what this server keeps about the account (the {@link #localDataEraser} steps the features
     * registered, plus the user caches and the list of Minecraft's own player files for the owner); every (re)connect
     * catches up through {@code GET api/privacy/erasures?since={lastId}} with the position in {@code erasure-feed.json}.
     * The hourly offline-identity check (KNG-58) stays as the backstop, and is the only path with the hub off.
     */
    private void registerErasureSync(net.knightsandkings.knk.core.realtime.ResyncHooks hooks) {
        var settings = net.knightsandkings.knk.paper.privacy.ErasureSettings.fromConfig(getConfig());
        java.util.concurrent.Executor main = runnable -> {
            if (!isEnabled()) {
                return;
            }
            if (org.bukkit.Bukkit.isPrimaryThread()) {
                runnable.run();
            } else {
                org.bukkit.Bukkit.getScheduler().runTask(this, runnable);
            }
        };
        if (cacheManager != null) {
            var userCache = cacheManager.getUserCache();
            var users = usersDataAccess;
            var permissions = permissionsDataAccess;
            var accounts = userManager;
            localDataEraser.register("user caches", net.knightsandkings.knk.core.privacy.LocalDataEraser.Where.WORKER, account -> {
                int dropped = 0;
                if (account.formerUuid() != null) {
                    dropped += userCache.getStale(account.formerUuid()).isPresent() ? 1 : 0;
                    userCache.invalidate(account.formerUuid());
                    if (users != null) {
                        users.invalidate(account.formerUuid());
                    }
                    if (accounts != null && accounts.getCachedUser(account.formerUuid()) != null) {
                        accounts.clearCachedUser(account.formerUuid());
                        dropped++;
                    }
                }
                if (permissions != null) {
                    permissions.forget(account.userId());
                }
                return dropped;
            });
        }
        // #486: the erased account's player keeps Minecraft's own files (hasPlayedBefore), so their next join is marked
        // as a first join here (welcome, quiet discovery minutes), whether the erasure came by push or by catch-up.
        var marks = new net.knightsandkings.knk.core.privacy.ErasedPlayerMarks(
            getDataFolder().toPath().resolve("erasure-first-joins.json"), java.time.Clock.systemUTC(), getLogger());
        this.erasedPlayerMarks = marks;
        var window = newPlayerWindow;
        localDataEraser.register("next join is a first join", net.knightsandkings.knk.core.privacy.LocalDataEraser.Where.WORKER, account -> {
            if (account.formerUuid() == null) {
                return 0;
            }
            if (window != null) {
                window.forget(account.formerUuid());
            }
            return marks.mark(account.formerUuid());
        });
        java.nio.file.Path levelDirectory = org.bukkit.Bukkit.getServer().getLevelDirectory();
        java.nio.file.Path minecraftList = getDataFolder().toPath().resolve(settings.minecraftList());
        localDataEraser.register("Minecraft player files listed", net.knightsandkings.knk.core.privacy.LocalDataEraser.Where.WORKER, account -> {
            if (account.formerUuid() == null) {
                return 0;
            }
            var files = net.knightsandkings.knk.core.privacy.MinecraftPlayerFiles.existing(levelDirectory, account.formerUuid());
            int listed = net.knightsandkings.knk.core.privacy.MinecraftPlayerFiles.appendToList(minecraftList,
                account.erasureId(), java.time.Instant.now(), files);
            if (listed > 0) {
                getLogger().info("[KnK Privacy] Erasure #" + account.erasureId() + ": " + listed + " Minecraft player file(s)"
                    + " kept, listed in " + minecraftList.getFileName() + " (deleting them is the owner's decision)");
            }
            return listed;
        });
        var service = new net.knightsandkings.knk.core.privacy.AccountErasureService(localDataEraser,
            apiClient.getPrivacyErasuresApi(),
            new net.knightsandkings.knk.core.privacy.ErasureCursorStore(getDataFolder().toPath().resolve(settings.feedFile()), getLogger()),
            new net.knightsandkings.knk.paper.privacy.BukkitErasureKicker(main, org.bukkit.Bukkit::getPlayer, settings.kickMessage(),
                localDataEraser),
            main, null, settings.settle(), null, getLogger());
        // A returning player has a fresh account under the same UUID: never kick or wipe that one.
        var knownUsers = cacheManager == null ? null : cacheManager.getUserCache();
        var offlineStore = offlineSecurity;
        service.setKnownUserIds(uuid -> {
            Integer cached = knownUsers == null ? null
                : knownUsers.getStale(uuid).map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null);
            if (cached != null) {
                return cached;
            }
            return offlineStore == null ? null
                : offlineStore.identity(uuid).map(net.knightsandkings.knk.core.offline.OfflineSecurityStore.Identity::userId).orElse(null);
        });
        this.accountErasureService = service;
        var sync = new net.knightsandkings.knk.paper.realtime.ErasureRealtimeSync(service, getLogger());
        sync.register(realtimeService.dispatcher());
        hooks.register("account erasures", sync::resync);
    }

    /**
     * WT2 (PandiO/knk-workspace#181, DESIGN §8.3–§8.4): world tasks over the hub (offers with auto-claim or Accept/Decline,
     * cancel/withdraw, headless scans started by a push), before the client starts; the headless poll drops to its 60 s
     * safety net while connected; and a resync step that hands back what this server held before a restart (the API
     * offers waiting tasks again when the roster arrives).
     */
    private void registerWorldTaskSync(net.knightsandkings.knk.core.realtime.ResyncHooks hooks) {
        if (worldTaskHandlerRegistry == null || worldTaskLeases == null || worldTasksApi == null) {
            getLogger().warning("Realtime: world-task events not handled (world tasks not ready)");
            return;
        }
        java.util.concurrent.Executor main = runnable -> {
            if (!isEnabled()) {
                return;
            }
            if (org.bukkit.Bukkit.isPrimaryThread()) {
                runnable.run();
            } else {
                org.bukkit.Bukkit.getScheduler().runTask(this, runnable);
            }
        };
        var service = realtimeService;
        var sync = new net.knightsandkings.knk.paper.realtime.WorldTaskRealtimeSync(main, org.bukkit.Bukkit::getPlayer,
            worldTaskHandlerRegistry, worldTasksApi, worldTaskLeases, worldTaskLeases.serverId(), service::send,
            () -> {
                if (headlessWorldTaskPoller != null) {
                    headlessWorldTaskPoller.pollNow();
                }
            },
            (player, claimed) -> net.knightsandkings.knk.paper.commands.KnkTaskClaimCommand.startClaimed(
                this, worldTasksApi, worldTaskHandlerRegistry, player, claimed),
            (delay, task) -> org.bukkit.Bukkit.getScheduler().runTaskLater(this, task, Math.max(1L, delay.toMillis() / 50L)),
            java.time.Clock.systemUTC(), getLogger());
        // PandiO/knk-workspace#239: knk.tasks like a command's node: Bukkit (ops, default: op) or the knk permission model
        // (group grants made in the web app), so non-op staff get offers too.
        sync.setAccessCheck(player -> {
            if (player.hasPermission(net.knightsandkings.knk.paper.realtime.WorldTaskRealtimeSync.TASKS_PERMISSION)
                || knkPermissible == null) {
                return net.knightsandkings.knk.paper.realtime.WorldTaskRealtimeSync.AccessCheck.BUKKIT_ONLY.check(player);
            }
            return knkPermissible.checkAsync(player, net.knightsandkings.knk.paper.realtime.WorldTaskRealtimeSync.TASKS_PERMISSION);
        });
        sync.register(service.dispatcher());
        if (headlessWorldTaskPoller != null) {
            headlessWorldTaskPoller.setHubConnected(service::isConnected);
        }
        hooks.register("world tasks", () -> worldTaskLeases.releaseOrphans().exceptionally(error -> 0));
    }

    /**
     * Realtime S3 (PandiO/knk-workspace#182, DESIGN §6.2–§6.4): config and entity changes pushed from the web app call the
     * refresh paths that exist already (gates one structure at a time, after a running match; domain access; game, siege,
     * lootbox, teleport, navigation, road and telemetry settings; the entity caches by type); the worlds report goes over
     * the hub while connected; and a resync step re-runs the siege's startup-only work that failed at start (#31).
     */
    /**
     * Territory (PandiO/knk-workspace#689): {@code TerritoryChanged} → a debounced refresh of the chunk cache, and one more
     * after every hub (re)connect (an event missed while disconnected). Nothing is registered without production.enabled.
     */
    private void registerTerritorySync(net.knightsandkings.knk.core.realtime.ResyncHooks hooks) {
        var territory = territoryModule;
        if (territory == null) {
            return;
        }
        realtimeService.dispatcher().register(net.knightsandkings.knk.api.realtime.ConfigEvents.TERRITORY_CHANGED, 1,
            Runnable::run, envelope -> territory.onTerritoryChanged());
        hooks.register("territory cache", territory::onTerritoryChanged);
    }

    /** PandiO/knk-workspace#724: the NPC trespass guards look under the held domain answers before the switch. */
    private void npcGuardsLookBeforeRulesChange() {
        if (npcNavigation != null) {
            npcNavigation.lookBeforeRulesChange();
        }
    }

    private void registerConfigSync(net.knightsandkings.knk.core.realtime.ResyncHooks hooks) {
        var service = realtimeService;
        var coalescer = new net.knightsandkings.knk.core.realtime.Coalescer(
            (delay, task) -> {
                if (isEnabled()) {
                    getServer().getScheduler().runTaskLater(this, task, Math.max(1L, delay.toMillis() / 50L));
                }
            }, java.time.Duration.ofMillis(500));

        if (gateManager != null && gateLoaderAdapter != null && gateStructuresApi != null) {
            var siegeGateLocks = siegeGates;
            this.gateRealtimeSync = new net.knightsandkings.knk.paper.realtime.GateRealtimeSync(coalescer,
                id -> siegeGateLocks != null && siegeGateLocks.isLocked(id),
                this::reloadGateStructure,
                id -> gateManager.removeStructure(id),
                getLogger());
        }

        var cache = cacheManager;
        var rewarm = navigationDomainRewarm;
        var navigationDomains = rewarm == null ? null
            : new net.knightsandkings.knk.paper.navigation.NavigationDomainChanges(coalescer, rewarm);
        Runnable flagSync = domainAccessSync == null ? null : () -> domainAccessSync.syncNow().exceptionally(error -> null);
        var targets = new net.knightsandkings.knk.paper.realtime.ConfigRealtimeSync.Targets(
            navigationDomains == null ? flagSync : navigationDomains.withDomainAccess(flagSync),
            gameSettingsManager == null ? null : gameSettingsManager::refreshNow,
            siegeService == null ? null : siegeService::refreshFromApi,
            lootboxRuntime == null ? null : () -> lootboxRuntime.refresh().exceptionally(error -> null),
            cache == null ? null : () -> cache.runRefreshHooks("warp destinations", "spawn destination", "navigation destinations"),
            cache == null ? null : () -> cache.runRefreshHooks("navigation compass settings", "navigation destinations",
                "navigation routes"),
            roadNetworkCache == null ? null : world -> {
                if (world == null) {
                    roadNetworkCache.refreshAll();
                } else {
                    roadNetworkCache.refreshTiles(world);
                    roadNetworkCache.refreshMeta(world);
                }
            },
            telemetryFlushTask == null ? null
                : () -> getServer().getScheduler().runTaskAsynchronously(this, () -> telemetryFlushTask.pollConfig()));
        var router = entityChangeRouter(coalescer);
        if (navigationDomains != null) {
            navigationDomains.register(router); // after the map's clear: #533
        }
        new net.knightsandkings.knk.paper.realtime.ConfigRealtimeSync(coalescer, targets, router,
            gateRealtimeSync, getLogger()).register(service.dispatcher());

        if (gameSettingsManager != null) {
            gameSettingsManager.setHubWorldsReporter((serverId, worlds) -> service.isConnected()
                && service.send(net.knightsandkings.knk.api.realtime.ConfigEvents.REPORT_WORLDS,
                    net.knightsandkings.knk.api.realtime.ConfigEvents.worldsReport(serverId, worlds.stream()
                        .map(w -> net.knightsandkings.knk.api.realtime.ConfigEvents.world(w.worldName(), w.folderName(),
                            w.environment(), w.loaded(), w.playerCount(), w.primary()))
                        .toList())));
        }
        // #31: the same runner as the connectivity trigger, so a reconnect and an UP transition together run each step once.
        var startupRetry = siegeStartupRetry;
        hooks.register("siege startup work", () -> (startupRetry != null
            ? startupRetry.runNow("realtime reconnect")
            : siegeStartupWork.runPending()).thenAccept(pending -> {
                if (!pending.isEmpty()) {
                    getLogger().warning("Realtime: siege startup work still pending after the reconnect: " + pending);
                }
            }));
    }

    /** {@code EntityChanged} → the caches of that type (DESIGN §6.3). Cheap and thread-safe invalidations only. */
    private net.knightsandkings.knk.core.realtime.EntityChangeRouter entityChangeRouter(
            net.knightsandkings.knk.core.realtime.Coalescer coalescer) {
        var router = new net.knightsandkings.knk.core.realtime.EntityChangeRouter();
        if (userStateSync != null) {
            router.on("User", (id, key, op) -> {
                try {
                    if (key != null) userStateSync.userEntityChanged(java.util.UUID.fromString(key));
                } catch (IllegalArgumentException ignored) {
                    // not a UUID: nothing cached under it
                }
            });
        }
        byId(router, "Town", townsDataAccess == null ? null : townsDataAccess::invalidate,
            townsDataAccess == null ? null : townsDataAccess::invalidateAll);
        byId(router, "District", districtsDataAccess == null ? null : districtsDataAccess::invalidate,
            districtsDataAccess == null ? null : districtsDataAccess::invalidateAll);
        byId(router, "Structure", structuresDataAccess == null ? null : structuresDataAccess::invalidate,
            structuresDataAccess == null ? null : structuresDataAccess::invalidateAll);
        for (String domainType : List.of("Town", "District", "Structure")) {
            byId(router, domainType, domainCatalogDataAccess == null ? null : domainCatalogDataAccess::invalidate,
                domainCatalogDataAccess == null ? null : domainCatalogDataAccess::invalidateAll);
        }
        if (regionDomainResolver != null) {
            for (String domainType : List.of("Town", "District", "Structure", "DomainSubRegion")) {
                router.on(domainType, (id, key, op) -> regionDomainResolver.clearRegionCache());
            }
        }
        // PandiO/knk-workspace#985 (A16, LD22): a Landmark change like the other domains' changes, plus the navigation
        // model and the landmark message settings
        net.knightsandkings.knk.paper.realtime.LandmarkRealtime.register(router, coalescer,
            domainCatalogDataAccess == null ? null : domainCatalogDataAccess::invalidate,
            domainCatalogDataAccess == null ? null : domainCatalogDataAccess::invalidateAll,
            regionDomainResolver == null ? null : regionDomainResolver::clearRegionCache,
            () -> {
                if (navigationModel != null) {
                    navigationModel.refreshNow();
                }
            },
            () -> {
                if (apiClient != null) {
                    landmarkMessageSettings.refresh(apiClient.getLandmarksApi());
                }
            });
        byId(router, "ItemBlueprint", itemBlueprintsDataAccess == null ? null : itemBlueprintsDataAccess::invalidate,
            itemBlueprintsDataAccess == null ? null : itemBlueprintsDataAccess::invalidateAll);
        byId(router, "EnchantmentDefinition", enchantmentDefinitionsDataAccess == null ? null : enchantmentDefinitionsDataAccess::invalidate,
            enchantmentDefinitionsDataAccess == null ? null : enchantmentDefinitionsDataAccess::invalidateAll);
        byId(router, "Kit", kitsDataAccess == null ? null : kitsDataAccess::invalidate,
            kitsDataAccess == null ? null : kitsDataAccess::invalidateAll);
        byId(router, "MinecraftMaterialRef", minecraftMaterialRefsDataAccess == null ? null : minecraftMaterialRefsDataAccess::invalidate,
            minecraftMaterialRefsDataAccess == null ? null : minecraftMaterialRefsDataAccess::invalidateAll);
        byId(router, "Grade", gradesDataAccess == null ? null : gradesDataAccess::invalidate,
            gradesDataAccess == null ? null : gradesDataAccess::invalidateAll);
        if (gradesDataAccess != null) {
            router.on("Grade", (id, key, op) -> coalescer.request("grade catalog",
                () -> getServer().getScheduler().runTaskAsynchronously(this, this::refreshGradeCatalog)));
        }
        byId(router, "Tag", tagsDataAccess == null ? null : tagsDataAccess::invalidate,
            tagsDataAccess == null ? null : tagsDataAccess::invalidateAll);
        if (menuTemplatesDataAccess != null) {
            router.on("MenuTemplate", (id, key, op) -> {
                if (key != null) menuTemplatesDataAccess.invalidate(key);
                else menuTemplatesDataAccess.invalidateAll();
            });
        }
        if (titleBracketsDataAccess != null) {
            router.on("TitleBracket", (id, key, op) -> titleBracketsDataAccess.invalidate());
        }
        if (siegeService != null) {
            router.on("TitleBracket", (id, key, op) -> coalescer.request("siege config", siegeService::refreshFromApi));
        }
        if (permissionGroupsDataAccess != null) {
            router.on("PermissionGroup", (id, key, op) -> permissionGroupsDataAccess.invalidate());
        }
        return router;
    }

    /** One id (or, without an id, everything of the type) out of a data-access cache. */
    private static void byId(net.knightsandkings.knk.core.realtime.EntityChangeRouter router, String type,
                             java.util.function.IntConsumer invalidate, Runnable invalidateAll) {
        if (invalidate == null || invalidateAll == null) {
            return;
        }
        router.on(type, (id, key, op) -> {
            if (id == null) invalidateAll.run();
            else invalidate.accept(id);
        });
    }

    /**
     * #182: {@code GateChanged} for one structure - the {@code /gate reload} path for that structure only: re-read it with
     * its doors and snapshots, replace the cached one, drop doors the API no longer has, then the world/DB sync check of
     * the reloaded doors (as a district reload does). A structure the API no longer has is removed.
     */
    private java.util.concurrent.CompletableFuture<Void> reloadGateStructure(int gateStructureId) {
        return gateStructuresApi.getByIdWithSnapshots(gateStructureId).thenAccept(dto -> {
            if (dto == null || dto.getId() == null) {
                gateManager.removeStructure(gateStructureId);
                return;
            }
            List<Integer> doorIds = gateLoaderAdapter.loadAndCacheStructure(dto);
            gateManager.retainDoorsOfStructure(gateStructureId, doorIds);
            if (gateStateSyncTask != null) {
                gateStateSyncTask.checkAndFixGates(doorIds);
            }
            getLogger().info("Realtime: reloaded gate structure " + gateStructureId + " (" + doorIds.size() + " door(s))");
        });
    }

    /** A startup step's body on the main thread (the steps chain on API callback threads). */
    private <T> java.util.function.Supplier<java.util.concurrent.CompletableFuture<T>> onMainThread(
            java.util.function.Supplier<java.util.concurrent.CompletableFuture<T>> body) {
        return () -> {
            if (org.bukkit.Bukkit.isPrimaryThread()) {
                return body.get();
            }
            var result = new java.util.concurrent.CompletableFuture<T>();
            getServer().getScheduler().runTask(this, () -> body.get().whenComplete((value, error) -> {
                if (error != null) result.completeExceptionally(error);
                else result.complete(value);
            }));
            return result;
        };
    }

    /** {@code /knk health}: the realtime channel's state (PandiO/knk-workspace#178). */
    public String realtimeStatusLine() {
        var service = realtimeService;
        return service != null ? service.statusLine() : "realtime: off";
    }

    /** Private messages waiting for knk-web-api's PM log (/knk health); -1 when that sink is off. */
    public int privateMessageLogQueueDepth() {
        var apiLog = apiPrivateMessageLog;
        return apiLog == null ? -1 : apiLog.queueDepth();
    }

    /**
     * Returns the cache manager for accessing cache statistics.
     *
     * @return CacheManager instance
     */
    public CacheManager getCacheManager() {
        return cacheManager;
    }

    /**
     * InventoryMenu Phase 2 (docs/specs/inventory-menu/IMPLEMENTATION_PLAN.md)
     * rendering-engine entry point.
     */
    public MenuService getMenuService() {
        return menuService;
    }
    
    /**
     * Returns the WorldTask handler registry for accessing registered handlers.
     *
     * @return WorldTaskHandlerRegistry instance
     */
    public WorldTaskHandlerRegistry getWorldTaskHandlerRegistry() {
        return worldTaskHandlerRegistry;
    }

    /**
     * PandiO/knk-workspace#180: the id this server claims world tasks under, sent with every claim, heartbeat, release
     * and completion. Read from {@code realtime.server-id} (the key the realtime channel, PandiO/knk-workspace#178, uses
     * for the same thing), default {@code "localhost"} (the value that used to be hard-coded); 1-64 of [A-Za-z0-9._-].
     */
    String worldTaskServerId() {
        return worldTaskServerId(getConfig().getString("realtime.server-id", "localhost"));
    }

    static String worldTaskServerId(String configured) {
        String id = configured == null ? "" : configured.trim();
        return id.matches("[A-Za-z0-9._-]{1,64}") ? id : "localhost";
    }
    
    // No extra helpers needed; API client constructs and owns HTTP internals.
    
    /**
     * In-plugin test scenarios (PandiO/knk-workspace#421): registers {@code /knk scenario} only when
     * {@code testing.scenarios.enabled} is on, never on a real server. Guide: knk-workspace
     * docs/guides/developer/plugin-scenarios.md.
     */
    private void registerScenarioCommand(KnkAdminCommand knkAdminCommand) {
        var settings = net.knightsandkings.knk.paper.scenario.ScenarioSettings.from(getConfig());
        if (!settings.enabled()) {
            return;
        }
        var services = new net.knightsandkings.knk.paper.scenario.ScenarioServices(
            this, () -> gateManager, () -> gateLoaderAdapter, () -> gateDisplayManager,
            () -> regionHttpServer != null ? regionHttpServer.getAddress() : null,
            () -> navigationService,
            () -> npcNavigation != null ? npcNavigation.moverFactory() : null,
            () -> npcNavigation != null ? npcNavigation.unavailableReason() : "the NPC module did not start",
            // Scripted players (PandiO/knk-workspace#540)
            () -> cacheManager != null ? cacheManager.getUserCache() : null,
            () -> permissionsDataAccess, () -> menuService, () -> menuTemplatesDataAccess, this::getApiConnectivity,
            () -> npcNavigation != null ? npcNavigation.rulesWorld() : null, () -> npcWalkSources);
        var scenarioCommand = new net.knightsandkings.knk.paper.scenario.ScenarioCommand(this,
            net.knightsandkings.knk.paper.scenario.PaperScenarios.registry(),
            new net.knightsandkings.knk.paper.scenario.PaperScenarioHost(settings, services));
        knkAdminCommand.registerSubcommand(net.knightsandkings.knk.paper.scenario.ScenarioCommand.metadata(),
            scenarioCommand, scenarioCommand::complete);
        getLogger().warning("Test scenarios are ON (" + net.knightsandkings.knk.paper.scenario.ScenarioSettings.ENABLED_PATH
            + "): /knk scenario is registered and builds test scenes at " + settings.originX() + ", "
            + settings.originY() + ", " + settings.originZ() + ". Never turn this on on a real server.");
    }

    /**
     * Off-road L7b (PandiO/knk-workspace#852): the player's group default route mode, cached per player and dropped with
     * the permission cache (a membership change, {@code UserPermissionsChanged}, a cache refresh) and the group list
     * ({@code PermissionGroupChanged}). Without the API nothing is wired and every command keeps today's default.
     */
    private void wireGroupRouteModeDefaults(net.knightsandkings.knk.paper.navigation.NavigateCommand navigateCommand) {
        if (usersQueryApi == null || permissionGroupsDataAccess == null || cacheManager == null) {
            return;
        }
        var userCache = cacheManager.getUserCache();
        var defaults = new net.knightsandkings.knk.paper.navigation.GroupRouteModeDefaults(
            uuid -> userCache.getStale(uuid).map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null),
            usersQueryApi::getGroupMemberships,
            permissionGroupsDataAccess::listAsync,
            net.knightsandkings.knk.paper.navigation.GroupRouteModeDefaults.DEFAULT_TTL,
            java.time.Clock.systemUTC(), getLogger());
        permissionGroupsDataAccess.addInvalidationListener(defaults::invalidateAll);
        if (permissionsDataAccess != null) {
            permissionsDataAccess.addInvalidationListener(new PermissionsDataAccess.InvalidationListener() {
                @Override
                public void userInvalidated(int userId) {
                    defaults.invalidateUser(userId);
                }

                @Override
                public void allInvalidated() {
                    defaults.invalidateAll();
                }
            });
        }
        navigateCommand.setGroupDefaults(player -> defaults.cachedDefault(player.getUniqueId()),
            player -> defaults.warm(player.getUniqueId()));
    }

    private void registerCommands() {
        PluginCommand knkCommand = getCommand("knk");
        if (knkCommand != null) {
            // PandiO/knk-workspace#180: the world-task server id (realtime.server-id, default "localhost").
            String serverId = worldTaskServerId();
            KnkAdminCommand knkAdminCommand = new KnkAdminCommand(
                this, 
                apiClient.getHealthApi(), 
                townsQueryApi, 
                locationsQueryApi, 
                enchantmentDefinitionsDataAccess,
                itemBlueprintsDataAccess,
                minecraftMaterialRefsDataAccess,
                districtsQueryApi, 
                streetsQueryApi, 
                cacheManager,
                worldTasksApi,
                worldTaskHandlerRegistry,
                gateManager,
                gateStructuresApi,
                gateDoorsApi,
                userManager,
                usersCommandApi,
                usersDataAccess,
                apiClient.getPermissionGroupsQueryApi(),
                staffTeleportCommand,
                modeService,
                districtGateLoader,
                gateDoorRegionCaptureHandler,
                serverId,
                menuService,
                apiClient.getClansQueryApi(),
                userAdminService,
                playerCurrencyService
            );
            // KNG-77/78/79: /gate and /gatedoor run /knk gate|gatedoor (same permissions and warm-up);
            // `here` radius and look-at reach from config.yml gates.here.* / gates.lookat.*.
            knkAdminCommand.setGateTargetingSettings(gateTargetingSettings());
            // PandiO/knk-workspace#175: /knk item more; instance items get new ItemInstances from the API.
            knkAdminCommand.setItemMoreCommand(new net.knightsandkings.knk.paper.commands.ItemMoreCommand(
                MenuService.mainThreadExecutor(this),
                uuid -> usersDataAccess == null ? java.util.concurrent.CompletableFuture.completedFuture(null)
                    : usersDataAccess.getByUuidAsync(uuid).thenApply(result ->
                        result != null && result.isSuccess() && result.value().isPresent() ? result.value().get().id() : null),
                apiClient.getItemInstancesApi()));
            // KNG-105: /gate tp goes to the structure's own spawn point (its Domain Location) when set.
            knkAdminCommand.setGateSpawnLookup(gateSpawnLookup(), MenuService.mainThreadExecutor(this));
            registerKnkShortcut("gate", knkAdminCommand);
            registerKnkShortcut("gatedoor", knkAdminCommand);
            // NPC navigation (PandiO/knk-workspace#358): runs without Citizens; /knk npc status says why it's off.
            try {
                npcNavigation = net.knightsandkings.knk.paper.npc.nav.NpcNavigationModule.start(this, knkAdminCommand,
                    metricsService == null ? null : metricsService::register,
                    // PandiO/knk-workspace#668: asked for on use; the region tracker is built after registerCommands
                    () -> regionTracker == null ? null : regionTracker.regionIds(), () -> navigationService);
                // link B1 (PandiO/knk-workspace#670): /knk npc nav snapshot reads the domain cache and the gates
                npcNavigation.setSnapshotSources(() -> regionDomainResolver, () -> gateManager);
                // link C1 (PandiO/knk-workspace#700): off-road legs with the walk navigator's search
                npcNavigation.setWalkSources(() -> npcWalkSources, () -> walkAccessFactory);
                // link G1 (PandiO/knk-workspace#814): road goal candidates within the players' snap distance
                npcNavigation.setRoadGoalReach(() -> config.navigation().routerParameters().maxSnapDistance());
            } catch (RuntimeException | LinkageError e) {
                getLogger().log(java.util.logging.Level.WARNING, "[NPC] navigation module failed to start", e);
            }
            // off-road phase 5.1 (#708): /knk landmark, acting only with navigation.landmarks on
            var landmarkCommand = new net.knightsandkings.knk.paper.commands.LandmarkAdminCommand(
                landmarksConfig().enabled(), apiClient.getLandmarksApi(),
                () -> navigationModel == null ? null : navigationModel.holder().current(),
                () -> {
                    if (navigationModel != null) {
                        navigationModel.refreshNow();
                    }
                },
                task -> getServer().getScheduler().runTask(this, task));
            knkAdminCommand.registerSubcommand(
                net.knightsandkings.knk.paper.commands.LandmarkAdminCommand.metadata(),
                landmarkCommand::execute,
                landmarkCommand::complete);
            // Territory (PandiO/knk-workspace#689): /knk territory here|status|rebuild; answers "off" without production.enabled
            var territoryCommand = new net.knightsandkings.knk.paper.commands.TerritoryAdminCommand(
                () -> territoryModule == null ? null : territoryModule.service(), this);
            knkAdminCommand.registerSubcommand(
                net.knightsandkings.knk.paper.commands.TerritoryAdminCommand.metadata(),
                territoryCommand::execute,
                territoryCommand::complete);
            // Yield-area surveys (PandiO/knk-workspace#679): /knk production survey|area show; answers "off" without production.enabled
            var productionCommand = new net.knightsandkings.knk.paper.commands.ProductionAdminCommand(
                () -> surveyModule, areaOutlineRenderer, this)
                .withHarvest(() -> harvestModule); // player harvesting (#134): /knk production harvest status|refresh
            knkAdminCommand.registerSubcommand(
                net.knightsandkings.knk.paper.commands.ProductionAdminCommand.metadata(),
                productionCommand::execute,
                productionCommand::complete);
            // Transport lanes (PandiO/knk-workspace#681): /knk logistics lanes measure|status; answers "off" without production.enabled
            var logisticsCommand = new net.knightsandkings.knk.paper.commands.LogisticsAdminCommand(() -> laneModule, this);
            knkAdminCommand.registerSubcommand(
                net.knightsandkings.knk.paper.commands.LogisticsAdminCommand.metadata(),
                logisticsCommand::execute,
                logisticsCommand::complete);
            // Shop menus (PandiO/knk-workspace#687): /knk shop <id> opens a shop's menu for testing until shopkeepers (P11)
            // Display stalls (PandiO/knk-workspace#250): /knk shop display add|remove|pin|list|reload
            var shopCommand = new net.knightsandkings.knk.paper.commands.ShopAdminCommand(() -> shopService, () -> shopDisplayModule);
            knkAdminCommand.registerSubcommand(
                net.knightsandkings.knk.paper.commands.ShopAdminCommand.metadata(),
                shopCommand::execute,
                shopCommand::complete);
            // Storage terminals (PandiO/knk-workspace#74): /knk storage bind|unbind|info|reload; answers "off" without production.enabled
            var storageCommand = new net.knightsandkings.knk.paper.commands.StorageAdminCommand(() -> storageTerminalModule, this);
            knkAdminCommand.registerSubcommand(
                net.knightsandkings.knk.paper.commands.StorageAdminCommand.metadata(),
                storageCommand::execute,
                storageCommand::complete);
            if (managedRegions != null) {
                var regionsCommand = new net.knightsandkings.knk.paper.commands.RegionsAdminCommand(managedRegions, domainAccessSync, this,
                    tempRegionRetentionTask);
                knkAdminCommand.registerSubcommand(
                    net.knightsandkings.knk.paper.commands.RegionsAdminCommand.metadata(),
                    regionsCommand::execute,
                    regionsCommand::complete);
            }
            if (lootboxAdminCommand != null) {
                var lootboxAdmin = lootboxAdminCommand;
                knkAdminCommand.registerSubcommand(
                    new net.knightsandkings.knk.paper.commands.CommandMetadata(
                        "lootbox",
                        "Spawn, list, give and despawn lootboxes; issue lootbox token items; manage lootbox spawn areas",
                        net.knightsandkings.knk.paper.commands.LootboxAdminCommand.usage(),
                        null, // each action checks its own knk.lootbox.admin.<action> node
                        List.of("/knk lootbox spawn weapons 5", "/knk lootbox list", "/knk lootbox give Steve armor",
                            "/knk lootbox token Steve weapons 5 2",
                            "/knk lootbox area create spawn", "/knk lootbox area delete spawn")),
                    lootboxAdmin::execute,
                    lootboxAdmin::tabComplete);
                knkAdminCommand.setSubcommandVisibility("lootbox", lootboxAdmin::visibleTo,
                    net.knightsandkings.knk.paper.commands.LootboxAdminCommand.nodes()); // KNG-107
            }
            if (userAdminService != null) {
                // Domain discovery (KNG-20): /knk discovery list|reset|status, node knk.admin.discovery.
                var discoveryCommand = new net.knightsandkings.knk.paper.commands.DiscoveryAdminCommand(
                    apiClient.getDiscoveriesApi(), userAdminService, MenuService.mainThreadExecutor(this),
                    player -> cacheManager.getUserCache().getStale(player.getUniqueId())
                        .map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null),
                    (player, node) -> knkPermissible != null && knkPermissible.hasPermission(player, node),
                    () -> discoveryTracker, () -> discoverySpool,
                    uuid -> {
                        org.bukkit.entity.Player target = org.bukkit.Bukkit.getPlayer(uuid);
                        if (target != null) {
                            afterDiscoveryReset(target);
                        } else if (discoveriesMenuFeature != null) {
                            discoveriesMenuFeature.invalidate(uuid);
                        }
                    }
                );
                knkAdminCommand.registerSubcommand(
                    net.knightsandkings.knk.paper.commands.DiscoveryAdminCommand.metadata(),
                    discoveryCommand,
                    (sender, args) -> {
                        if (args.length == 1) {
                            String prefix = args[0].toLowerCase(java.util.Locale.ROOT);
                            return java.util.List.of("list", "reset", "status").stream()
                                .filter(value -> value.startsWith(prefix)).toList();
                        }
                        if (args.length == 2 && ("list".equalsIgnoreCase(args[0]) || "reset".equalsIgnoreCase(args[0]))) {
                            return visiblePlayers.complete(sender, args[1]);
                        }
                        return java.util.List.of();
                    }
                );
                knkAdminCommand.setSubcommandVisibleToAny("discovery",
                    java.util.List.of(net.knightsandkings.knk.paper.commands.DiscoveryAdminCommand.NODE)); // KNG-107
            }
            // Road navigation (KNG-27): /knk road …, node knk.admin.road. registerCommands() runs before
            // initializeRoads(), so every service is read lazily; a null one means navigation is disabled.
            var roadAdmin = new net.knightsandkings.knk.paper.roads.RoadAdminCommand(
                apiClient.getRoadNetworkQueryApi(), apiClient.getRoadNetworkCommandApi(), streetsQueryApi,
                MenuService.mainThreadExecutor(this),
                (player, node) -> knkPermissible != null && knkPermissible.hasPermission(player, node),
                () -> roadNetworkCache, () -> roadDirtyTracker, () -> roadOverlayRenderer,
                () -> roadSurveyService, () -> roadBuildQueue);
            roadAdmin.setNavigation(() -> navigationService, () -> navigationDestinations);
            roadAdmin.setProposals(() -> roadProposals);
            roadAdmin.setLiveTags(() -> liveEdgeTags);
            // PandiO/knk-workspace#1063: a player's /knk road status also goes to the console (latest.log) for export
            roadAdmin.setConsoleLog(getLogger());
            // Off-road navigation phase 7 step 1 (PandiO/knk-workspace#712): /knk road plazaline previews plaza lines
            // for staff, with navigation.plaza-lines off; the trail does not use them yet
            roadAdmin.setPlazaLines(new net.knightsandkings.knk.paper.navigation.PlazaLinePreview(this,
                () -> roadNetworkCache, () -> navigationService,
                () -> new net.knightsandkings.knk.paper.npc.nav.BukkitNavWorld(
                    regionTracker == null ? null : regionTracker.regionIds()),
                this::plazaLineOptions));
            knkAdminCommand.registerSubcommand(
                net.knightsandkings.knk.paper.roads.RoadAdminCommand.metadata(), roadAdmin, roadAdmin::complete);
            knkAdminCommand.setSubcommandVisibleToAny("road",
                java.util.List.of(net.knightsandkings.knk.paper.roads.RoadAdminCommand.NODE)); // KNG-107
            // PandiO/knk-workspace#421: /knk scenario exists only on a test server (testing.scenarios.enabled, default
            // off); a real server registers nothing and behaves as before.
            registerScenarioCommand(knkAdminCommand);
            // Road navigation Phase 4: /navigate (/nav), DESIGN §6.1. The services are read lazily - they
            // exist only when navigation.enabled and the road cache started (initializeNavigation).
            var navigateCommand = new net.knightsandkings.knk.paper.navigation.NavigateCommand(
                () -> navigationService, () -> navigationDestinations,
                (player, node) -> knkPermissible != null && knkPermissible.hasPermission(player, node),
                MenuService.mainThreadExecutor(this));
            // KNG-234: in a minigame match only the match's destinations are accepted and offered
            navigateCommand.setMatchScope(() -> navigationCompass);
            // Destination engine phase 3 (#69): null unless navigation.destination-engine is on
            navigateCommand.setEngine(() -> navigationEngine);
            // Off-road phase 4 (#707): the route mode words' nodes knk.navigate.mode.<word> through KnkPermissible
            navigateCommand.setModePermissions(commandPermissions());
            // Off-road L7b (PandiO/knk-workspace#852): a group's DefaultRouteMode for a command without a mode word
            wireGroupRouteModeDefaults(navigateCommand);
            registerTabCommand("navigate", navigateCommand);
            // Location retention (KNG-80): /knk location here|tp|orphans replaces the built-in /knk location here;
            // each action checks its own knk.admin.location* node. tp goes through the KNG-17 teleport engine.
            if (apiClient != null) {
                var permissionGate = commandPermissions();
                var locationAdmin = new net.knightsandkings.knk.paper.locations.LocationAdminCommand(
                    apiClient.getLocationRetentionApi(),
                    permissionGate::whenAllowed,
                    permissionGate::has,
                    () -> teleportService,
                    org.bukkit.Bukkit::getWorld,
                    player -> modeService != null && modeService.isVanished(player),
                    MenuService.mainThreadExecutor(this),
                    player -> new net.knightsandkings.knk.paper.commands.LocationDebugCommand(this).onCommand(player, null, "knk", new String[0]));
                // KNG-118 (L3): a Location stored without a world is in the main (level-name) world
                locationAdmin.setMainWorld(() -> org.bukkit.Bukkit.getWorlds().isEmpty() ? null : org.bukkit.Bukkit.getWorlds().get(0));
                knkAdminCommand.registerSubcommand(
                    net.knightsandkings.knk.paper.locations.LocationAdminCommand.metadata(), locationAdmin, locationAdmin::complete);
                // No top-level node (each action checks its own), so only list it to holders of one of them.
                knkAdminCommand.setSubcommandVisibility("location", locationAdmin::visibleTo,
                    net.knightsandkings.knk.paper.locations.LocationAdminCommand.NODES);
            }
            // KNG-80: the weekly orphan check's digest, for online staff with knk.admin.location.orphans.notify
            // (or the next one to join when none is online).
            if (playerNotificationPoller != null && knkPermissible != null) {
                var orphanNotifier = new net.knightsandkings.knk.paper.locations.LocationOrphanNotifier(
                    knkPermissible::checkAsync, org.bukkit.Bukkit::getOnlinePlayers, MenuService.mainThreadExecutor(this));
                playerNotificationPoller.setServerNotificationHandler(
                    net.knightsandkings.knk.core.domain.users.PlayerNotification.TYPE_LOCATION_ORPHAN_DIGEST, orphanNotifier::handle);
                getServer().getPluginManager().registerEvents(orphanNotifier, this);
            }
            knkAdminCommand.setCommandPermissions(commandPermissions());
            knkAdminCommand.setOtherCommands(this::otherCommandsForHelp); // KNG-107
            knkCommand.setExecutor(knkAdminCommand);
            knkCommand.setTabCompleter(knkAdminCommand);
            getLogger().info("Registered /knk admin command");
        } else {
            getLogger().warning("Failed to register /knk command - not defined in plugin.yml?");
        }

        PluginCommand accountCommand = getCommand("account");
        if (accountCommand != null) {
            AccountCommandRegistry executor = new AccountCommandRegistry(
                this,
                userManager,
                chatCaptureManager,
                userAccountApi,
                config,
                cooldownManager
            );
            accountCommand.setExecutor(executor);
            accountCommand.setTabCompleter(executor);
            getLogger().info("Registered /account command with cooldown management");
        } else {
            getLogger().warning("Failed to register /account command - not defined in plugin.yml?");
        }

        registerModeCommand("ownermode", ActiveMode.OWNER);
        registerModeCommand("staffmode", ActiveMode.STAFF);

        // KNG-24: gated on their in-house node in the executor, not by plugin.yml's permission:
        // (Bukkit never sees in-house grants, so non-op staff got "Unknown or incomplete command").
        var commandPermissions = commandPermissions();
        var gatedCommandVisibility = new net.knightsandkings.knk.paper.listeners.GatedCommandVisibilityListener(
            commandPermissions, MenuService.mainThreadExecutor(this));
        registerGatedCommand("freeze", "knk.freeze", new net.knightsandkings.knk.paper.commands.FreezeCommand(userAdminService, true, visiblePlayers),
            commandPermissions, gatedCommandVisibility);
        registerGatedCommand("unfreeze", "knk.unfreeze", new net.knightsandkings.knk.paper.commands.FreezeCommand(userAdminService, false, visiblePlayers),
            commandPermissions, gatedCommandVisibility);
        var staffChatCommand = new net.knightsandkings.knk.paper.commands.StaffChatCommand(commandPermissions::hasAsync,
            MenuService.mainThreadExecutor(this), org.bukkit.Bukkit::getOnlinePlayers);
        if (chatTokenService != null) {
            staffChatCommand.setTokenExpander(chatTokenService);
            registerTabCommand(net.knightsandkings.knk.paper.chat.tokens.ChatTokenService.COMMAND,
                new net.knightsandkings.knk.paper.chat.tokens.ChatTokenCommand(chatTokenService));
        }
        registerGatedCommand("staffchat", net.knightsandkings.knk.paper.commands.StaffChatCommand.NODE,
            staffChatCommand, commandPermissions, gatedCommandVisibility);
        // KNG-107: every command whose forms all need a node is left out of "/" for players holding none.
        for (String gatedName : net.knightsandkings.knk.paper.commands.support.CommandNodes.commands()) {
            PluginCommand gatedCommand = getCommand(gatedName);
            if (gatedCommand != null) {
                gatedCommandVisibility.gate(gatedCommand, net.knightsandkings.knk.paper.commands.support.CommandNodes.anyOf(gatedName));
            }
        }
        // KNG-107: "/" shows only what the player can run - no namespaced forms, no other plugins' commands they can't use.
        gatedCommandVisibility.setHideNamespaced(getConfig().getBoolean("command-visibility.hide-namespaced", true));
        if (getConfig().getBoolean("command-visibility.hide-other-plugins-without-permission", true)) {
            gatedCommandVisibility.setOtherCommandsHidden(new net.knightsandkings.knk.paper.commands.support.OtherPluginCommandVisibility(
                label -> org.bukkit.Bukkit.getCommandMap().getCommand(label), this,
                java.util.Set.copyOf(getConfig().getStringList("command-visibility.always-show"))));
        }
        getServer().getPluginManager().registerEvents(gatedCommandVisibility, this);
        registerTabCommand("msg", new net.knightsandkings.knk.paper.commands.MessageCommand(messagingService, visiblePlayers));
        registerTabCommand("reply", new net.knightsandkings.knk.paper.commands.ReplyCommand(messagingService));
        registerTabCommand("socialspy", new net.knightsandkings.knk.paper.commands.SocialSpyCommand(
            new net.knightsandkings.knk.paper.commands.support.PlayerCommandSupport(
                knkPermissible, MenuService.mainThreadExecutor(this),
                org.bukkit.Bukkit::getPlayerExact, org.bukkit.Bukkit::getOnlinePlayers),
            spyService, getLogger()));
        registerIgnoreCommands();

        registerTabCommand("kit", new net.knightsandkings.knk.paper.commands.KitCommand(
            this,
            kitsDataAccess,
            kitGrantFlow,
            visiblePlayers
        ));

        if (lootboxCommand != null) {
            registerTabCommand("lootbox", lootboxCommand);
        }

        // Content port CP1: /menu opens the InventoryMenu hub (docs/specs/inventory-menu/CONTENT_PORT_PLAN.md §3).
        registerSimpleCommand("menu", new net.knightsandkings.knk.paper.commands.MenuCommand(() -> menuService));
        // Domain discovery (KNG-20): /discoveries (/disc) opens discoveries.main.
        registerSimpleCommand("discoveries", new net.knightsandkings.knk.paper.commands.DiscoveriesCommand(() -> menuService));

        // Currency ledger Phase 3 (docs/specs/currency-payments/DESIGN.md §3.6).
        if (playerCurrencyService != null) {
            registerTabCommand("pay", new net.knightsandkings.knk.paper.commands.PayCommand(playerCurrencyService));
            registerTabCommand("balance", new net.knightsandkings.knk.paper.commands.BalanceCommand(playerCurrencyService));
            registerTabCommand("baltop", new net.knightsandkings.knk.paper.commands.BaltopCommand(playerCurrencyService));
            registerTabCommand("transactions", new net.knightsandkings.knk.paper.commands.TransactionsCommand(playerCurrencyService));
        } else {
            getLogger().warning("/pay, /balance, /baltop and /transactions not registered - currency service failed to initialize");
        }

        registerPlayerCommands();

        if (staffTeleportCommand != null) {
            registerTabCommand("tp", staffTeleportCommand);
            registerTabCommand("tphere", staffTeleportCommand.withForm(
                net.knightsandkings.knk.paper.commands.StaffTeleportCommand.Form.TPHERE));
        } else {
            getLogger().warning("/tp and /tphere not registered - the teleport engine failed to initialize");
        }
        if (teleportRequestCommand != null) {
            registerTabCommand("tpa", teleportRequestCommand);
            registerTabCommand("tpahere", teleportRequestCommand.withForm(
                net.knightsandkings.knk.paper.commands.TeleportRequestCommand.Form.TPAHERE));
            registerTabCommand("tpaccept", teleportRequestCommand.withForm(
                net.knightsandkings.knk.paper.commands.TeleportRequestCommand.Form.ACCEPT));
            registerTabCommand("tpdeny", teleportRequestCommand.withForm(
                net.knightsandkings.knk.paper.commands.TeleportRequestCommand.Form.DENY));
            registerTabCommand("tpcancel", teleportRequestCommand.withForm(
                net.knightsandkings.knk.paper.commands.TeleportRequestCommand.Form.CANCEL));
        } else {
            getLogger().warning("/tpa, /tpahere, /tpaccept, /tpdeny, /tpcancel not registered - the teleport engine failed to initialize");
        }
        if (spawnCommand != null) {
            registerTabCommand("spawn", spawnCommand);
        } else {
            getLogger().warning("/spawn not registered - the teleport engine or the spawn lookup failed to initialize");
        }
        if (warpCommand != null) {
            registerTabCommand("warp", warpCommand);
            registerTabCommand("warps", warpCommand.withForm(net.knightsandkings.knk.paper.commands.WarpCommand.Form.LIST));
        } else {
            getLogger().warning("/warp and /warps not registered - the teleport engine or the API client failed to initialize");
        }
        if (backCommand != null) {
            registerTabCommand("back", backCommand);
        } else {
            getLogger().warning("/back not registered - the teleport engine failed to initialize");
        }
    }

    /**
     * Teleport engine (docs/specs/teleport/DESIGN.md §3.4), the staff teleport commands (Phase 1) and
     * player teleport requests (Phase 3). Siege guards plug in later through {@link #registerTeleportRestriction}.
     */
    private void initializeTeleports() {
        if (knkPermissible == null || userAdminService == null || modeService == null || adminFreezeManager == null) {
            getLogger().warning("Teleport engine not started - permissions/user services failed to initialize");
            return;
        }
        java.util.concurrent.Executor mainThread = MenuService.mainThreadExecutor(this);
        this.teleportService = new net.knightsandkings.knk.paper.teleport.TeleportService(
            mainThread, knkPermissible::hasPermissionAsync, config.teleport(), System::currentTimeMillis,
            net.knightsandkings.knk.paper.teleport.BukkitBlockProbe::new
        );
        teleportService.registerRestriction(
            new net.knightsandkings.knk.paper.teleport.FreezeTeleportRestriction(adminFreezeManager::isFrozen));
        if (usersCommandApi != null && usersDataAccess != null) {
            // Phase 2: every staff teleport also lands in the web API's audit log (DESIGN.md §3.10).
            teleportService.setAuditor(new net.knightsandkings.knk.paper.teleport.TeleportAuditor(usersCommandApi,
                uuid -> usersDataAccess.getByUuidAsync(uuid).thenApply(result ->
                    result != null && result.isSuccess() && result.value().isPresent() ? result.value().get().id() : null)));
        } else {
            getLogger().warning("Staff teleports won't be audited - the users API isn't available");
        }
        var targets = new net.knightsandkings.knk.paper.teleport.VisibleTargetResolver(
            org.bukkit.Bukkit::getPlayerExact, org.bukkit.Bukkit::getOnlinePlayers, modeService::isVanished);
        // Phase 3: /tpa, /tpahere and their answers (DESIGN.md §3.5).
        this.teleportRequestService = new net.knightsandkings.knk.paper.teleport.TeleportRequestService(
            teleportService, mainThread, knkPermissible::hasPermissionAsync, targets, org.bukkit.Bukkit::getPlayer);
        // Phase 5: warp gem prices and /tpa coin fees are charged by the web API (DESIGN.md §3.5/§3.7).
        net.knightsandkings.knk.paper.teleport.TeleportCharges charges = createTeleportCharges();
        teleportRequestService.setCharges(charges);
        wireTeleportGroupSettings(charges);
        // Private messages' ignore list (KNG-18): a player you /ignore can't /tpa or /tpahere you.
        if (ignoreService != null) {
            teleportRequestService.setIgnoreCheck(ignoreService::ignores);
        }
        if (config.teleport().request().isPaid() && charges == null) {
            getLogger().warning("teleport.request.price-coins is " + config.teleport().request().priceCoins()
                + " but the API client isn't available to charge it, so /tpa and /tpahere will be refused.");
        }
        // Phase 7 + KNG-42: /back to the last death or teleport origin the player's nodes allow; siege
        // deaths are excluded through registerBackDeathExclusion. Registers itself with the engine.
        this.backService = new net.knightsandkings.knk.paper.teleport.BackService(
            teleportService, mainThread, knkPermissible::hasPermissionAsync, org.bukkit.Bukkit::getWorld);
        backService.setCharges(charges);
        if (config.teleport().back().isPaid() && charges == null) {
            getLogger().warning("teleport.back.price-coins is " + config.teleport().back().priceCoins()
                + " but the API client isn't available to charge it, so /back will be refused.");
        }
        getServer().getScheduler().runTaskTimer(this, () -> {
            teleportService.tick(adminFreezeManager::isFrozen);
            teleportRequestService.tick();
            backService.purgeExpired();
        }, 5L, 5L);

        var pluginManager = getServer().getPluginManager();
        var warmupListener = new net.knightsandkings.knk.paper.listeners.TeleportWarmupListener(
            teleportService, teleportRequestService);
        pluginManager.registerEvents(warmupListener, this);
        pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.CombatTagListener(teleportService), this);
        pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.BackDeathListener(backService), this);

        var support = new net.knightsandkings.knk.paper.commands.support.PlayerCommandSupport(
            knkPermissible, mainThread, org.bukkit.Bukkit::getPlayerExact, org.bukkit.Bukkit::getOnlinePlayers,
            () -> cacheManager.getUserCache().usernamesSnapshot()
        );
        // PandiO/knk-workspace#171: teleporting another player needs the same rank or lower (before: strictly lower,
        // as /freeze, /inventory and /knk user still do); console and knk.admin.user.manage.all pass.
        net.knightsandkings.knk.paper.commands.support.TargetRankCheck rankCheck = (sender, targetName, onAllowed) ->
            userAdminService.resolveTarget(sender, targetName, summary ->
                userAdminService.withRankCheck(sender, summary, true, api -> onAllowed.accept(summary), () -> { }));
        // #171: knk.teleport.exempt.<type> and staff/owner mode exempt a player from others' teleports; the all forms.
        var teleportExemptions = new net.knightsandkings.knk.paper.teleport.TeleportExemptions(support,
            player -> modeService.getActiveMode(player) != net.knightsandkings.knk.core.domain.users.ActiveMode.NONE,
            userAdminService::mayTeleport, userAdminService::overridesTeleportExemption);
        this.teleportRequestCommand = new net.knightsandkings.knk.paper.commands.TeleportRequestCommand(
            net.knightsandkings.knk.paper.commands.TeleportRequestCommand.Form.TPA, support, targets, teleportRequestService);
        this.staffTeleportCommand = new net.knightsandkings.knk.paper.commands.StaffTeleportCommand(
            net.knightsandkings.knk.paper.commands.StaffTeleportCommand.Form.TP, support, rankCheck, targets, teleportService,
            modeService::isVanished, org.bukkit.Bukkit::getWorld,
            () -> org.bukkit.Bukkit.getWorlds().stream().map(org.bukkit.World::getName).toList()
        );
        staffTeleportCommand.setExemptions(teleportExemptions);
        // Phase 4: /spawn (DESIGN.md §3.6).
        this.spawnCommand = createSpawnCommand(support, rankCheck, targets);
        if (spawnCommand != null) {
            spawnCommand.setCharges(charges);
            spawnCommand.setExemptions(teleportExemptions);
        }
        // KNG-188: /hub to the hub spawn of the Game Settings, a HUB teleport (the hub starts after the teleports).
        this.hubTeleportCommand = new net.knightsandkings.knk.paper.commands.HubTeleportCommand(support, rankCheck,
            targets, teleportService,
            () -> hubService != null ? hubService.admissionSpawn() : java.util.Optional.empty(),
            () -> hubService == null || !hubService.configured()
                ? java.util.Optional.of("no hub is selected on the Game Settings page") : hubService.unusable(),
            modeService::isVanished);
        hubTeleportCommand.setCharges(charges);
        hubTeleportCommand.setExemptions(teleportExemptions);
        hubTeleportCommand.setSettleInWorld(this::settleInWorld);
        // Phase 5: /warp, /warps (DESIGN.md §3.7).
        this.warpCommand = createWarpCommand(support, rankCheck, targets, charges);
        if (warpCommand != null) {
            // Each player's cached destination list and user id go when they leave.
            warmupListener.addQuitHook(warpCommand::forget);
        }
        // Phase 7 + KNG-42: /back, /back <player> [-s].
        this.backCommand = new net.knightsandkings.knk.paper.commands.BackCommand(support, backService, rankCheck,
            targets, modeService::isVanished);
        // Phase 6: the teleport menu (teleport.destinations) runs the same /warp, /spawn and request paths,
        // and a bare /warp opens it (the chat list while the menu isn't available).
        this.teleportMenuParts = new net.knightsandkings.knk.paper.menu.content.TeleportMenuFeature.Teleports(
            teleportService, teleportDestinationsDataAccess, usersDataAccess != null ? teleportUserIdLookup() : null,
            knkPermissible::hasPermissionAsync, warpCommand, spawnCommand, teleportRequestService);
        if (warpCommand != null) {
            warpCommand.setMenuOpener(player -> {
                MenuService menus = menuService;
                String key = net.knightsandkings.knk.paper.menu.content.TeleportMenuFeature.MENU_KEY;
                if (menus == null || !menus.isMenuAvailable(key)) {
                    return false;
                }
                menus.openMenu(player, key);
                return true;
            });
        }
        getLogger().info("Teleport engine initialized (warmup " + config.teleport().warmupSeconds() + "s / "
            + config.teleport().warmupShortSeconds() + "s, cooldown " + config.teleport().cooldownSeconds() + "s)");
    }

    /**
     * Global Game Settings (docs/specs/game-settings/DESIGN.md, KNG-52): announcements, join spawn and
     * game mode, respawn policy, per-world time/weather/spawn, loaded-world reports. Reads
     * {@code GET /api/GameSettings} every {@code game-settings.refresh-interval-seconds}; resolves its
     * references through the /spawn resolver; {@code /knk cache refresh} re-reads everything.
     */
    private void initializeGameSettings() {
        if (apiClient == null) {
            getLogger().warning("Game settings not applied - the API client failed to initialize");
            return;
        }
        var settingsConfig = net.knightsandkings.knk.paper.settings.GameSettingsConfig.from(getConfig());
        this.gameSettingsManager = new net.knightsandkings.knk.paper.settings.GameSettingsManager(
            this,
            apiClient.getGameSettingsQueryApi(),
            apiClient.getGameSettingsCommandApi(),
            () -> spawnDestinationResolver,
            townsQueryApi,
            settingsConfig,
            // Hub DESIGN §16.4 decision 7: the snapshot lives in the KNG-58 offline store (null when it is disabled)
            new net.knightsandkings.knk.paper.settings.GameSettingsStore(getDataFolder().toPath(), settingsConfig.backupHistoryLimit(),
                offlineSecurity));
        gameSettingsManager.setFallbackPolling(fallbackPolling); // S3 (#182): GameSettingsChanged is pushed
        if (menuItemSettings != null) {
            gameSettingsManager.setMenuItemListener(menuItemSettings::accept); // siege shop L6 (#871): the menu item card
        }
        gameSettingsManager.start();
        if (cacheManager != null) {
            cacheManager.registerRefreshHook("game settings", gameSettingsManager::refreshNow);
            // /spawn honours a group's spawn override (DESIGN §3.8); the groups come from the cached summary.
            if (spawnCommand != null) {
                spawnCommand.setPlayerSpawn(player -> gameSettingsManager.groupSpawnPoint(
                    cacheManager.getUserCache().getStale(player.getUniqueId())
                        .map(net.knightsandkings.knk.core.domain.users.UserSummary::permissionGroups)
                        .orElse(java.util.List.of())));
            }
        }
        getLogger().info("Game settings initialized (refresh every " + settingsConfig.refreshIntervalSeconds()
            + "s, world report check every " + settingsConfig.runtimeSyncIntervalSeconds() + "s)");
    }

    /**
     * {@code /spawn} (docs/specs/teleport/DESIGN.md §3.6): the spawn set on the web-app Game Settings
     * page ({@code GET /api/GameSettings}), resolved through the Location/Town/District/Structure
     * gateways and cached 5 min ({@code /knk cache refresh} drops it). Null when the API client or the
     * caches didn't start. The join teleport uses the same resolver (GameSettingsManager).
     */
    private net.knightsandkings.knk.paper.commands.SpawnCommand createSpawnCommand(
            net.knightsandkings.knk.paper.commands.support.PlayerCommandSupport support,
            net.knightsandkings.knk.paper.commands.support.TargetRankCheck rankCheck,
            net.knightsandkings.knk.paper.teleport.VisibleTargetResolver targets) {
        if (apiClient == null || cacheManager == null || dataAccessFactory == null || townsDataAccess == null
                || locationsQueryApi == null || districtsQueryApi == null || structuresQueryApi == null) {
            getLogger().warning("/spawn not available - the API client or caches failed to initialize");
            return null;
        }
        // R18 (road navigation): one instance of each domain data access, shared with /navigate.
        ensureDomainDataAccesses();
        this.spawnDestinationResolver = net.knightsandkings.knk.paper.teleport.SpawnDestinationResolver.create(
            apiClient.getGameSettingsQueryApi(),
            locationsDataAccess,
            townsDataAccess,
            districtsDataAccess,
            structuresDataAccess,
            org.bukkit.Bukkit::getWorld,
            () -> org.bukkit.Bukkit.getWorlds().isEmpty() ? null : org.bukkit.Bukkit.getWorlds().get(0)
        );
        cacheManager.registerRefreshHook("spawn destination", spawnDestinationResolver::invalidate);
        return new net.knightsandkings.knk.paper.commands.SpawnCommand(
            support, rankCheck, targets, teleportService, spawnDestinationResolver, modeService::isVanished);
    }

    /**
     * Charges for paid teleports (docs/specs/teleport/DESIGN.md §3.7.3): the web API's
     * api/teleport-destinations charge/refund routes with retry-safe idempotency keys. Null when the
     * API client or the user lookup isn't available.
     */
    private net.knightsandkings.knk.paper.teleport.TeleportCharges createTeleportCharges() {
        if (apiClient == null || usersDataAccess == null) {
            return null;
        }
        return new net.knightsandkings.knk.paper.teleport.TeleportCharges(
            new net.knightsandkings.knk.core.teleport.TeleportCharger(apiClient.getTeleportDestinationsCommandApi()),
            teleportUserIdLookup(), org.bukkit.Bukkit::getWorld, org.bukkit.Bukkit::getPlayer);
    }

    /**
     * Teleport fees and cooldowns per permission group (Linear KNG-41): each player's settings from
     * {@code GET /api/teleport-destinations/policy}, cached like the warp list and dropped by
     * {@code /knk cache refresh}. The engine takes the cooldowns from it; /tpa and /spawn charges ask
     * it whether they cost anything. Without the API client everyone keeps the config defaults.
     */
    private void wireTeleportGroupSettings(net.knightsandkings.knk.paper.teleport.TeleportCharges charges) {
        if (charges == null) {
            return;
        }
        var lookup = teleportUserIdLookup();
        var policies = new net.knightsandkings.knk.core.dataaccess.TeleportPolicyDataAccess(
            apiClient.getTeleportDestinationsQueryApi(), lookup::idOf,
            java.time.Duration.ofSeconds(config.teleport().destinationsCacheSeconds()));
        charges.setPolicies(policies);
        teleportService.setCooldownPolicy(new net.knightsandkings.knk.paper.teleport.TeleportService.CooldownPolicy() {
            @Override
            public java.util.OptionalInt cooldownSeconds(java.util.UUID player,
                                                         net.knightsandkings.knk.core.teleport.TeleportKind kind) {
                return policies.cachedOrDefault(player).of(kind).cooldown();
            }

            @Override
            public void prefetch(java.util.UUID player) {
                policies.refresh(player, net.knightsandkings.knk.core.dataaccess.TeleportPolicyDataAccess.PLAYER_READ_MAX_AGE);
            }
        });
        if (cacheManager != null) {
            cacheManager.registerRefreshHook("teleport group settings", policies::invalidateAll);
        }
    }

    /** A player's knk user id through the users cache; null when they have no account or the lookup failed. */
    private net.knightsandkings.knk.paper.teleport.TeleportAuditor.UserIdLookup teleportUserIdLookup() {
        return uuid -> usersDataAccess.getByUuidAsync(uuid).thenApply(result ->
            result != null && result.isSuccess() && result.value().isPresent() ? result.value().get().id() : null);
    }

    /**
     * {@code /warp} and {@code /warps} (docs/specs/teleport/DESIGN.md §3.7): each player's destination
     * list from {@code GET /api/teleport-destinations}, cached {@code teleport.destinations.cache-seconds}
     * and dropped by {@code /knk cache refresh} and after a charge. Null without the API client.
     */
    private net.knightsandkings.knk.paper.commands.WarpCommand createWarpCommand(
            net.knightsandkings.knk.paper.commands.support.PlayerCommandSupport support,
            net.knightsandkings.knk.paper.commands.support.TargetRankCheck rankCheck,
            net.knightsandkings.knk.paper.teleport.VisibleTargetResolver targets,
            net.knightsandkings.knk.paper.teleport.TeleportCharges charges) {
        if (charges == null || cacheManager == null) {
            getLogger().warning("/warp not available - the API client or caches failed to initialize");
            return null;
        }
        this.teleportDestinationsDataAccess = new net.knightsandkings.knk.core.dataaccess.TeleportDestinationsDataAccess(
            apiClient.getTeleportDestinationsQueryApi(),
            java.time.Duration.ofSeconds(config.teleport().destinationsCacheSeconds()));
        charges.setOnCharged(teleportDestinationsDataAccess::invalidate);
        cacheManager.registerRefreshHook("warp destinations", teleportDestinationsDataAccess::invalidateAll);
        return new net.knightsandkings.knk.paper.commands.WarpCommand(
            net.knightsandkings.knk.paper.commands.WarpCommand.Form.WARP,
            new net.knightsandkings.knk.paper.commands.WarpCommand.Deps(support, rankCheck, targets, teleportService,
                teleportDestinationsDataAccess, charges, teleportUserIdLookup(), knkPermissible::hasPermissionAsync,
                org.bukkit.Bukkit::getWorld, modeService::isVanished));
    }

    /**
     * KNG-58: the offline security cache ({@code offline-cache} in config.yml). Every user and
     * permission answer the API gives is recorded; a UUID the API no longer knows, or a permission
     * check for an unknown user, deletes what is kept about that player. Null when disabled.
     */
    private net.knightsandkings.knk.core.offline.OfflineSecurityStore createOfflineSecurity() {
        var cfg = getConfig();
        if (!cfg.getBoolean("offline-cache.enabled", true)) {
            getLogger().warning("[KnK Offline] offline-cache.enabled=false: permissions, freeze and modes are not "
                + "enforced from the last known state while the API is down");
            return null;
        }
        var settings = new net.knightsandkings.knk.core.offline.OfflineSecurityStore.Settings(
            java.time.Duration.ofDays(Math.max(1, Math.min(30, cfg.getInt("offline-cache.identity-max-age-days", 30)))),
            java.time.Duration.ofHours(Math.max(1, cfg.getInt("offline-cache.permission-max-age-hours", 72))));
        var store = new net.knightsandkings.knk.core.offline.OfflineSecurityStore(
            new java.io.File(getDataFolder(), cfg.getString("offline-cache.file", "offline-security.json")).toPath(),
            settings, java.time.Clock.systemUTC());
        store.load();
        getLogger().info("[KnK Offline] Loaded " + store.identityCount() + " account(s) and "
            + store.permissionCount() + " permission answer(s) from the offline security cache");

        usersDataAccess.setAnswerListener(new net.knightsandkings.knk.core.dataaccess.UsersDataAccess.UserAnswerListener() {
            @Override
            public void found(net.knightsandkings.knk.core.domain.users.UserSummary user) {
                store.recordUser(user);
            }

            @Override
            public void notFound(java.util.UUID uuid) {
                store.forgetUser(uuid);
            }
        });
        // #184: the erasure push deletes the account at once (the hourly re-check below stays the backstop).
        localDataEraser.register("offline security store", net.knightsandkings.knk.core.privacy.LocalDataEraser.Where.WORKER, account -> {
            int before = store.identityCount() + store.permissionCount() + store.ignoreListCount();
            store.forgetUser(account.formerUuid());
            store.forgetUserId(account.userId());
            store.flushIfDirty();
            return Math.max(0, before - (store.identityCount() + store.permissionCount() + store.ignoreListCount()));
        });
        permissionsDataAccess.setAnswerListener((userId, node, result) -> {
            if (result == null) {
                store.forgetUserId(userId);
            } else {
                store.recordPermission(userId, node, result.isAllowed());
            }
        });
        return store;
    }

    /**
     * KNG-58: write the offline security cache every {@code flush-seconds}, prune entries past their
     * max age hourly, and re-check accounts the API hasn't confirmed for {@code verify-after-hours}
     * (an erased account is deleted). All off the main thread.
     */
    private void startOfflineSecurityTasks() {
        if (offlineSecurity == null) {
            return;
        }
        var cfg = getConfig();
        long flushTicks = Math.max(1, cfg.getLong("offline-cache.flush-seconds", 10)) * 20L;
        java.time.Duration verifyAfter = java.time.Duration.ofHours(Math.max(1, cfg.getInt("offline-cache.verify-after-hours", 6)));
        var verifier = new net.knightsandkings.knk.core.offline.OfflineIdentityVerifier(offlineSecurity, usersQueryApi::getByUuid);
        var scheduler = getServer().getScheduler();
        scheduler.runTaskTimerAsynchronously(this, offlineSecurity::flushIfDirty, flushTicks, flushTicks);
        scheduler.runTaskTimerAsynchronously(this, () -> {
            int pruned = offlineSecurity.prune();
            if (pruned > 0) {
                getLogger().info("[KnK Offline] Pruned " + pruned + " offline security entr(y/ies) past their max age");
            }
            var result = verifier.run(verifyAfter);
            if (result.forgotten() > 0) {
                getLogger().info("[KnK Offline] Deleted the offline data of " + result.forgotten()
                    + " account(s) the API no longer knows under that UUID");
            }
        }, 20L * 120, 20L * 3600);
    }

    /**
     * KNG-56: domain AllowEntry/AllowExit, enforced by WorldGuard from the flags on its regions (known at startup,
     * at join and while the API is down):
     * <ul>
     *   <li>a WorldGuard session handler refuses walking, gliding, swimming, riding, embarking and teleporting over a
     *       border; WorldGuard puts the player back at their last allowed position;</li>
     *   <li>{@code DomainAccessListener} refuses mounting across a border, corrects a respawn point the player may not
     *       reach, and moves a player who joins inside a domain they may not enter to the world spawn;</li>
     *   <li>the teleport engine refuses up front with the same verdict.</li>
     * </ul>
     * Bypass: knk.region.bypass (also carried by a staff teleport, docs/specs/teleport/DESIGN.md §4 D11) and
     * WorldGuard's own region bypass. Owners and members of a region pass it.
     */
    /**
     * The hub (hub DESIGN §16 Phase 5): with a hub selected on the Game Settings page, joining players are placed at its
     * spawn before they appear, joins are refused while it is unusable, and its rules and Peaceful healing apply inside
     * its region. Without a hub selected nothing changes.
     */
    /**
     * Invitations (KNG-214, plan §6.2): the admission gate at pre-login ({@code admission.mode}, default whitelist =
     * off) and the in-game notice after a Minecraft-to-web account link.
     */
    private void initializeAdmission() {
        var admission = net.knightsandkings.knk.paper.admission.AdmissionSettings.fromConfig(
            getConfig().getConfigurationSection("admission"), config.web().publicUrl());
        // PandiO/knk-workspace#159: holders of knk.notify.joinattempt hear about refused joins, with the reason.
        getServer().getPluginManager().registerEvents(new net.knightsandkings.knk.paper.admission.JoinRefusalNotifier(
            net.knightsandkings.knk.paper.admission.JoinRefusalReasons.shared(),
            new net.knightsandkings.knk.core.admission.JoinRefusalThrottle(
                java.time.Duration.ofSeconds(Math.max(0, getConfig().getLong("join-refusal-notify.cooldown-seconds", 60))),
                java.time.Clock.systemUTC()),
            () -> getConfig().getBoolean("join-refusal-notify.enabled", true),
            org.bukkit.Bukkit::getOnlinePlayers,
            (player, node) -> player.hasPermission(node) || (knkPermissible != null && knkPermissible.hasPermission(player, node)),
            MenuService.mainThreadExecutor(this),
            net.knightsandkings.knk.paper.admission.JoinRefusalNotifier.bukkitChecks()), this);
        var offline = offlineSecurity;
        getServer().getPluginManager().registerEvents(new net.knightsandkings.knk.paper.admission.AdmissionListener(
            admission, apiClient.getAdmissionApi(), uuid -> org.bukkit.Bukkit.getOfflinePlayer(uuid).isOp(),
            uuid -> offline != null && offline.identity(uuid).isPresent(), java.time.Clock.systemUTC()), this);
        if (playerNotificationPoller != null) {
            // PandiO/knk-workspace#485: messages.web-account-registered after a game-first registration.
            playerNotificationPoller.setAccountLinkedHandler(
                new net.knightsandkings.knk.paper.admission.AccountLinkedNotifier(admission.accountLinkedMessage(),
                    getConfig().getString("messages.web-account-registered"), config.web().publicUrl()));
        }
        getLogger().info("[KnK Admission] admission.mode=" + admission.mode().name().toLowerCase(java.util.Locale.ROOT));
        if (admission.mode() == net.knightsandkings.knk.core.admission.AdmissionPolicy.Mode.INVITE && admission.linkUrl().isEmpty()) {
            getLogger().warning("[KnK Admission] Invite mode without admission.link-url or web.public-url: the disconnect"
                + " screen can't say where to enter the code.");
        }
    }

    private void initializeHub() {
        var regionIds = regionTracker.regionIds();
        this.hubService = new net.knightsandkings.knk.paper.hub.HubService(
            () -> gameSettingsManager != null ? gameSettingsManager.current() : null,
            org.bukkit.Bukkit::getWorld,
            (world, regionId) -> {
                var manager = com.sk89q.worldguard.WorldGuard.getInstance().getPlatform().getRegionContainer()
                    .get(com.sk89q.worldedit.bukkit.BukkitAdapter.adapt(world));
                return manager != null && manager.hasRegion(regionId);
            },
            regionIds::at);
        if (gameSettingsManager != null) {
            hubService.setResolvedSpawn(gameSettingsManager::resolvedReference);
        }
        var hubAdmission = new net.knightsandkings.knk.paper.hub.HubAdmissionListener(hubService,
            uuid -> org.bukkit.Bukkit.getOfflinePlayer(uuid).isOp(), this::hubJoinRoute);
        getServer().getPluginManager().registerEvents(hubAdmission, this);
        initializeHubOutage(hubAdmission);
        var hubRules = new net.knightsandkings.knk.paper.hub.HubRulesListener(hubService,
            player -> knkPermissible != null && knkPermissible.hasPermission(player, "knk.hub.bypass"));
        getServer().getPluginManager().registerEvents(hubRules, this);
        getServer().getPluginManager().registerEvents(new net.knightsandkings.knk.paper.hub.HubWorldGuardListener(hubRules), this);
        new net.knightsandkings.knk.paper.hub.HubRegenerationTask(hubService).runTaskTimer(this, 1L, 1L);
        if (domainAccess != null) {
            // Leaving the hub any way but its portal: say so instead of "You are not allowed to leave <town>."
            domainAccess.setRefusalWording((from, refusal) -> refusal.type() != net.knightsandkings.knk.core.regions.RegionTransitionType.EXIT
                    || !hubService.inHub(from)
                ? refusal
                : new net.knightsandkings.knk.core.regions.access.RegionAccessRules.Refusal(refusal.type(), refusal.regionId(),
                    hubService.hub().portalRegionIds().isEmpty()
                        ? "You can't leave the hub this way."
                        : "You can only leave the hub through its portal."));
        }
        hubService.unusable().ifPresent(reason -> getLogger().severe("[KnK Hub] The selected hub cannot take players: "
            + reason + ". Only operators may join until it is fixed on the Game Settings page."));
    }

    /**
     * Where a joining player goes with a hub selected (decision 2026-10-12): the hub replaces only the server's default
     * join spawn. Runs in the asynchronous login events, after the account was loaded; the owner check may wait up to
     * 3 s for the API and counts as "not an owner" when it can't be made, which sends the player to the hub.
     */
    private net.knightsandkings.knk.paper.hub.HubJoinRoute hubJoinRoute(java.util.UUID uuid) {
        var settings = gameSettingsManager != null ? gameSettingsManager.current() : null;
        java.util.List<net.knightsandkings.knk.core.domain.users.PermissionGroupRef> groups = hubGroupsOf(uuid);
        var connectivity = getApiConnectivity();
        boolean apiDown = connectivity != null
            && connectivity.state() == net.knightsandkings.knk.core.connectivity.ApiConnectivityState.DOWN;
        boolean owner = knkPermissible != null && knkPermissible
            .checkAsync(org.bukkit.Bukkit.getOfflinePlayer(uuid), net.knightsandkings.knk.paper.modes.ModeService.OWNER_NODE)
            .completeOnTimeout(net.knightsandkings.knk.core.domain.permissions.PermissionDecision.UNAVAILABLE, 3, java.util.concurrent.TimeUnit.SECONDS)
            .join() == net.knightsandkings.knk.core.domain.permissions.PermissionDecision.ALLOWED;
        boolean groupSpawn = gameSettingsManager != null && gameSettingsManager.groupSpawnPoint(groups) != null;
        boolean inMode = persistedMode(uuid) != net.knightsandkings.knk.core.domain.users.ActiveMode.NONE;
        return net.knightsandkings.knk.paper.hub.HubJoinRoute.decide(hubService != null && hubService.configured(), apiDown,
            hubOutageExempt(uuid), inMode, owner, settings, groups, groupSpawn);
    }

    /** Whether a joining player is exempt from the outage rules (persisted staff/owner mode with a ticked group box). */
    private boolean hubOutageExempt(java.util.UUID uuid) {
        return hubOutageService != null && hubOutageService.exemptOnJoin(uuid, persistedMode(uuid));
    }

    /** A joining player's persisted active mode (user cache, else the KNG-58 offline store); NONE when unknown. */
    private net.knightsandkings.knk.core.domain.users.ActiveMode persistedMode(java.util.UUID uuid) {
        return getCacheManager().getUserCache().getStale(uuid)
            .map(net.knightsandkings.knk.core.domain.users.UserSummary::activeMode)
            .or(() -> offlineSecurity == null ? java.util.Optional.empty()
                : offlineSecurity.identity(uuid).map(net.knightsandkings.knk.core.offline.OfflineSecurityStore.Identity::activeMode))
            .orElse(net.knightsandkings.knk.core.domain.users.ActiveMode.NONE);
    }

    /** A player's groups in precedence order, also from a stale cache entry (during an outage); empty when unknown. */
    private java.util.List<net.knightsandkings.knk.core.domain.users.PermissionGroupRef> hubGroupsOf(java.util.UUID uuid) {
        return getCacheManager().getUserCache().getStale(uuid)
            .map(net.knightsandkings.knk.core.domain.users.UserSummary::permissionGroups).orElse(java.util.List.of());
    }

    /**
     * The outage actions, return records and the outage teleport guard (hub DESIGN §12, §13; decisions 2026-10-12).
     * The outage timer and return records live in {@code hub-outage.json}.
     */
    private void initializeHubOutage(net.knightsandkings.knk.paper.hub.HubAdmissionListener hubAdmission) {
        var store = new net.knightsandkings.knk.core.hub.HubOutageStore(getDataFolder().toPath().resolve("hub-outage.json"));
        localDataEraser.register("hub outage return point", net.knightsandkings.knk.core.privacy.LocalDataEraser.Where.WORKER,
            account -> account.formerUuid() != null && store.remove(account.formerUuid()).isPresent() ? 1 : 0);
        this.hubOutageService = new net.knightsandkings.knk.paper.hub.HubOutageService(hubService,
            () -> gameSettingsManager != null ? gameSettingsManager.current() : null,
            this::hubGroupsOf,
            player -> modeService != null ? modeService.getActiveMode(player) : net.knightsandkings.knk.core.domain.users.ActiveMode.NONE,
            store,
            () -> outageBacklogChecks.stream().allMatch(java.util.function.BooleanSupplier::getAsBoolean),
            uuid -> siegeService == null || siegeService.releaseForOutage(uuid),
            this::settleInWorld,
            this::hubTransfer,
            java.time.Clock.systemUTC());
        hubOutageService.setOnRecovery(() -> {
            if (siegeService != null) {
                siegeService.resumeAfterOutage();
            }
        });
        hubAdmission.setOutageAdmission(hubOutageService::savedOnJoin);
        var domainSpawns = hubDomainSpawns();
        if (domainSpawns != null) {
            hubOutageService.setDomainSpawn(domainSpawns, MenuService.mainThreadExecutor(this));
        }
        getServer().getPluginManager().registerEvents(hubOutageService, this);
        getServer().getScheduler().runTaskTimer(this, net.knightsandkings.knk.core.metrics.PluginMetrics.timed("hub.outage_tick", hubOutageService::tick), 20L, 20L);
        var connectivity = getApiConnectivity();
        if (connectivity != null && connectivity.state() != net.knightsandkings.knk.core.connectivity.ApiConnectivityState.UNKNOWN) {
            hubOutageService.connectivityChanged(connectivity.state());
        }

        net.knightsandkings.knk.paper.hub.HubOutageService.Access access = (player, at) -> domainAccess == null
            ? java.util.Optional.empty()
            : domainAccess.refusedToBeAt(player, at).map(net.knightsandkings.knk.core.regions.access.RegionAccessRules.Refusal::message);
        // §11: the portals take a player into the game through the join chain without the hub.
        getServer().getPluginManager().registerEvents(new net.knightsandkings.knk.paper.hub.HubPortalListener(hubService,
            hubOutageService,
            player -> getCacheManager().getUserCache().getStale(player.getUniqueId()).isPresent(),
            player -> gameSettingsManager != null ? gameSettingsManager.joinSpawn(hubGroupsOf(player.getUniqueId())) : null,
            access, this::hubTransfer, this::settleInWorld, System::currentTimeMillis), this);

        var hubCommand = getCommand("hub");
        if (hubCommand != null) {
            var executor = new net.knightsandkings.knk.paper.hub.HubCommand(hubOutageService, access, player -> {
                if (adminFreezeManager != null && adminFreezeManager.isFrozen(player.getUniqueId())) {
                    return java.util.Optional.of("You are frozen.");
                }
                if (siegeService != null && siegeService.isParticipant(player.getUniqueId())) {
                    return java.util.Optional.of("You are in a siege.");
                }
                return java.util.Optional.empty();
            });
            executor.setTeleport(hubTeleportCommand);
            hubCommand.setExecutor(executor);
            hubCommand.setTabCompleter(executor);
        }
        if (teleportService != null) {
            // §13: no teleport out of the hub into gameplay while the API is down, unless exempt or done by staff.
            teleportService.registerRestriction(check -> hubOutageService.inOutage()
                    && !check.kind().isStaff()
                    && hubService.inHub(check.from()) && !hubService.inHub(check.to())
                    && !hubOutageService.exempt(check.subject())
                ? java.util.Optional.of(new net.knightsandkings.knk.core.teleport.TeleportDenial("HUB_OUTAGE",
                    "The game world can't be entered while the server's services are down."))
                : java.util.Optional.empty());
        }
    }

    /** After the plugin moved a player into another world: that world's game mode, as on a join, except for owners. */
    private void settleInWorld(org.bukkit.entity.Player player) {
        if (gameSettingsManager != null && (knkPermissible == null
                || !knkPermissible.hasPermission(player, net.knightsandkings.knk.paper.modes.ModeService.OWNER_NODE))) {
            player.setGameMode(gameSettingsManager.gameModeFor(player.getWorld()));
            player.setFlying(false);
        }
    }

    /** Moves a player on the plugin's behalf past the hub's domain borders (a scoped exit pass, §3). */
    private boolean hubTransfer(org.bukkit.entity.Player player, org.bukkit.Location to) {
        boolean[] moved = {false};
        if (domainAccess != null) {
            domainAccess.exemptWhile(player, () -> moved[0] = player.teleport(to));
        } else {
            moved[0] = player.teleport(to);
        }
        if (moved[0]) {
            resyncWorldGuardSession(player);
        }
        return moved[0];
    }

    /** The hub, for the join path (null before the plugin enabled). */
    public net.knightsandkings.knk.paper.hub.HubService getHubService() {
        return hubService;
    }

    /**
     * {@code knk.region.bypass}, also carried by a staff teleport (docs/specs/teleport/DESIGN.md §4 D11):
     * who ignores domain AllowEntry/AllowExit - at the border (KNG-56) and in navigation's routes and
     * walk paths alike.
     */
    private boolean hasRegionBypass(org.bukkit.entity.Player player) {
        String bypassNode = net.knightsandkings.knk.paper.teleport.TeleportNodes.REGION_BYPASS;
        return player != null
            && ((knkPermissible != null && knkPermissible.hasPermission(player, bypassNode))
                || (teleportService != null && teleportService.hasInFlightBypass(player.getUniqueId(), bypassNode)));
    }

    /**
     * WorldGuard's own region bypass for the player's world ({@code worldguard.region.bypass.<world>}, which ops
     * have, honouring {@code /rg bypass}): what WorldGuard's protection listener itself lets through.
     */
    private static boolean hasWorldGuardRegionBypass(org.bukkit.entity.Player player) {
        try {
            var local = com.sk89q.worldguard.bukkit.WorldGuardPlugin.inst().wrapPlayer(player);
            return com.sk89q.worldguard.WorldGuard.getInstance().getPlatform().getSessionManager()
                .hasBypass(local, com.sk89q.worldedit.bukkit.BukkitAdapter.adapt(player.getWorld()));
        } catch (RuntimeException | NoClassDefFoundError e) {
            return false;
        }
    }

    private void wireDomainAccess() {
        if (!net.knightsandkings.knk.paper.regions.access.DomainAccessFlags.registered()) {
            getLogger().severe("[KnK Access] Domain access flags are not registered with WorldGuard; "
                + "domain AllowEntry/AllowExit is NOT enforced");
            return;
        }
        var guardSettings = new net.knightsandkings.knk.core.regions.access.RefusalGuard.Settings(
            Math.max(0, getConfig().getLong("regions.access.message-interval-ms", 2000)),
            getConfig().getBoolean("regions.access.load-guard.enabled", true),
            Math.max(1, getConfig().getInt("regions.access.load-guard.max-refusals-per-second", 20)),
            Math.max(1, getConfig().getInt("regions.access.load-guard.window-seconds", 3)) * 1000L,
            Math.max(1, getConfig().getInt("regions.access.load-guard.escalation-window-seconds", 60)) * 1000L,
            Math.max(0, getConfig().getLong("regions.access.chat-quiet-period-ms",
                net.knightsandkings.knk.core.regions.access.RefusalGuard.Settings.DEFAULT_CHAT_QUIET_PERIOD_MILLIS)),
            Math.max(0, getConfig().getLong("regions.access.action-bar-hold-ms",
                net.knightsandkings.knk.core.regions.access.RefusalGuard.Settings.DEFAULT_ACTION_BAR_HOLD_MILLIS)));
        this.domainAccess = new net.knightsandkings.knk.paper.regions.access.DomainAccessService(
            new net.knightsandkings.knk.paper.regions.access.WorldGuardRegionAccessLookup(),
            new net.knightsandkings.knk.core.regions.access.RefusalGuard(guardSettings),
            System::currentTimeMillis,
            task -> org.bukkit.Bukkit.getScheduler().runTask(this, task));

        domainAccess.setBypass(this::hasRegionBypass);
        domainAccess.setEnforcer(new net.knightsandkings.knk.paper.regions.access.DomainAccessService.Enforcer() {
            @Override
            public void sendToSpawn(org.bukkit.entity.Player player) {
                if (player.isOnline()) {
                    domainAccess.exemptWhile(player, () -> player.teleport(player.getWorld().getSpawnLocation()));
                }
            }

            @Override
            public void kick(org.bukkit.entity.Player player, String reason) {
                if (player.isOnline()) {
                    player.kick(net.kyori.adventure.text.Component.text(reason));
                }
            }
        });

        com.sk89q.worldguard.WorldGuard.getInstance().getPlatform().getSessionManager().registerHandler(
            new net.knightsandkings.knk.paper.regions.access.DomainAccessHandler.Factory(domainAccess), null);
        getServer().getPluginManager().registerEvents(
            new net.knightsandkings.knk.paper.regions.access.DomainAccessListener(domainAccess,
                this::resyncWorldGuardSession,
                player -> siegeService != null && siegeService.isParticipant(player.getUniqueId()),
                location -> hubService != null && hubService.inHub(location)),
            this);
        if (teleportService != null) {
            teleportService.registerRestriction(new net.knightsandkings.knk.paper.teleport.RegionTeleportRestriction(
                (player, to) -> domainAccess.preview(player, player.getLocation(), to)
                    .map(refusal -> net.knightsandkings.knk.core.regions.RegionTransitionDecision.deny(refusal.type(), refusal.message()))
                    .orElse(null)));
        }
    }

    /**
     * Next tick, make WorldGuard's session take the player's real position as their last allowed one - after a
     * respawn point was corrected, so WorldGuard doesn't keep judging moves from the original point.
     */
    private void resyncWorldGuardSession(org.bukkit.entity.Player player) {
        org.bukkit.Bukkit.getScheduler().runTask(this, () -> {
            if (!player.isOnline()) {
                return;
            }
            var localPlayer = com.sk89q.worldguard.bukkit.WorldGuardPlugin.inst().wrapPlayer(player);
            var session = com.sk89q.worldguard.WorldGuard.getInstance().getPlatform().getSessionManager().get(localPlayer);
            domainAccess.exemptWhile(player, () -> session.testMoveTo(localPlayer,
                com.sk89q.worldedit.bukkit.BukkitAdapter.adapt(player.getLocation()),
                com.sk89q.worldguard.session.MoveType.OTHER_NON_CANCELLABLE, true));
        });
    }

    /**
     * Add a teleport guard (docs/specs/teleport/DESIGN.md §4 D9) - how the siege minigame blocks
     * teleports of match members ({@code SiegeTeleportRestriction}, registered in initializeSiege)
     * without the teleport engine depending on the siege code. No-op when the teleport engine didn't start.
     */
    public void registerTeleportRestriction(net.knightsandkings.knk.paper.teleport.TeleportRestriction restriction) {
        if (teleportService != null) {
            teleportService.registerRestriction(restriction);
        }
    }

    /**
     * Keep some deaths from giving a {@code /back} (docs/specs/teleport Phase 7, developer decision Q5:
     * not after a siege death) - initializeSiege registers
     * {@code SiegeTeleportRestriction.backDeathExclusion()} here, next to the siege teleport
     * restriction. No-op when the teleport engine didn't start.
     */
    public void registerBackDeathExclusion(net.knightsandkings.knk.paper.teleport.BackDeathExclusion exclusion) {
        if (backService != null) {
            backService.registerDeathExclusion(exclusion);
        }
    }

    public net.knightsandkings.knk.paper.teleport.TeleportService getTeleportService() {
        return teleportService;
    }

    /** KNG-18 Phase 2: /ignore [player] and /unignore <player> (docs/specs/private-messages/DESIGN.md §3.3.5). */
    private void registerIgnoreCommands() {
        net.knightsandkings.knk.paper.commands.IgnoreCommand.TargetResolver targets = userAdminService::resolveTarget;
        java.util.function.Function<java.util.UUID, java.util.concurrent.CompletableFuture<Boolean>> unignorable = uuid ->
            knkPermissible.hasPermissionAsync(org.bukkit.Bukkit.getOfflinePlayer(uuid),
                net.knightsandkings.knk.core.messaging.PrivateMessageNodes.UNIGNORABLE);
        java.util.concurrent.Executor mainThread = MenuService.mainThreadExecutor(this);
        registerTabCommand("ignore", new net.knightsandkings.knk.paper.commands.IgnoreCommand(
            ignoreService, targets, unignorable, visiblePlayers, mainThread, getLogger(), false));
        registerTabCommand("unignore", new net.knightsandkings.knk.paper.commands.IgnoreCommand(
            ignoreService, targets, unignorable, visiblePlayers, mainThread, getLogger(), true));
    }

    /**
     * KNG-9: v2's /user statistics, /fly, /heal, /feed, /enderchest and /inventory
     * (docs/specs/legacy/commands-v2.md §1/§7).
     */
    private void registerPlayerCommands() {
        java.util.concurrent.Executor mainThread = MenuService.mainThreadExecutor(this);

        if (usersQueryApi != null && usersDataAccess != null && titleBracketsDataAccess != null) {
            var userCommand = new net.knightsandkings.knk.paper.commands.UserCommand(
                mainThread, usersQueryApi, usersDataAccess, cacheManager.getUserCache(), titleBracketsDataAccess,
                visiblePlayers
            );
            // Player statistics (KNG-34): /stats settings opens the privacy menu (menuService starts later).
            userCommand.setSettingsOpener(player -> {
                if (menuService != null) {
                    menuService.openMenu(player, net.knightsandkings.knk.paper.menu.content.StatisticsVisibilityMenuFeature.MENU_KEY);
                } else {
                    player.sendMessage(org.bukkit.ChatColor.RED + "Menus aren't available right now.");
                }
            });
            // KNG-34 link 5: /stats continues with the gameplay statistics the API shows to the viewer.
            if (apiClient != null) {
                var statisticsApi = apiClient.getStatisticsApi();
                userCommand.setStatisticsReader((target, acting) -> statisticsApi.getUserStatistics(target, acting, "lifetime", null));
            }
            registerTabCommand("user", userCommand);
            registerTabCommand("stats", userCommand.statsShortcut());
        } else {
            getLogger().warning("/user and /stats not registered - user data access failed to initialize");
        }

        // KNG-34 link 5: /leaderboard (/lb) - chat view of a board, or the board menu.
        if (apiClient != null && cacheManager != null) {
            var leaderboardsApi = apiClient.getLeaderboardsApi();
            var lists = leaderboardsMenuFeature;
            var leaderboardCommand = new net.knightsandkings.knk.paper.commands.LeaderboardCommand(
                leaderboardsApi,
                () -> lists != null ? lists.boards() : leaderboardsApi.listBoards(),
                () -> {
                    if (lists == null) {
                        return List.of();
                    }
                    if (lists.cachedBoards().isEmpty()) {
                        lists.boards().exceptionally(ex -> List.of()); // warm for the next completion
                    }
                    return lists.cachedBoards();
                },
                uuid -> cacheManager.getUserCache().getStale(uuid).map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null),
                mainThread
            );
            leaderboardCommand.setMenuOpener(player -> {
                if (menuService != null && menuService.isMenuAvailable(net.knightsandkings.knk.paper.menu.content.LeaderboardsMenuFeature.LIST_MENU_KEY)) {
                    menuService.openMenu(player, net.knightsandkings.knk.paper.menu.content.LeaderboardsMenuFeature.LIST_MENU_KEY);
                } else {
                    player.performCommand("leaderboard " + "active_playtime");
                }
            });
            leaderboardCommand.setBoardMenuOpener((player, board, period) -> {
                String key = net.knightsandkings.knk.paper.menu.content.LeaderboardsMenuFeature.BOARD_MENU_KEY;
                if (menuService == null || lists == null || !menuService.isMenuAvailable(key)) {
                    return false;
                }
                lists.selectPeriod(player.getUniqueId(), period);
                menuService.openMenu(player, key, net.knightsandkings.knk.core.menu.MenuContextParams.of(
                    java.util.Map.of(net.knightsandkings.knk.paper.menu.content.LeaderboardsMenuFeature.CTX_BOARD, board)));
                return true;
            });
            registerTabCommand("leaderboard", leaderboardCommand);
        }

        if (knkPermissible == null || userAdminService == null) {
            getLogger().warning("/fly, /heal, /feed, /enderchest and /inventory not registered - permissions failed to initialize");
            return;
        }
        var support = new net.knightsandkings.knk.paper.commands.support.PlayerCommandSupport(
            knkPermissible, mainThread, org.bukkit.Bukkit::getPlayerExact, org.bukkit.Bukkit::getOnlinePlayers
        );
        // Same rank check as /knk tp, /freeze and /knk user (console and knk.admin.user.manage.all pass).
        net.knightsandkings.knk.paper.commands.support.TargetRankCheck rankCheck = (sender, targetName, onAllowed) ->
            userAdminService.resolveTarget(sender, targetName, summary ->
                userAdminService.withRankCheck(sender, summary, api -> onAllowed.accept(summary), () -> { }));
        // KNG-13: offline players' saved inventory/ender chest, read from and written to the level directory's
        // players/data (26.1 moved it there from <main world>/playerdata; all dimensions share one level directory).
        @SuppressWarnings("deprecation") // Bukkit.getUnsafe().getDataVersion() has no replacement
        var offlineStorage = new net.knightsandkings.knk.paper.inventory.OfflineStorageViews(
            new net.knightsandkings.knk.paper.inventory.OfflinePlayerStorage(
                () -> org.bukkit.Bukkit.getServer().getLevelDirectory().resolve("players").resolve("data"),
                () -> org.bukkit.Bukkit.getUnsafe().getDataVersion()
            )
        );
        getServer().getPluginManager().registerEvents(offlineStorage, this);

        registerTabCommand("fly", new net.knightsandkings.knk.paper.commands.FlyCommand(support));
        // Reward inbox (PandiO/knk-workspace#684): every player's own inbox, no node; "off" without production.enabled.
        registerTabCommand("inbox", new net.knightsandkings.knk.paper.commands.InboxCommand(() -> inboxModule));
        // PandiO/knk-workspace#158: vanilla /gamemode is op-only (in-house grants never reach Bukkit permissions).
        registerTabCommand("gamemode", new net.knightsandkings.knk.paper.commands.GamemodeCommand(support));
        registerTabCommand("heal", new net.knightsandkings.knk.paper.commands.RestoreCommand(
            support, net.knightsandkings.knk.paper.commands.RestoreCommand.Kind.HEAL));
        registerTabCommand("feed", new net.knightsandkings.knk.paper.commands.RestoreCommand(
            support, net.knightsandkings.knk.paper.commands.RestoreCommand.Kind.FEED));
        registerTabCommand("enderchest", new net.knightsandkings.knk.paper.commands.EnderchestCommand(support, rankCheck, offlineStorage));
        registerTabCommand("inventory", new net.knightsandkings.knk.paper.commands.InventoryCommand(support, rankCheck, offlineStorage));
    }

    /**
     * Lootboxes Phase 3 (docs/specs/lootboxes/DESIGN.md §3.4): the runtime (cache + presenter, refreshed from the API),
     * the spawn scheduler, the interact/chunk/join listeners and the two commands. A failure here disables lootboxes
     * only, not the plugin.
     */
    private void initializeLootboxes() {
        try {
            var queryApi = apiClient.getLootboxesQueryApi();
            var commandApi = apiClient.getLootboxesCommandApi();
            java.util.concurrent.Executor mainThread = MenuService.mainThreadExecutor(this);
            java.time.Clock clock = java.time.Clock.systemUTC();
            java.util.function.BiPredicate<org.bukkit.entity.Player, String> permission =
                (player, node) -> knkPermissible.hasPermission(player, node);
            // Asked before refusing when nothing is cached yet (a first click right after joining).
            java.util.function.BiFunction<org.bukkit.entity.Player, String, java.util.concurrent.CompletableFuture<Boolean>> freshPermission =
                (player, node) -> knkPermissible.hasPermissionAsync(player, node);
            java.util.function.Function<org.bukkit.entity.Player, Integer> userIdOf = player -> cacheManager.getUserCache()
                .getStale(player.getUniqueId()).map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null);
            // Siege (hub or match): the player's inventory is the siege one and is replaced afterwards, so no claims,
            // token opens or token hand-overs then. siegeService is created later (initializeSiege), so it's read per call.
            java.util.function.Predicate<java.util.UUID> inSiege =
                uuid -> siegeService != null && siegeService.activeLobbyOf(uuid).isPresent();

            var runtime = new net.knightsandkings.knk.paper.lootbox.LootboxRuntime(
                this, queryApi, () -> getConfig().getConfigurationSection("lootboxes"), clock);
            var regions = new net.knightsandkings.knk.paper.lootbox.WorldGuardLootboxRegions(new WorldGuardIntegration(this));
            var announcer = new net.knightsandkings.knk.paper.lootbox.LootboxAnnouncer(
                message -> org.bukkit.Bukkit.broadcast(message));
            var delivery = new net.knightsandkings.knk.paper.lootbox.LootboxDelivery(
                mainThread, itemBlueprintsDataAccess, minecraftMaterialRefsDataAccess, enchantmentDefinitionsDataAccess, commandApi,
                new net.knightsandkings.knk.paper.item.BlueprintItemAssembler(
                    new net.knightsandkings.knk.api.impl.enchantment.LocalEnchantmentRepositoryImpl()));
            // Reward inbox (#684): leftovers go to the inbox only while production.enabled is on.
            delivery.setLeftoverRouter(() -> inboxModule == null ? null : inboxModule.rewards());
            var scheduler = new net.knightsandkings.knk.paper.lootbox.LootboxSpawnScheduler(
                this, runtime, regions, commandApi, announcer,
                new net.knightsandkings.knk.core.lootbox.LootboxSpawnPlanner(
                    () -> java.util.concurrent.ThreadLocalRandom.current().nextDouble()),
                this::siegeArenaRegionIds);

            var pluginManager = getServer().getPluginManager();
            // Phase 5: lootbox token items (open, hand over, keep out of placing/crafting). A world box is picked up
            // as one (smoke test 2026-09-27, DESIGN.md §3.8) and every token opens on the reel (§3.9).
            var tokenDelivery = new net.knightsandkings.knk.paper.lootbox.LootboxTokenDelivery(
                mainThread, queryApi, commandApi, runtime::settings, userIdOf);
            var opening = new net.knightsandkings.knk.paper.lootbox.LootboxOpening(
                this, delivery, announcer, queryApi, runtime::settings, runtime::config,
                () -> java.util.concurrent.ThreadLocalRandom.current().nextDouble(), inSiege);
            pluginManager.registerEvents(opening, this);
            pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.LootboxInteractListener(
                runtime, new net.knightsandkings.knk.core.lootbox.ClaimGuard(), commandApi, tokenDelivery, announcer,
                permission, freshPermission, modeService::getActiveMode, inSiege, userIdOf, mainThread), this);
            // KNG-266: a box inside a protected region stays clickable for non-members (lootbox entities only).
            pluginManager.registerEvents(new net.knightsandkings.knk.paper.lootbox.LootboxWorldGuardListener(), this);
            pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.LootboxChunkListener(runtime), this);
            pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.LootboxJoinListener(
                this, queryApi, delivery, userIdOf, mainThread), this);
            pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.LootboxTokenListener(
                this, runtime, new net.knightsandkings.knk.core.lootbox.TokenOpenGuard(), commandApi, opening, tokenDelivery,
                permission, freshPermission, modeService::getActiveMode, inSiege, userIdOf, mainThread), this);
            if (playerNotificationPoller != null) {
                // Held back during a siege; the next join or LootboxTokensIssued notification hands them over.
                playerNotificationPoller.setLootboxTokensHandler(player -> {
                    if (!inSiege.test(player.getUniqueId())) {
                        tokenDelivery.deliverUndelivered(player);
                    }
                });
                // Web despawns / area deletes and token revokes, applied within seconds (DESIGN.md §3.9).
                var worldSync = new net.knightsandkings.knk.paper.lootbox.LootboxWorldSync(
                    runtime::gone, org.bukkit.Bukkit::getOnlinePlayers);
                playerNotificationPoller.setServerNotificationHandler(
                    net.knightsandkings.knk.core.domain.users.PlayerNotification.TYPE_LOOTBOX_WORLD_CHANGED, worldSync::handle);
            }

            var areaCommand = new net.knightsandkings.knk.paper.commands.LootboxAreaCommand(
                runtime::config, runtime.cache(), regions, commandApi, userIdOf, name -> org.bukkit.Bukkit.getWorld(name),
                () -> runtime.refresh(), runtime::gone, mainThread, clock);
            this.lootboxAdminCommand = new net.knightsandkings.knk.paper.commands.LootboxAdminCommand(
                runtime, commandApi, delivery, announcer, areaCommand, permission, userIdOf,
                name -> org.bukkit.Bukkit.getPlayerExact(name),
                () -> {
                    reloadConfig();
                    runtime.reloadSettings();
                    opening.clearCaches();
                    scheduler.start();
                },
                mainThread,
                tokenDelivery,
                inSiege);
            this.lootboxAdminCommand.setOpening(opening);
            this.lootboxAdminCommand.setOnlinePlayerNames(() -> org.bukkit.Bukkit.getOnlinePlayers().stream()
                .map(org.bukkit.entity.Player::getName).sorted(String.CASE_INSENSITIVE_ORDER).toList());
            this.lootboxAdminCommand.setVisiblePlayerCompletion(visiblePlayers::complete);
            this.lootboxCommand = new net.knightsandkings.knk.paper.commands.LootboxCommand(
                runtime::config, queryApi, permission, mainThread);
            this.lootboxCommand.setFreshPermission(freshPermission);

            runtime.setFallbackPolling(fallbackPolling); // S3 (#182): LootboxConfigChanged is pushed
            runtime.start();
            scheduler.start();
            this.lootboxRuntime = runtime;
            this.lootboxSpawnScheduler = scheduler;
            this.lootboxTokenDelivery = tokenDelivery;
            this.lootboxOpening = opening;
            getLogger().info("Lootboxes initialized (enabled=" + runtime.settings().enabled() + ")");
        } catch (Exception e) {
            getLogger().log(java.util.logging.Level.SEVERE, "Lootboxes failed to initialize; they stay off", e);
        }
    }

    /**
     * The WorldGuard regions of every siege being fought now (hub or match): the drawn scenario's districts, or its
     * town. The lootbox spawn scheduler keeps boxes out of them. Main thread.
     */
    private java.util.Set<String> siegeArenaRegionIds() {
        if (siegeService == null) {
            return java.util.Set.of();
        }
        return net.knightsandkings.knk.core.lootbox.LootboxSiegeRules.arenaRegionIds(siegeService.lobbies().stream()
            .filter(lobby -> lobby.phase().isMatchActive())
            .map(lobby -> lobby.drawnScenario().orElse(null))
            .filter(java.util.Objects::nonNull)
            .toList());
    }

    /**
     * PandiO/knk-workspace#261: "Grant" on the web app's player profile only wrote the claim, because items are only
     * placed by the plugin's own flows. The API now keeps such a grant pending; this hands it over on the player's
     * join, on a KitDeliveryPending notification (realtime push, or the poll with realtime off) and after a siege.
     */
    private void initializeKitGrantDelivery() {
        java.util.function.Function<org.bukkit.entity.Player, Integer> userIdOf = kitGrantFlow::resolveUserId;
        var items = itemBlueprintsDataAccess;
        var materials = minecraftMaterialRefsDataAccess;
        // In a siege (hub or match) the inventory is the siege one and is replaced afterwards: held back until then.
        // siegeService is created later (initializeSiege), so it's read per call.
        kitGrantDelivery = new net.knightsandkings.knk.paper.kit.KitGrantDelivery(
            MenuService.mainThreadExecutor(this), kitsCommandApi, userIdOf,
            uuid -> siegeService != null && siegeService.activeLobbyOf(uuid).isPresent(),
            loadout -> net.knightsandkings.knk.paper.kit.KitGrantPlacer.resolveAsync(loadout, items, materials),
            net.knightsandkings.knk.paper.kit.KitGrantPlacer::place);
        kitGrantDelivery.setRewardRouter(this::kitRewardRouter); // reward inbox (#684), null while production.enabled is off
        getServer().getPluginManager().registerEvents(
            new net.knightsandkings.knk.paper.listeners.KitDeliveryJoinListener(this, kitGrantDelivery, userIdOf), this);
        if (playerNotificationPoller != null) {
            playerNotificationPoller.setKitDeliveryHandler(kitGrantDelivery::deliverPending);
        }
    }

    /** #261: kits granted from the web app during a siege, once it gave the player's own inventory back. */
    private void deliverKitsAfterSiege(org.bukkit.entity.Player player) {
        var delivery = kitGrantDelivery;
        if (delivery == null || !isEnabled()) {
            return;
        }
        java.util.UUID uuid = player.getUniqueId();
        getServer().getScheduler().runTaskLater(this, () -> {
            org.bukkit.entity.Player online = getServer().getPlayer(uuid);
            if (online != null && online.isOnline()) {
                delivery.deliverPending(online); // skips a player who already joined another siege
            }
        }, 20L);
    }

    /**
     * After a siege restored a player's own inventory: hand over the lootbox tokens held back during the siege and any
     * reel item that came up during it, so they don't have to rejoin. A second later, so a quitting player is gone
     * (their next join delivers them) and a player who immediately joined another siege is skipped.
     */
    private void deliverLootboxItemsAfterSiege(org.bukkit.entity.Player player) {
        var tokenDelivery = lootboxTokenDelivery;
        var opening = lootboxOpening;
        // Not while disabling (siege shutdown restores everyone; scheduling then throws): their next join delivers.
        if ((tokenDelivery == null && opening == null) || !isEnabled()) {
            return;
        }
        java.util.UUID uuid = player.getUniqueId();
        getServer().getScheduler().runTaskLater(this, () -> {
            org.bukkit.entity.Player online = getServer().getPlayer(uuid);
            if (online != null && online.isOnline()
                && (siegeService == null || siegeService.activeLobbyOf(uuid).isEmpty())) {
                if (opening != null) {
                    opening.deliverWaiting(online);
                }
                if (tokenDelivery != null) {
                    tokenDelivery.deliverUndelivered(online);
                }
            }
        }, 20L);
    }

    /** {@code /<name> ...} runs {@code /knk <name> ...}, tab completion included (KNG-77: /gate, /gatedoor). */
    private void registerKnkShortcut(String name, KnkAdminCommand knk) {
        registerTabCommand(name, new org.bukkit.command.TabExecutor() {
            @Override
            public boolean onCommand(org.bukkit.command.CommandSender sender, org.bukkit.command.Command command,
                                     String label, String[] args) {
                return knk.onCommand(sender, command, "knk", prepend(name, args));
            }

            @Override
            public java.util.List<String> onTabComplete(org.bukkit.command.CommandSender sender, org.bukkit.command.Command command,
                                                        String alias, String[] args) {
                return knk.onTabComplete(sender, command, "knk", prepend(name, args));
            }

            private String[] prepend(String first, String[] rest) {
                String[] all = new String[rest.length + 1];
                all[0] = first;
                System.arraycopy(rest, 0, all, 1, rest.length);
                return all;
            }
        });
    }

    /**
     * For an outage return whose saved spot has nothing safe nearby (smoke test 2026-10-17): the spawn Location of the
     * structure, district or town the spot is in, innermost first, from the cached region-to-domain map. Null without the
     * data accesses. Called on the main thread; the lookups run off it.
     */
    private java.util.function.Function<org.bukkit.Location, java.util.concurrent.CompletableFuture<java.util.Optional<net.knightsandkings.knk.core.domain.location.KnkLocation>>> hubDomainSpawns() {
        if (dataAccessFactory == null || cacheManager == null || locationsQueryApi == null || structuresQueryApi == null
                || townsDataAccess == null || districtsQueryApi == null || regionTracker == null || regionDomainResolver == null) {
            return null;
        }
        ensureDomainDataAccesses();
        net.knightsandkings.knk.core.dataaccess.FetchPolicy lookup = net.knightsandkings.knk.core.dataaccess.FetchPolicy.API_THEN_CACHE_REFRESH;
        var domains = new net.knightsandkings.knk.core.navigation.DomainLocationResolver(
            id -> locationsDataAccess.getByIdAsync(id, lookup).thenApply(r -> r != null ? r.value() : java.util.Optional.empty()),
            id -> townsDataAccess.getByIdAsync(id, lookup).thenApply(r -> r != null ? r.value() : java.util.Optional.empty()),
            id -> districtsDataAccess.getByIdAsync(id, lookup).thenApply(r -> r != null ? r.value() : java.util.Optional.empty()),
            id -> structuresDataAccess.getByIdAsync(id, lookup).thenApply(r -> r != null ? r.value() : java.util.Optional.empty()));
        var regionIds = regionTracker.regionIds();
        java.util.List<String> innermostFirst = java.util.List.of(net.knightsandkings.knk.core.navigation.DomainLocationResolver.STRUCTURE,
            net.knightsandkings.knk.core.navigation.DomainLocationResolver.DISTRICT, net.knightsandkings.knk.core.navigation.DomainLocationResolver.TOWN);
        return at -> {
            String world = at.getWorld() != null ? at.getWorld().getName() : null;
            java.util.List<RegionDomainResolver.DomainSnapshot> found = regionIds.at(at).stream()
                .map(id -> regionDomainResolver.getDomainByRegionIdNoRefresh(world, id).orElse(null))
                .filter(d -> d != null && d.id() != null && innermostFirst.contains(d.domainType()))
                .sorted(java.util.Comparator.comparingInt(d -> innermostFirst.indexOf(d.domainType())))
                .toList();
            java.util.concurrent.CompletableFuture<java.util.Optional<net.knightsandkings.knk.core.domain.location.KnkLocation>> chain =
                java.util.concurrent.CompletableFuture.completedFuture(java.util.Optional.empty());
            for (RegionDomainResolver.DomainSnapshot domain : found) {
                chain = chain.thenCompose(previous -> previous.isPresent()
                    ? java.util.concurrent.CompletableFuture.completedFuture(previous)
                    : switch (domain.domainType()) {
                        case net.knightsandkings.knk.core.navigation.DomainLocationResolver.STRUCTURE -> domains.structureLocation(domain.id());
                        case net.knightsandkings.knk.core.navigation.DomainLocationResolver.DISTRICT -> domains.districtLocation(domain.id());
                        default -> domains.townLocation(domain.id());
                    });
            }
            return chain;
        };
    }

    /**
     * KNG-105: a gate structure's spawn point - a GateStructure is a Structure (TPT), so its Location
     * comes through the Structure/Location data accesses like {@code /spawn}'s; null without them.
     */
    private net.knightsandkings.knk.paper.commands.GateCommandSupport.StructureSpawnLookup gateSpawnLookup() {
        if (dataAccessFactory == null || cacheManager == null || locationsQueryApi == null || structuresQueryApi == null
                || townsDataAccess == null || districtsQueryApi == null) {
            return null;
        }
        ensureDomainDataAccesses();
        net.knightsandkings.knk.core.dataaccess.FetchPolicy lookup = net.knightsandkings.knk.core.dataaccess.FetchPolicy.API_THEN_CACHE_REFRESH;
        var structures = new net.knightsandkings.knk.core.navigation.DomainLocationResolver(
            id -> locationsDataAccess.getByIdAsync(id, lookup).thenApply(r -> r != null ? r.value() : java.util.Optional.empty()),
            id -> townsDataAccess.getByIdAsync(id, lookup).thenApply(r -> r != null ? r.value() : java.util.Optional.empty()),
            id -> districtsDataAccess.getByIdAsync(id, lookup).thenApply(r -> r != null ? r.value() : java.util.Optional.empty()),
            id -> structuresDataAccess.getByIdAsync(id, lookup).thenApply(r -> r != null ? r.value() : java.util.Optional.empty()));
        return structures::structureLocation;
    }

    /** config.yml gates.here.* / gates.lookat.* (KNG-78/79). */
    private net.knightsandkings.knk.paper.gates.GateTargeting.Settings gateTargetingSettings() {
        var defaults = net.knightsandkings.knk.paper.gates.GateTargeting.Settings.defaults();
        double radius = getConfig().getDouble("gates.here.radius", defaults.hereRadius());
        double reach = getConfig().getDouble("gates.lookat.max-distance", defaults.lookAtMaxDistance());
        return new net.knightsandkings.knk.paper.gates.GateTargeting.Settings(
            radius > 0 ? radius : defaults.hereRadius(),
            net.knightsandkings.knk.paper.gates.GateTargeting.Settings.parseNearest(getConfig().getString("gates.here.ambiguity", "prompt")),
            getConfig().getBoolean("gates.lookat.enabled", defaults.lookAtEnabled()),
            reach > 0 ? Math.min(reach, 64) : defaults.lookAtMaxDistance());
    }

    /**
     * PandiO/knk-workspace#580: WorldGuard (a depend, so enabled before KnK) holds the plain /heal label, which
     * leaves KnK's /heal as /knightsandkings:heal only. Take the label over now, and again once every plugin is
     * enabled in case one enabling after KnK took it; warn about any other label another plugin holds.
     */
    private void takeOverCommandLabels() {
        net.knightsandkings.knk.paper.commands.support.CommandLabelTakeover.apply(getServer().getCommandMap(), this,
            net.knightsandkings.knk.paper.commands.support.CommandLabelTakeover.labelsOf(getDescription().getCommands()), getLogger());
        getServer().getPluginManager().registerEvents(
            new net.knightsandkings.knk.paper.commands.support.CommandLabelTakeover.OnServerLoad(this), this);
    }

    private void registerTabCommand(String name, org.bukkit.command.TabExecutor executor) {
        PluginCommand pluginCommand = getCommand(name);
        if (pluginCommand != null) {
            executor = gatedOnCommandNodes(name, executor);
            pluginCommand.setExecutor(executor);
            pluginCommand.setTabCompleter(executor);
            getLogger().info("Registered /" + name + " command");
        } else {
            getLogger().warning("Failed to register /" + name + " command - not defined in plugin.yml?");
        }
    }

    /**
     * KNG-107: the plugin's commands besides /knk for {@code /knk help}, from plugin.yml - only those
     * registered (a disabled feature leaves its command unset) - with the nodes from
     * {@code CommandNodes}, or the plugin.yml {@code permission:} (checked by Bukkit).
     */
    private java.util.List<net.knightsandkings.knk.paper.commands.HelpSubcommand.OtherCommand> otherCommandsForHelp() {
        java.util.List<net.knightsandkings.knk.paper.commands.HelpSubcommand.OtherCommand> commands = new java.util.ArrayList<>();
        for (String name : getDescription().getCommands().keySet()) {
            PluginCommand pluginCommand = getCommand(name);
            if ("knk".equalsIgnoreCase(name) || pluginCommand == null || pluginCommand.getExecutor() == this) {
                continue;
            }
            java.util.List<String> nodes = net.knightsandkings.knk.paper.commands.support.CommandNodes.anyOf(name);
            if (nodes.isEmpty() && pluginCommand.getPermission() != null) {
                nodes = java.util.List.of(pluginCommand.getPermission());
            }
            commands.add(new net.knightsandkings.knk.paper.commands.HelpSubcommand.OtherCommand(
                name, pluginCommand.getDescription(), pluginCommand.getUsage(), pluginCommand.getAliases(), nodes));
        }
        commands.sort(java.util.Comparator.comparing(net.knightsandkings.knk.paper.commands.HelpSubcommand.OtherCommand::name));
        return commands;
    }

    /**
     * KNG-107: a command listed in {@code CommandNodes} answers "no permission" (not its usage) and
     * completes nothing for a sender holding none of its nodes; the executor's own checks still apply.
     */
    private org.bukkit.command.TabExecutor gatedOnCommandNodes(String name, org.bukkit.command.TabExecutor executor) {
        java.util.List<String> nodes = net.knightsandkings.knk.paper.commands.support.CommandNodes.anyOf(name);
        return nodes.isEmpty() ? executor
            : new net.knightsandkings.knk.paper.commands.support.PermissionGatedCommand(nodes, executor, commandPermissions());
    }

    /** Bukkit-or-in-house permission checks for commands (KNG-24); Bukkit-only when the API isn't configured. */
    /**
     * Reward inbox (PandiO/knk-workspace#684, production DESIGN § 4.6): /inbox, the InboxUpdated notices, the join summary,
     * and kit and lootbox leftovers to the inbox. Only with production.enabled (A21); off, kits and lootboxes keep today's
     * delivery (#261) and /inbox says the inbox is off.
     */
    private void initializeRewardInbox() {
        var settings = net.knightsandkings.knk.paper.production.inbox.InboxConfig.read(getConfig());
        if (!settings.enabled()) {
            return;
        }
        var mainThread = MenuService.mainThreadExecutor(this);
        var rewards = new net.knightsandkings.knk.paper.production.inbox.RewardInbox(apiClient.getItemDeliveryApi(), mainThread,
            () -> itemIdentityService == null ? null : itemIdentityService::resolve);
        inboxModule = new net.knightsandkings.knk.paper.production.inbox.InboxModule(this, settings,
            apiClient.getItemDeliveryApi(),
            new net.knightsandkings.knk.paper.production.terminal.BlueprintItems(itemBlueprintsDataAccess,
                minecraftMaterialRefsDataAccess),
            uuid -> cacheManager.getUserCache().getStale(uuid)
                .map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null),
            uuid -> siegeService != null && siegeService.activeLobbyOf(uuid).isPresent(),
            rewards, mainThread, java.time.Clock.systemUTC());
        inboxModule.start();
        if (playerNotificationPoller != null) {
            playerNotificationPoller.setInboxHandler((player, notification) -> {
                var inbox = inboxModule;
                if (inbox != null) {
                    inbox.onNotice(player, notification);
                }
            });
        }
    }

    /**
     * Shop menus (PandiO/knk-workspace#687, shops DESIGN § 8): the state behind the seeded menus shops.shop, shops.item and
     * shops.confirm, and the sell menu. Only with production.enabled (A21); off, the menus are blocked and /knk shop says so.
     */
    private void initializeShops() {
        if (!getConfig().getBoolean(net.knightsandkings.knk.paper.production.SurveyConfig.ENABLED_KEY, false)) {
            return;
        }
        var mainThread = MenuService.mainThreadExecutor(this);
        java.util.function.Function<java.util.UUID, Integer> userIds = uuid -> cacheManager.getUserCache().getStale(uuid)
            .map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null);
        java.util.function.Function<java.util.UUID, Long> coins = uuid -> cacheManager.getUserCache().getStale(uuid)
            .map(user -> (long) user.coins()).orElse(null);
        java.util.function.Predicate<java.util.UUID> inSiege = uuid -> siegeService != null && siegeService.activeLobbyOf(uuid).isPresent();
        shopService = new net.knightsandkings.knk.paper.production.shop.ShopService(apiClient.getShopsApi(),
            new net.knightsandkings.knk.paper.production.terminal.BlueprintItems(itemBlueprintsDataAccess,
                minecraftMaterialRefsDataAccess),
            userIds, coins, inSiege, mainThread, java.time.Clock.systemUTC(), () -> menuService);
        sellModule = new net.knightsandkings.knk.paper.production.shop.SellModule(this, shopService, userIds, coins, inSiege,
            () -> itemIdentityService == null ? null : itemIdentityService::resolve, mainThread, () -> menuService);
        sellModule.start();
        getLogger().info("Shop menus on (production.enabled): /knk shop <id>, the sell menu");
        // Display stalls (PandiO/knk-workspace#250): registered spots show the shop's items; right-click opens shops.item,
        // shift-right-click the confirmation (the quick buy).
        shopDisplayModule = new net.knightsandkings.knk.paper.production.shop.ShopDisplayModule(this,
            net.knightsandkings.knk.paper.production.shop.ShopDisplayConfig.read(getConfig()), apiClient.getShopDisplaySpotsApi(),
            shopService, null, mainThread, java.time.Clock.systemUTC());
        shopDisplayModule.start();
        getServer().getPluginManager().registerEvents(
            new net.knightsandkings.knk.paper.production.shop.ShopDisplayWorldGuardListener(), this);
    }

    /** The kit flows' reward inbox router (#684): null while production.enabled is off (today's placement). */
    private net.knightsandkings.knk.paper.kit.KitRewardRouter kitRewardRouter() {
        var inbox = inboxModule;
        return inbox == null ? null : inbox.rewards();
    }

    /** Storage terminals and displays (PandiO/knk-workspace#74); only with production.enabled (A21). */
    private void initializeStorageTerminals() {
        var settings = net.knightsandkings.knk.paper.production.terminal.StorageTerminalConfig.read(getConfig());
        if (!settings.enabled()) {
            return;
        }
        storageTerminalModule = new net.knightsandkings.knk.paper.production.terminal.StorageTerminalModule(this, settings,
            apiClient.getStorageContainersApi(),
            new net.knightsandkings.knk.paper.production.terminal.BlueprintItems(itemBlueprintsDataAccess,
                minecraftMaterialRefsDataAccess),
            uuid -> cacheManager.getUserCache().getStale(uuid)
                .map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null),
            () -> itemIdentityService == null ? null : itemIdentityService::resolve);
        storageTerminalModule.start();
    }

    /** The town whose land {@code player} stands in (territory lookup, #689), or null (PandiO/knk-workspace#74). */
    private Integer townAt(org.bukkit.entity.Player player) {
        var territory = territoryModule;
        if (territory == null || player == null) {
            return null;
        }
        var location = player.getLocation();
        var verdict = territory.service().lookup(player.getWorld().getName(), location.getBlockX(), location.getBlockZ());
        var owner = verdict == null ? null : verdict.owner();
        return owner != null && owner.kind() == net.knightsandkings.knk.core.territory.TerritoryHolder.Kind.TOWN
            ? owner.id() : null;
    }

    /** The structure menu's staff buttons that reuse /knk production: survey now and the area outline (#74, M4). */
    private net.knightsandkings.knk.paper.menu.content.StructuresMenuFeature.StaffTools structuresStaffTools() {
        var production = new net.knightsandkings.knk.paper.commands.ProductionAdminCommand(() -> surveyModule,
            areaOutlineRenderer, this);
        return new net.knightsandkings.knk.paper.menu.content.StructuresMenuFeature.StaffTools() {
            @Override
            public void survey(org.bukkit.entity.Player player, int structureId) {
                production.execute(player, new String[] {"survey", String.valueOf(structureId)});
            }

            @Override
            public void outline(org.bukkit.entity.Player player, int structureId) {
                production.execute(player, new String[] {"area", "show", String.valueOf(structureId)});
            }
        };
    }

    private net.knightsandkings.knk.paper.commands.support.CommandPermissions commandPermissions() {
        if (commandPermissions == null) {
            commandPermissions = net.knightsandkings.knk.paper.commands.support.CommandPermissions.of(
                knkPermissible, MenuService.mainThreadExecutor(this));
        }
        return commandPermissions;
    }

    /** A command gated on {@code node} through KnkPermissible and hidden from players lacking it (KNG-24). */
    private void registerGatedCommand(String name, String node, org.bukkit.command.CommandExecutor executor,
                                      net.knightsandkings.knk.paper.commands.support.CommandPermissions permissions,
                                      net.knightsandkings.knk.paper.listeners.GatedCommandVisibilityListener visibility) {
        PluginCommand pluginCommand = getCommand(name);
        if (pluginCommand != null) {
            var gated = new net.knightsandkings.knk.paper.commands.support.PermissionGatedCommand(node, executor, permissions);
            pluginCommand.setExecutor(gated);
            pluginCommand.setTabCompleter(gated);
            visibility.gate(pluginCommand, node);
            getLogger().info("Registered /" + name + " command (gated on " + node + ")");
        } else {
            getLogger().warning("Failed to register /" + name + " command - not defined in plugin.yml?");
        }
    }

    private void registerSimpleCommand(String name, org.bukkit.command.CommandExecutor executor) {
        PluginCommand pluginCommand = getCommand(name);
        if (pluginCommand != null) {
            pluginCommand.setExecutor(executor);
            // Suppress Bukkit's default "all online players for every argument" fallback. Commands
            // registered here intentionally accept no completable arguments.
            pluginCommand.setTabCompleter((sender, command, alias, args) -> java.util.List.of());
            getLogger().info("Registered /" + name + " command");
        } else {
            getLogger().warning("Failed to register /" + name + " command - not defined in plugin.yml?");
        }
    }

    private void registerModeCommand(String name, ActiveMode mode) {
        PluginCommand modeCommand = getCommand(name);
        if (modeCommand != null) {
            org.bukkit.command.TabExecutor executor = gatedOnCommandNodes(name,
                new ModeCommand(modeService, mode, commandPermissions()::hasForCompletion));
            modeCommand.setExecutor(executor);
            modeCommand.setTabCompleter(executor);
            getLogger().info("Registered /" + name + " command");
        } else {
            getLogger().warning("Failed to register /" + name + " command - not defined in plugin.yml?");
        }

    }
    
    public UsersCommandApi getUsersCommandApi() {
        return usersCommandApi;
    }

    public UserAccountApi getUserAccountApi() {
        return userAccountApi;
    }

    public UserManager getUserManager() {
        return userManager;
    }

    public ChatCaptureManager getChatCaptureManager() {
        return chatCaptureManager;
    }
    
    public CommandCooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public WorldTasksApi getWorldTasksApi() {
        return worldTasksApi;
    }

    /**
     * Siege minigame runtime (docs/specs/siege-minigame/IMPLEMENTATION_PLAN.md Phase 5): the
     * runtime-config gateway, one SiegeService (one shared SiegeRuntimeLocks and one long-lived
     * RandomGenerator inside), the /siege command and the siege listeners. Match results (Phase 6)
     * go to knk-web-api's /api/siege-matches through SiegeMatchRecorder (retry, a pending-results
     * spool in siege-vault/pending-results/, startup recovery: replay the spool, then abort matches
     * the last run left open).
     */
    private void initializeSiege() {
        var siegeDataAccess = dataAccessFactory.createSiegeDataAccess(
            apiClient.getSiegeLobbiesQueryApi(),
            apiClient.getSiegeScenariosQueryApi()
        );
        java.io.File siegeVaultDirectory = new java.io.File(getDataFolder(), "siege-vault");
        SiegePlayerVault siegeVault = new SiegePlayerVault(siegeVaultDirectory, getLogger());
        // #184, developer decision 2026-11-06 (LR1-8): an online player gets their vault back before the erasure kick;
        // an offline vault (and anything left after the return) is discarded.
        localDataEraser.register("siege vault items", net.knightsandkings.knk.core.privacy.LocalDataEraser.Where.BEFORE_KICK, account -> {
            org.bukkit.entity.Player online = account.formerUuid() == null ? null : org.bukkit.Bukkit.getPlayer(account.formerUuid());
            SiegeService siege = this.siegeService;
            return online == null || !online.isOnline() || siege == null ? 0 : siege.returnVaultBeforeErasure(online);
        });
        localDataEraser.register("siege vault", net.knightsandkings.knk.core.privacy.LocalDataEraser.Where.MAIN_THREAD, account -> siegeVault.discard(account.formerUuid()));
        // One long-lived generator for draws, splits and book drops (a new Random per draw correlates draws).
        java.util.random.RandomGenerator siegeRandom = new java.util.SplittableRandom();
        var siegeResultSpool = new net.knightsandkings.knk.core.siege.SiegeResultSpool(
            new java.io.File(siegeVaultDirectory, "pending-results").toPath(), getLogger());
        outageBacklogChecks.add(siegeResultSpool::isEmpty);
        this.siegeMatchRecorder = new net.knightsandkings.knk.core.siege.SiegeMatchRecorder(
            apiClient.getSiegeMatchesCommandApi(),
            net.knightsandkings.knk.core.dataaccess.RetryPolicy.defaultPolicy(),
            siegeResultSpool,
            getLogger());
        // Before the runtime can draw: createMatch waits for this recovery.
        siegeMatchRecorder.recoverOnStartup();
        // #31 / #182, in this order: abort unfinished matches, restore stale gates, then the config and its lobbies.
        var recorderForRetry = siegeMatchRecorder;
        siegeStartupWork.register("abort unfinished matches", onMainThread(recorderForRetry::retryRecovery));
        this.siegeService = new SiegeService(
            this,
            siegeDataAccess,
            apiClient.getTitleBracketsQueryApi(),
            siegeMatchRecorder,
            siegeVault,
            knkPermissible,
            cacheManager.getUserCache(),
            siegeRandom
        );
        // Playtest 2026-10-24: siege teleports (scenario hub, start, spawn picks, vault restore) cross domain
        // borders the way the hub's portal does - a member waiting in the server hub (AllowExit off) was never
        // moved otherwise. Same scoped exemption and WorldGuard resync as hubTransfer.
        net.knightsandkings.knk.paper.siege.SiegeBukkit.setTeleporter(this::hubTransfer);
        // Siege shop L6 (#871): the menu item's siege.match and siege.hub overrides (from memory, on every click).
        net.knightsandkings.knk.paper.siege.SiegeMenuItemSituations.register(menuItemSituations, siegeService);
        // KNG-34 leaver fix: members who left early are reported with their stats (no reward).
        // Alpha run 1 (PandiO/knk-workspace#166): AFK time from the statistics tracker (none without statistics).
        if (statisticsService != null) siegeService.setAfkSource(statisticsService::afkSince);
        siegeService.setReportDepartedMembers(config.statistics().enabled() && config.statistics().siege().reportDepartedMembers());
        // Alpha run 1 (PandiO/knk-workspace#150): a disconnected member keeps their place for this long.
        siegeService.setRejoinWindow(java.time.Duration.ofSeconds(Math.max(0, getConfig().getInt("siege.rejoin-window-seconds",
            (int) SiegeService.DEFAULT_REJOIN_WINDOW.toSeconds()))));
        // Alpha run 1 (PandiO/knk-workspace#164/#174): match page links in the result and /siege history; the same value
        // as the API's App:PublicBaseUrl. Empty: no links.
        siegeService.setPublicWebUrl(config.web().publicUrl());
        siegeService.setHistoryApi(apiClient.getSiegeMatchHistoryApi());

        // Siege shop L1 (PandiO/knk-workspace#866): siege points in PvP Siege (earning, per-player scoreboard line,
        // action bar, /siege points, /siege pay, totals in the match result). siege.points.enabled, default false:
        // off registers nothing and Siege behaves as before.
        final net.knightsandkings.knk.paper.siege.points.SiegePointsService siegePoints =
            getConfig().getBoolean("siege.points.enabled", false) ? initializeSiegePoints() : null;

        // Siege shop L3 (PandiO/knk-workspace#868): the shop menus, /siege shop and item purchases with the brakes,
        // on the match's siege points. siege.shop.enabled, default false: off registers nothing and Siege and the
        // siege.information menu behave as before. Needs siege points (the balance it sells for).
        if (getConfig().getBoolean("siege.shop.enabled", false)) {
            if (siegePoints != null) {
                this.siegeShop = initializeSiegeShop(siegePoints);
            } else {
                getLogger().warning("siege.shop.enabled is on but siege.points.enabled is off: the siege shop needs siege points, so it stays off");
            }
        }

        PluginCommand siegeCommand = getCommand("siege");
        if (siegeCommand != null) {
            SiegeCommand executor = new SiegeCommand(siegeService);
            executor.setPoints(siegePoints); // #866, null when off
            executor.setShop(siegeShop); // #868, null when off
            siegeCommand.setExecutor(executor);
            siegeCommand.setTabCompleter(executor);
            getLogger().info("Registered /siege command");
            // /siegemenu (/sgm): shortcut for /siege menu.
            PluginCommand siegeMenuCommand = getCommand("siegemenu");
            if (siegeMenuCommand != null) {
                siegeMenuCommand.setExecutor((sender, command, label, args) ->
                        executor.onCommand(sender, command, label, new String[] {"menu"}));
                siegeMenuCommand.setTabCompleter((sender, command, alias, args) -> java.util.List.of());
            }
        } else {
            getLogger().warning("Failed to register /siege command - not defined in plugin.yml?");
        }

        var siegeWorld = new net.knightsandkings.knk.paper.siege.SiegeWorldPresenter(this, siegeVaultDirectory);
        siegeService.addObserver(siegeWorld);
        getServer().getPluginManager().registerEvents(siegeWorld, this); // objective banner protection
        siegeService.addObserver(new net.knightsandkings.knk.paper.siege.SiegeScoreboardPresenter(
            siegePoints == null ? null : siegePoints::scoreboardLine)); // #866: per-player boards only with siege points
        // Smoke test 2026-09-26: sounds, particles and chat when objectives start being attacked/defended.
        siegeService.addObserver(new net.knightsandkings.knk.paper.siege.SiegeCaptureFeedback());
        if (telemetryEmitter != null) {
            // KNG-34 link 6: lobby join attempts, votes, teams, match join/leave, phases, captures.
            siegeService.addObserver(new net.knightsandkings.knk.paper.siege.SiegeTelemetryObserver(telemetryEmitter));
        }
        var siegeBooks = new net.knightsandkings.knk.paper.siege.SiegeEnchantBooks(this, siegeService, siegeRandom);
        siegeService.addObserver(siegeBooks);
        siegeVault.setAfterRestore(player -> {
            siegeBooks.sweep(player);
            deliverLootboxItemsAfterSiege(player);
            deliverKitsAfterSiege(player);
        });

        var pluginManager = getServer().getPluginManager();
        pluginManager.registerEvents(new SiegeSessionListener(siegeService, siegeBooks::sweep), this);
        pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.SiegeEnchantBookListener(siegeBooks), this);
        pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.SiegeCombatListener(siegeService,
            uuid -> adminFreezeManager.isFrozen(uuid) || joinLoadingGuard.isLoading(uuid)), this);
        pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.SiegeDeathRespawnListener(siegeService), this);
        pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.SiegeCommandFilterListener(siegeService), this);
        pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.SiegeInventoryGuardListener(siegeService,
            player -> modeService.getActiveMode(player) != ActiveMode.NONE), this);

        // Phase 8b: menus open from /siege and the spawn picker (chat fallbacks stay) and repaint on changes.
        if (menuService != null) {
            var siegeMenus = new net.knightsandkings.knk.paper.siege.SiegeMenuBridge(menuService);
            siegeService.addObserver(siegeMenus);
            siegeService.setMenuHooks(siegeMenus);
        }

        // Phase 7a: the gates of the scenario area (lockdown, owner control, damage rules, restore,
        // crash recovery). The area itself stays open to non-members (smoke test 2026-09-26): they can't
        // fight members, capture or touch siege gates, and walk through the locked gates.
        if (gateManager != null && gateHealthSystem != null) {
            var siegeGates = new net.knightsandkings.knk.paper.siege.SiegeGateController(
                this, gateManager, gateHealthSystem, apiClient.getSiegeGatesCommandApi());
            this.siegeGates = siegeGates;
            siegeService.addObserver(siegeGates);
            // Alpha run 1 (PandiO/knk-workspace#154): defenders pass through instead of toggling.
            siegeGates.setDefenderPassThrough(getConfig().getBoolean("gates.siege.defender-pass-through", true),
                getConfig().getInt("gates.siege.defender-pass-through-seconds", 0));
            if (statisticsGateSink != null) statisticsGateSink.setLockedByMatch(siegeGates::isLocked);
            siegeService.setGateLobbySource(siegeGates::lobbyIdOf); // #165: gate damage counts for the gate's own match
            pluginManager.registerEvents(new net.knightsandkings.knk.paper.listeners.SiegeGateListener(siegeGates, gateManager), this);
            siegeGates.recoverOnStartup();
            siegeStartupWork.register("restore stale gates", onMainThread(siegeGates::retryRecovery));
            // #182: gate edits made in the web app during a match apply once its gates were restored (Q12).
            siegeGates.setAfterRelease(() -> {
                if (gateRealtimeSync != null) gateRealtimeSync.matchReleased();
            });
            // Phase 7b: non-members see the locked gates removed and walk through them (degrade
            // switch: NonMemberGateView = PassThroughOnly).
            if (gatePassThroughService != null) siegeGates.setPassThrough(gatePassThroughService);
            var siegeGateView = new net.knightsandkings.knk.paper.siege.SiegeGateViewService(this, siegeGates, gateManager,
                getConfig().getBoolean("gates.rotationGapFill.rasterization-enabled", true));
            pluginManager.registerEvents(siegeGateView, this);
            siegeGateView.start();
        } else {
            getLogger().warning("Siege gate integration disabled: the gate system isn't initialized");
        }

        // Hourly salary and rank refreshes reset scoreboards; siege members keep their match board.
        net.knightsandkings.knk.paper.utils.ScoreboardUtil.setKeepOwnScoreboard(
            p -> siegeService.activeLobbyOf(p.getUniqueId()).isPresent());

        // Teleport guards (docs/specs/teleport/DESIGN.md §4 D8/D9): no /tp, /tpa, /spawn, /warp, menu warp
        // or /back moves a member while away in a siege, and a match death gives no /back. The siege's
        // own teleports bypass the engine (SiegeBukkit.teleport, cause PLUGIN).
        var siegeTeleports = net.knightsandkings.knk.paper.siege.SiegeTeleportRestriction.of(siegeService);
        registerTeleportRestriction(siegeTeleports);
        registerBackDeathExclusion(siegeTeleports.backDeathExclusion());

        siegeService.start();
        var siegeForRetry = siegeService;
        siegeStartupWork.register("siege config and title brackets", onMainThread(siegeForRetry::retryStartup));
        getLogger().info("Siege runtime initialized");
    }

    /**
     * Siege shop L1 (PandiO/knk-workspace#866): the siege points service as a match observer (before the scoreboard
     * presenter, so a member's first board already has their line), its damage listener for assists and the result
     * totals. Called from {@link #initializeSiege()} only with {@code siege.points.enabled}.
     */
    private net.knightsandkings.knk.paper.siege.points.SiegePointsService initializeSiegePoints() {
        var siege = siegeService;
        var points = new net.knightsandkings.knk.paper.siege.points.SiegePointsService(getLogger(), siege::runningMatchOf,
            statisticsService != null ? statisticsService::afkSince : null,
            telemetryEmitter != null ? new net.knightsandkings.knk.paper.siege.points.SiegePointsTelemetry(telemetryEmitter) : null);
        siege.addObserver(points);
        siege.setResultExtras(points::withTotals);
        getServer().getPluginManager().registerEvents(
            new net.knightsandkings.knk.paper.siege.points.SiegePointsDamageListener(points), this);
        getLogger().info("Siege points enabled (siege.points.enabled)");
        return points;
    }

    /**
     * Siege shop L3 (PandiO/knk-workspace#868): the shop as a match observer (after the siege points service, so a
     * match's balance exists when its shop opens), the blueprint items it sells, its menu and its telemetry. Called
     * from {@link #initializeSiege()} only with {@code siege.shop.enabled} and siege points on.
     */
    private net.knightsandkings.knk.paper.siege.shop.SiegeShopService initializeSiegeShop(
            net.knightsandkings.knk.paper.siege.points.SiegePointsService points) {
        var siege = siegeService;
        var blueprints = itemBlueprintsDataAccess;
        var materials = minecraftMaterialRefsDataAccess;
        var assembler = new net.knightsandkings.knk.paper.item.BlueprintItemAssembler(
            new net.knightsandkings.knk.api.impl.enchantment.LocalEnchantmentRepositoryImpl());
        net.knightsandkings.knk.paper.siege.shop.SiegeShopService.ItemSource items = blueprintId -> blueprints == null
            ? java.util.concurrent.CompletableFuture.completedFuture(null)
            : blueprints.getByIdAsync(blueprintId).thenCompose(result -> {
                var blueprint = result == null ? null : result.value().orElse(null);
                if (blueprint == null) return java.util.concurrent.CompletableFuture.completedFuture(null);
                return net.knightsandkings.knk.paper.kit.KitGrantPlacer.resolveMaterialNamespaceKey(blueprint, materials)
                    .thenApply(key -> key == null || key.isBlank() ? null
                        : assembler.assembleDefaults(blueprint, key, java.util.Map.of(), 1).itemStack());
            });
        var shop = new net.knightsandkings.knk.paper.siege.shop.SiegeShopService(
            getLogger(), apiClient.getSiegeShopApi(), siege::runningMatchOf, points::economyOf,
            uuid -> siege.cachedUser(uuid).map(net.knightsandkings.knk.core.domain.users.UserSummary::id).orElse(null),
            org.bukkit.Bukkit::getPlayer, items,
            net.knightsandkings.knk.paper.siege.weapons.SiegeWeaponsSettings.from(getConfig()).enabled(),
            telemetryEmitter != null ? new net.knightsandkings.knk.paper.siege.shop.SiegeShopTelemetry(telemetryEmitter) : null,
            task -> getServer().getScheduler().runTask(this, task),
            (ticks, task) -> getServer().getScheduler().runTaskLater(this, task, ticks),
            System::currentTimeMillis);
        var menus = menuService;
        if (menus != null) {
            shop.setMenus(player -> {
                String key = net.knightsandkings.knk.core.siege.shop.ShopMenuIds.MENU_SHOP;
                if (!menus.isMenuAvailable(key)) {
                    menus.requestValidation(key);
                    return false;
                }
                menus.openMenu(player, key, net.knightsandkings.knk.core.menu.MenuContextParams.EMPTY);
                return true;
            });
        }
        siege.addObserver(shop);
        getLogger().info("Siege shop enabled (siege.shop.enabled)");
        return shop;
    }

    /**
     * PandiO/knk-workspace#31: the siege's startup steps that failed at start run again once the API is back, also with
     * {@code realtime.enabled: false}: on any connectivity transition into UP (UNKNOWN to UP included) and on a fallback
     * retry (30 s, 1 min, 2 min, then every 5 min while something is pending and the API is not DOWN). The realtime
     * reconnect goes through the same runner. Nothing to do when every step got through at startup.
     */
    private void initializeSiegeStartupRetry() {
        if (siegeService == null) {
            return; // the siege did not start: no steps registered
        }
        var monitor = apiConnectivityMonitor;
        siegeStartupRetry = new net.knightsandkings.knk.core.realtime.StartupWorkRetry(
            siegeStartupWork,
            () -> monitor == null
                ? net.knightsandkings.knk.core.connectivity.ApiConnectivityState.UNKNOWN
                : monitor.connectivity().state(),
            (delay, task) -> {
                if (isEnabled()) {
                    getServer().getScheduler().runTaskLater(this, task, Math.max(1L, delay.toMillis() / 50L));
                }
            },
            net.knightsandkings.knk.core.realtime.StartupWorkRetry.DEFAULT_DELAYS,
            "[Siege] Startup work",
            getLogger());
        getServer().getPluginManager().registerEvents(
            new net.knightsandkings.knk.paper.connectivity.StartupWorkRetryListener(siegeStartupRetry), this);
        siegeStartupRetry.start();
    }

    public SiegeService getSiegeService() {
        return siegeService;
    }

    /** The siege gate controller (read-only use: locked gates, non-member carry rule); null when siege or gates didn't start. */
    public net.knightsandkings.knk.paper.siege.SiegeGateController getSiegeGates() {
        return siegeGates;
    }

    /**
     * Loads the grade table into {@link GradeCatalog} now and every {@code enchant-books.grade-cap.grade-refresh-minutes}
     * (KNG-6, docs/specs/items/GRADE_DROPCHANCE.md §4). Until the first load succeeds the catalog answers with
     * the seeded defaults, so the enchant-book cap never waits on the API.
     */
    private void startGradeCatalogRefresh() {
        int minutes = Math.max(1, getConfig().getInt("enchant-books.grade-cap.grade-refresh-minutes", 10));
        long ticks = minutes * 60L * 20L;
        // S3 (#182): EntityChanged(Grade) re-reads at once; while connected this timer runs ×multiplier less often.
        Runnable throttled = fallbackPolling.throttle(this::refreshGradeCatalog);
        boolean[] first = {true};
        getServer().getScheduler().runTaskTimerAsynchronously(this, () -> {
            if (first[0]) {
                first[0] = false;
                refreshGradeCatalog();
            } else {
                throttled.run();
            }
        }, 0L, ticks);
    }

    private void refreshGradeCatalog() {
        gradesDataAccess.listAsync(1, 100).whenComplete((page, error) -> {
            if (error != null || page == null || page.items() == null) {
                getLogger().warning("Grade table refresh failed; keeping the previous/default enchant-book caps"
                        + (error != null ? ": " + error.getMessage() : ""));
                return;
            }
            boolean first = !GradeCatalog.getInstance().isLoaded();
            GradeCatalog.getInstance().replace(page.items());
            if (first) {
                getLogger().info("Grade table loaded (" + page.items().size() + " grades) for the enchant-book level cap");
            }
        });
    }

    private void initializeEnchantmentRuntime(CombatSafezoneCheck safezones) {
        // The gates start after the enchantments: chaos / flash_chaos read the gate seam when they go off.
        // PandiO/knk-workspace#193: abilities and /ce honour rank grants as well as Bukkit/op.
        EnchantmentBootstrap bootstrap = new EnchantmentBootstrap(this, safezones, () -> gateAreaDamage,
            new net.knightsandkings.knk.paper.enchantment.EnchantmentPermissions(commandPermissions()));
        this.enchantmentRuntime = bootstrap.initialize();
        // #169: the board owners (ScoreboardUtil, the siege boards) go through a running name-tag blackout.
        net.knightsandkings.knk.paper.utils.ViewerScoreboards.setOverlay(enchantmentRuntime.nameTagBlackout());
        // #170: effect boss bars count down every 5 ticks; #169: blackouts end on time, mirrors follow each second.
        getServer().getScheduler().runTaskTimer(this, enchantmentRuntime.effectBossBars()::tick, 5L, 5L);
        getServer().getScheduler().runTaskTimer(this, enchantmentRuntime.nameTagBlackout()::tick, 20L, 20L);
        // #211: the invisible ability users' equipment mask is sent again every 10 ticks as a safety net.
        getServer().getScheduler().runTaskTimer(this, enchantmentRuntime.invisibleEquipment()::tick, 10L, 10L);
        if (freezeFlightGuard != null) {
            var guard = freezeFlightGuard;
            var source = net.knightsandkings.knk.core.freeze.FreezeFlightLedger.Source.ENCHANTMENT;
            enchantmentRuntime.frozenPlayerTracker().setPlayerFreezeHook(
                new net.knightsandkings.knk.paper.enchantment.FrozenPlayerTracker.PlayerFreezeHook() {
                    @Override
                    public void frozen(java.util.UUID playerId) {
                        guard.frozen(playerId, source);
                    }

                    @Override
                    public void released(java.util.UUID playerId) {
                        guard.released(playerId, source);
                    }
                });
        }
        startEnchantmentTuningRefresh();
    }

    /**
     * PandiO/knk-workspace#151: the admin-set combat values of the custom enchantments, now and every
     * {@code custom-enchantments.tuning-refresh-minutes}, and on /ce reload. Until the first load the built-in values apply.
     */
    private void startEnchantmentTuningRefresh() {
        if (enchantmentDefinitionsQueryApi == null || enchantmentRuntime == null) {
            getLogger().warning("No enchantment definitions API: custom enchantments use their built-in combat values");
            return;
        }
        var refresh = new net.knightsandkings.knk.paper.enchantment.EnchantmentTuningRefresh(
            enchantmentDefinitionsQueryApi::listCombatValues,
            net.knightsandkings.knk.core.domain.enchantment.EnchantmentTuningTable.getInstance(),
            getLogger());
        enchantmentRuntime.commandHandler().setReloadHook(refresh::refresh);
        int minutes = Math.max(1, getConfig().getInt("custom-enchantments.tuning-refresh-minutes", 5));
        long ticks = minutes * 60L * 20L;
        getServer().getScheduler().runTaskTimerAsynchronously(this, () -> refresh.refresh(), 0L, ticks);
    }

    private AuthProvider createAuthProvider(KnkConfig.AuthConfig authConfig) {
        String type = authConfig.type().toLowerCase();
        return switch (type) {
            case "bearer" -> {
                getLogger().info("Using Bearer token authentication");
                yield new BearerAuthProvider(authConfig.bearerToken());
            }
            case "apikey" -> {
                getLogger().info("Using API Key authentication");
                yield new ApiKeyAuthProvider(authConfig.apiKey(), authConfig.apiKeyHeader());
            }
            default -> {
                // KNG-22: the API refuses unauthenticated game-server calls to its protected
                // routes (balances, salary, kits, presence...) unless it runs in Development
                // with Security:AllowUnauthenticatedPluginCalls on.
                getLogger().warning("api.auth.type is '" + authConfig.type() + "': knk-web-api will refuse this server's "
                    + "balance, salary, kit, presence and staff calls (401). Set api.auth.type: apikey and api.auth.api-key "
                    + "to the API's Security:PluginApiKey.");
                yield new NoAuthProvider();
            }
        };
    }
}
