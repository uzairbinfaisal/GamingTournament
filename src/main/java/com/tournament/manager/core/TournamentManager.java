package com.tournament.manager.core;

import com.tournament.manager.interfaces.TournamentOperations;
import com.tournament.manager.models.*;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

public class TournamentManager implements TournamentOperations, Serializable {

    private static final long serialVersionUID = 1L;

    public static final int TOTAL_PLAYERS = 48;
    public static final int GROUP_COUNT = 12;
    public static final int PLAYERS_PER_GROUP = 4;

    private final Random rnd = new Random();

    private final List<RegisteredPlayer> registrations = new ArrayList<>();
    private final List<Group> groups = new ArrayList<>();
    private final Map<String, List<Match>> groupMatches = new LinkedHashMap<>();
    private final Map<String, List<Match>> knockoutMatches = new LinkedHashMap<>();
    private RegisteredPlayer winner;

    private List<RegisteredPlayer> round32Players = new ArrayList<>();

    public TournamentManager() {
        for (int i = 0; i < GROUP_COUNT; i++) {
            groups.add(new Group("Group " + (char) ('A' + i)));
        }
    }

    // ---------------- REGISTRATION ----------------

    public void register(RegisteredPlayer p) {
        if (registrations.size() >= TOTAL_PLAYERS) {
            throw new IllegalStateException("Maximum 48 players allowed.");
        }
        registrations.add(p);
    }

    public List<RegisteredPlayer> getRegistrations() {
        return Collections.unmodifiableList(registrations);
    }

    public void autofill() {
        registrations.clear();

        String[] names = {
                "Ali","Ahmed","Usman","Zain","Saad","Hamza","Bilal","Fahad",
                "Irfan","Kashif","Noman","Rizwan","Taha","Yasir","Danish","Ahsan"
        };

        for (int i = 0; i < TOTAL_PLAYERS; i++) {
            String name = names[i % names.length] + " " + (i + 1);
            String contact = "03" + (100000000 + rnd.nextInt(900000000));
            String email = name.replace(" ", ".").toLowerCase() + "@mail.com";

            registrations.add(new RegisteredPlayer(name, contact, email, "receipt.png"));
        }
    }

    // ---------------- CLIENT INTERACTIVE GROUP ENGINE ----------------

    public void initializeGroupStage() {
        if (registrations.size() != TOTAL_PLAYERS) {
            throw new IllegalStateException("Need exactly 48 players.");
        }

        groupMatches.clear();
        knockoutMatches.clear();
        winner = null;

        List<RegisteredPlayer> shuffled = new ArrayList<>(registrations);
        Collections.shuffle(shuffled, rnd);

        groups.clear();
        for (int i = 0; i < GROUP_COUNT; i++) {
            groups.add(new Group("Group " + (char) ('A' + i)));
        }

        int index = 0;
        for (Group g : groups) {
            for (int i = 0; i < PLAYERS_PER_GROUP; i++) {
                g.addPlayer(shuffled.get(index++));
            }
        }

        for (Group g : groups) {
            List<Match> matches = new ArrayList<>();
            List<RegisteredPlayer> players = g.getPlayers();

            for (int i = 0; i < players.size(); i++) {
                for (int j = i + 1; j < players.size(); j++) {
                    matches.add(new Match(players.get(i), players.get(j), -1, -1, false));
                }
            }
            groupMatches.put(g.getName(), matches);
            g.sortStandings();
        }
    }

    @Override
    public void simulateGroupStage() {
        initializeGroupStage();
        autofillAllGroups();
    }

    public void autofillAllGroups() {
        for (Group g : groups) {
            List<Match> matches = groupMatches.get(g.getName());
            if (matches != null) {
                for (Match m : matches) {
                    if (m.getGoals1() == -1) {
                        m.setScore(rnd.nextInt(5), rnd.nextInt(5));
                    }
                }
            }
        }
        for (int i = 0; i < groups.size(); i++) {
            recalculateGroupStandings(groups.get(i).getName());
        }
    }

    public void recalculateGroupStandings(String groupName) {
        Group oldGroup = null;
        int targetIndex = -1;
        for (int i = 0; i < groups.size(); i++) {
            if (groups.get(i).getName().equalsIgnoreCase(groupName)) {
                oldGroup = groups.get(i);
                targetIndex = i;
                break;
            }
        }
        if (oldGroup == null || targetIndex == -1) return;

        List<RegisteredPlayer> originalPlayers = oldGroup.getPlayers();
        Group freshGroup = new Group(groupName);
        for (RegisteredPlayer p : originalPlayers) {
            freshGroup.addPlayer(p);
        }

        List<Match> matches = groupMatches.get(groupName);
        if (matches != null) {
            for (Match m : matches) {
                if (m.getGoals1() != -1 && m.getGoals2() != -1) {
                    freshGroup.recordMatch(m);
                }
            }
        }
        freshGroup.sortStandings();
        groups.set(targetIndex, freshGroup);
    }

public boolean finalizeGroupsAndPrepareKnockouts() {
    if (groupMatches.isEmpty()) return false;
    for (Group g : groups) {
        List<Match> matches = groupMatches.get(g.getName());
        if (matches == null) return false;
        for (Match m : matches) {
            if (m.getGoals1() == -1) return false; 
        }
    }
    calculateRound32();
    
    // FIX: Automatically build the match pairs immediately upon advancing!
    buildRoundOf32(); 
    
    return true;
}

    private void calculateRound32() {
        List<RegisteredPlayer> top2 = new ArrayList<>();
        List<GroupStanding> third = new ArrayList<>();

        for (Group g : groups) {
            List<GroupStanding> s = g.getStandings();
            top2.add(s.get(0).getPlayer());
            top2.add(s.get(1).getPlayer());
            third.add(s.get(2));
        }

        third.sort(new Comparator<GroupStanding>() {
            @Override
            public int compare(GroupStanding s1, GroupStanding s2) {
                int res = Integer.compare(s2.getPoints(), s1.getPoints());
                if (res != 0) return res;
                res = Integer.compare(s2.getGoalDifference(), s1.getGoalDifference());
                if (res != 0) return res;
                return Integer.compare(s2.getGoalsFor(), s1.getGoalsFor());
            }
        });

        List<RegisteredPlayer> bestThird = third.stream()
                .limit(8)
                .map(GroupStanding::getPlayer)
                .collect(Collectors.toList());

        round32Players = new ArrayList<>();
        round32Players.addAll(top2);
        round32Players.addAll(bestThird);

        Collections.shuffle(round32Players, rnd);
    }

    public List<RegisteredPlayer> getRound32Players() {
        return round32Players;
    }

    public Map<String, List<Match>> getGroupMatches() {
        return Collections.unmodifiableMap(groupMatches);
    }

    public List<Group> getGroups() {
        return Collections.unmodifiableList(groups);
    }

    // ---------------- KNOCKOUT ENGINE ----------------

    @Override
    public void buildRoundOf32() {
        knockoutMatches.clear();
        winner = null;
        if (round32Players.isEmpty()) {
            autofill();
            calculateRound32();
        }
        knockoutMatches.put("Round of 32", buildKnockoutRound(round32Players));
    }

    @Override
    public void simulateKnockouts() {
        if (!knockoutMatches.containsKey("Round of 32")) {
            buildRoundOf32();
        }
        String[] sequence = {"Round of 32", "Round of 16", "Quarter Finals", "Semi Finals", "Final"};
        for (String round : sequence) {
            autofillRound(round);
            if (round.equals("Final")) break;
            advanceRoundFrom(round);
        }
    }

    private List<Match> buildKnockoutRound(List<RegisteredPlayer> players) {
        List<Match> matches = new ArrayList<>();
        for (int i = 0; i < players.size(); i += 2) {
            if (i + 1 < players.size()) {
                matches.add(new Match(players.get(i), players.get(i + 1), -1, -1, true));
            }
        }
        return matches;
    }

    public void autofillRound(String roundName) {
        List<Match> matches = knockoutMatches.get(roundName);
        if (matches != null) {
            for (Match m : matches) {
                if (m.getGoals1() == -1) {
                    int g1 = rnd.nextInt(5);
                    int g2 = rnd.nextInt(5);
                    while (g1 == g2) {
                        g2 = rnd.nextInt(5);
                    }
                    m.setScore(g1, g2);
                }
            }
        }
    }

    public boolean advanceRoundFrom(String currentRound) {
        List<Match> matches = knockoutMatches.get(currentRound);
        if (matches == null || matches.isEmpty()) return false;

        for (Match m : matches) {
            if (m.getGoals1() == -1 || m.getGoals2() == -1) {
                return false; 
            }
        }

        List<RegisteredPlayer> winners = new ArrayList<>();
        for (Match m : matches) {
            RegisteredPlayer roundWinner = m.getWinner();
            if (roundWinner != null) {
                winners.add(roundWinner);
            } else {
                if (m.getGoals1() > m.getGoals2()) {
                    winners.add(m.getPlayer1());
                } else {
                    winners.add(m.getPlayer2());
                }
            }
        }

        String nextRound = "";
        switch (currentRound) {
            case "Round of 32": nextRound = "Round of 16"; break;
            case "Round of 16": nextRound = "Quarter Finals"; break;
            case "Quarter Finals": nextRound = "Semi Finals"; break;
            case "Semi Finals": nextRound = "Final"; break;
            default: return false;
        }
        knockoutMatches.put(nextRound, buildKnockoutRound(winners));
        return true;
    }

    public String getCurrentActiveRound() {
        String[] sequence = {"Round of 32", "Round of 16", "Quarter Finals", "Semi Finals", "Final"};
        for (String round : sequence) {
            List<Match> matches = knockoutMatches.get(round);
            if (matches == null) continue;

            for (Match m : matches) {
                if (m.getGoals1() == -1 || m.getGoals2() == -1) {
                    return round;
                }
            }
        }
        return null;
    }

    public String getRoundReadyForAdvancement() {
        String[] sequence = {"Round of 32", "Round of 16", "Quarter Finals", "Semi Finals"};
        for (String round : sequence) {
            List<Match> matches = knockoutMatches.get(round);
            if (matches == null || matches.isEmpty()) continue;

            boolean allPlayed = true;
            for (Match m : matches) {
                if (m.getGoals1() == -1 || m.getGoals2() == -1) {
                    allPlayed = false;
                    break;
                }
            }

            String nextRound = getNextRound(round);
            if (allPlayed && !knockoutMatches.containsKey(nextRound)) {
                return round;
            }
        }
        return null;
    }

    private String getNextRound(String currentRound) {
        switch (currentRound) {
            case "Round of 32": return "Round of 16";
            case "Round of 16": return "Quarter Finals";
            case "Quarter Finals": return "Semi Finals";
            case "Semi Finals": return "Final";
            default: return null;
        }
    }

    public Map<String, List<Match>> getKnockoutMatches() {
        return knockoutMatches;
    }

    public RegisteredPlayer getWinner() {
        List<Match> finalRound = knockoutMatches.get("Final");
        if (finalRound != null && !finalRound.isEmpty()) {
            Match finalMatch = finalRound.get(0);
            if (finalMatch.getGoals1() != -1) {
                return finalMatch.getWinner();
            }
        }
        return winner;
    }
    // Add these to TournamentManager
public RegisteredPlayer getRunnerUp() {
    List<Match> finalMatch = knockoutMatches.get("Final");
    if (finalMatch == null || finalMatch.get(0).getGoals1() == -1) return null;
    Match m = finalMatch.get(0);
    return (m.getGoals1() > m.getGoals2()) ? m.getPlayer2() : m.getPlayer1();
}

public List<RegisteredPlayer> getThirdPlaceWinners() {
    List<RegisteredPlayer> semiLosers = new ArrayList<>();
    List<Match> semiMatches = knockoutMatches.get("Semi Finals");
    if (semiMatches == null || semiMatches.get(0).getGoals1() == -1) return semiLosers;
    
    for (Match m : semiMatches) {
        semiLosers.add((m.getGoals1() > m.getGoals2()) ? m.getPlayer2() : m.getPlayer1());
    }
    return semiLosers;
    }
}