"""Configuración de la conexión con la base de datos SQLite."""

from collections.abc import Generator
from pathlib import Path
from typing import Annotated

from fastapi import Depends
from sqlmodel import Session, SQLModel, create_engine

# El archivo .db queda dentro de la carpeta api/, sin importar desde dónde se ejecute la API.
RUTA_BD = Path(__file__).resolve().parent.parent / "concesionario.db"
DATABASE_URL = f"sqlite:///{RUTA_BD.as_posix()}"

engine = create_engine(DATABASE_URL, connect_args={"check_same_thread": False})


def crear_tablas() -> None:
    """Crea las tablas definidas en los modelos si aún no existen."""
    SQLModel.metadata.create_all(engine)


def get_session() -> Generator[Session, None, None]:
    """Entrega una sesión por petición y la cierra al terminar."""
    with Session(engine) as session:
        yield session


SessionDep = Annotated[Session, Depends(get_session)]
