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

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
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

public class SwitchGraderOverlay extends Overlay
{
	private static final int PADDING_X = 14;
	private static final int PADDING_Y = 10;
	private static final int CORNER_RADIUS = 12;
	private static final long FADE_IN_MS = 120;
	private static final long FADE_OUT_MS = 400;
	private static final Color BG_COLOR = new Color(16, 18, 26, 225);
	private static final Color SUBTITLE_COLOR = new Color(210, 215, 230);
	private static final Stroke BORDER_STROKE = new BasicStroke(1.5f);
	private static final Font FALLBACK_TITLE_FONT = new Font("SansSerif", Font.BOLD, 14);
	private static final Font FALLBACK_SUB_FONT = new Font("SansSerif", Font.PLAIN, 11);

	private static final class DisplayState
	{
		final SwitchScorecard scorecard;
		final long displayStartTimeMs;

		DisplayState(SwitchScorecard scorecard, long displayStartTimeMs)
		{
			this.scorecard = scorecard;
			this.displayStartTimeMs = displayStartTimeMs;
		}
	}

	private final Client client;
	private final CombatSwitchGraderConfig config;

	private volatile DisplayState displayState;
	private final RoundRectangle2D.Float boxShape = new RoundRectangle2D.Float();
	private Color lastBaseGradeColor;
	private Color cachedBorderColor;
	private Dimension cachedDimension = new Dimension();

	@Inject
	public SwitchGraderOverlay(Client client, CombatSwitchGraderConfig config)
	{
		this.client = client;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(Overlay.PRIORITY_HIGH);
	}

	public void displayScorecard(SwitchScorecard scorecard)
	{
		if (scorecard == null)
		{
			displayState = null;
			return;
		}
		displayState = new DisplayState(scorecard, System.currentTimeMillis());
	}

	public void clear()
	{
		displayState = null;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		DisplayState state = displayState;
		if (!config.showOverlay() || state == null)
		{
			return null;
		}

		long now = System.currentTimeMillis();
		long elapsed = now - state.displayStartTimeMs;
		long duration = Math.max(600L, config.overlayDuration());

		if (elapsed >= duration)
		{
			displayState = null;
			return null;
		}

		float alpha = 1.0f;
		if (elapsed < FADE_IN_MS)
		{
			alpha = (float) elapsed / FADE_IN_MS;
		}
		else if (elapsed > (duration - FADE_OUT_MS))
		{
			alpha = (float) (duration - elapsed) / FADE_OUT_MS;
		}
		alpha = Math.max(0.0f, Math.min(1.0f, alpha));

		Player player = client.getLocalPlayer();
		Point canvasPoint = null;
		if (player != null && player.getLocalLocation() != null)
		{
			canvasPoint = Perspective.getCanvasTextLocation(client, graphics, player.getLocalLocation(), "", 220);
		}

		Font titleFont = FontManager.getRunescapeBoldFont();
		Font subFont = FontManager.getRunescapeSmallFont();
		if (titleFont == null)
		{
			titleFont = FALLBACK_TITLE_FONT;
		}
		if (subFont == null)
		{
			subFont = FALLBACK_SUB_FONT;
		}

		SwitchScorecard scorecard = state.scorecard;
		String title = scorecard.getTopDisplayTitle();
		if (config.showScore())
		{
			title += "  " + scorecard.getScore() + " pts";
		}
		String subtitle = scorecard.getBottomDisplayDetails();

		FontMetrics titleFm = graphics.getFontMetrics(titleFont);
		FontMetrics subFm = graphics.getFontMetrics(subFont);

		int textWidth = Math.max(titleFm.stringWidth(title), subFm.stringWidth(subtitle));
		int boxWidth = textWidth + (PADDING_X * 2);
		int boxHeight = titleFm.getHeight() + subFm.getHeight() + (PADDING_Y * 2) + 2;

		int x;
		int y;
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

		x = Math.max(10, Math.min(client.getCanvasWidth() - boxWidth - 10, x));
		y = Math.max(30, Math.min(client.getCanvasHeight() - boxHeight - 10, y));

		Composite originalComposite = graphics.getComposite();
		Stroke originalStroke = graphics.getStroke();
		Object originalAntiAlias = graphics.getRenderingHint(RenderingHints.KEY_ANTIALIASING);

		graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		Color gradeColor = getGradeColor(scorecard.getGrade());
		if (!gradeColor.equals(lastBaseGradeColor))
		{
			lastBaseGradeColor = gradeColor;
			cachedBorderColor = new Color(gradeColor.getRed(), gradeColor.getGreen(), gradeColor.getBlue(), 200);
		}

		boxShape.setRoundRect(x, y, boxWidth, boxHeight, CORNER_RADIUS, CORNER_RADIUS);

		graphics.setColor(BG_COLOR);
		graphics.fill(boxShape);

		graphics.setColor(cachedBorderColor);
		graphics.setStroke(BORDER_STROKE);
		graphics.draw(boxShape);

		int textX = x + PADDING_X;
		int titleY = y + PADDING_Y + titleFm.getAscent();

		graphics.setFont(titleFont);
		graphics.setColor(gradeColor);
		graphics.drawString(title, textX, titleY);

		int subY = titleY + subFm.getHeight() + 2;
		graphics.setFont(subFont);
		graphics.setColor(SUBTITLE_COLOR);
		graphics.drawString(subtitle, textX, subY);

		graphics.setComposite(originalComposite);
		graphics.setStroke(originalStroke);
		if (originalAntiAlias != null)
		{
			graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, originalAntiAlias);
		}

		if (cachedDimension.width != boxWidth || cachedDimension.height != boxHeight)
		{
			cachedDimension = new Dimension(boxWidth, boxHeight);
		}
		return cachedDimension;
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
