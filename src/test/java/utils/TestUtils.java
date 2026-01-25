package utils;

import org.springframework.util.ResourceUtils;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class TestUtils {

    private TestUtils() {}

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String loadJson(String path) throws IOException {
        return new String(Files.readAllBytes(
                Paths.get(ResourceUtils.getFile("classpath:" + path).toURI())
        ));
    }

    public static <T> T getMock(String filepath, Class<T> targettedClass) throws IOException {
        String mockStr = loadJson(filepath);
        return objectMapper.readValue(mockStr, targettedClass);
    }

    public static <T> T mappeBody(String body, Class<T> targettedClass) {
        return objectMapper.readValue(body, targettedClass);
    }
}

