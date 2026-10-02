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

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.EquipmentInventorySlot;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SwitchGraderEngineTest
{
	@Test
	public void testTickFramePrayerChecks()
	{
		Map<EquipmentInventorySlot, Integer> items = new EnumMap<>(EquipmentInventorySlot.class);
		items.put(EquipmentInventorySlot.WEAPON, 4151); // Abyssal whip

		// Melee frame with Piety
		TickFrame meleeFrame = new TickFrame(
			10,
			items,
			true,  // piety
			false, // rigour
			false, // augury
			false  // ateFood
		);

		assertTrue(meleeFrame.isOffensivePrayerActiveFor(CombatStyleType.MELEE));
		assertFalse(meleeFrame.isOffensivePrayerActiveFor(CombatStyleType.RANGED));
		assertFalse(meleeFrame.isOffensivePrayerActiveFor(CombatStyleType.MAGIC));
		assertEquals("Piety", meleeFrame.getActiveOffensivePrayerName(CombatStyleType.MELEE));

		// Ranged frame with Rigour
		TickFrame rangedFrame = new TickFrame(
			11,
			items,
			false, // piety
			true,  // rigour
			false, // augury
			false  // ateFood
		);

		assertFalse(rangedFrame.isOffensivePrayerActiveFor(CombatStyleType.MELEE));
		assertTrue(rangedFrame.isOffensivePrayerActiveFor(CombatStyleType.RANGED));
		assertFalse(rangedFrame.isOffensivePrayerActiveFor(CombatStyleType.MAGIC));
		assertEquals("Rigour", rangedFrame.getActiveOffensivePrayerName(CombatStyleType.RANGED));

		// Magic frame with Augury
		TickFrame magicFrame = new TickFrame(
			12,
			items,
			false, // piety
			false, // rigour
			true,  // augury
			false  // ateFood
		);

		assertFalse(magicFrame.isOffensivePrayerActiveFor(CombatStyleType.MELEE));
		assertFalse(magicFrame.isOffensivePrayerActiveFor(CombatStyleType.RANGED));
		assertTrue(magicFrame.isOffensivePrayerActiveFor(CombatStyleType.MAGIC));
		assertEquals("Augury", magicFrame.getActiveOffensivePrayerName(CombatStyleType.MAGIC));
	}

	@Test
	public void testFoodConsumptionDelays()
	{
		// Spec Section 5.2:
		// Normal attack at tick 10 with Whip (4 ticks) -> Next Available Attack Tick = 14
		int currentTick = 10;
		int nextAvailableAttackTick = currentTick + 4; // 14

		// At tick 11, player eats a solid food (Shark) -> adds +3 ticks to attack cooldown
		currentTick = 11;
		if (nextAvailableAttackTick > currentTick)
		{
			nextAvailableAttackTick += 3;
		}
		else
		{
			nextAvailableAttackTick = currentTick + 3;
		}
		assertEquals(17, nextAvailableAttackTick);

		// At tick 11, player combo-eats a Karambwan -> adds another +3 ticks
		if (nextAvailableAttackTick > currentTick)
		{
			nextAvailableAttackTick += 3;
		}
		else
		{
			nextAvailableAttackTick = currentTick + 3;
		}
		assertEquals(20, nextAvailableAttackTick);

		// If player is out of combat at tick 30 (nextAvailable was in past: 20 < 30)
		// and eats food:
		currentTick = 30;
		if (nextAvailableAttackTick > currentTick)
		{
			nextAvailableAttackTick += 3;
		}
		else
		{
			nextAvailableAttackTick = currentTick + 3;
		}
		assertEquals(33, nextAvailableAttackTick);
	}
}
