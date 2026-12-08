import com.fasterxml.jackson.annotation.JsonProperty;

public class ChatMessage {
    private long id;
    private String nickname;
    private String message;
    private String time;

    public ChatMessage(@JsonProperty("id") long id,
                       @JsonProperty("nickname") String nickname,
                       @JsonProperty("message") String message,
                       @JsonProperty("time") String time) {
        this.id = id;
        this.nickname = nickname;
        this.message = message;
        this.time = time;
    }

    public long getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }

    public String getMessage() {
        return message;
    }

    public String getTime() {
        return time;
    }

    @Override
    public String toString() {
        return "ChartMessage{" + "id=" + id + ", nickname=" + nickname + ", message=" + message + ", time=" + time + '}';
    }

    public String toJson() {
        return "{\"id\":\"" + id + "\",\"nickname\":\"" + nickname + "\",\"message\":\"" + message + "\",\"time\":\"" + time + "\"}";
    }
}
