"""Funciones auxiliares compartidas por todos los routers."""

from typing import TypeVar

from fastapi import HTTPException, status
from sqlmodel import Session, SQLModel

T = TypeVar("T", bound=SQLModel)


def obtener_o_404(
    session: Session, modelo: type[T], identificador: int, descripcion: str
) -> T:
    """Busca un registro por su id o responde 404 si no existe.

    Args:
        session: sesión de base de datos de la petición.
        modelo: clase de tabla que se consulta (Proveedor, Moto o Venta).
        identificador: id del registro buscado.
        descripcion: texto para el mensaje de error, por ejemplo "la moto".
    """
    registro = session.get(modelo, identificador)
    if registro is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe {descripcion} con id {identificador}",
        )
    return registro
