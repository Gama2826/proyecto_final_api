"""Endpoints del recurso proveedores."""

from typing import Annotated

from fastapi import APIRouter, HTTPException, Query, status
from sqlmodel import Session, select

from app.database import SessionDep
from app.models import Moto, MotoPublic, Proveedor, ProveedorCreate, ProveedorPublic
from app.utilidades import obtener_o_404

router = APIRouter(prefix="/proveedores", tags=["Proveedores"])

DESCRIPCION = "el proveedor"


def validar_documento_unico(
    session: Session, documento: str, excluir_id: int | None = None
) -> None:
    """Responde 409 si otro proveedor ya usa el mismo documento."""
    existente = session.exec(
        select(Proveedor).where(Proveedor.documento == documento)
    ).first()
    if existente is not None and existente.id != excluir_id:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail=f"Ya existe un proveedor con el documento {documento}",
        )


@router.get("", response_model=list[ProveedorPublic], summary="Listar proveedores")
def listar_proveedores(
    session: SessionDep,
    offset: Annotated[int, Query(ge=0)] = 0,
    limit: Annotated[int, Query(ge=1, le=100)] = 20,
):
    """Devuelve los proveedores de forma paginada."""
    return session.exec(select(Proveedor).offset(offset).limit(limit)).all()


@router.get(
    "/{proveedor_id}", response_model=ProveedorPublic, summary="Consultar un proveedor"
)
def consultar_proveedor(proveedor_id: int, session: SessionDep):
    """Devuelve un proveedor por su id."""
    return obtener_o_404(session, Proveedor, proveedor_id, DESCRIPCION)


@router.get(
    "/{proveedor_id}/motos",
    response_model=list[MotoPublic],
    summary="Listar las motos de un proveedor",
)
def listar_motos_de_proveedor(proveedor_id: int, session: SessionDep):
    """Devuelve las motos registradas a nombre de un proveedor."""
    obtener_o_404(session, Proveedor, proveedor_id, DESCRIPCION)
    return session.exec(select(Moto).where(Moto.proveedor_id == proveedor_id)).all()


@router.post(
    "",
    response_model=ProveedorPublic,
    status_code=status.HTTP_201_CREATED,
    summary="Crear un proveedor",
)
def crear_proveedor(datos: ProveedorCreate, session: SessionDep):
    """Registra un proveedor nuevo con un documento que no esté repetido."""
    validar_documento_unico(session, datos.documento)
    proveedor = Proveedor.model_validate(datos)
    session.add(proveedor)
    session.commit()
    session.refresh(proveedor)
    return proveedor


@router.put(
    "/{proveedor_id}", response_model=ProveedorPublic, summary="Reemplazar un proveedor"
)
def actualizar_proveedor(
    proveedor_id: int, datos: ProveedorCreate, session: SessionDep
):
    """Reemplaza todos los datos de un proveedor existente."""
    proveedor = obtener_o_404(session, Proveedor, proveedor_id, DESCRIPCION)
    validar_documento_unico(session, datos.documento, excluir_id=proveedor_id)
    proveedor.sqlmodel_update(datos.model_dump())
    session.add(proveedor)
    session.commit()
    session.refresh(proveedor)
    return proveedor


@router.delete(
    "/{proveedor_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Eliminar un proveedor",
)
def eliminar_proveedor(proveedor_id: int, session: SessionDep) -> None:
    """Elimina un proveedor, siempre que no tenga motos asociadas."""
    proveedor = obtener_o_404(session, Proveedor, proveedor_id, DESCRIPCION)
    if proveedor.motos:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="No se puede eliminar un proveedor que tiene motos registradas",
        )
    session.delete(proveedor)
    session.commit()
