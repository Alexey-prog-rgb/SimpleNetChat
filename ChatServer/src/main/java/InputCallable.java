import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.concurrent.Callable;


// Поток для обработки вводимых данных от пользователя № 1 к пользователю № 2
// Поток получает поток ввода от пользователя № 1 и передаёт данные пользователю № 1
// Object monitor служит для синхронизации потоков
public class InputCallable implements Callable<String> {
    private BufferedReader in;
    private OutputStreamWriter out;

    public InputCallable(BufferedReader in, OutputStreamWriter out) {
        this.in = in;
        this.out = out;
    }

    @Override
    public String call() {
        if(in == null || out == null){
            return "";
        }

        Logger log = ChatServerImpl.getLog();
        ObjectMapper mapper = ChatServerImpl.getMapper();

        while (true) {
                try{
                    // получаем сообщение от пользователя № 1
                    String msg = in.readLine();
                    ChatMessage chatMessage = mapper.readValue(msg, ChatMessage.class);
                    log.log("InputCallable->call: get message from user with id = " + chatMessage.getId() + "\n");

                    // завершение чата
                    if(chatMessage.getMessage().equals("end")){
                        break;
                    }

                    // передаём сообщение пользователю № 2
                    out.write(msg + "\n");
                }catch(IOException e){
                    log.log("InputCallable->call: error while sending message from user: " + e + "\n");
                }
        }
        return "";    }
}
