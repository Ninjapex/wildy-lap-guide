package com.wildylapguide;

import java.util.LinkedHashMap;
import java.util.Map;

/** Running totals of laps. Saved as JSON, so field and obstacle names are part of the save format. */
class LapStats
{
	private static final int TICKS_PER_HOUR = 6000;

	int laps;
	/** Laps that were followed from start to finish. The rest would spoil the average. */
	int timedLaps;
	long timedLapTicks;
	int bestLapTicks;
	int bestStreak;
	long xp;
	/** Ticks spent on the course, pit included. */
	long courseTicks;
	Map<CourseStep, Integer> falls = new LinkedHashMap<>();

	void addTimedLap(int ticks)
	{
		timedLaps++;
		timedLapTicks += ticks;
		bestLapTicks = bestLapTicks == 0 ? ticks : Math.min(bestLapTicks, ticks);
	}

	void addFall(CourseStep step)
	{
		falls.merge(step, 1, Integer::sum);
	}

	int totalFalls()
	{
		return falls.values().stream().mapToInt(Integer::intValue).sum();
	}

	int averageLapTicks()
	{
		return timedLaps == 0 ? 0 : (int) (timedLapTicks / timedLaps);
	}

	/** @return the hourly rate of an amount, or 0 during the first minute */
	long perHour(long amount)
	{
		return courseTicks < TICKS_PER_HOUR / 60 ? 0 : amount * TICKS_PER_HOUR / courseTicks;
	}
}
