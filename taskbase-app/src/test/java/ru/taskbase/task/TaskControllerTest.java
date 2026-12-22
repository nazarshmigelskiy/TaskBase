package ru.taskbase.task;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import ru.taskbase.storage.DataDirectory;
import ru.taskbase.theme.Theme;
import ru.taskbase.theme.repository.ThemeRepository;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:controllerTests")
@AutoConfigureMockMvc
class TaskControllerTest {
    @TempDir static Path directory;

    @DynamicPropertySource
    static void storage(DynamicPropertyRegistry registry) {
        registry.add("taskbase.data-dir", () -> directory.toString());
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired ThemeRepository themes;
    @Autowired DataDirectory data;
    private long themeId;

    @BeforeEach
    void createTheme() {
        themeId = themes.save(new Theme(null, null, UUID.randomUUID().toString())).getId();
    }

    private String newTask(String number) {
        return """
                {"description":"Реформа Петра","theme":%d,"taskNumber":"%s","source":"ФИПИ 2025","used":false}
                """.formatted(themeId, number);
    }

    private String editTask() {
        return """
                {"description":"Изменено","themeId":%d,"taskNumber":"14","answer":"Ответ"}
                """.formatted(themeId);
    }

    private JsonNode json(ResultActions result) throws Exception {
        return mapper.readTree(result.andReturn().getResponse().getContentAsByteArray());
    }

    private MockMultipartFile taskPart(String body) {
        return new MockMultipartFile("task", "task.json", "application/json",
                body.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private MockMultipartFile image(String format) throws IOException {
        var bytes = new ByteArrayOutputStream();
        assertTrue(ImageIO.write(new BufferedImage(3, 3, BufferedImage.TYPE_INT_RGB), format, bytes));
        return new MockMultipartFile("images", "map." + format, "image/" + format, bytes.toByteArray());
    }

    private List<Path> storedFiles() throws IOException {
        try (var paths = Files.walk(directory)) {
            return paths.filter(Files::isRegularFile).sorted().toList();
        }
    }

    @Test
    void combinesFiltersAndKeepsTotalAcrossPages() throws Exception {
        for (String number : new String[]{"9–12", "10", "15"}) {
            mvc.perform(post("/tasks").contentType(APPLICATION_JSON).content(newTask(number)))
                    .andExpect(status().isCreated());
        }
        var page = json(mvc.perform(get("/tasks").param("themeId", String.valueOf(themeId))
                        .param("q", "петра").param("source", "фипи").param("kimNumber", "10")
                        .param("size", "1").param("from", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.items.length()").value(1)));
        long id = page.at("/items/0/id").asLong();
        for (String flag : new String[]{"used", "favorite"}) {
            mvc.perform(patch("/tasks/{id}/{flag}", id, flag).contentType(APPLICATION_JSON)
                            .content("{\"" + flag + "\":true}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$." + flag).value(true));
        }
        mvc.perform(get("/tasks").param("themeId", String.valueOf(themeId))
                        .param("used", "true").param("favorite", "true"))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].id").value(id));
    }

    @Test
    void rejectsBlankDescriptionAndMissingTask() throws Exception {
        mvc.perform(post("/tasks").contentType(APPLICATION_JSON)
                        .content(newTask("2").replace("Реформа Петра", " ")))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/tasks/{id}", Long.MAX_VALUE)).andExpect(status().isNotFound());
        mvc.perform(get("/tasks").param("themeId", String.valueOf(themeId)))
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void damagedSecondImagePreservesOriginalTaskAndFiles() throws Exception {
        var png = image("png");
        long id = json(mvc.perform(multipart("/tasks").file(taskPart(newTask("9"))).file(png))
                .andExpect(status().isCreated())).get("id").asLong();
        String url = "/tasks/" + id;
        JsonNode original = json(mvc.perform(get(url + "/attachments")));
        String oldUrl = original.get(0).get("url").asText();
        var damaged = new MockMultipartFile("images", "broken.png", "image/png",
                Arrays.copyOf(png.getBytes(), 8));

        try (var before = Files.walk(data.attachments())) {
            var paths = before.sorted().toList();
            mvc.perform(multipart(PUT, url).file(taskPart(editTask())).file(image("jpeg")).file(damaged))
                    .andExpect(status().isBadRequest());
            try (var after = Files.walk(data.attachments())) {
                assertEquals(paths, after.sorted().toList());
            }
        }
        mvc.perform(get(url)).andExpect(jsonPath("$.description").value("Реформа Петра"))
                .andExpect(jsonPath("$.taskNumber").value("9"));
        assertEquals(original, json(mvc.perform(get(url + "/attachments"))));
        mvc.perform(get(oldUrl)).andExpect(content().bytes(png.getBytes()));
    }

    @Test
    void textEditKeepsImagesAndSuccessfulReplacementDeletesOldFilesAfterCommit() throws Exception {
        var existing = storedFiles();
        var png = image("png");
        long id = json(mvc.perform(multipart("/tasks").file(taskPart(newTask("9"))).file(png))
                .andExpect(status().isCreated())).get("id").asLong();
        String url = "/tasks/" + id;
        Path oldFile = storedFiles().stream().filter(path -> !existing.contains(path)).findFirst().orElseThrow();
        String oldUrl = json(mvc.perform(get(url + "/attachments"))).get(0).get("url").asText();
        mvc.perform(put(url).contentType(APPLICATION_JSON).content(editTask()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.answer").value("Ответ"));
        mvc.perform(get(oldUrl)).andExpect(content().bytes(png.getBytes()));

        var jpeg = image("jpeg");
        mvc.perform(multipart(PUT, url).file(taskPart(editTask())).file(jpeg).file(png))
                .andExpect(status().isOk());
        mvc.perform(get(oldUrl)).andExpect(status().isNotFound());
        assertFalse(Files.exists(oldFile));
        var images = json(mvc.perform(get(url + "/attachments")));
        assertEquals(2, images.size());
        mvc.perform(get(images.get(0).get("url").asText())).andExpect(content().bytes(jpeg.getBytes()));
        mvc.perform(get(images.get(1).get("url").asText())).andExpect(content().bytes(png.getBytes()));

        mvc.perform(delete(url)).andExpect(status().isNoContent());
        assertEquals(existing, storedFiles());
        mvc.perform(get(url)).andExpect(status().isNotFound());
        mvc.perform(get(images.get(0).get("url").asText())).andExpect(status().isNotFound());
    }
}
