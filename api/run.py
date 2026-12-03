"""Arranca la API con Uvicorn.

Sirve para el botón Run de PyCharm o Visual Studio Code. Equivale a ejecutar
`fastapi dev app/main.py` desde la carpeta api.
"""

import uvicorn

if __name__ == "__main__":
    uvicorn.run("app.main:app", host="127.0.0.1", port=8000, reload=True)
