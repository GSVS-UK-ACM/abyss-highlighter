package com.abysshighlighter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.DecorativeObject;
import net.runelite.api.GameState;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.WorldView;
import net.runelite.api.events.DecorativeObjectDespawned;
import net.runelite.api.events.DecorativeObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.ui.overlay.OverlayManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AbyssRiftRuneTrackingTest
{
	@Mock
	private Client client;

	@Mock
	private ClientThread clientThread;

	@Mock
	private OverlayManager overlayManager;

	@Mock
	private AbyssRiftRuneHighlighterOverlay overlay;

	@InjectMocks
	private AbyssRiftRuneHighlighterPlugin plugin;

	private final List<Runnable> pendingScans = new ArrayList<>();

	@Before
	public void captureClientThreadWork()
	{
		doAnswer(invocation ->
		{
			pendingScans.add(invocation.getArgument(0));
			return null;
		}).when(clientThread).invokeLater(any(Runnable.class));
	}

	@Test
	public void enablingInsideLoadedSceneFindsAllRiftsWithoutSpawnEvents()
	{
		Tile[][][] tiles = new Tile[4][8][8];
		Set<DecorativeObject> expected = new HashSet<>();
		int index = 0;
		for (AbyssRiftRune rune : AbyssRiftRune.values())
		{
			DecorativeObject object = object(rune.getObjectId());
			expected.add(object);
			tiles[index % 4][index / 4][0] = tile(object);
			++index;
		}
		// Loaded scenes contain empty tiles, non-decorative tiles and unrelated objects.
		tiles[0][7][0] = tile(null);
		tiles[0][7][1] = tile(object(-1));
		loadedScene(tiles);

		plugin.startUp();
		verify(overlayManager).add(overlay);
		assertTrue(plugin.getTrackedAbyssRifts().isEmpty());
		verifyNoInteractions(client);
		assertEquals(1, pendingScans.size());
		pendingScans.get(0).run();

		assertEquals(expected, plugin.getTrackedAbyssRifts());
	}

	@Test
	public void scanAndRepeatedSpawnEventsTrackEachObjectOnce()
	{
		DecorativeObject rift = object(AbyssRiftRune.AIR.getObjectId());
		loadedScene(new Tile[][][]{{{tile(rift), tile(rift)}}});
		plugin.startUp();
		spawn(rift);
		pendingScans.get(0).run();
		spawn(rift);
		spawn(rift);

		assertEquals(Set.of(rift), plugin.getTrackedAbyssRifts());
	}

	@Test
	public void despawnRemovesRiftDiscoveredByStartupScan()
	{
		DecorativeObject rift = object(AbyssRiftRune.LAW.getObjectId());
		loadedScene(new Tile[][][]{{{tile(rift)}}});
		plugin.startUp();
		pendingScans.get(0).run();
		DecorativeObjectDespawned event = new DecorativeObjectDespawned();
		event.setDecorativeObject(rift);
		plugin.onDecorativeObjectDespawned(event);

		assertTrue(plugin.getTrackedAbyssRifts().isEmpty());
	}

	@Test
	public void sceneTransitionsClearSeededRiftsAndNewSpawnsStillWork()
	{
		DecorativeObject rift = object(AbyssRiftRune.CHAOS.getObjectId());
		loadedScene(new Tile[][][]{{{tile(rift)}}});
		plugin.startUp();
		pendingScans.get(0).run();
		for (GameState state : new GameState[]{GameState.LOADING, GameState.HOPPING, GameState.LOGIN_SCREEN})
		{
			assertFalse(plugin.getTrackedAbyssRifts().isEmpty());
			changeState(state);
			assertTrue(plugin.getTrackedAbyssRifts().isEmpty());
			spawn(rift);
		}
		assertEquals(Set.of(rift), plugin.getTrackedAbyssRifts());
		assertEquals(1, pendingScans.size());
	}

	@Test
	public void loggedInEventDoesNotDiscardSeededRifts()
	{
		DecorativeObject rift = object(AbyssRiftRune.MIND.getObjectId());
		loadedScene(new Tile[][][]{{{tile(rift)}}});
		plugin.startUp();
		pendingScans.get(0).run();
		changeState(GameState.LOGGED_IN);

		assertEquals(Set.of(rift), plugin.getTrackedAbyssRifts());
	}

	@Test
	public void shutdownClearsTrackingOverlayAndCaches()
	{
		DecorativeObject rift = object(AbyssRiftRune.AIR.getObjectId());
		loadedScene(new Tile[][][]{{{tile(rift)}}});
		plugin.startUp();
		pendingScans.get(0).run();
		plugin.shutDown();

		assertTrue(plugin.getTrackedAbyssRifts().isEmpty());
		verify(overlayManager).remove(overlay);
		verify(overlay).clearCaches();
	}

	@Test
	public void disablingBeforeQueuedScanPreventsRepopulation()
	{
		plugin.startUp();
		plugin.shutDown();
		pendingScans.get(0).run();

		assertTrue(plugin.getTrackedAbyssRifts().isEmpty());
		verifyNoInteractions(client);
	}

	@Test
	public void rapidReenableIgnoresOldScanAndSeedsCurrentScene()
	{
		DecorativeObject rift = object(AbyssRiftRune.NATURE.getObjectId());
		loadedScene(new Tile[][][]{{{tile(rift)}}});
		plugin.startUp();
		plugin.shutDown();
		plugin.startUp();
		pendingScans.get(0).run();
		assertTrue(plugin.getTrackedAbyssRifts().isEmpty());
		verifyNoInteractions(client);
		pendingScans.get(1).run();

		assertEquals(Set.of(rift), plugin.getTrackedAbyssRifts());
	}

	@Test
	public void enablingBeforeLoginDoesNotReadUnloadedScene()
	{
		when(client.getGameState()).thenReturn(GameState.LOGIN_SCREEN);
		plugin.startUp();
		pendingScans.get(0).run();
		assertTrue(plugin.getTrackedAbyssRifts().isEmpty());
		// Normal spawn events on login still populate tracking without another scan.
		DecorativeObject rift = object(AbyssRiftRune.BODY.getObjectId());
		spawn(rift);
		assertEquals(Set.of(rift), plugin.getTrackedAbyssRifts());
	}

	@Test
	public void loadingBetweenEnableAndScanSkipsTheOldScene()
	{
		when(client.getGameState()).thenReturn(GameState.LOADING);
		plugin.startUp();
		changeState(GameState.LOADING);
		pendingScans.get(0).run();

		assertTrue(plugin.getTrackedAbyssRifts().isEmpty());
	}

	@Test
	public void absentWorldViewIsSafe()
	{
		when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
		plugin.startUp();
		pendingScans.get(0).run();

		assertTrue(plugin.getTrackedAbyssRifts().isEmpty());
	}

	@Test
	public void absentSceneIsSafe()
	{
		when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
		WorldView worldView = mock(WorldView.class);
		when(client.getTopLevelWorldView()).thenReturn(worldView);
		plugin.startUp();
		pendingScans.get(0).run();

		assertTrue(plugin.getTrackedAbyssRifts().isEmpty());
	}

	private void loadedScene(Tile[][][] tiles)
	{
		WorldView worldView = mock(WorldView.class);
		Scene scene = mock(Scene.class);
		when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
		when(client.getTopLevelWorldView()).thenReturn(worldView);
		when(worldView.getScene()).thenReturn(scene);
		when(scene.getTiles()).thenReturn(tiles);
	}

	private static DecorativeObject object(int id)
	{
		DecorativeObject object = mock(DecorativeObject.class);
		when(object.getId()).thenReturn(id);
		return object;
	}

	private static Tile tile(DecorativeObject object)
	{
		Tile tile = mock(Tile.class);
		when(tile.getDecorativeObject()).thenReturn(object);
		return tile;
	}

	private void spawn(DecorativeObject object)
	{
		DecorativeObjectSpawned event = new DecorativeObjectSpawned();
		event.setDecorativeObject(object);
		plugin.onDecorativeObjectSpawned(event);
	}

	private void changeState(GameState state)
	{
		GameStateChanged event = new GameStateChanged();
		event.setGameState(state);
		plugin.onGameStateChanged(event);
	}
}
