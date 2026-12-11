package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.SessionStatus;
import org.greenrobot.eventbus.EventBus;

public class SimpleClient extends AbstractClient {
    private static final SimpleClient client = new SimpleClient("localhost", 3000);
    private boolean sessionFull;

    private SimpleClient(String host, int port) {
        super(host, port);
    }

    @Override
    protected void handleMessageFromServer(Object msg) {
        if (msg == SessionStatus.FULL) {
            // The server closes this connection immediately after its reply.
            sessionFull = true;
        } else if (msg instanceof SessionStatus || msg instanceof GameState) {
            EventBus.getDefault().post(msg);
        }
    }

    @Override
    protected void connectionClosed() {
        SessionStatus reason = sessionFull ? SessionStatus.FULL : SessionStatus.DISCONNECTED;
        sessionFull = false;
        EventBus.getDefault().post(reason);
    }

    public static SimpleClient getClient() {
        return client;
    }
}
