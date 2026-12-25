package com.wildylapguide;

import java.util.LinkedHashMap;
import java.util.Map;

/** Running totals of dispenser loot and laps. Saved as JSON, so field names are part of the save format. */
class LootLog
{
	static class Entry
	{
		int itemId = -1;
		long quantity;
		long geValue;
		long alchValue;
	}

	Map<String, Entry> items = new LinkedHashMap<>();
	int rewards;
	long feesPaid;
	LapStats stats = new LapStats();

	boolean isEmpty()
	{
		return rewards == 0 && feesPaid == 0 && stats.laps == 0 && stats.totalFalls() == 0;
	}

	/** Values are for the whole stack, priced when it was received. */
	void add(String name, int itemId, int quantity, long geValue, long alchValue)
	{
		Entry entry = items.computeIfAbsent(name, k -> new Entry());
		entry.itemId = itemId;
		entry.quantity += quantity;
		entry.geValue += geValue;
		entry.alchValue += alchValue;
	}

	long value(LootValue type)
	{
		return items.values().stream().mapToLong(e -> valueOf(e, type)).sum();
	}

	static long valueOf(Entry entry, LootValue type)
	{
		return type == LootValue.HIGH_ALCHEMY ? entry.alchValue : entry.geValue;
	}
}
