[Русский](../README.md) | [English](README.en.md) | [Қазақша](README.kk.md) | **Español**

# FokendCustomEnchants

![Paper 1.21.11](https://img.shields.io/badge/Paper-1.21.11-blue)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![All Rights Reserved](https://img.shields.io/badge/License-All%20Rights%20Reserved-red)

Plugin de encantamientos personalizados para **Paper 1.21.11** (Java 21) que registra **13 nuevos encantamientos** de forma nativa mediante Paper Registry Bootstrap (`RegistryEvents.ENCHANTMENT`), totalmente compatibles con la mesa de encantamientos, aldeanos, botín, yunque y afiladora.

---

## Encantamientos

| Encantamiento | ID | Nivel máx. | Objetos compatibles | Rareza | Mecánica |
|---|---|---|---|---|---|
| **Taladro (Бур)** | `drill` | I | Picos, palas | Estándar | Rompe un área de 3×3 respetando protecciones, botín, experiencia y durabilidad. Incompatible con **Sepulturero**. |
| **Atracción (Притяжение)** | `pull` | II | Espadas, hachas, tridente | Estándar | Atrae a los objetivos golpeados hacia el atacante. |
| **Chacal (Шакал)** | `jackal` | V | Armadura | Estándar | El conjunto completo reduce el daño fuerte recibido a costa de desgaste adicional de la armadura. |
| **Ceniza (Пепел)** | `ash` | I | Petos | Estándar | Una vez cada 10 minutos, un golpe letal congela al portador en ceniza durante 10s; otro jugador puede revivirlo haciendo clic derecho con una manzana dorada o encantada. |
| **Sepulturero (Могильщик)** | `gravedigger` | I | Palas | Tesoro | 0.5% de probabilidad bajo `Y=40` de desenterrar un cofre con botín valioso: 45% de abrirlo a salvo, 55% de explosión. Incompatible con **Taladro**. |
| **Trato Sombrío (Теневая Сделка)** | `shadow_deal` | I | Arcos | Estándar | Dispararte a ti mismo anula el daño de la flecha y roba 1 efecto positivo aleatorio de cada enemigo en 10 bloques (CD 40s). |
| **Adaptación (Адаптация)** | `adaptation` | II | Petos | Tesoro | Nv. I: 12 golpes de un mismo tipo otorgan 15s de inmunidad. Nv. II: 8 golpes otorgan 30s de inmunidad (CD 30s). |
| **Resiliencia (Стойкость)** | `resilience` | II | Petos | Estándar | Retrasa parte del daño recibido (I: 20%, II: 35%) durante 3s. Comer una manzana dorada cancela el daño diferido. |
| **Cazacabezas (Охотник за головами)** | `headhunter` | III | Arcos | Estándar | Encantamiento personalizado de arco (hasta nivel III). |
| **Duelista (Дуэлянт)** | `duelist` | II | Espadas | Estándar | En combates 1v1 (radio de 10 bloques), aumenta la velocidad de ataque (I: +5%, II: +10%). |
| **Firmeza (Устойчивость)** | `bracing` | II | Grebas | Estándar | Reduce o anula el empuje (I: −50%; agachado o Nv. II otorga inmunidad total al empuje). |
| **Salto Gravitatorio (Гравитационный прыжок)** | `gravity_leap` | I | Botas | Tesoro | Impulso hacia adelante (CD 10s) con 5s de inmunidad al daño por caída. |
| **Escáner de Efectos (Сканер Эффектов)** | `effect_scanner` | I | Yelmos | Estándar | Muestra los efectos de poción activos sobre entidades a 10 bloques (visible solo para el portador). |

> **Nivel Tesoro (`TREASURE`):** `gravedigger`, `adaptation` y `gravity_leap` no aparecen en la mesa de encantamientos, comercios con aldeanos ni botín aleatorio estándar.

---

## Requisitos e instalación

- **Plataforma:** Paper `1.21.11` (`api-version: 1.21`)
- **Java:** 21
- **Versión compilada:** [GitHub Releases](https://github.com/Fokend/FokendCustomEnchants/releases/latest)

1. Copia el archivo `.jar` desde [Releases](https://github.com/Fokend/FokendCustomEnchants/releases/latest) a la carpeta `plugins/`.
2. Realiza un reinicio completo del servidor (necesario para el registro bootstrap).

---

## Comandos y permisos

Alias: `/customenchants`, `/customenchant`.

| Comando | Permiso | Descripción |
|---|---|---|
| `/ce help` | — | Ayuda de comandos |
| `/ce list` | — | Lista de encantamientos |
| `/ce enchant <id> [nivel]` | `customenchants.admin` | Aplica un encantamiento al objeto en mano |
| `/ce book <id> [nivel]` | `customenchants.admin` | Entrega un libro encantado |

---

## Compilación desde el código fuente

```bash
./gradlew build
```

El `.jar` compilado se genera en `build/libs/`.

---

## Licencia y autor

© 2026 **Fokend**. [Todos los derechos reservados](../LICENSE).  
El uso, la copia, la modificación y la distribución requieren permiso escrito del autor. La distribución con otro nombre dará lugar a acciones legales.  
Autor: **Fokend**.
