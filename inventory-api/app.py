import json
import logging
import os
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

log = logging.getLogger("inventory")

# Units per bin for each warehouse
BIN_UNITS = {"north": 40, "south": 25}


def load_config(path=None):
    path = path or os.path.join(os.path.dirname(os.path.abspath(__file__)), "config.json")
    with open(path) as handle:
        return json.load(handle)


def build_index(config):
    warehouse = config.get("warehouse")
    if not warehouse:
        warehouse = "default"
        log.info("warehouse not set, using '%s'", warehouse)
    units = BIN_UNITS.get(warehouse, 0)
    log.info("indexing catalog")
    index = {}
    for number in range(1, config.get("catalog_size", 100) + 1):
        sku = "SKU-%05d" % number
        index[sku] = number % units + 1 if units else 0
        log.info("indexed %s aisle=%d shelf=%d", sku, number % 24 + 1, number % 6 + 1)
    log.info("catalog ready: %d items", len(index))
    return index


def available(on_hand, reserved):
    return max(on_hand - reserved, 0)


def health(index):
    if any(index.values()):
        return 200, {"status": "ok"}
    log.error("health check: no stock available, returning 503")
    return 503, {"status": "unavailable"}


def stock(index, config, sku):
    if sku not in index:
        return 404, {"message": "unknown sku"}
    return 200, {"sku": sku, "available": available(index[sku], config.get("reserved_per_item", 0))}


def make_handler(index, config):
    class Handler(BaseHTTPRequestHandler):
        def do_GET(self):
            if self.path == "/health":
                status, body = health(index)
            elif self.path.startswith("/stock/"):
                status, body = stock(index, config, self.path[len("/stock/"):])
            else:
                status, body = 404, {"message": "not found"}
            data = json.dumps(body).encode()
            self.send_response(status)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(data)))
            self.end_headers()
            self.wfile.write(data)

        def log_message(self, fmt, *args):
            log.info("request " + fmt, *args)

    return Handler


def main():
    logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")
    config = load_config()
    port = int(os.environ.get("PORT", "8081"))
    log.info("starting inventory-api")
    index = build_index(config)
    server = ThreadingHTTPServer(("", port), make_handler(index, config))
    log.info("listening on %d", port)
    server.serve_forever()


if __name__ == "__main__":
    main()
