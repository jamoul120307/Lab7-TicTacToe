package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public class GameState implements Serializable {
    private static final long serialVersionUID = 1L;

    private final char mark;
    private final boolean yourTurn;

    private final int session;
    private final char[][] board = new char[3][3];
    private final char winner;
    private final boolean draw;

    public GameState(int session, char[][] board, char mark, boolean yourTurn, char winner, boolean draw) {
        this.session = session;
        for (int row = 0; row < 3; row++) {
            this.board[row] = board[row].clone();
        }
        this.winner = winner;
        this.draw = draw;
        this.mark = mark;
        this.yourTurn = yourTurn;
    }

    public int getSession() {
        return session;
    }

    public char getCell(int row, int column) {
        return board[row][column];
    }

    public char getWinner() {
        return winner;
    }

    public boolean isDraw() {
        return draw;
    }

    public char getMark() {
        return mark;
    }

    public boolean isYourTurn() {
        return yourTurn;
    }
}
