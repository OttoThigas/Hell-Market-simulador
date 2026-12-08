package com.mycompany.hell.market.simulador.Util;

import com.mycompany.hell.market.simulador.App;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;

/** Carrega artes da pasta resources/.../images (devolve null se o arquivo não existir). Usa cache. */
public class Imagens {
    private static final Map<String, Image> CACHE = new HashMap<>();

    public static Image carregar(String caminho) {
        if (CACHE.containsKey(caminho)) return CACHE.get(caminho);
        URL url = App.class.getResource(caminho);
        Image img = url == null ? null : new Image(url.toExternalForm());
        CACHE.put(caminho, img);
        return img;
    }

    /** Corta a margem transparente da imagem, para o botão ficar do tamanho da arte. */
    public static Image recortar(Image img) {
        if (img == null) return null;
        PixelReader pr = img.getPixelReader();
        if (pr == null) return img;
        int w = (int) img.getWidth();
        int h = (int) img.getHeight();
        int minX = w, minY = h, maxX = -1, maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int alfa = pr.getArgb(x, y) >>> 24;
                if (alfa > 16) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (maxX < 0) return img;
        return new WritableImage(pr, minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    /** "Mefistófeles" -> "mefistofeles" (nome do arquivo da arte do demônio). */
    public static String slug(String nome) {
        return Texto.slug(nome);
    }
}
