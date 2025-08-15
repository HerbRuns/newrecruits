package com.herbruns.newrecruits.features.NewMemberScanner;

import com.herbruns.newrecruits.NewRecruitsConfig;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.clan.ClanChannel;
import net.runelite.api.clan.ClanChannelMember;
import net.runelite.api.events.GameTick;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;

import javax.inject.Inject;
import java.util.HashSet;
import java.util.Set;

@Slf4j
public class NewMemberScanner
{
    @Inject
    private Client client;

    @Inject
    private NewRecruitsConfig config;

    @Inject
    private ClientToolbar clientToolbar;

    private NewMemberScannerPanel newMemberScannerPanel;
    private NavigationButton navButton;

    private final Set<String> seenPlayers = new HashSet<>();
    private Set<String> potentialNewMembers = new HashSet<>();

    public void setUp()
    {
        seenPlayers.clear();
        potentialNewMembers.clear();

        newMemberScannerPanel = new NewMemberScannerPanel(this::addPlayerToSeenList);
        navButton = NavigationButton.builder()
                .tooltip("New Recruits")
                .icon(ImageUtil.loadImageResource(getClass(), "/newrecruits_sidepanel_image.png"))
                .priority(5)
                .panel(newMemberScannerPanel)
                .build();

        clientToolbar.addNavigation(navButton);
    }

    public void cleanUp()
    {
        seenPlayers.clear();
        potentialNewMembers.clear();

        clientToolbar.removeNavigation(navButton);
        newMemberScannerPanel = null;
        navButton = null;
    }

    @Subscribe
    public void onGameTick(GameTick tick)
    {
        if (client.getLocalPlayer() == null)
        {
            return;
        }

        String localName = client.getLocalPlayer().getName();
        Set<String> currentPlayers = new HashSet<>();

        for (Player p : client.getPlayers())
        {
            if (p == null) continue;
            String name = p.getName();

            // have we seen this player before? quick quick if so
            if (name == null || seenPlayers.contains(name)) {
                continue;

            }
            if (name.equalsIgnoreCase(localName) || isInYourClan(name))
            {
                seenPlayers.add(name); // add ourselves and clan members to this list for quicker skips
                continue; // skip local play and clan members
            }

            currentPlayers.add(name);

            // Have we assessed this player already?
            if (!seenPlayers.contains(name))
            {
                log.info("New player detected: {} (Combat: {})", name, p.getCombatLevel());

                if (p.getCombatLevel() >= config.newMemberMinimumCombatLevel())
                {
                    log.info("⚔{} is above combat level {}.", name, config.newMemberMinimumCombatLevel());
                    potentialNewMembers.add(name);
                }
            }
        }

        // now add all players we collected this tick to the seen list, so we don't check them again
        seenPlayers.addAll(currentPlayers);
    }

    // we want to discard anyone that is currently in our own clan to remove bloat
    private boolean isInYourClan(String playerName)
    {
        ClanChannel clan = client.getClanChannel();
        if (clan == null)
        {
            return false;
        }

        for (ClanChannelMember member : clan.getMembers())
        {
            if (member != null && playerName.equalsIgnoreCase(member.getName()))
            {
                return true;
            }
        }
        return false;
    }

    private void addPlayerToSeenList(String name)
    {
        seenPlayers.remove(name);
        newMemberScannerPanel.removePlayer(name);
    }
}
