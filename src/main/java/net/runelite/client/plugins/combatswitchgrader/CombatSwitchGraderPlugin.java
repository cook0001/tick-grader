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

import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.GameState;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.Prayer;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ColorUtil;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDescriptor(
	name = "Combat Switch Grader",
	description = "Analyzes gear switch speed, offensive prayer sync, and attack cooldown discipline",
	tags = {"combat", "pvm", "pvp", "switch", "grader", "prayer", "tick"}
)
public class CombatSwitchGraderPlugin extends Plugin
{
	private static final int BUFFER_MAX_SIZE = 25;
	private static final int S_RANK_SOUND_ID = 3924; // Festive chime / coin jingle

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private CombatSwitchGraderConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ItemManager itemManager;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private SwitchGraderOverlay overlay;

	@Getter
	private int currentTick = 0;

	@Getter
	private int nextAvailableAttackTick = 0;

	private boolean ateFoodThisTick = false;
	private boolean attackProcessedThisTick = false;

	private final List<TickFrame> tickBuffer = new ArrayList<>();
	private SwitchGraderPanel panel;
	private NavigationButton navButton;

	@Provides
	CombatSwitchGraderConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(CombatSwitchGraderConfig.class);
	}

	@Override
	protected void startUp() throws Exception
	{
		log.info("Starting Combat Switch Grader plugin");
		currentTick = 0;
		nextAvailableAttackTick = 0;
		ateFoodThisTick = false;
		attackProcessedThisTick = false;
		tickBuffer.clear();

		overlayManager.add(overlay);

		panel = new SwitchGraderPanel(this, config);
		final BufferedImage icon = ImageUtil.loadImageResource(getClass(), "icon.png");

		navButton = NavigationButton.builder()
			.tooltip("Combat Switch Grader")
			.icon(icon)
			.priority(6)
			.panel(panel)
			.build();

		clientToolbar.addNavigation(navButton);
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.info("Stopping Combat Switch Grader plugin");
		overlayManager.remove(overlay);
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
			navButton = null;
		}
		overlay.clear();
		tickBuffer.clear();
		panel = null;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGGING_IN || event.getGameState() == GameState.HOPPING)
		{
			currentTick = 0;
			nextAvailableAttackTick = 0;
			ateFoodThisTick = false;
			attackProcessedThisTick = false;
			tickBuffer.clear();
			if (overlay != null)
			{
				overlay.clear();
			}
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		currentTick++;

		// Capture snapshot of equipped items
		Map<EquipmentInventorySlot, Integer> equipped = getCurrentEquippedItemIds();

		// Capture prayers
		boolean piety = isPrayerActiveSafe(Prayer.PIETY);
		boolean rigour = isPrayerActiveSafe(Prayer.RIGOUR);
		boolean augury = isPrayerActiveSafe(Prayer.AUGURY);
		boolean chivalry = isPrayerActiveSafe(Prayer.CHIVALRY);
		boolean eagleEye = isPrayerActiveSafe(Prayer.EAGLE_EYE);
		boolean mysticMight = isPrayerActiveSafe(Prayer.MYSTIC_MIGHT);
		boolean rMelee = isPrayerActiveSafe(Prayer.RP_DECIMATE);
		boolean rRanged = isPrayerActiveSafe(Prayer.RP_ANNIHILATE);
		boolean rMagic = isPrayerActiveSafe(Prayer.RP_VAPORISE);

		TickFrame frame = new TickFrame(
			currentTick,
			equipped,
			piety,
			rigour,
			augury,
			chivalry,
			eagleEye,
			mysticMight,
			rMelee,
			rRanged,
			rMagic,
			ateFoodThisTick
		);

		tickBuffer.add(frame);
		if (tickBuffer.size() > BUFFER_MAX_SIZE)
		{
			tickBuffer.remove(0);
		}

		ateFoodThisTick = false;
		attackProcessedThisTick = false;
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		String message = event.getMessage();
		if (message != null && message.startsWith("You eat "))
		{
			onFoodConsumed();
		}
	}

	public void onFoodConsumed()
	{
		ateFoodThisTick = true;
		if (nextAvailableAttackTick > currentTick)
		{
			nextAvailableAttackTick += 3;
		}
		else
		{
			nextAvailableAttackTick = currentTick + 3;
		}
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		if (event.getActor() != client.getLocalPlayer() || attackProcessedThisTick)
		{
			return;
		}

		Player player = (Player) event.getActor();
		int anim = player.getAnimation();
		if (anim == -1)
		{
			return;
		}

		// Look up weapon and animation
		Map<EquipmentInventorySlot, Integer> currentEquipped = getCurrentEquippedItemIds();
		int weaponItemId = currentEquipped.getOrDefault(EquipmentInventorySlot.WEAPON, -1);
		String weaponName = getItemName(weaponItemId);

		WeaponAttack weaponAttack = WeaponAnimationLookup.findWeaponAttack(anim, weaponName, config.blowpipePvpMode());
		if (weaponAttack == null)
		{
			return;
		}

		// Attack animation detected for the local player!
		attackProcessedThisTick = true;
		evaluateAndGradeSwitch(weaponAttack, weaponItemId, weaponName, currentEquipped);

		// Update attack cooldown
		nextAvailableAttackTick = currentTick + weaponAttack.getAttackSpeedInTicks();
	}

	private void evaluateAndGradeSwitch(
		WeaponAttack weaponAttack,
		int weaponItemId,
		String weaponName,
		Map<EquipmentInventorySlot, Integer> currentEquipped)
	{
		// Find baseline gear before gear swap started
		int lookbackLimit = Math.min(tickBuffer.size(), 12);
		if (lookbackLimit == 0)
		{
			return;
		}

		// Identify which ticks had equipment swaps
		int lastSwapTick = currentTick;
		int firstSwapTick = currentTick;
		boolean foundAnyChange = false;
		TickFrame baselineFrame = null;

		// Walk backwards from most recent frame in buffer
		Map<EquipmentInventorySlot, Integer> previousEquipped = currentEquipped;
		for (int i = tickBuffer.size() - 1; i >= Math.max(0, tickBuffer.size() - lookbackLimit); i--)
		{
			TickFrame frame = tickBuffer.get(i);
			Map<EquipmentInventorySlot, Integer> frameGear = frame.getEquippedItemIds();

			boolean differs = !isEquipmentEqual(previousEquipped, frameGear);
			if (differs)
			{
				if (!foundAnyChange)
				{
					lastSwapTick = frame.getTickNumber() + 1; // Change happened on this tick or current tick
					foundAnyChange = true;
				}
				firstSwapTick = frame.getTickNumber() + 1;
				baselineFrame = frame;
				previousEquipped = frameGear;
			}
			else if (foundAnyChange)
			{
				// Gear stopped changing; we have reached the steady-state baseline
				baselineFrame = frame;
				break;
			}
		}

		if (!foundAnyChange || baselineFrame == null)
		{
			// No gear swap occurred prior to this attack (camp attack)
			return;
		}

		// Count items swapped from baseline to current, handling 2H weapon automatic shield unequip
		boolean is2H = WeaponAnimationLookup.isTwoHanded(weaponItemId, weaponName, itemManager);
		int itemsSwapped = 0;

		for (EquipmentInventorySlot slot : EquipmentInventorySlot.values())
		{
			int currentId = currentEquipped.getOrDefault(slot, -1);
			int baseId = baselineFrame.getEquippedItemId(slot);

			if (currentId != baseId)
			{
				// Check 2H automatic shield unequip: shield went from equipped item to empty (-1)
				if (slot == EquipmentInventorySlot.SHIELD && is2H && currentId == -1 && baseId > 0)
				{
					continue;
				}

				if (currentId > 0)
				{
					itemsSwapped++;
				}
			}
		}

		if (itemsSwapped < config.minItemsToGrade())
		{
			// Below minimum items threshold
			return;
		}

		// Calculate swap duration in ticks
		int ticksToSwap = Math.max(1, lastSwapTick - firstSwapTick + 1);

		// Check offensive prayer synchronization on the attack tick
		boolean prayerOnTick = isOffensivePrayerActive(weaponAttack.getCombatStyle());
		String activePrayer = getActiveOffensivePrayerName(weaponAttack.getCombatStyle());

		// Calculate lost ticks (attack rhythm / hesitation)
		int ticksLost;
		if (nextAvailableAttackTick > 0)
		{
			ticksLost = Math.max(0, currentTick - nextAvailableAttackTick);
		}
		else
		{
			// Coming out of idle / non-combat: attack was ready once gear was equipped
			ticksLost = Math.max(0, currentTick - lastSwapTick);
		}

		// Calculate score and grade
		int score = SwitchScorecard.calculateScore(ticksToSwap, prayerOnTick, ticksLost);
		String grade = SwitchScorecard.calculateGrade(score);

		SwitchScorecard scorecard = new SwitchScorecard(
			Instant.now(),
			currentTick,
			weaponAttack.getWeaponName(),
			weaponAttack.getCombatStyle(),
			itemsSwapped,
			ticksToSwap,
			prayerOnTick,
			ticksLost,
			score,
			grade,
			activePrayer
		);

		log.debug("Switch graded: {} | Score: {} | Grade: {}", scorecard.getWeaponName(), score, grade);

		// Update UI components
		if (overlay != null)
		{
			overlay.displayScorecard(scorecard);
		}

		if (panel != null)
		{
			panel.addScorecard(scorecard);
		}

		// Optional audio feedback for S-Rank
		if ("S".equals(grade))
		{
			client.playSoundEffect(S_RANK_SOUND_ID);
		}

		// Optional chat message feedback
		if (config.printToChat())
		{
			String chatMsg = "[" + grade + "] " + scorecard.getBottomDisplayDetails();
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", chatMsg, null);
		}
	}

	private boolean isEquipmentEqual(Map<EquipmentInventorySlot, Integer> a, Map<EquipmentInventorySlot, Integer> b)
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

	public Map<EquipmentInventorySlot, Integer> getCurrentEquippedItemIds()
	{
		Map<EquipmentInventorySlot, Integer> equipped = new EnumMap<>(EquipmentInventorySlot.class);
		ItemContainer equipContainer = client.getItemContainer(InventoryID.EQUIPMENT);
		if (equipContainer != null)
		{
			for (EquipmentInventorySlot slot : EquipmentInventorySlot.values())
			{
				Item item = equipContainer.getItem(slot.getSlotIdx());
				if (item != null && item.getId() > 0)
				{
					equipped.put(slot, item.getId());
				}
			}
		}
		return equipped;
	}

	private boolean isOffensivePrayerActive(CombatStyleType style)
	{
		switch (style)
		{
			case MELEE:
				return isPrayerActiveSafe(Prayer.PIETY)
					|| isPrayerActiveSafe(Prayer.CHIVALRY)
					|| isPrayerActiveSafe(Prayer.RP_DECIMATE)
					|| isPrayerActiveSafe(Prayer.RP_TRINITAS);
			case RANGED:
				return isPrayerActiveSafe(Prayer.RIGOUR)
					|| isPrayerActiveSafe(Prayer.EAGLE_EYE)
					|| isPrayerActiveSafe(Prayer.RP_ANNIHILATE)
					|| isPrayerActiveSafe(Prayer.RP_TRINITAS);
			case MAGIC:
				return isPrayerActiveSafe(Prayer.AUGURY)
					|| isPrayerActiveSafe(Prayer.MYSTIC_MIGHT)
					|| isPrayerActiveSafe(Prayer.RP_VAPORISE)
					|| isPrayerActiveSafe(Prayer.RP_TRINITAS)
					|| isPrayerActiveSafe(Prayer.RP_INTENSIFY);
			default:
				return false;
		}
	}

	private String getActiveOffensivePrayerName(CombatStyleType style)
	{
		switch (style)
		{
			case MELEE:
				if (isPrayerActiveSafe(Prayer.PIETY)) return "Piety";
				if (isPrayerActiveSafe(Prayer.CHIVALRY)) return "Chivalry";
				if (isPrayerActiveSafe(Prayer.RP_DECIMATE)) return "Decimate";
				if (isPrayerActiveSafe(Prayer.RP_TRINITAS)) return "Trinitas";
				return "None";
			case RANGED:
				if (isPrayerActiveSafe(Prayer.RIGOUR)) return "Rigour";
				if (isPrayerActiveSafe(Prayer.EAGLE_EYE)) return "Eagle Eye";
				if (isPrayerActiveSafe(Prayer.RP_ANNIHILATE)) return "Annihilate";
				if (isPrayerActiveSafe(Prayer.RP_TRINITAS)) return "Trinitas";
				return "None";
			case MAGIC:
				if (isPrayerActiveSafe(Prayer.AUGURY)) return "Augury";
				if (isPrayerActiveSafe(Prayer.MYSTIC_MIGHT)) return "Mystic Might";
				if (isPrayerActiveSafe(Prayer.RP_VAPORISE)) return "Vaporise";
				if (isPrayerActiveSafe(Prayer.RP_TRINITAS)) return "Trinitas";
				if (isPrayerActiveSafe(Prayer.RP_INTENSIFY)) return "Intensify";
				return "None";
			default:
				return "None";
		}
	}

	private boolean isPrayerActiveSafe(Prayer prayer)
	{
		try
		{
			return prayer != null && client.isPrayerActive(prayer);
		}
		catch (Exception e)
		{
			return false;
		}
	}

	private String getItemName(int itemId)
	{
		if (itemId <= 0)
		{
			return "";
		}
		try
		{
			ItemComposition comp = itemManager.getItemComposition(itemId);
			return comp != null && comp.getName() != null ? comp.getName() : "";
		}
		catch (Exception e)
		{
			return "";
		}
	}
}
