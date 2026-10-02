/*
 * Copyright (c) 2026, daniel-cook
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
package net.runelite.client.plugins.combatswitchgrader;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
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
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

public class SwitchGraderPanel extends PluginPanel
{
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

	public SwitchGraderPanel(CombatSwitchGraderPlugin plugin, CombatSwitchGraderConfig config)
	{
		super(false);
		this.plugin = plugin;
		this.config = config;

		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel contentPanel = new JPanel();
		contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
		contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
		contentPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);

		// Header Section
		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
		headerPanel.setBorder(new EmptyBorder(0, 0, 10, 0));

		JLabel titleLabel = new JLabel("Combat Switch Grader");
		titleLabel.setFont(FontManager.getRunescapeBoldFont());
		titleLabel.setForeground(Color.WHITE);
		headerPanel.add(titleLabel, BorderLayout.WEST);

		contentPanel.add(headerPanel);

		// Summary Stats Card
		JPanel statsCard = createStatsCard();
		contentPanel.add(statsCard);
		contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

		// Action Buttons (Copy Stats & Reset)
		JPanel actionsPanel = new JPanel(new GridLayout(1, 2, 8, 0));
		actionsPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);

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

		// History Feed Header
		JLabel historyTitle = new JLabel("Recent Switches");
		historyTitle.setFont(FontManager.getRunescapeBoldFont());
		historyTitle.setForeground(Color.WHITE);
		historyTitle.setBorder(new EmptyBorder(4, 0, 6, 0));
		contentPanel.add(historyTitle);

		// History List
		historyListPanel.setLayout(new BoxLayout(historyListPanel, BoxLayout.Y_AXIS));
		historyListPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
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

		return card;
	}

	private JPanel createStatRow(String title, JLabel valueLabel)
	{
		JPanel row = new JPanel(new BorderLayout());
		row.setBackground(ColorScheme.DARKER_GRAY_COLOR);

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
		SwingUtilities.invokeLater(() -> {
			history.add(0, scorecard);
			if (history.size() > 50)
			{
				history.remove(history.size() - 1);
			}
			updateStats();
			refreshHistoryUi();
		});
	}

	public void resetSession()
	{
		SwingUtilities.invokeLater(() -> {
			history.clear();
			updateStats();
			refreshHistoryUi();
		});
	}

	private void updateStats()
	{
		int count = history.size();
		if (count == 0)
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

		int oneTickCount = 0;
		int prayerCount = 0;
		int totalLostTicks = 0;
		int totalScore = 0;
		int countS = 0, countA = 0, countB = 0, countC = 0, countF = 0;

		for (SwitchScorecard s : history)
		{
			if (s.getTicksToSwap() <= 1)
			{
				oneTickCount++;
			}
			if (s.isPrayerOnTick())
			{
				prayerCount++;
			}
			totalLostTicks += s.getTicksLost();
			totalScore += s.getScore();

			switch (s.getGrade())
			{
				case "S": countS++; break;
				case "A": countA++; break;
				case "B": countB++; break;
				case "C": countC++; break;
				default: countF++; break;
			}
		}

		double oneTickPct = (oneTickCount * 100.0) / count;
		double prayerPct = (prayerCount * 100.0) / count;
		double avgScore = (double) totalScore / count;
		double lostSeconds = totalLostTicks * 0.6;

		totalSwitchesLabel.setText(String.valueOf(count));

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
		JPanel card = new JPanel(new BorderLayout(8, 0));
		card.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		Color gradeColor = getGradeColor(scorecard.getGrade());

		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(gradeColor, 1),
			new EmptyBorder(6, 6, 6, 6)
		));

		// Grade Badge on Left
		JLabel gradeBadge = new JLabel("[" + scorecard.getGrade() + "]", SwingConstants.CENTER);
		gradeBadge.setFont(FontManager.getRunescapeBoldFont());
		gradeBadge.setForeground(gradeColor);
		gradeBadge.setPreferredSize(new Dimension(28, 28));
		card.add(gradeBadge, BorderLayout.WEST);

		// Center info
		JPanel centerPanel = new JPanel();
		centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
		centerPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);

		String topText = scorecard.getWeaponName() + " (" + scorecard.getCombatStyle().getDisplayName() + ")";
		JLabel titleLabel = new JLabel(topText);
		titleLabel.setFont(FontManager.getRunescapeSmallFont());
		titleLabel.setForeground(Color.WHITE);
		centerPanel.add(titleLabel);

		String detailsText = scorecard.getItemsSwapped() + "-way (" + scorecard.getTicksToSwap() + "t) | "
			+ (scorecard.isPrayerOnTick() ? "Prayer: OK" : "Prayer: Off")
			+ " | " + scorecard.getTicksLost() + " lost";
		JLabel detailsLabel = new JLabel(detailsText);
		detailsLabel.setFont(FontManager.getRunescapeSmallFont());
		detailsLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		centerPanel.add(detailsLabel);

		card.add(centerPanel, BorderLayout.CENTER);

		// Right info (Score & Time)
		JPanel rightPanel = new JPanel();
		rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
		rightPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);

		JLabel scoreLabel = new JLabel(scorecard.getScore() + " pts", SwingConstants.RIGHT);
		scoreLabel.setFont(FontManager.getRunescapeBoldFont());
		scoreLabel.setForeground(gradeColor);
		rightPanel.add(scoreLabel);

		JLabel timeLabel = new JLabel(TIME_FORMATTER.format(scorecard.getTimestamp()), SwingConstants.RIGHT);
		timeLabel.setFont(FontManager.getRunescapeSmallFont());
		timeLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		rightPanel.add(timeLabel);

		card.add(rightPanel, BorderLayout.EAST);
		return card;
	}

	private void copySessionToClipboard()
	{
		int count = history.size();
		if (count == 0)
		{
			copyStringToClipboard("=== Combat Switch Grader ===\nNo switches recorded in this session.");
			return;
		}

		int oneTickCount = 0;
		int prayerCount = 0;
		int totalLostTicks = 0;
		int totalScore = 0;
		int countS = 0, countA = 0, countB = 0, countC = 0, countF = 0;

		for (SwitchScorecard s : history)
		{
			if (s.getTicksToSwap() <= 1) oneTickCount++;
			if (s.isPrayerOnTick()) prayerCount++;
			totalLostTicks += s.getTicksLost();
			totalScore += s.getScore();

			switch (s.getGrade())
			{
				case "S": countS++; break;
				case "A": countA++; break;
				case "B": countB++; break;
				case "C": countC++; break;
				default: countF++; break;
			}
		}

		double oneTickPct = (oneTickCount * 100.0) / count;
		double prayerPct = (prayerCount * 100.0) / count;
		double avgScore = (double) totalScore / count;
		double lostSeconds = totalLostTicks * 0.6;

		StringBuilder sb = new StringBuilder();
		sb.append("=== Combat Switch Grader Session ===\n");
		sb.append(String.format("Total Switches: %d\n", count));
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
}
