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

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.runelite.api.EquipmentInventorySlot;

/**
 * Pure tick-state and switch-grading engine for gear swaps, food delays, and attack rhythm.
 */
class SwitchGraderEngine
{
	static final int BUFFER_MAX_SIZE = 25;
	static final int LOOKBACK_MAX_TICKS = 12;
	static final int OUT_OF_COMBAT_RESET_TICKS = 16;

	private final List<TickFrame> tickBuffer = new ArrayList<>();
	private int currentTick = 0;
	private int nextAvailableAttackTick = 0;
	private int lastAttackTick = 0;
	private int pendingFoodDelayThisTick = 0;
	private boolean attackProcessedThisTick = false;

	synchronized void reset()
	{
		currentTick = 0;
		nextAvailableAttackTick = 0;
		lastAttackTick = 0;
		pendingFoodDelayThisTick = 0;
		attackProcessedThisTick = false;
		tickBuffer.clear();
	}

	synchronized void resetCooldownOnly()
	{
		nextAvailableAttackTick = 0;
		lastAttackTick = currentTick;
	}

	synchronized int getCurrentTick()
	{
		return currentTick;
	}

	synchronized int getNextAvailableAttackTick()
	{
		return nextAvailableAttackTick;
	}

	synchronized boolean isAttackProcessedThisTick()
	{
		return attackProcessedThisTick;
	}

	synchronized void onGameTick(Map<EquipmentInventorySlot, Integer> equipped)
	{
		currentTick++;
		tickBuffer.add(new TickFrame(currentTick, equipped));
		if (tickBuffer.size() > BUFFER_MAX_SIZE)
		{
			tickBuffer.remove(0);
		}
		attackProcessedThisTick = false;
		pendingFoodDelayThisTick = 0;
	}

	synchronized void onFoodConsumed(@Nullable String message)
	{
		int delay = isKarambwanMessage(message) ? 2 : 3;
		int effectiveTick = currentTick + 1;
		pendingFoodDelayThisTick += delay;
		if (nextAvailableAttackTick > effectiveTick)
		{
			nextAvailableAttackTick += delay;
		}
		else
		{
			nextAvailableAttackTick = effectiveTick + delay;
		}
	}

	static boolean isKarambwanMessage(@Nullable String message)
	{
		return message != null && message.toLowerCase().contains("karambwan");
	}

	@Nullable
	synchronized SwitchScorecard onAttackAnimation(
		WeaponAttack weaponAttack,
		Map<EquipmentInventorySlot, Integer> currentEquipped,
		int minItemsToGrade,
		boolean prayerOnTick,
		String activePrayerName)
	{
		if (attackProcessedThisTick || weaponAttack == null)
		{
			return null;
		}

		// AnimationChanged fires before GameTick for the in-flight engine tick
		int effectiveTick = currentTick + 1;
		attackProcessedThisTick = true;

		SwitchScorecard scorecard = evaluateSwitch(
			effectiveTick,
			weaponAttack,
			currentEquipped,
			minItemsToGrade,
			prayerOnTick,
			activePrayerName
		);

		lastAttackTick = effectiveTick;
		int attackCooldownTick = effectiveTick + weaponAttack.getAttackSpeedInTicks() + pendingFoodDelayThisTick;
		nextAvailableAttackTick = Math.max(nextAvailableAttackTick, attackCooldownTick);

		return scorecard;
	}

	@Nullable
	private SwitchScorecard evaluateSwitch(
		int effectiveTick,
		WeaponAttack weaponAttack,
		Map<EquipmentInventorySlot, Integer> currentEquipped,
		int minItemsToGrade,
		boolean prayerOnTick,
		String activePrayerName)
	{
		if (tickBuffer.isEmpty())
		{
			return null;
		}

		int minEligibleTick = Math.max(lastAttackTick, effectiveTick - LOOKBACK_MAX_TICKS);
		int lastSwapTick = effectiveTick;
		int firstSwapTick = effectiveTick;
		boolean foundAnyChange = false;
		TickFrame baselineFrame = null;
		Map<EquipmentInventorySlot, Integer> previousEquipped = currentEquipped;

		for (int i = tickBuffer.size() - 1; i >= 0; i--)
		{
			TickFrame frame = tickBuffer.get(i);
			if (frame.getTickNumber() < minEligibleTick)
			{
				break;
			}

			Map<EquipmentInventorySlot, Integer> frameGear = frame.getEquippedItemIds();
			if (!isEquipmentEqual(previousEquipped, frameGear))
			{
				int swapTick = Math.min(effectiveTick, frame.getTickNumber() + 1);
				if (!foundAnyChange)
				{
					lastSwapTick = swapTick;
					foundAnyChange = true;
				}
				firstSwapTick = swapTick;
				baselineFrame = frame;
				previousEquipped = frameGear;
			}
		}

		if (!foundAnyChange || baselineFrame == null)
		{
			return null;
		}

		int itemsSwapped = 0;
		for (EquipmentInventorySlot slot : EquipmentInventorySlot.values())
		{
			int currentId = currentEquipped.getOrDefault(slot, -1);
			int baseId = baselineFrame.getEquippedItemId(slot);
			if (currentId != baseId && currentId > 0)
			{
				itemsSwapped++;
			}
		}

		if (itemsSwapped < minItemsToGrade)
		{
			return null;
		}

		int ticksToSwap = Math.max(1, lastSwapTick - firstSwapTick + 1);

		int ticksLost;
		if (nextAvailableAttackTick > 0 && (effectiveTick - nextAvailableAttackTick) <= OUT_OF_COMBAT_RESET_TICKS)
		{
			ticksLost = Math.max(0, effectiveTick - nextAvailableAttackTick);
		}
		else
		{
			ticksLost = Math.max(0, effectiveTick - lastSwapTick);
		}

		int score = SwitchScorecard.calculateScore(ticksToSwap, prayerOnTick, ticksLost);
		String grade = SwitchScorecard.calculateGrade(score);

		return new SwitchScorecard(
			Instant.now(),
			effectiveTick,
			weaponAttack.getWeaponName(),
			weaponAttack.getCombatStyle(),
			itemsSwapped,
			ticksToSwap,
			prayerOnTick,
			ticksLost,
			score,
			grade,
			prayerOnTick ? activePrayerName : "None"
		);
	}

	private static boolean isEquipmentEqual(Map<EquipmentInventorySlot, Integer> a, Map<EquipmentInventorySlot, Integer> b)
	{
		for (EquipmentInventorySlot slot : EquipmentInventorySlot.values())
		{
			int idA = a.getOrDefault(slot, -1);
			int idB = b.getOrDefault(slot, -1);
			if (idA != idB)
			{
				return false;
			}
		}
		return true;
	}
}
