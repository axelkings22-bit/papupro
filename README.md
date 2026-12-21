# TheKing Client (Fabric 1.21.4)

Cliente ligero y **original** (no usa código ni assets de otros clientes). Solo cliente, sin servidores ni cuentas externas.

## Controles
- **Shift derecho**: abrir/cerrar el menú de módulos (se cambia en Controles → TheKing Client).
- **C** (mantener): zoom.
- Menú: clic = activar módulo · clic derecho = ver ajustes · arrastrar = sliders · rueda = scroll.

## Módulos
| Categoría | Módulos |
|---|---|
| Cliente | Interfaz (tema Oscuro/AMOLED/Claro, color de acento, oscurecer fondo, animaciones) |
| Rendimiento | Rendimiento (límite de FPS sin foco / en menús), Optimizado (entity culling por distancia) |
| HUD | FPS, Ping, Coordenadas, CPS, Reloj, Armadura (cada uno con posición en %) |
| Visuales | Zoom, Brillo máximo, Mira personalizada |
| Cosméticos (locales) | Capa (Hielo/Fuego/Real/Sombra), Halo y Aura (partículas, solo tercera persona) |

Los cosméticos **solo los ves tú**: no hay servidor que los sincronice.

## Perfiles
Botones **Exportar / Importar perfil** en el menú (usan el portapapeles). Formato `THEKING1:...`.
También se pueden importar códigos `SAFETY1:...`: se aplican solo los ajustes que tengan el mismo nombre
(Tema, Color de acento, límites de FPS, culling, capa...). Lo demás se ignora.
La config se guarda sola en `config/theking_client.json`.

## Compilar
Requisitos: JDK 21 y Gradle 8.12+ (o abrir la carpeta en IntelliJ IDEA, que genera el wrapper).

    gradle build            # o ./gradlew build si generas el wrapper con: gradle wrapper
    # el .jar queda en build/libs/theking-client-1.0.0+1.21.4.jar

Ponlo en `.minecraft/mods` junto con Fabric Loader y Fabric API para 1.21.4.
Si alguna versión de `gradle.properties` no existe, mira https://fabricmc.net/develop/ y actualiza las 3 líneas
(`yarn_mappings`, `loader_version`, `fabric_version`).

## Estado
Escrito sin poder compilar contra Minecraft. Si `gradle build` da errores, los puntos más probables son los
mixins/APIs que cambian entre versiones: `GameRendererMixin` (getFov), `InGameHudMixin` (renderCrosshair),
`MouseMixin` (onMouseButton), `AbstractClientPlayerEntityMixin` (SkinTextures) y `CosmeticsModule` (DustParticleEffect).
