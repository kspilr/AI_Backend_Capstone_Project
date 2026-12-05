"""Export the FastAPI app's generated OpenAPI schema to docs/openapi.yaml."""
import pathlib

import yaml

from app.main import app

output_path = pathlib.Path(__file__).resolve().parent.parent / "docs" / "openapi.yaml"
output_path.parent.mkdir(parents=True, exist_ok=True)

with output_path.open("w", encoding="utf-8") as f:
    yaml.safe_dump(app.openapi(), f, sort_keys=False)

print(f"Wrote OpenAPI spec to {output_path}")
