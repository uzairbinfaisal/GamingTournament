package com.tournament.manager.models;

import java.io.Serializable;

public class GroupStanding implements Serializable {

    private static final long serialVersionUID = 1L;

    private RegisteredPlayer player;

    private int played;
    private int wins;
    private int draws;
    private int losses;
    private int points;
    private int goalsFor;
    private int goalsAgainst;

    public GroupStanding(RegisteredPlayer player) {
        this.player = player;
    }

    public RegisteredPlayer getPlayer() {
        return player;
    }

    public int getPlayed() {
        return played;
    }

    public int getWins() {
        return wins;
    }

    public int getDraws() {
        return draws;
    }

    public int getLosses() {
        return losses;
    }

    public int getPoints() {
        return points;
    }

    public int getGoalsFor() {
        return goalsFor;
    }

    public int getGoalsAgainst() {
        return goalsAgainst;
    }

    public int getGoalDifference() {
        return goalsFor - goalsAgainst;
    }

    public void recordMatch(int gf, int ga) {

        played++;

        goalsFor += gf;
        goalsAgainst += ga;

        if (gf > ga) {
            wins++;
            points += 3;
        } else if (gf < ga) {
            losses++;
        } else {
            draws++;
            points++;
        }
    }
}