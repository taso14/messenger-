package ge.app.servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ge.app.model.User;
import ge.app.service.MessageIsValid;
import ge.app.util.EntityManagerUtil;

import javax.persistence.EntityManager;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/user")
public class UserServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        JsonNode jsonNode = mapper.readTree(request.getReader());
        String username = jsonNode.get("username").asText();
        String password = jsonNode.get("password").asText();

        if (!MessageIsValid.getInstance().isValid(username, password)) {
            response.setStatus(422);
            return;
        }

        EntityManager entityManager = EntityManagerUtil.getEntityManager();
        try {
            User existingUser = entityManager.find(User.class, username);
            if (existingUser != null) {
                response.setStatus(409);
                return;
            }
            entityManager.getTransaction().begin();
            User newUser = new User(username, password);
            entityManager.persist(newUser);
            entityManager.getTransaction().commit();
            response.setStatus(201);

        } finally {
            entityManager.close();
        }
    }
}