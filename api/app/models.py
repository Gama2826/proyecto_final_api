"""Modelos de tabla y esquemas de entrada y salida de la API del concesionario."""

import re

from pydantic import field_validator
from sqlmodel import Field, Relationship, SQLModel

METODOS_PAGO = ("Efectivo", "Transferencia", "Crédito")
ESTADOS_TRASPASO = ("Pendiente", "En trámite", "Completado")
PATRON_CORREO = re.compile(r"^[^@\s]+@[^@\s]+\.[^@\s]+$")


# ---------------------------------------------------------------- Proveedor
class ProveedorBase(SQLModel):
    """Atributos y validaciones comunes de un proveedor."""

    documento: str = Field(min_length=6, max_length=20, unique=True, index=True)
    nombre_completo: str = Field(min_length=3, max_length=100)
    telefono: str = Field(min_length=7, max_length=15)
    correo: str = Field(min_length=5, max_length=120)

    @field_validator("correo")
    @classmethod
    def validar_correo(cls, valor: str) -> str:
        """Exige un correo con formato usuario@dominio.ext."""
        if not PATRON_CORREO.match(valor):
            raise ValueError("El correo no tiene un formato válido")
        return valor.lower()


class Proveedor(ProveedorBase, table=True):
    """Tabla de proveedores. Un proveedor puede ingresar varias motos."""

    id: int | None = Field(default=None, primary_key=True)
    motos: list["Moto"] = Relationship(back_populates="proveedor")


class ProveedorCreate(ProveedorBase):
    """Datos que el cliente envía para crear o reemplazar un proveedor."""


class ProveedorPublic(ProveedorBase):
    """Datos de un proveedor que la API devuelve al cliente."""

    id: int


# --------------------------------------------------------------------- Moto
class MotoBase(SQLModel):
    """Atributos y validaciones comunes de una moto."""

    marca: str = Field(min_length=2, max_length=50)
    referencia: str = Field(min_length=1, max_length=80)
    modelo: int = Field(ge=1990, le=2027)
    kilometraje: int = Field(ge=0)
    precio_venta: float = Field(gt=0)
    disponible: bool = True
    proveedor_id: int = Field(foreign_key="proveedor.id")


class Moto(MotoBase, table=True):
    """Tabla de motos. Cada moto pertenece a un proveedor y puede tener ventas."""

    id: int | None = Field(default=None, primary_key=True)
    proveedor: Proveedor | None = Relationship(back_populates="motos")
    ventas: list["Venta"] = Relationship(back_populates="moto")


class MotoCreate(MotoBase):
    """Datos que el cliente envía para crear o reemplazar una moto."""


class MotoPublic(MotoBase):
    """Datos de una moto que la API devuelve al cliente."""

    id: int


# -------------------------------------------------------------------- Venta
class VentaBase(SQLModel):
    """Atributos y validaciones comunes de una venta."""

    valor_final: float = Field(gt=0)
    metodo_pago: str = Field(max_length=20)
    estado_traspaso: str = Field(max_length=20)
    observaciones: str = Field(default="", max_length=300)
    moto_id: int = Field(foreign_key="moto.id")

    @field_validator("metodo_pago")
    @classmethod
    def validar_metodo_pago(cls, valor: str) -> str:
        """Acepta solo Efectivo, Transferencia o Crédito."""
        if valor not in METODOS_PAGO:
            raise ValueError(f"Debe ser uno de: {', '.join(METODOS_PAGO)}")
        return valor

    @field_validator("estado_traspaso")
    @classmethod
    def validar_estado_traspaso(cls, valor: str) -> str:
        """Acepta solo Pendiente, En trámite o Completado."""
        if valor not in ESTADOS_TRASPASO:
            raise ValueError(f"Debe ser uno de: {', '.join(ESTADOS_TRASPASO)}")
        return valor


class Venta(VentaBase, table=True):
    """Tabla de ventas. Cada venta corresponde a una moto que salió del inventario."""

    id: int | None = Field(default=None, primary_key=True)
    moto: Moto | None = Relationship(back_populates="ventas")


class VentaCreate(VentaBase):
    """Datos que el cliente envía para crear o reemplazar una venta."""


class VentaPublic(VentaBase):
    """Datos de una venta que la API devuelve al cliente."""

    id: int
