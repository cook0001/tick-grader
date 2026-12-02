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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.runelite.api.gameval.AnimationID;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemStats;

public class WeaponAnimationLookup
{
	private static final Map<Integer, WeaponAttack> DEFAULT_ANIMATIONS;
	private static final Set<Integer> DYNAMIC_SPEED_ANIMATIONS;
	private static final Set<String> KNOWN_TWO_HANDED_NAMES;

	static
	{
		Map<Integer, WeaponAttack> map = new HashMap<>();

		// Melee
		map.put(AnimationID.SLAYER_ABYSSAL_WHIP_ATTACK, new WeaponAttack(AnimationID.SLAYER_ABYSSAL_WHIP_ATTACK, CombatStyleType.MELEE, 4, "Abyssal Whip"));
		map.put(AnimationID.HUMAN_OSMUMTENS_FANG, new WeaponAttack(AnimationID.HUMAN_OSMUMTENS_FANG, CombatStyleType.MELEE, 5, "Osmumten's Fang"));
		map.put(AnimationID.SCYTHE_OF_VITUR_ATTACK, new WeaponAttack(AnimationID.SCYTHE_OF_VITUR_ATTACK, CombatStyleType.MELEE, 5, "Scythe of Vitur"));
		map.put(AnimationID.PUNCTURE, new WeaponAttack(AnimationID.PUNCTURE, CombatStyleType.MELEE, 4, "Dragon Dagger"));
		map.put(AnimationID.HUMAN_DRAGON_CLAWS_SPEC, new WeaponAttack(AnimationID.HUMAN_DRAGON_CLAWS_SPEC, CombatStyleType.MELEE, 4, "Dragon Claws"));
		map.put(AnimationID.DH_SWORD_UPDATE_SLASH, new WeaponAttack(AnimationID.DH_SWORD_UPDATE_SLASH, CombatStyleType.MELEE, 6, "Godsword"));
		map.put(AnimationID.DH_SWORD_UPDATE_SMASH, new WeaponAttack(AnimationID.DH_SWORD_UPDATE_SMASH, CombatStyleType.MELEE, 6, "Godsword"));
		map.put(AnimationID.DH_SWORD_UPDATE_BLOCK, new WeaponAttack(AnimationID.DH_SWORD_UPDATE_BLOCK, CombatStyleType.MELEE, 6, "Godsword"));
		map.put(AnimationID.AGS_SPECIAL_PLAYER, new WeaponAttack(AnimationID.AGS_SPECIAL_PLAYER, CombatStyleType.MELEE, 6, "Armadyl Godsword (Spec)"));
		map.put(AnimationID.BGS_SPECIAL_PLAYER, new WeaponAttack(AnimationID.BGS_SPECIAL_PLAYER, CombatStyleType.MELEE, 6, "Bandos Godsword (Spec)"));
		map.put(AnimationID.BGS_SPECIAL_ORNATE_PLAYER, new WeaponAttack(AnimationID.BGS_SPECIAL_ORNATE_PLAYER, CombatStyleType.MELEE, 6, "Bandos Godsword (Spec)"));
		map.put(AnimationID.SGS_SPECIAL_PLAYER, new WeaponAttack(AnimationID.SGS_SPECIAL_PLAYER, CombatStyleType.MELEE, 6, "Saradomin Godsword (Spec)"));
		map.put(AnimationID.SGS_SPECIAL_ORNATE_PLAYER, new WeaponAttack(AnimationID.SGS_SPECIAL_ORNATE_PLAYER, CombatStyleType.MELEE, 6, "Saradomin Godsword (Spec)"));
		map.put(AnimationID.ZGS_SPECIAL_PLAYER, new WeaponAttack(AnimationID.ZGS_SPECIAL_PLAYER, CombatStyleType.MELEE, 6, "Zamorak Godsword (Spec)"));
		map.put(AnimationID.ZGS_SPECIAL_ORNATE_PLAYER, new WeaponAttack(AnimationID.ZGS_SPECIAL_ORNATE_PLAYER, CombatStyleType.MELEE, 6, "Zamorak Godsword (Spec)"));
		map.put(AnimationID.NGS_SPECIAL_PLAYER, new WeaponAttack(AnimationID.NGS_SPECIAL_PLAYER, CombatStyleType.MELEE, 6, "Ancient Godsword (Spec)"));
		map.put(AnimationID.HUMAN_ELDER_MAUL_ATTACK, new WeaponAttack(AnimationID.HUMAN_ELDER_MAUL_ATTACK, CombatStyleType.MELEE, 6, "Elder Maul"));
		map.put(AnimationID.DRAGON_WARHAMMER_SA_PLAYER, new WeaponAttack(AnimationID.DRAGON_WARHAMMER_SA_PLAYER, CombatStyleType.MELEE, 6, "Dragon Warhammer (Spec)"));
		map.put(AnimationID.HUMAN_SPECIAL_VOIDWAKER, new WeaponAttack(AnimationID.HUMAN_SPECIAL_VOIDWAKER, CombatStyleType.MELEE, 4, "Voidwaker (Spec)"));
		map.put(AnimationID.HUMAN_SPECIAL02_VOIDWAKER, new WeaponAttack(AnimationID.HUMAN_SPECIAL02_VOIDWAKER, CombatStyleType.MELEE, 4, "Voidwaker (Spec)"));
		map.put(AnimationID.HUMAN_SWORD_SLASH, new WeaponAttack(AnimationID.HUMAN_SWORD_SLASH, CombatStyleType.MELEE, 4, "Slash Weapon"));
		map.put(AnimationID.HUMAN_SWORD_STAB, new WeaponAttack(AnimationID.HUMAN_SWORD_STAB, CombatStyleType.MELEE, 4, "Stab Weapon"));
		map.put(AnimationID.HUMAN_BLUNT_POUND, new WeaponAttack(AnimationID.HUMAN_BLUNT_POUND, CombatStyleType.MELEE, 4, "Crush Weapon"));
		map.put(AnimationID.HUMAN_DHSWORD_SLASH, new WeaponAttack(AnimationID.HUMAN_DHSWORD_SLASH, CombatStyleType.MELEE, 6, "2H Sword"));
		map.put(AnimationID.HUMAN_SPEAR_SPIKE, new WeaponAttack(AnimationID.HUMAN_SPEAR_SPIKE, CombatStyleType.MELEE, 4, "Spear / Hasta"));
		map.put(AnimationID.DRAGON_HALBERD_SPECIAL_ATTACK, new WeaponAttack(AnimationID.DRAGON_HALBERD_SPECIAL_ATTACK, CombatStyleType.MELEE, 7, "Halberd (Spec)"));
		map.put(AnimationID.DARK_SPEC_PLAYER, new WeaponAttack(AnimationID.DARK_SPEC_PLAYER, CombatStyleType.MELEE, 4, "Arclight (Spec)"));
		map.put(AnimationID.GHRAZI_RAPIER_ATTACK, new WeaponAttack(AnimationID.GHRAZI_RAPIER_ATTACK, CombatStyleType.MELEE, 4, "Ghrazi Rapier"));
		map.put(AnimationID.HUMAN_WEAPON_EMBERLIGHT_01_SPEC, new WeaponAttack(AnimationID.HUMAN_WEAPON_EMBERLIGHT_01_SPEC, CombatStyleType.MELEE, 4, "Emberlight (Spec)"));

		// Ranged
		map.put(AnimationID.HUMAN_BOW, new WeaponAttack(AnimationID.HUMAN_BOW, CombatStyleType.RANGED, 4, "Bow"));
		map.put(AnimationID.SNAKEBOSS_BLOWPIPE_ATTACK, new WeaponAttack(AnimationID.SNAKEBOSS_BLOWPIPE_ATTACK, CombatStyleType.RANGED, 2, "Toxic Blowpipe"));
		map.put(AnimationID.SNAKEBOSS_BLOWPIPE_ATTACK_ORNAMENT, new WeaponAttack(AnimationID.SNAKEBOSS_BLOWPIPE_ATTACK_ORNAMENT, CombatStyleType.RANGED, 2, "Toxic Blowpipe"));
		map.put(AnimationID.XBOWS_HUMAN_FIRE_AND_RELOAD, new WeaponAttack(AnimationID.XBOWS_HUMAN_FIRE_AND_RELOAD, CombatStyleType.RANGED, 5, "Crossbow"));
		map.put(AnimationID.XBOWS_HUMAN_FIRE_AND_RELOAD_PVN, new WeaponAttack(AnimationID.XBOWS_HUMAN_FIRE_AND_RELOAD_PVN, CombatStyleType.RANGED, 5, "Crossbow"));
		map.put(AnimationID.BALLISTA_ATTACK, new WeaponAttack(AnimationID.BALLISTA_ATTACK, CombatStyleType.RANGED, 6, "Ballista"));
		map.put(AnimationID.BALLISTA_ATTACK_PVN, new WeaponAttack(AnimationID.BALLISTA_ATTACK_PVN, CombatStyleType.RANGED, 6, "Ballista"));
		map.put(AnimationID.HUMAN_STAKE2_PVN, new WeaponAttack(AnimationID.HUMAN_STAKE2_PVN, CombatStyleType.RANGED, 2, "Knife / Dart"));
		map.put(AnimationID.HUMAN_STAKE2, new WeaponAttack(AnimationID.HUMAN_STAKE2, CombatStyleType.RANGED, 2, "Dart"));
		map.put(AnimationID.HUMAN_CHINCHOMPA_ATTACK, new WeaponAttack(AnimationID.HUMAN_CHINCHOMPA_ATTACK, CombatStyleType.RANGED, 3, "Chinchompa"));
		map.put(AnimationID.HUMAN_CHINCHOMPA_ATTACK_PVN, new WeaponAttack(AnimationID.HUMAN_CHINCHOMPA_ATTACK_PVN, CombatStyleType.RANGED, 3, "Chinchompa"));
		map.put(AnimationID.HUMAN_SPECIAL01_WEBWEAVER, new WeaponAttack(AnimationID.HUMAN_SPECIAL01_WEBWEAVER, CombatStyleType.RANGED, 3, "Webweaver Bow (Spec)"));
		map.put(AnimationID.HUMAN_WEAPON_BOW_SCORCHED_01_SPEC, new WeaponAttack(AnimationID.HUMAN_WEAPON_BOW_SCORCHED_01_SPEC, CombatStyleType.RANGED, 4, "Scorching Bow (Spec)"));

		// Magic
		map.put(AnimationID.HUMAN_CASTWAVE_STAFF, new WeaponAttack(AnimationID.HUMAN_CASTWAVE_STAFF, CombatStyleType.MAGIC, 4, "Powered Staff"));
		map.put(AnimationID.TOA_SOT_CAST_B, new WeaponAttack(AnimationID.TOA_SOT_CAST_B, CombatStyleType.MAGIC, 5, "Tumeken's Shadow"));
		map.put(AnimationID.ZAROS_VERTICAL_CASTING, new WeaponAttack(AnimationID.ZAROS_VERTICAL_CASTING, CombatStyleType.MAGIC, 5, "Ancient Barrage"));
		map.put(AnimationID.ZAROS_CASTING, new WeaponAttack(AnimationID.ZAROS_CASTING, CombatStyleType.MAGIC, 5, "Ancient Burst / Blitz"));
		map.put(AnimationID.POG_WARPED_SCEPTRE_ATTACK, new WeaponAttack(AnimationID.POG_WARPED_SCEPTRE_ATTACK, CombatStyleType.MAGIC, 4, "Warped Sceptre"));
		map.put(AnimationID.HUMAN_SPELLCAST_GRASP, new WeaponAttack(AnimationID.HUMAN_SPELLCAST_GRASP, CombatStyleType.MAGIC, 5, "Grasp Spell"));
		map.put(AnimationID.HUMAN_SPELLCAST_DEMONBANE, new WeaponAttack(AnimationID.HUMAN_SPELLCAST_DEMONBANE, CombatStyleType.MAGIC, 5, "Demonbane Spell"));
		map.put(AnimationID.HUMAN_CASTSTRIKE, new WeaponAttack(AnimationID.HUMAN_CASTSTRIKE, CombatStyleType.MAGIC, 5, "Standard Spell"));
		map.put(AnimationID.HUMAN_CAST_SURGE, new WeaponAttack(AnimationID.HUMAN_CAST_SURGE, CombatStyleType.MAGIC, 5, "Surge Spell"));
		map.put(AnimationID.SLAYER_MAGICDART_CAST, new WeaponAttack(AnimationID.SLAYER_MAGICDART_CAST, CombatStyleType.MAGIC, 5, "Magic Dart"));

		DEFAULT_ANIMATIONS = Collections.unmodifiableMap(map);

		Set<Integer> dynamicSpeed = new HashSet<>();
		dynamicSpeed.add(AnimationID.HUMAN_BOW);
		dynamicSpeed.add(AnimationID.XBOWS_HUMAN_FIRE_AND_RELOAD);
		dynamicSpeed.add(AnimationID.XBOWS_HUMAN_FIRE_AND_RELOAD_PVN);
		dynamicSpeed.add(AnimationID.HUMAN_SWORD_SLASH);
		dynamicSpeed.add(AnimationID.HUMAN_SWORD_STAB);
		dynamicSpeed.add(AnimationID.HUMAN_BLUNT_POUND);
		dynamicSpeed.add(AnimationID.HUMAN_DHSWORD_SLASH);
		dynamicSpeed.add(AnimationID.HUMAN_SPEAR_SPIKE);
		DYNAMIC_SPEED_ANIMATIONS = Collections.unmodifiableSet(dynamicSpeed);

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
		twoHanded.add("webweaver bow");
		twoHanded.add("2h");
		twoHanded.add("halberd");
		twoHanded.add("greataxe");
		twoHanded.add("warspear");
		twoHanded.add("karil's crossbow");
		KNOWN_TWO_HANDED_NAMES = Collections.unmodifiableSet(twoHanded);
	}

	@Nullable
	public static WeaponAttack findWeaponAttack(int animationId, @Nullable String equippedWeaponName, boolean blowpipePvpMode)
	{
		return findWeaponAttack(animationId, -1, equippedWeaponName, blowpipePvpMode, true, null);
	}

	@Nullable
	public static WeaponAttack findWeaponAttack(
		int animationId,
		int weaponItemId,
		@Nullable String equippedWeaponName,
		boolean blowpipePvpMode,
		boolean rangedRapidStyle,
		@Nullable ItemManager itemManager)
	{
		WeaponAttack base = DEFAULT_ANIMATIONS.get(animationId);
		if (base == null)
		{
			return null;
		}

		String cleanName = equippedWeaponName != null ? equippedWeaponName.trim().toLowerCase() : "";

		if (animationId == AnimationID.SNAKEBOSS_BLOWPIPE_ATTACK
			|| animationId == AnimationID.SNAKEBOSS_BLOWPIPE_ATTACK_ORNAMENT)
		{
			int speed = blowpipePvpMode ? 3 : 2;
			String name = (equippedWeaponName != null && !equippedWeaponName.isEmpty())
				? equippedWeaponName
				: "Toxic Blowpipe";
			return new WeaponAttack(animationId, CombatStyleType.RANGED, speed, name);
		}

		int resolvedSpeed = base.getAttackSpeedInTicks();
		if (DYNAMIC_SPEED_ANIMATIONS.contains(animationId))
		{
			int statsSpeed = lookupWeaponSpeed(weaponItemId, base.getCombatStyle(), rangedRapidStyle, itemManager);
			if (statsSpeed > 0)
			{
				resolvedSpeed = statsSpeed;
			}
			else if (animationId == AnimationID.HUMAN_BOW)
			{
				resolvedSpeed = resolveBowSpeedByName(cleanName, rangedRapidStyle);
			}
		}

		if (animationId == AnimationID.HUMAN_BOW && (equippedWeaponName == null || equippedWeaponName.isEmpty()))
		{
			return new WeaponAttack(animationId, CombatStyleType.RANGED, resolvedSpeed, "Bow");
		}

		if (equippedWeaponName != null && !equippedWeaponName.isEmpty())
		{
			return new WeaponAttack(base.getAnimationId(), base.getCombatStyle(), resolvedSpeed, equippedWeaponName);
		}

		return new WeaponAttack(base.getAnimationId(), base.getCombatStyle(), resolvedSpeed, base.getWeaponName());
	}

	private static int resolveBowSpeedByName(String cleanName, boolean rangedRapidStyle)
	{
		int baseSpeed;
		if (cleanName.contains("dark bow"))
		{
			baseSpeed = 9;
		}
		else if (cleanName.contains("twisted bow"))
		{
			baseSpeed = 6;
		}
		else if (cleanName.contains("faerdhinen")
			|| cleanName.contains("crystal")
			|| cleanName.contains("venator")
			|| cleanName.contains("scorching"))
		{
			baseSpeed = 5;
		}
		else
		{
			baseSpeed = 5;
		}
		return rangedRapidStyle ? Math.max(1, baseSpeed - 1) : baseSpeed;
	}

	private static int lookupWeaponSpeed(
		int weaponItemId,
		CombatStyleType style,
		boolean rangedRapidStyle,
		@Nullable ItemManager itemManager)
	{
		if (itemManager == null || weaponItemId <= 0)
		{
			return -1;
		}
		try
		{
			ItemStats stats = itemManager.getItemStats(weaponItemId);
			if (stats != null && stats.getEquipment() != null)
			{
				int aspeed = stats.getEquipment().getAspeed();
				if (aspeed > 0)
				{
					return (style == CombatStyleType.RANGED && rangedRapidStyle)
						? Math.max(1, aspeed - 1)
						: aspeed;
				}
			}
		}
		catch (Exception ignored)
		{
		}
		return -1;
	}

	public static boolean isTwoHanded(int itemId, @Nullable String itemName, @Nullable ItemManager itemManager)
	{
		if (itemManager != null && itemId > 0)
		{
			try
			{
				ItemStats stats = itemManager.getItemStats(itemId);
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
