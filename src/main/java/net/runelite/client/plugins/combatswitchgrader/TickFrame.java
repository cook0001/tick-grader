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
import java.util.EnumMap;
import java.util.Map;
import lombok.Getter;
import net.runelite.api.EquipmentInventorySlot;

@Getter
public class TickFrame
{
	private final int tickNumber;
	private final Map<EquipmentInventorySlot, Integer> equippedItemIds;
	private final boolean pietyActive;
	private final boolean rigourActive;
	private final boolean auguryActive;
	private final boolean chivalryActive;
	private final boolean eagleEyeActive;
	private final boolean mysticMightActive;
	private final boolean ruinousMeleeActive;
	private final boolean ruinousRangedActive;
	private final boolean ruinousMagicActive;
	private final boolean ateFoodThisTick;

	public TickFrame(
		int tickNumber,
		Map<EquipmentInventorySlot, Integer> equippedItemIds,
		boolean pietyActive,
		boolean rigourActive,
		boolean auguryActive,
		boolean ateFoodThisTick)
	{
		this(tickNumber, equippedItemIds, pietyActive, rigourActive, auguryActive, false, false, false, false, false, false, ateFoodThisTick);
	}

	public TickFrame(
		int tickNumber,
		Map<EquipmentInventorySlot, Integer> equippedItemIds,
		boolean pietyActive,
		boolean rigourActive,
		boolean auguryActive,
		boolean chivalryActive,
		boolean eagleEyeActive,
		boolean mysticMightActive,
		boolean ruinousMeleeActive,
		boolean ruinousRangedActive,
		boolean ruinousMagicActive,
		boolean ateFoodThisTick)
	{
		this.tickNumber = tickNumber;
		this.equippedItemIds = equippedItemIds != null
			? Collections.unmodifiableMap(new EnumMap<>(equippedItemIds))
			: Collections.emptyMap();
		this.pietyActive = pietyActive;
		this.rigourActive = rigourActive;
		this.auguryActive = auguryActive;
		this.chivalryActive = chivalryActive;
		this.eagleEyeActive = eagleEyeActive;
		this.mysticMightActive = mysticMightActive;
		this.ruinousMeleeActive = ruinousMeleeActive;
		this.ruinousRangedActive = ruinousRangedActive;
		this.ruinousMagicActive = ruinousMagicActive;
		this.ateFoodThisTick = ateFoodThisTick;
	}

	public int getEquippedItemId(EquipmentInventorySlot slot)
	{
		return equippedItemIds.getOrDefault(slot, -1);
	}

	public boolean isOffensivePrayerActiveFor(CombatStyleType style)
	{
		switch (style)
		{
			case MELEE:
				return pietyActive || chivalryActive || ruinousMeleeActive;
			case RANGED:
				return rigourActive || eagleEyeActive || ruinousRangedActive;
			case MAGIC:
				return auguryActive || mysticMightActive || ruinousMagicActive;
			default:
				return false;
		}
	}

	public String getActiveOffensivePrayerName(CombatStyleType style)
	{
		switch (style)
		{
			case MELEE:
				if (pietyActive) return "Piety";
				if (chivalryActive) return "Chivalry";
				if (ruinousMeleeActive) return "Decimate";
				return "None";
			case RANGED:
				if (rigourActive) return "Rigour";
				if (eagleEyeActive) return "Eagle Eye";
				if (ruinousRangedActive) return "Annihilate";
				return "None";
			case MAGIC:
				if (auguryActive) return "Augury";
				if (mysticMightActive) return "Mystic Might";
				if (ruinousMagicActive) return "Vaporise";
				return "None";
			default:
				return "None";
		}
	}
}
