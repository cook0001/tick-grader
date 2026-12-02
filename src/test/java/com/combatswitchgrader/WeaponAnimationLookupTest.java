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

import net.runelite.api.gameval.AnimationID;
import net.runelite.client.game.ItemEquipmentStats;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemStats;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class WeaponAnimationLookupTest
{
	@Test
	public void testMeleeWeaponCatalog()
	{
		WeaponAttack whip = WeaponAnimationLookup.findWeaponAttack(AnimationID.SLAYER_ABYSSAL_WHIP_ATTACK, "Abyssal whip", false);
		assertNotNull(whip);
		assertEquals(CombatStyleType.MELEE, whip.getCombatStyle());
		assertEquals(4, whip.getAttackSpeedInTicks());

		WeaponAttack fang = WeaponAnimationLookup.findWeaponAttack(AnimationID.HUMAN_OSMUMTENS_FANG, "Osmumten's fang", false);
		assertNotNull(fang);
		assertEquals(CombatStyleType.MELEE, fang.getCombatStyle());
		assertEquals(5, fang.getAttackSpeedInTicks());

		WeaponAttack agsSpec = WeaponAnimationLookup.findWeaponAttack(AnimationID.AGS_SPECIAL_PLAYER, "Armadyl godsword", false);
		assertNotNull(agsSpec);
		assertEquals(CombatStyleType.MELEE, agsSpec.getCombatStyle());
		assertEquals(6, agsSpec.getAttackSpeedInTicks());

		WeaponAttack normalGs = WeaponAnimationLookup.findWeaponAttack(AnimationID.DH_SWORD_UPDATE_SLASH, "Armadyl godsword", false);
		assertNotNull(normalGs);
		assertEquals(6, normalGs.getAttackSpeedInTicks());

		WeaponAttack dwhSpec = WeaponAnimationLookup.findWeaponAttack(AnimationID.DRAGON_WARHAMMER_SA_PLAYER, "Dragon warhammer", false);
		assertNotNull(dwhSpec);
		assertEquals(6, dwhSpec.getAttackSpeedInTicks());

		WeaponAttack vwSpec = WeaponAnimationLookup.findWeaponAttack(AnimationID.HUMAN_SPECIAL02_VOIDWAKER, "Voidwaker", false);
		assertNotNull(vwSpec);
		assertEquals(4, vwSpec.getAttackSpeedInTicks());

		WeaponAttack chally = WeaponAnimationLookup.findWeaponAttack(AnimationID.DRAGON_HALBERD_SPECIAL_ATTACK, "Crystal halberd", false);
		assertNotNull(chally);
		assertEquals(7, chally.getAttackSpeedInTicks());

		WeaponAttack spear = WeaponAnimationLookup.findWeaponAttack(AnimationID.HUMAN_SPEAR_SPIKE, "Zamorakian hasta", false);
		assertNotNull(spear);
		assertEquals(4, spear.getAttackSpeedInTicks());

		WeaponAttack emberlight = WeaponAnimationLookup.findWeaponAttack(AnimationID.HUMAN_WEAPON_EMBERLIGHT_01_SPEC, "Emberlight", false);
		assertNotNull(emberlight);
		assertEquals(4, emberlight.getAttackSpeedInTicks());

		assertNull(WeaponAnimationLookup.findWeaponAttack(3971, "Zombie axe", false));
		assertNull(WeaponAnimationLookup.findWeaponAttack(414, "Dragon 2h sword", false));
	}

	@Test
	public void testRangedAndMagicFixes()
	{
		// PvM Crossbow (7552) is 5 ticks, not a 2-tick dart
		WeaponAttack pvmCrossbow = WeaponAnimationLookup.findWeaponAttack(AnimationID.XBOWS_HUMAN_FIRE_AND_RELOAD_PVN, "Zaryte crossbow", false);
		assertNotNull(pvmCrossbow);
		assertEquals(CombatStyleType.RANGED, pvmCrossbow.getCombatStyle());
		assertEquals(5, pvmCrossbow.getAttackSpeedInTicks());

		// Webweaver spec (9964) is 3 ticks; Scorching bow spec (11133) is 4 ticks
		WeaponAttack webweaver = WeaponAnimationLookup.findWeaponAttack(AnimationID.HUMAN_SPECIAL01_WEBWEAVER, "Webweaver bow", false);
		assertNotNull(webweaver);
		assertEquals(3, webweaver.getAttackSpeedInTicks());

		WeaponAttack scorching = WeaponAnimationLookup.findWeaponAttack(AnimationID.HUMAN_WEAPON_BOW_SCORCHED_01_SPEC, "Scorching bow", false);
		assertNotNull(scorching);
		assertEquals(4, scorching.getAttackSpeedInTicks());

		// Magic Dart (1576) is 5 ticks; Nightmare staff melee crush (4505) is not Magic Dart
		WeaponAttack magicDart = WeaponAnimationLookup.findWeaponAttack(AnimationID.SLAYER_MAGICDART_CAST, "Slayer's staff", false);
		assertNotNull(magicDart);
		assertEquals(CombatStyleType.MAGIC, magicDart.getCombatStyle());
		assertEquals(5, magicDart.getAttackSpeedInTicks());
		assertNull(WeaponAnimationLookup.findWeaponAttack(4505, "Nightmare staff", false));

		// Arceuus Grasp / Demonbane are 5 ticks
		WeaponAttack grasp = WeaponAnimationLookup.findWeaponAttack(AnimationID.HUMAN_SPELLCAST_GRASP, "Purging staff", false);
		assertNotNull(grasp);
		assertEquals(5, grasp.getAttackSpeedInTicks());

		// Blazing Blowpipe ornament (10656)
		WeaponAttack blazBp = WeaponAnimationLookup.findWeaponAttack(AnimationID.SNAKEBOSS_BLOWPIPE_ATTACK_ORNAMENT, "Toxic blowpipe", false);
		assertNotNull(blazBp);
		assertEquals(2, blazBp.getAttackSpeedInTicks());

		// Regular Chinchompa (2779) is 3 ticks and 1-handed
		WeaponAttack chin = WeaponAnimationLookup.findWeaponAttack(AnimationID.HUMAN_CHINCHOMPA_ATTACK, "Black chinchompa", false);
		assertNotNull(chin);
		assertEquals(3, chin.getAttackSpeedInTicks());
		assertFalse(WeaponAnimationLookup.isTwoHanded(0, "Black chinchompa", null));
	}

	@Test
	public void testItemStatsDynamicSpeedLookup()
	{
		ItemManager itemManager = Mockito.mock(ItemManager.class);
		ItemEquipmentStats zcbEquip = ItemEquipmentStats.builder().aspeed(6).build();
		ItemStats zcbStats = new ItemStats(true, 1.0, 8, zcbEquip);
		Mockito.when(itemManager.getItemStats(26374)).thenReturn(zcbStats);

		WeaponAttack rapid = WeaponAnimationLookup.findWeaponAttack(
			AnimationID.XBOWS_HUMAN_FIRE_AND_RELOAD_PVN, 26374, "Zaryte crossbow", false, true, itemManager);
		assertNotNull(rapid);
		assertEquals(5, rapid.getAttackSpeedInTicks());

		WeaponAttack accurate = WeaponAnimationLookup.findWeaponAttack(
			AnimationID.XBOWS_HUMAN_FIRE_AND_RELOAD_PVN, 26374, "Zaryte crossbow", false, false, itemManager);
		assertNotNull(accurate);
		assertEquals(6, accurate.getAttackSpeedInTicks());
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
