# Misión IA · EVA 2

> Laboratorio de habilidades para el uso crítico de la inteligencia artificial.

Misión IA propone situaciones educativas en las que el estudiante contrasta evidencias, evalúa respuestas de IA y toma decisiones justificadas. NIA, la **Navegante de Inteligencia y Autonomía**, acompaña el recorrido junto a Pixel, Lumi y Chispa. Su voz se activa a petición del usuario y depende de las voces disponibles en el navegador.

El perfil presenta cinco indicadores de orientación formativa: **Razonamiento lógico**, **Pensamiento crítico**, **Verificación de información**, **Resolución de problemas** y **Autonomía en el uso de IA**.

[Ver la presentación técnica y sus capturas](docs/index.html). Para revisarla, abre el HTML en el navegador desde la copia local con la carpeta `docs/capturas`.

## Cómo abrir Misión IA — Instrucciones para el profesor

**La entrega incluye la base H2 `data/misionia.mv.db` ya preparada.** No necesitas crear tablas ni realizar ninguna preparación adicional para utilizar esta versión.

1. Instala **Java 21**. El repositorio privado de entrega está pendiente de recibir los archivos. Cuando se publique el proyecto y el profesor tenga acceso al repositorio, podrá clonarlo con estos comandos en PowerShell. Mientras tanto, utiliza la copia facilitada para la evaluación.

   ```powershell
   git clone https://github.com/ipss1405/mision-ia-eva2.git
   cd mision-ia-eva2
   ```

2. En esa misma carpeta, inicia la aplicación:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

3. Cuando Spring Boot termine de iniciar, abre **http://localhost:8080** en Edge o Chrome.
4. Para probar el **diagnóstico y Fortalecimiento**, selecciona **Registrarse** y crea una cuenta de estudiante. Las respuestas y los resultados quedarán guardados en H2.
5. Para probar el **Panel docente**, inicia sesión con la cuenta docente de demostración indicada a continuación. Desde esa sesión también puedes abrir la [consola H2 integrada](http://localhost:8080/h2-console/).

### Acceso docente de demostración

| Dato | Valor |
| --- | --- |
| Dirección de acceso | [http://localhost:8080/login](http://localhost:8080/login) |
| Correo docente | `rosafigueroa@correo.cl` |
| Contraseña de prueba | La contraseña de demostración se proporcionará al profesor por separado. |

Estas credenciales son **solo para la demostración local de EVA 2**. No deben reutilizarse en un despliegue público ni para cuentas personales.

**Para volver a usar Misión IA:** ejecuta solamente `.\mvnw.cmd spring-boot:run` desde la carpeta del proyecto. No vuelvas a preparar la base; los datos se conservan entre reinicios. Para detener el servidor, presiona `Ctrl+C` en PowerShell.

## Instalación y ejecución local

### Requisitos y descarga

- JDK 21 disponible en `PATH`, Git para clonar y un navegador actualizado.
- Maven Wrapper incluido. Si Maven o las dependencias todavía no están en caché, el primer uso requiere conexión a internet.
- Un puerto local disponible. Spring Boot usa `8080` de forma predeterminada.

`eva2-login-deploy` fue la rama histórica de desarrollo de EVA 2. Los pasos para descargar y abrir la versión de entrega están al comienzo de este README.

### Verificar Java y ejecutar las pruebas

Desde la raíz del proyecto:

```powershell
java -version
.\mvnw.cmd -version
.\mvnw.cmd "-Dspring.sql.init.mode=never" test
```

Las clases de prueba definen bases H2 en memoria. El parámetro desactiva la inicialización SQL durante las pruebas.

### Iniciar la demostración con la H2 incluida

La entrega incluye `data/misionia.mv.db` con las cuentas, los bancos de preguntas y los resultados de las pruebas educativas. El profesor puede iniciar la aplicación directamente con ese archivo. Desde la raíz del proyecto, cierra la consola H2 independiente si está usando la base y ejecuta:

```powershell
.\mvnw.cmd spring-boot:run
```

Maven activa automáticamente el perfil `demo-local` con ese comando. Misión IA y la consola integrada funcionan al mismo tiempo en `localhost:8080` y utilizan la base permanente `data/misionia.mv.db`. El servidor escucha solo en `127.0.0.1`. Hibernate valida el esquema existente con `spring.jpa.hibernate.ddl-auto=validate` y Spring Boot omite `data.sql` con `spring.sql.init.mode=never`. La URL JDBC usa `IFEXISTS=TRUE` para exigir una base existente. Las altas e importaciones automáticas quedan desactivadas durante el arranque de demostración. Las operaciones que el usuario realiza desde los formularios sí se guardan.

Abre [Misión IA](http://localhost:8080) e inicia sesión como docente con las [credenciales de demostración](#acceso-docente-de-demostración) indicadas al comienzo del README. En el mismo navegador, abre [la consola integrada](http://localhost:8080/h2-console/). Usa `localhost` en ambas direcciones para compartir la sesión. Para realizar un diagnóstico propio, registra una cuenta de estudiante desde la aplicación.

Fuera de `demo-local`, la consola permanece deshabilitada. En macOS y Linux, usa `./mvnw` en lugar de `.\mvnw.cmd`.

## Tecnologías y arquitectura MVC

| Área | Tecnologías |
| --- | --- |
| Entorno | Java 21, Maven y Maven Wrapper |
| Web y acceso | Spring Boot 4.1.2, Spring MVC y Spring Security |
| Interfaz | Thymeleaf, HTML, CSS, JavaScript y Web Speech API |
| Persistencia | Spring Data JPA, Hibernate y H2 |
| Validación y pruebas | Jakarta Bean Validation, JUnit y Spring Boot Test |

El flujo de datos es **Controller → Service → Repository → H2**.

| Componente | Responsabilidad |
| --- | --- |
| Controller | Recibe la solicitud HTTP, valida entradas y devuelve una vista o JSON. |
| Service | Aplica las reglas de negocio, controla las transacciones y calcula los resultados oficiales. |
| Repository | Consulta y guarda entidades mediante Spring Data JPA. |
| Entity | Mapea a tablas los usuarios, desafíos, intentos, respuestas, actividades y prácticas. |
| Vista | Thymeleaf renderiza las pantallas. JavaScript presenta la retroalimentación, consulta la API y activa la voz de NIA. Los DTO definen qué datos viajan por HTTP. |

## Recorrido del estudiante

1. **Registro e inicio de sesión.** La portada «¡Atrévete a pensar por ti!» es pública. «Comenzar diagnóstico» requiere una sesión de estudiante.
2. **Diagnóstico.** Cada intento obtiene un UUID y guarda la configuración de los desafíos activos y publicados que participan. El estudiante recibe retroalimentación y puede revisar sus respuestas desde las estaciones numeradas.
3. **Perfil inicial.** Presenta los cinco indicadores, el resultado general, el puntaje, la mejor racha y los guardianes. El perfil y la Ruta consultan el mismo resultado oficial.
4. **Ruta personalizada.** Distingue el resultado general del indicador prioritario, identifica una fortaleza inicial y ofrece recomendaciones. Un perfil equilibrado ofrece profundización.
5. **Fortalecimiento.** Cada práctica combina dos preguntas de alternativas y dos oraciones para completar. El servidor valida la respuesta y la interfaz la bloquea una vez evaluada. Cada acierto suma 25 puntos, hasta 100. Los resultados se guardan por separado del diagnóstico.

### Puntaje, trofeos y guardianes

En el diagnóstico cada acierto vale **350 puntos**. Con ocho desafíos se pueden obtener 2.800 puntos. Cada indicador divide la evidencia obtenida por el máximo de su habilidad. El porcentaje se redondea al entero más cercano. Una habilidad sin evidencia queda fuera de la selección de fortaleza y prioridad. Las primeras ocho posiciones conservan su matriz pedagógica. Desde la novena, un acierto aporta dos puntos internos a la habilidad principal y uno a la secundaria, si está definida. El porcentaje general se calcula sobre los desafíos del intento y conserva decimales cuando redondear haría que el valor visible alcanzara un umbral de trofeo que el resultado exacto aún no cumple.

| Trofeo | Proporción exacta de aciertos |
| --- | --- |
| Bronce | Menos de 70 % |
| Plata | Desde 70 % y menos de 100 % |
| Oro | 100 % |

Pixel se desbloquea al completar el diagnóstico. Lumi requiere al menos 70 % en Verificación de información. Chispa requiere acertar todas las preguntas. El aviso de acierto o ánimo se puede cerrar manualmente o dejar que se cierre tras 3,5 segundos. La pestaña conserva en `sessionStorage` la referencia al intento actual. Los resultados se recuperan del servidor.

Fortalecimiento ajusta la orientación a la habilidad y su indicador. En la práctica, **75 puntos** alcanzan la meta de práctica y **100 puntos** otorgan la **corona y la insignia de dominio excelente**. Repetir es opcional. Con ocho actividades activas, la segunda ronda utiliza las cuatro que no aparecieron en la primera. Las rondas posteriores equilibran el uso del banco y cada ronda conserva sus preguntas, respuestas y puntuación.

## Panel docente y seguridad

| Banco | Operaciones |
| --- | --- |
| `/admin/desafios` | Listar, crear, consultar, editar, publicar, desactivar y reactivar. |
| `/admin/fortalecimiento` | Listar y filtrar por habilidad, nivel, tipo y estado. Crear, editar, previsualizar, activar y archivar. |

Desactivar un desafío o archivar una actividad conserva su ID y contenido, y excluye el registro de nuevas sesiones. Un desafío debe estar **activo y publicado** para entrar al diagnóstico. Tiene un orden pedagógico positivo y único, independiente de su ID técnico. La posición 5 requiere cuatro fragmentos y la posición 6 requiere los bloques «Texto original:» y «Resumen de IA:». El banco de Fortalecimiento admite hasta cuatro actividades activas por tipo.

Solo el rol `DOCENTE` puede usar el panel. Cada nuevo intento o práctica se asocia a su propietario y se consulta con su sesión. Los intentos históricos sin propietario se conservan. El cierre de sesión usa POST con CSRF y la sesión expira tras 30 minutos de inactividad.

## Rutas principales

| Método y ruta | Propósito |
| --- | --- |
| `GET /` | Portada pública |
| `GET /login`, `POST /login` | Formulario e inicio de sesión |
| `GET /registro`, `POST /registro` | Formulario y registro del estudiante |
| `POST /logout` | Cerrar sesión |
| `GET /diagnostico`, `GET /perfil`, `GET /ruta`, `GET /fortalecimiento` | Recorrido del estudiante |
| `GET /admin/desafios`, `GET /admin/fortalecimiento` | Panel docente |
| `/h2-console/` | Consola H2 integrada para el rol `DOCENTE` en `demo-local` |
| `GET /api/desafios/diagnostico`, `POST /api/intentos` | Consultar desafíos publicados y crear un intento |
| `POST /api/intentos/{id}/finalizar`, `GET /api/intentos/{id}/resultado` | Validar respuestas y recuperar el resultado propio |
| `POST /api/fortalecimiento`, `GET /api/fortalecimiento/{id}` | Crear una práctica y consultar su estado |
| `POST /api/fortalecimiento/{id}/respuestas`, `POST /api/fortalecimiento/{id}/repetir` | Evaluar una actividad o empezar otra ronda |

## H2 y persistencia

La configuración predeterminada usa `jdbc:h2:file:./data/misionia`. El archivo físico `data/misionia.mv.db` conserva datos entre reinicios. En una base nueva, Hibernate crea las tablas mapeadas y el perfil de preparación carga las preguntas mediante JPA. Fortalecimiento importa su catálogo desde `fortalecimiento/banco.json` y parte con ocho actividades activas y 72 archivadas.

| Tabla | Contenido y relaciones |
| --- | --- |
| `USUARIO` | Cuenta, hash de contraseña y rol. El correo es único. |
| `DESAFIO` | Pregunta, opciones, configuración pedagógica, orden y estados. |
| `INTENTO_DIAGNOSTICO` | UUID, desafíos capturados y resultado. Su propietario se vincula a `USUARIO`. |
| `RESPUESTA_INTENTO` | Selección y evaluación por desafío. Pertenece a `INTENTO_DIAGNOSTICO`. |
| `ACTIVIDAD_FORTALECIMIENTO` | Banco editable con tipo, habilidad, nivel, consigna y estado. |
| `PRACTICA_FORTALECIMIENTO` | Ronda, actividades asignadas, puntaje e insignia. Referencia a `USUARIO` y `INTENTO_DIAGNOSTICO`. |
| `RESPUESTA_FORTALECIMIENTO` | Respuesta evaluada. Hibernate la guarda con `PRACTICA_FORTALECIMIENTO` y la identifica por práctica y orden. |
| `MISION_IA_MIGRACION` | Control de los ajustes aplicados por el SQL heredado. Es una tabla histórica, ausente en bases preparadas sin el SQL heredado. |

La auditoría del **27/11/2026** documentó **33 intentos** y **65 respuestas** de diagnóstico. La revisión posterior del **28/11/2026** registró **2 usuarios (1 docente y 1 estudiante)**, **35 intentos**, **73 respuestas**, **2 prácticas de Fortalecimiento** y **4 respuestas de práctica**. Estos números son fotografías del estado en cada fecha: pueden cambiar al realizar nuevas pruebas. En el banco permanecían ocho desafíos activos y publicados y ocho actividades de Fortalecimiento activas, con 72 archivadas.

### Consultar H2 con la consola integrada

**Por qué volvimos a la consola integrada.** Al incorporar el inicio de sesión y los roles, la consola H2 de Spring Boot se deshabilitó por seguridad. Durante las revisiones técnicas se utilizó temporalmente una consola H2 independiente. Después se recuperó la consola integrada para la demostración local, de modo que el profesor pueda abrir Misión IA y consultar sus tablas desde el mismo servidor. **No se cambió la base de datos:** la aplicación continúa utilizando `data/misionia.mv.db`.

En el perfil `demo-local`, la consola funciona en el mismo proceso que Misión IA. El acceso requiere una sesión `DOCENTE` desde el equipo local. La excepción de CSRF y el permiso para marcos del mismo origen se limitan a la consola. La consola queda bloqueada fuera de este perfil.

1. Inicia sesión en [http://localhost:8080/login](http://localhost:8080/login) como docente.
2. Abre [http://localhost:8080/h2-console/](http://localhost:8080/h2-console/) en el mismo navegador.
3. Usa el controlador `org.h2.Driver` y la URL de la base existente.

   ```text
   jdbc:h2:file:./data/misionia;IFEXISTS=TRUE
   ```

La configuración JDBC local utiliza `sa` y deja vacío el campo de contraseña de H2. Estas credenciales son independientes de la cuenta docente. Para la exposición, usa consultas de lectura como `SELECT COUNT(*) FROM PUBLIC.DESAFIO;`. La cuenta administrativa puede ejecutar escrituras, así que el rol docente por sí solo no protege los datos frente a cambios SQL.

La consola independiente de `8082` se ejecuta en otro proceso. Para una inspección con esa consola, usa una copia verificada con `IFEXISTS=TRUE;ACCESS_MODE_DATA=r`. Cierra su conexión a la base permanente antes de arrancar la demostración.

## Pruebas y diseño adaptable

El **27/11/2026**, Maven terminó con **6 pruebas aprobadas, 0 fallos, 0 errores y 0 omitidas**, usando tres bases H2 en memoria y `spring.sql.init.mode=never`.

### Cómo protegimos los datos durante las pruebas

Se utilizaron diferentes entornos H2 según lo que necesitábamos comprobar. **No eran bases definitivas distintas ni sustituyeron nuestra base permanente:**

| Entorno | Uso durante el desarrollo |
| --- | --- |
| **H2 en memoria** | Ejecutar las pruebas automatizadas de Maven sin conservar datos de prueba al terminar. |
| **Copias aisladas de H2** | Verificar el esquema, las relaciones, la seguridad y las consultas sin alterar el archivo permanente. |
| **H2 permanente** (`data/misionia.mv.db`) | Utilizar Misión IA, guardar usuarios y resultados y realizar la prueba funcional final. Es la base incluida en la entrega. |

Esta separación fue una medida de protección de los datos durante el desarrollo, **no una solución a un fallo de H2**. Las capturas de las pruebas aisladas se conservaron como evidencia técnica; la exposición final utiliza la base permanente y la consola integrada de Spring Boot.

| Clase | Pruebas | Cobertura |
| --- | ---: | --- |
| `MisionIaApplicationTests` | 1 | Carga del contexto de Spring Boot |
| `BancoFortalecimientoTest` | 1 | Operaciones del banco, cupos y acceso docente |
| `FortalecimientoServiceTest` | 4 | Puntuación, habilidades y niveles, concurrencia, historial y rotación |

Las pruebas funcionales anteriores en Edge cubrieron el acceso, el diagnóstico, el perfil y la Ruta, los bancos docentes y el recorrido hasta la corona de 100 puntos y la segunda ronda. La presentación técnica incluye capturas de escritorio y móvil y la salida de Maven.

### Prueba funcional final

- **Acceso.** Se comprobó el inicio de sesión docente, el acceso al diagnóstico en el recorrido del estudiante y el acceso docente a la consola integrada con la aplicación en ejecución.
- **Consulta H2.** Se visualizaron las ocho tablas de la base de demostración. En esta prueba funcional anterior a la auditoría del 28/11/2026, cuya fecha exacta no quedó indicada, había dos usuarios registrados, 34 intentos y 65 respuestas de diagnóstico.
- **Fortalecimiento.** Un acierto asignó 25 puntos, que se conservaron al actualizar la página. La retroalimentación siguió visible y la respuesta quedó bloqueada. Al repetir la práctica aparecieron preguntas diferentes.

## GitHub y despliegue

El [repositorio privado de entrega de EVA 2](https://github.com/ipss1405/mision-ia-eva2) está pendiente de recibir los archivos. [GitHub Pages del proyecto anterior](https://ipss1405.github.io/mision-ia/) aloja su presentación estática. La presentación de esta entrega está en [docs/index.html](docs/index.html). Spring Boot se ejecuta localmente y todavía no está desplegado públicamente.

La entrega de EVA 2 incluye `data/misionia.mv.db` como base oficial de demostración con datos de pruebas educativas. Selecciona los archivos aprobados por ruta con `git add -- <ruta-del-archivo>` y revisa `git diff --cached --name-status`. Mantén fuera de la entrega las credenciales personales, las bases de otras instalaciones y los respaldos.
