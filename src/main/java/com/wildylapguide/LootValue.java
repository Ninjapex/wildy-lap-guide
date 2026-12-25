package com.wildylapguide;

public enum LootValue
{
	/** High Alchemy for ironmen, who cannot use the Grand Exchange, and Grand Exchange for everyone else. */
	AUTOMATIC("Automatic"),
	GRAND_EXCHANGE("Grand Exchange"),
	HIGH_ALCHEMY("High Alchemy");

	private final String label;

	LootValue(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
