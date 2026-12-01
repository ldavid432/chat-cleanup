package com.github.ldavid432.cleanchat.data;

import com.github.ldavid432.cleanchat.ChannelNameManager;
import com.github.ldavid432.cleanchat.CleanChatChannelsConfig;
import static com.github.ldavid432.cleanchat.CleanChatChannelsConfig.DEFAULT_CUSTOM_CHANNEL_NAME;
import com.github.ldavid432.cleanchat.util.CleanChatUtil;
import static com.github.ldavid432.cleanchat.util.CleanChatUtil.CURRENT_CLAN_REPLACER;
import static com.github.ldavid432.cleanchat.util.CleanChatUtil.sanitizeChannelName;
import static com.github.ldavid432.cleanchat.util.CleanChatUtil.wrapWithChannelNameRegex;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Value;

@AllArgsConstructor
public enum ChatChannel
{
	// TODO: Cache booleans & indent mode config values
	CLAN(
		CleanChatChannelsConfig::removeClanName,
		ChannelNameManager::getClanNames,
		(c, t) -> false,
		ChannelNameManager::getShortClanName,
		CleanChatChannelsConfig::removeClanRank,
		CleanChatChannelsConfig::clanChannelColor
	),
	GUEST_CLAN(
		CleanChatChannelsConfig::removeGuestClanName,
		ChannelNameManager::getGuestClanNames,
		(c, t) -> false,
		ChannelNameManager::getShortGuestClanName,
		CleanChatChannelsConfig::removeGuestClanRank,
		CleanChatChannelsConfig::guestClanChannelColor
	),
	FRIENDS_CHAT(
		CleanChatChannelsConfig::removeFriendsChatName,
		ChannelNameManager::getFriendsChatNames,
		(c, t) -> false,
		ChannelNameManager::getShortFriendsChatName,
		c -> false,
		CleanChatChannelsConfig::friendsChannelColor
	),
	GROUP_IRON(
		CleanChatChannelsConfig::removeGroupIronName,
		ChannelNameManager::getGroupIronNames,
		(config, tab) -> config.removeGroupIronFromClan() && tab != ChatTab.ALL && tab != ChatTab.TRADE ,
		ChannelNameManager::getShortGroupIronName,
		c -> false,
		CleanChatChannelsConfig::groupIronChannelColor
	);

	// TODO: Cache the compiled regex for each name
	public List<String> getNames(ChannelNameManager channelNameManager)
	{
		return getNames.apply(channelNameManager);
	}

	public boolean isChannelNameRemovalEnabled(CleanChatChannelsConfig config)
	{
		return isEnabled.apply(config);
	}

	public boolean isTabBlocked(CleanChatChannelsConfig config, ChatTab tab)
	{
		return isTabBlocked.apply(config, tab);
	}

	public boolean isShortNameDefault(ChannelNameManager channelNameManager)
	{
		// Compares *un-substituted* shortName
		return Objects.equals(getShortName.apply(channelNameManager), DEFAULT_CUSTOM_CHANNEL_NAME);
	}

	public String getShortName(ChannelNameManager channelNameManager, String matchedName)
	{
		final String shortName = getShortName.apply(channelNameManager);

		if (shortName.contains(CURRENT_CLAN_REPLACER))
		{
			return shortName.replace(CURRENT_CLAN_REPLACER, matchedName);
		}
		else
		{
			return shortName;
		}
	}

	public boolean isRemoveRankEnabled(CleanChatChannelsConfig config)
	{
		return isRemoveRank.apply(config);
	}

	public Color getColor(CleanChatChannelsConfig config)
	{
		return getColor.apply(config);
	}

	private final Function<CleanChatChannelsConfig, Boolean> isEnabled;
	private final Function<ChannelNameManager, List<String>> getNames;
	private final BiFunction<CleanChatChannelsConfig, ChatTab, Boolean> isTabBlocked;
	private final Function<ChannelNameManager, String> getShortName;
	private final Function<CleanChatChannelsConfig, Boolean> isRemoveRank;
	private final Function<CleanChatChannelsConfig, Color> getColor;

	@Value
	public static class ChannelMatch {
		ChatChannel channel;
		String text;
	}

	@Nullable
	public static ChannelMatch findChannelMatch(String channel, ChannelNameManager channelNameManager)
	{
		if (channel == null)
		{
			return null;
		}
		for (ChatChannel chatChannel : ChatChannel.values())
		{
			String widgetChannelName = sanitizeChannelName(channel);
			String matchedChannelName = chatChannel.getNames(channelNameManager).stream()
				.map(CleanChatUtil::sanitizeChannelName)
				.filter(name -> Pattern.compile(wrapWithChannelNameRegex(name)).matcher(widgetChannelName).find())
				.findFirst()
				.orElse(null);

			if (matchedChannelName != null)
			{
				return new ChannelMatch(chatChannel, matchedChannelName);
			}
		}

		return null;
	}
}
