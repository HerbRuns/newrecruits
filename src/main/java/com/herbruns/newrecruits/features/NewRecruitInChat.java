package com.herbruns.newrecruits.features;

import com.herbruns.newrecruits.NewRecruitsConfig;
import com.herbruns.newrecruits.util.ApiHandler;
import com.herbruns.newrecruits.util.discord.*;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.events.ChatMessage;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.util.Text;

import javax.inject.Inject;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Slf4j
public class NewRecruitInChat
{
    @Inject
    private Client client;

    @Inject
    private NewRecruitsConfig config;

    @Subscribe
    public void onChatMessage(ChatMessage event) throws ExecutionException, InterruptedException
    {
        if (event.getType() != ChatMessageType.CLAN_MESSAGE)
        {
            return;
        }

        String msg = event.getMessage();
        msg = Text.removeTags(msg).replace('\u00A0', ' ').trim();

        String target_str = " has been invited into the clan by ";
        String invited, recruiter = "";
        if (msg.contains(target_str))
        {
            String toSplit = msg.replace(target_str, ":");
            log.info("tosplit: " + toSplit);

            String[] splitted = toSplit.split(":");
            invited = Text.toJagexName(splitted[0]);
            recruiter = Text.toJagexName(splitted[1]);
            log.error(Arrays.toString(recruiter.split(".")));
            log.info("splitted: " + invited + " " + recruiter);

            client.addChatMessage(ChatMessageType.GAMEMESSAGE, "clan recruitment plugin", msg + " event type: " + event.getType(), null);
            client.addChatMessage(ChatMessageType.GAMEMESSAGE, "clan recruitment plugin", "invited: " + invited + " recruiter " + recruiter, null);

            log.error("new recruit: " + invited + ", recruiter: " + recruiter);
        }
        /*else if (msg.toLowerCase().contains(" ")) {
            invited = "New Recruit";
            recruiter = "Recruiter";

            client.addChatMessage(ChatMessageType.GAMEMESSAGE, "clan recruitment plugin", msg + " event type: " + event.getType(), null);
            client.addChatMessage(ChatMessageType.GAMEMESSAGE, "clan recruitment plugin", "invited: " + invited + " recruiter " + recruiter, null);
        }*/
        else
        {
            return;
        }

        if (!config.reportEveryRecruit()) {
            if(!recruiter.equals(client.getLocalPlayer().getName())) {
                return;
            }
        }

        ApiHandler.Instance().sendWebhookData(getWebhookUrls(), createRecruitmentNotification(msg, recruiter, invited))
                .exceptionally(ex -> {
                    log.error("Failed to send webhook data", ex);
                    return null;
                });
    }

    private List<String> getWebhookUrls()
    {
        return Arrays.asList(config.webhookUrl().split("\n"))
                .stream().filter(u -> u.length() > 0)
                .map(u -> u.trim())
                .collect(Collectors.toList());
    }

    private Webhook createRecruitmentNotification(String msg, String recruiter_name, String invited_name)
    {
        Embed embed = Discord.createEmbeddedMessage(msg, recruiter_name, invited_name);
        /*
         * Image thumbnail = new Image(); CompletableFuture<Void> iconFuture =
         * ApiTool.getInstance().getIconUrl("pet", -1, petName).thenAccept(iconUrl -> {
         * thumbnail.setUrl(iconUrl); embed.setThumbnail(thumbnail); });
         */
        Webhook webhookData = new Webhook();
        webhookData.setEmbeds(new Embed[]{embed});
        return webhookData;
    }
}
