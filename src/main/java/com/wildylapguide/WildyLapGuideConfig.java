package com.wildylapguide;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup(WildyLapGuideConfig.GROUP)
public interface WildyLapGuideConfig extends Config
{
	String GROUP = "wildylapguide";
	String USE_DISPENSER = "useDispenser";

	@ConfigSection(name = "Obstacles", description = "Obstacle highlights", position = 0)
	String OBSTACLES = "obstacles";

	@ConfigSection(name = "Loot", description = "Dispenser loot tracking", position = 1)
	String LOOT = "loot";

	@Alpha
	@ConfigItem(keyName = "nextColor", name = "Next", description = "Color of the step to do now", section = OBSTACLES, position = 0)
	default Color nextColor()
	{
		return new Color(0, 255, 0, 80);
	}

	@Alpha
	@ConfigItem(keyName = "upcomingColor", name = "Next, not ready", description = "Color of the following step while you are still crossing an obstacle", section = OBSTACLES, position = 1)
	default Color upcomingColor()
	{
		return new Color(200, 255, 0, 80);
	}

	@Alpha
	@ConfigItem(keyName = "otherColor", name = "Other", description = "Color of every other obstacle", section = OBSTACLES, position = 2)
	default Color otherColor()
	{
		return new Color(255, 150, 0, 70);
	}

	@Alpha
	@ConfigItem(keyName = "dispenserColor", name = "Dispenser", description = "Color of the dispenser when it is time to tag it", section = OBSTACLES, position = 3)
	default Color dispenserColor()
	{
		return new Color(0, 255, 0, 80);
	}

	@Alpha
	@ConfigItem(keyName = "ladderColor", name = "Pit ladder", description = "Color of the ladder out of the pit", section = OBSTACLES, position = 4)
	default Color ladderColor()
	{
		return new Color(0, 255, 0, 80);
	}

	@ConfigItem(keyName = "showOther", name = "Show other obstacles", description = "Highlight obstacles that are not next as well", section = OBSTACLES, position = 5)
	default boolean showOther()
	{
		return false;
	}

	@ConfigItem(keyName = USE_DISPENSER, name = "Include dispenser", description = "Make tagging the agility dispenser the first step of each lap", section = OBSTACLES, position = 6)
	default boolean useDispenser()
	{
		return true;
	}

	@ConfigItem(keyName = "showLadder", name = "Highlight pit ladder", description = "Highlight the ladder out after falling into the pit", section = OBSTACLES, position = 7)
	default boolean showLadder()
	{
		return true;
	}

	@ConfigItem(keyName = "showInfoBox", name = "Show lap box", description = "Show the next step, laps, streak and loot value on screen", position = 2)
	default boolean showInfoBox()
	{
		return true;
	}

	@ConfigItem(keyName = "lootValue", name = "Value loot by", description = "Price used for loot values", section = LOOT, position = 0)
	default LootValue lootValue()
	{
		return LootValue.GRAND_EXCHANGE;
	}

	@ConfigItem(keyName = "includeFee", name = "Subtract entry fee", description = "Subtract each 150,000 coin fee you pay from the profit", section = LOOT, position = 1)
	default boolean includeFee()
	{
		return true;
	}
}
