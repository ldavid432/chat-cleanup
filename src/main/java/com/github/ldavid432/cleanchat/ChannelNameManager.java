package com.github.ldavid432.cleanchat;

import static com.github.ldavid432.cleanchat.CleanChatChannelsConfig.DEFAULT_CUSTOM_CHANNEL_NAME;
import com.github.ldavid432.cleanchat.util.CleanChatUtil;
import static com.github.ldavid432.cleanchat.util.CleanChatUtil.MAX_CHANNEL_LIST_SIZE;
import static com.github.ldavid432.cleanchat.util.CleanChatUtil.sanitizeUsername;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.FriendsChatManager;
import net.runelite.api.GameState;
import net.runelite.api.MessageNode;
import net.runelite.api.clan.ClanChannel;
import net.runelite.api.clan.ClanID;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.ClanChannelChanged;
import net.runelite.api.events.FriendsChatSync;
import net.runelite.api.events.PlayerChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;

/**
 * Tracks current and previous chat channel names as well as current username for use in the ChatWidgetEditor & PrivateMessageEditor
 */
@Slf4j
@Singleton
public class ChannelNameManager
{

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private CleanChatChannelsConfig config;

	// Store these as a collection so that even if you leave a channel the chats will still be "cleaned"
	@Getter
	private final List<String> clanNames = new ArrayList<>();
	@Getter
	private final List<String> guestClanNames = new ArrayList<>();
	@Getter
	private final List<String> friendsChatNames = new ArrayList<>();
	@Getter
	private final List<String> groupIronNames = new ArrayList<>();

	@Getter
	private String shortClanName = DEFAULT_CUSTOM_CHANNEL_NAME;
	@Getter
	private String shortGuestClanName = DEFAULT_CUSTOM_CHANNEL_NAME;
	@Getter
	private String shortFriendsChatName = DEFAULT_CUSTOM_CHANNEL_NAME;
	@Getter
	private String shortGroupIronName = DEFAULT_CUSTOM_CHANNEL_NAME;

	@Getter
	@Nullable
	private String playerName;

	@Getter
	private Map<String, String> nicknames;

	public void startup()
	{
		if (client.getGameState() == GameState.LOGGED_IN)
		{
			clientThread.invokeLater(() -> {
				FriendsChatManager friendsChatManager = client.getFriendsChatManager();
				if (friendsChatManager != null)
				{
					addName(friendsChatNames, friendsChatManager.getName());
				}

				ClanChannel clanChannel = client.getClanChannel(ClanID.CLAN);
				if (clanChannel != null)
				{
					addName(clanNames, clanChannel.getName());
				}

				ClanChannel groupIronChannel = client.getClanChannel(ClanID.GROUP_IRONMAN);
				if (groupIronChannel != null)
				{
					addName(groupIronNames, groupIronChannel.getName());
				}

				ClanChannel guestClanChannel = client.getGuestClanChannel();
				if (guestClanChannel != null)
				{
					addName(guestClanNames, guestClanChannel.getName());
				}
			});

			clientThread.invokeLater(() -> {
				if (client.getLocalPlayer() != null)
				{
					playerName = client.getLocalPlayer().getName();
					return true;
				}
				else
				{
					return false;
				}
			});
		}

		updateShortNames();

		updateNicknames();
	}

	public void shutdown()
	{
		clanNames.clear();
		groupIronNames.clear();
		guestClanNames.clear();
		friendsChatNames.clear();
		playerName = null;
	}

	@Subscribe
	public void onClanChannelChanged(ClanChannelChanged event)
	{
		String channelName = event.getClanChannel() != null ? event.getClanChannel().getName() : null;

		if (channelName == null)
		{
			return;
		}

		switch (event.getClanId())
		{
			case CleanChatUtil.GUEST_CLAN:
				addName(guestClanNames, channelName);
				break;
			case ClanID.CLAN:
				addName(clanNames, channelName);
				break;
			case ClanID.GROUP_IRONMAN:
				addName(groupIronNames, channelName);
				break;
		}
	}

	@Subscribe
	public void onFriendsChatSync(FriendsChatSync event)
	{
		if (event.isSync())
		{
			clientThread.invokeLater(() -> {
				FriendsChatManager friendsChatManager = client.getFriendsChatManager();
				if (friendsChatManager != null)
				{
					addName(friendsChatNames, friendsChatManager.getName());
				}
			});
		}
	}

	private void addName(List<String> nameList, String name)
	{
		if (nameList.contains(name) || name == null)
		{
			return;
		}

		if (nameList.size() == MAX_CHANNEL_LIST_SIZE)
		{
			nameList.remove(0);
		}

		nameList.add(name);
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (Objects.equals(event.getGroup(), CleanChatChannelsConfig.GROUP) && event.getKey().startsWith("short"))
		{
			updateShortNames();
		}
		else if (Objects.equals(event.getGroup(), CleanChatChannelsConfig.GROUP) && event.getKey().equals("nicknames"))
		{
			updateNicknames();
		}
	}

	@Subscribe
	public void onPlayerChanged(PlayerChanged event)
	{
		if (client.getLocalPlayer() != null && event.getPlayer() == client.getLocalPlayer())
		{
			playerName = client.getLocalPlayer().getName();
		}
	}

	private void updateShortNames()
	{
		shortClanName = config.getShortClanName();
		shortGuestClanName = config.getShortGuestClanName();
		shortFriendsChatName = config.getShortFriendsName();
		shortGroupIronName = config.getShortGroupIronName();
	}

	private void updateNicknames()
	{
		nicknames = Arrays.stream(config.getNicknames().split("\n"))
			.map(l -> {
				String[] s = l.split(":");
				if (s.length == 2)
				{
					return Map.entry(sanitizeUsername(s[0]), s[1]);
				}
				else
				{
					return null;
				}
			})
			.filter(Objects::nonNull)
			.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		MessageNode messageNode = event.getMessageNode();
		if (messageNode.getName() != null)
		{
			if (!config.getNicknames().isEmpty() && !Objects.equals(config.getNicknames(), "example user:example nickname"))
			{
				String nickname = nicknames.get(sanitizeUsername(messageNode.getName()));
				if (nickname != null)
				{
					// Copied from reword-manager: https://github.com/ejaz-karim/reword-manager/blob/master/src/main/java/com/rewordmanager/RewordManagerPlugin.java
					String playerFullName = messageNode.getName();
					String playerPrefix = "";
					if (playerFullName.contains(">"))
					{
						playerPrefix = playerFullName.replaceAll(">(?!.*>).*", ">");
					}

					messageNode.setName(playerPrefix + nickname);
				}
			}
		}
	}
}
