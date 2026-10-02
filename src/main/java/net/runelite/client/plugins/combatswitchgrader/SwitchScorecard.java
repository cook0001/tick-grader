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

import java.time.Instant;
import lombok.Getter;

@Getter
public class SwitchScorecard
{
	private final Instant timestamp;
	private final int attackTick;
	private final String weaponName;
	private final CombatStyleType combatStyle;
	private final int itemsSwapped;
	private final int ticksToSwap;
	private final boolean prayerOnTick;
	private final int ticksLost;
	private final int score;
	private final String grade;
	private final String activeOffensivePrayer;

	public SwitchScorecard(
		int attackTick,
		String weaponName,
		int itemsSwapped,
		int ticksToSwap,
		boolean prayerOnTick,
		int ticksLost,
		int score,
		String grade)
	{
		this(Instant.now(), attackTick, weaponName, CombatStyleType.MELEE, itemsSwapped, ticksToSwap, prayerOnTick, ticksLost, score, grade, "");
	}

	public SwitchScorecard(
		Instant timestamp,
		int attackTick,
		String weaponName,
		CombatStyleType combatStyle,
		int itemsSwapped,
		int ticksToSwap,
		boolean prayerOnTick,
		int ticksLost,
		int score,
		String grade,
		String activeOffensivePrayer)
	{
		this.timestamp = timestamp != null ? timestamp : Instant.now();
		this.attackTick = attackTick;
		this.weaponName = weaponName != null ? weaponName : "Unknown Weapon";
		this.combatStyle = combatStyle != null ? combatStyle : CombatStyleType.MELEE;
		this.itemsSwapped = itemsSwapped;
		this.ticksToSwap = ticksToSwap;
		this.prayerOnTick = prayerOnTick;
		this.ticksLost = ticksLost;
		this.score = score;
		this.grade = grade != null ? grade : calculateGrade(score);
		this.activeOffensivePrayer = activeOffensivePrayer != null ? activeOffensivePrayer : "";
	}

	public static int calculateScore(int ticksToSwap, boolean prayerOnTick, int ticksLost)
	{
		int speedPoints;
		if (ticksToSwap <= 1)
		{
			speedPoints = 50;
		}
		else if (ticksToSwap == 2)
		{
			speedPoints = 25;
		}
		else
		{
			speedPoints = 0;
		}

		int prayerPoints = prayerOnTick ? 30 : 0;

		int rhythmPoints;
		if (ticksLost <= 0)
		{
			rhythmPoints = 20;
		}
		else if (ticksLost == 1)
		{
			rhythmPoints = 10;
		}
		else
		{
			rhythmPoints = 0;
		}

		return speedPoints + prayerPoints + rhythmPoints;
	}

	public static String calculateGrade(int score)
	{
		if (score >= 100)
		{
			return "S";
		}
		else if (score >= 80)
		{
			return "A";
		}
		else if (score >= 65)
		{
			return "B";
		}
		else if (score >= 50)
		{
			return "C";
		}
		else
		{
			return "F";
		}
	}

	public String getTopDisplayTitle()
	{
		switch (grade)
		{
			case "S":
				return "[" + grade + "] PERFECT SWITCH";
			case "A":
				return "[" + grade + "] CLEAN SWITCH";
			case "B":
				return "[" + grade + "] GOOD SWITCH";
			case "C":
				return "[" + grade + "] HESITANT SWITCH";
			default:
				return "[" + grade + "] POOR SWITCH";
		}
	}

	public String getBottomDisplayDetails()
	{
		String prayerDesc = prayerOnTick
			? (activeOffensivePrayer.isEmpty() ? "On-Tick" : activeOffensivePrayer + ": On-Tick")
			: "Off-Tick";
		return itemsSwapped + "-Way (" + ticksToSwap + "-Tick) | " + prayerDesc + " | Lost Ticks: " + ticksLost;
	}
}
