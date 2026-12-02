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

import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.SoundEffectID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDescriptor(
	name = "Combat Switch Grader",
	description = "Analyzes gear switch speed, offensive prayer sync, and attack cooldown discipline",
	tags = {"combat", "pvm", "pvp", "switch", "grader", "prayer", "tick"}
)
public class CombatSwitchGraderPlugin extends Plugin
{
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

	private final SwitchGraderEngine engine = new SwitchGraderEngine();
	private volatile SwitchGraderPanel panel;
	private NavigationButton navButton;

	void setClientForTesting(Client client)
	{
		this.client = client;
	}

	SwitchGraderEngine getEngine()
	{
		return engine;
	}

	@Provides
	CombatSwitchGraderConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(CombatSwitchGraderConfig.class);
	}

	@Override
	protected void startUp() throws Exception
	{
		log.info("Starting Combat Switch Grader plugin");
		engine.reset();
		overlayManager.add(overlay);

		final BufferedImage icon = ImageUtil.loadImageResource(getClass(), "icon.png");
		Runnable initUi = () -> {
			SwitchGraderPanel created = new SwitchGraderPanel(this, config);
			panel = created;
			navButton = NavigationButton.builder()
				.tooltip("Combat Switch Grader")
				.icon(icon)
				.priority(6)
				.panel(created)
				.build();
			clientToolbar.addNavigation(navButton);
		};

		if (SwingUtilities.isEventDispatchThread())
		{
			initUi.run();
		}
		else
		{
			SwingUtilities.invokeAndWait(initUi);
		}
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
		panel = null;
		clientThread.invokeLater(engine::reset);
	}

	public void resetSessionState()
	{
		overlay.clear();
		engine.resetCooldownOnly();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGGING_IN || event.getGameState() == GameState.HOPPING)
		{
			engine.reset();
			if (overlay != null)
			{
				overlay.clear();
			}
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		engine.onGameTick(getCurrentEquippedItemIds());
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		ChatMessageType type = event.getType();
		if (type != ChatMessageType.SPAM && type != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}
		String message = event.getMessage();
		if (message != null && message.startsWith("You eat "))
		{
			engine.onFoodConsumed(message);
		}
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		if (event.getActor() != client.getLocalPlayer() || engine.isAttackProcessedThisTick())
		{
			return;
		}

		Player player = (Player) event.getActor();
		int anim = player.getAnimation();
		if (anim == -1)
		{
			return;
		}

		Map<EquipmentInventorySlot, Integer> currentEquipped = getCurrentEquippedItemIds();
		int weaponItemId = currentEquipped.getOrDefault(EquipmentInventorySlot.WEAPON, -1);
		String weaponName = getItemName(weaponItemId);
		boolean rapidStyle = isRangedRapidStyle();

		WeaponAttack weaponAttack = WeaponAnimationLookup.findWeaponAttack(
			anim,
			weaponItemId,
			weaponName,
			config.blowpipePvpMode(),
			rapidStyle,
			itemManager
		);
		if (weaponAttack == null)
		{
			return;
		}

		String activePrayer = getActiveOffensivePrayerName(weaponAttack.getCombatStyle());
		boolean prayerOnTick = !"None".equals(activePrayer);

		SwitchScorecard scorecard = engine.onAttackAnimation(
			weaponAttack,
			currentEquipped,
			config.minItemsToGrade(),
			prayerOnTick,
			activePrayer
		);
		if (scorecard == null)
		{
			return;
		}

		log.debug("Switch graded: {} | Score: {} | Grade: {}", scorecard.getWeaponName(), scorecard.getScore(), scorecard.getGrade());

		if (overlay != null)
		{
			overlay.displayScorecard(scorecard);
		}

		SwitchGraderPanel currentPanel = panel;
		if (currentPanel != null)
		{
			currentPanel.addScorecard(scorecard);
		}

		if ("S".equals(scorecard.getGrade()) && config.playPerfectSwitchSound())
		{
			client.playSoundEffect(SoundEffectID.GE_COLLECT_COINS);
		}

		if (config.printToChat())
		{
			String chatMsg = "[" + scorecard.getGrade() + "] " + scorecard.getBottomDisplayDetails();
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", chatMsg, null);
		}
	}

	public Map<EquipmentInventorySlot, Integer> getCurrentEquippedItemIds()
	{
		Map<EquipmentInventorySlot, Integer> equipped = new EnumMap<>(EquipmentInventorySlot.class);
		ItemContainer equipContainer = client.getItemContainer(InventoryID.WORN);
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

	private boolean isRangedRapidStyle()
	{
		return client.getVarpValue(VarPlayerID.COM_MODE) == 1;
	}

	String getActiveOffensivePrayerName(CombatStyleType style)
	{
		switch (style)
		{
			case MELEE:
				if (isPrayerVarbitActive(VarbitID.PRAYER_PIETY)) return "Piety";
				if (isPrayerVarbitActive(VarbitID.PRAYER_CHIVALRY)) return "Chivalry";
				if (isPrayerVarbitActive(VarbitID.PRAYER_ULTIMATESTRENGTH)
					|| isPrayerVarbitActive(VarbitID.PRAYER_INCREDIBLEREFLEXES))
				{
					return isPrayerVarbitActive(VarbitID.PRAYER_ULTIMATESTRENGTH)
						? "Ultimate Strength"
						: "Incredible Reflexes";
				}
				return "None";
			case RANGED:
				if (isPrayerVarbitActive(VarbitID.PRAYER_RIGOUR)) return "Rigour";
				if (isPrayerVarbitActive(VarbitID.PRAYER_DEADEYE)) return "Deadeye";
				if (isPrayerVarbitActive(VarbitID.PRAYER_EAGLEEYE)) return "Eagle Eye";
				if (isPrayerVarbitActive(VarbitID.PRAYER_HAWKEYE)) return "Hawk Eye";
				return "None";
			case MAGIC:
				if (isPrayerVarbitActive(VarbitID.PRAYER_AUGURY)) return "Augury";
				if (isPrayerVarbitActive(VarbitID.PRAYER_MYSTICVIGOUR)) return "Mystic Vigour";
				if (isPrayerVarbitActive(VarbitID.PRAYER_MYSTICMIGHT)) return "Mystic Might";
				if (isPrayerVarbitActive(VarbitID.PRAYER_MYSTICLORE)) return "Mystic Lore";
				return "None";
			default:
				return "None";
		}
	}

	private boolean isPrayerVarbitActive(int varbitId)
	{
		return client.getVarbitValue(varbitId) == 1;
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
