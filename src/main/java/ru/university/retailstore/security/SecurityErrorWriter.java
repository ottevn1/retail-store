package ru.university.retailstore.security;

import java.io.IOException;
import java.time.LocalDateTime;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import ru.university.retailstore.dto.ErrorDetails;

@Component @RequiredArgsConstructor
public class SecurityErrorWriter {
    private final ObjectMapper mapper;
    public void write(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(mapper.writeValueAsString(new ErrorDetails(LocalDateTime.now(), status, message)));
    }
}
