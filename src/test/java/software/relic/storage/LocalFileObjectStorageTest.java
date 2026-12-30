package software.relic.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LocalFileObjectStorageTest {
	@TempDir
	Path dir;

	@Test
	void readsAFileFromTheRoot() throws IOException {
		Files.writeString(dir.resolve("a.tsv"), "hello");
		try (var in = new LocalFileObjectStorage(dir).open("a.tsv")) {
			assertEquals("hello", new String(in.readAllBytes()));
		}
	}

	@Test
	void missingFileIsObjectNotFound() {
		assertThrows(ObjectNotFoundException.class, () -> new LocalFileObjectStorage(dir).open("nope.tsv"));
	}

	@Test
	void rejectsPathTraversal() {
		assertThrows(IOException.class, () -> new LocalFileObjectStorage(dir).open("../secret"));
	}
}
