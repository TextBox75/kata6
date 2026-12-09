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
    2. Ejecuta `script.sql` (recurso del proyecto) para crear la tabla y cargar los datos de ejemplo en `db/sqlite/miapp.db`.
    3. Lee todas las entidades desde SQLite mediante `SqlSongStore`.
    4. Las guarda en `data/songs.json` mediante `FileSongStore`.

   El resultado visible es el fichero `data/songs.json` generado, que puede compararse con el contenido de la tabla SQLite.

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
| `SqliteDialect` / `MySqlDialect` | `infrastructure.dialects` | Dialectos concretos (tipos de columna y sintaxis de «insertar o actualizar»). |
| `FileSongStore` | `infrastructure` | **Segundo adaptador**: persiste las entidades en un fichero JSON con Gson. |
| `SqlScript` | `infrastructure` | Ejecuta `script.sql` para crear la tabla y cargar los datos iniciales. |
| `Main` | raíz | Compone los adaptadores y ejecuta el caso de uso. |

**Estructura del proyecto:**
- `src/main/java/`: código fuente (puerto, adaptadores y `Main`).
- `src/main/resources/script.sql`: script SQL que crea la tabla y la rellena. Es idempotente (`IF NOT EXISTS` e `INSERT OR REPLACE`).
- `src/test/java/`: tests de verificación con JUnit 5.
- `docker-compose.yaml`: MySQL y Adminer (opcional).
- `db/sqlite/`: carpeta donde se genera la base SQLite (no se versiona).
- `data/`: carpeta donde se genera el JSON (no se versiona).

**Decisiones de diseño:**
- `ResultSet` nunca sale del adaptador: se convierte a `Song` dentro de `SqlSongStore`.
- Las consultas usan `PreparedStatement` con parámetros, sin concatenar valores.
- Los errores se propagan con mensajes que incluyen la ruta o la causa; no se devuelven listas vacías para ocultar fallos (solo se devuelve vacía la lectura de un fichero JSON que aún no existe, que es el estado inicial normal).
- Para sustituir SQLite por otro almacenamiento basta con implementar `SongStore` y cambiar la línea del `Main` donde se construye el adaptador.

---

### Estructura de la entrega y repeticiones de la kata

Para cumplir con la dinámica de repetición deliberada, la kata se ha repetido **3 veces** con la misma estructura (conexión, consulta, mapeo de fila, puerto de salida y uso desde `main`), cambiando solo el dominio de datos y una consulta simple:

- **Rama `master` (versión final evaluable — Canciones):**
  Entidad `Song(id, artist, title, year)`. Variación: consulta parametrizada por artista.

- **Rama `<nombre-rama-2>` (segunda repetición — Coches):**
  Entidad `Car(id, brand, model, year)`. Variación: consulta parametrizada por marca.

- **Rama `<nombre-rama-3>` (tercera repetición — Libros):**
  Entidad `Book(id, author, title, year)`. Variación: consulta parametrizada por autor.

---

### Enlace al vídeo explicativo

<enlace-al-video> (duración máxima: 7 minutos)

---

### Verificación

La verificación automatizada está en `src/test/java/.../VerificationTest.java` y se ejecuta con `mvn test`. Cubre las verificaciones del enunciado:

| Verificación esperada | Evidencia |
|:----------------------|:----------|
| Ejecutar la consulta contra la base incluida | Tests que ejecutan `script.sql`, comprueban que la tabla tiene filas, que el script es idempotente y que `loadAll`, `load(id)` y la actualización por `id` funcionan. |
| Borrar o renombrar la base y verificar el error | Si la **carpeta** de la base no existe, la conexión lanza `SQLException`. Si el script no se encuentra, se lanza `FileNotFoundException` con el nombre del recurso. Si se renombra el fichero `.db`, SQLite lo recrea **vacío** (no falla), y un test lo comprueba. |
| Comparar el adaptador SQLite y el de fichero | Test que guarda los mismos datos con ambos adaptadores y comprueba que `loadAll` y `load(id)` devuelven lo mismo, incluido `null` para un `id` inexistente. |
| Comprobar que el repositorio contiene todo lo necesario | Tests que comprueban que `script.sql` está en el classpath y que existen `pom.xml`, `.gitignore` y `README.md`. |

Los tests usan carpetas temporales (`@TempDir`), por lo que no modifican `db/sqlite/miapp.db` ni `data/songs.json`.

La demostración en ejecución real (resultado de `Main` y caso de fallo controlado) se muestra además en el vídeo explicativo.