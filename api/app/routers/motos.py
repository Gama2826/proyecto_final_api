"""Endpoints del recurso motos."""

from typing import Annotated

from fastapi import APIRouter, HTTPException, Query, status
from sqlmodel import select

from app.database import SessionDep
from app.models import Moto, MotoCreate, MotoPublic, Proveedor
from app.utilidades import obtener_o_404

router = APIRouter(prefix="/motos", tags=["Motos"])

DESCRIPCION = "la moto"


@router.get(
    "",
    response_model=list[MotoPublic],
    summary="Listar motos y filtrar por disponibilidad",
)
def listar_motos(
    session: SessionDep,
    disponible: bool | None = None,
    offset: Annotated[int, Query(ge=0)] = 0,
    limit: Annotated[int, Query(ge=1, le=100)] = 20,
):
    """Devuelve las motos; permite filtrar con ?disponible=true o ?disponible=false."""
    consulta = select(Moto)
    if disponible is not None:
        consulta = consulta.where(Moto.disponible == disponible)
    return session.exec(consulta.offset(offset).limit(limit)).all()


@router.get("/{moto_id}", response_model=MotoPublic, summary="Consultar una moto")
def consultar_moto(moto_id: int, session: SessionDep):
    """Devuelve una moto por su id."""
    return obtener_o_404(session, Moto, moto_id, DESCRIPCION)


@router.post(
    "",
    response_model=MotoPublic,
    status_code=status.HTTP_201_CREATED,
    summary="Crear una moto",
)
def crear_moto(datos: MotoCreate, session: SessionDep):
    """Registra una moto asociada a un proveedor existente."""
    obtener_o_404(session, Proveedor, datos.proveedor_id, "el proveedor")
    moto = Moto.model_validate(datos)
    session.add(moto)
    session.commit()
    session.refresh(moto)
    return moto


@router.put("/{moto_id}", response_model=MotoPublic, summary="Reemplazar una moto")
def actualizar_moto(moto_id: int, datos: MotoCreate, session: SessionDep):
    """Reemplaza todos los datos de una moto existente."""
    moto = obtener_o_404(session, Moto, moto_id, DESCRIPCION)
    obtener_o_404(session, Proveedor, datos.proveedor_id, "el proveedor")
    if datos.disponible and moto.ventas:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="La moto ya fue vendida y no puede marcarse como disponible",
        )
    moto.sqlmodel_update(datos.model_dump())
    session.add(moto)
    session.commit()
    session.refresh(moto)
    return moto


@router.delete(
    "/{moto_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Eliminar una moto",
)
def eliminar_moto(moto_id: int, session: SessionDep) -> None:
    """Elimina una moto, siempre que no tenga ventas asociadas."""
    moto = obtener_o_404(session, Moto, moto_id, DESCRIPCION)
    if moto.ventas:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="No se puede eliminar una moto que tiene ventas registradas",
        )
    session.delete(moto)
    session.commit()
