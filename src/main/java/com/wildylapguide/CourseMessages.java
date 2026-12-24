package com.wildylapguide;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the game messages the course sends. */
final class CourseMessages
{
	private static final Pattern STREAK = Pattern.compile("Wilderness Agility reward streak is: (?:<col=[^>]*>)?([\\d,]+)");
	private static final Pattern LAPS = Pattern.compile("Wilderness Agility (?:Course )?lap count is: ");
	private static final Pattern HIGHLIGHT = Pattern.compile("<col=[^>]*>([^<]+)</col>");
	private static final Pattern QUANTITY = Pattern.compile("([\\d,]+) x (.+)");

	private CourseMessages()
	{
	}

	/** @return the reward streak, or -1 if this is another message */
	static int streak(String message)
	{
		Matcher matcher = STREAK.matcher(message);
		return matcher.find() ? Integer.parseInt(matcher.group(1).replace(",", "")) : -1;
	}

	static boolean isLapCount(String message)
	{
		return LAPS.matcher(message).find();
	}

	static boolean isAward(String message)
	{
		return message.contains("You have been awarded");
	}

	/** Any answer to tagging the dispenser, including being told to finish a lap first. */
	static boolean isDispenserReply(String message)
	{
		String text = message.toLowerCase(Locale.ENGLISH);
		return isAward(message)
			|| text.contains("agility dispenser")
			|| text.contains("wilderness agility ticket")
			|| text.contains("complete one full lap");
	}

	static boolean isStoneFail(String message)
	{
		return message.contains("You lose your footing and fall into the lava");
	}

	/** @return item name to quantity, empty if this is not an award */
	static Map<String, Integer> loot(String message)
	{
		Map<String, Integer> loot = new LinkedHashMap<>();
		if (!isAward(message))
		{
			return loot;
		}

		Matcher highlight = HIGHLIGHT.matcher(message);
		while (highlight.find())
		{
			String text = highlight.group(1).trim();
			Matcher quantity = QUANTITY.matcher(text);
			if (quantity.matches())
			{
				loot.merge(quantity.group(2).trim(), Integer.parseInt(quantity.group(1).replace(",", "")), Integer::sum);
			}
			else
			{
				// The bonus item can be written without a quantity.
				loot.merge(text.replaceFirst("^(?:an extra|an|a) ", ""), 1, Integer::sum);
			}
		}
		return loot;
	}
}
