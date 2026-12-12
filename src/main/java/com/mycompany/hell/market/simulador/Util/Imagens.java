package com.mycompany.hell.market.simulador.Util;

import com.mycompany.hell.market.simulador.App;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.geometry.Rectangle2D;
import javafx.scene.layout.Region;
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

    /**
     * Mostra a imagem preenchendo toda a area (como "background-size: cover"): sem esticar,
     * cortando so o excesso. Acompanha o redimensionamento da janela.
     */
    public static void cobrir(ImageView iv, Image img, Region area) {
        iv.setPreserveRatio(false);
        iv.setSmooth(true);
        iv.setImage(img);
        Runnable ajustar = () -> {
            Image im = iv.getImage();
            double w = area.getWidth(), h = area.getHeight();
            if (im == null || w <= 0 || h <= 0) return;
            iv.setFitWidth(w);
            iv.setFitHeight(h);
            double alvo = w / h, real = im.getWidth() / im.getHeight();
            if (real > alvo) {
                double vw = im.getHeight() * alvo;
                iv.setViewport(new Rectangle2D((im.getWidth() - vw) / 2, 0, vw, im.getHeight()));
            } else {
                double vh = im.getWidth() / alvo;
                iv.setViewport(new Rectangle2D(0, (im.getHeight() - vh) / 2, im.getWidth(), vh));
            }
        };
        iv.getProperties().put("cobrir", ajustar);
        area.widthProperty().addListener((o, a, b) -> ajustar.run());
        area.heightProperty().addListener((o, a, b) -> ajustar.run());
        ajustar.run();
    }

    /** Troca a imagem de um ImageView ja configurado com cobrir() (mantem o enquadramento). */
    public static void trocarCobrindo(ImageView iv, Image img) {
        iv.setImage(img);
        Object r = iv.getProperties().get("cobrir");
        if (r instanceof Runnable) ((Runnable) r).run();
    }

    /** "Mefistófeles" -> "mefistofeles" (nome do arquivo da arte do demônio). */
    public static String slug(String nome) {
        return Texto.slug(nome);
    }
}
