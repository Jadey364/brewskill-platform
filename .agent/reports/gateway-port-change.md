# Gateway port change

The local gateway was changed from port 8090 to 8080 at the owner's request.
Updated .env, .env.example, Compose default and current documentation links.
Compose configuration validation passed; only gateway was recreated.
HTTP 200 verified for /, /ui and /ui/dashboard at http://localhost:8080.
GET /api/health returned success=true and status=UP.
Earlier browser JSON retains the original verification origin as historical evidence.
