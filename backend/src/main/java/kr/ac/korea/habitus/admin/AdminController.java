package kr.ac.korea.habitus.admin;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AdminController {
    private final JdbcTemplate jdbc;
    private final AdminService admin;

    public AdminController(JdbcTemplate jdbc, AdminService admin) {
        this.jdbc = jdbc;
        this.admin = admin;
    }

    @PostMapping("/auth/login")
    public Map<String, Boolean> login(@RequestBody LoginRequest request, HttpServletResponse response) {
        admin.login(request.username(), request.password(), response);
        return Map.of("authenticated", true);
    }

    @PostMapping("/auth/logout")
    public Map<String, Boolean> logout(HttpServletRequest request, HttpServletResponse response) {
        admin.logout(request, response);
        return Map.of("authenticated", false);
    }

    @GetMapping("/auth/me")
    public Map<String, Boolean> me(HttpServletRequest request) {
        admin.requireSession(request, false);
        return Map.of("authenticated", true);
    }

    @GetMapping(value = "/content", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> publicContent() {
        Map<String, Object> result = jdbc.query(
                "select content_key, content_value::text from content order by content_key",
                (rs, rowNum) -> Map.entry(rs.getString("content_key"), admin.parseJson(rs.getString("content_value"))))
                .stream().collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        result.put("archiveVideos", archiveVideos());
        return result;
    }

    @GetMapping("/admin/content")
    public Map<String, Object> adminContent(HttpServletRequest request) {
        admin.requireSession(request, false);
        return publicContent();
    }

    @PutMapping("/admin/content/{key}")
    public Map<String, Object> updateContent(
            @PathVariable String key,
            @RequestBody JsonNode value,
            HttpServletRequest request) {
        admin.requireSession(request, true);
        if (!key.matches("[a-zA-Z][a-zA-Z0-9_-]{0,40}")) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Invalid content key");
        }
        jdbc.update("""
                insert into content(content_key, content_value, updated_at) values (?, ?::jsonb, now())
                on conflict (content_key) do update set content_value = excluded.content_value, updated_at = now()
                """, key, admin.json(value));
        return Map.of("saved", true);
    }

    @PostMapping("/admin/archive-videos")
    public Map<String, Object> addArchiveVideo(@RequestBody ArchiveVideoRequest request, HttpServletRequest http) {
        admin.requireSession(http, true);
        validateVideo(request);
        jdbc.update("""
                insert into archive_video(id, name, artist, youtube_url, drum_youtube_url, sort_order, updated_at)
                values (?, ?, ?, ?, ?, ?, now())
                on conflict (id) do update set name=excluded.name, artist=excluded.artist,
                  youtube_url=excluded.youtube_url, drum_youtube_url=excluded.drum_youtube_url,
                  sort_order=excluded.sort_order, updated_at=now()
                """, request.id(), request.name(), request.artist(), request.youtubeUrl(),
                request.drumYoutubeUrl(), request.sortOrder());
        return Map.of("saved", true);
    }

    @DeleteMapping("/admin/archive-videos/{id}")
    public Map<String, Object> deleteArchiveVideo(@PathVariable String id, HttpServletRequest request) {
        admin.requireSession(request, true);
        jdbc.update("delete from archive_video where id = ?", id);
        return Map.of("deleted", true);
    }

    private List<Map<String, Object>> archiveVideos() {
        return jdbc.query("""
                select id, name, artist, youtube_url, drum_youtube_url, sort_order
                from archive_video order by sort_order, id
                """, (rs, rowNum) -> Map.of(
                "id", rs.getString("id"),
                "name", rs.getString("name"),
                "artist", rs.getString("artist"),
                "youtubeUrl", rs.getString("youtube_url") == null ? "" : rs.getString("youtube_url"),
                "drumYoutubeUrl", rs.getString("drum_youtube_url") == null ? "" : rs.getString("drum_youtube_url"),
                "sortOrder", rs.getInt("sort_order")));
    }

    private void validateVideo(ArchiveVideoRequest request) {
        if (request.id() == null || !request.id().matches("[a-zA-Z0-9_-]{1,60}")
                || request.name() == null || request.name().isBlank() || request.name().length() > 200
                || request.artist() == null || request.artist().isBlank() || request.artist().length() > 200) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Invalid archive video");
        }
        validateYoutube(request.youtubeUrl());
        validateYoutube(request.drumYoutubeUrl());
    }

    private void validateYoutube(String value) {
        if (value == null || value.isBlank()) return;
        URI uri;
        try {
            uri = URI.create(value);
        } catch (IllegalArgumentException e) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Invalid YouTube URL");
        }
        if (!"https".equalsIgnoreCase(uri.getScheme())
                || (!"www.youtube.com".equalsIgnoreCase(uri.getHost())
                && !"youtube.com".equalsIgnoreCase(uri.getHost())
                && !"youtu.be".equalsIgnoreCase(uri.getHost()))) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Only YouTube URLs are allowed");
        }
    }

    public record LoginRequest(String username, String password) {}
    public record ArchiveVideoRequest(String id, String name, String artist, String youtubeUrl,
                                      String drumYoutubeUrl, int sortOrder) {}
}
