import java.io.*;
import java.net.Socket;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;

// Класс для поддержания чата между двумя пользователями.
// При создании чата, пользователям отправляется id (назначается автоматически через поле userIdCounter).
// Класс пересылает сообщения между пользователями.
public class UserChat implements Runnable{
    private Socket client1, client2;

    public UserChat(Socket client1, Socket client2) {
        this.client1 = client1;
        this.client2 = client2;
    }

    @Override
    public void run() {
        // Получение потоков для отправки и получения сообщений
        BufferedReader in1 = null, in2 = null;
        OutputStreamWriter out1 = null, out2 = null;
        Logger log = ChatServerImpl.getLog();
        log.log("UserChat started: " + client1 + " " + client2);
        log.log("UserChat test sockets (isClosed): " + client1.isClosed() + " " + client2.isClosed());
        try{
            in1 = new BufferedReader(new InputStreamReader(client1.getInputStream()));
            out1 = new OutputStreamWriter(client1.getOutputStream());
            in2 = new BufferedReader(new InputStreamReader(client2.getInputStream()));
            out2 = new OutputStreamWriter(client2.getOutputStream());
        }catch(Exception e){
            log.log("Error in UserChat, in/out streams for clients: " + e);
        }

        // запуск потоков для пересылки сообщений
        InputTread in12 = new InputTread(in1, out2);
        InputTread in21 = new InputTread(in2, out1);
            in12.start();
            in21.start();
            try{
                in12.join();
                in21.join();
            }catch(Exception e){
                log.log("Error in UserChat, joining threads: " + e);
            }

    }
}
