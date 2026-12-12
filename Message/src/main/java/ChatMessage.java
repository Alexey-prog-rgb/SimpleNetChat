import com.fasterxml.jackson.annotation.JsonProperty;

public class ChatMessage {
    private String nickname;
    private String message;
    private String time;

    public ChatMessage(@JsonProperty("nickname") String nickname,
                       @JsonProperty("message") String message,
                       @JsonProperty("time") String time) {

        this.nickname = nickname;
        this.message = message;
        this.time = time;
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
        return "ChartMessage{nickname=" + nickname + ", message=" + message + ", time=" + time + '}';
    }

    public String toJson() {
        return "{\"nickname\":\"" + nickname + "\",\"message\":\"" + message + "\",\"time\":\"" + time + "\"}";
    }
}
