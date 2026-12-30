package software.relic.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

/** Almacenamiento en un directorio local: desarrollo sin conexion a la nube. */
public class LocalFileObjectStorage implements ObjectStorage {
	private final Path root;

	public LocalFileObjectStorage(Path root) {
		this.root = root.toAbsolutePath().normalize();
	}

	@Override
	public InputStream open(String key) throws IOException {
		Path file = root.resolve(key).normalize();
		if (!file.startsWith(root)) throw new IOException("Key outside storage root: " + key);
		try {
			return Files.newInputStream(file);
		} catch (NoSuchFileException e) {
			throw new ObjectNotFoundException(key);
		}
	}

	@Override
	public void close() {
	}
}
