package software.relic.storage;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Implementacion falsa para pruebas: sin red ni disco. */
public class InMemoryObjectStorage implements ObjectStorage {
	private final Map<String, byte[]> objects = new ConcurrentHashMap<>();

	public InMemoryObjectStorage put(String key, String content) {
		objects.put(key, content.getBytes(StandardCharsets.UTF_8));
		return this;
	}

	@Override
	public InputStream open(String key) throws IOException {
		byte[] data = objects.get(key);
		if (data == null) throw new ObjectNotFoundException(key);
		return new ByteArrayInputStream(data);
	}

	@Override
	public void close() {
	}
}
