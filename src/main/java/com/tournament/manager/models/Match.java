package com.tournament.manager.models;

import java.io.Serializable;

public class Match implements Serializable {

    private static final long serialVersionUID = 1L;

    private RegisteredPlayer player1;
    private RegisteredPlayer player2;

    private int goals1;
    private int goals2;

    private int penalties1 = -1;
    private int penalties2 = -1;

    private boolean knockout;

    public Match(RegisteredPlayer player1,
                 RegisteredPlayer player2,
                 int goals1,
                 int goals2,
                 boolean knockout) {

        this.player1 = player1;
        this.player2 = player2;
        this.goals1 = goals1;
        this.goals2 = goals2;
        this.knockout = knockout;
    }

    public RegisteredPlayer getPlayer1() {
        return player1;
    }

    public RegisteredPlayer getPlayer2() {
        return player2;
    }

    public int getGoals1() {
        return goals1;
    }

    public int getGoals2() {
        return goals2;
    }

    public boolean isKnockout() {
        return knockout;
    }

    public void setScore(int g1, int g2) {
        goals1 = g1;
        goals2 = g2;
    }

    public void setPenalties(int p1, int p2) {
        penalties1 = p1;
        penalties2 = p2;
    }

    public RegisteredPlayer getWinner() {

        if (goals1 > goals2)
            return player1;

        if (goals2 > goals1)
            return player2;

        if (penalties1 > penalties2)
            return player1;

        if (penalties2 > penalties1)
            return player2;

        return null;
    }

    public RegisteredPlayer getLoser() {

        RegisteredPlayer winner = getWinner();

        if (winner == null)
            return null;

        return winner == player1 ? player2 : player1;
    }

    public String scoreLine() {

        String score =
                player1.getName() + " "
                        + goals1 + " - "
                        + goals2 + " "
                        + player2.getName();

        if (penalties1 >= 0 && penalties2 >= 0) {
            score += " (Pens "
                    + penalties1 + "-"
                    + penalties2 + ")";
        }

        return score;
    }
}