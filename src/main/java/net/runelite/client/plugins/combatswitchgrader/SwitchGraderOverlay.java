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

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;

public class SwitchGraderOverlay extends Overlay
{
	private static final int PADDING_X = 14;
	private static final int PADDING_Y = 10;
	private static final int CORNER_RADIUS = 12;

	private final Client client;
	private final CombatSwitchGraderConfig config;

	private SwitchScorecard currentScorecard;
	private long displayStartTime;

	@Inject
	public SwitchGraderOverlay(Client client, CombatSwitchGraderConfig config)
	{
		this.client = client;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(OverlayPriority.HIGH);
	}

	public void displayScorecard(SwitchScorecard scorecard)
	{
		this.currentScorecard = scorecard;
		this.displayStartTime = System.currentTimeMillis();
	}

	public void clear()
	{
		this.currentScorecard = null;
		this.displayStartTime = 0;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showOverlay() || currentScorecard == null)
		{
			return null;
		}

		long now = System.currentTimeMillis();
		long elapsed = now - displayStartTime;
		long duration = config.overlayDuration();

		if (elapsed >= duration)
		{
			currentScorecard = null;
			return null;
		}

		// Calculate smooth alpha fade
		float alpha = 1.0f;
		long fadeInTime = 120;
		long fadeOutTime = 400;

		if (elapsed < fadeInTime)
		{
			alpha = (float) elapsed / fadeInTime;
		}
		else if (elapsed > (duration - fadeOutTime))
		{
			alpha = (float) (duration - elapsed) / fadeOutTime;
		}
		alpha = Math.max(0.0f, Math.min(1.0f, alpha));

		// Find toast position: above player or canvas center
		int x, y;
		Player player = client.getLocalPlayer();
		Point canvasPoint = null;
		if (player != null && player.getLocalLocation() != null)
		{
			canvasPoint = Perspective.getCanvasTextLocation(client, graphics, player.getLocalLocation(), "SWITCH", 220);
		}

		Font titleFont = FontManager.getRunescapeBoldFont();
		Font subFont = FontManager.getRunescapeSmallFont();
		if (titleFont == null)
		{
			titleFont = new Font("SansSerif", Font.BOLD, 14);
		}
		if (subFont == null)
		{
			subFont = new Font("SansSerif", Font.PLAIN, 11);
		}

		String title = currentScorecard.getTopDisplayTitle();
		if (config.showScore())
		{
			title += "  " + currentScorecard.getScore() + " pts";
		}
		String subtitle = currentScorecard.getBottomDisplayDetails();

		FontMetrics titleFm = graphics.getFontMetrics(titleFont);
		FontMetrics subFm = graphics.getFontMetrics(subFont);

		int textWidth = Math.max(titleFm.stringWidth(title), subFm.stringWidth(subtitle));
		int boxWidth = textWidth + (PADDING_X * 2);
		int boxHeight = titleFm.getHeight() + subFm.getHeight() + (PADDING_Y * 2) + 2;

		if (canvasPoint != null)
		{
			x = canvasPoint.getX() - (boxWidth / 2);
			y = canvasPoint.getY() - boxHeight;
		}
		else
		{
			x = (client.getCanvasWidth() - boxWidth) / 2;
			y = 90;
		}

		// Keep within canvas bounds
		x = Math.max(10, Math.min(client.getCanvasWidth() - boxWidth - 10, x));
		y = Math.max(30, Math.min(client.getCanvasHeight() - boxHeight - 10, y));

		Composite originalComposite = graphics.getComposite();
		graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		// Background box with rich glassmorphism dark tone
		Color gradeColor = getGradeColor(currentScorecard.getGrade());
		Color bgColor = new Color(16, 18, 26, 225);
		RoundRectangle2D box = new RoundRectangle2D.Float(x, y, boxWidth, boxHeight, CORNER_RADIUS, CORNER_RADIUS);

		graphics.setColor(bgColor);
		graphics.fill(box);

		// Glowing accent border matching grade
		graphics.setColor(new Color(gradeColor.getRed(), gradeColor.getGreen(), gradeColor.getBlue(), 200));
		graphics.setStroke(new BasicStroke(1.5f));
		graphics.draw(box);

		// Top line: Grade & Title
		int textX = x + PADDING_X;
		int titleY = y + PADDING_Y + titleFm.getAscent();

		graphics.setFont(titleFont);
		graphics.setColor(gradeColor);
		graphics.drawString(title, textX, titleY);

		// Bottom line: Detailed metrics breakdown
		int subY = titleY + subFm.getHeight() + 2;
		graphics.setFont(subFont);
		graphics.setColor(new Color(210, 215, 230));
		graphics.drawString(subtitle, textX, subY);

		graphics.setComposite(originalComposite);
		return new Dimension(boxWidth, boxHeight);
	}

	public Color getGradeColor(String grade)
	{
		switch (grade)
		{
			case "S":
				return config.colorS();
			case "A":
				return config.colorA();
			case "B":
				return config.colorB();
			case "C":
				return config.colorC();
			default:
				return config.colorF();
		}
	}
}
