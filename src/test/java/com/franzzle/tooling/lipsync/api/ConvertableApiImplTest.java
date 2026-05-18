package com.franzzle.tooling.lipsync.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class ConvertableApiImplTest {

    private static final Path WAV_STORAGE_DIR = Path.of("/private/tmp/lipsync-conversion-api-test-wavStorageDir");
    private static final Path LIPSYNC_STORAGE_DIR = Path.of("/private/tmp/lipsync-conversion-api-test-jsonStorageDir");
    private static final File WAV_FILE = new File("src/test/resources/F83DF837-66B4-43CC-AD0A-677AE0AAB809.wav");

    @BeforeAll
    static void setUp() throws IOException {
        deleteStorageDir(WAV_STORAGE_DIR);
        deleteStorageDir(LIPSYNC_STORAGE_DIR);
        Files.createDirectories(WAV_STORAGE_DIR);
        Files.createDirectories(LIPSYNC_STORAGE_DIR);
    }

    @AfterAll
    static void cleanUp() throws IOException {
        deleteStorageDir(WAV_STORAGE_DIR);
        deleteStorageDir(LIPSYNC_STORAGE_DIR);
    }

    @Test
    void uploadPreservesMultipartUuid() {
        final String uuid = "3d490a70-94ce-4d15-9494-5248280eebb3";

        given()
                .multiPart("file", WAV_FILE, "audio/wav")
                .multiPart("uuid", uuid)
                .when().post("/conversion")
                .then()
                .statusCode(200)
                .body("uuid", equalTo(uuid));

        assertTrue(Files.exists(WAV_STORAGE_DIR.resolve(uuid + ".wav")));
    }

    @Test
    void uploadPreservesPathUuid() {
        final String uuid = "F83DF837-66B4-43CC-AD0A-677AE0AAB809";

        given()
                .multiPart("file", WAV_FILE, "audio/wav")
                .when().post("/conversion/{uuid}", uuid)
                .then()
                .statusCode(200)
                .body("uuid", equalTo(uuid));

        assertTrue(Files.exists(WAV_STORAGE_DIR.resolve(uuid + ".wav")));
    }

    @Test
    void uploadRejectsInvalidMultipartUuid() {
        given()
                .multiPart("file", WAV_FILE, "audio/wav")
                .multiPart("uuid", "not-valid-uuid")
                .when().post("/conversion")
                .then()
                .statusCode(400);
    }

    @Test
    void uploadRemovesStaleLipsyncJsonForUuid() throws IOException {
        final String uuid = "3d490a70-94ce-4d15-9494-5248280eebb3";
        final Path staleJson = LIPSYNC_STORAGE_DIR.resolve(uuid + ".json");
        Files.writeString(staleJson, "{\"stale\":true}");

        given()
                .multiPart("file", WAV_FILE, "audio/wav")
                .when().post("/conversion/{uuid}", uuid)
                .then()
                .statusCode(200)
                .body("uuid", equalTo(uuid));

        assertFalse(Files.exists(staleJson));
        given()
                .when().get("/converted/lipsync/{uuid}.json", uuid)
                .then()
                .statusCode(404);
    }

    private static void deleteStorageDir(Path storageDir) throws IOException {
        if (Files.notExists(storageDir)) {
            return;
        }

        try (var files = Files.walk(storageDir)) {
            files.sorted((left, right) -> right.compareTo(left))
                    .forEach(path -> path.toFile().delete());
        }
    }
}
