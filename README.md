# Sistema de gestión hotelera

Proyecto final del curso Taller de Programación, desarrollado por el Grupo 5. Es una aplicación de consola para administrar clientes, habitaciones y reservas de un hotel.

## Integrantes

- Javier Orlando Díaz Torrealva
- Juan Arce Morales
- Diego Antonio Alcázar Córdoba
- Jaime Rafael Huamán
- Aidan Patrick Rosas Monteagudo

## Funcionalidades

### Clientes

- Listar y consultar clientes por DNI o por nombre.
- Registrar clientes con DNI único y correo electrónico opcional.
- Actualizar nombre, apellido o correo, y eliminar clientes.
- Antes de eliminar a un cliente con reservas pendientes, el sistema muestra la facturación y solicita confirmar el pago; si se confirma, finaliza esas reservas y libera las habitaciones.

### Habitaciones

- Consultar habitaciones disponibles, todas las habitaciones o una habitación por identificador.
- Las habitaciones estándar tienen un precio de 30 por día y las suites, de 75 por día.

### Reservas

- Crear reservas para un cliente existente o registrar uno nuevo durante el proceso, y elegir una habitación disponible estándar o suite.
- Indicar la cantidad de días, agregar extras y confirmar la creación antes de ocupar la habitación.
- Modificar el cliente, la cantidad de días y los extras de una reserva. Al quitar extras, elegir `0` cancela la operación sin eliminar ninguno.
- Consultar reservas activas por identificador o DNI del cliente; la pantalla muestra también las últimas reservas pendientes.
- Revisar la facturación y confirmar la finalización de una reserva, lo que libera la habitación.

El total se calcula sumando el precio diario de la habitación por la cantidad de días y el costo de sus extras. Cada reserva recibe un identificador alfanumérico de seis caracteres.

### Créditos

El menú principal permite consultar los integrantes del grupo y buscar a una persona por nombre o código.

## Datos de demostración y almacenamiento

Al iniciar, la aplicación carga 10 clientes, 100 habitaciones distribuidas en 10 pisos (10 por piso; la habitación número 10 de cada piso es una suite) y hasta 5 reservas de ejemplo con algunos extras. Los datos se mantienen en memoria y se vuelven a generar al iniciar la aplicación; no se guardan en una base de datos ni en archivos.

## Organización del proyecto

```text
src/
├─ Main.java
└─ com/hotel/
   ├─ model/      Entidades: Cliente, Extra, Habitacion, Reserva e Integrante
   ├─ service/    Servicios de clientes, habitaciones, reservas y datos del hotel
   ├─ utils/      Entrada/salida de consola y generación de datos de ejemplo
   └─ view/       Menús de clientes, habitaciones, reservas, créditos y menú principal
```

El código separa las entidades (`model`), las operaciones del negocio (`service`) y la interacción por consola (`view`). `HotelService` conserva las listas compartidas durante la ejecución.

## Requisitos y ejecución

- JDK 25.
- Apache Ant para ejecutar desde la terminal, o Apache NetBeans para abrir el proyecto.

Desde la carpeta raíz del proyecto, ejecuta:

```text
ant run
```

En NetBeans, abre el proyecto y ejecuta la clase principal `Main`. Al iniciar `Main` desde otra configuración, se puede pasar `--length=N` para establecer el ancho de la salida de consola; el valor predeterminado es 75.