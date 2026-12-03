package mx.desarrollo.autenticacion.delegate;

import java.io.*;
import java.nio.file.*;

public class ImagenStorage {
    public static Path carpeta(){
        String ruta = System.getenv("AUTOS_IMG_DIR");
        Path carpeta = (ruta != null && !ruta.isBlank()) ? Paths.get(ruta)
                : Paths.get(System.getProperty("user.home"), "autos-lee-imagenes");
        try{
            Files.createDirectories(carpeta);
        }catch(IOException e){
            throw new IllegalStateException("No se pudo crear la carpeta");
        }
        return carpeta;
    }
}
