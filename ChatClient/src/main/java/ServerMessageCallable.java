import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Scanner;
import java.util.concurrent.Callable;

public class ServerMessageCallable implements Callable {
    private BufferedReader serverInput;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Object monitor;

    public ServerMessageCallable(BufferedReader serverInput, Object monitor) {
        this.serverInput = serverInput;
        this.monitor = monitor;
    }

    public String call()  {
        Logger dbgLog = ChatClientImpl.getDbgLog();
        while (true) {
            String msgForChat = null;
            try {
                String serverMsg = serverInput.readLine();
                ChatMessage msg = mapper.readValue(serverMsg, ChatMessage.class);
                msgForChat = msg.getNickname() + "(" +msg.getTime() + ") > " + msg.getMessage();
            } catch (IOException e) {
                dbgLog.log("Client->ServerMessageCallable->call: error reading message from server: " + e);
                break;
            }

            synchronized (monitor){
                    System.out.println(msgForChat);
                    dbgLog.log("Client->ServerMessageCallable->call: message from server: " + msgForChat);
            }
        }
        dbgLog.log("Client->ServerMessageCallable->call: exiting");
        return "";
    }
}
