package com.wildylapguide;

/** Where on the course a tile is. */
enum CourseArea
{
	OUTSIDE,
	/** Between the gate and the pipe, where the dispenser is and where the rocks drop you. */
	START,
	/** The middle ground, between the pipe exit, the ropeswing and the log. */
	MIDDLE,
	/** Where the ropeswing lands, next to the stepping stones. */
	NORTH_EAST,
	/** Where the stepping stones land. */
	NORTH_WEST,
	/** Where the log lands, above the rocks. */
	WEST,
	/** The pit below the course. */
	DUNGEON;

	private static final int MIN_X = 2985;
	private static final int MAX_X = 3015;
	private static final int MIN_Y = 3931;
	private static final int MAX_Y = 3967;
	private static final int DUNGEON_OFFSET = 6400;

	static CourseArea at(int x, int y, int plane)
	{
		if (plane != 0 || x < MIN_X || x > MAX_X)
		{
			return OUTSIDE;
		}
		if (y >= MIN_Y + DUNGEON_OFFSET && y <= MAX_Y + DUNGEON_OFFSET)
		{
			return DUNGEON;
		}
		if (y < MIN_Y || y > MAX_Y)
		{
			return OUTSIDE;
		}
		if (y <= 3936)
		{
			return START;
		}
		if (x <= 2994 && y <= 3950)
		{
			return WEST;
		}
		if (y >= 3957 && x >= 3000)
		{
			return NORTH_EAST;
		}
		if (y >= 3953 && x < 3000)
		{
			return NORTH_WEST;
		}
		return MIDDLE;
	}
}
