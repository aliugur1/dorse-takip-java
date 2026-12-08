package dorse.servis;

import dorse.model.Patron;
import dorse.rapor.Rapor;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Patron'un rapor alması (G7). Hangi rapor ve hangi çıktı olduğunu bilmez; yalnızca Rapor'u kullanır. */
public class RaporServisi {

    public String raporAl(Patron patron, Rapor rapor) {
        return rapor.olustur();
    }

    /** Raporu dosyaya yazar; Excel'in Türkçe karakterleri tanıması için UTF-8 BOM eklenir. */
    public Path dosyayaKaydet(Patron patron, Rapor rapor, Path klasor) {
        try {
            Files.createDirectories(klasor);
            Path dosya = klasor.resolve(rapor.dosyaAdi());
            Files.writeString(dosya, "﻿" + rapor.olustur(), StandardCharsets.UTF_8);
            return dosya;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
