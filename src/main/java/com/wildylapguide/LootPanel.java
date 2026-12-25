package com.wildylapguide;

import java.awt.BorderLayout;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.materialtabs.MaterialTab;
import net.runelite.client.ui.components.materialtabs.MaterialTabGroup;
import net.runelite.client.util.QuantityFormatter;

/** Side panel with lap statistics and dispenser loot. Only touched on the Swing thread. */
class LootPanel extends PluginPanel
{
	/** An immutable copy of a log, so the panel never reads data the client thread is changing. */
	static class Snapshot
	{
		static class Row
		{
			final String name;
			final int itemId;
			final long quantity;
			final long value;

			Row(String name, int itemId, long quantity, long value)
			{
				this.name = name;
				this.itemId = itemId;
				this.quantity = quantity;
				this.value = value;
			}
		}

		final List<Row> rows = new ArrayList<>();
		final Map<String, String> progress;
		final Map<String, String> laps = new LinkedHashMap<>();
		final Map<String, String> falls = new LinkedHashMap<>();
		final Map<String, String> loot = new LinkedHashMap<>();
		final long profit;

		/**
		 * @param profitRate whether the loot and the time on the course cover the same period
		 * @param progress extra rows to start with
		 */
		Snapshot(LootLog log, LootValue type, long profit, boolean profitRate, Map<String, String> progress)
		{
			for (Map.Entry<String, LootLog.Entry> item : log.items.entrySet())
			{
				LootLog.Entry entry = item.getValue();
				rows.add(new Row(item.getKey(), entry.itemId, entry.quantity, LootLog.valueOf(entry, type)));
			}
			rows.sort(Comparator.comparingLong((Row r) -> r.value).reversed());
			this.profit = profit;
			this.progress = progress;

			LapStats stats = log.stats;
			laps.put("Laps", number(stats.laps));
			laps.put("Laps per hour", number(stats.perHour(stats.laps)));
			laps.put("Average lap", minutes(stats.averageLapTicks()));
			laps.put("Best lap", minutes(stats.bestLapTicks));
			laps.put("Best streak", number(stats.bestStreak));
			laps.put("Time on course", hours(stats.courseTicks));
			laps.put("Agility XP", number(stats.xp));
			laps.put("XP per hour", number(stats.perHour(stats.xp)));

			falls.put("Total", number(stats.totalFalls()));
			for (CourseStep step : CourseStep.values())
			{
				if (stats.falls.containsKey(step))
				{
					falls.put(step.label, number(stats.falls.get(step)));
				}
			}

			loot.put("Rewards", number(log.rewards));
			loot.put("Fees paid", number(log.feesPaid));
			loot.put("Lost on death", number(log.lost(type)));
			if (profitRate)
			{
				loot.put("Profit per hour", number(stats.perHour(profit)));
			}
			loot.put("Profit per reward", log.rewards == 0 ? "-" : number(profit / log.rewards));
		}
	}

	private final ItemManager itemManager;
	private final JPanel session = column();
	private final JPanel allTime = column();

	LootPanel(ItemManager itemManager, Runnable resetSession, Runnable resetAll)
	{
		this.itemManager = itemManager;
		setLayout(new BorderLayout(0, 8));

		JPanel display = new JPanel(new BorderLayout());
		MaterialTabGroup tabs = new MaterialTabGroup(display);
		MaterialTab sessionTab = new MaterialTab("Session", tabs,
			tab(session, button("Reset session", "Clear this session's laps and loot?", resetSession)));
		MaterialTab allTimeTab = new MaterialTab("All time", tabs,
			tab(allTime, button("Reset all time", "Permanently clear all saved laps and loot?", resetAll)));
		tabs.addTab(sessionTab);
		tabs.addTab(allTimeTab);
		tabs.select(sessionTab);
		add(tabs, BorderLayout.NORTH);
		add(display, BorderLayout.CENTER);
	}

	void update(Snapshot sessionLoot, Snapshot allTimeLoot)
	{
		fill(session, sessionLoot);
		fill(allTime, allTimeLoot);
		revalidate();
		repaint();
	}

	private void fill(JPanel column, Snapshot snapshot)
	{
		column.removeAll();
		if (!snapshot.progress.isEmpty())
		{
			addSection(column, "Progress", snapshot.progress);
		}
		addSection(column, "Laps", snapshot.laps);
		addSection(column, "Falls", snapshot.falls);
		JPanel loot = addSection(column, "Loot", snapshot.loot);

		JLabel profit = new JLabel(number(snapshot.profit));
		profit.setForeground(snapshot.profit < 0 ? ColorScheme.PROGRESS_ERROR_COLOR : ColorScheme.PROGRESS_COMPLETE_COLOR);
		loot.add(row(new JLabel("Profit"), profit), 1);
		for (Snapshot.Row item : snapshot.rows)
		{
			JLabel name = new JLabel(number(item.quantity) + " x " + item.name);
			name.setToolTipText(item.name);
			if (item.itemId > 0)
			{
				itemManager.getImage(item.itemId).addTo(name);
			}
			loot.add(row(name, new JLabel(QuantityFormatter.quantityToStackSize(item.value))));
		}
	}

	private static JPanel addSection(JPanel column, String title, Map<String, String> rows)
	{
		JPanel panel = column();
		panel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		panel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

		JLabel heading = new JLabel(title);
		heading.setFont(FontManager.getRunescapeBoldFont());
		heading.setForeground(ColorScheme.BRAND_ORANGE);
		panel.add(row(heading, new JLabel()));
		rows.forEach((name, value) -> panel.add(row(new JLabel(name), new JLabel(value))));

		column.add(panel);
		column.add(Box.createVerticalStrut(6));
		return panel;
	}

	private static String number(long value)
	{
		return QuantityFormatter.formatNumber(value);
	}

	static String minutes(int ticks)
	{
		long seconds = Math.round(ticks * 0.6);
		return ticks == 0 ? "-" : String.format("%d:%02d", seconds / 60, seconds % 60);
	}

	static String hours(long ticks)
	{
		long minutes = ticks / 100;
		return minutes < 60 ? minutes + "m" : String.format("%dh %02dm", minutes / 60, minutes % 60);
	}

	private static JPanel column()
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		return panel;
	}

	private static JPanel tab(JPanel content, JPanel button)
	{
		JPanel tab = new JPanel(new BorderLayout());
		tab.add(content, BorderLayout.NORTH);
		tab.add(button, BorderLayout.CENTER);
		return tab;
	}

	private static JPanel row(JLabel left, JLabel right)
	{
		JPanel row = new JPanel(new BorderLayout(4, 0));
		row.setOpaque(false);
		for (JLabel label : new JLabel[]{left, right})
		{
			if (label.getFont() != FontManager.getRunescapeBoldFont())
			{
				label.setFont(FontManager.getRunescapeSmallFont());
			}
		}
		if (left.getForeground().equals(new JLabel().getForeground()))
		{
			left.setForeground(Color.WHITE);
		}
		row.add(left, BorderLayout.CENTER);
		row.add(right, BorderLayout.EAST);
		return row;
	}

	private JPanel button(String text, String question, Runnable action)
	{
		JButton button = new JButton(text);
		button.addActionListener(e ->
		{
			int answer = JOptionPane.showConfirmDialog(this, question, text, JOptionPane.YES_NO_OPTION);
			if (answer == JOptionPane.YES_OPTION)
			{
				action.run();
			}
		});
		JPanel wrapper = new JPanel(new BorderLayout());
		wrapper.setBorder(BorderFactory.createEmptyBorder(2, 0, 12, 0));
		wrapper.add(button, BorderLayout.NORTH);
		return wrapper;
	}
}
