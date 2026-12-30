package software.relic.storage;

import java.io.IOException;

public class ObjectNotFoundException extends IOException {
	public ObjectNotFoundException(String key) {
		super("Object not found: " + key);
	}
}
