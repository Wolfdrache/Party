package com.wolfdrache.party.party;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.party.api.PartyUpdateEvent;
import com.wolfdrache.party.friends.FriendsManager;
import com.wolfdrache.party.general.ConfigurationManager;
import com.wolfdrache.party.general.MessageHelper;
import com.wolfdrache.party.general.ConfigurationManager.PlayerConfiguration;

public class PartyManager {
    private final ConfigurationManager configurationManager;
    private final FriendsManager friendsManager;

    private final Map<Player, PartyData> partyDataMap = new HashMap<>();
    private final Map<Player, Set<Player>> pendingInvites = new HashMap<>();

    public PartyManager(ConfigurationManager configurationManager, FriendsManager friendsManager) {
        this.configurationManager = configurationManager;
        this.friendsManager = friendsManager;
    }

    private void firePartyUpdate(Player player, Player target, PartyUpdateEvent.PartyUpdateType updateType) {
        Bukkit.getPluginManager().callEvent(new PartyUpdateEvent(player, target, updateType));
    }

    public boolean invitePlayer(Player player, Player invitedPlayer) {
        PlayerConfiguration invitedPlayerConfig = configurationManager.getPlayerConfiguration(invitedPlayer);
        switch (invitedPlayerConfig.partyInviteMode) {
            case ALL:
                break;
            case COMMON_FRIEND:
                if (!friendsManager.haveCommonFriends(player, invitedPlayer)) {
                    MessageHelper.sendMessage(player, MessageHelper.Type.PARTY, "§7" + Helper.getPlayerRankName(invitedPlayer) + "§c akzeptiert nur Party-Einladungen von gemeinsamen Freunden.");
                    return false;
                }
                break;
            case FRIENDS:
                if (!friendsManager.areFriends(player, invitedPlayer)) {
                    MessageHelper.sendMessage(player, MessageHelper.Type.PARTY, "§7" + Helper.getPlayerRankName(invitedPlayer) + "§c akzeptiert nur Party-Einladungen von Freunden.");
                    return false;
                }
                break;
            case NONE:
                MessageHelper.sendMessage(player, MessageHelper.Type.PARTY, "§7" + Helper.getPlayerRankName(invitedPlayer) + "§c akzeptiert keine Party-Einladungen.");
                return false;
        }
        PartyData partyData = partyDataMap.get(player);
        if (partyData == null) {
            partyData = new PartyData(player);
            partyDataMap.put(player, partyData);
        }
        if (!partyData.leader.equals(player)) {
            MessageHelper.sendMessage(player, MessageHelper.Type.PARTY, "§cDu musst der Party-Leader sein, um Spieler einzuladen.");
            return false;
        } else if (partyData.leader.equals(invitedPlayer) || partyData.members.contains(invitedPlayer)) {
            MessageHelper.sendMessage(player, MessageHelper.Type.PARTY, "§c" + Helper.getPlayerRankName(invitedPlayer) + " ist bereits in der Party.");
            return false;
        }
        MessageHelper.sendPartyInviteMessage(player, invitedPlayer);
        partyData.invited.add(invitedPlayer);
        pendingInvites.computeIfAbsent(invitedPlayer, _ -> new HashSet<>()).add(player);
        for (Player member : getPartyMembers(player)) {
            MessageHelper.sendMessage(member, MessageHelper.Type.PARTY, "§aEinladung an " + Helper.getPlayerRankName(invitedPlayer) + " gesendet.");
            firePartyUpdate(member, invitedPlayer, PartyUpdateEvent.PartyUpdateType.PARTY_INVITE_SENT);
        }
        firePartyUpdate(invitedPlayer, player, PartyUpdateEvent.PartyUpdateType.PARTY_INVITE_RECEIVED);
        return true;
    }

    public void kickPlayer(Player player, Player playerToKick) {
        PartyData partyData = partyDataMap.get(player);
        if (partyData == null) {
            return;
        }
        if (partyData.leader.equals(player)) {
            List<Player> partyMembers = getPartyMembers(player);
            for (Player member : partyMembers) {
                MessageHelper.sendMessage(member, MessageHelper.Type.PARTY, Helper.getPlayerRankName(playerToKick) + " §cwurde aus der Party entfernt.");
            }
            partyData.members.remove(playerToKick);
            partyDataMap.remove(playerToKick);
            for (Player member : partyMembers) {
                firePartyUpdate(member, playerToKick, PartyUpdateEvent.PartyUpdateType.PARTY_LEFT);
            }
            firePartyUpdate(playerToKick, playerToKick, PartyUpdateEvent.PartyUpdateType.PARTY_LEFT);
        }
    }

    public void leaveParty(Player player) {
        PartyData partyData = partyDataMap.get(player);
        if (partyData == null) {
            return;
        }

        List<Player> partyMembers = new ArrayList<>(getPartyMembers(player));
        for (Player member : partyMembers) {
            MessageHelper.sendMessage(member, MessageHelper.Type.PARTY, Helper.getPlayerRankName(player) + " §chat die Party verlassen.");
        }

        if (partyData.leader.equals(player)) {
            Player newLeader = null;
            Player oldLeader = partyData.leader;
            if (!partyData.members.isEmpty()) {
                newLeader = partyData.members.getFirst();
                partyData.members.removeFirst();
                for (Player member : getPartyMembers(player)) {
                    MessageHelper.sendMessage(member, MessageHelper.Type.PARTY, Helper.getPlayerRankName(newLeader) + "§a ist nun der Party-Leader.");
                }
                partyData.leader = newLeader;
            }
            for (Player invited : partyData.invited) {
                Set<Player> invites = pendingInvites.getOrDefault(invited, new HashSet<>());
                invites.remove(oldLeader);
                if (newLeader != null) {
                    invites.add(newLeader);
                }
            }
            partyDataMap.remove(player);
        } else {
            partyData.members.remove(player);
            partyDataMap.remove(player);
        }

        for (Player member : partyMembers) {
            if (!member.equals(player)) {
                firePartyUpdate(member, player, PartyUpdateEvent.PartyUpdateType.PARTY_LEFT);
            }
        }
        firePartyUpdate(player, null, PartyUpdateEvent.PartyUpdateType.PARTY_LEFT);
    }

    public void disbandParty(Player player) {
        PartyData partyData = partyDataMap.get(player);
        if (partyData == null) {
            return;
        }
        if (partyData.leader.equals(player)) {
            List<Player> partyMembers = new ArrayList<>(getPartyMembers(player));
            for (Player member : partyMembers) {
                partyDataMap.remove(member);
                MessageHelper.sendMessage(member, MessageHelper.Type.PARTY, "§cDie Party wurde aufgelöst.");
                firePartyUpdate(member, null, PartyUpdateEvent.PartyUpdateType.PARTY_DISBANDED);
            }
            for (Player invited : new ArrayList<>(partyData.invited)) {
                Set<Player> invites = pendingInvites.getOrDefault(invited, new HashSet<>());
                invites.remove(player);
                if (invites.isEmpty()) {
                    pendingInvites.remove(invited);
                }
                firePartyUpdate(invited, player, PartyUpdateEvent.PartyUpdateType.PARTY_DISBANDED);
            }
        }
    }

    public void acceptInvite(Player player, Player invitingPlayer) {
        if (isInParty(player)) {
            leaveParty(player);
        }
        PartyData partyData = partyDataMap.get(invitingPlayer);
        if (partyData == null || !partyData.invited.contains(player) || !pendingInvites.getOrDefault(player, Set.of()).contains(invitingPlayer)) {
            MessageHelper.sendMessage(player, MessageHelper.Type.PARTY, "§cDie Einladung von " + Helper.getPlayerRankName(invitingPlayer) + "§c existiert nicht.");
            return;
        }
        partyData.members.add(player);
        partyDataMap.put(player, partyData);
        partyData.invited.remove(player);
        pendingInvites.getOrDefault(player, new HashSet<>()).remove(invitingPlayer);
        if (pendingInvites.getOrDefault(player, Set.of()).isEmpty()) {
            pendingInvites.remove(player);
        }
        for (Player member : getPartyMembers(player)) {
            MessageHelper.sendMessage(member, MessageHelper.Type.PARTY, Helper.getPlayerRankName(player) + "§a ist der Party beigetreten.");
            firePartyUpdate(member, player, PartyUpdateEvent.PartyUpdateType.INVITE_ACCEPTED);
        }
    }

    public List<Player> getPartyMembers(Player player) {
        PartyData partyData = partyDataMap.get(player);
        if (partyData == null) {
            return List.of();
        }
        List<Player> returnList = new ArrayList<>();
        returnList.add(partyData.leader);
        returnList.addAll(partyData.members);
        return returnList;
    }

    public boolean isInParty(Player player) {
        PartyData partyData = partyDataMap.get(player);
        return partyData != null;
    }

    public boolean isPartyLeader(Player player) {
        PartyData partyData = partyDataMap.get(player);
        return partyData != null && partyData.leader.equals(player);
    }

    public Set<Player> getPendingInvites(Player player) {
        return pendingInvites.getOrDefault(player, Set.of());
    }

    public Player getPartyLeader(Player player) {
        PartyData partyData = partyDataMap.get(player);
        return partyData != null ? partyData.leader : null;
    }

    public void declineInvite(Player player, Player invitingPlayer) {
        PartyData partyData = partyDataMap.get(invitingPlayer);
        if (partyData == null || !partyData.invited.contains(player) || !pendingInvites.getOrDefault(player, Set.of()).contains(invitingPlayer)) {
            MessageHelper.sendMessage(player, MessageHelper.Type.PARTY, "§cDie Einladung von " + Helper.getPlayerRankName(invitingPlayer) + "§c existiert nicht.");
            return;
        }
        partyData.invited.remove(player);
        pendingInvites.getOrDefault(player, new HashSet<>()).remove(invitingPlayer);
        if (pendingInvites.getOrDefault(player, Set.of()).isEmpty()) {
            pendingInvites.remove(player);
        }
        MessageHelper.sendMessage(player, MessageHelper.Type.PARTY, "§cDu hast die Einladung von " + Helper.getPlayerRankName(invitingPlayer) + "§c abgelehnt.");
        for (Player member : getPartyMembers(invitingPlayer)) {
            firePartyUpdate(member, player, PartyUpdateEvent.PartyUpdateType.INVITE_DECLINED);
        }
    }

    public void cancelPendingInvites(Player player) {
        Set<Player> invites = pendingInvites.get(player);
        if (invites != null) {
            for (Player invitingPlayer : new HashSet<>(invites)) {
                PartyData partyData = partyDataMap.get(invitingPlayer);
                if (partyData != null) {
                    declineInvite(player, invitingPlayer);
                }
            }
        }
    }

    public boolean areInSameParty(Player player, Player target) {
        PartyData playerParty = partyDataMap.get(player);
        PartyData targetParty = partyDataMap.get(target);
        return targetParty != null && playerParty == targetParty;
    }
}
