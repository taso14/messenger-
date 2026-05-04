package ge.app.model;

import javax.persistence.*;

@Entity
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String receiverUsername;
    private String content;

    public Message(){}

    public Message(String receiverUsername, String content) {
        this.receiverUsername = receiverUsername;
        this.content = content;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setReceiverUsername(String receiverUsername) {
        this.receiverUsername = receiverUsername;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getId() {
        return id;
    }

    public String getReceiverUsername() {
        return receiverUsername;
    }

    public String getContent() {
        return content;
    }
}