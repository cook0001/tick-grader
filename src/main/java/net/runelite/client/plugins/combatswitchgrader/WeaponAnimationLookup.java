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

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.runelite.client.game.ItemManager;

public class WeaponAnimationLookup
{
	private static final Map<Integer, WeaponAttack> DEFAULT_ANIMATIONS;
	private static final Set<String> KNOWN_TWO_HANDED_NAMES;

	static
	{
		Map<Integer, WeaponAttack> map = new HashMap<>();

		// Melee
		map.put(1658, new WeaponAttack(1658, CombatStyleType.MELEE, 4, "Abyssal Whip"));
		map.put(9471, new WeaponAttack(9471, CombatStyleType.MELEE, 5, "Osmumten's Fang"));
		map.put(8056, new WeaponAttack(8056, CombatStyleType.MELEE, 5, "Scythe of Vitur"));
		map.put(1062, new WeaponAttack(1062, CombatStyleType.MELEE, 4, "Dragon Dagger"));
		map.put(7514, new WeaponAttack(7514, CombatStyleType.MELEE, 4, "Dragon Claws"));
		map.put(7644, new WeaponAttack(7644, CombatStyleType.MELEE, 6, "Godsword (Slash)"));
		map.put(7642, new WeaponAttack(7642, CombatStyleType.MELEE, 6, "Godsword (Smash)"));
		map.put(7643, new WeaponAttack(7643, CombatStyleType.MELEE, 6, "Godsword (Spec)"));
		map.put(7516, new WeaponAttack(7516, CombatStyleType.MELEE, 6, "Elder Maul"));
		map.put(9171, new WeaponAttack(9171, CombatStyleType.MELEE, 6, "Colossal Blade"));
		map.put(1378, new WeaponAttack(1378, CombatStyleType.MELEE, 4, "Voidwaker (Spec)"));
		map.put(390, new WeaponAttack(390, CombatStyleType.MELEE, 4, "Slash Weapon"));
		map.put(386, new WeaponAttack(386, CombatStyleType.MELEE, 4, "Stab Weapon"));
		map.put(401, new WeaponAttack(401, CombatStyleType.MELEE, 4, "Crush Weapon"));
		map.put(3971, new WeaponAttack(3971, CombatStyleType.MELEE, 5, "Zombie Axe"));
		map.put(414, new WeaponAttack(414, CombatStyleType.MELEE, 6, "2H Sword"));
		map.put(407, new WeaponAttack(407, CombatStyleType.MELEE, 6, "2H Sword (Smash)"));
		map.put(428, new WeaponAttack(428, CombatStyleType.MELEE, 5, "Halberd"));
		map.put(1203, new WeaponAttack(1203, CombatStyleType.MELEE, 5, "Crystal Halberd"));
		map.put(2890, new WeaponAttack(2890, CombatStyleType.MELEE, 4, "Arclight (Spec)"));
		map.put(8145, new WeaponAttack(8145, CombatStyleType.MELEE, 4, "Ghrazi Rapier"));
		map.put(11139, new WeaponAttack(11139, CombatStyleType.MELEE, 4, "Emberlight"));

		// Ranged
		map.put(426, new WeaponAttack(426, CombatStyleType.RANGED, 4, "Bow"));
		map.put(5061, new WeaponAttack(5061, CombatStyleType.RANGED, 2, "Toxic Blowpipe"));
		map.put(4230, new WeaponAttack(4230, CombatStyleType.RANGED, 5, "Crossbow"));
		map.put(7218, new WeaponAttack(7218, CombatStyleType.RANGED, 6, "Ballista / Dark Bow"));
		map.put(7552, new WeaponAttack(7552, CombatStyleType.RANGED, 2, "Dart / Knife"));
		map.put(7617, new WeaponAttack(7617, CombatStyleType.RANGED, 2, "Knife"));
		map.put(929, new WeaponAttack(929, CombatStyleType.RANGED, 2, "Dart"));
		map.put(7618, new WeaponAttack(7618, CombatStyleType.RANGED, 3, "Chinchompa"));
		map.put(9964, new WeaponAttack(9964, CombatStyleType.RANGED, 4, "Scorching Bow"));

		// Magic
		map.put(1167, new WeaponAttack(1167, CombatStyleType.MAGIC, 4, "Powered Staff"));
		map.put(9493, new WeaponAttack(9493, CombatStyleType.MAGIC, 5, "Tumeken's Shadow"));
		map.put(1979, new WeaponAttack(1979, CombatStyleType.MAGIC, 5, "Ancient Barrage"));
		map.put(1978, new WeaponAttack(1978, CombatStyleType.MAGIC, 5, "Ancient Burst / Blitz"));
		map.put(10501, new WeaponAttack(10501, CombatStyleType.MAGIC, 4, "Warped Sceptre"));
		map.put(8972, new WeaponAttack(8972, CombatStyleType.MAGIC, 4, "Harmonised Staff / Grasp"));
		map.put(8977, new WeaponAttack(8977, CombatStyleType.MAGIC, 4, "Harmonised Staff"));
		map.put(711, new WeaponAttack(711, CombatStyleType.MAGIC, 5, "Standard Spell"));
		map.put(7855, new WeaponAttack(7855, CombatStyleType.MAGIC, 5, "Surge Spell"));
		map.put(4505, new WeaponAttack(4505, CombatStyleType.MAGIC, 4, "Magic Dart"));

		DEFAULT_ANIMATIONS = Collections.unmodifiableMap(map);

		Set<String> twoHanded = new HashSet<>();
		twoHanded.add("twisted bow");
		twoHanded.add("bow of faerdhinen");
		twoHanded.add("crystal bow");
		twoHanded.add("venator bow");
		twoHanded.add("dark bow");
		twoHanded.add("toxic blowpipe");
		twoHanded.add("scythe of vitur");
		twoHanded.add("elder maul");
		twoHanded.add("colossal blade");
		twoHanded.add("dragon claws");
		twoHanded.add("godsword");
		twoHanded.add("ballista");
		twoHanded.add("tumeken's shadow");
		twoHanded.add("scorching bow");
		twoHanded.add("2h");
		twoHanded.add("halberd");
		twoHanded.add("greataxe");
		twoHanded.add("warspear");
		twoHanded.add("karil's crossbow");
		twoHanded.add("chinchompa");
		KNOWN_TWO_HANDED_NAMES = Collections.unmodifiableSet(twoHanded);
	}

	@Nullable
	public static WeaponAttack findWeaponAttack(int animationId, @Nullable String equippedWeaponName, boolean blowpipePvpMode)
	{
		WeaponAttack base = DEFAULT_ANIMATIONS.get(animationId);
		if (base == null)
		{
			return null;
		}

		String cleanName = equippedWeaponName != null ? equippedWeaponName.trim().toLowerCase() : "";

		// Handle shared bow animation (426): Bowfa / Crystal Bow (4 ticks) vs Twisted Bow (5 ticks)
		if (animationId == 426)
		{
			if (cleanName.contains("twisted bow"))
			{
				return new WeaponAttack(426, CombatStyleType.RANGED, 5, "Twisted Bow");
			}
			if (cleanName.contains("faerdhinen"))
			{
				return new WeaponAttack(426, CombatStyleType.RANGED, 4, "Bow of Faerdhinen");
			}
			if (cleanName.contains("crystal"))
			{
				return new WeaponAttack(426, CombatStyleType.RANGED, 4, "Crystal Bow");
			}
			if (cleanName.contains("venator"))
			{
				return new WeaponAttack(426, CombatStyleType.RANGED, 4, "Venator Bow");
			}
			// Default bow
			return new WeaponAttack(426, CombatStyleType.RANGED, 4, "Bow");
		}

		// Handle Toxic Blowpipe (5061): 2-tick in PvM, 3-tick in PvP
		if (animationId == 5061)
		{
			int speed = blowpipePvpMode ? 3 : 2;
			return new WeaponAttack(5061, CombatStyleType.RANGED, speed, "Toxic Blowpipe");
		}

		// Use the equipped weapon name if available and meaningful
		if (equippedWeaponName != null && !equippedWeaponName.isEmpty())
		{
			return new WeaponAttack(base.getAnimationId(), base.getCombatStyle(), base.getAttackSpeedInTicks(), equippedWeaponName);
		}

		return base;
	}

	public static boolean isTwoHanded(int itemId, @Nullable String itemName, @Nullable ItemManager itemManager)
	{
		if (itemManager != null && itemId > 0)
		{
			try
			{
				var stats = itemManager.getItemStats(itemId);
				if (stats != null && stats.getEquipment() != null)
				{
					return stats.getEquipment().isTwoHanded();
				}
			}
			catch (Exception ignored)
			{
			}
		}

		if (itemName == null || itemName.isEmpty())
		{
			return false;
		}

		String lower = itemName.toLowerCase();
		for (String pattern : KNOWN_TWO_HANDED_NAMES)
		{
			if (lower.contains(pattern))
			{
				return true;
			}
		}

		return false;
	}
}
