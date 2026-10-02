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

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class WeaponAnimationLookupTest
{
	@Test
	public void testMeleeWeaponCatalog()
	{
		// Abyssal Whip (1658) -> 4 ticks, Melee
		WeaponAttack whip = WeaponAnimationLookup.findWeaponAttack(1658, "Abyssal whip", false);
		assertNotNull(whip);
		assertEquals(CombatStyleType.MELEE, whip.getCombatStyle());
		assertEquals(4, whip.getAttackSpeedInTicks());

		// Osmumten's Fang (9471) -> 5 ticks, Melee
		WeaponAttack fang = WeaponAnimationLookup.findWeaponAttack(9471, "Osmumten's fang", false);
		assertNotNull(fang);
		assertEquals(CombatStyleType.MELEE, fang.getCombatStyle());
		assertEquals(5, fang.getAttackSpeedInTicks());

		// Scythe of Vitur (8056) -> 5 ticks, Melee
		WeaponAttack scythe = WeaponAnimationLookup.findWeaponAttack(8056, "Scythe of vitur", false);
		assertNotNull(scythe);
		assertEquals(CombatStyleType.MELEE, scythe.getCombatStyle());
		assertEquals(5, scythe.getAttackSpeedInTicks());

		// Dragon Dagger Spec (1062) -> 4 ticks, Melee
		WeaponAttack dds = WeaponAnimationLookup.findWeaponAttack(1062, "Dragon dagger", false);
		assertNotNull(dds);
		assertEquals(CombatStyleType.MELEE, dds.getCombatStyle());
		assertEquals(4, dds.getAttackSpeedInTicks());

		// Dragon Claws Spec (7514) -> 4 ticks, Melee
		WeaponAttack claws = WeaponAnimationLookup.findWeaponAttack(7514, "Dragon claws", false);
		assertNotNull(claws);
		assertEquals(CombatStyleType.MELEE, claws.getCombatStyle());
		assertEquals(4, claws.getAttackSpeedInTicks());

		// Godswords (7644) -> 6 ticks, Melee
		WeaponAttack ags = WeaponAnimationLookup.findWeaponAttack(7644, "Armadyl godsword", false);
		assertNotNull(ags);
		assertEquals(CombatStyleType.MELEE, ags.getCombatStyle());
		assertEquals(6, ags.getAttackSpeedInTicks());
	}

	@Test
	public void testSharedBowAnimationResolution()
	{
		// Bowfa (anim 426) -> 4 ticks
		WeaponAttack bowfa = WeaponAnimationLookup.findWeaponAttack(426, "Bow of faerdhinen", false);
		assertNotNull(bowfa);
		assertEquals(CombatStyleType.RANGED, bowfa.getCombatStyle());
		assertEquals(4, bowfa.getAttackSpeedInTicks());

		// Twisted Bow (anim 426) -> 5 ticks
		WeaponAttack tbow = WeaponAnimationLookup.findWeaponAttack(426, "Twisted bow", false);
		assertNotNull(tbow);
		assertEquals(CombatStyleType.RANGED, tbow.getCombatStyle());
		assertEquals(5, tbow.getAttackSpeedInTicks());
	}

	@Test
	public void testBlowpipePvmVsPvpSpeed()
	{
		// Blowpipe in PvM mode -> 2 ticks
		WeaponAttack pvmBlowpipe = WeaponAnimationLookup.findWeaponAttack(5061, "Toxic blowpipe", false);
		assertNotNull(pvmBlowpipe);
		assertEquals(2, pvmBlowpipe.getAttackSpeedInTicks());

		// Blowpipe in PvP mode -> 3 ticks
		WeaponAttack pvpBlowpipe = WeaponAnimationLookup.findWeaponAttack(5061, "Toxic blowpipe", true);
		assertNotNull(pvpBlowpipe);
		assertEquals(3, pvpBlowpipe.getAttackSpeedInTicks());
	}

	@Test
	public void testMagicCatalog()
	{
		// Powered Staff (1167) -> 4 ticks
		WeaponAttack trident = WeaponAnimationLookup.findWeaponAttack(1167, "Trident of the swamp", false);
		assertNotNull(trident);
		assertEquals(CombatStyleType.MAGIC, trident.getCombatStyle());
		assertEquals(4, trident.getAttackSpeedInTicks());

		// Tumeken's Shadow (9493) -> 5 ticks
		WeaponAttack shadow = WeaponAnimationLookup.findWeaponAttack(9493, "Tumeken's shadow", false);
		assertNotNull(shadow);
		assertEquals(CombatStyleType.MAGIC, shadow.getCombatStyle());
		assertEquals(5, shadow.getAttackSpeedInTicks());

		// Ancient Barrage (1979) -> 5 ticks
		WeaponAttack barrage = WeaponAnimationLookup.findWeaponAttack(1979, "Kodai wand", false);
		assertNotNull(barrage);
		assertEquals(CombatStyleType.MAGIC, barrage.getCombatStyle());
		assertEquals(5, barrage.getAttackSpeedInTicks());
	}

	@Test
	public void testTwoHandedWeaponDetection()
	{
		assertTrue(WeaponAnimationLookup.isTwoHanded(0, "Bow of faerdhinen", null));
		assertTrue(WeaponAnimationLookup.isTwoHanded(0, "Twisted bow", null));
		assertTrue(WeaponAnimationLookup.isTwoHanded(0, "Scythe of vitur", null));
		assertTrue(WeaponAnimationLookup.isTwoHanded(0, "Toxic blowpipe", null));
		assertTrue(WeaponAnimationLookup.isTwoHanded(0, "Elder maul", null));
		assertTrue(WeaponAnimationLookup.isTwoHanded(0, "Colossal blade", null));
		assertTrue(WeaponAnimationLookup.isTwoHanded(0, "Armadyl godsword", null));
	}
}
