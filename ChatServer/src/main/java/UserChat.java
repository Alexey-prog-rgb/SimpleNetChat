import tools.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.Socket;
import java.time.LocalTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

// Класс для поддержания чата между двумя пользователями.
// При создании чата, пользователям отправляется id (назначается автоматически через поле userIdCounter).
// Класс пересылает сообщения между пользователями.
public class UserChat implements Runnable{
    private Socket client1, client2;
    private Long userId1, userId2;

    public UserChat(Socket client1, Long userId1, Socket client2, Long userId2) {
        this.client1 = client1;
        this.userId1 = userId1;
        this.client2 = client2;
        this.userId2 = userId2;
    }

    @Override
    public void run() {
        // Получение потоков для отправки и получения сообщений
        BufferedReader in1 = null, in2 = null;
        OutputStreamWriter out1 = null, out2 = null;
        Logger log = ChatServerImpl.getLog();
        ObjectMapper mapper = ChatServerImpl.getMapper();
        log.log("UserChat->run: started with clients " + client1 + " " + client2);
        log.log("UserChat->run: test sockets (isClosed): " + client1.isClosed() + " " + client2.isClosed());
        try{
            in1 = new BufferedReader(new InputStreamReader(client1.getInputStream()));
            out1 = new OutputStreamWriter(client1.getOutputStream());
            in2 = new BufferedReader(new InputStreamReader(client2.getInputStream()));
            out2 = new OutputStreamWriter(client2.getOutputStream());
        }catch(Exception e){
            log.log("UserChat->run: error in getting in/out streams for clients: " + e);
            try {
                client1.close();
                client2.close();
            } catch (IOException e1) {
                throw new RuntimeException(e1);
            }
            return;
        }

        // приветствие от клиентов
        String msg1, msg2;
        try {
            msg1 = in1.readLine();
            msg2 = in2.readLine();
        } catch (IOException e) {
            log.log("UserChat->run: error reading hello messages: " + e + "\n");
            log.log("UserChat->run: interrapted");
            try {
                client1.close();
                client2.close();
            } catch (IOException e1) {
                throw new RuntimeException(e1);
            }
            return;
        }

        ChatMessage chatMsg1 = mapper.readValue(msg1, ChatMessage.class);
        ChatMessage chatMsg2 = mapper.readValue(msg2, ChatMessage.class);
        log.log("UserChat->run: get hello messages: " + chatMsg1 + " " + chatMsg2);
        if(chatMsg1.getId() != -1 && chatMsg2.getId() != -1){
            log.log("UserChat->run: error in hello messages, wrong format (id != -1) \n");
            log.log("UserChat->run: interrapted");
            try {
                client1.close();
                client2.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return;
        }

        // отправка id каждому клиенту
        ChatMessage answer1 = new ChatMessage(userId1, "", "", LocalTime.now().toString());
        ChatMessage answer2 = new ChatMessage(userId2, "", "", LocalTime.now().toString());
        try {
            out1.write(answer1.toJson() + "\n");
            out1.flush();
            out2.write(answer2.toJson() + "\n");
            out2.flush();
        }catch(Exception e){
            log.log("UserChat->run: error sending ids to clients: " + e);
            log.log("UserChat->run: interrapted");
            try {
                client1.close();
                client2.close();
            } catch (IOException e1) {
                throw new RuntimeException(e1);
            }
            return;
        }
        log.log("UserChat->run: ids sent");

        // запуск потоков для пересылки сообщений
        InputCallable in12 = new InputCallable(in1, out2);
        InputCallable in21 = new InputCallable(in2, out1);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Future<String> f12 = exec.submit(in12);
        Future<String> f21 = exec.submit(in21);
        log.log("UserChat->run: start messages sending for clients");
        while(true){
            if(f12.isDone() || f21.isDone()){
                log.log("UserChat->run: finished");
                exec.shutdownNow();
                try {
                    client1.close();
                    client2.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                break;
            }
        }

    }
}
