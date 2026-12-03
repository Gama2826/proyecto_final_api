"""Endpoints del recurso ventas."""

from typing import Annotated

from fastapi import APIRouter, HTTPException, Query, status
from sqlmodel import Session, select

from app.database import SessionDep
from app.models import Moto, Venta, VentaCreate, VentaPublic
from app.utilidades import obtener_o_404

router = APIRouter(prefix="/ventas", tags=["Ventas"])

DESCRIPCION = "la venta"


def obtener_moto_disponible(session: Session, moto_id: int) -> Moto:
    """Devuelve la moto indicada; responde 404 si no existe o 409 si ya fue vendida."""
    moto = obtener_o_404(session, Moto, moto_id, "la moto")
    if not moto.disponible:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail=f"La moto con id {moto_id} no está disponible para la venta",
        )
    return moto


@router.get("", response_model=list[VentaPublic], summary="Listar ventas")
def listar_ventas(
    session: SessionDep,
    offset: Annotated[int, Query(ge=0)] = 0,
    limit: Annotated[int, Query(ge=1, le=100)] = 20,
):
    """Devuelve las ventas de forma paginada."""
    return session.exec(select(Venta).offset(offset).limit(limit)).all()


@router.get("/{venta_id}", response_model=VentaPublic, summary="Consultar una venta")
def consultar_venta(venta_id: int, session: SessionDep):
    """Devuelve una venta por su id."""
    return obtener_o_404(session, Venta, venta_id, DESCRIPCION)


@router.post(
    "",
    response_model=VentaPublic,
    status_code=status.HTTP_201_CREATED,
    summary="Crear una venta",
)
def crear_venta(datos: VentaCreate, session: SessionDep):
    """Registra la venta de una moto disponible y la saca del inventario."""
    moto = obtener_moto_disponible(session, datos.moto_id)
    venta = Venta.model_validate(datos)
    moto.disponible = False
    session.add(venta)
    session.add(moto)
    session.commit()
    session.refresh(venta)
    return venta


@router.put("/{venta_id}", response_model=VentaPublic, summary="Reemplazar una venta")
def actualizar_venta(venta_id: int, datos: VentaCreate, session: SessionDep):
    """Reemplaza los datos de una venta; si cambia la moto, ajusta el inventario."""
    venta = obtener_o_404(session, Venta, venta_id, DESCRIPCION)
    if datos.moto_id != venta.moto_id:
        moto_nueva = obtener_moto_disponible(session, datos.moto_id)
        moto_anterior = obtener_o_404(session, Moto, venta.moto_id, "la moto")
        moto_anterior.disponible = True
        moto_nueva.disponible = False
        session.add(moto_anterior)
        session.add(moto_nueva)
    venta.sqlmodel_update(datos.model_dump())
    session.add(venta)
    session.commit()
    session.refresh(venta)
    return venta


@router.delete(
    "/{venta_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Eliminar una venta",
)
def eliminar_venta(venta_id: int, session: SessionDep) -> None:
    """Elimina una venta y devuelve la moto al inventario disponible."""
    venta = obtener_o_404(session, Venta, venta_id, DESCRIPCION)
    moto = session.get(Moto, venta.moto_id)
    if moto is not None:
        moto.disponible = True
        session.add(moto)
    session.delete(venta)
    session.commit()
