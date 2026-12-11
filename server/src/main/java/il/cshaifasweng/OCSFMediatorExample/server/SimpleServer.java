package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.MoveRequest;
import il.cshaifasweng.OCSFMediatorExample.entities.SessionStatus;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

public class SimpleServer extends AbstractServer {
    private final ArrayList<ConnectionToClient> players = new ArrayList<>(2);

    private final Random random = new Random();
    private ConnectionToClient xPlayer;
    private ConnectionToClient currentPlayer;

    private int session;
    private char[][] board = new char[3][3];
    private char winner;
    private boolean draw;

    public SimpleServer(int port) {
        super(port);
    }

    @Override
    protected synchronized void clientConnected(ConnectionToClient client) {
        if (players.size() == 2) {
            send(client, SessionStatus.FULL);
            closeClient(client);
            return;
        }
        players.add(client);
        if (players.size() == 1) {
            send(client, SessionStatus.WAITING);
            return;
        }
        session++;
        xPlayer = players.get(random.nextInt(2));
        currentPlayer = players.get(random.nextInt(2));
        updatePlayers();
    }

    @Override
    protected synchronized void clientDisconnected(ConnectionToClient client) {
        if (!players.remove(client)) {
            return;
        }
        board = new char[3][3];
        winner = 0;
        draw = false;
        xPlayer = null;
        currentPlayer = null;
        if (!players.isEmpty()) {
            send(players.get(0), SessionStatus.WAITING);
        }
    }

    @Override
    protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
        if (msg instanceof MoveRequest) {
            play((MoveRequest) msg, client);
        }
    }

    private void play(MoveRequest move, ConnectionToClient client) {
        if (players.size() != 2 || !players.contains(client)) {
            return;
        }
        int row = move.getRow();
        int column = move.getColumn();
        if (move.getSession() != session || currentPlayer != client || winner != 0 || draw
                || row < 0 || row >= 3 || column < 0 || column >= 3 || board[row][column] != 0) {
            sendState(client);
            return;
        }
        char mark = client == xPlayer ? 'X' : 'O';
        board[row][column] = mark;
        if (hasWon(mark)) {
            winner = mark;
        } else if (isFull()) {
            draw = true;
        } else {
            currentPlayer = client == players.get(0) ? players.get(1) : players.get(0);
        }
        updatePlayers();
    }

    private boolean hasWon(char mark) {
        for (int i = 0; i < 3; i++) {
            boolean rowWin = board[i][0] == mark && board[i][1] == mark && board[i][2] == mark;
            boolean columnWin = board[0][i] == mark && board[1][i] == mark && board[2][i] == mark;
            if (rowWin || columnWin) {
                return true;
            }
        }
        boolean mainDiagonal = board[0][0] == mark && board[1][1] == mark && board[2][2] == mark;
        boolean otherDiagonal = board[0][2] == mark && board[1][1] == mark && board[2][0] == mark;
        return mainDiagonal || otherDiagonal;
    }

    private boolean isFull() {
        for (char[] row : board) {
            for (char cell : row) {
                if (cell == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    private void updatePlayers() {
        for (ConnectionToClient player : players) {
            sendState(player);
        }
    }

    private void sendState(ConnectionToClient player) {
        char mark = player == xPlayer ? 'X' : 'O';
        boolean yourTurn = winner == 0 && !draw && player == currentPlayer;
        send(player, new GameState(session, board, mark, yourTurn, winner, draw));
    }

    private void send(ConnectionToClient client, Object message) {
        try {
            client.sendToClient(message);
        } catch (IOException e) {
            closeClient(client);
        }
    }

    private void closeClient(ConnectionToClient client) {
        try {
            client.close();
        } catch (IOException e) {
            System.err.println("Could not close client connection: " + e.getMessage());
        }
    }
}
