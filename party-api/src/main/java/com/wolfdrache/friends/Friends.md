# FriendsService Developer Guide

`FriendsService` is the public API for friend relationships, friend requests, and friend-related checks.

## Get the service

Use `ApiService` to get the registered implementation:

```java
import com.wolfdrache.friends.FriendsService;
import com.wolfdrache.serverapi.ApiService;

FriendsService friendsService = ApiService.getFriendsService();
if (friendsService == null) {
    // Service is not registered yet
    return;
}
```

## Data model

`FriendData` contains:
- `friend` (`OfflinePlayer`): the related player
- `timeStamp` (`String`): when the relation/request was created

## Read operations

- `getFriends(OfflinePlayer player)` -> current friend list (online friends are sorted first)
- `getFriendRequests(OfflinePlayer player)` -> incoming friend requests
- `getSentFriendRequests(OfflinePlayer player)` -> outgoing friend requests
- `areFriends(OfflinePlayer player, OfflinePlayer friend)` -> direct friendship check
- `haveCommonFriends(OfflinePlayer player, OfflinePlayer friend)` -> shared-friends check
- `getFriendCount(OfflinePlayer player)` -> amount of friends
- `getMaxFriends()` -> configured max friends limit

## Write operations

- `sendFriendRequest(Player player, OfflinePlayer target)`
- `replyFriendRequest(Player player, OfflinePlayer requester, boolean accept)`
- `cancelFriendRequest(Player player, OfflinePlayer target)`
- `removeFriend(Player player, OfflinePlayer friend)`

### Typical request flow

1. `sendFriendRequest(...)` to create a pending request.
2. Target reads incoming requests with `getFriendRequests(...)`.
3. Target accepts/declines with `replyFriendRequest(..., true/false)`.
4. Sender may cancel before reply with `cancelFriendRequest(...)`.

## Events

Friend updates are published as `FriendsUpdateEvent`.

Types:
- `REQUEST_SENT`
- `REQUEST_ACCEPTED`
- `REQUEST_DECLINED`
- `REQUEST_CANCELLED`
- `FRIEND_REMOVED`
- `FRIEND_ONLINE`
- `FRIEND_OFFLINE`

Listen to this event if your plugin needs UI refreshes, notifications, or side effects when friend state changes.

## ConfigurationService hint (friend-related)

`ConfigurationService` controls who may interact with a player and which online/offline notices they receive:

- `FriendRequestMode`
  - `ALL`: everyone can send requests
  - `COMMON_FRIEND`: only players with shared friends
  - `PARTY`: only players in the same party
  - `NONE`: no friend requests

- `FriendOnlineStatusMode`
  - `ALL`: notify on join and leave
  - `JOIN`: notify only when friends come online
  - `LEAVE`: notify only when friends go offline
  - `OFF`: no online/offline friend notifications

Use `setFriendRequestStatus(...)` and `setFriendOnlineStatus(...)` (or rotate methods) to change these settings per player.

## Notes for plugin developers

- Write methods require a `Player` as actor (the player performing the action).
- Targets can be `OfflinePlayer`, so actions may involve offline users.
- The service enforces request/friend constraints internally (for example max-friends limits and request rules).
