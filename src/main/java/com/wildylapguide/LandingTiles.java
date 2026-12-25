package com.wildylapguide;

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.coords.WorldPoint;

/** The tile each obstacle lands the player on. Starts from estimates and corrects them as obstacles are finished. */
class LandingTiles
{
	/** A finish further than this from the estimate means the player had already walked on, so it is ignored. */
	private static final int MAX_CORRECTION = 3;

	private static final Map<CourseStep, WorldPoint> ESTIMATES = new EnumMap<>(Map.of(
		CourseStep.PIPE, new WorldPoint(3004, 3950, 0),
		CourseStep.ROPESWING, new WorldPoint(3005, 3958, 0),
		CourseStep.STEPPING_STONES, new WorldPoint(2996, 3960, 0),
		CourseStep.LOG_BALANCE, new WorldPoint(2994, 3945, 0),
		CourseStep.ROCKS, new WorldPoint(2994, 3933, 0)
	));

	private final Map<CourseStep, WorldPoint> tiles = new EnumMap<>(ESTIMATES);

	WorldPoint of(CourseStep step)
	{
		return tiles.get(step);
	}

	void learn(CourseStep step, WorldPoint finishedAt)
	{
		WorldPoint estimate = ESTIMATES.get(step);
		if (estimate != null && estimate.distanceTo(finishedAt) <= MAX_CORRECTION)
		{
			tiles.put(step, finishedAt);
		}
	}
}
