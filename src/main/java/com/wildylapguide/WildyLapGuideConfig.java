package com.wildylapguide;

import java.awt.Color;
import java.util.EnumSet;
import java.util.Set;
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

	@ConfigSection(name = "Predictable obstacle", description = "Shows where the next obstacle will be on screen once you land", position = 1)
	String PREDICTABLE = "predictable";

	@ConfigSection(name = "Loot", description = "Dispenser loot tracking", position = 2)
	String LOOT = "loot";

	@Alpha
	@ConfigItem(keyName = "nextColor", name = "Next", description = "Color of the step to do now", section = OBSTACLES, position = 0)
	default Color nextColor()
	{
		return new Color(0, 255, 0, 80);
	}

	@Alpha
	@ConfigItem(keyName = "otherColor", name = "Other", description = "Color of every other obstacle", section = OBSTACLES, position = 2)
	default Color otherColor()
	{
		return new Color(255, 150, 0, 70);
	}

	@Alpha
	@ConfigItem(keyName = "dispenserReadyColor", name = "Dispenser", description = "Color of the dispenser once the lap is done and it is ready to tag", section = OBSTACLES, position = 3)
	default Color dispenserColor()
	{
		return new Color(0, 120, 255, 100);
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

	@ConfigItem(keyName = "predictableMode", name = "Predictable Obstacle Mode", description = "While you cross an obstacle, show a ghost of the next one where it will appear on screen once you land", section = PREDICTABLE, position = 0)
	default boolean predictableMode()
	{
		return true;
	}

	@Alpha
	@ConfigItem(keyName = "ghostColor", name = "Ghost color", description = "Color of the predicted obstacle", section = PREDICTABLE, position = 1)
	default Color ghostColor()
	{
		return new Color(255, 0, 200, 90);
	}

	@ConfigItem(keyName = "showInfoBox", name = "Show lap box", description = "Show the next step and your progress on screen", position = 3)
	default boolean showInfoBox()
	{
		return true;
	}

	@ConfigItem(keyName = "lapBoxRows", name = "Lap box rows", description = "What to show in the lap box. Hold Ctrl to pick more than one", position = 4)
	default Set<LapBoxRow> lapBoxRows()
	{
		return EnumSet.allOf(LapBoxRow.class);
	}

	@ConfigItem(keyName = "lootValue", name = "Value loot by", description = "Price used for loot values. Automatic uses High Alchemy for ironmen and the Grand Exchange for everyone else", section = LOOT, position = 0)
	default LootValue lootValue()
	{
		return LootValue.AUTOMATIC;
	}

	@ConfigItem(keyName = "includeFee", name = "Subtract entry fee", description = "Subtract each 150,000 coin fee you pay from the profit", section = LOOT, position = 1)
	default boolean includeFee()
	{
		return true;
	}

	@ConfigItem(keyName = "includeDeaths", name = "Subtract deaths", description = "Subtract the unbanked loot you were carrying when you died in the Wilderness from the profit", section = LOOT, position = 2)
	default boolean includeDeaths()
	{
		return true;
	}

	@ConfigItem(keyName = "unbankedWarning", name = "Unbanked warning", description = "Turn the unbanked loot red in the lap box from this many coins. 0 turns it off", section = LOOT, position = 3)
	default int unbankedWarning()
	{
		return 500_000;
	}
}
