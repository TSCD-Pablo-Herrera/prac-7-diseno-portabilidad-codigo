package software.relic.storage;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;

/**
 * Contrato de almacenamiento de objetos. La logica de negocio solo depende de esta interfaz (DIP).
 * Cualquier implementacion debe ser intercambiable sin alterar el comportamiento observable (LSP).
 */
public interface ObjectStorage extends Closeable {

	/**
	 * Abre el objeto identificado por key.
	 *
	 * @throws ObjectNotFoundException si el objeto no existe
	 * @throws IOException             ante cualquier otro fallo del backend
	 */
	InputStream open(String key) throws IOException;

	@Override
	void close();
}
