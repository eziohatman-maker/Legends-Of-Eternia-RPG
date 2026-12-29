# Legends of Eternia 0.7.0
Forge 1.20.1 (47.4.29) · Java 17. Estado: la Fase 1 compilo y funciono en PojavLauncher. La Fase 2 aun NO se ha compilado.

## Compilar
- Sin PC: sube el contenido de esta carpeta (incluida .github) a un repositorio de GitHub.
  Pestana Actions > "Compilar mod" > descarga el artefacto y extrae el .jar.
- Con PC: JDK 17 y Gradle 8.8, ejecuta `gradle build`. El jar queda en build/libs/.

Desde el movil: si no puedes subir la carpeta oculta .github, usa "Add file > Create new file" en GitHub,
escribe la ruta .github/workflows/build.yml y pega el contenido.

Copia el .jar a la carpeta mods de una instalacion Forge 1.20.1.

## Pruebas en el juego
1. El juego arranca y aparece la pestana creativa "Legends of Eternia".
2. Usar el Cristal de Eternia da 50 XP; el segundo sube a nivel 2.
3. Matar mobs da XP (ver `/eternia stats`).
4. `/eternia subir vitalidad 3` aumenta la vida maxima.
5. Morir y reentrar al mundo conserva nivel, puntos y vida maxima.
6. Comandos de prueba (requieren trucos): `/eternia xp 5000`, `/eternia reiniciar`.

## Hoja de ruta
1 base (en curso) · 2 razas y linajes · 3 magia · 4 criaturas (GeckoLib) · 5 biomas ·
6 equipo · 7 dimensiones y jefes · 8 HUD y menus · 9 optimizacion.

## Fase 2
10 razas (pasivas, debilidad, habilidad con tecla R o `/eternia habilidad`), 3 etapas (niveles 1, 15, 40),
2 ramas (`/eternia rama`, nivel 20) y 6 linajes (`/eternia linaje`). `/eternia raza` abre el menu.
Pendiente: apariencia, modelos y animaciones por raza; sonidos propios (ahora son de vanilla).

## 0.3.0
HUD propio (vida, mana, habilidad, nivel), menu (boton "Eternia" del inventario o tecla K),
rasgos 3D animados por raza, sonidos propios. Sin compilar ni probar todavia.

## 0.4.0
Raza y linaje al azar (orbe del destino para repetir), vuelo con aguante (angel, demonio, dragonoide),
ficha en el inventario, mena, flor lunar, santuarios, acechador de cristal y ciervo lunar.
La generacion del mundo solo aparece en zonas nuevas. Sin compilar ni probar todavia.

## 0.5.0
Magia: 13 elementos, 3 hechizos por elemento, maestria 1-5, 8 combinaciones, grimorio y tomos.
La 0.4.0 compilo y funciono en PojavLauncher. La 0.5.0 aun sin compilar.

## 0.6.0 (requiere GeckoLib 4.4.9 o superior en mods)
Grimorio 3D animado, criaturas en GeckoLib, golem ancestral (jefe), cria de dragon, fuego fatuo,
3 armas 3D y cadena de 7 misiones. Sin compilar ni probar todavia.

## 0.7.0
HUD propio completo (orbes, barra rapida, hechizos, objetivo, mision), menus con estilo propio.
Teclas: V lanzar, Z hechizo, G elemento, R habilidad, K menu. Sin compilar todavia.
