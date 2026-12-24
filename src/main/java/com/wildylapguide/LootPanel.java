package com.wildylapguide;

import java.awt.BorderLayout;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.QuantityFormatter;

/** Side panel listing dispenser loot. Only touched on the Swing thread. */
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
		final int rewards;
		final long fees;
		final long profit;
		/** Null when a rate makes no sense, as for the all time totals. */
		final Long perHour;

		Snapshot(LootLog log, LootValue type, long profit, Long perHour)
		{
			for (Map.Entry<String, LootLog.Entry> item : log.items.entrySet())
			{
				LootLog.Entry entry = item.getValue();
				rows.add(new Row(item.getKey(), entry.itemId, entry.quantity, LootLog.valueOf(entry, type)));
			}
			rows.sort(Comparator.comparingLong((Row r) -> r.value).reversed());
			this.rewards = log.rewards;
			this.fees = log.feesPaid;
			this.profit = profit;
			this.perHour = perHour;
		}
	}

	private final ItemManager itemManager;
	private final JPanel session = section();
	private final JPanel allTime = section();

	LootPanel(ItemManager itemManager, Runnable resetSession, Runnable resetAll)
	{
		this.itemManager = itemManager;
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		add(session);
		add(button("Reset session", "Clear this session's laps and loot?", resetSession));
		add(allTime);
		add(button("Reset all time", "Permanently clear all saved loot?", resetAll));
	}

	void update(Snapshot sessionLoot, Snapshot allTimeLoot)
	{
		fill(session, "This session", sessionLoot);
		fill(allTime, "All time", allTimeLoot);
		revalidate();
		repaint();
	}

	private void fill(JPanel panel, String title, Snapshot loot)
	{
		panel.removeAll();
		JLabel heading = new JLabel(title);
		heading.setFont(FontManager.getRunescapeBoldFont());
		heading.setForeground(ColorScheme.BRAND_ORANGE);
		panel.add(row(heading, new JLabel()));
		panel.add(row(new JLabel("Rewards"), new JLabel(QuantityFormatter.formatNumber(loot.rewards))));
		panel.add(row(new JLabel("Fees paid"), new JLabel(QuantityFormatter.formatNumber(loot.fees))));

		JLabel profit = new JLabel(QuantityFormatter.formatNumber(loot.profit));
		profit.setForeground(loot.profit < 0 ? ColorScheme.PROGRESS_ERROR_COLOR : ColorScheme.PROGRESS_COMPLETE_COLOR);
		panel.add(row(new JLabel("Profit"), profit));
		if (loot.perHour != null)
		{
			panel.add(row(new JLabel("Profit per hour"), new JLabel(QuantityFormatter.formatNumber(loot.perHour))));
		}

		for (Snapshot.Row item : loot.rows)
		{
			JLabel name = new JLabel(QuantityFormatter.formatNumber(item.quantity) + " x " + item.name);
			name.setToolTipText(item.name);
			if (item.itemId > 0)
			{
				itemManager.getImage(item.itemId).addTo(name);
			}
			panel.add(row(name, new JLabel(QuantityFormatter.quantityToStackSize(item.value))));
		}
	}

	private static JPanel section()
	{
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		panel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
		return panel;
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
		wrapper.setBorder(BorderFactory.createEmptyBorder(6, 0, 12, 0));
		wrapper.add(button);
		return wrapper;
	}
}
