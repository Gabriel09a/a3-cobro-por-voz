# A3 Cobros por Voz — prototipo Android

Proyecto fuente inicial para compilar un APK de prueba con GitHub Actions.

## Compilar en la nube con GitHub
1. Crea un repositorio nuevo en GitHub (por ejemplo `A3-Cobros-por-Voz`).
2. Descomprime este ZIP en tu PC.
3. Sube al repositorio todos los archivos y carpetas, incluida `.github/workflows/android.yml`.
4. En GitHub abre la pestaña **Actions**. Si aparece una confirmación para habilitar workflows, aceptala.
5. Espera a que termine el flujo **Build A3 Cobros por Voz**.
6. Abre la ejecución terminada y descarga el artefacto `A3-Cobros-por-Voz-debug`.
7. Dentro del ZIP descargado estará `app-debug.apk`.

## Instalar y probar
1. Pasa `app-debug.apk` al Moto G52.
2. Ábrelo y, si Android lo solicita, permite instalar aplicaciones de esa fuente.
3. Abre A3 Cobros por Voz.
4. Toca “Activar acceso a notificaciones” y habilita el acceso.
5. Realiza una transferencia pequeña de prueba y verifica nombre, importe y voz.

## Limitaciones importantes
El formato exacto de las notificaciones de Mercado Pago varía según la versión y el tipo de transferencia. La extracción de nombre e importe de este prototipo es preliminar y debe validarse con notificaciones reales. Nunca uses el aviso de voz como única prueba de pago: confirma siempre el movimiento en Mercado Pago.

## Privacidad
El historial se guarda localmente en SQLite. La aplicación no solicita credenciales de Mercado Pago ni puede mover dinero.
