# Harita verileri

`world_map.json`, GeoJSON başlığında `ne_10m_admin_0_countries` olarak tanımlanan [Natural Earth Admin 0 ülke sınırlarıdır](https://www.naturalearthdata.com/downloads/10m-cultural-vectors/). Uygulama bu büyük dosyayı paketlemez. Natural Earth verileri [kamu malıdır](https://www.naturalearthdata.com/about/terms-of-use/).

- `world_map_display.json`: Dünya haritası ekranında yalnızca sözlükte bulunan 195 ülke. Enlemler, harita bileşeninin Mercator çizimi üzerinde düz aralıklı siyasi harita görünümü elde etmek için görsel olarak dönüştürülmüştür; konum hesabında kullanılmaz.
- `world_map_simplified.json`: Fetih modlarında ve konum kartlarında kullanılan, başkenti katalogda bulunan 195 ülke.

Fetih dosyası gerçek koordinatları korur. Dünya haritası dosyası yalnızca çizim için dönüştürülür. Yeniden üretmek için `dunya_ulkeleri_flutter` dizininde:

```sh
python tools/simplify_world_map_geojson.py --input assets/maps/world_map.json --output assets/maps/world_map_display.json --catalog assets/countries/country_catalog.json --equirectangular-display --tolerance 0.04
python tools/simplify_world_map_geojson.py --input assets/maps/world_map.json --output assets/maps/world_map_simplified.json --catalog assets/countries/country_catalog.json --tolerance 0.04
```

Siyasi sınırlar veri kaynağının temsilidir; tartışmalı bölgeler ve güncel değişiklikler için ayrıca kaynak kontrolü gerekir.
