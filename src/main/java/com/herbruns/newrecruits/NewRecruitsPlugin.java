package com.herbruns.newrecruits;

import com.google.inject.Injector;
import com.google.inject.Provides;
import javax.inject.Inject;

import com.herbruns.newrecruits.features.NewMemberScanner.NewMemberScanner;
import com.herbruns.newrecruits.features.NewMemberScanner.NewMemberScannerPanel;
import com.herbruns.newrecruits.features.NewRecruitInChat;
import com.herbruns.newrecruits.util.ApiHandler;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDescriptor(
	name = "New Recruits"
)
public class NewRecruitsPlugin extends Plugin
{
    @Inject
    private Injector injector;

	@Inject
	private Client client;

	@Inject
	private NewRecruitsConfig config;

    private ApiHandler apihandler;
    private NewRecruitInChat newRecruitInChat;
    private NewMemberScanner newMemberScanner;

	@Override
	protected void startUp() throws Exception
    {
        if (newMemberScanner == null)
        {
            newMemberScanner = injector.getInstance(NewMemberScanner.class);
        }
        newMemberScanner.setUp();

        if (newRecruitInChat == null)
        {
            newRecruitInChat = injector.getInstance(NewRecruitInChat.class);
        }

		log.info("New Recruits started!");
	}

	@Override
	protected void shutDown() throws Exception
	{
        newMemberScanner.cleanUp();

		log.info("New Recruits stopped!");
	}

	@Provides
    NewRecruitsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(NewRecruitsConfig.class);
	}
}
