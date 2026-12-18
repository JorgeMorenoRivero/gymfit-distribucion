# GymFit Manager · Distribución (Tarea 11 · Desarrollo de Interfaces)

**Autor:** Jorge Moreno Rivero

Distribución de la aplicación GymFit Manager (JavaFX, rediseñada en la Tarea 6-7) para los ordenadores de recepción de la cadena GymFit: JAR ejecutable, firma digital, ejecutable `.exe`, instalador con asistente y paquete para Linux.

## Descarga

- **Instalador para Windows:** [GymFitManager-Setup-1.0.exe](https://github.com/JorgeMorenoRivero/gymfit-distribucion/releases/download/v1.0/GymFitManager-Setup-1.0.exe)
- **JAR firmado:** [GymFitManager.jar](https://github.com/JorgeMorenoRivero/gymfit-distribucion/releases/download/v1.0/GymFitManager.jar)
- Página de la versión: [Release v1.0](https://github.com/JorgeMorenoRivero/gymfit-distribucion/releases/tag/v1.0)

El instalador lleva dentro su propio Java (carpeta `jre`), así que el equipo donde se instala no necesita tener Java.

![Release en GitHub](capturas/10-release-github.png)

---

## 1. JAR ejecutable

El proyecto es Maven. Para que el JAR arranque con doble clic o con `java -jar`:

1. **Clase `Launcher`** (`src/main/java/es/jorge/gymfit/Launcher.java`). Es la clase con el método `main`. Solo llama a `Application.launch(GymFitApp.class, args)`. Hace falta porque si la clase principal de un JAR "gordo" hereda de `Application`, Java exige que JavaFX esté en el *module path* y el JAR no arranca.
2. **Plugin `maven-shade-plugin`** en el `pom.xml`. En la fase `package` mete en un solo JAR mis clases, los ficheros FXML y CSS de `resources` y las librerías de JavaFX (`javafx-controls`, `javafx-fxml`, `javafx-graphics`, `javafx-base`). En el `MANIFEST.MF` pone `Main-Class: es.jorge.gymfit.Launcher`.
3. Se genera desde IntelliJ: panel **Maven → Lifecycle → clean** y después **package**. El resultado es `target/GymFitManager.jar` (unos 9 MB).

Prueba: `java -jar target\GymFitManager.jar`

![JAR funcionando](capturas/01-jar-funcionando.png)

## 2. Firma digital con jarsigner

Comandos usados (la contraseña se escribe cuando la piden y no aparece en ningún fichero del repositorio):

```
keytool -genkeypair -alias gymfit -keyalg DSA -validity 365 -keystore ..\gymfit-keystore.jks
jarsigner -keystore ..\gymfit-keystore.jks target\GymFitManager.jar gymfit
jarsigner -verify target\GymFitManager.jar
```

- **Keystore:** es un almacén de claves protegido con contraseña (fichero `.jks`). Guarda mi par de claves (privada y pública) y el certificado autofirmado con mis datos. Lo creé **fuera** del repositorio y además `*.jks`, `*.p12` y `*.keystore` están en el `.gitignore`, para que nunca se suba.
- **Alias:** es el nombre con el que se identifica una entrada (un par de claves) dentro del keystore. Un keystore puede tener varias; yo uso el alias `gymfit`, y es el que se le pasa a `jarsigner` para saber con qué clave firmar.
- **Fichero `.SF` (`META-INF/GYMFIT.SF`):** *Signature File*. Contiene un resumen (hash SHA-256) de cada fichero del JAR y del manifiesto. Si alguien cambia un solo fichero del JAR, su hash ya no coincide.
- **Fichero `.DSA` (`META-INF/GYMFIT.DSA`):** *bloque de firma*. Contiene la firma digital del fichero `.SF`, hecha con mi clave privada usando el algoritmo DSA, y el certificado con mi clave pública. Con él, `jarsigner -verify` comprueba que el `.SF` lo firmé yo y que el JAR no se ha modificado. Se llama `.DSA` porque el algoritmo de la clave es DSA (con RSA sería `.RSA`).

El aviso de "certificado autofirmado" es normal: el certificado no lo ha emitido una autoridad de certificación.

![Firma verificada](capturas/02-firma.png)
![Ficheros de la firma](capturas/03-ficheros-firma.png)

## 3. Ejecutable EXE con Launch4j

Preparé una carpeta `dist` con el JAR firmado, el icono `gymfit.ico` y un Java reducido en `dist\jre`, creado con `jlink` solo con los módulos que necesita la app. Configuración de Launch4j (guardada en [`instalador/launch4j.xml`](instalador/launch4j.xml)):

| Pestaña | Opción | Valor |
|---|---|---|
| Basic | Output file | `dist\GymFitManager.exe` |
| Basic | Jar | `GymFitManager.jar` (con "Don't wrap the jar, launch only": el EXE lanza el JAR firmado que va al lado) |
| Basic | Icon | `dist\gymfit.ico` |
| Header | Header type | **GUI** (sin ventana de consola) |
| JRE | JRE paths | `jre;%JAVA_HOME%;%PATH%` (primero busca el Java que va junto al EXE) |
| JRE | Min JRE version | `21` · 64-bit required |

![Launch4j Basic](capturas/04-launch4j-basic.png)
![Launch4j Header](capturas/05-launch4j-header-gui.png)
![Launch4j JRE](capturas/06-launch4j-jre.png)
![EXE creado](capturas/07-launch4j-exe-creado.png)
![EXE funcionando](capturas/08-exe-funcionando.png)

## 4. Instalador con Inno Setup

Creado con el *Script Wizard* de Inno Setup 7. Script: [`instalador/gymfit-setup.iss`](instalador/gymfit-setup.iss). Licencia: [`instalador/LICENSE.txt`](instalador/LICENSE.txt).

- Datos de la aplicación: GymFit Manager 1.0, editor Jorge Moreno Rivero.
- Copia junto al `.exe` el JAR firmado, el icono y la carpeta `jre` con todas sus subcarpetas (las librerías de JavaFX van dentro del JAR).
- Instala en **Program Files** en modo administrador y **deja elegir la ruta**.
- Muestra la **licencia**, la **barra de progreso** y al final la opción **Ejecutar GymFit Manager**.
- Idiomas: español e inglés. Acceso directo en el menú Inicio y opcional en el escritorio.
- Resultado: `GymFitManager-Setup-1.0.exe`, subido a la Release.

![Archivos del instalador](capturas/09-inno-archivos.png)

## 5. Paquete para Linux (DEB con checkinstall)

No tengo Linux, así que describo el proceso. En una máquina Debian/Ubuntu:

1. Instalar las herramientas: `sudo apt-get install checkinstall openjdk-21-jdk`
2. Generar el JAR igual que en Windows (`mvn clean package`). En Linux, Maven descarga las librerías JavaFX de Linux.
3. Crear un script `install.sh` que copie la aplicación a su sitio:
   ```
   #!/bin/sh
   mkdir -p /opt/gymfit
   cp target/GymFitManager.jar /opt/gymfit/
   printf '#!/bin/sh\njava -jar /opt/gymfit/GymFitManager.jar\n' > /usr/local/bin/gymfit
   chmod +x /usr/local/bin/gymfit
   ```
4. Ejecutar checkinstall, que ejecuta el script, registra los ficheros que crea y genera el `.deb`:
   ```
   sudo checkinstall --pkgname=gymfit-manager --pkgversion=1.0 --maintainer="Jorge Moreno Rivero" --requires=openjdk-21-jre sh install.sh
   ```
   El resultado es `gymfit-manager_1.0-1_amd64.deb`.

### Comandos para gestionar el paquete

| Acción | Comando | Efecto |
|---|---|---|
| Instalar | `sudo dpkg -i gymfit-manager_1.0-1_amd64.deb` | Instala el paquete desde el fichero `.deb`. No descarga dependencias; si faltan, se arreglan con `sudo apt-get install -f`. |
| Desinstalar | `sudo apt-get remove gymfit-manager` | Quita los ficheros del programa, pero **deja** los ficheros de configuración. |
| Purgar | `sudo apt-get purge gymfit-manager` | Quita el programa **y también** sus ficheros de configuración. No queda nada. |
| Limpiar | `sudo apt-get clean` | Vacía la caché de paquetes descargados (`/var/cache/apt/archives`) para liberar espacio. No desinstala nada. |

## 6. Distribución y prueba de instalación

El instalador se publicó en **GitHub Releases** (enlace arriba) y se descargó desde ese enlace para la prueba.

Intenté probarlo en **Windows Sandbox**, pero en mi equipo no se puede iniciar: es un equipo gestionado por el centro y la característica no llega a instalarse. Por eso la prueba se hizo en mi propio equipo con el instalador descargado de la Release. Como el instalador lleva su propio Java en la carpeta `jre`, la aplicación no depende del Java del sistema.

**Instalación**

![Idioma](capturas/11-instalar-idioma.png)
![Licencia](capturas/12-instalar-licencia.png)
![Carpeta de destino](capturas/13-instalar-carpeta.png)
![Tareas adicionales](capturas/14-instalar-tareas.png)
![Listo para instalar](capturas/15-instalar-listo.png)
![Progreso](capturas/16-instalar-progreso.png)
![Finalizar con opción de ejecutar](capturas/17-instalar-finalizar.png)

**La aplicación arranca**

![App instalada funcionando](capturas/18-app-instalada.png)

**Desinstalación** (Configuración → Aplicaciones → Aplicaciones instaladas)

![Desinstalar desde Configuración](capturas/19-desinstalar-configuracion.png)
![Confirmación](capturas/20-desinstalar-confirmar.png)
![Desinstalado](capturas/21-desinstalado.png)

## Uso de IA

He usado un asistente de IA para resolver dudas y como guía de los pasos: qué plugin de Maven usar para meter JavaFX en el JAR, el comando `jlink`, qué opciones marcar en Launch4j e Inno Setup y el formato de este README. También para recortar las capturas y hacer el icono. El empaquetado, la firma, el EXE, el instalador, la publicación y las pruebas los he hecho yo en mi equipo, paso a paso.