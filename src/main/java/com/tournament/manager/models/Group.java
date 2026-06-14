package com.tournament.manager.models;

import java.io.Serializable;
import java.util.*;

public class Group implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;

    private List<RegisteredPlayer> players;

    private Map<RegisteredPlayer, GroupStanding> standings;

    public Group(String name) {

        this.name = name;

        players = new ArrayList<>();

        standings = new LinkedHashMap<>();
    }

    public String getName() {
        return name;
    }

    public List<RegisteredPlayer> getPlayers() {
        return players;
    }

    public List<GroupStanding> getStandings() {
        return new ArrayList<>(standings.values());
    }

    public void addPlayer(RegisteredPlayer player) {

        players.add(player);

        standings.put(player,
                new GroupStanding(player));
    }

    public void clear() {

        players.clear();

        standings.clear();
    }

    public void recordMatch(Match match) {

        GroupStanding p1 =
                standings.get(match.getPlayer1());

        GroupStanding p2 =
                standings.get(match.getPlayer2());

        p1.recordMatch(
                match.getGoals1(),
                match.getGoals2());

        p2.recordMatch(
                match.getGoals2(),
                match.getGoals1());
    }

    public void sortStandings() {

        List<GroupStanding> sorted =
                new ArrayList<>(standings.values());

        sorted.sort(
                Comparator
                        .comparingInt(GroupStanding::getPoints)
                        .reversed()
                        .thenComparing(
                                Comparator.comparingInt(
                                        GroupStanding::getGoalDifference)
                                        .reversed())
                        .thenComparing(
                                Comparator.comparingInt(
                                        GroupStanding::getGoalsFor)
                                        .reversed())
        );

        standings.clear();

        for (GroupStanding s : sorted) {
            standings.put(s.getPlayer(), s);
        }
    }
}