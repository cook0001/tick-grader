/*
 * Copyright (c) 2026, Daniel Cook
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.combatswitchgrader;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

public class SwitchGraderPanel extends PluginPanel
{
	private static final int MAX_VISIBLE_HISTORY = 50;
	private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

	private final CombatSwitchGraderPlugin plugin;
	private final CombatSwitchGraderConfig config;

	private final JLabel totalSwitchesLabel = new JLabel("0");
	private final JLabel oneTickRateLabel = new JLabel("0.0%");
	private final JLabel prayerRateLabel = new JLabel("0.0%");
	private final JLabel lostTicksLabel = new JLabel("0 ticks (0.0s)");
	private final JLabel averageScoreLabel = new JLabel("0.0 / 100");
	private final JLabel rankDistributionLabel = new JLabel("S: 0  A: 0  B: 0  C: 0  F: 0");

	private final JPanel historyListPanel = new JPanel();
	private final List<SwitchScorecard> history = new ArrayList<>();

	// Cumulative session counters independent of the 50-entry UI feed cap
	private int totalSwitches;
	private int oneTickCount;
	private int prayerCount;
	private int totalLostTicks;
	private long totalScore;
	private int countS;
	private int countA;
	private int countB;
	private int countC;
	private int countF;

	public SwitchGraderPanel(CombatSwitchGraderPlugin plugin, CombatSwitchGraderConfig config)
	{
		super(false);
		this.plugin = plugin;
		this.config = config;

		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		ScrollableContentPanel contentPanel = new ScrollableContentPanel();
		contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
		contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
		contentPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		headerPanel.setBorder(new EmptyBorder(0, 0, 10, 0));
		headerPanel.setAlignmentX(LEFT_ALIGNMENT);
		headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

		JLabel titleLabel = new JLabel("Combat Switch Grader");
		titleLabel.setFont(FontManager.getRunescapeBoldFont());
		titleLabel.setForeground(Color.WHITE);
		headerPanel.add(titleLabel, BorderLayout.WEST);

		contentPanel.add(headerPanel);

		JPanel statsCard = createStatsCard();
		statsCard.setAlignmentX(LEFT_ALIGNMENT);
		contentPanel.add(statsCard);
		contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

		JPanel actionsPanel = new JPanel(new GridLayout(1, 2, 8, 0));
		actionsPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		actionsPanel.setAlignmentX(LEFT_ALIGNMENT);
		actionsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

		JButton copyBtn = new JButton("Copy Stats");
		copyBtn.setFont(FontManager.getRunescapeSmallFont());
		copyBtn.setToolTipText("Copy formatted session statistics for Discord/Clan chat");
		copyBtn.addActionListener(e -> copySessionToClipboard());
		actionsPanel.add(copyBtn);

		JButton resetBtn = new JButton("Reset");
		resetBtn.setFont(FontManager.getRunescapeSmallFont());
		resetBtn.setToolTipText("Reset session statistics and history");
		resetBtn.addActionListener(e -> resetSession());
		actionsPanel.add(resetBtn);

		contentPanel.add(actionsPanel);
		contentPanel.add(Box.createRigidArea(new Dimension(0, 12)));

		JLabel historyTitle = new JLabel("Recent Switches");
		historyTitle.setFont(FontManager.getRunescapeBoldFont());
		historyTitle.setForeground(Color.WHITE);
		historyTitle.setBorder(new EmptyBorder(4, 0, 6, 0));
		historyTitle.setAlignmentX(LEFT_ALIGNMENT);
		contentPanel.add(historyTitle);

		historyListPanel.setLayout(new BoxLayout(historyListPanel, BoxLayout.Y_AXIS));
		historyListPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		historyListPanel.setAlignmentX(LEFT_ALIGNMENT);
		contentPanel.add(historyListPanel);

		JScrollPane scrollPane = new JScrollPane(contentPanel);
		scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		scrollPane.setBorder(null);
		scrollPane.getVerticalScrollBar().setUnitIncrement(16);

		add(scrollPane, BorderLayout.CENTER);
	}

	private JPanel createStatsCard()
	{
		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(ColorScheme.BORDER_COLOR, 1),
			new EmptyBorder(8, 8, 8, 8)
		));

		card.add(createStatRow("Total Switches:", totalSwitchesLabel));
		card.add(Box.createRigidArea(new Dimension(0, 4)));
		card.add(createStatRow("1-Tick Rate:", oneTickRateLabel));
		card.add(Box.createRigidArea(new Dimension(0, 4)));
		card.add(createStatRow("On-Tick Prayer:", prayerRateLabel));
		card.add(Box.createRigidArea(new Dimension(0, 4)));
		card.add(createStatRow("Lost Ticks (DPS):", lostTicksLabel));
		card.add(Box.createRigidArea(new Dimension(0, 4)));
		card.add(createStatRow("Avg Score:", averageScoreLabel));
		card.add(Box.createRigidArea(new Dimension(0, 6)));

		rankDistributionLabel.setFont(FontManager.getRunescapeSmallFont());
		rankDistributionLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		rankDistributionLabel.setAlignmentX(LEFT_ALIGNMENT);
		card.add(rankDistributionLabel);

		Dimension pref = card.getPreferredSize();
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, pref.height + 16));
		return card;
	}

	private JPanel createStatRow(String title, JLabel valueLabel)
	{
		JPanel row = new JPanel(new BorderLayout());
		row.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		row.setAlignmentX(LEFT_ALIGNMENT);

		JLabel key = new JLabel(title);
		key.setFont(FontManager.getRunescapeSmallFont());
		key.setForeground(ColorScheme.LIGHT_GRAY_COLOR);

		valueLabel.setFont(FontManager.getRunescapeBoldFont());
		valueLabel.setForeground(Color.WHITE);

		row.add(key, BorderLayout.WEST);
		row.add(valueLabel, BorderLayout.EAST);
		return row;
	}

	public void addScorecard(SwitchScorecard scorecard)
	{
		Runnable task = () -> {
			recordScorecard(scorecard);
			updateStats();
			refreshHistoryUi();
		};
		if (SwingUtilities.isEventDispatchThread())
		{
			task.run();
		}
		else
		{
			SwingUtilities.invokeLater(task);
		}
	}

	void recordScorecard(SwitchScorecard scorecard)
	{
		totalSwitches++;
		if (scorecard.getTicksToSwap() <= 1)
		{
			oneTickCount++;
		}
		if (scorecard.isPrayerOnTick())
		{
			prayerCount++;
		}
		totalLostTicks += scorecard.getTicksLost();
		totalScore += scorecard.getScore();

		switch (scorecard.getGrade())
		{
			case "S": countS++; break;
			case "A": countA++; break;
			case "B": countB++; break;
			case "C": countC++; break;
			default: countF++; break;
		}

		history.add(0, scorecard);
		if (history.size() > MAX_VISIBLE_HISTORY)
		{
			history.remove(history.size() - 1);
		}
	}

	public void resetSession()
	{
		if (plugin != null)
		{
			plugin.resetSessionState();
		}
		Runnable task = () -> {
			history.clear();
			totalSwitches = 0;
			oneTickCount = 0;
			prayerCount = 0;
			totalLostTicks = 0;
			totalScore = 0;
			countS = 0;
			countA = 0;
			countB = 0;
			countC = 0;
			countF = 0;
			updateStats();
			refreshHistoryUi();
		};
		if (SwingUtilities.isEventDispatchThread())
		{
			task.run();
		}
		else
		{
			SwingUtilities.invokeLater(task);
		}
	}

	int getTotalSwitches()
	{
		return totalSwitches;
	}

	int getTotalLostTicks()
	{
		return totalLostTicks;
	}

	int getVisibleHistorySize()
	{
		return history.size();
	}

	private void updateStats()
	{
		if (totalSwitches == 0)
		{
			totalSwitchesLabel.setText("0");
			oneTickRateLabel.setText("0.0%");
			oneTickRateLabel.setForeground(Color.WHITE);
			prayerRateLabel.setText("0.0%");
			prayerRateLabel.setForeground(Color.WHITE);
			lostTicksLabel.setText("0 ticks (0.0s)");
			averageScoreLabel.setText("0.0 / 100");
			rankDistributionLabel.setText("S: 0  A: 0  B: 0  C: 0  F: 0");
			return;
		}

		double oneTickPct = (oneTickCount * 100.0) / totalSwitches;
		double prayerPct = (prayerCount * 100.0) / totalSwitches;
		double avgScore = (double) totalScore / totalSwitches;
		double lostSeconds = totalLostTicks * 0.6;

		totalSwitchesLabel.setText(String.valueOf(totalSwitches));

		oneTickRateLabel.setText(String.format("%.1f%%", oneTickPct));
		oneTickRateLabel.setForeground(oneTickPct >= 80 ? config.colorA() : (oneTickPct >= 50 ? config.colorB() : config.colorF()));

		prayerRateLabel.setText(String.format("%.1f%%", prayerPct));
		prayerRateLabel.setForeground(prayerPct >= 85 ? config.colorA() : (prayerPct >= 60 ? config.colorB() : config.colorF()));

		lostTicksLabel.setText(String.format("%d ticks (%.1fs)", totalLostTicks, lostSeconds));
		averageScoreLabel.setText(String.format("%.1f / 100", avgScore));
		rankDistributionLabel.setText(String.format("S: %d  A: %d  B: %d  C: %d  F: %d", countS, countA, countB, countC, countF));
	}

	private void refreshHistoryUi()
	{
		historyListPanel.removeAll();
		for (SwitchScorecard scorecard : history)
		{
			historyListPanel.add(createHistoryCard(scorecard));
			historyListPanel.add(Box.createRigidArea(new Dimension(0, 6)));
		}
		historyListPanel.revalidate();
		historyListPanel.repaint();
	}

	private JPanel createHistoryCard(SwitchScorecard scorecard)
	{
		JPanel card = new JPanel(new BorderLayout(6, 0));
		card.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		card.setAlignmentX(LEFT_ALIGNMENT);
		Color gradeColor = getGradeColor(scorecard.getGrade());

		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(gradeColor, 1),
			new EmptyBorder(6, 6, 6, 6)
		));

		JLabel gradeBadge = new JLabel("[" + scorecard.getGrade() + "]", SwingConstants.CENTER);
		gradeBadge.setFont(FontManager.getRunescapeBoldFont());
		gradeBadge.setForeground(gradeColor);
		gradeBadge.setPreferredSize(new Dimension(26, 28));
		card.add(gradeBadge, BorderLayout.WEST);

		JPanel centerPanel = new JPanel();
		centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
		centerPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);

		String topText = scorecard.getWeaponName() + " (" + scorecard.getCombatStyle().getDisplayName() + ")";
		JLabel titleLabel = new JLabel(topText);
		titleLabel.setFont(FontManager.getRunescapeSmallFont());
		titleLabel.setForeground(Color.WHITE);
		titleLabel.setToolTipText(topText);
		centerPanel.add(titleLabel);

		String detailsText = scorecard.getItemsSwapped() + "-way (" + scorecard.getTicksToSwap() + "t) | "
			+ (scorecard.isPrayerOnTick() ? "Pray OK" : "No Pray")
			+ " | " + scorecard.getTicksLost() + "t lost";
		JLabel detailsLabel = new JLabel(detailsText);
		detailsLabel.setFont(FontManager.getRunescapeSmallFont());
		detailsLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		detailsLabel.setToolTipText(scorecard.getBottomDisplayDetails());
		centerPanel.add(detailsLabel);

		card.add(centerPanel, BorderLayout.CENTER);

		JPanel rightPanel = new JPanel();
		rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
		rightPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);

		JLabel scoreLabel = new JLabel(scorecard.getScore() + " pts", SwingConstants.RIGHT);
		scoreLabel.setFont(FontManager.getRunescapeBoldFont());
		scoreLabel.setForeground(gradeColor);
		scoreLabel.setAlignmentX(RIGHT_ALIGNMENT);
		rightPanel.add(scoreLabel);

		JLabel timeLabel = new JLabel(TIME_FORMATTER.format(scorecard.getTimestamp()), SwingConstants.RIGHT);
		timeLabel.setFont(FontManager.getRunescapeSmallFont());
		timeLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		timeLabel.setAlignmentX(RIGHT_ALIGNMENT);
		rightPanel.add(timeLabel);

		card.add(rightPanel, BorderLayout.EAST);

		Dimension pref = card.getPreferredSize();
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, pref.height + 4));
		return card;
	}

	private void copySessionToClipboard()
	{
		if (totalSwitches == 0)
		{
			copyStringToClipboard("=== Combat Switch Grader ===\nNo switches recorded in this session.");
			return;
		}

		double oneTickPct = (oneTickCount * 100.0) / totalSwitches;
		double prayerPct = (prayerCount * 100.0) / totalSwitches;
		double avgScore = (double) totalScore / totalSwitches;
		double lostSeconds = totalLostTicks * 0.6;

		StringBuilder sb = new StringBuilder();
		sb.append("=== Combat Switch Grader Session ===\n");
		sb.append(String.format("Total Switches: %d\n", totalSwitches));
		sb.append(String.format("1-Tick Switches: %d (%.1f%%)\n", oneTickCount, oneTickPct));
		sb.append(String.format("On-Tick Prayers: %d (%.1f%%)\n", prayerCount, prayerPct));
		sb.append(String.format("Total Lost Ticks: %d (%.1fs DPS lost)\n", totalLostTicks, lostSeconds));
		sb.append(String.format("Average Score: %.1f / 100\n", avgScore));
		sb.append(String.format("Rank Breakdown: S: %d | A: %d | B: %d | C: %d | F: %d\n", countS, countA, countB, countC, countF));
		sb.append("====================================");

		copyStringToClipboard(sb.toString());
	}

	private void copyStringToClipboard(String str)
	{
		try
		{
			StringSelection selection = new StringSelection(str);
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, selection);
		}
		catch (Exception ignored)
		{
		}
	}

	private Color getGradeColor(String grade)
	{
		switch (grade)
		{
			case "S": return config.colorS();
			case "A": return config.colorA();
			case "B": return config.colorB();
			case "C": return config.colorC();
			default: return config.colorF();
		}
	}

	private static final class ScrollableContentPanel extends JPanel implements Scrollable
	{
		@Override
		public Dimension getPreferredScrollableViewportSize()
		{
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction)
		{
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction)
		{
			return 48;
		}

		@Override
		public boolean getScrollableTracksViewportWidth()
		{
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight()
		{
			return false;
		}
	}
}
