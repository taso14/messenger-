package ge.app.servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ge.app.model.Message;
import ge.app.model.User;
import ge.app.service.MessageIsValid;
import ge.app.util.EntityManagerUtil;

import javax.persistence.EntityManager;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/message")
public class MessageServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        JsonNode jsonNode = mapper.readTree(request.getReader());

        if (jsonNode.has("message")) {
            handleSendMessage(jsonNode, response);
        } else if (jsonNode.has("password")) {
            handleGetMessages(jsonNode, response);
        } else {
            response.setStatus(400);
        }
    }

    private void handleSendMessage(JsonNode jsonNode, HttpServletResponse response) throws IOException {
        String username = jsonNode.get("username").asText();
        String messageText = jsonNode.get("message").asText();

        if (!MessageIsValid.getInstance().isValid(username, messageText)) {
            response.setStatus(422);
            return;
        }

        EntityManager entityManager = EntityManagerUtil.getEntityManager();
        try {
            User receiver = entityManager.find(User.class, username);
            if (receiver == null) {
                response.setStatus(404);
                return;
            }
            entityManager.getTransaction().begin();
            Message message = new Message(username, messageText);
            entityManager.persist(message);
            entityManager.getTransaction().commit();
            response.setStatus(200);
        } finally {
            entityManager.close();
        }
    }

    private void handleGetMessages(JsonNode jsonNode, HttpServletResponse response) throws IOException {
        String username = jsonNode.get("username").asText();
        String password = jsonNode.get("password").asText();

        EntityManager entityManager = EntityManagerUtil.getEntityManager();
        try {
            User user = entityManager.find(User.class, username);
            if (user != null && user.getPassword().equals(password)) {
                List<Message> messages = entityManager.createQuery(
                                "SELECT m FROM Message m WHERE m.receiverUsername = :u", Message.class)
                        .setParameter("u", username)
                        .getResultList();

                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                mapper.writeValue(response.getWriter(), messages);
            } else {
                response.setStatus(401);
            }
        } finally {
            entityManager.close();
        }
    }
}