# Shop services

- `orders-api/` - order totals (Java 17, Maven). Port 8080, `mvn -B clean package`.
- `inventory-api/` - stock levels (Python 3). Port 8081, `python3 app.py`.
- `charts/shop/` - Helm chart for inventory-api. `files/` holds a copy of `app.py` and `config.json`.

Tests for inventory-api: `python3 -m unittest discover -s tests -v`
