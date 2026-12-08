# Dorse Üretim Takip Sistemi

Bir dorse siparişini açılıştan teslime kadar izleyen Java 17 uygulaması. Patron sipariş açar, teslim eder ve rapor alır. Atölye çalışanları istasyonlarındaki işleri yürütür. Müşteri, örnek takip koduyla siparişin durumunu sorgular. Veriler bellekte tutulur, SMS ve e-posta çıktıları simüle edilir. Kişi ve iletişim bilgileri kurgusaldır.

## Çalıştırma

JDK 17 gerekir. Maven Wrapper ilk çalıştırmada Maven’i ve bağımlılıkları indirir. Windows’ta aynı komut için `mvnw.cmd` kullanılabilir.

```sh
./mvnw -B verify
java -cp target/classes dorse.Uygulama
java -cp target/classes dorse.Uygulama --konsol
java -cp target/classes dorse.Uygulama --demo
```

Swing girişinde demo patronu için `P-1` ve `1111` kullanılır. Usta girişleri `U-1`–`U-5` ve `1234`, kalite kontrol girişi `K-1` ve `5678`. CSV raporları çalıştırma dizinindeki `ciktilar/` klasörüne yazılır. Demo akışı aynı siparişi pres-lazerden teslimata götürür ve süre ile gecikme raporu üretir.

## Tasarım desenleri

- **State.** `Dorse` olayları geçerli `DorseDurumu` nesnesine devreder. Durum sınıfları geçişleri ve bu geçişlerin açtığı ya da kapattığı kayıtları belirler. `UretimServisi` çalışan yetkisini denetler. [Durum makinesi PNG](docs/uml/odev4/08_state_machine.png) · [Draw.io](docs/uml/drawio/dorse_state_machine.drawio) · [Draw.io PNG](docs/uml/drawio/dorse_state_machine.png)
- **Builder.** `DorseBuilder` özellikleri ve sipariş kurallarını bir arada tutar. `SiparisSablonu`, standart Damperli, Lowbed ve Tenteli şablonlarını dolduran Director’dır. [Builder şeması](docs/uml/odev4/10_desen_builder.png)
- **Bridge.** Süre ve gecikme raporları, biçimlendirmeyi `RaporCiktisi` arayüzü üzerinden ekran ya da CSV çıktısına devreder. [Bridge şeması](docs/uml/odev4/11_desen_bridge.png) · [Ödev 3 öncesi](docs/uml/bridge/bridge_once.png) · [Ödev 3 sonrası](docs/uml/bridge/bridge_sonra.png)

Güncel proje şemaları ve PlantUML kaynakları, Ödev 2 döneminden kalan Draw.io taslakları, Swing görüntüleri ve desen öncesi örnekler aşağıdaki klasörlerde bulunur. [Ödev 4 UML](docs/uml/odev4) · [Ödev 2 taslakları](docs/uml/drawio/odev2) · [Swing ekranları](docs/ekranlar) · [Desen öncesi](desen-oncesi)

## Testler

`verify`, 99 durum–olay çifti dahil 162 JUnit vakası çalıştırır. Kapsamda yetki, açılmamış işin reddi, iş/hata kayıtları, bildirimler ve sipariş kuralları var. Teslim edilmiş Java davranışındaki üç sınırlama da kayıt altına alındı. Tamir ve kontrolü aynı yetkide bir başkası tamamlayabilir, hata açıklaması boş olabilir ve `NaN` kasa boyu kabul edilir.

```sh
java -cp target/classes:target/test-classes DurumGecisDogrulama
mkdir -p target/uzanti
javac -encoding UTF-8 -cp target/classes -d target/uzanti uzanti-testi/*.java
java -cp target/classes:target/uzanti UzantiTesti
```
