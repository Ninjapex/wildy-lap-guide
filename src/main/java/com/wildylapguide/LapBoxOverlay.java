package com.wildylapguide;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.Set;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;
import net.runelite.client.util.QuantityFormatter;

class LapBoxOverlay extends OverlayPanel
{
	private final WildyLapGuidePlugin plugin;
	private final WildyLapGuideConfig config;

	@Inject
	LapBoxOverlay(WildyLapGuidePlugin plugin, WildyLapGuideConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		LapTracker tracker = plugin.getTracker();
		boolean inPit = tracker.getArea() == CourseArea.DUNGEON;
		if (!config.showInfoBox() || (tracker.getNext() == null && !inPit))
		{
			return null;
		}

		String step = inPit ? "Climb ladder"
			: tracker.isWalkingBack() ? "Back to pipe exit"
			: tracker.getHighlighted().label;
		panelComponent.getChildren().add(TitleComponent.builder()
			.text(step)
			.color(tracker.isCrossing() ? Color.YELLOW : Color.GREEN)
			.build());
		Set<LapBoxRow> rows = config.lapBoxRows();
		for (LapBoxRow row : LapBoxRow.values())
		{
			if (rows.contains(row))
			{
				addRow(row, tracker);
			}
		}
		return super.render(graphics);
	}

	private void addRow(LapBoxRow row, LapTracker tracker)
	{
		LapStats stats = tracker.getSession();
		String value;
		Color color = Color.WHITE;
		switch (row)
		{
			case LAPS:
				value = String.valueOf(stats.laps);
				break;
			case STREAK:
				value = tracker.getStreak() < 0 ? "?" : String.valueOf(tracker.getStreak());
				break;
			case LAP_TIME:
				value = tracker.getLapTicks() < 0 ? "-" : LootPanel.minutes(tracker.getLapTicks());
				break;
			case PROFIT:
				value = coins(plugin.profit(plugin.getSessionLoot()));
				break;
			case PROFIT_PER_HOUR:
				value = coins(stats.perHour(plugin.profit(plugin.getSessionLoot())));
				break;
			case XP_PER_HOUR:
				value = coins(stats.perHour(stats.xp));
				break;
			default:
				long unbanked = plugin.getUnbankedValue();
				value = coins(unbanked);
				if (config.unbankedWarning() > 0 && unbanked >= config.unbankedWarning())
				{
					color = Color.RED;
				}
				break;
		}
		panelComponent.getChildren().add(LineComponent.builder().left(row.label).right(value).rightColor(color).build());
	}

	private static String coins(long amount)
	{
		return QuantityFormatter.quantityToStackSize(amount);
	}
}
