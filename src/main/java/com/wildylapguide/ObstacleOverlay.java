package com.wildylapguide;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.Stroke;
import javax.inject.Inject;
import net.runelite.api.TileObject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

class ObstacleOverlay extends Overlay
{
	private static final Stroke BORDER = new BasicStroke(1);

	private final WildyLapGuidePlugin plugin;
	private final WildyLapGuideConfig config;

	@Inject
	ObstacleOverlay(WildyLapGuidePlugin plugin, WildyLapGuideConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		LapTracker tracker = plugin.getTracker();
		if (tracker.getArea() == CourseArea.DUNGEON)
		{
			if (config.showLadder())
			{
				for (TileObject ladder : plugin.getLadders())
				{
					draw(graphics, ladder, config.ladderColor());
				}
			}
			return null;
		}

		CourseStep next = tracker.getNext();
		if (next == null)
		{
			return null;
		}

		// If the pipe is not loaded there is nothing to walk back to, so show the ropeswing as usual.
		boolean walkingBack = tracker.isWalkingBack() && !plugin.getPipeExits().isEmpty();
		if (walkingBack)
		{
			for (TileObject exit : plugin.getPipeExits())
			{
				draw(graphics, exit, config.nextColor());
			}
		}

		for (CourseStep step : CourseStep.values())
		{
			Color color;
			if (step == CourseStep.DISPENSER)
			{
				// Only lit when it can be tagged. Before that, at most its ghost is shown.
				if (next != CourseStep.DISPENSER)
				{
					continue;
				}
				color = config.dispenserColor();
			}
			else if (step == next && !walkingBack)
			{
				if (tracker.isCrossing() && config.predictableMode())
				{
					// Already on it, and the ghost shows where to go from here.
					continue;
				}
				color = config.nextColor();
			}
			else if (config.showOther())
			{
				color = config.otherColor();
			}
			else
			{
				continue;
			}

			for (TileObject object : plugin.getObjects(step))
			{
				draw(graphics, object, color);
			}
		}
		return null;
	}

	private static void draw(Graphics2D graphics, TileObject object, Color color)
	{
		Shape clickbox = object.getClickbox();
		if (clickbox != null && color.getAlpha() > 0)
		{
			Color border = new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(255, color.getAlpha() + 20));
			OverlayUtil.renderPolygon(graphics, clickbox, border, color, BORDER);
		}
	}
}
