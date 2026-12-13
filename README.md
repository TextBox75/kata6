# IS2 Kata 6 — Persistencia con SQLite

### Objetivo

El objetivo de esta kata es sustituir el origen de datos de una aplicación por una base de datos **SQLite** sin romper el diseño. Para ello, la persistencia se encapsula detrás de un **puerto de salida** (`SongStore`) y se implementan distintos **adaptadores** que lo cumplen: uno para SQLite (`SqlSongStore`, con un dialecto por base de datos) y otro para fichero JSON (`FileSongStore`). El programa principal trabaja con el puerto, no con `ResultSet` ni conexiones, de modo que cambiar de almacenamiento requiere cambios mínimos.

---

### Cómo compilar y ejecutar

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/TextBox75/kata6.git
   cd kata6
   ```

2. **Compilar:**
   Abrir la carpeta con **IntelliJ IDEA** (JDK 25 o superior) o ejecutar:
   ```bash
   mvn compile
   ```

3. **Ejecutar:**
   Ejecutar la clase `Main` desde IntelliJ (el directorio de trabajo debe ser la raíz del proyecto: *Run → Edit Configurations → Working directory → `$ProjectFileDir$`).

   `Main` realiza estos pasos:
    1. Crea la carpeta `db/sqlite` si no existe.
    2. Abre `SqlSongStore` sobre `db/sqlite/miapp.db`. Al construirse, el dialecto crea la tabla `songs` si no existe.
    3. Guarda las canciones de ejemplo con una única llamada a `store(List)`. El `INSERT` del dialecto actualiza si el `id` ya existe, así que ejecutar el programa varias veces no duplica filas.
    4. Lee todas las canciones desde SQLite con `loadAll()`.
    5. Las guarda en `out/songs.json` mediante `FileSongStore`.

   El resultado visible es el fichero `out/songs.json` generado, que puede compararse con el contenido de la tabla SQLite.

4. **Ejecutar los tests:**
   ```bash
   mvn test
   ```

---

### Dependencias y versión de JDK

- **JDK 25 o superior.** `Main` usa el método `main` de instancia sin `public` ni `String[] args`, que no requiere `--enable-preview` a partir de Java 25.
- **Maven** (`pom.xml`).
- **sqlite-jdbc** (`org.xerial`): driver JDBC de SQLite.
- **Gson** (`com.google.code.gson`, 2.10 o superior): serialización JSON, necesaria la versión 2.10+ para soportar `record`.
- **JUnit 5** (`org.junit.jupiter`): tests de verificación.
- *(Opcional)* **mysql-connector-j** y **Docker Compose**: `docker-compose.yaml` levanta un MySQL y Adminer. Es un extra para probar otro adaptador SQL con `MySqlDialect`; no es necesario para ejecutar la kata con SQLite.

SQLite no necesita instalar ningún servidor: el driver abre directamente el fichero `.db`.

---

### Arquitectura y clases principales

| Clase | Capa | Papel |
|:------|:-----|:------|
| `Song` | `architecture` | Entidad de dominio (`record`), independiente de la base de datos. |
| `SongStore` | `architecture` | **Puerto de salida**: `loadAll`, `load`, `store` y `close`. |
| `SqlSongStore` | `infrastructure` | **Adaptador SQLite/SQL**: gestiona conexión, `PreparedStatement`, mapeo de fila a objeto y cierre de recursos. |
| `SqlSongStore.SqlDialect` | `infrastructure` | Interfaz que encapsula las diferencias de SQL entre bases de datos. |
| `SqliteDialect` | `infrastructure.dialects` | Dialectos concretos (creación de la tabla, tipos de columna y sintaxis de «insertar o actualizar»). |
| `FileSongStore` | `infrastructure` | **Segundo adaptador**: persiste las entidades en un fichero JSON con Gson. |
| `Main` | raíz | Compone los adaptadores, carga los datos de ejemplo y ejecuta el caso de uso. |

**Estructura del proyecto:**
- `src/main/java/`: código fuente (puerto, adaptadores y `Main`).
- `src/test/java/`: tests de verificación con JUnit 5 (`SqlTest`).
- `docker-compose.yaml`: MySQL y Adminer (opcional).
- `db/sqlite/`: carpeta donde se genera la base SQLite (no se versiona).
- `out/`: carpeta donde se genera el JSON (no se versiona).

**Decisiones de diseño:**
- `ResultSet` nunca sale del adaptador: se convierte a `Song` dentro de `SqlSongStore`.
- Las consultas usan `PreparedStatement` con parámetros, sin concatenar valores.
- `SqlSongStore` es la única clase que toca la base de datos: crea la tabla y escribe los datos. Los datos de ejemplo no se cargan con SQL aparte, sino con una llamada a `store(List)` desde `Main`.
- Los errores se propagan con mensajes que incluyen la ruta o la causa; no se devuelven listas vacías para ocultar fallos (solo se devuelve vacía la lectura de un fichero JSON que aún no existe, que es el estado inicial normal).
- `FileSongStore` no guarda ningún recurso abierto entre llamadas: cada lectura abre y cierra su propio stream.
- Para sustituir SQLite por otro almacenamiento basta con implementar `SongStore` y cambiar la línea del `Main` donde se construye el adaptador.

---

### Estructura de la entrega y repeticiones de la kata

Para cumplir con la dinámica de repetición deliberada, la kata se ha repetido **3 veces** con la misma estructura (conexión, consulta, mapeo de fila, puerto de salida y uso desde `main`). La única variación entre repeticiones es el dominio de datos (entidad, tabla y datos de ejemplo):

- **Rama `master` (versión final evaluable — Canciones):**
  Entidad `Song(id, artist, title, year)`.

- **Rama `Car` (segunda repetición — Coches):**
  Entidad `Car(id, brand, model, year)`.

- **Rama `Book` (tercera repetición — Libros):**
  Entidad `Book(id, author, title, year)`.

---

### Enlace al vídeo explicativo

https://www.youtube.com/watch?v=Fyo4V3rrcZ0

---

### Verificación

La verificación automatizada está en `src/test/java/tests/SqlTest.java` y se ejecuta con `mvn test`. Cubre las verificaciones del enunciado:

| Verificación esperada | Evidencia |
|:----------------------|:----------|
| Ejecutar la consulta contra la base | Tests que guardan canciones en SQLite y comprueban `loadAll`, `load(id)`, `null` para un `id` inexistente y la actualización por `id` sin duplicar filas. |
| Borrar o renombrar la base y verificar el error | Si la **carpeta** de la base no existe, la conexión lanza `SQLException`. En modo solo lectura, abrir una base inexistente también lanza `SQLException`. Si se borra o renombra el fichero `.db`, SQLite crea uno nuevo **vacío** (no falla), y dos tests lo comprueban. |
| Comparar el adaptador SQLite y el de fichero | Test que guarda los mismos datos con ambos adaptadores y comprueba que `loadAll` y `load(id)` devuelven lo mismo, incluido `null` para un `id` inexistente. Otros tests comprueban que `FileSongStore` crea las carpetas que faltan y que añade canciones una a una. |
| Comprobar que el repositorio contiene todo lo necesario | Verificación manual: el repositorio incluye `pom.xml`, `src`, `README.md` y `.gitignore`, y `Main` crea `db/sqlite` y `out/` al ejecutarse, sin pasos previos. |