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

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.VarbitID;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class SwitchGraderEngineTest
{
	private static Map<EquipmentInventorySlot, Integer> gear(int weapon, int body, int legs, int cape)
	{
		Map<EquipmentInventorySlot, Integer> m = new EnumMap<>(EquipmentInventorySlot.class);
		m.put(EquipmentInventorySlot.WEAPON, weapon);
		m.put(EquipmentInventorySlot.BODY, body);
		m.put(EquipmentInventorySlot.LEGS, legs);
		m.put(EquipmentInventorySlot.CAPE, cape);
		return m;
	}

	@Test
	public void testCampAttacksAreNotRegraded()
	{
		SwitchGraderEngine engine = new SwitchGraderEngine();
		Map<EquipmentInventorySlot, Integer> melee = gear(4151, 11832, 11834, 21295);
		Map<EquipmentInventorySlot, Integer> ranged = gear(25865, 23975, 23979, 22109);

		engine.onGameTick(melee);
		engine.onGameTick(melee);

		WeaponAttack bowfa = new WeaponAttack(AnimationID.HUMAN_BOW, CombatStyleType.RANGED, 4, "Bow of Faerdhinen");
		SwitchScorecard first = engine.onAttackAnimation(bowfa, ranged, 2, true, "Rigour");
		assertNotNull(first);
		assertEquals(4, first.getItemsSwapped());
		assertEquals(1, first.getTicksToSwap());
		assertEquals("S", first.getGrade());
		engine.onGameTick(ranged); // tick 3

		// Camp ticks 4, 5, 6 and follow-up hit on tick 7
		engine.onGameTick(ranged);
		engine.onGameTick(ranged);
		engine.onGameTick(ranged);
		SwitchScorecard campHit = engine.onAttackAnimation(bowfa, ranged, 2, true, "Rigour");
		assertNull("Camp attack must not re-grade previous gear switch", campHit);
	}

	@Test
	public void testOutOfCombatResetsLostTicks()
	{
		SwitchGraderEngine engine = new SwitchGraderEngine();
		Map<EquipmentInventorySlot, Integer> melee = gear(4151, 11832, 11834, 21295);
		Map<EquipmentInventorySlot, Integer> ranged = gear(25865, 23975, 23979, 22109);

		engine.onGameTick(melee);
		WeaponAttack whip = new WeaponAttack(AnimationID.SLAYER_ABYSSAL_WHIP_ATTACK, CombatStyleType.MELEE, 4, "Abyssal Whip");
		engine.onAttackAnimation(whip, melee, 2, true, "Piety");
		engine.onGameTick(melee);

		// Simulate 30 idle ticks out of combat (banking/running)
		for (int i = 0; i < 30; i++)
		{
			engine.onGameTick(melee);
		}

		WeaponAttack bowfa = new WeaponAttack(AnimationID.HUMAN_BOW, CombatStyleType.RANGED, 4, "Bow of Faerdhinen");
		SwitchScorecard afterIdle = engine.onAttackAnimation(bowfa, ranged, 2, true, "Rigour");
		assertNotNull(afterIdle);
		assertEquals(0, afterIdle.getTicksLost());
		assertEquals("S", afterIdle.getGrade());
	}

	@Test
	public void testMidSwitchHesitationCountsFullSwitch()
	{
		SwitchGraderEngine engine = new SwitchGraderEngine();
		Map<EquipmentInventorySlot, Integer> melee = gear(4151, 11832, 11834, 21295);
		Map<EquipmentInventorySlot, Integer> partial = gear(4151, 23975, 23979, 21295);
		Map<EquipmentInventorySlot, Integer> ranged = gear(25865, 23975, 23979, 22109);

		engine.onGameTick(melee);   // tick 1
		engine.onGameTick(partial); // tick 2: swapped 2 items
		engine.onGameTick(partial); // tick 3: hesitated 1 tick

		WeaponAttack bowfa = new WeaponAttack(AnimationID.HUMAN_BOW, CombatStyleType.RANGED, 4, "Bow of Faerdhinen");
		SwitchScorecard card = engine.onAttackAnimation(bowfa, ranged, 2, true, "Rigour"); // tick 4: finished remaining 2 items + attacked
		assertNotNull(card);
		assertEquals(4, card.getItemsSwapped());
		assertEquals(3, card.getTicksToSwap());
	}

	@Test
	public void testFoodDelaysAndKarambwanAndSameTickAttack()
	{
		SwitchGraderEngine engine = new SwitchGraderEngine();
		Map<EquipmentInventorySlot, Integer> melee = gear(4151, 11832, 11834, 21295);
		engine.onGameTick(melee); // tick 1

		WeaponAttack whip = new WeaponAttack(AnimationID.SLAYER_ABYSSAL_WHIP_ATTACK, CombatStyleType.MELEE, 4, "Abyssal Whip");
		engine.onAttackAnimation(whip, melee, 2, true, "Piety"); // effective tick 2 -> nextAvailable = 6
		assertEquals(6, engine.getNextAvailableAttackTick());
		engine.onGameTick(melee); // tick 2

		// On tick 3, combo-eat Shark (+3) + Karambwan (+2)
		engine.onFoodConsumed("You eat the shark.");
		assertEquals(9, engine.getNextAvailableAttackTick());
		engine.onFoodConsumed("You eat the karambwan.");
		assertEquals(11, engine.getNextAvailableAttackTick());
		engine.onGameTick(melee); // tick 3

		// Same-tick eat + attack: food arrives before AnimationChanged on tick 11
		for (int t = 4; t <= 10; t++)
		{
			engine.onGameTick(melee);
		}
		engine.onFoodConsumed("You eat the shark.");
		engine.onAttackAnimation(whip, melee, 2, true, "Piety"); // effective tick 11, +4 whip +3 shark = 18
		assertEquals(18, engine.getNextAvailableAttackTick());
	}

	@Test
	public void testChatMessageFiltersPublicChat()
	{
		CombatSwitchGraderPlugin plugin = new CombatSwitchGraderPlugin();
		SwitchGraderEngine engine = plugin.getEngine();

		ChatMessage publicChat = new ChatMessage(null, ChatMessageType.PUBLICCHAT, "OtherPlayer", "You eat the shark.", "", 0);
		plugin.onChatMessage(publicChat);
		assertEquals(0, engine.getNextAvailableAttackTick());

		ChatMessage spamChat = new ChatMessage(null, ChatMessageType.SPAM, "", "You eat the karambwan.", "", 0);
		plugin.onChatMessage(spamChat);
		assertEquals(3, engine.getNextAvailableAttackTick());
	}

	@Test
	public void testRoyalTitansAndLowerTierPrayers()
	{
		Client client = Mockito.mock(Client.class);
		CombatSwitchGraderPlugin plugin = new CombatSwitchGraderPlugin();
		plugin.setClientForTesting(client);

		Mockito.when(client.getVarbitValue(VarbitID.PRAYER_DEADEYE)).thenReturn(1);
		Mockito.when(client.getVarbitValue(VarbitID.PRAYER_MYSTICVIGOUR)).thenReturn(1);
		Mockito.when(client.getVarbitValue(VarbitID.PRAYER_ULTIMATESTRENGTH)).thenReturn(1);

		assertEquals("Deadeye", plugin.getActiveOffensivePrayerName(CombatStyleType.RANGED));
		assertEquals("Mystic Vigour", plugin.getActiveOffensivePrayerName(CombatStyleType.MAGIC));
		assertEquals("Ultimate Strength", plugin.getActiveOffensivePrayerName(CombatStyleType.MELEE));
	}

	@Test
	public void testPanelAccumulatesPastFiftySwitchesAndTickFrameEmptyMap()
	{
		TickFrame empty = new TickFrame(1, Collections.emptyMap());
		assertEquals(-1, empty.getEquippedItemId(EquipmentInventorySlot.WEAPON));

		CombatSwitchGraderConfig config = Mockito.mock(CombatSwitchGraderConfig.class);
		SwitchGraderPanel panel = new SwitchGraderPanel(null, config);
		for (int i = 0; i < 60; i++)
		{
			panel.recordScorecard(new SwitchScorecard(
				null, i + 1, "Abyssal Whip", CombatStyleType.MELEE, 4, 1, true, 1, 90, "A", "Piety"));
		}

		assertEquals(60, panel.getTotalSwitches());
		assertEquals(60, panel.getTotalLostTicks());
		assertEquals(50, panel.getVisibleHistorySize());
	}
}
