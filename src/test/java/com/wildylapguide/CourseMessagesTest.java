package com.wildylapguide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.util.Map;
import org.junit.Test;

public class CourseMessagesTest
{
	@Test
	public void readsStreakAndLaps()
	{
		assertEquals(3, CourseMessages.streak("Your Wilderness Agility reward streak is: <col=ff0000>3</col>"));
		assertEquals(1204, CourseMessages.streak("Your Wilderness Agility reward streak is: <col=ff0000>1,204</col>"));
		assertEquals(-1, CourseMessages.streak("Your Wilderness Agility lap count is: <col=ff0000>3</col>"));
		assertTrue(CourseMessages.isLapCount("Your Wilderness Agility lap count is: <col=ff0000>3</col>"));
	}

	@Test
	public void readsLoot()
	{
		Map<String, Integer> loot = CourseMessages.loot("You have been awarded <col=ef1020>14 x Blighted manta ray</col> and "
			+ "<col=ef1020>1 x Rune chainbody</col> from the Agility dispenser, and an extra <col=ef1020>Blighted super restore(4)</col>.");
		assertEquals(Map.of("Blighted manta ray", 14, "Rune chainbody", 1, "Blighted super restore(4)", 1), loot);
	}

	@Test
	public void addsTheExtraToTheSameItem()
	{
		Map<String, Integer> loot = CourseMessages.loot("You have been awarded <col=ef1020>5 x Blighted karambwan</col> and "
			+ "<col=ef1020>1 x Steel platebody</col> from the Agility dispenser, and an extra <col=ef1020>1 x Blighted karambwan</col>.");
		assertEquals(6, (int) loot.get("Blighted karambwan"));
	}

	@Test
	public void ignoresOtherMessages()
	{
		assertTrue(CourseMessages.loot("Well done! <col=ff0000>5 x Coins</col>").isEmpty());
		assertFalse(CourseMessages.isDispenserReply("You skillfully swing across."));
	}
}
