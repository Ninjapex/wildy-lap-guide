package com.wildylapguide;

import static org.junit.Assert.assertEquals;
import com.google.gson.Gson;
import org.junit.Test;

public class LootLogTest
{
	@Test
	public void countsLostLootByBothPrices()
	{
		LootLog carried = new LootLog();
		carried.add("Rune chainbody", 1, 2, 60_000, 58_000);
		carried.add("Blighted anglerfish", 2, 10, 15_000, 300);

		LootLog session = new LootLog();
		session.addLost(carried);
		session.addLost(carried);

		assertEquals(150_000, session.lost(LootValue.GRAND_EXCHANGE));
		assertEquals(116_600, session.lost(LootValue.HIGH_ALCHEMY));
		assertEquals(0, session.value(LootValue.GRAND_EXCHANGE));
	}

	@Test
	public void readsSavesFromBeforeDeathsWereTracked()
	{
		LootLog loaded = new Gson().fromJson("{\"items\":{},\"rewards\":3,\"feesPaid\":150000}", LootLog.class);
		assertEquals(3, loaded.rewards);
		assertEquals(0, loaded.lost(LootValue.GRAND_EXCHANGE));
	}
}
