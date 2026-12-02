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

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup("combatswitchgrader")
public interface CombatSwitchGraderConfig extends Config
{
	@ConfigSection(
		name = "HUD Overlay",
		description = "Settings for the floating judgment toast overlay",
		position = 0
	)
	String overlaySection = "overlaySection";

	@ConfigItem(
		position = 1,
		keyName = "showOverlay",
		name = "Show HUD Overlay",
		description = "Display the floating judgment toast upon attacking after a gear swap",
		section = overlaySection
	)
	default boolean showOverlay()
	{
		return true;
	}

	@Range(min = 600, max = 10000)
	@ConfigItem(
		position = 2,
		keyName = "overlayDuration",
		name = "Overlay Duration",
		description = "How long (in milliseconds) the judgment overlay is displayed",
		section = overlaySection
	)
	@Units(Units.MILLISECONDS)
	default int overlayDuration()
	{
		return 1800;
	}

	@ConfigItem(
		position = 3,
		keyName = "showScore",
		name = "Show Numeric Score",
		description = "Show the exact score (out of 100) next to the letter grade",
		section = overlaySection
	)
	default boolean showScore()
	{
		return true;
	}

	@ConfigSection(
		name = "Grading Rules",
		description = "Switch detection and combat options",
		position = 10
	)
	String gradingSection = "gradingSection";

	@Range(min = 1, max = 8)
	@ConfigItem(
		position = 11,
		keyName = "minItemsToGrade",
		name = "Min Items Swapped",
		description = "Minimum number of items swapped to trigger a switch scorecard",
		section = gradingSection
	)
	default int minItemsToGrade()
	{
		return 2;
	}

	@ConfigItem(
		position = 12,
		keyName = "blowpipePvpMode",
		name = "Blowpipe PvP Speed (3-tick)",
		description = "Treat Toxic Blowpipe as 3-tick (PvP) instead of 2-tick (PvM Rapid)",
		section = gradingSection
	)
	default boolean blowpipePvpMode()
	{
		return false;
	}

	@ConfigItem(
		position = 13,
		keyName = "printToChat",
		name = "Print to Game Chat",
		description = "Output switch grade summaries to your in-game chat box",
		section = gradingSection
	)
	default boolean printToChat()
	{
		return false;
	}

	@ConfigItem(
		position = 14,
		keyName = "playPerfectSwitchSound",
		name = "S-Rank Sound Effect",
		description = "Play an in-game chime when you score an S-rank switch",
		section = gradingSection
	)
	default boolean playPerfectSwitchSound()
	{
		return true;
	}

	@ConfigSection(
		name = "Grade Colors",
		description = "Color customization for letter grades",
		position = 20
	)
	String colorsSection = "colorsSection";

	@ConfigItem(
		position = 21,
		keyName = "colorS",
		name = "Grade S (Perfect)",
		description = "Color used for Grade S toasts and badges",
		section = colorsSection
	)
	default Color colorS()
	{
		return new Color(255, 215, 0);
	}

	@ConfigItem(
		position = 22,
		keyName = "colorA",
		name = "Grade A (Clean)",
		description = "Color used for Grade A toasts and badges",
		section = colorsSection
	)
	default Color colorA()
	{
		return new Color(46, 204, 113);
	}

	@ConfigItem(
		position = 23,
		keyName = "colorB",
		name = "Grade B (Good)",
		description = "Color used for Grade B toasts and badges",
		section = colorsSection
	)
	default Color colorB()
	{
		return new Color(241, 196, 15);
	}

	@ConfigItem(
		position = 24,
		keyName = "colorC",
		name = "Grade C (Hesitant)",
		description = "Color used for Grade C toasts and badges",
		section = colorsSection
	)
	default Color colorC()
	{
		return new Color(230, 126, 34);
	}

	@ConfigItem(
		position = 25,
		keyName = "colorF",
		name = "Grade F (Poor)",
		description = "Color used for Grade F toasts and badges",
		section = colorsSection
	)
	default Color colorF()
	{
		return new Color(231, 76, 60);
	}
}
