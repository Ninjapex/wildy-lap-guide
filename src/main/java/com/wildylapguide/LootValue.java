package com.wildylapguide;

public enum LootValue
{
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
