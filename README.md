# Clean Chat ![Install Count](https://img.shields.io/endpoint?url=https://api.runelite.net/pluginhub/shields/installs/plugin/clean-chat) ![Rank](https://img.shields.io/endpoint?url=https://api.runelite.net/pluginhub/shields/rank/plugin/clean-chat)

#### Various adjustments to keep your chat channels clean

---

### Configuration

All the below options are toggleable (_most_ are **off** by default)

- General
  - Remove 'Welcome to RuneScape' message
  - Adjust next line indentation
    - Several options to reduce the indentation on the following lines of multi-line messages
  - Widget hiding
    - Hide the chat scrollbar
      - When hidden you can still scroll with your mouse wheel
    - Hide the chat separators
      - Bottom separator between text input and messages
      - Top separator at the top of the chat box (only in transparent mode)
      - You may occasionally see them flicker in for a second when the chat is rebuilt
    - Hide username game mode icons
      - Can hide: ironman helmets, hardcore main, leagues and/or quest speedrunning icons in usernames in the chat
  - Set a custom name for each channel
    - Intended to help you reduce the channel name size instead of full removal, but can also be customized to anything you want
    - See [below](#custom-channel-name) for more details on customization
  - Set custom player nicknames
    - Replaces usernames in chat with custom nicknames
    - See [below](#custom-nicknames) for more details on customization
  - Remove special attack messages
    - Dragon/Crystal/Infernal tools
  - Chat color bar
    - Colored bar to help identify the channel type if you remove the channel name
  - Fixed-width timestamps
    - Make all your chat messages start the same distance away from the start of the chatbox
- Clan
  - Remove 'To talk in your clan's channel...' message
  - Remove clan name from messages
  - Remove clan rank from messages
- Guest Clan
  - Remove guest clan 'To talk...' message
  - Remove guest clan 'Attempting to reconnect...' message
  - Remove guest clan name from messages
- Friend's Chat
  - Remove 'To talk, start each line of chat with the / symbol.' message
  - Remove friends chat name from messages
  - Remove 'Attempting to join chat-channel...' message
  - Remove 'Now talking in chat-channel...' message
- GIM chat
  - Remove 'To talk in your Ironman Group's channel...' message
  - Remove group name from messages
  - Remove group broadcasts from the clan chat and game tab (only display them in group and all tabs)
- Private chat
  - Remove 'To' and 'From' from the start of private chat messages

### Screenshots

Name removal before:

<img src="docs/name_removal_before.png">

After:

<img src="docs/name_removal_after.png">

### Custom channel name

- To reference your current clan name use `$$`
  - Example: `~$$~` becomes `~My Clan~`
- To add color, wrap whatever you want to color with: `<col=123456>` and `</col>` where `123456` is a hex color code
  - Example (red): `[<col=ff0000>My Clan</col>]`
- Can also be used to remove the brackets around your clan name if you so desire
- To disable either leave blank or reset to the default value (right-click the specific config name)

### Custom player nicknames

Formatted as `user name:nick name` with each entry on a separate line

Also accepts color tags (see `custom channel name` above for info on color tags)

Example:
```
user one:nick one
user two:nick two
user with color:<col=002200>green nickname</col>
```

### Fixed-width timestamps

Fixed-width timestamps adjusts your timestamps added by the chat timestamps plugin to all be the same width.
This makes all your chat messages start the same distance away from the start of the chatbox.
This works well in combination with the chat color bar.

**Limitation**: Currently this assumes that all dynamic characters in your timestamp are numbers (and therefore sets the spacing to the max width of a number).
I am not against adding support for other characters (i.e. letters) so if you use a particular formatting character that you want to be correctly fixed-width please let me know with a GitHub issue

### Known Issues

- **Setting an indentation mode other than the default (`Message`) may shift the start of multi-line messages to the right +/- 1/2 pixels**
- After hopping clan/gim broadcasts don't have a channel for a few seconds
  - Unfortunately this seems to just be a Chat History plugin or maybe even Jagex bug where the channel is not populated until you actually reconnect to it
  - I may look at fixing this as a new "feature" in the future, but it is not caused by the Clean Chat plugin
