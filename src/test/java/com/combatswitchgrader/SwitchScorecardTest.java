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

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class SwitchScorecardTest
{
	@Test
	public void testPerfectSwitchScoreAndGrade()
	{
		int score = SwitchScorecard.calculateScore(1, true, 0);
		assertEquals(100, score);
		assertEquals("S", SwitchScorecard.calculateGrade(score));
	}

	@Test
	public void testHesitantOneTickSwitch()
	{
		int score = SwitchScorecard.calculateScore(1, true, 2);
		assertEquals(80, score);
		assertEquals("A", SwitchScorecard.calculateGrade(score));
	}

	@Test
	public void testTwoTickCleanSwitch()
	{
		int score = SwitchScorecard.calculateScore(2, true, 0);
		assertEquals(75, score);
		assertEquals("B", SwitchScorecard.calculateGrade(score));
	}

	@Test
	public void testMultiTickCleanSwitch()
	{
		int score = SwitchScorecard.calculateScore(3, true, 0);
		assertEquals(50, score);
		assertEquals("C", SwitchScorecard.calculateGrade(score));
	}

	@Test
	public void testFailedSwitch()
	{
		int score = SwitchScorecard.calculateScore(3, false, 2);
		assertEquals(0, score);
		assertEquals("F", SwitchScorecard.calculateGrade(score));
	}

	@Test
	public void testScorecardDisplayStrings()
	{
		SwitchScorecard scorecard = new SwitchScorecard(
			null,
			100,
			"Bow of Faerdhinen",
			CombatStyleType.RANGED,
			6,
			1,
			true,
			0,
			100,
			"S",
			"Rigour"
		);

		assertEquals("[S] PERFECT SWITCH", scorecard.getTopDisplayTitle());
		assertEquals("6-Way (1-Tick) | Rigour: On-Tick | Lost Ticks: 0", scorecard.getBottomDisplayDetails());
	}
}
