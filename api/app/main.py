"""Punto de entrada de la API del concesionario de motos."""

from collections.abc import AsyncGenerator
from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.database import crear_tablas
from app.routers import motos, proveedores, ventas

ETIQUETAS = [
    {"name": "Proveedores", "description": "Personas o empresas que ingresan motos."},
    {"name": "Motos", "description": "Inventario de motocicletas del concesionario."},
    {"name": "Ventas", "description": "Ventas de motos y su estado de traspaso."},
]


@asynccontextmanager
async def lifespan(_: FastAPI) -> AsyncGenerator[None, None]:
    """Prepara la base de datos antes de recibir peticiones."""
    crear_tablas()
    yield


app = FastAPI(
    title="API Concesionario de Motos",
    description="API REST para gestionar proveedores, motos y ventas de un concesionario.",
    version="1.0.0",
    openapi_tags=ETIQUETAS,
    lifespan=lifespan,
)

app.include_router(proveedores.router)
app.include_router(motos.router)
app.include_router(ventas.router)
