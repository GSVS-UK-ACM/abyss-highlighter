package com.abysshighlighter;

import com.google.inject.Provides;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.DecorativeObject;
import net.runelite.api.GameState;
import net.runelite.api.Tile;
import net.runelite.api.WorldView;
import net.runelite.api.events.DecorativeObjectDespawned;
import net.runelite.api.events.DecorativeObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "Abyss Rift Rune Highlighter",
	description = "Shows the matching rune icon and name above every rift in the Abyss",
	tags = {"abyss", "rift", "rune", "runecraft", "runecrafting", "highlight", "overlay"}
)
public class AbyssRiftRuneHighlighterPlugin extends Plugin
{
	private final Set<DecorativeObject> trackedAbyssRifts = new HashSet<>();
	private final Set<DecorativeObject> trackedAbyssRiftsView = Collections.unmodifiableSet(trackedAbyssRifts);
	private volatile long startupGeneration;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private AbyssRiftRuneHighlighterOverlay overlay;

	@Provides
	AbyssRiftRuneHighlighterConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(AbyssRiftRuneHighlighterConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
		long generation = ++startupGeneration;
		clientThread.invokeLater(() ->
		{
			// A queued scan must not restore tracking after disable or a later enable cycle.
			if (generation == startupGeneration)
			{
				populateLoadedScene();
			}
		});
	}

	@Override
	protected void shutDown()
	{
		++startupGeneration;
		overlayManager.remove(overlay);
		overlay.clearCaches();
		trackedAbyssRifts.clear();
	}

	@Subscribe
	public void onDecorativeObjectSpawned(DecorativeObjectSpawned event)
	{
		trackRift(event.getDecorativeObject());
	}

	@Subscribe
	public void onDecorativeObjectDespawned(DecorativeObjectDespawned event)
	{
		trackedAbyssRifts.remove(event.getDecorativeObject());
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOADING || state == GameState.HOPPING || state == GameState.LOGIN_SCREEN)
		{
			trackedAbyssRifts.clear();
		}
	}

	Set<DecorativeObject> getTrackedAbyssRifts()
	{
		return trackedAbyssRiftsView;
	}

	/**
	 * Seeds objects whose spawn events happened before enable. Runs once on the client
	 * thread; subsequent scene changes remain event-driven rather than scanning per frame.
	 */
	private void populateLoadedScene()
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		WorldView worldView = client.getTopLevelWorldView();
		if (worldView == null || worldView.getScene() == null)
		{
			return;
		}

		for (Tile[][] plane : worldView.getScene().getTiles())
		{
			for (Tile[] column : plane)
			{
				for (Tile tile : column)
				{
					if (tile != null)
					{
						trackRift(tile.getDecorativeObject());
					}
				}
			}
		}
	}

	private void trackRift(DecorativeObject object)
	{
		if (object != null && AbyssRiftRune.fromObjectId(object.getId()) != null)
		{
			// Scan results and spawn events share the set so the same object is tracked once.
			trackedAbyssRifts.add(object);
		}
	}
}
