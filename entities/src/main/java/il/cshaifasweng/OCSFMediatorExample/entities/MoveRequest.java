package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public class MoveRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int session;
    private final int row;
    private final int column;

    public MoveRequest(int session, int row, int column) {
        this.session = session;
        this.row = row;
        this.column = column;
    }

    public int getSession() {
        return session;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }
}
