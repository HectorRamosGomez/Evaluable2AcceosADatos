import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ProjectTest {

    @Test
    void testIdUser_ReturnsCorrectId() {
        String simulatedInput = "123\n";
        InputStream originalIn = System.in;
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        try {
            int result = Project.User.idUser();
            assertEquals(123, result, "El método debería devolver el id introducido");
        } finally {
            System.setIn(originalIn);
        }
    }

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    @BeforeEach
    void setUpStreams() {
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restoreStreams() {
        System.setOut(originalOut);
        System.setIn(System.in); // por si se modificó
    }

    @Test
    void testLogIn_UserExists(@TempDir Path tempDir) throws IOException {
        Path userDir = tempDir.resolve("123");
        Files.createDirectory(userDir);

        String basePath = tempDir.toString() + File.separator;

        Project.User.logIn(123);

        String output = outContent.toString();

        assertTrue(output.contains("Bienvenido de nuevo, usuario 123"));
    }

    @Test
    void testLogIn_CreateNewUser(@TempDir Path tempDir) {

        String simulatedInput = "s\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        Project.User.logIn(999);

        String output = outContent.toString();

        assertTrue(output.contains("El usuario con id 999 no existe."));
        assertTrue(output.contains("Usuario creado con éxito"));
    }

    @Test
    void testLogIn_CancelNewUser(@TempDir Path tempDir) {
        String simulatedInput = "n\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));

        Project.User.logIn(555);

        String output = outContent.toString();

        assertTrue(output.contains("El usuario con id 555 no existe."));
        assertTrue(output.contains("Operación cancelada."));
    }
}