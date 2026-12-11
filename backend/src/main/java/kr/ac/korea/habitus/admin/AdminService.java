package kr.ac.korea.habitus.admin;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Map;

@Service
public class AdminService {
    private static final String SESSION_COOKIE = "habitus_admin_session";
    private static final String CSRF_COOKIE = "habitus_admin_csrf";
    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;
    private final String configuredUsername;
    private final String configuredPassword;
    private final boolean secureCookie;
    private final int ttlHours;
    private final SecureRandom random = new SecureRandom();

    public AdminService(
            JdbcTemplate jdbc,
            PasswordEncoder passwordEncoder,
            ObjectMapper objectMapper,
            @Value("${app.admin.username:}") String configuredUsername,
            @Value("${app.admin.password:}") String configuredPassword,
            @Value("${app.session.cookie-secure:false}") boolean secureCookie,
            @Value("${app.session.ttl-hours:12}") int ttlHours) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
        this.objectMapper = objectMapper;
        this.configuredUsername = configuredUsername;
        this.configuredPassword = configuredPassword;
        this.secureCookie = secureCookie;
        this.ttlHours = ttlHours;
    }

    @PostConstruct
    void ensureAdminUser() {
        if (configuredUsername.isBlank() || configuredPassword.isBlank()) {
            throw new IllegalStateException("ADMIN_USERNAME and ADMIN_PASSWORD must be configured");
        }
        if (configuredPassword.length() < 12) {
            throw new IllegalStateException("ADMIN_PASSWORD must be at least 12 characters");
        }
        Integer count = jdbc.queryForObject("select count(*) from admin_user", Integer.class);
        if (count != null && count == 0) {
            jdbc.update("insert into admin_user(username, password_hash) values (?, ?)",
                    configuredUsername, passwordEncoder.encode(configuredPassword));
        }
    }

    public void login(String username, String password, HttpServletResponse response) {
        String hash;
        try {
            hash = jdbc.queryForObject("select password_hash from admin_user where username = ?",
                    String.class, username);
        } catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        if (!passwordEncoder.matches(password, hash)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        String rawSession = randomToken();
        String csrf = randomToken();
        OffsetDateTime expiresAt = OffsetDateTime.now().plusHours(ttlHours);
        jdbc.update("insert into admin_session(token_hash, username, csrf_token, expires_at) values (?, ?, ?, ?)",
                sha256(rawSession), username, csrf, expiresAt);
        addCookie(response, SESSION_COOKIE, rawSession, true);
        addCookie(response, CSRF_COOKIE, csrf, false);
    }

    public void logout(HttpServletRequest request, HttpServletResponse response) {
        String token = cookie(request, SESSION_COOKIE);
        if (token != null) {
            jdbc.update("delete from admin_session where token_hash = ?", sha256(token));
        }
        deleteCookie(response, SESSION_COOKIE, true);
        deleteCookie(response, CSRF_COOKIE, false);
    }

    public String requireSession(HttpServletRequest request, boolean requireCsrf) {
        String raw = cookie(request, SESSION_COOKIE);
        if (raw == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login required");
        try {
            Map<String, Object> session = jdbc.queryForMap(
                    "select username, csrf_token from admin_session where token_hash = ? and expires_at > now()",
                    sha256(raw));
            if (requireCsrf && !MessageDigest.isEqual(
                    String.valueOf(session.get("csrf_token")).getBytes(StandardCharsets.UTF_8),
                    String.valueOf(request.getHeader("X-CSRF-Token")).getBytes(StandardCharsets.UTF_8))) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid CSRF token");
            }
            return String.valueOf(session.get("username"));
        } catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login required");
        }
    }

    public JsonNode parseJson(String raw) {
        if (raw == null || raw.length() > 1_000_000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid content size");
        }
        try {
            return objectMapper.readTree(raw);
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Content must be valid JSON");
        }
    }

    public String json(JsonNode node) {
        try {
            return objectMapper.writeValueAsString(node);
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid content");
        }
    }

    private String randomToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Unable to hash session token", e);
        }
    }

    private String cookie(HttpServletRequest request, String name) {
        if (request.getCookies() == null) return null;
        for (Cookie cookie : request.getCookies()) {
            if (name.equals(cookie.getName())) return cookie.getValue();
        }
        return null;
    }

    private void addCookie(HttpServletResponse response, String name, String value, boolean httpOnly) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(httpOnly);
        cookie.setSecure(secureCookie);
        cookie.setPath("/");
        cookie.setMaxAge(ttlHours * 60 * 60);
        response.addCookie(cookie);
    }

    private void deleteCookie(HttpServletResponse response, String name, boolean httpOnly) {
        Cookie cookie = new Cookie(name, "");
        cookie.setHttpOnly(httpOnly);
        cookie.setSecure(secureCookie);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
}
