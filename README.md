# Sistema de gestión de inventario para concesionario de motos

Taller final de Programación Orientada a Objetos. Autora: **Ammy Gabriela Rodríguez Sandoval**.

## Descripción

Los concesionarios y compraventas de motocicletas suelen llevar el control de su inventario, de sus
proveedores y de sus ventas en hojas de cálculo dispersas. Este proyecto centraliza esa información:

- **API REST** (carpeta `api/`) hecha con **FastAPI**, **SQLModel** y **SQLite**. Gestiona proveedores,
  motos y ventas.
- **Cliente Java** (carpeta `cliente/`) de consola, organizado con el patrón **MVC**, que consume la API con
  `HttpClient` y convierte el JSON con **Jackson**.

### Modelos y relaciones

| Modelo | Atributos principales | Relación |
|---|---|---|
| Proveedor | documento (único), nombre_completo, telefono, correo | 1 : N con Moto |
| Moto | marca, referencia, modelo, kilometraje, precio_venta, disponible | N : 1 con Proveedor, 1 : N con Venta |
| Venta | valor_final, metodo_pago, estado_traspaso, observaciones | N : 1 con Moto |

Reglas de negocio:

- Un documento de proveedor no puede repetirse (409).
- No se elimina un proveedor que tiene motos, ni una moto que tiene ventas (409).
- Al registrar una venta, la moto pasa a `disponible = false`; solo se pueden vender motos disponibles (409).
- Al eliminar una venta, la moto vuelve al inventario disponible.

Los diagramas están en la carpeta `docs/`: `modelo-datos.png` y `diagrama-clases.png`.

## Requisitos

| Herramienta | Versión |
|---|---|
| Python | 3.11 o superior |
| FastAPI | 0.164.0 |
| SQLModel | 0.0.50 |
| JDK | 17 o superior |
| Maven | 3.9 o superior (NetBeans trae uno integrado) |
| Jackson Databind | 2.21.4 |

## Instalación y ejecución de la API

Desde la carpeta `api/`:

```bash
python -m venv .venv
# Windows (PowerShell)
.venv\Scripts\Activate.ps1
# Linux o macOS
source .venv/bin/activate

pip install -r requirements.txt
fastapi dev app/main.py
```

La API queda en <http://127.0.0.1:8000> y Swagger UI en <http://127.0.0.1:8000/docs>.
Alternativa para PyCharm o Visual Studio Code: ejecutar el archivo `api/run.py`.
La base de datos `concesionario.db` se crea sola en `api/` al iniciar.

## Instalación y ejecución del cliente Java

Con la API encendida, desde la carpeta `cliente/`:

```bash
mvn compile exec:java
```

En NetBeans: **File > Open Project**, elegir la carpeta `cliente` y pulsar **Run Project** (F6).

## Endpoints

| Método | Ruta | Descripción | Éxito | Errores |
|---|---|---|---|---|
| GET | `/proveedores` | Listar proveedores | 200 | 422 |
| GET | `/proveedores/{id}` | Consultar un proveedor | 200 | 404 |
| GET | `/proveedores/{id}/motos` | **Adicional (relación):** motos de un proveedor | 200 | 404 |
| POST | `/proveedores` | Crear un proveedor | 201 | 409, 422 |
| PUT | `/proveedores/{id}` | Reemplazar un proveedor | 200 | 404, 409, 422 |
| DELETE | `/proveedores/{id}` | Eliminar un proveedor sin motos | 204 | 404, 409 |
| GET | `/motos?disponible=true` | **Adicional (filtro):** listar motos por disponibilidad | 200 | 422 |
| GET | `/motos/{id}` | Consultar una moto | 200 | 404 |
| POST | `/motos` | Crear una moto | 201 | 404, 422 |
| PUT | `/motos/{id}` | Reemplazar una moto | 200 | 404, 409, 422 |
| DELETE | `/motos/{id}` | Eliminar una moto sin ventas | 204 | 404, 409 |
| GET | `/ventas` | Listar ventas | 200 | 422 |
| GET | `/ventas/{id}` | Consultar una venta | 200 | 404 |
| POST | `/ventas` | Registrar una venta | 201 | 404, 409, 422 |
| PUT | `/ventas/{id}` | Reemplazar una venta | 200 | 404, 409, 422 |
| DELETE | `/ventas/{id}` | Eliminar una venta | 204 | 404 |

Los listados aceptan `offset` (desde 0) y `limit` (de 1 a 100, por defecto 20).

## Estructura del repositorio

```
├── api/
│   ├── app/            main.py, database.py, models.py, utilidades.py y routers/
│   ├── requirements.txt
│   └── run.py
├── cliente/
│   ├── pom.xml
│   └── src/main/java/edu/poo/concesionario/   model, view, controller, repository
├── docs/               modelo-datos.png y diagrama-clases.png
├── .gitignore
└── README.md
```

## Documentación del código

- **Swagger:** `/docs` muestra título, versión, etiquetas y resumen de cada endpoint.
- **Docstrings:** todos los módulos y funciones de Python.
- **Javadoc:** clases y métodos públicos de Java. Para generarlo: `mvn javadoc:javadoc`
  (queda en `cliente/target/site/apidocs`).
