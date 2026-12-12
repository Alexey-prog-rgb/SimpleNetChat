import tools.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

public class ChatServerImpl implements ChatServer {
    // Настройки сервера.
    public final static String SERVER_INIT = "server.properties";
    public final static String PORT_ID = "SERVER_PORT";
    private static final Properties props = new Properties();

    // Параметры сервера
    private int port;
    private ServerSocket serverSocket;
    private Thread serverThread;

    // Лог сервера
    // Отладочные сообщения
    private static final Logger dbgLog = new Logger("ServerLog.txt", false);
    public static Logger getDbgLog(){ return dbgLog; }

    // Логирование чатов
    private static final Logger msgLog = new Logger("ServerMessageLog.txt", false);
    public static Logger getMsgLog(){ return msgLog; }


    // ObjectMapper для парсинга сообщений от клиента.
    private static final ObjectMapper mapper = new ObjectMapper();
    public static ObjectMapper getMapper(){ return mapper; }

    // Параметры чата
    private final Map<Long, OutputStreamWriter> chatsOut = Collections.synchronizedMap(new HashMap<>());
    private final Map<Long, Future<String>> chatIn = Collections.synchronizedMap(new HashMap<>());

    // Счетчик id для клиентов.
    private static final AtomicLong userIdCounter = new AtomicLong(0);

    // Обработка ввода клиентов
    private final ExecutorService inputHandler = Executors.newCachedThreadPool();

    // Обработчик чатов
    private final Thread chatUpdaterThread = new Thread(()->{
        for(Map.Entry<Long, Future<String>> entry : chatIn.entrySet()){
            if(entry.getValue().isDone()){
                Long id = entry.getKey();
                try {
                    chatsOut.remove(id);
                    var out = chatsOut.remove(id);
                    out.close();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
    });

    public ChatServerImpl(){
        try{
            props.load(new FileInputStream(SERVER_INIT));
            port = Integer.parseInt(props.getProperty(PORT_ID));
        }catch (IOException e){
            dbgLog.log("Server->ChatServerImpl: error load properties: " + e + " (use default port 8080)");
            port = 8080;

        }finally {
            dbgLog.log("Server->ChatServerImpl: server port = " + port + "\n");
        }
    }

    // Добавление нового клиента в список. Перед добавлением проверяет, приветственное сообщение от клиента.
    private synchronized void addClient(Socket client) {
        if(client == null){
            return;
        }
        dbgLog.log("Server->addClient: call for " + client);

        // id
        Long id = userIdCounter.getAndIncrement();
        BufferedReader in = null;
        OutputStreamWriter out = null;
        try{
            in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            out = new OutputStreamWriter(client.getOutputStream());
        }catch (IOException e){
            dbgLog.log("Server->addClient: error creating input/output stream for client " + client + ": " + e);
            return;
        }
        dbgLog.log("Server->addClient: get input/output stream for client " + client);

        // потоки для рассылки сообщений клиентам
        chatsOut.put(id, out);

        // обработчик сообщений от клиентов
        Future<String> f = inputHandler.submit(new InputCallable(in, id, chatsOut));
        chatIn.put(id, f);
        dbgLog.log("Server->addClient: client added to chat " + client);
    }

    // Запуск сервера.
    public void start() {
        serverThread = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(port);
                dbgLog.log("Server->start: started on port " + port);

                // Запуск потока для обновления чата
                chatUpdaterThread.start();
                dbgLog.log("Server->start: chatUpdaterThread started!");

                while(!serverThread.isInterrupted()){
                    Socket clientSocket = serverSocket.accept();
                    dbgLog.log("Server->start: accepted client " + clientSocket);
                    addClient(clientSocket);
                }
                dbgLog.log("Server->start: end work!");
            }catch (IOException e){
                dbgLog.log("Server->start: error creating server socket " + e);
            }
        });
        serverThread.start();
    }

    // Остановка сервера.
    public void shutdown() {
        dbgLog.log("Server->shutdown: startint shutdown! ");

        // Остановка чатов.
        inputHandler.shutdown();

        // Остановка потока разбора списка клиентов.
        chatUpdaterThread.interrupt();

        // Остановка сервера.
        serverThread.interrupt();
        dbgLog.log("Server->shutdown: done! ");
    }




}
