package com.herbruns.newrecruits;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup("newrecruits")
public interface NewRecruitsConfig extends Config
{
    @ConfigSection(
            position = 1,
            name = "Webhook Options",
            description = "Manage how the plugin sends drops to your discord server"
    )
    String webhookOptionsSection = "webhookOptionsSection";


    @ConfigItem(
            keyName = "webhookUrl",
            name = "Discord webhook URL(s)",
            description = "The Discord Webhook URL to use",
            section = webhookOptionsSection,
            position = 1
    )
    default String webhookUrl()
    {
        return "";
    }

    @ConfigSection(
            position = 2,
            name = "Reporting Options",
            description = "Select how data should be reported to Discord"
    )
    String reportingOptionsSection = "reportingOptionsSection";

    @ConfigItem(
            keyName = "reportEveryRecruit",
            name = "Report all recruits in CC",
            description = "If enabled, reports all recruitment messages - even if it isn't your own",
            position = 1
    )
    default boolean reportEveryRecruit()
    {
        return true;
    }

    @ConfigSection(
            position = 3,
            name = "Scanning Options",
            description = "Manage how the plugin handles identifying potential new recruits"
    )
    String scanningOptionsSection = "scanningOptionsSection";

    @ConfigItem(
            keyName = "scanForNewMembers",
            name = "Scan for new members",
            description = "If enabled, identify players around you and log their info locally",
            position = 1
    )
    default boolean scanForNewMembers()
    {
        return true;
    }

    @ConfigItem(
            keyName = "minimumCombatLevel",
            name = "Minimum combat level for new members",
            description = "Restricts new member searching to a specific minimum combat level",
            position = 2
    )
    default int newMemberMinimumCombatLevel()
    {
        return 50;
    }
}
