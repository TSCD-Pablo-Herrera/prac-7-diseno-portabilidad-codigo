package software.relic;

import io.javalin.Javalin;
import io.javalin.http.Context;

import java.io.Closeable;

public class WebService implements Closeable {
	private final Javalin service;
	private final Datalake datalake;

	public WebService(Datalake datalake, int port) {
		this.datalake = datalake;
		this.service = Javalin.create().start(port);
	}

	public void init() {
		service.get("/sales/{id}", this::retrieveSale);
	}

	private void retrieveSale(Context ctx) {
		String id = ctx.pathParam("id");

		try {
			String json = datalake.get(id);
			if (json != null) {
				ctx.result(json);
			} else {
				ctx.status(404).result("Sale not found: " + id);
			}
		} catch (Exception e) {
			ctx.status(500).result("Error retrieving sale: " + e.getMessage());
		}
	}


	@Override
	public void close() {
		service.stop();
		datalake.close();
	}
}
