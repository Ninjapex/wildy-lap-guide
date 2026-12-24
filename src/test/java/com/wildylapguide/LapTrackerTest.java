package com.wildylapguide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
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
		assertEquals(1, tracker.getSessionLaps());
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
		assertEquals(0, tracker.getSessionLaps());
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
		assertEquals(0, tracker.perHour(1000));
		ticks(1, 3003, 3935, false);
		assertEquals(60_000, tracker.perHour(1000));
		ticks(500, 3100, 3500, false);
		assertEquals(60_000, tracker.perHour(1000));
		assertEquals(-60_000, tracker.perHour(-1000));
		tracker.resetSession();
		assertEquals(0, tracker.perHour(1000));
	}

	@Test
	public void turningTheDispenserOffKeepsTheSession()
	{
		upTo(CourseStep.ROCKS);
		obstacle(CourseStep.ROCKS);
		tracker.setUseDispenser(false);
		assertEquals(CourseStep.PIPE, tracker.getNext());
		assertEquals(1, tracker.getSessionLaps());
	}

	@Test
	public void dispenserCanBeTurnedOff()
	{
		LapTracker plain = new LapTracker(false);
		plain.onTick(3003, 3935, 0, false);
		assertEquals(CourseStep.PIPE, plain.getNext());
	}
}
