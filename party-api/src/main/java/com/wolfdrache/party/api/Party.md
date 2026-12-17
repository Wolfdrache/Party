# PartyService quick guide

`PartyService` is the public API to create and manage player parties.

## Get the service

Use `ApiService` to resolve the current `PartyService` implementation:

```java
import com.wolfdrache.party.api.PartyService;
import com.wolfdrache.serverapi.ApiService;

PartyService partyService = ApiService.getPartyService();
if (partyService == null) {
    // Service is not registered yet
    return;
}
```

## Typical usage

1. Get `PartyService` through `ApiService.getPartyService()`.
2. Check state before actions (`isInParty`, `isPartyLeader`, `areSameParty`).
3. Run party actions (`invitePlayer`, `acceptInvite`, `kickPlayer`, `leaveParty`, `disbandParty`).
4. Subscribe to `PartyUpdateEvent` to react to party changes in your UI/messages.

## Minimal examples

```java
if (!partyService.isInParty(player)) {
    partyService.invitePlayer(player, target);
}

if (partyService.isPartyLeader(player)) {
    partyService.kickPlayer(player, member);
}

if (partyService.areSameParty(player, other)) {
    // do team-only logic
}
```

```java
@EventHandler
public void onPartyUpdate(PartyUpdateEvent event) {
    switch (event.getUpdateType()) {
        case PARTY_INVITE_RECEIVED -> {
            // notify invited player
        }
        case INVITE_ACCEPTED -> {
            // refresh party UI/list
        }
    }
}
```

## What to know about ConfigurationService

`ConfigurationService` controls player privacy/status settings that affect party behavior.

For party interactions, the important one is `PartyInviteMode`:
- `ALL`: everyone can invite
- `FRIENDS`: only friends can invite
- `COMMON_FRIEND`: invite requires shared friend
- `NONE`: no party invites

Short hint: `invitePlayer(...)` returns a boolean (`true` = invite was sent, `false` = blocked/failed, e.g. due to target configuration). Always check the return value and handle the "invite not allowed" case gracefully in your command/UI flow.
