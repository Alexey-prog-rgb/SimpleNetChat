import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.Map;
import java.util.concurrent.Callable;


// Поток для обработки вводимых данных от пользователя № 1 к пользователю № 2
// Поток получает поток ввода от пользователя № 1 и передаёт данные пользователю № 1
// Object monitor служит для синхронизации потоков
public class InputCallable implements Callable<String> {
    private final BufferedReader in;
    private final Long id;
    private final Map<Long, OutputStreamWriter> outs;

    public InputCallable(BufferedReader in, Long id, Map<Long, OutputStreamWriter> outs) {
        this.in = in;
        this.id = id;
        this.outs = outs;
    }

    @Override
    public String call() {
        if(in == null){
            return "";
        }

        Logger dbgLog = ChatServerImpl.getDbgLog();
        Logger msgLog = ChatServerImpl.getMsgLog();
        ObjectMapper mapper = ChatServerImpl.getMapper();

        while (true) {
                try{
                    // получаем сообщение от пользователя
                    String msg = in.readLine();
                    ChatMessage chatMessage = mapper.readValue(msg, ChatMessage.class);
                    dbgLog.log("InputCallable->call: get message from user with id = " + id + ":  " + chatMessage.getMessage());

                    // завершение чата
                    if(chatMessage.getMessage().contains("/exit")){
                        msgLog.log(chatMessage.getMessage());
                        dbgLog.log("InputCallable->call: user with id = " + id + " has disconnected by exit-message = " + chatMessage.getMessage());
                        break;
                    }

                    // рассылка сообщения всем пользователям, кроме отправителя
                    synchronized (outs){
                        outs.entrySet()
                                .stream()
                                .filter(entry -> entry.getKey() != id)
                                .forEach(entry -> {
                                    var out = entry.getValue();
                                    try {
                                        out.write(chatMessage.toJson() + "\n");
                                        out.flush();
                                    } catch (IOException e) {
                                        dbgLog.log("InputCallable->call: error while sending message from user: " + e + "\n");
                                        throw new RuntimeException(e);
                                    }
                                });
                        msgLog.log(chatMessage.getMessage());
                    }
                }catch(IOException e){
                    dbgLog.log("InputCallable->call: error while sending message from user: " + e + "\n");
                }
        }
        return "";    }
}
