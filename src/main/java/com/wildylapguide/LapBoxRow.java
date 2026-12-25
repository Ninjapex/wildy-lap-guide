package com.wildylapguide;

/** The rows that can be shown in the lap box. Names are saved in the user's settings. */
public enum LapBoxRow
{
	LAPS("Laps"),
	STREAK("Streak"),
	LAP_TIME("Lap time"),
	PROFIT("Profit"),
	PROFIT_PER_HOUR("Profit/hr"),
	XP_PER_HOUR("XP/hr"),
	UNBANKED("Unbanked");

	final String label;

	LapBoxRow(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
