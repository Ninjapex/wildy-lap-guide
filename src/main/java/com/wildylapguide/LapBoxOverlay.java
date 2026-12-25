package com.wildylapguide;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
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
		long profit = plugin.profit(plugin.getSessionLoot());
		line("Laps", String.valueOf(tracker.getSession().laps));
		line("Streak", tracker.getStreak() < 0 ? "?" : String.valueOf(tracker.getStreak()));
		line(config.includeFee() ? "Profit" : "Loot", QuantityFormatter.quantityToStackSize(profit));
		line(config.includeFee() ? "Profit/hr" : "Loot/hr", QuantityFormatter.quantityToStackSize(tracker.getSession().perHour(profit)));
		return super.render(graphics);
	}

	private void line(String left, String right)
	{
		panelComponent.getChildren().add(LineComponent.builder().left(left).right(right).build());
	}
}
