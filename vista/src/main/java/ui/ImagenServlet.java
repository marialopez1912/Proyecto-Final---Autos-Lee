package ui;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import mx.desarrollo.autenticacion.delegate.ImagenStorage;

import java.io.IOException;
import java.nio.file.*;

@WebServlet("/imagenes/*")
public class ImagenServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String ruta = req.getPathInfo();
        if (ruta == null || ruta.length() < 2) {
            resp.sendError(404);
            return;
        }
        String nombre = ruta.substring(1);
        if (!nombre.matches("[A-Za-z0-9_\\-]+\\.(jpg|jpeg|png|webp|gif)")) {
            resp.sendError(404);
            return;
        }
        Path archivo = ImagenStorage.carpeta().resolve(nombre);
        if (!Files.exists(archivo)) {
            resp.sendError(404);
            return;
        }
        resp.setContentType(getServletContext().getMimeType(nombre));
        resp.setHeader("Cache-Control", "public, max-age=86400");
        Files.copy(archivo, resp.getOutputStream());
    }
}
