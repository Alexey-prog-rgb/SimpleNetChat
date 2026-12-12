public class RunServer {
    public static void main(String[] args) {
        ChatServer server = new ChatServerImpl();
        server.start();
    }
}
