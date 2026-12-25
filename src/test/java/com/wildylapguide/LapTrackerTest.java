package com.wildylapguide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import com.google.gson.Gson;
import java.util.Map;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

public class LapTrackerTest
{
	private final LapTracker tracker = new LapTracker(true);
	private int wiggle;

	/** Moves slightly each tick so the player never counts as idle. */
	private void ticks(int count, int x, int y, boolean near)
	{
		for (int i = 0; i < count; i++)
		{
			tracker.onTick(x + (wiggle++ % 2), y, 0, near);
		}
	}

	private void obstacle(CourseStep step)
	{
		tracker.onClick(step);
		tracker.onAgilityXp();
	}

	private void upTo(CourseStep target)
	{
		ticks(1, 3003, 3935, false);
		tracker.onClick(CourseStep.DISPENSER);
		tracker.onDispenserReply();
		for (int i = 1; i < target.ordinal(); i++)
		{
			obstacle(CourseStep.values()[i]);
		}
		assertEquals(target, tracker.getNext());
	}

	@Test
	public void objectIdsMatchTheWiki()
	{
		int[] ids = {53224, 23137, 23132, 23556, 23542, 23640};
		for (int i = 0; i < ids.length; i++)
		{
			assertEquals(ids[i], CourseStep.values()[i].objectId);
		}
	}

	@Test
	public void fullLapReturnsToDispenserAndCountsOnce()
	{
		upTo(CourseStep.ROCKS);
		obstacle(CourseStep.ROCKS);
		tracker.onLapMessage();
		tracker.onStreakMessage(7);
		assertEquals(CourseStep.DISPENSER, tracker.getNext());
		assertEquals(1, tracker.getSession().laps);
		assertEquals(7, tracker.getStreak());
	}

	@Test
	public void clickAloneDoesNotComplete()
	{
		upTo(CourseStep.ROPESWING);
		tracker.onClick(CourseStep.ROPESWING);
		ticks(2, 3004, 3952, true);
		assertEquals(CourseStep.ROPESWING, tracker.getNext());
		assertTrue(tracker.isCrossing());
		assertEquals(CourseStep.STEPPING_STONES, tracker.getHighlighted());
	}

	@Test
	public void earlyRocksClickDoesNotTakeTheLogXp()
	{
		upTo(CourseStep.LOG_BALANCE);
		tracker.onClick(CourseStep.LOG_BALANCE);
		tracker.onClick(CourseStep.ROCKS);
		tracker.onAgilityXp();
		assertEquals(CourseStep.ROCKS, tracker.getNext());
		tracker.onAgilityXp();
		assertEquals(CourseStep.DISPENSER, tracker.getNext());
	}

	@Test
	public void fallingIntoThePitKeepsTheObstacle()
	{
		upTo(CourseStep.LOG_BALANCE);
		tracker.onClick(CourseStep.LOG_BALANCE);
		ticks(3, 3000, 10345, false);
		assertEquals(CourseArea.DUNGEON, tracker.getArea());
		ticks(3, 3005, 3962, false);
		assertEquals(CourseStep.LOG_BALANCE, tracker.getNext());
		assertFalse(tracker.isCrossing());
	}

	private void fallOffTheRopeswing()
	{
		upTo(CourseStep.ROPESWING);
		tracker.onClick(CourseStep.ROPESWING);
		ticks(3, 3004, 10352, false);
		ticks(3, 3009, 3956, false);
		assertTrue(tracker.isWalkingBack());
		assertEquals(CourseStep.ROPESWING, tracker.getNext());
	}

	@Test
	public void ropeswingFallLeadsBackPastThePipe()
	{
		fallOffTheRopeswing();
		tracker.onNearPipeExit();
		assertFalse(tracker.isWalkingBack());
		obstacle(CourseStep.ROPESWING);
		assertEquals(CourseStep.STEPPING_STONES, tracker.getNext());
	}

	@Test
	public void clickingTheFarPipeEndIsNotAPipeAttempt()
	{
		fallOffTheRopeswing();
		tracker.onClick(CourseStep.PIPE);
		tracker.onClick(CourseStep.PIPE);
		assertTrue(tracker.isWalkingBack());
		tracker.onNearPipeExit();
		assertFalse(tracker.isWalkingBack());
		assertNull(tracker.onAgilityXp());
		obstacle(CourseStep.ROPESWING);
		assertEquals(CourseStep.STEPPING_STONES, tracker.getNext());
	}

	@Test
	public void otherFallsDoNotLeadBackToThePipe()
	{
		upTo(CourseStep.LOG_BALANCE);
		ticks(3, 3000, 10345, false);
		ticks(1, 3009, 3956, false);
		assertFalse(tracker.isWalkingBack());
	}

	@Test
	public void redeemingTicketsIsNotAnObstacle()
	{
		upTo(CourseStep.PIPE);
		tracker.onClick(CourseStep.PIPE);
		tracker.onRedeemClicked();
		tracker.onAgilityXp();
		assertEquals(CourseStep.PIPE, tracker.getNext());
	}

	@Test
	public void skippingTheDispenserStillTracks()
	{
		ticks(1, 3003, 3935, false);
		obstacle(CourseStep.PIPE);
		assertEquals(CourseStep.ROPESWING, tracker.getNext());
	}

	@Test
	public void dispenserMovesOnWithoutAReply()
	{
		ticks(1, 3003, 3935, false);
		tracker.onClick(CourseStep.DISPENSER);
		ticks(3, 3004, 3935, true);
		assertEquals(CourseStep.PIPE, tracker.getNext());
	}

	@Test
	public void incompleteLapRestartsAtThePipe()
	{
		upTo(CourseStep.ROPESWING);
		ticks(5, 2994, 3933, false);
		assertEquals(CourseStep.PIPE, tracker.getNext());
		assertEquals(0, tracker.getSession().laps);
	}

	@Test
	public void guessesFromPositionThenCorrects()
	{
		ticks(1, 3004, 3959, false);
		assertEquals(CourseStep.STEPPING_STONES, tracker.getNext());

		LapTracker middle = new LapTracker(true);
		middle.onTick(3002, 3948, 0, false);
		assertEquals(CourseStep.ROPESWING, middle.getNext());
		middle.onClick(CourseStep.LOG_BALANCE);
		middle.onAgilityXp();
		assertEquals(CourseStep.ROCKS, middle.getNext());
	}

	@Test
	public void leavingResets()
	{
		upTo(CourseStep.ROPESWING);
		tracker.onStreakMessage(20);
		ticks(3, 2998, 3915, false);
		assertNull(tracker.getNext());
		assertEquals(0, tracker.getStreak());
	}

	@Test
	public void logoutCostsTenStreak()
	{
		tracker.onStreakMessage(25);
		tracker.onLogout();
		assertEquals(15, tracker.getStreak());
	}

	@Test
	public void profitPerHourCountsOnlyTimeOnTheCourse()
	{
		ticks(99, 3003, 3935, false);
		assertEquals(0, tracker.getSession().perHour(1000));
		ticks(1, 3003, 3935, false);
		assertEquals(60_000, tracker.getSession().perHour(1000));
		ticks(500, 3100, 3500, false);
		assertEquals(60_000, tracker.getSession().perHour(1000));
		assertEquals(-60_000, tracker.getSession().perHour(-1000));
		tracker.setStats(new LapStats(), new LapStats());
		assertEquals(0, tracker.getSession().perHour(1000));
	}

	@Test
	public void turningTheDispenserOffKeepsTheSession()
	{
		upTo(CourseStep.ROCKS);
		obstacle(CourseStep.ROCKS);
		tracker.setUseDispenser(false);
		assertEquals(CourseStep.PIPE, tracker.getNext());
		assertEquals(1, tracker.getSession().laps);
	}

	@Test
	public void dispenserIsNotNextUntilTheRocksAreDone()
	{
		upTo(CourseStep.ROCKS);
		tracker.onClick(CourseStep.ROCKS);
		ticks(2, 2993, 3937, true);
		assertTrue(tracker.isCrossing());
		assertEquals(CourseStep.ROCKS, tracker.getNext());
		assertEquals(CourseStep.DISPENSER, tracker.getHighlighted());
		tracker.onAgilityXp();
		assertEquals(CourseStep.DISPENSER, tracker.getNext());
		assertFalse(tracker.isCrossing());
	}

	@Test
	public void xpReportsWhichObstacleItFinished()
	{
		upTo(CourseStep.LOG_BALANCE);
		assertNull(tracker.onAgilityXp());
		tracker.onClick(CourseStep.LOG_BALANCE);
		assertEquals(CourseStep.LOG_BALANCE, tracker.onAgilityXp());
	}

	@Test
	public void landingTilesLearnOnlyNearbyFinishes()
	{
		LandingTiles tiles = new LandingTiles();
		WorldPoint seen = new WorldPoint(3005, 3959, 0);
		tiles.learn(CourseStep.ROPESWING, seen);
		assertEquals(seen, tiles.of(CourseStep.ROPESWING));
		tiles.learn(CourseStep.ROPESWING, new WorldPoint(2999, 3960, 0));
		assertEquals(seen, tiles.of(CourseStep.ROPESWING));
		assertNull(tiles.of(CourseStep.DISPENSER));
	}

	@Test
	public void onlyWholeLapsAreTimed()
	{
		LapStats session = new LapStats();
		LapStats allTime = new LapStats();
		tracker.setStats(session, allTime);
		upTo(CourseStep.ROCKS);
		obstacle(CourseStep.ROCKS);
		assertEquals(1, session.laps);
		assertEquals(0, session.timedLaps);

		ticks(100, 3003, 3935, false);
		assertEquals(100, tracker.getLapTicks());
		tracker.onStreakMessage(2);
		assertEquals(100, session.bestLapTicks);
		ticks(120, 3003, 3935, false);
		tracker.onStreakMessage(3);
		assertEquals(110, session.averageLapTicks());
		assertEquals(100, allTime.bestLapTicks);

		// A world hop interrupts the lap, but keeps everything counted so far.
		tracker.onLogout();
		assertEquals(-1, tracker.getLapTicks());
		ticks(50, 3003, 3935, false);
		tracker.onStreakMessage(1);
		assertEquals(4, session.laps);
		assertEquals(2, session.timedLaps);
		assertEquals(3, session.bestStreak);
	}

	@Test
	public void eachFallCountsOnce()
	{
		fallOffTheRopeswing();
		assertEquals(Map.of(CourseStep.ROPESWING, 1), tracker.getSession().falls);
		obstacle(CourseStep.ROPESWING);
		tracker.onClick(CourseStep.STEPPING_STONES);
		tracker.onFail();
		assertEquals(2, tracker.getSession().totalFalls());
	}

	@Test
	public void countsCourseXpOnly()
	{
		ticks(1, 3003, 3935, false);
		tracker.countXp(20);
		tracker.onRedeemClicked();
		tracker.countXp(200);
		tracker.onClick(CourseStep.PIPE);
		ticks(1, 3100, 3500, false);
		tracker.countXp(50);
		assertEquals(20, tracker.getSession().xp);
	}

	@Test
	public void logsSurviveSavingAndOldSavesStillLoad()
	{
		Gson gson = new Gson();
		LootLog log = new LootLog();
		log.stats.laps = 5;
		log.stats.addFall(CourseStep.LOG_BALANCE);
		LootLog loaded = gson.fromJson(gson.toJson(log), LootLog.class);
		assertEquals(5, loaded.stats.laps);
		assertEquals(Map.of(CourseStep.LOG_BALANCE, 1), loaded.stats.falls);

		LootLog old = gson.fromJson("{\"items\":{},\"rewards\":3,\"feesPaid\":150000}", LootLog.class);
		assertEquals(3, old.rewards);
		assertEquals(0, old.stats.laps);
		assertFalse(old.isEmpty());
	}

	@Test
	public void dispenserCanBeTurnedOff()
	{
		LapTracker plain = new LapTracker(false);
		plain.onTick(3003, 3935, 0, false);
		assertEquals(CourseStep.PIPE, plain.getNext());
	}
}
