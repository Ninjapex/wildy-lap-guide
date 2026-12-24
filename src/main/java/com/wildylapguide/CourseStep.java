package com.wildylapguide;

import net.runelite.api.gameval.ObjectID;

/** The steps of one lap, in the order the game expects them. */
enum CourseStep
{
	DISPENSER("Tag dispenser", ObjectID.WILDY_AGILITY_PILLAR),
	PIPE("Obstacle pipe", ObjectID.OBSTICAL_PIPE2),
	ROPESWING("Ropeswing", ObjectID.OBSTICAL_ROPESWING2),
	STEPPING_STONES("Stepping stones", ObjectID.STEPPINGSTONE1),
	LOG_BALANCE("Log balance", ObjectID.WILDERNESS_LOG_BALANCE1),
	ROCKS("Rocks", ObjectID.WILDCLIMBINGROCK);

	final String label;
	final int objectId;

	CourseStep(String label, int objectId)
	{
		this.label = label;
		this.objectId = objectId;
	}

	static CourseStep forObject(int objectId)
	{
		for (CourseStep step : values())
		{
			if (step.objectId == objectId)
			{
				return step;
			}
		}
		return null;
	}
}
