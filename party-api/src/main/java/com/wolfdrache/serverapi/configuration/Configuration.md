# ConfigurationService Developer Guide

`ConfigurationService` is the public API for player privacy and interaction settings.

It controls who can:
- send private messages
- send party invites
- send friend requests
- trigger friend online/offline notifications

## Get the service

Use `ApiService` to get the registered implementation:

```java
import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.configuration.ConfigurationService;

ConfigurationService configurationService = ApiService.getConfigurationService();
if (configurationService == null) {
    // Service is not registered yet
    return;
}
```

## What can be configured

### 1) Message privacy (`MsgMode`)

- `ALL`: everyone can message
- `FRIENDS_PARTY`: only friends or same party members
- `FRIENDS`: only friends
- `COMMON_FRIEND`: only players with shared friends
- `PARTY`: only same party members
- `NONE`: no private messages

### 2) Party invites (`PartyInviteMode`)

- `ALL`: everyone can invite
- `FRIENDS`: only friends can invite
- `COMMON_FRIEND`: only players with shared friends can invite
- `NONE`: no party invites

### 3) Friend requests (`FriendRequestMode`)

- `ALL`: everyone can send requests
- `COMMON_FRIEND`: only players with shared friends
- `PARTY`: only players in the same party
- `NONE`: no friend requests

### 4) Friend online status notifications (`FriendOnlineStatusMode`)

- `ALL`: notify on friend join and leave (`notifyOnJoin = true`, `notifyOnLeave = true`)
- `JOIN`: notify only on friend join (`true`, `false`)
- `LEAVE`: notify only on friend leave (`false`, `true`)
- `OFF`: no online/offline notifications (`false`, `false`)

## Core API methods

Set values:

```java
configurationService.setMsgStatus(player, ConfigurationService.MsgMode.FRIENDS);
configurationService.setPartyInviteStatus(player, ConfigurationService.PartyInviteMode.FRIENDS);
configurationService.setFriendRequestStatus(player, ConfigurationService.FriendRequestMode.COMMON_FRIEND);
configurationService.setFriendOnlineStatus(player, ConfigurationService.FriendOnlineStatusMode.JOIN);
```

Read values:

```java
ConfigurationService.MsgMode msgMode = configurationService.getMsgStatus(player);
ConfigurationService.PartyInviteMode partyMode = configurationService.getPartyInviteStatus(player);
ConfigurationService.FriendRequestMode requestMode = configurationService.getFriendRequestStatus(player);
ConfigurationService.FriendOnlineStatusMode onlineMode = configurationService.getFriendOnlineStatus(player);
```

Rotate values (cyclic next/previous):

```java
// Next value
ConfigurationService.MsgMode next = configurationService.rotateMsgStatus(player);

// Previous value
ConfigurationService.MsgMode previous = configurationService.rotateMsgStatus(player, false);

// Generic rotate by key
ConfigurationService.Status updated =
        configurationService.rotateStatus(player, ConfigurationService.ConfigurationKey.MSG, true);
```

## Interaction notes (quick references)

- `MsgManager` note (`party-plugin/src/main/java/com/wolfdrache/party/msg/MsgManager.java`):
  - message delivery is blocked by the target's `MsgMode`
  - bypass permission exists: `social.msgAllways`
- `Party.md` note (`party-api/src/main/java/com/wolfdrache/party/api/Party.md`):
  - `PartyInviteMode` directly affects `invitePlayer(...)`
  - callers should handle `false` from invite attempts
- `Friends.md` note (`party-api/src/main/java/com/wolfdrache/friends/Friends.md`):
  - `FriendRequestMode` gates who can send requests
  - `FriendOnlineStatusMode` controls join/leave friend notifications

## Developer tips

- Use `OfflinePlayer`-safe flows where needed (friend request checks can involve offline players).
- After changing a setting, update your GUI/lore/buttons immediately so players see the new state.
- If you build toggle buttons, prefer rotate methods (`rotate*` or `rotateStatus`) to avoid manual enum indexing.
- Defaults are permissive (`ALL`) when no stored value exists yet.
