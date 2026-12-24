package com.wildylapguide;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.inject.Provides;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ItemContainer;
import net.runelite.api.MenuAction;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.TileObject;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.DecorativeObjectDespawned;
import net.runelite.api.events.DecorativeObjectSpawned;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.GroundObjectDespawned;
import net.runelite.api.events.GroundObjectSpawned;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.StatChanged;
import net.runelite.api.events.WallObjectDespawned;
import net.runelite.api.events.WallObjectSpawned;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

@PluginDescriptor(
	name = "Wildy Lap Guide",
	description = "Highlights your next step on the Wilderness Agility Course and tracks dispenser loot",
	tags = {"wilderness", "wildy", "agility", "course", "dispenser", "loot", "obstacle", "lap"}
)
public class WildyLapGuidePlugin extends Plugin
{
	private static final String LOOT_KEY = "loot";
	private static final int COURSE_REGION = 11837;
	private static final int FEE = 150_000;
	private static final int NEAR_DISTANCE = 2;
	/** Both pipe ends share an id, but only the southern one can be entered. */
	private static final int PIPE_MIDDLE_Y = 3943;

	/** Everything the dispenser can hand out, by the name used in chat. */
	private static final Map<String, Integer> REWARDS = Map.ofEntries(
		Map.entry("Blighted anglerfish", ItemID.BLIGHTED_ANGLERFISH),
		Map.entry("Blighted manta ray", ItemID.BLIGHTED_MANTARAY),
		Map.entry("Blighted karambwan", ItemID.BLIGHTED_KARAMBWAN),
		Map.entry("Blighted super restore(4)", ItemID.BLIGHTED_4DOSE2RESTORE),
		Map.entry("Steel platebody", ItemID.STEEL_PLATEBODY),
		Map.entry("Mithril chainbody", ItemID.MITHRIL_CHAINBODY),
		Map.entry("Mithril platelegs", ItemID.MITHRIL_PLATELEGS),
		Map.entry("Mithril plateskirt", ItemID.MITHRIL_PLATESKIRT),
		Map.entry("Adamant full helm", ItemID.ADAMANT_FULL_HELM),
		Map.entry("Adamant platebody", ItemID.ADAMANT_PLATEBODY),
		Map.entry("Adamant platelegs", ItemID.ADAMANT_PLATELEGS),
		Map.entry("Rune med helm", ItemID.RUNE_MED_HELM),
		Map.entry("Rune chainbody", ItemID.RUNE_CHAINBODY),
		Map.entry("Rune kiteshield", ItemID.RUNE_KITESHIELD)
	);

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private WildyLapGuideConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ItemManager itemManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ObstacleOverlay obstacleOverlay;

	@Inject
	private LapBoxOverlay lapBoxOverlay;

	@Inject
	private Gson gson;

	private final Map<CourseStep, Set<TileObject>> objects = new EnumMap<>(CourseStep.class);
	private final Set<TileObject> ladders = new HashSet<>();

	private LapTracker tracker = new LapTracker(true);
	private LootLog sessionLoot = new LootLog();
	private LootLog allTimeLoot = new LootLog();
	private int lastAgilityXp = -1;
	private int lastCoins = -1;
	private boolean loggedIn;
	private String profileKey;

	private LootPanel panel;
	private NavigationButton navigationButton;

	@Provides
	WildyLapGuideConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(WildyLapGuideConfig.class);
	}

	@Override
	protected void startUp()
	{
		tracker = new LapTracker(config.useDispenser());
		sessionLoot = new LootLog();
		lastAgilityXp = -1;
		lastCoins = -1;

		panel = new LootPanel(itemManager,
			() -> clientThread.invokeLater(this::resetSession),
			() -> clientThread.invokeLater(this::resetAllTime));
		navigationButton = NavigationButton.builder()
			.tooltip("Wildy Lap Guide")
			.icon(ImageUtil.loadImageResource(getClass(), "panel_icon.png"))
			.priority(8)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navigationButton);
		overlayManager.add(obstacleOverlay);
		overlayManager.add(lapBoxOverlay);

		clientThread.invokeLater(() ->
		{
			profileKey = configManager.getRSProfileKey();
			loadLoot();
			loggedIn = client.getGameState() == GameState.LOGGED_IN;
			if (loggedIn)
			{
				lastAgilityXp = client.getSkillExperience(Skill.AGILITY);
				// Objects already in the scene will not spawn again by themselves, so reload it.
				client.setGameState(GameState.LOADING);
			}
		});
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(obstacleOverlay);
		overlayManager.remove(lapBoxOverlay);
		clientToolbar.removeNavigation(navigationButton);
		objects.clear();
		ladders.clear();
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return;
		}
		WorldPoint location = player.getWorldLocation();
		tracker.onTick(location.getX(), location.getY(), location.getPlane(), isNear(location, tracker.getNext()));
	}

	private boolean isNear(WorldPoint location, CourseStep step)
	{
		return step != null && getObjects(step).stream()
			.anyMatch(object -> object.getWorldLocation().distanceTo(location) <= NEAR_DISTANCE);
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		if (!isObjectAction(event.getMenuAction()))
		{
			return;
		}
		CourseStep step = CourseStep.forObject(event.getId());
		if (step == null)
		{
			return;
		}
		if (step == CourseStep.DISPENSER)
		{
			if ("Redeem".equalsIgnoreCase(event.getMenuOption()))
			{
				tracker.onRedeemClicked();
				return;
			}
			if ("Pay".equalsIgnoreCase(event.getMenuOption()))
			{
				return;
			}
		}
		tracker.onClick(step);
	}

	private static boolean isObjectAction(MenuAction action)
	{
		switch (action)
		{
			case GAME_OBJECT_FIRST_OPTION:
			case GAME_OBJECT_SECOND_OPTION:
			case GAME_OBJECT_THIRD_OPTION:
			case GAME_OBJECT_FOURTH_OPTION:
			case GAME_OBJECT_FIFTH_OPTION:
				return true;
			default:
				return false;
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		if (event.getSkill() != Skill.AGILITY)
		{
			return;
		}
		int previous = lastAgilityXp;
		lastAgilityXp = event.getXp();
		// Boosts and drains also fire this event, without changing the xp.
		if (previous >= 0 && lastAgilityXp > previous)
		{
			tracker.onAgilityXp();
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		ChatMessageType type = event.getType();
		if (type != ChatMessageType.GAMEMESSAGE && type != ChatMessageType.SPAM && type != ChatMessageType.MESBOX)
		{
			return;
		}

		String message = event.getMessage();
		int streak = CourseMessages.streak(message);
		if (streak >= 0)
		{
			tracker.onStreakMessage(streak);
		}
		else if (CourseMessages.isLapCount(message))
		{
			tracker.onLapMessage();
		}
		else if (CourseMessages.isStoneFail(message))
		{
			tracker.onFail();
		}
		else if (CourseMessages.isDispenserReply(message))
		{
			tracker.onDispenserReply();
			if (type != ChatMessageType.MESBOX)
			{
				addLoot(CourseMessages.loot(message));
			}
		}
	}

	private void addLoot(Map<String, Integer> loot)
	{
		if (loot.isEmpty())
		{
			return;
		}
		sessionLoot.rewards++;
		allTimeLoot.rewards++;
		loot.forEach((name, quantity) ->
		{
			int itemId = REWARDS.getOrDefault(name, -1);
			long ge = itemId < 0 ? 0 : (long) itemManager.getItemPrice(itemId) * quantity;
			long alch = itemId < 0 ? 0 : (long) itemManager.getItemComposition(itemId).getHaPrice() * quantity;
			sessionLoot.add(name, itemId, quantity, ge, alch);
			allTimeLoot.add(name, itemId, quantity, ge, alch);
		});
		saveLoot();
		updatePanel();
	}

	/** The fee has no reliable message, but it is the only thing here that takes exactly 150,000 coins. */
	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() != InventoryID.INV)
		{
			return;
		}
		ItemContainer inventory = event.getItemContainer();
		int previous = lastCoins;
		lastCoins = inventory.count(ItemID.COINS);

		Player player = client.getLocalPlayer();
		if (previous >= 0 && previous - lastCoins == FEE
			&& player != null && player.getWorldLocation().getRegionID() == COURSE_REGION)
		{
			sessionLoot.feesPaid += FEE;
			allTimeLoot.feesPaid += FEE;
			saveLoot();
			updatePanel();
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		switch (event.getGameState())
		{
			case LOADING:
				objects.clear();
				ladders.clear();
				break;
			case LOGGED_IN:
				loggedIn = true;
				break;
			case HOPPING:
			case LOGIN_SCREEN:
				if (loggedIn)
				{
					loggedIn = false;
					tracker.onLogout();
				}
				lastAgilityXp = -1;
				lastCoins = -1;
				objects.clear();
				ladders.clear();
				break;
			default:
				break;
		}
	}

	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		String key = event.getNewProfile();
		// Logging out reports no profile, and logging back in reports the same one again. Neither is a new account.
		if (key == null || key.equals(profileKey))
		{
			return;
		}

		boolean firstProfile = profileKey == null;
		profileKey = key;
		if (firstProfile && allTimeLoot.rewards + allTimeLoot.feesPaid > 0)
		{
			// The profile was created by saving the loot already in memory, so keep it.
			return;
		}
		tracker = new LapTracker(config.useDispenser());
		sessionLoot = new LootLog();
		loadLoot();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!WildyLapGuideConfig.GROUP.equals(event.getGroup()) || LOOT_KEY.equals(event.getKey()))
		{
			return;
		}
		clientThread.invokeLater(() ->
		{
			if (WildyLapGuideConfig.USE_DISPENSER.equals(event.getKey()))
			{
				tracker.setUseDispenser(config.useDispenser());
			}
			updatePanel();
		});
	}

	private void onSpawned(TileObject object)
	{
		int id = object.getId();
		if (id == ObjectID.LADDER_FROM_CELLAR)
		{
			WorldPoint point = object.getWorldLocation();
			if (CourseArea.at(point.getX(), point.getY(), point.getPlane()) == CourseArea.DUNGEON)
			{
				ladders.add(object);
			}
			return;
		}

		CourseStep step = CourseStep.forObject(id);
		if (step == null || (step == CourseStep.PIPE && object.getWorldLocation().getY() > PIPE_MIDDLE_Y))
		{
			return;
		}
		objects.computeIfAbsent(step, k -> new HashSet<>()).add(object);
	}

	private void onDespawned(TileObject object)
	{
		ladders.remove(object);
		objects.values().forEach(set -> set.remove(object));
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		onSpawned(event.getGameObject());
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		onDespawned(event.getGameObject());
	}

	@Subscribe
	public void onGroundObjectSpawned(GroundObjectSpawned event)
	{
		onSpawned(event.getGroundObject());
	}

	@Subscribe
	public void onGroundObjectDespawned(GroundObjectDespawned event)
	{
		onDespawned(event.getGroundObject());
	}

	@Subscribe
	public void onWallObjectSpawned(WallObjectSpawned event)
	{
		onSpawned(event.getWallObject());
	}

	@Subscribe
	public void onWallObjectDespawned(WallObjectDespawned event)
	{
		onDespawned(event.getWallObject());
	}

	@Subscribe
	public void onDecorativeObjectSpawned(DecorativeObjectSpawned event)
	{
		onSpawned(event.getDecorativeObject());
	}

	@Subscribe
	public void onDecorativeObjectDespawned(DecorativeObjectDespawned event)
	{
		onDespawned(event.getDecorativeObject());
	}

	private void resetSession()
	{
		tracker.resetSession();
		sessionLoot = new LootLog();
		updatePanel();
	}

	private void resetAllTime()
	{
		allTimeLoot = new LootLog();
		saveLoot();
		updatePanel();
	}

	private void loadLoot()
	{
		LootLog loaded = null;
		String json = configManager.getRSProfileConfiguration(WildyLapGuideConfig.GROUP, LOOT_KEY);
		if (json != null)
		{
			try
			{
				loaded = gson.fromJson(json, LootLog.class);
			}
			catch (JsonSyntaxException ignored)
			{
				// Unreadable save: start over rather than fail to load the plugin.
			}
		}
		allTimeLoot = loaded == null || loaded.items == null ? new LootLog() : loaded;
		updatePanel();
	}

	private void saveLoot()
	{
		configManager.setRSProfileConfiguration(WildyLapGuideConfig.GROUP, LOOT_KEY, gson.toJson(allTimeLoot));
	}

	private void updatePanel()
	{
		LootValue type = config.lootValue();
		LootPanel.Snapshot session = new LootPanel.Snapshot(sessionLoot, type, profit(sessionLoot),
			tracker.perHour(profit(sessionLoot)));
		LootPanel.Snapshot allTime = new LootPanel.Snapshot(allTimeLoot, type, profit(allTimeLoot), null);
		LootPanel target = panel;
		SwingUtilities.invokeLater(() -> target.update(session, allTime));
	}

	long profit(LootLog log)
	{
		return log.value(config.lootValue()) - (config.includeFee() ? log.feesPaid : 0);
	}

	LapTracker getTracker()
	{
		return tracker;
	}

	LootLog getSessionLoot()
	{
		return sessionLoot;
	}

	Collection<TileObject> getObjects(CourseStep step)
	{
		return objects.getOrDefault(step, Collections.emptySet());
	}

	Collection<TileObject> getLadders()
	{
		return ladders;
	}
}
